package org.example.compiler.middleend;

/**
 * Eine einzelne Transformation auf der IR. Jeder Pass macht genau eine Sache – komplexe Optimierung entsteht
 * durch Hintereinanderschalten vieler einfacher Passes.
 *
 * <p>Es gibt zwei Arten: {@link FunctionPass} (sieht eine Funktion) und {@link ModulePass} (sieht das ganze
 * Modul, z.B. für Optimierungen über Funktionsgrenzen hinweg).
 *
 * <h2>Gute erste Passes, ungefähr nach Schwierigkeit</h2>
 *
 * <ol>
 *   <li><b>Konstantenfaltung</b> ("constant folding"): Befehle, deren Operanden alle Konstanten sind,
 *       ausrechnen und durch das Ergebnis ersetzen.
 *   <li><b>Entfernen toten Codes</b> ("dead code elimination", DCE): Befehle ohne Verwender und ohne
 *       Nebenwirkung löschen (also nicht {@code store} oder {@code call}).
 *   <li><b>Unerreichbare Blöcke entfernen</b> und Blöcke zusammenlegen, die nur hintereinander springen
 *       ("simplify CFG").
 *   <li><b>mem2reg</b>: {@code alloca}s, die nur mit {@code load}/{@code store} benutzt werden, in SSA-Werte mit
 *       Phi-Knoten umwandeln. Der wichtigste Pass überhaupt – danach greifen alle anderen viel besser.
 *   <li><b>Inlining</b>: Aufrufe kleiner Funktionen durch deren Rumpf ersetzen.
 *   <li><b>GVN</b> ("global value numbering"): doppelt berechnete Ausdrücke nur einmal berechnen.
 *   <li><b>LICM</b> ("loop-invariant code motion"): Berechnungen, die sich in einer Schleife nicht ändern,
 *       vor die Schleife ziehen.
 * </ol>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/Passes.html">LLVM – Analysis and Transform Passes</a>
 *   <li>Wikipedia: <a href="https://en.wikipedia.org/wiki/Constant_folding">Constant folding</a>, <a
 *       href="https://en.wikipedia.org/wiki/Dead-code_elimination">Dead-code elimination</a>, <a
 *       href="https://en.wikipedia.org/wiki/Global_value_numbering">Global value numbering</a>, <a
 *       href="https://en.wikipedia.org/wiki/Loop-invariant_code_motion">Loop-invariant code motion</a>
 * </ul>
 */
public sealed interface Pass permits ModulePass, FunctionPass {

  /** Name für Log-Ausgaben, z.B. um zu sehen, welcher Pass gerade läuft oder einen Fehler eingebaut hat. */
  default String name() {
    return getClass().getSimpleName();
  }
}
