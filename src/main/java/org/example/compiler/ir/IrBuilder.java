package org.example.compiler.ir;

import java.util.List;
import org.example.compiler.ir.CompareInstruction.Predicate;
import org.example.compiler.ir.IrType.FloatType;
import org.example.compiler.ir.IrType.FunctionType;
import org.example.compiler.ir.IrType.IntegerType;

/**
 * Werkzeug zum bequemen Erzeugen von Instruktionen – das wichtigste Hilfsmittel des {@link
 * org.example.compiler.frontend.IrGenerator}.
 *
 * <p>Der Builder hat eine <b>Einfügeposition</b> wie ein Textcursor. Jede erzeugte Instruktion wird dort
 * eingefügt, danach steht der Cursor dahinter. Mit {@link #positionAtEnd} setzt man ihn ans Ende eines
 * Blocks.
 *
 * <h2>Beispiel</h2>
 *
 * <p>So entsteht {@code int add(int a, int b) { return a + b; }}:
 *
 * <pre>{@code
 * IrModule module = factory.createModule("demo", target);
 * FunctionType type = new FunctionType(IrType.I32, List.of(IrType.I32, IrType.I32), false);
 * IrFunction add = module.addFunction("add", type, Linkage.EXTERNAL);
 *
 * IrBuilder b = factory.createBuilder();
 * b.positionAtEnd(add.appendBlock("entry"));
 * Value sum = b.add(add.arguments().get(0), add.arguments().get(1), "sum");
 * b.ret(sum);
 * }</pre>
 *
 * <p>Ergebnis: {@code define i32 @add(i32 %a, i32 %b) { entry: %sum = add i32 %a, %b  ret i32 %sum }}
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Der Builder merkt sich Block und Position, erzeugt die passende Instruktion, prüft dabei die Typen
 * (beide Operanden von {@code add} gleich?) und fügt sie ein. Wert-liefernde Methoden geben {@link Value}
 * statt {@link Instruction} zurück: Sind beide Operanden Konstanten, darf der Builder das Ergebnis gleich
 * ausrechnen und eine Konstante zurückgeben ({@code add 2, 3} → {@code 5}), statt einen Befehl zu erzeugen.
 * Das ist eine kostenlose erste Optimierung ("constant folding").
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/tutorial/MyFirstLanguageFrontend/LangImpl03.html">Kaleidoscope Kapitel
 *       3</a> (zeigt die Benutzung von LLVMs IRBuilder)
 *   <li><a href="https://llvm.org/doxygen/classllvm_1_1IRBuilderBase.html">LLVM IRBuilderBase – API</a> (das
 *       Vorbild; viele Methoden mehr)
 *   <li><a href="https://en.wikipedia.org/wiki/Constant_folding">Wikipedia – Constant folding</a>
 * </ul>
 */
public interface IrBuilder {

  /** Setzt den Cursor ans Ende von {@code block}; neue Instruktionen werden dort angehängt. */
  void positionAtEnd(BasicBlock block);

  /** Setzt den Cursor direkt vor {@code instruction}. */
  void positionBefore(Instruction instruction);

  /** Der Block, in dem der Cursor gerade steht. */
  BasicBlock insertBlock();

  // ---------------------------------------------------------------------------------------------------
  // Konstanten
  // ---------------------------------------------------------------------------------------------------

  /** Ganzzahl-Konstante, z.B. {@code constInt(IrType.I32, 42)}. */
  Constant constInt(IntegerType type, long value);

  /** Gleitkomma-Konstante, z.B. {@code constFloat(IrType.F64, 3.14)}. */
  Constant constFloat(FloatType type, double value);

  /** Der Nullzeiger ({@code null} / C: {@code NULL}). */
  Constant constNull();

  /** "Irgendein Wert" – z.B. für nicht initialisierte Variablen. Optimierungen dürfen jeden Wert einsetzen. */
  Constant undef(IrType type);

  // ---------------------------------------------------------------------------------------------------
  // Arithmetik, Vergleiche, Konvertierungen
  // ---------------------------------------------------------------------------------------------------

  /**
   * Zweistellige Rechnung für alle Arithmetik- und Bit-Opcodes ({@link Opcode#ADD} bis {@link Opcode#ASHR}).
   *
   * @param name Name des Ergebnisses für die Textausgabe; {@code ""} für unbenannt
   */
  Value binary(Opcode opcode, Value lhs, Value rhs, String name);

  default Value add(Value lhs, Value rhs, String name) {
    return binary(Opcode.ADD, lhs, rhs, name);
  }

  default Value sub(Value lhs, Value rhs, String name) {
    return binary(Opcode.SUB, lhs, rhs, name);
  }

  default Value mul(Value lhs, Value rhs, String name) {
    return binary(Opcode.MUL, lhs, rhs, name);
  }

  /** Vergleich; erzeugt {@code icmp} oder {@code fcmp} je nach Typ der Operanden. Ergebnis ist {@code i1}. */
  Value compare(Predicate predicate, Value lhs, Value rhs, String name);

  /** Typumwandlung mit einem der Konvertierungs-Opcodes ({@link Opcode#TRUNC} bis {@link Opcode#BITCAST}). */
  Value cast(Opcode opcode, Value value, IrType targetType, String name);

  /** {@code condition ? ifTrue : ifFalse} ohne Sprung, siehe {@link Opcode#SELECT}. */
  Value select(Value condition, Value ifTrue, Value ifFalse, String name);

  /** Leerer Phi-Knoten; die Einträge fügt man danach mit {@link PhiInstruction#addIncoming} hinzu. */
  PhiInstruction phi(IrType type, String name);

  // ---------------------------------------------------------------------------------------------------
  // Speicher
  // ---------------------------------------------------------------------------------------------------

  /** Platz auf dem Stack reservieren, liefert die Adresse. Am besten im Entry-Block, siehe {@link Opcode#ALLOCA}. */
  Value alloca(IrType type, String name);

  /** Wert vom Typ {@code type} von der Adresse {@code pointer} lesen. */
  Value load(IrType type, Value pointer, String name);

  /** {@code value} an die Adresse {@code pointer} schreiben. */
  Instruction store(Value value, Value pointer);

  /** Adresse eines Elements/Felds berechnen, siehe {@link Opcode#GET_ELEMENT_PTR}. */
  Value getElementPtr(IrType sourceType, Value pointer, List<Value> indices, String name);

  // ---------------------------------------------------------------------------------------------------
  // Aufrufe
  // ---------------------------------------------------------------------------------------------------

  /** Aufruf über eine beliebige Adresse (z.B. Funktionszeiger); {@code type} ist die Signatur des Ziels. */
  Value call(FunctionType type, Value callee, List<Value> arguments, String name);

  /** Direkter Aufruf einer bekannten Funktion. */
  default Value call(IrFunction callee, List<Value> arguments, String name) {
    return call(callee.functionType(), callee, arguments, name);
  }

  // ---------------------------------------------------------------------------------------------------
  // Terminatoren – danach ist der Block abgeschlossen
  // ---------------------------------------------------------------------------------------------------

  Instruction ret(Value value);

  Instruction retVoid();

  /** Unbedingter Sprung. */
  Instruction br(BasicBlock target);

  /** Bedingter Sprung; {@code condition} muss vom Typ {@code i1} sein. */
  Instruction condBr(Value condition, BasicBlock ifTrue, BasicBlock ifFalse);

  Instruction unreachable();
}
