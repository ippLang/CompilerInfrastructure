/**
 * Die AST-Knoten von i++.
 *
 * <p>TODO: Neben {@link org.example.compiler.frontend.ipp.ast.Program} für jede Grammatikregel (siehe {@link
 * org.example.compiler.frontend.ipp Paketbeschreibung}) Knoten ergänzen. Vorschlag, jeweils als {@code
 * record}:
 *
 * <pre>
 * Program(List&lt;VarDecl&gt; constants, List&lt;Function&gt; functions)   // constants: globale const
 * Function(String name, List&lt;Param&gt; params, Type returnType /* null = keiner *&#47;, Block body)
 * Param(Type type, String name)
 * Type      enum: I8, I16, I32, I64, U8, U16, U32, U64, F32, F64, CHR, BOOL
 *
 * sealed interface Stmt
 *   VarDecl(boolean isConst, Type type, String name, Expr init)   // init: null erlaubt, außer bei const
 *   Assign(String name, String operator /* "=", "+=", ... *&#47;, Expr value)
 *   Increment(String name, boolean decrement)          // i++ bzw. i--
 *   ExprStmt(Call call)                                // Aufruf als Statement
 *   If(Expr condition, Block then, Stmt otherwise)     // otherwise: Block, If oder null
 *   While(Expr condition, Block body)
 *   For(Stmt init, Expr condition, Stmt update, Block body)   // jeder Teil darf null sein
 *   Return(Expr value)                                 // value darf null sein
 *   Break, Continue
 *   Block(List&lt;Stmt&gt; statements)
 *
 * sealed interface Expr
 *   IntLiteral(long value), FloatLiteral(double value), CharLiteral(char value), BoolLiteral(boolean value)
 *   Variable(String name)
 *   Unary(String operator, Expr operand)               // -x, !b
 *   Binary(Expr left, String operator, Expr right)     // a + b, a &lt; b, a &amp;&amp; b
 *   Cast(Type target, Expr value)                      // cast&lt;i64&gt;(x)
 *   Call(String function, List&lt;Expr&gt; arguments)
 * </pre>
 *
 * <p>Jeder Knoten bekommt zusätzlich ein Feld {@code SourceSpan span} für Fehlermeldungen. Vorlage und
 * Hintergrund: {@link org.example.compiler.frontend.AstNode}.
 */
package org.example.compiler.frontend.ipp.ast;
