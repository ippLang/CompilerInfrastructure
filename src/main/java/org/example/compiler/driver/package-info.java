/**
 * Driver: der Teil, den der Benutzer aufruft. Er liest die Kommandozeile, wählt für jede Quelldatei das
 * Frontend und für das Zielsystem das Backend und schickt die Daten durch alle Phasen.
 *
 * <p>Der Driver enthält selbst keine Compiler-Logik, er verbindet nur. Bei Clang ist {@code clang} der
 * Driver; er ruft intern Frontend, Optimierer, Backend und Linker auf.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://clang.llvm.org/docs/DriverInternals.html">Clang – Driver Design &amp; Internals</a>
 *   <li>Mit {@code clang -### datei.c} sieht man, welche Einzelschritte der Clang-Driver ausführen würde
 * </ul>
 */
package org.example.compiler.driver;
