package org.example.compiler.linker;

import org.example.compiler.common.DiagnosticReporter;

/**
 * Füllt die Lücken: kopiert die Inhalte aller Sections an ihre Stelle im Segment und trägt an jeder {@link
 * org.example.compiler.object.Relocation} die jetzt bekannte Adresse ein.
 *
 * <h2>Algorithmus</h2>
 *
 * <pre>
 * für jede Section, für jede Relocation darin:
 *   S = Adresse des Ziel-Symbols  (lokal: aus layout; global: symbols.lookup(name), dann layout)
 *   A = relocation.addend()
 *   P = layout.addressOf(section) + relocation.offset()
 *   wert = type.isPcRelative() ? S + A - P : S + A
 *   prüfen, ob wert in sizeInBytes() passt (32 Bit PC-relativ: ±2 GiB) → sonst Fehler melden
 *   wert little-endian an Position P in den Segmentinhalt schreiben
 * </pre>
 *
 * <p>Architekturspezifisch, weil jede Architektur eigene {@link org.example.compiler.object.RelocationType}s
 * hat; für x86-64 reichen anfangs zwei bis drei.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://gitlab.com/x86-psABIs/x86-64-ABI">System V AMD64 ABI</a>, Abschnitt "Relocation
 *       Types" (die Formeln S + A − P usw.)
 *   <li><a href="https://en.wikipedia.org/wiki/Relocation_(computing)">Wikipedia – Relocation</a>
 *   <li>{@code java.nio.ByteBuffer} mit {@code order(ByteOrder.LITTLE_ENDIAN)} zum Schreiben der Werte
 * </ul>
 */
public interface Relocator {

  LinkedImage relocate(Layout layout, SymbolTable symbols, LinkerOptions options, DiagnosticReporter diagnostics);
}
