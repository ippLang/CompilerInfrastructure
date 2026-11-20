package org.example.generator;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Das Modell der gelesenen Beschreibungen (Entwurf Stufe 2, Abschnitt 5): die Deklarationen so, wie sie im
 * {@code .gen}-Text stehen. Der Leser berechnet weder Java noch Mustache-Werte; das tut der Generator später.
 *
 * <p>Konventionen: {@code zeile} zählt ab 1 in der Beschreibung {@code datei} (relativ zu {@code generatorFiles}, mit
 * {@code /}). Text aus {@code "…"} steht entschlüsselt (ohne Anführungszeichen, {@code \"} und {@code \\} aufgelöst)
 * und unmaskiert im Modell; maskiert wird erst beim Einsetzen (7.3). Zeilen wörtlicher Blöcke haben die Einrückung der
 * öffnenden Zeile verloren; leere Zeilen darin sind leere Texte.
 */
public final class GenModel {
  private GenModel() {}

  /**
   * Ein Feld einer {@code klasse}, eines Records, von {@code gemeinsam}, eines {@code objekt} oder eines {@code enum};
   * auch eine {@code konstante} einer {@code schnittstelle} (dann ist {@code start} ihr Wert).
   *
   * <p>Die Kurzformen {@code *} und {@code ?} sind <b>nicht</b> aufgelöst: {@code typ} ist der geschriebene Typ ohne
   * das Kurzform-Suffix ({@code Path*} ergibt {@code typ = "Path"}, {@code liste = true}), {@code liste} und
   * {@code optional} sind die Merkmale dazu. Den Java-Typ {@code List<Path>} bildet der Generator (7.2) aus beidem.
   *
   * @param name Feldname
   * @param typ geschriebener Typausdruck ohne {@code *} und {@code ?}, z.B. {@code int}, {@code Map<String, Foo>}
   * @param liste {@code *} war angegeben
   * @param optional {@code ?} war angegeben
   * @param standard Standardwert als Java-Text oder {@code null}; ein Wert in {@code "…"} steht schon als
   *     Java-Zeichenkettenliteral (mit Anführungszeichen), alles andere so, wie geschrieben (auch Enum-Konstanten)
   * @param min untere Grenze von {@code prüfe} oder {@code null}
   * @param max obere Grenze von {@code prüfe} oder {@code null}
   * @param doc Javadoc-Text (Kurzform, unmaskiert) oder {@code null}
   * @param fest {@code fest} war angegeben (Stufe 2b, 3), bei Feldern eines {@code enum} immer
   * @param start Startwert bzw. Wert einer {@code konstante} als Java-Text, wörtlich (Stufe 2b, 3), oder {@code null}
   * @param get {@code get} war angegeben
   * @param set {@code set} war angegeben
   */
  public record Feld(
      String name,
      String typ,
      boolean liste,
      boolean optional,
      String standard,
      Integer min,
      Integer max,
      String doc,
      boolean fest,
      String start,
      boolean get,
      boolean set) {
    /** Ein Feld einer {@code klasse}, eines Records oder von {@code gemeinsam} (ohne die Teile aus Stufe 2b). */
    public Feld(
        String name,
        String typ,
        boolean liste,
        boolean optional,
        String standard,
        Integer min,
        Integer max,
        String doc) {
      this(name, typ, liste, optional, standard, min, max, doc, false, null, false, false);
    }
  }

  /**
   * Ein Link eines {@code recherche}-Blocks.
   *
   * @param url Adresse
   * @param titel Titel des Links
   */
  public record Link(String url, String titel) {}

  /**
   * Ein {@code recherche}-Block.
   *
   * @param name Name des Blocks
   * @param links die Links in der Reihenfolge der Beschreibung
   */
  public record Recherche(String name, List<Link> links) {}

  /**
   * Der Javadoc eines Typs oder einer Enum-Konstanten, in einer der beiden Formen (5.3) oder ohne.
   *
   * @param kurz Text der Kurzform ({@code "…"} an der Kopfzeile, unmaskiert) oder {@code null}
   * @param zeilen Zeilen eines {@code doc}-Blocks oder {@code null}
   * @param einzeilig {@code doc einzeilig} war angegeben
   */
  public record Doc(String kurz, List<String> zeilen, boolean einzeilig) {
    /** Kein Javadoc angegeben. */
    public static final Doc KEIN = new Doc(null, null, false);
  }

  /**
   * Eine Konstante eines {@code enum}.
   *
   * @param name Name der Konstante
   * @param doc ihr Javadoc: Kurzform ({@code "…"} am Zeilenende) oder {@code doc}-Block, nie beides
   * @param zeile Zeile der Konstante
   * @param argumente der Text zwischen den Klammern hinter dem Namen, wörtlich (Stufe 2b, 5), oder {@code null}
   */
  public record Konstante(String name, Doc doc, int zeile, String argumente) {}

  /**
   * Ein Muster (Abschnitt 6).
   *
   * @param datei Beschreibung, in der es steht
   * @param zeile Zeile von {@code muster <Name>}
   * @param name Name des Musters
   * @param importiert die Typen aus {@code importiert}, so wie geschrieben (Kurzname oder voll qualifiziert)
   * @param text das Muster wörtlich: jede Zeile bis vor {@code ende}, jede mit {@code \n} abgeschlossen
   */
  public record Muster(String datei, int zeile, String name, List<String> importiert, String text) {}

  /** Eine Deklaration, aus der Java entsteht (5.3, 5.4, 9.1). */
  public sealed interface Decl
      permits KlasseDecl, EnumDecl, SealedDecl, RecordDecl, DruckerDecl, ObjektDecl, SchnittstelleDecl {
    /** Beschreibung, relativ zu {@code generatorFiles}. */
    String datei();

    /** Zeile der Deklaration. */
    int zeile();

    /** Paketname aus {@code paket}; nur bei einem Fehler {@code null}. */
    String paket();

    /** Name des Typs. */
    String name();
  }

  /**
   * Eine {@code klasse} (entsteht als Record), auch verschachtelt.
   *
   * @param datei Beschreibung
   * @param zeile Zeile der Deklaration
   * @param paket Paket
   * @param name Name
   * @param form {@code einzeilig} (Standard), {@code umbruch} oder {@code untereinander}
   * @param ist Typen nach {@code ist}, wie geschrieben
   * @param muster die Muster nach {@code :}, Sätze schon durch ihre Muster ersetzt
   * @param doc Javadoc des Typs
   * @param felder die Felder
   * @param recherche die {@code recherche}-Blöcke, aufgelöst, in der Reihenfolge der Zeilen
   * @param importe die {@code import}-Zeilen
   * @param methoden die {@code methode}-Blöcke, je als Zeilen
   * @param typen verschachtelte Typen ({@link KlasseDecl}, {@link EnumDecl}, {@link ObjektDecl} oder
   *     {@link SchnittstelleDecl})
   */
  public record KlasseDecl(
      String datei,
      int zeile,
      String paket,
      String name,
      String form,
      List<String> ist,
      List<String> muster,
      Doc doc,
      List<Feld> felder,
      List<Recherche> recherche,
      List<String> importe,
      List<List<String>> methoden,
      List<Decl> typen)
      implements Decl {}

  /**
   * Ein {@code enum}, auch verschachtelt.
   *
   * @param datei Beschreibung
   * @param zeile Zeile der Deklaration
   * @param paket Paket
   * @param name Name
   * @param ist Typen nach {@code ist}
   * @param doc Javadoc des Typs
   * @param recherche die {@code recherche}-Blöcke
   * @param felder die Felder (Stufe 2b, 5); leer bei einem Enum ohne Felder
   * @param konstanten die Konstanten
   * @param importe die {@code import}-Zeilen
   * @param methoden die {@code methode}-Blöcke
   */
  public record EnumDecl(
      String datei,
      int zeile,
      String paket,
      String name,
      List<String> ist,
      Doc doc,
      List<Recherche> recherche,
      List<Feld> felder,
      List<Konstante> konstanten,
      List<String> importe,
      List<List<String>> methoden)
      implements Decl {}

  /**
   * Ein {@code objekt} (Stufe 2b, 3): eine normale Klasse, auch verschachtelt.
   *
   * @param datei Beschreibung
   * @param zeile Zeile der Deklaration
   * @param paket Paket
   * @param name Name ohne Typparameter
   * @param typParameter Text ab {@code <} bis zum passenden {@code >} hinter dem Namen, oder {@code null}
   * @param typParameterNamen die Namen der Typparameter, ohne Schranken
   * @param abstrakt {@code abstrakt} war angegeben
   * @param endgueltig {@code final} war angegeben
   * @param erbt Typ hinter {@code erbt}, wie geschrieben, oder {@code null}
   * @param ist Typen nach {@code ist}
   * @param muster die Muster nach {@code :}, Sätze schon ersetzt
   * @param doc Javadoc des Typs
   * @param felder die Felder
   * @param recherche die {@code recherche}-Blöcke
   * @param importe die {@code import}-Zeilen
   * @param methoden die {@code methode}-Blöcke
   * @param typen verschachtelte Typen
   */
  public record ObjektDecl(
      String datei,
      int zeile,
      String paket,
      String name,
      String typParameter,
      List<String> typParameterNamen,
      boolean abstrakt,
      boolean endgueltig,
      String erbt,
      List<String> ist,
      List<String> muster,
      Doc doc,
      List<Feld> felder,
      List<Recherche> recherche,
      List<String> importe,
      List<List<String>> methoden,
      List<Decl> typen)
      implements Decl {}

  /**
   * Eine {@code schnittstelle} (Stufe 2b, 4): ein Interface, das nicht {@code sealed} ist, auch verschachtelt.
   *
   * @param datei Beschreibung
   * @param zeile Zeile der Deklaration
   * @param paket Paket
   * @param name Name ohne Typparameter
   * @param typParameter Text ab {@code <} bis zum passenden {@code >} hinter dem Namen, oder {@code null}
   * @param typParameterNamen die Namen der Typparameter, ohne Schranken
   * @param ist Typen nach {@code ist} (im Java {@code extends})
   * @param muster die Muster nach {@code :}, Sätze schon ersetzt
   * @param doc Javadoc des Typs
   * @param konstanten die {@code konstante}-Zeilen als Felder; {@link Feld#start} ist der Wert
   * @param recherche die {@code recherche}-Blöcke
   * @param importe die {@code import}-Zeilen
   * @param methoden die {@code methode}-Blöcke
   * @param typen verschachtelte Typen
   */
  public record SchnittstelleDecl(
      String datei,
      int zeile,
      String paket,
      String name,
      String typParameter,
      List<String> typParameterNamen,
      List<String> ist,
      List<String> muster,
      Doc doc,
      List<Feld> konstanten,
      List<Recherche> recherche,
      List<String> importe,
      List<List<String>> methoden,
      List<Decl> typen)
      implements Decl {}

  /**
   * Ein {@code sealed}: ein Interface mit seinen Records.
   *
   * @param datei Beschreibung
   * @param zeile Zeile der Deklaration
   * @param paket Paket
   * @param name Name des Interface
   * @param ist Typen nach {@code ist}
   * @param muster die Muster nach {@code :}, für jeden Record, Sätze schon ersetzt
   * @param doc Javadoc (nur Kurzform an der Kopfzeile)
   * @param gemeinsam die {@code gemeinsam}-Felder, in der Reihenfolge der Zeilen
   * @param eintraege die Records ({@link RecordDecl}) und verschachtelten Interfaces ({@link SealedDecl})
   */
  public record SealedDecl(
      String datei,
      int zeile,
      String paket,
      String name,
      List<String> ist,
      List<String> muster,
      Doc doc,
      List<Feld> gemeinsam,
      List<Decl> eintraege)
      implements Decl {}

  /**
   * Ein Record in einem {@code sealed}; die {@code gemeinsam}-Felder stehen nicht in {@code felder}.
   *
   * @param datei Beschreibung
   * @param zeile Zeile der Record-Zeile
   * @param paket Paket
   * @param name Name
   * @param ist Typen nach {@code ist} (ohne das Interface selbst)
   * @param felder die eigenen Felder
   * @param doc Javadoc-Text der Zeile (unmaskiert) oder {@code null}
   */
  public record RecordDecl(
      String datei, int zeile, String paket, String name, List<String> ist, List<Feld> felder, String doc)
      implements Decl {}

  /**
   * Ein {@code drucker} (9.1).
   *
   * @param datei Beschreibung
   * @param zeile Zeile der Deklaration
   * @param paket Paket
   * @param name Name der erzeugten Klasse
   * @param interfaces die Interfaces nach {@code :}
   */
  public record DruckerDecl(
      String datei, int zeile, String paket, String name, List<String> interfaces) implements Decl {}

  /**
   * Alle gelesenen Beschreibungen.
   *
   * @param decls alle Deklarationen, Beschreibungen nach Pfad sortiert, darin in der Reihenfolge der Zeilen
   * @param muster alle Muster aller Beschreibungen nach Name
   * @param typen die {@code typ}-Einträge: Kurzname zu voll qualifiziertem Namen
   * @param wurzel Kurzname des mit {@code wurzel} markierten Typs oder {@code null}
   */
  public record Project(
      List<Decl> decls, Map<String, Muster> muster, Map<String, String> typen, String wurzel) {
    /**
     * Kurzname zu voll qualifiziertem Namen für jeden Typ, den der Generator kennt: die {@code typ}-Einträge,
     * {@code java.util.List} und jeder von einer Beschreibung erzeugte Typ der obersten Ebene (auch jeder Record
     * eines {@code sealed}). Verschachtelte Typen fehlen, sie braucht kein Import.
     */
    public Map<String, String> alleTypen() {
      Map<String, String> alle = new LinkedHashMap<>(typen);
      alle.putIfAbsent("List", "java.util.List");
      for(Decl d : decls) {
        sammle(d, alle);
      }
      return alle;
    }

    private static void sammle(Decl d, Map<String, String> alle) {
      alle.put(d.name(), d.paket() + "." + d.name());
      if(d instanceof SealedDecl s) {
        for(Decl e : s.eintraege()) {
          sammle(e, alle);
        }
      }
    }
  }
}
