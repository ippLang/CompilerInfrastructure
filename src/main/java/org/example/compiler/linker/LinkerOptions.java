package org.example.compiler.linker;

import java.nio.file.Path;
import java.util.List;

/**
 * Einstellungen für einen Linker-Lauf – angelehnt an die Optionen von {@code ld}/{@code lld}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://sourceware.org/binutils/docs/ld/Options.html">GNU ld – Command-line Options</a>
 *       ({@code -e}, {@code -L}, {@code -l}, {@code -shared}, {@code -r})
 *   <li><a href="https://en.wikipedia.org/wiki/Entry_point">Wikipedia – Entry point</a>
 * </ul>
 */
public interface LinkerOptions {

  OutputKind outputKind();

  /**
   * Das Symbol, bei dem das Betriebssystem die Ausführung beginnt. Achtung: das ist meist <i>nicht</i>
   * {@code main}! Unter Linux heißt es {@code _start}, unter Windows (MSVC) {@code mainCRTStartup}. Diese
   * Startfunktionen kommen normalerweise aus der C-Laufzeitbibliothek, bereiten alles vor und rufen dann
   * {@code main} auf. Ohne C-Bibliothek muss das eigene Programm {@code _start} selbst definieren.
   */
  String entrySymbol();

  /** Verzeichnisse, in denen nach Bibliotheken gesucht wird (Option {@code -L}). */
  List<Path> librarySearchPaths();

  /**
   * Namen der zu linkenden Bibliotheken ohne Präfix und Endung (Option {@code -l}): {@code "m"} findet unter
   * Linux {@code libm.a}, unter Windows {@code m.lib}.
   */
  List<String> libraries();

  /**
   * Adresse, ab der das Programm in den Speicher geladen wird. Übliche Werte: {@code 0x400000} für
   * Linux-x86-64-Programme ohne PIE, {@code 0x140000000} für Windows-x64-Programme.
   */
  long baseAddress();

  enum OutputKind {
    /** Startbares Programm. */
    EXECUTABLE,
    /** Dynamische Bibliothek ({@code .so} / {@code .dll}) – fortgeschritten, braucht positionsunabhängigen Code. */
    SHARED_LIBRARY,
    /** Mehrere Objektdateien zu einer neuen Objektdatei zusammenfassen, ohne Adressen festzulegen ({@code ld -r}). */
    RELOCATABLE
  }
}
