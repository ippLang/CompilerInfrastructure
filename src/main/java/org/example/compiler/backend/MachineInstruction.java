package org.example.compiler.backend;

import java.util.ArrayList;
import java.util.List;
import org.example.compiler.backend.MachineOperand.Memory;
import org.example.compiler.backend.MachineOperand.RegisterOperand;

/**
 * Ein einzelner Maschinenbefehl mit seinen Operanden, z.B. {@code add v3, v2}.
 *
 * <p>Anders als in der IR gibt es hier kein "Ergebnis als Wert" – Befehle schreiben in Register oder
 * Speicher. Welche Register gelesen und welche geschrieben werden, liefern {@link #uses()} und {@link
 * #defs()}. Das ist die Grundlage der Lebendigkeitsanalyse ("liveness") für die Registerzuteilung.
 *
 * <p><b>Zwei-Adress-Befehle bei x86:</b> {@code add eax, ebx} rechnet {@code eax = eax + ebx} – {@code eax}
 * wird also gelesen <i>und</i> geschrieben. Dann das Zielregister zweimal in die Operandenliste aufnehmen
 * (einmal als Def, einmal als Use); der {@link AsmPrinter} gibt es nur einmal aus. Die
 * Instruktionsauswahl erzeugt dafür vorher eine Kopie: aus {@code v3 = v1 + v2} wird {@code mov v3, v1; add
 * v3, v2}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/CodeGenerator.html">LLVM – Code Generator</a>, Abschnitte "The
 *       MachineInstr class" und "Two-address instruction pass"
 *   <li><a href="https://en.wikipedia.org/wiki/Live-variable_analysis">Wikipedia – Live-variable analysis</a>
 * </ul>
 */
public interface MachineInstruction {

  MachineOpcode opcode();

  MachineBasicBlock parent();

  List<MachineOperand> operands();

  void setOperand(int index, MachineOperand operand);

  /** Register, die der Befehl schreibt. */
  default List<Register> defs() {
    List<Register> defs = new ArrayList<>();
    for (MachineOperand operand : operands()) {
      if (operand instanceof RegisterOperand(Register register, boolean isDef) && isDef) {
        defs.add(register);
      }
    }
    return defs;
  }

  /** Register, die der Befehl liest, einschließlich der Adressregister von Speicheroperanden. */
  default List<Register> uses() {
    List<Register> uses = new ArrayList<>();
    for (MachineOperand operand : operands()) {
      switch (operand) {
        case RegisterOperand(Register register, boolean isDef) when !isDef -> uses.add(register);
        case Memory memory -> {
          if (memory.base() != null) {
            uses.add(memory.base());
          }
          if (memory.index() != null) {
            uses.add(memory.index());
          }
        }
        default -> {}
      }
    }
    return uses;
  }
}
