package org.example.compiler.frontend.ipp;

import java.util.Set;
import org.example.compiler.frontend.IrGenerator;
import org.example.compiler.frontend.Lexer;
import org.example.compiler.frontend.Parser;
import org.example.compiler.frontend.Preprocessor;
import org.example.compiler.frontend.SemanticAnalyzer;
import org.example.compiler.frontend.StagedFrontend;
import org.example.compiler.frontend.ipp.ast.Program;
import org.example.compiler.ir.IrFactory;

/**
 * Einstiegspunkt des i++-Frontends: verbindet Lexer, Parser, Analyse und IR-Erzeugung. Der Driver kennt nur
 * diese Klasse; sie wird einmal in der {@link org.example.compiler.driver.FrontendRegistry} registriert.
 */
public final class IppFrontend implements StagedFrontend<Program> {

  private final IrFactory irFactory;

  public IppFrontend(IrFactory irFactory) {
    this.irFactory = irFactory;
  }

  @Override
  public String languageName() {
    return "i++";
  }

  @Override
  public Set<String> fileExtensions() {
    return Set.of("ipp");
  }

  @Override
  public Lexer lexer() {
    return new IppLexer();
  }

  @Override
  public Preprocessor preprocessor() {
    return new IppPreprocessor();
  }

  @Override
  public Parser<Program> parser() {
    return new IppParser();
  }

  @Override
  public SemanticAnalyzer<Program> semanticAnalyzer() {
    return new IppAnalyzer();
  }

  @Override
  public IrGenerator<Program> irGenerator() {
    return new IppIrGenerator(irFactory);
  }
}
