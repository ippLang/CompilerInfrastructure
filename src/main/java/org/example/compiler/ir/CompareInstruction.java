package org.example.compiler.ir;

/**
 * Ein Vergleich ({@link Opcode#ICMP} für Ganzzahlen/Zeiger, {@link Opcode#FCMP} für Gleitkommazahlen). Das
 * Ergebnis ist immer {@link IrType#I1}: 1 = wahr, 0 = falsch.
 *
 * <p>Welcher Vergleich gemeint ist ({@code <}, {@code ==}, ...), steht im {@link Predicate}. Typische
 * Verwendung:
 *
 * <pre>
 * %c = icmp slt i32 %i, %n            ; i &lt; n ?
 * br i1 %c, label %body, label %exit  ; ja → Schleifenrumpf, nein → raus
 * </pre>
 *
 * <p>Soll das Ergebnis als Zahl weiterverwendet werden ({@code int b = (x < y);}), wandelt man es mit
 * {@link Opcode#ZEXT} in {@code i32} um.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html#icmp-instruction">LangRef: icmp</a>, <a
 *       href="https://llvm.org/docs/LangRef.html#fcmp-instruction">LangRef: fcmp</a>
 *   <li><a href="https://en.wikipedia.org/wiki/NaN">Wikipedia – NaN</a> (warum es "ordered" und "unordered"
 *       Vergleiche gibt)
 * </ul>
 */
public interface CompareInstruction extends Instruction {

  Predicate predicate();

  /**
   * Die Vergleichsart. Bei Ganzzahlen muss man zwischen signed ({@code S...}) und unsigned ({@code U...})
   * unterscheiden: Die Bits {@code 11111111} sind als i8 signed −1, unsigned 255 – also ist {@code -1 < 1}
   * signed wahr, unsigned falsch.
   */
  enum Predicate {
    // ----- Ganzzahlen und Zeiger (ICMP) -----

    /** Gleich: {@code a == b}. */
    EQ,
    /** Ungleich: {@code a != b}. */
    NE,
    /** Kleiner, mit Vorzeichen ("signed less than"): {@code a < b} bei {@code int}. */
    SLT,
    /** Kleiner oder gleich, mit Vorzeichen: {@code a <= b} bei {@code int}. */
    SLE,
    /** Größer, mit Vorzeichen: {@code a > b} bei {@code int}. */
    SGT,
    /** Größer oder gleich, mit Vorzeichen: {@code a >= b} bei {@code int}. */
    SGE,
    /** Kleiner, ohne Vorzeichen ("unsigned less than"): {@code a < b} bei {@code unsigned} und Zeigern. */
    ULT,
    /** Kleiner oder gleich, ohne Vorzeichen. */
    ULE,
    /** Größer, ohne Vorzeichen. */
    UGT,
    /** Größer oder gleich, ohne Vorzeichen. */
    UGE,

    // ----- Gleitkommazahlen (FCMP) -----
    // "O" = ordered: Ist einer der Operanden NaN, ist das Ergebnis immer falsch.
    // Das entspricht dem Verhalten von C und Java für <, <=, >, >=, ==.

    /** Gleich: {@code a == b}; falsch, wenn ein Operand NaN ist. */
    OEQ,
    /** Ungleich und keiner NaN. (Hinweis: C-{@code !=} ist bei NaN wahr – dafür bräuchte man "UNE".) */
    ONE,
    /** Kleiner: {@code a < b}. */
    OLT,
    /** Kleiner oder gleich: {@code a <= b}. */
    OLE,
    /** Größer: {@code a > b}. */
    OGT,
    /** Größer oder gleich: {@code a >= b}. */
    OGE
  }
}
