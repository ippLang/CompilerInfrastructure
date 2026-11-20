// ERZEUGT aus common/common.gen – nicht von Hand ändern.
package org.example.compiler.common;

/**
 * Ein Bereich im Quelltext, z.B. "Zeile 3, Spalte 5 bis 9". Jedes Token, jeder AST-Knoten und jede
 * Fehlermeldung trägt so einen Bereich mit sich.
 *
 * <p><b>Wozu?</b> Damit Fehlermeldungen auf die richtige Stelle zeigen können:
 *
 * <pre>
 * beispiel.mini:3:5: error: Variable 'y' ist nicht deklariert
 *     x = y + 1;
 *         ^
 * </pre>
 *
 * <p>Der Bereich wird einmal im {@link org.example.compiler.frontend.Lexer} berechnet und dann vom Parser an
 * die AST-Knoten weitergereicht (ein Knoten reicht vom Anfang seines ersten bis zum Ende seines letzten
 * Tokens).
 *
 * <p>{@code start} und {@code end} sind Zeichenpositionen im gesamten Text (zum Ausschneiden mit {@code
 * substring}); {@code line} und {@code column} sind für Menschen gedacht.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Der Lexer zählt beim Lesen mit: bei jedem {@code '\n'} wird die Zeile erhöht und die Spalte auf 1
 * zurückgesetzt. Alternativ speichert man nur Offsets und rechnet Zeile/Spalte erst bei der Fehlerausgabe
 * aus (Liste der Zeilenanfänge + Binärsuche).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://craftinginterpreters.com/scanning.html">Crafting Interpreters – Scanning</a> (zeigt,
 *       wie der Lexer die Zeilennummer mitführt)
 * </ul>
 *
 * @param start Offset des ersten Zeichens im Text (inklusive), beginnend bei 0
 * @param end Offset hinter dem letzten Zeichen (exklusive)
 * @param line Zeile von {@code start}, beginnend bei 1
 * @param column Spalte von {@code start}, beginnend bei 1
 */
public record SourceSpan(SourceFile file, int start, int end, int line, int column) {}
