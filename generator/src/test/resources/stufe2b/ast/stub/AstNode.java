package org.example.compiler.frontend;

import java.util.List;

public interface AstNode {
  List<? extends AstNode> children();
}
