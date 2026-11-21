// ERZEUGT aus generisch.gen – nicht von Hand ändern.
package org.example.t;

import java.util.ArrayList;
import java.util.List;
import org.example.t.stub.Basis;

/** Eine Tabelle. */
public abstract class Tabelle<K extends Comparable<K>, V> extends Basis<K> {
  private K schluessel;
  private final List<V> werte = new ArrayList<>();

  public K getSchluessel() {
    return schluessel;
  }

  public void setSchluessel(K schluessel) {
    this.schluessel = schluessel;
  }

  public List<V> getWerte() {
    return werte;
  }
}
