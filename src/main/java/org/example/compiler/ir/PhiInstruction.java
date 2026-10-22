package org.example.compiler.ir;

import java.util.List;

/**
 * Der Phi-Knoten ({@link Opcode#PHI}): wählt einen Wert abhängig davon, aus welchem Vorgängerblock die
 * Ausführung gerade kommt.
 *
 * <h2>Warum braucht man das?</h2>
 *
 * <p>In SSA-Form darf jeder Wert nur einmal zugewiesen werden. Was aber, wenn eine Variable je nach Weg
 * unterschiedliche Werte hat?
 *
 * <pre>
 * C:                         IR in SSA-Form:
 *
 * int x;                     entry:
 * if (c) x = 1;                br i1 %c, label %then, label %else
 * else   x = 2;              then:
 * return x;                    br label %end
 *                            else:
 *                              br label %end
 *                            end:
 *                              %x = phi i32 [ 1, %then ], [ 2, %else ]
 *                              ret i32 %x
 * </pre>
 *
 * <p>Der Phi-Knoten sagt: "Kam ich aus {@code then}, ist {@code %x} gleich 1; kam ich aus {@code else}, ist
 * {@code %x} gleich 2." Er braucht für <b>jeden</b> Vorgänger genau einen Eintrag und muss ganz am Anfang des
 * Blocks stehen.
 *
 * <h2>Wo kommen Phi-Knoten her, wo gehen sie hin?</h2>
 *
 * <ul>
 *   <li><b>Erzeugen:</b> Am einfachsten gar nicht im Frontend, sondern durch den Pass {@code mem2reg}, der
 *       {@code alloca}/{@code load}/{@code store} in SSA-Werte mit Phi-Knoten umbaut. Dafür braucht man den
 *       {@link org.example.compiler.middleend.DominatorTree} (Phi-Knoten gehören an die
 *       "Dominanzgrenze").
 *   <li><b>Entfernen:</b> CPUs kennen kein Phi. Das Backend ersetzt jeden Phi-Knoten durch Kopierbefehle am
 *       Ende der Vorgängerblöcke ({@code then}: "x := 1", {@code else}: "x := 2").
 * </ul>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html#phi-instruction">LangRef: phi</a>
 *   <li><a href="https://llvm.org/docs/tutorial/MyFirstLanguageFrontend/LangImpl05.html">Kaleidoscope Kapitel
 *       5</a> (erzeugt Phi-Knoten für if/else direkt)
 *   <li><a href="https://en.wikipedia.org/wiki/Static_single-assignment_form">Wikipedia – Static
 *       single-assignment form</a>, Abschnitte zu Phi-Funktionen und zur Konstruktion
 *   <li>Paper: Braun et al., "Simple and Efficient Construction of Static Single Assignment Form" (2013) –
 *       einfacher Algorithmus, um SSA direkt im Frontend zu bauen
 *   <li>Paper: Cytron et al., "Efficiently Computing Static Single Assignment Form and the Control Dependence
 *       Graph" (1991) – der klassische Algorithmus hinter mem2reg
 *   <li>Suchbegriffe: "phi node", "SSA construction", "SSA destruction", "critical edge splitting"
 * </ul>
 */
public interface PhiInstruction extends Instruction {

  /** Ein Eintrag: "kommt die Ausführung aus {@code block}, gilt {@code value}". */
  record Incoming(Value value, BasicBlock block) {}

  List<Incoming> incoming();

  void addIncoming(Value value, BasicBlock block);
}
