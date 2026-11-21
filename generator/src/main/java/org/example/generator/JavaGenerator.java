package org.example.generator;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.example.generator.GenModel.Decl;
import org.example.generator.GenModel.DruckerDecl;
import org.example.generator.GenModel.EnumDecl;
import org.example.generator.GenModel.KlasseDecl;
import org.example.generator.GenModel.Muster;
import org.example.generator.GenModel.ObjektDecl;
import org.example.generator.GenModel.Project;
import org.example.generator.GenModel.RecordDecl;
import org.example.generator.GenModel.SchnittstelleDecl;
import org.example.generator.GenModel.SealedDecl;

/**
 * Erzeugt aus den gelesenen Beschreibungen Java-Dateien (Entwurf Stufe 2, Abschnitte 6 bis 9). Das Schlüsselwort
 * der Deklaration wählt den Rahmen (6.4): {@code klasse}, {@code enum}, {@code sealed} (das Interface; jeder Record
 * und jedes verschachtelte {@code sealed} ergibt eine eigene Datei, mit dem Rahmen {@code record} bzw.
 * {@code sealed}), {@code drucker}, {@code objekt} und {@code schnittstelle} (Entwurf Stufe 2b, 6.1).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Für jede Deklaration berechnet {@link Values} die Werte, das Muster gleichen Namens wie das Schlüsselwort
 * ({@code klasse}, {@code enum}) ist der Rahmen, und {@link Mustache#renderWith} setzt es aus. Die Rahmen kennen
 * zwei Teilmuster, die nicht in {@code muster.gen} stehen: {@code körper} (die Muster hinter dem Doppelpunkt der
 * Deklaration, in der der Rahmen gerade steht) und {@code methoden} (ihre {@code methode}-Blöcke). Beide hängen vom
 * Kontext des Tags ab, deshalb bekommt das Teilmuster den Kontextstapel.
 *
 * <p>Der Text von {@code körper} und {@code methoden} ist schon Java, kein Muster mehr. Damit zwei Klammern auf
 * hintereinander in diesem Java nicht als Tag gelesen werden, steht eine Zeile mit neuen Begrenzern (6.1) vor ihm
 * ({@code ⟦} und {@code ⟧}); sie verschwindet als eigenständige Zeile, die Einrückung des Tags gilt trotzdem für
 * jede Zeile des Textes.
 */
public final class JavaGenerator {
  private static final String[][] BEGRENZER = {{"⟦", "⟧"}, {"⟪", "⟫"}, {"«", "»"}};

  private final Project project;
  private final List<String> warnungen = new ArrayList<>();
  private final List<String> fehler = new ArrayList<>();
  private final Mustache.Partials partials = this::teilmuster;

  private JavaGenerator(Project project) {
    this.project = project;
  }

  /**
   * Ergebnis eines Laufs.
   *
   * @param dateien relativer Pfad ({@code src/main/java/<Paket>/<Typ>.java}) zum Text der Datei mit Kopfzeile und
   *     {@code \n} als Zeilenende
   * @param warnungen Zeilen im Format {@code WARN  <datei>:<zeile>  <Grund>}
   */
  public record Result(Map<Path, String> dateien, List<String> warnungen) {}

  /**
   * Erzeugt die Java-Dateien aller {@code klasse}- und {@code enum}-Deklarationen der obersten Ebene.
   *
   * @param project die gelesenen Beschreibungen
   * @return die Dateien und die Warnungen
   * @throws GenException mit Zeilen {@code FEHL  <datei>:<zeile>  <Grund>}, wenn ein Muster nicht auszusetzen ist
   *     (z.B. {@code einzeln} bei einem Listenfeld, dessen Name nicht auf {@code s} endet); es entsteht dann
   *     keine Datei
   */
  public static Result generate(Project project) throws GenException {
    return new JavaGenerator(project).lauf();
  }

  private Result lauf() throws GenException {
    Map<Path, String> dateien = new LinkedHashMap<>();
    Values values = new Values(project, warnungen, this::koerper);
    for(Decl d : project.decls()) {
      erzeuge(d, values, dateien);
    }
    if(!fehler.isEmpty()) {
      throw new GenException(fehler);
    }
    return new Result(dateien, List.copyOf(warnungen));
  }

  /** Erzeugt die Datei einer Deklaration und, bei {@code sealed}, die ihrer Records und verschachtelten sealed. */
  private void erzeuge(Decl d, Values values, Map<Path, String> dateien) {
    String rahmen = switch(d) {
      case KlasseDecl k -> "klasse";
      case EnumDecl e -> "enum";
      case SealedDecl s -> "sealed";
      case RecordDecl r -> "record";
      case DruckerDecl x -> "drucker";
      case ObjektDecl o -> "objekt";
      case SchnittstelleDecl s -> "schnittstelle";
    };
    try {
      Muster muster = project.muster().get(rahmen);
      if(muster == null) {
        throw new IllegalArgumentException("das Muster '" + rahmen + "' (Rahmen) gibt es nicht");
      }
      Map<String, Object> werte = values.datei(d);
      String text = Mustache.renderWith(muster.text(), List.of(werte), partials);
      dateien.put(Path.of("src/main/java/" + d.paket().replace('.', '/') + "/" + d.name() + ".java"), text);
    }
    catch(MustacheException | IllegalArgumentException e) {
      fehler.add("FEHL  " + d.datei() + ":" + d.zeile() + "  " + meldung(e.getMessage()));
    }
    if(d instanceof SealedDecl s) {
      for(Decl e : s.eintraege()) {
        erzeuge(e, values, dateien);
      }
    }
  }

  private static String meldung(String text) {
    if(text.contains("Name einzeln ")) {
      return text + " (ein Listenfeld, dessen Name nicht auf s endet, hat keinen Einzahl-Namen für einzeln)";
    }
    return text;
  }

  /** Rumpf (6.3): die Muster hinter {@code :}, je ohne leere Zeilen an den Enden, durch eine leere Zeile getrennt. */
  private String koerper(List<String> muster, List<Object> stack) {
    StringBuilder sb = new StringBuilder();
    for(String name : muster) {
      Muster m = project.muster().get(name);
      if(m == null) {
        throw new IllegalArgumentException("das Muster '" + name + "' gibt es nicht");
      }
      String text;
      try {
        text = Mustache.renderWith(m.text(), stack, partials);
      }
      catch(MustacheException e) {
        throw new IllegalArgumentException(
            "Muster " + name + " (" + m.datei() + ":" + m.zeile() + "): " + e.getMessage());
      }
      text = ohneRandleerzeilen(text);
      if(!text.isEmpty()) {
        if(!sb.isEmpty()) {
          sb.append('\n');
        }
        sb.append(text);
      }
    }
    return sb.toString();
  }

  private static String ohneRandleerzeilen(String text) {
    String[] zeilen = text.split("\n", -1);
    int von = 0;
    int bis = zeilen.length;
    while(bis > von && zeilen[bis - 1].isBlank()) {
      bis--;
    }
    while(von < bis && zeilen[von].isBlank()) {
      von++;
    }
    StringBuilder sb = new StringBuilder();
    for(int i = von; i < bis; i++) {
      sb.append(zeilen[i]).append('\n');
    }
    return sb.toString();
  }

  /** Teilmuster {@code körper} und {@code methoden} aus dem Kontext, sonst das Muster dieses Namens. */
  private String teilmuster(String name, List<Object> stack) {
    return switch(name) {
      case "körper" -> java(versteckt(stack, Values.KOERPER));
      case "methoden" -> java(versteckt(stack, Values.METHODEN));
      default -> {
        Muster m = project.muster().get(name);
        yield m == null ? null : m.text();
      }
    };
  }

  private static String versteckt(List<Object> stack, String schluessel) {
    for(int i = stack.size() - 1; i >= 0; i--) {
      if(stack.get(i) instanceof Map<?, ?> map && map.containsKey(schluessel)) {
        return (String) map.get(schluessel);
      }
    }
    return null;
  }

  /** Macht fertiges Java zu einem Teilmuster, das Mustache unverändert ausgibt (neue Begrenzer vorweg). */
  private static String java(String text) {
    if(text == null || text.isEmpty()) {
      return text;
    }
    for(String[] b : BEGRENZER) {
      if(!text.contains(b[0]) && !text.contains(b[1])) {
        return "{{=" + b[0] + " " + b[1] + "=}}\n" + text;
      }
    }
    throw new IllegalArgumentException("der Java-Text enthält jedes der vorgesehenen Begrenzerpaare");
  }
}
