// ERZEUGT aus ast/ast.gen – nicht von Hand ändern.
package org.example.t.ast;

import org.example.compiler.frontend.AstNode;

/** Ein Ausdruck. */
public sealed interface Expression extends AstNode permits Binary, Unary, Call, If, Literal {}
