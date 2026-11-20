// ERZEUGT aus driver/driver.gen – nicht von Hand ändern.
package org.example.compiler.driver;

import java.nio.file.Path;
import java.util.List;
import org.example.compiler.common.Diagnostic;

/**
 * Ergebnis eines Compiler-Laufs. Die {@code main}-Methode gibt die Diagnosen aus und beendet sich mit
 * Exit-Code 0 bei Erfolg, sonst 1 – so erkennen Build-Werkzeuge (Gradle, make), ob es geklappt hat.
 *
 * @param success {@code false}, sobald irgendeine Phase einen Fehler gemeldet hat
 * @param diagnostics alle Fehler, Warnungen und Hinweise
 * @param outputs die erzeugten Dateien
 */
public record CompilationResult(boolean success, List<Diagnostic> diagnostics, List<Path> outputs) {}
