// ERZEUGT aus common/common.gen – nicht von Hand ändern.
package org.example.compiler.common;

/**
 * Beschreibt, für welches System der Compiler Code erzeugt – im LLVM-Format {@code
 * architektur-hersteller-betriebssystem[-umgebung]}.
 *
 * <p>Beispiele:
 *
 * <ul>
 *   <li>{@code x86_64-pc-windows-msvc} – 64-Bit-Intel/AMD, Windows, Microsoft-Laufzeitbibliothek
 *   <li>{@code x86_64-unknown-linux-gnu} – 64-Bit-Intel/AMD, Linux, GNU-Laufzeitbibliothek (glibc)
 *   <li>{@code aarch64-apple-darwin} – Apple-Silicon (ARM 64 Bit), macOS
 *   <li>{@code riscv64-unknown-linux-gnu} – RISC-V 64 Bit, Linux
 * </ul>
 *
 * <p><b>Wozu?</b> Jeder Teil beeinflusst andere Phasen:
 *
 * <ul>
 *   <li><b>Architektur</b> → welches {@link org.example.compiler.backend.Backend} (welche Maschinenbefehle,
 *       welche Register)
 *   <li><b>Betriebssystem</b> → Format der Objektdatei (Windows: COFF/PE, Linux: ELF, macOS: Mach-O) und die
 *       Aufrufkonvention (Windows und Linux übergeben Funktionsargumente in unterschiedlichen Registern!)
 *   <li><b>Umgebung</b> → mit welcher Laufzeitbibliothek gelinkt wird
 * </ul>
 *
 * <p>Der Hersteller-Teil ({@code pc}, {@code apple}, {@code unknown}) ist meist bedeutungslos.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://clang.llvm.org/docs/CrossCompilation.html">Clang – Cross-compilation</a>, Abschnitt
 *       "Target Triple"
 *   <li>Eigenes System herausfinden: {@code clang -print-target-triple} bzw. {@code clang --version}
 * </ul>
 *
 * @param environment leer, wenn nicht angegeben
 */
public record TargetTriple(String architecture, String vendor, String operatingSystem, String environment) {

  /** Zerlegt z.B. {@code "x86_64-pc-windows-msvc"} in seine Teile; fehlende Teile werden aufgefüllt. */
  public static TargetTriple parse(String triple) {
    String[] parts = triple.split("-", 4);
    return new TargetTriple(
        part(parts, 0, "unknown"), part(parts, 1, "unknown"), part(parts, 2, "unknown"), part(parts, 3, ""));
  }

  private static String part(String[] parts, int index, String fallback) {
    return index < parts.length ? parts[index] : fallback;
  }

  @Override
  public String toString() {
    String base = architecture + "-" + vendor + "-" + operatingSystem;
    return environment.isEmpty() ? base : base + "-" + environment;
  }
}
