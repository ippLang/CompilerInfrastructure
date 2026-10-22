/**
 * Middle End: verbessert die IR, ohne das Verhalten des Programms zu ändern – unabhängig von Quellsprache
 * und CPU.
 *
 * <h2>Was heißt optimieren?</h2>
 *
 * <p>Der IrGenerator erzeugt bewusst einfachen, umständlichen Code. Das Middle End räumt auf. Beispiele:
 *
 * <pre>
 * Konstantenfaltung     %x = add i32 2, 3          →  (überall 5 einsetzen)
 * Toter Code            %y = mul i32 %a, %b        →  löschen, wenn %y nie benutzt wird
 * mem2reg               alloca/store/load          →  direkte SSA-Werte (Register statt Speicher)
 * Inlining              call &#64;square(i32 %x)       →  Rumpf von square direkt einsetzen
 * Schleifeninvarianten  a*b in jeder Iteration     →  einmal vor der Schleife berechnen
 * </pre>
 *
 * <h2>Bausteine</h2>
 *
 * <ul>
 *   <li>{@link org.example.compiler.middleend.Pass} – eine einzelne Transformation ("entferne toten Code")
 *   <li>{@link org.example.compiler.middleend.FunctionAnalysis} – berechnet Wissen über eine Funktion, ohne
 *       sie zu ändern (z.B. {@link org.example.compiler.middleend.DominatorTree})
 *   <li>{@link org.example.compiler.middleend.AnalysisManager} – speichert Analyse-Ergebnisse zwischen, bis
 *       ein Pass die Funktion ändert
 *   <li>{@link org.example.compiler.middleend.PassManager} – führt eine Liste von Passes nacheinander aus
 *   <li>{@link org.example.compiler.middleend.PassPipelineBuilder} – stellt die Liste je nach {@code -O}-Stufe
 *       zusammen
 * </ul>
 *
 * <p>Ein Compiler funktioniert auch ganz ohne Middle End (das ist {@code -O0}). Deshalb kommt es in der
 * Umsetzungsreihenfolge erst, wenn das erste Programm schon läuft.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/Passes.html">LLVM – Analysis and Transform Passes</a> (Liste aller
 *       LLVM-Passes mit Kurzbeschreibung – gut, um Ideen zu sammeln)
 *   <li><a href="https://llvm.org/docs/NewPassManager.html">LLVM – Using the New Pass Manager</a> (Vorbild
 *       für PassManager und AnalysisManager)
 *   <li><a href="https://llvm.org/docs/WritingAnLLVMNewPMPass.html">LLVM – Writing an LLVM Pass</a>
 *   <li><a href="https://llvm.org/docs/tutorial/MyFirstLanguageFrontend/LangImpl04.html">Kaleidoscope Kapitel
 *       4 – Adding Optimizer Support</a>
 *   <li>Cooper/Torczon, "Engineering a Compiler", Kapitel 8–10 (Optimierung, Datenflussanalyse, skalare
 *       Optimierungen)
 *   <li><a href="https://en.wikipedia.org/wiki/Optimizing_compiler">Wikipedia – Optimizing compiler</a>
 *   <li>Im <a href="https://godbolt.org">Compiler Explorer</a> {@code -O0 -emit-llvm} und {@code -O2
 *       -emit-llvm} vergleichen; mit {@code -mllvm -print-after-all} sieht man die IR nach jedem Pass
 * </ul>
 */
package org.example.compiler.middleend;
