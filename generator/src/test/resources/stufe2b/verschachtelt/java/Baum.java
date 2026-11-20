// ERZEUGT aus verschachtelt.gen – nicht von Hand ändern.
package org.example.t;

/** Ein Baum. */
public class Baum {
  private Knoten oben;

  public Knoten getOben() {
    return oben;
  }

  public static final class Knoten {
    private final int wert;

    /** Neues Objekt; setzt die festen Felder ohne Startwert. */
    public Knoten(int wert) {
      this.wert = wert;
    }

    public int getWert() {
      return wert;
    }
  }

  public interface Besucher {
    void besuche(Knoten k);
  }
}
