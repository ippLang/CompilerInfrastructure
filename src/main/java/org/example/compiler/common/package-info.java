/**
 * Gemeinsame Typen, die alle Phasen brauchen: Quelldateien, Positionen im Quelltext, Fehlermeldungen,
 * Compiler-Optionen und die Beschreibung des Zielsystems.
 *
 * <p>Diese Typen enthalten keine Compiler-Logik. Sie sind der erste Schritt bei der Umsetzung, weil alle
 * anderen Pakete darauf aufbauen. Einfache Implementierungen (Records, eine {@code ArrayList} für
 * Diagnosen) reichen völlig.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Wie gute Fehlermeldungen aussehen: <a href="https://clang.llvm.org/diagnostics.html">Clang –
 *       Expressive Diagnostics</a>
 *   <li>Welche Optionen ein Compiler typischerweise hat: <a
 *       href="https://clang.llvm.org/docs/CommandGuide/clang.html">Clang Command Guide</a>
 * </ul>
 */
package org.example.compiler.common;
