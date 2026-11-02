package org.example.compiler.frontend.ipp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.example.compiler.common.CompilationContext;
import org.example.compiler.common.CompilerOptions;
import org.example.compiler.common.Diagnostic;
import org.example.compiler.common.Diagnostic.Severity;
import org.example.compiler.common.DiagnosticReporter;
import org.example.compiler.common.FileSource;
import org.example.compiler.common.ListDiagnosticReporter;
import org.example.compiler.common.TargetTriple;
import org.example.compiler.frontend.ListTokenStream;
import org.example.compiler.frontend.Token;
import org.example.compiler.frontend.TokenStream;
import org.example.compiler.frontend.ipp.ast.Program;
import org.example.compiler.testing.Stages;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.function.Executable;

/**
 * Führt jede {@code .ipp}-Datei unter {@code src/test/resources/ipp} durch das i++-Frontend.
 *
 * <ul>
 *   <li>{@code valid/*.ipp}: ein Test je Phase (Lexer, Präprozessor, Parser, Analyzer); keine Phase darf einen
 *       Fehler melden.
 *   <li>{@code invalid/<phase>/*.ipp}: die früheren Phasen müssen gelingen, die genannte Phase muss genau auf
 *       den Zeilen Fehler melden, die mit {@code // expect-error} markiert sind (die Markierung gilt für die
 *       nächste Zeile).
 * </ul>
 *
 * <p>Etappen (Entwurf 5, <i>Etappe einer Testdatei</i>): Jede Datei nennt im Kopfkommentar ihre Etappe
 * ({@code // stage: M<n>}). Die Lexer-Phase läuft für jede Datei, wenn die aktuelle Etappe M1 oder später ist,
 * die Präprozessor-Phase, wenn sie M2 oder später ist. Sonst, und in Parser und Analyzer immer, wird eine Datei
 * übersprungen, deren Etappe später ist als die aktuelle Etappe. Die Etappe wird vor jeder Phase gelesen, damit
 * eine fehlende Kennzeichnung auch in übersprungenen Phasen auffällt.
 *
 * <p>Eine Phase, die noch {@code UnsupportedOperationException("TODO: …")} wirft, lässt ihre Tests
 * übersprungen statt fehlgeschlagen sein. Siehe {@code src/test/resources/ipp/README.md}.
 */
public class IppSourceFileTest {

  private static final String EXPECT_ERROR = "// expect-error";
  private static final String EXPECT_WARNING = "// expect-warning";

  /**
   * {@code @Timeout} on the class would only limit the factory methods, not the dynamic tests they create.
   * Each dynamic test therefore runs through {@link #withTimeout}, so an endless loop in a phase fails the test
   * instead of hanging the whole run.
   */
  private static final Duration TIMEOUT = Duration.ofSeconds(5);

  /**
   * Ziel für den Präprozessor in jedem Test (Entwurf 4.1, Zeile <i>Ziel der Phasen-Tests</i>): {@code Target} =
   * {@code win}, {@code Arch} = {@code x86_64} (Spec 16.2). So wählt {@code #switch-start Target} auf jedem
   * Rechner denselben Zweig. Die Testdateien sind für dieses Ziel geschrieben.
   */
  private static final TargetTriple TARGET = TargetTriple.parse("x86_64-pc-windows-msvc");

  private enum Phase { LEXER, PREPROCESSOR, PARSER, ANALYZER }

  @TestFactory
  public Stream<DynamicNode> validPrograms() throws IOException {
    return ippFiles(resourceRoot().resolve("valid")).map(file ->
        DynamicContainer.dynamicContainer(
            "valid/" + file.getFileName(),
            Stream.of(Phase.values()).map(phase ->
                DynamicTest.dynamicTest(phase.name().toLowerCase(), withTimeout(() -> assertValid(file, phase))))));
  }

  @TestFactory
  public Stream<DynamicNode> invalidPrograms() throws IOException {
    Path invalidRoot = resourceRoot().resolve("invalid");
    return Stream.of(Phase.values()).map(phase -> {
      Path folder = invalidRoot.resolve(phase.name().toLowerCase());
      return DynamicContainer.dynamicContainer(
          "invalid/" + phase.name().toLowerCase(),
          ippFiles(folder).map(file ->
              DynamicTest.dynamicTest(file.getFileName().toString(), withTimeout(() -> assertInvalid(file, phase)))));
    });
  }

  private static Executable withTimeout(Executable test) {
    return () -> assertTimeoutPreemptively(TIMEOUT, test, "did not finish within " + TIMEOUT.toSeconds()
        + " s – endless loop?");
  }

  // ---------------------------------------------------------------------------------------------
  // Assertions
  // ---------------------------------------------------------------------------------------------

  private static void assertValid(Path file, Phase phase) throws IOException {
    skipIfStageIsLater(file, phase);
    ListDiagnosticReporter diagnostics = runUntil(file, phase);
    assertNoErrors(diagnostics, file, phase);
  }

  private static void assertInvalid(Path file, Phase phase) throws IOException {
    List<String> lines = Files.readAllLines(file);
    skipIfStageIsLater(lines, phase);
    Set<Integer> expectedErrors = markedLines(lines, EXPECT_ERROR);
    Set<Integer> expectedWarnings = markedLines(lines, EXPECT_WARNING);
    assertFalse(expectedErrors.isEmpty() && expectedWarnings.isEmpty(),
        file.getFileName() + " has no // expect-error or // expect-warning marker");

    ListDiagnosticReporter diagnostics = runUntil(file, phase);

    Set<Integer> actualErrors = linesOf(diagnostics, Severity.ERROR);
    assertEquals(expectedErrors, actualErrors, () -> file.getFileName()
        + ": expected errors on lines " + expectedErrors + ", got " + describe(diagnostics));

    if (!expectedWarnings.isEmpty()) {
      Set<Integer> actualWarnings = linesOf(diagnostics, Severity.WARNING);
      assertEquals(expectedWarnings, actualWarnings, () -> file.getFileName()
          + ": expected warnings on lines " + expectedWarnings + ", got " + describe(diagnostics));
    }
  }

  // ---------------------------------------------------------------------------------------------
  // Etappen (Entwurf 5)
  // ---------------------------------------------------------------------------------------------

  private static void skipIfStageIsLater(Path file, Phase phase) throws IOException {
    skipIfStageIsLater(Files.readAllLines(file), phase);
  }

  /**
   * Liest die Etappe der Datei und überspringt den Test, wenn sie später ist als die aktuelle Etappe. Die
   * Lexer-Phase läuft ab M1, die Präprozessor-Phase ab M2 für jede Datei. Eine fehlende oder ungültige
   * Kennzeichnung wirft {@link IllegalStateException}; der Test schlägt dann fehl, auch in einer Phase, die
   * sonst übersprungen würde.
   */
  private static void skipIfStageIsLater(List<String> lines, Phase phase) {
    int fileStage = Stages.ofFile(lines);
    int current = Stages.current();
    if((phase == Phase.LEXER && current >= 1) || (phase == Phase.PREPROCESSOR && current >= 2)) {
      return;
    }
    if(fileStage > current) {
      Assumptions.abort("stage M" + fileStage + " is later than current stage M" + current);
    }
  }

  // ---------------------------------------------------------------------------------------------
  // Running the frontend phase by phase
  // ---------------------------------------------------------------------------------------------

  /**
   * Runs the frontend up to and including {@code last}. If a phase before {@code last} reports errors, the
   * test is skipped: the failure belongs to that earlier phase and shows up in its own tests.
   */
  private static ListDiagnosticReporter runUntil(Path file, Phase last) throws IOException {
    FileSource source = FileSource.read(file);
    ListDiagnosticReporter diagnostics = new ListDiagnosticReporter();

    if (last == Phase.LEXER) {
      new IppLexer().readAllTokens(source, diagnostics);
      return diagnostics;
    }

    TokenStream lexed = new IppLexer().open(source, diagnostics);
    skipIfErrors(diagnostics, Phase.LEXER);
    TokenStream tokens = preprocess(lexed, file, diagnostics, last);
    if (last == Phase.PREPROCESSOR) {
      return diagnostics;
    }
    skipIfErrors(diagnostics, Phase.PREPROCESSOR);

    Program program = unlessNotImplemented("parser", () -> new IppParser().parse(tokens, diagnostics));
    if (last == Phase.PARSER) {
      return diagnostics;
    }
    skipIfErrors(diagnostics, Phase.PARSER);

    unlessNotImplemented("analyzer", () -> new IppAnalyzer().analyze(program, new TestContext(diagnostics)));
    return diagnostics;
  }

  /**
   * Runs the preprocessor and collects all of its tokens, so that its errors are known before the parser
   * starts. As long as the preprocessor is a stub, files without any directive go to the parser unchanged:
   * the parser can then be tested before the preprocessor exists.
   */
  private static TokenStream preprocess(TokenStream lexed, Path file, ListDiagnosticReporter diagnostics,
      Phase last) throws IOException {
    try {
      TokenStream processed = new IppPreprocessor().process(lexed, TARGET, diagnostics);
      List<Token> tokens = new ArrayList<>();
      while (!processed.atEnd()) {
        tokens.add(processed.next());
      }
      return new ListTokenStream(tokens);
    } catch (UnsupportedOperationException e) {
      if (!isTodo(e)) {
        throw e;
      }
      if (last == Phase.PREPROCESSOR || hasDirectives(file)) {
        return Assumptions.abort("preprocessor is not implemented yet");
      }
      return lexed;
    }
  }

  private static boolean hasDirectives(Path file) throws IOException {
    return Files.readAllLines(file).stream().anyMatch(line -> line.strip().startsWith("#"));
  }

  private static boolean isTodo(UnsupportedOperationException e) {
    return e.getMessage() != null && e.getMessage().startsWith("TODO");
  }

  private static void skipIfErrors(ListDiagnosticReporter diagnostics, Phase phase) {
    if (diagnostics.hasErrors()) {
      Assumptions.abort("the " + phase.name().toLowerCase() + " reports errors, see its tests:"
          + describe(diagnostics));
    }
  }

  /** Runs a phase; if it is still a stub ("TODO: …"), the test is reported as skipped. */
  private static <T> T unlessNotImplemented(String phase, Supplier<T> run) {
    try {
      return run.get();
    } catch (UnsupportedOperationException e) {
      if (isTodo(e)) {
        return Assumptions.abort(phase + " is not implemented yet");
      }
      throw e;
    }
  }

  private static void assertNoErrors(ListDiagnosticReporter diagnostics, Path file, Phase phase) {
    if (diagnostics.hasErrors()) {
      fail(file.getFileName() + ": unexpected errors up to the " + phase.name().toLowerCase()
          + ": " + describe(diagnostics));
    }
  }

  /** Minimal context for the analyzer; there are no compiler options in these tests. */
  private record TestContext(DiagnosticReporter diagnostics) implements CompilationContext {
    @Override
    public CompilerOptions options() {
      return null;
    }
  }

  // ---------------------------------------------------------------------------------------------
  // Helpers
  // ---------------------------------------------------------------------------------------------

  /** Lines (1-based) that directly follow a marker comment. */
  private static Set<Integer> markedLines(List<String> lines, String marker) {
    Set<Integer> result = new TreeSet<>();
    for (int i = 0; i < lines.size(); i++) {
      if (lines.get(i).strip().startsWith(marker)) {
        result.add(i + 2);
      }
    }
    return result;
  }

  private static Set<Integer> linesOf(ListDiagnosticReporter diagnostics, Severity severity) {
    return diagnostics.diagnostics(severity).stream()
        .map(d -> d.span() == null ? 0 : d.span().line())
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static String describe(ListDiagnosticReporter diagnostics) {
    if (diagnostics.diagnostics().isEmpty()) {
      return "no diagnostics";
    }
    return diagnostics.diagnostics().stream()
        .map(IppSourceFileTest::describe)
        .collect(Collectors.joining("\n  ", "\n  ", ""));
  }

  private static String describe(Diagnostic d) {
    String line = d.span() == null ? "?" : String.valueOf(d.span().line());
    return "line " + line + " " + d.severity().name().toLowerCase() + ": " + d.message();
  }

  private static Path resourceRoot() {
    URL url = IppSourceFileTest.class.getResource("/ipp");
    if (url == null) {
      throw new IllegalStateException("src/test/resources/ipp not found on the test classpath");
    }
    try {
      return Path.of(url.toURI());
    } catch (URISyntaxException e) {
      throw new IllegalStateException(e);
    }
  }

  private static Stream<Path> ippFiles(Path folder) {
    if (!Files.isDirectory(folder)) {
      return Stream.empty();
    }
    try (Stream<Path> files = Files.list(folder)) {
      return files.filter(p -> p.getFileName().toString().endsWith(".ipp")).sorted().toList().stream();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }
}
