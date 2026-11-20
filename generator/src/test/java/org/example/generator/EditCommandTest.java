package org.example.generator;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests für {@code ippgen edit} von der Liste bis zur geschriebenen Datei (Entwurf 3, 4.2 bis 4.10). */
class EditCommandTest {
  private static final String DOC = "# T\n## 1 Eins\n- **a** x\n- **b** y\n\n## 2 Zwei\nz\n";

  @TempDir
  Path dir;
  private Path root;
  private int code;
  private String out;

  @BeforeEach
  void createRoot() throws IOException {
    root = Files.createDirectories(dir.resolve("r"));
  }

  private void run(String list, String... options) {
    List<String> args = new ArrayList<>(List.of("edit", "--root", root.toString()));
    args.addAll(List.of(options));
    args.add("-");
    runArgs(list, args.toArray(String[]::new));
  }

  private void runArgs(String list, String... args) {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    code = Main.run(args, dir, new ByteArrayInputStream(list.getBytes(UTF_8)), new PrintStream(bytes, true, UTF_8));
    out = bytes.toString(UTF_8);
  }

  private void expect(int exit, String... lines) {
    assertEquals(String.join("\n", lines) + "\n", out);
    assertEquals(exit, code);
  }

  private void write(String name, String content) throws IOException {
    Path path = root.resolve(name);
    Files.createDirectories(path.getParent());
    Files.writeString(path, content, UTF_8);
  }

  private String read(String name) throws IOException {
    return Files.readString(root.resolve(name), UTF_8);
  }

  private static String block(String search, String replacement) {
    return "<<<<<<< SEARCH\n" + search + "\n=======\n" + (replacement.isEmpty() ? "" : replacement + "\n")
        + ">>>>>>> REPLACE\n";
  }

  private static String text(String action, String... lines) {
    return action + "\n<<<<<<< TEXT\n" + String.join("\n", lines) + "\n>>>>>>> TEXT\n";
  }

  @Test
  void replacesOnceAndWrites() throws IOException {
    write("a.md", "eins\nzwei\ndrei\n");
    run("@ a.md\n" + block("zwei", "ZWEI"));
    expect(0, "ok  1  a.md  Z. 2", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("eins\nZWEI\ndrei\n", read("a.md"));
  }

  @Test
  void searchTextMustOccurExactlyOnce() throws IOException {
    write("x.txt", "aXa\n");
    write("y.txt", "aaa\n");
    write("z.txt", "abc\n");
    write("v.txt", "aa\na\n");
    run("@ x.txt\n" + block("a", "b") + "@ y.txt\n" + block("aa", "b") + "@ z.txt\n" + block("bc", "d")
        + "@ v.txt\n" + block("a", "b"));
    expect(1, "FEHL  1  x.txt  Suchtext 2-mal im Bereich: Z. 1", "FEHL  2  y.txt  Suchtext 2-mal im Bereich: Z. 1",
        "ok  3  z.txt  Z. 1", "FEHL  4  v.txt  Suchtext 3-mal im Bereich: Z. 1, 2", "nichts geschrieben: 3 Fehler");
  }

  @Test
  void occurrenceMustLieInsideTheRegion() throws IOException {
    write("r.txt", "x\ny\nz\n");
    run("@ r.txt zeilen 1-1\n" + block("x\ny", "q"));
    expect(1, "FEHL  1  r.txt zeilen 1-1  Suchtext 0-mal im Bereich (Z. 1–1); nächste: Z. 1: x",
        "nichts geschrieben: 1 Fehler");
  }

  @Test
  void zeroMatchesNameTheNearestLine() throws IOException {
    write("h.txt", "alpha beta\ngamma\n" + "a".repeat(130) + "\n");
    run("@ h.txt\n" + block("gamma delta\nx", "x") + block("q", "x") + block("ab", "x") + block("aaz", "x"));
    expect(1, "FEHL  1  h.txt  Suchtext 0-mal im Bereich (Z. 1–3); nächste: Z. 2: gamma",
        "FEHL  2  h.txt  Suchtext 0-mal im Bereich (Z. 1–3)",
        "FEHL  3  h.txt  Suchtext 0-mal im Bereich (Z. 1–3); nächste: Z. 1: alpha beta",
        "FEHL  4  h.txt  Suchtext 0-mal im Bereich (Z. 1–3); nächste: Z. 3: " + "a".repeat(120),
        "nichts geschrieben: 4 Fehler");
  }

  @Test
  void oneFailedBlockWritesNothing() throws IOException {
    write("a.md", "a\n");
    write("b.md", "b\n");
    FileTime old = FileTime.fromMillis(1_000_000_000_000L);
    Files.setLastModifiedTime(root.resolve("a.md"), old);
    Files.setLastModifiedTime(root.resolve("b.md"), old);
    run("@ a.md\n" + block("a", "A") + "@ b.md\n" + block("nope", "x") + block("b", "B"));
    expect(1, "ok  1  a.md  Z. 1", "FEHL  2  b.md  Suchtext 0-mal im Bereich (Z. 1–1)", "ok  3  b.md  Z. 1",
        "nichts geschrieben: 1 Fehler");
    assertEquals("a\n", read("a.md"));
    assertEquals("b\n", read("b.md"));
    assertEquals(old, Files.getLastModifiedTime(root.resolve("a.md")));
    assertEquals(old, Files.getLastModifiedTime(root.resolve("b.md")));
  }

  @Test
  void laterBlocksSeeEarlierBlocks() throws IOException {
    write("o.txt", "x\n");
    write("l.txt", "a\nb\nc\n");
    run("@ o.txt\n" + block("x", "y") + block("y", "z") + "@ l.txt\n" + block("a", "a\nneu")
        + "@ l.txt zeilen 3-3\n" + block("b", "B"));
    expect(0, "ok  1  o.txt  Z. 1", "ok  2  o.txt  Z. 1", "ok  3  l.txt  Z. 1", "ok  4  l.txt zeilen 3-3  Z. 3",
        "geschrieben: 2 Dateien, 4 Blöcke");
    assertEquals("z\n", read("o.txt"));
    assertEquals("a\nneu\nB\nc\n", read("l.txt"));
  }

  @Test
  void keepsLineEndings() throws IOException {
    write("crlf.txt", "a\r\nb\r\n");
    write("lf.txt", "a\nb");
    run("@ crlf.txt\n" + block("a\nb", "a\nc") + "@ lf.txt\n" + block("a\nb", "x\ny"));
    expect(0, "ok  1  crlf.txt  Z. 1", "ok  2  lf.txt  Z. 1", "geschrieben: 2 Dateien, 2 Blöcke");
    assertEquals("a\r\nc\r\n", read("crlf.txt"));
    assertEquals("x\ny", read("lf.txt"));
  }

  @Test
  void rejectsMixedLineEndings() throws IOException {
    write("m.txt", "a\r\nb\n");
    write("c.txt", "a\rb\n");
    run("@ m.txt\n" + block("a", "b") + "@ c.txt\n" + block("a", "b"));
    expect(1, "FEHL  1  m.txt  gemischte Zeilenenden", "FEHL  2  c.txt  gemischte Zeilenenden",
        "nichts geschrieben: 2 Fehler");
  }

  @Test
  void keepsBomAndRejectsInvalidUtf8() throws IOException {
    Files.write(root.resolve("bom.txt"), new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF, 'x', '\n'});
    run("@ bom.txt\n" + block("x", "y"));
    expect(0, "ok  1  bom.txt  Z. 1", "geschrieben: 1 Dateien, 1 Blöcke");
    assertArrayEquals(new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF, 'y', '\n'},
        Files.readAllBytes(root.resolve("bom.txt")));
    Files.write(root.resolve("bad.txt"), new byte[] {(byte) 0xC3, '('});
    run("@ bad.txt\n" + block("x", "y") + block("y", "z"));
    expect(1, "FEHL  1  bad.txt  kein UTF-8", "FEHL  2  bad.txt  kein UTF-8", "nichts geschrieben: 2 Fehler");
  }

  @Test
  void endOfFileFollowsFromTheReplacements() throws IOException {
    write("e.txt", "x\ny");
    write("f.txt", "x\ny\n");
    write("g.txt", "x");
    write("h.txt", "x\ny");
    run("@ e.txt\n" + block("y", "") + "@ f.txt\n" + block("x\n", "") + "@ g.txt\n" + block("x", "")
        + "@ h.txt\n" + block("y", "y\n"));
    expect(0, "ok  1  e.txt  Z. 1", "ok  2  f.txt  Z. 1", "ok  3  g.txt  Z. 1", "ok  4  h.txt  Z. 2",
        "geschrieben: 4 Dateien, 4 Blöcke");
    assertEquals("x\n", read("e.txt"));
    assertEquals("y\n", read("f.txt"));
    assertEquals("", read("g.txt"));
    assertEquals("x\ny\n", read("h.txt"));
  }

  @Test
  void checksPaths() throws IOException {
    Files.writeString(dir.resolve("o.txt"), "o\n");
    Files.createDirectories(dir.resolve("other"));
    Files.writeString(dir.resolve("other/o.txt"), "o\n");
    Files.createDirectories(root.resolve("sub"));
    run("@ ../o.txt\n" + block("o", "p") + "@ ../../nichts\n" + block("o", "p") + "@ fehlt.txt\n" + block("o", "p")
        + "@ sub\n" + block("o", "p") + "@ \"" + dir.resolve("o.txt") + "\"\n" + block("o", "p")
        + "@ ../other/o.txt\n" + block("o", "p"));
    String outside = "Pfad außerhalb von --root und --allow";
    expect(1, "FEHL  1  ../o.txt  " + outside, "FEHL  2  ../../nichts  " + outside, "FEHL  3  fehlt.txt  Datei fehlt",
        "FEHL  4  sub  Datei fehlt", "FEHL  5  \"" + dir.resolve("o.txt") + "\"  " + outside,
        "FEHL  6  ../other/o.txt  " + outside, "nichts geschrieben: 6 Fehler");
    run("@ ../other/o.txt\n" + block("o", "p"), "--allow", "other");
    expect(0, "ok  1  ../other/o.txt  Z. 1", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("p\n", Files.readString(dir.resolve("other/o.txt")));
  }

  @Test
  void checksTheRealPath() throws IOException {
    Files.writeString(dir.resolve("o.txt"), "o\n");
    try {
      Files.createSymbolicLink(root.resolve("link.txt"), dir.resolve("o.txt"));
    }
    catch(IOException | UnsupportedOperationException e) {
      assumeTrue(false, "keine symbolischen Links möglich");
    }
    run("@ link.txt\n" + block("o", "p"));
    expect(1, "FEHL  1  link.txt  Pfad außerhalb von --root und --allow", "nichts geschrieben: 1 Fehler");
  }

  @Test
  void twoAddressesShareOneState() throws IOException {
    write("a.txt", "a\n");
    run("@ a.txt\n" + block("a", "b") + "@ sub/../a.txt\n" + block("b", "c"));
    expect(0, "ok  1  a.txt  Z. 1", "ok  2  sub/../a.txt  Z. 1", "geschrieben: 1 Dateien, 2 Blöcke");
    assertEquals("c\n", read("a.txt"));
  }

  @Test
  void resolvesShortNamesAndDotSlash() throws IOException {
    write(Address.SPEC, "## 1 A\nx\n");
    write("spec", "s\n");
    run("@ spec 1\n" + block("x", "y") + "@ ./spec\n" + block("s", "t"));
    expect(0, "ok  1  spec 1  Z. 2", "ok  2  ./spec  Z. 1", "geschrieben: 2 Dateien, 2 Blöcke");
    assertEquals("## 1 A\ny\n", read(Address.SPEC));
    assertEquals("t\n", read("spec"));
  }

  @Test
  void dryRunWritesNothing() throws IOException {
    write("a.txt", "a\n");
    run("@ a.txt\n" + block("a", "b"), "--dry-run");
    expect(0, "ok  1  a.txt  Z. 1", "geprüft: 1 Blöcke, nichts geschrieben (--dry-run)");
    run("@ a.txt\n" + block("q", "b"), "--dry-run");
    expect(1, "FEHL  1  a.txt  Suchtext 0-mal im Bereich (Z. 1–1)", "nichts geschrieben: 1 Fehler");
    assertEquals("a\n", read("a.txt"));
  }

  @Test
  void syntaxErrorChecksNoBlock() throws IOException {
    write("a.txt", "a\n");
    run("<<<<<<< SEARCH\nx\n=======\ny\n>>>>>>> REPLACE\n");
    expect(2, "SYNTAX  Z. 1  Block vor der ersten Adresszeile");
    run("@ a.txt\n" + block("a", "b") + "foo\n");
    expect(2, "SYNTAX  Z. 7  unbekannte Zeile");
    assertEquals("a\n", read("a.txt"));
  }

  @Test
  void rejectsWrongArguments() throws IOException {
    runArgs("");
    expect(2, "ARGUMENTE  Befehl fehlt");
    runArgs("", "run");
    expect(2, "ARGUMENTE  unbekannter Befehl: run");
    runArgs("", "edit");
    expect(2, "ARGUMENTE  Liste fehlt");
    runArgs("", "edit", "--root");
    expect(2, "ARGUMENTE  --root ohne Ordner");
    runArgs("", "edit", "--allow");
    expect(2, "ARGUMENTE  --allow ohne Ordner");
    runArgs("", "edit", "--root", "r", "--root", "r", "-");
    expect(2, "ARGUMENTE  --root mehrfach");
    runArgs("", "edit", "--x", "-");
    expect(2, "ARGUMENTE  unbekannte Option: --x");
    runArgs("", "edit", "-", "--dry-run");
    expect(2, "ARGUMENTE  Argument nach der Liste: --dry-run");
    runArgs("", "edit", "--allow", "nicht-da", "-");
    expect(2, "ARGUMENTE  kein Ordner: nicht-da");
    runArgs("", "edit", "fehlt.txt");
    expect(2, "ARGUMENTE  Liste nicht lesbar: fehlt.txt");
  }

  @Test
  void readsTheListFromAFile() throws IOException {
    write("a.txt", "a\n");
    Files.writeString(dir.resolve("liste.txt"), "@ a.txt\n" + block("a", "b"));
    runArgs("", "edit", "--root", "r", "liste.txt");
    expect(0, "ok  1  a.txt  Z. 1", "geschrieben: 1 Dateien, 1 Blöcke");
  }

  @Test
  void warnsAboutLongMarkdownLines() throws IOException {
    write("w.md", "a\n| t |\n");
    write("w.txt", "a\n");
    String smileys = "😀".repeat(121);
    run("@ w.md\n" + block("a", "a\n" + smileys) + block("| t |", "| " + "y".repeat(130) + " |")
        + "@ w.txt\n" + block("a", "x".repeat(130)));
    expect(0, "ok  1  w.md  Z. 1", "WARN  1  Z. 2  121 Zeichen (> 120)", "ok  2  w.md  Z. 3", "ok  3  w.txt  Z. 1",
        "geschrieben: 2 Dateien, 3 Blöcke");
  }

  @Test
  void reportsWriteErrorsBeforeAnyRename() throws Exception {
    write("a.txt", "a\n");
    write("b.txt", "b\n");
    Path b = root.resolve("b.txt").toRealPath();
    EditCommand.Store store = new EditCommand.Store() {
      @Override
      public Path writeTemp(Path target, byte[] content) throws IOException {
        if(target.equals(b)) {
          throw new IOException("kaputt");
        }
        return EditCommand.FILES.writeTemp(target, content);
      }

      @Override
      public void replace(Path temp, Path target) throws IOException {
        EditCommand.FILES.replace(temp, target);
      }
    };
    edit(store, "@ a.txt\n" + block("a", "A") + "@ b.txt\n" + block("b", "B"));
    expect(1, "ok  1  a.txt  Z. 1", "ok  2  b.txt  Z. 1", "SCHREIBEN  " + b + "  IOException: kaputt",
        "nichts geschrieben: 1 Fehler");
    assertEquals("a\n", read("a.txt"));
    assertEquals(List.of("a.txt", "b.txt"), fileNames());
  }

  @Test
  void reportsPartialWrites() throws Exception {
    write("a.txt", "a\n");
    write("b.txt", "b\n");
    Path b = root.resolve("b.txt").toRealPath();
    EditCommand.Store store = new EditCommand.Store() {
      @Override
      public Path writeTemp(Path target, byte[] content) throws IOException {
        return EditCommand.FILES.writeTemp(target, content);
      }

      @Override
      public void replace(Path temp, Path target) throws IOException {
        if(target.equals(b)) {
          throw new IOException("kaputt");
        }
        EditCommand.FILES.replace(temp, target);
      }
    };
    edit(store, "@ a.txt\n" + block("a", "A") + "@ b.txt\n" + block("b", "B"));
    expect(1, "ok  1  a.txt  Z. 1", "ok  2  b.txt  Z. 1", "SCHREIBEN  " + b + "  IOException: kaputt",
        "teilweise geschrieben: 1 von 2 Dateien");
    assertEquals("A\n", read("a.txt"));
    assertEquals("b\n", read("b.txt"));
    assertEquals(List.of("a.txt", "b.txt"), fileNames());
  }

  private void edit(EditCommand.Store store, String list) throws Exception {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    EditCommand command = new EditCommand(root, List.of(), false, new PrintStream(bytes, true, UTF_8), store);
    code = command.run(ChangeList.parse(list.getBytes(UTF_8)));
    out = bytes.toString(UTF_8);
  }

  private List<String> fileNames() throws IOException {
    try(Stream<Path> files = Files.list(root)) {
      return files.map(p -> p.getFileName().toString()).sorted().toList();
    }
  }

  @Test
  void replacesInsertsAndAppendsWholeLines() throws IOException {
    write(Address.SPEC, DOC);
    run("@ spec 1 a\n" + text("ersetze", "- **a** neu", "  mehr"));
    expect(0, "ok  1  spec 1 a  Z. 3", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("# T\n## 1 Eins\n- **a** neu\n  mehr\n- **b** y\n\n## 2 Zwei\nz\n", read(Address.SPEC));
    write(Address.SPEC, DOC);
    run("@ spec 1 b\n" + text("davor", "- **a2** q"));
    expect(0, "ok  1  spec 1 b  Z. 4", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("# T\n## 1 Eins\n- **a** x\n- **a2** q\n- **b** y\n\n## 2 Zwei\nz\n", read(Address.SPEC));
    write(Address.SPEC, DOC);
    run("@ spec 1 a\n" + text("danach", "", "q"));
    expect(0, "ok  1  spec 1 a  Z. 4", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("# T\n## 1 Eins\n- **a** x\n\nq\n- **b** y\n\n## 2 Zwei\nz\n", read(Address.SPEC));
  }

  @Test
  void appendsAtTheEndOfARegion() throws IOException {
    write(Address.SPEC, DOC);
    run("@ spec 1\n" + text("ans ende", "- **c** neu"));
    expect(0, "ok  1  spec 1  Z. 5", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("# T\n## 1 Eins\n- **a** x\n- **b** y\n- **c** neu\n\n## 2 Zwei\nz\n", read(Address.SPEC));
    write(Address.SPEC, DOC);
    run("@ spec zeilen 5-5\n" + text("ans ende", "neu"));
    expect(0, "ok  1  spec zeilen 5-5  Z. 5", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("# T\n## 1 Eins\n- **a** x\n- **b** y\nneu\n\n## 2 Zwei\nz\n", read(Address.SPEC));
  }

  @Test
  void insertsAfterALastLineWithoutBreak() throws IOException {
    write("n.txt", "a\nb");
    write("m.txt", "a\nb");
    run("@ n.txt zeilen 2-2\n" + text("danach", "c") + "@ m.txt zeilen 2-2\n" + text("ersetze", "c"));
    expect(0, "ok  1  n.txt zeilen 2-2  Z. 3", "ok  2  m.txt zeilen 2-2  Z. 2", "geschrieben: 2 Dateien, 2 Blöcke");
    assertEquals("a\nb\nc\n", read("n.txt"));
    assertEquals("a\nc\n", read("m.txt"));
  }

  @Test
  void deletesAndJoinsEmptyLines() throws IOException {
    write(Address.SPEC, DOC);
    write("b.txt", "a\n\nb\n\nc\n");
    write("c.txt", "a\n\nb\nc\n");
    write("d.txt", "a\nb\n\nc\n");
    run("@ spec 2\nlösche\n@ b.txt zeilen 3-3\nlösche\n@ c.txt zeilen 3-3\nlösche\n@ d.txt zeilen 2-2\nlösche\n");
    expect(0, "ok  1  spec 2  Z. 5", "ok  2  b.txt zeilen 3-3  Z. 3", "ok  3  c.txt zeilen 3-3  Z. 3",
        "ok  4  d.txt zeilen 2-2  Z. 2", "geschrieben: 4 Dateien, 4 Blöcke");
    assertEquals("# T\n## 1 Eins\n- **a** x\n- **b** y\n\n", read(Address.SPEC));
    assertEquals("a\n\nc\n", read("b.txt"));
    assertEquals("a\n\nc\n", read("c.txt"));
    assertEquals("a\n\nc\n", read("d.txt"));
  }

  @Test
  void addressCanPointToNothingAfterAnAction() throws IOException {
    write(Address.SPEC, DOC);
    run("@ spec 2\nlösche\nlösche\n");
    expect(1, "ok  1  spec 2  Z. 5", "FEHL  2  spec 2  Adresse nicht gefunden: Abschnitt 2",
        "nichts geschrieben: 1 Fehler");
  }

  @Test
  void copiesWithinAndBetweenFiles() throws IOException {
    write(Address.SPEC, DOC);
    run("@ spec 1 a\nkopiere davor spec 2\n");
    expect(0, "ok  1  spec 1 a  Z. 6  → spec 2", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("# T\n## 1 Eins\n- **a** x\n- **b** y\n\n- **a** x\n## 2 Zwei\nz\n", read(Address.SPEC));
    write(Address.SPEC, DOC);
    write("o.md", "# O\nx\n\n");
    run("@ spec 1 b\nkopiere ans ende o.md\n");
    expect(0, "ok  1  spec 1 b  Z. 3  → o.md", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("# O\nx\n- **b** y\n\n\n", read("o.md"));
    assertEquals(DOC, read(Address.SPEC));
  }

  @Test
  void movesWithinAndBetweenFiles() throws IOException {
    write(Address.SPEC, DOC);
    run("@ spec 1 a\nverschiebe danach spec 2\n");
    expect(0, "ok  1  spec 1 a  Z. 7  → spec 2", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("# T\n## 1 Eins\n- **b** y\n\n## 2 Zwei\nz\n- **a** x\n", read(Address.SPEC));
    write(Address.SPEC, DOC);
    run("@ spec 2\nverschiebe davor spec 1 a\n");
    expect(0, "ok  1  spec 2  Z. 3  → spec 1 a", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("# T\n## 1 Eins\n## 2 Zwei\nz\n- **a** x\n- **b** y\n\n", read(Address.SPEC));
    write(Address.SPEC, DOC);
    write("o.md", "# O\n");
    run("@ spec 2\nverschiebe ans ende o.md\n");
    expect(0, "ok  1  spec 2  Z. 2  → o.md", "geschrieben: 2 Dateien, 1 Blöcke");
    assertEquals("# T\n## 1 Eins\n- **a** x\n- **b** y\n\n", read(Address.SPEC));
    assertEquals("# O\n## 2 Zwei\nz\n", read("o.md"));
  }

  @Test
  void targetMustNotTouchTheRegion() throws IOException {
    write(Address.SPEC, DOC);
    run("@ spec 1 a\nkopiere davor spec 1 a\n@ spec zeilen 3-3\nkopiere danach spec zeilen 2-2\n"
        + "verschiebe danach spec zeilen 3-3\nkopiere danach spec zeilen 4-4\n");
    expect(1, "FEHL  1  spec 1 a  Ziel liegt im Bereich", "FEHL  2  spec zeilen 3-3  Ziel liegt im Bereich",
        "FEHL  3  spec zeilen 3-3  Ziel liegt im Bereich", "ok  4  spec zeilen 3-3  Z. 5  → spec zeilen 4-4",
        "nichts geschrieben: 3 Fehler");
  }

  @Test
  void reportsTargetErrors() throws IOException {
    write(Address.SPEC, DOC);
    write("A.java", "class A {\n  void f( {\n}\n");
    run("@ spec 1 a\nkopiere davor fehlt.md\nkopiere davor spec 9\nkopiere davor java A.java A\n"
        + "@ spec 8\nkopiere davor spec 9\n");
    expect(1, "FEHL  1  spec 1 a  Ziel: Datei fehlt", "FEHL  2  spec 1 a  Ziel: Adresse nicht gefunden: Abschnitt 9",
        "FEHL  3  spec 1 a  Ziel: Java nicht lesbar: Z. 2",
        "FEHL  4  spec 8  Adresse nicht gefunden: Abschnitt 8", "nichts geschrieben: 4 Fehler");
  }

  @Test
  void actionsNeedExactlyOnePlanLine() throws IOException {
    write(Address.PLAN, "| M0 | a |\n| M1 | b |\n| M0 | c |\n");
    run("@ plan M0\nlösche\n@ plan M1\nkopiere danach plan M0\nkopiere danach plan c\n");
    expect(1, "FEHL  1  plan M0  Aktion braucht genau eine Plan-Zeile: Z. 1, 3",
        "FEHL  2  plan M1  Ziel: Aktion braucht genau eine Plan-Zeile: Z. 1, 3", "ok  3  plan M1  Z. 4  → plan c",
        "nichts geschrieben: 2 Fehler");
  }

  @Test
  void searchesEachPlanLineOnItsOwn() throws IOException {
    write(Address.PLAN, "| M0 | a |\n| M1 | b |\n| M0 | c |\n");
    run("@ plan M0\n" + block("M0", "MX") + block("| a |\n| M1", "x") + block("c", "C"));
    expect(1, "FEHL  1  plan M0  Suchtext 2-mal im Bereich: Z. 1, 3",
        "FEHL  2  plan M0  Suchtext 0-mal im Bereich (Plan-Zeilen 1, 3); nächste: Z. 1: | M0 | a |",
        "ok  3  plan M0  Z. 3", "nichts geschrieben: 2 Fehler");
  }

  private static final String JAVA = String.join("\n", "package p;", "", "/** Typ J. */", "public class J {",
      "  int a;", "", "  /** Doc f. */", "  @Override", "  public String f() {", "    return \"f\";", "  }", "",
      "  void g() {", "  }", "}") + "\n";

  /** Die Zeilen von {@link #JAVA} ab 1, für erwartete Inhalte. */
  private static String javaLines(int from, int to) {
    return String.join("\n", List.of(JAVA.split("\n")).subList(from - 1, to)) + "\n";
  }

  @Test
  void replacesTheCoreAndDeletesTheFullRegion() throws IOException {
    write("J.java", JAVA);
    run("@ java J.java J#f\n" + text("ersetze", "  String f() {", "  }"));
    expect(0, "ok  1  java J.java J#f  Z. 8", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals(javaLines(1, 7) + "  String f() {\n  }\n" + javaLines(12, 15), read("J.java"));
    write("J.java", JAVA);
    run("@ java J.java J#f\nlösche\n");
    expect(0, "ok  1  java J.java J#f  Z. 7", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals(javaLines(1, 6) + javaLines(13, 15), read("J.java"));
  }

  @Test
  void insertsAroundJavaMembersAndAtTheEndOfATypes() throws IOException {
    write("J.java", JAVA);
    run("@ java J.java J#f\n" + text("davor", "  int b;") + "@ java J.java J#a\n" + text("danach", "  int c;")
        + "@ java J.java J\n" + text("ans ende", "  void h() {}"));
    expect(0, "ok  1  java J.java J#f  Z. 7", "ok  2  java J.java J#a  Z. 6", "ok  3  java J.java J  Z. 17",
        "geschrieben: 1 Dateien, 3 Blöcke");
    assertEquals(javaLines(1, 5) + "  int c;\n" + javaLines(6, 6) + "  int b;\n" + javaLines(7, 14)
        + "  void h() {}\n}\n", read("J.java"));
  }

  @Test
  void appendsOnlyToJavaTypesWithAClosingBraceOfTheirOwn() throws IOException {
    write("J.java", JAVA);
    write("P.java", "record P(int x) {}\n");
    run("@ java J.java J#f\n" + text("ans ende", "x") + "@ java P.java P\n" + text("ans ende", "x")
        + "@ java J.java J#g\nkopiere ans ende java J.java J#f\nkopiere davor java J.java X\n");
    expect(1, "FEHL  1  java J.java J#f  ans ende nur für Java-Typen",
        "FEHL  2  java P.java P  ans ende: schließende Klammer nicht allein auf ihrer Zeile",
        "FEHL  3  java J.java J#g  Ziel: ans ende nur für Java-Typen",
        "FEHL  4  java J.java J#g  Ziel: Adresse nicht gefunden: Typ X", "nichts geschrieben: 4 Fehler");
  }

  @Test
  void searchesInsideAJavaMemberWithItsJavadoc() throws IOException {
    write("J.java", JAVA);
    write("Bad.java", "class Bad {\n  void f( {\n}\n");
    run("@ java J.java J#g\n" + block("{", "{ // g") + "@ java J.java J#f\n" + block("Doc f.", "Doc F.")
        + "@ java Bad.java Bad\nlösche\n");
    expect(1, "ok  1  java J.java J#g  Z. 13", "ok  2  java J.java J#f  Z. 7",
        "FEHL  3  java Bad.java Bad  Java nicht lesbar: Z. 2", "nichts geschrieben: 1 Fehler");
  }

  @Test
  void copiesAndMovesJavaMembers() throws IOException {
    write("J.java", JAVA);
    write("K.java", "class K {\n}\n");
    run("@ java J.java J#g\nkopiere davor java J.java J#f\n");
    expect(0, "ok  1  java J.java J#g  Z. 7  → java J.java J#f", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals(javaLines(1, 6) + javaLines(13, 14) + javaLines(7, 15), read("J.java"));
    write("J.java", JAVA);
    run("@ java J.java J#f\nverschiebe ans ende java K.java K\n");
    expect(0, "ok  1  java J.java J#f  Z. 2  → java K.java K", "geschrieben: 2 Dateien, 1 Blöcke");
    assertEquals(javaLines(1, 6) + javaLines(13, 15), read("J.java"));
    assertEquals("class K {\n" + javaLines(7, 11) + "}\n", read("K.java"));
  }

  @Test
  void wrapsChangedParagraphsInMarkdown() throws IOException {
    write("a.md", "aaa bbb\nddd\n\nlang lang lang\n");
    write("e.md", "aaa bbb\nccc\nddd eee\n");
    write("m.md", "x\nyy zz\n");
    write("l.md", "a\nb\nc\n");
    run("umbruch 7\n@ a.md\n" + block("bbb", "bbb ccc") + "umbruch 11\n@ e.md\n" + block("ccc\n", "")
        + "umbruch 80\n@ m.md\n" + block("yy", "yy") + "@ l.md zeilen 2-2\nlösche\n");
    expect(0, "ok  1  a.md  Z. 1", "ok  2  e.md  Z. 1", "ok  3  m.md  Z. 1", "ok  4  l.md zeilen 2-2  Z. 1",
        "geschrieben: 4 Dateien, 4 Blöcke");
    assertEquals("aaa bbb\nccc ddd\n\nlang lang lang\n", read("a.md"));
    assertEquals("aaa bbb ddd\neee\n", read("e.md"));
    assertEquals("x yy zz\n", read("m.md"));
    assertEquals("a c\n", read("l.md"));
  }

  @Test
  void doesNotWrapOtherFiles() throws IOException {
    write("a.txt", "aaa bbb\n");
    write("b.md", "");
    run("umbruch 7\n@ a.txt\n" + block("bbb", "bbb ccc") + "@ a.txt zeilen 1-1\nkopiere ans ende b.md\n"
        + "umbruch aus\n@ a.txt\n" + block("ccc", "ccc ddd"));
    expect(0, "ok  1  a.txt  Z. 1  (kein Umbruch: keine .md-Datei)", "ok  2  a.txt zeilen 1-1  Z. 1  → b.md",
        "ok  3  a.txt  Z. 1", "geschrieben: 2 Dateien, 3 Blöcke");
    assertEquals("aaa bbb ccc ddd\n", read("a.txt"));
    assertEquals("aaa bbb\nccc\n", read("b.md"));
    write("c.md", "aaa\n");
    run("umbruch 7\n@ c.md\nkopiere ans ende a.txt\n");
    expect(0, "ok  1  c.md  Z. 2  → a.txt  (kein Umbruch: keine .md-Datei)", "geschrieben: 1 Dateien, 1 Blöcke");
  }

  @Test
  void warnsAboutParagraphsThatCannotBeWrapped() throws IOException {
    write("w.md", "x\n");
    write("v.md", "short\n");
    run("umbruch 4\n@ w.md\n" + block("x", "a".repeat(130) + " - c") + "umbruch 120\n@ v.md\n"
        + block("short", "short " + "b".repeat(125)));
    expect(0, "ok  1  w.md  Z. 1", "WARN  1  Z. 1  134 Zeichen (> 120)",
        "WARN  1  Z. 1  Absatz nicht umbrochen (Markdown-Struktur)", "ok  2  v.md  Z. 1",
        "WARN  2  Z. 2  125 Zeichen (> 120)", "geschrieben: 2 Dateien, 2 Blöcke");
    assertEquals("short\n" + "b".repeat(125) + "\n", read("v.md"));
  }

  @Test
  void warnsAboutLinesInTheTargetFile() throws IOException {
    write("w.txt", "x".repeat(130) + "\n");
    write("o.md", "# O\n");
    run("@ w.txt\nkopiere ans ende o.md\n");
    expect(0, "ok  1  w.txt  Z. 2  → o.md", "WARN  1  Z. 2  130 Zeichen (> 120)  in o.md",
        "geschrieben: 1 Dateien, 1 Blöcke");
  }

  @Test
  void warnsAboutTheAddressFileFirstAndOmitsInForTheSameFile() throws IOException {
    write("a.md", "s\n" + "x".repeat(130) + "\n" + "y".repeat(125) + "\n");
    write("b.md", "");
    write("c.md", "z".repeat(130) + "\nq\n");
    run("@ a.md zeilen 2-2\nverschiebe ans ende b.md\n@ c.md zeilen 1-1\nkopiere ans ende c.md zeilen 2-2\n");
    expect(0, "ok  1  a.md zeilen 2-2  Z. 1  → b.md", "WARN  1  Z. 2  125 Zeichen (> 120)",
        "WARN  1  Z. 1  130 Zeichen (> 120)  in b.md", "ok  2  c.md zeilen 1-1  Z. 3  → c.md zeilen 2-2",
        "WARN  2  Z. 3  130 Zeichen (> 120)", "geschrieben: 3 Dateien, 2 Blöcke");
  }

  @Test
  void emptyFileHasItsOwnLage() throws IOException {
    write("e.txt", "");
    run("@ e.txt\n" + block("x", "y"));
    expect(1, "FEHL  1  e.txt  Suchtext 0-mal im Bereich (leere Datei)", "nichts geschrieben: 1 Fehler");
  }

  @Test
  void crlfWithALoneCrIsMixedAndBomStaysWithCrlf() throws IOException {
    write("p.txt", "a\r\nb\rc\r\n");
    write("q.txt", "a\r");
    run("@ p.txt\n" + block("a", "b") + "@ q.txt\n" + block("a", "b"));
    expect(1, "FEHL  1  p.txt  gemischte Zeilenenden", "FEHL  2  q.txt  gemischte Zeilenenden",
        "nichts geschrieben: 2 Fehler");
    Files.write(root.resolve("bom.txt"), new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF, 'x', '\r', '\n'});
    run("@ bom.txt\n" + block("x", "y\nz"));
    expect(0, "ok  1  bom.txt  Z. 1", "geschrieben: 1 Dateien, 1 Blöcke");
    assertArrayEquals(new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF, 'y', '\r', '\n', 'z', '\r', '\n'},
        Files.readAllBytes(root.resolve("bom.txt")));
  }

  @Test
  void reportsUnreadableFiles() throws IOException {
    write("u.txt", "u\n");
    Path file = root.resolve("u.txt");
    assumeTrue(Files.getFileAttributeView(file, PosixFileAttributeView.class) != null, "kein POSIX");
    Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("---------"));
    assumeTrue(!Files.isReadable(file), "Datei bleibt lesbar (z.B. als root)");
    run("@ u.txt\n" + block("u", "v"));
    expect(1, "FEHL  1  u.txt  Datei nicht lesbar", "nichts geschrieben: 1 Fehler");
  }

  @Test
  void keepsPosixPermissions() throws IOException {
    write("x.sh", "a\n");
    Path file = root.resolve("x.sh");
    assumeTrue(Files.getFileAttributeView(file, PosixFileAttributeView.class) != null, "kein POSIX");
    Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rwxr-x---"));
    run("@ x.sh\n" + block("a", "b"));
    expect(0, "ok  1  x.sh  Z. 1", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("rwxr-x---", PosixFilePermissions.toString(Files.getPosixFilePermissions(file)));
  }

  @Test
  void linesOfSpacesAndTabsAreEmpty() throws IOException {
    write("d.txt", "a\n  \nb\n\t\nc\n");
    write("e.txt", "a\n \n\t\nb\n");
    write("f.txt", "a\n \n\t\n");
    run("@ d.txt zeilen 3-3\nlösche\n@ e.txt zeilen 1-3\n" + text("ans ende", "x") + "@ f.txt zeilen 2-3\n"
        + text("ans ende", "x"));
    expect(0, "ok  1  d.txt zeilen 3-3  Z. 3", "ok  2  e.txt zeilen 1-3  Z. 2", "ok  3  f.txt zeilen 2-3  Z. 2",
        "geschrieben: 3 Dateien, 3 Blöcke");
    assertEquals("a\n  \nc\n", read("d.txt"));
    assertEquals("a\nx\n \n\t\nb\n", read("e.txt"));
    assertEquals("a\nx\n \n\t\n", read("f.txt"));
  }

  @Test
  void moveJoinsEmptyLinesWithinAndBetweenFiles() throws IOException {
    write("m.txt", "a\n\nX\n\nb\nc\n");
    write("s.txt", "a\n\nX\n \nb\n");
    write("t.txt", "t\n");
    run("@ m.txt zeilen 3-3\nverschiebe ans ende m.txt zeilen 6-6\n@ s.txt zeilen 3-3\nverschiebe ans ende t.txt\n");
    expect(0, "ok  1  m.txt zeilen 3-3  Z. 5  → m.txt zeilen 6-6", "ok  2  s.txt zeilen 3-3  Z. 2  → t.txt",
        "geschrieben: 3 Dateien, 2 Blöcke");
    assertEquals("a\n\nb\nc\nX\n", read("m.txt"));
    assertEquals("a\n\nb\n", read("s.txt"));
    assertEquals("t\nX\n", read("t.txt"));
  }

  @Test
  void targetInsideOrAtTheEndOfTheRegion() throws IOException {
    write(Address.SPEC, DOC);
    run("@ spec 1\nkopiere davor spec 1 b\n@ spec 1 a\nkopiere davor spec 1 b\n");
    expect(1, "FEHL  1  spec 1  Ziel liegt im Bereich", "FEHL  2  spec 1 a  Ziel liegt im Bereich",
        "nichts geschrieben: 2 Fehler");
  }

  @Test
  void javaTargetMustNotShareALine() throws IOException {
    write(Address.SPEC, DOC);
    write("S.java", "class S {\n  int a; int b;\n}\n");
    run("@ spec 1 a\nkopiere davor java S.java S#a\n");
    expect(1, "FEHL  1  spec 1 a  Ziel: Deklaration teilt eine Zeile mit anderem Code", "nichts geschrieben: 1 Fehler");
  }

  @Test
  void moveFromTxtToMdWrapsTheTargetAndNamesTheTxtFile() throws IOException {
    write("s.txt", "aaa\n");
    write("d.md", "x\n");
    run("umbruch 80\n@ s.txt\nverschiebe ans ende d.md\n");
    expect(0, "ok  1  s.txt  Z. 1  → d.md  (kein Umbruch: keine .md-Datei)", "geschrieben: 2 Dateien, 1 Blöcke");
    assertEquals("", read("s.txt"));
    assertEquals("x aaa\n", read("d.md"));
  }

  @Test
  void movesAJavaMemberWithinTheSameFile() throws IOException {
    write("J.java", JAVA);
    run("@ java J.java J#g\nverschiebe davor java J.java J#f\n");
    expect(0, "ok  1  java J.java J#g  Z. 7  → java J.java J#f", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals(javaLines(1, 6) + javaLines(13, 14) + javaLines(7, 12) + javaLines(15, 15), read("J.java"));
  }

  @Test
  void appendsNotBeforeASemicolonBrace() throws IOException {
    write("E.java", "enum E {\n  A\n;}\n");
    run("@ java E.java E\n" + text("ans ende", "x"));
    expect(1, "FEHL  1  java E.java E  ans ende: schließende Klammer nicht allein auf ihrer Zeile",
        "nichts geschrieben: 1 Fehler");
  }

  @Test
  void indentedTableRowsGetNoLengthWarning() throws IOException {
    write("t.md", "a\nb\n");
    run("@ t.md\n" + block("a", "  | " + "y".repeat(130) + " |") + block("b", "\t|" + "z".repeat(130)));
    expect(0, "ok  1  t.md  Z. 1", "ok  2  t.md  Z. 2", "geschrieben: 1 Dateien, 2 Blöcke");
  }

  @Test
  void removedSpaceAtTheEndOfAParagraphReportsItsLastLine() throws IOException {
    write("w.md", "aaa bbb ccc\n\nz\n");
    run("umbruch 7\n@ w.md\n" + block("ccc\n\nz", "ccc \n\nz"));
    expect(0, "ok  1  w.md  Z. 2", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("aaa bbb\nccc\n\nz\n", read("w.md"));
  }

  @Test
  void unrealFolderIsNamedByItsIndex() {
    EditCommand.NoFolder e = assertThrows(EditCommand.NoFolder.class, () -> new EditCommand(root,
        List.of(dir.resolve("fehlt")), false, new PrintStream(new ByteArrayOutputStream(), true, UTF_8), null));
    assertEquals(1, e.index());
  }

  @Test
  void javaAddressWithoutJdkFails() throws Exception {
    write("J.java", JAVA);
    write("a.md", "a\n");
    Path list = dir.resolve("l.txt");
    Files.writeString(list, "@ java J.java J#f\nlösche\n@ a.md\nkopiere ans ende java J.java J\n@ a.md\n"
        + block("a", "b"), UTF_8);
    String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
    String classes = Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
    Process process = new ProcessBuilder(java, "--limit-modules", "java.base", "-cp", classes,
        "org.example.generator.Main", "edit", "--root", root.toString(), "--dry-run", list.toString())
        .directory(dir.toFile()).redirectErrorStream(true).start();
    String output = new String(process.getInputStream().readAllBytes(), UTF_8);
    assertEquals(1, process.waitFor(), output);
    assertEquals("FEHL  1  java J.java J#f  kein JDK: Modul jdk.compiler fehlt\n"
        + "FEHL  2  a.md  Ziel: kein JDK: Modul jdk.compiler fehlt\nok  3  a.md  Z. 1\nnichts geschrieben: 2 Fehler\n",
        output);
  }

  @Test
  void genAddressSelectsDeclaration() throws IOException {
    write("src/main/resources/generatorFiles/a.gen", "paket x\n\nklasse A\n  a:int\nklasse B\n  b:int\n");
    run("@ gen a.gen A\n" + block("a:int", "a:long"));
    expect(0, "ok  1  gen a.gen A  Z. 4", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("paket x\n\nklasse A\n  a:long\nklasse B\n  b:int\n",
        read("src/main/resources/generatorFiles/a.gen"));
    run("@ gen a.gen Nix\n" + block("b:int", "c"));
    expect(1, "FEHL  1  gen a.gen Nix  Adresse nicht gefunden: gen Nix",
        "nichts geschrieben: 1 Fehler");
  }

  @Test
  void genAddressSelectsTemplateCallInSealed() throws IOException {
    write("src/main/resources/generatorFiles/a.gen", "vorlage rec(Name, felder…)\n  {{Name}} {{felder}}\nende\n"
        + "sealed Statement\n  rec IfStmt a:int\n  Other y:int\n");
    run("@ gen a.gen Statement.IfStmt\n" + block("a:int", "a:long"));
    expect(0, "ok  1  gen a.gen Statement.IfStmt  Z. 5", "geschrieben: 1 Dateien, 1 Blöcke");
    assertEquals("vorlage rec(Name, felder…)\n  {{Name}} {{felder}}\nende\nsealed Statement\n"
        + "  rec IfStmt a:long\n  Other y:int\n", read("src/main/resources/generatorFiles/a.gen"));
  }
}
