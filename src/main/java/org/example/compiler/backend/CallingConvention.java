package org.example.compiler.backend;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.example.compiler.backend.Register.PhysicalRegister;
import org.example.compiler.ir.IrType.FunctionType;

/**
 * Die Aufrufkonvention: die Regeln, wie Argumente und Rückgabewerte zwischen Funktionen übergeben werden.
 * Teil des ABI ("Application Binary Interface").
 *
 * <p><b>Warum so wichtig?</b> Das eigene Programm ruft Funktionen auf, die ein anderer Compiler übersetzt
 * hat ({@code printf} aus der C-Bibliothek, Windows-API). Das klappt nur, wenn beide Seiten dieselben Regeln
 * benutzen. Hält man sie nicht ein, kommen falsche Werte an oder das Programm stürzt ab.
 *
 * <h2>Die zwei wichtigen Konventionen für x86-64</h2>
 *
 * <pre>
 *                        Linux/macOS (System V)          Windows x64
 * Ganzzahl-Argumente     rdi, rsi, rdx, rcx, r8, r9      rcx, rdx, r8, r9
 * Gleitkomma-Argumente   xmm0 – xmm7                     xmm0 – xmm3
 * weitere Argumente      auf dem Stack                   auf dem Stack
 * Rückgabewert           rax (bzw. xmm0)                 rax (bzw. xmm0)
 * Besonderheit           –                               32 Byte "Shadow Space" auf dem
 *                                                        Stack, den der Aufrufer reserviert
 * </pre>
 *
 * <p>Für beide gilt: Der Stack Pointer muss beim {@code call}-Befehl durch 16 teilbar sein. Ein häufiger
 * Fehler, der sich erst zeigt, wenn eine Bibliotheksfunktion SSE-Befehle benutzt und abstürzt.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Der {@link InstructionSelector} benutzt diese Klasse an zwei Stellen: Am Funktionsanfang kopiert er die
 * Argumente aus den hier genannten Orten in virtuelle Register; bei einem {@code call} kopiert er die
 * Argumente dorthin und den Rückgabewert danach aus {@link #returnLocation} heraus.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://learn.microsoft.com/en-us/cpp/build/x64-calling-convention">Microsoft – x64 calling
 *       convention</a>
 *   <li><a href="https://gitlab.com/x86-psABIs/x86-64-ABI">System V AMD64 ABI</a> (Kapitel "Function Calling
 *       Sequence")
 *   <li><a href="https://en.wikipedia.org/wiki/X86_calling_conventions">Wikipedia – x86 calling
 *       conventions</a>
 *   <li><a href="https://en.wikipedia.org/wiki/Application_binary_interface">Wikipedia – Application binary
 *       interface</a>
 * </ul>
 */
public interface CallingConvention {

  /** Wo jedes Argument übergeben wird, in Parameterreihenfolge. */
  List<Location> argumentLocations(FunctionType type);

  /** Wo der Rückgabewert steht; leer bei {@code void}-Funktionen. */
  Optional<Location> returnLocation(FunctionType type);

  /**
   * Register, die ein aufgerufene Funktion beliebig überschreiben darf ("caller-saved"). Werte, die nach
   * einem {@code call} noch gebraucht werden, dürfen nicht in diesen Registern liegen – oder der Aufrufer
   * muss sie vorher sichern.
   */
  Set<PhysicalRegister> callerSaved();

  /** Ort eines Arguments oder Rückgabewerts. */
  sealed interface Location {

    /** Der Wert steht in einem Register, z.B. das erste Argument in {@code rcx} (Windows). */
    record InRegister(PhysicalRegister register) implements Location {}

    /**
     * Der Wert liegt auf dem Stack.
     *
     * @param offset Abstand vom Stack Pointer zum Zeitpunkt des {@code call}-Befehls, in Bytes
     * @param size Größe in Bytes
     */
    record OnStack(long offset, long size) implements Location {}
  }
}
