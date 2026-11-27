package org.example.generator;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.URISyntaxException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests für {@code ippgen beschreibe} (Entwurf Beschreibe, 2 bis 8); {@code --root} und {@code --ziel} temporär. */
class BeschreibeCommandTest {
  private static final String GEN = "src/main/resources/generatorFiles/";
  private static final String T = "src/main/java/org/example/t/";

  @TempDir
  Path root;
  @TempDir
  Path tmp;
  private Path ziel;
  private int code;
  private String out;

  @BeforeEach
  void setUp() throws IOException, URISyntaxException {
    Files.createDirectories(root.resolve(GEN + "common"));
    for(String name : List.of("muster.gen", "typen.gen")) {
      try(InputStream in = getClass().getResourceAsStream("/generatorFiles/common/" + name)) {
        Files.copy(in, root.resolve(GEN + "common/" + name));
      }
    }
    Path quelle = Path.of(getClass().getResource("/beschreibe/org/example/t").toURI());
    Files.createDirectories(root.resolve(T));
    try(Stream<Path> s = Files.list(quelle)) {
      for(Path p : s.toList()) {
        Files.copy(p, root.resolve(T + p.getFileName()));
      }
    }
    ziel = tmp.resolve("ziel");
  }

  private void run(String... args) {
    List<String> all = new ArrayList<>(List.of("beschreibe", "--root", root.toString(), "--ziel", ziel.toString()));
    all.addAll(List.of(args));
    runRaw(all.toArray(String[]::new));
  }

  private void runRaw(String... args) {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    PrintStream stream = new PrintStream(bytes, true, UTF_8);
    code = Main.run(args, root, new ByteArrayInputStream(new byte[0]), stream);
    out = bytes.toString(UTF_8);
  }

  private static String[] files(String... names) {
    return Stream.of(names).map(n -> T + n + ".java").toArray(String[]::new);
  }

  private Map<String, byte[]> snapshot() throws IOException {
    Map<String, byte[]> m = new TreeMap<>();
    try(Stream<Path> s = Files.walk(root)) {
      for(Path p : s.filter(Files::isRegularFile).toList()) {
        m.put(root.relativize(p).toString(), Files.readAllBytes(p));
      }
    }
    return m;
  }

  @Test
  void identicalFilesAreReportedGleich() {
    run(files("Punkt", "Modul", "Liste", "Meldung", "Farbe", "Op", "Zaehler", "Grenzen", "Form", "Erzeugt"));
    assertEquals(
        "GLEICH  " + T + "Punkt.java\n"
            + "GLEICH  " + T + "Modul.java\n"
            + "GLEICH  " + T + "Liste.java\n"
            + "GLEICH  " + T + "Meldung.java\n"
            + "GLEICH  " + T + "Farbe.java\n"
            + "GLEICH  " + T + "Op.java\n"
            + "GLEICH  " + T + "Zaehler.java\n"
            + "GLEICH  " + T + "Grenzen.java\n"
            + "GLEICH  " + T + "Form.java\n"
            + "GLEICH  " + T + "Erzeugt.java\n"
            + "beschrieben: 10 Dateien, 10 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 0 NICHT BESCHREIBBAR\n",
        out);
    assertEquals(0, code);
    assertTrue(Files.isDirectory(ziel.resolve("001-Punkt")));
    assertTrue(Files.isRegularFile(ziel.resolve("010-Erzeugt/src/main/java/org/example/t/Erzeugt.java")));
  }

  @Test
  void descriptionFollowsTheExample() throws IOException {
    run(files("Zaehler"));
    assertEquals(0, code, out);
    Path gen = ziel.resolve("001-Zaehler/" + GEN + "org/example/t/Zaehler.gen");
    assertEquals(
        "use common/muster.gen\nuse common/typen.gen\npaket org.example.t\n\n"
            + "objekt Zaehler final\n"
            + "  doc einzeilig\n"
            + "  Zählt Aufrufe.\n"
            + "  ende\n"
            + "  n:int\n"
            + "  namen:List<String> fest = List.of()\n"
            + "  import java.util.List\n"
            + "  methode\n"
            + "  public void erhoehe() {\n"
            + "    n++;\n"
            + "  }\n"
            + "  ende\n",
        Files.readString(gen, UTF_8));
    assertTrue(Files.isRegularFile(ziel.resolve("001-Zaehler/" + GEN + "common/muster.gen")));
    assertTrue(Files.isRegularFile(ziel.resolve("001-Zaehler/" + GEN + "common/typen.gen")));
  }

  @Test
  void resolvedTypesAreAppendedToTheTypeCopy() throws IOException {
    Files.writeString(root.resolve(T + "Halter.java"),
        "package org.example.t;\n\nimport java.time.Instant;\nimport java.util.Map;\n\n"
            + "public final class Halter {\n  private Instant zeit;\n  private Lokal lokal;\n"
            + "  private Map<String, Integer> zahlen;\n}\n", UTF_8);
    run(files("Halter"));
    assertEquals("GLEICH  " + T + "Halter.java\n"
        + "beschrieben: 1 Dateien, 1 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 0 NICHT BESCHREIBBAR\n", out);
    String typen = Files.readString(ziel.resolve("001-Halter/" + GEN + "common/typen.gen"), UTF_8);
    assertTrue(typen.endsWith("\ntyp Instant java.time.Instant\ntyp Lokal org.example.t.Lokal\n"), typen);
    assertFalse(typen.contains("typ Map java.util.Map\ntyp Map"), typen);
  }

  @Test
  void topLevelTypeNameIsDroppedFromTheTypeCopy() throws IOException {
    Files.createDirectories(root.resolve("src/main/java/org/example/compiler/common"));
    Files.writeString(root.resolve("src/main/java/org/example/compiler/common/SourceFile.java"),
        "package org.example.compiler.common;\n\npublic interface SourceFile {\n  String name();\n}\n", UTF_8);
    run("src/main/java/org/example/compiler/common/SourceFile.java");
    assertEquals(0, code, out);
    String typen = Files.readString(ziel.resolve("001-SourceFile/" + GEN + "common/typen.gen"), UTF_8);
    assertFalse(typen.contains("typ SourceFile "), typen);
  }

  @Test
  void blankLineAfterBraceIsOnlyFormat() {
    run(files("Leerzeile"));
    assertEquals(
        "NUR FORMAT  " + T + "Leerzeile.java  Z. 4\n"
            + "    - ||\n"
            + "    + |  private int n;|\n"
            + "beschrieben: 1 Dateien, 0 GLEICH, 1 NUR FORMAT, 0 ABWEICHUNG, 0 NICHT BESCHREIBBAR\n",
        out);
    assertEquals(0, code);
  }

  @Test
  void unsortedImportsAreADeviation() {
    run(files("Paar"));
    assertEquals(
        "ABWEICHUNG  " + T + "Paar.java  Z. 3\n"
            + "    - |import java.util.Map;|\n"
            + "    + |import java.util.List;|\n"
            + "beschrieben: 1 Dateien, 0 GLEICH, 0 NUR FORMAT, 1 ABWEICHUNG, 0 NICHT BESCHREIBBAR\n",
        out);
    assertEquals(1, code);
  }

  @Test
  void notDescribableFiles() {
    run(files("package-info", "Funktion", "Ops"));
    assertEquals(
        "NICHT BESCHREIBBAR  " + T + "package-info.java  package-info\n"
            + "NICHT BESCHREIBBAR  " + T + "Funktion.java  Annotation am Typ\n"
            + "NICHT BESCHREIBBAR  " + T + "Ops.java  sealed: Records in der Datei\n"
            + "beschrieben: 3 Dateien, 0 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 3 NICHT BESCHREIBBAR\n",
        out);
    assertEquals(1, code);
  }

  @Test
  void commentAfterTheTypeIsReportedWithItsLine() throws IOException {
    Files.writeString(root.resolve(T + "Tip.java"),
        "package org.example.t;\n\npublic record Tip(int a) {}\n//TIP hier\n", UTF_8);
    run(files("Tip"));
    assertEquals("NICHT BESCHREIBBAR  " + T + "Tip.java  Kommentar Z. 4\n"
        + "beschrieben: 1 Dateien, 0 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 1 NICHT BESCHREIBBAR\n", out);
  }

  @Test
  void enumReasonsInTheirOrder() throws IOException {
    Files.writeString(root.resolve(T + "Gemischt.java"),
        "package org.example.t;\n\npublic enum Gemischt {\n  A(1),\n  B;\n\n  Gemischt() {}\n\n"
            + "  Gemischt(int x) {}\n}\n", UTF_8);
    Files.writeString(root.resolve(T + "Zwei.java"),
        "package org.example.t;\n\npublic enum Zwei {\n  A(1);\n\n  private final int x;\n\n"
            + "  Zwei(int x) {\n    this.x = x;\n  }\n\n  Zwei() {\n    this(0);\n  }\n}\n", UTF_8);
    Files.writeString(root.resolve(T + "Rumpf.java"),
        "package org.example.t;\n\npublic enum Rumpf {\n  // Kommentar\n  A,\n  B {\n  };\n}\n", UTF_8);
    run(files("Gemischt", "Zwei", "Rumpf"));
    assertEquals(
        "NICHT BESCHREIBBAR  " + T + "Gemischt.java  Enum: Argumente gemischt\n"
            + "NICHT BESCHREIBBAR  " + T + "Zwei.java  Enum: Konstruktoren\n"
            + "NICHT BESCHREIBBAR  " + T + "Rumpf.java  Enum: Rumpf an B\n"
            + "beschrieben: 3 Dateien, 0 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 3 NICHT BESCHREIBBAR\n",
        out);
  }

  @Test
  void nestedTypeWithOtherModifiersStartsTheLiteralRest() throws IOException {
    String text = "package org.example.t;\n\npublic final class Huelle {\n  private int a;\n\n"
        + "  record Innen(int x) {}\n\n  public int a() {\n    return a;\n  }\n}\n";
    Files.writeString(root.resolve(T + "Huelle.java"), text, UTF_8);
    run(files("Huelle"));
    assertEquals(0, code, out);
    String gen = Files.readString(ziel.resolve("001-Huelle/" + GEN + "org/example/t/Huelle.gen"), UTF_8);
    assertTrue(gen.contains("  a:int\n  methode\n  record Innen(int x) {}\n\n  public int a() {\n"), gen);
  }

  @Test
  void literalRestWithWrongIndentationIsNotDescribable() throws IOException {
    Files.writeString(root.resolve(T + "Text.java"),
        "package org.example.t;\n\npublic final class Text {\n  String s = \"\"\"\nlinks\"\"\";\n}\n", UTF_8);
    run(files("Text"));
    assertEquals("NICHT BESCHREIBBAR  " + T + "Text.java  Einrückung Z. 5\n"
        + "beschrieben: 1 Dateien, 0 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 1 NICHT BESCHREIBBAR\n", out);
  }

  @Test
  void syntaxErrorIsReportedWithItsLine() throws IOException {
    Files.writeString(root.resolve(T + "Kaputt.java"),
        "package org.example.t;\n\npublic class Kaputt {\n  int x =\n}\n", UTF_8);
    run(files("Kaputt"));
    assertTrue(out.startsWith("NICHT BESCHREIBBAR  " + T + "Kaputt.java  Syntax Z. 5\n"), out);
  }

  @Test
  void shortNameWithAnotherTargetIsNotDescribable() throws IOException {
    Files.writeString(root.resolve(T + "Lex.java"),
        "package org.example.t;\n\npublic final class Lex {\n  private Token t;\n}\n", UTF_8);
    run(files("Lex"));
    assertEquals("NICHT BESCHREIBBAR  " + T + "Lex.java  Kurzname Token\n"
        + "beschrieben: 1 Dateien, 0 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 1 NICHT BESCHREIBBAR\n", out);
  }

  @Test
  void memberInTheLiteralRestLeavesNoTypeLine() throws IOException {
    Files.writeString(root.resolve(T + "Platz.java"),
        "package org.example.t;\n\npublic final class Platz {\n  public record Innen(int x) {}\n\n"
            + "  private Token t;\n}\n", UTF_8);
    Files.writeString(root.resolve(T + "Stelle.java"),
        "package org.example.t;\n\npublic interface Stelle {\n  public record Innen(int x) {}\n\n"
            + "  Token T = null;\n}\n", UTF_8);
    run(files("Platz", "Stelle"));
    assertEquals("GLEICH  " + T + "Platz.java\n" + "GLEICH  " + T + "Stelle.java\n"
        + "beschrieben: 2 Dateien, 2 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 0 NICHT BESCHREIBBAR\n", out);
    // common/typen.gen kennt Token schon mit einem anderen Ziel; die Kopie bekommt keine neue typ-Zeile
    String alt = Files.readString(root.resolve(GEN + "common/typen.gen"), UTF_8);
    for(String unter : List.of("001-Platz", "002-Stelle")) {
      String typen = Files.readString(ziel.resolve(unter + "/" + GEN + "common/typen.gen"), UTF_8);
      assertEquals(alt.split("\ntyp Token ", -1).length, typen.split("\ntyp Token ", -1).length, typen);
      assertFalse(typen.contains("typ Token org.example.t.Token"), typen);
    }
    String gen = Files.readString(ziel.resolve("001-Platz/" + GEN + "org/example/t/Platz.gen"), UTF_8);
    assertTrue(gen.contains("  methode\n  private Token t;\n  ende\n"), gen);
  }

  @Test
  void nonPublicJavaLangClassGetsATypeLine() throws IOException {
    // 5.4 (Besitzer M5): java.lang zählt nur mit öffentlichen Klassen, wie im Generator; java.lang.Shutdown ist es
    // nicht, also gilt die Regel für Namen ohne Import
    Files.writeString(root.resolve(T + "Halt.java"),
        "package org.example.t;\n\npublic final class Halt {\n  private Shutdown s;\n}\n", UTF_8);
    run(files("Halt"));
    assertEquals("GLEICH  " + T + "Halt.java\n"
        + "beschrieben: 1 Dateien, 1 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 0 NICHT BESCHREIBBAR\n", out);
    String typen = Files.readString(ziel.resolve("001-Halt/" + GEN + "common/typen.gen"), UTF_8);
    assertTrue(typen.endsWith("\ntyp Shutdown org.example.t.Shutdown\n"), typen);
  }

  @Test
  void fullyQualifiedTypeGetsNoTypeLine() throws IOException {
    // 5.4 (Besitzer M4): erstes Glied klein → voll qualifiziert, keine typ-Zeile; die Typargumente zählen weiter
    Files.writeString(root.resolve(T + "Tafel.java"),
        "package org.example.t;\n\npublic final class Tafel {\n  private java.util.Map<String, Ding> m;\n}\n",
        UTF_8);
    run(files("Tafel"));
    assertEquals("GLEICH  " + T + "Tafel.java\n"
        + "beschrieben: 1 Dateien, 1 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 0 NICHT BESCHREIBBAR\n", out);
    String typen = Files.readString(ziel.resolve("001-Tafel/" + GEN + "common/typen.gen"), UTF_8);
    assertFalse(typen.contains("\ntyp java "), typen);
    assertTrue(typen.endsWith("\ntyp Ding org.example.t.Ding\n"), typen);
    String gen = Files.readString(ziel.resolve("001-Tafel/" + GEN + "org/example/t/Tafel.gen"), UTF_8);
    assertTrue(gen.contains("  m:java.util.Map<String, Ding>\n"), gen);
  }

  @Test
  void unreadableInputFileIsNotDescribable() throws IOException {
    // 5.5 (Besitzer M2): ein Ordner mit der Endung .java lässt sich auf jedem System nicht als Datei lesen
    Path ordner = Files.createDirectories(root.resolve(T + "Ordner.java"));
    try {
      Files.readString(ordner, UTF_8);
      assumeTrue(false, "Ordner als Datei lesbar");
    }
    catch(IOException e) {
      // erwartet
    }
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    code = BeschreibeCommand.run(root, ziel, List.of(T + "Ordner.java", T + "Punkt.java"),
        new PrintStream(bytes, true, UTF_8));
    String text = bytes.toString(UTF_8);
    String[] zeilen = text.split("\n");
    assertEquals(3, zeilen.length, text);
    assertTrue(zeilen[0].startsWith("NICHT BESCHREIBBAR  " + T + "Ordner.java  nicht lesbar: java."), text);
    assertEquals("GLEICH  " + T + "Punkt.java", zeilen[1]);
    assertEquals("beschrieben: 2 Dateien, 1 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 1 NICHT BESCHREIBBAR", zeilen[2]);
    assertEquals(1, code);
  }

  @Test
  void unreadableGeneratedFileIsNoWriteError() throws IOException {
    // 7 (Besitzer M2): FEHL <ziel> nur für Schreibfehler; die erzeugte Datei bleibt nach dem Schreiben gesperrt
    // (unter Windows sperrt FileChannel.lock auch das Lesen, sonst wird der Test übersprungen)
    List<FileChannel> sperren = new ArrayList<>();
    EditCommand.Store store = new EditCommand.Store() {
      @Override
      public Path writeTemp(Path target, byte[] content) throws IOException {
        return EditCommand.FILES.writeTemp(target, content);
      }

      @Override
      public void replace(Path temp, Path target) throws IOException {
        EditCommand.FILES.replace(temp, target);
        FileChannel c = FileChannel.open(target, StandardOpenOption.READ, StandardOpenOption.WRITE);
        sperren.add(c);
        c.lock();
      }
    };
    try {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      code = BeschreibeCommand.run(root, ziel, List.of(T + "Punkt.java", T + "Modul.java"),
          new PrintStream(bytes, true, UTF_8), store);
      Path erzeugt = ziel.resolve("001-Punkt/" + T + "Punkt.java");
      try {
        Files.readString(erzeugt, UTF_8);
        assumeTrue(false, "gesperrte Datei lesbar");
      }
      catch(IOException e) {
        // erwartet
      }
      String text = bytes.toString(UTF_8);
      String[] zeilen = text.split("\n");
      assertEquals(3, zeilen.length, text);
      assertTrue(zeilen[0].startsWith("NICHT BESCHREIBBAR  " + T + "Punkt.java  ippgen: java.io.IOException: "), text);
      assertTrue(zeilen[1].startsWith("NICHT BESCHREIBBAR  " + T + "Modul.java  ippgen: java.io.IOException: "), text);
      assertEquals("beschrieben: 2 Dateien, 0 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 2 NICHT BESCHREIBBAR", zeilen[2]);
      assertEquals(1, code);
    }
    finally {
      for(FileChannel c : sperren) {
        c.close();
      }
    }
  }

  @Test
  void unexpectedExceptionIsNotDescribableAndTheRunContinues() {
    // 5.5 (Besitzer M3): eine Laufzeitausnahme beim Erzeugen der ersten Datei, die zweite läuft normal
    EditCommand.Store store = new EditCommand.Store() {
      @Override
      public Path writeTemp(Path target, byte[] content) throws IOException {
        if(target.toString().contains("001-Punkt")) {
          throw new IllegalStateException("kaputt");
        }
        return EditCommand.FILES.writeTemp(target, content);
      }

      @Override
      public void replace(Path temp, Path target) throws IOException {
        EditCommand.FILES.replace(temp, target);
      }
    };
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    code = BeschreibeCommand.run(root, ziel, List.of(T + "Punkt.java", T + "Modul.java"),
        new PrintStream(bytes, true, UTF_8), store);
    assertEquals("NICHT BESCHREIBBAR  " + T + "Punkt.java  ippgen: java.lang.IllegalStateException: kaputt\n"
        + "GLEICH  " + T + "Modul.java\n"
        + "beschrieben: 2 Dateien, 1 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 1 NICHT BESCHREIBBAR\n",
        bytes.toString(UTF_8));
    assertEquals(1, code);
  }

  @Test
  void stackOverflowInTheToolIsNotDescribableAndTheRunContinues() throws IOException {
    // 5.5 (Besitzer M3): auch ein StackOverflowError im eigenen Code ergibt NICHT BESCHREIBBAR; der Lauf geht weiter
    String summe = "1" + "+1".repeat(8000);
    Files.writeString(root.resolve(T + "Tief.java"), "package org.example.t;\n\n/** Tief. */\n"
        + "public class Tief {\n  int x = " + summe + ";\n}\n", UTF_8);
    run(T + "Tief.java", T + "Modul.java");
    String[] zeilen = out.split("\n");
    assertEquals("NICHT BESCHREIBBAR  " + T + "Tief.java  ippgen: java.lang.StackOverflowError", zeilen[0], out);
    assertEquals("GLEICH  " + T + "Modul.java", zeilen[1]);
    assertEquals("beschrieben: 2 Dateien, 1 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 1 NICHT BESCHREIBBAR", zeilen[2]);
    assertEquals(1, code);
  }

  @Test
  void failedOwnWriteInTheSubfolderEndsTheRun() throws IOException {
    // 7: Ein Schreibfehler bei muster.gen, typen.gen oder der Beschreibung selbst ist kein NICHT BESCHREIBBAR.
    // Dort, wo der Unterordner src anzulegen wäre, liegt eine Datei (daher direkt über BeschreibeCommand: Main
    // verlangt ein leeres --ziel).
    Path unter = Files.createDirectories(ziel.resolve("001-Punkt"));
    Files.writeString(unter.resolve("src"), "Datei statt Ordner", UTF_8);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    code = BeschreibeCommand.run(root, ziel, List.of(T + "Punkt.java", T + "Modul.java"),
        new PrintStream(bytes, true, UTF_8));
    out = bytes.toString(UTF_8);
    assertTrue(out.startsWith("FEHL  " + ziel + "  nicht schreibbar: "), out);
    assertEquals(1, out.split("\n").length, out);
    assertFalse(out.contains("beschrieben:"), out);
    assertEquals(1, code);
  }

  @Test
  void failedWriteInTheSubfolderEndsTheRun() {
    EditCommand.Store kaputt = new EditCommand.Store() {
      @Override
      public Path writeTemp(Path target, byte[] content) throws IOException {
        throw new IOException("voll");
      }

      @Override
      public void replace(Path temp, Path target) {
      }
    };
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    code = BeschreibeCommand.run(root, ziel, List.of(T + "Punkt.java", T + "Modul.java"),
        new PrintStream(bytes, true, UTF_8), kaputt);
    assertEquals("FEHL  " + ziel + "  nicht schreibbar: java.io.IOException: voll\n", bytes.toString(UTF_8));
    assertEquals(1, code);
  }

  @Test
  void listFileStripsOnlyTheCarriageReturn() throws IOException {
    Path liste = tmp.resolve("liste.txt");
    Files.writeString(liste, T + "Punkt.java\r\n  # kein Kommentar\r\n", UTF_8);
    runRaw("beschreibe", "--root", root.toString(), "--ziel", ziel.toString(), "--liste", liste.toString());
    assertEquals("ARGUMENTE  keine Datei:   # kein Kommentar\n", out);
    assertEquals(2, code);

    Files.writeString(liste, T + "Punkt.java \n", UTF_8);
    runRaw("beschreibe", "--root", root.toString(), "--ziel", ziel.toString(), "--liste", liste.toString());
    assertEquals("ARGUMENTE  keine Datei: " + T + "Punkt.java \n", out);

    Files.writeString(liste, "   \n" + T + "Punkt.java\n", UTF_8);
    runRaw("beschreibe", "--root", root.toString(), "--ziel", ziel.toString(), "--liste", liste.toString());
    assertEquals("ARGUMENTE  keine Datei:    \n", out);
    assertFalse(Files.exists(ziel));
  }

  @Test
  void listFileSkipsCommentsBlankLinesAndDuplicates() throws IOException {
    Path liste = tmp.resolve("liste.txt");
    Files.writeString(liste, "# Kommentar\r\n\r\n" + T + "Punkt.java\r\n" + T + "Punkt.java\r\n", UTF_8);
    runRaw("beschreibe", "--root", root.toString(), "--ziel", ziel.toString(), "--liste", liste.toString());
    assertEquals("GLEICH  " + T + "Punkt.java\n"
        + "beschrieben: 1 Dateien, 1 GLEICH, 0 NUR FORMAT, 0 ABWEICHUNG, 0 NICHT BESCHREIBBAR\n", out);
    assertEquals(0, code);
  }

  @Test
  void nothingIsWrittenUnderRoot() throws IOException {
    Map<String, byte[]> vorher = snapshot();
    run(files("Punkt", "Modul", "Liste", "Meldung", "Farbe", "Op", "Zaehler", "Grenzen", "Form", "Erzeugt",
        "Leerzeile", "Paar", "package-info", "Funktion", "Ops"));
    Map<String, byte[]> nachher = snapshot();
    assertEquals(vorher.keySet(), nachher.keySet());
    for(String k : vorher.keySet()) {
      assertArrayEquals(vorher.get(k), nachher.get(k), k);
    }
  }

  @Test
  void argumentErrors() throws IOException {
    runRaw("beschreibe", "--root", root.toString(), T + "Punkt.java");
    assertEquals("ARGUMENTE  --ziel fehlt\n", out);
    assertEquals(2, code);

    runRaw("beschreibe", "--root", root.toString(), "--ziel", root.resolve("neu").toString(), T + "Punkt.java");
    assertEquals("ARGUMENTE  --ziel liegt unter --root: " + root.resolve("neu") + "\n", out);
    assertEquals(2, code);
    assertFalse(Files.exists(root.resolve("neu")));

    Files.createDirectories(tmp.resolve("voll"));
    Files.writeString(tmp.resolve("voll/x.txt"), "x", UTF_8);
    runRaw("beschreibe", "--root", root.toString(), "--ziel", tmp.resolve("voll").toString(), T + "Punkt.java");
    assertEquals("ARGUMENTE  --ziel ist kein leerer Ordner: " + tmp.resolve("voll") + "\n", out);

    Path liste = tmp.resolve("l.txt");
    Files.writeString(liste, T + "Punkt.java\n", UTF_8);
    run("--liste", liste.toString(), T + "Punkt.java");
    assertEquals("ARGUMENTE  --liste und Java-Dateien zusammen\n", out);

    run();
    assertEquals("ARGUMENTE  keine Java-Datei\n", out);

    run(T + "Fehlt.java");
    assertEquals("ARGUMENTE  keine Datei: " + T + "Fehlt.java\n", out);

    Files.writeString(root.resolve("notiz.txt"), "x", UTF_8);
    run("notiz.txt");
    assertEquals("ARGUMENTE  keine Java-Datei: notiz.txt\n", out);

    Files.writeString(tmp.resolve("Draussen.java"), "package a;\nclass Draussen {}\n", UTF_8);
    run(tmp.resolve("Draussen.java").toString());
    assertEquals("ARGUMENTE  nicht unter --root: " + tmp.resolve("Draussen.java") + "\n", out);

    run("--unbekannt");
    assertEquals("ARGUMENTE  unbekannte Option: --unbekannt\n", out);
    assertEquals(2, code);
    assertFalse(Files.exists(ziel));
  }

  @Test
  void relativeZielWithDotDotUnderRootIsRejected() throws IOException {
    // Prüft nur, wie ein relatives --ziel gegen den Arbeitsordner aufgelöst wird: ../neu liegt dort unter root.
    Path x = Files.createDirectories(root.resolve("x"));
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    code = Main.run(new String[] {"beschreibe", "--root", "..", "--ziel", "../neu", "../" + T + "Punkt.java"}, x,
        new ByteArrayInputStream(new byte[0]), new PrintStream(bytes, true, UTF_8));
    assertEquals("ARGUMENTE  --ziel liegt unter --root: ../neu\n", bytes.toString(UTF_8));
    assertEquals(2, code);
    assertFalse(Files.exists(root.resolve("neu")));
  }

  /**
   * Legt {@code link} als symbolischen Link auf {@code root} an; unter Windows ohne dieses Recht ersatzweise als
   * Junction. Geht beides nicht, wird der Test übersprungen.
   */
  private void verlinke(Path link) throws IOException, InterruptedException {
    try {
      Files.createSymbolicLink(link, root);
      return;
    }
    catch(IOException | UnsupportedOperationException e) {
      if(!System.getProperty("os.name").startsWith("Windows")) {
        assumeTrue(false, "symbolischer Link nicht erlaubt: " + e);
      }
    }
    Process p = new ProcessBuilder("cmd", "/c", "mklink", "/J", link.toString(), root.toString())
        .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
    assumeTrue(p.waitFor() == 0 && Files.isDirectory(link), "weder symbolischer Link noch Junction möglich");
  }

  @Test
  void zielUnderRootViaSymbolicLinkIsRejected() throws IOException, InterruptedException {
    Path link = tmp.resolve("link");
    verlinke(link);
    try {
      runRaw("beschreibe", "--root", root.toString(), "--ziel", link.resolve("neu").toString(), T + "Punkt.java");
      assertEquals("ARGUMENTE  --ziel liegt unter --root: " + link.resolve("neu") + "\n", out);
      assertEquals(2, code);
      assertFalse(Files.exists(root.resolve("neu")));

      Files.createDirectories(root.resolve("leer"));
      runRaw("beschreibe", "--root", root.toString(), "--ziel", link.resolve("leer").toString(), T + "Punkt.java");
      assertEquals("ARGUMENTE  --ziel liegt unter --root: " + link.resolve("leer") + "\n", out);
      assertEquals(2, code);
      try(Stream<Path> s = Files.list(root.resolve("leer"))) {
        assertEquals(0, s.count());
      }
    }
    finally {
      // nur den Link entfernen, nie das Ziel
      Files.delete(link);
    }
  }
}
