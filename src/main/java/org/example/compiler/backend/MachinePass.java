package org.example.compiler.backend;

import org.example.compiler.common.CompilationContext;

/**
 * Eine Transformation auf Maschinen-IR – das Gegenstück zu {@link org.example.compiler.middleend.Pass} im
 * Backend. Alles hier ist optional; ohne diese Passes ist der Code nur langsamer.
 *
 * <h2>Beispiele</h2>
 *
 * <ul>
 *   <li><b>Peephole-Optimierung</b> (nach der Registerzuteilung): kleine Muster durch bessere ersetzen.
 *       <pre>
 * mov eax, eax           → löschen (bewirkt nichts)
 * mov eax, 0             → xor eax, eax  (kürzer)
 * add eax, 1             → inc eax
 * mov [rbp-8], eax
 * mov eax, [rbp-8]       → zweiten Befehl löschen (Wert steht schon in eax)
 * jmp .L2  (direkt vor .L2:)  → löschen
 *       </pre>
 *   <li><b>Instruktions-Scheduling</b> (vor der Registerzuteilung): Befehle so umsortieren, dass die CPU
 *       nicht auf Ergebnisse warten muss, z.B. einen langsamen {@code load} möglichst früh starten.
 * </ul>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Peephole_optimization">Wikipedia – Peephole optimization</a>
 *   <li><a href="https://en.wikipedia.org/wiki/Instruction_scheduling">Wikipedia – Instruction
 *       scheduling</a>
 * </ul>
 */
public interface MachinePass {

  default String name() {
    return getClass().getSimpleName();
  }

  /** @return {@code true}, wenn die Funktion verändert wurde */
  boolean run(MachineFunction function, CompilationContext context);
}
