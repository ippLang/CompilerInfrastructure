// ERZEUGT aus rumpf.gen – nicht von Hand ändern.
package org.example.t;

public enum Gewicht {
  LEICHT(1),
  SCHWER(2);

  private final int wert;

  Gewicht(int wert) {
    this.wert = wert;
  }

  public int getWert() {
    return wert;
  }

  /** Doppelt so schwer. */
  public int doppelt() {
    return 2 * wert;
  }
}
