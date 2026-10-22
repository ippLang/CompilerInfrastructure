package org.example.compiler.ir;

import org.example.compiler.common.TargetTriple;

/**
 * Einstiegspunkt der IR-Implementierung: erzeugt neue Module und Builder.
 *
 * <p>Wozu ein eigenes Interface? Die Frontends sollen nur gegen die IR-Interfaces programmieren, nicht gegen
 * konkrete Klassen. Über die Factory bekommen sie trotzdem Objekte, ohne die Implementierung zu kennen.
 * Austauschen kann man sie z.B. gegen eine Variante, die beim Erzeugen zusätzliche Prüfungen macht.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Eine Klasse mit zwei Methoden, die {@code new SimpleModule(...)} bzw. {@code new SimpleBuilder()}
 * zurückgeben.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Suchbegriffe: "abstract factory pattern", "dependency injection"
 * </ul>
 */
public interface IrFactory {

  IrModule createModule(String name, TargetTriple target);

  IrBuilder createBuilder();
}
