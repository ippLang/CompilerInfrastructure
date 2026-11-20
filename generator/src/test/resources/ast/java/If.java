// ERZEUGT aus ast/ast.gen – nicht von Hand ändern.
package org.example.t.ast;

import java.util.List;
import org.example.compiler.common.SourceSpan;
import org.example.compiler.frontend.AstNode;
import org.example.compiler.frontend.AstNodes;

public record If(
    SourceSpan span, Expression condition, Expression thenBranch, Expression elseBranch) implements Expression {

  @Override
  public List<? extends AstNode> children() {
    return AstNodes.children(condition, thenBranch, elseBranch);
  }
}
