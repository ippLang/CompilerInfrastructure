// ERZEUGT aus driver/compileroptions.gen – nicht von Hand ändern.
package org.example.compiler.driver;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Optionen des Treibers ippc (Entwurf 6.10).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://openjdk.org/jeps/395">JEP 395 – Records</a>
 *   <li><a href="https://en.wikipedia.org/wiki/Builder_pattern">Wikipedia – Builder pattern</a>
 * </ul>
 *
 * @param quelle Quellordner mit den .ipp-Dateien.
 * @param ausgabe Ausgabedatei (-o).
 * @param emit Art der Ausgabe (--emit).
 * @param optLevel Optimierungsstufe (-O0 bis -O2).
 * @param threads Anzahl der Threads.
 * @param hoechstens Obergrenze.
 * @param importPaths Ordner für import &lt;…&gt; (--path), in Reihenfolge.
 * @param standardLibrary Wurzel der Standardbibliothek (--stdlib).
 */
public record CompilerOptions(
    Path quelle,
    Path ausgabe,
    Emit emit,
    int optLevel,
    int threads,
    int hoechstens,
    List<Path> importPaths,
    Path standardLibrary) {

  /** Prüft Pflichtfelder und Bereiche und kopiert Listen unveränderlich. */
  public CompilerOptions {
    Objects.requireNonNull(quelle, "quelle");
    Objects.requireNonNull(ausgabe, "ausgabe");
    Objects.requireNonNull(emit, "emit");
    if(optLevel < 0 || optLevel > 2) {
      throw new IllegalArgumentException("optLevel muss zwischen 0 und 2 liegen: " + optLevel);
    }
    if(threads < 1) {
      throw new IllegalArgumentException("threads muss mindestens 1 sein: " + threads);
    }
    if(hoechstens > 9) {
      throw new IllegalArgumentException("hoechstens darf höchstens 9 sein: " + hoechstens);
    }
    importPaths = List.copyOf(importPaths);
  }

  /** Kopie mit anderem Wert für {@code quelle}. */
  public CompilerOptions withQuelle(Path quelle) {
    return new CompilerOptions(quelle, ausgabe, emit, optLevel, threads, hoechstens, importPaths, standardLibrary);
  }

  /** Kopie mit anderem Wert für {@code ausgabe}. */
  public CompilerOptions withAusgabe(Path ausgabe) {
    return new CompilerOptions(quelle, ausgabe, emit, optLevel, threads, hoechstens, importPaths, standardLibrary);
  }

  /** Kopie mit anderem Wert für {@code emit}. */
  public CompilerOptions withEmit(Emit emit) {
    return new CompilerOptions(quelle, ausgabe, emit, optLevel, threads, hoechstens, importPaths, standardLibrary);
  }

  /** Kopie mit anderem Wert für {@code optLevel}. */
  public CompilerOptions withOptLevel(int optLevel) {
    return new CompilerOptions(quelle, ausgabe, emit, optLevel, threads, hoechstens, importPaths, standardLibrary);
  }

  /** Kopie mit anderem Wert für {@code threads}. */
  public CompilerOptions withThreads(int threads) {
    return new CompilerOptions(quelle, ausgabe, emit, optLevel, threads, hoechstens, importPaths, standardLibrary);
  }

  /** Kopie mit anderem Wert für {@code hoechstens}. */
  public CompilerOptions withHoechstens(int hoechstens) {
    return new CompilerOptions(quelle, ausgabe, emit, optLevel, threads, hoechstens, importPaths, standardLibrary);
  }

  /** Kopie mit anderem Wert für {@code importPaths}. */
  public CompilerOptions withImportPaths(List<Path> importPaths) {
    return new CompilerOptions(quelle, ausgabe, emit, optLevel, threads, hoechstens, importPaths, standardLibrary);
  }

  /** Kopie mit anderem Wert für {@code standardLibrary}. */
  public CompilerOptions withStandardLibrary(Path standardLibrary) {
    return new CompilerOptions(quelle, ausgabe, emit, optLevel, threads, hoechstens, importPaths, standardLibrary);
  }

  /** Neuer Builder mit den Standardwerten. */
  public static Builder builder() {
    return new Builder();
  }

  /** Baut {@link CompilerOptions} Schritt für Schritt; nicht gesetzte Felder bekommen ihren Standardwert. */
  public static final class Builder {
    private Path quelle;
    private Path ausgabe;
    private Emit emit = Emit.EXE;
    private int optLevel = 0;
    private int threads = 1;
    private int hoechstens = 5;
    private final List<Path> importPaths = new ArrayList<>();
    private Path standardLibrary;

    private Builder() {}

    /** Setzt {@code quelle}. */
    public Builder quelle(Path quelle) {
      this.quelle = quelle;
      return this;
    }

    /** Setzt {@code ausgabe}. */
    public Builder ausgabe(Path ausgabe) {
      this.ausgabe = ausgabe;
      return this;
    }

    /** Setzt {@code emit}. */
    public Builder emit(Emit emit) {
      this.emit = emit;
      return this;
    }

    /** Setzt {@code optLevel}. */
    public Builder optLevel(int optLevel) {
      this.optLevel = optLevel;
      return this;
    }

    /** Setzt {@code threads}. */
    public Builder threads(int threads) {
      this.threads = threads;
      return this;
    }

    /** Setzt {@code hoechstens}. */
    public Builder hoechstens(int hoechstens) {
      this.hoechstens = hoechstens;
      return this;
    }

    /** Hängt einen Eintrag an {@code importPaths} an. */
    public Builder importPath(Path importPath) {
      this.importPaths.add(importPath);
      return this;
    }

    /** Setzt {@code standardLibrary}. */
    public Builder standardLibrary(Path standardLibrary) {
      this.standardLibrary = standardLibrary;
      return this;
    }

    /** Baut das Objekt; prüft dabei wie der Konstruktor. */
    public CompilerOptions build() {
      return new CompilerOptions(quelle, ausgabe, emit, optLevel, threads, hoechstens, importPaths, standardLibrary);
    }
  }
}
