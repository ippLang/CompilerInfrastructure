package org.example.compiler.backend;

/**
 * Legt den Stack-Frame endgültig fest und fügt Prolog und Epilog in die Funktion ein.
 *
 * <h2>Aufgaben</h2>
 *
 * <ol>
 *   <li>Allen Stack-Objekten aus {@link FrameInfo} einen Offset geben (unter Beachtung der Ausrichtung) und
 *       die Gesamtgröße auf ein Vielfaches von 16 aufrunden.
 *   <li>Alle {@link MachineOperand.FrameIndex}-Operanden durch echte Adressen ersetzen, z.B. {@code [rbp -
 *       12]}.
 *   <li>Am Funktionsanfang den <b>Prolog</b> einfügen, vor jedem {@code ret} den <b>Epilog</b>:
 * </ol>
 *
 * <pre>
 * f:
 *   push rbp            ; Prolog: alten Frame Pointer sichern
 *   mov  rbp, rsp       ;         neuer Frame beginnt hier
 *   sub  rsp, 32        ;         Platz für lokale Variablen (auf 16 aufgerundet)
 *   push rbx            ;         benutzte callee-saved Register sichern
 *   ...                 ; Funktionsrumpf
 *   pop  rbx            ; Epilog: in umgekehrter Reihenfolge wiederherstellen
 *   mov  rsp, rbp       ;         lokalen Speicher freigeben
 *   pop  rbp            ;         alten Frame Pointer zurück
 *   ret
 * </pre>
 *
 * <p>Unter Windows zusätzlich die 32 Byte "Shadow Space" für aufgerufene Funktionen einplanen (siehe {@link
 * CallingConvention}).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Function_prologue_and_epilogue">Wikipedia – Function prologue
 *       and epilogue</a>
 *   <li><a href="https://eli.thegreenplace.net/2011/09/06/stack-frame-layout-on-x86-64">Eli Bendersky –
 *       Stack frame layout on x86-64</a>
 *   <li><a href="https://learn.microsoft.com/en-us/cpp/build/stack-usage">Microsoft – x64 stack usage</a>
 *   <li><a href="https://llvm.org/docs/CodeGenerator.html">LLVM – Code Generator</a>, Abschnitt
 *       "Prolog/Epilog Code Insertion"
 * </ul>
 */
public interface FrameLowering {

  void lowerFrame(MachineFunction function);
}
