package org.example.compiler.frontend;

/**
 * Die Art eines {@link Token}s, z.B. "Bezeichner", "Zahl", "Pluszeichen", "Schlüsselwort if".
 *
 * <p>Jede Sprache hat ihre eigenen Token-Arten, deshalb ist das ein Interface. Man implementiert es mit einem
 * {@code enum} – die Methode {@link #name()} hat jedes Enum automatisch:
 *
 * <pre>{@code
 * enum MiniTokenKind implements TokenKind {
 *   // Einzelzeichen
 *   LEFT_PAREN, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE, SEMICOLON, COMMA,
 *   PLUS, MINUS, STAR, SLASH,
 *   // Ein- oder Zweizeichen
 *   EQUAL, EQUAL_EQUAL, BANG, BANG_EQUAL, LESS, LESS_EQUAL, GREATER, GREATER_EQUAL,
 *   // Literale und Namen
 *   IDENTIFIER, NUMBER,
 *   // Schlüsselwörter
 *   FN, LET, IF, ELSE, WHILE, RETURN,
 *   // Ende der Datei
 *   EOF
 * }
 * }</pre>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://craftinginterpreters.com/scanning.html">Crafting Interpreters – Scanning</a>,
 *       Abschnitt "Token type" (fast genau dieses Enum)
 * </ul>
 */
public interface TokenKind {

  String name();
}
