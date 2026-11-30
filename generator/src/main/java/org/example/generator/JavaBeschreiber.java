package org.example.generator;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.ImportTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.TypeParameterTree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.SourcePositions;
import com.sun.source.util.TreeScanner;
import com.sun.source.util.Trees;
import java.io.IOException;
import java.io.StringWriter;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;

/**
 * Liest eine Java-Datei und schreibt ihre Beschreibung für {@code ippgen beschreibe} (Entwurf Beschreibe, 4 und 5).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Der Parser des JDK ({@link JavacTask#parse()}) liefert den Baum, {@link SourcePositions} Anfang und Ende jedes
 * Knotens. Jeder Text, der in die Beschreibung geht, wird aus dem Dateitext geschnitten; Kommentare liest die
 * Klasse aus dem Text zwischen zwei Knoten ({@link Quelle#luecke}). Die Fälle aus 5.5 werden in der Reihenfolge
 * ihrer Nummern geprüft; der erste Treffer endet mit {@link Nicht}. Bei verschachtelten Typen heißt ein Treffer nur
 * "nicht strukturell": Der Typ kommt in den wörtlichen Rest. Enum-Konstanten erkennt die Klasse daran, dass ihr
 * Text mit ihrem Namen beginnt und danach {@code (}, {@code ,}, {@code ;}, <code>{</code> oder <code>}</code> folgt;
 * Record-Komponenten daran, dass sie vor der <code>{</code> des Rumpfs stehen.
 */
final class JavaBeschreiber {
  private static final String KOPF = "// ERZEUGT aus ";
  private static final Pattern NAME = Pattern.compile("[\\p{L}_$][\\p{L}\\p{N}_$]*");
  private static final Pattern TYPNAME =
      Pattern.compile("[\\p{L}_$][\\p{L}\\p{N}_$]*(?:\\.[\\p{L}_$][\\p{L}\\p{N}_$]*)*");
  private static final Set<String> PRIMITIVE =
      Set.of("int", "long", "short", "byte", "char", "boolean", "float", "double", "void");
  private static final Set<String> MODIFIKATOREN = Set.of(
      "public", "protected", "private", "static", "final", "abstract", "sealed", "non-sealed", "strictfp");

  /** Ein Fall aus 5.5 mit seinem Grund. */
  static final class Nicht extends Exception {
    private static final long serialVersionUID = 1L;

    Nicht(String grund) {
      super(grund, null, false, false);
    }
  }

  /**
   * Ergebnis für eine Eingabedatei.
   *
   * @param grund Grund nach 5.5, oder {@code null}, wenn beschrieben
   * @param paket Paket des obersten Typs
   * @param typ Name des obersten Typs
   * @param gen Text der Beschreibung
   * @param typen Text der Kopie von {@code typen.gen}
   */
  record Ergebnis(String grund, String paket, String typ, String gen, String typen) {
    static Ergebnis nicht(String grund) {
      return new Ergebnis(grund, null, null, null, null);
    }
  }

  private record Geparst(CompilationUnitTree cu, SourcePositions sp, String fehler) {}

  /** Eine Stelle mit Typen, deren einfache Namen aufgelöst werden (5.4). */
  private record TypStelle(String text, Set<String> lokal, Map<String, String> importe) {}

  /** Javadoc in der Form aus 5.1: einzeilig mit einem Text, sonst die Zeilen ohne {@code  * }. */
  private record DocForm(boolean einzeilig, List<String> zeilen) {}

  /** Ein strukturelles Member: Platz im Rahmen und Zeilen der Beschreibung. */
  private record Struktur(int platz, List<String> zeilen) {}

  private final Path datei;
  private final Quelle q;
  private final CompilationUnitTree cu;
  private final SourcePositions sp;
  private final String paket;
  private final Set<String> eigene = new HashSet<>();
  private final Map<String, String> importe = new HashMap<>();
  private final List<TypStelle> stellen = new ArrayList<>();

  private JavaBeschreiber(Path datei, String text, Geparst g) {
    this.datei = datei;
    this.q = new Quelle(text);
    this.cu = g.cu();
    this.sp = g.sp();
    this.paket = cu.getPackageName() == null ? null : cu.getPackageName().toString();
  }

  /**
   * Beschreibt eine Eingabedatei.
   *
   * @param datei die Datei (für ihren Namen und ihren Ordner)
   * @param text ihr Text, mit {@code \n}
   * @param typenGen der Text von {@code common/typen.gen}
   */
  static Ergebnis beschreibe(Path datei, String text, String typenGen) {
    String name = datei.getFileName().toString();
    if(name.equals("package-info.java") || name.equals("module-info.java")) {
      return Ergebnis.nicht(name.substring(0, name.length() - 5));
    }
    Geparst g = parse(text, name);
    if(g.fehler() != null) {
      return Ergebnis.nicht(g.fehler());
    }
    try {
      return new JavaBeschreiber(datei, text, g).run(typenGen);
    }
    catch(Nicht n) {
      return Ergebnis.nicht(n.getMessage());
    }
  }

  private static Geparst parse(String text, String name) {
    DiagnosticCollector<JavaFileObject> dc = new DiagnosticCollector<>();
    JavaFileObject fo = new SimpleJavaFileObject(URI.create("string:///" + name), JavaFileObject.Kind.SOURCE) {
      @Override
      public CharSequence getCharContent(boolean ignoreEncodingErrors) {
        return text;
      }
    };
    JavacTask task = (JavacTask) ToolProvider.getSystemJavaCompiler()
        .getTask(new StringWriter(), null, dc, List.of("-proc:none"), null, List.of(fo));
    CompilationUnitTree cu;
    try {
      cu = task.parse().iterator().next();
    }
    catch(IOException e) {
      return new Geparst(null, null, "Syntax Z. 1");
    }
    for(Diagnostic<? extends JavaFileObject> d : dc.getDiagnostics()) {
      if(d.getKind() == Diagnostic.Kind.ERROR) {
        return new Geparst(null, null, "Syntax Z. " + Math.max(1, d.getLineNumber()));
      }
    }
    return new Geparst(cu, Trees.instance(task).getSourcePositions(), null);
  }

  // ---------------------------------------------------------------- oberster Typ

  private Ergebnis run(String typenGen) throws Nicht {
    List<ClassTree> typen = new ArrayList<>();
    for(Tree t : cu.getTypeDecls()) {
      if(t instanceof ClassTree c) {
        typen.add(c);
      }
    }
    if(typen.size() != 1) {
      throw new Nicht("nicht genau ein Typ");
    }
    if(cu.getPackage() == null) {
      throw new Nicht("ohne paket");
    }
    ClassTree ct = typen.get(0);
    kopfPruefen(ct, true);
    for(ImportTree imp : cu.getImports()) {
      if(imp.isStatic() || imp.getQualifiedIdentifier().toString().endsWith(".*")) {
        throw new Nicht("Import Z. " + q.zeile(start(imp)));
      }
    }
    int jd = obersteLuecken(ct);
    DocForm doc = null;
    if(jd >= 0) {
      doc = docForm(jd, q.kommentarEnde(jd), "");
      if(doc == null) {
        throw new Nicht("Javadoc Z. " + q.zeile(jd));
      }
    }
    new TreeScanner<Void, Void>() {
      @Override
      public Void visitClass(ClassTree node, Void unused) {
        if(!node.getSimpleName().isEmpty()) {
          eigene.add(node.getSimpleName().toString());
        }
        return super.visitClass(node, unused);
      }
    }.scan(cu, null);
    for(ImportTree imp : cu.getImports()) {
      String name = imp.getQualifiedIdentifier().toString();
      importe.put(name.substring(name.lastIndexOf('.') + 1), name);
    }
    String name = ct.getSimpleName().toString();
    Set<String> wegfallend = new HashSet<>();
    wegfallend.add(name);
    List<String> zeilen;
    if(istSealed(ct)) {
      zeilen = sealed(ct, jd, wegfallend);
    }
    else {
      List<String> importZeilen = new ArrayList<>();
      for(ImportTree imp : cu.getImports()) {
        importZeilen.add("  import " + imp.getQualifiedIdentifier().toString());
      }
      zeilen = typ(ct, 0, doc, importZeilen, true);
    }
    String typenNeu = typenKopie(typenGen, wegfallend);
    StringBuilder gen = new StringBuilder("use common/muster.gen\nuse common/typen.gen\npaket " + paket + "\n\n");
    for(String z : zeilen) {
      gen.append(z).append('\n');
    }
    return new Ergebnis(null, paket, name, gen.toString(), typenNeu);
  }

  private boolean istSealed(ClassTree ct) {
    return ct.getKind() == Tree.Kind.INTERFACE
        && ct.getModifiers().getFlags().contains(javax.lang.model.element.Modifier.SEALED);
  }

  /**
   * 5.5 Punkt 5 ohne Importe: Text außer Leerraum vor {@code package}, zwischen {@code package} und dem obersten Typ
   * (außer Importen) und nach seiner <code>}</code>. Liefert den Anfang des Javadoc des Typs oder -1.
   */
  private int obersteLuecken(ClassTree ct) throws Nicht {
    int von = 0;
    if(q.text.startsWith(KOPF)) {
      von = q.nachZeile(0);
    }
    pruefeLeer(q.luecke(von, start(cu.getPackage()), false));
    int vorher = mitSemikolon(cu.getPackage());
    for(ImportTree imp : cu.getImports()) {
      pruefeLeer(q.luecke(vorher, start(imp), false));
      vorher = mitSemikolon(imp);
    }
    Quelle.Luecke l = q.luecke(vorher, start(ct), false);
    int jd = -1;
    List<int[]> k = new ArrayList<>(l.kommentare());
    if(!k.isEmpty() && k.get(k.size() - 1)[1] == 1
        && q.text.substring(k.get(k.size() - 1)[2], start(ct)).isBlank()) {
      jd = k.remove(k.size() - 1)[0];
    }
    int erst = l.fremd();
    if(!k.isEmpty() && (erst < 0 || k.get(0)[0] < erst)) {
      erst = k.get(0)[0];
    }
    if(erst >= 0) {
      throw new Nicht("Kommentar Z. " + q.zeile(erst));
    }
    pruefeLeer(q.luecke(end(ct), q.text.length(), false));
    return jd;
  }

  private void pruefeLeer(Quelle.Luecke l) throws Nicht {
    int erst = l.fremd();
    if(!l.kommentare().isEmpty() && (erst < 0 || l.kommentare().get(0)[0] < erst)) {
      erst = l.kommentare().get(0)[0];
    }
    if(erst >= 0) {
      throw new Nicht("Kommentar Z. " + q.zeile(erst));
    }
  }

  private int mitSemikolon(Tree t) {
    int e = end(t);
    int i = e;
    while(i < q.text.length() && Character.isWhitespace(q.text.charAt(i))) {
      i++;
    }
    return i < q.text.length() && q.text.charAt(i) == ';' && (e == 0 || q.text.charAt(e - 1) != ';') ? i + 1 : e;
  }

  // ---------------------------------------------------------------- Kopf

  /** 5.5 Punkte 3 und 4; bei verschachtelten Typen dazu die Modifikatoren des Rahmens (5.2). */
  private void kopfPruefen(ClassTree ct, boolean oberster) throws Nicht {
    if(!ct.getModifiers().getAnnotations().isEmpty() || ct.getKind() == Tree.Kind.ANNOTATION_TYPE) {
      throw new Nicht("Annotation am Typ");
    }
    Set<javax.lang.model.element.Modifier> f = ct.getModifiers().getFlags();
    if(f.contains(javax.lang.model.element.Modifier.NON_SEALED)) {
      throw new Nicht("Modifikator non-sealed");
    }
    if(f.contains(javax.lang.model.element.Modifier.STRICTFP)) {
      throw new Nicht("Modifikator strictfp");
    }
    if(!oberster) {
      List<String> w = modifikatorWoerter(ct);
      boolean ok = switch(ct.getKind()) {
        case RECORD, ENUM, INTERFACE -> w.equals(List.of("public"));
        case CLASS -> w.equals(List.of("public", "static")) || w.equals(List.of("public", "static", "abstract"))
            || w.equals(List.of("public", "static", "final"));
        default -> false;
      };
      if(!ok) {
        throw new Nicht("Modifikatoren");
      }
    }
    if(!ct.getTypeParameters().isEmpty()) {
      if(ct.getKind() == Tree.Kind.RECORD) {
        throw new Nicht("Typparameter an record");
      }
      if(ct.getKind() == Tree.Kind.ENUM) {
        throw new Nicht("Typparameter an enum");
      }
      if(istSealed(ct)) {
        throw new Nicht("Typparameter an sealed interface");
      }
    }
    if(ct.getKind() == Tree.Kind.RECORD) {
      for(VariableTree v : komponenten(ct)) {
        if(!v.getModifiers().getAnnotations().isEmpty() || text(v).contains("...")) {
          throw new Nicht("Komponente " + v.getName());
        }
      }
    }
  }

  private List<String> modifikatorWoerter(ClassTree ct) {
    return List.of(q.text.substring(start(ct), schluesselwort(ct)).strip().split("\\s+"));
  }

  /** Stelle des Schlüsselworts {@code class}, {@code interface}, {@code enum} oder {@code record} (oder {@code @}). */
  private int schluesselwort(ClassTree ct) {
    int i = start(ct);
    while(true) {
      i = q.ueberspringe(i);
      if(i >= q.text.length() || q.text.charAt(i) == '@') {
        return i;
      }
      int e = i;
      while(e < q.text.length() && (Character.isLetter(q.text.charAt(e)) || q.text.charAt(e) == '-')) {
        e++;
      }
      if(e == i || !MODIFIKATOREN.contains(q.text.substring(i, e))) {
        return i;
      }
      i = e;
    }
  }

  private List<VariableTree> komponenten(ClassTree ct) {
    int auf = q.suche('{', schluesselwort(ct));
    List<VariableTree> r = new ArrayList<>();
    for(Tree m : ct.getMembers()) {
      if(m instanceof VariableTree v && start(m) < auf) {
        r.add(v);
      }
    }
    return r;
  }

  private String typParameterText(ClassTree ct) {
    List<? extends TypeParameterTree> tp = ct.getTypeParameters();
    if(tp.isEmpty()) {
      return "";
    }
    int lt = start(tp.get(0)) - 1;
    while(lt > 0 && q.text.charAt(lt) != '<') {
      lt--;
    }
    int gt = q.suche('>', end(tp.get(tp.size() - 1)));
    return q.text.substring(lt, gt + 1);
  }

  private Set<String> typParameterNamen(ClassTree ct) {
    Set<String> r = new HashSet<>();
    for(TypeParameterTree t : ct.getTypeParameters()) {
      r.add(t.getName().toString());
    }
    return r;
  }

  private String kopf(ClassTree ct, int auf, List<VariableTree> komp, Set<String> lokal) {
    String name = ct.getSimpleName().toString();
    for(TypeParameterTree t : ct.getTypeParameters()) {
      for(Tree b : t.getBounds()) {
        stelle(text(b), lokal);
      }
    }
    List<String> ist = new ArrayList<>();
    for(Tree t : ct.getImplementsClause()) {
      ist.add(text(t));
      stelle(text(t), lokal);
    }
    String istText = ist.isEmpty() ? "" : " ist " + String.join(", ", ist);
    Set<javax.lang.model.element.Modifier> f = ct.getModifiers().getFlags();
    return switch(ct.getKind()) {
      case RECORD -> "klasse " + name + form(ct, auf, komp) + istText;
      case ENUM -> "enum " + name + istText;
      case INTERFACE -> "schnittstelle " + name + typParameterText(ct) + istText;
      default -> {
        String erbt = "";
        if(ct.getExtendsClause() != null) {
          erbt = " erbt " + text(ct.getExtendsClause());
          stelle(text(ct.getExtendsClause()), lokal);
        }
        String art = f.contains(javax.lang.model.element.Modifier.ABSTRACT) ? " abstrakt"
            : f.contains(javax.lang.model.element.Modifier.FINAL) ? " final" : "";
        yield "objekt " + name + typParameterText(ct) + art + erbt + istText;
      }
    };
  }

  /** Form eines Records (5.1). */
  private String form(ClassTree ct, int auf, List<VariableTree> komp) {
    int kw = schluesselwort(ct);
    int offen = q.suche('(', kw);
    int zu = q.passend(offen);
    int zeile = q.zeile(kw);
    if(offen < 0 || zu < 0 || q.zeile(offen) != zeile || q.zeile(zu) == zeile || komp.isEmpty()
        || !q.text.substring(offen + 1, q.zeilenEnde(offen)).isBlank()) {
      return "";
    }
    Set<Integer> zeilen = new HashSet<>();
    boolean jeEine = true;
    for(VariableTree v : komp) {
      int a = q.zeile(start(v));
      if(a != q.zeile(end(v) - 1) || a == zeile) {
        return "";
      }
      jeEine &= zeilen.add(a);
    }
    if(zeilen.size() == 1) {
      return " form umbruch";
    }
    return jeEine ? " form untereinander" : "";
  }

  // ---------------------------------------------------------------- Typ und Rumpf

  /**
   * Die Zeilen der Deklaration eines Typs in der Tiefe {@code tiefe} (0 = oberster Typ).
   *
   * @param doc der Javadoc des Typs in der Form aus 5.1, oder {@code null}
   * @param importZeilen die {@code import}-Zeilen (nur beim obersten Typ)
   */
  private List<String> typ(ClassTree ct, int tiefe, DocForm doc, List<String> importZeilen, boolean oberster)
      throws Nicht {
    String ein = "  ".repeat(tiefe);
    String mein = ein + "  ";
    Tree.Kind art = ct.getKind();
    int kw = schluesselwort(ct);
    int auf = q.suche('{', kw);
    int zu = end(ct) - 1;
    List<VariableTree> komp = art == Tree.Kind.RECORD ? komponenten(ct) : List.of();
    List<Tree> member = new ArrayList<>();
    for(Tree m : ct.getMembers()) {
      if(!komp.contains(m)) {
        member.add(m);
      }
    }
    Set<String> lokal = typParameterNamen(ct);
    List<String> out = new ArrayList<>();
    out.add(ein + kopf(ct, auf, komp, lokal));
    for(VariableTree v : komp) {
      out.add(mein + v.getName() + ":" + text(v.getType()));
      stelle(text(v.getType()), lokal);
    }
    if(doc != null) {
      // der doc-Block steht direkt unter der Kopfzeile
      out.addAll(1, docBlock(doc, mein));
    }
    boolean leer = member.isEmpty() && q.text.substring(auf + 1, zu).isBlank();
    String rumpfFehler = null;
    if(!leer) {
      if(!q.text.substring(auf + 1, q.zeilenEnde(auf)).isBlank()) {
        rumpfFehler = "Rumpf Z. " + q.zeile(auf);
      }
      else if(!q.text.substring(q.zeilenAnfang(zu), zu).isBlank()) {
        rumpfFehler = "Rumpf Z. " + q.zeile(zu);
      }
    }
    int nKonst = 0;
    boolean mitArgs = false;
    if(art == Tree.Kind.ENUM) {
      while(nKonst < member.size() && istKonstante(member.get(nKonst))) {
        nKonst++;
      }
      mitArgs = enumPruefen(member, nKonst, auf, mein, oberster);
    }
    Set<Integer> mehrfach = mehrfachVariablen(member);
    int platz = 0;
    int letztesEnde = -1;
    boolean rest = false;
    List<int[]> schnitte = new ArrayList<>();
    int vorher = auf + 1;
    for(int i = 0; i < member.size(); i++) {
      Tree m = member.get(i);
      int s = start(m);
      int e = i < nKonst ? konstanteEnde((VariableTree) m) : end(m);
      if(mitArgs && istKonstruktor(m)) {
        int anfang = Math.min(q.nachZeile(vorher - 1), q.zeilenAnfang(s));
        schnitte.add(new int[] {anfang, q.nachZeile(e - 1)});
        vorher = e;
        continue;
      }
      if(!rest) {
        Quelle.Luecke l = q.luecke(vorher, s, art == Tree.Kind.ENUM && i <= nKonst);
        // Typstellen eines Members, das doch in den wörtlichen Rest kommt, zählen nicht (5.4)
        int stand = stellen.size();
        Struktur st = strukturell(art, m, l, tiefe, i < nKonst, mitArgs, mehrfach.contains(i), lokal);
        if(st != null && st.platz() >= platz) {
          out.addAll(st.zeilen());
          platz = st.platz();
          letztesEnde = e;
        }
        else {
          stellen.subList(stand, stellen.size()).clear();
          rest = true;
        }
      }
      vorher = e;
    }
    List<String> restZeilen = new ArrayList<>();
    if(!leer) {
      int von = letztesEnde >= 0 ? q.nachZeile(letztesEnde - 1) : q.nachZeile(auf);
      int bis = q.zeilenAnfang(zu);
      List<Integer> anfaenge = new ArrayList<>();
      for(int p = von; p < bis; p = q.nachZeile(p)) {
        boolean geschnitten = false;
        for(int[] sch : schnitte) {
          geschnitten |= p >= sch[0] && p < sch[1];
        }
        if(!geschnitten) {
          anfaenge.add(p);
        }
      }
      int a = 0;
      int b = anfaenge.size();
      while(a < b && zeileText(anfaenge.get(a)).isBlank()) {
        a++;
      }
      while(b > a && zeileText(anfaenge.get(b - 1)).isBlank()) {
        b--;
      }
      for(int p : anfaenge.subList(a, b)) {
        String z = zeileText(p);
        if(z.isBlank()) {
          restZeilen.add("");
        }
        else if(!z.startsWith(mein)) {
          throw new Nicht("Einrückung Z. " + q.zeile(p));
        }
        else {
          restZeilen.add(z);
        }
      }
      if(rumpfFehler != null) {
        throw new Nicht(rumpfFehler);
      }
    }
    out.addAll(importZeilen);
    if(!restZeilen.isEmpty()) {
      out.add(mein + "methode");
      out.addAll(restZeilen);
      out.add(mein + "ende");
    }
    return out;
  }

  private String zeileText(int anfang) {
    return q.text.substring(anfang, q.zeilenEnde(anfang));
  }

  /** Indizes von Membern, die mit einem Nachbarn eine Deklaration teilen ({@code int a, b;}). */
  private Set<Integer> mehrfachVariablen(List<Tree> member) {
    Set<Integer> r = new HashSet<>();
    for(int i = 1; i < member.size(); i++) {
      if(member.get(i) instanceof VariableTree && member.get(i - 1) instanceof VariableTree
          && start(member.get(i)) == start(member.get(i - 1))) {
        r.add(i);
        r.add(i - 1);
      }
    }
    return r;
  }

  /**
   * 5.5 Punkt 7 (bei verschachtelten Enums nur "nicht strukturell"), dazu bei verschachtelten Enums je Konstante
   * eine eigene Zeile (5.2). Liefert, ob die Konstanten Argumente haben.
   */
  private boolean enumPruefen(List<Tree> member, int nKonst, int auf, String mein, boolean oberster) throws Nicht {
    for(int i = 0; i < nKonst; i++) {
      VariableTree v = (VariableTree) member.get(i);
      if(v.getInitializer() instanceof NewClassTree n && n.getClassBody() != null) {
        throw new Nicht("Enum: Rumpf an " + v.getName());
      }
    }
    for(int i = 0; i < nKonst; i++) {
      VariableTree v = (VariableTree) member.get(i);
      if(!v.getModifiers().getAnnotations().isEmpty()) {
        throw new Nicht("Enum: Annotation an " + v.getName());
      }
    }
    int vorher = auf + 1;
    for(int i = 0; i < nKonst; i++) {
      VariableTree v = (VariableTree) member.get(i);
      Quelle.Luecke l = q.luecke(vorher, start(v), true);
      int fehler = javadocFehler(l, mein, true);
      if(fehler >= 0) {
        throw new Nicht("Enum: Kommentar Z. " + q.zeile(fehler));
      }
      vorher = konstanteEnde(v);
    }
    int mit = 0;
    for(int i = 0; i < nKonst; i++) {
      if(hatArgumente((VariableTree) member.get(i))) {
        mit++;
      }
    }
    if(mit > 0 && mit < nKonst) {
      throw new Nicht("Enum: Argumente gemischt");
    }
    boolean mitArgs = mit > 0;
    if(mitArgs) {
      int j = nKonst;
      int vor = nKonst > 0 ? konstanteEnde((VariableTree) member.get(nKonst - 1)) : auf + 1;
      while(j < member.size() && istKonstruktor(member.get(j))) {
        vor = end(member.get(j));
        j++;
      }
      boolean feld = j < member.size() && member.get(j) instanceof VariableTree v
          && enumFeld(v, q.luecke(vor, start(v), j == nKonst), mein) != null
          && !mehrfachVariablen(member).contains(j);
      if(!feld) {
        throw new Nicht("Enum: kein Feld");
      }
      int k = 0;
      for(Tree m : member) {
        if(istKonstruktor(m)) {
          k++;
        }
      }
      if(k > 1) {
        throw new Nicht("Enum: Konstruktoren");
      }
    }
    if(!oberster) {
      int zeile = q.zeile(auf);
      for(int i = 0; i < nKonst; i++) {
        int z = q.zeile(start(member.get(i)));
        if(z <= zeile) {
          throw new Nicht("Enum: Zeilen");
        }
        zeile = z;
      }
    }
    return mitArgs;
  }

  private boolean istKonstante(Tree m) {
    if(!(m instanceof VariableTree v)) {
      return false;
    }
    String name = v.getName().toString();
    int s = start(v);
    if(!q.text.startsWith(name, s)) {
      return false;
    }
    int i = q.ueberspringe(s + name.length());
    return i >= q.text.length() || "(,;{}".indexOf(q.text.charAt(i)) >= 0;
  }

  private boolean hatArgumente(VariableTree v) {
    int i = q.ueberspringe(start(v) + v.getName().length());
    return i < q.text.length() && q.text.charAt(i) == '(';
  }

  private int konstanteEnde(VariableTree v) {
    int nach = start(v) + v.getName().length();
    int i = q.ueberspringe(nach);
    if(i < q.text.length() && q.text.charAt(i) == '(') {
      int zu = q.passend(i);
      return zu < 0 ? nach : zu + 1;
    }
    return nach;
  }

  private static boolean istKonstruktor(Tree m) {
    return m instanceof MethodTree mt && mt.getName().contentEquals("<init>");
  }

  /**
   * Prüft Bedingung (b) aus 5.2 für eine Lücke: liefert -1, wenn davor nur Leerraum und höchstens ein Javadoc steht
   * (mehrzeilig nur bei {@code mehrzeilig} und dann in der Form aus 5.1 mit Einrückung {@code ein}); sonst die
   * Stelle des ersten störenden Texts.
   */
  private int javadocFehler(Quelle.Luecke l, String ein, boolean mehrzeilig) {
    List<int[]> k = l.kommentare();
    int erst = l.fremd();
    for(int[] c : k) {
      if(c[1] != 1 || k.size() > 1) {
        erst = erst < 0 ? c[0] : Math.min(erst, c[0]);
        break;
      }
    }
    if(erst >= 0) {
      return erst;
    }
    if(k.size() == 1) {
      int[] c = k.get(0);
      DocForm d = docForm(c[0], c[2], ein);
      if(d == null || (!d.einzeilig() && !mehrzeilig)) {
        return c[0];
      }
    }
    return -1;
  }

  /** Der Javadoc in der Lücke (Anfang), oder -1. Setzt voraus, dass {@link #javadocFehler} -1 lieferte. */
  private static int javadoc(Quelle.Luecke l) {
    return l.kommentare().isEmpty() ? -1 : l.kommentare().get(0)[0];
  }

  private Struktur strukturell(
      Tree.Kind art, Tree m, Quelle.Luecke l, int tiefe, boolean konstante, boolean mitArgs, boolean mehrfach,
      Set<String> lokal) {
    String mein = "  ".repeat(tiefe + 1);
    if(konstante) {
      VariableTree v = (VariableTree) m;
      int jd = javadoc(l);
      List<String> z = new ArrayList<>();
      String args = "";
      if(hatArgumente(v)) {
        int auf = q.ueberspringe(start(v) + v.getName().length());
        args = "(" + q.text.substring(auf + 1, q.passend(auf)) + ")";
      }
      DocForm d = jd < 0 ? null : docForm(jd, q.kommentarEnde(jd), mein);
      z.add(mein + v.getName() + args + (d != null && d.einzeilig() ? " " + feldDoc(d) : ""));
      if(d != null && !d.einzeilig()) {
        z.addAll(docBlock(d, mein + "  "));
      }
      return new Struktur(1, z);
    }
    if(m instanceof ClassTree c) {
      if(art == Tree.Kind.ENUM || javadocFehler(l, mein, true) >= 0) {
        return null;
      }
      int platz = art == Tree.Kind.RECORD ? 1 : 2;
      int stand = stellen.size();
      try {
        kopfPruefen(c, false);
        int jd = javadoc(l);
        DocForm d = jd < 0 ? null : docForm(jd, q.kommentarEnde(jd), mein);
        return new Struktur(platz, typ(c, tiefe + 1, d, List.of(), false));
      }
      catch(Nicht n) {
        stellen.subList(stand, stellen.size()).clear();
        return null;
      }
    }
    if(!(m instanceof VariableTree v) || mehrfach) {
      return null;
    }
    return switch(art) {
      case CLASS -> objektFeld(v, l, mein, lokal);
      case INTERFACE -> konstante(v, l, mein, lokal);
      case ENUM -> mitArgs ? enumFeld(v, l, mein) : null;
      default -> null;
    };
  }

  private Struktur objektFeld(VariableTree v, Quelle.Luecke l, String mein, Set<String> lokal) {
    List<String> w = feldModifikatoren(v);
    boolean fest = w.equals(List.of("private", "final"));
    if(!(fest || w.equals(List.of("private"))) || javadocFehler(l, mein, false) >= 0) {
      return null;
    }
    String typ = text(v.getType());
    stelle(typ, lokal);
    String zeile = mein + v.getName() + ":" + typ + (fest ? " fest" : "")
        + (v.getInitializer() != null ? " = " + text(v.getInitializer()) : "") + doc(l);
    return new Struktur(1, List.of(zeile));
  }

  private Struktur konstante(VariableTree v, Quelle.Luecke l, String mein, Set<String> lokal) {
    if(!feldModifikatoren(v).isEmpty() || v.getInitializer() == null || javadocFehler(l, mein, false) >= 0) {
      return null;
    }
    String typ = text(v.getType());
    stelle(typ, lokal);
    return new Struktur(1, List.of(
        mein + "konstante " + v.getName() + ":" + typ + " = " + text(v.getInitializer()) + doc(l)));
  }

  private Struktur enumFeld(VariableTree v, Quelle.Luecke l, String mein) {
    if(!feldModifikatoren(v).equals(List.of("private", "final")) || v.getInitializer() != null
        || javadocFehler(l, mein, false) >= 0) {
      return null;
    }
    String typ = text(v.getType());
    stelle(typ, Set.of());
    return new Struktur(2, List.of(mein + v.getName() + ":" + typ + doc(l)));
  }

  /** Die Modifikatoren eines Felds als Wörter; eine Annotation ergibt ein Wort mit {@code @}. */
  private List<String> feldModifikatoren(VariableTree v) {
    String t = q.text.substring(start(v), start(v.getType())).strip();
    return t.isEmpty() ? List.of() : List.of(t.split("\\s+"));
  }

  /** {@code  "…"} für einen einzeiligen Javadoc in der Lücke, sonst leer. */
  private String doc(Quelle.Luecke l) {
    int jd = javadoc(l);
    if(jd < 0) {
      return "";
    }
    return " " + feldDoc(docForm(jd, q.kommentarEnde(jd), ""));
  }

  /** Der Text eines einzeiligen Javadoc als {@code "…"}, umgeformt nach 5.2. */
  private static String feldDoc(DocForm d) {
    String t = d.zeilen().get(0).replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
    return "\"" + t.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
  }

  private static List<String> docBlock(DocForm d, String ein) {
    List<String> r = new ArrayList<>();
    r.add(ein + (d.einzeilig() ? "doc einzeilig" : "doc"));
    for(String z : d.zeilen()) {
      r.add(z.isEmpty() ? "" : ein + z);
    }
    r.add(ein + "ende");
    return r;
  }

  /**
   * Javadoc von {@code von} bis {@code bis} in der Form aus 5.1 mit Einrückung {@code ein}, oder {@code null}.
   */
  private DocForm docForm(int von, int bis, String ein) {
    String t = q.text.substring(von, bis);
    if(!t.startsWith("/**") || !t.endsWith("*/") || t.length() < 5) {
      return null;
    }
    if(t.indexOf('\n') < 0) {
      String innen = t.substring(3, t.length() - 2).strip();
      return innen.isEmpty() ? null : new DocForm(true, List.of(innen));
    }
    if(!q.text.substring(q.zeilenAnfang(von), von).equals(ein)) {
      return null;
    }
    String[] z = t.split("\n", -1);
    if(!z[0].equals("/**") || !z[z.length - 1].equals(ein + " */")) {
      return null;
    }
    List<String> r = new ArrayList<>();
    for(int i = 1; i < z.length - 1; i++) {
      if(z[i].equals(ein + " *")) {
        r.add("");
      }
      else if(z[i].startsWith(ein + " * ")) {
        r.add(z[i].substring(ein.length() + 3));
      }
      else {
        return null;
      }
    }
    return new DocForm(false, r);
  }

  // ---------------------------------------------------------------- sealed (5.5 Punkt 6)

  private List<String> sealed(ClassTree ct, int jd, Set<String> wegfallend) throws Nicht {
    int auf = q.suche('{', schluesselwort(ct));
    int zu = end(ct) - 1;
    for(Tree m : ct.getMembers()) {
      if(m instanceof ClassTree c && c.getKind() == Tree.Kind.RECORD) {
        throw new Nicht("sealed: Records in der Datei");
      }
    }
    if(!ct.getMembers().isEmpty() || !q.text.substring(auf + 1, zu).isBlank()) {
      throw new Nicht("sealed: Rumpf nicht leer");
    }
    String doc = "";
    if(jd >= 0) {
      DocForm d = docForm(jd, q.kommentarEnde(jd), "");
      if(d == null || !d.einzeilig()) {
        throw new Nicht("sealed: Javadoc");
      }
      doc = " " + feldDoc(d);
    }
    List<String> ist = new ArrayList<>();
    for(Tree t : ct.getImplementsClause()) {
      ist.add(text(t));
      stelle(text(t), Set.of());
    }
    List<String> eintraege = new ArrayList<>();
    for(Tree p : ct.getPermitsClause()) {
      String r = text(p);
      eintraege.add("  " + recordEintrag(r));
      wegfallend.add(r);
      eigene.add(r);
    }
    List<String> out = new ArrayList<>();
    out.add("sealed " + ct.getSimpleName() + (ist.isEmpty() ? "" : " ist " + String.join(", ", ist)) + doc);
    out.addAll(eintraege);
    return out;
  }

  /** Die Zeile eines Records in {@code sealed}: Name und Komponenten aus {@code <Name>.java} im selben Ordner. */
  private String recordEintrag(String name) throws Nicht {
    Nicht kein = new Nicht("sealed: " + name + " ist kein Record");
    if(!NAME.matcher(name).matches()) {
      throw kein;
    }
    Path f = datei.resolveSibling(name + ".java");
    String text;
    try {
      text = Files.readString(f, UTF_8).replace("\r\n", "\n");
    }
    catch(IOException e) {
      throw kein;
    }
    Geparst g = parse(text, name + ".java");
    if(g.fehler() != null) {
      throw kein;
    }
    List<ClassTree> typen = new ArrayList<>();
    for(Tree t : g.cu().getTypeDecls()) {
      if(t instanceof ClassTree c) {
        typen.add(c);
      }
    }
    if(typen.size() != 1 || typen.get(0).getKind() != Tree.Kind.RECORD
        || !typen.get(0).getSimpleName().contentEquals(name) || !typen.get(0).getTypeParameters().isEmpty()) {
      throw kein;
    }
    JavaBeschreiber r = new JavaBeschreiber(f, text, g);
    for(ImportTree imp : g.cu().getImports()) {
      String n = imp.getQualifiedIdentifier().toString();
      r.importe.put(n.substring(n.lastIndexOf('.') + 1), n);
    }
    StringBuilder sb = new StringBuilder(name);
    for(VariableTree v : r.komponenten(typen.get(0))) {
      if(!v.getModifiers().getAnnotations().isEmpty() || r.text(v).contains("...")) {
        throw kein;
      }
      String typ = r.text(v.getType());
      sb.append(' ').append(v.getName()).append(':').append(typ);
      stellen.add(new TypStelle(typ, Set.of(), r.importe));
    }
    return sb.toString();
  }

  // ---------------------------------------------------------------- Typen (5.4, 5.5 Punkt 9)

  private void stelle(String text, Set<String> lokal) {
    stellen.add(new TypStelle(text, lokal, importe));
  }

  private String typenKopie(String typenGen, Set<String> wegfallend) throws Nicht {
    Map<String, String> vorhanden = new HashMap<>();
    StringBuilder sb = new StringBuilder();
    for(String z : typenGen.replace("\r\n", "\n").split("\n", -1)) {
      String[] w = z.strip().split("\\s+");
      if(w.length >= 3 && w[0].equals("typ")) {
        if(wegfallend.contains(w[1])) {
          continue;
        }
        vorhanden.put(w[1], w[2]);
      }
      sb.append(z).append('\n');
    }
    // split liefert hinter dem letzten \n ein leeres Stück
    sb.setLength(sb.length() - 1);
    if(sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') {
      sb.append('\n');
    }
    Map<String, String> neu = new LinkedHashMap<>();
    for(TypStelle s : stellen) {
      Matcher m = TYPNAME.matcher(s.text());
      while(m.find()) {
        String id = m.group();
        String erst = id.contains(".") ? id.substring(0, id.indexOf('.')) : id;
        // voll qualifiziert (erstes Glied klein, z.B. java.util.Map): keine typ-Zeile (5.4, Besitzer M4)
        if(GenReader.vollQualifiziert(id) || erst.equals("extends") || erst.equals("super") || erst.equals("List")
            || eigene.contains(erst) || s.lokal().contains(erst) || javaLang(erst)) {
          continue;
        }
        String ziel = s.importe().getOrDefault(erst, paket + "." + erst);
        neu.putIfAbsent(erst, ziel);
      }
    }
    for(Map.Entry<String, String> e : neu.entrySet()) {
      String alt = vorhanden.get(e.getKey());
      if(alt == null) {
        sb.append("typ ").append(e.getKey()).append(' ').append(e.getValue()).append('\n');
      }
      else if(!alt.equals(e.getValue())) {
        throw new Nicht("Kurzname " + e.getKey());
      }
    }
    return sb.toString();
  }

  /** Ein einfacher Typ oder eine öffentliche Klasse aus {@code java.lang}, wie im Generator (5.4, Besitzer M5). */
  private static boolean javaLang(String name) {
    if(PRIMITIVE.contains(name)) {
      return true;
    }
    try {
      return Modifier.isPublic(Class.forName("java.lang." + name, false, null).getModifiers());
    }
    catch(ClassNotFoundException | LinkageError e) {
      return false;
    }
  }

  // ---------------------------------------------------------------- Positionen

  private int start(Tree t) {
    return (int) sp.getStartPosition(cu, t);
  }

  private int end(Tree t) {
    return (int) sp.getEndPosition(cu, t);
  }

  private String text(Tree t) {
    return q.text.substring(start(t), end(t));
  }

  // ---------------------------------------------------------------- Text

  /** Der Dateitext mit Zeilen und Lesehilfen, die Kommentare und Literale überspringen. */
  static final class Quelle {
    final String text;
    private final int[] anfaenge;

    /**
     * Kommentare und andere Zeichen zwischen zwei Knoten.
     *
     * @param kommentare je Kommentar {Anfang, 1 bei Javadoc sonst 0, Ende}
     * @param fremd Stelle des ersten Zeichens, das weder Leerraum noch Kommentar ist, oder -1
     */
    record Luecke(List<int[]> kommentare, int fremd) {}

    Quelle(String text) {
      this.text = text;
      List<Integer> a = new ArrayList<>();
      a.add(0);
      for(int i = 0; i < text.length(); i++) {
        if(text.charAt(i) == '\n') {
          a.add(i + 1);
        }
      }
      anfaenge = a.stream().mapToInt(Integer::intValue).toArray();
    }

    /** Zeile (ab 1) der Stelle {@code pos}. */
    int zeile(int pos) {
      int lo = 0;
      int hi = anfaenge.length - 1;
      while(lo < hi) {
        int mid = (lo + hi + 1) >>> 1;
        if(anfaenge[mid] <= pos) {
          lo = mid;
        }
        else {
          hi = mid - 1;
        }
      }
      return lo + 1;
    }

    int zeilenAnfang(int pos) {
      return anfaenge[zeile(pos) - 1];
    }

    /** Stelle des {@code \n} der Zeile von {@code pos}, oder das Textende. */
    int zeilenEnde(int pos) {
      int e = text.indexOf('\n', pos);
      return e < 0 ? text.length() : e;
    }

    /** Anfang der Zeile nach der Zeile von {@code pos}, oder das Textende. */
    int nachZeile(int pos) {
      return Math.min(zeilenEnde(Math.max(pos, 0)) + 1, text.length());
    }

    /** Erste Stelle ab {@code pos}, die weder Leerraum noch in einem Kommentar ist. */
    int ueberspringe(int pos) {
      int i = pos;
      while(i < text.length()) {
        if(Character.isWhitespace(text.charAt(i))) {
          i++;
        }
        else if(text.startsWith("//", i) || text.startsWith("/*", i)) {
          i = kommentarEnde(i);
        }
        else {
          break;
        }
      }
      return i;
    }

    /** Ende des Kommentars, der bei {@code pos} beginnt. */
    int kommentarEnde(int pos) {
      if(text.startsWith("//", pos)) {
        return zeilenEnde(pos);
      }
      int e = text.indexOf("*/", pos + 2);
      return e < 0 ? text.length() : e + 2;
    }

    /** Erste Stelle ab {@code von} mit dem Zeichen {@code c} außerhalb von Kommentaren und Literalen, oder -1. */
    int suche(char c, int von) {
      int i = von;
      while(i >= 0 && i < text.length()) {
        char ch = text.charAt(i);
        if(ch == c) {
          return i;
        }
        i = weiter(i);
      }
      return -1;
    }

    /** Stelle der {@code )} zur {@code (} bei {@code auf}, außerhalb von Kommentaren und Literalen, oder -1. */
    int passend(int auf) {
      if(auf < 0) {
        return -1;
      }
      int tiefe = 0;
      int i = auf;
      while(i < text.length()) {
        char ch = text.charAt(i);
        if(ch == '(') {
          tiefe++;
        }
        else if(ch == ')' && --tiefe == 0) {
          return i;
        }
        i = weiter(i);
      }
      return -1;
    }

    /** Die Stelle nach dem Zeichen, Kommentar oder Literal bei {@code i}. */
    private int weiter(int i) {
      char ch = text.charAt(i);
      if(text.startsWith("//", i) || text.startsWith("/*", i)) {
        return kommentarEnde(i);
      }
      if(text.startsWith("\"\"\"", i)) {
        int j = i + 3;
        while(j < text.length() && !text.startsWith("\"\"\"", j)) {
          j += text.charAt(j) == '\\' ? 2 : 1;
        }
        return Math.min(j + 3, text.length());
      }
      if(ch == '"' || ch == '\'') {
        int j = i + 1;
        while(j < text.length() && text.charAt(j) != ch && text.charAt(j) != '\n') {
          j += text.charAt(j) == '\\' ? 2 : 1;
        }
        return Math.min(j + 1, text.length());
      }
      return i + 1;
    }

    /**
     * Die Kommentare von {@code von} bis {@code bis}; bei {@code trenner} zählen {@code ,} und {@code ;} wie
     * Leerraum (zwischen Enum-Konstanten).
     */
    Luecke luecke(int von, int bis, boolean trenner) {
      List<int[]> k = new ArrayList<>();
      int fremd = -1;
      int i = Math.max(von, 0);
      while(i < bis) {
        char c = text.charAt(i);
        if(Character.isWhitespace(c) || (trenner && (c == ',' || c == ';'))) {
          i++;
        }
        else if(text.startsWith("//", i) || text.startsWith("/*", i)) {
          int e = Math.min(kommentarEnde(i), bis);
          boolean doc = text.startsWith("/**", i) && !text.startsWith("/**/", i);
          k.add(new int[] {i, doc ? 1 : 0, e});
          i = e;
        }
        else {
          if(fremd < 0) {
            fremd = i;
          }
          i++;
        }
      }
      return new Luecke(k, fremd);
    }
  }
}
