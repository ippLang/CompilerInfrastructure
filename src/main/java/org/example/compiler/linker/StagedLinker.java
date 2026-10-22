package org.example.compiler.linker;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.example.compiler.common.DiagnosticReporter;
import org.example.compiler.object.ObjectFile;

/**
 * Linker aus den klassischen Phasen. Die Verkettung steht schon in {@link #link}; man liefert nur die
 * Bausteine:
 *
 * <pre>
 * LibraryResolver → SymbolResolver → LayoutEngine → Relocator → ImageWriter
 * (fehlende Teile    (Name → genau    (Adressen       (Lücken     (Datei
 *  aus Bibliotheken)  eine Definition) vergeben)       füllen)     schreiben)
 * </pre>
 *
 * <p>Für den Einstieg ohne Bibliotheken kann der {@link LibraryResolver} einfach eine leere Liste liefern.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://www.airs.com/blog/archives/38">Ian Lance Taylor – Linkers</a>
 * </ul>
 */
public interface StagedLinker extends Linker {

  LibraryResolver libraryResolver();

  SymbolResolver symbolResolver();

  LayoutEngine layoutEngine();

  Relocator relocator();

  ImageWriter imageWriter();

  @Override
  default Optional<LinkedImage> link(
      List<ObjectFile> inputs, LinkerOptions options, DiagnosticReporter diagnostics) {
    List<ObjectFile> objects = new ArrayList<>(inputs);
    objects.addAll(libraryResolver().resolve(inputs, options, diagnostics));
    SymbolTable symbols = symbolResolver().resolve(objects, options, diagnostics);
    if (diagnostics.hasErrors()) {
      return Optional.empty();
    }
    Layout layout = layoutEngine().layout(objects, options);
    LinkedImage image = relocator().relocate(layout, symbols, options, diagnostics);
    return diagnostics.hasErrors() ? Optional.empty() : Optional.of(image);
  }

  @Override
  default void write(LinkedImage image, Path path) throws IOException {
    imageWriter().write(image, path);
  }
}
