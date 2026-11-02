package org.example.compiler.testing;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Liest und vergleicht Etappen des Testgerüsts (Entwurf 5).
 *
 * <p>Eine Etappe ist eine Zahl von 0 bis 12 und wird als {@code M0} bis {@code M12} geschrieben. Die aktuelle
 * Etappe steht in {@code /ipp/current-stage.txt} auf dem Test-Classpath. Die Etappe einer {@code .ipp}-Datei
 * steht in deren Kopfkommentar als Zeile {@code // stage: M<n>}.
 */
public final class Stages {

  private static final String CURRENT_STAGE_RESOURCE = "/ipp/current-stage.txt";
  private static final String STAGE_PREFIX = "// stage: ";
  private static final int LAST_STAGE = 12;
  private static final Pattern STAGE = Pattern.compile("M(0|[1-9][0-9]?)");

  private Stages() {
  }

  /**
   * Wandelt {@code "M0"} bis {@code "M12"} in die Zahl 0 bis 12 um.
   *
   * @throws IllegalArgumentException wenn der Text keine Etappe ist (auch {@code "m1"}, {@code "M13"},
   *     {@code "M01"}, {@code " M1"})
   */
  public static int parse(String text) {
    if(text == null || !STAGE.matcher(text).matches()) {
      throw new IllegalArgumentException("not a stage (expected M0 to M" + LAST_STAGE + "): '" + text + "'");
    }
    int stage = Integer.parseInt(text.substring(1));
    if(stage > LAST_STAGE) {
      throw new IllegalArgumentException("not a stage (expected M0 to M" + LAST_STAGE + "): '" + text + "'");
    }
    return stage;
  }

  /**
   * Liest die aktuelle Etappe aus {@code /ipp/current-stage.txt} auf dem Test-Classpath.
   *
   * @throws IllegalStateException wenn die Datei fehlt, nicht lesbar ist oder keine gültige Etappe enthält
   */
  public static int current() {
    try(InputStream in = Stages.class.getResourceAsStream(CURRENT_STAGE_RESOURCE)) {
      if(in == null) {
        throw new IllegalStateException(CURRENT_STAGE_RESOURCE + " not found on the test classpath");
      }
      return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8).strip());
    }
    catch(IOException e) {
      throw new IllegalStateException("cannot read " + CURRENT_STAGE_RESOURCE, e);
    }
    catch(IllegalArgumentException e) {
      throw new IllegalStateException(CURRENT_STAGE_RESOURCE + ": " + e.getMessage(), e);
    }
  }

  /**
   * Liefert die Etappe einer {@code .ipp}-Datei aus deren Kopfkommentar.
   *
   * <p>Der Kopfkommentar sind die Zeilen vom Dateianfang bis vor die erste Zeile, die weder leer ist noch (nach
   * {@code strip()}) mit {@code //} beginnt. Darin muss genau eine Zeile stehen, die nach {@code strip()} mit
   * {@code // stage: } beginnt; der Rest ist eine Etappe für {@link #parse(String)}.
   *
   * @throws IllegalStateException wenn die Zeile fehlt, zweimal steht oder ihr Rest keine Etappe ist
   */
  public static int ofFile(List<String> lines) {
    String found = null;
    for(String line : lines) {
      String stripped = line.strip();
      if(!stripped.isEmpty() && !stripped.startsWith("//")) {
        break;
      }
      if(stripped.startsWith(STAGE_PREFIX)) {
        if(found != null) {
          throw new IllegalStateException("more than one '" + STAGE_PREFIX.strip() + "' line in the header comment");
        }
        found = stripped.substring(STAGE_PREFIX.length());
      }
    }
    if(found == null) {
      throw new IllegalStateException("no '" + STAGE_PREFIX.strip() + " M<n>' line in the header comment");
    }
    try {
      return parse(found);
    }
    catch(IllegalArgumentException e) {
      throw new IllegalStateException("invalid stage in the header comment: " + e.getMessage(), e);
    }
  }
}
