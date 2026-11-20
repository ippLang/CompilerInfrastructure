package org.example.generator;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests für {@code ippgen java} (Entwurf Stufe 2, 4, 8.2 und 8.3); alle in temporären Ordnern. */
class JavaCommandTest {
  private static final String GEN = "src/main/resources/generatorFiles/";
  private static final String PUNKT = "src/main/java/org/example/t/Punkt.java";
  private static final String HEAD = "// ERZEUGT aus kurz.gen – nicht von Hand ändern.\n";
  private static final String BODY =
      "package org.example.t;\n\n/** Ein Punkt in der Ebene. */\npublic record Punkt(int x, int y) {}\n";
  private static final String KURZ =
      "use common/muster.gen\npaket org.example.t\n\nklasse Punkt \"Ein Punkt in der Ebene.\"\n  x:int\n  y:int\n";

  @TempDir
  Path root;
  private int code;
  private String out;

  @BeforeEach
  void setUp() throws IOException {
    Files.createDirectories(root.resolve(GEN + "common"));
    for(String name : List.of("muster.gen", "typen.gen")) {
      try(InputStream in = getClass().getResourceAsStream("/generatorFiles/common/" + name)) {
        Files.copy(in, root.resolve(GEN + "common/" + name));
      }
    }
    put(GEN + "kurz.gen", KURZ);
  }

  private void put(String rel, String text) throws IOException {
    Path p = root.resolve(rel);
    Files.createDirectories(p.getParent());
    Files.writeString(p, text, UTF_8);
  }

  private String get(String rel) throws IOException {
    return Files.readString(root.resolve(rel), UTF_8);
  }

  private void run(boolean check, boolean dryRun, boolean uebernehme) {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    PrintStream stream = new PrintStream(bytes, true, UTF_8);
    code = JavaCommand.run(root, check, dryRun, uebernehme, stream);
    out = bytes.toString(UTF_8);
  }

  private void run() {
    run(false, false, false);
  }

  @Test
  void newFileAndIndexAreWrittenThenNothingChanges() throws IOException {
    run();
    assertEquals(0, code);
    // sortiert nach Pfad: src/main/java vor src/main/resources
    assertEquals("neu  " + PUNKT + "\nneu  " + GEN + "index.gen\ngeschrieben: 2 Dateien\n", out);
    assertEquals(HEAD + BODY, get(PUNKT));
    assertEquals("org.example.t.Punkt  kurz.gen:4\n", get(GEN + "index.gen"));
    run();
    assertEquals("geschrieben: 0 Dateien\n", out);
    assertEquals(0, code);
  }

  @Test
  void changedFileIsReportedAsChanged() throws IOException {
    run();
    put(PUNKT, HEAD + BODY.replace("int y", "int z"));
    run();
    assertEquals("geändert  " + PUNKT + "\ngeschrieben: 1 Dateien\n", out);
    assertEquals(HEAD + BODY, get(PUNKT));
  }

  @Test
  void orphanWithHeaderIsDeletedButHandWrittenFileIsKept() throws IOException {
    run();
    String orphan = "src/main/java/org/example/t/Alt.java";
    put(orphan, "// ERZEUGT aus alt.gen – nicht von Hand ändern.\nclass Alt {}\n");
    put("src/main/java/org/example/t/Hand.java", "class Hand {}\n");
    run();
    assertEquals("gelöscht  " + orphan + "\ngeschrieben: 1 Dateien\n", out);
    assertFalse(Files.exists(root.resolve(orphan)));
    assertTrue(Files.exists(root.resolve("src/main/java/org/example/t/Hand.java")));
  }

  @Test
  void fileWithoutHeaderIsNeverOverwritten() throws IOException {
    put(PUNKT, "class Punkt {}\n");
    run();
    assertEquals(1, code);
    assertTrue(out.contains("ABWEICHUNG  " + PUNKT + "  Z. 1\n"), out);
    assertTrue(out.endsWith("nichts geschrieben: 1 Fehler\n"), out);
    assertEquals("class Punkt {}\n", get(PUNKT));
    assertFalse(Files.exists(root.resolve(GEN + "index.gen")));
  }

  @Test
  void takeOverAcceptsOriginalDifferingOnlyInBlankLines() throws IOException {
    put(PUNKT, "package org.example.t;\n/** Ein Punkt in der Ebene. */\n\n\npublic record Punkt(int x, int y) {}");
    run(false, false, true);
    assertEquals(0, code);
    assertTrue(out.contains("übernommen  " + PUNKT + "\n"), out);
    assertEquals(HEAD + BODY, get(PUNKT));
  }

  @Test
  void takeOverWithDifferingLineReportsItAndWritesNothing() throws IOException {
    String original = "package org.example.t;\n\n/** Ein Punkt. */\npublic record Punkt(int x, int y) {}\n";
    put(PUNKT, original);
    run(false, false, true);
    assertEquals(1, code);
    assertTrue(out.contains("ABWEICHUNG  " + PUNKT + "  Z. 3\n"), out);
    assertEquals(original, get(PUNKT));
    assertFalse(Files.exists(root.resolve(GEN + "index.gen")));
  }

  @Test
  void checkIgnoresLineEndingsButFindsRealChanges() throws IOException {
    run();
    Files.write(root.resolve(PUNKT), (HEAD + BODY).replace("\n", "\r\n").getBytes(UTF_8));
    run(true, false, false);
    assertEquals("geprüft: 2 Dateien, keine Abweichung\n", out);
    assertEquals(0, code);
    String changed = (HEAD + BODY.replace("int y", "int z")).replace("\n", "\r\n");
    Files.write(root.resolve(PUNKT), changed.getBytes(UTF_8));
    run(true, false, false);
    assertEquals(1, code);
    assertTrue(out.contains("ABWEICHUNG  " + PUNKT + "  Z. 5\n"), out);
    assertTrue(get(PUNKT).contains("int z"));
  }

  @Test
  void checkReportsMissingOrphanAndStaleIndexAndWritesNothing() throws IOException {
    String orphan = "src/main/java/org/example/t/Alt.java";
    put(orphan, "// ERZEUGT aus alt.gen – nicht von Hand ändern.\nclass Alt {}\n");
    put(GEN + "index.gen", "alt\n");
    run(true, false, false);
    assertEquals(1, code);
    assertTrue(out.contains("ABWEICHUNG  " + GEN + "index.gen  Z. 1\n"), out);
    assertTrue(out.contains("ABWEICHUNG  " + PUNKT + "  Z. 1\n"), out);
    assertTrue(out.contains("ABWEICHUNG  " + orphan + "  Z. 1\n"), out);
    assertTrue(out.endsWith("nichts geschrieben: 3 Fehler\n"), out);
    assertFalse(Files.exists(root.resolve(PUNKT)));
    assertEquals("alt\n", get(GEN + "index.gen"));
  }

  @Test
  void existingCrlfFileKeepsCrlf() throws IOException {
    run();
    String changed = (HEAD + BODY.replace("int y", "int z")).replace("\n", "\r\n");
    Files.write(root.resolve(PUNKT), changed.getBytes(UTF_8));
    run();
    assertEquals("geändert  " + PUNKT + "\ngeschrieben: 1 Dateien\n", out);
    assertEquals((HEAD + BODY).replace("\n", "\r\n"), Files.readString(root.resolve(PUNKT), UTF_8));
  }

  @Test
  void dryRunWritesNothing() {
    run(false, true, false);
    assertEquals(0, code);
    assertTrue(out.contains("neu  " + PUNKT + "\n"), out);
    assertTrue(out.endsWith("geprüft: 2 Dateien, nichts geschrieben (--dry-run)\n"), out);
    assertFalse(Files.exists(root.resolve(PUNKT)));
  }

  @Test
  void errorInDescriptionWritesNothing() throws IOException {
    put(GEN + "kaputt.gen", "use common/muster.gen\npaket org.example.k\n\nunsinn Foo\n");
    run();
    assertEquals(1, code);
    assertTrue(out.startsWith("FEHL  kaputt.gen:"), out);
    assertTrue(out.endsWith("nichts geschrieben: 1 Fehler\n"), out);
    assertFalse(Files.exists(root.resolve(PUNKT)));
    assertFalse(Files.exists(root.resolve(GEN + "index.gen")));
  }

  @Test
  void indexIsSortedByQualifiedName() throws IOException {
    put(GEN + "a.gen", "use common/muster.gen\npaket org.example.a\n\nklasse Zeta \"Z.\"\n  x:int\n\n"
        + "klasse Alpha \"A.\"\n  y:int\n");
    run();
    assertEquals(0, code);
    assertEquals(
        "org.example.a.Alpha  a.gen:7\norg.example.a.Zeta  a.gen:4\norg.example.t.Punkt  kurz.gen:4\n",
        get(GEN + "index.gen"));
  }

  @Test
  void uebernehmeWithAndWithoutUmlautBehaveAlike() throws IOException {
    String original = "package org.example.t;\npublic record Punkt(int x, int y) {}\n/** Ein Punkt in der Ebene. */\n";
    for(String option : List.of("--übernehme", "--uebernehme")) {
      put(PUNKT, original);
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      int c = Main.run(new String[] {"java", "--root", root.toString(), option}, root, InputStream.nullInputStream(),
          new PrintStream(bytes, true, UTF_8));
      assertEquals(1, c, option);
      assertTrue(bytes.toString(UTF_8).contains("ABWEICHUNG  " + PUNKT + "  Z. 2\n"), option);
    }
  }

  @Test
  void argumentErrorsExitWithTwo() {
    for(String[] args : List.of(
        new String[] {"java", "--foo"},
        new String[] {"java", "x"},
        new String[] {"java", "--root"},
        new String[] {"java", "--root", "nirgends"})) {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      int c = Main.run(args, root, InputStream.nullInputStream(), new PrintStream(bytes, true, UTF_8));
      assertEquals(2, c);
      assertTrue(bytes.toString(UTF_8).startsWith("ARGUMENTE  "));
    }
  }

  @Test
  void indexListsObjectsAndInterfacesWithNestedTypesWithoutTypeParameters() throws IOException {
    put(GEN + "a.gen", "use common/muster.gen\npaket org.example.a\n\nobjekt Baum<T> \"B.\"\n  x:int get\n"
        + "  schnittstelle Besucher\n  objekt Knoten\n    y:int\n\nschnittstelle Typisiert<T>\n");
    run();
    assertEquals(0, code, out);
    assertEquals(
        "org.example.a.Baum  a.gen:4\norg.example.a.Baum.Besucher  a.gen:6\norg.example.a.Baum.Knoten  a.gen:7\n"
            + "org.example.a.Typisiert  a.gen:10\norg.example.t.Punkt  kurz.gen:4\n",
        get(GEN + "index.gen"));
  }

  @Test
  void indexListsSealedMembersAsTopLevelTypes() throws Exception {
    try(InputStream in = getClass().getResourceAsStream("/ast/gen/ast/ast.gen")) {
      put(GEN + "ast/ast.gen", new String(in.readAllBytes(), UTF_8).replace("\r\n", "\n"));
    }
    run(false, false, false);
    assertEquals(0, code, out);
    String index = get(GEN + "index.gen");
    assertTrue(index.contains("org.example.t.ast.Expression  "), index);
    assertTrue(
        index.lines().anyMatch(l -> l.startsWith("org.example.t.ast.Binary  ")), index);
    assertFalse(index.contains(".Expression.Binary"), index);
  }
}
