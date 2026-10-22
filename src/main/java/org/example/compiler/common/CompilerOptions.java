package org.example.compiler.common;

import java.nio.file.Path;

/**
 * Einstellungen, die für eine komplette Übersetzung gelten – typischerweise aus den Kommandozeilenargumenten
 * gebaut (z.B. {@code mycc -O2 -S -o out.s main.mini}).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Ein Record mit sinnvollen Standardwerten genügt. Zum Einlesen der Kommandozeile kann man die Argumente
 * von Hand durchlaufen oder eine Bibliothek wie picocli verwenden.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://clang.llvm.org/docs/CommandGuide/clang.html">Clang Command Guide</a> (Vorbild für
 *       Optionen und ihre Namen)
 *   <li>Suchbegriff: "picocli" (Java-Bibliothek für Kommandozeilen)
 * </ul>
 */
public interface CompilerOptions {

  /** Für welches System Code erzeugt wird; Standard ist das System, auf dem der Compiler läuft. */
  TargetTriple target();

  OptimizationLevel optimizationLevel();

  EmitKind emitKind();

  /** Zieldatei für das Ergebnis gemäß {@link #emitKind()}, z.B. {@code out.exe} oder {@code out.s}. */
  Path outputPath();

  /**
   * Ob Debug-Informationen erzeugt werden (Option {@code -g}), damit ein Debugger Maschinencode wieder
   * Quelltextzeilen und Variablen zuordnen kann. Fortgeschrittenes Thema – am Anfang ignorieren.
   * Suchbegriffe: "DWARF debug format" (Linux/macOS), "PDB file" (Windows).
   */
  boolean debugInfo();
}
