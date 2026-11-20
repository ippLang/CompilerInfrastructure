package org.example.generator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.example.generator.GenModel.Decl;
import org.example.generator.GenModel.Doc;
import org.example.generator.GenModel.EnumDecl;
import org.example.generator.GenModel.Feld;
import org.example.generator.GenModel.KlasseDecl;
import org.example.generator.GenModel.Konstante;
import org.example.generator.GenModel.Link;
import org.example.generator.GenModel.Project;
import org.example.generator.GenModel.Recherche;

/**
 * Berechnet die Werte, die Muster sehen (Entwurf Stufe 2, Abschnitt 7): aus einer Deklaration eine Map mit den
 * Namen aus 7.1, darin Listen von Maps für Felder (7.2), Konstanten und verschachtelte Typen. Die Klasse setzt
 * nichts in Muster ein; das tut {@link JavaGenerator}.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>{@link #decl} baut zuerst alle Werte, die nur von der Deklaration abhängen, dann rekursiv die Maps der
 * verschachtelten Typen und lässt dann über {@link Koerper} den Rumpf (6.3) setzen. Erst danach stehen
 * {@code hatKörper}, {@code hatTypen}, {@code hatMethoden} und {@code leer} fest. Der Rumpf liegt in zwei
 * versteckten Einträgen ({@link #KOERPER}, {@link #METHODEN}); ihre Namen enthalten einen Punkt, den ein Muster
 * nicht schreiben kann (6.1), sie sind also nur für den Generator da.
 *
 * <h2>Festlegungen, wo der Entwurf offen lässt</h2>
 *
 * <ul>
 *   <li>Zusätzlich zu 7.1: {@code hatImporte} und {@code hatJavadoc} (Deklaration und Konstante), weil ein Muster
 *       sonst nicht prüfen kann, ob eine Liste etwas enthält; {@code istText} ist {@code null}, wenn {@code ist}
 *       leer ist, damit {@code {{#istText}}} den Teil weglässt.
 *   <li>Eine {@code untereinander}-Form ohne Felder wird {@code einzeilig} (es gäbe sonst keine Zeile nach
 *       {@code (}).
 *   <li>Mehrere {@code recherche}-Blöcke einer Deklaration bilden zusammen <b>eine</b> Liste {@code <ul>}.
 *   <li>Primitive Typen als Listenelement werden zum Hüllentyp ({@code int*} ergibt {@code List<Integer>}).
 *   <li>Die Warnung über 120 Zeichen misst die Zeile mit der Einrückung, die sie in der Datei hat, und nennt die
 *       Zeile der Deklaration (ein Feld kennt seine Zeile nicht).
 * </ul>
 */
final class Values {
  /** Versteckter Schlüssel: der gerenderte Rumpf (6.3) der Deklaration, in deren Map er steht. */
  static final String KOERPER = "decl.körper";

  /** Versteckter Schlüssel: die {@code methode}-Blöcke (6.3) der Deklaration. */
  static final String METHODEN = "decl.methoden";

  private static final int MAX_ZEILE = 120;
  private static final Pattern TYPNAME =
      Pattern.compile("[\\p{L}_$][\\p{L}\\p{N}_$]*(?:\\.[\\p{L}_$][\\p{L}\\p{N}_$]*)*");
  private static final Pattern KONSTANTE = Pattern.compile("[A-Z][A-Z0-9_]*");

  /** Erzeugt den Rumpf (6.3) einer Deklaration. */
  interface Koerper {
    /**
     * Setzt die Muster hinter {@code :} ein.
     *
     * @param d die Deklaration
     * @param stack die Kontexte, der innerste ({@code d} selbst) zuletzt
     * @return der Rumpf, jede Zeile mit {@code \n}, ohne leere Zeilen am Anfang und Ende; leer, wenn er nichts
     *     ergibt
     */
    String render(KlasseDecl d, List<Object> stack);
  }

  private final Project project;
  private final Map<String, String> typen;
  private final List<String> warnungen;
  private final Koerper koerper;

  Values(Project project, List<String> warnungen, Koerper koerper) {
    this.project = project;
    this.typen = project.alleTypen();
    this.warnungen = warnungen;
    this.koerper = koerper;
  }

  /**
   * Berechnet die Werte einer Deklaration der obersten Ebene, mit den Importen der ganzen Datei.
   *
   * @param d {@link KlasseDecl} oder {@link EnumDecl}
   * @return die Map der Werte
   */
  Map<String, Object> datei(Decl d) {
    Map<String, Object> m = decl(d, new ArrayList<>(), 0);
    List<String> importe = importe(d);
    m.put("importe", importe);
    m.put("hatImporte", !importe.isEmpty());
    return m;
  }

  private Map<String, Object> decl(Decl d, List<Object> eltern, int tiefe) {
    Map<String, Object> m = new LinkedHashMap<>();
    List<Object> stack = new ArrayList<>(eltern);
    stack.add(m);
    boolean istEnum = d instanceof EnumDecl;
    m.put("datei", d.datei());
    m.put("paket", d.paket());
    m.put("importe", List.of());
    m.put("hatImporte", false);
    m.put("klasse", d.name());
    m.put("istEnum", istEnum);
    m.put("istKlasse", !istEnum);
    List<String> ist = istEnum ? ((EnumDecl) d).ist() : ((KlasseDecl) d).ist();
    m.put("ist", ist);
    m.put("istText", ist.isEmpty() ? null : String.join(", ", ist));
    Doc doc = istEnum ? ((EnumDecl) d).doc() : ((KlasseDecl) d).doc();
    List<Recherche> recherche = istEnum ? ((EnumDecl) d).recherche() : ((KlasseDecl) d).recherche();
    List<Feld> felder = istEnum ? List.of() : ((KlasseDecl) d).felder();
    javadoc(m, d, doc, recherche, felder, tiefe * 2);
    String form = istEnum ? "einzeilig" : ((KlasseDecl) d).form();
    boolean einzeilig = form.equals("einzeilig") || felder.isEmpty();
    m.put("einzeilig", einzeilig);
    m.put("umbruch", !einzeilig && form.equals("umbruch"));
    m.put("untereinander", !einzeilig && form.equals("untereinander"));
    m.put("felder", felder(felder));
    List<String> namen = new ArrayList<>();
    List<String> komponenten = new ArrayList<>();
    for(Feld f : felder) {
      namen.add(f.name());
      komponenten.add(javaTyp(f) + " " + f.name());
    }
    m.put("alleNamen", String.join(", ", namen));
    m.put("komponenten", String.join(", ", komponenten));
    List<Object> verschachtelt = new ArrayList<>();
    List<Decl> typenListe = istEnum ? List.of() : ((KlasseDecl) d).typen();
    for(Decl t : typenListe) {
      verschachtelt.add(decl(t, stack, tiefe + 1));
    }
    m.put("typen", verschachtelt);
    m.put("konstanten", istEnum ? konstanten((EnumDecl) d, tiefe * 2 + 2) : List.of());
    List<List<String>> blocks = istEnum ? ((EnumDecl) d).methoden() : ((KlasseDecl) d).methoden();
    String methoden = methoden(blocks);
    String rumpf = istEnum ? "" : koerper.render((KlasseDecl) d, stack);
    m.put(KOERPER, rumpf);
    m.put(METHODEN, methoden);
    boolean hatKoerper = !rumpf.isBlank();
    boolean hatTypen = !verschachtelt.isEmpty();
    boolean hatMethoden = !methoden.isBlank();
    m.put("hatKörper", hatKoerper);
    m.put("hatTypen", hatTypen);
    m.put("hatMethoden", hatMethoden);
    m.put("leer", !hatKoerper && !hatTypen && !hatMethoden);
    return m;
  }

  /** Setzt {@code javadoc}, {@code hatJavadoc} und {@code javadocEinzeilig} (7.1). */
  private void javadoc(
      Map<String, Object> m, Decl d, Doc doc, List<Recherche> recherche, List<Feld> felder, int einrueckung) {
    List<String> zeilen = null;
    String einzeilig = null;
    if(doc.zeilen() != null) {
      if(doc.einzeilig() && doc.zeilen().size() == 1) {
        einzeilig = doc.zeilen().get(0);
      }
      else {
        zeilen = praefix(doc.zeilen());
      }
    }
    else {
      List<Link> links = new ArrayList<>();
      for(Recherche r : recherche) {
        links.addAll(r.links());
      }
      boolean felderMitText = felder.stream().anyMatch(f -> f.doc() != null);
      if(links.isEmpty() && !felderMitText) {
        if(doc.kurz() != null) {
          einzeilig = maskiere(doc.kurz());
        }
      }
      else {
        List<String> rein = new ArrayList<>();
        if(doc.kurz() != null) {
          rein.add(maskiere(doc.kurz()));
        }
        if(!links.isEmpty()) {
          rein.addAll(List.of("", "<h2>Recherche</h2>", "", "<ul>"));
          for(Link l : links) {
            rein.add("  <li><a href=\"" + l.url() + "\">" + maskiere(l.titel()) + "</a>");
          }
          rein.add("</ul>");
        }
        if(felderMitText) {
          rein.add("");
          for(Feld f : felder) {
            if(f.doc() != null) {
              rein.add("@param " + f.name() + " " + maskiere(f.doc()));
            }
          }
        }
        while(rein.get(0).isEmpty()) {
          rein.remove(0);
        }
        zeilen = praefix(rein);
      }
    }
    pruefeLaenge(d, zeilen, einzeilig, einrueckung);
    m.put("javadoc", zeilen);
    m.put("hatJavadoc", zeilen != null);
    m.put("javadocEinzeilig", einzeilig);
  }

  private static List<String> praefix(List<String> zeilen) {
    List<String> r = new ArrayList<>();
    for(String z : zeilen) {
      r.add(z.isEmpty() ? " *" : " * " + z);
    }
    return r;
  }

  private void pruefeLaenge(Decl d, List<String> zeilen, String einzeilig, int einrueckung) {
    pruefe(d.datei(), d.zeile(), zeilen, einzeilig, einrueckung);
  }

  /** Meldet jede Javadoc-Zeile über 120 Zeichen (7.1) mit der Zeile der Beschreibung. */
  private void pruefe(String datei, int zeile, List<String> zeilen, String einzeilig, int einrueckung) {
    if(zeilen != null) {
      for(String z : zeilen) {
        warnLaenge(datei, zeile, z, einrueckung + z.length());
      }
    }
    if(einzeilig != null) {
      warnLaenge(datei, zeile, einzeilig, einrueckung + "/**  */".length() + einzeilig.length());
    }
  }

  private void warnLaenge(String datei, int zeile, String text, int laenge) {
    if(laenge > MAX_ZEILE) {
      String anfang = text.strip();
      if(anfang.startsWith("* ")) {
        anfang = anfang.substring(2);
      }
      if(anfang.length() > 40) {
        anfang = anfang.substring(0, 40) + "…";
      }
      warnungen.add(
          "WARN  " + datei + ":" + zeile + "  Javadoc-Zeile hat " + laenge + " Zeichen (über " + MAX_ZEILE
              + "), Anfang: " + anfang);
    }
  }

  private List<Object> konstanten(EnumDecl e, int einrueckung) {
    List<Object> r = new ArrayList<>();
    List<Konstante> ks = e.konstanten();
    for(int i = 0; i < ks.size(); i++) {
      Konstante k = ks.get(i);
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("name", k.name());
      List<String> zeilen = null;
      String einzeilig = null;
      Doc doc = k.doc();
      if(doc.kurz() != null) {
        einzeilig = maskiere(doc.kurz());
      }
      else if(doc.zeilen() != null) {
        if(doc.einzeilig() && doc.zeilen().size() == 1) {
          einzeilig = doc.zeilen().get(0);
        }
        else {
          zeilen = praefix(doc.zeilen());
        }
      }
      pruefe(e.datei(), k.zeile(), zeilen, einzeilig, einrueckung);
      m.put("doc", einzeilig);
      m.put("javadoc", zeilen);
      m.put("hatJavadoc", zeilen != null);
      m.put("letzter", i == ks.size() - 1);
      r.add(m);
    }
    return r;
  }

  // ---------------------------------------------------------------- Felder (7.2)

  private List<Object> felder(List<Feld> felder) {
    List<Object> r = new ArrayList<>();
    for(int i = 0; i < felder.size(); i++) {
      Feld f = felder.get(i);
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("name", f.name());
      m.put("Name", Character.toUpperCase(f.name().charAt(0)) + f.name().substring(1));
      m.put("typ", javaTyp(f));
      m.put("elementTyp", f.liste() ? boxed(f.typ()) : null);
      if(!f.liste()) {
        m.put("einzeln", null);
      }
      else if(f.name().endsWith("s") && f.name().length() > 1) {
        m.put("einzeln", f.name().substring(0, f.name().length() - 1));
      }
      m.put("liste", f.liste());
      m.put("pflicht", !f.liste() && !f.optional() && !primitiv(f.typ()));
      if(f.min() != null || f.max() != null) {
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("min", f.min());
        b.put("max", f.max());
        m.put("bereich", b);
      }
      else {
        m.put("bereich", null);
      }
      m.put("standard", standard(f));
      m.put("doc", f.doc() == null ? null : maskiere(f.doc()));
      m.put("letzter", i == felder.size() - 1);
      r.add(m);
    }
    return r;
  }

  private String standard(Feld f) {
    String s = f.standard();
    if(s != null && KONSTANTE.matcher(s).matches() && istEnum(f.typ())) {
      return f.typ() + "." + s;
    }
    return s;
  }

  private boolean istEnum(String typ) {
    for(Decl d : project.decls()) {
      if(suche(d, typ)) {
        return true;
      }
    }
    return false;
  }

  private static boolean suche(Decl d, String typ) {
    if(d instanceof EnumDecl e && e.name().equals(typ)) {
      return true;
    }
    if(d instanceof KlasseDecl k) {
      for(Decl t : k.typen()) {
        if(suche(t, typ)) {
          return true;
        }
      }
    }
    return false;
  }

  private static String javaTyp(Feld f) {
    return f.liste() ? "List<" + boxed(f.typ()) + ">" : f.typ();
  }

  private static boolean primitiv(String typ) {
    return switch(typ) {
      case "int", "long", "short", "byte", "char", "boolean", "float", "double" -> true;
      default -> false;
    };
  }

  private static String boxed(String typ) {
    return switch(typ) {
      case "int" -> "Integer";
      case "char" -> "Character";
      case "long", "short", "byte", "float", "double", "boolean" ->
          Character.toUpperCase(typ.charAt(0)) + typ.substring(1);
      default -> typ;
    };
  }

  // ---------------------------------------------------------------- Methoden, Maskieren

  private static String methoden(List<List<String>> blocks) {
    StringBuilder sb = new StringBuilder();
    for(List<String> block : blocks) {
      if(!sb.isEmpty()) {
        sb.append('\n');
      }
      for(String z : block) {
        sb.append(z).append('\n');
      }
    }
    return sb.toString();
  }

  /** Maskiert Text aus {@code "…"} für Javadoc (7.3). */
  static String maskiere(String s) {
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }

  // ---------------------------------------------------------------- Importe (5.5)

  private List<String> importe(Decl d) {
    TreeSet<String> r = new TreeSet<>();
    sammle(d, d.paket(), r);
    return new ArrayList<>(r);
  }

  private void sammle(Decl d, String paket, TreeSet<String> r) {
    List<String> ausdruecke = new ArrayList<>();
    List<String> extra = new ArrayList<>();
    if(d instanceof KlasseDecl k) {
      ausdruecke.addAll(k.ist());
      for(Feld f : k.felder()) {
        ausdruecke.add(javaTyp(f));
      }
      for(String name : k.muster()) {
        GenModel.Muster mu = project.muster().get(name);
        if(mu != null) {
          extra.addAll(mu.importiert());
        }
      }
      extra.addAll(k.importe());
      for(Decl t : k.typen()) {
        sammle(t, paket, r);
      }
    }
    else if(d instanceof EnumDecl e) {
      ausdruecke.addAll(e.ist());
      extra.addAll(e.importe());
    }
    for(String a : ausdruecke) {
      Matcher mm = TYPNAME.matcher(a);
      while(mm.find()) {
        String id = mm.group();
        int punkt = id.indexOf('.');
        String erst = punkt < 0 ? id : id.substring(0, punkt);
        fuege(r, typen.get(erst), paket);
      }
    }
    for(String e : extra) {
      fuege(r, e.contains(".") ? e : typen.get(e), paket);
    }
  }

  private static void fuege(TreeSet<String> r, String qualifiziert, String paket) {
    if(qualifiziert == null) {
      return;
    }
    int punkt = qualifiziert.lastIndexOf('.');
    String p = punkt < 0 ? "" : qualifiziert.substring(0, punkt);
    if(p.equals(paket) || p.equals("java.lang")) {
      return;
    }
    r.add(qualifiziert);
  }
}
