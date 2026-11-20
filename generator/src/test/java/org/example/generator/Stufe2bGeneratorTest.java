package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.URISyntaxException;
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
 * Tests für die Rahmen von {@code objekt}, {@code schnittstelle} und {@code enum} mit Feldern (Entwurf Stufe 2b,
 * Abschnitte 3 bis 7). Sie benutzen die echten Dateien {@code common/muster.gen} und {@code common/typen.gen}. Jeder
 * Fall unter {@code src/test/resources/stufe2b/<fall>} hat {@code gen/} (Beschreibungen, relativ zu
 * {@code generatorFiles}), {@code java/} (erwartete Dateien, je Typ eine) und, wenn nötig, {@code stub/} (Java-Dateien,
 * die die erwarteten Dateien zum Übersetzen brauchen).
 */
class Stufe2bGeneratorTest {
  private static final List<String> FAELLE =
      List.of(
          "basicblock", "grenzen", "op", "leer", "benannt", "verschachtelt", "generisch", "startwerte", "konstanten",
          "klammertext", "enumdoc", "ast", "rumpf");

  @TempDir Path dir;

  private Path resource(String name) throws URISyntaxException {
    return Path.of(getClass().getResource(name).toURI());
  }

  private Path root(String fall) throws IOException {
    Path root = dir.resolve(fall).resolve("generatorFiles");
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

  private JavaGenerator.Result erzeuge(String fall) throws Exception {
    Path root = root(fall);
    Path gen = resource("/stufe2b/" + fall + "/gen");
    try(Stream<Path> s = Files.walk(gen)) {
      for(Path p : s.filter(Files::isRegularFile).toList()) {
        Path ziel = root.resolve(gen.relativize(p).toString());
        Files.createDirectories(ziel.getParent());
        Files.writeString(ziel, norm(Files.readString(p, StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
      }
    }
    return JavaGenerator.generate(GenReader.read(root));
  }

  /** Pfad {@code src/main/java/<Paket>/<Typ>.java} aus der {@code package}-Zeile und dem Dateinamen. */
  private static Path pfad(String text, String dateiname) {
    String paket = null;
    for(String z : text.split("\n")) {
      if(z.startsWith("package ")) {
        paket = z.substring("package ".length(), z.length() - 1);
        break;
      }
    }
    return Path.of("src/main/java").resolve(paket.replace('.', '/')).resolve(dateiname);
  }

  private List<Path> dateien(String fall, String ordner) throws Exception {
    if(getClass().getResource("/stufe2b/" + fall + "/" + ordner) == null) {
      return List.of();
    }
    try(Stream<Path> s = Files.list(resource("/stufe2b/" + fall + "/" + ordner))) {
      return s.sorted().toList();
    }
  }

  /** Vergleicht jede erwartete Datei des Falls zeichengenau und ohne weitere Dateien, ohne Warnungen. */
  private void pruefe(String fall) throws Exception {
    JavaGenerator.Result r = erzeuge(fall);
    Map<Path, String> erwartet = new TreeMap<>();
    for(Path p : dateien(fall, "java")) {
      String text = norm(Files.readString(p, StandardCharsets.UTF_8));
      erwartet.put(pfad(text, p.getFileName().toString()), text);
    }
    assertEquals(erwartet.keySet(), new TreeMap<>(r.dateien()).keySet(), "erzeugte Dateien");
    for(Map.Entry<Path, String> e : erwartet.entrySet()) {
      assertEquals(e.getValue(), r.dateien().get(e.getKey()), e.getKey().toString());
    }
    assertEquals(List.of(), r.warnungen());
  }

  @Test
  void basicBlockExampleFromSection3() throws Exception {
    pruefe("basicblock");
  }

  @Test
  void grenzenExampleFromSection4() throws Exception {
    pruefe("grenzen");
  }

  @Test
  void opExampleFromSection5() throws Exception {
    pruefe("op");
  }

  @Test
  void emptyObjectWithConstructorFromSection61() throws Exception {
    pruefe("leer");
  }

  @Test
  void interfaceWithConstantsAndDefaultMethod() throws Exception {
    pruefe("benannt");
  }

  @Test
  void nestedObjectAndObjectWithTwoNestedTypes() throws Exception {
    pruefe("verschachtelt");
  }

  @Test
  void typeParametersWithBoundAndSuperclass() throws Exception {
    pruefe("generisch");
  }

  @Test
  void initialValuesAreCopiedVerbatim() throws Exception {
    pruefe("startwerte");
  }

  @Test
  void enumConstantArgumentsAreCopiedVerbatim() throws Exception {
    pruefe("konstanten");
  }

  @Test
  void parenthesisInJavadocOfConstantWithoutArguments() throws Exception {
    pruefe("klammertext");
  }

  @Test
  void enumWithResearchAndEnumWithDocBlockAndFieldText() throws Exception {
    pruefe("enumdoc");
  }

  @Test
  void interfaceExtendingTheRootIsNoAstType() throws Exception {
    pruefe("ast");
  }

  @Test
  void blankLinesBetweenBodyPartsAndEnumWithFieldsAndMethods() throws Exception {
    pruefe("rumpf");
  }

  /** Übersetzt die erwarteten Dateien jedes Falls samt seinen Stubs (Entwurf Stufe 2b, 8, *Kompilieren*). */
  @Test
  void expectedFilesCompile() throws Exception {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    assertNotNull(compiler, "kein Java-Compiler (JDK nötig)");
    for(String fall : FAELLE) {
      Path out = dir.resolve("out").resolve(fall);
      Files.createDirectories(out);
      List<String> args =
          new ArrayList<>(List.of("-d", out.toString(), "-encoding", "UTF-8", "-Xlint:all", "-Werror"));
      for(Path p : dateien(fall, "java")) {
        args.add(p.toString());
      }
      for(Path p : dateien(fall, "stub")) {
        args.add(p.toString());
      }
      ByteArrayOutputStream log = new ByteArrayOutputStream();
      int code = compiler.run(null, new PrintStream(log), new PrintStream(log), args.toArray(new String[0]));
      assertEquals(0, code, "Übersetzung von " + fall + ": " + log.toString(StandardCharsets.UTF_8));
    }
  }
}
