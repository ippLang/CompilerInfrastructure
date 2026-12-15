package org.example.compiler.frontend.ipp;

import static org.example.compiler.frontend.ipp.IppTokenKind.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.example.compiler.common.Diagnostic.Severity;
import org.example.compiler.common.FileSource;
import org.example.compiler.common.ListDiagnosticReporter;
import org.example.compiler.frontend.Token;
import org.example.compiler.frontend.TokenKind;
import org.example.compiler.testing.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Checks which tokens the lexer produces, one feature of the language at a time. */
@Stage("M1")
@Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
public class IppLexerTokenTest {

  private final ListDiagnosticReporter diagnostics = new ListDiagnosticReporter();

  private List<Token> lex(String code) {
    return new IppLexer().readAllTokens(new FileSource(Path.of("test.ipp"), code), diagnostics);
  }

  private List<TokenKind> kinds(String code) {
    return lex(code).stream().map(Token::kind).toList();
  }

  /** The code must be exactly one token of the given kind, followed by EOF. */
  private void assertSingleToken(String code, IppTokenKind kind) {
    List<Token> tokens = lex(code);
    assertEquals(List.of(kind, EOF), tokens.stream().map(Token::kind).toList(), "kinds of " + code);
    assertEquals(code, tokens.get(0).lexeme(), "lexeme of " + code);
    assertNoErrors();
  }

  private void assertKinds(String code, TokenKind... expected) {
    assertEquals(List.of(expected), kinds(code), "kinds of " + code);
    assertNoErrors();
  }

  /** The lexer must report at least one error for this code (the tokens it returns do not matter). */
  private void assertLexError(String code) {
    lex(code);
    assertTrue(diagnostics.hasErrors(), () -> "expected an error for " + code);
  }

  private void assertNoErrors() {
    assertFalse(diagnostics.hasErrors(), () -> "unexpected errors: " + diagnostics.diagnostics());
  }

  // ---------------------------------------------------------------------------------------------
  // Keywords and identifiers (spec 2.2, 2.3)
  // ---------------------------------------------------------------------------------------------

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource(delimiterString = " -> ", value = {
      "fn -> FN", "const -> CONST", "return -> RETURN", "if -> IF", "else -> ELSE",
      "while -> WHILE", "for -> FOR", "break -> BREAK", "continue -> CONTINUE", "goto -> GOTO", "null -> NULL",
      "true -> TRUE", "false -> FALSE", "defer -> DEFER",
      "switch -> SWITCH", "case -> CASE", "default -> DEFAULT", "yield -> YIELD", "match -> MATCH",
      "class -> CLASS", "new -> NEW", "delete -> DELETE", "this -> THIS", "with -> WITH", "as -> AS",
      "import -> IMPORT", "export -> EXPORT", "protected -> PROTECTED",
      "extends -> EXTENDS", "implements -> IMPLEMENTS", "interface -> INTERFACE", "abstract -> ABSTRACT",
      "final -> FINAL", "override -> OVERRIDE", "super -> SUPER",
      "static -> STATIC", "unsafe_static -> UNSAFE_STATIC", "instanceof -> INSTANCEOF", "unsafe_cast -> UNSAFE_CAST",
      "cast -> CAST", "ref -> REF", "primitive_type -> PRIMITIVE_TYPE", "primitive_num -> PRIMITIVE_NUM",
      "synchronized -> SYNCHRONIZED", "volatile -> VOLATILE", "threadlocker -> THREADLOCKER", "lambda -> LAMBDA",
      "DLL_PATH -> DLL_PATH", "import_from -> IMPORT_FROM",
      "i8 -> I8", "i16 -> I16", "i32 -> I32", "i64 -> I64",
      "u8 -> U8", "u16 -> U16", "u32 -> U32", "u64 -> U64",
      "f32 -> F32", "f64 -> F64", "chr -> CHR", "bool -> BOOL", "str -> STR"
  })
  public void keyword(String code, IppTokenKind kind) {
    assertSingleToken(code, kind);
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "counter", "_tmp2", "_", "größe", "CamelCase",
      "iffy", "i32value", "u8value", "u8copy", "format", "classic", "newer", "within", "asset", "gotoX", "nullable",
      "important", "exports", "protect", "superb", "finally", "overrides", "abstraction", "extend",
      "statics", "unsafe", "unsafe_casting", "unsafe_", "unsafe_statics", "unsafestatic",
      "synchronize", "volatility", "lambdas", "dll_path", "DLL_PATHS", "DLL", "import_fromX", "importfrom",
      "deleted", "refs", "casting", "primitive", "primitive_types", "primitive_number", "Delete", "Ref", "Cast",
      "deferx", "deferred", "Defer", "_defer",
      "switchx", "Switch", "cases", "defaults", "yielded", "matches", "Match", "threadlock", "threadlockers",
      "_1000"
  })
  public void identifier(String code) {
    assertSingleToken(code, IDENT);
  }

  @Test
  public void identifierCannotStartWithDigit() {
    assertLexError("2fast");   // a letter directly after a number literal is an error (spec 2.4)
  }

  @ParameterizedTest
  @ValueSource(strings = {"`", "\\", "€", "price€", "…"})
  public void illegalCharacterIsAnError(String code) {
    assertLexError(code);
  }

  // ---------------------------------------------------------------------------------------------
  // Operators and punctuation (spec 2.9)
  // ---------------------------------------------------------------------------------------------

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource(delimiterString = " -> ", value = {
      "+ -> PLUS", "- -> MINUS", "* -> STAR", "/ -> SLASH", "% -> PERCENT",
      "= -> EQUAL", "+= -> PLUS_EQUAL", "-= -> MINUS_EQUAL", "*= -> STAR_EQUAL", "/= -> SLASH_EQUAL",
      "++ -> PLUS_PLUS", "-- -> MINUS_MINUS",
      "== -> EQUAL_EQUAL", "!= -> NOT_EQUAL", "< -> LESS", "<= -> LESS_EQUAL", "> -> GREATER", ">= -> GREATER_EQUAL",
      "&& -> AND_AND", "|| -> OR_OR", "! -> NOT", "@ -> AT", "& -> AMPERSAND", "-> -> ARROW",
      "( -> LEFT_PAREN", ") -> RIGHT_PAREN", "{ -> LEFT_BRACE", "} -> RIGHT_BRACE",
      "[ -> LEFT_BRACKET", "] -> RIGHT_BRACKET", "', ' -> COMMA", "; -> SEMICOLON", ". -> DOT", ": -> COLON",
      "| -> PIPE", "^ -> CARET", "~ -> TILDE", "<< -> LESS_LESS", "<<< -> LESS_LESS_LESS",
      "&= -> AMPERSAND_EQUAL", "|= -> PIPE_EQUAL", "^= -> CARET_EQUAL",
      "<<= -> LESS_LESS_EQUAL", "<<<= -> LESS_LESS_LESS_EQUAL", "... -> ELLIPSIS", "$ -> DOLLAR",
      "? -> QUESTION"
  })
  public void operator(String code, IppTokenKind kind) {
    assertSingleToken(code.strip(), kind);
  }

  @Test
  public void longestMatchWins() {
    assertKinds("a+++b", IDENT, PLUS_PLUS, PLUS, IDENT, EOF);
    assertKinds("a==b", IDENT, EQUAL_EQUAL, IDENT, EOF);
    assertKinds("a= =b", IDENT, EQUAL, EQUAL, IDENT, EOF);
    assertKinds("a<=b", IDENT, LESS_EQUAL, IDENT, EOF);
    assertKinds("!a", NOT, IDENT, EOF);
    assertKinds("a-=-b", IDENT, MINUS_EQUAL, MINUS, IDENT, EOF);
    assertKinds("a&&!b", IDENT, AND_AND, NOT, IDENT, EOF);
    assertKinds("&&&b", AND_AND, AMPERSAND, IDENT, EOF);
    assertKinds("a<<=b", IDENT, LESS_LESS_EQUAL, IDENT, EOF);
    assertKinds("a<<<=b", IDENT, LESS_LESS_LESS_EQUAL, IDENT, EOF);
    assertKinds("a<<<<b", IDENT, LESS_LESS_LESS, LESS, IDENT, EOF);
    assertKinds("....", ELLIPSIS, DOT, EOF);
  }

  /** There is no token for {@code >>}, {@code >>=}, {@code >>>} and {@code >>>=}; the parser joins them (spec 2.9). */
  @Test
  public void rightShiftIsSeveralTokens() {
    assertKinds("a >> b", IDENT, GREATER, GREATER, IDENT, EOF);
    assertKinds("a >>= b", IDENT, GREATER, GREATER_EQUAL, IDENT, EOF);
    assertKinds("a >>> b", IDENT, GREATER, GREATER, GREATER, IDENT, EOF);
    assertKinds("a >>>= b", IDENT, GREATER, GREATER, GREATER_EQUAL, IDENT, EOF);
    assertKinds("a>>=b", IDENT, GREATER, GREATER_EQUAL, IDENT, EOF);
  }

  @Test
  public void leftShiftAndRotation() {
    assertKinds("a <<<= b", IDENT, LESS_LESS_LESS_EQUAL, IDENT, EOF);
    assertKinds("a << b", IDENT, LESS_LESS, IDENT, EOF);
    assertKinds("a <<< b", IDENT, LESS_LESS_LESS, IDENT, EOF);
  }

  @Test
  public void bitOperations() {
    assertKinds("a | b ^ ~c", IDENT, PIPE, IDENT, CARET, TILDE, IDENT, EOF);
    assertKinds("a &= b", IDENT, AMPERSAND_EQUAL, IDENT, EOF);
    assertKinds("a |= b", IDENT, PIPE_EQUAL, IDENT, EOF);
    assertKinds("a ^= b", IDENT, CARET_EQUAL, IDENT, EOF);
    assertKinds("~Counter()", TILDE, IDENT, LEFT_PAREN, RIGHT_PAREN, EOF);
  }

  @Test
  public void variableTypeListAndPattern() {
    assertKinds("<A...>", LESS, IDENT, ELLIPSIS, GREATER, EOF);
    assertKinds("work(args...)", IDENT, LEFT_PAREN, IDENT, ELLIPSIS, RIGHT_PAREN, EOF);
    assertKinds("$0 - $39", DOLLAR, INT_LITERAL, MINUS, DOLLAR, INT_LITERAL, EOF);
    assertKinds("{$0 - $39 = $}",
        LEFT_BRACE, DOLLAR, INT_LITERAL, MINUS, DOLLAR, INT_LITERAL, EQUAL, DOLLAR, RIGHT_BRACE, EOF);
  }

  // ---------------------------------------------------------------------------------------------
  // Whitespace and comments (spec 1, 2.1)
  // ---------------------------------------------------------------------------------------------

  @Test
  public void whitespaceSeparatesTokens() {
    assertKinds("i32\tx\n=\n1 ;", I32, IDENT, EQUAL, INT_LITERAL, SEMICOLON, EOF);
    assertKinds("c + = 2;", IDENT, PLUS, EQUAL, INT_LITERAL, SEMICOLON, EOF);   // not the token +=
  }

  @Test
  public void commentIsSkipped() {
    assertKinds("i32 x; // comment", I32, IDENT, SEMICOLON, EOF);
    assertKinds("// only a comment", EOF);
    assertKinds("a // comment\nb", IDENT, IDENT, EOF);
  }

  @Test
  public void slashAloneIsDivision() {
    assertKinds("a / b", IDENT, SLASH, IDENT, EOF);
    assertKinds("a /= b", IDENT, SLASH_EQUAL, IDENT, EOF);
  }

  @Test
  public void conditionalOperatorTokens() {
    assertKinds("ok ? 1 : 2", IDENT, QUESTION, INT_LITERAL, COLON, INT_LITERAL, EOF);
    assertKinds("a?b:c", IDENT, QUESTION, IDENT, COLON, IDENT, EOF);
  }

  /** A block comment yields no token; it separates tokens like whitespace (spec 2.1). */
  @Test
  public void blockCommentIsSkipped() {
    assertKinds("/* note */", EOF);
    assertKinds("/**/", EOF);
    assertKinds("i32 /* a */ x;", I32, IDENT, SEMICOLON, EOF);
    assertKinds("i32/**/x", I32, IDENT, EOF);   // not the identifier i32x
    assertKinds("+/* c */=", PLUS, EQUAL, EOF);   // not the token +=
    assertKinds("a /* line 1\nline 2 */ b", IDENT, IDENT, EOF);
    assertKinds("/* // */ a", IDENT, EOF);   // // has no meaning in a block comment
    assertKinds("// /* \na", IDENT, EOF);   // /* has no meaning in a line comment
    assertKinds("/*/ still a comment */ a", IDENT, EOF);
  }

  /** Block comments do not nest: the comment ends at the first {@code *}{@code /} (spec 2.1, clarification). */
  @Test
  public void blockCommentsDoNotNest() {
    assertKinds("/* a /* b */ c */", IDENT, STAR, SLASH, EOF);
  }

  @Test
  public void blockCommentInLiteralIsText() {
    assertKinds("\"/* no comment */\"", STRING_LITERAL, EOF);
  }

  /** A line break inside a block comment is a line break: the next token is on the next line (spec 2.1). */
  @Test
  public void lineBreakInBlockCommentCounts() {
    List<Token> tokens = lex("a /* x\ny */ b");
    assertPosition(tokens.get(1), 2, 6);   // b
    assertNoErrors();
  }

  @ParameterizedTest
  @ValueSource(strings = {"/* never closed", "a /* never\nclosed", "/*/", "/* a */ /* b"})
  public void unterminatedBlockCommentIsAnError(String code) {
    assertLexError(code);
  }

  /** The error of an unterminated block comment is reported on the line of its {@code /*} (test README). */
  @Test
  public void unterminatedBlockCommentIsReportedOnItsFirstLine() {
    lex("a\n/* never\nclosed\n");
    assertTrue(diagnostics.hasErrors(), "expected an error");
    Set<Integer> errorLines = diagnostics.diagnostics(Severity.ERROR).stream()
        .map(d -> d.span().line())
        .collect(Collectors.toSet());
    assertEquals(Set.of(2), errorLines, "lines of all errors");
  }

  @Test
  public void windowsLineEndingsAreLineBreaks(@TempDir Path dir) throws IOException {
    Path file = dir.resolve("crlf.ipp");
    Files.writeString(file, "i32 x = 1;\r\nx++;\r\n");

    List<Token> tokens = new IppLexer().readAllTokens(FileSource.read(file), diagnostics);

    assertEquals(List.of(I32, IDENT, EQUAL, INT_LITERAL, SEMICOLON, IDENT, PLUS_PLUS, SEMICOLON, EOF),
        tokens.stream().map(Token::kind).toList());
    assertEquals(2, tokens.get(5).span().line(), "x in the second line");
    assertEquals(1, tokens.get(5).span().column(), "x at the start of the second line");
    assertNoErrors();
  }

  @Test
  public void tokensKnowTheirPosition() {
    List<Token> tokens = lex("i32 x = 1;\nx++;");

    assertPosition(tokens.get(0), 1, 1);   // i32
    assertPosition(tokens.get(1), 1, 5);   // x
    assertPosition(tokens.get(3), 1, 9);   // 1
    assertPosition(tokens.get(5), 2, 1);   // x
    assertPosition(tokens.get(6), 2, 2);   // ++
    assertNoErrors();
  }

  private static void assertPosition(Token token, int line, int column) {
    assertEquals(line, token.span().line(), "line of '" + token.lexeme() + "'");
    assertEquals(column, token.span().column(), "column of '" + token.lexeme() + "'");
  }

  // ---------------------------------------------------------------------------------------------
  // Number literals (spec 2.4, 2.5)
  // ---------------------------------------------------------------------------------------------

  @ParameterizedTest
  @ValueSource(strings = {
      "0", "1234", "0xFF", "0xaBcD", "0xff", "0x1f", "0b1010", "0o17", "1_000_000", "0xFF_FF", "0b1111_0000", "017",
      "18446744073709551615", "1000_000", "1_000000", "0xF_FFF", "0b1_0_1", "0o7_77"
  })
  public void integerLiteral(String code) {
    assertSingleToken(code, INT_LITERAL);
  }

  @ParameterizedTest
  @ValueSource(strings = {"3.14", "3.", "0.5", ".5", "1.5e10", "2e-3", "1e5", "1e+5", "3.e5", ".5e3", "1_000.5",
      "0.000_1", "1_000.000_1", "0.000000_1", "1e0_100", "2e-0_010"})
  public void doubleLiteral(String code) {
    assertSingleToken(code, DOUBLE_LITERAL);
  }

  @ParameterizedTest
  @ValueSource(strings = {"3.14f", "1f", "3.f", "1.5e3f", ".5f", "1_000f"})
  public void floatLiteral(String code) {
    assertSingleToken(code, FLOAT_LITERAL);
  }

  /** Longest match (spec 2): the literal ends at the first character that cannot belong to it. */
  @ParameterizedTest
  @ValueSource(strings = {
      "2fast", "0b12", "0o78", "0xFFg", "3.x", "1.5.3", "1fx", "0b1f",   // a letter, digit or . right after a literal
      "1E5", "1F", "0XFF", "0B1", "0O7",                                  // prefixes, e and f are lower case only
      "0x", "0b", "0o", "1e", "1e+",                                      // incomplete literal
      "1__000", "0xF__F", "100_", "0x_FF", "10_0", "1_0000", "0._1", "3._", "1_000_.5", "0.00_01", "1e1_00"
  })
  public void invalidNumberLiteral(String code) {
    assertLexError(code);
  }

  @Test
  public void negativeNumberIsMinusAndLiteral() {
    assertKinds("-5", MINUS, INT_LITERAL, EOF);
  }

  @Test
  public void memberAccessIsNotANumber() {
    assertKinds("x.length", IDENT, DOT, IDENT, EOF);
    assertKinds("a[0].x", IDENT, LEFT_BRACKET, INT_LITERAL, RIGHT_BRACKET, DOT, IDENT, EOF);
  }

  // ---------------------------------------------------------------------------------------------
  // Character literals (spec 2.6, 2.8)
  // ---------------------------------------------------------------------------------------------

  @ParameterizedTest
  @ValueSource(strings = {"'A'", "'ä'", "' '", "'\"'", "'\\n'", "'\\t'", "'\\r'", "'\\0'", "'\\\\'", "'\\''",
      "'\\u20AC'"})
  public void charLiteral(String code) {
    assertSingleToken(code, CHAR_LITERAL);
  }

  // ---------------------------------------------------------------------------------------------
  // String literals (spec 2.7, 2.8) – more cases in IppLexerTest
  // ---------------------------------------------------------------------------------------------

  @ParameterizedTest
  @ValueSource(strings = {"\"\"", "\"abc\"", "\"a\\\"b\"", "\"\\u00E4\"", "\"// no comment\"", "\"😀\""})
  public void stringLiteral(String code) {
    assertSingleToken(code, STRING_LITERAL);
  }

  @ParameterizedTest
  @ValueSource(strings = {"u8\"\"", "u8\"abc\"", "u8\"äb\"", "u8\"\\n\"", "u8\"\"\"\ntext\n\"\"\""})
  public void u8StringLiteral(String code) {
    assertSingleToken(code, U8_STRING_LITERAL);
  }

  @Test
  public void textBlockIsAStringLiteral() {
    assertSingleToken("\"\"\"\nline\n\"\"\"", STRING_LITERAL);
  }

  @Test
  public void u8AsTypeIsNotAString() {
    assertKinds("u8[] b = u8\"x\";", U8, LEFT_BRACKET, RIGHT_BRACKET, IDENT, EQUAL, U8_STRING_LITERAL, SEMICOLON, EOF);
  }

  // ---------------------------------------------------------------------------------------------
  // Statements and constructs built from several tokens
  // ---------------------------------------------------------------------------------------------

  @Test
  public void functionDeclaration() {
    assertKinds("fn i64 add(i64 a, i64 b) { return a + b; }",
        FN, I64, IDENT, LEFT_PAREN, I64, IDENT, COMMA, I64, IDENT, RIGHT_PAREN,
        LEFT_BRACE, RETURN, IDENT, PLUS, IDENT, SEMICOLON, RIGHT_BRACE, EOF);
  }

  @Test
  public void constantDeclaration() {
    assertKinds("const i32 MAX = 100;", CONST, I32, IDENT, EQUAL, INT_LITERAL, SEMICOLON, EOF);
  }

  @Test
  public void forLoop() {
    assertKinds("for (i32 i = 0; i < 10; i++) { }",
        FOR, LEFT_PAREN, I32, IDENT, EQUAL, INT_LITERAL, SEMICOLON, IDENT, LESS, INT_LITERAL, SEMICOLON,
        IDENT, PLUS_PLUS, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE, EOF);
  }

  @Test
  public void cast() {
    assertKinds("cast<i64>(x)", CAST, LESS, I64, GREATER, LEFT_PAREN, IDENT, RIGHT_PAREN, EOF);
  }

  @Test
  public void deleteAndReference() {
    assertKinds("delete box;", DELETE, IDENT, SEMICOLON, EOF);
    assertKinds("swap(ref x, ref y)", IDENT, LEFT_PAREN, REF, IDENT, COMMA, REF, IDENT, RIGHT_PAREN, EOF);
  }

  /** {@code defer} is one keyword token; a longer word that starts with it is one identifier (spec 2, 2.3). */
  @Test
  public void deferKeyword() {
    assertKinds("defer delete p;", DEFER, DELETE, IDENT, SEMICOLON, EOF);
    assertKinds("defer { close(f); }", DEFER, LEFT_BRACE, IDENT, LEFT_PAREN, IDENT, RIGHT_PAREN, SEMICOLON,
        RIGHT_BRACE, EOF);
    assertKinds("deferx", IDENT, EOF);
    assertKinds("deferdelete p;", IDENT, IDENT, SEMICOLON, EOF);   // longest match: not defer followed by delete
  }

  @Test
  public void typeParameterKinds() {
    assertKinds("<primitive_type C, primitive_num D>",
        LESS, PRIMITIVE_TYPE, IDENT, COMMA, PRIMITIVE_NUM, IDENT, GREATER, EOF);
  }

  @Test
  public void labelsAndGoto() {
    assertKinds("retry:", IDENT, COLON, EOF);
    assertKinds("goto retry;", GOTO, IDENT, SEMICOLON, EOF);
    assertKinds("break outer;", BREAK, IDENT, SEMICOLON, EOF);
    assertKinds("continue outer;", CONTINUE, IDENT, SEMICOLON, EOF);
  }

  @Test
  public void arrayLiteralAndIndex() {
    assertKinds("i32[] a = { 1, 2 };",
        I32, LEFT_BRACKET, RIGHT_BRACKET, IDENT, EQUAL, LEFT_BRACE, INT_LITERAL, COMMA, INT_LITERAL, RIGHT_BRACE,
        SEMICOLON, EOF);
    assertKinds("a[i] = 1;", IDENT, LEFT_BRACKET, IDENT, RIGHT_BRACKET, EQUAL, INT_LITERAL, SEMICOLON, EOF);
  }

  @Test
  public void classAndObjects() {
    assertKinds("class Counter { }", CLASS, IDENT, LEFT_BRACE, RIGHT_BRACE, EOF);
    assertKinds("Counter c = new Counter();",
        IDENT, IDENT, EQUAL, NEW, IDENT, LEFT_PAREN, RIGHT_PAREN, SEMICOLON, EOF);
    assertKinds("this.k();", THIS, DOT, IDENT, LEFT_PAREN, RIGHT_PAREN, SEMICOLON, EOF);
  }

  @Test
  public void pointers() {
    assertKinds("@i32 p = &x;", AT, I32, IDENT, EQUAL, AMPERSAND, IDENT, SEMICOLON, EOF);
    assertKinds("@p = 7;", AT, IDENT, EQUAL, INT_LITERAL, SEMICOLON, EOF);
    assertKinds("@@i32 pp = &p;", AT, AT, I32, IDENT, EQUAL, AMPERSAND, IDENT, SEMICOLON, EOF);
    assertKinds("@(i32[]) a;", AT, LEFT_PAREN, I32, LEFT_BRACKET, RIGHT_BRACKET, RIGHT_PAREN, IDENT, SEMICOLON, EOF);
  }

  @Test
  public void pointerArithmeticAndNull() {
    assertKinds("@(p + 1)", AT, LEFT_PAREN, IDENT, PLUS, INT_LITERAL, RIGHT_PAREN, EOF);
    assertKinds("p[i] = 1;", IDENT, LEFT_BRACKET, IDENT, RIGHT_BRACKET, EQUAL, INT_LITERAL, SEMICOLON, EOF);
    assertKinds("i64 d = q - &a[0];",
        I64, IDENT, EQUAL, IDENT, MINUS, AMPERSAND, IDENT, LEFT_BRACKET, INT_LITERAL, RIGHT_BRACKET, SEMICOLON, EOF);
    assertKinds("@i32 p = null;", AT, I32, IDENT, EQUAL, NULL, SEMICOLON, EOF);
    assertKinds("p != null", IDENT, NOT_EQUAL, NULL, EOF);
  }

  @Test
  public void arrow() {
    assertKinds("p->value", IDENT, ARROW, IDENT, EOF);
    assertKinds("n->next->value", IDENT, ARROW, IDENT, ARROW, IDENT, EOF);
    assertKinds("p->k();", IDENT, ARROW, IDENT, LEFT_PAREN, RIGHT_PAREN, SEMICOLON, EOF);
    assertKinds("a[1]->x", IDENT, LEFT_BRACKET, INT_LITERAL, RIGHT_BRACKET, ARROW, IDENT, EOF);
  }

  @Test
  public void arrowVersusMinusAndGreater() {
    assertKinds("x-->0", IDENT, MINUS_MINUS, GREATER, INT_LITERAL, EOF);   // "--" wins, no arrow
    assertKinds("a - >b", IDENT, MINUS, GREATER, IDENT, EOF);              // a space separates them
    assertKinds("a-=b", IDENT, MINUS_EQUAL, IDENT, EOF);
    assertKinds("a->b", IDENT, ARROW, IDENT, EOF);
  }

  @Test
  public void ampersandNextToAndAnd() {
    assertKinds("a && &b", IDENT, AND_AND, AMPERSAND, IDENT, EOF);
    assertKinds("&&&b", AND_AND, AMPERSAND, IDENT, EOF);
  }

  @Test
  public void mainSignature() {
    assertKinds("fn i64 main(i64 argc, @u8[] argv)",
        FN, I64, IDENT, LEFT_PAREN, I64, IDENT, COMMA, AT, U8, LEFT_BRACKET, RIGHT_BRACKET, IDENT, RIGHT_PAREN, EOF);
  }

  @Test
  public void modules() {
    assertKinds("import std.text;", IMPORT, IDENT, DOT, IDENT, SEMICOLON, EOF);
    assertKinds("import geometry.point as gp;", IMPORT, IDENT, DOT, IDENT, AS, IDENT, SEMICOLON, EOF);
    assertKinds("export fn i32 area() { }", EXPORT, FN, I32, IDENT, LEFT_PAREN, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE, EOF);
    assertKinds("protected const i32 LIMIT = 1;", PROTECTED, CONST, I32, IDENT, EQUAL, INT_LITERAL, SEMICOLON, EOF);
    assertKinds("export class Point { }", EXPORT, CLASS, IDENT, LEFT_BRACE, RIGHT_BRACE, EOF);
    assertKinds("text.fromUtf8(argv[1])",
        IDENT, DOT, IDENT, LEFT_PAREN, IDENT, LEFT_BRACKET, INT_LITERAL, RIGHT_BRACKET, RIGHT_PAREN, EOF);
  }

  @Test
  public void inheritance() {
    assertKinds("export abstract class Circle extends shape.Shape implements Drawable, Sized { }",
        EXPORT, ABSTRACT, CLASS, IDENT, EXTENDS, IDENT, DOT, IDENT, IMPLEMENTS, IDENT, COMMA, IDENT,
        LEFT_BRACE, RIGHT_BRACE, EOF);
    assertKinds("override fn f64 area() { }",
        OVERRIDE, FN, F64, IDENT, LEFT_PAREN, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE, EOF);
    assertKinds("abstract fn f64 area();", ABSTRACT, FN, F64, IDENT, LEFT_PAREN, RIGHT_PAREN, SEMICOLON, EOF);
    assertKinds("super(r);", SUPER, LEFT_PAREN, IDENT, RIGHT_PAREN, SEMICOLON, EOF);
    assertKinds("super.describe()", SUPER, DOT, IDENT, LEFT_PAREN, RIGHT_PAREN, EOF);
    assertKinds("interface Drawable { fn draw(); }",
        INTERFACE, IDENT, LEFT_BRACE, FN, IDENT, LEFT_PAREN, RIGHT_PAREN, SEMICOLON, RIGHT_BRACE, EOF);
  }

  @Test
  public void staticMembersAndCasts() {
    assertKinds("static i32 total = 0;", STATIC, I32, IDENT, EQUAL, INT_LITERAL, SEMICOLON, EOF);
    assertKinds("Counter.total", IDENT, DOT, IDENT, EOF);
    assertKinds("s instanceof Circle", IDENT, INSTANCEOF, IDENT, EOF);
    assertKinds("unsafe_cast<Circle>(s)", UNSAFE_CAST, LESS, IDENT, GREATER, LEFT_PAREN, IDENT, RIGHT_PAREN, EOF);
    assertKinds("unsafe_cast<shape.Circle>(s)",
        UNSAFE_CAST, LESS, IDENT, DOT, IDENT, GREATER, LEFT_PAREN, IDENT, RIGHT_PAREN, EOF);
  }

  @Test
  public void unsafeStatic() {
    assertKinds("unsafe_static Log out = Log.open();",
        UNSAFE_STATIC, IDENT, IDENT, EQUAL, IDENT, DOT, IDENT, LEFT_PAREN, RIGHT_PAREN, SEMICOLON, EOF);
    assertKinds("unsafe_static(Config, util.Log) Registry r",
        UNSAFE_STATIC, LEFT_PAREN, IDENT, COMMA, IDENT, DOT, IDENT, RIGHT_PAREN, IDENT, IDENT, EOF);
    assertKinds("export unsafe_static(Config) Registry r",
        EXPORT, UNSAFE_STATIC, LEFT_PAREN, IDENT, RIGHT_PAREN, IDENT, IDENT, EOF);
  }

  // ---------------------------------------------------------------------------------------------
  // Threads, lambdas, native libraries
  // ---------------------------------------------------------------------------------------------

  @Test
  public void synchronizedAndVolatile() {
    assertKinds("synchronized volatile i32 counter = 0;",
        SYNCHRONIZED, VOLATILE, I32, IDENT, EQUAL, INT_LITERAL, SEMICOLON, EOF);
    assertKinds("synchronized (from, to) { }",
        SYNCHRONIZED, LEFT_PAREN, IDENT, COMMA, IDENT, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE, EOF);
  }

  @Test
  public void lambdasAndFunctionPointers() {
    assertKinds("lambda i32 (i32 x) { return x; }",
        LAMBDA, I32, LEFT_PAREN, I32, IDENT, RIGHT_PAREN, LEFT_BRACE, RETURN, IDENT, SEMICOLON, RIGHT_BRACE, EOF);
    assertKinds("@fn (&i8, i8) f = &square;",
        AT, FN, LEFT_PAREN, AMPERSAND, I8, COMMA, I8, RIGHT_PAREN, IDENT, EQUAL, AMPERSAND, IDENT, SEMICOLON, EOF);
    assertKinds("fn swap(&i32 a, &i32 b)",
        FN, IDENT, LEFT_PAREN, AMPERSAND, I32, IDENT, COMMA, AMPERSAND, I32, IDENT, RIGHT_PAREN, EOF);
  }

  @Test
  public void nativeImports() {
    assertKinds("DLL_PATH kernel32 = \"kernel32.dll\";", DLL_PATH, IDENT, EQUAL, STRING_LITERAL, SEMICOLON, EOF);
    assertKinds("import_from kernel32.CreateThread as protected i64 createThread();",
        IMPORT_FROM, IDENT, DOT, IDENT, AS, PROTECTED, I64, IDENT, LEFT_PAREN, RIGHT_PAREN, SEMICOLON, EOF);
  }

  // ---------------------------------------------------------------------------------------------
  // Preprocessor directives: '#' directly followed by the name is one token
  // ---------------------------------------------------------------------------------------------

  @Test
  public void directives() {
    Map<String, IppTokenKind> directives = Map.ofEntries(
        Map.entry("#define", HASH_DEFINE), Map.entry("#undef", HASH_UNDEF),
        Map.entry("#ifdef", HASH_IFDEF), Map.entry("#ifndef", HASH_IFNDEF),
        Map.entry("#else", HASH_ELSE), Map.entry("#endif", HASH_ENDIF),
        Map.entry("#switch-start", HASH_SWITCH_START), Map.entry("#case", HASH_CASE),
        Map.entry("#default", HASH_DEFAULT), Map.entry("#switch-end", HASH_SWITCH_END),
        Map.entry("#target", HASH_TARGET), Map.entry("#arch", HASH_ARCH),
        Map.entry("#error", HASH_ERROR));
    directives.forEach(this::assertSingleToken);
  }

  @Test
  public void inlineDirectives() {
    assertKinds("const i32 X = #arch(x86_64: #<1 + 2>#, aarch64: 1);",
        CONST, I32, IDENT, EQUAL, HASH_ARCH, LEFT_PAREN, IDENT, COLON,
        HASH_LESS, INT_LITERAL, PLUS, INT_LITERAL, GREATER_HASH, COMMA,
        IDENT, COLON, INT_LITERAL, RIGHT_PAREN, SEMICOLON, EOF);
  }

  @Test
  public void directiveLines() {
    assertKinds("#define SQUARE(x) ((x) * (x))",
        HASH_DEFINE, IDENT, LEFT_PAREN, IDENT, RIGHT_PAREN,
        LEFT_PAREN, LEFT_PAREN, IDENT, RIGHT_PAREN, STAR, LEFT_PAREN, IDENT, RIGHT_PAREN, RIGHT_PAREN, EOF);
    assertKinds("#switch-start Target", HASH_SWITCH_START, IDENT, EOF);
    assertKinds("#case(win)", HASH_CASE, LEFT_PAREN, IDENT, RIGHT_PAREN, EOF);
    assertKinds("#error \"unsupported target\"", HASH_ERROR, STRING_LITERAL, EOF);
    assertKinds("a-b", IDENT, MINUS, IDENT, EOF);   // the '-' only belongs to a name after '#'
  }

  @ParameterizedTest
  @ValueSource(strings = {"#", "# define", "#foo", "#definex", "#Define", "#switch", "#if", "#if X"})
  public void unknownDirectiveIsAnError(String code) {
    lex(code);
    assertTrue(diagnostics.hasErrors(), () -> "expected an error for " + code);
  }

  @Test
  public void withBlock() {
    assertKinds("with n(k as outerK, getStart(5) as start) { }",
        WITH, IDENT, LEFT_PAREN, IDENT, AS, IDENT, COMMA,
        IDENT, LEFT_PAREN, INT_LITERAL, RIGHT_PAREN, AS, IDENT, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE, EOF);
    assertKinds("with n { }", WITH, IDENT, LEFT_BRACE, RIGHT_BRACE, EOF);
  }
}
