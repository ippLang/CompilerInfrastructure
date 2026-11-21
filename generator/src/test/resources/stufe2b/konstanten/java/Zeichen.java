// ERZEUGT aus konstanten.gen – nicht von Hand ändern.
package org.example.t;

public enum Zeichen {
  RPAREN(")"),
  BACKSLASH("\\"),
  SPACE(" "),
  /** Kleiner. */
  LT("<");

  private final String text;

  Zeichen(String text) {
    this.text = text;
  }

  public String getText() {
    return text;
  }
}
