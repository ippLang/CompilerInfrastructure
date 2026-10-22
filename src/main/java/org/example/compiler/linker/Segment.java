package org.example.compiler.linker;

import java.util.List;
import java.util.Set;
import org.example.compiler.object.Section;

/**
 * Ein zusammenhängender Speicherbereich im fertigen Programm mit einheitlichen Zugriffsrechten.
 *
 * <p>Das Betriebssystem lädt Programme seitenweise (meist 4096 Byte pro Seite) und vergibt Rechte pro Seite.
 * Deshalb fasst der Linker Sections mit gleichen Rechten zu Segmenten zusammen, die jeweils an einer
 * Seitengrenze beginnen:
 *
 * <pre>
 * Segment   Rechte   enthält
 * text      R X      alle .text-Sections aller Objektdateien
 * rodata    R        alle .rodata-Sections
 * data      R W      alle .data- und .bss-Sections
 * </pre>
 *
 * <p>Unter ELF heißen sie "program headers" bzw. "segments", unter PE werden die zusammengefassten Bereiche
 * wieder "sections" genannt.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Executable_and_Linkable_Format">Wikipedia – ELF</a>, Abschnitt
 *       "Program header"
 *   <li>Segmente eines Programms ansehen: {@code llvm-readobj --program-headers programm}
 * </ul>
 */
public interface Segment {

  String name();

  /** Adresse im Speicher des laufenden Programms; durch die Seitengröße teilbar. */
  long virtualAddress();

  /** Größe im Speicher in Bytes. */
  long size();

  Set<Permission> permissions();

  /** Die Eingabe-Sections, die in diesem Segment liegen, in Speicherreihenfolge. */
  List<Section> sections();

  enum Permission {
    READ,
    WRITE,
    /** Darf als Code ausgeführt werden. Aus Sicherheitsgründen nie zusammen mit WRITE vergeben. */
    EXECUTE
  }
}
