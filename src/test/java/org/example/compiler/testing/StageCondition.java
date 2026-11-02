package org.example.compiler.testing;

import java.util.Optional;

import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.commons.support.AnnotationSupport;

/**
 * Deaktiviert einen Test, dessen {@link Stage} später ist als die aktuelle Etappe.
 *
 * <p>Es zählt die {@code @Stage} der Klasse und die der Methode; ist eine von beiden später als die aktuelle
 * Etappe ({@code Stages.parse(x) > Stages.current()}), ist der Test deaktiviert, Grund
 * {@code "stage x is later than current stage M<c>"}. Ohne {@code @Stage} läuft der Test immer.
 */
public final class StageCondition implements ExecutionCondition {

  @Override
  public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
    int current = Stages.current();
    Optional<Stage> onMethod = context.getTestMethod().flatMap(m -> AnnotationSupport.findAnnotation(m, Stage.class));
    Optional<Stage> onClass = context.getTestClass().flatMap(c -> AnnotationSupport.findAnnotation(c, Stage.class));
    for(Stage stage : new Stage[] {onClass.orElse(null), onMethod.orElse(null)}) {
      if(stage != null && Stages.parse(stage.value()) > current) {
        return ConditionEvaluationResult.disabled(
            "stage " + stage.value() + " is later than current stage M" + current);
      }
    }
    return ConditionEvaluationResult.enabled("no @Stage later than current stage M" + current);
  }
}
