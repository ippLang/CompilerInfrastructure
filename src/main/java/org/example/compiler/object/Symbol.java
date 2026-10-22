package org.example.compiler.object;

import java.util.Optional;

/**
 * Ein Name in einer Objektdatei – für eine Funktion oder globale Variable, die hier definiert ist, oder als
 * Verweis auf eine, die woanders definiert ist.
 *
 * <h2>Beispiel</h2>
 *
 * <pre>
 * main.c:  int add(int, int);              math.c:  int add(int a, int b) {
 *          int main() { return add(1,2); }            return a + b;
 *                                                   }
 *
 * main.o Symbole:                           math.o Symbole:
 *   main   GLOBAL FUNCTION  .text + 0         add   GLOBAL FUNCTION  .text + 0
 *   add    GLOBAL NONE      undefiniert
 * </pre>
 *
 * <p>Der Linker sieht: {@code main.o} braucht {@code add}, {@code math.o} definiert es – und trägt die
 * Adresse ein.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://www.lurklurk.org/linkers/linkers.html">David Drysdale – Beginner's Guide to
 *       Linkers</a> (erklärt Symbole mit {@code nm}-Ausgaben)
 *   <li><a href="https://en.wikipedia.org/wiki/Weak_symbol">Wikipedia – Weak symbol</a>
 *   <li>Symbole ansehen: {@code llvm-nm datei.o}
 * </ul>
 */
public interface Symbol {

  String name();

  Binding binding();

  Kind kind();

  /** Leer bei undefinierten Symbolen, die der Linker in anderen Objektdateien suchen muss. */
  Optional<Section> section();

  /** Position innerhalb von {@link #section()} in Bytes. */
  long offset();

  /** Größe in Bytes (Länge der Funktion bzw. Variable); 0, wenn unbekannt. */
  long size();

  default boolean isDefined() {
    return section().isPresent();
  }

  /** Sichtbarkeit für den Linker – entspricht {@link org.example.compiler.ir.Linkage} der IR. */
  enum Binding {
    /** Nur in dieser Datei sichtbar (C: {@code static}). Gleichnamige lokale Symbole in anderen Dateien stören nicht. */
    LOCAL,
    /** Für alle Dateien sichtbar; darf im ganzen Programm nur einmal definiert sein. */
    GLOBAL,
    /** Wie GLOBAL, aber eine GLOBAL-Definition gleichen Namens hat Vorrang. */
    WEAK
  }

  /** Was das Symbol bezeichnet. */
  enum Kind {
    FUNCTION,
    /** Eine Variable / Daten. */
    OBJECT,
    /** Steht für den Anfang einer Section (wird für Relocations benutzt). */
    SECTION,
    /** Unbekannt – typisch für undefinierte Symbole. */
    NONE
  }
}
