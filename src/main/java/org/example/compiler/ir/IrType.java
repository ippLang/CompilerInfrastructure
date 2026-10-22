package org.example.compiler.ir;

import java.util.List;

/**
 * Das Typsystem der IR. Jeder {@link Value} hat genau einen dieser Typen.
 *
 * <p>Die IR-Typen sind bewusst viel einfacher als die der Quellsprache. Das Frontend bildet seine Typen
 * darauf ab, z.B. für C:
 *
 * <pre>
 * C-Typ                 IR-Typ
 * ------------------    ----------------------------
 * _Bool                 i1 (bzw. i8 im Speicher)
 * char                  i8
 * int, unsigned int     i32     ← gleicher Typ! siehe unten
 * long (Linux)          i64
 * float / double        FloatType(32) / FloatType(64)
 * int*, char*, ...      ptr     ← alle Zeiger gleich
 * int[10]               [10 x i32]
 * struct { int; char; } { i32, i8 }
 * </pre>
 *
 * <p><b>Ganzzahlen haben kein Vorzeichen.</b> {@code i32} ist einfach "32 Bit". Ob die Bits als
 * vorzeichenbehaftet gelten, entscheidet erst der Befehl: {@link Opcode#SDIV} (signed) gegen {@link
 * Opcode#UDIV} (unsigned). Für Addition, Subtraktion und Multiplikation ist das Ergebnis im
 * Zweierkomplement sowieso bitgleich, deshalb gibt es dafür nur einen Befehl.
 *
 * <p><b>Zeiger sind untypisiert ("opaque pointers").</b> Ein {@code ptr} ist nur eine Adresse. Welcher Typ
 * an der Adresse liegt, steht beim Befehl, der darauf zugreift ({@code load i32, ptr %p}). So macht es LLVM
 * seit Version 15.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html#type-system">LangRef – Type System</a>
 *   <li><a href="https://llvm.org/docs/OpaquePointers.html">LLVM – Opaque Pointers</a>
 *   <li><a href="https://en.wikipedia.org/wiki/Two%27s_complement">Wikipedia – Zweierkomplement</a> (warum
 *       add für signed und unsigned gleich ist)
 *   <li><a href="https://en.wikipedia.org/wiki/IEEE_754">Wikipedia – IEEE 754</a> (Gleitkommazahlen)
 * </ul>
 */
public sealed interface IrType {

  IrType VOID = new VoidType();
  IrType LABEL = new LabelType();
  IrType PTR = new PointerType();
  /** Wahrheitswert (Ergebnis von Vergleichen). */
  IntegerType I1 = new IntegerType(1);
  /** Byte, z.B. C-{@code char}. */
  IntegerType I8 = new IntegerType(8);
  /** Z.B. C-{@code int}. */
  IntegerType I32 = new IntegerType(32);
  /** Z.B. C-{@code long long}, Zeigergröße auf 64-Bit-Systemen. */
  IntegerType I64 = new IntegerType(64);
  /** C-{@code float}. */
  FloatType F32 = new FloatType(32);
  /** C-{@code double}. */
  FloatType F64 = new FloatType(64);

  /** "Kein Wert" – Rückgabetyp von Funktionen ohne Ergebnis und Typ von Befehlen wie {@code store}. */
  record VoidType() implements IrType {}

  /** Typ eines {@link BasicBlock}, wenn er als Sprungziel in {@code br} benutzt wird. */
  record LabelType() implements IrType {}

  /** Ganzzahl mit beliebiger Bitbreite: {@code i1}, {@code i8}, {@code i32}, {@code i64}, ... */
  record IntegerType(int bits) implements IrType {}

  /** Gleitkommazahl nach IEEE 754 mit 32 ({@code float}) oder 64 ({@code double}) Bit. */
  record FloatType(int bits) implements IrType {}

  /** Eine Speicheradresse. Größe (meist 8 Byte) legt das Backend über den {@code DataLayout} fest. */
  record PointerType() implements IrType {}

  /** Feste Anzahl Elemente gleichen Typs hintereinander im Speicher: {@code [10 x i32]}. */
  record ArrayType(IrType element, long length) implements IrType {}

  /**
   * Mehrere Felder unterschiedlichen Typs hintereinander: {@code { i32, i8 }}. Zwischen den Feldern kann das
   * Backend Füllbytes ("Padding") einfügen, damit jedes Feld richtig ausgerichtet ist – außer bei {@code
   * packed}.
   */
  record StructType(String name, List<IrType> fields, boolean packed) implements IrType {}

  /**
   * Signatur einer Funktion: {@code i32 (i32, i32)}. {@code varArgs} für Funktionen mit beliebig vielen
   * Argumenten wie {@code printf(const char*, ...)}.
   */
  record FunctionType(IrType returnType, List<IrType> parameters, boolean varArgs) implements IrType {}
}
