package org.example.generator;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.example.generator.GenModel.Decl;
import org.example.generator.GenModel.KlasseDecl;
import org.example.generator.GenModel.SealedDecl;

/**
 * Befehl {@code ippgen java [--root <Ordner>] [--check] [--dry-run] [--übernehme]} (Entwurf Stufe 2, 4 und 8).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Der Befehl liest die Beschreibungen unter {@code <root>/src/main/resources/generatorFiles}
 * ({@link GenReader}), erzeugt die Java-Dateien ({@link JavaGenerator}) und {@code index.gen}, und vergleicht jede
 * Datei mit dem, was auf der Platte liegt. Jeder Vergleich zählt {@code \r\n} wie {@code \n} (8.1). Eine Datei
 * ändert sich nur, wenn der Text anders ist. Eine vorhandene Datei ohne Kopfzeile {@code // ERZEUGT aus } wird nie
 * überschrieben; mit {@code --übernehme} nur, wenn sie dem Erzeugten ohne Kopfzeile und ohne leere Zeilen gleicht.
 * Verwaiste Dateien (mit Kopfzeile, ohne Deklaration) unter {@code src/main/java} werden gelöscht.
 *
 * <p>Geschrieben wird nur, wenn kein Fehler und keine Abweichung vorliegt (Alles oder nichts, Entwurf 1, 4.5):
 * zuerst eine Hilfsdatei je Datei, dann die Umbenennungen ({@link EditCommand.Store}), zuletzt die Löschungen.
 * Eine vorhandene Datei behält ihr Zeilenende ({@code \r\n}, wenn ihre erste Zeile so endet), eine neue bekommt
 * {@code \n} (Entwurf 1, 4.6).
 *
 * <p>Ohne {@code --übernehme} meldet eine Datei ohne Kopfzeile, die erzeugt werden soll, {@code ABWEICHUNG}: mit der
 * ersten abweichenden Zeile (leere Zeilen zählen nicht), oder {@code Z. 1}, wenn sie nur die Kopfzeile nicht hat.
 * Bei {@code --check} meldet auch eine fehlende oder verwaiste Datei {@code ABWEICHUNG  <Pfad>  Z. 1}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html">
 *       Files.walk und Files.move</a>
 *   <li>Suchbegriffe: "idempotent code generator write only if changed", "generated file header marker"
 * </ul>
 */
final class JavaCommand {
  private static final String GEN_DIR = "src/main/resources/generatorFiles";
  private static final String INDEX = GEN_DIR + "/index.gen";
  private static final String HEADER = "// ERZEUGT aus ";

  private JavaCommand() {
  }

  /** Eine Datei, die danach so aussehen soll: Pfad, neuer Text (mit {@code \n}), Bestand und Zeilenende. */
  private record Target(String path, String text, String existing, boolean crlf) {
    byte[] bytes() {
      return (crlf ? text.replace("\n", "\r\n") : text).getBytes(UTF_8);
    }
  }

  /**
   * Führt den Befehl aus.
   *
   * @param root der Projektordner
   * @param check {@code --check}
   * @param dryRun {@code --dry-run}
   * @param uebernehme {@code --übernehme}
   * @param out Ziel der Rückmeldung
   * @return der Exit-Code (0 oder 1)
   */
  static int run(Path root, boolean check, boolean dryRun, boolean uebernehme, PrintStream out) {
    return run(root, check, dryRun, uebernehme, out, EditCommand.FILES);
  }

  /** Wie {@link #run(Path, boolean, boolean, boolean, PrintStream)}, mit eigener {@link EditCommand.Store}. */
  static int run(
      Path root, boolean check, boolean dryRun, boolean uebernehme, PrintStream out, EditCommand.Store store) {
    Path base = root.toAbsolutePath().normalize();
    GenModel.Project project;
    JavaGenerator.Result result;
    try {
      project = GenReader.read(base.resolve(GEN_DIR));
      result = JavaGenerator.generate(project);
    }
    catch(GenException e) {
      for(String line : e.fehler()) {
        out.print(line + "\n");
      }
      out.print("nichts geschrieben: " + e.fehler().size() + " Fehler\n");
      return 1;
    }
    for(String warning : result.warnungen()) {
      out.print(warning + "\n");
    }
    // Pfad -> Rückmeldezeile, sortiert nach Pfad
    Map<String, String> lines = new TreeMap<>();
    List<Target> writes = new ArrayList<>();
    List<String> deletes = new ArrayList<>();
    int deviations = 0;
    Set<String> generated = new TreeSet<>();
    List<Target> targets = new ArrayList<>();
    for(Map.Entry<Path, String> e : result.dateien().entrySet()) {
      String path = e.getKey().toString().replace('\\', '/');
      generated.add(path);
      targets.add(target(base, path, e.getValue()));
    }
    targets.add(target(base, INDEX, index(project, generated)));
    for(Target t : targets) {
      if(t.existing() == null) {
        if(check) {
          lines.put(t.path(), deviation(t.path(), 1));
          deviations++;
        }
        else {
          lines.put(t.path(), "neu  " + t.path());
          writes.add(t);
        }
        continue;
      }
      String existing = t.existing().replace("\r\n", "\n");
      if(existing.equals(t.text())) {
        continue;
      }
      if(t.path().equals(INDEX) || existing.startsWith(HEADER)) {
        if(check) {
          lines.put(t.path(), deviation(t.path(), firstDifference(existing, t.text())));
          deviations++;
        }
        else {
          lines.put(t.path(), "geändert  " + t.path());
          writes.add(t);
        }
        continue;
      }
      // vorhandene Datei ohne Kopfzeile
      String body = t.text().substring(t.text().indexOf('\n') + 1);
      int line = firstDifferenceIgnoringBlank(existing, body);
      if(line == 0 && uebernehme && !check) {
        lines.put(t.path(), "übernommen  " + t.path());
        writes.add(t);
      }
      else {
        lines.put(t.path(), deviation(t.path(), line == 0 ? 1 : line));
        deviations++;
      }
    }
    for(String orphan : orphans(base, generated)) {
      if(check) {
        lines.put(orphan, deviation(orphan, 1));
        deviations++;
      }
      else {
        lines.put(orphan, "gelöscht  " + orphan);
        deletes.add(orphan);
      }
    }
    for(String line : lines.values()) {
      out.print(line + "\n");
    }
    if(deviations > 0) {
      out.print("nichts geschrieben: " + deviations + " Fehler\n");
      return 1;
    }
    if(check) {
      out.print("geprüft: " + targets.size() + " Dateien, keine Abweichung\n");
      return 0;
    }
    int total = writes.size() + deletes.size();
    if(dryRun) {
      out.print("geprüft: " + total + " Dateien, nichts geschrieben (--dry-run)\n");
      return 0;
    }
    try {
      write(base, writes, deletes, store);
    }
    catch(IOException e) {
      out.print("FEHL  " + base + "  nicht schreibbar: " + e + "\n");
      out.print("nichts geschrieben: 1 Fehler\n");
      return 1;
    }
    out.print("geschrieben: " + total + " Dateien\n");
    return 0;
  }

  private static Target target(Path base, String path, String text) {
    Path file = base.resolve(path);
    String existing = null;
    boolean crlf = false;
    if(Files.isRegularFile(file)) {
      existing = read(file);
      if(existing == null) {
        existing = "�";
      }
      int lf = existing.indexOf('\n');
      crlf = lf > 0 && existing.charAt(lf - 1) == '\r';
    }
    return new Target(path, text, existing, crlf);
  }

  /** Der Text der Datei als UTF-8, oder {@code null}, wenn sie nicht lesbar oder kein UTF-8 ist. */
  private static String read(Path file) {
    try {
      byte[] bytes = Files.readAllBytes(file);
      return UTF_8.newDecoder()
          .onMalformedInput(CodingErrorAction.REPORT)
          .onUnmappableCharacter(CodingErrorAction.REPORT)
          .decode(ByteBuffer.wrap(bytes))
          .toString();
    }
    catch(IOException e) {
      return null;
    }
  }

  private static String deviation(String path, int line) {
    return "ABWEICHUNG  " + path + "  Z. " + line;
  }

  /** Verwaiste erzeugte Dateien: unter {@code src/main/java}, erste Zeile mit Kopfzeile, nicht in {@code keep}. */
  private static List<String> orphans(Path base, Set<String> keep) {
    Path java = base.resolve("src/main/java");
    List<String> found = new ArrayList<>();
    if(!Files.isDirectory(java)) {
      return found;
    }
    try(Stream<Path> s = Files.walk(java)) {
      List<Path> all = s.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".java")).toList();
      for(Path p : all) {
        String rel = base.relativize(p).toString().replace('\\', '/');
        if(keep.contains(rel)) {
          continue;
        }
        String text = read(p);
        if(text != null && text.startsWith(HEADER)) {
          found.add(rel);
        }
      }
    }
    catch(IOException e) {
      return found;
    }
    return found;
  }

  /** Der Text von {@code index.gen}: je erzeugtem Typ eine Zeile, sortiert (Entwurf Stufe 2, 4). */
  private static String index(GenModel.Project project, Set<String> files) {
    TreeMap<String, String> entries = new TreeMap<>();
    for(Decl d : project.decls()) {
      String path = "src/main/java/" + d.paket().replace('.', '/') + "/" + d.name() + ".java";
      if(files.contains(path)) {
        collect(d, d.paket(), d.zeile(), entries);
      }
    }
    StringBuilder sb = new StringBuilder();
    for(Map.Entry<String, String> e : entries.entrySet()) {
      sb.append(e.getKey()).append("  ").append(e.getValue()).append('\n');
    }
    return sb.toString();
  }

  private static void collect(Decl d, String prefix, int enclosingLine, Map<String, String> entries) {
    int line = d.zeile() > 0 ? d.zeile() : enclosingLine;
    String name = prefix + "." + d.name();
    entries.put(name, d.datei() + ":" + line);
    // Eintraege eines sealed liegen als Top-Level-Typen in eigenen Dateien (Entwurf Stufe 2, 5.4).
    switch(d) {
      case KlasseDecl k -> k.typen().forEach(i -> collect(i, name, line, entries));
      case GenModel.ObjektDecl o -> o.typen().forEach(i -> collect(i, name, line, entries));
      case GenModel.SchnittstelleDecl s -> s.typen().forEach(i -> collect(i, name, line, entries));
      case SealedDecl s -> s.eintraege().forEach(i -> collect(i, prefix, line, entries));
      default -> { }
    }
  }

  // ---------------------------------------------------------------------------------------------------------
  // Vergleich

  private static List<String> splitLines(String text) {
    List<String> lines = new ArrayList<>(List.of(text.split("\n", -1)));
    if(!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) {
      lines.remove(lines.size() - 1);
    }
    return lines;
  }

  /** Erste abweichende Zeile (ab 1) zweier verschiedener Texte. */
  private static int firstDifference(String a, String b) {
    List<String> x = splitLines(a);
    List<String> y = splitLines(b);
    for(int i = 0; i < Math.min(x.size(), y.size()); i++) {
      if(!x.get(i).equals(y.get(i))) {
        return i + 1;
      }
    }
    return Math.min(x.size(), y.size()) + 1;
  }

  /**
   * Erste abweichende Zeile in {@code existing} (ab 1), wenn leere Zeilen nicht zählen; 0, wenn die Texte so
   * gleich sind.
   */
  private static int firstDifferenceIgnoringBlank(String existing, String generated) {
    List<String> x = splitLines(existing);
    List<Integer> numbers = new ArrayList<>();
    List<String> kept = new ArrayList<>();
    for(int i = 0; i < x.size(); i++) {
      if(!x.get(i).isBlank()) {
        kept.add(x.get(i));
        numbers.add(i + 1);
      }
    }
    List<String> y = splitLines(generated).stream().filter(l -> !l.isBlank()).toList();
    for(int i = 0; i < Math.min(kept.size(), y.size()); i++) {
      if(!kept.get(i).equals(y.get(i))) {
        return numbers.get(i);
      }
    }
    if(kept.size() == y.size()) {
      return 0;
    }
    if(kept.size() > y.size()) {
      return numbers.get(y.size());
    }
    return (numbers.isEmpty() ? 0 : numbers.get(numbers.size() - 1)) + 1;
  }

  // ---------------------------------------------------------------------------------------------------------
  // Schreiben

  private static void write(Path base, List<Target> writes, List<String> deletes, EditCommand.Store store)
      throws IOException {
    List<Path> temps = new ArrayList<>();
    List<Path> finals = new ArrayList<>();
    try {
      for(Target t : writes) {
        Path file = base.resolve(t.path());
        Files.createDirectories(file.getParent());
        temps.add(store.writeTemp(file, t.bytes()));
        finals.add(file);
      }
    }
    catch(IOException e) {
      for(Path temp : temps) {
        Files.deleteIfExists(temp);
      }
      throw e;
    }
    for(int i = 0; i < temps.size(); i++) {
      store.replace(temps.get(i), finals.get(i));
    }
    for(String d : deletes) {
      Files.delete(base.resolve(d));
    }
  }
}
