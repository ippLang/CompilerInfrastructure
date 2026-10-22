package org.example.compiler.backend;

import org.example.compiler.common.TargetTriple;

/**
 * Bündelt alles, was man über die Zielplattform wissen muss: Datengrößen ({@link DataLayout}), Register
 * ({@link RegisterInfo}) und wie Funktionen aufgerufen werden ({@link CallingConvention}).
 *
 * <p>Alle Backend-Phasen bekommen ihre Informationen von hier, statt sie selbst fest einzubauen. Für x86-64
 * unter Windows und unter Linux ist z.B. fast alles gleich – nur die {@code CallingConvention} unterscheidet
 * sich. Mit diesem Interface teilt man sich den Rest.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/CodeGenerator.html">LLVM – Target-Independent Code Generator</a>,
 *       Abschnitt "Target description classes" (dort heißt es {@code TargetMachine})
 * </ul>
 */
public interface TargetMachine {

  TargetTriple triple();

  DataLayout dataLayout();

  RegisterInfo registerInfo();

  CallingConvention callingConvention();
}
