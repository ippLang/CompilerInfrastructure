package org.example.compiler.driver;

import java.util.List;
import java.util.Optional;
import org.example.compiler.common.SourceFile;
import org.example.compiler.frontend.Frontend;

/**
 * Verzeichnis aller verfügbaren {@link Frontend}s. Der Driver fragt hier für jede Quelldatei, wer sie
 * übersetzen kann – entschieden wird anhand der Dateiendung.
 *
 * <p>So kann ein Compiler mehrere Sprachen gleichzeitig unterstützen: {@code mycc main.mini helper.c} würde
 * die erste Datei mit dem Mini-Frontend und die zweite mit einem C-Frontend übersetzen, und beide Ergebnisse
 * werden zusammen gelinkt.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Eine Klasse mit einer {@code ArrayList<Frontend>}; beim Start des Programms alle Frontends mit {@link
 * #register} eintragen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Suchbegriffe: "registry pattern", "java ServiceLoader" (Frontends automatisch als Plugins finden)
 * </ul>
 */
public interface FrontendRegistry {

  void register(Frontend frontend);

  List<Frontend> frontends();

  /** Das erste Frontend, das die Dateiendung der Quelle akzeptiert. */
  default Optional<Frontend> forSource(SourceFile source) {
    return frontends().stream().filter(frontend -> frontend.accepts(source)).findFirst();
  }
}
