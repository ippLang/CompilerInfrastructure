package org.example.t;

import java.util.List;

/** Zählt Aufrufe. */
public final class Zaehler {
  private int n;
  private final List<String> namen = List.of();

  public void erhoehe() {
    n++;
  }
}
