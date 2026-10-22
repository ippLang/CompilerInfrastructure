package org.example.compiler.frontend.ipp;

import org.example.compiler.common.DiagnosticReporter;
import org.example.compiler.frontend.LexerState;
import org.example.compiler.frontend.Parser;
import org.example.compiler.frontend.Token;
import org.example.compiler.frontend.TokenStream;
import org.example.compiler.frontend.ipp.ast.Program;

/**
 * Baut aus den Tokens den AST gemäß der i++-Grammatik (siehe {@link org.example.compiler.frontend.ipp
 * Paketbeschreibung}). Anleitung zum rekursiven Abstieg: {@link Parser}.
 */
public final class IppParser implements Parser<Program> {


  private DiagnosticReporter diagnostics;

  @Override
  public Program parse(TokenStream tokens, DiagnosticReporter diagnostics) {
    this.diagnostics = diagnostics;
    throw new UnsupportedOperationException("TODO: IppParser.parse");
  }

  private void error(Token token, String message) {
    diagnostics.error(token.span(), "[Lexer] : " + message);
  }

}
