package org.example.compiler.middleend;

import org.example.compiler.ir.IrFunction;

/**
 * Ein Pass, der jeweils eine Funktion bearbeitet. Die meisten Optimierungen sind von dieser Art; der {@link
 * PassManager} ruft sie nacheinander für jede definierte Funktion auf.
 *
 * <h2>Beispiel: Konstantenfaltung (Skizze)</h2>
 *
 * <pre>{@code
 * public final class ConstantFolding implements FunctionPass {
 *   public boolean run(IrFunction function, AnalysisManager analyses) {
 *     boolean changed = false;
 *     for (BasicBlock block : function.blocks()) {
 *       // Kopie, weil wir während des Durchlaufs Instruktionen löschen
 *       for (Instruction inst : List.copyOf(block.instructions())) {
 *         Optional<Constant> folded = tryFold(inst);   // z.B. add 2, 3 -> 5
 *         if (folded.isPresent()) {
 *           inst.replaceAllUsesWith(folded.get());
 *           inst.eraseFromParent();
 *           changed = true;
 *         }
 *       }
 *     }
 *     return changed;
 *   }
 * }
 * }</pre>
 *
 * <p><b>Grundregel:</b> Ein Pass darf das beobachtbare Verhalten nie ändern. Im Zweifel nicht optimieren.
 * Fallen: Division durch 0 nicht wegoptimieren, Überläufe beachten, Befehle mit Nebenwirkung ({@code store},
 * {@code call}) nie löschen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/WritingAnLLVMNewPMPass.html">LLVM – Writing an LLVM Pass</a>
 *   <li><a href="https://llvm.org/docs/Passes.html">LLVM – Passes</a>, Einträge "mem2reg", "dce", "sccp",
 *       "simplifycfg", "gvn", "licm"
 *   <li>Suchbegriffe: "peephole optimization IR", "instcombine", "sparse conditional constant propagation"
 * </ul>
 */
public non-sealed interface FunctionPass extends Pass {

  /** @return {@code true}, wenn die Funktion verändert wurde (dann müssen Analysen neu berechnet werden) */
  boolean run(IrFunction function, AnalysisManager analyses);
}
