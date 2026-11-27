package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.example.generator.GenModel.Decl;
import org.example.generator.GenModel.DruckerDecl;
import org.example.generator.GenModel.EnumDecl;
import org.example.generator.GenModel.Feld;
import org.example.generator.GenModel.KlasseDecl;
import org.example.generator.GenModel.Project;
import org.example.generator.GenModel.RecordDecl;
import org.example.generator.GenModel.SealedDecl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests für den Leser der Beschreibungen (Entwurf Stufe 2, Abschnitt 5). */
class GenReaderTest {
  @TempDir Path dir;

  private void gen(String rel, String text) throws IOException {
    Path p = dir.resolve(rel);
    Files.createDirectories(p.getParent());
    Files.write(p, text.getBytes(StandardCharsets.UTF_8));
  }

  private Project read() throws GenException {
    return GenReader.read(dir);
  }

  private Project read(String text) throws IOException, GenException {
    gen("a.gen", text);
    return read();
  }

  private List<String> errors(String text) throws IOException {
    gen("a.gen", text);
    return errors();
  }

  private List<String> errors() {
    return assertThrows(GenException.class, this::read).fehler();
  }

  private static void assertHas(List<String> errors, String prefix) {
    assertTrue(errors.stream().anyMatch(e -> e.startsWith(prefix)), "erwartet: " + prefix + " in " + errors);
  }

  private static KlasseDecl klasse(Decl d) {
    return (KlasseDecl) d;
  }

  // ---- Zeilenarten (5.2 bis 5.4) ----

  @Test
  void klasseWithAllHeadParts() throws Exception {
    Project p =
        read(
            """
            muster wert
            x
            ende
            muster with
            y
            ende
            satz wertobjekt = wert with
            recherche r1
              https://example.org/a "Titel A"
              https://example.org/b "Titel B"
            typ Path java.nio.file.Path
            paket org.example.t
            klasse Opt form untereinander ist Comparable<Opt>, Runnable : wertobjekt wert "Kopf"
              pfade:Path* "Die Pfade"
              name:String? = "x" "Der Name"
              n:int = 3 prüfe 1..10
              m:int prüfe ..5
              k:int prüfe -2..
              plain:Path
              recherche r1
              import java.util.Objects
            """);
    KlasseDecl k = klasse(p.decls().get(0));
    assertEquals("a.gen", k.datei());
    assertEquals(13, k.zeile());
    assertEquals("org.example.t", k.paket());
    assertEquals("Opt", k.name());
    assertEquals("untereinander", k.form());
    assertEquals(List.of("Comparable<Opt>", "Runnable"), k.ist());
    assertEquals(List.of("wert", "with", "wert"), k.muster());
    assertEquals("Kopf", k.doc().kurz());
    assertNull(k.doc().zeilen());
    assertEquals(List.of("java.util.Objects"), k.importe());
    assertEquals(1, k.recherche().size());
    assertEquals("r1", k.recherche().get(0).name());
    assertEquals("Titel B", k.recherche().get(0).links().get(1).titel());
    assertEquals("https://example.org/a", k.recherche().get(0).links().get(0).url());

    Feld pfade = k.felder().get(0);
    assertEquals(new Feld("pfade", "Path", true, false, null, null, null, "Die Pfade"), pfade);
    assertEquals(new Feld("name", "String", false, true, "\"x\"", null, null, "Der Name"), k.felder().get(1));
    assertEquals(new Feld("n", "int", false, false, "3", 1, 10, null), k.felder().get(2));
    assertEquals(new Feld("m", "int", false, false, null, null, 5, null), k.felder().get(3));
    assertEquals(new Feld("k", "int", false, false, null, -2, null, null), k.felder().get(4));
    assertEquals(new Feld("plain", "Path", false, false, null, null, null, null), k.felder().get(5));
  }

  @Test
  void klasseDefaultsAndForms() throws Exception {
    Project p =
        read(
            """
            paket org.example.t
            klasse A
            klasse B form einzeilig
            klasse C form umbruch
            """);
    assertEquals("einzeilig", klasse(p.decls().get(0)).form());
    assertEquals("einzeilig", klasse(p.decls().get(1)).form());
    assertEquals("umbruch", klasse(p.decls().get(2)).form());
    assertEquals(List.of(), klasse(p.decls().get(0)).muster());
    assertEquals(List.of(), klasse(p.decls().get(0)).ist());
    assertEquals(GenModel.Doc.KEIN, klasse(p.decls().get(0)).doc());
  }

  @Test
  void literalBlocksStripIndentationAndKeepBlankAndHashLines() throws Exception {
    Project p =
        read(
            """
            paket org.example.t
            klasse A
              doc
              Erste Zeile

              # keine Anmerkung
                eingerückt
              ende
              methode
              public int f() {

                # innen
                return 1;
              }
              ende
              methode
              void g() {}
              ende
            """);
    KlasseDecl k = klasse(p.decls().get(0));
    assertEquals(List.of("Erste Zeile", "", "# keine Anmerkung", "  eingerückt"), k.doc().zeilen());
    assertFalse(k.doc().einzeilig());
    assertNull(k.doc().kurz());
    assertEquals(List.of("public int f() {", "", "  # innen", "  return 1;", "}"), k.methoden().get(0));
    assertEquals(List.of("void g() {}"), k.methoden().get(1));
  }

  @Test
  void docEinzeilig() throws Exception {
    Project p =
        read(
            """
            paket org.example.t
            klasse A
              doc einzeilig
              Nur eine Zeile
              ende
            """);
    assertEquals(List.of("Nur eine Zeile"), klasse(p.decls().get(0)).doc().zeilen());
    assertTrue(klasse(p.decls().get(0)).doc().einzeilig());
  }

  @Test
  void nestedTypes() throws Exception {
    Project p =
        read(
            """
            paket org.example.t
            klasse A
              klasse B
                x:int
                enum E
                  X
              enum F
                Y
            """);
    KlasseDecl a = klasse(p.decls().get(0));
    assertEquals(2, a.typen().size());
    KlasseDecl b = klasse(a.typen().get(0));
    assertEquals("B", b.name());
    assertEquals(3, b.zeile());
    assertEquals(1, b.felder().size());
    assertEquals("E", b.typen().get(0).name());
    assertEquals("F", a.typen().get(1).name());
    assertEquals(0, a.felder().size());
  }

  @Test
  void enumConstantsWithDocs() throws Exception {
    Project p =
        read(
            """
            paket org.example.t
            enum Art ist Runnable "Die Arten"
              A
              B "Kurz <b>"
              C
                doc
                Mehr
                  Zeilen @see <a href="x">y</a>
                ende
              D
                doc einzeilig
                Eins
                ende
            """);
    EnumDecl e = (EnumDecl) p.decls().get(0);
    assertEquals("Art", e.name());
    assertEquals(List.of("Runnable"), e.ist());
    assertEquals("Die Arten", e.doc().kurz());
    assertEquals(4, e.konstanten().size());
    assertEquals(GenModel.Doc.KEIN, e.konstanten().get(0).doc());
    assertEquals("Kurz <b>", e.konstanten().get(1).doc().kurz());
    assertEquals(
        List.of("Mehr", "  Zeilen @see <a href=\"x\">y</a>"), e.konstanten().get(2).doc().zeilen());
    assertTrue(e.konstanten().get(3).doc().einzeilig());
    assertEquals(3, e.konstanten().get(0).zeile());
  }

  @Test
  void enumWithMethodDocAndImport() throws Exception {
    Project p =
        read(
            """
            paket org.example.t
            enum Art
              doc
              Alles
              ende
              A
              methode
              int f() { return 1; }
              ende
              import java.util.List
            """);
    EnumDecl e = (EnumDecl) p.decls().get(0);
    assertEquals(List.of("Alles"), e.doc().zeilen());
    assertEquals(List.of(List.of("int f() { return 1; }")), e.methoden());
    assertEquals(List.of("java.util.List"), e.importe());
  }

  @Test
  void sealedWithCommonRecordsAndNestedSealed() throws Exception {
    Project p =
        read(
            """
            typ SourceSpan org.example.compiler.common.SourceSpan
            typ AstNode org.example.compiler.frontend.AstNode wurzel
            paket org.example.t
            satz s = m
            muster m
            x
            ende
            sealed Expression ist AstNode : s "Ausdruck"
              gemeinsam span:SourceSpan
              Name name:String "Ein Name"
              Binary ist Marker left:Expression right:Expression
              Leer
              sealed Literal ist Expression
                gemeinsam wert:String
                IntLit zahl:int
            klasse Marker
            """);
    SealedDecl s = (SealedDecl) p.decls().get(0);
    assertEquals("Expression", s.name());
    assertEquals(List.of("AstNode"), s.ist());
    assertEquals(List.of("m"), s.muster());
    assertEquals("Ausdruck", s.doc().kurz());
    assertEquals(List.of(new Feld("span", "SourceSpan", false, false, null, null, null, null)), s.gemeinsam());
    assertEquals(4, s.eintraege().size());
    RecordDecl name = (RecordDecl) s.eintraege().get(0);
    assertEquals("Name", name.name());
    assertEquals("Ein Name", name.doc());
    assertEquals(1, name.felder().size());
    RecordDecl bin = (RecordDecl) s.eintraege().get(1);
    assertEquals(List.of("Marker"), bin.ist());
    assertEquals(2, bin.felder().size());
    assertEquals("right", bin.felder().get(1).name());
    assertEquals(0, ((RecordDecl) s.eintraege().get(2)).felder().size());
    assertNull(((RecordDecl) s.eintraege().get(2)).doc());
    SealedDecl lit = (SealedDecl) s.eintraege().get(3);
    assertEquals("Literal", lit.name());
    assertEquals(List.of("Expression"), lit.ist());
    assertEquals("wert", lit.gemeinsam().get(0).name());
    assertEquals("IntLit", lit.eintraege().get(0).name());
    assertEquals("org.example.compiler.frontend.AstNode", p.typen().get("AstNode"));
    assertEquals("AstNode", p.wurzel());
    assertEquals("org.example.t.IntLit", p.alleTypen().get("IntLit"));
    assertEquals("java.util.List", p.alleTypen().get("List"));
  }

  @Test
  void druckerLine() throws Exception {
    Project p =
        read(
            """
            paket org.example.t
            sealed Expr
            sealed Stmt
            drucker AstPrinter : Expr Stmt
            """);
    DruckerDecl d = (DruckerDecl) p.decls().get(2);
    assertEquals("AstPrinter", d.name());
    assertEquals(List.of("Expr", "Stmt"), d.interfaces());
    assertEquals(4, d.zeile());
  }

  @Test
  void musterBlockWithImportedAndVerbatimText() throws Exception {
    Project p =
        read(
            """
            muster kopf importiert java.util.List java.util.Objects
            # Kein Kommentar

              eingerückt {{x}}
            ende
            muster leer
            ende
            """);
    GenModel.Muster m = p.muster().get("kopf");
    assertEquals(List.of("java.util.List", "java.util.Objects"), m.importiert());
    assertEquals("# Kein Kommentar\n\n  eingerückt {{x}}\n", m.text());
    assertEquals(1, m.zeile());
    assertEquals("a.gen", m.datei());
    assertEquals("", p.muster().get("leer").text());
    assertEquals(List.of(), p.muster().get("leer").importiert());
  }

  @Test
  void commentsAndBlankLinesAreSkippedAndCrLfAccepted() throws Exception {
    Project p =
        read(
            "# Kommentar\r\n\r\n  # eingerückter Kommentar\r\npaket org.example.t\r\n"
                + "klasse A\r\n  # c\r\n  x:int\r\n");
    assertEquals(1, klasse(p.decls().get(0)).felder().size());
    assertEquals(5, p.decls().get(0).zeile());
  }

  @Test
  void indexGenIsIgnoredAndSubfoldersRead() throws Exception {
    gen("index.gen", "das ist kein gen-Inhalt $$$\n");
    gen("x/y.gen", "paket org.example.x\nklasse Y\n");
    Project p = read();
    assertEquals(1, p.decls().size());
    assertEquals("x/y.gen", p.decls().get(0).datei());
  }

  // ---- use, satz, vorlage ----

  @Test
  void useLoadsPatternsSatzRechercheVorlageAndTypes() throws Exception {
    gen(
        "common/muster.gen",
        """
        muster wert
        w
        ende
        muster with
        w2
        ende
        satz wertobjekt = wert with
        recherche r
          https://example.org "T"
        vorlage feld2(Name)
          {{Name}}:int
        ende
        typ Path java.nio.file.Path
        """);
    gen(
        "t/t.gen",
        """
        use common/muster.gen
        paket org.example.t
        klasse X : wertobjekt
          recherche r
          feld2 a
          p:Path
        """);
    Project p = read();
    KlasseDecl k = klasse(p.decls().get(0));
    assertEquals(List.of("wert", "with"), k.muster());
    assertEquals("a", k.felder().get(0).name());
    assertEquals("int", k.felder().get(0).typ());
    assertEquals(2, p.muster().size());
    assertEquals("java.nio.file.Path", p.typen().get("Path"));
  }

  @Test
  void vorlageCallInSealedExpandsWithIndentationAndRest() throws Exception {
    Project p =
        read(
            """
            typ Expression org.example.t.Expression
            paket org.example.t
            vorlage knoten(Name, felder…)
              {{Name}} {{felder}}
            ende
            sealed Statement
              knoten IfStmt bedingung:Expression dann:Statement sonst:Statement?
              knoten Leer
            """);
    SealedDecl s = (SealedDecl) p.decls().get(0);
    RecordDecl ifs = (RecordDecl) s.eintraege().get(0);
    assertEquals("IfStmt", ifs.name());
    assertEquals(3, ifs.felder().size());
    assertTrue(ifs.felder().get(2).optional());
    assertEquals(0, ((RecordDecl) s.eintraege().get(1)).felder().size());
    assertEquals(7, ifs.zeile());
  }

  @Test
  void vorlageWithTwoParametersAndExpandedMuster() throws Exception {
    Project p =
        read(
            """
            paket org.example.t
            vorlage punkt(X, Y)
              klasse P
                x:{{X}}
                y:{{Y}}
            ende
            punkt int long
            """);
    KlasseDecl k = klasse(p.decls().get(0));
    assertEquals("int", k.felder().get(0).typ());
    assertEquals("long", k.felder().get(1).typ());
  }

  // ---- V9 ----

  @Test
  void javadocRuleDefaultAndDocInQuotes() throws Exception {
    Project p =
        read(
            """
            paket org.example.t
            klasse A
              a:String = "x" "doc"
              b:String = "y"
              c:String "nur doc"
              d:String = x
            """);
    List<Feld> f = klasse(p.decls().get(0)).felder();
    assertEquals("\"x\"", f.get(0).standard());
    assertEquals("doc", f.get(0).doc());
    assertEquals("\"y\"", f.get(1).standard());
    assertNull(f.get(1).doc());
    assertNull(f.get(2).standard());
    assertEquals("nur doc", f.get(2).doc());
    assertEquals("x", f.get(3).standard());
  }

  @Test
  void escapesInQuotedWords() throws Exception {
    Project p =
        read(
            """
            paket org.example.t
            klasse A "Sagt \\"hi\\" und \\\\"
              a:String = "q\\"r" "d\\"e"
            """);
    assertEquals("Sagt \"hi\" und \\", klasse(p.decls().get(0)).doc().kurz());
    Feld f = klasse(p.decls().get(0)).felder().get(0);
    assertEquals("\"q\\\"r\"", f.standard());
    assertEquals("d\"e", f.doc());
  }

  @Test
  void rechercheTitleIsQuotedWord() throws Exception {
    Project p =
        read(
            """
            paket org.example.t
            recherche r
              https://example.org/x "Titel mit  Leerzeichen"
            klasse A
              recherche r
            """);
    assertEquals(
        "Titel mit  Leerzeichen", klasse(p.decls().get(0)).recherche().get(0).links().get(0).titel());
  }

  // ---- Typprüfung (5.5) ----

  @Test
  void knownTypesAreAccepted() throws Exception {
    Project p =
        read(
            """
            typ Map java.util.Map
            paket org.example.t
            klasse Foo
            klasse A
              a:String
              b:Integer*
              c:int
              d:Object?
              e:List<Foo>
              f:Map<String, Foo>
              g:Foo
              h:boolean
              i:Map<String, List<Foo>>
            """);
    assertEquals(9, klasse(p.decls().get(1)).felder().size());
    assertEquals("Map<String, Foo>", klasse(p.decls().get(1)).felder().get(5).typ());
  }

  @Test
  void unknownTypeIsErrorWithLine() throws Exception {
    List<String> e = errors("paket org.example.t\nklasse A\n  a:Unbekannt\n  b:Map<String, Foo>\n");
    assertEquals(
        List.of(
            "FEHL  a.gen:3  unbekannter Typ 'Unbekannt'",
            "FEHL  a.gen:4  unbekannter Typ 'Map'",
            "FEHL  a.gen:4  unbekannter Typ 'Foo'"),
        e);
  }

  @Test
  void fullyQualifiedTypeIsNotChecked() throws Exception {
    // 5.5 (Besitzer 27.11.2026): erstes Glied klein → voll qualifiziert, nicht geprüft; Typargumente schon
    List<String> e = errors("paket org.example.t\nklasse A\n  a:java.util.Map<String, Foo>\n  b:java.time.Instant\n");
    assertEquals(List.of("FEHL  a.gen:3  unbekannter Typ 'Foo'"), e);
  }

  @Test
  void nonPublicJavaLangClassIsUnknown() throws Exception {
    // 5.5: java.lang zählt nur mit öffentlichen Klassen; java.lang.Shutdown ist es nicht
    List<String> e = errors("paket org.example.t\nklasse A\n  a:Shutdown\n  b:Thread\n");
    assertEquals(List.of("FEHL  a.gen:3  unbekannter Typ 'Shutdown'"), e);
  }

  @Test
  void unknownTypeInIstAndGemeinsamAndDrucker() throws Exception {
    List<String> e =
        errors(
            """
            paket org.example.t
            klasse A ist Fremd
            sealed S
              gemeinsam span:SourceSpan
            drucker P : Nichts
            """);
    assertHas(e, "FEHL  a.gen:2  unbekannter Typ 'Fremd'");
    assertHas(e, "FEHL  a.gen:4  unbekannter Typ 'SourceSpan'");
    assertHas(e, "FEHL  a.gen:5  unbekannter Typ 'Nichts'");
  }

  @Test
  void duplicateTypeNameIsError() throws Exception {
    gen("a.gen", "paket org.example.a\nklasse X\n");
    gen("b.gen", "paket org.example.b\nenum X\n  A\n");
    List<String> e = errors();
    assertEquals(List.of("FEHL  b.gen:2  Typname 'X' doppelt (schon in a.gen:2)"), e);
  }

  @Test
  void duplicateTypeNameAgainstTypAndSealedRecord() throws Exception {
    List<String> e =
        errors(
            """
            typ Name org.example.x.Name
            paket org.example.t
            sealed S
              Name
            """);
    assertEquals(List.of("FEHL  a.gen:4  Typname 'Name' doppelt (schon in a.gen:1)"), e);
  }

  // ---- Sprachfehler ----

  @Test
  void tabAtLineStartIsError() throws Exception {
    List<String> e = errors("paket org.example.t\nklasse A\n\tx:int\n");
    assertEquals(List.of("FEHL  a.gen:3  Tabulator am Zeilenanfang"), e);
  }

  @Test
  void packageMissingIsError() throws Exception {
    List<String> e = errors("klasse A\n");
    assertEquals(List.of("FEHL  a.gen:1  paket fehlt vor der ersten Deklaration"), e);
  }

  @Test
  void docMixedWithQuotedTextIsError() throws Exception {
    List<String> head =
        errors(
            """
            paket org.example.t
            klasse A "Kopf"
              doc
              x
              ende
            """);
    assertEquals(List.of("FEHL  a.gen:3  doc und \"…\" sind am selben Typ nicht gemischt erlaubt"), head);
    List<String> field =
        errors(
            """
            paket org.example.t
            klasse A
              x:int "Feld"
              doc
              x
              ende
            """);
    assertEquals(List.of("FEHL  a.gen:4  doc und \"…\" sind am selben Typ nicht gemischt erlaubt"), field);
    List<String> after =
        errors(
            """
            paket org.example.t
            klasse A
              doc
              x
              ende
              y:int "Feld"
            """);
    assertEquals(List.of("FEHL  a.gen:6  doc und \"…\" sind am selben Typ nicht gemischt erlaubt"), after);
  }

  @Test
  void quotedTextAndDocOnEnumConstantIsError() throws Exception {
    List<String> e =
        errors(
            """
            paket org.example.t
            enum E
              A "Kurz"
                doc
                Lang
                ende
            """);
    assertEquals(List.of("FEHL  a.gen:3  \"…\" und doc an derselben Konstante sind nicht erlaubt"), e);
  }

  @Test
  void useTwiceIsError() throws Exception {
    gen("m.gen", "muster x\nende\n");
    gen("z.gen", "use m.gen\nuse m.gen\n");
    assertEquals(List.of("FEHL  z.gen:2  use doppelt: m.gen"), errors());
  }

  @Test
  void useCycleIsError() throws Exception {
    gen("a.gen", "use b.gen\n");
    gen("b.gen", "use a.gen\n");
    assertEquals(List.of("FEHL  b.gen:1  use im Kreis: a.gen -> b.gen -> a.gen"), errors());
  }

  @Test
  void useOfUnknownFileIsError() throws Exception {
    assertEquals(List.of("FEHL  a.gen:1  use: Beschreibung nicht gefunden: gibt/es.gen"), errors("use gibt/es.gen\n"));
  }

  @Test
  void vorlageInVorlageIsError() throws Exception {
    List<String> definition =
        errors(
            """
            vorlage a(X)
              {{X}}
            ende
            vorlage b(X)
              a {{X}}
            ende
            """);
    assertEquals(List.of("FEHL  a.gen:5  Vorlage in Vorlage: 'a'"), definition);
    List<String> nested =
        errors(
            """
            vorlage a(X)
              vorlage b(Y)
            ende
            """);
    assertHas(nested, "FEHL  a.gen:2  Vorlage in Vorlage");
  }

  @Test
  void vorlageUsesOnlyItsParameters() throws Exception {
    List<String> e = errors("vorlage a(X)\n  {{Y}}\nende\n");
    assertEquals(List.of("FEHL  a.gen:2  Vorlage kennt nur {{Parameter}}: {{Y}}"), e);
  }

  @Test
  void vorlageWrongArgumentCountIsError() throws Exception {
    List<String> e = errors("paket org.example.t\nvorlage a(X, Y)\n  klasse {{X}}\nende\na Foo\n");
    assertEquals(List.of("FEHL  a.gen:5  Vorlage 'a' erwartet 2 Argumente, hat 1"), e);
  }

  @Test
  void contentLineWithLessIndentationIsError() throws Exception {
    List<String> e = errors("paket org.example.t\nklasse A\n  methode\n x\n  ende\n");
    assertEquals(List.of("FEHL  a.gen:4  Inhaltszeile mit weniger Einrückung als die öffnende Zeile"), e);
  }

  @Test
  void unterminatedBlockIsError() throws Exception {
    assertEquals(List.of("FEHL  a.gen:1  ende fehlt"), errors("muster x\ntext\n"));
  }

  @Test
  void unknownStatementAndUnknownLineAreErrors() throws Exception {
    List<String> e = errors("paket org.example.t\nblubb x\nklasse A\n  was ist das\n");
    assertHas(e, "FEHL  a.gen:2  unbekannte Anweisung 'blubb'");
    assertHas(e, "FEHL  a.gen:4  unbekannte Zeile 'was'");
  }

  @Test
  void unknownPatternAndSatzAreErrors() throws Exception {
    List<String> e = errors("paket org.example.t\nklasse A : nix\n");
    assertEquals(List.of("FEHL  a.gen:2  unbekanntes Muster oder unbekannter Satz 'nix'"), e);
  }

  @Test
  void patternNotVisibleWithoutUseIsError() throws Exception {
    gen("m.gen", "muster wert\nx\nende\n");
    gen("z.gen", "paket org.example.t\nklasse A : wert\n");
    assertEquals(List.of("FEHL  z.gen:2  unbekanntes Muster oder unbekannter Satz 'wert'"), errors());
  }

  @Test
  void duplicateMusterNameIsError() throws Exception {
    gen("a.gen", "muster x\nende\n");
    gen("b.gen", "muster x\nende\n");
    assertEquals(List.of("FEHL  b.gen:1  Name 'x' doppelt (schon in a.gen:1)"), errors());
  }

  @Test
  void badFieldLinesAreErrors() throws Exception {
    List<String> e =
        errors(
            """
            paket org.example.t
            klasse A
              a:int prüfe 5..1
              b:int prüfe x
              c:int "doc" = 3
              d:int =
              e:
              f:int??
            """);
    assertHas(e, "FEHL  a.gen:3  ");
    assertHas(e, "FEHL  a.gen:4  ");
    assertHas(e, "FEHL  a.gen:5  ");
    assertHas(e, "FEHL  a.gen:6  ");
    assertHas(e, "FEHL  a.gen:7  ");
    assertHas(e, "FEHL  a.gen:8  ");
  }

  @Test
  void collectsErrorsOfSeveralFilesSortedByFileAndLine() throws Exception {
    gen("a.gen", "klasse A\n  x:Nope\n");
    gen("b.gen", "paket org.example.t\nklasse B\n\tx:int\n");
    List<String> e = errors();
    assertEquals(
        List.of(
            "FEHL  a.gen:1  paket fehlt vor der ersten Deklaration",
            "FEHL  a.gen:2  unbekannter Typ 'Nope'",
            "FEHL  b.gen:3  Tabulator am Zeilenanfang"),
        e);
  }

  @Test
  void wrongIndentationIsError() throws Exception {
    List<String> e = errors("paket org.example.t\nklasse A\n   x:int\n");
    assertEquals(List.of("FEHL  a.gen:3  Einrückung muss 2 Leerzeichen betragen, ist 3"), e);
  }

  @Test
  void invalidUtf8IsError() throws Exception {
    Files.write(dir.resolve("a.gen"), new byte[] {(byte) 0xC3, 0x28});
    List<String> e = errors();
    assertHas(e, "FEHL  a.gen:0  Datei nicht lesbar");
  }
}
