package org.example.compiler.backend;

import java.util.List;
import java.util.Set;
import org.example.compiler.backend.Register.PhysicalRegister;
import org.example.compiler.ir.IrType;

/**
 * Der Registersatz der Architektur und welche Register Sonderaufgaben haben.
 *
 * <h2>Begriffe</h2>
 *
 * <ul>
 *   <li><b>Stack Pointer</b> ({@code rsp}): zeigt immer auf das obere Ende des Stacks; {@code push}, {@code
 *       pop}, {@code call} und {@code ret} verändern ihn.
 *   <li><b>Frame Pointer</b> ({@code rbp}): zeigt auf den Anfang des Stack-Frames der aktuellen Funktion.
 *       Lokale Variablen adressiert man relativ dazu ({@code [rbp - 8]}), weil er sich – anders als {@code
 *       rsp} – innerhalb der Funktion nicht bewegt.
 *   <li><b>Callee-saved</b> ("vom Aufgerufenen zu sichern"): Will eine Funktion so ein Register benutzen,
 *       muss sie den alten Inhalt am Anfang sichern und am Ende wiederherstellen. Der Aufrufer verlässt sich
 *       darauf, dass sie unverändert bleiben.
 *       <ul>
 *         <li>Linux (System V): {@code rbx, rbp, r12, r13, r14, r15}
 *         <li>Windows x64: {@code rbx, rbp, rdi, rsi, r12–r15, xmm6–xmm15}
 *       </ul>
 *   <li><b>Reserviert:</b> Register, die der Allokator nie vergeben darf, mindestens {@code rsp} und – wenn
 *       als Frame Pointer benutzt – {@code rbp}.
 * </ul>
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://learn.microsoft.com/en-us/cpp/build/x64-calling-convention">Microsoft – x64 calling
 *       convention</a> (Abschnitt "Callee/Caller saved registers")
 *   <li><a href="https://gitlab.com/x86-psABIs/x86-64-ABI">System V AMD64 ABI</a> (Linux)
 *   <li><a href="https://en.wikipedia.org/wiki/X86_calling_conventions">Wikipedia – x86 calling
 *       conventions</a> (Übersichtstabellen)
 * </ul>
 */
public interface RegisterInfo {

  List<RegisterClass> registerClasses();

  /** In welche Registerklasse ein Wert dieses IR-Typs gehört ({@code i32} → GPR, {@code double} → XMM). */
  RegisterClass registerClassFor(IrType type);

  PhysicalRegister stackPointer();

  PhysicalRegister framePointer();

  /** Register, die eine Funktion vor Benutzung sichern und danach wiederherstellen muss. */
  Set<PhysicalRegister> calleeSaved();

  /** Register, die der Allokator nie vergeben darf. */
  Set<PhysicalRegister> reserved();
}
