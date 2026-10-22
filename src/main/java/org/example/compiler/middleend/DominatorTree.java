package org.example.compiler.middleend;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.example.compiler.ir.BasicBlock;

/**
 * Ergebnis der Dominanzanalyse – eine der wichtigsten Analysen überhaupt; Grundlage für {@code mem2reg}, den
 * {@link org.example.compiler.ir.IrVerifier}, Schleifenerkennung und viele Optimierungen.
 *
 * <h2>Was ist Dominanz?</h2>
 *
 * <p>Block A <b>dominiert</b> Block B, wenn jeder Weg vom Entry-Block zu B durch A führt. Man kommt also nie
 * nach B, ohne vorher A ausgeführt zu haben.
 *
 * <pre>
 *         entry            entry dominiert alle Blöcke.
 *        /     \           then dominiert nur sich selbst –
 *     then     else        man kann end auch über else erreichen.
 *        \     /           Unmittelbarer Dominator von end ist also entry.
 *          end
 * </pre>
 *
 * <p>Ordnet man jedem Block seinen unmittelbaren Dominator als "Elternteil" zu, entsteht ein Baum – der
 * Dominatorbaum.
 *
 * <p><b>Dominanzgrenze</b> ("dominance frontier") von A: die Blöcke, an denen A's Dominanz "endet" – wo also
 * Wege von A mit Wegen zusammenfließen, die nicht durch A gehen. Im Beispiel ist {@code end} in der
 * Dominanzgrenze von {@code then}. Genau dort braucht man Phi-Knoten, wenn in {@code then} eine Variable
 * geändert wird.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Empfehlung: der Algorithmus von Cooper, Harvey und Kennedy – wenige Zeilen, iterativ über die Blöcke in
 * Reverse-Postorder, in der Praxis schnell genug. Die Dominanzgrenzen lassen sich danach im selben Paper
 * einfach mitberechnen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Paper: Cooper, Harvey, Kennedy, "A Simple, Fast Dominance Algorithm" (2001) – frei als PDF im Netz,
 *       sehr gut lesbar
 *   <li><a href="https://en.wikipedia.org/wiki/Dominator_(graph_theory)">Wikipedia – Dominator (graph
 *       theory)</a>
 *   <li>Paper: Cytron et al., "Efficiently Computing Static Single Assignment Form ..." (1991) – Phi-Platzierung
 *       mit Dominanzgrenzen
 *   <li>Suchbegriffe: "reverse postorder", "Lengauer-Tarjan" (schnellerer, aber komplizierter Algorithmus)
 * </ul>
 */
public interface DominatorTree {

  /** {@code true}, wenn jeder Weg vom Entry-Block zu {@code block} über {@code dominator} führt. */
  boolean dominates(BasicBlock dominator, BasicBlock block);

  /** Der "nächste" Dominator (Elternteil im Baum); leer für den Entry-Block. */
  Optional<BasicBlock> immediateDominator(BasicBlock block);

  /** Blöcke, deren unmittelbarer Dominator {@code block} ist (Kinder im Baum). */
  List<BasicBlock> children(BasicBlock block);

  /** Blöcke, an denen Phi-Knoten für in {@code block} definierte Werte nötig werden können. */
  Set<BasicBlock> dominanceFrontier(BasicBlock block);
}
