package org.example.compiler.frontend;

import org.example.compiler.common.CompilationContext;

/**
 * Dritter Schritt des Frontends: prüft alle Regeln der Sprache, die sich nicht in der Grammatik ausdrücken
 * lassen, und sammelt Informationen für die IR-Erzeugung.
 *
 * <p>{@code return y + true;} ist grammatikalisch korrekt, aber trotzdem falsch, wenn {@code y} nie
 * deklariert wurde oder man {@code int} und {@code bool} nicht addieren darf. Solche Fehler findet dieser
 * Schritt.
 *
 * <h2>Typische Aufgaben</h2>
 *
 * <ol>
 *   <li><b>Namensauflösung:</b> Zu jeder Verwendung eines Namens die passende Deklaration finden. Dazu führt
 *       man eine Symboltabelle als Stapel von Gültigkeitsbereichen ("Scopes"): {@code Deque<Map<String,
 *       Symbol>>}. Bei <code>{</code> wird ein neuer Scope aufgelegt, bei <code>}</code> wieder entfernt. Gesucht wird
 *       von innen nach außen. Fehler: "nicht deklariert", "doppelt deklariert".
 *   <li><b>Typprüfung:</b> Für jeden Ausdruck den Typ bestimmen (von den Blättern nach oben) und prüfen, ob
 *       er passt: Operanden von {@code +} müssen Zahlen sein, die Bedingung von {@code if} ein
 *       Wahrheitswert, Argumente müssen zu den Parametern passen.
 *   <li><b>Weitere Regeln:</b> Hat jede Funktion mit Rückgabetyp auf allen Wegen ein {@code return}? Steht
 *       {@code break} in einer Schleife? Wird eine Variable vor der ersten Zuweisung gelesen?
 * </ol>
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Ein rekursiver Durchlauf über den AST. Die Ergebnisse (welcher Typ, welche Deklaration) braucht der
 * {@link IrGenerator} später. Man speichert sie entweder direkt im AST-Knoten (veränderliches Feld oder neuer,
 * angereicherter Baum) oder in einer Seitentabelle, z.B. {@code IdentityHashMap<AstNode, Type>}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://craftinginterpreters.com/resolving-and-binding.html">Crafting Interpreters –
 *       Resolving and Binding</a> (Namensauflösung mit Scope-Stapel)
 *   <li>Andrew Appel, "Modern Compiler Implementation in Java", Kapitel 5 "Semantic Analysis"
 *   <li><a href="https://en.wikipedia.org/wiki/Symbol_table">Wikipedia – Symbol table</a>, <a
 *       href="https://en.wikipedia.org/wiki/Type_system">Type system</a>
 *   <li>Suchbegriffe: "scope chain symbol table", "type checking compiler", "definite assignment analysis"
 * </ul>
 *
 * @param <A> Wurzelknoten des AST
 */
public interface SemanticAnalyzer<A extends AstNode> {

  /** @return der um Typ- und Symbolinformationen angereicherte AST (darf derselbe Baum sein) */
  A analyze(A ast, CompilationContext context);
}
