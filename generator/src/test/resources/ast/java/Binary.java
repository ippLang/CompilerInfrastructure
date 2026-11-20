// ERZEUGT aus ast/ast.gen – nicht von Hand ändern.
package org.example.t.ast;

import java.util.List;
import org.example.compiler.common.SourceSpan;
import org.example.compiler.frontend.AstNode;
import org.example.compiler.frontend.AstNodes;

/** Eine Rechnung. */
public record Binary(
    SourceSpan span, BinaryOperator operator, Expression left, Expression right) implements Expression {

  @Override
  public List<? extends AstNode> children() {
    return AstNodes.children(left, right);
  }
}
