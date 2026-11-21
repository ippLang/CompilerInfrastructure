package org.example.t;

/** Eine Meldung. */
public record Meldung(Art art, String text) {

  /** Art der Meldung. */
  public enum Art {
    FEHLER,
    WARNUNG
  }
}
