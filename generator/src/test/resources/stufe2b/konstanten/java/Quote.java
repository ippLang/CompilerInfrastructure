// ERZEUGT aus konstanten.gen – nicht von Hand ändern.
package org.example.t;

public enum Quote {
  QUOTE('\'');

  private final char c;

  Quote(char c) {
    this.c = c;
  }

  public char getC() {
    return c;
  }
}
