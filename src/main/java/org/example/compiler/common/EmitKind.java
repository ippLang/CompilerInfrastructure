// ERZEUGT aus common/common.gen – nicht von Hand ändern.
package org.example.compiler.common;

/**
 * Bis zu welcher Phase übersetzt wird und was am Ende herauskommt.
 *
 * <p>Die Zwischenergebnisse ausgeben zu können ist beim Entwickeln Gold wert: Läuft das fertige Programm
 * falsch, schaut man sich die IR an – ist die schon falsch, liegt der Fehler im Frontend, sonst im Backend.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://clang.llvm.org/docs/CommandGuide/clang.html">Clang Command Guide</a>, Abschnitt
 *       "Stage Selection Options" ({@code -E}, {@code -S}, {@code -c})
 * </ul>
 */
public enum EmitKind {
  /** Textuelle IR nach dem Middle End (bei Clang: {@code -S -emit-llvm}, erzeugt eine {@code .ll}-Datei). */
  IR,
  /** Assembler-Quelltext, also Maschinenbefehle als lesbarer Text (bei Clang: {@code -S}, erzeugt {@code .s}). */
  ASSEMBLY,
  /** Objektdatei ohne Linken (bei Clang: {@code -c}, erzeugt {@code .o} bzw. {@code .obj}). */
  OBJECT,
  /** Fertig gelinktes, startbares Programm bzw. Bibliothek (Standard, wenn nichts angegeben ist). */
  EXECUTABLE
}
