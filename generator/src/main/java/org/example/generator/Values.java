package org.example.generator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.example.generator.GenModel.Decl;
import org.example.generator.GenModel.Doc;
import org.example.generator.GenModel.DruckerDecl;
import org.example.generator.GenModel.EnumDecl;
import org.example.generator.GenModel.Feld;
import org.example.generator.GenModel.KlasseDecl;
import org.example.generator.GenModel.Konstante;
import org.example.generator.GenModel.Link;
import org.example.generator.GenModel.ObjektDecl;
import org.example.generator.GenModel.Project;
import org.example.generator.GenModel.Recherche;
import org.example.generator.GenModel.RecordDecl;
import org.example.generator.GenModel.SchnittstelleDecl;
import org.example.generator.GenModel.SealedDecl;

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
 *   <li>{@code sealed} (5.4): Das Interface und jeder Record sind je ein {@link KlasseDecl} (das Interface ohne
 *       Felder und Rumpf, der Record mit den Mustern des {@code sealed}). Ein verschachteltes {@code sealed} erbt
 *       {@code gemeinsam} und Muster seiner Eltern (die der Eltern zuerst, ohne Doppelte) und erweitert sein
 *       Eltern-Interface ({@code ist} beginnt mit ihm); ein Record implementiert sein Interface zuerst, dann
 *       seine eigenen {@code ist}-Typen.
 *   <li>Zeilen über 120 Zeichen bricht der Generator bei {@code sealed} selbst (5.3 verbietet es nur für
 *       {@code klasse}): {@code permits} kommt dann auf eine Folgezeile ({@code permitsUmbruch}); ein Record
 *       wechselt von {@code einzeilig} zu {@code umbruch}, wenn sein Kopf sonst zu lang wäre, und zu
 *       {@code untereinander}, wenn auch das nicht reicht.
 *   <li>Ein Typ ist AST-Typ (7.4), wenn er den {@code wurzel}-Typ oder einen AST-Typ in {@code ist} nennt oder
 *       in einem AST-{@code sealed} steht; das gilt auch für {@code klasse}. {@code objekt} und
 *       {@code schnittstelle} sind nie AST-Typen (Stufe 2b, 7).
 *   <li>Stufe 2b: Jeder Eintrag in {@code typen} hat {@code erster} (wahr beim ersten verschachtelten Typ), damit
 *       ein Rahmen die leere Zeile zwischen verschachtelten Typen setzen kann, ohne eine direkt nach der öffnenden
 *       geschweiften Klammer.
 *   <li>Stufe 2b: {@code konstruktorParameter} ist {@code null}, wenn der Konstruktor kein Feld setzt (wie
 *       {@code istText}), damit das Muster {@code konstruktor} die Form ohne Parameter wählen kann.
 *   <li>Stufe 2b: {@code hatKonstanten} ist auch bei einem Enum mit Konstanten wahr; nur {@code schnittstelle}
 *       benutzt es. Jede Map einer Deklaration enthält alle Werte aus 7.1 und Stufe 2b 6.2 (fehlende Teile als
 *       {@code false} bzw. {@code null}), damit ein Name nie aus einem äußeren Kontext kommt.
 *   <li>Stufe 2b: Javadoc-Texte von Feldern ({@code objekt}, Enum) und Konstanten ({@code schnittstelle}) über 120
 *       Zeichen melden {@code WARN} wie der Javadoc des Typs, mit der Zeile der Deklaration.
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
     * @param muster die Muster hinter {@code :} der Deklaration
     * @param stack die Kontexte, der innerste ({@code d} selbst) zuletzt
     * @return der Rumpf, jede Zeile mit {@code \n}, ohne leere Zeilen am Anfang und Ende; leer, wenn er nichts
     *     ergibt
     */
    String render(List<String> muster, List<Object> stack);
  }

  private final Project project;
  private final Map<String, String> typen;
  private final List<String> warnungen;
  private final Koerper koerper;

  /** Das {@code sealed}, in dem ein Record oder ein verschachteltes {@code sealed} (nach Name) steht. */
  private final Map<String, SealedDecl> elternVon = new HashMap<>();

  private final Map<String, SealedDecl> sealeds = new HashMap<>();
  private final Set<String> astTypen = new HashSet<>();

  Values(Project project, List<String> warnungen, Koerper koerper) {
    this.project = project;
    this.typen = project.alleTypen();
    this.warnungen = warnungen;
    this.koerper = koerper;
    for(Decl d : project.decls()) {
      indexiere(d, null);
    }
    berechneAstTypen();
  }

  private void indexiere(Decl d, SealedDecl elter) {
    if(elter != null) {
      elternVon.put(d.name(), elter);
    }
    if(d instanceof SealedDecl s) {
      sealeds.put(s.name(), s);
      for(Decl e : s.eintraege()) {
        indexiere(e, s);
      }
    }
  }

  /** Der Abschluss von 7.4: der {@code wurzel}-Typ und alles, was ihn über {@code ist} oder ein sealed erreicht. */
  private void berechneAstTypen() {
    if(project.wurzel() == null) {
      return;
    }
    astTypen.add(project.wurzel());
    boolean geaendert = true;
    while(geaendert) {
      geaendert = false;
      for(Decl d : project.decls()) {
        geaendert |= astPruefe(d);
      }
    }
  }

  private boolean astPruefe(Decl d) {
    List<String> ist = switch(d) {
      case KlasseDecl k -> k.ist();
      case SealedDecl s -> s.ist();
      case RecordDecl x -> x.ist();
      default -> null;
    };
    boolean r = false;
    if(ist != null) {
      SealedDecl elter = elternVon.get(d.name());
      boolean ast = ist.stream().anyMatch(astTypen::contains) || elter != null && astTypen.contains(elter.name());
      r = ast && astTypen.add(d.name());
    }
    if(d instanceof SealedDecl s) {
      for(Decl e : s.eintraege()) {
        r |= astPruefe(e);
      }
    }
    return r;
  }

  /**
   * Berechnet die Werte einer Deklaration, die eine Datei ergibt, mit den Importen der ganzen Datei.
   *
   * @param d {@link KlasseDecl}, {@link EnumDecl}, {@link SealedDecl} (das Interface), {@link RecordDecl} (ein
   *     Record eines {@code sealed}) oder {@link DruckerDecl}
   * @return die Map der Werte
   */
  Map<String, Object> datei(Decl d) {
    if(d instanceof DruckerDecl dr) {
      return drucker(dr);
    }
    Decl modell = switch(d) {
      case SealedDecl s -> schnittstelle(s);
      case RecordDecl r -> record(r);
      default -> d;
    };
    Map<String, Object> m = decl(modell, new ArrayList<>(), 0);
    List<String> importe = importe(modell);
    m.put("importe", importe);
    m.put("hatImporte", !importe.isEmpty());
    if(d instanceof SealedDecl s) {
      permits(m, s);
    }
    return m;
  }

  // ---------------------------------------------------------------- sealed und Record (5.4)

  /** Die Eltern von {@code name} von der Wurzel bis zum nächsten, ohne {@code name} selbst. */
  private List<SealedDecl> kette(String name) {
    List<SealedDecl> r = new ArrayList<>();
    for(SealedDecl e = elternVon.get(name); e != null; e = elternVon.get(e.name())) {
      r.add(0, e);
    }
    return r;
  }

  private List<Feld> alleGemeinsam(SealedDecl s) {
    List<Feld> r = new ArrayList<>();
    for(SealedDecl e : kette(s.name())) {
      r.addAll(e.gemeinsam());
    }
    r.addAll(s.gemeinsam());
    return r;
  }

  private List<String> alleMuster(SealedDecl s) {
    Set<String> r = new LinkedHashSet<>();
    for(SealedDecl e : kette(s.name())) {
      r.addAll(e.muster());
    }
    r.addAll(s.muster());
    return new ArrayList<>(r);
  }

  /** Das Interface als Deklaration ohne Felder, Rumpf und Methoden; {@code ist} beginnt mit dem Eltern-Interface. */
  private KlasseDecl schnittstelle(SealedDecl s) {
    List<String> ist = new ArrayList<>();
    SealedDecl elter = elternVon.get(s.name());
    if(elter != null) {
      ist.add(elter.name());
    }
    ist.addAll(s.ist());
    return new KlasseDecl(
        s.datei(), s.zeile(), s.paket(), s.name(), "einzeilig", List.copyOf(ist), List.of(), s.doc(), List.of(),
        List.of(), List.of(), List.of(), List.of());
  }

  /** Der Record als Deklaration: gemeinsame Felder zuerst, das Interface zuerst in {@code ist}, Muster des sealed. */
  private KlasseDecl record(RecordDecl r) {
    SealedDecl s = elternVon.get(r.name());
    List<Feld> felder = new ArrayList<>(alleGemeinsam(s));
    felder.addAll(r.felder());
    List<String> ist = new ArrayList<>();
    ist.add(s.name());
    ist.addAll(r.ist());
    String form = recordForm(r.name(), felder, ist);
    return new KlasseDecl(
        r.datei(), r.zeile(), r.paket(), r.name(), form, List.copyOf(ist), alleMuster(s),
        r.doc() == null ? Doc.KEIN : new Doc(r.doc(), null, false), List.copyOf(felder), List.of(), List.of(),
        List.of(), List.of());
  }

  private static String recordForm(String name, List<Feld> felder, List<String> ist) {
    List<String> komponenten = new ArrayList<>();
    for(Feld f : felder) {
      komponenten.add(javaTyp(f) + " " + f.name());
    }
    String komp = String.join(", ", komponenten);
    String ende = ") implements " + String.join(", ", ist) + " {";
    if(("public record " + name + "(" + komp + ende).length() <= MAX_ZEILE) {
      return "einzeilig";
    }
    return (4 + komp.length() + ende.length()) <= MAX_ZEILE ? "umbruch" : "untereinander";
  }

  /** Setzt {@code records}, {@code recordsText} und {@code permitsUmbruch} (7.1) des Interface. */
  private void permits(Map<String, Object> m, SealedDecl s) {
    List<String> namen = new ArrayList<>();
    for(Decl e : s.eintraege()) {
      namen.add(e.name());
    }
    if(namen.isEmpty()) {
      throw new IllegalArgumentException("sealed " + s.name() + " hat keinen Record");
    }
    String text = String.join(", ", namen);
    m.put("records", namen);
    m.put("recordsText", text);
    String ist = m.get("istText") == null ? "" : " extends " + m.get("istText");
    int laenge = ("public sealed interface " + s.name() + ist + " permits " + text + " {}").length();
    m.put("permitsUmbruch", laenge > MAX_ZEILE);
    if(laenge > MAX_ZEILE && ("    permits " + text + " {}").length() > MAX_ZEILE) {
      warnungen.add(
          "WARN  " + s.datei() + ":" + s.zeile() + "  Zeile mit permits hat über " + MAX_ZEILE + " Zeichen");
    }
  }

  // ---------------------------------------------------------------- drucker (9.1)

  private Map<String, Object> drucker(DruckerDecl d) {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("datei", d.datei());
    m.put("paket", d.paket());
    m.put("klasse", d.name());
    List<RecordDecl> alle = new ArrayList<>();
    for(String name : d.interfaces()) {
      SealedDecl s = sealeds.get(name);
      if(s == null) {
        throw new IllegalArgumentException("drucker " + d.name() + ": '" + name + "' ist kein sealed");
      }
      records(s, alle);
    }
    List<Object> records = new ArrayList<>();
    TreeSet<String> importe = new TreeSet<>();
    GenModel.Muster muster = project.muster().get("drucker");
    if(muster != null) {
      for(String e : muster.importiert()) {
        fuege(importe, e.contains(".") ? e : typen.get(e), d.paket());
      }
    }
    for(RecordDecl r : alle) {
      Map<String, Object> rm = new LinkedHashMap<>();
      rm.put("name", r.name());
      List<Object> felder = new ArrayList<>();
      for(Feld f : r.felder()) {
        felder.add(Map.of("name", f.name()));
      }
      rm.put("felder", felder);
      records.add(rm);
      fuege(importe, typen.get(r.name()), d.paket());
    }
    m.put("records", records);
    m.put("importe", new ArrayList<>(importe));
    m.put("hatImporte", !importe.isEmpty());
    return m;
  }

  /** Alle Records unter {@code s}, verschachtelte sealed an ihrer Stelle aufgelöst. */
  private static void records(SealedDecl s, List<RecordDecl> r) {
    for(Decl e : s.eintraege()) {
      if(e instanceof SealedDecl n) {
        records(n, r);
      }
      else if(e instanceof RecordDecl x && !r.contains(x)) {
        r.add(x);
      }
    }
  }

  private Map<String, Object> decl(Decl d, List<Object> eltern, int tiefe) {
    Map<String, Object> m = new LinkedHashMap<>();
    List<Object> stack = new ArrayList<>(eltern);
    stack.add(m);
    boolean istEnum = d instanceof EnumDecl;
    boolean istKlasse = d instanceof KlasseDecl;
    boolean istObjekt = d instanceof ObjektDecl;
    boolean istSchnittstelle = d instanceof SchnittstelleDecl;
    m.put("datei", d.datei());
    m.put("paket", d.paket());
    m.put("importe", List.of());
    m.put("hatImporte", false);
    m.put("klasse", d.name());
    m.put("istEnum", istEnum);
    m.put("istKlasse", istKlasse);
    m.put("istObjekt", istObjekt);
    m.put("istSchnittstelle", istSchnittstelle);
    m.put("erster", true);
    List<String> ist = ist(d);
    m.put("ist", ist);
    m.put("istText", ist.isEmpty() ? null : String.join(", ", ist));
    m.put("typParameter", typParameter(d));
    ObjektDecl objekt = istObjekt ? (ObjektDecl) d : null;
    m.put("abstrakt", objekt != null && objekt.abstrakt());
    m.put("final", objekt != null && objekt.endgueltig());
    m.put("statisch", istObjekt && tiefe > 0);
    m.put("erbt", objekt == null ? null : objekt.erbt());
    List<Feld> felder = felderVon(d);
    javadoc(m, d, doc(d), recherche(d), istKlasse ? felder : List.of(), tiefe * 2);
    String form = istKlasse ? ((KlasseDecl) d).form() : "einzeilig";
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
      if(!istKlasse && f.doc() != null) {
        pruefe(d.datei(), d.zeile(), null, maskiere(f.doc()), tiefe * 2 + 2);
      }
    }
    m.put("alleNamen", String.join(", ", namen));
    m.put("kinder", kinder(felder));
    m.put("komponenten", String.join(", ", komponenten));
    List<Feld> gesetzt = konstruktorFelder(d, felder);
    List<String> parameter = new ArrayList<>();
    for(Feld f : gesetzt) {
      parameter.add(javaTyp(f) + " " + f.name());
    }
    m.put("konstruktorFelder", felder(gesetzt));
    m.put("konstruktorParameter", parameter.isEmpty() ? null : String.join(", ", parameter));
    boolean hatFelder = !felder.isEmpty();
    boolean hatZugriffe = felder.stream().anyMatch(f -> f.get() || f.set());
    m.put("hatFelder", hatFelder);
    m.put("hatZugriffe", hatZugriffe);
    List<Object> verschachtelt = new ArrayList<>();
    for(Decl t : typen(d)) {
      Map<String, Object> tm = decl(t, stack, tiefe + 1);
      tm.put("erster", verschachtelt.isEmpty());
      verschachtelt.add(tm);
    }
    m.put("typen", verschachtelt);
    List<Object> konstanten = switch(d) {
      case EnumDecl e -> konstanten(e, tiefe * 2 + 2);
      case SchnittstelleDecl s -> konstanten(s, tiefe * 2 + 2);
      default -> List.of();
    };
    m.put("konstanten", konstanten);
    boolean hatKonstanten = !konstanten.isEmpty();
    m.put("hatKonstanten", hatKonstanten);
    String methoden = methoden(methodenVon(d));
    String rumpf = istEnum ? "" : koerper.render(musterVon(d), stack);
    m.put(KOERPER, rumpf);
    m.put(METHODEN, methoden);
    boolean hatKoerper = !rumpf.isBlank();
    boolean hatTypen = !verschachtelt.isEmpty();
    boolean hatMethoden = !methoden.isBlank();
    m.put("hatKörper", hatKoerper);
    m.put("hatTypen", hatTypen);
    m.put("hatMethoden", hatMethoden);
    boolean leer = !hatKoerper && !hatTypen && !hatMethoden;
    if(istObjekt) {
      leer &= !hatFelder && !hatZugriffe;
    }
    else if(istSchnittstelle) {
      leer &= !hatKonstanten;
    }
    else if(istEnum && hatFelder) {
      leer = false;
    }
    m.put("leer", leer);
    return m;
  }

  /** Die Felder, die der Konstruktor setzt (6.2): bei {@code objekt} die festen ohne Startwert, bei Enums alle. */
  private static List<Feld> konstruktorFelder(Decl d, List<Feld> felder) {
    return switch(d) {
      case ObjektDecl o -> felder.stream().filter(f -> f.fest() && f.start() == null).toList();
      case EnumDecl e -> felder;
      default -> List.of();
    };
  }

  // ---------------------------------------------------------------- Teile einer Deklaration je Art

  private static List<String> ist(Decl d) {
    return switch(d) {
      case KlasseDecl k -> k.ist();
      case EnumDecl e -> e.ist();
      case ObjektDecl o -> o.ist();
      case SchnittstelleDecl s -> s.ist();
      default -> List.of();
    };
  }

  private static String typParameter(Decl d) {
    return switch(d) {
      case ObjektDecl o -> o.typParameter();
      case SchnittstelleDecl s -> s.typParameter();
      default -> null;
    };
  }

  private static Doc doc(Decl d) {
    return switch(d) {
      case KlasseDecl k -> k.doc();
      case EnumDecl e -> e.doc();
      case ObjektDecl o -> o.doc();
      case SchnittstelleDecl s -> s.doc();
      default -> Doc.KEIN;
    };
  }

  private static List<Recherche> recherche(Decl d) {
    return switch(d) {
      case KlasseDecl k -> k.recherche();
      case EnumDecl e -> e.recherche();
      case ObjektDecl o -> o.recherche();
      case SchnittstelleDecl s -> s.recherche();
      default -> List.of();
    };
  }

  /** Die Felder; bei {@code schnittstelle} keine (die Konstanten stehen in {@code konstanten}). */
  private static List<Feld> felderVon(Decl d) {
    return switch(d) {
      case KlasseDecl k -> k.felder();
      case EnumDecl e -> e.felder();
      case ObjektDecl o -> o.felder();
      default -> List.of();
    };
  }

  private static List<Decl> typen(Decl d) {
    return switch(d) {
      case KlasseDecl k -> k.typen();
      case ObjektDecl o -> o.typen();
      case SchnittstelleDecl s -> s.typen();
      default -> List.of();
    };
  }

  private static List<List<String>> methodenVon(Decl d) {
    return switch(d) {
      case KlasseDecl k -> k.methoden();
      case EnumDecl e -> e.methoden();
      case ObjektDecl o -> o.methoden();
      case SchnittstelleDecl s -> s.methoden();
      default -> List.of();
    };
  }

  private static List<String> musterVon(Decl d) {
    return switch(d) {
      case KlasseDecl k -> k.muster();
      case ObjektDecl o -> o.muster();
      case SchnittstelleDecl s -> s.muster();
      default -> List.of();
    };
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

  /** Wert {@code kinder} (7.4): die Felder, deren Typ ein AST-Typ oder eine Liste davon ist, durch Komma verbunden. */
  private String kinder(List<Feld> felder) {
    List<String> r = new ArrayList<>();
    for(Feld f : felder) {
      if(astTypen.contains(f.typ())) {
        r.add(f.name());
      }
    }
    return String.join(", ", r);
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
      m.put("argumente", k.argumente());
      m.put("letzter", i == ks.size() - 1);
      r.add(m);
    }
    return r;
  }

  /** Die {@code konstante}-Zeilen einer {@code schnittstelle} (Stufe 2b, 6.2): {@code name}, {@code typ}, {@code wert}. */
  private List<Object> konstanten(SchnittstelleDecl s, int einrueckung) {
    List<Object> r = new ArrayList<>();
    List<Feld> ks = s.konstanten();
    for(int i = 0; i < ks.size(); i++) {
      Feld k = ks.get(i);
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("name", k.name());
      m.put("typ", javaTyp(k));
      m.put("wert", k.start());
      String doc = k.doc() == null ? null : maskiere(k.doc());
      pruefe(s.datei(), s.zeile(), null, doc, einrueckung);
      m.put("doc", doc);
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
      m.put("fest", f.fest());
      m.put("start", f.start());
      m.put("get", f.get());
      m.put("set", f.set());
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
    for(Decl t : typen(d)) {
      if(suche(t, typ)) {
        return true;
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
    List<String> ausdruecke = new ArrayList<>(ist(d));
    List<String> extra = new ArrayList<>();
    Set<String> lokal = Set.of();
    for(Feld f : felderVon(d)) {
      ausdruecke.add(javaTyp(f));
    }
    switch(d) {
      case ObjektDecl o -> {
        if(o.erbt() != null) {
          ausdruecke.add(o.erbt());
        }
        if(o.typParameter() != null) {
          ausdruecke.add(o.typParameter());
        }
        lokal = Set.copyOf(o.typParameterNamen());
        extra.addAll(o.importe());
      }
      case SchnittstelleDecl s -> {
        if(s.typParameter() != null) {
          ausdruecke.add(s.typParameter());
        }
        for(Feld k : s.konstanten()) {
          ausdruecke.add(javaTyp(k));
        }
        lokal = Set.copyOf(s.typParameterNamen());
        extra.addAll(s.importe());
      }
      case KlasseDecl k -> extra.addAll(k.importe());
      case EnumDecl e -> extra.addAll(e.importe());
      default -> { }
    }
    for(String name : musterVon(d)) {
      GenModel.Muster mu = project.muster().get(name);
      if(mu != null) {
        extra.addAll(mu.importiert());
      }
    }
    for(Decl t : typen(d)) {
      sammle(t, paket, r);
    }
    for(String a : ausdruecke) {
      Matcher mm = TYPNAME.matcher(a);
      while(mm.find()) {
        String id = mm.group();
        int punkt = id.indexOf('.');
        String erst = punkt < 0 ? id : id.substring(0, punkt);
        if(!lokal.contains(erst)) {
          fuege(r, typen.get(erst), paket);
        }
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
