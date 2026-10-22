package org.example.compiler.linker;

import java.util.List;
import org.example.compiler.object.Section;
import org.example.compiler.object.Symbol;

/**
 * Ergebnis der {@link LayoutEngine}: welche Section an welcher Adresse im fertigen Programm liegt.
 *
 * <p>Daraus folgt die Adresse jedes Symbols: Adresse seiner Section + sein Offset darin (siehe {@link
 * #addressOf(Symbol)}). Genau diese Adressen trägt der {@link Relocator} danach in die Lücken ein.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://www.airs.com/blog/archives/38">Ian Lance Taylor – Linkers</a>
 * </ul>
 */
public interface Layout {

  List<Segment> segments();

  /** Endgültige Adresse, an der die Section im Speicher beginnt. */
  long addressOf(Section section);

  /** Endgültige Adresse eines definierten Symbols. */
  default long addressOf(Symbol symbol) {
    Section section =
        symbol.section().orElseThrow(() -> new IllegalArgumentException("Undefined symbol: " + symbol.name()));
    return addressOf(section) + symbol.offset();
  }
}
