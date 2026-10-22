package org.example.compiler.backend;

/**
 * Verwaltet den Stack-Frame einer Funktion: den Speicherbereich auf dem Stack, den sie für lokale
 * Variablen, ausgelagerte Register ("Spill-Slots") und gesicherte Register braucht.
 *
 * <h2>Aufbau eines Stack-Frames auf x86-64</h2>
 *
 * <pre>
 *  höhere Adressen
 *  ┌──────────────────────────┐
 *  │ Argumente 7, 8, ...      │  vom Aufrufer abgelegt (nur wenn Register nicht reichen)
 *  ├──────────────────────────┤
 *  │ Rücksprungadresse        │  vom call-Befehl abgelegt
 *  ├──────────────────────────┤
 *  │ alter rbp                │  ← rbp zeigt hierher (vom Prolog gesichert)
 *  ├──────────────────────────┤
 *  │ lokale Variable x        │  [rbp - 4]
 *  │ lokale Variable y        │  [rbp - 8]
 *  │ Spill-Slot               │  [rbp - 16]
 *  │ gesichertes rbx          │  [rbp - 24]
 *  └──────────────────────────┘  ← rsp (Ende des Frames, durch 16 teilbar)
 *  niedrigere Adressen            Der Stack wächst nach unten!
 * </pre>
 *
 * <p>Ablauf: Instruktionsauswahl und Registerallokator legen Objekte mit {@link #createStackObject} an und
 * verwenden {@link MachineOperand.FrameIndex} als Platzhalter. Das {@link FrameLowering} vergibt danach
 * die Offsets und berechnet die Gesamtgröße.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://eli.thegreenplace.net/2011/09/06/stack-frame-layout-on-x86-64">Eli Bendersky –
 *       Stack frame layout on x86-64</a> (sehr anschaulich)
 *   <li><a href="https://en.wikipedia.org/wiki/Call_stack">Wikipedia – Call stack</a>
 *   <li>Andrew Appel, "Modern Compiler Implementation in Java", Kapitel 6 "Activation Records"
 * </ul>
 */
public interface FrameInfo {

  /**
   * Reserviert ein Stack-Objekt (z.B. für ein {@code alloca} oder einen Spill-Slot).
   *
   * @return Frame-Index, verwendbar in {@link MachineOperand.FrameIndex}
   */
  int createStackObject(long size, long alignment);

  long size(int frameIndex);

  long alignment(int frameIndex);

  /** Abstand zum Frame Pointer (meist negativ); erst nach dem Frame-Lowering gültig. */
  long offset(int frameIndex);

  void setOffset(int frameIndex, long offset);

  /** Gesamtgröße des Frames in Bytes; erst nach dem Frame-Lowering gültig. */
  long stackSize();
}
