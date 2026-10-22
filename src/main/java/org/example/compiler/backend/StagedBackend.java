package org.example.compiler.backend;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.example.compiler.common.CompilationContext;
import org.example.compiler.common.TargetTriple;
import org.example.compiler.ir.IrFunction;
import org.example.compiler.ir.IrModule;
import org.example.compiler.object.ObjectFile;

/**
 * Backend aus den klassischen Phasen der Codeerzeugung. Die Verkettung steht schon in {@link #lower}; man
 * liefert nur die Bausteine.
 *
 * <h2>Reihenfolge und warum</h2>
 *
 * <ol>
 *   <li>{@link InstructionSelector} – IR → Maschinenbefehle mit unbegrenzt vielen <i>virtuellen</i>
 *       Registern. Die Auswahl ist so einfacher, weil man sich noch nicht um knappe Register kümmern muss.
 *   <li>{@link #preRegisterAllocationPasses()} – z.B. Befehle umsortieren (Scheduling), solange die
 *       Abhängigkeiten noch klar sind.
 *   <li>{@link RegisterAllocator} – virtuelle → echte Register; was nicht passt, kommt auf den Stack.
 *   <li>{@link FrameLowering} – erst jetzt weiß man, wie viel Stack gebraucht wird (lokale Variablen +
 *       ausgelagerte Werte + gesicherte Register). Fügt Prolog und Epilog ein.
 *   <li>{@link #postRegisterAllocationPasses()} – Feinschliff auf den echten Befehlen (Peephole).
 *   <li>{@link AsmPrinter} oder {@link ObjectWriter} – Ausgabe.
 * </ol>
 *
 * <h2>Minimalversion für den Anfang</h2>
 *
 * <p>Pass-Listen leer lassen. Als {@code RegisterAllocator} eine Variante, die jedes virtuelle Register in
 * einen eigenen Stack-Slot legt und um jeden Befehl Lade-/Speicherbefehle in zwei feste Hilfsregister
 * einfügt. Als {@code ObjectWriter} zunächst einen, der eine Exception wirft – man benutzt anfangs nur {@link
 * #emitAssembly}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/CodeGenerator.html">LLVM – Target-Independent Code Generator</a>
 *       (beschreibt genau diese Phasen)
 * </ul>
 */
public interface StagedBackend extends Backend {

  /** Beschreibung der Zielarchitektur (Datengrößen, Register, Aufrufkonvention). */
  TargetMachine targetMachine();

  InstructionSelector instructionSelector();

  /** Läuft auf virtuellen Registern, z.B. Instruktions-Scheduling. Darf leer sein. */
  List<MachinePass> preRegisterAllocationPasses();

  RegisterAllocator registerAllocator();

  FrameLowering frameLowering();

  /** Läuft auf physischen Registern, z.B. Peephole-Optimierungen. Darf leer sein. */
  List<MachinePass> postRegisterAllocationPasses();

  AsmPrinter asmPrinter();

  ObjectWriter objectWriter();

  @Override
  default boolean supports(TargetTriple triple) {
    return targetMachine().triple().equals(triple);
  }

  /** Übersetzt alle definierten Funktionen des Moduls in fertige Maschinenbefehle mit echten Registern. */
  default MachineModule lower(IrModule module, CompilationContext context) {
    List<MachineFunction> functions = new ArrayList<>();
    for (IrFunction function : module.functions()) {
      if (function.isDeclaration()) {
        continue;
      }
      MachineFunction machineFunction = instructionSelector().select(function, context);
      for (MachinePass pass : preRegisterAllocationPasses()) {
        pass.run(machineFunction, context);
      }
      registerAllocator().allocate(machineFunction, context);
      frameLowering().lowerFrame(machineFunction);
      for (MachinePass pass : postRegisterAllocationPasses()) {
        pass.run(machineFunction, context);
      }
      functions.add(machineFunction);
    }
    return new MachineModule(module.name(), targetMachine().triple(), functions, module.globals());
  }

  @Override
  default ObjectFile compile(IrModule module, CompilationContext context) {
    return objectWriter().write(lower(module, context), context);
  }

  @Override
  default void emitAssembly(IrModule module, CompilationContext context, Appendable out) throws IOException {
    asmPrinter().print(lower(module, context), out);
  }
}
