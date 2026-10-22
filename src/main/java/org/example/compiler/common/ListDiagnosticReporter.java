package org.example.compiler.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ListDiagnosticReporter implements DiagnosticReporter {

  private final List<Diagnostic> diagnostics = new ArrayList<>();
  private int errorCount = 0;
  private int warningCount = 0;
  private int infoCount = 0;
  @Override
	public void  report(Diagnostic diagnostic) {
    diagnostics.add(diagnostic);
    switch (diagnostic.severity()){
      case ERROR->
        errorCount++;
      case WARNING->
        warningCount++;
      case INFO ->
        infoCount++;
    }
	}
  @Override
  public boolean hasErrors() {
    return errorCount > 0;
  }
  @Override
  public boolean hasWarnings() {
    return warningCount > 0;
  }
  @Override
  public boolean hasInfos() {
    return infoCount > 0;
  }
  @Override
  public List<Diagnostic> diagnostics() {
    return Collections.unmodifiableList(diagnostics);
  }
}
