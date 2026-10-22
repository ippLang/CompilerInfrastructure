package org.example.compiler.linker;

import java.io.IOException;
import java.nio.file.Path;
import org.example.compiler.object.ObjectFormat;

/**
 * Schreibt ein {@link LinkedImage} als Datei, die das Betriebssystem starten kann.
 *
 * <h2>Aufbau eines minimalen ELF-Programms (Linux)</h2>
 *
 * <pre>
 * ELF-Header        64 Byte: "\x7FELF", 64 Bit, little endian, x86-64, Startadresse, ...
 * Program Headers   je 56 Byte pro Segment: Dateiposition, Adresse, Größe, Rechte
 * Segmentinhalte    die Bytes aus LinkedImage.contents(segment), jeweils an Seitengrenzen
 * </pre>
 *
 * <p>Für ein lauffähiges statisches Linux-Programm reicht genau das – Section-Header sind optional.
 *
 * <h2>Windows (PE)</h2>
 *
 * <p>Deutlich mehr Aufwand: DOS-Header (mit dem berühmten "MZ"), PE-Signatur, COFF-Header, "Optional Header"
 * (der Pflicht ist), Section-Tabelle – und für jeden Aufruf einer Windows-Funktion Import-Tabellen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://www.muppetlabs.com/~breadbox/software/tiny/teensy.html">A Whirlwind Tutorial on
 *       Creating Really Teensy ELF Executables for Linux</a> – baut ein ELF-Programm Byte für Byte von Hand
 *   <li><a href="https://refspecs.linuxfoundation.org/elf/elf.pdf">ELF-Spezifikation (PDF)</a>
 *   <li><a href="https://learn.microsoft.com/en-us/windows/win32/debug/pe-format">Microsoft – PE Format</a>
 *   <li>Eigene Ausgabe prüfen: {@code llvm-readobj --file-headers --program-headers programm} bzw. {@code
 *       readelf -a programm}
 * </ul>
 */
public interface ImageWriter {

  ObjectFormat format();

  void write(LinkedImage image, Path path) throws IOException;
}
