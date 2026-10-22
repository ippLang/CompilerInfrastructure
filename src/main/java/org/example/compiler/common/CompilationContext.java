package org.example.compiler.common;

/**
 * Alles, was die Phasen einer Übersetzung gemeinsam brauchen, in einem Objekt gebündelt.
 *
 * <p>Statt jeder Methode Optionen und Diagnose-Sammler einzeln zu übergeben, bekommt sie diesen Kontext. Wird
 * später etwas Gemeinsames gebraucht (z.B. ein Zeitmesser für jede Phase), kommt es hier dazu, ohne dass sich
 * alle Methodensignaturen ändern.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>{@code record SimpleContext(CompilerOptions options, DiagnosticReporter diagnostics) implements
 * CompilationContext {}} – der Driver erzeugt ihn einmal pro Compiler-Aufruf.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Suchbegriff: "context object pattern"
 * </ul>
 */
public interface CompilationContext {

  CompilerOptions options();

  DiagnosticReporter diagnostics();
}
