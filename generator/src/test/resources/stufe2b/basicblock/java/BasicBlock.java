// ERZEUGT aus ir.gen – nicht von Hand ändern.
package org.example.t.ir;

import java.util.ArrayList;
import java.util.List;
import org.example.t.stub.Instruction;

/** Ein Grundblock der IR. */
public final class BasicBlock {
  private final String name;
  private final List<Instruction> befehle = new ArrayList<>();
  private BasicBlock nachfolger;

  /** Neues Objekt; setzt die festen Felder ohne Startwert. */
  public BasicBlock(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public List<Instruction> getBefehle() {
    return befehle;
  }

  public BasicBlock getNachfolger() {
    return nachfolger;
  }

  public void setNachfolger(BasicBlock nachfolger) {
    this.nachfolger = nachfolger;
  }
}
