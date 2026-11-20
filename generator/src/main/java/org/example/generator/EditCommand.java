package org.example.generator;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.CharacterCodingException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.example.generator.ChangeList.Action;
import org.example.generator.ChangeList.Block;
import org.example.generator.ChangeList.Kind;
import org.example.generator.ChangeList.Replace;
import org.example.generator.Regions.Region;

/**
 * Wendet die Blöcke einer Änderungsliste an ({@code ippgen edit}, Entwurf 4.2 *Pfade*, 4.5, 4.6, 4.8, 4.10) und
 * schreibt die geänderten Zieldateien.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Jede Zieldatei wird beim ersten Block, der sie braucht, gelesen und als {@code FileState} unter ihrem echten
 * Pfad gemerkt; zwei Adressen auf dieselbe Datei teilen sich so einen Stand. Für jeden Block wird der Bereich auf
 * dem aktuellen Stand neu bestimmt ({@link Regions}), dann die Änderung als neuer Text berechnet. Erst wenn der
 * Block ganz gelingt, ersetzt der neue Text den Stand; ein gescheiterter Block ({@link Failure}) ändert nichts,
 * und die folgenden Blöcke laufen weiter (Alles oder nichts, Entwurf 4.5).
 *
 * <p>Geschrieben wird nur, wenn kein Block scheitert: zuerst jede neue Fassung in eine Hilfsdatei neben der
 * Zieldatei, mit den POSIX-Rechten der Zieldatei, wo es sie gibt, dann je eine Umbenennung (wo möglich atomar).
 * Beides geht über {@link Store}, damit Tests Schreibfehler nachstellen können.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html">
 *       Files.move</a> ({@code ATOMIC_MOVE}, {@code REPLACE_EXISTING})
 *   <li><a href="https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Path.html">
 *       Path.toRealPath</a> (echter Pfad mit aufgelösten Links)
 *   <li><a href="https://danluu.com/file-consistency/">Dan Luu – Files are hard</a> (warum erst eine Hilfsdatei,
 *       dann umbenennen)
 *   <li>Suchbegriffe: "atomic file replace write rename", "all-or-nothing batch edit"
 * </ul>
 */
final class EditCommand {
  /** Die gewöhnliche {@link Store}: Hilfsdatei neben der Zieldatei, dann Umbenennung. */
  static final Store FILES = new FileStore();

  private static final String OUTSIDE = "Pfad außerhalb von --root und --allow";
  private static final String TARGET = "Ziel: ";
  private static final int MAX_WIDTH = 120;
  private static final String NO_WRAP = "(kein Umbruch: keine .md-Datei)";
  private static final String UNWRAPPED = "Absatz nicht umbrochen (Markdown-Struktur)";
  /** Grund, wenn {@code ippgen} ohne JDK läuft und eine Java-Adresse bestimmen soll (Entwurf 4.8). */
  static final String NO_JDK = "kein JDK: Modul jdk.compiler fehlt";
  private static final boolean JDK = ModuleLayer.boot().findModule("jdk.compiler").isPresent();

  private final Path root;
  private final List<Path> bases = new ArrayList<>();
  private final List<Path> realBases = new ArrayList<>();
  private final boolean dryRun;
  private final PrintStream out;
  private final Store store;
  private final Map<Path, FileState> files = new LinkedHashMap<>();
  private final Map<Path, Failure> broken = new HashMap<>();

  /** Ein Block scheitert mit dem Grund {@code reason} (Entwurf 4.8, *Gründe*). */
  static final class Failure extends Exception {
    private final String reason;

    Failure(String reason) {
      super(reason, null, false, false);
      this.reason = reason;
    }

    String reason() {
      return reason;
    }
  }

  /** Ein Ordner aus {@code --root} und {@code --allow} hat keinen echten Pfad; {@code index} zählt ab 0. */
  static final class NoFolder extends Exception {
    private final int index;

    NoFolder(int index, IOException cause) {
      super("kein Ordner: " + index, cause);
      this.index = index;
    }

    int index() {
      return index;
    }
  }

  /** Schreibt neue Fassungen: erst eine Hilfsdatei je Zieldatei, dann die Umbenennung auf die Zieldatei. */
  interface Store {
    /** Legt eine neue Datei mit {@code content} im Ordner von {@code target} an und gibt ihren Pfad zurück. */
    Path writeTemp(Path target, byte[] content) throws IOException;

    /** Ersetzt {@code target} durch {@code temp}. */
    void replace(Path temp, Path target) throws IOException;
  }

  /** Die gewöhnliche {@link Store} auf dem Dateisystem. */
  private static final class FileStore implements Store {
    @Override
    public Path writeTemp(Path target, byte[] content) throws IOException {
      Path temp = Files.createTempFile(target.getParent(), "." + target.getFileName() + ".", ".ippgen");
      try {
        Files.write(temp, content);
        if(Files.exists(target) && Files.getFileAttributeView(target, PosixFileAttributeView.class) != null) {
          Files.setPosixFilePermissions(temp, Files.getPosixFilePermissions(target));
        }
      }
      catch(IOException e) {
        Files.deleteIfExists(temp);
        throw e;
      }
      return temp;
    }

    @Override
    public void replace(Path temp, Path target) throws IOException {
      try {
        Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      }
      catch(AtomicMoveNotSupportedException e) {
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
      }
    }
  }

  /** Eine Zieldatei: echter Pfad, BOM, Zeilenenden, Inhalt beim Lesen und aktueller Stand (Entwurf 4.6). */
  private static final class FileState {
    final Path real;
    final boolean bom;
    final boolean crlf;
    final String original;
    String state;

    FileState(Path real, boolean bom, boolean crlf, String original) {
      this.real = real;
      this.bom = bom;
      this.crlf = crlf;
      this.original = original;
      this.state = original;
    }

    boolean isMarkdown() {
      return real.getFileName().toString().endsWith(".md");
    }

    byte[] bytes() {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      if(bom) {
        bytes.writeBytes(new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
      }
      bytes.writeBytes((crlf ? state.replace("\n", "\r\n") : state).getBytes(UTF_8));
      return bytes.toByteArray();
    }
  }

  /**
   * Neuer Stand einer Datei nach einem Block.
   *
   * @param changed die geänderten Zeilen (Entwurf 4.7, 4.8)
   * @param mark die Stelle, deren Zeile die {@code ok}-Zeile nennt, oder -1, wenn sie in einer anderen Datei liegt
   * @param unwrapped erste Zeilen der Absätze, die wegen der Markdown-Struktur nicht umbrochen wurden
   */
  private record Change(FileState file, String state, SortedSet<Integer> changed, int mark, List<Integer> unwrapped) {
    Change(FileState file, String state, SortedSet<Integer> changed, int mark) {
      this(file, state, changed, mark, List.of());
    }
  }

  /** Ergebnis eines gelungenen Blocks: Datei der Adresszeile, ggf. das Ziel, die Änderungen. */
  private record Outcome(FileState file, String target, List<Change> changes) {
  }

  /** Ein Bereich und, bei einer Java-Adresse, ihre Deklaration (sonst {@code null}). */
  private record Place(Region region, JavaRegions.Declaration java) {
  }

  /** Eine Warnung zu einer Zeile; {@code order} 0 für die Längenwarnung, 1 für den Absatz. */
  private record Warning(int line, int order, String text) {
  }

  /** Text nach einem Einfügen; {@code start} ist die Stelle des ersten eingefügten Zeichens. */
  private record Insertion(String state, int start, int length) {
  }

  /** Text nach einem Löschen; {@code removed} ist 1, wenn danach eine doppelte Leerzeile entfernt wurde. */
  private record Deletion(String state, int removed) {
  }

  /**
   * @param root der Ordner aus {@code --root}, absolut
   * @param allows die Ordner aus {@code --allow}, absolut
   * @param dryRun {@code --dry-run}
   * @param out Ziel der Rückmeldung
   * @param store wie geschrieben wird
   * @throws NoFolder wenn ein Ordner keinen echten Pfad hat; der Index zählt {@code root} als 0
   */
  EditCommand(Path root, List<Path> allows, boolean dryRun, PrintStream out, Store store) throws NoFolder {
    this.root = root.toAbsolutePath().normalize();
    bases.add(this.root);
    for(Path allow : allows) {
      bases.add(allow.toAbsolutePath().normalize());
    }
    for(int k = 0; k < bases.size(); k++) {
      try {
        realBases.add(bases.get(k).toRealPath());
      }
      catch(IOException e) {
        throw new NoFolder(k, e);
      }
    }
    this.dryRun = dryRun;
    this.out = out;
    this.store = store;
  }

  private void print(String line) {
    out.print(line + "\n");
  }

  /** Wendet die Blöcke an, meldet jedes Ergebnis und schreibt ggf.; gibt den Exit-Code zurück (0 oder 1). */
  int run(List<Block> blocks) {
    int failures = 0;
    for(Block block : blocks) {
      try {
        Outcome outcome = apply(block);
        List<Change> changes = new ArrayList<>();
        boolean noWrap = false;
        for(Change change : outcome.changes()) {
          boolean markdown = change.file().isMarkdown();
          noWrap |= block.wrap() > 0 && !markdown;
          changes.add(block.wrap() > 0 && markdown ? wrap(change, block.wrap()) : change);
        }
        int line = 0;
        for(Change change : changes) {
          change.file().state = change.state();
          if(change.mark() >= 0) {
            line = new TextLines(change.state()).lineAfter(change.mark());
          }
        }
        String ok = "ok  " + block.number() + "  " + block.addressText() + "  Z. " + line;
        ok += outcome.target() == null ? "" : "  → " + outcome.target();
        print(noWrap ? ok + "  " + NO_WRAP : ok);
        for(Change change : changes) {
          warn(block, change, change.file() == outcome.file() ? null : outcome.target());
        }
      }
      catch(Failure failure) {
        failures++;
        print("FEHL  " + block.number() + "  " + block.addressText() + "  " + failure.reason());
      }
    }
    if(failures > 0) {
      print("nichts geschrieben: " + failures + " Fehler");
      return 1;
    }
    if(dryRun) {
      print("geprüft: " + blocks.size() + " Blöcke, nichts geschrieben (--dry-run)");
      return 0;
    }
    return write(blocks.size());
  }

  /** Bricht die geänderten Absätze einer {@code .md}-Datei neu um (Entwurf 4.7). */
  private static Change wrap(Change change, int width) {
    Rewrap.Result result = Rewrap.apply(change.state(), change.changed(), change.mark(), width);
    return new Change(change.file(), result.state(), result.changed(), result.mark(), result.unwrapped());
  }

  /**
   * Warnungen zu den Zeilen einer {@code .md}-Datei (Entwurf 4.8, *Warnungen*): aufsteigend nach Zeile, bei
   * gleicher Zeile zuerst die Längenwarnung.
   */
  private void warn(Block block, Change change, String target) {
    if(!change.file().isMarkdown()) {
      return;
    }
    TextLines lines = new TextLines(change.state());
    List<Warning> warnings = new ArrayList<>();
    for(int line : change.changed()) {
      String text = lines.line(line);
      int width = TextLines.width(text);
      boolean table = TextLines.afterIndentation(text).startsWith("|");
      if(width > MAX_WIDTH && !table) {
        warnings.add(new Warning(line, 0, width + " Zeichen (> " + MAX_WIDTH + ")"));
      }
    }
    for(int line : change.unwrapped()) {
      warnings.add(new Warning(line, 1, UNWRAPPED));
    }
    warnings.sort(Comparator.comparingInt(Warning::line).thenComparingInt(Warning::order));
    for(Warning warning : warnings) {
      String text = "WARN  " + block.number() + "  Z. " + warning.line() + "  " + warning.text();
      print(target == null ? text : text + "  in " + target);
    }
  }

  private Outcome apply(Block block) throws Failure {
    Address address = block.address();
    FileState file = open(address.path());
    TextLines lines = new TextLines(file.state);
    boolean core = block.body() instanceof Action action && action.kind() == Kind.ERSETZE;
    Place place = place(lines, address, core);
    return switch(block.body()) {
      case Replace replace -> replace(file, lines, place.region(), replace);
      case Action action -> action(file, lines, place, action);
    };
  }

  /** Bereich einer Form; bei einer Java-Adresse der Kernbereich ({@code core}) oder der volle Bereich (4.11). */
  private Place place(TextLines lines, Address address, boolean core) throws Failure {
    Address.Form form = address.form();
    if(form instanceof Address.Java java) {
      if(!JDK) {
        throw new Failure(NO_JDK);
      }
      JavaRegions.Declaration declaration = JavaRegions.find(lines, java.member(), core);
      return new Place(declaration.region(), declaration);
    }
    return new Place(Regions.find(lines, form, root, address.path()), null);
  }

  // ---------------------------------------------------------------------------------------------------------
  // Pfade und Lesen (Entwurf 4.2 *Pfade*, 4.6)

  private FileState open(String pathText) throws Failure {
    Path normal;
    try {
      normal = root.resolve(pathText).toAbsolutePath().normalize();
    }
    catch(InvalidPathException e) {
      throw new Failure("Datei fehlt");
    }
    if(!under(normal, bases)) {
      throw new Failure(OUTSIDE);
    }
    if(!Files.isRegularFile(normal)) {
      throw new Failure("Datei fehlt");
    }
    Path real;
    try {
      real = normal.toRealPath();
    }
    catch(IOException e) {
      throw new Failure("Datei fehlt");
    }
    FileState file = files.get(real);
    byte[] bytes = null;
    if(file == null && !broken.containsKey(real)) {
      try {
        bytes = Files.readAllBytes(real);
      }
      catch(IOException e) {
        throw new Failure("Datei nicht lesbar");
      }
    }
    if(!under(real, realBases)) {
      throw new Failure(OUTSIDE);
    }
    if(broken.containsKey(real)) {
      throw broken.get(real);
    }
    if(file == null) {
      try {
        file = load(real, bytes);
      }
      catch(Failure failure) {
        broken.put(real, failure);
        throw failure;
      }
      files.put(real, file);
    }
    return file;
  }

  private static boolean under(Path path, List<Path> bases) {
    return bases.stream().anyMatch(path::startsWith);
  }

  private static FileState load(Path real, byte[] bytes) throws Failure {
    boolean bom = bytes.length >= 3 && bytes[0] == (byte) 0xEF && bytes[1] == (byte) 0xBB && bytes[2] == (byte) 0xBF;
    String text;
    try {
      text = ChangeList.utf8(bytes, bom ? 3 : 0);
    }
    catch(CharacterCodingException e) {
      throw new Failure("kein UTF-8");
    }
    boolean crlf = text.indexOf('\r') >= 0;
    if(crlf) {
      for(int i = 0; i < text.length(); i++) {
        char c = text.charAt(i);
        boolean loneCr = c == '\r' && (i + 1 == text.length() || text.charAt(i + 1) != '\n');
        boolean loneLf = c == '\n' && (i == 0 || text.charAt(i - 1) != '\r');
        if(loneCr || loneLf) {
          throw new Failure("gemischte Zeilenenden");
        }
      }
      text = text.replace("\r\n", "\n");
    }
    return new FileState(real, bom, crlf, text);
  }

  // ---------------------------------------------------------------------------------------------------------
  // SEARCH/REPLACE (Entwurf 4.4, 4.5)

  /** Die Textstücke des Bereichs als Stellen {@code [von, bis)}: eines, oder bei Plan-Zeilen eines je Zeile. */
  private static List<int[]> pieces(TextLines lines, Region region) {
    if(region.isPlan()) {
      return region.planLines().stream().map(l -> new int[] {lines.start(l), lines.endWithBreak(l)}).toList();
    }
    int from = lines.start(region.first());
    int to = region.last() >= region.first() ? lines.endWithBreak(region.last()) : from;
    return List.<int[]>of(new int[] {from, to});
  }

  private Outcome replace(FileState file, TextLines lines, Region region, Replace replace) throws Failure {
    String text = file.state;
    String search = replace.search();
    List<Integer> hits = new ArrayList<>();
    for(int[] piece : pieces(lines, region)) {
      int from = piece[0];
      while(true) {
        int at = text.indexOf(search, from);
        if(at < 0 || at + search.length() > piece[1]) {
          break;
        }
        hits.add(at);
        from = at + 1;
      }
    }
    if(hits.isEmpty()) {
      throw new Failure("Suchtext 0-mal im Bereich " + region.lage() + nearest(lines, region, search));
    }
    if(hits.size() > 1) {
      List<Integer> hitLines = hits.stream().map(lines::lineOf).distinct().toList();
      throw new Failure("Suchtext " + hits.size() + "-mal im Bereich: Z. " + Regions.join(hitLines));
    }
    int at = hits.get(0);
    String replacement = replace.replacement();
    String state = text.substring(0, at) + replacement + text.substring(at + search.length());
    TextLines after = new TextLines(state);
    SortedSet<Integer> changed = new TreeSet<>();
    int line = after.lineAfter(at);
    if(replacement.isEmpty()) {
      if(after.count() > 0) {
        changed.add(line);
      }
    }
    else {
      changed.addAll(range(line, after.lineOf(at + replacement.length() - 1) - line + 1));
    }
    return new Outcome(file, null, List.of(new Change(file, state, changed, at)));
  }

  /** Der Zusatz {@code ; nächste: Z. <z>: <Zeile>} bei 0 Vorkommen (Entwurf 4.8), oder {@code ""}. */
  private static String nearest(TextLines lines, Region region, String search) {
    int lineBreak = search.indexOf('\n');
    String head = lineBreak < 0 ? search : search.substring(0, lineBreak);
    List<Integer> regionLines = region.lines();
    int low = 0;
    int high = TextLines.width(head);
    while(low < high) {
      int mid = (low + high + 1) >>> 1;
      String prefix = head.substring(0, head.offsetByCodePoints(0, mid));
      if(regionLines.stream().anyMatch(l -> lines.line(l).contains(prefix))) {
        low = mid;
      }
      else {
        high = mid - 1;
      }
    }
    if(low == 0) {
      return "";
    }
    String prefix = head.substring(0, head.offsetByCodePoints(0, low));
    int line = regionLines.stream().filter(l -> lines.line(l).contains(prefix)).findFirst().orElseThrow();
    String text = lines.line(line);
    String shown = text.substring(0, text.offsetByCodePoints(0, Math.min(MAX_WIDTH, TextLines.width(text))));
    return "; nächste: Z. " + line + ": " + shown;
  }

  // ---------------------------------------------------------------------------------------------------------
  // Aktionen (Entwurf 4.10)

  /** Bei Plan-Zeilen genau eine Zeile als zusammenhängender Bereich, sonst der Bereich selbst. */
  private static Region single(Region region) throws Failure {
    if(!region.isPlan()) {
      return region;
    }
    if(region.planLines().size() != 1) {
      throw new Failure("Aktion braucht genau eine Plan-Zeile: Z. " + Regions.join(region.planLines()));
    }
    return new Region(region.first(), region.first(), null);
  }

  private Outcome action(FileState file, TextLines lines, Place place, Action action) throws Failure {
    Region region = single(place.region());
    String text = file.state;
    int from = lines.start(region.first());
    int to = region.last() >= region.first() ? lines.endWithBreak(region.last()) : from;
    return switch(action.kind()) {
      case ERSETZE -> inserted(file, text.substring(0, from) + text.substring(to), from, action.text());
      case DAVOR -> inserted(file, text, from, action.text());
      case DANACH -> inserted(file, text, to, action.text());
      case ANS_ENDE -> inserted(file, text, endPoint(lines, new Place(region, place.java())), action.text());
      case LOESCHE -> deleted(file, text, from, to);
      case KOPIERE, VERSCHIEBE -> copy(file, lines, from, to, action);
    };
  }

  /** Einfügestelle von {@code ans ende} (Entwurf 4.10, *Lage von ans ende*). */
  private static int endPoint(TextLines lines, Place place) throws Failure {
    JavaRegions.Declaration java = place.java();
    if(java != null) {
      if(!java.type()) {
        throw new Failure("ans ende nur für Java-Typen");
      }
      if(!java.closeAlone()) {
        throw new Failure("ans ende: schließende Klammer nicht allein auf ihrer Zeile");
      }
      return lines.start(java.closeLine());
    }
    Region region = place.region();
    for(int line = region.last(); line >= region.first(); line--) {
      if(!TextLines.isEmpty(lines.line(line))) {
        return lines.endWithBreak(line);
      }
    }
    return lines.start(region.first());
  }

  private static SortedSet<Integer> range(int first, int count) {
    SortedSet<Integer> lines = new TreeSet<>();
    for(int line = first; line < first + count; line++) {
      lines.add(line);
    }
    return lines;
  }

  /** Fügt {@code block} (ganze Zeilen) bei {@code at} ein, nach einem {@code \n} für eine letzte Zeile ohne. */
  private static Insertion insert(String text, int at, String block) {
    String lineBreak = at > 0 && at == text.length() && text.charAt(at - 1) != '\n' ? "\n" : "";
    String state = text.substring(0, at) + lineBreak + block + text.substring(at);
    return new Insertion(state, at + lineBreak.length(), lineBreak.length() + block.length());
  }

  /**
   * Löscht die ganzen Zeilen {@code [from, to)}. Sind danach die Zeile davor und die Zeile ab {@code from} beide
   * leer, wird die untere entfernt (Entwurf 4.10, *Leerzeilen beim Löschen*); {@code removed} zählt ihre Zeichen.
   */
  private static Deletion delete(String text, int from, int to) {
    String state = text.substring(0, from) + text.substring(to);
    if(from == to || from == 0 || from >= state.length()) {
      return new Deletion(state, 0);
    }
    String before = state.substring(state.lastIndexOf('\n', from - 2) + 1, from - 1);
    int lineEnd = state.indexOf('\n', from);
    int afterEnd = lineEnd < 0 ? state.length() : lineEnd + 1;
    String after = state.substring(from, lineEnd < 0 ? state.length() : lineEnd);
    if(TextLines.isEmpty(before) && TextLines.isEmpty(after)) {
      return new Deletion(state.substring(0, from) + state.substring(afterEnd), afterEnd - from);
    }
    return new Deletion(state, 0);
  }

  private static String wholeLines(List<String> text) {
    return text.stream().map(line -> line + "\n").collect(Collectors.joining());
  }

  private static Outcome inserted(FileState file, String base, int at, List<String> text) {
    Insertion insertion = insert(base, at, wholeLines(text));
    int line = new TextLines(insertion.state()).lineOf(insertion.start());
    Change change = new Change(file, insertion.state(), range(line, text.size()), insertion.start());
    return new Outcome(file, null, List.of(change));
  }

  private static Outcome deleted(FileState file, String text, int from, int to) {
    Deletion deletion = delete(text, from, to);
    TextLines after = new TextLines(deletion.state());
    SortedSet<Integer> changed = after.count() > 0 ? range(after.lineAfter(from), 1) : new TreeSet<>();
    return new Outcome(file, null, List.of(new Change(file, deletion.state(), changed, from)));
  }

  private Outcome copy(FileState file, TextLines lines, int from, int to, Action action) throws Failure {
    Address target = action.target();
    FileState targetFile;
    TextLines targetLines;
    int at;
    try {
      targetFile = open(target.path());
      targetLines = targetFile == file ? lines : new TextLines(targetFile.state);
      Place place = place(targetLines, target, false);
      Region region = single(place.region());
      at = switch(action.placement()) {
        case DAVOR -> targetLines.start(region.first());
        case DANACH -> region.last() >= region.first() ? targetLines.endWithBreak(region.last())
            : targetLines.start(region.first());
        default -> endPoint(targetLines, new Place(region, place.java()));
      };
    }
    catch(Failure failure) {
      throw new Failure(TARGET + failure.reason());
    }
    boolean same = targetFile == file;
    if(same && at >= from && at <= to) {
      throw new Failure("Ziel liegt im Bereich");
    }
    String text = file.state;
    String block = text.substring(from, to);
    if(!block.isEmpty() && !block.endsWith("\n")) {
      block += "\n";
    }
    int count = (int) block.chars().filter(c -> c == '\n').count();
    boolean move = action.kind() == Kind.VERSCHIEBE;
    if(same) {
      Insertion insertion = insert(text, at, block);
      String state = insertion.state();
      int start = insertion.start();
      int deletedAt = -1;
      if(move) {
        int shift = at < from ? insertion.length() : 0;
        Deletion deletion = delete(state, from + shift, to + shift);
        state = deletion.state();
        deletedAt = from + shift;
        if(start > deletedAt) {
          start -= to - from + deletion.removed();
        }
      }
      TextLines after = new TextLines(state);
      SortedSet<Integer> changed = range(after.lineAfter(start), count);
      if(move && after.count() > 0) {
        changed.add(after.lineAfter(deletedAt));
      }
      return new Outcome(file, action.targetText(), List.of(new Change(file, state, changed, start)));
    }
    Insertion insertion = insert(targetFile.state, at, block);
    int line = new TextLines(insertion.state()).lineAfter(insertion.start());
    Change targetChange = new Change(targetFile, insertion.state(), range(line, count), insertion.start());
    if(!move) {
      return new Outcome(file, action.targetText(), List.of(targetChange));
    }
    Deletion deletion = delete(text, from, to);
    TextLines rest = new TextLines(deletion.state());
    SortedSet<Integer> changed = rest.count() > 0 ? range(rest.lineAfter(from), 1) : new TreeSet<>();
    Change sourceChange = new Change(file, deletion.state(), changed, -1);
    return new Outcome(file, action.targetText(), List.of(sourceChange, targetChange));
  }

  // ---------------------------------------------------------------------------------------------------------
  // Schreiben (Entwurf 4.5)

  private int write(int blockCount) {
    List<FileState> changed = files.values().stream().filter(f -> !f.state.equals(f.original)).toList();
    Map<FileState, Path> temps = new LinkedHashMap<>();
    for(FileState file : changed) {
      try {
        temps.put(file, store.writeTemp(file.real, file.bytes()));
      }
      catch(IOException e) {
        deleteAll(temps.values());
        print("SCHREIBEN  " + file.real + "  " + reason(e));
        print("nichts geschrieben: 1 Fehler");
        return 1;
      }
    }
    for(int done = 0; done < changed.size(); done++) {
      FileState file = changed.get(done);
      try {
        store.replace(temps.get(file), file.real);
      }
      catch(IOException e) {
        deleteAll(changed.subList(done, changed.size()).stream().map(temps::get).toList());
        print("SCHREIBEN  " + file.real + "  " + reason(e));
        print("teilweise geschrieben: " + done + " von " + changed.size() + " Dateien");
        return 1;
      }
    }
    print("geschrieben: " + changed.size() + " Dateien, " + blockCount + " Blöcke");
    return 0;
  }

  private static String reason(IOException e) {
    return e.getClass().getSimpleName() + ": " + e.getMessage();
  }

  private static void deleteAll(Collection<Path> temps) {
    for(Path temp : temps) {
      try {
        Files.deleteIfExists(temp);
      }
      catch(IOException e) {
        // Eine übrig gebliebene Hilfsdatei ändert keine Zieldatei; die Meldung oben nennt schon den Fehler.
      }
    }
  }
}
