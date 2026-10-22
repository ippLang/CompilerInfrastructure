package org.example.compiler.object;

/**
 * Eine "Lücke" im Maschinencode oder in den Daten, in die der Linker später eine Adresse einträgt.
 *
 * <h2>Beispiel</h2>
 *
 * <p>{@code main} ruft {@code add} aus einer anderen Datei auf. Der Compiler kennt die Adresse nicht und
 * schreibt Nullen als Platzhalter:
 *
 * <pre>
 * Offset  Bytes             Befehl
 * 0x10    E8 00 00 00 00    call add      ← Relocation: offset=0x11, symbol=add,
 * 0x15    ...                                 type=PC32, addend=-4
 * </pre>
 *
 * <p>Der Linker rechnet dann (für PC-relative Relocations): <b>Wert = S + A − P</b>
 *
 * <ul>
 *   <li>S = endgültige Adresse des Symbols ({@code add})
 *   <li>A = Addend (hier −4, weil x86 den Abstand vom <i>Ende</i> des 4-Byte-Felds aus misst)
 *   <li>P = endgültige Adresse der Lücke selbst
 * </ul>
 *
 * <p>Bei absoluten Relocations einfach <b>S + A</b>.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Relocation_(computing)">Wikipedia – Relocation</a>
 *   <li><a href="https://www.airs.com/blog/archives/38">Ian Lance Taylor – Linkers</a> (Teile zu
 *       Relocations)
 *   <li>Relocations ansehen: {@code llvm-objdump -d -r datei.o}
 * </ul>
 */
public interface Relocation {

  /** Position der Lücke innerhalb der Section in Bytes. */
  long offset();

  /** Wessen Adresse eingetragen werden soll. */
  Symbol symbol();

  RelocationType type();

  /** Konstante, die zur Adresse addiert wird (z.B. −4 bei x86-PC32, oder der Feld-Offset bei {@code &s.y}). */
  long addend();
}
