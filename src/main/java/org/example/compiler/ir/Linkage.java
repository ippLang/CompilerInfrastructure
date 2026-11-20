// ERZEUGT aus ir/ir.gen – nicht von Hand ändern.
package org.example.compiler.ir;

/**
 * Legt fest, ob und wie eine Funktion oder globale Variable von anderen Quelldateien aus sichtbar ist.
 *
 * <p>Ein Programm besteht meist aus mehreren Quelldateien, die einzeln übersetzt und dann vom Linker
 * zusammengefügt werden. Die Linkage sagt dem Linker, welche Namen er zwischen den Dateien verbinden darf.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html#linkage-types">LangRef – Linkage Types</a> (LLVM hat noch
 *       einige mehr)
 *   <li><a href="https://en.wikipedia.org/wiki/Weak_symbol">Wikipedia – Weak symbol</a>
 * </ul>
 */
public enum Linkage {
  /**
   * Von anderen Dateien aus sichtbar und aufrufbar. Standard für normale Funktionen und globale Variablen in
   * C, z.B. {@code int add(int a, int b)} oder {@code main}.
   */
  EXTERNAL,
  /**
   * Nur innerhalb dieser Datei sichtbar; das Symbol steht aber in der Objektdatei (hilft beim Debuggen).
   * Entspricht {@code static int helper()} in C. Zwei Dateien dürfen so gleichnamige Funktionen haben.
   */
  INTERNAL,
  /**
   * Wie {@link #INTERNAL}, aber ohne Symbol in der Objektdatei. Typisch für vom Compiler erzeugte Daten, z.B.
   * den Text eines String-Literals.
   */
  PRIVATE,
  /**
   * Sichtbar wie {@link #EXTERNAL}, darf aber von einer normalen ("starken") Definition gleichen Namens in
   * einer anderen Datei ersetzt werden, ohne dass der Linker "doppelt definiert" meldet. Verwendet z.B. für
   * Standardimplementierungen, die man überschreiben können soll.
   */
  WEAK
}
