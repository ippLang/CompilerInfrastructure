package org.example.compiler.backend;

import java.util.List;

/**
 * Ein Basic Block der Maschinen-IR – das Gegenstück zu {@link org.example.compiler.ir.BasicBlock}, aber mit
 * Maschinenbefehlen.
 *
 * <p>Meist entsteht aus jedem IR-Block genau ein Maschinen-Block. Im Assembler-Text wird er zu einem Label,
 * das man anspringen kann, z.B. {@code .LBB0_1:} (Funktion 0, Block 1).
 *
 * <p>Anders als in der IR darf ein Maschinen-Block am Ende mehrere Sprünge haben (z.B. {@code jl .then}
 * gefolgt von {@code jmp .else}) oder ohne Sprung in den nächsten Block "durchfallen" ("fallthrough").
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/CodeGenerator.html">LLVM – Code Generator</a>, Abschnitt "The
 *       MachineBasicBlock class"
 * </ul>
 */
public interface MachineBasicBlock {

  /** Label im Assembler-Text, z.B. {@code ".LBB0_1"}. */
  String label();

  MachineFunction parent();

  List<MachineInstruction> instructions();

  /** Fügt einen Befehl an Position {@code index} ein – gebraucht z.B. für Spill-Code und Prolog/Epilog. */
  void insert(int index, MachineInstruction instruction);

  List<MachineBasicBlock> predecessors();

  List<MachineBasicBlock> successors();
}
