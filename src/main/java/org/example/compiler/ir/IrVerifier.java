package org.example.compiler.ir;

import org.example.compiler.common.DiagnosticReporter;

/**
 * Prüft, ob die IR wohlgeformt ist – ein Selbsttest des Compilers, kein Test des Benutzerprogramms.
 *
 * <p>Fehler, die der Verifier findet, sind immer Fehler im Compiler (im IrGenerator oder in einem Pass).
 * Ohne Verifier zeigen sie sich erst viel später als falscher Maschinencode, und man sucht stundenlang. Daher:
 * <b>nach dem IrGenerator und während der Entwicklung nach jedem Pass laufen lassen.</b>
 *
 * <h2>Was geprüft wird</h2>
 *
 * <ul>
 *   <li>Jeder Block endet mit genau einem Terminator, und davor steht keiner.
 *   <li>Der Entry-Block hat keine Vorgänger.
 *   <li>Typen passen: beide Operanden von {@code add} gleich, Bedingung von {@code br} ist {@code i1},
 *       {@code ret} passt zum Rückgabetyp, Argumente von {@code call} zur Signatur.
 *   <li>Phi-Knoten stehen am Blockanfang und haben genau einen Eintrag pro Vorgänger.
 *   <li>SSA-Regel: Jede Definition "dominiert" ihre Verwendungen, d.h. auf jedem Weg vom Entry-Block zur
 *       Verwendung kommt man vorher an der Definition vorbei. (Braucht den {@link
 *       org.example.compiler.middleend.DominatorTree}; kann man anfangs weglassen.)
 *   <li>Operanden- und Verwenderlisten sind konsistent.
 * </ul>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>LLVMs Verifier zum Abschauen, welche Regeln es gibt: <a
 *       href="https://github.com/llvm/llvm-project/blob/main/llvm/lib/IR/Verifier.cpp">llvm/lib/IR/Verifier.cpp</a>
 *   <li><a href="https://llvm.org/docs/LangRef.html#well-formedness">LangRef – Well-Formedness</a>
 * </ul>
 */
public interface IrVerifier {

  /** @return {@code true}, wenn keine Fehler gefunden wurden */
  boolean verify(IrModule module, DiagnosticReporter diagnostics);
}
