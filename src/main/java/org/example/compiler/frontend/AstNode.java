package org.example.compiler.frontend;

import java.util.List;
import org.example.compiler.common.SourceSpan;

/**
 * Ein Knoten im abstrakten Syntaxbaum (AST) – die Baumdarstellung des Programms, die der {@link Parser}
 * aus den Tokens baut.
 *
 * <p>"Abstrakt" heißt: Klammern, Semikolons und Schlüsselwörter sind weg, übrig bleibt nur die Struktur. Aus
 * {@code if (x > 0) { return x; }} wird:
 *
 * <pre>
 * If
 * ├── condition: Binary ">"
 * │              ├── Variable "x"
 * │              └── Number 0
 * └── then:      Block
 *                └── Return
 *                    └── Variable "x"
 * </pre>
 *
 * <p>Die Rangfolge der Operatoren steckt in der Form des Baums: {@code 1 + 2 * 3} wird zu {@code Plus(1,
 * Mal(2, 3))}, weil {@code *} stärker bindet.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Die konkreten Knoten sind sprachspezifisch. Mit modernem Java bieten sich ein {@code sealed interface}
 * pro Knotengruppe und ein {@code record} pro Knotenart an:
 *
 * <pre>{@code
 * sealed interface Expr extends AstNode permits Number, Variable, Binary, Call {}
 * record Number(long value, SourceSpan span) implements Expr { ... }
 * record Variable(String name, SourceSpan span) implements Expr { ... }
 * record Binary(Expr left, String operator, Expr right, SourceSpan span) implements Expr { ... }
 *
 * sealed interface Stmt extends AstNode permits Let, Assign, If, While, Return, Block {}
 * }</pre>
 *
 * <p>Spätere Phasen verarbeiten den Baum dann mit {@code switch} und Pattern Matching ({@code case
 * Binary(var l, var op, var r, var s) -> ...}). Das ersetzt das klassische Visitor-Pattern, das man in
 * älteren Büchern findet.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://craftinginterpreters.com/representing-code.html">Crafting Interpreters –
 *       Representing Code</a>
 *   <li><a href="https://en.wikipedia.org/wiki/Abstract_syntax_tree">Wikipedia – Abstract syntax tree</a>
 *   <li>Suchbegriffe: "Java sealed interfaces records pattern matching AST", "visitor pattern compiler"
 * </ul>
 */
public interface AstNode {

  /** Bereich im Quelltext vom ersten bis zum letzten Token dieses Knotens. */
  SourceSpan span();

  /** Direkte Kindknoten, z.B. linker und rechter Operand einer Rechnung. Nützlich für generische Durchläufe. */
  List<? extends AstNode> children();
}
