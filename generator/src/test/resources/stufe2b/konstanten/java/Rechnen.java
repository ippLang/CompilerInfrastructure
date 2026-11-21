// ERZEUGT aus konstanten.gen – nicht von Hand ändern.
package org.example.t;

/** Mit zwei Argumenten. */
public enum Rechnen {
  /** Addition */
  ADD("+", 2);

  private final String zeichen;
  private final int stellen;

  Rechnen(String zeichen, int stellen) {
    this.zeichen = zeichen;
    this.stellen = stellen;
  }

  public String getZeichen() {
    return zeichen;
  }

  public int getStellen() {
    return stellen;
  }
}
