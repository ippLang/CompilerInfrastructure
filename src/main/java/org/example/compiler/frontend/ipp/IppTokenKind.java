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
  /**
   * String are in UTF-16.
   * An UTF-8 Array needs:
   * u8[] x = u8"Text"
   */
  STRING_LITERAL(null),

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
  BANG(null),
  BANG_EQUAL(null),
  LESS(null),
  LESS_EQUAL(null),
  GREATER(null),
  GREATER_EQUAL(null),
  AND_AND(null),
  OR_OR(null),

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

  I8("i8"),
  I16("i16"),
  I32("i32"),
  I64("i64"),
  U8("u8"),
  U16("16"),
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
  BOOL("bool");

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
