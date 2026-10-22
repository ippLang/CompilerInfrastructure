package org.example.compiler.backend;

import org.example.compiler.common.CompilationContext;

/**
 * Registerzuteilung: ersetzt alle virtuellen Register durch echte CPU-Register. Gilt als schwierigste und
 * wichtigste Phase des Backends für schnellen Code.
 *
 * <h2>Das Problem</h2>
 *
 * <p>Es gibt hunderte virtuelle Register, aber nur ~14 freie echte. Zwei virtuelle Register dürfen dasselbe
 * echte Register bekommen, wenn sie nie gleichzeitig "lebendig" sind. Ein Wert ist <b>lebendig</b> von
 * seiner Definition bis zu seiner letzten Verwendung. Reichen die Register trotzdem nicht, wird ein Wert
 * auf den Stack ausgelagert ("spilling"): nach der Definition speichern, vor jeder Verwendung laden.
 *
 * <h2>Drei Stufen der Umsetzung</h2>
 *
 * <ol>
 *   <li><b>"Alles auf den Stack"</b> (für den Anfang): jedes virtuelle Register bekommt einen Stack-Slot.
 *       Vor jedem Befehl werden die gelesenen Werte in feste Hilfsregister (z.B. {@code r10}, {@code r11})
 *       geladen, danach das Ergebnis zurückgespeichert. Langsam, aber in einer Stunde gebaut und immer
 *       korrekt.
 *   <li><b>Linear Scan</b>: Lebensintervalle aller Werte berechnen, nach Startpunkt sortieren, der Reihe nach
 *       freie Register vergeben; wenn keins frei ist, das Intervall mit dem spätesten Ende auslagern. Gutes
 *       Verhältnis von Aufwand zu Ergebnis.
 *   <li><b>Graphfärbung</b>: Interferenzgraph bauen (Kante = gleichzeitig lebendig) und mit k Farben (=
 *       Registern) färben. Beste Ergebnisse, aufwendig.
 * </ol>
 *
 * <p>Zu beachten: Über {@code call}-Befehle hinweg lebendige Werte dürfen nicht in caller-saved Registern
 * liegen ({@link CallingConvention#callerSaved()}); benutzte callee-saved Register muss das {@link
 * FrameLowering} sichern.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Register_allocation">Wikipedia – Register allocation</a>
 *   <li><a href="https://en.wikipedia.org/wiki/Live-variable_analysis">Wikipedia – Live-variable analysis</a>
 *       (Voraussetzung für Linear Scan und Graphfärbung)
 *   <li>Paper: Poletto, Sarkar, "Linear Scan Register Allocation" (1999) – kurz und gut verständlich
 *   <li>Andrew Appel, "Modern Compiler Implementation in Java", Kapitel 10 "Liveness Analysis" und 11
 *       "Register Allocation" (Graphfärbung nach Chaitin/Briggs)
 *   <li>Suchbegriffe: "live intervals", "interference graph", "spill code", "register coalescing"
 * </ul>
 */
public interface RegisterAllocator {

  void allocate(MachineFunction function, CompilationContext context);
}
