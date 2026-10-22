package org.example.compiler.common;

import java.util.List;
import org.example.compiler.common.Diagnostic.Severity;

/**
 * Sammelt die {@link Diagnostic}s aller Phasen.
 *
 * <p><b>Warum sammeln statt sofort abbrechen?</b> Ein Compiler, der nach dem ersten Fehler aufhört, ist
 * mühsam: man korrigiert einen Fehler, startet neu, findet den nächsten. Darum melden alle Phasen ihre
 * Probleme hier und arbeiten weiter, solange es sinnvoll ist. Zwischen den Phasen prüft man mit {@link
 * #hasErrors()}, ob es weitergehen darf (siehe {@link org.example.compiler.frontend.StagedFrontend}).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Eine Klasse mit einer {@code ArrayList<Diagnostic>} und einem Fehlerzähler. Für die Ausgabe auf der
 * Konsole hat sich das Format {@code datei:zeile:spalte: error: text} eingebürgert – IDEs und Editoren
 * erkennen es und machen die Stelle anklickbar. Schön ist zusätzlich die betroffene Quelltextzeile mit einem
 * {@code ^} darunter (Zeile über {@link SourceSpan#start()} aus dem Text schneiden).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://craftinginterpreters.com/scanning.html">Crafting Interpreters – Scanning</a>,
 *       Abschnitt "Error Handling"
 *   <li><a href="https://clang.llvm.org/diagnostics.html">Clang – Expressive Diagnostics</a>
 * </ul>
 */
public interface DiagnosticReporter {

  void report(Diagnostic diagnostic);

  /** {@code true}, sobald mindestens eine Diagnose mit {@link Severity#ERROR} gemeldet wurde. */
  boolean hasErrors();

  boolean hasWarnings();

  boolean hasInfos();

  /** Alle bisher gemeldeten Diagnosen in Meldereihenfolge. */
  List<Diagnostic> diagnostics();

  default void error(SourceSpan span, String message) {
    report(new Diagnostic(Severity.ERROR, message, span));
  }

  default void warning(SourceSpan span, String message) {
    report(new Diagnostic(Severity.WARNING, message, span));
  }

  default void info(SourceSpan span, String message) {
    report(new Diagnostic(Severity.INFO, message, span));
  }

  /** Nur die Diagnosen einer Art, z.B. alle Warnungen – in Melde-Reihenfolge. */
  default List<Diagnostic> diagnostics(Severity severity) {
    return diagnostics().stream()
        .filter(d -> d.severity() == severity)
        .toList();
  }

  default long count(Severity severity) {
    return diagnostics().stream()
        .filter(d -> d.severity() == severity)
        .count();
  }
}
