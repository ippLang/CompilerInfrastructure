package org.example.compiler.backend;

import java.util.List;
import org.example.compiler.backend.Register.PhysicalRegister;

/**
 * Eine Gruppe gleichartiger Register, die füreinander einspringen können.
 *
 * <p>Beispiele für x86-64:
 *
 * <ul>
 *   <li>{@code GPR64} – 64-Bit-Ganzzahlregister {@code rax ... r15} (für {@code i64} und {@code ptr})
 *   <li>{@code GPR32} – dieselben Register in 32-Bit-Breite {@code eax ... r15d} (für {@code i32})
 *   <li>{@code XMM} – Gleitkommaregister {@code xmm0 ... xmm15} (für {@code float}/{@code double})
 * </ul>
 *
 * <p>Ein virtuelles Register für einen {@code double}-Wert darf nur ein Register aus {@code XMM} bekommen,
 * nie {@code rax}.
 *
 * <p><b>Vereinfachung:</b> In Wirklichkeit ist {@code eax} die untere Hälfte von {@code rax} – es ist
 * dasselbe physische Register. Am einfachsten modelliert man nur 64-Bit-Register und entscheidet erst im
 * {@link AsmPrinter} anhand der Operandengröße, ob {@code rax} oder {@code eax} ausgegeben wird.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Wie LLVM die x86-Register beschreibt: <a
 *       href="https://github.com/llvm/llvm-project/blob/main/llvm/lib/Target/X86/X86RegisterInfo.td">X86RegisterInfo.td</a>
 *   <li>Suchbegriffe: "register class", "sub-register x86 eax rax"
 * </ul>
 */
public interface RegisterClass {

  /** Name für Debug-Ausgaben, z.B. {@code "GPR64"}. */
  String name();

  int sizeInBits();

  /** Register in der Reihenfolge, in der der Allokator sie bevorzugt vergeben soll. */
  List<PhysicalRegister> registers();

  default boolean contains(PhysicalRegister register) {
    return registers().contains(register);
  }
}
