/**
 * Backend: übersetzt die IR in Befehle für eine konkrete CPU-Architektur (z.B. x86-64) und erzeugt daraus
 * Assembler-Text oder eine Objektdatei.
 *
 * <h2>Was das Backend lösen muss</h2>
 *
 * <ul>
 *   <li><b>Befehle auswählen:</b> Die CPU kennt andere Befehle als die IR. Aus einem IR-{@code add} kann ein
 *       einzelner x86-{@code add}, aus einem {@code getelementptr} eine Adressberechnung im Speicheroperanden
 *       werden.
 *   <li><b>Register zuteilen:</b> Die IR hat unbegrenzt viele Werte, x86-64 nur 16 Allzweckregister. Was
 *       nicht passt, muss auf den Stack ausgelagert werden.
 *   <li><b>Aufrufkonventionen einhalten:</b> Argumente müssen genau in den Registern stehen, die das
 *       Betriebssystem vorschreibt – sonst kann man keine Bibliotheksfunktionen wie {@code printf} aufrufen.
 *   <li><b>Stack-Frame verwalten:</b> Platz für lokale Variablen schaffen, Register sichern.
 * </ul>
 *
 * <h2>Ablauf am Beispiel</h2>
 *
 * <pre>
 * IR:                         %r = add i32 %a, %b
 *                             ret i32 %r
 *
 * 1. Instruktionsauswahl      mov  v1, edi          ; Argument a (Linux-ABI: in edi)
 *    (virtuelle Register)     mov  v2, esi          ; Argument b (in esi)
 *                             mov  v3, v1
 *                             add  v3, v2
 *                             mov  eax, v3          ; Rückgabewert gehört in eax
 *                             ret
 *
 * 2. Registerzuteilung        mov  eax, edi
 *    (echte Register)         add  eax, esi
 *                             ret
 *
 * 3. Frame-Lowering           (hier nicht nötig – keine lokalen Variablen)
 *
 * 4. Ausgabe                  als Text (AsmPrinter) oder als Bytes 89 F8 01 F0 C3 (ObjectWriter)
 * </pre>
 *
 * <p>Für jede Architektur gibt es eine eigene Implementierung von {@link
 * org.example.compiler.backend.Backend}; meist über {@link org.example.compiler.backend.StagedBackend}.
 *
 * <h2>Empfehlung für den Einstieg</h2>
 *
 * <ul>
 *   <li>Als erstes Ziel x86-64 wählen, weil der eigene Rechner das direkt ausführen kann. Wichtig: Windows und
 *       Linux haben verschiedene Aufrufkonventionen (siehe {@link
 *       org.example.compiler.backend.CallingConvention}).
 *   <li>Erst nur Assembler-Text ausgeben ({@link org.example.compiler.backend.AsmPrinter}) und mit {@code
 *       clang datei.s -o programm.exe} assemblieren und linken. Den {@link
 *       org.example.compiler.backend.ObjectWriter} erst ganz zum Schluss bauen.
 *   <li>Für die erste Version auf Registerzuteilung verzichten: jeden Wert auf dem Stack ablegen und für
 *       jede Rechnung in feste Register laden. Langsam, aber korrekt – und schnell gebaut.
 * </ul>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Nora Sandler, "Writing a C Compiler" – baut genau dieses Backend für x86-64 Schritt für Schritt
 *   <li><a href="https://llvm.org/docs/CodeGenerator.html">LLVM – The LLVM Target-Independent Code
 *       Generator</a> (wie LLVM die Phasen aufteilt)
 *   <li><a href="https://llvm.org/docs/WritingAnLLVMBackend.html">LLVM – Writing an LLVM Backend</a>
 *   <li>Andrew Appel, "Modern Compiler Implementation in Java", Kapitel 6–12 (Frames, Instruktionsauswahl,
 *       Liveness, Registerzuteilung)
 *   <li>Cooper/Torczon, "Engineering a Compiler", Kapitel 11–13
 *   <li><a href="https://c9x.me/compile/">QBE</a> und <a href="https://github.com/rui314/chibicc">chibicc</a>
 *       – kleine, lesbare Backends zum Abschauen
 *   <li>x86-Befehlsreferenz: <a href="https://www.felixcloutier.com/x86/">felixcloutier.com/x86</a>
 *   <li>Im <a href="https://godbolt.org">Compiler Explorer</a> sieht man den Assembler-Code von Clang/GCC;
 *       Option {@code -masm=intel} für Intel-Syntax
 * </ul>
 */
package org.example.compiler.backend;
