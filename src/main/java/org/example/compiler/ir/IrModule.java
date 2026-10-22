package org.example.compiler.ir;

import java.util.List;
import java.util.Optional;
import org.example.compiler.common.TargetTriple;
import org.example.compiler.ir.IrType.FunctionType;

/**
 * Die oberste Einheit der IR: alles, was aus einer Quelldatei entsteht – ihre Funktionen und globalen
 * Variablen. Aus einem Modul macht das Backend später genau eine Objektdatei.
 *
 * <pre>
 * ; Modul "main"
 * target triple = "x86_64-pc-windows-msvc"
 *
 * &#64;counter = global i32 0
 *
 * declare i32 &#64;printf(ptr, ...)
 *
 * define i32 &#64;main() {
 * entry:
 *   ret i32 0
 * }
 * </pre>
 *
 * <p>Das Target Triple steht schon in der IR, weil das Frontend manchmal zielabhängige Entscheidungen
 * treffen muss (z.B. wie groß {@code long} ist: unter Linux 64 Bit, unter Windows 32 Bit).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html#module-structure">LangRef – Module Structure</a>
 * </ul>
 */
public interface IrModule {

  /** Name des Moduls, meist der Dateiname ohne Endung. */
  String name();

  TargetTriple target();

  List<IrFunction> functions();

  List<IrGlobal> globals();

  /** Sucht eine Funktion nach Namen, z.B. um bei einem Aufruf das Ziel zu finden. */
  Optional<IrFunction> function(String name);

  /** Legt eine neue Funktion an – zunächst ohne Blöcke, also als Deklaration. */
  IrFunction addFunction(String name, FunctionType type, Linkage linkage);

  /**
   * Legt eine neue globale Variable an.
   *
   * @param initializer Startwert, oder {@code null} für eine Deklaration (Definition in anderer Datei)
   */
  IrGlobal addGlobal(String name, IrType valueType, Linkage linkage, Constant initializer);
}
