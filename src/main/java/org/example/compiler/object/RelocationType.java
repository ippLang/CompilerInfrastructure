package org.example.compiler.object;

/**
 * Sagt dem Linker, <i>wie</i> er eine Adresse an der Relocation-Stelle eintragen soll. Architektur- und
 * formatspezifisch, deshalb ein Interface, das man mit einem {@code enum} pro Architektur implementiert.
 *
 * <h2>Die zwei Grundarten</h2>
 *
 * <ul>
 *   <li><b>Absolut:</b> die volle Adresse des Ziels eintragen, z.B. 8 Byte für einen Zeiger in {@code .data}
 *       ({@code int* p = &counter;}). ELF x86-64: {@code R_X86_64_64}, COFF: {@code IMAGE_REL_AMD64_ADDR64}.
 *   <li><b>PC-relativ:</b> den <i>Abstand</i> vom aktuellen Befehl zum Ziel eintragen. So arbeiten x86-64
 *       {@code call} und {@code jmp}: {@code call add} wird zu {@code E8 xx xx xx xx}, wobei {@code xx}
 *       der 32-Bit-Abstand ist. ELF x86-64: {@code R_X86_64_PC32} bzw. {@code R_X86_64_PLT32}, COFF: {@code
 *       IMAGE_REL_AMD64_REL32}.
 * </ul>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://gitlab.com/x86-psABIs/x86-64-ABI">System V AMD64 ABI</a>, Abschnitt "Relocation
 *       Types" (Tabelle aller ELF-x86-64-Relocations mit Rechenformel)
 *   <li><a href="https://learn.microsoft.com/en-us/windows/win32/debug/pe-format">Microsoft – PE Format</a>,
 *       Abschnitt "COFF Relocations"
 *   <li><a href="https://en.wikipedia.org/wiki/Relocation_(computing)">Wikipedia – Relocation</a>
 * </ul>
 */
public interface RelocationType {

  /** Name wie in der Spezifikation, z.B. {@code "R_X86_64_PC32"}. */
  String name();

  /** Wie viele Bytes an der Stelle überschrieben werden (meist 4 oder 8). */
  int sizeInBytes();

  /** {@code true}, wenn der Abstand zur Relocation-Stelle eingetragen wird statt der absoluten Adresse. */
  boolean isPcRelative();
}
