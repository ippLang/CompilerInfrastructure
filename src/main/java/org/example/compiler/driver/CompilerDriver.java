package org.example.compiler.driver;

import org.example.compiler.common.EmitKind;
import org.example.compiler.ir.IrVerifier;
import org.example.compiler.linker.Linker;
import org.example.compiler.middleend.PassPipelineBuilder;

/**
 * Steuert einen kompletten Compiler-Lauf von den Quelldateien bis zum fertigen Programm.
 *
 * <h2>Ablauf von {@link #compile}</h2>
 *
 * <pre>
 * context = neuer CompilationContext(optionen, neuer DiagnosticReporter)
 * objektdateien = Objektdateien aus invocation.objectInputs() einlesen (ObjectFileReader)
 *
 * für jede Quelldatei:
 *   frontend = frontendRegistry.forSource(datei)        → fehlt: Fehler "unbekannter Dateityp"
 *   modul    = frontend.compile(datei, context)         → leer: weiter mit nächster Datei
 *   irVerifier.verify(modul)                            → Fehler hier = Bug im Frontend!
 *   passPipelineBuilder.build(optLevel).run(modul)
 *   wenn emitKind == IR:       IrPrinter in Datei schreiben, weiter
 *
 *   backend = backendRegistry.forTarget(target)         → fehlt: Fehler "Ziel nicht unterstützt"
 *   wenn emitKind == ASSEMBLY: backend.emitAssembly(...) in Datei schreiben, weiter
 *   objektdatei = backend.compile(modul, context)
 *   wenn emitKind == OBJECT:   Objektdatei schreiben, weiter
 *   objektdateien.add(objektdatei)
 *
 * wenn emitKind == EXECUTABLE und keine Fehler:
 *   image = linker.link(objektdateien, linkerOptions)
 *   linker.write(image, outputPath)
 *
 * return CompilationResult(!hasErrors, diagnostics, erzeugte Dateien)
 * </pre>
 *
 * <p>Je nach {@link EmitKind} endet der Lauf also früher. Für den Anfang ist {@code EmitKind.ASSEMBLY} der
 * wichtigste Fall: Assembler-Datei schreiben und mit {@code clang} weiterverarbeiten. Später kann der Driver
 * bei {@code EXECUTABLE} auch selbst {@code clang} aufrufen ({@code ProcessBuilder}), bis der eigene {@link
 * Linker} fertig ist.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://clang.llvm.org/docs/DriverInternals.html">Clang – Driver Design &amp; Internals</a>
 *   <li>Siehe auch: {@link IrVerifier}, {@link PassPipelineBuilder}, {@link Linker}
 *   <li>Java-API: {@code java.lang.ProcessBuilder} (externe Programme wie {@code clang} aufrufen)
 * </ul>
 */
public interface CompilerDriver {

  CompilationResult compile(CompilerInvocation invocation);
}
