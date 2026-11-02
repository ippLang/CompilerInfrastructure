package org.example.compiler.frontend.ipp;

import static org.example.compiler.frontend.ipp.IppTokenKind.EOF;
import static org.example.compiler.frontend.ipp.IppTokenKind.EQUAL;
import static org.example.compiler.frontend.ipp.IppTokenKind.I32;
import static org.example.compiler.frontend.ipp.IppTokenKind.IDENT;
import static org.example.compiler.frontend.ipp.IppTokenKind.INT_LITERAL;
import static org.example.compiler.frontend.ipp.IppTokenKind.SEMICOLON;
import static org.example.compiler.frontend.ipp.IppTokenKind.STRING_LITERAL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.example.compiler.common.FileSource;
import org.example.compiler.common.ListDiagnosticReporter;
import org.example.compiler.frontend.Token;
import org.example.compiler.frontend.TokenKind;
import org.example.compiler.testing.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Jeder Test bricht nach 2 Sekunden ab – eine Endlosschleife im Lexer lässt den Test scheitern statt hängen. */
@Stage("M1")
@Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
public class IppLexerTest {

  @Test
  public void tokenizesSimpleDeclaration() {
    FileSource source = new FileSource(Path.of("test.ipp"), "i32 x = 1;");
    ListDiagnosticReporter diagnostics = new ListDiagnosticReporter();

    List<Token> tokens = new IppLexer().readAllTokens(source, diagnostics);

    assertEquals(
        List.of(I32, IDENT, EQUAL, INT_LITERAL, SEMICOLON, EOF),
        tokens.stream().map(Token::kind).toList());
    assertFalse(diagnostics.hasErrors());
  }

  // ---------------------------------------------------------------------------------------------
  // String-Literale. In den Kommentaren steht jeweils der i++-Quelltext, wie er in der Datei stünde.
  // ---------------------------------------------------------------------------------------------

  private final ListDiagnosticReporter diagnostics = new ListDiagnosticReporter();

  private List<Token> lex(String code) {
    return new IppLexer().readAllTokens(new FileSource(Path.of("test.ipp"), code), diagnostics);
  }

  private static List<TokenKind> kinds(List<Token> tokens) {
    return tokens.stream().map(Token::kind).toList();
  }

  @Test
  public void stringLiteralSimple() {
    // "abc";
    List<Token> tokens = lex("\"abc\";");

    assertEquals(List.of(STRING_LITERAL, SEMICOLON, EOF), kinds(tokens));
    assertEquals("\"abc\"", tokens.get(0).lexeme());
    assertFalse(diagnostics.hasErrors());
  }

  @Test
  public void stringLiteralEmptyIsNotATextBlock() {
    // "";
    List<Token> tokens = lex("\"\";");

    assertEquals(List.of(STRING_LITERAL, SEMICOLON, EOF), kinds(tokens));
    assertEquals("\"\"", tokens.get(0).lexeme());
    assertFalse(diagnostics.hasErrors());
  }

  @Test
  public void stringLiteralWithEscapedQuote() {
    // "a\"b";
    List<Token> tokens = lex("\"a\\\"b\";");

    assertEquals(List.of(STRING_LITERAL, SEMICOLON, EOF), kinds(tokens));
    assertEquals("\"a\\\"b\"", tokens.get(0).lexeme());
    assertFalse(diagnostics.hasErrors());
  }

  @Test
  public void stringLiteralContinuesOnNextLineAfterBackslash() {
    // "ab\
    // c";
    List<Token> tokens = lex("\"ab\\\nc\";");

    assertEquals(List.of(STRING_LITERAL, SEMICOLON, EOF), kinds(tokens));
    assertFalse(diagnostics.hasErrors());
  }

  @Test
  public void stringLiteralWithLineBreakIsError() {
    // "ab
    // c";
    lex("\"ab\nc\";");

    assertTrue(diagnostics.hasErrors());
  }

  @Test
  public void stringLiteralUnterminatedIsError() {
    // "abc
    lex("\"abc");

    assertTrue(diagnostics.hasErrors());
  }

  // ---------------------------------------------------------------------------------------------
  // Textblöcke – werden ebenfalls als STRING_LITERAL geliefert.
  // ---------------------------------------------------------------------------------------------

  @Test
  public void textBlockOverSeveralLines() {
    // """
    // Hallo "Welt"
    // """;
    String code = "\"\"\"\nHallo \"Welt\"\n\"\"\";";
    List<Token> tokens = lex(code);

    assertEquals(List.of(STRING_LITERAL, SEMICOLON, EOF), kinds(tokens));
    assertEquals("\"\"\"\nHallo \"Welt\"\n\"\"\"", tokens.get(0).lexeme());
    assertFalse(diagnostics.hasErrors());
  }

  @Test
  public void textBlockUnterminatedIsError() {
    // """
    // Hallo
    lex("\"\"\"\nHallo");

    assertTrue(diagnostics.hasErrors());
  }
}
