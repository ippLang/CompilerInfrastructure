package org.example.generator;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.example.generator.GenModel.Decl;
import org.example.generator.GenModel.Doc;
import org.example.generator.GenModel.Feld;
import org.example.generator.GenModel.Muster;
import org.example.generator.GenModel.Recherche;
import org.example.generator.GenWords.Syntax;
import org.example.generator.GenWords.Word;

/**
 * Liest die Beschreibungen ({@code *.gen}) unter {@code generatorFiles} und prüft sie (Entwurf Stufe 2, Abschnitte
 * 4 und 5). Der Leser prüft nur und übersetzt die Zeilen in das {@link GenModel}; Java und Mustache-Werte
 * berechnet er nicht.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Jede Beschreibung wird einmal gelesen (UTF-8, {@code \r\n} wird zu {@code \n}), auch wenn mehrere
 * {@code use} auf sie zeigen. Das Lesen läuft in drei Schritten:
 *
 * <ol>
 *   <li><b>Vorbereiten:</b> {@code use} laden die benutzte Beschreibung sofort (zuerst, damit ihre Vorlagen
 *       bekannt sind), {@code vorlage}-Blöcke werden gemerkt, Vorlagenaufrufe als Text durch ihr Ergebnis ersetzt
 *       (5.6). Wörtliche Blöcke ({@code muster}, {@code doc}, {@code methode}) gehen unverändert durch.
 *   <li><b>Definitionen</b> der obersten Ebene ({@code muster}, {@code satz}, {@code recherche}, {@code typ}); sie
 *       dürfen deshalb in der Datei nach ihrer Benutzung stehen.
 *   <li><b>Deklarationen</b> ({@code klasse}, {@code enum}, {@code sealed}, {@code drucker}, {@code objekt},
 *       {@code schnittstelle}), danach prüft ein Lauf über alle Dateien die Typnamen (5.5).
 * </ol>
 *
 * <h2>Festlegungen, wo der Entwurf offen lässt</h2>
 *
 * <ul>
 *   <li>Die Namen von Mustern, Sätzen, Recherche-Blöcken und Typen (oberste Ebene, auch Records eines
 *       {@code sealed}) sind je über alle Beschreibungen eindeutig; Muster und Sätze teilen einen Namensraum.
 *   <li>Muster, Sätze, Recherche-Blöcke und Vorlagen sieht eine Beschreibung nur, wenn sie selbst sie
 *       definiert oder sie über {@code use} (auch mittelbar) kommen. Typen kennt jede Beschreibung.
 *   <li>{@code use} derselben Datei zweimal in einer Beschreibung und jeder Kreis (auch auf sich selbst) sind
 *       Fehler; zwei Beschreibungen, die dieselbe dritte benutzen, sind erlaubt.
 *   <li>Verschachtelte Typen sind als Typnamen bekannt, müssen aber nicht eindeutig sein.
 *   <li>Eine Beschreibung ohne {@code ende} eines Blocks: Fehler in der öffnenden Zeile; das erste {@code ende}
 *       beendet den Block, auch in einer Vorlage.
 *   <li>Ein Tabulator am Zeilenanfang außerhalb wörtlicher Blöcke wird gemeldet und dann wie zwei Leerzeichen gelesen.
 *   <li>Stufe 2b: Die passende {@code )} der Argumente einer Enum-Konstante sucht der Leser nur über {@code (} und
 *       {@code )} außerhalb von Literalen; eckige und geschweifte Klammern zählen dort nicht (anders als im
 *       Startwert).
 *   <li>Stufe 2b: Ein Enum mit Feldern und ohne Konstante ist ein Fehler mit der Zeile des Enums (Java bräuchte
 *       sonst ein einzelnes {@code ;}). Entscheidung des Besitzers vom 21.11.2026, im Entwurf Stufe 2b, Abschnitt 5,
 *       <i>Konstanten nötig</i>.
 *   <li>Stufe 2b: Eine fehlerhafte Feld- oder Konstantenzeile eines Enums zählt trotzdem als Feld bzw. Konstante;
 *       so entstehen daraus keine Folgefehler wie "Konstante mit Argumenten in einem Enum ohne Felder".
 *   <li>Stufe 2b: Die Typparameter gelten in der Kopfzeile ({@code ist}, {@code erbt}, Schranken) und in den Feld-
 *       und Konstantentypen der Deklaration als bekannte Typen.
 * </ul>
 */
public final class GenReader {
  private static final Pattern NAME = Pattern.compile("[\\p{L}_][\\p{L}\\p{N}_]*");
  private static final Pattern MUSTERNAME = Pattern.compile("[\\p{L}_][\\p{L}\\p{N}_-]*");
  private static final Pattern QUALIFIZIERT =
      Pattern.compile("[\\p{L}_][\\p{L}\\p{N}_]*(\\.[\\p{L}_][\\p{L}\\p{N}_]*)+");
  private static final Pattern FELD = Pattern.compile("[\\p{L}_][\\p{L}\\p{N}_]*:.+");
  private static final Pattern BEREICH = Pattern.compile("(-?\\d+)?\\.\\.(-?\\d+)?");
  private static final Pattern TYPNAME =
      Pattern.compile("[\\p{L}_$][\\p{L}\\p{N}_$]*(?:\\.[\\p{L}_$][\\p{L}\\p{N}_$]*)*");
  private static final Pattern PLATZHALTER = Pattern.compile("\\{\\{(.*?)}}");
  private static final Pattern VORLAGENKOPF = Pattern.compile("vorlage\\s+(\\S+?)\\((.*)\\)");
  private static final Set<String> FORMEN = Set.of("einzeilig", "umbruch", "untereinander");
  private static final Set<String> PRIMITIVE =
      Set.of("int", "long", "short", "byte", "char", "boolean", "float", "double", "void");
  private static final Set<String> RESERVIERT =
      Set.of(
          "use", "paket", "typ", "muster", "satz", "recherche", "vorlage", "klasse", "enum", "sealed", "drucker",
          "ende", "doc", "methode", "import", "gemeinsam", "form", "ist", "wurzel", "importiert", "objekt",
          "schnittstelle", "konstante");
  /** Schlüsselwörter verschachtelter Typen in {@code klasse}, {@code objekt}, {@code schnittstelle} (Stufe 2b, 3). */
  private static final Set<String> TYPWOERTER = Set.of("klasse", "enum", "objekt", "schnittstelle");
  /** Zeilenarten, die {@link TypBau#gemeinsam} behandelt. */
  private static final Set<String> BAU_ZEILEN = Set.of("doc", "methode", "import", "recherche");
  /** Teile der Kopfzeile eines {@code objekt}, die bei {@code schnittstelle} Fehler sind (Stufe 2b, 4). */
  private static final Set<String> KOPFWOERTER = Set.of("abstrakt", "final", "erbt");
  /** Wörter, vor denen ein Startwert endet (Stufe 2b, 3, *Startwert*, Punkt 1). */
  private static final List<String> ENDWOERTER = List.of("fest", "get", "set", "prüfe");

  private final Path root;
  private final List<Err> fehler = new ArrayList<>();
  private final Map<String, Datei> dateien = new LinkedHashMap<>();
  private final Set<String> vorhanden = new HashSet<>();
  private final Deque<String> stapel = new ArrayDeque<>();
  private final Map<String, Muster> musterAlle = new LinkedHashMap<>();
  private final Map<String, String> namen = new HashMap<>();
  private final Map<String, String> rechercheNamen = new HashMap<>();
  private final Map<String, String> typNamen = new LinkedHashMap<>();
  private final Set<String> verschachtelt = new HashSet<>();
  private final Map<String, String> typen = new LinkedHashMap<>();
  private final List<TypRef> typRefs = new ArrayList<>();
  private String wurzel;
  private String wurzelZeile;
  /** Nur für {@link #aufrufErgebnisse}: Text, der statt des Dateiinhalts gelesen wird. */
  private Map<String, String> ersetzt = Map.of();
  /** Nur für {@link #aufrufErgebnisse}: gesammelte Ergebnisse der Aufrufe in {@link #ergebnisDatei}. */
  private Map<Integer, String> ergebnisse;
  private String ergebnisDatei;

  private GenReader(Path root) {
    this.root = root;
  }

  /**
   * Liest alle Beschreibungen unter {@code generatorFiles} (ohne {@code index.gen} der obersten Ebene).
   *
   * @param generatorFiles der Ordner {@code generatorFiles}
   * @return das Modell aller Beschreibungen
   * @throws GenException wenn mindestens eine Beschreibung einen Fehler hat; trägt alle Fehler des Laufs
   */
  public static GenModel.Project read(Path generatorFiles) throws GenException {
    return new GenReader(generatorFiles).lesen();
  }

  /**
   * Die ersten Zeilen der Ergebnisse der Vorlagenaufrufe einer Beschreibung (für die Adresse {@code @ gen}, Stufe 2,
   * 11.6). Gelesen wird wie in {@link #read}, nur dass {@code rel} mit {@code text} (dem Stand einer Änderungsliste)
   * statt mit dem Inhalt der Datei gelesen wird; weitere Beschreibungen ({@code use}) kommen von der Platte.
   * Fehler der Beschreibung werden nicht gemeldet; ein Aufruf, den der Leser nicht einsetzen kann, fehlt im Ergebnis.
   *
   * @param generatorFiles der Ordner {@code generatorFiles}
   * @param rel Pfad der Beschreibung relativ dazu
   * @param text Zeilen der Beschreibung (Zeilenende {@code \n})
   * @return Zeilennummer des Aufrufs in {@code rel} auf die erste Zeile seines Ergebnisses (mit Einrückung des
   *     Aufrufs); leer, wenn die Beschreibung nicht lesbar ist
   */
  static Map<Integer, String> aufrufErgebnisse(Path generatorFiles, String rel, String text) {
    GenReader leser = new GenReader(generatorFiles);
    leser.ersetzt = Map.of(rel, text);
    leser.ergebnisse = new HashMap<>();
    leser.ergebnisDatei = rel;
    try {
      leser.vorhanden.addAll(leser.beschreibungen());
      leser.vorhanden.add(rel);
      leser.laden(rel);
    }
    catch(IOException | RuntimeException e) {
      return Map.of();
    }
    return leser.ergebnisse;
  }

  /** Alle Beschreibungen unter dem Ordner (ohne {@code index.gen} der obersten Ebene), sortiert. */
  private List<String> beschreibungen() throws IOException {
    List<String> alle = new ArrayList<>();
    try(Stream<Path> s = Files.walk(root)) {
      s.filter(Files::isRegularFile)
          .map(p -> root.relativize(p).toString().replace('\\', '/'))
          .filter(rel -> rel.endsWith(".gen") && !rel.equals("index.gen"))
          .forEach(alle::add);
    }
    Collections.sort(alle);
    return alle;
  }

  // ---------------------------------------------------------------- Ablauf

  private GenModel.Project lesen() throws GenException {
    List<String> alle;
    try {
      alle = beschreibungen();
    }
    catch(IOException e) {
      throw new GenException(List.of("FEHL  .:0  Ordner nicht lesbar: " + e));
    }
    vorhanden.addAll(alle);
    for(String rel : alle) {
      laden(rel);
    }
    typenPruefen();
    if(!fehler.isEmpty()) {
      fehler.sort(Comparator.comparing(Err::datei).thenComparingInt(Err::zeile));
      Set<String> zeilen = new LinkedHashSet<>();
      for(Err e : fehler) {
        zeilen.add("FEHL  " + e.datei() + ":" + e.zeile() + "  " + e.grund());
      }
      throw new GenException(new ArrayList<>(zeilen));
    }
    List<Decl> decls = new ArrayList<>();
    for(String rel : alle) {
      decls.addAll(dateien.get(rel).decls);
    }
    return new GenModel.Project(
        List.copyOf(decls), Collections.unmodifiableMap(musterAlle), Collections.unmodifiableMap(typen), wurzel);
  }

  private Datei laden(String rel) {
    Datei d = dateien.get(rel);
    if(d != null) {
      return d;
    }
    d = new Datei(rel);
    dateien.put(rel, d);
    stapel.push(rel);
    try {
      String text = ersetzt.containsKey(rel) ? ersetzt.get(rel) : Files.readString(root.resolve(rel));
      if(text.startsWith("﻿")) {
        text = text.substring(1);
      }
      text = text.replace("\r\n", "\n");
      List<Z> roh = new ArrayList<>();
      if(!text.isEmpty()) {
        String[] teile = text.split("\n", -1);
        int n = teile.length - (text.endsWith("\n") ? 1 : 0);
        for(int i = 0; i < n; i++) {
          roh.add(new Z(i + 1, teile[i]));
        }
      }
      List<Z> zeilen = new ArrayList<>();
      verarbeite(d, roh, false, zeilen);
      oberste(d, zeilen, true);
      oberste(d, zeilen, false);
    }
    catch(IOException e) {
      err(d, 0, "Datei nicht lesbar: " + e);
    }
    finally {
      stapel.pop();
    }
    return d;
  }

  // ---------------------------------------------------------------- Vorbereiten: use, vorlage

  private void verarbeite(Datei d, List<Z> in, boolean erweitert, List<Z> out) {
    int i = 0;
    while(i < in.size()) {
      Z z = in.get(i);
      String s = z.text().strip();
      if(s.isEmpty() || s.startsWith("#")) {
        out.add(z);
        i++;
        continue;
      }
      z = tabulatorErsetzen(d, z);
      int ein = spaces(z.text());
      String wort = erstesWort(s);
      if(wort.equals("muster") || wort.equals("doc") || wort.equals("methode")) {
        out.add(z);
        i++;
        while(i < in.size()) {
          Z b = in.get(i++);
          out.add(b);
          if(b.text().strip().equals("ende")) {
            break;
          }
        }
        continue;
      }
      if(ein == 0 && (wort.equals("use") || wort.equals("vorlage"))) {
        if(erweitert) {
          err(d, z.nr(), "Vorlage in Vorlage: '" + wort + "'");
          i++;
        }
        else if(wort.equals("use")) {
          use(d, z, s);
          i++;
        }
        else {
          i = vorlageDefinition(d, in, i, s);
        }
        continue;
      }
      Vorlage v = findVorlage(d, wort);
      if(v != null) {
        if(erweitert) {
          err(d, z.nr(), "Vorlage in Vorlage: '" + wort + "'");
        }
        else {
          aufruf(d, z, s, v, out);
        }
        i++;
        continue;
      }
      out.add(z);
      i++;
    }
  }

  private Z tabulatorErsetzen(Datei d, Z z) {
    String t = z.text();
    int k = 0;
    while(k < t.length() && (t.charAt(k) == ' ' || t.charAt(k) == '\t')) {
      k++;
    }
    if(t.substring(0, k).indexOf('\t') < 0) {
      return z;
    }
    err(d, z.nr(), "Tabulator am Zeilenanfang");
    return new Z(z.nr(), t.substring(0, k).replace("\t", "  ") + t.substring(k));
  }

  private void use(Datei d, Z z, String s) {
    try {
      List<Word> w = GenWords.of(s);
      if(w.size() != 2 || w.get(1).quoted()) {
        throw new Syntax("use erwartet genau einen Pfad");
      }
      String pfad = w.get(1).raw();
      if(stapel.contains(pfad)) {
        List<String> weg = new ArrayList<>();
        Iterator<String> it = stapel.descendingIterator();
        while(it.hasNext()) {
          weg.add(it.next());
        }
        weg = new ArrayList<>(weg.subList(weg.indexOf(pfad), weg.size()));
        weg.add(pfad);
        throw new Syntax("use im Kreis: " + String.join(" -> ", weg));
      }
      if(d.uses.contains(pfad)) {
        throw new Syntax("use doppelt: " + pfad);
      }
      if(!vorhanden.contains(pfad)) {
        throw new Syntax("use: Beschreibung nicht gefunden: " + pfad);
      }
      d.uses.add(pfad);
      laden(pfad);
    }
    catch(Syntax e) {
      err(d, z.nr(), e.getMessage());
    }
  }

  private int vorlageDefinition(Datei d, List<Z> in, int i, String kopf) {
    Z z = in.get(i);
    int j = i + 1;
    List<Z> body = new ArrayList<>();
    boolean zu = false;
    while(j < in.size()) {
      Z b = in.get(j++);
      if(b.text().strip().equals("ende")) {
        zu = true;
        break;
      }
      body.add(b);
    }
    if(!zu) {
      err(d, z.nr(), "ende fehlt");
      return j;
    }
    Matcher m = VORLAGENKOPF.matcher(kopf);
    if(!m.matches()) {
      err(d, z.nr(), "Kopf der Vorlage erwartet: vorlage <Name>(<Parameter>, …)");
      return j;
    }
    String name = m.group(1);
    if(!NAME.matcher(name).matches() || RESERVIERT.contains(name)) {
      err(d, z.nr(), "ungültiger Vorlagenname '" + name + "'");
      return j;
    }
    List<String> params = new ArrayList<>();
    boolean rest = false;
    if(!m.group(2).isBlank()) {
      for(String p : m.group(2).split(",", -1)) {
        String q = p.strip();
        if(q.endsWith("…")) {
          rest = true;
          q = q.substring(0, q.length() - 1).strip();
        }
        if(!NAME.matcher(q).matches() || params.contains(q)) {
          err(d, z.nr(), "ungültiger oder doppelter Parameter '" + q + "'");
          return j;
        }
        params.add(q);
      }
    }
    int ein = spaces(z.text()) + 2;
    List<String> zeilen = new ArrayList<>();
    for(Z b : body) {
      String t = b.text();
      String erstes = erstesWort(t.strip());
      if(erstes.equals("vorlage") || erstes.equals(name) || findVorlage(d, erstes) != null) {
        err(d, b.nr(), "Vorlage in Vorlage: '" + erstes + "'");
      }
      Matcher pm = PLATZHALTER.matcher(t);
      while(pm.find()) {
        if(!params.contains(pm.group(1))) {
          err(d, b.nr(), "Vorlage kennt nur {{Parameter}}: " + pm.group());
        }
      }
      if(t.isBlank()) {
        zeilen.add("");
      }
      else if(spaces(t) < ein) {
        err(d, b.nr(), "Inhaltszeile der Vorlage nicht um 2 eingerückt");
        zeilen.add(t.strip());
      }
      else {
        zeilen.add(t.substring(ein));
      }
    }
    if(findVorlage(d, name) != null) {
      err(d, z.nr(), "Vorlage '" + name + "' doppelt");
    }
    else {
      d.vorlagen.put(name, new Vorlage(params, rest, zeilen));
    }
    return j;
  }

  private void aufruf(Datei d, Z z, String s, Vorlage v, List<Z> out) {
    int fehlerVorher = fehler.size();
    int ausgabeVorher = out.size();
    List<Word> w;
    try {
      w = GenWords.of(s);
    }
    catch(Syntax e) {
      err(d, z.nr(), e.getMessage());
      return;
    }
    String name = w.get(0).raw();
    List<Word> args = w.subList(1, w.size());
    int np = v.params().size();
    boolean passt = v.rest() ? args.size() >= np - 1 : args.size() == np;
    if(!passt) {
      err(d, z.nr(), "Vorlage '" + name + "' erwartet " + (v.rest() ? "mindestens " + (np - 1) : "" + np)
          + " Argumente, hat " + args.size());
      return;
    }
    Map<String, String> wert = new HashMap<>();
    for(int p = 0; p < np; p++) {
      String text;
      if(v.rest() && p == np - 1) {
        text = args.size() > p ? s.substring(args.get(p).start()) : "";
      }
      else {
        text = args.get(p).raw();
      }
      wert.put(v.params().get(p), text);
    }
    String prefix = z.text().substring(0, spaces(z.text()));
    List<Z> neu = new ArrayList<>();
    for(String zeile : v.body()) {
      Matcher m = PLATZHALTER.matcher(zeile);
      String ersetzt = m.replaceAll(r -> Matcher.quoteReplacement(wert.get(r.group(1))));
      neu.add(new Z(z.nr(), ersetzt.isBlank() ? "" : prefix + ersetzt));
    }
    verarbeite(d, neu, true, out);
    if(ergebnisse != null && d.rel.equals(ergebnisDatei) && fehler.size() == fehlerVorher
        && out.size() > ausgabeVorher) {
      ergebnisse.put(z.nr(), out.get(ausgabeVorher).text());
    }
  }

  // ---------------------------------------------------------------- Oberste Ebene

  private void oberste(Datei d, List<Z> zl, boolean definitionen) {
    Ctx c = new Ctx(d, zl);
    while(c.i < zl.size()) {
      Z z = zl.get(c.i++);
      if(leer(z)) {
        continue;
      }
      int ein = spaces(z.text());
      if(ein > 0) {
        if(definitionen) {
          err(d, z.nr(), "Einrückung ohne zugehörige Zeile");
        }
        c.i = skip(zl, c.i, 0);
        continue;
      }
      String wort = erstesWort(z.text());
      switch(wort) {
        case "muster" -> {
          if(definitionen) {
            musterLesen(c, z);
          }
          else {
            c.i = blockEnde(zl, c.i);
          }
        }
        case "satz" -> {
          if(definitionen) {
            satzLesen(d, z);
          }
        }
        case "typ" -> {
          if(definitionen) {
            typLesen(d, z);
          }
        }
        case "recherche" -> {
          if(definitionen) {
            rechercheLesen(c, z);
          }
          else {
            c.i = skip(zl, c.i, 0);
          }
        }
        case "paket" -> {
          if(!definitionen) {
            paketLesen(c, z);
          }
        }
        case "klasse", "enum", "sealed", "drucker", "objekt", "schnittstelle" -> {
          if(definitionen) {
            c.i = skip(zl, c.i, 0);
          }
          else {
            deklaration(c, z, wort);
          }
        }
        default -> {
          if(definitionen) {
            err(d, z.nr(), "unbekannte Anweisung '" + wort + "'");
          }
          c.i = skip(zl, c.i, 0);
        }
      }
    }
  }

  private void musterLesen(Ctx c, Z z) {
    List<String> inhalt = lesBlock(c, 0);
    Datei d = c.d;
    try {
      List<Word> w = GenWords.of(z.text().strip());
      if(w.size() < 2 || w.get(1).quoted() || !MUSTERNAME.matcher(w.get(1).raw()).matches()) {
        throw new Syntax("Name nach 'muster' erwartet");
      }
      String name = w.get(1).raw();
      List<String> importiert = new ArrayList<>();
      if(w.size() > 2) {
        if(!w.get(2).raw().equals("importiert") || w.size() == 3) {
          throw new Syntax("erwartet: muster <Name> [importiert <Typ>…]");
        }
        for(int j = 3; j < w.size(); j++) {
          String t = w.get(j).raw();
          if(w.get(j).quoted() || !(NAME.matcher(t).matches() || QUALIFIZIERT.matcher(t).matches())) {
            throw new Syntax("ungültiger Typ nach 'importiert': " + t);
          }
          if(NAME.matcher(t).matches()) {
            typRefs.add(new TypRef(d, z.nr(), t));
          }
          importiert.add(t);
        }
      }
      namePruefen(d, z.nr(), name);
      String text = inhalt.isEmpty() ? "" : String.join("\n", inhalt) + "\n";
      Muster m = new Muster(d.rel, z.nr(), name, List.copyOf(importiert), text);
      d.muster.put(name, m);
      musterAlle.put(name, m);
    }
    catch(Syntax e) {
      err(d, z.nr(), e.getMessage());
    }
  }

  private void satzLesen(Datei d, Z z) {
    try {
      List<Word> w = GenWords.of(z.text().strip());
      if(w.size() < 4 || w.get(1).quoted() || !MUSTERNAME.matcher(w.get(1).raw()).matches()
          || !w.get(2).raw().equals("=")) {
        throw new Syntax("erwartet: satz <Name> = <Muster>…");
      }
      List<String> liste = new ArrayList<>();
      for(int j = 3; j < w.size(); j++) {
        if(w.get(j).quoted() || !MUSTERNAME.matcher(w.get(j).raw()).matches()) {
          throw new Syntax("Musternamen erwartet, gefunden: " + w.get(j).raw());
        }
        liste.add(w.get(j).raw());
      }
      namePruefen(d, z.nr(), w.get(1).raw());
      d.saetze.put(w.get(1).raw(), liste);
    }
    catch(Syntax e) {
      err(d, z.nr(), e.getMessage());
    }
  }

  private void namePruefen(Datei d, int nr, String name) {
    String vorher = namen.putIfAbsent(name, d.rel + ":" + nr);
    if(vorher != null) {
      throw new Syntax("Name '" + name + "' doppelt (schon in " + vorher + ")");
    }
  }

  private void typLesen(Datei d, Z z) {
    try {
      List<Word> w = GenWords.of(z.text().strip());
      boolean istWurzel = w.size() == 4 && w.get(3).raw().equals("wurzel");
      if((w.size() != 3 && !istWurzel) || w.get(1).quoted() || w.get(2).quoted()
          || !NAME.matcher(w.get(1).raw()).matches() || !QUALIFIZIERT.matcher(w.get(2).raw()).matches()) {
        throw new Syntax("erwartet: typ <Kurzname> <voll qualifizierter Name> [wurzel]");
      }
      String kurz = w.get(1).raw();
      typName(d, z.nr(), kurz);
      typen.put(kurz, w.get(2).raw());
      if(istWurzel) {
        if(wurzel != null) {
          throw new Syntax("zweite wurzel (schon in " + wurzelZeile + ")");
        }
        wurzel = kurz;
        wurzelZeile = d.rel + ":" + z.nr();
      }
    }
    catch(Syntax e) {
      err(d, z.nr(), e.getMessage());
    }
  }

  private void typName(Datei d, int nr, String name) {
    String vorher = typNamen.putIfAbsent(name, d.rel + ":" + nr);
    if(vorher != null) {
      throw new Syntax("Typname '" + name + "' doppelt (schon in " + vorher + ")");
    }
  }

  private void rechercheLesen(Ctx c, Z z) {
    Datei d = c.d;
    List<GenModel.Link> links = new ArrayList<>();
    while(c.i < c.zl.size() && (leer(c.zl.get(c.i)) || spaces(c.zl.get(c.i).text()) > 0)) {
      Z l = c.zl.get(c.i++);
      if(leer(l)) {
        continue;
      }
      try {
        List<Word> w = GenWords.of(l.text().strip());
        if(spaces(l.text()) != 2 || w.size() != 2 || w.get(0).quoted() || !w.get(1).quoted()) {
          throw new Syntax("Link erwartet: <URL> \"<Titel>\" (um 2 eingerückt)");
        }
        links.add(new GenModel.Link(w.get(0).raw(), w.get(1).value()));
      }
      catch(Syntax e) {
        err(d, l.nr(), e.getMessage());
      }
    }
    try {
      List<Word> w = GenWords.of(z.text().strip());
      if(w.size() != 2 || w.get(1).quoted() || !MUSTERNAME.matcher(w.get(1).raw()).matches()) {
        throw new Syntax("erwartet: recherche <Name>");
      }
      if(links.isEmpty()) {
        throw new Syntax("recherche ohne Links");
      }
      String name = w.get(1).raw();
      String vorher = rechercheNamen.putIfAbsent(name, d.rel + ":" + z.nr());
      if(vorher != null) {
        throw new Syntax("recherche '" + name + "' doppelt (schon in " + vorher + ")");
      }
      d.recherchen.put(name, new Recherche(name, List.copyOf(links)));
    }
    catch(Syntax e) {
      err(d, z.nr(), e.getMessage());
    }
  }

  private void paketLesen(Ctx c, Z z) {
    try {
      List<Word> w = GenWords.of(z.text().strip());
      if(w.size() != 2 || w.get(1).quoted()
          || !(NAME.matcher(w.get(1).raw()).matches() || QUALIFIZIERT.matcher(w.get(1).raw()).matches())) {
        throw new Syntax("erwartet: paket <Paketname>");
      }
      c.paket = w.get(1).raw();
    }
    catch(Syntax e) {
      err(c.d, z.nr(), e.getMessage());
    }
  }

  // ---------------------------------------------------------------- Deklarationen

  private void deklaration(Ctx c, Z z, String wort) {
    if(c.paket == null) {
      err(c.d, z.nr(), "paket fehlt vor der ersten Deklaration");
    }
    Decl decl =
        switch(wort) {
          case "klasse" -> klasse(c, z, 0);
          case "enum" -> enumLesen(c, z, 0);
          case "sealed" -> sealed(c, z, 0);
          case "objekt" -> objekt(c, z, 0);
          case "schnittstelle" -> schnittstelle(c, z, 0);
          default -> drucker(c, z);
        };
    if(decl != null) {
      c.d.decls.add(decl);
      oberstenNamen(c.d, decl);
    }
  }

  private void oberstenNamen(Datei d, Decl decl) {
    try {
      typName(d, decl.zeile(), decl.name());
    }
    catch(Syntax e) {
      err(d, decl.zeile(), e.getMessage());
    }
    if(decl instanceof GenModel.SealedDecl s) {
      for(Decl e : s.eintraege()) {
        oberstenNamen(d, e);
      }
    }
  }

  private GenModel.KlasseDecl klasse(Ctx c, Z z, int ein) {
    Kopf k;
    try {
      k = kopf(c.d, GenWords.of(z.text().strip()), true, true);
      musterPruefen(k.muster(), false);
    }
    catch(Syntax e) {
      err(c.d, z.nr(), e.getMessage());
      c.i = skip(c.zl, c.i, ein);
      return null;
    }
    if(ein > 0) {
      verschachtelt.add(k.name());
    }
    TypBau b = new TypBau(c, k.kurz());
    List<Feld> felder = new ArrayList<>();
    List<Decl> inneren = new ArrayList<>();
    Set<String> feldNamen = new HashSet<>();
    koerper(c, ein, (zz, kk, w) -> {
      String wort = w.get(0).raw();
      if(TYPWOERTER.contains(wort)) {
        Decl n = verschachtelterTyp(c, zz, kk, wort);
        if(n != null) {
          inneren.add(n);
        }
      }
      else if(!b.gemeinsam(zz, kk, w)) {
        Feld f = feld(c.d, zz, w);
        if(!feldNamen.add(f.name())) {
          throw new Syntax("Feld '" + f.name() + "' doppelt");
        }
        if(f.doc() != null) {
          b.kurzMarke();
        }
        felder.add(f);
      }
    });
    typRefs.add(new TypRef(c.d, z.nr(), k.ist()));
    return new GenModel.KlasseDecl(
        c.d.rel, z.nr(), c.paket, k.name(), k.form(), k.ist(), k.muster(), b.doc(), List.copyOf(felder),
        List.copyOf(b.recherche), List.copyOf(b.importe), List.copyOf(b.methoden), List.copyOf(inneren));
  }

  private GenModel.EnumDecl enumLesen(Ctx c, Z z, int ein) {
    Kopf k;
    try {
      k = kopf(c.d, GenWords.of(z.text().strip()), false, false);
    }
    catch(Syntax e) {
      err(c.d, z.nr(), e.getMessage());
      c.i = skip(c.zl, c.i, ein);
      return null;
    }
    if(ein > 0) {
      verschachtelt.add(k.name());
    }
    TypBau b = new TypBau(c, k.kurz());
    List<Feld> felder = new ArrayList<>();
    List<GenModel.Konstante> konstanten = new ArrayList<>();
    Set<String> feldNamen = new HashSet<>();
    Set<String> konstNamen = new HashSet<>();
    boolean[] feldZeile = {false};
    boolean[] konstZeile = {false};
    koerperRoh(c, ein, (zz, kk, s) -> {
      String erstes = erstesWortRumpf(s);
      if(BAU_ZEILEN.contains(erstes)) {
        bauZeile(b, zz, kk, s, erstes);
        return;
      }
      if(istEnumFeld(s)) {
        feldZeile[0] = true;
        Feld f = enumFeld(c.d, zz, s);
        if(!feldNamen.add(f.name())) {
          throw new Syntax("Feld '" + f.name() + "' doppelt");
        }
        felder.add(f);
        return;
      }
      konstZeile[0] = true;
      String name;
      String argumente = null;
      String kurz;
      int klammer = s.indexOf('(');
      if(klammer >= 0 && klammer == erstes.length()) {
        name = erstes;
        int zu = argumenteEnde(s, klammer);
        if(zu < 0) {
          throw new Syntax("Argumente ohne passende ')'");
        }
        argumente = s.substring(klammer + 1, zu);
        List<Word> rest = GenWords.of(s.substring(zu + 1));
        if(rest.size() > 1 || (rest.size() == 1 && !rest.get(0).quoted())) {
          throw new Syntax("hinter den Argumenten ist nur ein Javadoc-Text erlaubt");
        }
        kurz = rest.isEmpty() ? null : rest.get(0).value();
      }
      else {
        List<Word> w = GenWords.of(s);
        if(w.get(0).quoted()) {
          throw new Syntax("unbekannte Zeile '" + w.get(0).raw() + "'");
        }
        name = w.get(0).raw();
        if(w.size() > 2 || (w.size() == 2 && !w.get(1).quoted())) {
          throw new Syntax("unerwartetes Wort '" + w.get(1).raw() + "' hinter der Konstante");
        }
        kurz = w.size() == 2 ? w.get(1).value() : null;
      }
      if(!NAME.matcher(name).matches()) {
        throw new Syntax("unbekannte Zeile '" + name + "'");
      }
      Doc doc = kurz == null ? Doc.KEIN : new Doc(kurz, null, false);
      int j = c.i;
      while(j < c.zl.size() && leer(c.zl.get(j))) {
        j++;
      }
      Syntax spaeter = null;
      if(j < c.zl.size() && spaces(c.zl.get(j).text()) == kk + 2 && erstesWort(c.zl.get(j).text()).equals("doc")) {
        Z dz = c.zl.get(j);
        c.i = j + 1;
        List<String> zeilen = lesBlock(c, kk + 2);
        try {
          boolean einzeilig = docKopf(GenWords.of(dz.text().strip()), zeilen);
          if(kurz != null) {
            spaeter = new Syntax("\"…\" und doc an derselben Konstante sind nicht erlaubt");
          }
          doc = new Doc(null, List.copyOf(zeilen), einzeilig);
        }
        catch(Syntax e) {
          err(c.d, dz.nr(), e.getMessage());
        }
      }
      if(!konstNamen.add(name)) {
        throw new Syntax("Konstante '" + name + "' doppelt");
      }
      konstanten.add(new GenModel.Konstante(name, doc, zz.nr(), argumente));
      if(spaeter != null) {
        throw spaeter;
      }
    });
    if(feldZeile[0]) {
      if(!konstZeile[0]) {
        err(c.d, z.nr(), "Enum mit Feldern ohne Konstante");
      }
      for(GenModel.Konstante x : konstanten) {
        if(x.argumente() == null) {
          err(c.d, x.zeile(), "Konstante '" + x.name() + "' ohne Argumente in einem Enum mit Feldern");
        }
      }
    }
    else {
      for(GenModel.Konstante x : konstanten) {
        if(x.argumente() != null) {
          err(c.d, x.zeile(), "Konstante '" + x.name() + "' mit Argumenten in einem Enum ohne Felder");
        }
      }
    }
    typRefs.add(new TypRef(c.d, z.nr(), k.ist()));
    return new GenModel.EnumDecl(
        c.d.rel, z.nr(), c.paket, k.name(), k.ist(), b.doc(), List.copyOf(b.recherche), List.copyOf(felder),
        List.copyOf(konstanten), List.copyOf(b.importe), List.copyOf(b.methoden));
  }

  /** Ein verschachtelter Typ (Stufe 2b, 3, *Verschachtelte Typen*); {@code wort} ist sein Schlüsselwort. */
  private Decl verschachtelterTyp(Ctx c, Z z, int ein, String wort) {
    return switch(wort) {
      case "klasse" -> klasse(c, z, ein);
      case "enum" -> enumLesen(c, z, ein);
      case "objekt" -> objekt(c, z, ein);
      default -> schnittstelle(c, z, ein);
    };
  }

  /** Eine Zeile {@code doc}, {@code methode}, {@code import} oder {@code recherche} im Rumpf. */
  private static void bauZeile(TypBau b, Z z, int k, String s, String erstes) {
    if(!b.gemeinsam(z, k, GenWords.of(s))) {
      throw new Syntax("unbekannte Zeile '" + erstes + "'");
    }
  }

  private GenModel.ObjektDecl objekt(Ctx c, Z z, int ein) {
    KopfB k;
    try {
      k = kopfB(c.d, GenWords.of(z.text().strip()), true);
    }
    catch(Syntax e) {
      err(c.d, z.nr(), e.getMessage());
      c.i = skip(c.zl, c.i, ein);
      return null;
    }
    if(ein > 0) {
      verschachtelt.add(k.name());
    }
    Set<String> lokal = Set.copyOf(k.typParameterNamen());
    TypBau b = new TypBau(c, k.kurz());
    List<Feld> felder = new ArrayList<>();
    List<Decl> inneren = new ArrayList<>();
    Set<String> feldNamen = new HashSet<>();
    koerperRoh(c, ein, (zz, kk, s) -> {
      String erstes = erstesWortRumpf(s);
      if(TYPWOERTER.contains(erstes)) {
        Decl n = verschachtelterTyp(c, zz, kk, erstes);
        if(n != null) {
          inneren.add(n);
        }
      }
      else if(erstes.equals("konstante")) {
        throw new Syntax("konstante gibt es im Rumpf von objekt nicht");
      }
      else if(BAU_ZEILEN.contains(erstes)) {
        bauZeile(b, zz, kk, s, erstes);
      }
      else {
        Feld f = objektFeld(c.d, zz, s, lokal);
        if(!feldNamen.add(f.name())) {
          throw new Syntax("Feld '" + f.name() + "' doppelt");
        }
        felder.add(f);
      }
    });
    List<String> ausdruecke = new ArrayList<>(k.ist());
    if(k.erbt() != null) {
      ausdruecke.add(k.erbt());
    }
    ausdruecke.addAll(k.schranken());
    typRefs.add(new TypRef(c.d, z.nr(), ausdruecke, lokal));
    return new GenModel.ObjektDecl(
        c.d.rel, z.nr(), c.paket, k.name(), k.typParameter(), k.typParameterNamen(), k.abstrakt(), k.endgueltig(),
        k.erbt(), k.ist(), k.muster(), b.doc(), List.copyOf(felder), List.copyOf(b.recherche), List.copyOf(b.importe),
        List.copyOf(b.methoden), List.copyOf(inneren));
  }

  private GenModel.SchnittstelleDecl schnittstelle(Ctx c, Z z, int ein) {
    KopfB k;
    try {
      k = kopfB(c.d, GenWords.of(z.text().strip()), false);
    }
    catch(Syntax e) {
      err(c.d, z.nr(), e.getMessage());
      c.i = skip(c.zl, c.i, ein);
      return null;
    }
    if(ein > 0) {
      verschachtelt.add(k.name());
    }
    Set<String> lokal = Set.copyOf(k.typParameterNamen());
    TypBau b = new TypBau(c, k.kurz());
    List<Feld> konstanten = new ArrayList<>();
    List<Decl> inneren = new ArrayList<>();
    Set<String> namen = new HashSet<>();
    koerperRoh(c, ein, (zz, kk, s) -> {
      String erstes = erstesWortRumpf(s);
      if(TYPWOERTER.contains(erstes)) {
        Decl n = verschachtelterTyp(c, zz, kk, erstes);
        if(n != null) {
          inneren.add(n);
        }
      }
      else if(erstes.equals("konstante")) {
        Feld f = konstanteZeile(c.d, zz, s, lokal);
        if(!namen.add(f.name())) {
          throw new Syntax("konstante '" + f.name() + "' doppelt");
        }
        konstanten.add(f);
      }
      else if(BAU_ZEILEN.contains(erstes)) {
        bauZeile(b, zz, kk, s, erstes);
      }
      else {
        throw new Syntax("in einer schnittstelle nicht erlaubte Zeile '" + erstes + "'");
      }
    });
    List<String> ausdruecke = new ArrayList<>(k.ist());
    ausdruecke.addAll(k.schranken());
    typRefs.add(new TypRef(c.d, z.nr(), ausdruecke, lokal));
    return new GenModel.SchnittstelleDecl(
        c.d.rel, z.nr(), c.paket, k.name(), k.typParameter(), k.typParameterNamen(), k.ist(), k.muster(), b.doc(),
        List.copyOf(konstanten), List.copyOf(b.recherche), List.copyOf(b.importe), List.copyOf(b.methoden),
        List.copyOf(inneren));
  }

  private GenModel.SealedDecl sealed(Ctx c, Z z, int ein) {
    Kopf k;
    try {
      k = kopf(c.d, GenWords.of(z.text().strip()), false, true);
      musterPruefen(k.muster(), false);
    }
    catch(Syntax e) {
      err(c.d, z.nr(), e.getMessage());
      c.i = skip(c.zl, c.i, ein);
      return null;
    }
    List<Feld> gemeinsam = new ArrayList<>();
    List<Decl> eintraege = new ArrayList<>();
    koerper(c, ein, (zz, kk, w) -> {
      String wort = w.get(0).raw();
      if(wort.equals("gemeinsam")) {
        gemeinsam.addAll(gemeinsamFelder(c.d, zz, w));
      }
      else if(wort.equals("sealed")) {
        GenModel.SealedDecl n = sealed(c, zz, kk);
        if(n != null) {
          eintraege.add(n);
        }
      }
      else {
        eintraege.add(recordZeile(c, zz, w));
      }
    });
    typRefs.add(new TypRef(c.d, z.nr(), k.ist()));
    Doc doc = k.kurz() == null ? Doc.KEIN : new Doc(k.kurz(), null, false);
    return new GenModel.SealedDecl(
        c.d.rel, z.nr(), c.paket, k.name(), k.ist(), k.muster(), doc, List.copyOf(gemeinsam),
        List.copyOf(eintraege));
  }

  private List<Feld> gemeinsamFelder(Datei d, Z z, List<Word> w) {
    if(w.size() < 2) {
      throw new Syntax("gemeinsam erwartet Felder <feld>:<Typ>");
    }
    List<Feld> r = new ArrayList<>();
    for(int j = 1; j < w.size(); j++) {
      Word x = w.get(j);
      if(x.quoted()) {
        if(j != w.size() - 1 || w.size() != 3) {
          throw new Syntax("Javadoc-Text nur bei genau einem Feld, am Zeilenende");
        }
        Feld f = r.get(0);
        r.set(0, new Feld(f.name(), f.typ(), f.liste(), f.optional(), null, null, null, x.value()));
      }
      else if(FELD.matcher(x.raw()).matches()) {
        r.add(feld(d, z, List.of(x)));
      }
      else {
        throw new Syntax("Feld <feld>:<Typ> erwartet, gefunden: " + x.raw());
      }
    }
    return r;
  }

  private GenModel.RecordDecl recordZeile(Ctx c, Z z, List<Word> w) {
    Word w0 = w.get(0);
    if(w0.quoted() || !NAME.matcher(w0.raw()).matches()) {
      throw new Syntax("unbekannte Zeile '" + w0.raw() + "'");
    }
    int j = 1;
    List<String> ist = List.of();
    if(j < w.size() && !w.get(j).quoted() && w.get(j).raw().equals("ist")) {
      Ist r = istListe(w, j + 1, x -> x.quoted() || FELD.matcher(x.raw()).matches());
      ist = r.typen();
      j = r.next();
    }
    List<Feld> felder = new ArrayList<>();
    Set<String> feldNamen = new HashSet<>();
    String doc = null;
    for(; j < w.size(); j++) {
      Word x = w.get(j);
      if(x.quoted()) {
        if(j != w.size() - 1) {
          throw new Syntax("Javadoc-Text nur am Zeilenende");
        }
        doc = x.value();
      }
      else if(FELD.matcher(x.raw()).matches()) {
        Feld f = feld(c.d, z, List.of(x));
        if(!feldNamen.add(f.name())) {
          throw new Syntax("Feld '" + f.name() + "' doppelt");
        }
        felder.add(f);
      }
      else {
        throw new Syntax("Feld <feld>:<Typ> erwartet, gefunden: " + x.raw());
      }
    }
    typRefs.add(new TypRef(c.d, z.nr(), ist));
    return new GenModel.RecordDecl(
        c.d.rel, z.nr(), c.paket, w0.raw(), ist, List.copyOf(felder), doc);
  }

  private GenModel.DruckerDecl drucker(Ctx c, Z z) {
    int ein = 0;
    GenModel.DruckerDecl r = null;
    try {
      List<Word> w = GenWords.of(z.text().strip());
      if(w.size() < 4 || w.get(1).quoted() || !NAME.matcher(w.get(1).raw()).matches()
          || !w.get(2).raw().equals(":")) {
        throw new Syntax("erwartet: drucker <Name> : <Interface>…");
      }
      List<String> interfaces = new ArrayList<>();
      for(int j = 3; j < w.size(); j++) {
        if(w.get(j).quoted() || !NAME.matcher(w.get(j).raw()).matches()) {
          throw new Syntax("Interface-Name erwartet, gefunden: " + w.get(j).raw());
        }
        interfaces.add(w.get(j).raw());
        typRefs.add(new TypRef(c.d, z.nr(), w.get(j).raw()));
      }
      r = new GenModel.DruckerDecl(c.d.rel, z.nr(), c.paket, w.get(1).raw(), List.copyOf(interfaces));
    }
    catch(Syntax e) {
      err(c.d, z.nr(), e.getMessage());
    }
    int j = c.i;
    while(j < c.zl.size() && leer(c.zl.get(j))) {
      j++;
    }
    if(j < c.zl.size() && spaces(c.zl.get(j).text()) > ein) {
      err(c.d, c.zl.get(j).nr(), "drucker hat keine Unterzeilen");
      c.i = skip(c.zl, c.i, ein);
    }
    return r;
  }

  // ---------------------------------------------------------------- Kopfzeilen, Felder

  private record Kopf(String name, String form, List<String> ist, List<String> muster, String kurz) {}

  private record Ist(List<String> typen, int next) {}

  private Kopf kopf(Datei d, List<Word> w, boolean formErlaubt, boolean musterErlaubt) {
    String kw = w.get(0).raw();
    if(w.size() < 2 || w.get(1).quoted() || !NAME.matcher(w.get(1).raw()).matches()) {
      throw new Syntax("Name nach '" + kw + "' erwartet");
    }
    String form = "einzeilig";
    List<String> ist = List.of();
    List<String> muster = List.of();
    String kurz = null;
    boolean formGelesen = false;
    boolean istGelesen = false;
    boolean musterGelesen = false;
    int j = 2;
    while(j < w.size()) {
      Word x = w.get(j);
      if(x.quoted()) {
        if(j != w.size() - 1) {
          throw new Syntax("Javadoc-Text nur am Zeilenende");
        }
        kurz = x.value();
        j++;
      }
      else if(x.raw().equals("form") && formErlaubt && !formGelesen) {
        if(j + 1 >= w.size() || w.get(j + 1).quoted() || !FORMEN.contains(w.get(j + 1).raw())) {
          throw new Syntax("form erwartet einzeilig, umbruch oder untereinander");
        }
        form = w.get(j + 1).raw();
        formGelesen = true;
        j += 2;
      }
      else if(x.raw().equals("ist") && !istGelesen) {
        Ist r = istListe(w, j + 1, y -> y.quoted() || y.raw().equals("form") || y.raw().startsWith(":"));
        ist = r.typen();
        istGelesen = true;
        j = r.next();
      }
      else if(x.raw().startsWith(":") && musterErlaubt && !musterGelesen) {
        List<String> roh = new ArrayList<>();
        if(x.raw().length() > 1) {
          roh.add(x.raw().substring(1));
        }
        j++;
        while(j < w.size() && !w.get(j).quoted()) {
          roh.add(w.get(j).raw());
          j++;
        }
        if(roh.isEmpty()) {
          throw new Syntax("Muster nach ':' erwartet");
        }
        muster = loeseMuster(d, roh);
        musterGelesen = true;
      }
      else {
        throw new Syntax("unerwartetes Wort '" + x.raw() + "'");
      }
    }
    return new Kopf(w.get(1).raw(), form, ist, muster, kurz);
  }

  /**
   * Kopfzeile von {@code objekt} bzw. {@code schnittstelle} (Stufe 2b, 3 und 4).
   *
   * @param name Name ohne Typparameter
   * @param typParameter Text ab {@code <} bis zum passenden {@code >}, oder {@code null}
   * @param typParameterNamen die Namen der Typparameter
   * @param schranken die Schranken der Typparameter (ohne Namen), für die Typprüfung
   * @param abstrakt {@code abstrakt}
   * @param endgueltig {@code final}
   * @param erbt Typ hinter {@code erbt} oder {@code null}
   * @param ist Typen nach {@code ist}
   * @param muster Muster nach {@code :}, Sätze ersetzt
   * @param kurz Javadoc-Text oder {@code null}
   */
  private record KopfB(
      String name,
      String typParameter,
      List<String> typParameterNamen,
      List<String> schranken,
      boolean abstrakt,
      boolean endgueltig,
      String erbt,
      List<String> ist,
      List<String> muster,
      String kurz) {}

  private KopfB kopfB(Datei d, List<Word> w, boolean objekt) {
    String kw = w.get(0).raw();
    if(w.size() < 2 || w.get(1).quoted()) {
      throw new Syntax("Name nach '" + kw + "' erwartet");
    }
    String wort = w.get(1).raw();
    int lt = wort.indexOf('<');
    String name = lt < 0 ? wort : wort.substring(0, lt);
    if(!NAME.matcher(name).matches()) {
      throw new Syntax("Name nach '" + kw + "' erwartet");
    }
    String typParameter = null;
    List<String> namen = new ArrayList<>();
    List<String> schranken = new ArrayList<>();
    if(lt >= 0) {
      int gt = passendesGroesser(wort, lt);
      if(gt < 0) {
        throw new Syntax("Typparameter ohne passendes '>'");
      }
      if(gt != wort.length() - 1) {
        throw new Syntax("Zeichen direkt hinter dem '>' der Typparameter");
      }
      typParameter = wort.substring(lt, gt + 1);
      typParameterLesen(wort.substring(lt + 1, gt), namen, schranken);
    }
    boolean abstrakt = false;
    boolean endgueltig = false;
    String erbt = null;
    List<String> ist = List.of();
    List<String> muster = List.of();
    String kurz = null;
    Set<String> gelesen = new HashSet<>();
    int j = 2;
    while(j < w.size()) {
      Word x = w.get(j);
      if(x.quoted()) {
        if(j != w.size() - 1) {
          throw new Syntax("Javadoc-Text nur am Zeilenende");
        }
        kurz = x.value();
        j++;
        continue;
      }
      String teil = x.raw().startsWith(":") ? ":" : x.raw();
      if(KOPFWOERTER.contains(teil) && !objekt) {
        throw new Syntax("'" + teil + "' gibt es bei schnittstelle nicht");
      }
      if(!KOPFWOERTER.contains(teil) && !teil.equals("ist") && !teil.equals(":")) {
        throw new Syntax("unerwartetes Wort '" + x.raw() + "'");
      }
      if(!gelesen.add(teil)) {
        throw new Syntax("'" + teil + "' doppelt");
      }
      switch(teil) {
        case "abstrakt" -> {
          abstrakt = true;
          j++;
        }
        case "final" -> {
          endgueltig = true;
          j++;
        }
        case "erbt" -> {
          if(j + 1 >= w.size() || w.get(j + 1).quoted()) {
            throw new Syntax("Typ nach 'erbt' erwartet");
          }
          erbt = w.get(j + 1).raw();
          j += 2;
        }
        case "ist" -> {
          Ist r = istListe(w, j + 1, y -> y.quoted() || y.raw().startsWith(":") || KOPFWOERTER.contains(y.raw()));
          ist = r.typen();
          j = r.next();
        }
        default -> {
          List<String> roh = new ArrayList<>();
          if(x.raw().length() > 1) {
            roh.add(x.raw().substring(1));
          }
          j++;
          while(j < w.size() && !w.get(j).quoted()) {
            roh.add(w.get(j).raw());
            j++;
          }
          if(roh.isEmpty()) {
            throw new Syntax("Muster nach ':' erwartet");
          }
          muster = loeseMuster(d, roh);
        }
      }
    }
    if(abstrakt && endgueltig) {
      throw new Syntax("abstrakt und final zusammen sind nicht erlaubt");
    }
    musterPruefen(muster, objekt);
    return new KopfB(
        name, typParameter, List.copyOf(namen), List.copyOf(schranken), abstrakt, endgueltig, erbt, ist, muster,
        kurz);
  }

  /** Die Stelle des {@code >}, das zum {@code <} an der Stelle {@code lt} passt, oder -1. */
  private static int passendesGroesser(String wort, int lt) {
    int tiefe = 0;
    for(int i = lt; i < wort.length(); i++) {
      char ch = wort.charAt(i);
      if(ch == '<') {
        tiefe++;
      }
      else if(ch == '>') {
        tiefe--;
        if(tiefe == 0) {
          return i;
        }
      }
    }
    return -1;
  }

  /** Teilt den Text zwischen {@code <} und {@code >} an jedem {@code ,} außerhalb weiterer {@code <…>} (2b, 3). */
  private static void typParameterLesen(String innen, List<String> namen, List<String> schranken) {
    List<String> teile = new ArrayList<>();
    int tiefe = 0;
    StringBuilder cur = new StringBuilder();
    for(char ch : innen.toCharArray()) {
      if(ch == '<') {
        tiefe++;
      }
      else if(ch == '>') {
        tiefe--;
      }
      if(ch == ',' && tiefe == 0) {
        teile.add(cur.toString());
        cur.setLength(0);
      }
      else {
        cur.append(ch);
      }
    }
    teile.add(cur.toString());
    for(String roh : teile) {
      String t = roh.strip();
      int sp = t.indexOf(' ');
      String n = sp < 0 ? t : t.substring(0, sp);
      if(!NAME.matcher(n).matches()) {
        throw new Syntax("ungültiger Typparameter '" + n + "'");
      }
      namen.add(n);
      if(sp >= 0) {
        schranken.add(t.substring(sp + 1).strip());
      }
    }
  }

  /** {@code zugriffe} hinter {@code :} ist immer ein Fehler, {@code konstruktor} außer bei {@code objekt} (2b, 3). */
  private static void musterPruefen(List<String> muster, boolean konstruktorErlaubt) {
    if(muster.contains("zugriffe")) {
      throw new Syntax("Muster 'zugriffe' setzt nur der Rahmen ein, hinter ':' ist es nicht erlaubt");
    }
    if(!konstruktorErlaubt && muster.contains("konstruktor")) {
      throw new Syntax("Muster 'konstruktor' ist hinter ':' nur bei objekt erlaubt");
    }
  }

  private Ist istListe(List<Word> w, int von, Predicate<Word> stopp) {
    StringBuilder sb = new StringBuilder();
    int j = von;
    while(j < w.size() && !stopp.test(w.get(j))) {
      sb.append(w.get(j).raw()).append(' ');
      j++;
    }
    List<String> r = new ArrayList<>();
    int depth = 0;
    StringBuilder cur = new StringBuilder();
    for(char ch : sb.toString().toCharArray()) {
      if(ch == '<') {
        depth++;
      }
      else if(ch == '>') {
        depth--;
      }
      if(ch == ',' && depth == 0) {
        r.add(cur.toString().strip());
        cur.setLength(0);
      }
      else {
        cur.append(ch);
      }
    }
    r.add(cur.toString().strip());
    for(String t : r) {
      if(t.isEmpty() || !typOhneLeerraum(t)) {
        throw new Syntax("Typen nach 'ist' erwartet, durch Komma getrennt");
      }
    }
    return new Ist(List.copyOf(r), j);
  }

  private static boolean typOhneLeerraum(String t) {
    int depth = 0;
    for(char ch : t.toCharArray()) {
      if(ch == '<') {
        depth++;
      }
      else if(ch == '>') {
        depth--;
      }
      else if(ch == ' ' && depth == 0) {
        return false;
      }
    }
    return true;
  }

  private List<String> loeseMuster(Datei d, List<String> roh) {
    List<String> r = new ArrayList<>();
    for(String n : roh) {
      expandiere(d, n, r, new ArrayList<>());
    }
    return List.copyOf(r);
  }

  private void expandiere(Datei d, String name, List<String> r, List<String> weg) {
    if(findMuster(d, name)) {
      r.add(name);
      return;
    }
    List<String> satz = findSatz(d, name);
    if(satz == null) {
      throw new Syntax("unbekanntes Muster oder unbekannter Satz '" + name + "'");
    }
    if(weg.contains(name)) {
      throw new Syntax("Satz '" + name + "' enthält sich selbst");
    }
    weg.add(name);
    for(String m : satz) {
      expandiere(d, m, r, weg);
    }
    weg.remove(weg.size() - 1);
  }

  /** Name und Typ eines Felds aus seinem ersten Wort {@code <feld>:<Typ>}; Kurzformen wie in {@link Feld}. */
  private record FeldKopf(String name, String typ, boolean liste, boolean optional) {}

  private static FeldKopf feldKopf(Word w0) {
    int kolon = w0.raw().indexOf(':');
    if(w0.quoted() || kolon <= 0) {
      throw new Syntax("unbekannte Zeile '" + w0.raw() + "'");
    }
    String name = w0.raw().substring(0, kolon);
    if(!NAME.matcher(name).matches()) {
      throw new Syntax("ungültiger Feldname '" + name + "'");
    }
    String typ = w0.raw().substring(kolon + 1);
    boolean liste = false;
    boolean optional = false;
    while(typ.endsWith("*") || typ.endsWith("?")) {
      boolean stern = typ.endsWith("*");
      if(stern ? liste : optional) {
        throw new Syntax("Kurzform '" + (stern ? "*" : "?") + "' doppelt");
      }
      liste |= stern;
      optional |= !stern;
      typ = typ.substring(0, typ.length() - 1);
    }
    if(typ.isEmpty()) {
      throw new Syntax("Typ nach '" + name + ":' erwartet");
    }
    return new FeldKopf(name, typ, liste, optional);
  }

  /** Ein Feld aus einer Zeile {@code <feld>:<Typ> [= <Standardwert>] [prüfe <a>..<b>] ["<Javadoc>"]}. */
  private Feld feld(Datei d, Z z, List<Word> w) {
    FeldKopf fk = feldKopf(w.get(0));
    String name = fk.name();
    String typ = fk.typ();
    boolean liste = fk.liste();
    boolean optional = fk.optional();
    String standard = null;
    Integer min = null;
    Integer max = null;
    String doc = null;
    boolean bereich = false;
    int j = 1;
    while(j < w.size()) {
      Word x = w.get(j);
      if(x.quoted()) {
        if(j != w.size() - 1) {
          throw new Syntax("Javadoc-Text nur am Zeilenende");
        }
        doc = x.value();
        j++;
      }
      else if(x.raw().equals("=")) {
        if(standard != null || j + 1 >= w.size()) {
          throw new Syntax(standard != null ? "Standardwert doppelt" : "Standardwert nach '=' erwartet");
        }
        Word v = w.get(j + 1);
        standard = v.quoted() ? javaLiteral(v.value()) : v.raw();
        j += 2;
      }
      else if(x.raw().equals("prüfe")) {
        if(bereich || j + 1 >= w.size() || w.get(j + 1).quoted()) {
          throw new Syntax(bereich ? "prüfe doppelt" : "Bereich <a>..<b> nach 'prüfe' erwartet");
        }
        Matcher m = BEREICH.matcher(w.get(j + 1).raw());
        if(!m.matches() || (m.group(1) == null && m.group(2) == null)) {
          throw new Syntax("ungültiger Bereich '" + w.get(j + 1).raw() + "', erwartet <a>..<b>");
        }
        try {
          min = m.group(1) == null ? null : Integer.valueOf(m.group(1));
          max = m.group(2) == null ? null : Integer.valueOf(m.group(2));
        }
        catch(NumberFormatException e) {
          throw new Syntax("Zahl zu groß im Bereich '" + w.get(j + 1).raw() + "'");
        }
        if(min != null && max != null && min > max) {
          throw new Syntax("Bereich '" + w.get(j + 1).raw() + "' ist leer");
        }
        bereich = true;
        j += 2;
      }
      else {
        throw new Syntax("unerwartetes Wort '" + x.raw() + "'");
      }
    }
    typRefs.add(new TypRef(d, z.nr(), typ));
    return new Feld(name, typ, liste, optional, standard, min, max, doc);
  }

  private static String javaLiteral(String wert) {
    return "\"" + wert.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
  }

  // ---------------------------------------------------------------- Zeilen im Rumpf von objekt, schnittstelle, enum

  /**
   * Ein Feld eines {@code objekt}: {@code <feld>:<Typ> [fest] [= <Startwert>] [get] [set] ["<Javadoc>"]}, die Teile
   * in beliebiger Reihenfolge (Stufe 2b, 3). Die Zeile wird nur bis zum ersten Wort {@code =} in Wörter zerlegt.
   */
  private Feld objektFeld(Datei d, Z z, String s, Set<String> lokal) {
    List<Word> w = GenWords.bisGleich(s);
    FeldKopf fk = feldKopf(w.get(0));
    List<Word> vor = new ArrayList<>(w.subList(1, w.size()));
    List<Word> nach = List.of();
    String start = null;
    if(!vor.isEmpty() && istGleich(vor.get(vor.size() - 1))) {
      Word gleich = vor.remove(vor.size() - 1);
      Startwert sw = startwert(s, gleich.start() + 1, true, "Startwert");
      start = sw.text();
      nach = GenWords.of(s.substring(sw.ende()));
    }
    List<Word> alle = new ArrayList<>(vor);
    alle.addAll(nach);
    boolean fest = false;
    boolean get = false;
    boolean set = false;
    String doc = null;
    for(int j = 0; j < alle.size(); j++) {
      Word x = alle.get(j);
      if(x.quoted()) {
        if(j != alle.size() - 1 || (start != null && j < vor.size())) {
          throw new Syntax("Javadoc-Text nur am Zeilenende");
        }
        doc = x.value();
        continue;
      }
      switch(x.raw()) {
        case "fest" -> fest = teil(fest, "fest");
        case "get" -> get = teil(get, "get");
        case "set" -> set = teil(set, "set");
        case "=" -> throw new Syntax("'=' doppelt");
        case "prüfe" -> throw new Syntax("prüfe gibt es bei objekt nicht");
        default -> throw new Syntax("unerwartetes Wort '" + x.raw() + "'");
      }
    }
    if(fest && set) {
      throw new Syntax("set an einem fest-Feld ist nicht erlaubt");
    }
    typRefs.add(new TypRef(d, z.nr(), List.of(fk.typ()), lokal));
    return new Feld(fk.name(), fk.typ(), fk.liste(), fk.optional(), null, null, null, doc, fest, start, get, set);
  }

  /** Ein Teil einer Feldzeile, der höchstens einmal stehen darf; liefert {@code true}. */
  private static boolean teil(boolean schon, String name) {
    if(schon) {
      throw new Syntax("'" + name + "' doppelt");
    }
    return true;
  }

  private static boolean istGleich(Word w) {
    return !w.quoted() && w.raw().equals("=");
  }

  /** Ein Feld eines {@code enum}: {@code <feld>:<Typ> [get] ["<Javadoc>"]} (Stufe 2b, 5). */
  private Feld enumFeld(Datei d, Z z, String s) {
    List<Word> w = GenWords.bisGleich(s);
    if(w.size() > 1 && istGleich(w.get(w.size() - 1))) {
      throw new Syntax("'=' gibt es an einem Enum-Feld nicht");
    }
    FeldKopf fk = feldKopf(w.get(0));
    boolean get = false;
    String doc = null;
    for(int j = 1; j < w.size(); j++) {
      Word x = w.get(j);
      if(x.quoted()) {
        if(j != w.size() - 1) {
          throw new Syntax("Javadoc-Text nur am Zeilenende");
        }
        doc = x.value();
        continue;
      }
      switch(x.raw()) {
        case "get" -> get = teil(get, "get");
        case "set", "fest", "prüfe" -> throw new Syntax("'" + x.raw() + "' gibt es an einem Enum-Feld nicht");
        default -> throw new Syntax("unerwartetes Wort '" + x.raw() + "'");
      }
    }
    typRefs.add(new TypRef(d, z.nr(), fk.typ()));
    return new Feld(fk.name(), fk.typ(), fk.liste(), fk.optional(), null, null, null, doc, true, null, get, false);
  }

  /** Eine Zeile ist ein Feld eines {@code enum}, wenn vor ihrem ersten {@code :} weder {@code (} noch Leerraum ist. */
  private static boolean istEnumFeld(String s) {
    int kolon = s.indexOf(':');
    if(kolon < 0) {
      return false;
    }
    String vor = s.substring(0, kolon);
    return vor.indexOf('(') < 0 && vor.indexOf(' ') < 0 && vor.indexOf('\t') < 0;
  }

  /** Eine {@code konstante} einer {@code schnittstelle}: {@code konstante <NAME>:<Typ> = <Wert> ["<Javadoc>"]} (4). */
  private Feld konstanteZeile(Datei d, Z z, String s, Set<String> lokal) {
    List<Word> w = GenWords.bisGleich(s);
    if(w.size() < 2 || !istGleich(w.get(w.size() - 1))) {
      throw new Syntax("konstante ohne '='");
    }
    if(w.size() != 3) {
      throw new Syntax("erwartet: konstante <NAME>:<Typ> = <Wert> [\"<Javadoc>\"]");
    }
    FeldKopf fk = feldKopf(w.get(1));
    Startwert sw = startwert(s, w.get(2).start() + 1, false, "Wert der konstante");
    List<Word> rest = GenWords.of(s.substring(sw.ende()));
    if(rest.size() > 1 || (rest.size() == 1 && !rest.get(0).quoted())) {
      throw new Syntax("hinter dem Wert der konstante ist nur ein Javadoc-Text erlaubt");
    }
    String doc = rest.isEmpty() ? null : rest.get(0).value();
    typRefs.add(new TypRef(d, z.nr(), List.of(fk.typ()), lokal));
    return new Feld(fk.name(), fk.typ(), fk.liste(), fk.optional(), null, null, null, doc, false, sw.text(), false,
        false);
  }

  /**
   * Ein Startwert bzw. der Wert einer {@code konstante}.
   *
   * @param text der Wert wörtlich, ohne Leerraum am Anfang und Ende
   * @param ende Stelle in der Zeile, an der der Rest hinter dem Wert beginnt
   */
  private record Startwert(String text, int ende) {}

  /**
   * Liest einen Startwert ab der Stelle {@code p} direkt hinter dem Wort {@code =} (Stufe 2b, 3, *Startwert*).
   *
   * @param s die Zeile ohne Einrückung
   * @param p Stelle direkt hinter {@code =}
   * @param endWoerter ob der Wert vor den Wörtern {@code fest}, {@code get}, {@code set}, {@code prüfe} endet
   *     (Punkt 1); bei {@code konstante} nicht
   * @param was {@code Startwert} oder {@code Wert der konstante}, für die Meldungen
   */
  private static Startwert startwert(String s, int p, boolean endWoerter, String was) {
    int n = s.length();
    int beginn = leerraumEnde(s, p);
    if(beginn >= n || (endWoerter && endWort(s, beginn))) {
      throw new Syntax("leerer " + was);
    }
    Deque<Character> offen = new ArrayDeque<>();
    int i = beginn;
    int ende = n;
    while(i < n) {
      char ch = s.charAt(i);
      if(ch == '"' || ch == '\'') {
        int e = literalEnde(s, i);
        if(e < 0) {
          throw new Syntax("Literal ohne schließendes Zeichen im " + was);
        }
        i = e;
      }
      else if(ch == '(' || ch == '[' || ch == '{') {
        offen.push(ch);
        i++;
      }
      else if(ch == ')' || ch == ']' || ch == '}') {
        char auf = ch == ')' ? '(' : ch == ']' ? '[' : '{';
        if(offen.isEmpty() || offen.pop() != auf) {
          throw new Syntax("Klammer ohne Gegenstück im " + was);
        }
        i++;
      }
      else if(leerraum(ch) && offen.isEmpty()) {
        int r = leerraumEnde(s, i);
        if(r >= n || (endWoerter && endWort(s, r)) || (s.charAt(r) == '"' && literalAmZeilenende(s, r))) {
          ende = i;
          break;
        }
        i = r;
      }
      else {
        i++;
      }
    }
    if(!offen.isEmpty()) {
      throw new Syntax("Klammer ohne Gegenstück im " + was);
    }
    return new Startwert(s.substring(beginn, ende), ende);
  }

  private static boolean leerraum(char ch) {
    return ch == ' ' || ch == '\t';
  }

  private static int leerraumEnde(String s, int i) {
    while(i < s.length() && leerraum(s.charAt(i))) {
      i++;
    }
    return i;
  }

  /** An der Stelle {@code r} steht eines der {@link #ENDWOERTER}, gefolgt von Leerraum oder dem Zeilenende. */
  private static boolean endWort(String s, int r) {
    for(String w : ENDWOERTER) {
      int e = r + w.length();
      if(s.startsWith(w, r) && (e == s.length() || leerraum(s.charAt(e)))) {
        return true;
      }
    }
    return false;
  }

  /** An der Stelle {@code r} beginnt ein Literal in {@code "…"}, hinter dem die Zeile endet (der Javadoc-Text). */
  private static boolean literalAmZeilenende(String s, int r) {
    int e = literalEnde(s, r);
    return e >= 0 && leerraumEnde(s, e) >= s.length();
  }

  /**
   * Das Ende eines Java-Literals (Stufe 2b, 5, *Literale*), das an der Stelle {@code i} mit {@code "} oder {@code '}
   * beginnt: die Stelle hinter dem schließenden Zeichen, oder -1, wenn es fehlt. {@code \} bildet mit dem folgenden
   * Zeichen ein Zeichen.
   */
  private static int literalEnde(String s, int i) {
    char zu = s.charAt(i);
    int j = i + 1;
    while(j < s.length()) {
      char ch = s.charAt(j);
      if(ch == '\\') {
        j += 2;
      }
      else if(ch == zu) {
        return j + 1;
      }
      else {
        j++;
      }
    }
    return -1;
  }

  /** Die Stelle der {@code )}, die zur {@code (} an der Stelle {@code offen} passt (Literale zählen nicht), oder -1. */
  private static int argumenteEnde(String s, int offen) {
    int tiefe = 0;
    int i = offen;
    while(i < s.length()) {
      char ch = s.charAt(i);
      if(ch == '"' || ch == '\'') {
        int e = literalEnde(s, i);
        if(e < 0) {
          return -1;
        }
        i = e;
        continue;
      }
      if(ch == '(') {
        tiefe++;
      }
      else if(ch == ')') {
        tiefe--;
        if(tiefe == 0) {
          return i;
        }
      }
      i++;
    }
    return -1;
  }

  /** Das erste Wort einer Zeile im Rumpf: bis vor das erste Leerzeichen oder {@code (} (Stufe 2b, 3). */
  private static String erstesWortRumpf(String s) {
    int k = 0;
    while(k < s.length() && !leerraum(s.charAt(k)) && s.charAt(k) != '(') {
      k++;
    }
    return s.substring(0, k);
  }

  // ---------------------------------------------------------------- Rumpf einer Deklaration

  /** Verarbeitet die Zeilen unter einer Kopfzeile mit Einrückung {@code ein}; Fehler je Zeile. */
  private void koerper(Ctx c, int ein, Handler h) {
    koerperRoh(c, ein, (z, k, s) -> h.zeile(z, k, GenWords.of(s)));
  }

  /**
   * Wie {@link #koerper}, aber ohne die Zeile vorab in Wörter zu zerlegen (Stufe 2b, 3, *Zerlegen einer Zeile im
   * Rumpf*): Der Handler bekommt den Text der Zeile ohne Einrückung.
   */
  private void koerperRoh(Ctx c, int ein, RohHandler h) {
    List<Z> zl = c.zl;
    while(c.i < zl.size()) {
      Z z = zl.get(c.i);
      if(leer(z)) {
        c.i++;
        continue;
      }
      int k = spaces(z.text());
      if(k <= ein) {
        break;
      }
      c.i++;
      if(k != ein + 2) {
        err(c.d, z.nr(), "Einrückung muss " + (ein + 2) + " Leerzeichen betragen, ist " + k);
        c.i = skip(zl, c.i, k);
        continue;
      }
      try {
        h.zeile(z, k, z.text().strip());
      }
      catch(Syntax e) {
        err(c.d, z.nr(), e.getMessage());
      }
    }
  }

  @FunctionalInterface
  private interface Handler {
    void zeile(Z z, int ein, List<Word> w);
  }

  @FunctionalInterface
  private interface RohHandler {
    void zeile(Z z, int ein, String s);
  }

  /** Gemeinsames aller Deklarationen mit Rumpf: Javadoc, {@code recherche}, {@code import}, {@code methode}. */
  private final class TypBau {
    private final Ctx c;
    private final String kurz;
    final List<Recherche> recherche = new ArrayList<>();
    final List<String> importe = new ArrayList<>();
    final List<List<String>> methoden = new ArrayList<>();
    private List<String> docZeilen;
    private boolean docEinzeilig;
    private boolean docGesehen;
    private boolean kurzGesehen;

    TypBau(Ctx c, String kurz) {
      this.c = c;
      this.kurz = kurz;
      if(kurz != null) {
        kurzGesehen = true;
      }
    }

    void kurzMarke() {
      if(docGesehen) {
        throw new Syntax(MISCH);
      }
      kurzGesehen = true;
    }

    /** Behandelt die Zeile, wenn sie eine dieser Zeilenarten ist; sonst {@code false}. */
    boolean gemeinsam(Z z, int k, List<Word> w) {
      String wort = w.get(0).quoted() ? "" : w.get(0).raw();
      switch(wort) {
        case "recherche" -> {
          if(w.size() != 2 || w.get(1).quoted()) {
            throw new Syntax("erwartet: recherche <Name>");
          }
          Recherche r = findRecherche(c.d, w.get(1).raw());
          if(r == null) {
            throw new Syntax("unbekannte recherche '" + w.get(1).raw() + "'");
          }
          kurzMarke();
          recherche.add(r);
        }
        case "import" -> {
          if(w.size() != 2 || !QUALIFIZIERT.matcher(w.get(1).raw()).matches()) {
            throw new Syntax("erwartet: import <voll qualifizierter Name>");
          }
          importe.add(w.get(1).raw());
        }
        case "doc" -> {
          List<String> zeilen = lesBlock(c, k);
          boolean einzeilig = docKopf(w, zeilen);
          if(docGesehen) {
            throw new Syntax("doc doppelt");
          }
          if(kurzGesehen) {
            throw new Syntax(MISCH);
          }
          docGesehen = true;
          docZeilen = List.copyOf(zeilen);
          docEinzeilig = einzeilig;
        }
        case "methode" -> {
          List<String> zeilen = lesBlock(c, k);
          if(w.size() != 1) {
            throw new Syntax("methode hat keine Argumente");
          }
          methoden.add(List.copyOf(zeilen));
        }
        default -> {
          return false;
        }
      }
      return true;
    }

    Doc doc() {
      if(docGesehen) {
        return new Doc(null, docZeilen, docEinzeilig);
      }
      return kurz == null ? Doc.KEIN : new Doc(kurz, null, false);
    }
  }

  private static final String MISCH = "doc und \"…\" sind am selben Typ nicht gemischt erlaubt";

  /** Prüft {@code doc} oder {@code doc einzeilig} samt Inhalt; liefert, ob {@code einzeilig}. */
  private static boolean docKopf(List<Word> w, List<String> zeilen) {
    boolean einzeilig = w.size() == 2 && !w.get(1).quoted() && w.get(1).raw().equals("einzeilig");
    if(w.size() != 1 && !einzeilig) {
      throw new Syntax("erwartet: doc oder doc einzeilig");
    }
    if(einzeilig && (zeilen.size() != 1 || zeilen.get(0).isEmpty())) {
      throw new Syntax("doc einzeilig braucht genau eine Inhaltszeile");
    }
    return einzeilig;
  }

  /**
   * Liest die Inhaltszeilen eines wörtlichen Blocks bis {@code ende}. Die öffnende Zeile ist schon gelesen,
   * {@code c.i} steht auf der ersten Inhaltszeile; danach hinter {@code ende}. Von jeder nicht leeren Zeile fällt
   * die Einrückung {@code ein} weg, leere Zeilen werden zu {@code ""}.
   */
  private List<String> lesBlock(Ctx c, int ein) {
    Z offen = c.zl.get(c.i - 1);
    List<String> r = new ArrayList<>();
    while(c.i < c.zl.size()) {
      Z z = c.zl.get(c.i++);
      if(z.text().strip().equals("ende")) {
        return r;
      }
      String t = z.text();
      if(t.isBlank()) {
        r.add("");
      }
      else if(spaces(t) < ein) {
        err(c.d, z.nr(), "Inhaltszeile mit weniger Einrückung als die öffnende Zeile");
        r.add(t.strip());
      }
      else {
        r.add(t.substring(ein));
      }
    }
    err(c.d, offen.nr(), "ende fehlt");
    return r;
  }

  private static int blockEnde(List<Z> zl, int i) {
    while(i < zl.size()) {
      if(zl.get(i++).text().strip().equals("ende")) {
        return i;
      }
    }
    return i;
  }

  private static int skip(List<Z> zl, int i, int ein) {
    while(i < zl.size() && (leer(zl.get(i)) || spaces(zl.get(i).text()) > ein)) {
      i++;
    }
    return i;
  }

  // ---------------------------------------------------------------- Typprüfung (5.5)

  private void typenPruefen() {
    Set<String> bekannt = new HashSet<>(typNamen.keySet());
    bekannt.addAll(verschachtelt);
    bekannt.add("List");
    for(TypRef r : typRefs) {
      for(String ausdruck : r.ausdruecke()) {
        Matcher m = TYPNAME.matcher(ausdruck);
        while(m.find()) {
          String id = m.group();
          int punkt = id.indexOf('.');
          String erst = punkt < 0 ? id : id.substring(0, punkt);
          if(vollQualifiziert(id) || erst.equals("extends") || erst.equals("super") || bekannt.contains(erst)
              || r.lokal().contains(erst) || javaLang(erst)) {
            continue;
          }
          err(r.d(), r.nr(), "unbekannter Typ '" + erst + "'");
        }
      }
    }
  }

  /**
   * {@code true}, wenn der Typname {@code id} qualifiziert ist und sein erstes Glied mit einem Kleinbuchstaben
   * beginnt (z.B. {@code java.util.Map}). Ein solcher Name ist voll qualifiziert: Er wird nicht geprüft und ergibt
   * keinen Import (5.5, Besitzer 27.11.2026).
   */
  static boolean vollQualifiziert(String id) {
    return id.indexOf('.') > 0 && Character.isLowerCase(id.codePointAt(0));
  }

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

  // ---------------------------------------------------------------- Sichtbarkeit

  private List<Datei> sichtbar(Datei d) {
    Set<Datei> r = new LinkedHashSet<>();
    sammle(d, r);
    return new ArrayList<>(r);
  }

  private void sammle(Datei d, Set<Datei> r) {
    if(d == null || !r.add(d)) {
      return;
    }
    for(String u : d.uses) {
      sammle(dateien.get(u), r);
    }
  }

  private boolean findMuster(Datei d, String name) {
    return sichtbar(d).stream().anyMatch(x -> x.muster.containsKey(name));
  }

  private List<String> findSatz(Datei d, String name) {
    return sichtbar(d).stream().filter(x -> x.saetze.containsKey(name)).map(x -> x.saetze.get(name)).findFirst()
        .orElse(null);
  }

  private Recherche findRecherche(Datei d, String name) {
    return sichtbar(d).stream().filter(x -> x.recherchen.containsKey(name)).map(x -> x.recherchen.get(name))
        .findFirst().orElse(null);
  }

  private Vorlage findVorlage(Datei d, String name) {
    return sichtbar(d).stream().filter(x -> x.vorlagen.containsKey(name)).map(x -> x.vorlagen.get(name)).findFirst()
        .orElse(null);
  }

  // ---------------------------------------------------------------- Hilfen

  private void err(Datei d, int zeile, String grund) {
    fehler.add(new Err(d.rel, zeile, grund));
  }

  private static boolean leer(Z z) {
    String s = z.text().strip();
    return s.isEmpty() || s.startsWith("#");
  }

  private static int spaces(String t) {
    int k = 0;
    while(k < t.length() && t.charAt(k) == ' ') {
      k++;
    }
    return k;
  }

  private static String erstesWort(String s) {
    String t = s.strip();
    int k = 0;
    while(k < t.length() && t.charAt(k) != ' ' && t.charAt(k) != '\t') {
      k++;
    }
    return t.substring(0, k);
  }

  private record Z(int nr, String text) {}

  private record Err(String datei, int zeile, String grund) {}

  private record Vorlage(List<String> params, boolean rest, List<String> body) {}

  /**
   * Typausdrücke einer Zeile für die Prüfung (5.5).
   *
   * @param d Beschreibung
   * @param nr Zeile
   * @param ausdruecke die Typausdrücke
   * @param lokal Namen, die hier zusätzlich als Typen gelten: die Typparameter der Deklaration (Stufe 2b, 3)
   */
  private record TypRef(Datei d, int nr, List<String> ausdruecke, Set<String> lokal) {
    TypRef(Datei d, int nr, String ausdruck) {
      this(d, nr, List.of(ausdruck), Set.of());
    }

    TypRef(Datei d, int nr, List<String> ausdruecke) {
      this(d, nr, ausdruecke, Set.of());
    }
  }

  private static final class Ctx {
    final Datei d;
    final List<Z> zl;
    int i;
    String paket;

    Ctx(Datei d, List<Z> zl) {
      this.d = d;
      this.zl = zl;
    }
  }

  private static final class Datei {
    final String rel;
    final List<String> uses = new ArrayList<>();
    final Map<String, Muster> muster = new LinkedHashMap<>();
    final Map<String, List<String>> saetze = new LinkedHashMap<>();
    final Map<String, Recherche> recherchen = new LinkedHashMap<>();
    final Map<String, Vorlage> vorlagen = new LinkedHashMap<>();
    final List<Decl> decls = new ArrayList<>();

    Datei(String rel) {
      this.rel = rel;
    }
  }
}
