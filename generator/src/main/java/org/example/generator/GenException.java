package org.example.generator;

import java.util.List;

/**
 * Fehler beim Lesen der Beschreibungen (Entwurf Stufe 2, Abschnitt 5). Trägt alle gefundenen Fehler eines Laufs,
 * je Fehler eine Zeile im Format {@code FEHL  <datei>:<zeile>  <Grund>} (zwei Leerzeichen als Trenner).
 */
public final class GenException extends Exception {
  private static final long serialVersionUID = 1L;

  private final List<String> fehler;

  /**
   * Legt die Ausnahme an.
   *
   * @param fehler die Fehlerzeilen, nach Beschreibung und Zeile sortiert
   */
  public GenException(List<String> fehler) {
    super(String.join("\n", fehler));
    this.fehler = List.copyOf(fehler);
  }

  /** Die Fehlerzeilen im Format {@code FEHL  <datei>:<zeile>  <Grund>}. */
  public List<String> fehler() {
    return fehler;
  }
}
