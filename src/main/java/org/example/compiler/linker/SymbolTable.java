package org.example.compiler.linker;

import java.util.Collection;
import java.util.Optional;
import org.example.compiler.object.Symbol;

/**
 * Ergebnis der Symbolauflösung: zu jedem globalen Namen die eine Definition, die im Programm gilt.
 *
 * <p>Der {@link Relocator} fragt hier nach, wenn er eine Relocation auf ein (in der eigenen Datei
 * undefiniertes) Symbol wie {@code printf} auflösen muss, und bekommt die Definition aus der anderen Datei.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Eine {@code Map<String, Symbol>}. Lokale Symbole ({@link Symbol.Binding#LOCAL}) kommen nicht hinein –
 * sie gelten nur in ihrer eigenen Objektdatei und werden dort direkt aufgelöst.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Symbol_table">Wikipedia – Symbol table</a>
 * </ul>
 */
public interface SymbolTable {

  Optional<Symbol> lookup(String name);

  Collection<Symbol> globals();
}
