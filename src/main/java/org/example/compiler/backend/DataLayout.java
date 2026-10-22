package org.example.compiler.backend;

import java.nio.ByteOrder;
import org.example.compiler.ir.IrType;
import org.example.compiler.ir.IrType.StructType;

/**
 * Wie Daten auf der Zielplattform im Speicher liegen: Größen, Ausrichtung und Byte-Reihenfolge.
 *
 * <h2>Begriffe</h2>
 *
 * <ul>
 *   <li><b>Größe:</b> {@code i32} = 4 Byte, {@code ptr} = 8 Byte auf 64-Bit-Systemen, {@code [10 x i32]} = 40
 *       Byte.
 *   <li><b>Ausrichtung ("alignment"):</b> Viele Werte müssen an Adressen liegen, die ein Vielfaches ihrer
 *       Größe sind – ein {@code i32} an einer durch 4 teilbaren Adresse. Falsch ausgerichtete Zugriffe sind
 *       langsam oder stürzen auf manchen CPUs ab.
 *   <li><b>Padding:</b> Wegen der Ausrichtung entstehen in Structs Lücken: {@code struct { i8 c; i32 i; }}
 *       ist nicht 5, sondern 8 Byte groß – nach {@code c} kommen 3 Füllbytes, damit {@code i} bei Offset 4
 *       liegt. Ein Struct ist so ausgerichtet wie sein größtes Feld, und seine Größe wird auf ein Vielfaches
 *       davon aufgerundet.
 *   <li><b>Byte-Reihenfolge ("endianness"):</b> x86 und ARM speichern das niederwertigste Byte zuerst
 *       ("little endian"): die Zahl {@code 0x12345678} liegt als {@code 78 56 34 12} im Speicher.
 * </ul>
 *
 * <p>Wird gebraucht von: {@code alloca} (wie viel Stack?), {@code getelementptr} (welcher Offset?), {@code
 * load}/{@code store} (wie viele Bytes?), globale Variablen (wie viele Bytes in {@code .data}?).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Data_structure_alignment">Wikipedia – Data structure
 *       alignment</a> (mit Rechenbeispielen für Struct-Padding)
 *   <li><a href="https://en.wikipedia.org/wiki/Endianness">Wikipedia – Endianness</a>
 *   <li><a href="https://llvm.org/docs/LangRef.html#data-layout">LangRef – Data Layout</a>
 * </ul>
 */
public interface DataLayout {

  ByteOrder byteOrder();

  /** 8 auf 64-Bit-Systemen, 4 auf 32-Bit-Systemen. */
  int pointerSizeInBytes();

  /** Größe in Bytes, inklusive Padding bei Structs. {@code i1} belegt 1 Byte. */
  long sizeOf(IrType type);

  /** Erforderliche Ausrichtung in Bytes (immer eine Zweierpotenz). */
  long alignmentOf(IrType type);

  /** Abstand des Felds {@code fieldIndex} vom Anfang des Structs in Bytes. */
  long offsetOf(StructType type, int fieldIndex);
}
