package org.example.compiler.frontend;

import org.example.compiler.common.SourceSpan;

/**
 * Ein "Wort" des Quelltexts – die kleinste Einheit, die eine Bedeutung hat.
 *
 * <p>Aus {@code while (i < 10)} werden die Tokens {@code [WHILE "while"] [LEFT_PAREN "("] [IDENTIFIER "i"]
 * [LESS "<"] [NUMBER "10"] [RIGHT_PAREN ")"]}. Leerzeichen und Kommentare werden keine Tokens – sie sind für
 * die Bedeutung egal.
 *
 * <p><b>Wozu?</b> Der Parser müsste sonst Zeichen für Zeichen arbeiten und sich um Leerzeichen, Kommentare
 * und mehrstellige Zahlen kümmern. Mit Tokens denkt er nur noch in "Wörtern".
 *
 * <h2>Umsetzung</h2>
 *
 * <pre>{@code
 * record MiniToken(TokenKind kind, String lexeme, SourceSpan span) implements Token {}
 * }</pre>
 *
 * <p>Den Zahlenwert eines {@code NUMBER}-Tokens kann man im Lexer schon ausrechnen (zusätzliches Feld) oder
 * erst im Parser mit {@code Long.parseLong(token.lexeme())}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://craftinginterpreters.com/scanning.html">Crafting Interpreters – Scanning</a>,
 *       Abschnitte "Lexemes and Tokens"
 *   <li><a href="https://en.wikipedia.org/wiki/Lexical_analysis">Wikipedia – Lexical analysis</a>
 * </ul>
 */
public interface Token {

  TokenKind kind();

  /** Der Originaltext des Tokens, z.B. {@code "while"} oder {@code "42"}. */
  String lexeme();

  /** Wo das Token im Quelltext steht – für Fehlermeldungen. */
  SourceSpan span();
}
