package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests für die Fehlerfälle von {@code objekt}, {@code schnittstelle} und {@code enum} mit Feldern (Entwurf Stufe 2b,
 * Abschnitte 3 bis 5 und 8, *Sprache*). Jeder Test erwartet genau die Zeilen {@code FEHL <Beschreibung>:<Zeile> …}.
 */
class Stufe2bReaderTest {
  /** Die Muster, die der Rahmen bzw. {@code :} kennt; leer, weil hier nur gelesen wird. */
  private static final String MUSTER = "muster konstruktor\nende\nmuster zugriffe\nende\nmuster wert\nende\n";

  @TempDir Path dir;

  private List<String> errors(String text) throws IOException {
    Files.writeString(dir.resolve("a.gen"), text, StandardCharsets.UTF_8);
    return assertThrows(GenException.class, () -> GenReader.read(dir)).fehler();
  }

  /** Text mit {@code paket} in Zeile 1, die Zeilen ab Zeile 2. */
  private static String gen(String... zeilen) {
    return "paket org.example.t\n" + String.join("\n", zeilen) + "\n";
  }

  private void fehl(String text, String... erwartet) throws IOException {
    assertEquals(List.of(erwartet), errors(text));
  }

  // ---- Kopfzeile von objekt (Abschnitt 3) ----

  @Test
  void abstractAndFinalTogether() throws IOException {
    fehl(gen("objekt A abstrakt final"), "FEHL  a.gen:2  abstrakt und final zusammen sind nicht erlaubt");
  }

  @Test
  void headPartTwice() throws IOException {
    fehl(gen("objekt A erbt Object erbt Object"), "FEHL  a.gen:2  'erbt' doppelt");
    fehl(gen("objekt A final final"), "FEHL  a.gen:2  'final' doppelt");
    fehl(gen("objekt A abstrakt erbt Object abstrakt"), "FEHL  a.gen:2  'abstrakt' doppelt");
    fehl(gen("objekt A \"x\" ist Runnable"), "FEHL  a.gen:2  Javadoc-Text nur am Zeilenende");
  }

  @Test
  void typeParametersWithoutClosingBracket() throws IOException {
    fehl(gen("objekt A<T"), "FEHL  a.gen:2  Typparameter ohne passendes '>'");
    fehl(gen("objekt A<T extends Comparable<T> \"Doc.\""), "FEHL  a.gen:2  Typparameter ohne passendes '>'");
  }

  @Test
  void characterDirectlyBehindTypeParameters() throws IOException {
    fehl(gen("objekt A<T>B"), "FEHL  a.gen:2  Zeichen direkt hinter dem '>' der Typparameter");
  }

  @Test
  void emptyTypeParameter() throws IOException {
    fehl(gen("objekt A<>"), "FEHL  a.gen:2  ungültiger Typparameter ''");
    fehl(gen("objekt A<T,>"), "FEHL  a.gen:2  ungültiger Typparameter ''");
  }

  @Test
  void unknownTypeBehindErbtAndInBound() throws IOException {
    fehl(gen("objekt A erbt Nope"), "FEHL  a.gen:2  unbekannter Typ 'Nope'");
    fehl(gen("objekt A<T extends Nope>"), "FEHL  a.gen:2  unbekannter Typ 'Nope'");
  }

  @Test
  void typeParametersAreKnownOnlyInTheirDeclaration() throws IOException {
    fehl(gen("objekt A<T>", "  x:T get", "  objekt B", "    y:T"), "FEHL  a.gen:5  unbekannter Typ 'T'");
  }

  // ---- Felder von objekt (Abschnitt 3) ----

  @Test
  void fieldPartTwice() throws IOException {
    fehl(gen("objekt A", "  x:int get get"), "FEHL  a.gen:3  'get' doppelt");
    fehl(gen("objekt A", "  x:int = 1 set set"), "FEHL  a.gen:3  'set' doppelt");
    fehl(gen("objekt A", "  x:int fest = 1 fest"), "FEHL  a.gen:3  'fest' doppelt");
    fehl(gen("objekt A", "  x:int = 1 get = 2"), "FEHL  a.gen:3  '=' doppelt");
  }

  @Test
  void setOnFinalField() throws IOException {
    fehl(gen("objekt A", "  x:int fest set"), "FEHL  a.gen:3  set an einem fest-Feld ist nicht erlaubt");
  }

  @Test
  void checkOnObjectField() throws IOException {
    fehl(gen("objekt A", "  x:int prüfe 0..9"), "FEHL  a.gen:3  prüfe gibt es bei objekt nicht");
    fehl(gen("objekt A", "  x:int = 0 prüfe 0..9"), "FEHL  a.gen:3  prüfe gibt es bei objekt nicht");
  }

  @Test
  void emptyInitialValue() throws IOException {
    fehl(gen("objekt A", "  x:int = get"), "FEHL  a.gen:3  leerer Startwert");
    fehl(gen("objekt A", "  x:int = get set"), "FEHL  a.gen:3  leerer Startwert");
    fehl(gen("objekt A", "  x:int ="), "FEHL  a.gen:3  leerer Startwert");
  }

  @Test
  void initialValueWithUnclosedLiteral() throws IOException {
    fehl(gen("objekt A", "  x:String = \"abc get"), "FEHL  a.gen:3  Literal ohne schließendes Zeichen im Startwert");
    fehl(gen("objekt A", "  x:char = 'a get"), "FEHL  a.gen:3  Literal ohne schließendes Zeichen im Startwert");
  }

  @Test
  void initialValueWithUnmatchedBracket() throws IOException {
    fehl(gen("objekt A", "  x:int = f(a get"), "FEHL  a.gen:3  Klammer ohne Gegenstück im Startwert");
    fehl(gen("objekt A", "  x:int = f(a] get"), "FEHL  a.gen:3  Klammer ohne Gegenstück im Startwert");
    fehl(gen("objekt A", "  x:int = a) get"), "FEHL  a.gen:3  Klammer ohne Gegenstück im Startwert");
  }

  @Test
  void constantInObjectBody() throws IOException {
    fehl(gen("objekt A", "  konstante MAX:int = 1"), "FEHL  a.gen:3  konstante gibt es im Rumpf von objekt nicht");
  }

  // ---- schnittstelle (Abschnitt 4) ----

  @Test
  void fieldLineInInterface() throws IOException {
    fehl(gen("schnittstelle S", "  x:int get"), "FEHL  a.gen:3  in einer schnittstelle nicht erlaubte Zeile 'x:int'");
  }

  @Test
  void abstractFinalAndErbtOnInterface() throws IOException {
    fehl(gen("schnittstelle S abstrakt"), "FEHL  a.gen:2  'abstrakt' gibt es bei schnittstelle nicht");
    fehl(
        gen("schnittstelle Grenzen final \"Feste Grenzen.\""),
        "FEHL  a.gen:2  'final' gibt es bei schnittstelle nicht");
    fehl(gen("schnittstelle S erbt Object"), "FEHL  a.gen:2  'erbt' gibt es bei schnittstelle nicht");
  }

  @Test
  void constantWithoutEqualsSign() throws IOException {
    fehl(gen("schnittstelle S", "  konstante X:int"), "FEHL  a.gen:3  konstante ohne '='");
  }

  @Test
  void constantWithEmptyValue() throws IOException {
    fehl(gen("schnittstelle S", "  konstante X:int ="), "FEHL  a.gen:3  leerer Wert der konstante");
    fehl(gen("schnittstelle S", "  konstante X:int =   "), "FEHL  a.gen:3  leerer Wert der konstante");
  }

  @Test
  void unknownTypeInConstant() throws IOException {
    fehl(gen("schnittstelle S", "  konstante X:Nope = null"), "FEHL  a.gen:3  unbekannter Typ 'Nope'");
  }

  // ---- enum mit Feldern (Abschnitt 5) ----

  @Test
  void setFinalEqualsAndCheckOnEnumField() throws IOException {
    fehl(gen("enum E", "  x:int set", "  A(1)"), "FEHL  a.gen:3  'set' gibt es an einem Enum-Feld nicht");
    fehl(gen("enum E", "  x:int fest", "  A(1)"), "FEHL  a.gen:3  'fest' gibt es an einem Enum-Feld nicht");
    fehl(gen("enum E", "  x:int = 1", "  A(1)"), "FEHL  a.gen:3  '=' gibt es an einem Enum-Feld nicht");
    fehl(gen("enum E", "  x:int prüfe 0..9", "  A(1)"), "FEHL  a.gen:3  'prüfe' gibt es an einem Enum-Feld nicht");
  }

  @Test
  void constantWithoutArgumentsInEnumWithFields() throws IOException {
    fehl(
        gen("enum E", "  x:int", "  A(1)", "  B"),
        "FEHL  a.gen:5  Konstante 'B' ohne Argumente in einem Enum mit Feldern");
  }

  @Test
  void constantWithArgumentsInEnumWithoutFields() throws IOException {
    fehl(gen("enum E", "  A(\"x\")"), "FEHL  a.gen:3  Konstante 'A' mit Argumenten in einem Enum ohne Felder");
    fehl(gen("enum E", "  X()"), "FEHL  a.gen:3  Konstante 'X' mit Argumenten in einem Enum ohne Felder");
  }

  @Test
  void wordBehindArguments() throws IOException {
    fehl(
        gen("enum E", "  x:String", "  A(\"x\") b"),
        "FEHL  a.gen:4  hinter den Argumenten ist nur ein Javadoc-Text erlaubt");
    fehl(
        gen("enum E", "  x:String", "  A(\"x\") \"Doc.\" \"Mehr.\""),
        "FEHL  a.gen:4  hinter den Argumenten ist nur ein Javadoc-Text erlaubt");
  }

  @Test
  void argumentsWithoutClosingParenthesis() throws IOException {
    fehl(gen("enum E", "  x:String", "  BAD(\"a)"), "FEHL  a.gen:4  Argumente ohne passende ')'");
  }

  @Test
  void enumWithFieldsNeedsAConstant() throws IOException {
    // Owner decision of 21.11.2026 (design 2b, section 5, "Konstanten nötig"): error with the line of the enum.
    fehl(gen("enum E", "  x:String"), "FEHL  a.gen:2  Enum mit Feldern ohne Konstante");
  }

  // ---- Muster hinter ':' (Abschnitt 3) ----

  @Test
  void accessorsPatternBehindColon() throws IOException {
    fehl(
        MUSTER + gen("objekt A : zugriffe"),
        "FEHL  a.gen:8  Muster 'zugriffe' setzt nur der Rahmen ein, hinter ':' ist es nicht erlaubt");
    fehl(
        MUSTER + gen("klasse K : zugriffe", "  x:int"),
        "FEHL  a.gen:8  Muster 'zugriffe' setzt nur der Rahmen ein, hinter ':' ist es nicht erlaubt");
    fehl(
        MUSTER + "satz alles = konstruktor zugriffe\n" + gen("objekt Leer : alles"),
        "FEHL  a.gen:9  Muster 'zugriffe' setzt nur der Rahmen ein, hinter ':' ist es nicht erlaubt");
  }

  @Test
  void constructorPatternBehindColonOutsideObject() throws IOException {
    String fehler = "Muster 'konstruktor' ist hinter ':' nur bei objekt erlaubt";
    fehl(MUSTER + gen("klasse K : konstruktor", "  x:int"), "FEHL  a.gen:8  " + fehler);
    fehl(MUSTER + gen("sealed S : konstruktor", "  R x:int"), "FEHL  a.gen:8  " + fehler);
    fehl(MUSTER + gen("schnittstelle S : konstruktor"), "FEHL  a.gen:8  " + fehler);
    fehl(MUSTER + "satz neu = wert konstruktor\n" + gen("klasse K : neu", "  x:int"), "FEHL  a.gen:9  " + fehler);
  }

  // ---- Gültige Zeilen: Wörter, Teile in beliebiger Reihenfolge, Startwerte (Abschnitte 3 bis 5) ----

  private GenModel.Project read(String text) throws Exception {
    Files.writeString(dir.resolve("a.gen"), text, StandardCharsets.UTF_8);
    return GenReader.read(dir);
  }

  @Test
  void wordsKeepSpacesInsideAngleBrackets() throws Exception {
    GenModel.Project p =
        read(
            "typ Basis org.example.u.Basis\ntyp Map java.util.Map\n"
                + gen(
                    "objekt Tabelle<K, V extends Comparable<V>> erbt Basis<String, Integer>",
                    "  m:Map<String, Integer> get"));
    GenModel.ObjektDecl o = (GenModel.ObjektDecl) p.decls().get(0);
    assertEquals("Tabelle", o.name());
    assertEquals("<K, V extends Comparable<V>>", o.typParameter());
    assertEquals(List.of("K", "V"), o.typParameterNamen());
    assertEquals("Basis<String, Integer>", o.erbt());
    assertEquals("Map<String, Integer>", o.felder().get(0).typ());
    assertEquals(true, o.felder().get(0).get());
  }

  @Test
  void headPartsInAnyOrderAndFinalAsPatternNameBehindColon() throws Exception {
    GenModel.Project p =
        read(
            "muster konstruktor\nende\nmuster final\nende\n"
                + gen("objekt Puffer ist Runnable final", "objekt Speicher : konstruktor final"));
    GenModel.ObjektDecl puffer = (GenModel.ObjektDecl) p.decls().get(0);
    assertEquals(List.of("Runnable"), puffer.ist());
    assertEquals(true, puffer.endgueltig());
    GenModel.ObjektDecl speicher = (GenModel.ObjektDecl) p.decls().get(1);
    assertEquals(List.of("konstruktor", "final"), speicher.muster());
    assertEquals(false, speicher.endgueltig());
  }

  @Test
  void fieldPartsInAnyOrder() throws Exception {
    GenModel.Project p = read(gen("objekt A", "  x:int = 0 fest get", "  y:int fest = 0 get"));
    List<GenModel.Feld> f = ((GenModel.ObjektDecl) p.decls().get(0)).felder();
    assertEquals(new GenModel.Feld("x", "int", false, false, null, null, null, null, true, "0", true, false), f.get(0));
    assertEquals(new GenModel.Feld("y", "int", false, false, null, null, null, null, true, "0", true, false), f.get(1));
  }

  @Test
  void initialValueEndsBeforeKeywordOrTrailingJavadoc() throws Exception {
    GenModel.Project p =
        read(
            gen(
                "objekt A",
                "  a:int = getX() get",
                "  b:String = p + \"a\"",
                "  c:String = p + \"a\" \"Doc.\"",
                "  d:String = \"x\"",
                "  e:int = f(a, \"b) get\") set   ",
                "  g:int[] = {1, 2}"));
    List<GenModel.Feld> f = ((GenModel.ObjektDecl) p.decls().get(0)).felder();
    assertEquals("getX()", f.get(0).start());
    assertEquals(true, f.get(0).get());
    assertEquals("p +", f.get(1).start());
    assertEquals("a", f.get(1).doc());
    assertEquals("p + \"a\"", f.get(2).start());
    assertEquals("Doc.", f.get(2).doc());
    assertEquals("\"x\"", f.get(3).start());
    assertEquals(null, f.get(3).doc());
    assertEquals("f(a, \"b) get\")", f.get(4).start());
    assertEquals(true, f.get(4).set());
    assertEquals("{1, 2}", f.get(5).start());
  }

  @Test
  void constantValueIgnoresKeywords() throws Exception {
    GenModel.Project p =
        read(
            gen(
                "schnittstelle S",
                "  konstante A:String = x get",
                "  konstante B:String = \", \"",
                "  konstante C:int = 1 << 10 \"Grenze.\""));
    List<GenModel.Feld> k = ((GenModel.SchnittstelleDecl) p.decls().get(0)).konstanten();
    assertEquals("x get", k.get(0).start());
    assertEquals("\", \"", k.get(1).start());
    assertEquals(null, k.get(1).doc());
    assertEquals("1 << 10", k.get(2).start());
    assertEquals("Grenze.", k.get(2).doc());
  }

  @Test
  void enumConstantsWithArgumentsAndJavadoc() throws Exception {
    GenModel.Project p =
        read(
            gen(
                "enum E",
                "  s:String",
                "  PAIR(\"a\", \"b\") \"Doc.\"",
                "  RPAREN(\")\")",
                "  EMPTY()",
                "  LT(\"<\") \"Kleiner.\""));
    GenModel.EnumDecl e = (GenModel.EnumDecl) p.decls().get(0);
    assertEquals("\"a\", \"b\"", e.konstanten().get(0).argumente());
    assertEquals("Doc.", e.konstanten().get(0).doc().kurz());
    assertEquals("\")\"", e.konstanten().get(1).argumente());
    assertEquals("", e.konstanten().get(2).argumente());
    assertEquals("\"<\"", e.konstanten().get(3).argumente());
    assertEquals("Kleiner.", e.konstanten().get(3).doc().kurz());
  }

  @Test
  void fieldTextNextToDocBlockIsAllowed() throws Exception {
    GenModel.Project p =
        read(
            gen(
                "enum Op",
                "  doc",
                "  Rechenzeichen.",
                "  ende",
                "  zeichen:String get \"Zeichen im Quelltext.\"",
                "  ADD(\"+\")",
                "objekt O",
                "  doc",
                "  Text.",
                "  ende",
                "  x:int \"Feld.\""));
    assertEquals("Zeichen im Quelltext.", ((GenModel.EnumDecl) p.decls().get(0)).felder().get(0).doc());
    assertEquals("Feld.", ((GenModel.ObjektDecl) p.decls().get(1)).felder().get(0).doc());
  }

  // ---- Doppelte Namen ----

  @Test
  void duplicateFieldAndConstantNames() throws IOException {
    fehl(gen("objekt A", "  x:int", "  x:long"), "FEHL  a.gen:4  Feld 'x' doppelt");
    fehl(
        gen("schnittstelle S", "  konstante X:int = 1", "  konstante X:int = 2"),
        "FEHL  a.gen:4  konstante 'X' doppelt");
    fehl(gen("enum E", "  x:int", "  A(1)", "  A(2)"), "FEHL  a.gen:5  Konstante 'A' doppelt");
  }
}
