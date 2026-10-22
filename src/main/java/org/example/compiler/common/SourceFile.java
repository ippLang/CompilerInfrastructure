package org.example.compiler.common;

import java.nio.file.Path;

/**
 * Eine Quelldatei, die übersetzt werden soll – also der Programmtext, den ein Mensch geschrieben hat.
 *
 * <p>Der Compiler liest die Datei einmal komplett ein; alle Phasen danach arbeiten nur noch mit dem Inhalt
 * im Speicher. Über {@link #extension()} wählt der Driver das passende {@link
 * org.example.compiler.frontend.Frontend} aus ({@code .c} → C-Frontend, {@code .mini} → eigene Sprache).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Ein Record genügt:
 *
 * <pre>{@code
 * record FileSource(Path path, String content) implements SourceFile {
 *   static FileSource read(Path path) throws IOException {
 *     return new FileSource(path, Files.readString(path));
 *   }
 * }
 * }</pre>
 *
 * <p>Für Unit-Tests lohnt sich eine In-Memory-Variante, z.B. {@code new FileSource(Path.of("test.mini"),
 * "return 1 + 2;")}, damit Tests keine echten Dateien brauchen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Java-API: {@code java.nio.file.Files#readString(Path)}
 * </ul>
 */
public interface SourceFile {

  /** Pfad der Datei; bei In-Memory-Quellen (z.B. in Tests) ein ausgedachter Name. */
  Path path();

  /** Vollständiger Inhalt der Datei als Text. */
  CharSequence content();

  /** Dateiendung ohne Punkt, z.B. {@code "c"}; leer, wenn keine vorhanden ist. */
  default String extension() {
    String name = path().getFileName().toString();
    int dot = name.lastIndexOf('.');
    return dot < 0 ? "" : name.substring(dot + 1);
  }
}
