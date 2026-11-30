package org.example.generator;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Prüfbefehl {@code ippgen beschreibe [--root <Ordner>] --ziel <Ordner> (--liste <Datei> | <Java-Datei>…)}
 * (Entwurf Beschreibe, 1 bis 7). Die Argumente prüft {@link Main}.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Je Eingabedatei: beschreiben ({@link JavaBeschreiber}), im Unterordner {@code <ziel>/<nnn>-<Name>/} die
 * Beschreibung und die Kopien von {@code muster.gen} und {@code typen.gen} ablegen, dort {@link JavaCommand}
 * laufen lassen und die erzeugte Datei mit dem Original vergleichen ({@link Vergleich}). Geschrieben wird nur
 * unter {@code --ziel}; unter {@code --root} wird nur gelesen. Ein Lesefehler der Eingabedatei und eine unerwartete
 * Laufzeitausnahme ergeben {@code NICHT BESCHREIBBAR}, der Lauf geht weiter (5.5); nur ein Schreibfehler unter
 * {@code --ziel} beendet ihn (7).
 */
final class BeschreibeCommand {
  private static final String GEN = "src/main/resources/generatorFiles/";
  private static final String SCHREIBFEHLER = "  nicht schreibbar: ";

  private BeschreibeCommand() {
  }

  /**
   * Führt den Befehl aus.
   *
   * @param root der Projektordner
   * @param ziel der Zielordner (fehlt oder ist leer, liegt nicht unter {@code root})
   * @param dateien die Eingabedateien relativ zu {@code root}, mit {@code /}, ohne Doppelte
   * @param out Ziel der Rückmeldung
   * @return der Exit-Code (0, 1 oder 2)
   */
  static int run(Path root, Path ziel, List<String> dateien, PrintStream out) {
    return run(root, ziel, dateien, out, EditCommand.FILES);
  }

  /** Wie {@link #run(Path, Path, List, PrintStream)}, mit eigener {@link EditCommand.Store} für die Tests. */
  static int run(Path root, Path ziel, List<String> dateien, PrintStream out, EditCommand.Store store) {
    String muster;
    String typen;
    try {
      muster = Files.readString(root.resolve(GEN + "common/muster.gen"), UTF_8);
      typen = Files.readString(root.resolve(GEN + "common/typen.gen"), UTF_8);
    }
    catch(IOException e) {
      out.print("ARGUMENTE  nicht lesbar: " + GEN + "common/muster.gen oder typen.gen\n");
      return 2;
    }
    int gleich = 0;
    int format = 0;
    int abweichung = 0;
    int nicht = 0;
    try {
      Files.createDirectories(ziel);
      for(int i = 0; i < dateien.size(); i++) {
        String rel = dateien.get(i);
        String datei = rel.substring(rel.lastIndexOf('/') + 1);
        Path unter = ziel.resolve(String.format("%03d-%s", i + 1, datei.substring(0, datei.length() - 5)));
        Files.createDirectories(unter);
        String grund;
        Vergleich.Ergebnis v = null;
        try {
          String text;
          try {
            text = Files.readString(root.resolve(rel), UTF_8).replace("\r\n", "\n");
          }
          catch(CharacterCodingException e) {
            out.print("NICHT BESCHREIBBAR  " + rel + "  Syntax Z. 1\n");
            nicht++;
            continue;
          }
          catch(IOException e) {
            // Lesefehler der Eingabedatei, kein Schreibfehler des Ziels (5.5, Besitzer M2)
            out.print("NICHT BESCHREIBBAR  " + rel + "  nicht lesbar: " + e + "\n");
            nicht++;
            continue;
          }
          JavaBeschreiber.Ergebnis e = JavaBeschreiber.beschreibe(root.resolve(rel), text, typen);
          grund = e.grund();
          if(grund == null) {
            String paketPfad = e.paket().replace('.', '/');
            schreibe(unter.resolve(GEN + "common/muster.gen"), muster);
            schreibe(unter.resolve(GEN + "common/typen.gen"), e.typen());
            schreibe(unter.resolve(GEN + paketPfad + "/" + e.typ() + ".gen"), e.gen());
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            JavaCommand.run(unter, false, false, false, new PrintStream(bytes, true, UTF_8), store);
            for(String z : bytes.toString(UTF_8).split("\n")) {
              int fehl = z.indexOf(SCHREIBFEHLER);
              if(z.startsWith("FEHL  ") && fehl >= 0) {
                // Schreibfehler im Unterordner: Der Lauf endet sofort (7).
                out.print("FEHL  " + ziel + SCHREIBFEHLER + z.substring(fehl + SCHREIBFEHLER.length()) + "\n");
                return 1;
              }
              if(grund == null && z.startsWith("FEHL")) {
                grund = "ippgen: " + z;
              }
            }
            Path java = unter.resolve("src/main/java/" + paketPfad + "/" + e.typ() + ".java");
            if(grund == null && !Files.isRegularFile(java)) {
              grund = "ippgen: keine Datei src/main/java/" + paketPfad + "/" + e.typ() + ".java";
            }
            if(grund == null) {
              try {
                v = Vergleich.vergleiche(text, Files.readString(java, UTF_8).replace("\r\n", "\n"));
              }
              catch(IOException ex) {
                // Lesen der erzeugten Datei: kein Schreibfehler (7), sondern ein Fehler im Werkzeug (5.5)
                grund = "ippgen: " + ex;
              }
            }
          }
        }
        catch(RuntimeException | StackOverflowError ex) {
          // Unerwartete Ausnahme oder Stapelüberlauf im eigenen Code beim Beschreiben, Erzeugen oder Vergleichen
          // (5.5, Besitzer M3); andere Errors (OutOfMemoryError u. a.) bleiben tödlich
          grund = "ippgen: " + ex;
          v = null;
        }
        if(grund != null) {
          out.print("NICHT BESCHREIBBAR  " + rel + "  " + grund + "\n");
          nicht++;
          continue;
        }
        switch(v.art()) {
          case GLEICH -> {
            out.print("GLEICH  " + rel + "\n");
            gleich++;
          }
          case NUR_FORMAT -> {
            out.print("NUR FORMAT  " + rel + "  Z. " + v.zeile() + "\n" + auszug(v));
            format++;
          }
          default -> {
            out.print("ABWEICHUNG  " + rel + "  Z. " + v.zeile() + "\n" + auszug(v));
            abweichung++;
          }
        }
      }
    }
    catch(IOException e) {
      out.print("FEHL  " + ziel + SCHREIBFEHLER + e + "\n");
      return 1;
    }
    out.print("beschrieben: " + dateien.size() + " Dateien, " + gleich + " GLEICH, " + format + " NUR FORMAT, "
        + abweichung + " ABWEICHUNG, " + nicht + " NICHT BESCHREIBBAR\n");
    return abweichung + nicht > 0 ? 1 : 0;
  }

  private static String auszug(Vergleich.Ergebnis v) {
    return "    - " + v.minus() + "\n    + " + v.plus() + "\n";
  }

  private static void schreibe(Path datei, String text) throws IOException {
    Files.createDirectories(datei.getParent());
    Files.writeString(datei, text, UTF_8);
  }
}
