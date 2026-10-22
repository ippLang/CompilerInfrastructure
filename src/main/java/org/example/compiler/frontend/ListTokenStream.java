package org.example.compiler.frontend;

import java.util.List;

/**
 * {@link TokenStream} über eine fertig zerlegte Token-Liste. Für alle Sprachen, deren Lexer keine Hinweise
 * vom Parser braucht – der Lexer zerlegt in {@link Lexer#open} alles auf einmal und gibt die Liste hier
 * hinein.
 */
public final class ListTokenStream implements TokenStream {

  private final List<Token> tokens;
  private int position = 0;

  /** @param tokens alle Tokens, das letzte muss das End-of-File-Token sein */
  public ListTokenStream(List<Token> tokens) {
    if (tokens.isEmpty()) {
      throw new IllegalArgumentException("Token-Liste muss mindestens das End-of-File-Token enthalten");
    }
    this.tokens = List.copyOf(tokens);
  }

  @Override
  public Token next() {
    Token token = tokens.get(Math.min(position, tokens.size() - 1));
    position++;
    return token;
  }

  @Override
  public Token peek(int offset) {
    return tokens.get(Math.min(position + offset, tokens.size() - 1));
  }

  @Override
  public boolean atEnd() {
    return position >= tokens.size();
  }
}
