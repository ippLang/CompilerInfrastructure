package org.example.compiler.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

/** Prüft das Lesen und Vergleichen von Etappen ({@link Stages}). */
public class StagesTest {

  @Test
  void parsesStages() {
    assertEquals(0, Stages.parse("M0"));
    assertEquals(12, Stages.parse("M12"));
  }

  @Test
  void rejectsOtherText() {
    assertThrows(IllegalArgumentException.class, () -> Stages.parse("M13"));
    assertThrows(IllegalArgumentException.class, () -> Stages.parse("m1"));
  }

  @Test
  void readsStageFromHeaderComment() {
    assertEquals(4, Stages.ofFile(List.of("// Feature: casts (spec 4.1)", "// stage: M4", "", "fn f() {}")));
  }

  @Test
  void rejectsMissingStage() {
    assertThrows(IllegalStateException.class, () -> Stages.ofFile(List.of("// Feature: x", "fn f() {}")));
  }

  @Test
  void ignoresStageBelowCode() {
    assertThrows(IllegalStateException.class, () -> Stages.ofFile(List.of("fn f() {}", "// stage: M4")));
  }

  @Test
  void rejectsTwoStages() {
    assertThrows(IllegalStateException.class, () -> Stages.ofFile(List.of("// stage: M4", "// stage: M5")));
  }
}
