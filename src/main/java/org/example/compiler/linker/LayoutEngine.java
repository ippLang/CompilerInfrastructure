package org.example.compiler.linker;

import java.util.List;
import org.example.compiler.object.ObjectFile;

/**
 * Legt fest, wo im Speicher alles liegt: fasst gleichartige Sections aller Objektdateien zu {@link
 * Segment}en zusammen und vergibt Adressen.
 *
 * <h2>Algorithmus</h2>
 *
 * <pre>
 * adresse = baseAddress + Platz für die Dateiköpfe
 * für jede Section-Art in der Reihenfolge TEXT, READ_ONLY_DATA, DATA, ZERO_FILL:
 *   adresse auf die nächste Seitengrenze (4096) aufrunden, wenn sich die Rechte ändern → neues Segment
 *   für jede Objektdatei, für jede Section dieser Art:
 *     adresse auf section.alignment() aufrunden
 *     section liegt bei adresse
 *     adresse += section.size()
 * </pre>
 *
 * <p>Beispiel mit {@code baseAddress = 0x400000}: {@code main.o:.text} (0x20 Byte) bei {@code 0x401000},
 * {@code math.o:.text} (0x10 Byte, Ausrichtung 16) bei {@code 0x401020}, {@code .data} ab {@code 0x402000}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://www.airs.com/blog/archives/38">Ian Lance Taylor – Linkers</a>
 *   <li>Wie ein echter Linker es macht: {@code ld --verbose} zeigt das Standard-Linker-Script mit der
 *       Reihenfolge der Sections
 * </ul>
 */
public interface LayoutEngine {

  Layout layout(List<ObjectFile> objects, LinkerOptions options);
}
