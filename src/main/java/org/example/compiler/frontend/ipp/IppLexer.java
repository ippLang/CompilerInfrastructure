package org.example.compiler.frontend.ipp;

import org.example.compiler.common.DiagnosticReporter;
import org.example.compiler.common.SourceFile;
import org.example.compiler.frontend.Lexer;
import org.example.compiler.frontend.LexerState;
import org.example.compiler.frontend.ListTokenStream;
import org.example.compiler.frontend.TokenFactory;
import org.example.compiler.frontend.TokenStream;

import java.util.HexFormat;

/** Zerlegt i++-Quelltext in {@link IppToken}s. Anleitung und Pseudocode: {@link Lexer}. */
public final class IppLexer implements Lexer {

  private enum TextMode {UTF_8, U8}

  private final TokenFactory<IppToken> tokenFactory = IppToken::new;

  private static boolean isDigit(char c) {
    return c >= '0' && c <= '9';
  }

  private static boolean isIdentifierKeywordStarter(char c) {
    return Character.isLetter(c) || c == '_';
  }

  private static boolean isIdentifierKeywordPart(char c) {
    return isIdentifierKeywordStarter(c) || isDigit(c);
  }

  private LexerState<IppToken> lexerState;
  private DiagnosticReporter diagnostics;
  //TODO
  @Override
  public TokenStream open(SourceFile source, DiagnosticReporter diagnostics) {

    lexerState = new LexerState<IppToken>(source, tokenFactory);
    this.diagnostics = diagnostics;
    while(lexerState.hasNext()) {
      lexerState.beginToken();
      char c  = lexerState.advance();
      switch(c) {
        case ' ', '\n', '\t'->{}
        case '+'-> lexerState.addToken(IppTokenKind.PLUS);
        case '-'-> lexerState.addToken(IppTokenKind.MINUS);
        case '*'-> lexerState.addToken(IppTokenKind.STAR);
        case '/'-> lexerState.addToken(IppTokenKind.SLASH);
        case '='-> lexerState.addToken(lexerState.match('=') ? IppTokenKind.EQUAL_EQUAL : IppTokenKind.EQUAL);
        case '!'-> lexerState.addToken(lexerState.match('=') ? IppTokenKind.NOT_EQUAL : IppTokenKind.NOT);
        case ';'-> lexerState.addToken(IppTokenKind.SEMICOLON);
        case '"'-> {
          if(lexerState.matchAll('\"',2)){
            textBlock(TextMode.UTF_8);
          }
          else{
            stringLiteral(TextMode.UTF_8);
          }
        }
        default -> {
          if(c=='u' && lexerState.matchSequence("8\"")){
            u8TextBlockOrStringLiteral();
          }
          else if(isDigit(c)){
            number();
          }
          else if(isIdentifierKeywordStarter(c)){
            identifierKeyword();
          }
          else{
            error("Illegal Character: " + c);
          }
        }
      }
    }
    lexerState.beginToken();
    lexerState.addToken(IppTokenKind.EOF);
    return new ListTokenStream(lexerState.getTokens());
  }
  //TODO
  private void u8TextBlockOrStringLiteral() {
    if(lexerState.matchAll('\"',2)){
      textBlock(TextMode.U8);
    }
    else if(lexerState.match('"')){
      lexerState.addToken(IppTokenKind.STRING_LITERAL);
    }
    else{
      stringLiteral(TextMode.U8);
    }
  }

  private void error(String message) {
    diagnostics.error(lexerState.getSourceSpan(), "[Lexer] : " + message);
  }
  //ToDO Support for hex, binary and octal numbers need to be added
  private void number() {
    lexerState.advanceWhile(IppLexer::isDigit);

    if(lexerState.peek() == '.'){
      lexerState.advance();
      lexerState.advanceWhile(IppLexer::isDigit);
      if(lexerState.peek() == 'f'){
        lexerState.advance();
        lexerState.addToken(IppTokenKind.FLOAT_LITERAL);
      }
      else{
        lexerState.addToken(IppTokenKind.DOUBLE_LITERAL);
      }
    }
    else if(lexerState.peek() == 'f'){
      lexerState.advance();
      lexerState.addToken(IppTokenKind.FLOAT_LITERAL);
    }
    else{
      lexerState.addToken(IppTokenKind.INT_LITERAL);
    }
  }

  private void identifierKeyword() {
    lexerState.advanceWhile(IppLexer::isIdentifierKeywordPart);
    String lexeme = lexerState.getLexeme();
    IppTokenKind kind = IppTokenKind.getMappedType(lexeme);
    lexerState.addToken(kind);
  }
  //TODO
  private void textBlock(TextMode mode) {
    lexerState.advanceWhile(c->c==' ' || c=='\t' ||c=='\f');
    if(!lexerState.match('\n')){
      error("expected \" closing String got EOF");
      return;
    }
    while(lexerState.hasNext()){
      char c = lexerState.advance();
      switch(c) {
        case '"'->{
          if(lexerState.matchAll('"',2)){

          }
          else{
            lexerState.advance();
          }
        }
      }
    }
  }
  //TODO
  private void stringLiteral(TextMode mode) {

  }

  private void hexDigits(int count){
    for (int i = 0; i < count; i++){
      if(!HexFormat.isHexDigit(lexerState.peek())){
        error("Expected " + count + " hex digits");
        return;
      }
      lexerState.advance();
    }
  }
}
