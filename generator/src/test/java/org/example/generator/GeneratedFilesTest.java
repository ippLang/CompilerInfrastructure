package org.example.generator;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * Hält fest, dass jede erzeugte Java-Datei des Repositorys ihrer Beschreibung entspricht (Entwurf Stufe 2, 11.3):
 * keine von Hand geänderte, keine veraltete und keine fehlende Datei. Das ist {@code ippgen java --check}.
 */
class GeneratedFilesTest {
  @Test
  void generatedFilesMatchTheirDescriptions() {
    Path root = Path.of(System.getProperty("ippgen.root"));
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    int code = JavaCommand.run(root, true, false, false, new PrintStream(bytes, true, UTF_8));
    assertEquals(0, code, bytes.toString(UTF_8));
  }
}
