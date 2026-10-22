package org.example.compiler.object;

import java.util.List;

/**
 * Ein zusammenhängender Block von Code oder Daten in einer Objektdatei, z.B. der gesamte Maschinencode aller
 * Funktionen ({@code .text}) oder alle initialisierten globalen Variablen ({@code .data}).
 *
 * <p>Der Linker nimmt später die gleichnamigen Sections aller Objektdateien und hängt sie hintereinander:
 * alle {@code .text}-Sections zusammen ergeben den Code des Programms.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://www.airs.com/blog/archives/38">Ian Lance Taylor – Linkers</a> (Teile zu Sections)
 *   <li>Sections einer Datei ansehen: {@code llvm-readobj --sections datei.o}
 * </ul>
 */
public interface Section {

  /** Z.B. {@code ".text"}, {@code ".data"}. */
  String name();

  SectionKind kind();

  /** Die Section muss an einer Adresse beginnen, die durch diesen Wert teilbar ist (Zweierpotenz, z.B. 16). */
  long alignment();

  /** Inhalt in Bytes; leer bei {@link SectionKind#ZERO_FILL}. */
  byte[] data();

  /** Größe im Speicher; bei {@link SectionKind#ZERO_FILL} größer als {@link #data()}. */
  long size();

  /** Stellen in {@link #data()}, an denen der Linker noch Adressen eintragen muss. */
  List<Relocation> relocations();
}
