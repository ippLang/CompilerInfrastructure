/**
 * Frontend: versteht genau eine Quellsprache und übersetzt sie in IR.
 *
 * <p>Das Frontend ist der einzige Teil des Compilers, der die Quellsprache kennt. Es läuft in vier Schritten
 * ab. Am Beispiel der Zeile {@code x = a + 1;}:
 *
 * <pre>
 * 1. Lexer             Text → Tokens
 *                      [IDENT x] [EQUAL] [IDENT a] [PLUS] [NUMBER 1] [SEMICOLON]
 *
 * 2. Parser            Tokens → AST (Baum)
 *                      Assign
 *                      ├── target: Variable "x"
 *                      └── value:  Binary "+"
 *                                  ├── Variable "a"
 *                                  └── Number 1
 *
 * 3. SemanticAnalyzer  prüft Regeln, die die Grammatik nicht ausdrücken kann:
 *                      Sind x und a deklariert? Passen die Typen (int + int)?
 *
 * 4. IrGenerator       AST → IR
 *                      %a1 = load i32, ptr %a
 *                      %t  = add i32 %a1, 1
 *                      store i32 %t, ptr %x
 * </pre>
 *
 * <p>Für jede Sprache gibt es eine eigene Implementierung von {@link
 * org.example.compiler.frontend.Frontend}. Ab der IR ist der Rest des Compilers sprachunabhängig – ein
 * zweites Frontend für eine andere Sprache kann sofort Middle End, Backend und Linker mitbenutzen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://craftinginterpreters.com/">Crafting Interpreters</a>, Kapitel 4–11 (Scanning,
 *       Representing Code, Parsing Expressions, Statements and State, Resolving and Binding) – die beste
 *       Einführung in Frontends überhaupt, mit Code in Java
 *   <li><a href="https://llvm.org/docs/tutorial/MyFirstLanguageFrontend/index.html">LLVM Kaleidoscope
 *       Tutorial</a>, Kapitel 1–3 (Lexer, Parser, IR-Erzeugung)
 *   <li>Nora Sandler, "Writing a C Compiler", Kapitel 1–2 und die <a
 *       href="https://norasandler.com/2017/11/29/Write-a-Compiler.html">Blogserie</a>
 *   <li>Alternative zum Selberschreiben von Lexer und Parser: <a href="https://www.antlr.org/">ANTLR</a>
 *       generiert beides in Java aus einer Grammatikdatei (schneller am Ziel, aber weniger Lerneffekt)
 * </ul>
 */
package org.example.compiler.frontend;
