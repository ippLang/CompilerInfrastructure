package org.example.compiler.ir;

/**
 * Ein Wert, der schon beim Übersetzen feststeht und sich zur Laufzeit nie ändert.
 *
 * <p>Beispiele: die Zahl {@code i32 42}, {@code double 3.14}, der Nullzeiger {@code null}, {@code undef}
 * ("irgendein Wert, egal welcher"), aber auch die <i>Adresse</i> einer globalen Variable oder Funktion –
 * die steht zwar erst nach dem Linken fest, ändert sich aber zur Laufzeit nicht.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Für jede Art eine eigene Klasse ({@code ConstantInt}, {@code ConstantFloat}, {@code ConstantNull},
 * {@code Undef}). Erzeugt werden sie über den {@link IrBuilder}. Tipp: gleiche Konstanten nur einmal anlegen
 * (z.B. Cache in einer {@code Map}), dann kann man sie mit {@code ==} vergleichen – so macht es LLVM.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html#constants">LangRef – Constants</a>
 *   <li><a href="https://llvm.org/docs/LangRef.html#undefined-values">LangRef – Undefined Values</a>
 * </ul>
 */
public interface Constant extends Value {}
