// ERZEUGT aus object/object.gen – nicht von Hand ändern.
package org.example.compiler.object;

/**
 * Das Binärformat von Objektdateien und Programmen. Jedes Betriebssystem hat sein eigenes; der Inhalt
 * (Sections, Symbole, Relocations) ist überall ähnlich, nur anders verpackt.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Executable_and_Linkable_Format">Wikipedia – ELF</a>, <a
 *       href="https://en.wikipedia.org/wiki/Portable_Executable">Portable Executable</a>, <a
 *       href="https://en.wikipedia.org/wiki/Mach-O">Mach-O</a>
 * </ul>
 */
public enum ObjectFormat {
  /**
   * "Executable and Linkable Format" – Linux, BSD und viele andere Unix-Systeme. Gut dokumentiert und
   * vergleichsweise einfach; die beste Wahl für einen eigenen Linker.
   *
   * @see <a href="https://refspecs.linuxfoundation.org/elf/elf.pdf">ELF-Spezifikation (PDF)</a>
   */
  ELF,
  /**
   * "Common Object File Format" – Windows-Objektdateien ({@code .obj}). Fertige Windows-Programme ({@code
   * .exe}, {@code .dll}) nutzen das darauf aufbauende PE-Format ("Portable Executable").
   *
   * @see <a href="https://learn.microsoft.com/en-us/windows/win32/debug/pe-format">Microsoft – PE Format</a>
   */
  COFF,
  /**
   * Das Format von macOS und iOS.
   *
   * @see <a href="https://en.wikipedia.org/wiki/Mach-O">Wikipedia – Mach-O</a>
   */
  MACH_O
}
