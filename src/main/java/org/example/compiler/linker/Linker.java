package org.example.compiler.linker;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.example.compiler.common.DiagnosticReporter;
import org.example.compiler.object.ObjectFile;

/**
 * Verbindet Objektdateien zu einem lauffähigen {@link LinkedImage} und schreibt es auf die Platte. Das ist
 * alles, was der Driver vom Linker kennen muss.
 *
 * <p>Der übliche innere Ablauf ist in {@link StagedLinker} vorbereitet.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Siehe {@link org.example.compiler.linker Paketbeschreibung}
 * </ul>
 */
public interface Linker {

  /**
   * Linkt die Eingaben.
   *
   * @return das Image, oder leer, wenn Fehler gemeldet wurden (z.B. undefinierte oder doppelte Symbole)
   */
  Optional<LinkedImage> link(List<ObjectFile> inputs, LinkerOptions options, DiagnosticReporter diagnostics);

  /** Schreibt das Image als ausführbare Datei bzw. Bibliothek. */
  void write(LinkedImage image, Path path) throws IOException;
}
