package org.example.compiler.ir;

import java.util.List;

/**
 * Ein einzelner IR-Befehl, z.B. {@code %c = add i32 %a, %b}.
 *
 * <p>Bestandteile:
 *
 * <ul>
 *   <li>{@link #opcode()} – was getan wird ({@code add}); alle Möglichkeiten mit Erklärung in {@link Opcode}
 *   <li>{@link #operands()} – womit ({@code %a}, {@code %b}); jeder Operand ist ein {@link Value}
 *   <li>das Ergebnis – die Instruktion <i>ist</i> selbst ihr Ergebnis ({@code %c}), weil sie {@link Value}
 *       erweitert. Befehle ohne Ergebnis ({@code store}, {@code br}) haben den Typ {@link IrType#VOID}.
 * </ul>
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Am einfachsten eine Klasse für alle Befehle (Opcode + Operandenliste + Typ) und eigene Unterklassen nur
 * für Befehle mit Zusatzdaten ({@link CompareInstruction}, {@link PhiInstruction}). Beim Ändern von
 * Operanden immer die Verwenderlisten mitpflegen (siehe {@link Value}).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/ProgrammersManual.html">LLVM Programmer's Manual</a>, Abschnitt "The
 *       Instruction class"
 *   <li><a href="https://llvm.org/docs/LangRef.html#instruction-reference">LangRef – Instruction
 *       Reference</a>
 * </ul>
 */
public interface Instruction extends Value {

  Opcode opcode();

  /** Der Block, in dem die Instruktion steht. */
  BasicBlock parent();

  List<Value> operands();

  /** Ersetzt einen Operanden; muss die {@link Value#users()}-Listen von altem und neuem Wert anpassen. */
  void setOperand(int index, Value value);

  /** Entfernt die Instruktion aus ihrem Block. Sie darf danach keine Verwender mehr haben. */
  void eraseFromParent();

  default boolean isTerminator() {
    return opcode().isTerminator();
  }
}
