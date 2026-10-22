/**
 * Die Zwischendarstellung (IR, "Intermediate Representation"): eine einfache, sprach- und
 * CPU-unabhängige Programmiersprache, die nur der Compiler selbst benutzt. Das Modell ist an LLVM-IR
 * angelehnt.
 *
 * <h2>Warum eine IR?</h2>
 *
 * <p>Quellsprachen sind komplex (Schleifen, Klassen, Ausdrücke beliebiger Tiefe), Maschinencode ist
 * CPU-spezifisch. Die IR liegt dazwischen: Sie kennt nur sehr einfache Befehle ("addiere zwei Werte", "lade
 * aus dem Speicher", "springe zu Block X"), hat aber noch unbegrenzt viele benannte Werte und keine
 * CPU-Register. Optimierungen schreibt man einmal auf der IR, und sie wirken für alle Sprachen und CPUs.
 *
 * <h2>Aufbau</h2>
 *
 * <pre>
 * IrModule          eine Übersetzungseinheit (eine Quelldatei)
 * ├── IrGlobal      globale Variablen
 * └── IrFunction    Funktionen
 *     └── BasicBlock        Folge von Befehlen ohne Sprünge dazwischen
 *         └── Instruction   ein einzelner Befehl, z.B. add, load, br
 * </pre>
 *
 * <p>Alles, was einen Wert liefert und als Operand benutzt werden kann, ist ein {@link
 * org.example.compiler.ir.Value}: Instruktionen, Funktionsargumente, Konstanten, globale Variablen.
 *
 * <h2>Beispiel in Textform</h2>
 *
 * <p>Die C-Funktion {@code int max(int a, int b) { if (a > b) return a; return b; }} sieht in IR so aus:
 *
 * <pre>
 * define i32 &#64;max(i32 %a, i32 %b) {
 * entry:
 *   %cmp = icmp sgt i32 %a, %b              ; vergleiche: a > b (vorzeichenbehaftet)?
 *   br i1 %cmp, label %then, label %else    ; springe abhängig vom Ergebnis
 * then:
 *   ret i32 %a
 * else:
 *   ret i32 %b
 * }
 * </pre>
 *
 * <ul>
 *   <li>{@code @name} = globaler Name (Funktion, globale Variable), {@code %name} = lokaler Wert
 *   <li>{@code i32} = 32-Bit-Ganzzahl, {@code i1} = Wahrheitswert (1 Bit)
 *   <li>{@code entry:}, {@code then:} = Namen der Basic Blocks
 * </ul>
 *
 * <h2>SSA-Form</h2>
 *
 * <p>Die wichtigste Regel: <b>Jeder Wert wird genau einmal definiert</b> und danach nie mehr verändert
 * ("Static Single Assignment"). Statt {@code x = x + 1} entsteht ein neuer Wert {@code %x2 = add i32 %x1, 1}.
 * Dadurch weiß man bei jeder Verwendung sofort, wo der Wert herkommt – das macht Optimierungen viel
 * einfacher. Wenn je nach Weg durch das Programm verschiedene Werte ankommen, wählt ein {@link
 * org.example.compiler.ir.PhiInstruction Phi-Knoten} den richtigen aus.
 *
 * <p>Tipp: Das Frontend muss die SSA-Form nicht selbst herstellen. Variablen als Speicherplätze ({@code
 * alloca}/{@code load}/{@code store}) erzeugen, den Rest erledigt der {@code mem2reg}-Pass.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html">LLVM Language Reference</a> – die vollständige
 *       Beschreibung von LLVM-IR; zu jedem Opcode in {@link org.example.compiler.ir.Opcode} gibt es dort einen
 *       Abschnitt
 *   <li><a href="https://llvm.org/docs/ProgrammersManual.html">LLVM Programmer's Manual</a> – wie die
 *       Datenstrukturen (Value, Instruction, BasicBlock, Use-Listen) in LLVM gebaut sind
 *   <li><a href="https://mapping-high-level-constructs-to-llvm-ir.readthedocs.io/">Mapping High Level
 *       Constructs to LLVM IR</a>
 *   <li><a href="https://c9x.me/compile/doc/il.html">QBE Intermediate Language</a> – eine viel kleinere
 *       SSA-IR, gut zum Vergleichen
 *   <li><a href="https://en.wikipedia.org/wiki/Static_single-assignment_form">Wikipedia – Static
 *       single-assignment form</a>, <a href="https://en.wikipedia.org/wiki/Intermediate_representation">Intermediate
 *       representation</a>
 *   <li>Selbst ausprobieren: {@code clang -S -emit-llvm -O0 datei.c} oder <a
 *       href="https://godbolt.org">Compiler Explorer</a> mit {@code -emit-llvm}
 * </ul>
 */
package org.example.compiler.ir;
