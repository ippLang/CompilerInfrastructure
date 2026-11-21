package org.example.generator;

import java.math.BigInteger;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.example.generator.EditCommand.Failure;

/**
 * Bestimmt den Bereich einer Adresse auf einem Stand (Entwurf 4.3): Zeilen, Abschnitte, Unterteile mit Namen,
 * Fragen und ihre Teile, Plan-Zeilen.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Jede Form wird Zeile für Zeile auf {@link TextLines} gesucht; Code-Zeilen sind nie Überschrift,
 * Aufzählungspunkt, Tabellenzeile, Fragen- oder Teilbeginn und beenden nie einen Bereich. Ein Bereich ist ein
 * zusammenhängendes Stück von Zeile {@code first} bis {@code last} oder, bei Plan-Zeilen, eine Liste einzelner
 * Zeilen. Findet eine Form nichts, wirft die Suche {@link Failure} mit dem Grund aus Entwurf 4.3.
 *
 * <p>Unterteile mit Namen werden in drei Rangstufen gesucht (Überschriften tieferer Ebene, Aufzählungspunkte mit
 * Namen, Tabellenzeilen); die erste Stufe mit einem passenden Kandidaten entscheidet, darin ein genauer Treffer
 * vor einem Präfix-Treffer.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://spec.commonmark.org/0.31.2/#atx-headings">CommonMark – ATX headings</a> und
 *       <a href="https://github.github.com/gfm/#tables-extension-">GFM – Tables</a> (Vorbilder für Überschriften
 *       und Tabellenzeilen; der Entwurf vereinfacht beide)
 *   <li>{@code show.py} im Ledger (Vorbild des Entwurfs für diese Regeln)
 *   <li>Suchbegriffe: "markdown section extraction", "outline addressing"
 * </ul>
 */
final class Regions {
  private Regions() {
  }

  /**
   * Ein Bereich: die Zeilen {@code first} bis {@code last}, oder bei Plan-Zeilen die einzelnen Zeilen
   * {@code planLines} ({@code first} und {@code last} sind dann die erste und letzte davon).
   */
  record Region(int first, int last, List<Integer> planLines) {
    boolean isPlan() {
      return planLines != null;
    }

    /** {@code <Lage>} aus Entwurf 4.8. */
    String lage() {
      if(isPlan()) {
        return "(Plan-Zeilen " + join(planLines) + ")";
      }
      return last < first ? "(leere Datei)" : "(Z. " + first + "–" + last + ")";
    }

    /** Die Zeilen des Bereichs, aufsteigend. */
    List<Integer> lines() {
      if(isPlan()) {
        return planLines;
      }
      List<Integer> lines = new ArrayList<>();
      for(int line = first; line <= last; line++) {
        lines.add(line);
      }
      return lines;
    }
  }

  /** Zeilennummern, getrennt durch {@code ", "}. */
  static String join(List<Integer> lines) {
    return lines.stream().map(String::valueOf).collect(Collectors.joining(", "));
  }

  /** Bestimmt den Bereich der Form {@code form} auf dem Stand {@code lines}, ohne Vorlagenaufrufe aufzulösen. */
  static Region find(TextLines lines, Address.Form form) throws Failure {
    return find(lines, form, null, null);
  }

  /**
   * Bestimmt den Bereich der Form {@code form} auf dem Stand {@code lines}.
   *
   * @param root der Ordner aus {@code --root}; {@code null}, wenn Vorlagenaufrufe nicht aufgelöst werden sollen
   * @param path der Pfad der Datei relativ zu {@code root} (Adresse); nur für {@code @ gen} gebraucht
   */
  static Region find(TextLines lines, Address.Form form, Path root, String path) throws Failure {
    return switch(form) {
      case Address.Whole whole -> new Region(1, lines.count(), null);
      case Address.Lines range -> range(lines, range);
      case Address.Section section -> section(lines, section);
      case Address.Question question -> question(lines, question);
      case Address.PlanText plan -> plan(lines, plan.text());
      case Address.Gen gen -> gen(lines, gen.name(), root, path);
      // Java-Adressen bestimmt EditCommand.place über JavaRegions, bevor es hierher kommt.
      case Address.Java java -> throw new IllegalStateException("Java-Adresse in Regions.find: " + java.member());
    };
  }

  private static Failure notFound(String what) {
    return new Failure("Adresse nicht gefunden: " + what);
  }

  private static Region range(TextLines lines, Address.Lines range) throws Failure {
    BigInteger from = new BigInteger(range.from());
    BigInteger to = new BigInteger(range.to());
    if(from.signum() < 1 || from.compareTo(to) > 0 || to.compareTo(BigInteger.valueOf(lines.count())) > 0) {
      throw notFound("zeilen " + range.from() + "-" + range.to());
    }
    return new Region(from.intValueExact(), to.intValueExact(), null);
  }

  /** Ebene der Zeile als Überschrift (Zahl der {@code #} vor einem Leerzeichen), oder 0. */
  private static int headingLevel(TextLines lines, int line) {
    if(lines.isCode(line)) {
      return 0;
    }
    String text = lines.line(line);
    int level = 0;
    while(level < text.length() && text.charAt(level) == '#') {
      level++;
    }
    return level > 0 && level < text.length() && text.charAt(level) == ' ' ? level : 0;
  }

  private static String headingText(TextLines lines, int line) {
    return lines.line(line).substring(headingLevel(lines, line) + 1);
  }

  /** Letzte Zeile vor der nächsten Überschrift mit Ebene {@code <= level} nach {@code line}, bis {@code last}. */
  private static int headingEnd(TextLines lines, int line, int level, int last) {
    for(int k = line + 1; k <= last; k++) {
      int other = headingLevel(lines, k);
      if(other > 0 && other <= level) {
        return k - 1;
      }
    }
    return last;
  }

  private static Region section(TextLines lines, Address.Section section) throws Failure {
    String number = section.number();
    Region region = null;
    for(int line = 1; line <= lines.count() && region == null; line++) {
      int level = headingLevel(lines, line);
      if(level != 2 && level != 3) {
        continue;
      }
      String text = headingText(lines, line);
      if(!text.startsWith(number)) {
        continue;
      }
      String rest = text.substring(number.length());
      boolean space = !rest.isEmpty() && Character.isWhitespace(rest.charAt(0));
      boolean dot = rest.equals(".") || rest.length() > 1 && rest.charAt(0) == '.'
          && Character.isWhitespace(rest.charAt(1));
      if(space || dot) {
        region = new Region(line, headingEnd(lines, line, level, lines.count()), null);
      }
    }
    if(region == null) {
      throw notFound("Abschnitt " + number);
    }
    for(String name : section.names()) {
      region = name(lines, region, name);
    }
    return region;
  }

  /** Ein Kandidat für einen Unterteil: seine Zeile, sein Text und sein Bereich. */
  private record Candidate(int line, String text, Region region) {
  }

  private static Region name(TextLines lines, Region outer, String name) throws Failure {
    int first = outer.first();
    int last = outer.last();
    int outerLevel = headingLevel(lines, first);
    List<Candidate> headings = new ArrayList<>();
    List<Candidate> bullets = new ArrayList<>();
    List<Candidate> tables = new ArrayList<>();
    for(int line = first + 1; line <= last; line++) {
      if(lines.isCode(line)) {
        continue;
      }
      String text = lines.line(line);
      int level = headingLevel(lines, line);
      if(level > 0) {
        if(level > outerLevel) {
          headings.add(new Candidate(line, headingText(lines, line),
              new Region(line, headingEnd(lines, line, level, last), null)));
        }
        continue;
      }
      String body = TextLines.afterIndentation(text);
      if(body.startsWith("- **")) {
        String rest = body.substring(4);
        int close = rest.indexOf("**");
        String bulletName = close < 0 ? rest : rest.substring(0, close);
        bullets.add(new Candidate(line, bulletName, new Region(line, bulletEnd(lines, line, last), null)));
      }
      if(text.startsWith("|")) {
        int second = text.indexOf('|', 1);
        if(second > 0) {
          String cell = text.substring(1, second).replace("*", "").replace("`", "").strip();
          tables.add(new Candidate(line, cell, new Region(line, line, null)));
        }
      }
    }
    for(List<Candidate> stage : List.of(headings, bullets, tables)) {
      List<Candidate> exact = stage.stream().filter(c -> c.text().equalsIgnoreCase(name)).toList();
      List<Candidate> prefix = stage.stream()
          .filter(c -> c.text().regionMatches(true, 0, name, 0, name.length())).toList();
      if(prefix.isEmpty()) {
        continue;
      }
      if(exact.size() == 1) {
        return exact.get(0).region();
      }
      if(prefix.size() == 1) {
        return prefix.get(0).region();
      }
      throw new Failure("Name mehrdeutig: Z. " + join(prefix.stream().map(Candidate::line).toList()));
    }
    throw notFound("Name \"" + name + "\"");
  }

  /** Letzte Zeile des Aufzählungspunkts in Zeile {@code line}, höchstens {@code last} (Rangstufe 2). */
  private static int bulletEnd(TextLines lines, int line, int last) {
    int indentation = TextLines.indentation(lines.line(line));
    for(int k = line + 1; k <= last; k++) {
      if(lines.isCode(k)) {
        continue;
      }
      String text = lines.line(k);
      if(headingLevel(lines, k) > 0 || !TextLines.isEmpty(text) && TextLines.indentation(text) <= indentation) {
        return k - 1;
      }
    }
    return last;
  }

  private static boolean startsQuestion(String text) {
    if(!text.startsWith("**F")) {
      return false;
    }
    int i = 3;
    while(i < text.length() && text.charAt(i) >= '0' && text.charAt(i) <= '9') {
      i++;
    }
    return i > 3 && text.startsWith(" – ", i);
  }

  private static boolean startsPart(String text) {
    if(!text.startsWith("- Teil ")) {
      return false;
    }
    int i = 7;
    while(i < text.length() && text.charAt(i) >= '0' && text.charAt(i) <= '9') {
      i++;
    }
    return i > 7 && text.startsWith(" – ", i);
  }

  private static Region question(TextLines lines, Address.Question question) throws Failure {
    String start = "**" + question.number() + " – ";
    int first = 0;
    for(int line = 1; line <= lines.count() && first == 0; line++) {
      if(!lines.isCode(line) && lines.line(line).startsWith(start)) {
        first = line;
      }
    }
    if(first == 0) {
      throw notFound("Frage " + question.number());
    }
    int last = lines.count();
    for(int line = first + 1; line <= lines.count(); line++) {
      String text = lines.line(line);
      if(!lines.isCode(line) && (startsQuestion(text) || text.startsWith("## "))) {
        last = line - 1;
        break;
      }
    }
    if(question.head()) {
      for(int line = first + 1; line <= last; line++) {
        if(!lines.isCode(line) && startsPart(lines.line(line))) {
          return new Region(first, line - 1, null);
        }
      }
      return new Region(first, last, null);
    }
    if(question.part() == null) {
      return new Region(first, last, null);
    }
    String part = "- Teil " + question.part() + " – ";
    for(int line = first; line <= last; line++) {
      if(lines.isCode(line) || !lines.line(line).startsWith(part)) {
        continue;
      }
      for(int k = line + 1; k <= last; k++) {
        if(!lines.isCode(k) && startsPart(lines.line(k))) {
          return new Region(line, k - 1, null);
        }
      }
      return new Region(line, last, null);
    }
    throw notFound("Teil " + question.part());
  }

  private static Region plan(TextLines lines, String text) throws Failure {
    List<Integer> found = new ArrayList<>();
    for(int line = 1; line <= lines.count(); line++) {
      String content = lines.line(line);
      if(!lines.isCode(line) && content.startsWith("|") && content.contains(text)) {
        found.add(line);
      }
    }
    if(found.isEmpty()) {
      throw notFound("Plan-Text \"" + text + "\"");
    }
    return new Region(found.get(0), found.get(found.size() - 1), List.copyOf(found));
  }

  /** Schlüsselwörter, mit denen eine Zeile einer Beschreibung beginnen darf, um adressiert zu werden (5.2–5.4). */
  private static final Set<String> GEN_KEYWORDS = Set.of("use", "paket", "typ", "muster", "satz",
      "recherche", "vorlage", "klasse", "enum", "sealed", "drucker", "objekt", "schnittstelle");

  /** Wörter der Zeile, getrennt durch Leerzeichen. */
  private static String[] gwords(String line) {
    String body = TextLines.afterIndentation(line).strip();
    return body.isEmpty() ? new String[0] : body.split(" +");
  }

  /** Bereich der Deklaration ab Zeile {@code line} bis höchstens {@code last} (Stufe 2, 11.6). */
  private static Region genRegion(TextLines lines, int line, int last) throws Failure {
    int indentation = TextLines.indentation(lines.line(line));
    String keyword = gwords(lines.line(line))[0];
    int end = line;
    if(keyword.equals("muster") || keyword.equals("vorlage")) {
      for(int k = line + 1; k <= last; k++) {
        String[] words = gwords(lines.line(k));
        if(words.length == 1 && words[0].equals("ende") && TextLines.indentation(lines.line(k)) == indentation) {
          return new Region(line, k, null);
        }
      }
      throw new Failure("Adresse ohne ende: Z. " + line);
    }
    for(int k = line + 1; k <= last; k++) {
      String text = lines.line(k);
      if(TextLines.isEmpty(text)) {
        continue;
      }
      if(TextLines.indentation(text) <= indentation) {
        break;
      }
      end = k;
    }
    return new Region(line, end, null);
  }

  /** Wörter, mit denen ein Block bis zum nächsten {@code ende} beginnt; seine Zeilen sind Text. */
  private static final Set<String> GEN_BLOCKS = Set.of("muster", "vorlage", "doc", "methode");

  /**
   * Die Zeilen, die im Rumpf eines {@code muster}-, {@code vorlage}-, {@code doc}- oder {@code methode}-Blocks
   * stehen (bis zum ersten {@code ende}, wie im Leser); die öffnende Zeile und das {@code ende} gehören nicht dazu.
   * Index = Zeilennummer.
   */
  private static boolean[] genBodies(TextLines lines) {
    boolean[] body = new boolean[lines.count() + 2];
    for(int line = 1; line <= lines.count(); line++) {
      String[] words = gwords(lines.line(line));
      if(words.length == 0 || !GEN_BLOCKS.contains(words[0])) {
        continue;
      }
      int k = line + 1;
      while(k <= lines.count() && !lines.line(k).strip().equals("ende")) {
        body[k++] = true;
      }
      line = k;
    }
    return body;
  }

  /**
   * Die Zeilen einer Beschreibung, wie die Regel für {@code @ gen} sie sieht: Aufrufe von Vorlagen sind durch die
   * erste Zeile ihres Ergebnisses ersetzt (11.6), Zeilen in Rümpfen sind leer. Index = Zeilennummer; {@code calls}
   * bekommt die Zeilen, die ersetzt wurden.
   */
  private static String[] genView(TextLines lines, Path root, String path, Set<Integer> calls) {
    boolean[] body = genBodies(lines);
    Map<Integer, String> results = Map.of();
    String prefix = Address.GEN_DIR + "/";
    if(root != null && path != null && path.startsWith(prefix)) {
      results = GenReader.aufrufErgebnisse(root.resolve(Address.GEN_DIR), path.substring(prefix.length()),
          lines.text());
    }
    String[] view = new String[lines.count() + 1];
    for(int line = 1; line <= lines.count(); line++) {
      String call = body[line] ? null : results.get(line);
      if(call != null) {
        calls.add(line);
      }
      view[line] = body[line] ? "" : call != null ? call : lines.line(line);
    }
    return view;
  }

  /**
   * Name der Deklaration: zweites Wort; bei {@code vorlage} der Teil davon vor {@code (}, bei {@code objekt} und
   * {@code schnittstelle} der Teil vor {@code <} (Stufe 2b, 7).
   */
  private static String genName(String[] words) {
    int paren = words[1].indexOf('(');
    if(words[0].equals("vorlage") && paren >= 0) {
      return words[1].substring(0, paren);
    }
    int angle = words[1].indexOf('<');
    if((words[0].equals("objekt") || words[0].equals("schnittstelle")) && angle >= 0) {
      return words[1].substring(0, angle);
    }
    return words[1];
  }

  private static Region gen(TextLines lines, String name, Path root, String path) throws Failure {
    int dot = name.indexOf('.');
    String head = dot < 0 ? name : name.substring(0, dot);
    String record = dot < 0 ? null : name.substring(dot + 1);
    Set<Integer> calls = new HashSet<>();
    String[] view = genView(lines, root, path, calls);
    List<Integer> hits = new ArrayList<>();
    for(int line = 1; line <= lines.count(); line++) {
      String[] words = gwords(view[line]);
      if(words.length >= 2 && GEN_KEYWORDS.contains(words[0]) && genName(words).equals(head)) {
        hits.add(line);
      }
    }
    if(hits.size() > 1) {
      throw new Failure("Adresse mehrdeutig: Z. " + join(hits));
    }
    if(hits.isEmpty() || record != null && !gwords(view[hits.get(0)])[0].equals("sealed")) {
      throw notFound("gen " + name);
    }
    Region outer = calls.contains(hits.get(0)) ? new Region(hits.get(0), hits.get(0), null)
        : genRegion(lines, hits.get(0), lines.count());
    if(record == null) {
      return outer;
    }
    int childIndentation = -1;
    List<Integer> found = new ArrayList<>();
    for(int line = outer.first() + 1; line <= outer.last(); line++) {
      String text = view[line];
      if(TextLines.isEmpty(text)) {
        continue;
      }
      int indentation = TextLines.indentation(text);
      if(childIndentation < 0) {
        childIndentation = indentation;
      }
      if(indentation != childIndentation) {
        continue;
      }
      String[] words = gwords(text);
      boolean nested = words.length >= 2 && words[0].equals("sealed");
      if(words[0].equals(record) && !words[0].equals("gemeinsam") || nested && words[1].equals(record)) {
        found.add(line);
      }
    }
    if(found.size() > 1) {
      throw new Failure("Adresse mehrdeutig: Z. " + join(found));
    }
    if(found.isEmpty()) {
      throw notFound("gen " + name);
    }
    return calls.contains(found.get(0)) ? new Region(found.get(0), found.get(0), null)
        : genRegion(lines, found.get(0), outer.last());
  }
}
