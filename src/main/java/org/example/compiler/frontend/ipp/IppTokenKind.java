package org.example.compiler.frontend.ipp;

import org.example.compiler.frontend.TokenKind;

import java.util.Arrays;

public enum IppTokenKind implements TokenKind {
  /** Ende der Datei; der Lexer hängt es immer als letztes Token an. */
  EOF(null),

  LEFT_PAREN(null),
  RIGHT_PAREN(null),
  LEFT_BRACE(null),
  RIGHT_BRACE(null),
  COMMA(null),
  SEMICOLON(null),
  /** {@code [} – Array-Typ {@code i32[]} und Indexzugriff {@code a[i]}. */
  LEFT_BRACKET(null),
  /** {@code ]} */
  RIGHT_BRACKET(null),
  /** {@code .} – Member-Zugriff wie {@code x.length} oder {@code this.k()}. */
  DOT(null),
  /** {@code :} – hinter einem Label, z.B. {@code retry:}. */
  COLON(null),
  /**
   * String are in UTF-16.
   * An UTF-8 Array needs:
   * u8[] x = u8"Text"
   */
  STRING_LITERAL(null),
  /** {@code u8"Text"} und {@code u8"""…"""} – ergibt ein {@code u8[]} mit UTF-8-Bytes. */
  U8_STRING_LITERAL(null),

  PLUS(null),
  PLUS_PLUS(null),
  PLUS_EQUAL(null),
  MINUS(null),
  MINUS_MINUS(null),
  MINUS_EQUAL(null),
  STAR(null),
  STAR_EQUAL(null),
  SLASH(null),
  SLASH_EQUAL(null),
  PERCENT(null),
  EQUAL(null),
  EQUAL_EQUAL(null),
  NOT_EQUAL(null),
  NOT(null),
  LESS(null),
  LESS_EQUAL(null),
  GREATER(null),
  GREATER_EQUAL(null),
  AND_AND(null),
  OR_OR(null),
  /** {@code @} – Zeigertyp {@code @i32} und Dereferenzieren {@code @p} (wie {@code *} in C). */
  AT(null),
  /** {@code &} – Adresse einer Variable {@code &x}. Nicht verwechseln mit {@code &&}. */
  AMPERSAND(null),
  /** {@code ->} – Member über einen Zeiger: {@code p->x} ist dasselbe wie {@code (@p).x}. */
  ARROW(null),

  IDENT(null), //identifier
  INT_LITERAL(null),
  FLOAT_LITERAL(null),
  DOUBLE_LITERAL(null),
  /**
   * Characters are in UTF-16.
   * An 8 Bit Field "x" representing "a" as byte needs:
   * <b>i8 x = 'a'; or i8 x = 0x61;</b>
   */
  CHAR_LITERAL(null),

  FN("fn"),
  CONST("const"),
  RETURN("return"),
  IF("if"),
  ELSE("else"),
  WHILE("while"),
  FOR("for"),
  BREAK("break"),
  CONTINUE("continue"),
  TRUE("true"),
  FALSE("false"),
  GOTO("goto"),
  /** Der Nullzeiger; passt zu jedem Zeigertyp. */
  NULL("null"),

  CLASS("class"),
  NEW("new"),
  THIS("this"),
  WITH("with"),
  AS("as"),
  /** {@code class Circle extends Shape} – genau eine Oberklasse. */
  EXTENDS("extends"),
  /** {@code class Circle implements Drawable, Comparable} – beliebig viele Interfaces. */
  IMPLEMENTS("implements"),
  INTERFACE("interface"),
  /** Klasse ohne {@code new} bzw. Methode ohne Rumpf, die überschrieben werden muss. */
  ABSTRACT("abstract"),
  /** Klasse ohne Unterklassen bzw. Methode, die nicht überschrieben werden darf. */
  FINAL("final"),
  /** Pflicht vor jeder Methode, die eine Methode der Oberklasse oder eines Interfaces überschreibt. */
  OVERRIDE("override"),
  /** {@code super(…)} ruft den Konstruktor, {@code super.m()} die Methode der Oberklasse. */
  SUPER("super"),
  /** Feld oder Methode der Klasse selbst statt eines Objekts: {@code Counter.total}. */
  STATIC("static"),
  /** Statisches Feld, das ungeprüft vor {@code main} initialisiert wird: {@code unsafe_static(Config) Registry r = …;} */
  UNSAFE_STATIC("unsafe_static"),
  /** Typprüfung: {@code s instanceof Circle}. */
  INSTANCEOF("instanceof"),
  /** Ungeprüfter Downcast: {@code unsafe_cast<Circle>(s)}. */
  UNSAFE_CAST("unsafe_cast"),

  /** Bindet ein anderes Modul ein: {@code import std.text;} */
  IMPORT("import"),
  /** Macht eine Deklaration für alle Module sichtbar. */
  EXPORT("export"),
  /** Macht eine Deklaration für alle Module im selben Paket (Ordner) sichtbar. */
  PROTECTED("protected"),

  /** Variable, deren Zugriffe automatisch gesperrt werden, bzw. Block {@code synchronized (a, b) { … }}. */
  SYNCHRONIZED("synchronized"),
  /** Variable, deren Lese- und Schreibzugriffe sofort für andere Threads sichtbar sind – ohne Sperre. */
  VOLATILE("volatile"),
  /** Funktion ohne Namen: {@code lambda i32 (i32 x) { return x * x; }}. */
  LAMBDA("lambda"),
  /** Verweis auf eine native Bibliothek, nur für den Linker: {@code DLL_PATH kernel32 = "kernel32.dll";} */
  DLL_PATH("DLL_PATH"),
  /** Bindet eine Funktion aus einer DLL/SO an: {@code import_from kernel32.CreateThread as …;} */
  IMPORT_FROM("import_from"),

  // Präprozessor-Befehle: '#' direkt gefolgt vom Namen (Buchstaben und '-') ist EIN Token.
  // Liefert getMappedType für ein "#…" IDENT, ist der Befehl unbekannt – ein Fehler im Lexer.
  /** {@code #define NAME …} – Schalter, Konstante oder Makro; gilt nur in dieser Datei. */
  HASH_DEFINE("#define"),
  HASH_UNDEF("#undef"),
  HASH_IFDEF("#ifdef"),
  HASH_IFNDEF("#ifndef"),
  HASH_ELSE("#else"),
  HASH_ENDIF("#endif"),
  /** {@code #switch-start Target} – Weiche über die Zielsystem-Informationen des Compilers. */
  HASH_SWITCH_START("#switch-start"),
  /** {@code #case(win)} */
  HASH_CASE("#case"),
  HASH_DEFAULT("#default"),
  HASH_SWITCH_END("#switch-end"),
  /** {@code #error "Meldung"} – bricht die Kompilierung mit dieser Meldung ab. */
  HASH_ERROR("#error"),

  I8("i8"),
  I16("i16"),
  I32("i32"),
  I64("i64"),
  U8("u8"),
  U16("u16"),
  U32("u32"),
  U64("u64"),
  F32("f32"),
  F64("f64"),
  /**
   * Characters are in UTF-16.
   * An 8 Bit Field "x" representing "a" as byte needs:
   * <b>i8 x = 'a'; or i8 x = 0x61;</b>
   */
  CHR("chr"),
  BOOL("bool"),
  /** Text in UTF-16, unveränderlich. */
  STR("str");

  private final String keyword;

  IppTokenKind(){this(null);};
  IppTokenKind(String keyword){this.keyword = keyword;}

  public static IppTokenKind getMappedType(String keyword){
    return Arrays.stream(IppTokenKind.values())
        .filter(token -> token.keyword!=null && token.keyword.equals(keyword))
        .findFirst()
        .orElse(IppTokenKind.IDENT);
  }
}
