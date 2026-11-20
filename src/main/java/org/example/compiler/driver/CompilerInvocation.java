// ERZEUGT aus driver/driver.gen – nicht von Hand ändern.
package org.example.compiler.driver;

import java.nio.file.Path;
import java.util.List;
import org.example.compiler.common.CompilerOptions;
import org.example.compiler.common.SourceFile;
import org.example.compiler.linker.LinkerOptions;

/**
 * Ein kompletter Compiler-Aufruf: was übersetzt werden soll und mit welchen Einstellungen. Entsteht in der
 * {@code main}-Methode aus den Kommandozeilenargumenten, z.B.:
 *
 * <pre>
 * mycc -O2 -o programm.exe main.mini helper.mini util.o
 *      ──┬─ ───────┬──────  ──────────┬─────────── ──┬───
 *        │         │                  │              └ objectInputs
 *        │         │                  └ sources
 *        └─────────┴ compilerOptions
 * </pre>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Suchbegriff: "picocli" (Java-Bibliothek, die Kommandozeilenargumente in Objekte umwandelt)
 * </ul>
 *
 * @param sources Quelldateien, die übersetzt werden
 * @param objectInputs bereits übersetzte Objektdateien oder Bibliotheken, die nur mitgelinkt werden
 */
public record CompilerInvocation(
    List<SourceFile> sources,
    List<Path> objectInputs,
    CompilerOptions compilerOptions,
    LinkerOptions linkerOptions) {}
