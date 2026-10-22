package org.example.compiler.frontend;

import java.util.ArrayList;
import java.util.List;
import org.example.compiler.common.DiagnosticReporter;
import org.example.compiler.common.SourceFile;

/**
 * Erster Schritt des Frontends: zerlegt den Quelltext in {@link Token}s. Auch "Scanner" oder "Tokenizer"
 * genannt.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Der Lexer bekommt den <b>ganzen Quelltext auf einmal</b> ({@link SourceFile#content()}) und läuft mit
 * einem Index darüber – wie ein Finger, der Zeichen für Zeichen weiterwandert. Ein Index statt eines {@code
 * Iterator}s, weil man vorausschauen ({@code peek}) und den Text eines Tokens ausschneiden
 * ({@code subSequence(start, current)}) können muss.
 *
 * <p><b>1. Zustand</b> – am Anfang von {@code open} angelegt (z.B. als {@link LexerState}):
 *
 * <pre>{@code
 * text        = source.content();   // der komplette Quelltext
 * tokens      = new ArrayList<>();  // das Ergebnis
 * current     = 0;                  // Index des nächsten ungelesenen Zeichens
 * line        = 1;                  // Zeile/Spalte von current, für Fehlermeldungen
 * column      = 1;
 * start, startLine, startColumn     // wo das Token anfing, das gerade gelesen wird
 * }</pre>
 *
 * <p><b>2. Hilfsmethoden</b> – selbst geschrieben, jeweils nur ein paar Zeilen:
 *
 * <pre>{@code
 * boolean atEnd()            // current >= text.length()
 * char advance()             // text.charAt(current), dann current++; bei '\n' line++ und column = 1,
 *                            // sonst column++
 * char peek()                // text.charAt(current) OHNE weiterzurücken; '\0' wenn atEnd()
 * boolean match(char c)      // wenn peek() == c: advance() und true, sonst false
 * void add(TokenKind kind)   // lexeme = text.subSequence(start, current)
 *                            // span   = new SourceSpan(source, start, current, startLine, startColumn)
 *                            // tokens.add(new MeinToken(kind, lexeme, span))
 * }</pre>
 *
 * <p><b>3. Die Schleife</b> – bei jedem Durchlauf beginnt ein neues Token; am ersten Zeichen wird
 * entschieden, was für eins:
 *
 * <pre>{@code
 * while (!atEnd()) {
 *   start = current;                 // Anfang des Tokens merken
 *   startLine = line;
 *   startColumn = column;
 *   char c = advance();
 *   switch (c) {
 *     case ' ', '\t', '\r', '\n' -> { }                      // Leerraum überspringen
 *     case '+' -> add(PLUS);
 *     case '=' -> add(match('=') ? EQUAL_EQUAL : EQUAL);     // "==" oder "="
 *     case '/' -> { if (match('/')) skipLineComment(); else add(SLASH); }
 *     default -> {
 *       if (isDigit(c)) number();                            // so lange Ziffern lesen wie möglich
 *       else if (isLetter(c)) identifierOrKeyword();         // Buchstaben/Ziffern/_ lesen
 *       else diagnostics.error(span(), "Unerwartetes Zeichen '" + c + "'");
 *     }
 *   }
 * }
 * start = current;                   // EOF-Token mit Länge 0 am Textende
 * startLine = line;
 * startColumn = column;
 * add(EOF);
 * return new ListTokenStream(tokens);
 * }</pre>
 *
 * <p>{@code number()} und {@code identifierOrKeyword()} lesen mit {@code while (isDigit(peek())) advance();}
 * weiter, bis das Wort zu Ende ist, und rufen dann {@code add(...)} auf.
 *
 * <p>Wichtige Regeln:
 *
 * <ul>
 *   <li><b>Längste Übereinstimmung</b> ("maximal munch"): {@code ==} ist ein Token, nicht zwei {@code =};
 *       {@code iffy} ist ein Bezeichner, nicht das Schlüsselwort {@code if} gefolgt von {@code fy}.
 *   <li><b>Schlüsselwörter</b>: erst den ganzen Bezeichner lesen, dann in einer {@code Map<String,
 *       TokenKind>} nachschauen, ob es ein Schlüsselwort ist.
 *   <li><b>Bei Fehlern weitermachen</b>: unbekanntes Zeichen melden, überspringen, weiterlesen.
 *   <li>Am Ende immer ein {@code EOF}-Token anhängen – der Parser muss so nie prüfen, ob die Liste zu Ende
 *       ist.
 * </ul>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://craftinginterpreters.com/scanning.html">Crafting Interpreters – Scanning</a> (ein
 *       kompletter Lexer in Java, Schritt für Schritt)
 *   <li><a href="https://llvm.org/docs/tutorial/MyFirstLanguageFrontend/LangImpl01.html">Kaleidoscope Kapitel
 *       1 – The Lexer</a>
 *   <li><a href="https://en.wikipedia.org/wiki/Lexical_analysis">Wikipedia – Lexical analysis</a>
 *   <li>Suchbegriffe: "maximal munch", "hand-written lexer", "finite automaton lexer"
 * </ul>
 */
public interface Lexer {

  /**
   * Öffnet eine Quelldatei zum Zerlegen. Lexer ohne Kontextabhängigkeit zerlegen hier alles auf einmal und
   * geben einen {@link ListTokenStream} zurück.
   *
   * @return die Tokens der Datei, abgeschlossen mit einem End-of-File-Token
   */
  TokenStream open(SourceFile source, DiagnosticReporter diagnostics);

  /** Bequem für Tests: alle Tokens auf einmal, einschließlich des End-of-File-Tokens. */
  default List<Token> readAllTokens(SourceFile source, DiagnosticReporter diagnostics) {
    TokenStream stream = open(source, diagnostics);
    List<Token> tokens = new ArrayList<>();
    while (!stream.atEnd()) {
      tokens.add(stream.next());
    }
    return tokens;
  }
}
