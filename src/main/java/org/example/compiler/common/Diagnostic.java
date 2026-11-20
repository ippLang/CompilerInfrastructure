// ERZEUGT aus common/common.gen – nicht von Hand ändern.
package org.example.compiler.common;

/**
 * Eine Meldung des Compilers an den Benutzer: Fehler, Warnung oder Hinweis.
 *
 * <p>Jede Phase kann Diagnosen erzeugen: der Lexer ("unbekanntes Zeichen '$'"), der Parser ("';' erwartet"),
 * die semantische Analyse ("Typ int erwartet, aber bool gefunden"), der Linker ("undefiniertes Symbol
 * printf"). Statt eine Exception zu werfen, wird die Diagnose an den {@link DiagnosticReporter} gemeldet und
 * die Arbeit fortgesetzt – so sieht der Benutzer möglichst alle Fehler auf einmal.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://clang.llvm.org/diagnostics.html">Clang – Expressive Diagnostics</a> (Beispiele für
 *       verständliche Fehlermeldungen)
 * </ul>
 *
 * @param span Position im Quelltext; {@code null}, wenn es keine gibt (z.B. bei Linker-Fehlern)
 */
public record Diagnostic(Severity severity, String message, SourceSpan span) {

  public enum Severity {
    /** Das Programm ist ungültig; es wird keine Ausgabedatei erzeugt. */
    ERROR,
    /** Das Programm ist gültig, aber vermutlich nicht so gemeint (z.B. unbenutzte Variable). */
    WARNING,
    /** Zusatzinformation zu einer vorherigen Meldung, z.B. "erste Deklaration war hier". */
    INFO
  }
}
