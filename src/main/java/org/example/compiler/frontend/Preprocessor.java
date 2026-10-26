package org.example.compiler.frontend;

import org.example.compiler.common.DiagnosticReporter;
import org.example.compiler.common.TargetTriple;

/**
 * Optionaler Schritt zwischen {@link Lexer} und {@link Parser}: verarbeitet Befehle wie {@code #define} oder
 * {@code #ifdef}, bevor der Parser die Tokens sieht.
 *
 * <h2>Was ein Präprozessor tut</h2>
 *
 * <ul>
 *   <li><b>Bedingtes Kompilieren:</b> Code zwischen {@code #ifdef X} und {@code #endif} gehört nur zum Programm,
 *       wenn {@code X} definiert ist. Die übrigen Tokens werden verworfen – der Parser sieht sie nie.
 *   <li><b>Makros ersetzen:</b> Nach {@code #define MAX 100} wird jedes Token {@code MAX} durch {@code 100}
 *       ersetzt; bei {@code #define SQUARE(x) ((x) * (x))} werden zusätzlich die Argumente eingesetzt.
 *   <li><b>Zielsystem abfragen:</b> Der Compiler kennt das {@link TargetTriple}, für das er übersetzt. Damit
 *       wählt der Präprozessor z.B. zwischen Windows- und Linux-Code.
 * </ul>
 *
 * <h2>Einbau: ein TokenStream, der einen TokenStream umhüllt</h2>
 *
 * <p>Der Präprozessor bekommt den Stream des Lexers und gibt selbst einen {@link TokenStream} zurück. Der
 * Parser merkt davon nichts – er holt seine Tokens wie immer mit {@code next()} und {@code peek()}:
 *
 * <pre>
 * Lexer ──TokenStream──&gt; Preprocessor ──TokenStream──&gt; Parser
 * </pre>
 *
 * <p>Anders als der C-Präprozessor arbeitet er auf <b>Tokens</b>, nicht auf Text. Dadurch wird in Strings nie
 * etwas ersetzt, aus {@code MAXX} wird nie {@code 100X}, und jedes Token behält seine {@code SourceSpan} – die
 * Fehlermeldungen des Parsers zeigen weiter auf die richtige Zeile.
 *
 * <p>Ein Befehl gilt bis zum Ende seiner Zeile. Die Zeile steht in {@code token.span().line()}; so erkennt
 * der Präprozessor, wo z.B. der Ersatztext eines {@code #define} aufhört.
 *
 * <p>Sprachen ohne Präprozessor geben {@link #none()} zurück.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://gcc.gnu.org/onlinedocs/cpp/">The C Preprocessor (GCC-Handbuch)</a> – Makros, bedingtes
 *       Kompilieren, Fallstricke
 *   <li><a href="https://gcc.gnu.org/onlinedocs/cpp/Macro-Pitfalls.html">Macro Pitfalls</a> – warum Makros
 *       gefährlich sind (doppelte Auswertung, fehlende Klammern)
 *   <li><a href="https://en.cppreference.com/w/c/preprocessor">cppreference – C preprocessor</a>
 *   <li><a href="https://doc.rust-lang.org/reference/conditional-compilation.html">Rust – Conditional
 *       compilation</a> (Zielsystem-Abfragen ohne Textersetzung)
 *   <li>Suchbegriffe: "token-based macro expansion", "macro hygiene", "conditional compilation"
 * </ul>
 */
public interface Preprocessor {

  /**
   * Umhüllt den Token-Stream des Lexers.
   *
   * @param tokens      Tokens des Lexers, inklusive der Präprozessor-Befehle
   * @param target      Zielsystem, für das kompiliert wird (für {@code #switch-start Target} o.ä.)
   * @param diagnostics hier landen Fehler wie ein {@code #endif} ohne {@code #ifdef}
   * @return die Tokens, die der Parser sehen soll – ohne Befehle, mit ersetzten Makros
   */
  TokenStream process(TokenStream tokens, TargetTriple target, DiagnosticReporter diagnostics);

  /** Für Sprachen ohne Präprozessor: gibt die Tokens unverändert weiter. */
  static Preprocessor none() {
    return (tokens, target, diagnostics) -> tokens;
  }
}
