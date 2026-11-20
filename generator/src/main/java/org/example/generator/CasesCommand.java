package org.example.generator;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.example.generator.GenModel.Decl;
import org.example.generator.GenModel.KlasseDecl;
import org.example.generator.GenModel.SealedDecl;

/**
 * Befehl {@code ippgen cases [--root <Ordner>] <Java-Datei>} (Entwurf Stufe 2, 9.2): ergänzt in einer von Hand
 * geschriebenen Java-Datei hinter jeder Zeile {@code // ippgen:cases <Interface>} die fehlenden
 * {@code case}-Zeilen eines {@code switch}.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Die erlaubten Typen eines Interface sind die Einträge seiner {@code sealed}-Deklaration in der Reihenfolge der
 * Beschreibung ({@link GenReader}, Ordner {@code <root>/src/main/resources/generatorFiles}). Zum {@code switch} einer
 * Marke gehören die Zeilen rund um die Marke, deren Klammertiefe (Zeilenanfang) mindestens die der Marke ist,
 * bis einschließlich der Zeile, die den {@code switch} schließt; Zeichenketten, Zeichenliterale und
 * {@code //}-Kommentare zählen dabei nicht. Als vorhanden gilt ein Typ, wenn auf der Tiefe der Marke eine Zeile mit
 * {@code case <Typ> } oder {@code case <Typ>(} beginnt (nach der Einrückung). Eingefügt wird je fehlendem Typ
 * {@code case <Typ> x -> throw new UnsupportedOperationException("TODO <Typ>");} mit der Einrückung der Marke.
 *
 * <p>Der Text der Datei bleibt Byte für Byte erhalten, bis auf die eingefügten Zeilen; sie enden wie die Markenzeile.
 * Geschrieben wird erst, wenn alle Marken gelungen sind (Alles oder nichts), über eine Hilfsdatei
 * ({@link EditCommand.Store}).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://docs.oracle.com/en/java/javase/21/language/pattern-matching-switch.html">Java Language
 *       Updates – Pattern Matching for switch</a> (Form der {@code case}-Zeilen)
 *   <li>Suchbegriffe: "exhaustive switch sealed interface", "code generator marker comment"
 * </ul>
 */
final class CasesCommand {
  private static final Pattern MARKER = Pattern.compile("([ \\t]*)// ippgen:cases[ \\t]+(\\S+)[ \\t]*");

  private CasesCommand() {
  }

  /**
   * Führt den Befehl aus.
   *
   * @param root der Projektordner
   * @param file die Java-Datei
   * @param shown der Name der Datei in der Rückmeldung (wie in den Argumenten geschrieben)
   * @param out Ziel der Rückmeldung
   * @return der Exit-Code (0 oder 1)
   */
  static int run(Path root, Path file, String shown, PrintStream out) {
    return run(root, file, shown, out, EditCommand.FILES);
  }

  /** Wie {@link #run(Path, Path, String, PrintStream)}, mit eigener {@link EditCommand.Store}. */
  static int run(Path root, Path file, String shown, PrintStream out, EditCommand.Store store) {
    GenModel.Project project;
    try {
      project = GenReader.read(root.toAbsolutePath().normalize().resolve(Address.GEN_DIR));
    }
    catch(GenException e) {
      for(String line : e.fehler()) {
        out.print(line + "\n");
      }
      out.print("nichts geschrieben: " + e.fehler().size() + " Fehler\n");
      return 1;
    }
    String text;
    try {
      text = UTF_8.newDecoder()
          .onMalformedInput(CodingErrorAction.REPORT)
          .onUnmappableCharacter(CodingErrorAction.REPORT)
          .decode(ByteBuffer.wrap(Files.readAllBytes(file)))
          .toString();
    }
    catch(CharacterCodingException e) {
      return fail(out, shown, "kein UTF-8");
    }
    catch(IOException e) {
      return fail(out, shown, "Datei nicht lesbar");
    }
    // Zeilen ohne Zeilenende und ihre Zeilenenden ("" nur bei der letzten Zeile ohne Zeilenende)
    List<String> lines = new ArrayList<>();
    List<String> ends = new ArrayList<>();
    split(text, lines, ends);
    int[] depth = depths(lines);
    List<String> result = new ArrayList<>();
    int added = 0;
    String newline = ends.isEmpty() || ends.get(0).isEmpty() ? "\n" : ends.get(0);
    for(int i = 0; i < lines.size(); i++) {
      result.add(lines.get(i) + ends.get(i));
      Matcher marker = MARKER.matcher(lines.get(i));
      if(!marker.matches()) {
        continue;
      }
      List<String> permitted = permits(project, marker.group(2));
      if(permitted == null) {
        return fail(out, shown + ":" + (i + 1), "unbekanntes Interface: " + marker.group(2));
      }
      List<String> missing = new ArrayList<>();
      for(String type : permitted) {
        if(!present(lines, depth, i, type)) {
          missing.add(type);
        }
      }
      if(missing.isEmpty()) {
        continue;
      }
      String end = ends.get(i);
      if(end.isEmpty()) {
        end = newline;
        result.set(result.size() - 1, lines.get(i) + end);
      }
      for(int k = 0; k < missing.size(); k++) {
        String type = missing.get(k);
        String last = ends.get(i).isEmpty() && k == missing.size() - 1 ? "" : end;
        result.add(marker.group(1) + "case " + type + " x -> throw new UnsupportedOperationException(\"TODO " + type
            + "\");" + last);
      }
      added += missing.size();
    }
    if(added > 0) {
      try {
        Path temp = store.writeTemp(file, String.join("", result).getBytes(UTF_8));
        store.replace(temp, file);
      }
      catch(IOException e) {
        return fail(out, shown, "nicht schreibbar: " + e);
      }
    }
    out.print("ok  " + shown + "  " + added + " Fälle ergänzt\n");
    return 0;
  }

  private static int fail(PrintStream out, String where, String reason) {
    out.print("FEHL  " + where + "  " + reason + "\n");
    out.print("nichts geschrieben: 1 Fehler\n");
    return 1;
  }

  /** Zerlegt {@code text} in Zeilen und Zeilenenden ({@code \n} oder {@code \r\n}). */
  private static void split(String text, List<String> lines, List<String> ends) {
    int start = 0;
    while(start < text.length()) {
      int lf = text.indexOf('\n', start);
      if(lf < 0) {
        lines.add(text.substring(start));
        ends.add("");
        return;
      }
      boolean cr = lf > start && text.charAt(lf - 1) == '\r';
      lines.add(text.substring(start, cr ? lf - 1 : lf));
      ends.add(cr ? "\r\n" : "\n");
      start = lf + 1;
    }
  }

  /**
   * Klammertiefe am Anfang jeder Zeile; Zeichenketten, Zeichenliterale und {@code //}-Kommentare zählen nicht.
   * Das letzte Element ist die Tiefe nach der letzten Zeile.
   */
  private static int[] depths(List<String> lines) {
    int[] depth = new int[lines.size() + 1];
    int current = 0;
    for(int i = 0; i < lines.size(); i++) {
      depth[i] = current;
      current += net(lines.get(i));
    }
    depth[lines.size()] = current;
    return depth;
  }

  /** Öffnende minus schließende geschweifte Klammern der Zeile. */
  private static int net(String line) {
    int net = 0;
    char quote = 0;
    for(int i = 0; i < line.length(); i++) {
      char c = line.charAt(i);
      if(quote != 0) {
        if(c == '\\') {
          i++;
        }
        else if(c == quote) {
          quote = 0;
        }
      }
      else if(c == '"' || c == '\'') {
        quote = c;
      }
      else if(c == '/' && i + 1 < line.length() && line.charAt(i + 1) == '/') {
        break;
      }
      else if(c == '{') {
        net++;
      }
      else if(c == '}') {
        net--;
      }
    }
    return net;
  }

  /** Steht im {@code switch} der Marke in Zeile {@code marker} schon ein {@code case} für {@code type}? */
  private static boolean present(List<String> lines, int[] depth, int marker, String type) {
    int level = depth[marker];
    String withSpace = "case " + type + " ";
    String withParen = "case " + type + "(";
    int first = marker;
    while(first > 0 && depth[first - 1] >= level && depth[first] >= level) {
      first--;
    }
    for(int i = first; i < lines.size(); i++) {
      if(depth[i] < level) {
        break;
      }
      if(depth[i] == level) {
        String body = lines.get(i).stripLeading();
        if(body.startsWith(withSpace) || body.startsWith(withParen)) {
          return true;
        }
      }
      if(depth[i + 1] < level) {
        break;
      }
    }
    return false;
  }

  /** Die Namen der erlaubten Typen des Interface {@code name}, oder {@code null}, wenn es keines gibt. */
  private static List<String> permits(GenModel.Project project, String name) {
    SealedDecl found = find(project.decls(), name);
    if(found == null) {
      return null;
    }
    return found.eintraege().stream().map(Decl::name).toList();
  }

  private static SealedDecl find(List<Decl> decls, String name) {
    for(Decl d : decls) {
      if(d instanceof SealedDecl s) {
        if(s.name().equals(name)) {
          return s;
        }
        SealedDecl inner = find(s.eintraege(), name);
        if(inner != null) {
          return inner;
        }
      }
      else if(d instanceof KlasseDecl k) {
        SealedDecl inner = find(k.typen(), name);
        if(inner != null) {
          return inner;
        }
      }
    }
    return null;
  }
}
