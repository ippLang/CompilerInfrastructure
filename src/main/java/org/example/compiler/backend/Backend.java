package org.example.compiler.backend;

import java.io.IOException;
import org.example.compiler.common.CompilationContext;
import org.example.compiler.common.TargetTriple;
import org.example.compiler.ir.IrModule;
import org.example.compiler.object.ObjectFile;

/**
 * Übersetzt ein IR-Modul in Code für ein bestimmtes Zielsystem. Das ist alles, was der Driver vom Backend
 * kennen muss.
 *
 * <p>Der übliche innere Aufbau (Instruktionsauswahl, Registerzuteilung, ...) ist in {@link StagedBackend}
 * vorbereitet. Für eine neue Architektur implementiert man normalerweise {@code StagedBackend}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/CodeGenerator.html">LLVM – Target-Independent Code Generator</a>,
 *       Abschnitt "High-level design of the code generator"
 * </ul>
 */
public interface Backend {

  /** Ob dieses Backend Code für das angegebene Zielsystem erzeugen kann. */
  boolean supports(TargetTriple triple);

  /** Erzeugt Maschinencode als Objektdatei – Eingabe für den Linker. */
  ObjectFile compile(IrModule module, CompilationContext context);

  /** Erzeugt denselben Code als lesbaren Assembler-Text (für {@code -S} und zum Debuggen). */
  void emitAssembly(IrModule module, CompilationContext context, Appendable out) throws IOException;
}
