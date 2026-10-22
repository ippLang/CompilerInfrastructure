package org.example.compiler.backend;

import java.util.List;
import org.example.compiler.backend.Register.VirtualRegister;
import org.example.compiler.ir.IrFunction;

/**
 * Eine Funktion in Maschinen-IR: entsteht durch den {@link InstructionSelector} aus einer {@link
 * IrFunction} und wird von den weiteren Backend-Phasen Schritt für Schritt umgebaut, bis sie nur noch echte
 * Register und konkrete Stack-Adressen enthält.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/CodeGenerator.html">LLVM – Code Generator</a>, Abschnitt "The
 *       MachineFunction class"
 * </ul>
 */
public interface MachineFunction {

  /** Symbolname der Funktion, z.B. {@code "main"}. */
  String name();

  /** Die IR-Funktion, aus der diese Funktion entstanden ist. */
  IrFunction source();

  /** Blöcke in Ausgabe-Reihenfolge; der erste ist der Einsprungpunkt. */
  List<MachineBasicBlock> blocks();

  FrameInfo frameInfo();

  /** Erzeugt ein neues, noch unbenutztes virtuelles Register ({@code v1}, {@code v2}, ...). */
  VirtualRegister createVirtualRegister(RegisterClass registerClass);
}
