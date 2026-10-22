package org.example.compiler.ir;

import java.io.IOException;

/**
 * Gibt die IR als lesbaren Text aus – im selben Format wie LLVMs {@code .ll}-Dateien.
 *
 * <p><b>Früh bauen!</b> Der Printer ist das wichtigste Debugging-Werkzeug des ganzen Compilers: Man sieht
 * sofort, was der IrGenerator erzeugt und was ein Pass verändert hat. Er wird auch für die Ausgabe mit
 * {@link org.example.compiler.common.EmitKind#IR} verwendet.
 *
 * <h2>Umsetzung</h2>
 *
 * <ul>
 *   <li>Module: zuerst {@code target triple}, dann globale Variablen, dann Funktionen.
 *   <li>Funktionen: {@code define <typ> @name(<parameter>)} und <code>{</code>, dann Block für Block mit Label und
 *       eingerückten Instruktionen.
 *   <li>Unbenannte Werte (leerer {@link Value#name()}) pro Funktion fortlaufend nummerieren: {@code %0},
 *       {@code %1}, ... – dafür vor der Ausgabe einmal durchlaufen und eine {@code Map<Value, String>}
 *       füllen.
 *   <li>Wenn das Format exakt dem von LLVM entspricht, kann man die Ausgabe sogar mit LLVM-Werkzeugen
 *       prüfen: {@code opt -passes=verify datei.ll} oder mit {@code clang datei.ll -o programm} direkt in ein
 *       Programm übersetzen – ein toller Test für das eigene Frontend, bevor das eigene Backend fertig ist!
 * </ul>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html#identifiers">LangRef – Identifiers</a> (Namensregeln
 *       für <code>%</code> und <code>&#64;</code>)
 *   <li><a href="https://godbolt.org">Compiler Explorer</a> mit {@code -emit-llvm}: so soll die Ausgabe
 *       aussehen
 * </ul>
 */
public interface IrPrinter {

  void print(IrModule module, Appendable out) throws IOException;
}
