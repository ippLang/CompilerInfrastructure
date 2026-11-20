// ERZEUGT aus frontend/ipp/ast/program.gen – nicht von Hand ändern.
package org.example.compiler.frontend.ipp.ast;

import java.util.List;
import org.example.compiler.common.SourceSpan;
import org.example.compiler.frontend.AstNode;

/**
 * Wurzelknoten des AST: ein komplettes i++-Programm (eine Quelldatei).
 *
 * <p>TODO: Felder für die globalen Konstanten und die Funktionen ergänzen, z.B. {@code List<VarDecl>
 * constants} und {@code List<Function> functions}.
 */
public record Program(SourceSpan span) implements AstNode {

  @Override
  public List<? extends AstNode> children() {
    throw new UnsupportedOperationException("TODO: Program.children");
  }
}
