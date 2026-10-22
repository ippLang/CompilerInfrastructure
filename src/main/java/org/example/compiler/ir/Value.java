package org.example.compiler.ir;

import java.util.List;

/**
 * Alles, was in der IR als Operand eines Befehls verwendet werden kann: Ergebnisse von Instruktionen,
 * Funktionsargumente, Konstanten, globale Variablen, Funktionen und Basic Blocks (als Sprungziel).
 *
 * <h2>Def-Use-Ketten</h2>
 *
 * <p>Jeder Wert kennt seine Verwender ({@link #users()}). In
 *
 * <pre>
 * %t = add i32 %a, 1
 * %u = mul i32 %t, %t
 * ret i32 %t
 * </pre>
 *
 * <p>hat {@code %t} die Verwender {@code mul} und {@code ret}. Optimierungen brauchen das ständig: "Hat dieser
 * Wert überhaupt Verwender? Nein → Befehl löschen" (Dead Code Elimination). Oder: "{@code %t} ist immer 5 →
 * ersetze überall {@code %t} durch 5" – genau das macht {@link #replaceAllUsesWith}.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Jede Instruktion hält ihre Operanden in einer Liste; jeder Wert hält eine Liste seiner Verwender. Beide
 * Listen müssen immer zusammenpassen: Wenn {@link Instruction#setOperand} einen Operanden austauscht, muss
 * die Instruktion beim alten Wert aus {@code users} entfernt und beim neuen eingetragen werden. Am besten
 * passiert das an genau einer Stelle (z.B. in einer gemeinsamen Basisklasse), sonst entstehen schwer zu
 * findende Fehler.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/ProgrammersManual.html">LLVM Programmer's Manual</a>, Abschnitte "The
 *       Value class" und "Iterating over def-use &amp; use-def chains"
 *   <li><a href="https://en.wikipedia.org/wiki/Use-define_chain">Wikipedia – Use-define chain</a>
 * </ul>
 */
public interface Value {

  IrType type();

  /**
   * Name für die Textausgabe, z.B. {@code "sum"} für {@code %sum}. Leer bei unbenannten Werten; der {@link
   * IrPrinter} nummeriert diese dann durch ({@code %0}, {@code %1}, ...).
   */
  String name();

  /** Instruktionen, die diesen Wert als Operand verwenden (Def-Use-Kette). */
  List<Instruction> users();

  /** Ersetzt jede Verwendung dieses Werts durch {@code replacement}. Danach hat dieser Wert keine Verwender mehr. */
  void replaceAllUsesWith(Value replacement);
}
