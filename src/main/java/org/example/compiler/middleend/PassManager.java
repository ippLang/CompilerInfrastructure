package org.example.compiler.middleend;

import java.util.List;
import org.example.compiler.common.CompilationContext;
import org.example.compiler.ir.IrModule;

/**
 * Führt eine Liste von {@link Pass}es nacheinander auf einem Modul aus.
 *
 * <h2>Ablauf von {@link #run}</h2>
 *
 * <pre>
 * für jeden Pass in passes():
 *   wenn ModulePass:   changed = pass.run(module, analyses)
 *                      wenn changed: analyses.invalidateAll()
 *   wenn FunctionPass: für jede Funktion mit Rumpf (nicht isDeclaration):
 *                        changed = pass.run(function, analyses)
 *                        wenn changed: analyses.invalidate(function)
 * </pre>
 *
 * <p><b>Tipp für die Entwicklung:</b> Nach jedem Pass den {@link org.example.compiler.ir.IrVerifier} laufen
 * lassen und bei einem Fehler den Namen des Passes ausgeben. So weiß man sofort, welcher Pass kaputte IR
 * erzeugt hat. Optional auch die IR vor und nach jedem Pass ausgeben (wie LLVMs {@code -print-after-all}).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/NewPassManager.html">LLVM – Using the New Pass Manager</a>
 * </ul>
 */
public interface PassManager {

  /** Hängt einen Pass ans Ende an; gibt {@code this} zurück, damit man Aufrufe verketten kann. */
  PassManager add(Pass pass);

  List<Pass> passes();

  /** @return {@code true}, wenn irgendein Pass das Modul verändert hat */
  boolean run(IrModule module, CompilationContext context);
}
