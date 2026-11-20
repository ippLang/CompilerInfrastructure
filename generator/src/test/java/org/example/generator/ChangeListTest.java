package org.example.generator;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.example.generator.ChangeList.Action;
import org.example.generator.ChangeList.Block;
import org.example.generator.ChangeList.Kind;
import org.example.generator.ChangeList.Replace;
import org.example.generator.ChangeList.SyntaxException;
import org.junit.jupiter.api.Test;

/** Tests für das Lesen einer Änderungsliste (Entwurf 4.1, 4.4 und die Syntax aus 4.10). */
class ChangeListTest {
  private static final String S = "<<<<<<< SEARCH\n";
  private static final String M = "=======\n";
  private static final String R = ">>>>>>> REPLACE\n";
  private static final String TB = "<<<<<<< TEXT\n";
  private static final String TE = ">>>>>>> TEXT\n";

  private static List<Block> parse(String list) throws SyntaxException {
    return ChangeList.parse(list.getBytes(UTF_8));
  }

  private static void syntax(String list, int line, String reason) {
    SyntaxException e = assertThrows(SyntaxException.class, () -> parse(list), list);
    assertEquals(line + "  " + reason, e.line() + "  " + e.reason(), list);
  }

  @Test
  void readsLfAndCrlf() throws SyntaxException {
    List<Block> blocks = parse("@ a.md\r\n<<<<<<< SEARCH\r\nx\r\ny\n=======\r\nz\r\n>>>>>>> REPLACE\r\n");
    assertEquals(1, blocks.size());
    assertEquals(new Replace("x\ny", "z"), blocks.get(0).body());
  }

  @Test
  void skipsBom() throws SyntaxException {
    assertEquals(1, ChangeList.parse(("\uFEFF@ a.md\n" + S + "x\n" + M + R).getBytes(UTF_8)).size());
  }

  @Test
  void rejectsLoneCr() {
    syntax("@ a.md\n# a\rb\n", 2, "einzelnes \\r");
    syntax("@ a.md\r", 1, "einzelnes \\r");
  }

  @Test
  void rejectsInvalidUtf8() {
    SyntaxException e = assertThrows(SyntaxException.class,
        () -> ChangeList.parse(new byte[] {'@', ' ', (byte) 0xC3, '('}));
    assertEquals("1  kein UTF-8", e.line() + "  " + e.reason());
  }

  @Test
  void acceptsEveryLineKind() throws SyntaxException {
    List<Block> blocks = parse("\n \t\n  # Kommentar\n@ a.md\numbruch 100\n" + S + "x\n" + M + R
        + "umbruch aus\nlösche\nersetze\n" + TB + "neu\n" + TE + "kopiere davor b.md zeilen 1-2\n");
    assertEquals(4, blocks.size());
    assertEquals(100, blocks.get(0).wrap());
    assertEquals(0, blocks.get(1).wrap());
    assertEquals(new Action(Kind.LOESCHE, null, null, null, List.of()), blocks.get(1).body());
    assertEquals(List.of("neu"), ((Action) blocks.get(2).body()).text());
    Action copy = (Action) blocks.get(3).body();
    assertEquals(Kind.KOPIERE, copy.kind());
    assertEquals(Kind.DAVOR, copy.placement());
    assertEquals("b.md zeilen 1-2", copy.targetText());
    assertEquals(new Address("b.md", new Address.Lines("1", "2")), copy.target());
  }

  @Test
  void readsAllActionLines() throws SyntaxException {
    String list = "@ a.md\nersetze\n" + TB + "x\n" + TE + "davor\n" + TB + "x\n" + TE + "danach\n" + TB + "x\n" + TE
        + "ans ende\n" + TB + "x\n" + TE + "lösche\nkopiere danach b.md\nkopiere ans ende b.md\n"
        + "verschiebe davor b.md\nverschiebe danach b.md\nverschiebe ans ende b.md\n";
    List<String> kinds = parse(list).stream()
        .map(b -> ((Action) b.body()).kind() + "/" + ((Action) b.body()).placement()).toList();
    assertEquals(List.of("ERSETZE/null", "DAVOR/null", "DANACH/null", "ANS_ENDE/null", "LOESCHE/null",
        "KOPIERE/DANACH", "KOPIERE/ANS_ENDE", "VERSCHIEBE/DAVOR", "VERSCHIEBE/DANACH", "VERSCHIEBE/ANS_ENDE"), kinds);
  }

  @Test
  void numbersBlocksAndKeepsAddressText() throws SyntaxException {
    List<Block> blocks = parse("@ a.md\n" + S + "x\n" + M + R + "@ spec 10.6 \"Use of\"\nlösche\n");
    assertEquals(List.of(1, 2), blocks.stream().map(Block::number).toList());
    assertEquals(List.of(2, 7), blocks.stream().map(Block::line).toList());
    assertEquals("spec 10.6 \"Use of\"", blocks.get(1).addressText());
  }

  @Test
  void keepsBlockTextUnevaluated() throws SyntaxException {
    Block block = parse("@ a.md\n" + S + " <<<<<<< SEARCH\n@ b\n" + M + "\\n \"x\"\n\n" + R).get(0);
    assertEquals(new Replace(" <<<<<<< SEARCH\n@ b", "\\n \"x\"\n"), block.body());
  }

  @Test
  void rejectsUnknownLines() {
    syntax("@ a.md\nfoo\n", 2, "unbekannte Zeile");
    syntax("umbruch 0\n", 1, "unbekannte Zeile");
    syntax("umbruch  5\n", 1, "unbekannte Zeile");
    syntax(" @ a.md\n", 1, "unbekannte Zeile");
    syntax("@a.md\n", 1, "unbekannte Zeile");
    syntax("@ a.md\n " + S, 2, "unbekannte Zeile");
    syntax("@ a.md\nkopiere davor\n", 2, "unbekannte Zeile");
    syntax("@ a.md\nlösche \n", 2, "unbekannte Zeile");
  }

  @Test
  void rejectsBlocksBeforeFirstAddress() {
    syntax(S + "x\n" + M + "y\n" + R, 1, "Block vor der ersten Adresszeile");
    syntax("# c\nlösche\n", 2, "Block vor der ersten Adresszeile");
    syntax("ersetze\n", 1, "Block vor der ersten Adresszeile");
    syntax("kopiere davor a.md x\n", 1, "Block vor der ersten Adresszeile");
  }

  @Test
  void rejectsInvalidAddressAndTarget() {
    syntax("@ a.md  zeilen 1-2\n", 1, "ungültige Adresszeile");
    syntax("@ \n", 1, "ungültige Adresszeile");
    syntax("@ a.md\nkopiere danach b.md zeilen x\n", 2, "ungültiges Ziel");
  }

  @Test
  void rejectsEmptySearchText() throws SyntaxException {
    syntax("@ a.md\n" + S + M + R, 3, "leerer Suchtext");
    syntax("@ a.md\n" + S + "\n" + M + R, 4, "leerer Suchtext");
    assertEquals(new Replace("\n", ""), parse("@ a.md\n" + S + "\n\n" + M + R).get(0).body());
    assertEquals(new Replace(" ", ""), parse("@ a.md\n" + S + " \n" + M + R).get(0).body());
  }

  @Test
  void rejectsMisplacedMarkers() {
    syntax("@ a.md\n" + S + "x\n" + S + M + R, 4, "Markierung an falscher Stelle");
    syntax("@ a.md\n" + S + "x\n" + M + "y\n" + M + R, 6, "Markierung an falscher Stelle");
    syntax("@ a.md\n" + S + "x\n" + R + M + R, 4, "Markierung an falscher Stelle");
    syntax("@ a.md\n" + S + "x\n" + TE + M + R, 4, "Markierung an falscher Stelle");
    syntax("@ a.md\nersetze\n" + TB + S + TE, 4, "Markierung an falscher Stelle");
  }

  @Test
  void rejectsUnclosedBlocks() {
    syntax("@ a.md\n" + S + "x\n" + M + "y\n", 2, "Block nicht abgeschlossen");
    syntax("@ a.md\ndavor\n" + TB + "x\n", 3, "Block nicht abgeschlossen");
  }

  @Test
  void requiresTextDirectlyAfterAction() {
    syntax("@ a.md\nersetze\n\n" + TB + "x\n" + TE, 2, "Text fehlt");
    syntax("@ a.md\nans ende\n", 2, "Text fehlt");
  }

  @Test
  void rejectsTextWithoutAction() {
    syntax("@ a.md\n" + TB + "x\n" + TE, 2, "Text ohne Aktion");
    syntax("@ a.md\nlösche\n" + TB + "x\n" + TE, 3, "Text ohne Aktion");
  }

  @Test
  void rejectsEmptyTextButAcceptsOneEmptyLine() throws SyntaxException {
    syntax("@ a.md\ndanach\n" + TB + TE, 4, "leerer Text");
    assertEquals(List.of(""), ((Action) parse("@ a.md\ndanach\n" + TB + "\n" + TE).get(0).body()).text());
  }

  @Test
  void reportsOnlyTheFirstError() {
    syntax("@ a.md\nfoo\n" + S + "x\n", 2, "unbekannte Zeile");
  }

  @Test
  void firstErrorIsTheSmallestLine() {
    syntax("@ a.md\n" + S + "x\n" + TB, 2, "Block nicht abgeschlossen");
    syntax("@ a.md\n" + S + "x\n" + S, 2, "Block nicht abgeschlossen");
    syntax("@ a.md\n" + S + M + "y\n", 2, "Block nicht abgeschlossen");
    syntax("@ a.md\n" + S + "x\ry\n" + M, 2, "Block nicht abgeschlossen");
    syntax("@ a.md\nersetze\n" + TB + S + "x\n", 3, "Block nicht abgeschlossen");
    syntax("@ a.md\n" + S + "x\ry\n" + M + R, 3, "einzelnes \\r");
    syntax("@ a.md\nersetze\n" + TB + "x\ry\n" + TE, 4, "einzelnes \\r");
    syntax("@ a.md\n" + S + M + M + R, 3, "leerer Suchtext");
    syntax("@ a.md\ndanach\n" + TB + S + TE, 4, "Markierung an falscher Stelle");
  }

  @Test
  void sameLineFollowsTheTableOrder() {
    syntax("@ a.md\n" + TB + "x\n", 2, "Text ohne Aktion");
    syntax("@ a.md\nlösche\n" + TB + "x\n", 3, "Text ohne Aktion");
    syntax("ersetze\n" + TB + "x\n", 1, "Block vor der ersten Adresszeile");
  }
}
