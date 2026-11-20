// ERZEUGT aus formen.gen – nicht von Hand ändern.
package org.example.t;

/** Umbruch mit Rumpf. */
public record Zwei(
    int a, String b) {

  /** Der erste Wert. */
  public int summe() {
    return a;
  }
}
