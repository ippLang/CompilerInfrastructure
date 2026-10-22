package org.example.compiler.middleend;

import org.example.compiler.common.OptimizationLevel;

/**
 * Stellt die Folge von Passes für eine Optimierungsstufe zusammen.
 *
 * <p>Die Reihenfolge ist wichtig: Passes ermöglichen sich gegenseitig neue Optimierungen. Nach {@code
 * mem2reg} findet die Konstantenfaltung viel mehr; nach der Konstantenfaltung gibt es mehr toten Code. Darum
 * laufen manche Passes mehrfach.
 *
 * <h2>Vorschlag für den Anfang</h2>
 *
 * <pre>
 * O0:  (nichts)
 * O1:  mem2reg → Konstantenfaltung → DCE → SimplifyCFG
 * O2:  O1 → Inlining → mem2reg → Konstantenfaltung → GVN → LICM → DCE → SimplifyCFG
 * O3:  wie O2, aber großzügigeres Inlining, Schleifen aufrollen
 * Os:  wie O2, aber Inlining nur, wenn der Code dadurch nicht größer wird
 * </pre>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>LLVMs echte Pipeline anzeigen: {@code opt -passes='default<O2>' -print-pipeline-passes < /dev/null}
 *       (sehr lang – aber man sieht, welche Passes wie oft laufen)
 *   <li><a href="https://gcc.gnu.org/onlinedocs/gcc/Optimize-Options.html">GCC – Optimize Options</a>
 *   <li>Suchbegriff: "phase ordering problem"
 * </ul>
 */
public interface PassPipelineBuilder {

  PassManager build(OptimizationLevel level);
}
