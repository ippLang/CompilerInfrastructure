package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests für {@code sealed}, {@code astknoten} und {@code drucker} (Entwurf Stufe 2, 5.4, 7.4, 9.1). Der Fall unter
 * {@code src/test/resources/ast} hat {@code gen/} (Beschreibung) und {@code java/} (erwartete Dateien). Der
 * Übersetzungstest kompiliert die erzeugten Dateien mit kleinen Stubs für {@code AstNode}, {@code AstNodes},
 * {@code SourceSpan} und {@code BinaryOperator} und ruft den Printer auf.
 */
class AstGeneratorTest {
  @TempDir Path dir;

  private Path resource(String name) throws URISyntaxException {
    return Path.of(getClass().getResource(name).toURI());
  }

  private Path root() throws IOException {
    Path root = dir.resolve("generatorFiles");
    Files.createDirectories(root.resolve("common"));
    for(String name : List.of("muster.gen", "typen.gen")) {
      try(InputStream in = getClass().getResourceAsStream("/generatorFiles/common/" + name)) {
        Files.copy(in, root.resolve("common").resolve(name));
      }
    }
    return root;
  }

  private static String norm(String s) {
    return s.replace("\r\n", "\n");
  }

  private JavaGenerator.Result erzeuge(String gen) throws Exception {
    Path root = root();
    Path ziel = root.resolve("ast/ast.gen");
    Files.createDirectories(ziel.getParent());
    Files.writeString(ziel, gen, StandardCharsets.UTF_8);
    return JavaGenerator.generate(GenReader.read(root));
  }

  private String fixture() throws Exception {
    return norm(Files.readString(resource("/ast/gen/ast/ast.gen"), StandardCharsets.UTF_8));
  }

  private static Path pfad(String name) {
    return Path.of("src/main/java/org/example/t/ast/" + name + ".java");
  }

  @Test
  void generatesInterfacesRecordsAndPrinterAsFiles() throws Exception {
    JavaGenerator.Result r = erzeuge(fixture());
    Path java = resource("/ast/java");
    Map<Path, String> erwartet = new TreeMap<>();
    try(Stream<Path> s = Files.list(java)) {
      for(Path p : s.toList()) {
        String name = p.getFileName().toString();
        erwartet.put(
            pfad(name.substring(0, name.length() - ".java".length())),
            norm(Files.readString(p, StandardCharsets.UTF_8)));
      }
    }
    assertEquals(erwartet.keySet(), new TreeMap<>(r.dateien()).keySet(), "erzeugte Dateien");
    for(Map.Entry<Path, String> e : erwartet.entrySet()) {
      assertEquals(e.getValue(), r.dateien().get(e.getKey()), e.getKey().toString());
    }
    assertEquals(List.of(), r.warnungen());
  }

  @Test
  void childrenListsOnlyAstTypedFieldsInFieldOrder() throws Exception {
    JavaGenerator.Result r = erzeuge(fixture());
    String call = r.dateien().get(pfad("Call"));
    assertTrue(call.contains("return AstNodes.children(callee, arguments);"), call);
    String unary = r.dateien().get(pfad("Unary"));
    assertTrue(unary.contains("return AstNodes.children(operand);"), unary);
    String name = r.dateien().get(pfad("Name"));
    assertTrue(name.contains("return AstNodes.children();"), name);
  }

  @Test
  void nestedSealedInheritsCommonFieldsAndPatterns() throws Exception {
    JavaGenerator.Result r = erzeuge(fixture());
    String literal = r.dateien().get(pfad("IntLiteral"));
    assertTrue(
        literal.contains("public record IntLiteral(SourceSpan span, long value) implements Literal {"), literal);
    assertTrue(literal.contains("children()"), literal);
  }

  @Test
  void aTypeOutsideTheAstGetsNoChildren() throws Exception {
    String gen = fixture().replace("sealed Expression ist AstNode :", "sealed Expression :");
    JavaGenerator.Result r = erzeuge(gen);
    assertTrue(r.dateien().get(pfad("Binary")).contains("AstNodes.children()"));
  }

  @Test
  void printerWritesBracketForm() throws Exception {
    Path out = kompiliere();
    try(URLClassLoader loader = new URLClassLoader(new URL[] {out.toUri().toURL()})) {
      Class<?> op = loader.loadClass("org.example.t.ast.BinaryOperator");
      Class<?> printer = loader.loadClass("org.example.t.ast.AstPrinter");
      Class<?> node = loader.loadClass("org.example.compiler.frontend.AstNode");
      Object add = op.getField("ADD").get(null);
      Object mul = op.getField("MUL").get(null);
      Object a = knoten(loader, "Name", null, "a");
      Object b = knoten(loader, "Name", null, "b");
      Object c = knoten(loader, "Name", null, "c");
      Object tree = knoten(loader, "Binary", null, add, a, knoten(loader, "Binary", null, mul, b, c));
      assertEquals(
          "(Binary ADD (Name \"a\") (Binary MUL (Name \"b\") (Name \"c\")))",
          printer.getMethod("print", node).invoke(null, tree));
      assertEquals(
          "(Call (Name \"a\") [(Name \"b\") (Name \"c\")])",
          printer.getMethod("print", node).invoke(null, knoten(loader, "Call", null, a, List.of(b, c))));
      assertEquals(
          "(If (Name \"a\") (Name \"b\") -)",
          printer.getMethod("print", node).invoke(null, knoten(loader, "If", null, a, b, null)));
      assertEquals(
          "(Name \"x \\\"y\\\"\\\\\\n\\t\\u0001\")",
          printer.getMethod("print", node).invoke(null, knoten(loader, "Name", null, "x \"y\"\\\n\t\u0001")));
      assertEquals(
          "(IntLiteral 42)", printer.getMethod("print", node).invoke(null, knoten(loader, "IntLiteral", null, 42L)));
      assertEquals("-", printer.getMethod("print", node).invoke(null, (Object) null));
    }
  }

  /** Erzeugt einen Knoten über den einzigen Konstruktor des Records. */
  private static Object knoten(ClassLoader loader, String name, Object... args) throws Exception {
    Class<?> k = loader.loadClass("org.example.t.ast." + name);
    return k.getConstructors()[0].newInstance(args);
  }

  /** Schreibt die erzeugten Dateien samt Stubs, übersetzt sie und liefert den Ordner der Klassen. */
  private Path kompiliere() throws Exception {
    JavaGenerator.Result r = erzeuge(fixture());
    Path src = dir.resolve("src");
    List<Path> dateien = new ArrayList<>();
    for(Map.Entry<Path, String> e : r.dateien().entrySet()) {
      String rel = e.getKey().toString().replace('\\', '/').replace("src/main/java/", "");
      dateien.add(schreibe(src, rel, e.getValue()));
    }
    dateien.add(
        schreibe(
            src,
            "org/example/compiler/common/SourceSpan.java",
            """
            package org.example.compiler.common;

            public record SourceSpan() {}
            """));
    dateien.add(
        schreibe(
            src,
            "org/example/compiler/frontend/AstNode.java",
            """
            package org.example.compiler.frontend;

            import java.util.List;
            import org.example.compiler.common.SourceSpan;

            public interface AstNode {
              SourceSpan span();

              List<? extends AstNode> children();
            }
            """));
    dateien.add(
        schreibe(
            src,
            "org/example/compiler/frontend/AstNodes.java",
            """
            package org.example.compiler.frontend;

            import java.util.List;

            public final class AstNodes {
              public static List<AstNode> children(Object... parts) {
                return List.of();
              }
            }
            """));
    dateien.add(
        schreibe(
            src,
            "org/example/t/ast/BinaryOperator.java",
            """
            package org.example.t.ast;

            public enum BinaryOperator {
              ADD,
              MUL
            }
            """));
    Path out = dir.resolve("out");
    Files.createDirectories(out);
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    assertNotNull(compiler, "kein Java-Compiler (JDK nötig)");
    List<String> args = new ArrayList<>(List.of("-d", out.toString(), "-encoding", "UTF-8", "-Xlint:all", "-Werror"));
    dateien.forEach(p -> args.add(p.toString()));
    ByteArrayOutputStream log = new ByteArrayOutputStream();
    int code = compiler.run(null, new PrintStream(log), new PrintStream(log), args.toArray(new String[0]));
    assertEquals(0, code, "Übersetzung der erzeugten Dateien: " + log.toString(StandardCharsets.UTF_8));
    return out;
  }

  private static Path schreibe(Path src, String rel, String text) throws IOException {
    Path p = src.resolve(rel);
    Files.createDirectories(p.getParent());
    Files.writeString(p, text, StandardCharsets.UTF_8);
    return p;
  }
}
