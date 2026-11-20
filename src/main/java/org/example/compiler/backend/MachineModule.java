// ERZEUGT aus backend/backend.gen – nicht von Hand ändern.
package org.example.compiler.backend;

import java.util.List;
import org.example.compiler.common.TargetTriple;
import org.example.compiler.ir.IrGlobal;

/**
 * Ergebnis der Codeerzeugung für ein ganzes Modul – alles, was {@link AsmPrinter} und {@link ObjectWriter}
 * für die Ausgabe brauchen.
 *
 * <p>Globale Variablen brauchen keine Befehlsauswahl; sie werden direkt aus der IR übernommen und erst bei
 * der Ausgabe in Bytes in {@code .data}, {@code .rodata} oder {@code .bss} umgewandelt.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Wie Clang globale Variablen im Assembler ausgibt: im <a href="https://godbolt.org">Compiler
 *       Explorer</a> {@code int counter = 5;} übersetzen und auf die Zeilen mit {@code .data} und {@code .long}
 *       achten (dafür "Filter → Directives" ausschalten)
 * </ul>
 *
 * @param globals globale Variablen des Moduls
 */
public record MachineModule(
    String name, TargetTriple target, List<MachineFunction> functions, List<IrGlobal> globals) {}
