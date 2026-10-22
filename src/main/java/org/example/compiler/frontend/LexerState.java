package org.example.compiler.frontend;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import org.example.compiler.common.SourceFile;
import org.example.compiler.common.SourceSpan;

public class LexerState <T extends Token> {
  private char[] text;
  private final List<T> tokens = new ArrayList<T>();
  private final SourceFile source;
  private int current = 0;
  private int currentStart = 0;
  private int line = 1;
  private int column = 1;
  private int startLine = 0;
  private int startColumn = 0;
  private final TokenFactory<T> tokenFactory;
  public LexerState(SourceFile source, TokenFactory<T> tokenFactory) {
    this.source = source;
    this.text = source.content().toString().toCharArray();
    this.tokenFactory = tokenFactory;
  }
  public void setColumnLineToCurrent(){
    this.startColumn = this.column;
    this.startLine = this.line;
  }
  public char advance(){
    char c = text[current];
    current++;
    if(c=='\n'){
      column=1;
      line++;
    }
    else{
      column++;
    }
    return c;
  }

  public boolean hasNext(){
    return current < text.length;
  }

  public void beginToken(){
    currentStart = current;
    setColumnLineToCurrent();
  }

  public String getLexeme(){
    return new String(text, currentStart, current-currentStart);
  }

  public void addToken(TokenKind tokenKind){
    String lexeme = getLexeme();
    SourceSpan span = new SourceSpan(source, currentStart, current, startLine, startColumn);
    T token = tokenFactory.create(tokenKind,lexeme,span);
    tokens.add(token);
  }

  public SourceSpan getSourceSpan(){
    return new SourceSpan(source, currentStart, current, startLine, startColumn);
  }

  public List<Token> getTokens(){
    return Collections.unmodifiableList(tokens);
  }

  public char peek(){
    return peek(0);
  }

  public char peek(int i){
    if(current+i >= text.length){
      return '\0';
    }
    return text[current+i];
  }

  public boolean match(char c){
    if(peek() != c) return false;
    advance();
    return true;
  }

  public boolean matchAll(char c, int i){
    for(int j = 0; j < i; j++){
      if(peek(j) != c) return false;
    }
    for(int j=0;j<i;j++){
      advance();
    }
    return true;
  }

  private boolean charArrayContains(char[] chars, char c){
    for (char aChar : chars) {
      if (aChar == c) {
        return true;
      }
    }
    return false;
  }

  public boolean matchAll(char[] chars, int i){
    for(int j = 0; j < i; j++){
      if(!charArrayContains(chars, peek(j))) return false;
    }
    for(int j=0;j<i;j++){
      advance();
    }
    return true;
  }

  public boolean matchSequence(final String sequence){
    int length = sequence.length();
    for(int i = 0; i < length; i++){
      if(sequence.charAt(i) != peek(i)) return false;
    }
    for(int i=0;i< length;i++){
      advance();
    }
    return true;
  }

  public int advanceWhile(Predicate<Character> predicate){
    int count = 0;
    while (hasNext() &&predicate.test(peek())){
      advance();
      count++;
    }
    return count;
  }
}