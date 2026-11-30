package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Tests für den Vergleich in zwei Stufen (Entwurf Beschreibe, 6 und 7). */
class VergleichTest {
  private static final String KOPF = "// ERZEUGT aus x.gen – nicht von Hand ändern.\n";

  private static String zeigen(Vergleich.Ergebnis e) {
    return e.art() + " " + e.zeile() + " " + e.minus() + " " + e.plus();
  }

  @Test
  void strictlyEqualIsGleich() {
    Vergleich.Ergebnis e = Vergleich.vergleiche("package a;\nclass A {}\n", KOPF + "package a;\nclass A {}\n");
    assertEquals(Vergleich.Art.GLEICH, e.art());
  }

  @Test
  void headerOfTheOriginalIsDroppedAndCounted() {
    Vergleich.Ergebnis e = Vergleich.vergleiche(KOPF + "package a;\n\nclass A {}\n", KOPF + "package a;\nclass A {}\n");
    assertEquals("NUR_FORMAT 3 || |class A {}|", zeigen(e));
  }

  @Test
  void rewrappedJavadocIsOnlyFormat() {
    String original = "package a;\n\n/**\n * Ein langer Text, der\n * umbrochen ist.\n */\nclass A {}\n";
    String erzeugt = KOPF + "package a;\n\n/**\n * Ein langer Text,\n * der umbrochen ist.\n */\nclass A {}\n";
    assertEquals("NUR_FORMAT 4 | * Ein langer Text, der| | * Ein langer Text,|",
        zeigen(Vergleich.vergleiche(original, erzeugt)));
  }

  @Test
  void oneLineAndMultiLineJavadocWithTheSameWordsAreOnlyFormat() {
    String original = "/** Ein Text. */\nclass A {}\n";
    String erzeugt = KOPF + "/**\n * Ein   Text.\n */\nclass A {}\n";
    assertEquals(Vergleich.Art.NUR_FORMAT, Vergleich.vergleiche(original, erzeugt).art());
  }

  @Test
  void differentCommentWordIsADeviationOnItsLine() {
    String original = "class A {\n  /**\n   * Eins\n   * zwei.\n   */\n  int x;\n}\n";
    String erzeugt = KOPF + "class A {\n  /**\n   * Eins\n   * drei.\n   */\n  int x;\n}\n";
    assertEquals("ABWEICHUNG 4 |   * zwei.| |   * drei.|", zeigen(Vergleich.vergleiche(original, erzeugt)));
  }

  @Test
  void differentCodeTokenIsADeviation() {
    String original = "class A {\n  int x = 0x1F;\n}\n";
    String erzeugt = KOPF + "class A {\n\n  int x = 31;\n}\n";
    assertEquals("ABWEICHUNG 2 |  int x = 0x1F;| |  int x = 31;|", zeigen(Vergleich.vergleiche(original, erzeugt)));
  }

  @Test
  void missingTokensShowDateiende() {
    String original = "class A {}\n";
    String erzeugt = KOPF + "class A {}\nclass B {}\n";
    assertEquals("ABWEICHUNG 2 (Dateiende) |class B {}|", zeigen(Vergleich.vergleiche(original, erzeugt)));
    String erzeugtKurz = KOPF + "class A {\n";
    assertEquals("ABWEICHUNG 1 |class A {}| (Dateiende)", zeigen(Vergleich.vergleiche(original, erzeugtKurz)));
  }

  @Test
  void excerptShowsTabsAndCutsLongLines() {
    String lang = "x".repeat(120);
    String original = "class A {\n\tint " + lang + ";\n}\n";
    String erzeugt = KOPF + "class A {\n  int " + lang + ";\n}\n";
    Vergleich.Ergebnis e = Vergleich.vergleiche(original, erzeugt);
    assertEquals(Vergleich.Art.NUR_FORMAT, e.art());
    assertEquals("|\\tint " + "x".repeat(93) + "…|", e.minus());
    assertEquals(102, e.minus().length());
  }

  @Test
  void excerptCountsCodePoints() {
    String emoji = "😀";
    String kurz = "// " + emoji.repeat(60);
    Vergleich.Ergebnis e = Vergleich.vergleiche("class A {\n" + kurz + "\n}\n", KOPF + "class A {\n\n}\n");
    assertEquals(Vergleich.Art.ABWEICHUNG, e.art());
    assertEquals("|" + kurz + "|", e.minus());

    String lang = "// " + "a".repeat(95) + emoji.repeat(5);
    e = Vergleich.vergleiche("class A {\n" + lang + "\n}\n", KOPF + "class A {\n\n}\n");
    assertEquals("|// " + "a".repeat(95) + emoji + "…|", e.minus());
  }
}
