// ERZEUGT aus verschachtelt.gen – nicht von Hand ändern.
package org.example.t;

/** Eine Hülle. */
public record Huelle(Zelle inhalt) {

  /** Eine Zelle. */
  public static class Zelle {
    private int wert;

    public int getWert() {
      return wert;
    }

    public void setWert(int wert) {
      this.wert = wert;
    }
  }
}
