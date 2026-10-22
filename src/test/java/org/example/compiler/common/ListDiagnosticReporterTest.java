package org.example.compiler.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.example.compiler.common.Diagnostic.Severity;
import org.junit.jupiter.api.Test;

public class ListDiagnosticReporterTest {
	@Test
  public void reportWithErrors() {
    ListDiagnosticReporter reporter = new ListDiagnosticReporter();

    SourceFile file = new FileSource(Path.of("test.ipp"),"i32 x = 1;\ni32 x = 2;");
    SourceSpan span = new SourceSpan(file, 15,16,2,5);

    reporter.report(new Diagnostic(Severity.ERROR,"x was previously Declared", span));

    assertTrue(reporter.hasErrors());
    assertFalse(reporter.hasWarnings());
    assertFalse(reporter.hasInfos());

    assertEquals(1, reporter.diagnostics().size());
    assertEquals(1, reporter.diagnostics(Severity.ERROR).size());

    assertEquals(0, reporter.diagnostics(Severity.WARNING).size());
    assertEquals(0, reporter.diagnostics(Severity.INFO).size());
  }

  @Test
  public void reportWithWarnings() {
    ListDiagnosticReporter reporter = new ListDiagnosticReporter();

    SourceFile file = new FileSource(Path.of("test.ipp"), "fn main() {\n  i32 unused = 5;\n}");
    SourceSpan span = new SourceSpan(file, 18, 24, 2, 7);

    reporter.report(new Diagnostic(Severity.WARNING, "variable 'unused' is declared but never used", span));

    assertFalse(reporter.hasErrors());
    assertTrue(reporter.hasWarnings());
    assertFalse(reporter.hasInfos());

    assertEquals(1, reporter.diagnostics().size());
    assertEquals(1, reporter.diagnostics(Severity.WARNING).size());

    assertEquals(0, reporter.diagnostics(Severity.ERROR).size());
    assertEquals(0, reporter.diagnostics(Severity.INFO).size());
  }

  @Test
  public void reportWithInfos() {
    ListDiagnosticReporter reporter = new ListDiagnosticReporter();

    SourceFile file = new FileSource(Path.of("test.ipp"), "i32 MyValue = 1;");
    SourceSpan span = new SourceSpan(file, 4, 11, 1, 5);

    reporter.report(new Diagnostic(
        Severity.INFO, "variable 'MyValue' should start with a lowercase letter, e.g. 'myValue'", span));

    assertFalse(reporter.hasErrors());
    assertFalse(reporter.hasWarnings());
    assertTrue(reporter.hasInfos());

    assertEquals(1, reporter.diagnostics().size());
    assertEquals(1, reporter.diagnostics(Severity.INFO).size());

    assertEquals(0, reporter.diagnostics(Severity.ERROR).size());
    assertEquals(0, reporter.diagnostics(Severity.WARNING).size());
  }
}
