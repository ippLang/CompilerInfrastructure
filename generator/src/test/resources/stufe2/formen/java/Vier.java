// ERZEUGT aus formen.gen – nicht von Hand ändern.
package org.example.t;

/** Untereinander mit Rumpf. */
public record Vier(
    int a,
    String b) implements Runnable {

  @Override
  public void run() {}
}
