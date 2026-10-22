package org.example.compiler.frontend;

import org.example.compiler.common.CompilationContext;
import org.example.compiler.ir.IrFactory;
import org.example.compiler.ir.IrModule;

/**
 * Letzter Schritt des Frontends: übersetzt den geprüften AST in IR ("lowering" = in eine niedrigere,
 * einfachere Darstellung absenken).
 *
 * <p>Die Implementierung hält typischerweise eine {@link IrFactory} und arbeitet mit einem {@link
 * org.example.compiler.ir.IrBuilder}: Sie läuft rekursiv über den AST und ruft für jeden Knoten passende
 * Builder-Methoden auf.
 *
 * <h2>Rezepte für die häufigsten Konstrukte</h2>
 *
 * <p><b>Ausdruck</b> → liefert einen {@link org.example.compiler.ir.Value}: {@code a + 1} wird zu {@code
 * builder.add(gen(a), builder.constInt(I32, 1), "t")}.
 *
 * <p><b>Lokale Variable</b> → Speicherplatz auf dem Stack. So vermeidet man am Anfang die schwierige
 * SSA-Form komplett:
 *
 * <pre>
 * let x = 5;      →   %x = alloca i32            ; Platz reservieren (im Entry-Block!)
 *                     store i32 5, ptr %x        ; schreiben
 * x = x + 1;      →   %x1 = load i32, ptr %x     ; lesen
 *                     %x2 = add i32 %x1, 1
 *                     store i32 %x2, ptr %x
 * </pre>
 *
 * <p>Der Middle-End-Pass {@code mem2reg} macht daraus später automatisch echte SSA-Werte. Clang macht es
 * genauso.
 *
 * <p><b>if/else</b> → drei neue Blöcke und ein bedingter Sprung:
 *
 * <pre>
 * if (a &lt; b) { x = 1; } else { x = 2; }
 *
 *          %c = icmp slt i32 %a, %b
 *          br i1 %c, label %then, label %else
 * then:    store i32 1, ptr %x
 *          br label %end
 * else:    store i32 2, ptr %x
 *          br label %end
 * end:     ...                        ; hier geht es weiter
 * </pre>
 *
 * <p><b>while</b> → Blöcke {@code cond} (Bedingung prüfen), {@code body} (Schleifenrumpf, springt zurück zu
 * {@code cond}) und {@code exit}.
 *
 * <p><b>{@code &&} und {@code ||}</b> → nicht mit AND/OR übersetzen, sondern mit Sprüngen, weil der rechte
 * Teil nur ausgewertet werden darf, wenn nötig ("short-circuit evaluation").
 *
 * <p><b>Achtung:</b> Jeder Block muss mit genau einem Terminator ({@code br}, {@code ret}) enden. Nach einem
 * {@code return} mitten in einem Block also keinen weiteren Code in denselben Block schreiben.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/tutorial/MyFirstLanguageFrontend/LangImpl03.html">Kaleidoscope Kapitel
 *       3 – Code generation to LLVM IR</a>
 *   <li><a href="https://llvm.org/docs/tutorial/MyFirstLanguageFrontend/LangImpl05.html">Kaleidoscope Kapitel
 *       5 – Control Flow</a> (if und for)
 *   <li><a href="https://llvm.org/docs/tutorial/MyFirstLanguageFrontend/LangImpl07.html">Kaleidoscope Kapitel
 *       7 – Mutable Variables</a> (alloca-Trick und mem2reg)
 *   <li><a href="https://mapping-high-level-constructs-to-llvm-ir.readthedocs.io/">Mapping High Level
 *       Constructs to LLVM IR</a> (Kochbuch: wie übersetzt man Schleifen, Structs, Klassen, Exceptions?)
 *   <li>Im <a href="https://godbolt.org">Compiler Explorer</a> C-Code mit {@code -O0 -emit-llvm} übersetzen
 *       und vergleichen
 *   <li>Suchbegriffe: "AST lowering", "short-circuit evaluation codegen"
 * </ul>
 *
 * @param <A> Wurzelknoten des AST
 */
public interface IrGenerator<A extends AstNode> {

  IrModule generate(A ast, CompilationContext context);
}
