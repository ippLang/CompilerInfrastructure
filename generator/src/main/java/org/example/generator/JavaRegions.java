package org.example.generator;

import com.sun.source.tree.AnnotatedTypeTree;
import com.sun.source.tree.ArrayTypeTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.ParameterizedTypeTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.SourcePositions;
import com.sun.source.util.Trees;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.example.generator.EditCommand.Failure;
import org.example.generator.Regions.Region;

/**
 * Bestimmt den Bereich einer Java-Adresse ({@code <Typ>}, {@code <Typ>#<Mitglied>}, {@code <Typ>#<Mitglied>(…)})
 * auf einem Stand (Entwurf 4.11).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Der Stand wird vor jeder Suche mit dem Parser des JDK zerlegt ({@link JavacTask#parse()}, ohne Typen
 * aufzulösen); der erste Fehler des Parsers ergibt {@code Java nicht lesbar: Z. <Zeile>}. Typen werden über ihre
 * einfachen Namen von außen nach innen gesucht, Mitglieder unter den direkten Mitgliedern des Typs. Felder mit
 * derselben Anfangsstelle ({@code int a, b;}) bilden eine Deklaration. Die Felder, die der Parser für die
 * Komponenten eines Records anlegt, stehen im Kopf vor der öffnenden Klammer des Rumpfs und sind keine Mitglieder.
 *
 * <p>Die Stellen liefert {@link SourcePositions}: Der Anfang ist das erste Token der Deklaration (erste
 * Annotation, sonst erster Modifizierer), das Ende die Stelle nach ihrem letzten Zeichen. Ein eigener kleiner
 * Durchlauf ({@link Scan}) kennzeichnet Kommentare, damit Javadoc vor dem Anfang erkannt wird und damit Kommentare
 * auf geteilten Zeilen nicht als anderer Code zählen. Parametertypen werden aus dem Baum geschrieben (einfacher
 * Name, ohne Typargumente, mit {@code []}); ob ein letzter Parameter Varargs ist, zeigt {@code ...} im Text.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://docs.oracle.com/en/java/javase/21/docs/api/jdk.compiler/com/sun/source/util/JavacTask.html">
 *       JavacTask</a> ({@code parse()} ohne Analyse)
 *   <li><a href=
 *       "https://docs.oracle.com/en/java/javase/21/docs/api/jdk.compiler/com/sun/source/util/SourcePositions.html">
 *       SourcePositions</a> (Anfang und Ende eines Baums im Text)
 *   <li><a href="https://docs.oracle.com/javase/specs/jls/se21/html/jls-3.html#jls-3.7">JLS 3.7 – Comments</a> und
 *       <a href="https://docs.oracle.com/javase/specs/jls/se21/html/jls-3.html#jls-3.10.6">JLS 3.10.6 – Text
 *       Blocks</a> (was der Durchlauf über Kommentare und Literale beachten muss)
 *   <li>{@code graph_read} von DevTools (Vorbild für die Schreibweise {@code Typ#mitglied(Typ,Typ)} und den
 *       Kernbereich ab der ersten Annotation)
 *   <li>Suchbegriffe: "javac tree api source positions", "find method by signature javac parser"
 * </ul>
 */
final class JavaRegions {
  private static final String SHARED = "Deklaration teilt eine Zeile mit anderem Code";

  private JavaRegions() {
  }

  /**
   * Eine gefundene Deklaration.
   *
   * @param region der Bereich: Kernbereich oder voller Bereich (mit Javadoc), je nach Anfrage
   * @param type ob die Adresse einen Typ meint (nicht ein Mitglied)
   * @param closeLine bei einem Typ die Zeile seiner schließenden Klammer, sonst 0
   * @param closeAlone ob auf dieser Zeile vor der Klammer nur Leerraum steht (Entwurf 4.10, *Lage von
   *     {@code ans ende}*)
   */
  record Declaration(Region region, boolean type, int closeLine, boolean closeAlone) {
  }

  /** Eine Deklaration im Text: Stelle des ersten Tokens und Stelle nach dem letzten Zeichen. */
  private record Span(int start, int end) {
  }

  /** Eine Methode oder ein Konstruktor: Stelle und je Parameter die passenden Schreibweisen. */
  private record Method(Span span, List<Set<String>> parameters) {
  }

  /** Der zerlegte Stand: Baum, Stellen und Kommentare. */
  private record Parsed(CompilationUnitTree unit, SourcePositions positions, Scan scan) {
    Span span(Tree tree) {
      return new Span((int) positions.getStartPosition(unit, tree), (int) positions.getEndPosition(unit, tree));
    }
  }

  /**
   * Bestimmt die Deklaration der Java-Adresse {@code address} auf dem Stand {@code lines}.
   *
   * @param core {@code true} für den Kernbereich, {@code false} für den vollen Bereich mit Javadoc
   * @throws Failure mit einem Grund aus Entwurf 4.3, 4.8 oder 4.11
   */
  static Declaration find(TextLines lines, String address, boolean core) throws Failure {
    Parsed parsed = parse(lines);
    Scan scan = parsed.scan();
    int hash = address.indexOf('#');
    ClassTree type = type(parsed.unit(), hash < 0 ? address : address.substring(0, hash));
    Span span = hash < 0 ? parsed.span(type) : member(parsed, lines, type, address.substring(hash + 1));
    int start = core ? span.start() : scan.javadocBefore(span.start());
    int last = span.end() - 1;
    if(scan.otherCode(lines.start(lines.lineOf(start)), start)
        || scan.otherCode(span.end(), lines.end(lines.lineOf(last)))) {
      throw new Failure(SHARED);
    }
    Region region = new Region(lines.lineOf(start), lines.lineOf(last), null);
    if(hash >= 0) {
      return new Declaration(region, false, 0, false);
    }
    int closeLine = lines.lineOf(last);
    return new Declaration(region, true, closeLine, onlySpace(lines.text(), lines.start(closeLine), last));
  }

  /** Ob in {@code [from, to)} nur Leerraum steht (Leerzeichen und Tabulatoren, Entwurf, Kopf). */
  private static boolean onlySpace(String text, int from, int to) {
    for(int i = from; i < to; i++) {
      if(text.charAt(i) != ' ' && text.charAt(i) != '\t') {
        return false;
      }
    }
    return true;
  }

  private static Failure notFound(String what) {
    return new Failure("Adresse nicht gefunden: " + what);
  }

  /** Zerlegt den Stand; der erste Fehler des Parsers lässt den Block scheitern. */
  private static Parsed parse(TextLines lines) throws Failure {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    if(compiler == null) {
      throw new Failure(EditCommand.NO_JDK);
    }
    String text = lines.text();
    JavaFileObject source = new SimpleJavaFileObject(URI.create("string:///Ziel.java"), JavaFileObject.Kind.SOURCE) {
      @Override
      public CharSequence getCharContent(boolean ignoreEncodingErrors) {
        return text;
      }
    };
    DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    JavacTask task = (JavacTask) compiler.getTask(null, null, diagnostics, List.of("-proc:none"), null,
        List.of(source));
    CompilationUnitTree unit;
    try {
      unit = task.parse().iterator().next();
    }
    catch(IOException e) {
      throw new IllegalStateException("Text im Speicher nicht lesbar", e);
    }
    for(Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
      if(diagnostic.getKind() == Diagnostic.Kind.ERROR) {
        long position = diagnostic.getPosition();
        int line = position == Diagnostic.NOPOS ? 1 : lines.lineAfter((int) position);
        throw new Failure("Java nicht lesbar: Z. " + line);
      }
    }
    return new Parsed(unit, Trees.instance(task).getSourcePositions(), new Scan(text));
  }

  /** Sucht den Typ {@code name} ({@code Außen.Innen}) von außen nach innen. */
  private static ClassTree type(CompilationUnitTree unit, String name) throws Failure {
    List<? extends Tree> candidates = unit.getTypeDecls();
    ClassTree found = null;
    for(String part : name.split("\\.")) {
      found = null;
      for(Tree candidate : candidates) {
        if(candidate instanceof ClassTree type && type.getSimpleName().contentEquals(part)) {
          found = type;
          break;
        }
      }
      if(found == null) {
        throw notFound("Typ " + name);
      }
      candidates = found.getMembers();
    }
    return found;
  }

  /** Sucht das Mitglied {@code written} ({@code <Mitglied>} oder {@code <Mitglied>(<Parametertypen>)}). */
  private static Span member(Parsed parsed, TextLines lines, ClassTree type, String written) throws Failure {
    int open = written.indexOf('(');
    String name = open < 0 ? written : written.substring(0, open);
    int bodyStart = type.getKind() == Tree.Kind.RECORD ? parsed.scan().bodyStart(parsed.span(type).start()) : -1;
    Map<Integer, Span> fields = new LinkedHashMap<>();
    List<Integer> named = new ArrayList<>();
    List<Method> methods = new ArrayList<>();
    for(Tree tree : type.getMembers()) {
      if(tree instanceof VariableTree variable) {
        Span span = parsed.span(variable);
        if(span.start() < bodyStart) {
          continue;
        }
        fields.merge(span.start(), span, (a, b) -> new Span(a.start(), Math.max(a.end(), b.end())));
        if(variable.getName().contentEquals(name) && !named.contains(span.start())) {
          named.add(span.start());
        }
      }
      else if(tree instanceof MethodTree method && method.getName().contentEquals(name)) {
        List<Set<String>> parameters = new ArrayList<>();
        List<? extends VariableTree> declared = method.getParameters();
        for(int i = 0; i < declared.size(); i++) {
          parameters.add(forms(parsed, declared.get(i).getType(), i == declared.size() - 1));
        }
        methods.add(new Method(parsed.span(method), parameters));
      }
    }
    if(open < 0 && !named.isEmpty()) {
      if(named.size() > 1) {
        throw ambiguous(lines, named);
      }
      return fields.get(named.get(0));
    }
    List<Method> matching = methods;
    if(open >= 0) {
      String inside = written.substring(open + 1, written.length() - 1);
      List<String> wanted = inside.isEmpty() ? List.of() : List.of(inside.split(","));
      matching = methods.stream().filter(m -> matches(m.parameters(), wanted)).toList();
    }
    if(matching.isEmpty()) {
      throw notFound("Mitglied " + written);
    }
    if(matching.size() > 1) {
      throw ambiguous(lines, matching.stream().map(m -> m.span().start()).toList());
    }
    return matching.get(0).span();
  }

  /** {@code Name mehrdeutig} mit den ersten Zeilen der Kernbereiche der Kandidaten. */
  private static Failure ambiguous(TextLines lines, List<Integer> starts) {
    TreeSet<Integer> numbers = new TreeSet<>();
    for(int start : starts) {
      numbers.add(lines.lineOf(start));
    }
    return new Failure("Name mehrdeutig: Z. " + Regions.join(List.copyOf(numbers)));
  }

  private static boolean matches(List<Set<String>> parameters, List<String> wanted) {
    if(parameters.size() != wanted.size()) {
      return false;
    }
    for(int i = 0; i < wanted.size(); i++) {
      if(!parameters.get(i).contains(wanted.get(i))) {
        return false;
      }
    }
    return true;
  }

  /** Die Schreibweisen eines Parametertyps: eine, bei Varargs zwei ({@code T...} und {@code T[]}). */
  private static Set<String> forms(Parsed parsed, Tree type, boolean last) {
    String plain = simple(type);
    if(last && type instanceof ArrayTypeTree array) {
      int after = parsed.scan().nextCode(parsed.span(array.getType()).end());
      if(after >= 0 && parsed.scan().text.startsWith("...", after)) {
        return Set.of(plain, simple(array.getType()) + "...");
      }
    }
    return Set.of(plain);
  }

  /** Ein Typ als einfacher Name ohne Typargumente, Annotationen und Leerraum, mit {@code []} je Dimension. */
  private static String simple(Tree type) {
    return switch(type) {
      case ArrayTypeTree array -> simple(array.getType()) + "[]";
      case ParameterizedTypeTree generic -> simple(generic.getType());
      case AnnotatedTypeTree annotated -> simple(annotated.getUnderlyingType());
      case MemberSelectTree select -> select.getIdentifier().toString();
      case IdentifierTree identifier -> identifier.getName().toString();
      default -> type.toString().replaceAll("\\s", "");
    };
  }

  /** Kennzeichnet Kommentare im Text und findet darin Javadoc, Code-Zeichen und die Klammer eines Rumpfs. */
  private static final class Scan {
    private final String text;
    /** Je Zeichen der Anfang seines Kommentars, oder -1, wenn es zu keinem Kommentar gehört. */
    private final int[] comment;

    Scan(String text) {
      this.text = text;
      comment = new int[text.length()];
      Arrays.fill(comment, -1);
      int i = 0;
      while(i < text.length()) {
        if(text.startsWith("//", i)) {
          int end = text.indexOf('\n', i);
          i = mark(i, end < 0 ? text.length() : end);
        }
        else if(text.startsWith("/*", i)) {
          int end = text.indexOf("*/", i + 2);
          i = mark(i, end < 0 ? text.length() : end + 2);
        }
        else if(text.startsWith("\"\"\"", i)) {
          i = literalEnd(i + 3, "\"\"\"");
        }
        else if(text.charAt(i) == '"' || text.charAt(i) == '\'') {
          i = literalEnd(i + 1, String.valueOf(text.charAt(i)));
        }
        else {
          i++;
        }
      }
    }

    private int mark(int from, int to) {
      Arrays.fill(comment, from, to, from);
      return to;
    }

    /** Stelle nach dem Ende eines Literals, das bei {@code from} weitergeht und mit {@code close} endet. */
    private int literalEnd(int from, String close) {
      int i = from;
      while(i < text.length()) {
        if(text.charAt(i) == '\\') {
          i += 2;
        }
        else if(text.startsWith(close, i)) {
          return i + close.length();
        }
        else {
          i++;
        }
      }
      return text.length();
    }

    private boolean isCode(int i) {
      return comment[i] < 0 && !Character.isWhitespace(text.charAt(i));
    }

    /** Die erste Stelle ab {@code from} mit Code, oder -1. */
    int nextCode(int from) {
      for(int i = Math.max(from, 0); i < text.length(); i++) {
        if(isCode(i)) {
          return i;
        }
      }
      return -1;
    }

    /** Ob in {@code [from, to)} anderer Code steht als {@code ,} und {@code ;}. */
    boolean otherCode(int from, int to) {
      for(int i = from; i < to; i++) {
        if(isCode(i) && text.charAt(i) != ',' && text.charAt(i) != ';') {
          return true;
        }
      }
      return false;
    }

    /** Der Anfang des Javadoc-Kommentars direkt vor {@code start} (dazwischen nur Leerraum), sonst {@code start}. */
    int javadocBefore(int start) {
      int i = start - 1;
      while(i >= 0 && comment[i] < 0 && Character.isWhitespace(text.charAt(i))) {
        i--;
      }
      if(i < 0 || comment[i] < 0) {
        return start;
      }
      int begin = comment[i];
      return text.startsWith("/**", begin) && !text.startsWith("/**/", begin) ? begin : start;
    }

    /** Die öffnende Klammer des Rumpfs eines Typs ab {@code start}: die erste außerhalb runder Klammern. */
    int bodyStart(int start) {
      int depth = 0;
      for(int i = start; i < text.length(); i++) {
        if(!isCode(i)) {
          continue;
        }
        switch(text.charAt(i)) {
          case '(' -> depth++;
          case ')' -> depth--;
          case '{' -> {
            if(depth == 0) {
              return i;
            }
          }
          default -> {
          }
        }
      }
      return text.length();
    }
  }
}
