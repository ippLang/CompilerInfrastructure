package org.example.compiler.backend;

/**
 * Ein Register in der Maschinen-IR – entweder virtuell (vor der Registerzuteilung) oder physisch (echtes
 * CPU-Register).
 *
 * <p><b>Register</b> sind winzige, extrem schnelle Speicherplätze direkt in der CPU. Fast alle Rechenbefehle
 * arbeiten nur mit Registern. x86-64 hat 16 Allzweckregister à 64 Bit: {@code rax, rbx, rcx, rdx, rsi, rdi,
 * rbp, rsp, r8 ... r15}. Die unteren 32 Bit heißen {@code eax, ebx, ...}.
 *
 * <p><b>Warum virtuelle Register?</b> Die Instruktionsauswahl soll sich nicht darum kümmern, dass Register
 * knapp sind. Sie benutzt einfach für jeden Wert ein neues virtuelles Register ({@code v1, v2, ...}). Erst der
 * {@link RegisterAllocator} bildet sie auf die echten ab.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://wiki.osdev.org/CPU_Registers_x86-64">OSDev Wiki – CPU Registers x86-64</a>
 *   <li><a href="https://wiki.osdev.org/X86-64_Instruction_Encoding">OSDev Wiki – X86-64 Instruction
 *       Encoding</a> (Registernummern für die Kodierung)
 * </ul>
 */
public sealed interface Register {

  /**
   * Ein Platzhalter-Register; davon gibt es beliebig viele. Die {@link RegisterClass} sagt, welche Art
   * physischen Registers es später werden muss (z.B. Ganzzahl- oder Gleitkommaregister).
   */
  record VirtualRegister(int id, RegisterClass registerClass) implements Register {}

  /**
   * Ein echtes Register der CPU.
   *
   * @param name Name in Assembler-Syntax, z.B. {@code "rax"}
   * @param encoding Nummer des Registers im Maschinencode; bei x86-64: rax=0, rcx=1, rdx=2, rbx=3, rsp=4,
   *     rbp=5, rsi=6, rdi=7, r8=8 ... r15=15
   */
  record PhysicalRegister(String name, int encoding) implements Register {}
}
