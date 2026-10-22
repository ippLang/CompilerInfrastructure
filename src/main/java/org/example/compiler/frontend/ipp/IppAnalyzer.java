package org.example.compiler.frontend.ipp;

import org.example.compiler.common.CompilationContext;
import org.example.compiler.frontend.SemanticAnalyzer;
import org.example.compiler.frontend.ipp.ast.Program;

/**
 * Prüft die Regeln von i++, die die Grammatik nicht ausdrückt (Namensauflösung, Typen, ...). Anleitung:
 * {@link SemanticAnalyzer}.
 */
public final class IppAnalyzer implements SemanticAnalyzer<Program> {

  @Override
  public Program analyze(Program ast, CompilationContext context) {
    throw new UnsupportedOperationException("TODO: IppAnalyzer.analyze");
  }
}
