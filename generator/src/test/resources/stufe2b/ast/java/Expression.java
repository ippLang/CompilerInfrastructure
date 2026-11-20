// ERZEUGT aus ast.gen – nicht von Hand ändern.
package org.example.t.ast;

import org.example.compiler.frontend.AstNode;

public sealed interface Expression extends AstNode permits Cast, Name {}
