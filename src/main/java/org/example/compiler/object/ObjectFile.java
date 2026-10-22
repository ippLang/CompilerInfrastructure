package org.example.compiler.object;

import java.util.List;
import java.util.Optional;
import org.example.compiler.common.TargetTriple;

/**
 * Eine übersetzte, aber noch nicht gelinkte Einheit ({@code .o} / {@code .obj}): Sections, Symbole und
 * Relocations einer Quelldatei. Erzeugt vom {@link org.example.compiler.backend.ObjectWriter} oder von der
 * Platte gelesen vom {@link org.example.compiler.linker.ObjectFileReader}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Object_file">Wikipedia – Object file</a>
 *   <li>Siehe auch die Beschreibung im {@link org.example.compiler.object Paket}
 * </ul>
 */
public interface ObjectFile {

  /** Name für Fehlermeldungen, meist der Dateiname. */
  String name();

  ObjectFormat format();

  TargetTriple target();

  List<Section> sections();

  List<Symbol> symbols();

  default Optional<Symbol> symbol(String name) {
    return symbols().stream().filter(symbol -> symbol.name().equals(name)).findFirst();
  }
}
