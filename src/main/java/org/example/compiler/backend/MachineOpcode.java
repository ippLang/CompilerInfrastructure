package org.example.compiler.backend;

/**
 * Ein Maschinenbefehl der Zielarchitektur, z.B. {@code mov}, {@code add}, {@code call}, {@code ret}.
 *
 * <p>Jede Architektur hat eigene Befehle, deshalb ist das ein Interface, das man mit einem {@code enum}
 * implementiert:
 *
 * <pre>{@code
 * enum X86Opcode implements MachineOpcode {
 *   MOV("mov"), ADD("add"), SUB("sub"), IMUL("imul"), IDIV("idiv"), CQO("cqo"),
 *   CMP("cmp"), SETL("setl"), MOVZX("movzx"), LEA("lea"), PUSH("push"), POP("pop"),
 *   CALL("call") { public boolean isCall() { return true; } },
 *   JMP("jmp")   { public boolean isTerminator() { return true; } },
 *   JL("jl")     { public boolean isTerminator() { return true; } },
 *   RET("ret")   { public boolean isTerminator() { return true; } };
 *
 *   private final String mnemonic;
 *   X86Opcode(String mnemonic) { this.mnemonic = mnemonic; }
 *   public String mnemonic() { return mnemonic; }
 * }
 * }</pre>
 *
 * <p><b>Vereinfachung gegenüber LLVM:</b> LLVM hat für jede Operandenform einen eigenen Opcode ({@code
 * ADD32rr} = Register+Register, {@code ADD32ri} = Register+Konstante, ...). Hier gibt es nur {@code ADD}; die
 * Form ergibt sich aus den Operanden.
 *
 * <p><b>Achtung bei x86:</b> Viele Befehle haben feste Register. {@code idiv} teilt immer {@code rdx:rax} und
 * legt das Ergebnis in {@code rax}, den Rest in {@code rdx} ab. Die Instruktionsauswahl muss die Werte vorher
 * dorthin kopieren.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://www.felixcloutier.com/x86/">felixcloutier.com/x86</a> – alle x86-Befehle mit
 *       Beschreibung
 *   <li><a href="https://www.intel.com/content/www/us/en/developer/articles/technical/intel-sdm.html">Intel 64
 *       and IA-32 Architectures Software Developer Manuals</a> (die offizielle, sehr ausführliche Referenz)
 *   <li><a href="https://en.wikipedia.org/wiki/X86_instruction_listings">Wikipedia – x86 instruction
 *       listings</a>
 * </ul>
 */
public interface MachineOpcode {

  /** Name in Assembler-Syntax, z.B. {@code "add"}. */
  String mnemonic();

  /** {@code true} für Sprünge und {@code ret}, die einen Block beenden. */
  default boolean isTerminator() {
    return false;
  }

  /** {@code true} für Funktionsaufrufe; der Registerallokator muss dann die caller-saved Register beachten. */
  default boolean isCall() {
    return false;
  }
}
