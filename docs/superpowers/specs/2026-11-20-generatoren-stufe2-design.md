# Generatoren – Entwurf Stufe 2: Java aus `.gen`-Dateien

> **Art dieses Dokuments:** Entwurf für ein Werkzeug, das Bauenden (Claude und Unteragenten) Tokens spart. Es legt
> **kein Sprachverhalten** von i++ fest und ändert weder Spec noch Tests des Compilers.
>
> **Stand:** 20.11.2026, Branch `ipp-gen` (auf `origin/ipp-reference`, `74209db`).
>
> **Baut auf:** Entwurf Stufe 1, `docs/superpowers/specs/2026-11-19-generatoren-design.md` (im Folgenden
> *Entwurf 1*). Teilprojekt `generator/`, Startskript `ippgen`, Exit-Codes und Kodierung gelten wie dort.
>
> **Begriffe:** wie in Entwurf 1. Neu:
> - *Beschreibung*: eine Datei mit der Endung `.gen` unter `src/main/resources/generatorFiles/` (Abschnitt 4).
> - *Muster*: Java-Text mit Mustache-Platzhaltern, in einer Beschreibung zwischen `muster <Name>` und `ende`
>   (Abschnitt 6).
> - *Deklaration*: ein Eintrag einer Beschreibung, aus dem genau ein Java-Typ entsteht (`klasse`, `enum`,
>   `sealed`, ein Record in `sealed`, `drucker`).
> - *Rahmen*: das Muster, das die ganze Java-Datei einer Deklaration bildet (Abschnitt 6.4).
> - *Werte*: die Daten, die der Generator aus einer Deklaration berechnet und in Muster einsetzt (Abschnitt 7).
> - *Erzeugte Datei*: eine Java-Datei, deren erste Zeile die Kopfzeile aus Abschnitt 8.1 ist.
> - *Original*: eine vorhandene, von Hand geschriebene Java-Datei, die durch eine erzeugte Datei ersetzt wird.
>
> Angaben in spitzen Klammern (`<Name>`) sind Platzhalter. Ausnahme: Java-Typargumente wie `List<Path>`.

## 1. Ziel

Agenten lesen und schreiben viel gleich gebautes Java: Records mit Javadoc, Enums, und ab M3 rund 100 Records
des AST in versiegelten Interfaces. Stufe 2 erzeugt dieses Java aus kurzen Beschreibungen. Es spart:
- **Lesen:** Ein Agent liest die Beschreibung (eine Datei je Paket) statt mehrerer Java-Dateien, und nie das
  erzeugte Java (Abschnitt 11).
- **Schreiben:** Ein neues Feld, ein neuer AST-Knoten ist eine Zeile; `children()`, Printer, `with`-Methoden und
  Builder kommen aus Mustern.
- **Prüfen:** Prüfer sehen die Änderung der Beschreibung, nicht die des erzeugten Java (Abschnitt 11).
- **Schritte:** `ippgen cases` ergänzt fehlende `switch`-Fälle für neue AST-Knoten in einem Aufruf (Abschnitt 9.2).

## 2. Entscheidungen des Besitzers

Wörtlich, alle vom 20.11.2026:
1. Zu den Mustern (Anlass: Beschreibungen in einer ersten Skizze, die wie Anweisungen aussahen): "wenn ich mir
   die datei lese sehe ich beschreibungen die wie promts aussehen." Folge, vom Besitzer nicht widersprochen:
   Muster sind Java-Text mit Mustache-Platzhaltern, nie Prosa.
2. Vorgaben 1 bis 11 aus der Analyse (Ledger, `codegen-token-analyse.md` 11.1): "alle wie empfohlen". Sie stehen
   in diesem Entwurf an den Stellen, die in Klammern `(V<n>)` nennen.
3. Umfang: "überall wo es sinvoll ist .gen dateien anlegen." Auf den Vorschlag, was sinnvoll ist (Abschnitt 10):
   "passt so, weiter mit den Wegen. Teste auch das die generierten java dateien auch identisch sind mit den
   originalen."
4. Weg und Kopfzeile: "A, und die Kopfzeile passt so." Weg A ist Abschnitt 3, Weg A. Die Kopfzeile: Eine erzeugte
   Datei gleicht ihrem Original Zeichen für Zeichen, ausgenommen die eine Kopfzeile (Abschnitt 8.1).
5. Zum Diff von `FileSource` (zweite Leerzeile nach den Importen, Leerzeile nach `{` und zwischen den Methoden,
   Leerzeile am Dateiende wichen ab): "die leerzeichen sind mir egal." Folge: Beim Umstellen zählen leere Zeilen
   nicht (Abschnitt 8.1).

6. Freigabe dieses Entwurfs mit allen Entscheidungen des Bauenden: "ich will bei zeiten mich wieder auf das
   eigentliche projekt konzentrieren. Mach einfach."

Alles Übrige ist Vorschlag des Bauenden, mit Punkt 6 freigegeben.

## 3. Wege

| Weg | Inhalt | Vorteil | Nachteil |
|---|---|---|---|
| **A (gewählt)** | eigene kleine Mustache-Umsetzung im Generator, nur JDK | keine Abhängigkeit; genau unsere Regeln (strenge Namen, kein HTML-Maskieren, `körper`); Fehler nennen die Zeile der Beschreibung | Umsetzung und Tests selbst schreiben (geschätzt 300 Zeilen) |
| B | Bibliothek JMustache (BSD-3) | erprobte Mustache-Regeln | erste fremde Abhängigkeit; Fehler zeigen ins Muster, nicht in die Beschreibung; `körper` müsste nachgebaut werden |
| verworfen | Java im Generator zusammensetzen (`StringBuilder`, JavaPoet) | – | widerspricht Entscheidung 1; JavaPoet formatiert selbst, Originale kämen nie identisch heraus |

## 4. Ablage und Index

```
src/main/resources/generatorFiles/
  index.gen            schreibt ippgen java bei jedem Lauf, nie von Hand
  common/
    muster.gen         alle Muster, Sätze und Recherche-Blöcke (Abschnitt 6)
    typen.gen          Kurznamen der Typen, die keine Beschreibung erzeugt (Abschnitt 5.5)
  <Paketpfad>/<name>.gen
```

- `<Paketpfad>` ist der Paketname unter `org.example.compiler` mit `/` statt `.`, z.B.
  `common/common.gen` für `org.example.compiler.common`, `frontend/ipp/ast/expressions.gen`.
- In der Regel **eine Beschreibung je Paket**. Ausnahme AST: eine Beschreibung je versiegeltem Interface.
- `index.gen` hat je erzeugtem Java-Typ eine Zeile, sortiert nach dem voll qualifizierten Namen:
  `<voll qualifizierter Typ>  <Pfad der Beschreibung relativ zu generatorFiles>:<Zeile der Deklaration>`.
  Beispiel: `org.example.compiler.common.SourceSpan  common/common.gen:31`. Ein Agent, der einen Typ sucht, liest
  diese Zeile (z.B. mit `grep`), nicht die erzeugte Datei.

## 5. Sprache der Beschreibungen

### 5.1 Zeilen

- Kodierung UTF-8, Zeilenenden `\n` oder `\r\n` (Entwurf 1, 4.6 sinngemäß).
- Eine Zeile, deren erstes Zeichen außer Leerzeichen `#` ist, ist ein Kommentar. Leere Zeilen werden übergangen.
  **Ausnahme:** In Blöcken mit wörtlichem Inhalt (`muster`, `doc`, `methode`) zählt jede Zeile bis `ende` als
  Inhalt, auch leere Zeilen und Zeilen mit `#`.
- Einrückung bildet Gruppen: 2 Leerzeichen je Stufe. Ein Tabulator am Zeilenanfang ist ein Fehler.
- Eine Zeile besteht aus Wörtern, getrennt durch Leerzeichen. Ein Wort in `"…"` darf Leerzeichen enthalten;
  `\"` steht für `"`, `\\` für `\`.
- **Javadoc-Regel (V9):** Ein Wort in `"…"` am Ende einer Deklarations-, Feld-, Konstanten- oder Record-Zeile ist
  immer Javadoc-Text und wird wörtlich übernommen (maskiert nach 7.3). Ausnahmen: Es steht direkt nach `=` und ist
  damit ein Standardwert (5.3); ein Standardwert in `"…"` mit Javadoc braucht also zwei Wörter in `"…"`. In einer
  Zeile eines `recherche`-Blocks ist `"…"` der Titel des Links.
- **Wörtliche Blöcke** (`muster`, `doc`, `methode`): Von jeder Inhaltszeile wird die Einrückung der öffnenden Zeile
  abgezogen (bei `muster` auf oberster Ebene also nichts). Eine nicht leere Inhaltszeile mit weniger Einrückung ist
  ein Fehler. Die Einrückung im Java entsteht danach allein aus dem Rahmen (6.1, `{{> …}}`).

### 5.2 Anweisungen auf oberster Ebene

| Zeile | Bedeutung |
|---|---|
| `use <Pfad>` | lädt Muster, Sätze, Recherche-Blöcke, Vorlagen und Kurznamen aus einer anderen Beschreibung (relativ zu `generatorFiles`). Zweimal dieselbe Datei oder ein Kreis ist ein Fehler. |
| `paket <Paketname>` | Paket der folgenden Deklarationen dieser Datei. Pflicht vor der ersten Deklaration. |
| `typ <Kurzname> <voll qualifizierter Name> [wurzel]` | Kurzname eines Typs, den keine Beschreibung erzeugt (5.5). `wurzel` markiert die Schnittstelle der AST-Knoten (7.4). |
| `muster <Name>` … `ende` | ein Muster (Abschnitt 6). |
| `satz <Name> = <Muster>…` | ein Name für eine Folge von Mustern (V3). |
| `recherche <Name>`, eingerückt je Zeile `<URL> "<Titel>"` | Links für den Abschnitt *Recherche* im Javadoc. |
| `vorlage <Name>(<Parameter>, …)` … `ende` | eine Vorlage (5.6, V5). |
| `klasse …`, `enum …`, `sealed …`, `drucker …` | Deklarationen (5.3, 5.4, 9.1). |
| `<Name einer Vorlage> <Argument>…` | Aufruf einer Vorlage (5.6). |

### 5.3 `klasse` – ein Record

```
klasse <Name> [form einzeilig|umbruch|untereinander] [ist <Typ>[, <Typ>]…] [: <Muster oder Satz>…] ["<Javadoc>"]
  <feld>:<Typ> [= <Standardwert>] [prüfe <a>..<b>] ["<Javadoc>"]
  recherche <Name>
  import <voll qualifizierter Name>
  doc
  <Zeilen des Javadoc>
  ende
  methode
  <Java-Zeilen>
  ende
  enum … / klasse …          (verschachtelter Typ, eine Stufe tiefer eingerückt)
```

- Es entsteht immer ein `record` (V6: andere Klassenarten erst bei Bedarf).
- `form` legt fest, wie die Komponenten im Kopf stehen. `einzeilig` (Standard):
  `public record X(A a, B b) {`. `umbruch`: Zeilenumbruch nach `(`, alle Komponenten auf **einer** Zeile, um 4
  eingerückt. `untereinander`: Umbruch nach `(`, je Komponente eine Zeile, um 4 eingerückt. Der Generator wählt
  nie selbst, damit jedes Original identisch herauskommt.
- `ist` wird zu `implements`.
- `: <Muster>…` nennt die Muster des Rumpfs in der Reihenfolge, in der ihr Java im Rumpf steht (V10). Ein Satz
  wird durch seine Muster ersetzt.
- **Felder:** `<Typ>` ist ein Java-Typ (`int`, `Path`, `List<Path>`) oder eine Kurzform: `<T>*` steht für
  `List<T>`, `<T>?` heißt *darf `null` sein* (Java-Typ `T`). `prüfe <a>..<b>`: Ganzzahlbereich, `<a>` oder `<b>`
  darf fehlen (V8, z.B. `prüfe 1..`).
- **Javadoc, zwei Formen, nie gemischt:**
  - *Kurzform:* Text in `"…"` an der Kopfzeile, an Feldern, dazu `recherche`. Daraus berechnet der Generator die
    Javadoc-Zeilen (7.1, Wert `javadoc`).
  - *Wörtlich:* `doc` … `ende` enthält den ganzen Javadoc ohne `/**`, ` * ` und ` */`; eine leere Zeile im Block
    wird zu ` *`. `doc einzeilig` … `ende` mit genau einer Inhaltszeile ergibt `/** <Zeile> */`. Mit `doc` sind
    `"…"` an Kopfzeile und Feldern sowie `recherche` ein Fehler. Diese Regel betrifft nur den Javadoc des Typs
    selbst, nicht den seiner Enum-Konstanten (5.4).
- `methode` … `ende`: wörtliches Java, eingefügt an der Stelle von `{{> methoden}}` im Rahmen, ohne Änderung
  (V11). Ein Block enthält eine oder mehrere Methoden samt Javadoc und Annotationen, mit den Leerzeilen, die
  zwischen ihnen stehen sollen. Mehrere Blöcke in ihrer Reihenfolge (6.3).
- `import`: zusätzlicher Import, den der Generator nicht aus Typen berechnen kann (z.B. für Typen, die nur in
  `methode` oder im Javadoc vorkommen).

### 5.4 `enum` und `sealed`

```
enum <Name> [ist <Typ>[, <Typ>]…] ["<Javadoc>"]
  <KONSTANTE> ["<Javadoc>"]
  doc … ende  /  methode … ende  /  import …

sealed <Name> [ist <Typ>[, <Typ>]…] [: <Muster>…] ["<Javadoc>"]
  gemeinsam <feld>:<Typ> …
  <Record> [ist <Typ>…] [<feld>:<Typ>]… ["<Javadoc>"]
```

- `enum`: eine Konstante je Zeile. Konstanten mit Argumenten und Feldern gibt es in Stufe 2 nicht.
- Javadoc einer Konstante: `"…"` am Zeilenende ergibt `/** <Text> */` auf einer Zeile (maskiert nach 7.3).
  Mehrzeilig: ein `doc` … `ende`-Block, eine Stufe tiefer eingerückt direkt unter der Konstante, wörtlich wie in
  5.3 (keine Maskierung, z.B. für `@see <a href=…>`). `"…"` und `doc` an derselben Konstante sind ein Fehler.
- `sealed`: eine Datei für das Interface (`public sealed interface <Name> extends <ist…> permits <Records>`) und
  **je Record eine eigene Datei** im selben Paket. Jeder Record implementiert `<Name>`.
- `gemeinsam`: Felder, die jeder Record des Interface zuerst bekommt (für den AST: `gemeinsam span:SourceSpan`).
- Die Muster hinter `:` gelten für jeden Record des Interface.
- Ein Record darf selbst ein Interface aus einer anderen `sealed`-Deklaration sein: Dann steht statt einer
  Record-Zeile `sealed <Name> …` eingerückt (verschachtelte Hierarchie, z.B. `Literal` in `Expression`).

### 5.5 Typen und Importe

- Der Generator kennt jeden Typ, den eine Beschreibung erzeugt, mit Paket. Für alle anderen Typen außer
  `java.lang` braucht er einen Kurznamen aus `typ` (in `common/typen.gen`).
- Ein unbekannter Typname ist ein Fehler mit Zeile der Beschreibung. Ausnahme (Besitzer 27.11.2026): Ein
  qualifizierter Name, dessen erstes Glied mit einem Kleinbuchstaben beginnt (z.B. `java.util.Map`), ist voll
  qualifiziert; er wird nicht geprüft und ergibt keinen Import.
- **Importe (V10)** einer erzeugten Datei: alle Typen aus Feldern, `ist`, `gemeinsam`, verwendeten Mustern
  (eine feste Liste je Muster, Kopfzeile `muster <Name> importiert <Typ>…`) und `import`-Zeilen; ohne `java.lang`
  und ohne Typen desselben Pakets; ohne Doppelte; sortiert nach dem voll qualifizierten Namen (Zeichencode), ohne
  Leerzeilen dazwischen. So stehen sie in allen Originalen.

### 5.6 Sätze und Vorlagen

- `satz wertobjekt = wert with builder`; danach `klasse X : wertobjekt`.
- Vorlage (V5):
  ```
  vorlage knoten(Name, Interface, felder…)
    <Name> {{felder}}
  ende
  ```
  Ein Aufruf `knoten IfStmt Statement bedingung:Expression dann:Statement sonst:Statement?` setzt die Argumente
  wörtlich für `{{Parameter}}` ein. Der letzte Parameter darf auf `…` enden; er nimmt den Rest der Zeile auf.
  Das Ergebnis wird gelesen, als stünde es an der Stelle des Aufrufs, mit dessen Einrückung. Der Generator setzt
  Vorlagen also als Text ein, **bevor** er die Zeilen nach Einrückung gruppiert. Ein Aufruf darf deshalb auf
  jeder Stufe stehen, auf der sein Ergebnis erlaubt ist (z.B. eingerückt in `sealed`). Vorlagen rufen keine
  Vorlagen auf. Eine Vorlage ist Text der Beschreibung, nicht Java; sie benutzt dieselbe Platzhalter-Schreibweise
  wie Muster, kennt aber nur `{{Parameter}}`.

## 6. Muster

### 6.1 Schreibweise (Mustache-Teilmenge)

| Form | Wirkung |
|---|---|
| `{{x}}` | Wert `x`, ohne jede Maskierung |
| `{{#x}}…{{/x}}` | Liste: der Teil je Element, mit dem Element als innerstem Kontext. Wahrheitswert *wahr* oder vorhandener Wert: der Teil einmal (bei einem Objekt mit ihm als Kontext). *falsch*, leere Liste, fehlender Wert (`null`): nichts |
| `{{^x}}…{{/x}}` | der Teil einmal, genau dann, wenn `{{#x}}` nichts ergäbe |
| `{{.}}` | das aktuelle Element (für Listen von Texten) |
| `{{> <Name>}}` | das Muster `<Name>` im aktuellen Kontext; `{{> körper}}` und `{{> methoden}}` siehe 6.3 |
| `{{=<a> <b>=}}` | neue Begrenzer ab hier bis zum Ende des Musters (V4; nur wo Java selbst `{{` enthält) |

- **Strenge Namen:** Ein Name wird vom innersten Kontext nach außen gesucht. Gibt es ihn in keinem Kontext, ist
  das ein Fehler (Mustache selbst setzt dann leeren Text ein). Ein Wert darf `null` sein.
- **Eigenständige Zeilen:** Eine Zeile, die außer Leerzeichen nur einen Tag `{{#…}}`, `{{^…}}`, `{{/…}}`,
  `{{> …}}` oder `{{=…=}}` enthält, verschwindet samt Zeilenende. Bei `{{> …}}` wird die Einrückung dieser Zeile
  vor jede Zeile des eingesetzten Musters gesetzt (so entstehen verschachtelte Typen eingerückt). Das ist die
  Regel der Mustache-Spezifikation.
- Kommentare (`{{! …}}`), punktierte Namen (`a.b`) und `{{{x}}}` gibt es nicht; sie sind Fehler.

### 6.2 Kopf eines Musters

`muster <Name> [importiert <Typ>…]` … `ende`. Der Text dazwischen ist das Muster, wörtlich, ohne Einrückung der
Beschreibung abzuziehen. Kein Text in einem Muster wird ausgelegt: Was nicht als Java dasteht, entsteht nicht
(Entscheidung 1).

### 6.3 Rumpf

- `{{> körper}}`: die Muster hinter `:` der Deklaration in ihrer Reihenfolge. Der Generator entfernt leere
  Zeilen am Anfang und am Ende jedes einzelnen Ergebnisses und setzt zwischen zwei nicht leere Ergebnisse genau
  eine leere Zeile.
- `{{> methoden}}`: die `methode`-Blöcke, wörtlich, in ihrer Reihenfolge, getrennt durch je eine leere Zeile.
- Verschachtelte Typen stehen im Wert `typen` (7.1) und werden mit ihrem Rahmen eingesetzt.
- Leerzeilen **zwischen** Körper, verschachtelten Typen und Methoden setzt der Rahmen selbst, mit den
  Wahrheitswerten `hatKörper`, `hatTypen`, `hatMethoden` (7.1).

### 6.4 Rahmen

Das Schlüsselwort der Deklaration wählt den Rahmen: `klasse` → Muster `klasse`, `enum` → `enum`, `sealed` →
`sealed` für das Interface und `record` für jeden Record, `drucker` → `drucker`. Verschachtelte Typen benutzen
`klasse-innen` bzw. `enum-innen` (ohne Kopfzeile, Paket und Importe). Die Rahmen stehen in `common/muster.gen`
wie alle anderen Muster.

### 6.5 Muster in Stufe 2

| Muster | Inhalt |
|---|---|
| `klasse`, `klasse-innen`, `enum`, `enum-innen`, `sealed`, `record`, `drucker` | Rahmen (6.4) |
| `wert` | kompakter Konstruktor: `Objects.requireNonNull` für `pflicht`, Bereichsprüfung für `bereich`, `List.copyOf` für `liste` |
| `with` | je Feld `with<Name>(…)` |
| `builder` | `builder()` und verschachtelte Klasse `Builder` |
| `astknoten` | `children()` (7.4) |

Weitere Muster legt ein Bauender an, wenn er sie braucht; ein Muster, das neue Werte braucht, braucht Java im
Generator (V7).

## 7. Werte

Die Muster sehen nur diese Werte (V7). Die Namen sind deutsch wie die Muster.

### 7.1 Deklaration (`klasse`, `enum`, `sealed`, `record`)

| Wert | Inhalt |
|---|---|
| `datei` | Pfad der Beschreibung relativ zu `generatorFiles` |
| `paket` | Paketname |
| `importe` | Liste von Texten (5.5) |
| `klasse` | Name des Typs |
| `ist` | Liste von Texten (Typnamen, wie in der Beschreibung); `istText`: durch `, ` verbunden |
| `javadoc` | Liste der Javadoc-Zeilen samt Präfix (` * …` bzw. ` *`), ohne `/**` und ` */`; `null`, wenn es keinen mehrzeiligen Javadoc gibt |
| `javadocEinzeilig` | Text für `/** <Text> */`, oder `null`. Gesetzt bei `doc einzeilig` und bei der Kurzform, wenn nur die Kopfzeile Text hat (keine Feldtexte, keine `recherche`) |
| `einzeilig`, `umbruch`, `untereinander` | Wahrheitswerte aus `form` |
| `felder` | Liste der Felder (7.2), bei `record` mit den `gemeinsam`-Feldern zuerst |
| `alleNamen` | Feldnamen, durch `, ` verbunden |
| `komponenten` | `<Typ> <Name>` je Feld, durch `, ` verbunden |
| `hatKörper`, `hatTypen`, `hatMethoden` | wahr, wenn `{{> körper}}`, `typen` bzw. `{{> methoden}}` etwas ergeben |
| `leer` | wahr, wenn alle drei falsch sind |
| `hatJavadoc`, `hatImporte` | wahr, wenn `javadoc` bzw. `importe` nicht leer ist (eine Liste lässt sich in Mustache nicht einmalig auf "nicht leer" prüfen); `hatJavadoc` auch je Konstante |
| `typen` | verschachtelte Typen, je mit ihren eigenen Werten und `istEnum`/`istKlasse` |
| `konstanten` | (`enum`) Liste mit `name`, `doc` (einzeiliger Text oder `null`), `javadoc` (Zeilen wie oben oder `null`), `letzter` |

**Kurzform des Javadoc** (5.3), Zeilen in dieser Reihenfolge, ohne automatischen Umbruch:
1. der Text der Kopfzeile;
2. wenn `recherche`: eine leere Zeile, `<h2>Recherche</h2>`, eine leere Zeile, `<ul>`, je Link
   `  <li><a href="<URL>"><Titel></a>`, `</ul>`;
3. wenn mindestens ein Feld Text hat: eine leere Zeile, dann je Feld mit Text `@param <name> <Text>`, in
   Feldreihenfolge. Felder ohne Text bekommen kein `@param`.

Daraus werden die Zeilen von `javadoc` (mit Präfix). Eine Zeile über 120 Zeichen meldet `WARN` mit der Zeile der
Beschreibung; der Bauende kürzt dann den Text oder nimmt `doc`.
| `records` | (`sealed`) Liste der Namen; `recordsText`: durch `, ` verbunden; `permitsUmbruch`: wahr, wenn der Kopf des Interface mit `permits` über 120 Zeichen käme (dann steht `permits …` auf einer Folgezeile) |

**Ergänzungen aus der Umsetzung** (Entscheidungen des Bauenden, freigegeben mit Entscheidung 6):
- Ein Record in `sealed` hat kein `form`. Der Generator nimmt `einzeilig`, wenn der Kopf in 120 Zeichen passt,
  sonst `umbruch`, sonst `untereinander`.
- Ein verschachteltes `sealed` erweitert sein äußeres Interface und erbt dessen `gemeinsam`-Felder und Muster.
- Ein `klasse`, die über `ist` einen AST-Typ erweitert, ist selbst ein AST-Typ (7.4).
- Der Rahmen `drucker` bekommt `records`: je Record `name` und `felder` (je `name` und die Feldwerte aus 7.2), über
  alle genannten Interfaces und ihre verschachtelten Interfaces.

### 7.2 Feld

| Wert | Inhalt |
|---|---|
| `name`, `Name` | Name, und Name mit großem ersten Buchstaben |
| `typ` | Java-Typ (Kurzformen aufgelöst: `Path*` → `List<Path>`) |
| `elementTyp`, `einzeln` | bei Listen: Typ des Elements, und Name ohne End-`s` (endet der Name nicht auf `s`: Fehler, wenn ein Muster `einzeln` benutzt) |
| `liste` | wahr bei `*` |
| `pflicht` | wahr bei einem Objekttyp, der keine Liste ist und nicht `?` hat (V10) |
| `bereich` | `null` oder Objekt mit `min`, `max` (je `null`, wenn offen) |
| `standard` | Standardwert als Java, `null` ohne; ein Enum-Standardwert wird zu `<Typ>.<WERT>` (V10) |
| `doc` | Javadoc-Text des Felds (HTML-maskiert, 7.3) oder `null` |
| `letzter` | wahr beim letzten Feld |

### 7.3 Maskieren

Text aus `"…"` wird für Javadoc maskiert: `&` → `&amp;`, `<` → `&lt;`, `>` → `&gt;` (V9). Text aus `doc`-Blöcken
und alle anderen Werte werden nie maskiert.

### 7.4 AST

- Ein Typ ist ein *AST-Typ*, wenn er direkt oder über sein versiegeltes Interface den mit `wurzel` markierten Typ
  erweitert (in `typen.gen`: `typ AstNode org.example.compiler.frontend.AstNode wurzel`).
- Wert `kinder` (je Record): die Namen der Felder, deren Typ ein AST-Typ oder eine Liste von AST-Typen ist, in
  Feldreihenfolge, durch `, ` verbunden.
- Muster `astknoten` erzeugt
  `public List<? extends AstNode> children() { return AstNodes.children({{kinder}}); }` (mit `@Override`, im
  Code-Stil). `AstNodes.children(Object...)` ist eine **von Hand** geschriebene Hilfsmethode im Paket
  `frontend`: Sie übernimmt AST-Knoten, rollt Listen aus und überspringt `null`. Logik steht nicht in erzeugten
  Dateien (Analyse 4.6).

## 8. Ausgabe

### 8.1 Erzeugte Dateien

- Pfad: `src/main/java/<Paket mit / statt .>/<Typ>.java`.
- Erste Zeile, genau: `// ERZEUGT aus <datei> – nicht von Hand ändern.` Danach folgt der Text des Rahmens.
- UTF-8 ohne BOM. Der Generator erzeugt Text mit `\n`; die Datei endet so, wie der Rahmen endet.
- **Zeilenenden** wie Entwurf 1, 4.6: Eine vorhandene Datei behält ihr Zeilenende (`\r\n`, wenn ihre erste Zeile
  so endet, sonst `\n`); eine neue Datei bekommt `\n`. **Jeder Vergleich** (Schreiben nur bei Änderung, `--check`,
  `--übernehme`) zählt auf beiden Seiten `\r\n` als `\n`. So meldet `--check` unter Windows mit
  `core.autocrlf=true` keine Abweichung, die nur aus Zeilenenden besteht.
- **Identität mit dem Original (Entscheidung 3 bis 5):** Für jedes Original aus Abschnitt 10 gilt: erzeugte Datei
  = Kopfzeile + `\n` + Original, verglichen wie eben und **ohne leere Zeilen** (Zeilen ohne Zeichen oder nur aus
  Leerraum zählen auf beiden Seiten nicht). Jede andere Zeile muss Zeichen für Zeichen gleich sein, auch
  Leerzeichen innerhalb und am Ende einer Zeile. Diese Ausnahme gilt nur für `--übernehme`; `--check` vergleicht
  erzeugte Dateien vollständig.

### 8.2 Befehl `ippgen java`

`ippgen java [--root <Ordner>] [--check] [--dry-run] [--übernehme]`

- Liest alle Beschreibungen unter `<root>/src/main/resources/generatorFiles/` (ohne `index.gen`), erzeugt alle
  Java-Dateien und `index.gen`.
- Schreibt nur Dateien, deren Inhalt sich ändert. Löscht erzeugte Dateien (mit Kopfzeile), die keine Deklaration
  mehr erzeugt.
- **Schutz:** Eine vorhandene Datei **ohne** Kopfzeile überschreibt `ippgen` nie, außer mit `--übernehme`, und
  dann nur, wenn sie dem Erzeugten ohne Kopfzeile gleicht (8.1, leere Zeilen zählen nicht). Sonst meldet es die
  erste abweichende Zeile.
  Damit ist die Identitätsprüfung Teil jeder Umstellung.
- `--check`: schreibt nichts; meldet jede Datei, die anders wäre, fehlte oder verwaist ist. Exit-Code 1, wenn es
  eine gibt.
- `--dry-run`: wie ein normaler Lauf, schreibt aber nichts.
- Alles oder nichts: Ein Fehler in irgendeiner Beschreibung → keine Datei wird geschrieben (Entwurf 1, 4.5).

### 8.3 Rückmeldung

Eine Zeile je geänderter, neuer, gelöschter oder abweichender Datei, nie Dateiinhalt:

| Zeile | Bedeutung |
|---|---|
| `neu  <Pfad>` / `geändert  <Pfad>` / `gelöscht  <Pfad>` / `übernommen  <Pfad>` | geschrieben |
| `ABWEICHUNG  <Pfad>  Z. <n>` | `--check` oder `--übernehme`: erste abweichende Zeile |
| `FEHL  <Beschreibung>:<Zeile>  <Grund>` | Fehler in einer Beschreibung |
| `geschrieben: <d> Dateien` / `geprüft: <d> Dateien, keine Abweichung` / `nichts geschrieben: <f> Fehler` | Schluss |

Unveränderte Dateien erscheinen nicht. Exit-Codes wie Entwurf 1: 0, 1 (Abweichung oder Fehler in einer
Beschreibung), 2 (Argumente).

## 9. AST-Werkzeuge

### 9.1 Printer

`drucker AstPrinter : <Interface>…` erzeugt eine Klasse mit `static String print(AstNode node)`, die einen Knoten
in Klammerform schreibt: `(<Record> <Feld> <Feld> …)` ohne die `gemeinsam`-Felder. Je Feld:
- AST-Typ: rekursiv; Liste: `[` Elemente durch ein Leerzeichen getrennt `]`; `null`: `-`;
- `String`: als Java-Zeichenkettenliteral (mit `"` und Escapes), damit Leerzeichen eindeutig bleiben;
- alles andere: `String.valueOf(…)`.

Beispiel: `(Binary ADD (Name "a") (Binary MUL (Name "b") (Name "c")))`. Parser-Tests werden damit eine Zeile
(Analyse 4.2).

### 9.2 `ippgen cases`

`ippgen cases [--root <Ordner>] <Java-Datei>` (Entwurf 1, Abschnitt 8): Für jede Zeile `// ippgen:cases <Interface>`
in der Datei fügt es direkt nach dieser Zeile für jeden Typ in `permits` von `<Interface>` (aus den
Beschreibungen, Reihenfolge der Beschreibung), für den im selben `switch` noch keine Zeile mit `case <Typ> ` oder
`case <Typ>(` steht, die Zeile `case <Typ> x -> throw new UnsupportedOperationException("TODO <Typ>");` ein, mit
der Einrückung der Markenzeile. Rückmeldung je Datei: `ok  <Datei>  <k> Fälle ergänzt`. Die Datei ist von Hand
geschrieben; `cases` ändert nur diese Zeilen.

## 10. Umfang: welche Typen eine Beschreibung bekommen

Kriterium (Entscheidung 3): Eine Beschreibung lohnt sich, wenn sich Aufbau wiederholt und nicht eigener Text oder
Logik den Hauptteil ausmacht, oder wenn sie mehrere Dateien eines Pakets zu einer zusammenfasst.

| Original | Beschreibung | Hinweis |
|---|---|---|
| `common/SourceSpan`, `Diagnostic` (mit `Severity`), `EmitKind`, `OptimizationLevel`, `FileSource`, `TargetTriple` | `common/common.gen` | `FileSource` und `TargetTriple` mit `methode`-Blöcken (siehe Ende des Abschnitts) |
| `driver/CompilationResult`, `CompilerInvocation` | `driver/driver.gen` | |
| `frontend/ipp/IppToken` | `frontend/ipp/ipp.gen` | |
| `frontend/ipp/ast/Program` | `frontend/ipp/ast/program.gen` | `children()` als `methode` (der vorhandene `TODO`-Wurf bleibt bis M3) |
| `backend/MachineModule` | `backend/backend.gen` | |
| `ir/Linkage` | `ir/ir.gen` | |
| `object/ObjectFormat`, `SectionKind` | `object/object.gen` | |
| AST ab M3 | `frontend/ipp/ast/<interface>.gen` | entsteht mit M3 |

**Keine Beschreibung:** `ir/Opcode` (fast nur Javadoc je Konstante), `IppTokenKind` (Lexer-Aufbau des Besitzers,
Entwurf 6.2, mit Logik), alle Klassen mit Verhalten, und verschachtelte Typen in solchen Klassen (z.B. in
`IrType`, `Register`, `Symbol`): Eine Beschreibung erzeugt immer eine ganze Datei.

**Hinweis des Bauenden:** `FileSource` und `TargetTriple` bestehen überwiegend aus Methoden. Ihre Beschreibung
spart kaum Text; sie stehen in der Tabelle, weil der Besitzer die Tabelle so freigegeben hat. `FileSource` bekommt
beim Umstellen die Leerzeilen des Standard-Rahmens (Entscheidung 5), sein Javadoc fehlt weiter wie im Original.

## 11. Folgen für Regeln und Werkzeuge

1. **Erzeugtes Java nicht lesen (V1):** Regel im Auszug der Regeln und im Skill (lokal): Eine Datei, deren erste
   Zeile mit `// ERZEUGT aus` beginnt, liest man nicht; man liest die genannte Beschreibung bzw. die Zeile in
   `index.gen`. Ändern nur über die Beschreibung und `ippgen java`.
2. **Prüfer (V2):** `m0check` ruft `ippgen java --check` auf (eine Zeile `OK`/`FAIL generated java`) und lässt
   erzeugte Dateien aus `review-*.diff` heraus. Prüfer prüfen die Beschreibungen und Muster.
3. **JUnit:** Ein Test im Teilprojekt `generator` führt `ippgen java --check` auf dem Repository aus. Damit prüft
   auch die CI, dass kein erzeugtes Java von Hand geändert wurde und keines veraltet ist.
4. **DevTools (lokal):** Das Modul `ippgen` bekommt die Werkzeuge `ippgen_java(worktree, check, dryRun)` und
   `ippgen_cases(worktree, datei)`.
5. **CLAUDE.md** (Abschnitt 2.4): erzeugte Dateien ändert niemand von Hand (Punkt 1, zweiter Satz) und Punkt 3;
   Prüfer dürfen `ippgen java --check` aufrufen, es schreibt nichts. Die Leseregel aus Punkt 1 ("nicht lesen") ist
   eine Sparregel und bleibt lokal (Besitzer: "die sparregeln sind eine Lokale angelegenheit.").
6. **Adresse `@ gen` in Änderungslisten** (angekündigt in Entwurf 1, Abschnitt 8): `@ gen <Pfad> <Name>` wählt
   in der Beschreibung `<Pfad>` (relativ zu `generatorFiles`) die Zeile, deren erstes Wort ein Schlüsselwort aus
   5.2 bis 5.4 und deren zweites Wort `<Name>` ist (bei `vorlage` zählt vom zweiten Wort der Teil vor `(`, z.B.
   `knoten` in `vorlage knoten(Name, …)`), samt allen folgenden Zeilen mit größerer Einrückung bzw. bis
   zum zugehörigen `ende`. Die Zeile darf eingerückt sein (Record in `sealed`: erstes Wort ist dort der Name;
   `@ gen <Pfad> <Interface>.<Record>`). Kein oder mehr als ein Treffer: `FEHL` wie bei den anderen Adressen.
   Bereichsregeln, Rückmeldung und Aktionen wie Entwurf 1, 4.3 bis 4.10.
   **Aufrufe von Vorlagen:** Ein Treffer ist auch eine Zeile, deren erstes Wort der Name einer Vorlage ist, die in
   `<Pfad>` gilt (dort definiert oder über `use` geladen), wenn die erste Zeile ihres Ergebnisses (5.6), mit der
   Einrückung der Aufrufzeile, nach der Regel oben ein Treffer für `<Name>` wäre. Der Bereich ist dann die
   Aufrufzeile allein. Beispiel: In `sealed Statement` trifft `@ gen ast/statements.gen Statement.IfStmt` die
   eingerückte Zeile `knoten IfStmt Statement bedingung:Expression …`. Lässt sich eine Vorlage nicht einsetzen
   (Fehler in der Beschreibung), zählt ihre Aufrufzeile nicht als Treffer.

## 12. Tests

- **Mustache:** jede Form aus 6.1, eigenständige Zeilen, Einrückung bei `{{> …}}`, strenge Namen (Fehler),
  Begrenzer-Wechsel; Fälle angelehnt an die Mustache-Spezifikation.
- **Sprache:** je Fehlerfall aus Abschnitt 5 ein Test mit erwarteter Zeile `FEHL <Beschreibung>:<Zeile> …`.
- **Rahmen und Muster:** Beschreibungen in `generator/src/test/resources/` mit erwarteten Java-Dateien.
- **Kompilieren:** Ein Test kompiliert erzeugte AST-Beispiele (5 Knoten mit Liste, `?` und verschachteltem
  `sealed`) zusammen mit Stubs für `AstNode`, `AstNodes` und `SourceSpan` über `javax.tools` (JDK).
- **Identität (Entscheidung 3):** Jede Umstellung aus Abschnitt 10 geschieht mit `--übernehme`; danach hält der
  JUnit-Test aus 11.3 sie dauerhaft fest. Zusätzlich Tests, dass `--übernehme` bei einer abweichenden Zeile
  nichts schreibt und `ABWEICHUNG … Z. <n>` meldet, und dass es eine Datei übernimmt, die nur in leeren Zeilen
  abweicht.
- **`ippgen cases`:** Marke mit fehlenden, vorhandenen und Record-Muster-Fällen (`case Binary(var a, var b)`).

## 13. Dem Bauenden überlassen

- Der genaue Text der Rahmen und Muster, solange alle Originale identisch herauskommen (8.1) und Entwurf 9
  (Code-Stil) gilt.
- Aufteilung des Generator-Codes in Klassen; die Mustache-Umsetzung bleibt eine eigene Klasse ohne Wissen über
  Java.
- Reihenfolge der Arbeit: zuerst Mustache und Sprache, dann `klasse`/`enum` mit den Originalen, dann `sealed`,
  `astknoten`, `drucker`, `cases`.

## 14. Nicht in Stufe 2

COFF/PE, x86-64 und IR aus Tabellen (Stufe 3), HTML (Stufe 4), weitere Zielsprachen, normale Klassen und
Schnittstellen als Rahmen, Enum-Konstanten mit Argumenten.
