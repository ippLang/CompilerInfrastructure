// ERZEUGT aus meldung.gen – nicht von Hand ändern.
package org.example.t;

/** Eine Meldung. */
public record Meldung(Art art, Ort ort, String text) {

  public enum Art {
    /** Ein &lt;Fehler&gt; &amp; mehr. */
    FEHLER,
    HINWEIS,
    /**
     * Eine <b>Warnung</b>
     * mit zwei Zeilen.
     */
    WARNUNG
  }

  /** Ein Ort. */
  public record Ort(int zeile, int spalte) {}

  /** Mit Methode. */
  public enum Stufe implements Runnable {
    EINS,
    ZWEI;

    @Override
    public void run() {}
  }
}
