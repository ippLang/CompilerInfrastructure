package org.example.compiler.backend;

import java.io.IOException;

/**
 * Gibt die fertige Maschinen-IR als Assembler-Text aus – Maschinenbefehle in lesbarer Form, die ein
 * Assembler (z.B. Clang oder GNU {@code as}) in eine Objektdatei übersetzen kann.
 *
 * <h2>Beispielausgabe (GNU-Assembler, Intel-Syntax)</h2>
 *
 * <pre>
 *     .intel_syntax noprefix      # Intel-Syntax statt der GNU-Standard-Syntax AT&amp;T
 *     .text                       # ab hier Code
 *     .globl add                  # Symbol "add" für andere Dateien sichtbar machen
 * add:
 *     mov  eax, edi
 *     add  eax, esi
 *     ret
 *
 *     .data                       # ab hier veränderliche Daten
 *     .globl counter
 * counter:
 *     .long 5                     # 4 Byte mit Wert 5
 * </pre>
 *
 * <p>Kommentare beginnen im GNU-Assembler für x86 mit {@code #} ({@code ;} trennt dort Befehle). Das
 * Beispiel nutzt die Linux-Aufrufkonvention; unter Windows stünden die Argumente in {@code ecx} und {@code
 * edx}.
 *
 * <p>So wird daraus ein Programm: {@code clang add.s main.c -o programm.exe}. Clang ruft dabei Assembler und
 * Linker auf – damit läuft der Compiler Ende-zu-Ende, lange bevor {@link ObjectWriter} und eigener Linker
 * fertig sind.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Für jede globale Variable die passende Section und Daten-Direktive ausgeben ({@code .byte}, {@code
 * .long}, {@code .quad}, {@code .zero n}); für jede Funktion {@code .globl} (falls extern sichtbar), das Label
 * und dann Block für Block Label und Befehle. Operanden je nach Typ: Register mit Namen, Konstanten als
 * Zahl, Speicher als {@code DWORD PTR [rbp-8]} (Größenangabe nötig!), Symbole beim Namen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://sourceware.org/binutils/docs/as/">GNU Assembler Manual</a> (alle Direktiven wie
 *       {@code .globl}, {@code .data}, {@code .long})
 *   <li><a href="https://en.wikipedia.org/wiki/X86_assembly_language">Wikipedia – x86 assembly language</a>
 *       (Intel- vs. AT&amp;T-Syntax)
 *   <li><a href="https://godbolt.org">Compiler Explorer</a> mit {@code -masm=intel} zeigt genau dieses Format
 * </ul>
 */
public interface AsmPrinter {

  void print(MachineModule module, Appendable out) throws IOException;
}
