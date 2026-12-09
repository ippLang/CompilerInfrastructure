# Generatoren – Entwurf Stufe 2c: was `beschreibe` noch nicht beschreiben kann

> **Art:** Entwurf für eine Erweiterung von `ippgen`. Legt **kein Sprachverhalten** von i++ fest; ändert weder
> Spec, Tests des Compilers noch eine Datei unter `src/main/java/`. **Stand:** 21.11.2026, Branch `ipp-gen`.
> **Baut auf:** *Stufe 2*, *Stufe 2b*, *Beschreibe* (`docs/superpowers/specs/2026-11-20-generatoren-stufe2-design.md`,
> `…-stufe2b-design.md`, `2026-11-21-generatoren-beschreibe-design.md`); Begriffe wie dort. *Stufe 2b 4* meint
> Abschnitt 4 von Stufe 2b, eine Zahl allein einen Abschnitt dieses Entwurfs. Alles dort gilt weiter, soweit hier
> nichts anderes steht. In Beispielen steht `…` für weggelassenen Text, `⇥` für einen Tabulator.

## 1. Ziel und Entscheidungen des Besitzers

`beschreibe` meldete 12 von 60 Dateien als `NICHT BESCHREIBBAR`. Entscheidung des Besitzers vom 21.11.2026: Der
Generator wird für alle 12 erweitert; leere Zeilen (`NUR FORMAT`) und die Reihenfolge der Importe gehören nicht
dazu. Die Antworten des Besitzers auf die Fragen F1 bis F3 stehen in 12. Erzeugte Dateien bleiben Byte für Byte
gleich (`ippgen java --check` ohne Abweichung), weil jeder neue Wert ohne die neuen Zeilen falsch, leer oder `null`
ist und keine vorhandene Beschreibung eine `schnittstelle` enthält (9).

## 2. Umfang

| Fall | Dateien (unter `src/main/java/org/example/`) | Erweiterung |
|---|---|---|
| 1 | `compiler/backend/MachineOperand.java`, `…/Register.java`, `…/ir/IrType.java` | `versiegelt`, `klasse` innen (3) |
| 2 | `compiler/middleend/Pass.java` (Rumpf nicht leer) | `versiegelt`, `erlaubt` (3) |
| 3 | `compiler/middleend/ModulePass.java` | `nicht-versiegelt` (3) |
| 4 | `compiler/frontend/TokenFactory.java` | Annotationszeile (4), Tabulator (8) |
| 5 | `compiler/frontend/ipp/IppTokenKind.java`, `…/ir/Opcode.java` | wörtlicher Kommentar (5), `ohne-konstruktor` (6) |
| 6 | `compiler/driver/package-info.java`, `compiler/frontend/ipp/package-info.java` | `paketinfo` (7) |
| 7 | `Main.java` (`//TIP`-Zeilen vor der Klasse) | wörtlicher Kommentar (5) |
| 8 | `compiler/common/ListDiagnosticReporter.java` | Tabulator (8) |

## 3. Versiegelte Typen (Fälle 1 bis 3, Entscheidung F1)

Neue Teile der Kopfzeile von `schnittstelle` und `objekt` (Stufe 2b 3, 4), in beliebiger Reihenfolge, je höchstens
einmal: `versiegelt` → `sealed`, `nicht-versiegelt` → `non-sealed`, `erlaubt <Typ>[, <Typ>]…` → `permits <Typ>, …`.
- Köpfe: `public [sealed |non-sealed ]interface <Name>[<Typparameter>][ extends <ist…>][ permits <erlaubt…>] {`;
  `public [static ][abstract |final ][sealed |non-sealed ]class <Name>[<Typparameter>][ extends <erbt>]` gefolgt von
  `[ implements <ist…>][ permits <erlaubt…>] {`. `permits …` steht immer auf der Kopfzeile, nie umbrochen.
- Die Listen hinter `ist` und `erlaubt` enden vor dem nächsten der Wörter `abstrakt`, `final`, `erbt`, `ist`,
  `erlaubt`, `versiegelt`, `nicht-versiegelt`, `ohne-konstruktor` (6), vor einem Wort, das mit `:` beginnt, und vor
  einem Wort in `"…"`. Typen hinter `erlaubt` gelten wie Typen hinter `ist` (bekannt sein, Importe, Stufe 2 5.5).
- Fehler mit Zeile der Kopfzeile: `versiegelt` und `nicht-versiegelt` zusammen; `erlaubt` ohne `versiegelt`;
  `erlaubt` ohne Typ; bei `objekt` `final` zusammen mit `versiegelt` oder `nicht-versiegelt`. Gegenbeispiel:
  `schnittstelle Pass erlaubt ModulePass` ist ein Fehler, nie `public interface Pass permits ModulePass {`.
- `versiegelt` ohne `erlaubt` ist gültig (Java nimmt dann die Untertypen derselben Datei). Die Deklaration `sealed`
  (Stufe 2 5.4, Records in eigenen Dateien) bleibt unverändert.
- **Verschachtelte Typen in einer `schnittstelle`** (jeder Art, nicht nur bei `versiegelt`): Der Rahmen schreibt vor
  ihnen weder `public` noch `static` (Java setzt beides dort von selbst), also `record <Name>(…)…`, `enum <Name> …`,
  `[abstract |final ][sealed |non-sealed ]class <Name> …`, `interface <Name> …`. Alles andere bleibt wie in Stufe 2
  5.3 und Stufe 2b: `ist` → `implements` (bei Records nie automatisch, also immer angeben), Javadoc über `doc`
  oder `"…"`, ein Record ohne Rumpf endet auf ` {}`, je eine leere Zeile zwischen Konstanten und Typen und zwischen
  zwei Typen (Stufe 2b 4). Außerhalb einer `schnittstelle` bleiben `public` und `static` wie bisher.

Beispiele: `schnittstelle Pass versiegelt erlaubt ModulePass, FunctionPass` ergibt
`public sealed interface Pass permits ModulePass, FunctionPass {`; `schnittstelle ModulePass nicht-versiegelt ist
Pass` ergibt `public non-sealed interface ModulePass extends Pass {`. Aus `MachineOperand.java` (ohne `doc`-Block
des Interface und ohne die übrigen vier Records) die Beschreibung:

```
schnittstelle MachineOperand versiegelt
  klasse RegisterOperand ist MachineOperand
    doc
    Ein Register: {@code eax} in {@code add eax, 5}.

    @param isDef {@code true}, wenn der Befehl das Register schreibt (Ziel), {@code false}, wenn er es nur
        liest. Der {@link RegisterAllocator} braucht diese Information, um zu wissen, wie lange ein Wert
        lebt.
    ende
    register:Register
    isDef:boolean
  klasse Immediate ist MachineOperand
    doc einzeilig
    Eine Konstante im Befehl selbst ("immediate"): {@code 5} in {@code add eax, 5}.
    ende
    value:long
```

und das Java (das Original hat zusätzlich eine leere Zeile nach `{`, also `NUR FORMAT`):

```java
public sealed interface MachineOperand {
  /**
   * Ein Register: {@code eax} in {@code add eax, 5}.
   *
   * @param isDef {@code true}, wenn der Befehl das Register schreibt (Ziel), {@code false}, wenn er es nur
   *     liest. Der {@link RegisterAllocator} braucht diese Information, um zu wissen, wie lange ein Wert
   *     lebt.
   */
  record RegisterOperand(Register register, boolean isDef) implements MachineOperand {}

  /** Eine Konstante im Befehl selbst ("immediate"): {@code 5} in {@code add eax, 5}. */
  record Immediate(long value) implements MachineOperand {}
```

In `IrType.java` werden so auch die Konstanten strukturell, z.B.
`konstante I1:IntegerType = new IntegerType(1) "Wahrheitswert (Ergebnis von Vergleichen)."`, weil
`IntegerType` nun ein verschachtelter Typ der Beschreibung und damit bekannt ist. Ein Record mit Methoden ist eine
`klasse` mit `methode`-Block; einer, den `beschreibe` nicht strukturell beschreiben kann, beginnt den wörtlichen
Rest (Beschreibe 5.2, 10).

## 4. Annotationszeile (Fall 4)

- Eine Zeile im Rumpf von `klasse`, `enum`, `objekt`, `schnittstelle` (auch verschachtelt) und `paketinfo` (7),
  eine Stufe tiefer als die Kopfzeile, deren Text nach der Einrückung mit `@` beginnt, ist eine **Annotationszeile**,
  vor jeder anderen Unterscheidung (z.B. Feld oder Konstante, Stufe 2b 5). Ihr Text (ohne Einrückung und Leerzeichen
  am Ende) steht unverändert auf einer eigenen Zeile unter dem Javadoc und direkt über der Kopfzeile des Typs, mit
  deren Einrückung; mehrere in ihrer Reihenfolge.
- Fehler mit ihrer Zeile: hinter `@` kein Buchstabe (`Annotation ohne Namen`); eine Annotationszeile in `sealed`,
  einem Record von `sealed` oder `drucker` (`Annotation hier nicht erlaubt`).

Beispiel: `schnittstelle TokenFactory<T extends Token>` mit der Zeile `  @FunctionalInterface` darunter ergibt
`@FunctionalInterface` und darunter `public interface TokenFactory<T extends Token> {`. Das Original schreibt
`TokenFactory <T` (Leerzeichen): `NUR FORMAT`.

## 5. Wörtlicher Kommentar (Fälle 5 und 7, Entscheidung F2)

- **Form:** Eine Zeile außerhalb wörtlicher Blöcke (`muster`, `doc`, `methode`), deren Text nach der Einrückung mit
  `//` oder `/*` beginnt, beginnt einen **wörtlichen Kommentar**. Mit `//` ist er genau diese Zeile. Mit `/*` (auch
  `/**`) reicht er bis einschließlich der ersten Zeile, die `*/` enthält (das kann die erste sein); dahinter darf
  auf dieser Zeile nur Leerraum stehen. Seine Zeilen legt der Generator nicht aus (kein `#`, kein `ende`, keine
  Vorlage, keine Tabulator-Meldung).
- **Text:** Von jeder Zeile wird die Einrückung der ersten Zeile abgezogen, Leerzeichen am Ende fallen weg; der
  Rest steht unverändert im Java, mit der Einrückung der Stelle (Liste unten) davor. Eine leere Zeile bleibt leer.
- **Gruppe und Anker:** Aufeinanderfolgende Kommentare derselben Stufe (dazwischen nur leere und `#`-Zeilen) bilden
  eine Gruppe. Ihr **Anker** ist die nächste Zeile derselben Stufe im selben Rumpf bzw. auf oberster Ebene, die weder
  leer, noch `#`-Zeile, noch Kommentar ist; tiefer eingerückte Zeilen (z.B. der `doc` einer Konstante) zählen nicht.

Stelle im Java je Anker (in Klammern die Einrückung, die davor kommt):
- **Oberste Ebene, Anker Deklaration** `klasse`, `enum`, `objekt`, `schnittstelle` oder `paketinfo`: vor Javadoc und
  Annotationen ihres Typs, nach `package` und den Importen samt deren leerer Zeile (0).
- **Oberste Ebene, Anker `paket`:** in der Datei jeder folgenden Deklaration bis zum nächsten `paket`, zwischen
  Kopfzeile und `package` (0).
- **Oberste Ebene, Anker jede andere Zeile** (`use`, `typ`, `muster`, …) **oder Dateiende:** hinter der `}` der
  vorigen Deklaration der Beschreibung, in deren Datei; bei `paketinfo` hinter `package …;` (0).
- **Anker Feldzeile** (`objekt`, `enum`), **`konstante` oder Enum-Konstante:** vor dem Javadoc dieses Members, bei
  einer Konstante also hinter dem `,` der vorigen (Einrückung der Member).
- **Anker verschachtelte Deklaration:** vor Javadoc und Annotationen dieses Typs (seine Einrückung).
- **Anker `methode`:** vor der ersten Zeile des Blocks (Einrückung der Member).
- **Anker `import`** (auf jeder Stufe): direkt vor `import <Name>;` im Dateikopf, nach dem Sortieren (0); Gruppen
  am selben Import in ihrer Reihenfolge.
- **Kein Anker** (Ende des Rumpfs): direkt vor der `}` des Typs, nach allem anderen, ohne leere Zeile davor
  (Einrückung der Member).

- **Fehler** (Zeile des `/*` bzw. der ersten Zeile der Gruppe): `/*` ohne `*/` bis zum Dateiende (`Kommentar ohne
  Ende`); Text hinter `*/` (`Text hinter */`); eine Zeile mit weniger Einrückung als die erste (wie bei wörtlichen
  Blöcken, Stufe 2 5.1); Anker `doc`, `recherche`, Annotationszeile, Feldzeile einer `klasse` (Komponente eines
  Records), eine Zeile in `sealed`, `drucker` oder im Rumpf von `paketinfo`, auf oberster Ebene Anker `sealed` oder
  `drucker` oder als vorige Deklaration `sealed` oder `drucker` (`Kommentar hier nicht erlaubt`); auf oberster Ebene
  keine Deklaration, zu der die Gruppe gehören kann (`Kommentar ohne Typ`); Anker ein Import, der nicht im Dateikopf
  steht, z.B. aus `java.lang` (`Kommentar an weggefallenem Import`).
- **Klarstellung:** Stehen zwei Deklarationen hintereinander, gehört eine Gruppe dazwischen immer zur zweiten (vor
  ihren Typ). Gegenbeispiel: hinter die `}` der ersten kommt sie nie. `beschreibe` schreibt je Datei eine Deklaration.

Beispiel (`IppTokenKind.java`, Zeilen 86 bis 91; Original: leere Zeile vor `IDENT`, `IDENT(null), //identifier` auf
einer Zeile, also `NUR FORMAT`), links die Beschreibung, rechts das Java:

```
  QUESTION(null) "{@code ?} – …"                            QUESTION(null),
  // Für ">>", ">>=", ">>>" und ">>>=" gibt es …            // Für ">>", ">>=", ">>>" und ">>>=" gibt es …
  // einzeln, der Parser setzt sie zusammen (Spec 2.9).     // einzeln, der Parser setzt sie zusammen (Spec 2.9).
  IDENT(null)                                               IDENT(null),
  //identifier                                              //identifier
  INT_LITERAL(null)                                         INT_LITERAL(null),
```

Beispiel `/* … */`: die Zeilen `  /*`, `   * Terminatoren.`, `   */`, `  RET(true)` im Rumpf eines Enums ergeben im
Java dieselben vier Zeilen. Beispiel oberste Ebene (`Main.java`): `paket org.example`, leer, `//TIP To <b>Run</b>
code, …`, `// click the …`, `objekt Main` ergeben `package org.example;`, leer, die beiden Kommentarzeilen und
`public class Main {`, wie im Original; eine Zeile `// Ende` am Ende derselben Beschreibung stünde hinter `}`.

## 6. Enum: `ohne-konstruktor` (Fall 5)

- Neuer Teil der Kopfzeile eines `enum`. Der Rahmen erzeugt dann keinen Konstruktor (Stufe 2b 5, *Erzeugt* Punkt 3
  entfällt); Konstruktoren stehen wörtlich in `methode`. Rumpf: Konstanten, Felder, Getter, Methoden, getrennt durch
  je eine leere Zeile.
- Mit `ohne-konstruktor` dürfen Konstanten eines Enums mit Feldern ohne Argumente sein (`ADD` neben `RET(true)`);
  der Fehler *Konstante ohne Argumente in einem Enum mit Feldern* gilt nur ohne `ohne-konstruktor`.
- Fehler mit Zeile der Kopfzeile: `ohne-konstruktor` an einem Enum ohne Felder. Mehrzeiliger Javadoc an Konstanten
  mit Argumenten (`doc` eine Stufe tiefer, Stufe 2 5.4) geht schon heute.

Beispiel (`Opcode.java`): `enum Opcode ohne-konstruktor`, darunter u.a. `RET(true)`, `ADD`, `CALL` (je mit
`doc`-Block), `terminator:boolean` und ein `methode`-Block mit `Opcode() {` … `}`, `Opcode(boolean terminator) {` …
`}` und `isTerminator()`, ergibt `  CALL;`, leer, `  private final boolean terminator;`, leer, `  Opcode() {`, …
(dieser Ausschnitt wie im Original).

## 7. `paketinfo` (Fall 6, Entscheidung F3)

`paketinfo ["<Javadoc>"]` auf oberster Ebene, ohne Namen; im Rumpf nur `doc … ende` und Annotationszeilen (4). Es
entsteht `src/main/java/<Paket mit />/package-info.java`: Kopfzeile (Stufe 2 8.1), Kommentare (5), Javadoc
(Kurzform oder `doc`, Stufe 2 5.3), Annotationen, `package <Paket>;` mit `\n`. `index.gen` bekommt eine Zeile wie
für einen Typ, mit dem Namen `<Paket>.package-info`, z.B. `org.example.compiler.driver.package-info
driver/driver.gen:<Zeile>` (zwei Leerzeichen vor dem Pfad, Stufe 2 4). Fehler: jede andere Zeile im Rumpf, jedes
andere Wort im Kopf (mit ihrer Zeile); ein zweites `paketinfo` für dasselbe Paket über alle Beschreibungen
(`paketinfo für <Paket> doppelt`).

Beispiel (`driver/package-info.java`): `paket org.example.compiler.driver`, leer, `paketinfo`, `  doc`,
`  Driver: der Teil, den der Benutzer aufruft. …`, …, `  ende` ergibt die Kopfzeile, `/**`, ` * Driver: der Teil,
den der Benutzer aufruft. …`, …, ` */`, `package org.example.compiler.driver;`, ohne Kopfzeile `GLEICH`.

## 8. Tabulator im `methode`-Block (Fälle 4 und 8)

Klarstellung zu Stufe 2 5.1, keine Änderung des Generators: In wörtlichen Blöcken wird nur die Einrückung der
öffnenden Zeile (Leerzeichen) abgezogen; ein Tabulator danach ist Inhalt und steht im Java hinter der Einrückung des
Rahmens; eine Blockzeile, die mit einem Tabulator statt dieser Einrückung beginnt, bleibt ein Fehler. Beispiel
(`ListDiagnosticReporter.java`, Zeile 14): Blockzeile `  ⇥public void  report(…) {` ergibt
`  ⇥public void  report(…) {`; gegen das Original `⇥public void  report(…) {` ist das `NUR FORMAT`.

## 9. Werte und Rahmen

- **Neue Werte** in jeder Map einer Deklaration außer `drucker` (Stufe 2b 6.2, *Alle Werte in jeder Map*):
  `versiegelt`, `nichtVersiegelt`, `ohneKonstruktor`, `inSchnittstelle` (wahr bei einem Typ direkt in einer
  `schnittstelle`; sonst falsch); `erlaubt` (Liste); `erlaubtText` (durch `, ` verbunden, ohne `erlaubt` `null`);
  `annotationen` (4); `kommentareVorPaket`, `kommentareVorTyp`, `kommentareNachTyp`, `kommentareAmEnde` (5, je
  Liste der Kommentarzeilen ohne Einrückung der Stelle); `importListe` (je Import `name` und `kommentare`). Je Feld,
  `konstante` und Enum-Konstante: `kommentare`. Listen sonst leer. Kommentare vor einem `methode`-Block stellt der
  Generator dem Block voran. `leer` (Stufe 2b 6.2) ist zusätzlich falsch, wenn `kommentareAmEnde` nicht leer ist.
- **Rahmen** in `common/muster.gen`: `datei-kopf` (`kommentareVorPaket` vor `package`, Importe über `importListe`
  mit ihren `kommentare`); `klasse`, `enum`, `objekt`, `schnittstelle` (`kommentareNachTyp` am Ende); alle
  `*-innen` (`kommentareVorTyp` vor `{{> javadoc-typ}}`, `annotationen` danach, `kommentare` je Eintrag,
  `kommentareAmEnde` vor `}`); `record-kopf`, `enum-innen`, `objekt-kopf`, `schnittstelle-kopf` (`public ` und
  `static ` nur ohne `inSchnittstelle`; Siegel, `permits`; `ohneKonstruktor`); neu `paketinfo`.

## 10. Folgen für `beschreibe`

Geändert gegenüber Beschreibe 5 (alles andere bleibt):
- **Kopf (5.1):** `sealed interface` → `sealed` nur in der Form aus 5.5 Punkt 6 (dessen Gründe und `Typparameter an
  sealed interface` entfallen), sonst `schnittstelle`; `sealed`/`non-sealed` → `versiegelt`/`nicht-versiegelt`,
  `permits` → `erlaubt` (Namen aufgelöst wie `ist`, 5.4). Reihenfolge: `<Name>[<Typparameter>] [abstrakt|final]
  [versiegelt|nicht-versiegelt] [erbt …] [ist …] [erlaubt …]`, beim Enum `<Name> [ist …] [ohne-konstruktor]`. Nur
  am obersten Typ; verschachtelte Typen mit diesen Modifikatoren bleiben im wörtlichen Rest (5.2).
- **Verschachtelte Typen in einem Interface (5.2):** strukturell nur ohne jeden Modifikator (statt `public …`), z.B.
  `record Immediate(long value) implements MachineOperand {}` → `klasse Immediate ist MachineOperand` mit
  `value:long`; die übrigen Bedingungen von 5.2 gelten. Mit `public` oder `static` beginnt er den wörtlichen Rest.
- **Annotationen (5.5 Punkt 3):** je Annotation des obersten Typs eine Annotationszeile direkt nach dem `doc`-Block
  (ohne ihn nach der Kopfzeile); verschachtelte Typen mit Annotation bleiben im wörtlichen Rest (5.2).
  `Annotation am Typ` bleibt nur bei `@interface`, bei einer Annotation über mehrere Zeilen und bei einem Kommentar
  zwischen erster Annotation und Schlüsselwort. `Modifikator non-sealed` entfällt.
- **Kommentare (5.2 (b), 5.5 Punkte 5 und 7):** Jeder Kommentar außerhalb von Methoden und außerhalb des wörtlichen
  Rests wird ein wörtlicher Kommentar (5), Text aus dem Dateitext. Jede Zeile eines `/*`-Kommentars ab der zweiten
  muss mit der Java-Einrückung seiner Stelle beginnen; sie wird abgezogen, sonst `Kommentar Z. <n>`. Platz:
  vor `package` → oberste Ebene direkt vor `paket`; nach `package …;` oder einem Import bis zum nächsten Import →
  im Rumpf des obersten Typs direkt vor dessen `import`-Zeile (diese in der Reihenfolge des Originals); danach bis
  zum Javadoc bzw. ersten Wort des Typs → direkt vor der Deklaration; hinter der `}` des Typs → am Ende der
  Beschreibung; vor einem strukturellen Member, außer seinem Javadoc direkt davor → direkt vor seiner Zeile
  (Bedingung (b) erlaubt also Kommentare davor). Kommentare nach dem letzten strukturellen Member gehören zum
  wörtlichen Rest; gibt es keinen, kommen sie ohne Anker ans Ende des Rumpfs (so bekommt ein Enum ohne `;` keins).
  Ein `/** … */`, das nicht direkt vor seinem Member steht, ist ein Kommentar wie jeder andere.
- **Was bleibt:** `Kommentar Z. <n>` nur für Kommentare innerhalb von `package …;` oder eines Imports, im Kopf des
  obersten Typs (zwischen erstem Wort und `{`) und bei nicht verschiebbaren `/*`-Zeilen (oben);
  `Enum: Kommentar Z. <n>` nur innerhalb einer Konstante (Name bis Ende der Argumente) oder zwischen der letzten
  Konstante und ihrem `;`. `Enum: Argumente gemischt` und `Enum: Konstruktoren` entfallen.
- **`ohne-konstruktor` (5.5 Punkt 7):** Hat mindestens eine Konstante Argumente, wird es geschrieben, wenn andere
  keine haben oder wenn es nicht genau einen Konstruktor gibt, vor dem seit dem vorigen Member nur Leerraum steht und
  dessen Token (Vergleich nach Token, 6) gleich denen des Rahmen-Konstruktors sind. Dann wird kein Konstruktor
  übersprungen; jeder steht im wörtlichen Rest.
- **package-info (5.5 Punkt 1):** beschreibbar, wenn die Datei nur aus Javadoc (Form 5.1, darf fehlen), einzeiligen
  Annotationen, Kommentaren und `package …;` besteht: `paket`, leer, `paketinfo`, `doc`-Block, Annotationszeilen;
  Unterordner `<nnn>-package-info`, verglichen wird `src/main/java/<Paket>/package-info.java`; 5.5 Punkt 2 gilt
  nicht. Sonst bleibt `package-info`.
- **Tabulator (5.5 Punkt 8):** Beginnt eine Zeile des wörtlichen Rests nicht mit der Einrückung der Member und hat
  ihr Leerraum am Anfang einen Tabulator, wird nichts abgezogen; davor kommt die Einrückung des Blocks (8). Ohne
  Tabulator bleibt `Einrückung Z. <n>` (z.B. Textblock ganz links).
- **Bekannte Typen (5.4):** Ein in der Datei deklarierter Name zählt nur als bekannt, wenn er der oberste Typ ist
  oder ein verschachtelter Typ, der strukturell beschrieben werden kann (Modifikatoren wie der Rahmen, 5.2). Ein
  Member, dessen strukturelle Typstelle einen anderen in der Datei deklarierten Namen enthält, ist nicht strukturell
  (Bedingung (a)). Beispiel: Ein Feld `private final List<Incoming> incoming;` in einem `objekt`, in dem
  `record Incoming(…) {}` ohne `public` steht, beginnt den wörtlichen Rest.

## 11. Tests

- **Generator** (`generator/src/test/resources/stufe2c/`, erwartetes Java über `javax.tools` kompiliert wie Stufe 2
  12): je Erweiterung ein JUnit-Fall nach den Beispielen aus 3 bis 8, dazu `objekt abstrakt versiegelt`, eine
  `schnittstelle` mit verschachteltem `klasse`, `enum`, `objekt` und `schnittstelle` (ohne `public`/`static`) und
  wörtliche Kommentare an jeder Stelle der Liste in 5, je einmal mit `//` und mehrzeilig mit `/* … */`. Je Fehler
  aus 3 bis 7 ein Fall `FEHL <Beschreibung>:<Zeile> …`.
- **`BeschreibeCommandTest`:** Die Fälle `NICHT BESCHREIBBAR` für `package-info.java`, Annotation am Typ und
  `sealed: Records in der Datei` erwarten jetzt `GLEICH` bzw. `NUR FORMAT`; neu `NUR FORMAT` bzw. `GLEICH` für
  Kommentare zwischen Importen, nach der `}` und `/* … */` zwischen Enum-Konstanten. Neu `NICHT BESCHREIBBAR`:
  `module-info.java`, Kommentar zwischen letzter Konstante und `;` (`Enum: Kommentar Z. <n>`), Annotation über zwei
  Zeilen.
- **Lauf** über dieselben 60 Dateien (Beschreibe 8). Erwartet: keine der 12 Dateien `NICHT BESCHREIBBAR`;
  `IppTokenKind.java` voraussichtlich `ABWEICHUNG` wegen der Reihenfolge seiner Importe (nicht Teil dieser Stufe),
  die übrigen 11 `GLEICH` oder `NUR FORMAT`. Alle bisherigen Tests grün; `ippgen java --check` ohne Abweichung.

## 12. Entscheidungen des Besitzers (21.11.2026)

**F1 – Records im versiegelten Interface derselben Datei** (`MachineOperand`, `Register`, `IrType`): Option B.
Die Records werden strukturell als verschachtelte `klasse`-Zeilen beschrieben, z.B. `klasse Immediate ist
MachineOperand` mit dem Feld `value:long`; der Rahmen schreibt verschachtelte Typen einer `schnittstelle` ohne
`public` und `static` (3, 9, 10).

**F2 – Kommentare an jeder Stelle außerhalb von Methoden und wörtlichen Blöcken:** Option B. Eine Form, der
wörtliche Kommentar (`//` bzw. `/* … */`), deren Lage der Anker bestimmt (5, 10).

**F3 – `index.gen` für `package-info`:** Option A, eine Zeile, z.B.
`org.example.compiler.driver.package-info  driver/driver.gen:<Zeile>` (7).
