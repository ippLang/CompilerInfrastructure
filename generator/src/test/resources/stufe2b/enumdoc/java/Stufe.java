// ERZEUGT aus enumdoc.gen – nicht von Hand ändern.
package org.example.t;

/**
 * Eine Stufe.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://example.org/a">Quelle A</a>
 * </ul>
 */
public enum Stufe {
  NIEDRIG(1),
  HOCH(2);

  /** Der Wert. */
  private final int wert;

  Stufe(int wert) {
    this.wert = wert;
  }

  public int getWert() {
    return wert;
  }
}
