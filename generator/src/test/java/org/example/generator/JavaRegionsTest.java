package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.example.generator.EditCommand.Failure;
import org.example.generator.JavaRegions.Declaration;
import org.junit.jupiter.api.Test;

/** Tests für Java-Adressen (Entwurf 4.11). */
class JavaRegionsTest {
  private static final String SRC = String.join("\n",
      "package p;",                                   // 1
      "",                                             // 2
      "import java.util.List;",                       // 3
      "",                                             // 4
      "/** Typ A. */",                                // 5
      "@Deprecated",                                  // 6
      "public class A {",                             // 7
      "  int a, b;",                                  // 8
      "  /**",                                        // 9
      "   * Doc von f.",                              // 10
      "   */",                                        // 11
      "  @Override",                                  // 12
      "  public String f() {",                        // 13
      "    return \"}\"; // }",                       // 14
      "  }",                                          // 15
      "  // kein Javadoc",                            // 16
      "  void g(int x) {}",                           // 17
      "  void g(List<String> l, String... r) {}",     // 18
      "  void h(final @Deprecated int[] a, char c[], java.util.Map.Entry<K, V> e) {}", // 19
      "  /** Konstruktor. */ A() {}",                 // 20
      "  int c; int d;",                              // 21
      "  enum E {",                                   // 22
      "    X,",                                       // 23
      "    Y(1) {",                                   // 24
      "      int q;",                                 // 25
      "    },",                                       // 26
      "    Z;",                                       // 27
      "    E() {}",                                   // 28
      "  }",                                          // 29
      "  class Inner {",                              // 30
      "    int i; /* Grund */",                       // 31
      "  }",                                          // 32
      "  /** weg */",                                 // 33
      "  // dazwischen",                              // 34
      "  int k;",                                     // 35
      "  record R(int x) {",                          // 36
      "    R {",                                      // 37
      "    }",                                        // 38
      "  }",                                          // 39
      "  <T> void t(T x) {}",                         // 40
      "  static {",                                   // 41
      "  }",                                          // 42
      "}",                                            // 43
      "class B { void m() {} }",                      // 44
      "record P(int x) {}") + "\n";                   // 45

  private static Declaration find(String text, String address, boolean core) throws Failure {
    return JavaRegions.find(new TextLines(text), address, core);
  }

  private static void lines(String address, boolean core, int first, int last) throws Failure {
    Declaration declaration = find(SRC, address, core);
    assertEquals(first + "-" + last, declaration.region().first() + "-" + declaration.region().last(), address);
  }

  private static void fails(String text, String address, String reason) {
    Failure failure = assertThrows(Failure.class, () -> find(text, address, false), address);
    assertEquals(reason, failure.reason(), address);
  }

  @Test
  void typesWithJavadocAndAnnotations() throws Failure {
    lines("A", false, 5, 43);
    lines("A", true, 6, 43);
    lines("A.Inner", false, 30, 32);
    lines("A.E", false, 22, 29);
    lines("A.R", false, 36, 39);
    lines("P", false, 45, 45);
    lines("B", false, 44, 44);
    fails(SRC, "Inner", "Adresse nicht gefunden: Typ Inner");
    fails(SRC, "A.Nichts", "Adresse nicht gefunden: Typ A.Nichts");
  }

  @Test
  void closingBraceOfAType() throws Failure {
    Declaration a = find(SRC, "A", false);
    assertTrue(a.type());
    assertEquals(43, a.closeLine());
    assertTrue(a.closeAlone());
    Declaration p = find(SRC, "P", false);
    assertEquals(45, p.closeLine());
    assertFalse(p.closeAlone());
    assertFalse(find(SRC, "A#f", false).type());
    assertFalse(find("enum E {\n  A\n;}\n", "E", false).closeAlone());
    assertFalse(find("enum E {\n  A\n,}\n", "E", false).closeAlone());
    assertFalse(find("class C {\n  /* c */ }\n", "C", false).closeAlone());
    assertTrue(find("class C {\n \t}\n", "C", false).closeAlone());
  }

  @Test
  void emptyBlockCommentIsNoJavadoc() throws Failure {
    Declaration x = find("class C {\n  /**/\n  int x;\n}\n", "C#x", false);
    assertEquals("3-3", x.region().first() + "-" + x.region().last());
  }

  @Test
  void twoFieldsOfTheSameName() {
    fails("class C {\n  int x;\n  String x;\n}\n", "C#x", "Name mehrdeutig: Z. 2, 3");
  }

  @Test
  void commaOrSemicolonBeforeTheStartIsAllowed() throws Failure {
    Declaration b = find("enum E {\n  A\n  , B\n}\n", "E#B", false);
    assertEquals("3-3", b.region().first() + "-" + b.region().last());
    Declaration y = find("class C {\n  int x;\n  ; int y;\n}\n", "C#y", false);
    assertEquals("3-3", y.region().first() + "-" + y.region().last());
  }

  @Test
  void membersWithJavadocAndAnnotations() throws Failure {
    lines("A#f", false, 9, 15);
    lines("A#f", true, 12, 15);
    lines("A#f()", true, 12, 15);
    lines("A#k", false, 35, 35);
    lines("A#<init>", false, 20, 20);
    lines("A#<init>()", true, 20, 20);
    lines("A.Inner#i", false, 31, 31);
    lines("A.R#<init>", false, 37, 38);
    lines("A#t", false, 40, 40);
    lines("A#t(T)", false, 40, 40);
  }

  @Test
  void fieldsAndEnumConstants() throws Failure {
    lines("A#a", false, 8, 8);
    lines("A#b", false, 8, 8);
    lines("A.E#X", false, 23, 23);
    lines("A.E#Y", false, 24, 26);
    lines("A.E#Z", false, 27, 27);
    lines("A.E#<init>", false, 28, 28);
    lines("A#g(int)", false, 17, 17);
    lines("A#g(List,String...)", false, 18, 18);
    lines("A#g(List,String[])", false, 18, 18);
    lines("A#h(int[],char[],Entry)", false, 19, 19);
    lines("A.R#<init>(int)", false, 37, 38);
    String fieldAndMethod = "class V {\n  void v() {}\n  int v;\n}\n";
    Declaration v = find(fieldAndMethod, "V#v", false);
    assertEquals("3-3", v.region().first() + "-" + v.region().last());
  }

  @Test
  void overloadsAndMissingMembers() {
    fails(SRC, "A#g", "Name mehrdeutig: Z. 17, 18");
    fails(SRC, "A#g(String)", "Adresse nicht gefunden: Mitglied g(String)");
    fails(SRC, "A#g(List,String)", "Adresse nicht gefunden: Mitglied g(List,String)");
    fails(SRC, "A#h(int...,char[],Entry)", "Adresse nicht gefunden: Mitglied h(int...,char[],Entry)");
    fails(SRC, "A#a()", "Adresse nicht gefunden: Mitglied a()");
    fails(SRC, "A#nichts", "Adresse nicht gefunden: Mitglied nichts");
    fails(SRC, "A#Inner", "Adresse nicht gefunden: Mitglied Inner");
    fails(SRC, "A.R#x", "Adresse nicht gefunden: Mitglied x");
    fails(SRC, "A#<init>(int)", "Adresse nicht gefunden: Mitglied <init>(int)");
    fails(SRC, "Z#a", "Adresse nicht gefunden: Typ Z");
    fails("class F {\n  void f(a.List x) {}\n  void f(b.List x) {}\n}\n", "F#f(List)", "Name mehrdeutig: Z. 2, 3");
  }

  @Test
  void sharedLines() {
    String shared = "Deklaration teilt eine Zeile mit anderem Code";
    fails(SRC, "A#c", shared);
    fails(SRC, "A#d", shared);
    fails(SRC, "B#m", shared);
    fails("class C {\n  int x; /** d */\n  int y;\n}\n", "C#y", shared);
  }

  @Test
  void sharedLineOnlyForTheFullRegion() throws Failure {
    String text = "class C {\n  int x; /** d */\n  int y;\n}\n";
    Declaration y = find(text, "C#y", true);
    assertEquals("3-3", y.region().first() + "-" + y.region().last());
  }

  @Test
  void unreadableJava() {
    fails("class X {\n  void f( {\n}\n", "X", "Java nicht lesbar: Z. 2");
  }
}
