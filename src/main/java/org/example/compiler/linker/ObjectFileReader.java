package org.example.compiler.linker;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.example.compiler.object.ObjectFile;

/**
 * Liest vorhandene Objektdateien und Bibliotheken von der Platte ein – das Gegenstück zum {@link
 * org.example.compiler.backend.ObjectWriter}.
 *
 * <p>Gebraucht für Objektdateien, die nicht in diesem Compiler-Lauf entstanden sind (vorher übersetzt oder
 * von einem anderen Compiler), und für statische Bibliotheken.
 *
 * <p><b>Statische Bibliotheken</b> ({@code .a} unter Linux, {@code .lib} unter Windows) sind einfach Archive
 * aus vielen Objektdateien im {@code ar}-Format, plus einem Inhaltsverzeichnis, welches Mitglied welches
 * Symbol definiert.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Ar_(Unix)">Wikipedia – ar (Unix)</a> (das Archivformat, sehr
 *       einfach aufgebaut)
 *   <li><a href="https://en.wikipedia.org/wiki/Static_library">Wikipedia – Static library</a>
 *   <li>ELF lesen: <a href="https://refspecs.linuxfoundation.org/elf/elf.pdf">ELF-Spezifikation</a>; COFF: <a
 *       href="https://learn.microsoft.com/en-us/windows/win32/debug/pe-format">Microsoft – PE Format</a>
 * </ul>
 */
public interface ObjectFileReader {

  /** Ob das Format der Datei unterstützt wird (z.B. anhand der ersten Bytes, der "Magic Number"). */
  boolean canRead(Path path);

  /** @return eine Objektdatei, bzw. alle Mitglieder bei Archiven */
  List<ObjectFile> read(Path path) throws IOException;
}
