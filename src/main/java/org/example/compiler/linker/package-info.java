/**
 * Linker: fügt die Objektdateien aller Quelldateien und benötigte Bibliotheken zu einem startbaren Programm
 * (oder einer Bibliothek) zusammen.
 *
 * <h2>Ablauf am Beispiel</h2>
 *
 * <p>Eingabe: {@code main.o} (definiert {@code main}, braucht {@code add} und {@code printf}), {@code math.o}
 * (definiert {@code add}) und die C-Bibliothek (definiert {@code printf}).
 *
 * <ol>
 *   <li><b>Bibliotheken nachladen</b> ({@link org.example.compiler.linker.LibraryResolver}): {@code printf}
 *       fehlt noch → in der C-Bibliothek suchen, das passende Stück dazunehmen.
 *   <li><b>Symbole auflösen</b> ({@link org.example.compiler.linker.SymbolResolver}): jedem Namen genau eine
 *       Definition zuordnen. Fehlt eine, kommt der berühmte Fehler "undefined reference to `add`".
 *   <li><b>Layout</b> ({@link org.example.compiler.linker.LayoutEngine}): alle {@code .text}-Sections
 *       hintereinanderlegen, dann alle {@code .rodata}, {@code .data}, {@code .bss} – und jeder eine
 *       endgültige Adresse geben. Jetzt kennt man die Adresse jedes Symbols.
 *   <li><b>Relocations anwenden</b> ({@link org.example.compiler.linker.Relocator}): alle Lücken mit den
 *       jetzt bekannten Adressen füllen.
 *   <li><b>Schreiben</b> ({@link org.example.compiler.linker.ImageWriter}): als ELF- oder PE-Datei auf die
 *       Platte.
 * </ol>
 *
 * <h2>Empfehlung</h2>
 *
 * <p>Den Linker zuletzt bauen; bis dahin den vorhandenen benutzen ({@code clang} ruft ihn automatisch auf,
 * direkt: {@code ld.lld}, {@code lld-link}, unter Windows auch {@code link.exe}).
 *
 * <p>Einfachster Einstieg: ein <b>statisches Linux-ELF-Programm ohne C-Bibliothek</b>. Das Programm
 * definiert selbst das Startsymbol {@code _start} und beendet sich über einen Systemaufruf ({@code mov eax,
 * 60; syscall}). Dann gibt es keine Bibliotheken und keine dynamischen Symbole – nur eigene Objektdateien.
 * Unter Windows braucht schon das Beenden eines Programms einen Aufruf von {@code ExitProcess} aus {@code
 * kernel32.dll}, also Import-Tabellen – deutlich mehr Aufwand. Mit WSL kann man Linux-Programme direkt unter
 * Windows ausführen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://www.airs.com/blog/archives/38">Ian Lance Taylor – Linkers</a> (20 Teile; die beste
 *       Einführung)
 *   <li><a href="https://www.lurklurk.org/linkers/linkers.html">David Drysdale – Beginner's Guide to
 *       Linkers</a>
 *   <li>John R. Levine, "Linkers and Loaders" (Buch)
 *   <li><a href="https://lld.llvm.org/">LLD – The LLVM Linker</a> und <a
 *       href="https://github.com/rui314/mold">mold</a> (moderne Linker zum Abschauen)
 *   <li><a href="https://en.wikipedia.org/wiki/Linker_(computing)">Wikipedia – Linker</a>
 *   <li><a href="https://learn.microsoft.com/en-us/windows/wsl/">Microsoft – Windows Subsystem for Linux</a>
 * </ul>
 */
package org.example.compiler.linker;
