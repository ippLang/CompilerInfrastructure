package org.example.compiler.testing;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Gibt einer Testklasse oder Testmethode eine Etappe, z.B. {@code @Stage("M1")} (Entwurf 5, <i>Etappe eines
 * Java-Tests</i>). Ist die Etappe später als die aktuelle Etappe, ist der Test deaktiviert
 * ({@link StageCondition}). Ein Test ohne {@code @Stage} läuft immer.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@ExtendWith(StageCondition.class)
public @interface Stage {

  /** Die Etappe, {@code "M0"} bis {@code "M12"}. */
  String value();
}
