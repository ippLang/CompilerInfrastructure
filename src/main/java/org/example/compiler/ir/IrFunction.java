package org.example.compiler.ir;

import java.util.List;
import org.example.compiler.ir.IrType.FunctionType;

/**
 * Eine Funktion der IR: Signatur, Parameter und Rumpf aus {@link BasicBlock}s.
 *
 * <p><b>Definition oder Deklaration:</b>
 *
 * <pre>
 * define i32 &#64;add(i32 %a, i32 %b) { ... }   ; Definition: mit Rumpf, wird übersetzt
 * declare i32 &#64;printf(ptr, ...)             ; Deklaration: nur Signatur, Rumpf liegt woanders
 * </pre>
 *
 * <p>Deklarationen braucht man, um Funktionen aus anderen Dateien oder Bibliotheken aufzurufen. Der Linker
 * verbindet den Aufruf später mit der echten Definition.
 *
 * <p>Der erste Block ({@link #entryBlock()}) wird beim Aufruf zuerst ausgeführt. Er darf keine Vorgänger
 * haben, also nie Sprungziel sein.
 *
 * <p>Als {@link Value} steht eine Funktion für ihre <i>Adresse</i> (Typ {@link IrType#PTR}) – so kann man sie
 * aufrufen ({@code call}) oder als Funktionszeiger weitergeben.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html#functions">LangRef – Functions</a>
 * </ul>
 */
public interface IrFunction extends Constant {

  IrModule parent();

  /** Rückgabetyp und Parametertypen. */
  FunctionType functionType();

  Linkage linkage();

  List<IrArgument> arguments();

  /** Basic Blocks in der Reihenfolge, in der sie später im Maschinencode liegen; leer bei Deklarationen. */
  List<BasicBlock> blocks();

  /** Hängt einen neuen, leeren Block ans Ende an. Der erste angehängte Block wird zum Entry-Block. */
  BasicBlock appendBlock(String label);

  default boolean isDeclaration() {
    return blocks().isEmpty();
  }

  default BasicBlock entryBlock() {
    return blocks().get(0);
  }
}
