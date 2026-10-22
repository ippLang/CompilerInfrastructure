/**
 * Modell einer Objektdatei – die Übergabe vom Backend an den Linker.
 *
 * <h2>Was ist eine Objektdatei?</h2>
 *
 * <p>Eine Objektdatei ({@code .o} unter Linux/macOS, {@code .obj} unter Windows) enthält den fertigen
 * Maschinencode <i>einer</i> Quelldatei. Lauffähig ist sie noch nicht, denn:
 *
 * <ul>
 *   <li>Sie ruft Funktionen auf, die in anderen Dateien stehen (z.B. {@code printf}) – deren Adresse kennt
 *       sie nicht.
 *   <li>Sie weiß nicht, an welcher Adresse ihr eigener Code später im Speicher liegt.
 * </ul>
 *
 * <p>Darum besteht sie aus vier Teilen:
 *
 * <pre>
 * Sections      Blöcke mit Inhalt: .text (Code), .data (Daten), .rodata, .bss
 * Symbole       Namen mit Position: "main ist .text + 0", "printf ist undefiniert"
 * Relocations   Lücken: "an .text + 0x15 die Adresse von printf eintragen"
 * Kopf          Format, Zielarchitektur, ...
 * </pre>
 *
 * <p>Dieses Paket beschreibt das formatunabhängig. Die konkrete Byte-Darstellung (ELF, COFF, Mach-O) ist
 * Sache von {@link org.example.compiler.backend.ObjectWriter}, {@link org.example.compiler.linker.ObjectFileReader}
 * und {@link org.example.compiler.linker.ImageWriter}.
 *
 * <h2>Selbst anschauen</h2>
 *
 * <ul>
 *   <li>{@code clang -c test.c} erzeugt eine Objektdatei
 *   <li>{@code llvm-objdump -d -r test.o} – disassemblierter Code mit Relocations
 *   <li>{@code llvm-nm test.o} – Symbole ({@code T} = definiert in .text, {@code U} = undefiniert, {@code D} =
 *       .data, {@code B} = .bss)
 *   <li>{@code llvm-readobj --sections --symbols --relocations test.o} – alles im Detail
 *   <li>Unter Windows mit Visual Studio: {@code dumpbin /all test.obj}
 * </ul>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Object_file">Wikipedia – Object file</a>
 *   <li><a href="https://www.airs.com/blog/archives/38">Ian Lance Taylor – Linkers, Teil 1</a> (20-teilige
 *       Serie des Autors des gold-Linkers, erklärt Objektdateien und Linker von Grund auf)
 *   <li><a href="https://www.lurklurk.org/linkers/linkers.html">David Drysdale – Beginner's Guide to
 *       Linkers</a>
 *   <li>John R. Levine, "Linkers and Loaders" (Buch)
 * </ul>
 */
package org.example.compiler.object;
