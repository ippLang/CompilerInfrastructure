package org.example.compiler.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Prüft das Lesen und Vergleichen von Etappen ({@link Stages}) und die Bedingung {@link StageCondition}. */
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

  @Test
  void rejectsLeadingZeroAndSpaces() {
    assertThrows(IllegalArgumentException.class, () -> Stages.parse("M01"));
    assertThrows(IllegalArgumentException.class, () -> Stages.parse(" M1"));
    assertThrows(IllegalArgumentException.class, () -> Stages.parse("M1 "));
  }

  @Test
  void rejectsInvalidStageInFile() {
    assertThrows(IllegalStateException.class, () -> Stages.ofFile(List.of("// stage: X")));
    assertThrows(IllegalStateException.class, () -> Stages.ofFile(List.of("// stage: M13")));
  }

  @Test
  void acceptsStageAfterLeadingBlankLines() {
    assertEquals(4, Stages.ofFile(List.of("", "  ", "// Feature: x", "", "  // stage: M4", "fn f() {}")));
  }

  @Test
  void currentStageIsReadable() {
    assertTrue(Stages.current() >= 0 && Stages.current() <= 12);
  }

  // -----------------------------------------------------------------------------------------------
  // StageCondition (ohne zusätzliche Abhängigkeit: ein Proxy ersetzt den ExtensionContext)
  // -----------------------------------------------------------------------------------------------

  private static class NoStage {
    void method() { }
  }

  @Stage("M0")
  private static class EarlyClass {
    void method() { }
  }

  @Stage("M12")
  private static class LateClass {
    void method() { }
  }

  private static class LateMethod {
    @Stage("M12")
    void method() { }
  }

  private static boolean disabled(Class<?> type) throws NoSuchMethodException {
    Method method = type.getDeclaredMethod("method");
    ExtensionContext context = (ExtensionContext) Proxy.newProxyInstance(
        StagesTest.class.getClassLoader(), new Class<?>[] {ExtensionContext.class}, (proxy, m, args) -> {
          return switch(m.getName()) {
            case "getTestClass" -> Optional.of(type);
            case "getTestMethod" -> Optional.of(method);
            default -> throw new UnsupportedOperationException(m.getName());
          };
        });
    return new StageCondition().evaluateExecutionCondition(context).isDisabled();
  }

  @Test
  void conditionRunsTestsWithoutStage() throws NoSuchMethodException {
    assertFalse(disabled(NoStage.class));
  }

  @Test
  void conditionRunsTestsOfAnEarlyStage() throws NoSuchMethodException {
    assertFalse(disabled(EarlyClass.class));
  }

  @Test
  void conditionDisablesLaterStageOnClass() throws NoSuchMethodException {
    Assumptions.assumeTrue(Stages.current() < 12);
    assertTrue(disabled(LateClass.class));
  }

  @Test
  void conditionDisablesLaterStageOnMethod() throws NoSuchMethodException {
    Assumptions.assumeTrue(Stages.current() < 12);
    assertTrue(disabled(LateMethod.class));
  }
}
