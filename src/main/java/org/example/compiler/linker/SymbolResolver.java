package org.example.compiler.linker;

import java.util.List;
import org.example.compiler.common.DiagnosticReporter;
import org.example.compiler.object.ObjectFile;

/**
 * Ordnet jedem globalen Symbolnamen genau eine Definition zu und baut daraus die {@link SymbolTable}.
 *
 * <h2>Regeln</h2>
 *
 * <ul>
 *   <li>Zwei GLOBAL-Definitionen mit gleichem Namen → Fehler "multiple definition of `foo`".
 *   <li>GLOBAL und WEAK → GLOBAL gewinnt. Mehrere WEAK → die erste gewinnt.
 *   <li>Ein Name wird benutzt (undefiniertes Symbol), aber nirgends definiert → Fehler "undefined reference
 *       to `foo`". (Ausnahme: bei Shared Libraries darf das erlaubt sein.)
 *   <li>Das {@link LinkerOptions#entrySymbol() Einstiegssymbol} muss definiert sein.
 * </ul>
 *
 * <p>Gute Fehlermeldungen nennen auch, <i>welche</i> Objektdatei das Symbol braucht bzw. wo die doppelten
 * Definitionen stehen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Weak_symbol">Wikipedia – Weak symbol</a>
 *   <li><a href="https://www.lurklurk.org/linkers/linkers.html">David Drysdale – Beginner's Guide to
 *       Linkers</a>
 * </ul>
 */
public interface SymbolResolver {

  SymbolTable resolve(List<ObjectFile> objects, LinkerOptions options, DiagnosticReporter diagnostics);
}
