package org.example.compiler.backend;

import org.example.compiler.common.CompilationContext;
import org.example.compiler.object.ObjectFile;
import org.example.compiler.object.ObjectFormat;

/**
 * Integrierter Assembler: wandelt Maschinenbefehle direkt in Bytes um und baut daraus eine {@link
 * ObjectFile} – ohne Umweg über Assembler-Text.
 *
 * <p><b>Erst ganz zum Schluss bauen.</b> Bis dahin reicht der {@link AsmPrinter} plus ein vorhandener
 * Assembler.
 *
 * <h2>Aufgaben</h2>
 *
 * <ol>
 *   <li><b>Befehle kodieren:</b> x86-Befehle sind 1 bis 15 Byte lang und bestehen aus optionalen Präfixen
 *       (z.B. REX für 64-Bit-Operanden und Register r8–r15), Opcode-Byte(s), ModR/M-Byte (welche Register /
 *       welcher Speicheroperand), optional SIB-Byte (Index und Skalierung), Displacement und Immediate.
 *       Beispiel: {@code add eax, esi} = {@code 01 F0}; {@code ret} = {@code C3}.
 *   <li><b>Sections füllen:</b> Code in {@code .text}, Daten der globalen Variablen in {@code .data} usw.
 *   <li><b>Symbole anlegen:</b> für jede Funktion und globale Variable (definiert) und für jede benutzte,
 *       aber nicht definierte Funktion wie {@code printf} (undefiniert).
 *   <li><b>Sprünge auflösen:</b> Sprünge innerhalb der Funktion kann man selbst ausrechnen (Abstand zum
 *       Ziel-Label). Achtung: kurze Sprünge (2 Byte) reichen nur ±127 Byte – Sprunglängen hängen von der
 *       Codegröße ab und umgekehrt ("branch relaxation").
 *   <li><b>Relocations eintragen</b> für alles, was erst der Linker kennt (Aufrufe anderer Funktionen,
 *       Adressen globaler Variablen).
 * </ol>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://wiki.osdev.org/X86-64_Instruction_Encoding">OSDev Wiki – X86-64 Instruction
 *       Encoding</a> (die verständlichste Erklärung)
 *   <li><a href="https://www.felixcloutier.com/x86/">felixcloutier.com/x86</a> – Kodierung jedes Befehls
 *   <li>Intel SDM Band 2 (Instruction Set Reference)
 *   <li><a href="https://blog.llvm.org/2010/04/intro-to-llvm-mc-project.html">Intro to the LLVM MC Project</a>
 *       (wie LLVMs integrierter Assembler aufgebaut ist)
 *   <li>Eigene Ausgabe prüfen: {@code llvm-objdump -d -r datei.o} zeigt Befehle und Relocations; mit der
 *       Ausgabe von {@code clang -c} vergleichen
 *   <li>Online ausprobieren, welche Bytes ein Befehl ergibt: "online x86 assembler" suchen (z.B.
 *       defuse.ca)
 * </ul>
 */
public interface ObjectWriter {

  /** Welches Dateiformat erzeugt wird (ELF für Linux, COFF für Windows, ...). */
  ObjectFormat format();

  ObjectFile write(MachineModule module, CompilationContext context);
}
