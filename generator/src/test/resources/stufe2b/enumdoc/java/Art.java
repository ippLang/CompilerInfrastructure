// ERZEUGT aus enumdoc.gen – nicht von Hand ändern.
package org.example.t;

/**
 * Eine Art.
 *
 * <p>Zwei Absätze.
 */
public enum Art {
  EINS("1");

  /** Die Kennung. */
  private final String kennung;

  Art(String kennung) {
    this.kennung = kennung;
  }
}
