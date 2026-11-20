// ERZEUGT aus object/object.gen – nicht von Hand ändern.
package org.example.compiler.object;

/**
 * Welche Art Inhalt eine {@link Section} hat. Davon hängt ab, welche Zugriffsrechte das Betriebssystem
 * später vergibt (Code ausführbar, aber nicht beschreibbar; Daten beschreibbar, aber nicht ausführbar) und
 * wo der Linker die Section platziert.
 *
 * <p>Beispiel, wohin Teile eines C-Programms kommen:
 *
 * <pre>
 * int add(int a, int b) { ... }   → TEXT            (.text)
 * int counter = 5;                → DATA            (.data)
 * const int limit = 10;           → READ_ONLY_DATA  (.rodata, unter Windows .rdata)
 * printf("Hallo");  // der Text   → READ_ONLY_DATA
 * int buffer[1000];               → ZERO_FILL       (.bss)
 * </pre>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Code_segment">Wikipedia – Code segment</a>, <a
 *       href="https://en.wikipedia.org/wiki/Data_segment">Data segment</a>, <a
 *       href="https://en.wikipedia.org/wiki/.bss">.bss</a>
 * </ul>
 */
public enum SectionKind {
  /** Ausführbarer Maschinencode ({@code .text}). Lesbar und ausführbar, nicht beschreibbar. */
  TEXT,
  /** Globale Variablen mit Startwert ({@code .data}). Lesbar und beschreibbar. */
  DATA,
  /** Konstanten und String-Literale ({@code .rodata}). Nur lesbar – Schreibversuche lassen das Programm abstürzen. */
  READ_ONLY_DATA,
  /**
   * Globale Variablen, die mit 0 beginnen ({@code .bss}). Belegen in der Datei keinen Platz – es wird nur
   * die Größe gespeichert; das Betriebssystem stellt beim Start genullten Speicher bereit.
   */
  ZERO_FILL,
  /** Zusatzinformationen wie Debug-Infos. Werden beim Programmstart nicht in den Speicher geladen. */
  METADATA
}
