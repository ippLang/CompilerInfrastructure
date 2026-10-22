package org.example.compiler.ir;

import java.util.List;
import java.util.Optional;

/**
 * Ein Basic Block: eine Folge von Instruktionen, die immer komplett von oben nach unten ausgeführt wird.
 *
 * <p>Regeln:
 *
 * <ul>
 *   <li>Man kann nur am <b>Anfang</b> hineinspringen (nicht in die Mitte).
 *   <li>Der <b>letzte</b> Befehl ist immer ein Terminator ({@code br}, {@code ret}, ...), der sagt, wo es
 *       weitergeht. Kein anderer Befehl darf springen.
 * </ul>
 *
 * <p>Alle Blöcke einer Funktion bilden zusammen mit den Sprüngen den <b>Kontrollflussgraphen</b> (CFG). Für
 * eine Schleife {@code while (i < n) { i = i + 1; }}:
 *
 * <pre>
 *   entry ──▶ cond ──(i &lt; n)──▶ body
 *              ▲  │                │
 *              │  └──(sonst)──▶ exit
 *              └──────────────────┘
 * </pre>
 *
 * <p>{@code cond} hat die Vorgänger {@code entry} und {@code body} und die Nachfolger {@code body} und
 * {@code exit}.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Nachfolger muss man nicht speichern: Es sind genau die Block-Operanden des Terminators. Vorgänger sind
 * die Blöcke, deren Terminator diesen Block in {@link #users()} hat. Beides kann man jedes Mal neu berechnen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Basic_block">Wikipedia – Basic block</a>, <a
 *       href="https://en.wikipedia.org/wiki/Control-flow_graph">Control-flow graph</a>
 *   <li><a href="https://llvm.org/docs/LangRef.html#terminator-instructions">LangRef – Terminator
 *       Instructions</a>
 * </ul>
 */
public interface BasicBlock extends Value {

  IrFunction parent();

  List<Instruction> instructions();

  /** Blöcke, die hierher springen können. */
  List<BasicBlock> predecessors();

  /** Blöcke, zu denen der Terminator springen kann. */
  List<BasicBlock> successors();

  @Override
  default IrType type() {
    return IrType.LABEL;
  }

  /** Der abschließende Sprung-/Rückkehrbefehl; leer, solange der Block noch im Aufbau ist. */
  default Optional<Instruction> terminator() {
    List<Instruction> instructions = instructions();
    if (instructions.isEmpty()) {
      return Optional.empty();
    }
    Instruction last = instructions.get(instructions.size() - 1);
    return last.isTerminator() ? Optional.of(last) : Optional.empty();
  }
}
