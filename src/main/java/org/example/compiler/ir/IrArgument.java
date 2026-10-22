package org.example.compiler.ir;

/**
 * Ein Parameter einer {@link IrFunction}, z.B. {@code %a} und {@code %b} in
 * {@code define i32 @add(i32 %a, i32 %b)}.
 *
 * <p>Innerhalb der Funktion ist ein Argument ein ganz normaler {@link Value}, den man als Operand verwenden
 * kann. Wo der Wert zur Laufzeit tatsächlich herkommt (welches CPU-Register, welche Stack-Position),
 * entscheidet erst das Backend anhand der {@link org.example.compiler.backend.CallingConvention}.
 *
 * <p>Tipp: Wenn die Quellsprache erlaubt, Parameter zu verändern ({@code a = a + 1;}), legt der {@link
 * org.example.compiler.frontend.IrGenerator} am Funktionsanfang ein {@code alloca} an und speichert das
 * Argument dort hinein – danach wird es wie jede lokale Variable behandelt.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html#functions">LangRef – Functions</a>
 * </ul>
 */
public interface IrArgument extends Value {

  IrFunction parent();

  /** Position in der Parameterliste, beginnend bei 0. */
  int index();
}
