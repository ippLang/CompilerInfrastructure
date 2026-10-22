package org.example.compiler.ir;

import java.util.Optional;

/**
 * Eine globale Variable: existiert während der ganzen Programmlaufzeit genau einmal, außerhalb jeder
 * Funktion.
 *
 * <pre>
 * C:   int counter = 0;
 *      const char* msg = "Hallo";
 *
 * IR:  &#64;counter = global i32 0
 *      &#64;.str = private constant [6 x i8] c"Hallo\00"     ; String-Literal mit Null-Byte am Ende
 * </pre>
 *
 * <p><b>Wichtig:</b> Als {@link Value} steht {@code @counter} für die <i>Adresse</i> der Variable
 * (Typ {@link IrType#PTR}), nicht für ihren Inhalt. Zum Lesen braucht man {@code load i32, ptr @counter},
 * zum Schreiben {@code store}. Der Typ des Inhalts steht in {@link #valueType()}.
 *
 * <p>Das Backend legt globale Variablen in Daten-Sections der Objektdatei ab: veränderliche mit Startwert in
 * {@code .data}, konstante in {@code .rodata}, mit 0 initialisierte in {@code .bss}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html#global-variables">LangRef – Global Variables</a>
 * </ul>
 */
public interface IrGlobal extends Constant {

  /** Typ des Inhalts, z.B. {@code i32} oder {@code [6 x i8]}. */
  IrType valueType();

  Linkage linkage();

  /** Startwert. Leer bei reinen Deklarationen ({@code extern int counter;} – Definition in einer anderen Datei). */
  Optional<Constant> initializer();

  /** {@code true}, wenn der Inhalt nie geschrieben wird (landet dann im schreibgeschützten {@code .rodata}). */
  boolean isConstant();
}
