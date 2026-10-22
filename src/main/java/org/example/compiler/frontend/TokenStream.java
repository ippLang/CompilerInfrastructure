package org.example.compiler.frontend;

/**
 * Die Tokens einer Quelldatei, die der Parser eins nach dem anderen abholt. Entsteht durch {@link
 * Lexer#open}.
 *
 * <p>Ob der Lexer vorher alles zerlegt hat ({@link ListTokenStream}) oder erst bei jedem {@link #next()}
 * weiterliest, sieht der Parser nicht – er spricht nur mit diesem Interface.
 *
 * <p>Das letzte Token ist immer das End-of-File-Token der Sprache. Danach ist {@link #atEnd()} {@code true};
 * weitere Aufrufe von {@link #next()} liefern wieder das End-of-File-Token.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Suchbegriffe: "pull lexer", "on-demand tokenization", "lexer modes"
 * </ul>
 */
public interface TokenStream {

  /** Liefert das nächste Token und rückt weiter. */
  Token next();

  /** Schaut voraus, ohne weiterzurücken: {@code peek(0)} ist das Token, das {@code next()} liefern würde. */
  Token peek(int offset);

  /** {@code true}, sobald das End-of-File-Token mit {@link #next()} abgeholt wurde. */
  boolean atEnd();
}
