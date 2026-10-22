package org.example.compiler.linker;

import java.util.List;
import org.example.compiler.common.TargetTriple;
import org.example.compiler.linker.LinkerOptions.OutputKind;
import org.example.compiler.object.ObjectFormat;

/**
 * Das fertig gelinkte Programm im Speicher: alle Segmente mit ihrem endgültigen Inhalt (alle Lücken
 * gefüllt) und die Startadresse. Der {@link ImageWriter} muss es nur noch im richtigen Format auf die Platte
 * schreiben.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Executable_and_Linkable_Format">Wikipedia – ELF</a>, <a
 *       href="https://en.wikipedia.org/wiki/Portable_Executable">Portable Executable</a>
 * </ul>
 */
public interface LinkedImage {

  TargetTriple target();

  ObjectFormat format();

  OutputKind outputKind();

  /** Adresse des {@link LinkerOptions#entrySymbol() Einstiegssymbols} – hier startet das Betriebssystem das Programm. */
  long entryPoint();

  List<Segment> segments();

  /** Inhalt eines Segments mit allen angewendeten Relocations. */
  byte[] contents(Segment segment);

  /** Symbole, die das Ergebnis nach außen anbietet – nur für Shared Libraries relevant. */
  SymbolTable exportedSymbols();
}
