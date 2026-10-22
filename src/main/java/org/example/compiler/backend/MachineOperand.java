package org.example.compiler.backend;

/**
 * Ein Operand eines Maschinenbefehls. Die Beispiele zeigen x86-64 in Intel-Syntax ({@code befehl ziel,
 * quelle}).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/X86_assembly_language">Wikipedia – x86 assembly language</a>
 *       (Abschnitte "Syntax" für Intel vs. AT&amp;T und "Addressing modes")
 *   <li><a href="https://www.felixcloutier.com/x86/">felixcloutier.com/x86</a> – welche Operandenformen jeder
 *       Befehl erlaubt
 * </ul>
 */
public sealed interface MachineOperand {

  /**
   * Ein Register: {@code eax} in {@code add eax, 5}.
   *
   * @param isDef {@code true}, wenn der Befehl das Register schreibt (Ziel), {@code false}, wenn er es nur
   *     liest. Der {@link RegisterAllocator} braucht diese Information, um zu wissen, wie lange ein Wert
   *     lebt.
   */
  record RegisterOperand(Register register, boolean isDef) implements MachineOperand {}

  /** Eine Konstante im Befehl selbst ("immediate"): {@code 5} in {@code add eax, 5}. */
  record Immediate(long value) implements MachineOperand {}

  /**
   * Ein Speicherzugriff an Adresse {@code base + index * scale + displacement}. Beispiele:
   *
   * <ul>
   *   <li>{@code [rbp - 8]} – lokale Variable: base=rbp, displacement=−8
   *   <li>{@code [rax + rcx*4 + 16]} – Array-Element: base=rax, index=rcx, scale=4, displacement=16
   * </ul>
   *
   * <p>x86 kann diese Adressrechnung kostenlos im Befehl erledigen – ideal für {@code getelementptr}.
   *
   * @param base darf {@code null} sein
   * @param index darf {@code null} sein
   * @param scale 1, 2, 4 oder 8
   */
  record Memory(Register base, Register index, int scale, long displacement) implements MachineOperand {}

  /**
   * Platzhalter für ein Stack-Objekt (lokale Variable oder Spill-Slot) aus {@link FrameInfo}, dessen genaue
   * Position noch nicht feststeht. Das {@link FrameLowering} ersetzt ihn später durch einen {@link
   * Memory}-Operanden wie {@code [rbp - 12]}.
   */
  record FrameIndex(int index) implements MachineOperand {}

  /** Sprungziel innerhalb der Funktion: {@code .LBB0_2} in {@code jmp .LBB0_2}. */
  record BlockLabel(MachineBasicBlock block) implements MachineOperand {}

  /**
   * Adresse einer Funktion oder globalen Variable: {@code printf} in {@code call printf}. Die echte Adresse
   * kennt erst der Linker – im Maschinencode entsteht dafür eine {@link org.example.compiler.object.Relocation}.
   */
  record SymbolReference(String symbol, long addend) implements MachineOperand {}
}
