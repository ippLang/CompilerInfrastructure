package org.example.compiler.frontend;

import java.util.Optional;
import java.util.Set;
import org.example.compiler.common.CompilationContext;
import org.example.compiler.common.SourceFile;
import org.example.compiler.ir.IrModule;

/**
 * Übersetzt Quelltext einer bestimmten Sprache in ein {@link IrModule}. Das ist die einzige Stelle, die der
 * Driver vom Frontend kennen muss.
 *
 * <p>Wie das Frontend intern arbeitet, ist ihm selbst überlassen. Der übliche Aufbau aus Lexer, Parser,
 * semantischer Analyse und IR-Erzeugung ist in {@link StagedFrontend} schon vorbereitet – für eine neue
 * Sprache implementiert man normalerweise {@code StagedFrontend} statt dieses Interface direkt.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://craftinginterpreters.com/a-map-of-the-territory.html">Crafting Interpreters – A Map
 *       of the Territory</a> (wo das Frontend im Gesamtbild steht)
 * </ul>
 */
public interface Frontend {

  /** Name der Sprache für Meldungen, z.B. {@code "Mini"}. */
  String languageName();

  /** Dateiendungen ohne Punkt, die dieses Frontend übersetzt, z.B. {@code "c"} und {@code "h"}. */
  Set<String> fileExtensions();

  default boolean accepts(SourceFile source) {
    return fileExtensions().contains(source.extension());
  }

  /**
   * Übersetzt eine Quelldatei.
   *
   * @return das IR-Modul, oder leer, wenn Fehler an den {@link CompilationContext} gemeldet wurden
   */
  Optional<IrModule> compile(SourceFile source, CompilationContext context);
}
