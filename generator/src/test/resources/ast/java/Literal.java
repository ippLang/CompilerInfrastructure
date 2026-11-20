// ERZEUGT aus ast/ast.gen – nicht von Hand ändern.
package org.example.t.ast;

/** Ein Wert im Quelltext. */
public sealed interface Literal extends Expression permits Name, IntLiteral {}
