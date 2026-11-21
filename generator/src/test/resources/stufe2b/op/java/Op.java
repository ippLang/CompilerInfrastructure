// ERZEUGT aus op.gen – nicht von Hand ändern.
package org.example.t;

/** Rechenzeichen. */
public enum Op {
  /** Addition. */
  ADD("+"),
  NEG("-");

  /** Zeichen im Quelltext. */
  private final String zeichen;

  Op(String zeichen) {
    this.zeichen = zeichen;
  }

  public String getZeichen() {
    return zeichen;
  }
}
