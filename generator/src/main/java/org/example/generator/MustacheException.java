package org.example.generator;

/**
 * Fehler beim Auswerten eines Musters (Entwurf Stufe 2, 6.1): unbekannte Schreibweise, fehlender Name, fehlendes
 * Teilmuster oder falsch geschachtelte Abschnitte. Die Meldung ist deutsch und beginnt mit der Zeile.
 */
final class MustacheException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  private final int line;

  /**
   * Legt den Fehler an.
   *
   * @param message Beschreibung des Fehlers ohne Zeilenangabe
   * @param line Zeile im Muster, ab 1
   */
  MustacheException(String message, int line) {
    super("Muster, Zeile " + line + ": " + message);
    this.line = line;
  }

  /** Zeile im Muster, ab 1, in der der Fehler liegt. */
  int line() {
    return line;
  }
}
