package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.example.generator.EditCommand.Failure;
import org.example.generator.Regions.Region;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests für die Bereiche aus Entwurf 4.3. */
class RegionsTest {
  private static final String SPEC = String.join("\n",
      "# Spec",                    // 1
      "## 10. Classes",            // 2
      "text",                      // 3
      "### 10.6 Static Members",   // 4
      "#### Foo",                  // 5
      "a",                         // 6
      "#### Foo bar",              // 7
      "- **unsafe_static** rule",  // 8
      "  more",                    // 9
      "",                          // 10
      "  still",                   // 11
      "- **other**",               // 12
      "### 10.60 Other",           // 13
      "### 10.6.1 Deep",           // 14
      "  ```java",                 // 15
      "## 11 Fake",                // 16
      "```",                       // 17
      "| **`Name`** | x |",        // 18
      "## 11 Next",                // 19
      "end") + "\n";               // 20

  private static final String QUESTIONS = String.join("\n",
      "## Offen",                  // 1
      "**F1 – Frage eins**",       // 2
      "text",                      // 3
      "- Teil 1 – a",              // 4
      "x",                         // 5
      "- Teil 2 – b",              // 6
      "y",                         // 7
      "**F12 – zwölf**",           // 8
      "z",                         // 9
      "## Danach",                 // 10
      "**F13 – x**") + "\n";       // 11

  private static final String PLAN = "| M0 | Lexer | offen |\ntext Lexer\n| M1 | Parser |\n| M2 | Lexer2 |\n";

  private static Region find(String text, String address) throws Failure {
    return Regions.find(new TextLines(text), Address.parse(address).form());
  }

  private static void lines(String text, String address, int first, int last) throws Failure {
    Region region = find(text, address);
    assertEquals(first + "-" + last, region.first() + "-" + region.last(), address);
  }

  private static void fails(String text, String address, String reason) {
    Failure failure = assertThrows(Failure.class, () -> find(text, address), address);
    assertEquals(reason, failure.reason(), address);
  }

  @Test
  void wholeFileAndLineRanges() throws Failure {
    lines("a\nb\nc\n", "f zeilen 2-3", 2, 3);
    lines("a\nb\nc\n", "f", 1, 3);
    lines("a\nb", "f", 1, 2);
    lines("", "f", 1, 0);
    assertEquals("(leere Datei)", find("", "f").lage());
    fails("a\nb\nc\n", "f zeilen 3-4", "Adresse nicht gefunden: zeilen 3-4");
    fails("a\nb\nc\n", "f zeilen 0-1", "Adresse nicht gefunden: zeilen 0-1");
    fails("a\nb\nc\n", "f zeilen 2-1", "Adresse nicht gefunden: zeilen 2-1");
    fails("a\n", "f zeilen 1-99999999999999999999", "Adresse nicht gefunden: zeilen 1-99999999999999999999");
  }

  @Test
  void sectionsByNumber() throws Failure {
    lines(SPEC, "spec 10", 2, 18);
    lines(SPEC, "spec 10.6", 4, 12);
    lines(SPEC, "spec 10.60", 13, 13);
    lines(SPEC, "spec 10.6.1", 14, 18);
    fails(SPEC, "spec 12", "Adresse nicht gefunden: Abschnitt 12");
    fails("## 10\n", "spec 10", "Adresse nicht gefunden: Abschnitt 10");
    fails("#### 10 x\n", "spec 10", "Adresse nicht gefunden: Abschnitt 10");
    lines("## 10.\n", "spec 10", 1, 1);
  }

  @Test
  void headingInCodeBlockIsIgnored() throws Failure {
    lines(SPEC, "spec 11", 19, 20);
    lines("## 1 A\n```\n## 2 B\n", "spec 1", 1, 3);
    fails("## 1 A\n```\n## 2 B\n", "spec 2", "Adresse nicht gefunden: Abschnitt 2");
  }

  @Test
  void namesExactBeforePrefix() throws Failure {
    lines(SPEC, "spec 10.6 foo", 5, 6);
    lines(SPEC, "spec 10.6 \"Foo b\"", 7, 12);
    fails(SPEC, "spec 10.6 fo", "Name mehrdeutig: Z. 5, 7");
    fails("## 1 A\n#### Foo bar\n#### Foo baz\n", "spec 1 Foo", "Name mehrdeutig: Z. 2, 3");
    fails(SPEC, "spec 10.6 nichts", "Adresse nicht gefunden: Name \"nichts\"");
  }

  @Test
  void namesInBulletsAndTables() throws Failure {
    lines(SPEC, "spec 10.6 unsafe", 8, 11);
    lines(SPEC, "spec 10.6 other", 12, 12);
    lines(SPEC, "spec 10 name", 18, 18);
    fails(SPEC, "spec 10.6 unsafe more", "Adresse nicht gefunden: Name \"more\"");
    lines("## 1 A\n  - **a**\n    x\n  y\n", "spec 1 a", 2, 3);
    lines("## 1 A\n- **a\n", "spec 1 a", 2, 2);
    lines("## 1 A\n    - **a**\n      x\n  \n      y\nz\n", "spec 1 a", 2, 5);
    lines("## 1 A\n  - **a**\n    x\n```\nnot\n```\n    y\n  - **b**\n", "spec 1 a", 2, 7);
  }

  @Test
  void headingsRankBeforeBulletsAndTables() throws Failure {
    lines("## 1 A\n- **Foo** x\n| Foo |\n#### Foo\ny\n", "spec 1 foo", 4, 5);
    lines("## 1 A\n| Foo |\n- **Foo** x\n", "spec 1 foo", 3, 3);
  }

  @Test
  void nestedHeadingsNeedHigherLevel() throws Failure {
    fails("## 1 A\n## 2 Foo\n", "spec 1 Foo", "Adresse nicht gefunden: Name \"Foo\"");
    lines("## 1 A\n- **b**\n  # Foo\n", "spec 1 b", 2, 3);
    lines("## 1 A\n#### B\n- **c**\n##### D\nx\n", "spec 1 b c", 3, 3);
    lines("## 1 A\n#### B\n- **c**\n##### D\nx\n", "spec 1 b \"D\"", 4, 5);
  }

  @Test
  void questionsAndParts() throws Failure {
    lines(QUESTIONS, "q F1", 2, 7);
    lines(QUESTIONS, "q F12", 8, 9);
    lines(QUESTIONS, "q F13", 11, 11);
    lines(QUESTIONS, "q F1 head", 2, 3);
    lines(QUESTIONS, "q F12 head", 8, 9);
    lines(QUESTIONS, "q F1 1", 4, 5);
    lines(QUESTIONS, "q F1 2", 6, 7);
    fails(QUESTIONS, "q F1 3", "Adresse nicht gefunden: Teil 3");
    fails(QUESTIONS, "q F2", "Adresse nicht gefunden: Frage F2");
    fails(QUESTIONS, "q F2 head", "Adresse nicht gefunden: Frage F2");
    String fenced = "**F1 – a**\n```\n**F2 – b**\n- Teil 1 – c\n## d\n```\n- Teil 1 – e\nx\n";
    lines(fenced, "q F1", 1, 8);
    lines(fenced, "q F1 head", 1, 6);
    lines(fenced, "q F1 1", 7, 8);
  }

  @Test
  void planLinesNeedNotBeAdjacent() throws Failure {
    Region region = find(PLAN, "plan Lexer");
    assertEquals(List.of(1, 4), region.planLines());
    assertEquals("(Plan-Zeilen 1, 4)", region.lage());
    assertEquals("(Z. 2–3)", find(PLAN, "plan zeilen 2-3").lage());
    fails(PLAN, "plan Nix", "Adresse nicht gefunden: Plan-Text \"Nix\"");
    fails("```\n| Lexer |\n```\n", "plan Lexer", "Adresse nicht gefunden: Plan-Text \"Lexer\"");
  }

  private static final String GEN = String.join("\n",
      "paket org.example.t",               // 1
      "",                                  // 2
      "muster eins",                       // 3
      "public int x;",                     // 4
      "ende",                              // 5
      "",                                  // 6
      "klasse Punkt \"P\"",                // 7
      "  x:int",                           // 8
      "",                                  // 9
      "  y:int",                           // 10
      "  doc",                             // 11
      "  Text",                            // 12
      "  ende",                            // 13
      "",                                  // 14
      "sealed Expr : eins",                // 15
      "  gemeinsam span:int",              // 16
      "  Binary left:Expr right:Expr",     // 17
      "  sealed Literal",                  // 18
      "    Int value:int",                 // 19
      "  Name id:String",                  // 20
      "enum Punkt",                        // 21
      "  A") + "\n";                       // 22

  private static Region gen(String name) throws Failure {
    return Regions.find(new TextLines(GEN), new Address.Gen(name));
  }

  @Test
  void genDeclarationWithIndentedBody() throws Failure {
    assertEquals(new Region(15, 20, null), gen("Expr"));
    assertEquals(new Region(21, 22, null), Regions.find(new TextLines(GEN.replace("klasse Punkt", "klasse Anders")),
        new Address.Gen("Punkt")));
  }

  @Test
  void genRecordInSealed() throws Failure {
    assertEquals(new Region(17, 17, null), gen("Expr.Binary"));
    assertEquals(new Region(18, 19, null), gen("Expr.Literal"));
    assertEquals(new Region(20, 20, null), gen("Expr.Name"));
  }

  @Test
  void genMusterUntilEnde() throws Failure {
    assertEquals(new Region(3, 5, null), gen("eins"));
  }

  @Test
  void genMissingOrAmbiguousFails() {
    assertEquals("Adresse nicht gefunden: gen Nix", assertThrows(Failure.class, () -> gen("Nix")).reason());
    assertEquals("Adresse mehrdeutig: Z. 7, 21", assertThrows(Failure.class, () -> gen("Punkt")).reason());
    assertEquals("Adresse nicht gefunden: gen Expr.Nix", assertThrows(Failure.class, () -> gen("Expr.Nix")).reason());
    assertEquals("Adresse nicht gefunden: gen eins.x", assertThrows(Failure.class, () -> gen("eins.x")).reason());
    assertEquals("Adresse nicht gefunden: gen Expr.span", assertThrows(Failure.class, () -> gen("Expr.span")).reason());
  }

  // ------------------------------------------------------------------------ Aufrufe von Vorlagen (11.6)

  private static final String GEN_PATH = Address.GEN_DIR + "/a.gen";

  @TempDir
  Path repo;

  private Region genAt(String text, String name) throws Failure, IOException {
    Path file = repo.resolve(GEN_PATH);
    Files.createDirectories(file.getParent());
    Files.writeString(file, text);
    return Regions.find(new TextLines(text), new Address.Gen(name), repo, GEN_PATH);
  }

  private static final String CALLS = String.join("\n",
      "vorlage rec(Name, felder…)",        // 1
      "  {{Name}} {{felder}}",             // 2
      "ende",                              // 3
      "sealed Statement",                  // 4
      "  gemeinsam x:int",                 // 5
      "  rec IfStmt a:int b:int",          // 6
      "  Other y:int",                     // 7
      "rec Outside q:int") + "\n";         // 8

  @Test
  void genVorlagenAufrufInSealedIstTreffer() throws Failure, IOException {
    assertEquals(new Region(6, 6, null), genAt(CALLS, "Statement.IfStmt"));
    assertEquals(new Region(7, 7, null), genAt(CALLS, "Statement.Other"));
  }

  @Test
  void genVorlagenAufrufAusserhalbVonSealedIstKeinTreffer() {
    assertEquals("Adresse nicht gefunden: gen Statement.Outside",
        assertThrows(Failure.class, () -> genAt(CALLS, "Statement.Outside")).reason());
  }

  @Test
  void genVorlageAusUseIstTreffer() throws Failure, IOException {
    Path other = repo.resolve(Address.GEN_DIR + "/b.gen");
    Files.createDirectories(other.getParent());
    Files.writeString(other, "vorlage rec(Name, felder…)\n  {{Name}} {{felder}}\nende\n");
    String text = "use b.gen\nsealed Statement\n  rec IfStmt a:int\n";
    assertEquals(new Region(3, 3, null), genAt(text, "Statement.IfStmt"));
  }

  @Test
  void genVorlageMitKlasseKopfZaehltAlsDeklaration() throws Failure, IOException {
    String text = "vorlage mk(Name)\n  klasse {{Name}}\nende\nmk Foo\n";
    assertEquals(new Region(4, 4, null), genAt(text, "Foo"));
  }

  @Test
  void genZeilenInVorlagenUndMusterRumpfZaehlenNicht() throws Failure, IOException {
    String text = String.join("\n",
        "vorlage v(N)",           // 1
        "  klasse Dup",           // 2
        "ende",                   // 3
        "muster M",               // 4
        "klasse Dup",             // 5
        "ende",                   // 6
        "doc",                    // 7
        "  klasse Dup",           // 8
        "ende",                   // 9
        "klasse Dup",             // 10
        "  methode",              // 11
        "  klasse Dup",           // 12
        "  ende") + "\n";         // 13
    assertEquals(new Region(10, 13, null), genAt(text, "Dup"));
    assertEquals(new Region(4, 6, null), genAt(text, "M"));
  }

  @Test
  void genKaputteVorlageIstKeinTrefferOhneAusnahme() {
    String text = "vorlage zwei(A, B)\n  klasse {{A}}\nende\nzwei X\n";
    assertEquals("Adresse nicht gefunden: gen X", assertThrows(Failure.class, () -> genAt(text, "X")).reason());
  }

  @Test
  void genVorlagenKopfTrifftMitNameVorDerKlammer() throws Failure, IOException {
    String text = "vorlage knoten(Name, felder…)\n  {{Name}} {{felder}}\nende\nklasse K\n";
    assertEquals(new Region(1, 3, null), genAt(text, "knoten"));
  }

  @Test
  void genObjektUndSchnittstelleTreffenMitNameVorDerSpitzenKlammer() throws Failure {
    String text = String.join("\n",
        "paket org.example.t",                    // 1
        "objekt LexerState<T extends Token>",     // 2
        "  x:int get",                            // 3
        "schnittstelle Typisiert<T> ist AstNode", // 4
        "  konstante X:int = 1",                  // 5
        "objekt Puffer") + "\n";                  // 6
    assertEquals(new Region(2, 3, null), Regions.find(new TextLines(text), new Address.Gen("LexerState")));
    assertEquals(new Region(4, 5, null), Regions.find(new TextLines(text), new Address.Gen("Typisiert")));
    assertEquals(new Region(6, 6, null), Regions.find(new TextLines(text), new Address.Gen("Puffer")));
  }
}
