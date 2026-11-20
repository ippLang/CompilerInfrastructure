// ERZEUGT aus common/common.gen – nicht von Hand ändern.
package org.example.compiler.common;

/**
 * Wie stark der Compiler optimieren soll – entspricht den Optionen {@code -O0} bis {@code -O3} und {@code
 * -Os} von GCC und Clang.
 *
 * <p>Optimieren heißt: das Programm so umbauen, dass es schneller läuft oder kleiner wird, ohne sein
 * Verhalten zu ändern. Mehr Optimierung kostet mehr Übersetzungszeit und macht Debugging schwerer (Variablen
 * verschwinden, Code wird umsortiert). Welche Passes für welche Stufe laufen, legt der {@link
 * org.example.compiler.middleend.PassPipelineBuilder} fest.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://gcc.gnu.org/onlinedocs/gcc/Optimize-Options.html">GCC – Optimize Options</a> (listet
 *       auf, welche Optimierungen in welcher Stufe aktiv sind)
 *   <li>Im <a href="https://godbolt.org">Compiler Explorer</a> denselben Code mit {@code -O0} und {@code -O2}
 *       vergleichen
 * </ul>
 */
public enum OptimizationLevel {
  /** Keine Optimierung. Schnellste Übersetzung, Code entspricht 1:1 dem Quelltext – ideal zum Debuggen. */
  O0,
  /** Einfache, billige Optimierungen (z.B. Konstanten ausrechnen, toten Code entfernen). */
  O1,
  /** Der übliche Standard für Release-Builds: alle Optimierungen ohne großen Größenzuwachs. */
  O2,
  /** Zusätzlich aggressive Optimierungen, die den Code größer machen können (mehr Inlining, Schleifen aufrollen). */
  O3,
  /** Optimiert auf kleinen Code statt auf Geschwindigkeit (wenig Inlining). */
  OS
}
