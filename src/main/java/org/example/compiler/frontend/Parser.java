package org.example.compiler.frontend;

import org.example.compiler.common.DiagnosticReporter;

/**
 * Zweiter Schritt des Frontends: holt die Tokens aus dem {@link TokenStream} und baut daraus den {@link
 * AstNode AST}, gemäß der Grammatik der Sprache.
 *
 * <h2>Grammatik</h2>
 *
 * <p>Vor dem Parser schreibt man die Grammatik auf – die Regeln, welche Token-Folgen erlaubt sind. Beispiel
 * für eine Mini-Sprache in EBNF-Schreibweise ({@code *} = beliebig oft, {@code ?} = optional, {@code |} =
 * oder):
 *
 * <pre>
 * program    = function* EOF ;
 * function   = "fn" IDENT "(" params? ")" block ;
 * block      = "{" statement* "}" ;
 * statement  = "let" IDENT "=" expr ";"
 *            | IDENT "=" expr ";"
 *            | "if" "(" expr ")" block ( "else" block )?
 *            | "while" "(" expr ")" block
 *            | "return" expr ";" ;
 * expr       = comparison ;
 * comparison = additive ( ( "==" | "!=" | "&lt;" | "&gt;" ) additive )* ;
 * additive   = term ( ( "+" | "-" ) term )* ;
 * term       = unary ( ( "*" | "/" ) unary )* ;
 * unary      = "-" unary | primary ;
 * primary    = NUMBER | IDENT | IDENT "(" args? ")" | "(" expr ")" ;
 * </pre>
 *
 * <p>Die Rangfolge der Operatoren steckt in der Verschachtelung: {@code term} (Punktrechnung) liegt tiefer
 * als {@code additive} (Strichrechnung) und bindet deshalb stärker.
 *
 * <h2>Umsetzung: rekursiver Abstieg</h2>
 *
 * <p>Der einfachste handgeschriebene Parser ("recursive descent") hat für jede Grammatikregel eine Methode:
 *
 * <pre>{@code
 * Expr additive() {
 *   Expr left = term();
 *   while (check(PLUS) || check(MINUS)) {
 *     Token operator = advance();
 *     Expr right = term();
 *     left = new Binary(left, operator.lexeme(), right, spanFrom(left, right));
 *   }
 *   return left;
 * }
 * }</pre>
 *
 * <p>Die Hilfsmethoden darin sind kurz: {@code check(K)} = {@code tokens.peek(0).kind() == K}, {@code
 * advance()} = {@code tokens.next()}.
 *
 * <p><b>Fehlerbehandlung:</b> Bei einem Syntaxfehler den Fehler melden und dann Tokens überspringen, bis ein
 * sicherer Wiederaufsetzpunkt kommt (z.B. nach {@code ;} oder vor {@code let}/{@code if}/{@code return}).
 * So findet ein Durchlauf mehrere Fehler ("panic mode recovery", "synchronize").
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://craftinginterpreters.com/parsing-expressions.html">Crafting Interpreters – Parsing
 *       Expressions</a> (rekursiver Abstieg und Fehlerbehandlung in Java)
 *   <li><a href="https://craftinginterpreters.com/statements-and-state.html">Crafting Interpreters –
 *       Statements and State</a>
 *   <li><a href="https://journal.stuffwithstuff.com/2011/03/19/pratt-parsers-expression-parsing-made-easy/">Pratt
 *       Parsers: Expression Parsing Made Easy</a> (elegante Alternative für Ausdrücke mit vielen Operatoren)
 *   <li><a href="https://llvm.org/docs/tutorial/MyFirstLanguageFrontend/LangImpl02.html">Kaleidoscope Kapitel
 *       2 – Parser and AST</a>
 *   <li><a href="https://en.wikipedia.org/wiki/Recursive_descent_parser">Wikipedia – Recursive descent
 *       parser</a>
 *   <li>Suchbegriffe: "EBNF grammar", "operator precedence parsing", "precedence climbing", "panic mode error
 *       recovery"
 * </ul>
 *
 * @param <A> Wurzelknoten des AST, z.B. {@code MiniProgram}
 */
public interface Parser<A extends AstNode> {

  A parse(TokenStream tokens, DiagnosticReporter diagnostics);
}
