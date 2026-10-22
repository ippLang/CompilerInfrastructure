package org.example.compiler.linker;

import java.util.List;
import org.example.compiler.common.DiagnosticReporter;
import org.example.compiler.object.ObjectFile;

/**
 * Sucht die Bibliotheken aus {@link LinkerOptions#libraries()} und nimmt aus ihnen nur die Objektdateien
 * dazu, die tatsächlich gebraucht werden.
 *
 * <h2>Algorithmus</h2>
 *
 * <pre>
 * offen = alle undefinierten Symbole der Eingaben
 * wiederhole, bis sich nichts mehr ändert:
 *   für jede Bibliothek:
 *     für jedes Archiv-Mitglied, das ein Symbol aus "offen" definiert:
 *       Mitglied dazunehmen
 *       seine Definitionen aus "offen" streichen, seine eigenen undefinierten Symbole hinzufügen
 * </pre>
 *
 * <p>Nur gebrauchte Mitglieder zu nehmen ist wichtig: Die C-Bibliothek enthält tausende Funktionen, das
 * Programm braucht vielleicht zehn.
 *
 * <p>Gesucht wird {@code lib<name>.a} (Linux) bzw. {@code <name>.lib} (Windows) in den {@link
 * LinkerOptions#librarySearchPaths()}. Für den Einstieg ohne Bibliotheken: leere Liste zurückgeben.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://www.lurklurk.org/linkers/linkers.html">David Drysdale – Beginner's Guide to
 *       Linkers</a>, Abschnitt über statische Bibliotheken
 *   <li><a href="https://www.airs.com/blog/archives/38">Ian Lance Taylor – Linkers</a> (Teil über Archive)
 *   <li>Suchbegriff: "linker archive member resolution order"
 * </ul>
 */
public interface LibraryResolver {

  /** @return die zusätzlich zu linkenden Objektdateien */
  List<ObjectFile> resolve(List<ObjectFile> inputs, LinkerOptions options, DiagnosticReporter diagnostics);
}
