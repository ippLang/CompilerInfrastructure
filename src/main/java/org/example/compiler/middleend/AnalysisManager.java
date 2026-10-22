package org.example.compiler.middleend;

import org.example.compiler.ir.IrFunction;

/**
 * Zwischenspeicher für Analyse-Ergebnisse: berechnet eine {@link FunctionAnalysis} beim ersten Abruf und
 * liefert danach das gespeicherte Ergebnis, bis es ungültig wird.
 *
 * <p><b>Invalidierung:</b> Hat ein Pass eine Funktion verändert (Rückgabe {@code true}), stimmen die
 * gespeicherten Analysen dieser Funktion womöglich nicht mehr – ein gelöschter Block verändert z.B. den
 * Dominatorbaum. Der {@link PassManager} ruft dann {@link #invalidate} auf. Vergisst man das, arbeiten
 * spätere Passes mit veralteten Daten und erzeugen falschen Code.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Eine {@code Map<IrFunction, Map<FunctionAnalysis<?>, Object>>}. {@link #get} schaut nach und berechnet
 * bei Bedarf mit {@code computeIfAbsent}; {@link #invalidate} entfernt den Eintrag der Funktion. (LLVM kann
 * feiner unterscheiden, welche Analysen ein Pass erhalten hat – das ist eine spätere Verbesserung.)
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/NewPassManager.html">LLVM – Using the New Pass Manager</a>, Abschnitt
 *       "Invalidation and preserved analyses"
 * </ul>
 */
public interface AnalysisManager {

  /** Liefert das (ggf. neu berechnete) Ergebnis der Analyse für die Funktion. */
  <R> R get(FunctionAnalysis<R> analysis, IrFunction function);

  /** Verwirft alle gespeicherten Ergebnisse für diese Funktion. */
  void invalidate(IrFunction function);

  /** Verwirft alles, z.B. nach einem {@link ModulePass}, der das Modul verändert hat. */
  void invalidateAll();
}
