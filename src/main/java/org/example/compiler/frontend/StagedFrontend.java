package org.example.compiler.frontend;

import java.util.Optional;
import org.example.compiler.common.CompilationContext;
import org.example.compiler.common.DiagnosticReporter;
import org.example.compiler.common.SourceFile;
import org.example.compiler.ir.IrModule;

/**
 * Frontend aus den vier klassischen Schritten Lexer → Parser → semantische Analyse → IR-Erzeugung. Die
 * Verkettung ist in {@link #compile} schon fertig; man liefert nur die vier Bausteine.
 *
 * <p>Nach Parser, Analyse und IR-Erzeugung wird jeweils geprüft, ob Fehler gemeldet wurden. Wenn ja, wird abgebrochen: Einen AST mit
 * Syntaxfehlern zu analysieren oder fehlerhaft typisierten Code in IR zu übersetzen erzeugt nur
 * Folgefehler, die den Benutzer verwirren.
 *
 * <h2>Umsetzung</h2>
 *
 * <pre>{@code
 * public final class MiniFrontend implements StagedFrontend<MiniProgram> {
 *   public String languageName() { return "Mini"; }
 *   public Set<String> fileExtensions() { return Set.of("mini"); }
 *   public Lexer lexer() { return new MiniLexer(); }
 *   public Preprocessor preprocessor() { return Preprocessor.none(); }   // Mini hat keinen
 *   public Parser<MiniProgram> parser() { return new MiniParser(); }
 *   public SemanticAnalyzer<MiniProgram> semanticAnalyzer() { return new MiniAnalyzer(); }
 *   public IrGenerator<MiniProgram> irGenerator() { return new MiniIrGenerator(irFactory); }
 * }
 * }</pre>
 *
 * <p>{@code MiniProgram} ist dabei der Wurzelknoten des eigenen AST (siehe {@link AstNode}).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/tutorial/MyFirstLanguageFrontend/index.html">LLVM Kaleidoscope
 *       Tutorial</a> – zeigt genau diese vier Schritte nacheinander
 * </ul>
 *
 * @param <A> Wurzelknoten des sprachspezifischen AST
 */
public interface StagedFrontend<A extends AstNode> extends Frontend {

  Lexer lexer();

  /** Schritt zwischen Lexer und Parser; Sprachen ohne Präprozessor liefern {@link Preprocessor#none()}. */
  Preprocessor preprocessor();

  Parser<A> parser();

  SemanticAnalyzer<A> semanticAnalyzer();

  IrGenerator<A> irGenerator();

  @Override
  default Optional<IrModule> compile(SourceFile source, CompilationContext context) {
    DiagnosticReporter diagnostics = context.diagnostics();
    // Kein Fehler-Check zwischen Lexer und Parser: Ein Lexer auf Abruf meldet seine Fehler erst,
    // während der Parser die Tokens abholt.
    TokenStream tokens = lexer().open(source, diagnostics);
    tokens = preprocessor().process(tokens, context.options().target(), diagnostics);
    A ast = parser().parse(tokens, diagnostics);
    if (diagnostics.hasErrors()) {
      return Optional.empty();
    }
    A checked = semanticAnalyzer().analyze(ast, context);
    if (diagnostics.hasErrors()) {
      return Optional.empty();
    }
    return Optional.of(irGenerator().generate(checked, context));
  }
}
