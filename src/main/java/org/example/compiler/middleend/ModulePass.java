package org.example.compiler.middleend;

import org.example.compiler.ir.IrModule;

/**
 * Ein Pass, der das ganze Modul auf einmal sieht. Nötig für Optimierungen, die mehrere Funktionen oder
 * globale Variablen betreffen.
 *
 * <p>Beispiele:
 *
 * <ul>
 *   <li><b>Inlining</b>: Aufruf {@code call @square(%x)} durch den Rumpf von {@code square} ersetzen – spart den
 *       Aufruf und ermöglicht weitere Optimierungen im eingesetzten Code.
 *   <li><b>Global DCE</b>: Funktionen und globale Variablen mit {@link org.example.compiler.ir.Linkage#INTERNAL}
 *       löschen, die nirgends benutzt werden.
 *   <li><b>Konstante Globals</b>: globale Variablen, die nie beschrieben werden, als konstant markieren.
 * </ul>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Inline_expansion">Wikipedia – Inline expansion</a>
 *   <li><a href="https://llvm.org/docs/Passes.html">LLVM – Passes</a>, Einträge "inline" und "globaldce"
 * </ul>
 */
public non-sealed interface ModulePass extends Pass {

  /** @return {@code true}, wenn das Modul verändert wurde (dann müssen Analysen neu berechnet werden) */
  boolean run(IrModule module, AnalysisManager analyses);
}
