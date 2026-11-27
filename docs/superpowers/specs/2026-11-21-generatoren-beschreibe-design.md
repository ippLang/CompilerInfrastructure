# Generatoren – Entwurf: Prüfbefehl `ippgen beschreibe`

> **Art:** Entwurf für einen Prüfbefehl von `ippgen`. Legt **kein Sprachverhalten** von i++ fest; ändert weder
> Spec, Tests des Compilers noch eine Datei unter `src/`. **Stand:** 21.11.2026, Branch `ipp-gen` (auf
> `origin/ipp-reference`, `1b19581`). **Baut auf:** *Stufe 2* und *Stufe 2b*
> (`docs/superpowers/specs/2026-11-20-generatoren-stufe2-design.md`, `…-stufe2b-design.md`); Begriffe wie dort.
> Neu: *Eingabedatei* = eine vorhandene Java-Datei, die `beschreibe` prüft. *Member* = ein Eintrag im Rumpf eines
> Typs (Feld, Konstante, Methode, Konstruktor, Initialisierer, verschachtelter Typ) samt dem Text davor seit dem
> vorigen Member. *Wörtlicher Rest* = die Member eines Typs ab dem ersten, das nicht strukturell beschrieben wird.

## 1. Zweck und Grenzen

Auftrag des Besitzers (21.11.2026): ohne Prüfung von Hand feststellen, ob vorhandene Java-Dateien genau so, wie sie
sind, von `ippgen` erzeugt werden könnten; zuerst nur, *ob* es einen Unterschied gibt (Korrekturen später, nur dort).
`beschreibe` ist ein **Prüfwerkzeug**: Es schreibt nur in den Zielordner (`--ziel`), nie unter `--root` (also nie in
`src/` oder `generatorFiles/`), stellt nichts um, benutzt nie `--übernehme` und ändert keine Eingabedatei. Je
Eingabedatei: Java lesen (4), Beschreibung schreiben (5), Java daraus erzeugen und vergleichen (6), melden (7).

## 2. Aufruf

`ippgen beschreibe [--root <Ordner>] --ziel <Ordner> (--liste <Datei> | <Java-Datei>…)`

- `--root`: Projektordner, Standard `.`. Gelesen (nur lesend) werden die Eingabedateien und
  `<root>/src/main/resources/generatorFiles/common/muster.gen` und `typen.gen`.
- `--ziel`: Pflicht. Der Ordner existiert nicht oder ist leer und liegt nicht unter `--root` (verglichen nach
  `toRealPath`; bei einem neuen Ordner der seines nächsten vorhandenen Elternordners).
- `--liste <Datei>`: je Zeile ein Pfad relativ zu `--root`, Zeilenenden `\n` oder `\r\n`; leere Zeilen und Zeilen
  mit `#` am Anfang zählen nicht. Beispiel: `src/main/java/org/example/compiler/ir/Linkage.java`.
- `<Java-Datei>…`: Pfade relativ zum Arbeitsordner (wie `ippgen cases`). Mit `--liste` zusammen: Argumentfehler.
- Jeder Pfad ist eine vorhandene Datei unter `--root` mit Endung `.java`; ein doppelter Pfad zählt einmal.
- Jeder Verstoß gegen diesen Abschnitt: `ARGUMENTE  <Grund>`, Exit-Code 2, nichts geprüft, nichts geschrieben.

## 3. Ablage im Zielordner

Je Eingabedatei ein Unterordner `<ziel>/<nnn>-<Dateiname ohne .java>/` (`<nnn>` = Position in der Eingabe,
dreistellig ab `001`), aufgebaut wie ein Projekt: unter `src/main/resources/generatorFiles/` die Kopien
`common/muster.gen` und `common/typen.gen` (diese mit den neuen `typ`-Zeilen, 5.4) und die Beschreibung
`<Paket mit / statt .>/<Typ>.gen`; unter `src/main/java/` das erzeugte Java (6). So wird jede Eingabedatei für sich
erzeugt; ein Fehler betrifft nur sie. Der Zielordner bleibt stehen; ansehen muss man ihn nur bei `ABWEICHUNG`.

## 4. Java lesen

- Zuerst wird jedes `
` des Dateitexts zu `
`. Parser, Positionen, Zeilennummern und alle Prüfungen arbeiten
  auf diesem Text.
- Parser des JDK: `ToolProvider.getSystemJavaCompiler()`, `JavacTask.parse()` (Modul `jdk.compiler`, Pakete
  `com.sun.source.tree`/`.util`), ohne Typprüfung und Klassenpfad, keine neue Bibliothek.
- **Quelltext statt Baum:** Jeder Text, der in die Beschreibung geht (Typen, Startwerte, Argumente von
  Enum-Konstanten, Typparameter, wörtlicher Rest), wird über `Trees.getSourcePositions()` (Anfang und Ende eines
  Knotens) Zeichen für Zeichen aus dem Dateitext geschnitten.
- **Javadoc und Kommentare** liegen nicht im Baum, sondern im Text zwischen dem Ende des vorigen Knotens und dem
  Anfang des Members (sein erster Modifikator bzw. seine erste Annotation). Javadoc eines Members ist ein
  `/** … */` direkt davor (nur Leerraum dazwischen). `DocTrees` wird nicht benutzt; es formt den Text um.
- Eine erste Zeile, die mit `// ERZEUGT aus ` beginnt (Kopfzeile), bleibt im Text und zählt für die Zeilennummern
  mit; sie zählt nur nicht als Text vor `package` (5.5 Punkt 5).

## 5. Abbildung Java → Beschreibung

Die Beschreibung ist: `use common/muster.gen`, `use common/typen.gen`, `paket <Paket>`, eine Leerzeile, eine
Deklaration für den obersten Typ. `beschreibe` erkennt **keine Muster** des Rumpfs (`wert`, `with`, `builder`,
`konstruktor`, `zugriffe`, `astknoten`) und schreibt nie `get`/`set`; solche Methoden stehen wörtlich (wörtliches
Java gibt den Text mindestens so genau wieder wie ein Muster).

### 5.1 Art und Kopf

| Java | Beschreibung |
|---|---|
| `record` | `klasse`; Komponenten als Felder, Typ wörtlich, ohne Kurzformen (`functions:List<MachineFunction>`) |
| `enum` ohne Argumente an den Konstanten / mit Argumenten | `enum` (Stufe 2 5.4) / `enum` mit Feldern (Stufe 2b 5) |
| `sealed interface` | `sealed`, nur in der Form aus 5.5 Punkt 6 |
| `class` | `objekt` (Stufe 2b 3), dazu `abstrakt`/`final`, `erbt`, `ist`, Typparameter |
| `interface` | `schnittstelle` (Stufe 2b 4), dazu `ist`, Typparameter |

- `implements` (bei Interfaces `extends`) → `ist`; Typparameter wörtlich direkt am Namen
  (`objekt LexerState<T extends Token>`). Andere Modifikatoren als `abstract`, `final`, `sealed` werden nicht
  beschrieben (Ausnahmen: 5.5 Punkt 3); schreibt der Rahmen sie anders (z.B. fehlt im Original `public`), zeigt es
  der Vergleich.
- **Reihenfolge in der Deklaration:** `doc`-Block, strukturelle Member in ihrer Reihenfolge, `import`-Zeilen,
  `methode`-Block (Beispiel 5.3).
- **Form eines Records:** `einzeilig`, wenn `(` und `)` auf der Zeile von `record` stehen; `umbruch`, wenn `(` die
  Zeile beendet und alle Komponenten auf genau einer folgenden Zeile stehen (auch bei einer Komponente);
  `untereinander`, wenn `(` die Zeile beendet und jede Komponente eine eigene Zeile hat; sonst `einzeilig`.
- **Javadoc des Typs**, immer wörtlich, nie Kurzform: `/** <Text> */` auf einer Zeile → `doc einzeilig`, `<Text>`,
  `ende`. Mehrzeilig (`/**` allein, darunter je ` * <Text>` oder ` *`, Schluss ` */`, je mit der Einrückung des
  Typs) → `doc` … `ende` mit den Zeilen ohne ` * ` bzw. ` *`.

### 5.2 Member: strukturell oder wörtlich

Die Member werden in ihrer Reihenfolge durchgegangen. Eines wird strukturell beschrieben, wenn (a) die Tabelle es
erlaubt, (b) davor nur Leerraum und höchstens ein Javadoc steht (kein anderer Kommentar) und (c) sein Platz im
Rahmen nicht vor dem des vorigen strukturellen Members liegt. Das erste Member, das (a), (b) oder (c) verletzt,
beginnt den **wörtlichen Rest**: Es und alle folgenden stehen in einem `methode`-Block. Da `{{> methoden}}` im
Rahmen zuletzt kommt, bleibt die Reihenfolge des Originals immer erhalten.

| Art | strukturell (Platz) | Bedingung |
|---|---|---|
| `klasse` | verschachtelter Typ (1) | siehe *Verschachtelte Typen* |
| `objekt` | Feld (1), verschachtelter Typ (2) | Modifikatoren genau `private` oder `private final`, keine Annotation, eine Variable; Javadoc fehlt oder einzeilig |
| `schnittstelle` | Konstante (1), verschachtelter Typ (2) | keine Modifikatoren, keine Annotation, eine Variable; Javadoc fehlt oder einzeilig |
| `enum` | Konstante (1), Feld (2) | Konstante ohne eigenen Rumpf; Feld nur bei Argumenten: genau `private final`, ohne Startwert, Javadoc fehlt oder einzeilig |

- **Zeilen:** `objekt`-Feld `<name>:<Typ>`, dazu `fest` bei `final` und `= <Startwert>` wörtlich; Enum-Feld
  `<name>:<Typ>`; Konstante einer Schnittstelle `konstante <NAME>:<Typ> = <Wert>`.
- **Einzeiliger Javadoc** `/** t */` eines Felds, einer Konstante oder Enum-Konstante → `"…"` am Zeilenende, mit
  `t` umgeformt: `&lt;` → `<`, `&gt;` → `>`, dann `&amp;` → `&`, dann `\` → `\\` und `"` → `\"`. Der Generator
  maskiert wieder (Stufe 2 7.3); enthält `t` ein rohes `<`, zeigt der Vergleich das. Mehrzeiliger Javadoc einer
  Enum-Konstante → `doc`-Block unter ihr, Form wie beim Typ.
- **Konstruktor eines Enums mit Argumenten:** Der Rahmen erzeugt ihn immer (Stufe 2b 5). Der Konstruktor des
  Originals wird beim Durchgehen übersprungen: weder strukturell noch im wörtlichen Rest, wo er auch steht. Aus dem
  wörtlichen Rest wird er samt dem Text davor ausgeschnitten: vom Zeilenanfang nach dem vorigen Member bis zum Ende
  seiner letzten Zeile. Folgt er direkt auf das letzte strukturelle Member, beginnt der wörtliche Rest erst nach
  ihm.
- **Verschachtelte Typen:** `record` → `klasse`, `enum` → `enum`, `class` → `objekt`, `interface` →
  `schnittstelle`, eine Stufe tiefer, nach denselben Regeln. Wäre der Typ nach diesen Regeln nicht beschreibbar
  (z.B. Annotation, `sealed`, Javadoc in anderer Form), ist er nicht strukturell und beginnt den wörtlichen Rest.
  Strukturell ist ein verschachtelter Typ außerdem nur, wenn seine Modifikatoren genau die sind, die der Rahmen
  schreibt (`public record`, `public enum`, `public interface`, `public static class`,
  `public static abstract class`, `public static final class`), und bei einem Enum jede Konstante auf einer
  eigenen Zeile steht. Sonst beginnt er den wörtlichen Rest. Beispiele: `record Incoming(…) {}` in
  `PhiInstruction` (ohne `public`), `private enum TextMode {UTF_8, U8}` in `IppLexer`.
- **Wörtlicher Rest:** vom ersten nicht leeren Zeilenanfang nach dem letzten strukturellen Member (bzw. nach der
  Zeile mit `{`) bis vor die Zeile mit der `}` des Typs; leere Zeilen an Anfang und Ende fallen weg, dazwischen
  bleiben sie (als leere Zeilen). Von jeder Zeile wird die Einrückung der Member (2 Leerzeichen je Stufe)
  abgezogen und die des `methode`-Blocks vorangestellt (Stufe 2 5.1). Steht nach dem letzten Member noch Text
  (z.B. ein Kommentar), gehört er zum wörtlichen Rest; gibt es noch keinen, beginnt er dort.

### 5.3 Beispiel

Original `src/main/java/org/example/compiler/demo/Zaehler.java`:

```java
package org.example.compiler.demo;

import java.util.List;

/** Zählt Aufrufe. */
public final class Zaehler {
  private int n;
  private final List<String> namen = List.of();

  public void erhoehe() {
    n++;
  }
}
```

ergibt `<ziel>/001-Zaehler/src/main/resources/generatorFiles/org/example/compiler/demo/Zaehler.gen`, hier ohne
die ersten vier Zeilen (`use common/muster.gen`, `use common/typen.gen`, `paket org.example.compiler.demo`, leer):

```
objekt Zaehler final
  doc einzeilig
  Zählt Aufrufe.
  ende
  n:int
  namen:List<String> fest = List.of()
  import java.util.List
  methode
  public void erhoehe() {
    n++;
  }
  ende
```

Gegenbeispiel: Steht vor `private int n;` ein Kommentar `// Zähler`, beginnt dort der wörtliche Rest; beide Felder
kommen in den `methode`-Block. Ein Feld `n:int` ohne den Kommentar entsteht dann nie.

### 5.4 Typen und Importe

- Jeder Import des Originals wird eine Zeile `import <Name>` in der Deklaration des obersten Typs; Doppelte
  entfernt und sortiert der Generator (Stufe 2 5.5).
- Jeder einfache Typname an einer strukturellen Typstelle (Feld, Komponente, Konstante, `ist`, `erbt`, Schranke,
  auch in Typargumenten) wird aufgelöst: in der Datei deklariert, `List`, Typparameter oder öffentliche Klasse aus
  `java.lang` (`Class.forName("java.lang.<Name>")` gelingt und die Klasse ist `public`, wie im Generator) → nichts;
  ein Import mit diesem einfachen Namen → `typ <Name> <Import>`; sonst → `typ <Name> <Paket der Datei>.<Name>`. Bei
  `Map.Entry` zählt nur `Map`. Ein qualifizierter Name, dessen erstes Glied mit einem Kleinbuchstaben beginnt (z.B.
  `java.util.Map`), ist voll qualifiziert: Er ergibt keine `typ`-Zeile und bleibt im Text, wie er geschrieben ist
  (Stufe 2 5.5 nimmt ihn ohne Prüfung und ohne Import an). Die `typ`-Zeilen kommen je Name
  einmal ans Ende der Kopie von `typen.gen`; steht der Name dort schon mit demselben Ziel, entfällt die Zeile.
- In der Kopie von `typen.gen` fällt jede `typ`-Zeile weg, deren Kurzname der oberste Typ oder ein Record aus 5.5
  Punkt 6 ist; sonst meldet der Generator `Typname '<Name>' doppelt` (z.B. für `SourceFile`, `AstNodes`). 5.5
  Punkt 9 gilt für diese Namen nicht.

### 5.5 `NICHT BESCHREIBBAR`

Genau diese Fälle; der Grund in der Meldung steht in Klammern, `<n>` ist eine Zeile der Eingabedatei. Treffen
mehrere Fälle zu, nennt die Meldung nur den mit der kleinsten Nummer; innerhalb einer Nummer den zuerst genannten
Grund und bei Gründen mit Zeile die kleinste Zeile. Ausnahmen von dieser Rangfolge: Ist die Datei nicht als UTF-8
lesbar, lautet der Grund `Syntax Z. 1` vor allen Punkten. Scheitert das Lesen der Eingabedatei mit einem anderen
Ein-/Ausgabefehler, lautet der Grund `nicht lesbar: <Ausnahme>`, ebenfalls vor allen Punkten. Ein Fehler des Parsers
(`Syntax Z. <n>`, Punkt 10) geht den Punkten 2 bis 9 vor, nicht aber Punkt 1. Wirft `ippgen` beim Beschreiben,
Erzeugen oder Vergleichen einer Datei unerwartet eine Ausnahme (ein Fehler im Werkzeug, kein Fall dieser Liste),
lautet der Grund `ippgen: <Ausnahme>`. In allen Fällen geht der Lauf mit der nächsten Datei weiter.
1. `package-info.java`, `module-info.java` (`package-info` bzw. `module-info`).
2. Nicht genau ein oberster Typ (`nicht genau ein Typ`); kein `package` (`ohne paket`).
3. Annotation am obersten Typ, `@interface`, Modifikator `non-sealed` oder `strictfp` (`Annotation am Typ`,
   `Modifikator <m>`). Beispiel: `TokenFactory` mit `@FunctionalInterface`.
4. Typparameter an `record`, `enum`, `sealed interface`; Komponente mit Annotation oder `...`
   (`Typparameter an <Art>`, `Komponente <name>`).
5. Import mit `static` oder `*` (`Import Z. <n>`); Text außer Leerraum vor `package` oder zwischen `package` und
   dem Anfang des obersten Typs (sein Javadoc, sonst sein erster Modifikator bzw. sein Schlüsselwort), soweit er
   nicht zu einem Import gehört, ebenso Text nach seiner `}` (`Kommentar Z. <n>`, z.B. `//TIP …` in `Main.java`);
   Javadoc des obersten Typs in anderer Form als 5.1 (`Javadoc Z. <n>`).
6. `sealed interface`, außer: Rumpf leer (`{}`) und jeder Name in `permits` ist ein `record` in `<Name>.java` im
   selben Ordner (nur lesend geprüft; seine Komponenten werden die Felder des Eintrags). Der Javadoc des Interface
   fehlt oder ist einzeilig; er wird `"…"` am Ende der Kopfzeile, umgeformt wie der Javadoc eines Felds (5.2). Die
   Deklaration hat keine `import`-Zeilen (Stufe 2 5.4 kennt keine). Die Typen der Record-Komponenten werden mit
   den Importen der jeweiligen Record-Datei aufgelöst (5.4). Gründe, in dieser Reihenfolge:
   `sealed: Records in der Datei` (Records im Rumpf des Interface, z.B. `MachineOperand`, `Register`, `IrType`;
   Entscheidung F1), `sealed: Rumpf nicht leer` (z.B. `Pass`), `sealed: Javadoc` (mehrzeiliger Javadoc),
   `sealed: <Name> ist kein Record` (z.B. `sealed: ModulePass ist kein Record`).
7. Enum-Konstante mit eigenem Rumpf, mit Annotation oder mit anderem Kommentar als einem Javadoc davor (eine Konstante
   kann nicht in den wörtlichen Rest); Konstanten teils mit, teils ohne Argumente; Enum mit Argumenten, dessen erstes
   Member nach den Konstanten, Konstruktoren übersprungen, kein strukturelles Feld ist, oder mit mehr als einem
   Konstruktor. Gründe, in dieser Reihenfolge: `Enum: Rumpf an <NAME>`, `Enum: Annotation an <NAME>`, `Enum: Kommentar
   Z. <n>`, `Enum: Argumente gemischt`, `Enum: kein Feld`, `Enum: Konstruktoren`. Beispiel: `Opcode` hat `RET(true)`
   neben `ADD` und zwei Konstruktoren, aber auch `//`-Kommentare zwischen den Konstanten; gemeldet wird `Enum: Kommentar
   Z. 27`.
8. Eine nicht leere Zeile des wörtlichen Rests beginnt nicht mit der Einrückung der Member (Tabulator, Textblock
   ganz links) (`Einrückung Z. <n>`); bei nicht leerem Rumpf: Text außer Leerraum nach der `{` des Typs auf ihrer
   Zeile oder vor seiner `}` auf ihrer Zeile (`Rumpf Z. <n>`, die Zeile der `{` bzw. der `}`). Ob die `{` auf der
   Zeile des Schlüsselworts steht, wird nicht geprüft; eine `{` auf eigener Zeile zeigt der Vergleich.
9. Ein Kurzname aus 5.4 steht in `typen.gen` schon für einen anderen Typ (`Kurzname <Name>`).
10. Der Parser meldet einen Fehler (`Syntax Z. <n>`); der Generator lehnt die Beschreibung ab
    (`ippgen: <erste FEHL-Zeile>`) oder erzeugt die Datei `src/main/java/<Paket>/<Typ>.java` nicht
    (`ippgen: keine Datei src/main/java/<Paket>/<Typ>.java`).

## 6. Rundlauf und Vergleich

- Erzeugt wird über denselben Code wie `ippgen java`: `JavaCommand.run(<Unterordner>, false, false, false, …)`.
  Dessen Rückmeldung wird nicht ausgegeben; `WARN` fällt weg, `FEHL` führt zu 5.5 Punkt 10. Verglichen wird nur
  `src/main/java/<Paket>/<Typ>.java` des Unterordners, nicht weitere erzeugte Dateien und nicht `index.gen`.
- **Kopfzeile:** Von der erzeugten Datei fällt immer die erste Zeile weg (die Kopfzeile; sie nennt den Pfad im
  Unterordner). Vom Original fällt die erste Zeile genau dann weg, wenn sie mit `// ERZEUGT aus ` beginnt; ein von
  Hand geschriebenes Original wird ganz verglichen. Beide Texte werden vorher wie in 4 auf `\n` gebracht.
- **Vergleich in zwei Stufen** (Entscheidung F2, "Formatter nur für den Vergleich"):
  1. **Streng** wie `--check` (Stufe 2 8.1, 8.3), ohne die Ausnahme von `--übernehme`: Jedes Zeichen zählt, auch
     leere Zeilen, Leerzeichen am Zeilenende und das Zeilenende am Dateiende. Sind die Texte gleich: `GLEICH`.
  2. **Nach Token**, nur wenn Stufe 1 einen Unterschied findet: Beide Texte werden mit dem Lexer des JDK in Token
     zerlegt (keine neue Bibliothek; welcher Teil des JDK, steht in 9). Einrückung, Leerzeichen, Zeilenenden und
     leere Zeilen zählen nicht. Jedes Code-Token zählt mit seinem genauen Text (z.B. sind `0x1F` und `31`
     verschieden). Kommentare zählen mit ihrem Text: Ein Kommentar wird zu seinem Öffner (`//`, `/*` oder `/**`),
     seinen Wörtern und, bei `/*` und `/**`, dem Schließer `*/`. Wörter sind die durch Leerraum getrennten Teile
     des Kommentartexts; jede Folge von Leerraum zählt so wie ein Leerzeichen, Leerraum am Anfang und am Ende des
     Kommentartexts zählt nicht. In `/*`- und `/**`-Kommentaren fallen vorher in jeder Zeile außer der ersten der
     Leerraum am Zeilenanfang und ein `*` direkt dahinter weg. Ein neu umbrochener Javadoc ist so nur Format.
     Gleiche Token-Folgen: `NUR FORMAT`; sonst `ABWEICHUNG`.
- **Zeilen eines Texts:** Geteilt wird an jedem `\n`; endet ein Text mit `\n`, ist das letzte, leere Stück eine
  Zeile.
- **Zeile `n` bei `NUR FORMAT`:** die erste Stelle `i` (ab 0), an der die Zeilen beider Texte verschieden sind oder
  eine Seite keine mehr hat: `n = i + 1`, plus 1, wenn das Original eine Kopfzeile hatte. `n` ist so die Zeile der
  Eingabedatei.
- **Zeile `n` bei `ABWEICHUNG`:** `k` ist die erste Stelle (ab 0), an der die Token-Folgen verschieden sind oder
  eine Folge keine Token mehr hat. Hat das Original ein Token `k`, ist `n` die Zeile, in der es beginnt; sonst die
  Zeile nach der Zeile, in der sein letztes Token beginnt (ohne Token: 1). Plus 1, wenn das Original eine Kopfzeile
  hatte.
- Auch die 14 schon erzeugten Dateien werden neu beschrieben; ihre vorhandene `.gen` wird nicht benutzt.

## 7. Rückmeldung und Exit-Code

Je Eingabedatei in der Reihenfolge der Eingabe genau eine dieser Zeilen; `<Pfad>` relativ zu `--root` mit `/`, Teile
durch zwei Leerzeichen getrennt (wie Stufe 2 8.3):
- `GLEICH  <Pfad>`
- `NUR FORMAT  <Pfad>  Z. <n>`, darunter genau zwei Zeilen: `    - |<Zeile n des Originals>|` und
  `    + |<erzeugte Zeile an derselben Stelle i>|` (6).
- `ABWEICHUNG  <Pfad>  Z. <n>`, darunter genau zwei Zeilen: `    - |<Zeile n des Originals>|` und
  `    + |<erzeugte Zeile, in der das erzeugte Token k beginnt>|` (6).
- `NICHT BESCHREIBBAR  <Pfad>  <Grund nach 5.5>`

In den beiden Auszugszeilen gilt: Fehlt die Zeile (bei `NUR FORMAT`) bzw. das Token `k` (bei `ABWEICHUNG`) auf
einer Seite, steht auf dieser Seite `(Dateiende)` statt `|…|`. Ein Tabulator erscheint als `\t`. Hat der Text
zwischen den `|` danach 100 oder mehr Zeichen, stehen dort nur seine ersten 99 Zeichen und dahinter `…`. Die `|`
machen Leerzeichen am Ende sichtbar.

Zum Schluss
`beschrieben: <d> Dateien, <g> GLEICH, <f> NUR FORMAT, <a> ABWEICHUNG, <b> NICHT BESCHREIBBAR`. Exit-Code 0, wenn
jede Datei `GLEICH` oder `NUR FORMAT` ist; 1 bei mindestens einer `ABWEICHUNG` oder `NICHT BESCHREIBBAR`
(`NICHT BESCHREIBBAR` zählt wie eine `ABWEICHUNG`, Entscheidung F1); 2 bei `ARGUMENTE`. Scheitert das Schreiben im
Zielordner, endet der Lauf sofort mit der Zeile `FEHL  <ziel>  nicht schreibbar: <Ausnahme>`, ohne Schlusszeile, mit
Exit-Code 1. Beispiel (Inhalt
erfunden):

```
GLEICH  src/main/java/org/example/compiler/ir/Linkage.java
NUR FORMAT  src/main/java/org/example/compiler/backend/MachineModule.java  Z. 9
    - |public record MachineModule(|
    + ||
ABWEICHUNG  src/main/java/org/example/compiler/frontend/LexerState.java  Z. 3
    - |import java.util.List;|
    + |import java.util.ArrayList;|
NICHT BESCHREIBBAR  src/main/java/org/example/compiler/driver/package-info.java  package-info
beschrieben: 4 Dateien, 1 GLEICH, 1 NUR FORMAT, 1 ABWEICHUNG, 1 NICHT BESCHREIBBAR
```

## 8. Tests

- **JUnit** `generator/src/test/java/org/example/generator/BeschreibeCommandTest.java`, Eingaben unter
  `generator/src/test/resources/beschreibe/`, `--root` und `--ziel` je ein `@TempDir`. `GLEICH`: Record
  `einzeilig`, `umbruch`, `untereinander` mit `doc`; Record mit verschachteltem Enum; Enum ohne Argumente mit ein-
  und mehrzeiligem Konstanten-Javadoc; Enum mit Argumenten; `objekt` mit Feldern, Startwert und wörtlichem Rest;
  `schnittstelle` mit Konstante und Methoden; `sealed` nach 5.5 Punkt 6; Original mit `// ERZEUGT aus`.
  `NUR FORMAT`: eine leere Zeile nach `{`, mit `Z. <n>` und Auszug.
  `ABWEICHUNG`: ein echter Token-Unterschied (Importe nicht sortiert), mit `Z. <n>` und Auszug.
  `NICHT BESCHREIBBAR`: `package-info.java`, Annotation am Typ, `sealed: Records in der Datei`. Die Argumentfehler
  aus 2. Danach ist unter `--root` keine Datei verändert und keine neu.
- **JUnit** `generator/src/test/java/org/example/generator/VergleichTest.java` für den Vergleich allein (6, 7):
  `NUR FORMAT` für einen neu umbrochenen Javadoc (der Generator bricht nie selbst um, deshalb geht das nur hier)
  und für ein- gegen mehrzeiligen Javadoc mit denselben Wörtern; `ABWEICHUNG` für ein anderes Wort im Kommentar und
  ein anderes Code-Token (`0x1F` gegen `31`); `(Dateiende)` auf beiden Seiten; `	` und Kürzung im Auszug.
- **Kein JUnit-Test:** der Lauf über die 60 Dateien der Stichprobe, ein Befehlsaufruf, dessen Ausgabe dem Besitzer
  berichtet wird: `ippgen beschreibe --root <Worktree> --ziel <Scratchpad>/beschreibe-1 --liste <…>/sample60.txt`.

## 9. Dem Bauenden überlassen

Nur Inneres: Aufteilung in Klassen (z.B. `BeschreibeCommand`, Leser, Schreiber); wie Komponenten, Enum-Konstanten
und Felder im Baum unterschieden werden; mit `JavaCommand` geteilte Hilfsmethoden; Reihenfolge der Arbeit.

**Lexer für den Vergleich nach Token (6), gewählt vom Bauenden:** der Scanner von `javac`
(`com.sun.tools.javac.parser.ScannerFactory`, `Scanner.nextToken()`), gekapselt in der Klasse `JavaTokens`. Er
liefert die Code-Token mit Anfang und Ende; die Kommentare liest `JavaTokens` selbst aus dem Text zwischen zwei
Token (dort stehen nur Leerraum und Kommentare). Das Paket ist nicht exportiert; Kompilieren, Tests und das
Startskript `ippgen` bekommen deshalb in `generator/build.gradle`
`--add-exports jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED` und dasselbe für `com.sun.tools.javac.util`.
Die Trees-API ist exportiert, liefert aber weder Token noch Kommentare.

## 10. Entscheidungen des Besitzers (21.11.2026)

**F1 – `sealed interface` mit Records in derselben Datei** (`MachineOperand`, `Register`, `IrType` der Stichprobe):
gemeldet als `NICHT BESCHREIBBAR  <Pfad>  sealed: Records in der Datei` (5.5 Punkt 6). `NICHT BESCHREIBBAR` zählt
wie eine `ABWEICHUNG` (7): Der Besitzer will, dass der Generator jede Datei erzeugen kann ("Er soll doch alles
können"). Solche Fälle werden nach dem Lauf korrigiert, nicht jetzt.

**F2 – Vergleich in zwei Stufen**, "Formatter nur für den Vergleich": zuerst streng, sonst nach den Token des
JDK-Lexers; Ergebnisse `GLEICH`, `NUR FORMAT` und `ABWEICHUNG` (6, 7). Exit-Code 0 nur, wenn jede Datei `GLEICH`
oder `NUR FORMAT` ist.

## 11. Entscheidungen des Besitzers (27.11.2026)

Zu vier Lücken aus der Prüfung, wörtlich: "Ja, wie empfohlen".
- **M2** Lesefehler einer Eingabedatei: `NICHT BESCHREIBBAR  <Pfad>  nicht lesbar: <Ausnahme>`, weiter mit der
  nächsten Datei (5.5). `FEHL  <ziel>  nicht schreibbar` bleibt allein für Schreibfehler im Zielordner (7).
- **M3** Unerwartete Ausnahme im Werkzeug: `NICHT BESCHREIBBAR  <Pfad>  ippgen: <Ausnahme>`, weiter (5.5).
- **M4** Voll qualifizierte Namen (erstes Glied klein): keine `typ`-Zeile; der Generator nimmt sie ohne Prüfung
  und ohne Import an (5.4; Stufe 2 5.5).
- **M5** `java.lang` zählt nur mit öffentlichen Klassen, wie im Generator (5.4).
