# Generatoren – Entwurf Stufe 2b: normale Klassen, Schnittstellen, Enums mit Feldern

> **Art dieses Dokuments:** Entwurf für eine Erweiterung des Werkzeugs `ippgen`, das Bauenden (Claude und
> Unteragenten) Tokens spart. Es legt **kein Sprachverhalten** von i++ fest und ändert weder Spec noch Tests des
> Compilers.
>
> **Stand:** 20.11.2026, ergänzt am 21.11.2026 (Entscheidung 3 in Abschnitt 1), Branch `ipp-gen` (auf
> `origin/ipp-reference`, `e097650`).
>
> **Baut auf:** Entwurf Stufe 2, `docs/superpowers/specs/2026-11-20-generatoren-stufe2-design.md` (im Folgenden
> *Stufe 2*). Alles dort gilt weiter, soweit dieser Entwurf nichts anderes sagt. Abschnittsnummern ohne Zusatz
> meinen diesen Entwurf, *Stufe 2 <n>* einen Abschnitt von Stufe 2.
>
> **Begriffe:** wie in Stufe 2. Neu:
> - *Entwurf <n>*: Abschnitt n des Compiler-Entwurfs
>   `docs/superpowers/specs/2026-10-28-ipp-reference-compiler-design.md` (nicht des Entwurfs von Stufe 1).
> - *Normale Klasse*: eine Java-Klasse (`class`), die kein Record und kein Enum ist.
> - *Schnittstelle*: ein Java-Interface, das nicht `sealed` ist.
> - *Literal*: ein Java-Literal in `"…"` oder `'…'`, erkannt nach der Regel in Abschnitt 5, *Literale*.
>
> Angaben in spitzen Klammern (`<Name>`) sind Platzhalter. Ausnahme: Java-Typargumente wie `List<Path>`.

## 1. Ziel und Entscheidungen des Besitzers

Stufe 2 erzeugt nur Records, Enums ohne Argumente an den Konstanten, versiegelte Interfaces und Drucker
(Stufe 2 14). Ab M3 entstehen viele normale Klassen, z.B. veränderliche IR-Strukturen, die der Mittelteil umbaut
(Entwurf 6.5, 6.6). Stufe 2b erzeugt auch sie.

Entscheidungen des Besitzers, wörtlich, vom 20.11.2026:
1. "der generator soll alles erzeugen können, das war wohl ein missverständniss. Egal ob record order nicht, der
   soll beides."
2. Freigabe dieses Entwurfs in der Form: drei neue Fälle (`objekt`, `schnittstelle`, `enum` mit Feldern),
   vorhandene Klassen werden nicht umgestellt, Kriterium aus Stufe 2 10 bleibt, Bau auf eigenem Branch mit Tests
   und Pull Request. Antwort: "Passt, bauen".

Entscheidung des Besitzers vom 21.11.2026 (sinngemäß):

3. Ein Enum mit Feldern und ohne Konstante ist ein Fehler `Enum mit Feldern ohne Konstante` mit der Zeile des
   Enums (Abschnitt 5, *Konstanten nötig*).

Alles Übrige ist Vorschlag des Bauenden, freigegeben mit Punkt 2.

## 2. Umfang

| Neu | Erzeugt |
|---|---|
| `objekt` (Abschnitt 3) | normale Klasse |
| `schnittstelle` (Abschnitt 4) | Interface, nicht `sealed` |
| `enum` mit Feldern (Abschnitt 5) | Enum, dessen Konstanten Argumente haben |

**Nicht umgestellt:** Keine vorhandene, von Hand geschriebene Datei wird in Stufe 2b auf eine Beschreibung
umgestellt. Für neue Typen gilt das Kriterium aus Stufe 2 10 unverändert.

**Weiter nicht erzeugt:** Typen mit Annotationen am Typ selbst, anonyme und lokale Klassen, Interfaces mit
`permits` außer über `sealed` (Stufe 2 5.4).

## 3. `objekt` – eine normale Klasse

```
objekt <Name>[<Typparameter>] [abstrakt|final] [erbt <Typ>] [ist <Typ>[, <Typ>]…] [: <Muster oder Satz>…]
       ["<Javadoc>"]
  <feld>:<Typ> [fest] [= <Startwert>] [get] [set] ["<Javadoc>"]
  recherche <Name>
  import <voll qualifizierter Name>
  doc … ende
  methode … ende
  objekt … / klasse … / enum … / schnittstelle …     (verschachtelter Typ, eine Stufe tiefer eingerückt)
```

Die Kopfzeile steht in der Beschreibung auf **einer** Zeile; der Umbruch oben dient nur der Darstellung.

- **Kopf:** `public [abstract |final ]class <Name>[<Typparameter>][ extends <erbt>][ implements <ist…>] {`.
- **Klarstellung (Wörter mit `<…>`):** Stufe 2 5.1 trennt Wörter an Leerzeichen. Beim Zerlegen in Wörter gilt
  zusätzlich, hier und in den Abschnitten 4 und 5 (Kopfzeilen und Zeilen im Rumpf): Ein Wort, das nicht in `"…"`
  steht, endet nicht an einem Leerzeichen innerhalb von `<…>`.
  - Der Generator zählt dazu die spitzen Klammern im Wort von links: `<` erhöht die Tiefe um 1, `>` senkt sie um
    1, ein `>` bei Tiefe 0 zählt nicht. Ein Leerzeichen trennt nur bei Tiefe 0. Fehlt das passende `>`, reicht das
    Wort bis zum Zeilenende.
  - Die Regel gilt nur für das Zerlegen in Wörter. Startwert, `<Wert>` einer `konstante` und die Argumente einer
    Enum-Konstante werden nicht in Wörter zerlegt; dort sind `<` und `>` keine Klammern (*Startwert*, unten).
  - Beispiele: `erbt Basis<String, Integer>` hat hinter `erbt` genau ein Wort, `Basis<String, Integer>`; es
    entsteht `extends Basis<String, Integer>`. Die Feldzeile `m:Map<String, Integer> get` hat die Wörter
    `m:Map<String, Integer>` und `get`.
  - Gegenbeispiel: Die Wörter `Basis<String,` und `Integer>` entstehen nie, und ein Fehler, weil hinter `erbt`
    zwei Wörter stünden, entsteht dafür nie.
- **Reihenfolge der Teile:** Die Grammatik oben zeigt eine Reihenfolge; gültig ist jede. Die Teile einer Kopfzeile
  (`abstrakt`, `final`, `erbt <Typ>`, `ist …`, `: …`) und die Teile einer Feldzeile (`fest`, `= <Startwert>`,
  `get`, `set`) stehen in beliebiger Reihenfolge, jeder höchstens einmal; ein Teil, der zum zweiten Mal kommt, ist
  ein Fehler. Der Javadoc-Text steht immer am Zeilenende.
  - Die Liste hinter `ist` endet vor dem nächsten Wort `abstrakt`, `final` oder `erbt`, vor einem Wort, das mit
    `:` beginnt, und vor einem Wort in `"…"`.
  - Hinter `erbt` steht genau ein Wort: der Typ.
  - Die Liste hinter `:` reicht wie in Stufe 2 5.3 bis vor den Javadoc-Text bzw. bis zum Zeilenende; jedes Wort
    dort ist der Name eines Musters oder Satzes.
  - Beispiele: `objekt Puffer ist Runnable final` ergibt `public final class Puffer implements Runnable {`.
    `x:int = 0 fest get` ist gültig und gleichbedeutend mit `x:int fest = 0 get`.
  - Gegenbeispiele: `x:int get get` ist ein Fehler (`get` zweimal). In `objekt Puffer : konstruktor final` ist
    `final` der Name eines Musters, nicht der Modifikator.
  - Ein zweites Wort `=` ist nur dann ein Fehler (`=` zweimal), wenn es hinter dem Ende des Startwerts steht, z.B.
    `x:int = 1 get = 2`. Steht es vor diesem Ende, gehört es zum Startwert (*Startwert*, Punkt 1 der Endbedingung
    nennt `=` nicht): `x:int = a = b get` hat den Startwert `a = b` und einen Getter, ohne Fehler.
- **Name und Typparameter:** Steht im zweiten Wort (gebildet nach der *Klarstellung (Wörter mit `<…>`)* oben)
  direkt hinter dem Namen ein `<`, ist alles bis zum passenden `>`, auch Leerzeichen, der Wert `typParameter`
  (samt `<` und `>`). Der Name ist der Teil davor. Er ist der Wert `klasse`, der Dateiname (`<Name>.java`), der
  Name in `index.gen`, der Name des Konstruktors und der Name für `@ gen` (Abschnitt 7).
  - Beispiel: `objekt LexerState<T extends Token>` hat den Namen `LexerState` und den Wert `typParameter`
    `<T extends Token>`. Der Kopf ist `public class LexerState<T extends Token> {`, der Konstruktor
    `public LexerState(…)`.
  - Gegenbeispiel: `public LexerState<T extends Token>(…)` und eine Datei `LexerState<T extends Token>.java`
    entstehen nie.
  - Direkt hinter dem passenden `>` steht ein Leerzeichen, oder die Zeile endet. Jedes andere Zeichen dort ist
    ein Fehler mit Zeile der Kopfzeile. Gegenbeispiel: `objekt A<T>B` ist ein Fehler (`B` direkt hinter `>`).
- **Namen der Typparameter:** Der Text zwischen `<` und `>` wird an jedem `,` geteilt, das außerhalb weiterer
  `<…>` steht. Das erste Wort jedes Teils ist ein Typparameter, der Rest des Teils seine Schranke. Beispiel:
  `<K, V extends Comparable<V>>` hat die Typparameter `K` (ohne Schranke) und `V` (Schranke
  `extends Comparable<V>`).
  - Ist das erste Wort eines Teils kein Name, ist das ein Fehler mit Zeile der Kopfzeile, z.B. `objekt A<>` und
    `objekt A<T,>` (ein leerer Teil).
  - Die Typparameter gelten als bekannte Typen (Stufe 2 5.5) genau an diesen Stellen derselben Deklaration: in
    der Kopfzeile (Typen hinter `ist` und `erbt`, Schranken), in den Feldtypen eines `objekt` und in den Typen der
    `konstante`-Zeilen einer `schnittstelle`. In verschachtelten Typen gelten sie nicht.
  - Beispiel: In `objekt Tabelle<K extends Comparable<K>, V> erbt Basis<K>` mit der Feldzeile `werte:V* get` sind
    `K` in `Comparable<K>` und in `Basis<K>` und `V` im Feldtyp bekannt; ein Fehler *unbekannter Typ* entsteht für
    sie nie.
  - Gegenbeispiel: Ein verschachteltes `objekt Knoten` in `objekt Baum<T>` mit der Feldzeile `wert:T get` meldet
    `T` als unbekannten Typ (Fehler), sofern `T` nicht anders bekannt ist (z.B. über eine `typ`-Zeile).
- `abstrakt` → `abstract`, `final` → `final`. Beide zusammen sind ein Fehler.
- `erbt <Typ>` → `extends <Typ>`; `ist` → `implements` (wie bei `klasse`).
- **Muster `zugriffe` und `konstruktor` hinter `:`** (Abschnitt 6.1): `zugriffe` hinter `:` ist bei jeder
  Deklaration ein Fehler, auch über einen Satz. `konstruktor` hinter `:` ist nur bei `objekt` erlaubt; bei jeder
  anderen Deklaration (`klasse`, `sealed`, `schnittstelle`) ist es ein Fehler, auch über einen Satz. Beide
  Fehler melden die Zeile der Kopfzeile.
  - Beispiele: `objekt Leer : konstruktor zugriffe` ist ein Fehler (`zugriffe`). `schnittstelle S : konstruktor`
    ist ein Fehler (`konstruktor`).
  - Gegenbeispiel: Doppelte Getter (einmal vom Rahmen, einmal aus `zugriffe` hinter `:`) entstehen nie.
- **Typen und Importe:** Stufe 2 5.5 gilt zusätzlich für diese Typstellen: den Typ hinter `erbt`, die Schranken
  der Typparameter, die Feldtypen von `objekt` und von Enums mit Feldern (Abschnitt 5) und die Typen von
  `konstante` (Abschnitt 4). Jeder Typname dort muss bekannt sein, sonst ist er ein Fehler mit Zeile der
  Beschreibung; jeder dieser Typen kommt in die Importe. In einer Schranke sind die Typparameter selbst, `?`,
  `extends`, `super` und `&` keine Typnamen.
  - Beispiel: `objekt Knoten erbt Basis` im Paket `ir` mit `typ Basis org.example.compiler.common.Basis` ergibt
    `import org.example.compiler.common.Basis;` und `public class Knoten extends Basis {}`.
  - Gegenbeispiel: Ohne die `typ`-Zeile ist `Basis` ein unbekannter Typ (Fehler). Dasselbe gilt für `Token` in
    `objekt LexerState<T extends Token>`.
- **Felder** sind immer `private`. Typen und Kurzformen (`*`, `?`) wie Stufe 2 5.3.
  - `fest` → `final`.
  - `= <Startwert>`: Java-Ausdruck, siehe *Startwert* unten.
  - `get` erzeugt `public <Typ> get<Name>()`, `set` erzeugt `public void set<Name>(<Typ> <name>)`. `set` an einem
    `fest`-Feld ist ein Fehler.
  - `prüfe` gibt es bei `objekt` nicht (Fehler), auch nicht hinter einem Startwert (*Startwert*, Punkt 1 der
    Endbedingung). Beispiele für diesen Fehler: `x:int prüfe 0..9` und `x:int = 0 prüfe 0..9`.
- **Erlaubte Zeilen im Rumpf:** Eine `konstante`-Zeile im Rumpf eines `objekt` ist ein Fehler mit ihrer Zeile,
  z.B. `konstante MAX:int = 1`. Gegenbeispiel: Ein `static final`-Feld entsteht daraus nie.
- **Zerlegen einer Zeile im Rumpf:** Der Generator zerlegt eine Zeile im Rumpf von `objekt`, `schnittstelle` und
  `enum` nicht vorab als Ganzes in Wörter.
  - Das *erste Wort* einer solchen Zeile ist ihr Text ohne Einrückung bis vor das erste Leerzeichen oder das
    erste `(`, je nachdem, was zuerst kommt, sonst bis zum Zeilenende. Daran erkennt der Generator wie bisher die
    Art der Zeile (`doc`, `methode`, `import`, `recherche`, `konstante`, ein verschachtelter Typ; Feld oder
    Konstante eines Enums nach Abschnitt 5).
  - Eine Feldzeile (bei `objekt` und bei Enums mit Feldern) und eine `konstante`-Zeile zerlegt er von links nach
    den Regeln von Stufe 2 5.1 und der *Klarstellung (Wörter mit `<…>`)* in Wörter, aber nur bis einschließlich
    des ersten Worts `=`. Ein `=` innerhalb eines Worts in `"…"` ist kein Wort `=`. Den Text hinter diesem Wort
    liest er als Startwert (unten) und zerlegt erst den Rest der Zeile hinter dem Startwert wieder in Wörter. Eine
    Zeile ohne Wort `=` zerlegt er ganz.
  - Bei einem Enum-Feld ist das Wort `=` ein Fehler (Abschnitt 5); den Text dahinter liest der Generator nicht.
  - Beispiel: `x:String = "a".repeat(3) get` ergibt die Wörter `x:String` und `=`, den Startwert
    `"a".repeat(3)` und das Wort `get`.
  - Gegenbeispiel: Die ganze Zeile wird nie vorab zerlegt. Sonst würde `"a".repeat(3)` ein Wort in `"…"` mit
    Text direkt hinter dem schließenden `"` (Fehler), und `List.of("a", "b")` zerfiele in zwei Wörter.
- **Startwert:** `=` ist ein eigenes Wort; es zählt das erste Wort `=` der Zeile (*Zerlegen einer Zeile im
  Rumpf*). Der Startwert wird nicht in Wörter zerlegt, sondern aus dem Text der Zeile gelesen.
  - **Beginn:** Hinter `=` überspringt der Generator alle Leerzeichen. Der Startwert beginnt beim ersten Zeichen,
    das kein Leerzeichen ist. Gibt es kein solches Zeichen mehr, ist der Startwert leer.
  - **Lesen:** Der Generator liest vom Beginn nach rechts. Literale erkennt er nach der Regel in Abschnitt 5,
    *Literale*. Außerhalb von Literalen zählt er die Klammern `(…)`, `[…]` und `{…}`. `<` und `>` sind dabei
    keine Klammern (z.B. in `1 << 4`). Jede schließende Klammer muss zur zuletzt geöffneten, noch offenen Klammer
    passen (`)` zu `(`, `]` zu `[`, `}` zu `{`); sonst ist das ein Fehler *Klammer ohne Gegenstück* mit Zeile der
    Beschreibung. *Außerhalb von Klammern* heißt: Keine Klammer ist offen.
    - Beispiel: `x:int = f(a] get` ist ein Fehler (`]` passt nicht zu `(`).
    - Gegenbeispiel: Einen Startwert `f(a]` mit Getter gibt es dabei nie.
  - **Ende:** Der Generator prüft jede Folge von einem oder mehr Leerzeichen außerhalb von Literalen und
    Klammern, und zwar auch die Folge direkt hinter `=`. Der Startwert endet vor der ersten Folge, hinter der
    eines der folgenden steht:
    1. eines der Wörter `fest`, `get`, `set`, `prüfe`, gefolgt von einem Leerzeichen oder dem Zeilenende (ein
       `prüfe` im Rest der Zeile ist dann der Fehler aus *Felder*);
    2. ein Literal in `"…"`, hinter dem die Zeile endet (der Javadoc-Text).

    Endet der Startwert so an der Folge direkt hinter `=`, ist er leer. Trifft keine Folge zu, endet der
    Startwert am Zeilenende.
  - *Die Zeile endet* heißt hier und in den Abschnitten 4 und 5: Dahinter stehen nur noch Leerzeichen oder
    nichts.
  - **Ausnahme:** An der Folge direkt hinter `=` gilt nur Punkt 1, nicht Punkt 2. Ein Literal in `"…"`, das mit
    dem ersten Zeichen des Startwerts beginnt, gehört also immer zum Startwert, auch wenn hinter ihm die Zeile
    endet (wie der Standardwert in Stufe 2 5.1).
  - Alle Zeichen des Startwerts stehen unverändert im Java, auch Leerzeichen, `"` und `\`. Leerzeichen am Ende
    fallen weg.
  - Fehler: ein leerer Startwert; ein Literal ohne schließendes Zeichen oder eine Klammer ohne Gegenstück im
    Startwert (auch eine schließende Klammer, die nicht zur zuletzt geöffneten passt, siehe *Lesen*).
  - Beispiele für einen leeren Startwert (Fehler): `x:int = get` und `x:int = get set`, weil hinter der Folge
    direkt hinter `=` das Wort `get` steht; `x:int =` (nichts hinter `=`). Gegenbeispiel: Einen Startwert `get`
    gibt es dabei nie.
  - Beispiel für mehrere Leerzeichen: `x:String =  "a"` (zwei Leerzeichen hinter `=`) hat den Startwert `"a"`
    ohne Leerzeichen am Anfang und keinen Javadoc-Text.
  - Typen, die nur im Startwert vorkommen (z.B. `ArrayList` in `new ArrayList<>()`), prüft der Generator nicht;
    sie brauchen eine `import`-Zeile.
  - Beispiele: `namen:String* fest = List.of("a", "b") get` hat den Startwert `List.of("a", "b")` und einen
    Getter. `maske:int = 1 << 4 get` hat den Startwert `1 << 4` und einen Getter. `x:String = "a" "Doc."` hat den
    Startwert `"a"` und den Javadoc-Text `Doc.`. `trenner:String = ", "` hat den Startwert `", "` und keinen
    Javadoc-Text.
  - **Klarstellung (kein neues Literal):** Anders als beim Standardwert eines Records (Stufe 2 7.2, Wert
    `standard`) wird ein Startwert nie entschlüsselt oder neu maskiert, auch wenn er mit `"` beginnt. Ein
    Enum-Wert wird nicht zu `<Typ>.<WERT>`. `trenner:String fest = "\n" get` ergibt
    `private final String trenner = "\n";` (ein Zeilenumbruch), nicht `"\\n"` (die Zeichen Backslash und `n`).
  - **Klarstellung (Literal am Ende):** Endet ein Startwert mit einem Literal in `"…"` und folgt kein
    Javadoc-Text, ist dieses Literal der Javadoc-Text: `x:String = p + "a"` hat den Startwert `p +` und den
    Javadoc-Text `a`. Eine solche Zeile braucht deshalb einen Javadoc-Text am Ende: `x:String = p + "a" "Doc."`
    hat den Startwert `p + "a"`.
- **Javadoc:** Kurzform und `doc` wie Stufe 2 5.3, mit diesen Unterschieden:
  - Der Text eines Felds steht nicht als `@param` im Javadoc des Typs, sondern als `/** <Text> */` über dem Feld.
  - Feldtexte zählen deshalb nicht für `javadocEinzeilig` (Stufe 2 7.1): `objekt A "Typ"` mit dem Feld
    `x:int "Feld"` ergibt `/** Typ */` über der Klasse und `/** Feld */` über dem Feld.
  - Ein Feldtext ist auch neben einem `doc`-Block des Typs erlaubt.
  - **Länge:** Ist die Zeile `/** <Text> */` eines Feldtexts samt ihrer Einrückung im Java länger als 120 Zeichen,
    meldet der Generator `WARN` wie beim Javadoc des Typs (Stufe 2 7.1). Die Meldung nennt die Zeile der
    Kopfzeile der Deklaration, nicht die Zeile des Felds. Dasselbe gilt für den Text einer `konstante`
    (Abschnitt 4) und eines Enum-Felds (Abschnitt 5).
- **Rumpf** in dieser Reihenfolge, getrennt durch je eine leere Zeile (wie Stufe 2 6.3):
  1. die Felder, ohne leere Zeilen dazwischen, auch wenn ein Feld Javadoc hat;
  2. `{{> körper}}`, also die Muster hinter `:`;
  3. die Zugriffe: für jedes Feld in Feldreihenfolge erst der Getter, dann der Setter, getrennt durch je eine
     leere Zeile;
  4. verschachtelte Typen, untereinander durch je eine leere Zeile getrennt (wie im Rahmen `klasse-innen` von
     Stufe 2);
  5. `{{> methoden}}`.
- **Klarstellung (Rand des Rumpfs):** Direkt nach `{` und direkt vor `}` steht keine leere Zeile (siehe Beispiel
  unten). Das gilt für `objekt`, `schnittstelle` und Enums mit Feldern und weicht vom Rahmen `klasse-innen` für
  Records ab, der nach `{` eine leere Zeile setzt.
- **Ohne Rumpf** (keine Felder, kein Körper, keine Zugriffe, keine verschachtelten Typen, keine Methoden; Wert
  `leer`, Abschnitt 6.2): der Kopf wie oben, samt Typparametern, `extends` und `implements`, aber mit ` {}` statt
  ` {` am Ende, auf einer Zeile.
  - Beispiel: `objekt Marker<T> erbt Basis` (mit bekanntem Typ `Basis`, siehe *Typen und Importe*) ergibt
    `public class Marker<T> extends Basis {}`.
  - Gegenbeispiel: `public class Marker {}` ohne Typparameter und ohne `extends` entsteht dafür nie.
- **Verschachtelte Typen:** `klasse`, `objekt` und `schnittstelle` dürfen jeweils `klasse`, `enum`, `objekt` und
  `schnittstelle` enthalten, eine Stufe tiefer eingerückt. Ein verschachteltes `objekt` bekommt immer `static`:
  `public static [abstract |final ]class …`.

**Beispiel:**

```
objekt BasicBlock final : konstruktor "Ein Grundblock der IR."
  name:String fest get
  befehle:Instruction* fest = new ArrayList<>() get
  nachfolger:BasicBlock? get set
  import java.util.ArrayList
```

Dafür muss `Instruction` als Typ bekannt sein (Stufe 2 5.5), z.B. über
`typ Instruction org.example.compiler.ir.Instruction` in `common/typen.gen` oder in der Test-Beschreibung.

ergibt (ohne Kopfzeile, Paket und Importe):

```java
/** Ein Grundblock der IR. */
public final class BasicBlock {
  private final String name;
  private final List<Instruction> befehle = new ArrayList<>();
  private BasicBlock nachfolger;

  /** Neues Objekt; setzt die festen Felder ohne Startwert. */
  public BasicBlock(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public List<Instruction> getBefehle() {
    return befehle;
  }

  public BasicBlock getNachfolger() {
    return nachfolger;
  }

  public void setNachfolger(BasicBlock nachfolger) {
    this.nachfolger = nachfolger;
  }
}
```

**Klarstellung:** Getter und Setter stehen über mehrere Zeilen wie jede Methode im Code-Stil (Entwurf 9). Die
Vorschau bei der Freigabe zeigte sie einzeilig; das war nur eine Skizze.

## 4. `schnittstelle` – ein Interface

```
schnittstelle <Name>[<Typparameter>] [ist <Typ>[, <Typ>]…] [: <Muster oder Satz>…] ["<Javadoc>"]
  konstante <NAME>:<Typ> = <Wert> ["<Javadoc>"]
  recherche <Name> / import … / doc … ende / methode … ende
  verschachtelte Typen wie bei objekt
```

- **Kopf:** `public interface <Name>[<Typparameter>][ extends <ist…>] {`. `ist` heißt hier `extends`, wie bei
  `sealed` (Stufe 2 5.4). Name und Typparameter wie bei `objekt` (Abschnitt 3).
- **Teile der Kopfzeile:** nur `ist …`, `: …` und der Javadoc-Text, in beliebiger Reihenfolge, jeder höchstens
  einmal (wie bei `objekt`); der Javadoc-Text steht am Zeilenende. Die Liste hinter `ist` endet wie bei `objekt`
  vor dem nächsten Wort `abstrakt`, `final` oder `erbt`, vor einem Wort, das mit `:` beginnt, und vor einem Wort in
  `"…"`.
  - `abstrakt`, `final` und `erbt` außerhalb der Liste hinter `:` sind bei `schnittstelle` Fehler mit Zeile der
    Kopfzeile. Innerhalb der Liste hinter `:` sind sie Namen von Mustern (wie bei `objekt`).
  - Beispiel: In `schnittstelle S ist A final` endet die Liste hinter `ist` vor `final`; der Fehler betrifft
    `final`. Gegenbeispiel: `final` wird nie als zweiter Typ der Liste hinter `ist` gelesen.
  - Beispiel: `schnittstelle Grenzen final "Feste Grenzen."` ist ein Fehler (`final`).
  - Gegenbeispiel: Ein `public interface Grenzen {}`, das `final` stillschweigend übergeht, entsteht nie.
- `konstante` erzeugt `<Typ> <NAME> = <Wert>;`, mit Javadoc-Text steht `/** <Text> */` darüber.
  - `<Typ>` wird wie ein Feldtyp gelesen (Kurzformen `*` und `?` wie Stufe 2 5.3; Typen und Importe wie
    Abschnitt 3).
  - Die Zeile wird wie eine Feldzeile zerlegt (Abschnitt 3, *Zerlegen einer Zeile im Rumpf*). Eine `konstante`
    ohne Wort `=` ist ein Fehler, z.B. `konstante X:int`.
  - `<Wert>` wird wie ein Startwert gelesen (Abschnitt 3, *Startwert*), mit einem Unterschied: Punkt 1 der
    Endbedingung (die Wörter `fest`, `get`, `set` und `prüfe`) gilt nicht. Er endet nur vor dem Javadoc-Text
    (Punkt 2, mit der *Ausnahme* für ein Literal am Beginn) oder am Zeilenende. Ein leerer `<Wert>` ist ein Fehler.
  - Beispiele: `konstante MAX:int = 1 << 10 "Grenze."` ergibt `/** Grenze. */` und darunter
    `int MAX = 1 << 10;`. `konstante TRENNER:String = ", "` ergibt `String TRENNER = ", ";` ohne Javadoc, weil
    das Literal direkt hinter `=` steht.
- Methoden (abstrakt oder `default`) stehen wörtlich in `methode`-Blöcken, samt Javadoc.
- **Erlaubte Zeilen im Rumpf:** Im Rumpf einer `schnittstelle` sind nur `konstante`, `recherche`, `import`, `doc`,
  `methode` und verschachtelte Typen (`klasse`, `enum`, `objekt`, `schnittstelle`) erlaubt. Jede andere Zeile,
  auch eine Feldzeile wie `x:int get`, ist ein Fehler mit ihrer Zeile. Gegenbeispiel: Ein Feld im Interface, das
  erst `javac` meldet, entsteht nie.
- **Rumpf:** Konstanten, `{{> körper}}`, verschachtelte Typen, `{{> methoden}}`, getrennt durch je eine leere
  Zeile. Die Konstanten stehen ohne leere Zeilen dazwischen, auch wenn eine Konstante Javadoc hat. Verschachtelte
  Typen sind untereinander durch je eine leere Zeile getrennt. Rand des Rumpfs wie bei `objekt` (Abschnitt 3,
  *Klarstellung (Rand des Rumpfs)*).
- **Ohne Rumpf** (keine Konstanten, kein Körper, keine verschachtelten Typen, keine Methoden; Wert `leer`,
  Abschnitt 6.2): der Kopf wie oben, samt Typparametern und `extends`, aber mit ` {}` statt ` {` am Ende, auf
  einer Zeile.
  - Beispiel: `schnittstelle Typisiert ist AstNode` (ohne Zeilen darunter) ergibt
    `public interface Typisiert extends AstNode {}`.
  - Gegenbeispiel: `public interface Typisiert {}` ohne `extends AstNode` entsteht dafür nie.
- Javadoc wie bei `objekt`. Der Text einer `konstante` gilt dabei wie ein Feldtext: Er steht als
  `/** <Text> */` über der Konstante und ist auch neben einem `doc`-Block des Typs erlaubt.

**Beispiel:**

```
schnittstelle Grenzen "Feste Grenzen."
  konstante MIN:int = 0 "Untergrenze."
  konstante MAX:int = 9 "Obergrenze."
```

ergibt (ohne Kopfzeile, Paket und Importe):

```java
/** Feste Grenzen. */
public interface Grenzen {
  /** Untergrenze. */
  int MIN = 0;
  /** Obergrenze. */
  int MAX = 9;
}
```

## 5. `enum` mit Feldern

Erweiterung von Stufe 2 5.4:

```
enum <Name> [ist <Typ>[, <Typ>]…] ["<Javadoc>"]
  <feld>:<Typ> [get] ["<Javadoc>"]
  <KONSTANTE>[(<Argumente>)] ["<Javadoc>"]
  doc … ende  /  methode … ende  /  import …  /  recherche <Name>
```

- Der Kopf bleibt wie in Stufe 2 5.4 (ohne `:`).
- **Feld oder Konstante:** Zeilen, deren erstes Wort (Abschnitt 3, *Zerlegen einer Zeile im Rumpf*) `doc`,
  `methode`, `import` oder `recherche` ist, gelten wie in Stufe 2. Jede andere Zeile auf dieser Stufe ist ein
  Feld, wenn ihr Text ein `:` enthält und vor dem ersten `:` weder `(` noch ein Leerzeichen steht; sonst ist sie
  eine Konstante.
  - Beispiele: `zeichen:String` ist ein Feld. `COLON(":")` ist eine Konstante (`(` vor dem `:`).
    `recherche lexer` ist ein Eintrag für den Abschnitt *Recherche* des Javadoc wie in Stufe 2, keine Konstante.
- **Felder** sind immer `private final`. Typen und Kurzformen (`*`, `?`) wie Stufe 2 5.3; Typen und Importe wie
  Abschnitt 3. `get` wie bei `objekt`; `set`, `fest`, `=` und `prüfe` sind Fehler. Der Text eines Felds steht wie
  bei `objekt` als `/** <Text> */` über dem Feld (Abschnitt 3, Javadoc), nicht als `@param`.
  - Ein Feldtext ist auch neben einem `doc`-Block des Enums erlaubt (wie bei `objekt`, Abschnitt 3, Javadoc).
  - **Klarstellung:** Die Regel aus Stufe 2 5.3, nach der `"…"` an Feldern zusammen mit `doc` ein Fehler ist,
    gilt nicht für Felder von `objekt`, für `konstante` von `schnittstelle` und für Felder von Enums. Für `"…"`
    an der Kopfzeile und für `recherche` neben `doc` gilt sie weiter.
  - Beispiel: `enum Op` mit den Zeilen `doc`, `Rechenzeichen.`, `ende`, darunter
    `zeichen:String get "Zeichen im Quelltext."` und `ADD("+")`, ergibt `/** Zeichen im Quelltext. */` über dem
    Feld. Gegenbeispiel: Eine Meldung `FEHL`, weil `doc` und `"…"` gemischt seien, entsteht dafür nie.
- **Argumente:** Steht direkt hinter dem Namen der Konstante, ohne Leerzeichen, ein `(`, gehört alles bis zur
  passenden `)` zur Konstante, wörtlich, auch Leerzeichen und `"`.
  - Der Name der Konstante ist ihr erstes Wort (Abschnitt 3, *Zerlegen einer Zeile im Rumpf*), also der Text vor
    dem ersten `(` oder Leerzeichen.
  - Eine Konstantenzeile, deren erstes Wort an einem `(` endet (also mit `(` direkt hinter dem Namen), wird vor
    der passenden `)` nie in Wörter zerlegt. Die Argumente liest der Generator aus dem Text der Zeile; erst der
    Rest der Zeile hinter der `)` wird nach Stufe 2 5.1 in Wörter zerlegt. Dort ist nur ein Javadoc-Text erlaubt;
    jedes andere Wort ist ein Fehler.
  - Jede andere Konstantenzeile wird ganz nach Stufe 2 5.1 in Wörter zerlegt, auch wenn ihr Javadoc-Text `(` oder
    `)` enthält. Beispiel: `X "Doc (siehe Y"` ist die Konstante `X` mit dem Javadoc-Text `Doc (siehe Y`.
    Gegenbeispiel: Eine Meldung *Argumente ohne passende `)`* entsteht dafür nie.
  - Beispiele: `SPACE(" ")` hat die Argumente `" "`. `PAIR("a", "b") "Doc."` hat die Argumente `"a", "b"` und den
    Javadoc-Text `Doc.`. `LT("<") "Kleiner."` hat die Argumente `"<"` und den Javadoc-Text `Kleiner.`.
  - Gegenbeispiel: Eine Meldung `FEHL` zu einem nicht geschlossenen Anführungszeichen oder zu Text hinter dem
    schließenden `"` entsteht für diese Zeilen nie.
- **Literale:** Beim Suchen der passenden `)` liest der Generator den Text wie Java:
  - Ein `"` bzw. `'` außerhalb eines Literals beginnt ein Literal.
  - Innerhalb eines Literals bildet `\` mit dem folgenden Zeichen ein Zeichen (z.B. `\"`, `\'`, `\\`). Das
    Literal endet beim nächsten `"` bzw. `'`, das nicht so an ein `\` gebunden ist.
  - Klammern innerhalb von Literalen zählen nicht.
  - Beispiele: `ADD("+", 2) "Addition"`, `RPAREN(")")`, `BACKSLASH("\\")` (das Literal enthält einen Backslash
    und endet am zweiten `"`), `QUOTE('\'')` (das Literal enthält ein `'`).
  - Gegenbeispiel: `BAD("a)` ist ein Fehler (Argumente ohne passende `)`), weil das Literal `"a)` nicht endet.
  - Dieselbe Regel für Literale (die ersten drei Punkte dieser Liste) erkennt Literale in einem Startwert und in
    `<Wert>` einer `konstante` (Abschnitte 3 und 4).
  - **Nur runde Klammern:** Außerhalb von Literalen zählt der Generator bei den Argumenten einer Enum-Konstante nur
    `(` und `)`. `[`, `]`, `{` und `}` zählen hier nicht (anders als im Startwert, Abschnitt 3, *Lesen*) und stehen
    wörtlich in den Argumenten. Beispiel: `X(a])` in einem Enum mit Feldern hat die Argumente `a]`; der Generator
    meldet dazu keinen Fehler, erst `javac`. Gegenbeispiel: Zu `[`, `]`, `{` und `}` in den Argumenten einer
    Enum-Konstante entsteht nie ein Fehler *Klammer ohne Gegenstück*. Eine fehlende `)` bleibt der Fehler
    *Argumente ohne passende `)`*.
- **Leere Klammern:** `X()` hat Argumente mit leerem Text. Bei einem Enum ohne Felder ist das ein Fehler, bei
  einem Enum mit Feldern nicht.
- Hat das Enum Felder, braucht jede Konstante Argumente; ohne Felder darf keine Konstante Argumente haben. Die
  Zahl der Argumente prüft der Generator nicht (das tut `javac`).
- **Konstanten nötig** (Entscheidung 3 des Besitzers, Abschnitt 1): Ein Enum mit mindestens einem Feld und ohne
  Konstante ist ein Fehler `Enum mit Feldern ohne Konstante`. Die Meldung nennt die Zeile des Enums (die Kopfzeile
  `enum …`), nicht die Zeile des Felds.
  - Beispiel: `enum Leer` mit der einzigen Zeile `  wert:int get` darunter ergibt `FEHL` mit der Zeile von
    `enum Leer` und dem Text `Enum mit Feldern ohne Konstante`.
  - Gegenbeispiel: Eine Java-Datei für `Leer` (nur `;`, Feld, Konstruktor und Getter) entsteht dafür nie.
- **Fehlerhafte Zeilen zählen mit:** Eine Feldzeile eines Enums, die selbst ein Fehler ist, zählt trotzdem als
  Feld. Eine Konstantenzeile, die selbst ein Fehler ist, zählt trotzdem als Konstante. Für die Regel über
  Argumente (Punkt oben) und für *Konstanten nötig* hat das Enum also Felder bzw. eine Konstante. So entstehen aus
  einer fehlerhaften Zeile keine Folgefehler in anderen Zeilen.
  - Das gilt nur für Zeilen mit der richtigen Einrückung. Eine Zeile mit falscher Einrückung (Fehler
    *Einrückung*) liest der Generator nicht; sie zählt weder als Feld noch als Konstante.
  - Beispiel: `enum E` mit den Zeilen `   wert:int get` (drei Leerzeichen) und `  A(1)` ergibt zwei Fehler: die
    Einrückung und *Konstante mit Argumenten in einem Enum ohne Felder* zu `A(1)`.
  - Beispiel: `enum E` mit den Zeilen `  wert:int set` und `  A(1)` ergibt genau einen Fehler, in der Zeile
    `wert:int set` (`set` an einem Enum-Feld). Gegenbeispiel: Ein Fehler *Konstante mit Argumenten in einem Enum
    ohne Felder* zu `A(1)` entsteht dabei nie.
  - Beispiel: `enum E` mit den Zeilen `  wert:int get` und `  A(1` ergibt genau einen Fehler, in der Zeile `A(1`
    (Argumente ohne passende `)`). Gegenbeispiel: Ein Fehler `Enum mit Feldern ohne Konstante` entsteht dabei nie.
- **Erzeugt,** getrennt durch je eine leere Zeile:
  1. die Konstanten mit Argumenten, ohne leere Zeilen dazwischen, `;` hinter der letzten, wenn das Enum Felder
     oder Methoden hat;
  2. die Felder, ohne leere Zeilen dazwischen;
  3. der Konstruktor: ohne Modifikator und ohne Javadoc, `<Name>(<Typ> <name>, …) {`, dann je Feld in
     Feldreihenfolge eine Zeile `this.<name> = <name>;`, dann `}`;
  4. die Getter, untereinander durch je eine leere Zeile getrennt;
  5. `{{> methoden}}`.

  Rand des Rumpfs wie bei `objekt` (Abschnitt 3, *Klarstellung (Rand des Rumpfs)*).
- Ein Enum ohne Felder bleibt genau wie in Stufe 2.

**Beispiel:**

```
enum Op "Rechenzeichen."
  zeichen:String get "Zeichen im Quelltext."
  ADD("+") "Addition."
  NEG("-")
```

ergibt (ohne Kopfzeile, Paket und Importe):

```java
/** Rechenzeichen. */
public enum Op {
  /** Addition. */
  ADD("+"),
  NEG("-");

  /** Zeichen im Quelltext. */
  private final String zeichen;

  Op(String zeichen) {
    this.zeichen = zeichen;
  }

  public String getZeichen() {
    return zeichen;
  }
}
```

## 6. Muster und Werte

### 6.1 Neue Rahmen und Muster (Ergänzung zu Stufe 2 6.4 und 6.5)

| Muster | Inhalt |
|---|---|
| `objekt`, `objekt-innen`, `schnittstelle`, `schnittstelle-innen` | Rahmen (letzter Absatz von 6.1) |
| `konstruktor` | öffentlicher Konstruktor eines `objekt` (unten); hinter `:` nur bei `objekt` erlaubt (3) |
| `zugriffe` | Getter und Setter (3, Rumpf Punkt 3); nur vom Rahmen eingesetzt; hinter `:` ein Fehler (3) |

**Muster `konstruktor`:** Die Parameter sind die `fest`-Felder ohne Startwert in Feldreihenfolge.
- Mit Parametern: die Zeile `/** Neues Objekt; setzt die festen Felder ohne Startwert. */`, darunter
  `public <Name>(<Typ> <name>, …) {`, je Parameter eine Zeile `this.<name> = <name>;`, dann `}` (siehe Beispiel
  in Abschnitt 3).
- Ohne Parameter: die Zeile `/** Neues Objekt. */`, darunter `public <Name>() {}` auf einer Zeile.
- `<Name>` ist der Name ohne Typparameter (Abschnitt 3, *Name und Typparameter*).

Beispiel: `objekt Leer : konstruktor` ergibt

```java
public class Leer {
  /** Neues Objekt. */
  public Leer() {}
}
```

Die Rahmen mit `-innen` sind wie in Stufe 2 6.4 ohne Kopfzeile, Paket und Importe. Die Rahmen `enum` und
`enum-innen` werden für Felder und Argumente erweitert (Abschnitt 5).

### 6.2 Neue Werte (Ergänzung zu Stufe 2 7.1 und 7.2)

Deklaration:

| Wert | Inhalt |
|---|---|
| `klasse` | (geändert für `objekt` und `schnittstelle`) Name ohne Typparameter (Abschnitt 3) |
| `typParameter` | Text ab `<` bis zum passenden `>` hinter dem Namen, samt `<` und `>`, oder `null` |
| `abstrakt`, `final` | Wahrheitswerte aus dem Kopf von `objekt` |
| `statisch` | wahr bei verschachteltem `objekt` |
| `erbt` | Typname aus `erbt`, oder `null` |
| `konstruktorFelder` | Liste der Felder, die der Konstruktor setzt, je mit `letzter` bezogen auf diese Liste |
| `konstruktorParameter` | `<Typ> <name>` je Feld aus `konstruktorFelder`, durch `, ` verbunden |
| `hatFelder`, `hatZugriffe`, `hatKonstanten` | wahr bei Feldern, bei Gettern oder Settern bzw. bei `konstante` |
| `konstanten` (`schnittstelle`) | Liste mit `name`, `typ`, `wert`, `doc` |
| `konstanten` (`enum`) | wie Stufe 2 7.1, dazu `argumente`: Text zwischen den Klammern, oder `null` |
| `leer` | (geändert für `objekt`, `schnittstelle` und Enums mit Feldern) siehe unter der Tabelle |
| `istObjekt`, `istSchnittstelle` | bei verschachtelten Typen, neben `istKlasse` und `istEnum` (Stufe 2 7.1) |
| `istKlasse` | (geändert) siehe unter der Tabelle |
| `erster` | im Eintrag eines verschachtelten Typs in `typen`: wahr beim ersten, sonst falsch; in der Map einer Deklaration der obersten Ebene immer wahr |

- **`leer`:**
  - bei `objekt` wahr, wenn `hatFelder`, `hatKörper`, `hatZugriffe`, `hatTypen` und `hatMethoden` alle falsch
    sind;
  - bei `schnittstelle` wahr, wenn `hatKonstanten`, `hatKörper`, `hatTypen` und `hatMethoden` alle falsch sind;
  - bei Enums mit Feldern immer falsch (sie haben immer Felder);
  - bei `klasse`, `sealed` und Enums ohne Felder weiter wie Stufe 2 7.1.
  - Beispiel: `objekt Zaehler` mit der einzigen Zeile `n:int get set` hat `leer` falsch; es entsteht nie
    `public class Zaehler {}`.
- **`istKlasse`:** wahr bei `klasse`; bei `objekt`, `schnittstelle` und `enum` falsch. Wie in Stufe 2 ist es
  auch in den Maps eines `sealed` und seiner Records wahr; diese stehen nie in `typen`. Von `istKlasse`,
  `istEnum`, `istObjekt` und `istSchnittstelle` ist bei jedem Eintrag in `typen` genau einer wahr. Gegenbeispiel:
  Ein verschachteltes `objekt` setzt der Rahmen `klasse-innen` nie über `{{#istKlasse}}` als Record ein.
- **`erster`:** Damit setzt ein Rahmen die leere Zeile zwischen zwei verschachtelten Typen (`{{^erster}}` vor
  jedem Eintrag), aber keine direkt nach `{` (Abschnitt 3, *Klarstellung (Rand des Rumpfs)*).
- **Alle Werte in jeder Map:** Die Map jeder Deklaration außer `drucker` (auch jedes Eintrags in `typen`) enthält
  alle Werte aus Stufe 2 7.1 und aus dieser Tabelle, außer `records`, `recordsText` und `permitsUmbruch`: Diese drei
  stehen nur in der Map eines `sealed`; in jeder anderen Map dieser Deklarationen ist ein Muster, das sie benutzt,
  ein Fehler (Stufe 2 6.1, *Strenge Namen*). Die Map von `drucker` bleibt wie in Stufe 2 (7.1, letzte *Ergänzung*)
  und hat ihr eigenes `records`.
  - Ein Wert, der für die Art der Deklaration nicht gilt, steht trotzdem in der Map: ein Wahrheitswert als falsch
    (Ausnahme: `einzeilig` ist bei `objekt`, `schnittstelle`, `enum` und dem Interface eines `sealed` wahr,
    `umbruch` und `untereinander` sind dort falsch, als hätten sie `form einzeilig`), eine Liste als leere Liste,
    ein Text als `null` (`typParameter` und `erbt`, wo sie nicht gelten) bzw. als leerer Text
    (`konstruktorParameter` immer dann, wenn `konstruktorFelder` leer ist, also bei `klasse`, `schnittstelle`,
    `sealed`, Records, Enums ohne Felder und bei einem `objekt` ohne `fest`-Felder ohne Startwert).
  - Ein leerer Text ist ein vorhandener Wert (Stufe 2 6.1):
    `{{#konstruktorParameter}}X{{/konstruktorParameter}}` ergibt `X` auch bei leerem Text einmal,
    `{{#erbt}}X{{/erbt}}` bei `null` nichts.
  - So kommt ein Name nie aus der Map eines äußeren Typs. Beispiel: In einem `objekt Knoten` ohne `erbt`,
    verschachtelt in `objekt Baum erbt Basis`, ist `erbt` `null`; der Kopf von `Knoten` hat kein `extends Basis`.

Feld:

| Wert | Inhalt |
|---|---|
| `fest`, `get`, `set` | Wahrheitswerte |
| `start` | Startwert als Java (Abschnitt 3, *Startwert*), oder `null` |
| `standard` | bei `objekt` und bei Enum-Feldern immer `null` |

## 7. Folgen für Werkzeuge

- **`index.gen`** (Stufe 2 4): je erzeugtem Typ eine Zeile, auch für `objekt` und `schnittstelle`, mit dem Namen
  ohne Typparameter.
- **`@ gen`** (Stufe 2 11.6): `objekt` und `schnittstelle` zählen zu den Schlüsselwörtern, deren Zeile ein
  Treffer sein kann. Bei `objekt` und `schnittstelle` zählt vom zweiten Wort nur der Teil vor `<` (wie bei
  `vorlage` der Teil vor `(`). Beispiel: `@ gen ir/ir.gen LexerState` trifft die Zeile
  `objekt LexerState<T extends Token>`.
- **`ippgen cases`** und **`drucker`:** unverändert.
- **AST-Typ** (Stufe 2 7.4): Ein `objekt` und eine `schnittstelle` sind nie AST-Typen, auch wenn sie den
  `wurzel`-Typ über `erbt` oder `ist` erweitern. Ein Feld dieses Typs zählt deshalb nicht für den Wert `kinder`.
  Eine `klasse`, die den `wurzel`-Typ nur über ein `objekt` oder eine `schnittstelle` erweitert, ist ebenfalls
  kein AST-Typ (die Ergänzung zu `klasse` am Ende von Stufe 2 7.1 greift nur bei einem AST-Typ in ihrer
  `ist`-Liste).
  - Beispiel: `schnittstelle Typisiert ist AstNode` und in `sealed Expression ist AstNode : astknoten` die
    Record-Zeile `Cast ziel:Typisiert wert:Expression`. Der Wert `kinder` von `Cast` ist `wert`; es entsteht
    `AstNodes.children(wert)`.
  - Gegenbeispiel: `AstNodes.children(ziel, wert)` entsteht dafür nie.
- **CLAUDE.md:** Die Liste der Deklarationsarten in Abschnitt 2.3 (Liste zu `.gen`-Dateien, Teil 1) bekommt
  `objekt`, `schnittstelle` und `enum` mit Feldern. Das geschieht nach dem Merge dieser Stufe in einem eigenen
  Commit.

## 8. Tests

- **Sprache:** je Fehlerfall aus Abschnitt 3 bis 5 ein Test mit erwarteter Zeile `FEHL <Beschreibung>:<Zeile> …`:
  - `abstrakt` und `final` zusammen; ein Teil der Kopf- oder Feldzeile zweimal (z.B. `x:int get get`);
  - `set` an `fest`; `prüfe` an `objekt` (`x:int prüfe 0..9` und `x:int = 0 prüfe 0..9`);
  - leerer Startwert (`x:int = get`, `x:int = get set`, `x:int =`); Startwert mit Literal ohne schließendes
    Zeichen oder mit Klammer ohne Gegenstück, auch mit vertauschter Klammerart (`x:int = f(a] get`);
  - `konstante` im Rumpf eines `objekt` (`konstante MAX:int = 1`); eine Feldzeile in einer `schnittstelle`
    (`x:int get`);
  - unbekannter Typ hinter `erbt`, in einer Schranke und in einer `konstante`;
  - `set`, `fest`, `=` oder `prüfe` an einem Enum-Feld;
  - Enum mit Feldern und einer Konstante ohne Argumente; Enum ohne Felder und einer Konstante mit Argumenten,
    auch `X()`; ein weiteres Wort hinter den Argumenten außer dem Javadoc-Text;
  - Enum mit Feldern ohne Konstante (`enum Leer` mit der einzigen Zeile `wert:int get`; erwartet wird die Zeile
    von `enum Leer` und der Text `Enum mit Feldern ohne Konstante`);
  - Typparameter ohne passendes `>`; ein Zeichen direkt hinter dem passenden `>` (`objekt A<T>B`); Argumente
    ohne passende `)`;
  - `abstrakt`, `final` und `erbt` an `schnittstelle`;
  - `zugriffe` hinter `:` (bei `objekt` und bei `klasse`); `konstruktor` hinter `:` bei `klasse`, `sealed` und
    `schnittstelle`;
  - `konstante` ohne Wort `=` (`konstante X:int`); `konstante` mit leerem `<Wert>`.
- **Rahmen:** Beschreibungen unter `generator/src/test/resources/stufe2b/` mit erwarteten Java-Dateien, darunter:
  - die mit **Beispiel:** überschriebenen Blöcke aus den Abschnitten 3, 4 und 5 und das Beispiel
    `objekt Leer : konstruktor` in 6.1, je eine Beschreibung mit den nötigen `typ`-Zeilen und Stubs (z.B. für
    `Instruction` beim Beispiel `BasicBlock`);
  - eine Schnittstelle mit Konstante und `default`-Methode;
  - ein verschachteltes `objekt` und ein `objekt` mit zwei verschachtelten Typen;
  - ein `objekt` mit Typparametern samt Schranke und `erbt`;
  - die Startwerte aus Abschnitt 3 (`List.of("a", "b")`, `1 << 4`, `"\n"`, `"a" "Doc."`, `", "`), dazu
    `x:String = "a".repeat(3) get` und `x:String =  "a"` (zwei Leerzeichen hinter `=`);
  - Enum-Konstanten `ADD("+", 2)`, `RPAREN(")")`, `BACKSLASH("\\")`, `QUOTE('\'')`, `SPACE(" ")`,
    `PAIR("a", "b")`, `PAIR("a", "b") "Doc."` und `LT("<") "Kleiner."`, verteilt auf fünf Enums, je mit Feldern
    passend zu den Argumenttypen:
    - `ADD("+", 2)` (Felder `String` und `int`);
    - `RPAREN(")")`, `BACKSLASH("\\")`, `SPACE(" ")` und `LT("<") "Kleiner."` (ein Feld `String`);
    - `QUOTE('\'')` (ein Feld `char`);
    - `PAIR("a", "b")` (Felder `String` und `String`);
    - `PAIR("a", "b") "Doc."` (Felder `String` und `String`), in einem eigenen Enum, weil derselbe Name in einem
      Enum zweimal ein Fehler ist;
  - die Konstante `X "Doc (siehe Y"` in einem Enum ohne Felder (Abschnitt 5, *Argumente*);
  - ein Enum mit `recherche`; ein Enum mit `doc`-Block und einem Feld mit Javadoc-Text (Abschnitt 5);
  - das Beispiel zum AST-Typ aus Abschnitt 7 (`schnittstelle Typisiert ist AstNode`, Wert `kinder` ohne `ziel`).
- **Kompilieren:** Die erwarteten Java-Dateien der Rahmen-Tests werden wie in Stufe 2 12 über `javax.tools`
  kompiliert, zusammen mit den Stubs ihrer Beschreibungen.
  - Ein Beispiel im Fließtext der Abschnitte 3 bis 7 muss nur dann ein Rahmen-Test sein, wenn die Liste unter
    *Rahmen* es nennt.
  - Beispiele, die absichtlich kein gültiges Java ergeben, kommen in keinen Rahmen-Test, z.B.
    `x:String = p + "a"` (ergibt `private String x = p +;`) und `objekt Puffer ist Runnable final` (ohne `run()`).
- Alle Tests aus Stufe 1 und 2 bleiben grün; `ippgen java --check` auf dem Repository meldet keine Abweichung.

## 9. Dem Bauenden überlassen

Wie Stufe 2 13: der genaue Text der Rahmen und Muster im Code-Stil (Entwurf 9) und die Aufteilung des
Generator-Codes. Was dieser Entwurf am erzeugten Java festlegt (Leerzeilen, Javadoc der Konstruktoren, Beispiele),
gilt dabei.
