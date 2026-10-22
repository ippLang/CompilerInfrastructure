package org.example.compiler.middleend;

import org.example.compiler.ir.IrFunction;

/**
 * Eine Analyse berechnet Wissen über eine Funktion, <b>ohne sie zu verändern</b> – z.B. "welcher Block
 * dominiert welchen" ({@link DominatorTree}), "welche Blöcke bilden Schleifen" oder "welche Werte sind an
 * welcher Stelle noch lebendig".
 *
 * <p>Passes holen sich Analysen über den {@link AnalysisManager}, statt sie selbst zu berechnen. So wird eine
 * Analyse nur einmal berechnet, auch wenn fünf Passes sie brauchen – solange keiner die Funktion ändert.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Die Analyse-Instanz dient im Cache als Schlüssel; deshalb als Singleton bauen, z.B. mit einem Enum:
 *
 * <pre>{@code
 * enum DominatorTreeAnalysis implements FunctionAnalysis<DominatorTree> {
 *   INSTANCE;
 *   public DominatorTree run(IrFunction function, AnalysisManager analyses) {
 *     return SimpleDominatorTree.compute(function);
 *   }
 * }
 *
 * // im Pass:
 * DominatorTree dom = analyses.get(DominatorTreeAnalysis.INSTANCE, function);
 * }</pre>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/NewPassManager.html">LLVM – Using the New Pass Manager</a> (Abschnitt
 *       über Analysen)
 *   <li><a href="https://en.wikipedia.org/wiki/Data-flow_analysis">Wikipedia – Data-flow analysis</a> (die
 *       Theorie hinter vielen Analysen)
 *   <li>Suchbegriffe: "loop info analysis natural loops", "liveness analysis"
 * </ul>
 *
 * @param <R> Ergebnistyp der Analyse
 */
public interface FunctionAnalysis<R> {

  R run(IrFunction function, AnalysisManager analyses);
}
