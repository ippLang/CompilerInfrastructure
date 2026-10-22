package org.example.compiler.backend;

import org.example.compiler.common.CompilationContext;
import org.example.compiler.ir.IrFunction;

/**
 * Erste Phase des Backends: ersetzt IR-Instruktionen durch Maschinenbefehle auf virtuellen Registern.
 *
 * <h2>Einfachster Ansatz: Makro-Expansion</h2>
 *
 * <p>Jede IR-Instruktion wird stur durch eine feste Befehlsfolge ersetzt. Jeder IR-Wert bekommt ein eigenes
 * virtuelles Register ({@code Map<Value, VirtualRegister>}). Für x86-64:
 *
 * <pre>
 * IR                                x86-64 (virtuelle Register)
 * --------------------------------  ----------------------------------------------
 * %c = add i32 %a, %b               mov  vc, va
 *                                   add  vc, vb
 *
 * %c = sdiv i32 %a, %b              mov  eax, va       ; idiv braucht feste Register
 *                                   cdq                ; Vorzeichen nach edx erweitern
 *                                   idiv vb
 *                                   mov  vc, eax
 *
 * %c = icmp slt i32 %a, %b          cmp   va, vb
 *                                   setl  vc8          ; 1 Byte: 1 wenn kleiner
 *                                   movzx vc, vc8
 *
 * br i1 %c, label %t, label %f      cmp vc, 0
 *                                   jne .t
 *                                   jmp .f
 *
 * %v = load i32, ptr %p             mov vv, [vp]
 * store i32 %v, ptr %p              mov [vp], vv
 * %x = alloca i32                   (kein Befehl: Stack-Objekt anlegen, FrameIndex merken)
 *
 * %r = call i32 &#64;f(i32 %a)          mov edi, va        ; Argument laut CallingConvention
 *                                   call f
 *                                   mov vr, eax        ; Rückgabewert laut CallingConvention
 *
 * ret i32 %v                        mov eax, vv
 *                                   ret                ; Epilog fügt später das FrameLowering ein
 * </pre>
 *
 * <p>Zusätzlich muss diese Phase:
 *
 * <ul>
 *   <li>am Funktionsanfang die Argumente aus den Registern der {@link CallingConvention} in virtuelle
 *       Register kopieren,
 *   <li><b>Phi-Knoten auflösen:</b> für {@code %x = phi [%a, %bb1], [%b, %bb2]} am Ende von {@code bb1} ein
 *       {@code mov vx, va} und am Ende von {@code bb2} ein {@code mov vx, vb} einfügen (jeweils vor dem
 *       Sprung).
 * </ul>
 *
 * <h2>Bessere Ansätze (später)</h2>
 *
 * <p>Makro-Expansion erzeugt viele überflüssige {@code mov}s. Bessere Selektoren betrachten mehrere
 * IR-Befehle zusammen und decken sie mit möglichst wenigen Maschinenbefehlen ab ("tiling"), z.B. wird {@code
 * load} von {@code getelementptr} zu einem einzigen {@code mov eax, [rbx + rcx*4]}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Instruction_selection">Wikipedia – Instruction selection</a>
 *   <li>Andrew Appel, "Modern Compiler Implementation in Java", Kapitel 9 "Instruction Selection" (Maximal
 *       Munch, Tree Tiling)
 *   <li><a href="https://llvm.org/docs/CodeGenerator.html">LLVM – Code Generator</a>, Abschnitt "Instruction
 *       Selection" (SelectionDAG) und <a href="https://llvm.org/docs/GlobalISel/index.html">GlobalISel</a>
 *   <li>Im <a href="https://godbolt.org">Compiler Explorer</a> mit {@code -O0} sieht man Clangs eigene, sehr
 *       direkte Übersetzung – gute Vorlage für die Makro-Expansion
 *   <li>Suchbegriffe: "macro expansion instruction selection", "phi elimination", "critical edge"
 * </ul>
 */
public interface InstructionSelector {

  MachineFunction select(IrFunction function, CompilationContext context);
}
