# Generatoren und Änderungslisten – Entwurf (Stufe 1)

> **Art dieses Dokuments:** Entwurf für Werkzeuge, die Bauenden (Claude und Unteragenten) Tokens sparen. Es legt
> **kein Sprachverhalten** von i++ fest und ändert weder Spec noch Tests des Compilers.
>
> **Stand:** 19.11.2026, Branch `ipp-gen` (abgezweigt von `origin/ipp-reference`, `42c4333`).
>
> **Begriffe:** wie in `CLAUDE.md` (Besitzer, Bauender, Etappe). Neu:
> - *Generator*: ein Java-Programm, das aus einer kurzen Beschreibung Text in einer Zielsprache erzeugt oder
>   ändert.
> - *Änderungsliste* (kurz *Liste*): eine Textdatei, die Änderungen an vorhandenen Dateien beschreibt
>   (Abschnitt 4).
> - *Block*: eine einzelne Änderung in einer Liste (Abschnitt 4.4).
> - *Zieldatei*: eine Datei, die eine Liste ändert.
> - *Bereich*: der Teil einer Zieldatei, in dem ein Block seinen Suchtext sucht (Abschnitt 4.3).
> - *Stand*: der Inhalt einer Zieldatei, wie `ippgen` ihn im Speicher hält, während es die Liste abarbeitet.
> - *Zeichen*: ein Unicode-Codepoint. Längen und Breiten zählen Codepoints, nicht UTF-16-Einheiten.
> - *Einrückung* einer Zeile: die Zahl der Leerzeichen und Tabulatoren an ihrem Anfang; ein Tabulator zählt als
>   ein Zeichen.
> - *Leerraum*: Leerzeichen und Tabulatoren.
> - *Leere Zeile* (in Zieldateien): eine Zeile ohne Zeichen oder nur aus Leerraum. Das gilt überall in
>   Abschnitt 4, wo von leeren Zeilen die Rede ist.
>
> Alle Angaben in spitzen Klammern, etwa `<Pfad>`, `<n>` oder `<Ordner>`, sind Platzhalter. **Ausnahmen**, wörtlich
> gemeint: die Markierungszeilen aus 4.4 und 4.10 (`<<<<<<< SEARCH`, `>>>>>>> REPLACE`, `<<<<<<< TEXT`,
> `>>>>>>> TEXT`), `<init>` in 4.11 und Java-Typargumente in 4.11 (`List<Token>`, `<…>`).

## 1. Ziel

Bauende schreiben in diesem Projekt viel Text, der sich wiederholt. Eine Auswertung von 144 Transkripten
(Stand 19.11.2026) ergab:
- 31 % der Zeichen, die Agenten selbst schreiben, sind Wegwerf-Skripte (meist Python).
- 73 % dieser Skripte ersetzen nur Text in einer Datei (579 Skripte, im Mittel 3 900 Zeichen).
- In einer Stichprobe von 400 solchen Skripten sind 17 % der Zeichen immer gleiches Gerüst (Datei öffnen,
  Zeilenenden behandeln, prüfen, schreiben). Der Rest ist alter und neuer Text. Der alte Text dient nur dazu, die
  Stelle zu finden.

Stufe 1 ersetzt diese Skripte durch **Änderungslisten** und ein Java-Werkzeug, das sie anwendet. Es spart:
- das Gerüst (es steht einmal im Werkzeug);
- Länge beim alten Text: Ein Block sucht nur in einem benannten Bereich und braucht deshalb nur einen kurzen
  Suchtext;
- Schritte: Eine Liste ändert beliebig viele Stellen in beliebig vielen Dateien in einem Aufruf;
- Rückfragen: Die Rückmeldung ist eine Zeile je Block, nie der Dateiinhalt (eine Ausnahme: 4.8).

Spätere Stufen (Abschnitt 8) fügen Generatoren hinzu, die Java aus kurzen Beschreibungen erzeugen.

## 2. Entscheidungen des Besitzers

Alle vom 19.11.2026, wörtlich:
1. Ort des Generators: "Im Repository (a)". Variante a hieß: Der Generator liegt im Repository, damit jeder
   Strang und die CI ihn benutzen können.
2. Ablage der Beschreibungsdateien: "die dateien liegen in src/main/resources/generatorFiles, wenn es tokens spart
   sollen sie eine sinvolle struktur bekommen und einen index. Die gen dateien sollen wenn möglich
   wiederverwendbarkeit haben, damit nicht unnötig viele Tokens für ihre erstellung verbraucht werden.
   dateiendung .gen ist gut."
3. Sprache: "Alle generatoren sollen in Java geschrieben werden. Ich meinet nur mehrere generatoren schreiben.
   Einer erzeugt Java, der andere erzeugt python etc."
4. Reihenfolge: "fange wenn mit den sprach mitteln an die am kritischsten sind. also bei denen man die meisten
   Tokens sparen kann." Auf den Vorschlag, mit den Änderungslisten zu beginnen: "Ja, Rang 1 zuerst".

5. Freigabe dieses Entwurfs und der Folgen in Abschnitt 7: "ippgen darft prinzipiell genutzt werden, außer von
   lesenden prüfern. Ansonsten alles so wie du es unter offene punkte beschrieben hast." Die "offenen Punkte"
   waren: Freigabe der Abschnitte 3 bis 6 einschließlich 4.10 und 4.11, und die vier Folgen in Abschnitt 7.
6. Zu Prüfern: "python scripte dürfen von prüfern generiert werden, wenn sie nur lesende scripte sind." Und
   danach: "wenn die python scripte nur außerhalb von der repo änderungen machen dürfen sie aber auch von prüfern
   genutzt werden. es soll nur sichergestellt werden, das prüfer nichts ändern im projekt."

Die Abschnitte 3 bis 7 sind Vorschläge des Bauenden, die der Besitzer mit Punkt 5 freigegeben hat. Abschnitt 8
ist eine Vorschau; über ihn wird im Entwurf der jeweiligen Stufe entschieden.

## 3. Aufbau im Repository

- **Gradle-Teilprojekt `generator/`**, eingebunden mit `include 'generator'` in `settings.gradle`.
  - Quellen: `generator/src/main/java/org/example/generator/`, Tests: `generator/src/test/java/…`.
  - Plugins: `java` und `application`. Beide gehören zu Gradle selbst und sind keine neue Abhängigkeit
    (Entwurf 6.10 plant `application` schon für `ippc`).
  - `application { applicationName = 'ippgen'; mainClass = 'org.example.generator.Main' }`.
  - Tests: JUnit aus derselben `junit-bom:6.0.0` wie das Hauptprojekt.
  - Für Java-Adressen (4.11) benutzt `ippgen` die Compiler-Schnittstelle des JDK (Modul `jdk.compiler`, Pakete
    `com.sun.source.tree` und `com.sun.source.util`). Sie gehört zum JDK 21 und ist keine neue Abhängigkeit.
    `ippgen` läuft deshalb nur mit einem JDK, nicht mit einem reinen JRE.
  - **Code-Stil:** Entwurf 9 gilt vollständig, auch die Javadoc-Regel des Hauptcodes, mit **einer Ausnahme**: Die
    Rückmeldung von `ippgen` folgt Abschnitt 4.8 (deutsch, ohne Präfix einer Compiler-Stufe), nicht dem Punkt
    *Fehlermeldungen* von Entwurf 9.
- **Warum ein Teilprojekt und nicht `src/main/java`:**
  - Der Generator gehört nicht in das Jar von `ippc`.
  - Die Abdeckungsgrenze von 90 % (`jacocoTestCoverageVerification`) gilt nur für das Hauptprojekt und bleibt
    unberührt.
  - `./gradlew test` im Wurzelordner führt die Tests des Teilprojekts mit aus. Die CI führt die Tests des
    Generators also ohne Änderung aus; nur ihr Bericht braucht die Änderung aus Abschnitt 7, Punkt 4.
- **Bauen und starten:** `./gradlew :generator:installDist` legt das Startskript an:
  `generator/build/install/ippgen/bin/ippgen` (unter Windows `ippgen.bat`).
- **Befehl in Stufe 1:**

  `ippgen edit [--root <Ordner>] [--allow <Ordner>]… [--dry-run] <Liste>`

  - `<Liste>` ist der Pfad einer Liste, relativ zum Arbeitsordner, in dem `ippgen` gestartet wird, oder `-`. Bei
    `-` liest `ippgen` die Liste von der Standardeingabe.
  - Alle Optionen stehen vor `<Liste>`. Relative Ordner in `--root` und `--allow` gelten relativ zum
    Arbeitsordner.
  - `--root <Ordner>`: Wurzel für relative Pfade in der Liste und für die Kurznamen aus Abschnitt 4.2. Ohne die
    Option gilt der Arbeitsordner.
  - `--allow <Ordner>`: ein weiterer Ordner, in dem Zieldateien liegen dürfen (Abschnitt 4.2, *Pfade*). Die
    Option darf mehrmals stehen. Beispiel: `--allow C:/…/.superpowers` erlaubt Änderungen im Ledger.
  - `--dry-run`: alles prüfen und melden, nichts schreiben.
  - Exit-Code: 0, wenn jeder Block gelingt (bei `--dry-run`: gelingen würde); 1, wenn mindestens ein Block
    scheitert; 2 bei falschen Argumenten oder einem Syntaxfehler in der Liste (Abschnitt 4.1).
- **`src/main/resources/generatorFiles/`** entsteht erst in Stufe 2 (Abschnitt 8), mit dem ersten `.gen`-Generator.
  Listen sind Arbeitsdateien. Sie liegen im Temp-Ordner der Sitzung oder im Ledger, nie im Repository.

## 4. Änderungslisten

### 4.1 Lesen der Liste und Zeilenarten

- Die Liste wird als UTF-8 gelesen. Ein BOM am Anfang wird übergangen.
- `\r\n` und `\n` beenden eine Zeile. Ein `\r` gehört nie zur Zeile. Ein `\r`, auf das kein `\n` folgt, ist ein
  Syntaxfehler.
- Die Zeilen werden von oben nach unten gelesen. Jede Zeile außerhalb eines Blocks gehört zu genau einer dieser
  Arten:

| Zeile | Form | Bedeutung |
|---|---|---|
| Leerzeile | leer oder nur Leerzeichen und Tabulatoren | wird übergangen |
| Kommentar | das erste Zeichen, das kein Leerzeichen und kein Tabulator ist, ist `#` | wird übergangen |
| Adresszeile | beginnt mit `@` und einem Leerzeichen, ab dem ersten Zeichen der Zeile | wählt Zieldatei und Bereich für die folgenden Blöcke (4.2, 4.3) |
| Umbruchzeile | genau `umbruch <n>` (`<n>` eine Dezimalzahl ab 1) oder genau `umbruch aus` | schaltet den Neuumbruch für die folgenden Blöcke ein bzw. aus (4.7) |
| Blockbeginn | genau `<<<<<<< SEARCH` | beginnt einen Block (4.4) |
| Aktionszeile | eine der Formen aus 4.10 | eine Änderung des ganzen Bereichs, ohne Suchtext (4.10) |
| Textbeginn | genau `<<<<<<< TEXT` | beginnt den Text einer Aktion (4.10) |

*Block* heißt im Folgenden beides: ein SEARCH/REPLACE-Block (4.4) und eine Aktion samt ggf. ihrem Text (4.10).
Beide zählen für `<i>` in 4.8 und für Alles-oder-nichts in 4.5.

- **Syntaxfehler** (Exit-Code 2; `ippgen` prüft dann keinen Block und schreibt nichts). `ippgen` meldet nur den
  ersten Syntaxfehler der Liste, mit der Zeile der Liste und einem dieser Gründe (4.8). *Erster* heißt: der Fall
  mit der kleinsten Zeilennummer in der Liste.

| Fall | Zeile der Liste | Grund |
|---|---|---|
| Liste ist kein gültiges UTF-8 | 1 | `kein UTF-8` |
| `\r` ohne folgendes `\n` | die Zeile mit dem `\r` | `einzelnes \r` |
| andere Zeile außerhalb eines Blocks, auch eine Markierungszeile außer `<<<<<<< SEARCH` und `<<<<<<< TEXT` | diese Zeile | `unbekannte Zeile` |
| Block vor der ersten Adresszeile | die Zeile `<<<<<<< SEARCH` | `Block vor der ersten Adresszeile` |
| Aktion vor der ersten Adresszeile | die Aktionszeile | `Block vor der ersten Adresszeile` |
| Adresszeile entspricht keiner Form aus 4.2 | die Adresszeile | `ungültige Adresszeile` |
| leerer Suchtext (4.4) | die Zeile `=======` | `leerer Suchtext` |
| Markierungszeile an falscher Stelle (4.4) | diese Markierungszeile | `Markierung an falscher Stelle` |
| Ende der Liste vor `>>>>>>> REPLACE` | die Zeile `<<<<<<< SEARCH` des Blocks | `Block nicht abgeschlossen` |
| `<<<<<<< TEXT`, dem keine Aktion mit Text direkt vorausgeht | die Zeile `<<<<<<< TEXT` | `Text ohne Aktion` |
| Ende der Liste vor `>>>>>>> TEXT` | die Zeile `<<<<<<< TEXT` | `Block nicht abgeschlossen` |
| Aktion, die einen Text braucht, ohne direkt folgendes `<<<<<<< TEXT` | die Aktionszeile | `Text fehlt` |
| Text einer Aktion ohne Zeile (4.10) | die Zeile `>>>>>>> TEXT` | `leerer Text` |
| `<Ziel>` einer Aktion entspricht keiner Form aus 4.2 | die Aktionszeile | `ungültiges Ziel` |

Treffen auf dieselbe Zeile mehrere Fälle zu, gilt der Fall, der in der Tabelle weiter oben steht.

### 4.2 Adresszeilen

**Wörter:** Nach `@ ` besteht die Zeile aus Wörtern, getrennt durch **genau ein** Leerzeichen; mehrere
Leerzeichen hintereinander oder ein Leerzeichen am Zeilenende sind ein Syntaxfehler. Ein Wort, das mit `"`
beginnt, reicht bis zum nächsten `"` und darf Leerzeichen enthalten; die beiden `"` gehören nicht zum Wort. Nach
dem schließenden `"` folgt ein Leerzeichen oder das Zeilenende, sonst ist es ein Syntaxfehler. Ein Wort kann
deshalb kein `"` enthalten. Ein `"` ohne schließendes `"` ist ein Syntaxfehler, ebenso ein `"` mitten in einem
Wort, das nicht mit `"` beginnt (z.B. `a"b`). Ein Wort in `"…"` ist nie ein
Kurzname und nie eines der Schlüsselwörter `zeilen` und `head`.

**Erstes Wort:** Ist es genau `spec`, `q`, `plan` oder `design` (ohne `"…"`), ist es ein *Kurzname*. Ist es genau
`java` (ohne `"…"`), folgen ein Pfad und eine Java-Adresse (4.11). Sonst ist es ein *Pfad*. Eine Datei, die
wirklich `spec` oder `java` heißt, schreibt man als `./spec` oder `"spec"`.

**Nummern:** `<Nummer>` ist eine oder mehrere Gruppen aus Ziffern, getrennt durch `.`, z.B. `10` oder `10.6`.
`F<n>` ist `F` und eine oder mehrere Ziffern. `<k>`, `<a>` und `<b>` sind eine oder mehrere Ziffern. Bei `spec`
und `design` gilt: Ist das zweite Wort `zeilen`, ist es die Form mit `zeilen`; sonst muss das zweite Wort eine
`<Nummer>` sein.

| Kurzname | Zieldatei (relativ zu `--root`) |
|---|---|
| `spec` | `src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md` |
| `q` | `docs/superpowers/specs/2026-10-28-open-questions.md` |
| `plan` | `docs/superpowers/plans/2026-11-02-arbeitsplan.md` |
| `design` | `docs/superpowers/specs/2026-10-28-ipp-reference-compiler-design.md` |

**Erlaubte Formen** (jede andere ist ein Syntaxfehler). `<Datei>` steht für einen Kurznamen oder einen Pfad:

| Form | Bereich |
|---|---|
| `@ <Datei>` | die ganze Zieldatei |
| `@ <Datei> zeilen <a>-<b>` | die Zeilen `<a>` bis einschließlich `<b>`; `<a>` und `<b>` sind Dezimalzahlen |
| `@ spec <Nummer> [<Name>]…` | der Abschnitt `<Nummer>`, darin ggf. der Unterteil `<Name>`, darin ggf. der nächste |
| `@ design <Nummer> [<Name>]…` | wie bei `spec`, im Entwurf |
| `@ q F<n>` | die ganze Frage `F<n>` |
| `@ q F<n> <k>` | nur `Teil <k>` der Frage; `<k>` ist eine Dezimalzahl |
| `@ q F<n> head` | die Frage bis vor ihren ersten Teil |
| `@ plan <Text>` | jede Tabellenzeile des Arbeitsplans, die `<Text>` enthält |
| `@ java <Pfad> <Typ>` | der Typ samt Javadoc und Annotationen (4.11) |
| `@ java <Pfad> <Typ>#<Mitglied>` | ein Mitglied des Typs samt Javadoc und Annotationen (4.11) |
| `@ java <Pfad> <Typ>#<Mitglied>(<Parametertypen>)` | wie oben, für eine bestimmte Überladung (4.11) |

**Vergleich:** Nur `<Name>` wird ohne Unterschied von Groß- und Kleinschreibung und als Präfix verglichen
(Abschnitt 4.3). Alle anderen Wörter (Kurznamen, `java`, `zeilen`, `<Nummer>`, `F<n>`, `<k>`, `head`, `<Text>`,
Java-Adressen) werden Zeichen für Zeichen genau verglichen.

**Pfade:** Ein relativer Pfad gilt relativ zu `--root`. Jeder Pfad, auch der eines Kurznamens, wird in dieser
Reihenfolge geprüft; die erste verletzte Bedingung ist der Grund, mit dem der Block scheitert:
1. Der *normalisierte* Pfad (absolut, ohne `.` und `..`, symbolische Links nicht aufgelöst) liegt unter dem
   normalisierten `--root` oder unter einem normalisierten `--allow`-Ordner. Sonst: `Pfad außerhalb von --root
   und --allow`.
2. Die Datei existiert und ist eine normale Datei (kein Ordner). Sonst, auch bei einem Pfad mit Zeichen, die das
   Dateisystem nicht erlaubt: `Datei fehlt`. Lässt sie sich danach nicht lesen (Ein-/Ausgabefehler): `Datei nicht
   lesbar`.
3. Der *echte* Pfad (wie Java `Path.toRealPath()`: zusätzlich symbolische Links aufgelöst, unter Windows mit der
   Schreibweise der Datei) liegt unter dem echten `--root` oder einem echten `--allow`-Ordner. Sonst: `Pfad
   außerhalb von --root und --allow`.

Zwei Adressen meinen dieselbe Zieldatei, wenn ihre echten Pfade gleich sind (z.B. `spec` und der ausgeschriebene
Pfad der Spec). Sie teilen sich einen Stand.

### 4.3 Bereiche

Der Bereich wird **vor jedem Block neu** auf dem aktuellen Stand bestimmt (4.5). Die Regeln sind hier vollständig.
`show.py` im Ledger war das Vorbild; seine Ergebnisse können in Einzelfällen abweichen.

**Zeilen:** Die Zeilen einer Zieldatei sind die Teile zwischen den Zeilenumbrüchen (nach 4.6 immer `\n`). Endet
die Datei mit `\n`, beginnt danach keine weitere Zeile. Zeilen werden ab 1 gezählt.

**Code-Zeilen:** Eine *Zaunzeile* ist eine Zeile, deren Text nach der Einrückung mit ` ``` ` beginnt.
Zaunzeilen bilden Paare in ihrer Reihenfolge in der Datei: die 1. mit der 2., die 3. mit der 4. usw. Die beiden
Zeilen eines Paars und alle Zeilen dazwischen sind *Code-Zeilen*. Bleibt eine letzte Zaunzeile ohne Partner, sind
sie und alle Zeilen bis zum Dateiende Code-Zeilen. Eine Code-Zeile ist nie Überschrift, Aufzählungspunkt,
Tabellenzeile, Fragenbeginn oder Teilbeginn, und sie beendet nie einen Bereich.

**Arten von Zeilen** (nur für Zeilen, die keine Code-Zeilen sind):
- *Überschrift der Ebene `<e>`*: beginnt am ersten Zeichen der Zeile (ohne Einrückung) mit genau `<e>` Zeichen
  `#`, gefolgt von einem Leerzeichen. Ihr *Text* ist der Rest nach diesem Leerzeichen. Dasselbe gilt für
  Überschriften in 4.7.
- *Aufzählungspunkt mit Namen*: nach der Einrückung folgt `- **`. Sein *Text* reicht von direkt nach `- **` bis
  vor das nächste `**` in der Zeile; gibt es kein weiteres `**`, bis zum Zeilenende.
- *Tabellenzeile*: beginnt mit `|`. Ihre *erste Zelle* ist der Text zwischen dem ersten und dem zweiten `|`; davon
  wird zuerst jedes `*` und jedes Backtick entfernt, danach der Leerraum am Rand. Eine Zeile mit nur einem `|` hat
  keine erste Zelle.

**Bereich einer Form:**
- `zeilen <a>-<b>`: Gilt nicht `1 ≤ <a> ≤ <b> ≤ <Zahl der Zeilen>`, scheitert der Block mit
  `Adresse nicht gefunden: zeilen <a>-<b>`.
- **Abschnitt `<Nummer>`:** beginnt an der ersten Überschrift der Ebene 2 oder 3, deren Text mit `<Nummer>`
  beginnt, worauf entweder Leerraum folgt, oder `.` und danach Leerraum oder das Zeilenende. Er endet vor der
  nächsten Überschrift derselben oder einer kleineren Ebene, sonst am Dateiende.
  - Beispiele: `@ spec 10` beginnt bei `## 10. Classes`; `@ spec 10.6` beginnt bei `### 10.6 Static Members`.
  - Gegenbeispiele: `@ spec 10.6` passt nicht auf `### 10.60 …` (nach `10.6` folgt `0`) und nicht auf
    `### 10.6.1 …` (nach `10.6.` folgt `1`, kein Leerraum).
- **Unterteil `<Name>`** innerhalb eines Bereichs `B`. Ein Kandidat *passt genau*, wenn sein Text ohne
  Unterschied von Groß- und Kleinschreibung gleich `<Name>` ist; er *passt als Präfix*, wenn sein Text so mit
  `<Name>` beginnt. Die Zeile, mit der `B` beginnt, ist nie Kandidat. Gesucht wird in drei Rangstufen; die erste
  Stufe mit mindestens einem Treffer entscheidet:
  1. Überschriften in `B`, deren Ebene größer ist als die Ebene der
     Überschrift, mit der `B` beginnt. Beginnt `B` nicht mit einer Überschrift, zählt jede Ebene. Ein Treffer
     reicht bis vor die nächste Überschrift derselben oder einer kleineren Ebene, höchstens bis zum Ende von `B`.
  2. Aufzählungspunkte mit Namen in `B`, in beliebiger Einrückung. Ein Treffer reicht bis vor die nächste Zeile,
     die keine Code-Zeile, nicht leer und nicht stärker eingerückt ist als der Treffer, oder bis vor die nächste
     Überschrift, höchstens bis zum Ende von `B`.
  3. Tabellenzeilen in `B`, deren erste Zelle passt. Der Bereich ist diese eine Zeile.

  Innerhalb der entscheidenden Stufe gilt: Passt genau ein Kandidat genau, ist er der Treffer. Sonst muss genau
  ein Kandidat als Präfix passen. Passen mehrere, scheitert der Block mit `Name mehrdeutig: Z. <Zeilen>`.
  - Beispiel: In einem Bereich mit `#### Foo` und `#### Foo bar` trifft `"Foo"` genau `#### Foo`, `"Foo b"` trifft
    `#### Foo bar`.
  - Gegenbeispiel: Mit `#### Foo bar` und `#### Foo baz` ist `"Foo"` mehrdeutig.
- **Frage `F<n>`:** beginnt an der ersten Zeile, die mit `**F<n> – ` beginnt (`–` ist U+2013). Sie endet vor der
  nächsten Zeile, die mit `**F`, einer oder mehreren Ziffern und ` – ` beginnt, oder vor der nächsten Zeile, die
  mit `## ` beginnt, sonst am Dateiende.
- **`Teil <k>`:** beginnt an der Zeile der Frage, die mit `- Teil <k> – ` beginnt. Er endet vor der nächsten Zeile
  der Frage, die mit `- Teil `, einer oder mehreren Ziffern und ` – ` beginnt, sonst am Ende der Frage.
  **`head`:** von der ersten Zeile der Frage bis vor ihren ersten Teil (ohne Teil: die ganze Frage).
- **Plan-Zeilen:** jede Tabellenzeile, die `<Text>` enthält. Diese Zeilen müssen nicht nebeneinander stehen.
- Findet eine Form nichts, scheitert der Block mit `Adresse nicht gefunden: <was>`. `<was>` ist der Teil der
  Adresse, der nichts fand, in einer dieser Formen: `Abschnitt <Nummer>`, `Name "<Name>"`, `Frage F<n>`,
  `Teil <k>`, `Plan-Text "<Text>"`, `zeilen <a>-<b>`, `Typ <Typ>`, `Mitglied <Mitglied>` bzw.
  `Mitglied <Mitglied>(<Parametertypen>)` (4.11).

**Text eines Bereichs:** Ein zusammenhängender Bereich von Zeile `<a>` bis `<b>` ist die Zeichenfolge vom ersten
Zeichen der Zeile `<a>` bis einschließlich des Zeilenumbruchs nach Zeile `<b>`, falls es diesen gibt. Bei
Plan-Zeilen ist jede Zeile ein eigenes Stück (mit ihrem Zeilenumbruch, falls vorhanden).

### 4.4 Blöcke

Ein Block besteht aus drei Markierungszeilen und zwei Texten:

```
<<<<<<< SEARCH
<Suchtext: eine oder mehrere Zeilen>
=======
<Ersatztext: null oder mehr Zeilen>
>>>>>>> REPLACE
```

- Die Markierungszeilen bestehen genau aus diesen Zeichen, ohne Leerraum davor oder danach.
- Der **Suchtext** sind die Zeilen zwischen `<<<<<<< SEARCH` und `=======`, verbunden mit `\n`, ohne `\n` am Ende.
- Der **Ersatztext** sind die Zeilen zwischen `=======` und `>>>>>>> REPLACE`, ebenso verbunden.
- Ein Block **ersetzt** den Suchtext durch den Ersatztext. Ist der Ersatztext leer, löscht der Block den Suchtext.
  Einfügen heißt: ein kurzer Suchtext als Anker, und der Ersatztext enthält den Anker und den neuen Text.
- Text in den Blöcken wird nie ausgewertet: Kein Zeichen hat eine Sonderbedeutung, und es gibt kein Escaping.
- **Syntaxfehler** (Gründe in 4.1):
  - ein Suchtext, der nach dem Verbinden leer ist: keine Zeile oder genau eine leere Zeile zwischen
    `<<<<<<< SEARCH` und `=======`;
  - innerhalb eines Blocks eine Zeile `<<<<<<< SEARCH`, ein zweites `=======`, oder `>>>>>>> REPLACE` vor
    `=======`;
  - das Ende der Liste, bevor `>>>>>>> REPLACE` kam.

  Folge: Eine Zeile, die genau `<<<<<<< SEARCH`, `=======`, `>>>>>>> REPLACE`, `<<<<<<< TEXT` oder `>>>>>>> TEXT`
  lautet (*Markierungszeile*), kann weder im Such- noch im Ersatztext noch im Text einer Aktion stehen. Steht sie
  dort, ist das der Syntaxfehler `Markierung an falscher Stelle`. Eine solche Stelle ändert man mit einem anderen
  Werkzeug.

Diese Form ähnelt den SEARCH/REPLACE-Blöcken, die KI-Werkzeuge verbreitet benutzen. Sprachmodelle schreiben sie
ohne weitere Erklärung.

### 4.5 Bedeutung

- **Reihenfolge:** Die Blöcke wirken in der Reihenfolge der Liste. Jeder Block sieht den Stand nach allen
  vorigen gelungenen Blöcken.
- **Bereich je Block:** Vor jedem Block wird die Adresse der letzten Adresszeile davor auf dem aktuellen Stand
  ausgewertet (4.3). Verschiebt ein Block Zeilen, stimmt der Bereich des nächsten Blocks trotzdem.
  *Klarstellung:* Bei `zeilen <a>-<b>` gelten die Zahlen für den aktuellen Stand, nicht für die Datei vor der
  Liste. Wer mehrere Blöcke mit Zeilennummern in dieselbe Datei schreibt, ordnet sie deshalb von unten nach oben.
- **Genau einmal:** Der Suchtext muss im Text des Bereichs **genau einmal** vorkommen. Gezählt wird jede
  Startposition, an der er vollständig im Bereich (bei Plan-Zeilen: vollständig in einer Zeile) steht; Vorkommen
  dürfen sich überlappen.
  - Beispiel: Bereich `aXa`, Suchtext `a` → zweimal → der Block scheitert.
  - Beispiel: Bereich `aaa`, Suchtext `aa` → zweimal (ab dem 1. und dem 2. Zeichen) → der Block scheitert.
  - Gegenbeispiel: Bereich `abc`, Suchtext `bc` → einmal → der Block gelingt.
- Verglichen wird Zeichen für Zeichen, ohne Ausnahme für Leerraum, Groß- und Kleinschreibung oder
  Unicode-Normalform.
- **Alles oder nichts:** Scheitert mindestens ein Block, schreibt `ippgen` **keine** Zieldatei. Damit möglichst
  alle Fehler in einem Lauf sichtbar werden, prüft es die übrigen Blöcke trotzdem: Ein gescheiterter Block ändert
  den Stand nicht, und die folgenden Blöcke laufen auf dem Stand ohne ihn.
- Gelingt jeder Block (und fehlt `--dry-run`), schreibt `ippgen` am Ende jede Zieldatei, deren Stand sich
  geändert hat, genau einmal, so:
  1. Jeder neue Stand kommt zuerst in eine neue Datei im Ordner der Zieldatei. Sie bekommt die Zugriffsrechte der
     Zieldatei, wo das Dateisystem solche Rechte kennt (POSIX).
  2. Gelingt das für alle, ersetzt je eine Umbenennung die Zieldatei (wo möglich atomar).
  3. Scheitert Schritt 1, löscht `ippgen` die neuen Dateien wieder, keine Zieldatei ist geändert, und es meldet
     `SCHREIBEN  <Pfad>  <Grund>` und `nichts geschrieben: 1 Fehler` (Exit-Code 1).
  4. Scheitert eine Umbenennung in Schritt 2, meldet es `SCHREIBEN  <Pfad>  <Grund>` und
     `teilweise geschrieben: <d> von <m> Dateien` (Exit-Code 1). Die schon umbenannten Dateien bleiben geändert;
     die übrigen neuen Dateien löscht `ippgen`.
  5. In `SCHREIBEN  <Pfad>  <Grund>` ist `<Pfad>` der echte Pfad der Zieldatei (4.2) und `<Grund>` der einfache
     Name der Java-Ausnahme, `: ` und ihre Meldung.

  *Klarstellung zu den Schritten 1 bis 4:* Über mehrere Dateien hinweg ist Alles-oder-nichts nur bis Schritt 1
  garantiert.
- Eine Zieldatei, die nicht existiert, lässt jeden Block unter ihrer Adresse mit `Datei fehlt` scheitern. Stufe 1
  legt keine Dateien an.

### 4.6 Kodierung und Zeilenenden der Zieldateien

- Zieldateien werden als UTF-8 gelesen. Ist eine Datei kein gültiges UTF-8, scheitert jeder Block unter ihrer
  Adresse mit `kein UTF-8`.
- Ein BOM am Dateianfang bleibt erhalten und gehört nicht zum Stand.
- **Zeilenenden:**
  Genau einer dieser drei Fälle trifft zu:
  - *Nur `\n`:* Die Datei enthält kein `\r`. Es bleibt bei `\n`. Das gilt auch für eine Datei ohne jeden
    Zeilenumbruch.
  - *Nur `\r\n`:* Die Datei enthält `\r`, auf jedes `\r` folgt `\n`, und vor jedem `\n` steht `\r`. `ippgen`
    arbeitet auf einem Stand, in dem jedes `\r\n` ein `\n` ist, und schreibt die Datei mit `\r\n` zurück.
  - *Gemischt:* jede andere Datei, also auch eine mit einem `\r` ohne folgendes `\n` (mit oder ohne `\r\n` daneben).
    Jeder Block unter ihrer Adresse scheitert mit `gemischte Zeilenenden`.
- *Folge:* `ippgen` behandelt das Dateiende nicht gesondert. Ob die Datei danach mit einem Zeilenumbruch endet,
  ergibt sich allein aus den Ersetzungen. Beispiel: Stand `x\ny` (ohne Umbruch am Ende), Suchtext `y`, leerer
  Ersatztext → Stand `x\n`, die Datei endet danach mit Umbruch.

### 4.7 Neuumbruch

Die Regel für Markdown-Dateien im Projekt ist: höchstens 120 Zeichen je Zeile, Tabellen ausgenommen, und nur
geänderte Absätze neu umbrechen. Heute erledigen die Skripte das von Hand. `umbruch <n>` übernimmt es.

- `umbruch <n>` wirkt nur auf Zieldateien mit der Endung `.md`. Bei anderen Dateien wird nicht umbrochen, und die
  `ok`-Zeile des Blocks trägt den Zusatz `(kein Umbruch: keine .md-Datei)`, sobald der Block bei eingeschaltetem
  `umbruch <n>` irgendeine Datei ohne Endung `.md` ändert (bei `verschiebe` auch, wenn nur eine der beiden Dateien
  so endet).
- Die Einstellung gilt ab ihrer Zeile bis zur nächsten Umbruchzeile, auch über Adresszeilen hinweg. Vor der ersten
  Umbruchzeile gilt `umbruch aus`.

**Absätze:** `ippgen` teilt den Stand nach jedem gelungenen Block so in Absätze ein, Zeile für Zeile von oben:
- Eine Zeile ist *ausgeschlossen*, wenn sie leer ist oder nur aus Leerraum besteht, eine Code-Zeile, eine
  Überschrift (eine bis sechs `#` und ein Leerzeichen) ist, oder wenn ihr Text nach der Einrückung mit `>` oder
  `|` beginnt (damit auch jede eingerückte Tabellenzeile). Eine ausgeschlossene Zeile gehört zu keinem Absatz und
  schließt den offenen Absatz.
- Eine Zeile *beginnt einen Punkt*, wenn ihr Text nach der Einrückung mit `- `, `* `, `+ ` oder einer oder
  mehreren Ziffern und `. ` beginnt. Sie schließt den offenen Absatz und öffnet einen neuen.
- Jede andere Zeile wird an den offenen Absatz angehängt, wenn dieser genau eine Zeile hat oder wenn ihre
  Einrückung gleich der Einrückung der zweiten Zeile des Absatzes ist. Sonst schließt sie den offenen Absatz und
  öffnet einen neuen.

**Welche Absätze:** Neu umbrochen wird jeder Absatz, der mindestens eine *geänderte Zeile* enthält. Geändert sind
die Zeilen, auf denen nach dem Block ein Zeichen des Ersatztexts steht. Bei leerem Ersatztext ist es die Zeile, auf
der das Zeichen direkt nach der Löschstelle steht (am Dateiende: die letzte Zeile). Andere Absätze bleiben Zeichen
für Zeichen gleich. Ein Absatz mit einer Zeile, die mit zwei Leerzeichen endet (harter Umbruch), wird nie neu
umbrochen.

**Umbrechen:**
- Die *Wörter* des Absatzes sind seine Zeichenfolgen ohne Leerraum, nach Entfernen des Zeilenanfangs der ersten
  Zeile (Einrückung und ggf. Aufzählungszeichen samt folgendem Leerzeichen) und der Einrückung jeder weiteren
  Zeile.
- Die erste neue Zeile beginnt mit dem entfernten Anfang der ersten Zeile, Zeichen für Zeichen kopiert. Jede
  weitere neue Zeile beginnt mit der *Folgeeinrückung*:
  - bei mindestens zwei Zeilen: die Leerraumzeichen am Anfang der zweiten Zeile vor dem Umbruch, unverändert
    kopiert (Tabulatoren bleiben Tabulatoren);
  - bei einer Zeile, die einen Punkt beginnt: so viele Leerzeichen, wie ihr Anfang samt Aufzählungszeichen und
    folgendem Leerzeichen Zeichen hat;
  - sonst: die Leerraumzeichen am Anfang der ersten Zeile, unverändert kopiert.
- *Geschützt* ist ein Wort, das genau `-`, `*`, `+` oder `>` ist, das mit `#`, `|` oder ` ``` ` beginnt, das aus
  einer oder mehreren Ziffern und `.` besteht, oder das mit `**F` und einer Ziffer beginnt.
- Die Wörter werden der Reihe nach verteilt, mit genau einem Leerzeichen dazwischen:
  1. Die aktuelle Zeile wird mit dem nächsten Wort fortgesetzt, solange sie danach höchstens `<n>` Zeichen hat
     (einschließlich Anfang bzw. Folgeeinrückung). Eine Zeile bekommt immer mindestens ein Wort, auch wenn sie
     dadurch länger als `<n>` wird.
  2. Passt das nächste Wort nicht mehr, beginnt eine neue Zeile. Wäre ihr erstes Wort geschützt, wandert vorher
     das letzte Wort der aktuellen Zeile an den Anfang der neuen Zeile; das wiederholt sich, solange das erste
     Wort der neuen Zeile geschützt ist.
  3. Würde dabei eine Zeile leer, bleibt der ganze Absatz unverändert, und es kommt eine Warnung (4.8).
  4. Danach wird die neue Zeile nach Schritt 1 weiter gefüllt.
- *Folge:* Getrennt wird nur an Leerraum, auch innerhalb eines Backtick-Paars mit Leerzeichen. Mehrfacher Leerraum
  zwischen Wörtern wird zu einem Leerzeichen, auch innerhalb eines Backtick-Paars.

### 4.8 Rückmeldung

Alle Zeilen gehen auf die Standardausgabe. Felder sind durch genau zwei Leerzeichen getrennt, ohne Auffüllen.
`<i>` ist die Nummer des Blocks in der Liste (ab 1), `<Adresse>` der Text der Adresszeile ohne `@ `.

| Zeile | Form |
|---|---|
| Block gelungen | `ok  <i>  <Adresse>  Z. <Zeile>`; bei `kopiere`/`verschiebe` danach zwei Leerzeichen und `→ <Ziel>` (4.10); bei einer Nicht-`.md`-Datei mit `umbruch <n>` danach zwei Leerzeichen und der Zusatz aus 4.7; beides in dieser Reihenfolge |
| Block gescheitert | `FEHL  <i>  <Adresse>  <Grund>` |
| Warnung | `WARN  <i>  Z. <Zeile>  <Text der Warnung>` |
| Schluss, geschrieben | `geschrieben: <d> Dateien, <b> Blöcke` |
| Schluss, `--dry-run` ohne Fehler | `geprüft: <b> Blöcke, nichts geschrieben (--dry-run)` |
| Schluss, Fehler | `nichts geschrieben: <f> Fehler` |
| Schreibfehler (4.5) | `SCHREIBEN  <Pfad>  <Grund>`, danach die Schlusszeile aus 4.5 |
| Syntaxfehler (Exit-Code 2) | nur die eine Zeile `SYNTAX  Z. <Zeile der Liste>  <Grund>` |
| falsche Argumente (Exit-Code 2) | nur die eine Zeile `ARGUMENTE  <Grund>`; `<Grund>` ist einer von: `Befehl fehlt`, `unbekannter Befehl: <x>`, `unbekannte Option: <x>`, `--root ohne Ordner`, `--allow ohne Ordner`, `--root mehrfach`, `Liste fehlt`, `Argument nach der Liste: <x>`, `kein Ordner: <x>` (auch für ein `--root`/`--allow`, das es nicht gibt), `Liste nicht lesbar: <x>`; `<x>` ist das betroffene Argument |

- Die Wörter `Dateien`, `Blöcke` und `Fehler` stehen immer so, auch bei der Zahl 1.
- Je Block gibt es genau eine `ok`- oder `FEHL`-Zeile, in der Reihenfolge der Blöcke. Warnungen eines Blocks
  stehen direkt nach seiner `ok`-Zeile: zuerst die zu Zeilen der Zieldatei der Adresszeile, danach die zu Zeilen
  in der Zieldatei von `<Ziel>` (4.10); innerhalb jeder Gruppe aufsteigend nach `Z.`, bei gleicher Zeile zuerst
  die Längenwarnung.
- **Zeilennummern** (`Z. <Zeile>`) gelten für den Stand direkt nach diesem Block, einschließlich Neuumbruch.
  - In der `ok`-Zeile: die Zeile, auf der danach das erste Zeichen des Ersatztexts steht; ist dieses Zeichen
    Leerraum oder ein Zeilenumbruch, den der Neuumbruch entfernt hat, die Zeile des ersten Worts danach im selben
    Absatz, und gibt es dort
    keins, die letzte Zeile dieses Absatzes. Bei leerem Ersatztext:
    die Zeile des Zeichens direkt nach der Löschstelle; steht danach keines, die letzte Zeile; ist der Stand
    leer, `Z. 1`.
  - Bei `Absatz nicht umbrochen`: die erste Zeile des Absatzes.
- **Warnungen:**
  - `<Länge> Zeichen (> 120)` für jede geänderte oder neu umbrochene Zeile einer `.md`-Datei mit mehr als 120
    Zeichen, deren Text nach der Einrückung nicht mit `|` beginnt (also auch keine eingerückte Tabellenzeile). Die
    Grenze ist immer 120, unabhängig von `umbruch <n>`.
  - `Absatz nicht umbrochen (Markdown-Struktur)` im Fall am Ende von 4.7.
  - Eine Warnung lässt den Block nicht scheitern.
- **Gründe** für `FEHL`: `Adresse nicht gefunden: <was>` (4.3), `Name mehrdeutig: Z. <Zeilen>`, `Suchtext 0-mal
  im Bereich <Lage>` mit optionalem Zusatz (unten), `Suchtext <k>-mal im Bereich: Z. <Zeilen>`, `Datei fehlt`,
  `Datei nicht lesbar`, `kein UTF-8`, `gemischte Zeilenenden`, `Pfad außerhalb von --root und --allow`,
  `kein JDK: Modul jdk.compiler fehlt` (nur bei Java-Adressen, wenn `ippgen` ohne JDK läuft); aus 4.10:
  `Aktion braucht genau eine Plan-Zeile: Z. <Zeilen>`, `ans ende: schließende Klammer nicht allein auf ihrer
  Zeile`, `ans ende nur für Java-Typen`, `Ziel liegt im Bereich`; aus 4.11: `Java nicht lesbar: Z. <Zeile>`,
  `Deklaration teilt eine Zeile mit anderem Code`.
  - **`Ziel: `** steht vor jedem Grund, der beim Bestimmen von Datei, Bereich oder Einfügestelle des `<Ziel>` einer
    Aktion entsteht (4.2, 4.3, 4.6, 4.10 *Ganze Zeilen* und *Lage von `ans ende`*, 4.11), z.B.
    `Ziel: Adresse nicht gefunden: Typ LexerState`. `Ziel liegt im Bereich` steht ohne `Ziel: `. Scheitern Bereich
    und Ziel, meldet `ippgen` nur den Grund des Bereichs.
  - `<Zeilen>`: Zeilennummern, aufsteigend, jede höchstens einmal, getrennt durch `, `. Bei `Suchtext <k>-mal` ist
    es die Zeile des ersten Zeichens jedes Vorkommens; `<k>` zählt alle Vorkommen, auch wenn zwei in derselben
    Zeile beginnen.
  - `<Lage>`: `(Z. <a>–<b>)` für einen zusammenhängenden Bereich, `(Plan-Zeilen <Zeilen>)` für Plan-Zeilen,
    `(leere Datei)` für eine Zieldatei ohne Zeichen.
  - **Zusatz bei 0-mal**, damit ein Tippfehler ohne erneutes Lesen auffällt: `; nächste: Z. <z>: <Zeile>`. Dazu
    nimmt `ippgen` den Suchtext bis vor sein erstes `\n` und sucht den längsten Anfang davon, der in einer Zeile
    des Bereichs irgendwo vorkommt. `<z>` ist die erste solche Zeile, `<Zeile>` ihr Text, gekürzt auf 120 Zeichen.
    Kommt nicht einmal das erste Zeichen vor, entfällt der Zusatz.
- `ippgen` gibt sonst nie Inhalt einer Zieldatei aus.

### 4.9 Beispiel

Liste:

```
@ spec 10.6 "Use of its own class"
umbruch 120
<<<<<<< SEARCH
has the zero value
=======
keeps its zero value
>>>>>>> REPLACE
@ q F124 20
<<<<<<< SEARCH
- Option B –
=======
- Option B (recommended) –
>>>>>>> REPLACE
```

Mögliche Rückmeldung (Zeilennummern und Treffer sind für das Beispiel erfunden):

```
ok  1  spec 10.6 "Use of its own class"  Z. 3561
FEHL  2  q F124 20  Suchtext 2-mal im Bereich: Z. 9120, 9177
nichts geschrieben: 1 Fehler
```

Block 1 hätte gelingen können, aber weil Block 2 scheitert, schreibt `ippgen` nichts. Block 2 braucht einen
längeren Suchtext oder einen engeren Bereich.

Gegenbeispiel (Syntaxfehler, Exit-Code 2, nichts wird geprüft):

```
<<<<<<< SEARCH
x
=======
y
>>>>>>> REPLACE
```

Rückmeldung: `SYNTAX  Z. 1  Block vor der ersten Adresszeile`.

### 4.10 Aktionen ohne Suchtext

**Zweck:** Ein Agent soll ganze Teile ändern können, ohne alten Text abzuschreiben. Ein SEARCH/REPLACE-Block
wiederholt den alten Text; eine Aktion nennt nur, was mit dem ganzen Bereich geschieht. Beispiel: Eine Methode mit
30 Zeilen zu löschen kostet als Block die 30 Zeilen, als Aktion eine Zeile. Eine Methode zu verschieben kostet als
Blöcke die Methode zweimal (löschen und einfügen), als Aktion eine Zeile.

**Aktionszeilen** (jeweils genau so, ab dem ersten Zeichen der Zeile; `<Ziel>` siehe unten):

| Aktionszeile | braucht Text | Wirkung |
|---|---|---|
| `ersetze` | ja | ersetzt alle Zeilen des Bereichs durch den Text |
| `davor` | ja | fügt den Text vor der ersten Zeile des Bereichs ein |
| `danach` | ja | fügt den Text nach der letzten Zeile des Bereichs ein |
| `ans ende` | ja | fügt den Text am Ende des Bereichs ein (Lage: unten) |
| `lösche` | nein | löscht alle Zeilen des Bereichs |
| `kopiere davor <Ziel>`, `kopiere danach <Ziel>`, `kopiere ans ende <Ziel>` | nein | fügt die Zeilen des Bereichs bei `<Ziel>` ein, wie `davor`, `danach` bzw. `ans ende` mit diesem Text |
| `verschiebe davor <Ziel>`, `verschiebe danach <Ziel>`, `verschiebe ans ende <Ziel>` | nein | wie `kopiere`, danach wie `lösche` für den Bereich |

- `<Ziel>` ist eine Adresse in einer der Formen aus 4.2, ohne `@ ` davor, mit denselben Regeln für Wörter. Ihr
  Pfad wird wie in 4.2 geprüft.
- **Text:** die Zeilen zwischen `<<<<<<< TEXT` und `>>>>>>> TEXT`. Diese beiden Zeilen folgen direkt auf die
  Aktionszeile, ohne Zeile dazwischen. Der Text muss mindestens eine Zeile haben (eine leere Zeile genügt), sonst
  ist es der Syntaxfehler `leerer Text` an der Zeile `>>>>>>> TEXT`.
- **Einfügen als ganze Zeilen:** Eingefügt werden immer ganze Zeilen, jede mit `\n` danach: bei `ersetze`,
  `davor`, `danach` und `ans ende` die Zeilen des Texts, bei `kopiere` und `verschiebe` die Zeilen des Bereichs.
  Endet die Zeile direkt vor der Einfügestelle ohne `\n` (letzte Zeile einer Datei ohne Umbruch am Ende), fügt
  `ippgen` zuerst ein `\n` an diese Zeile an.
- **Ganze Zeilen:** Jeder Bereich aus 4.3 und 4.11 besteht aus ganzen Zeilen. Bei Plan-Zeilen ist eine Aktion nur
  erlaubt, wenn die Adresse genau eine Zeile trifft, und ein `<Ziel>` der Form `plan <Text>` muss ebenfalls genau
  eine Zeile treffen; sonst scheitert sie mit `Aktion braucht genau eine Plan-Zeile: Z. <Zeilen>` (beim Ziel mit
  `Ziel: ` davor).
- **Lage von `ans ende`:**
  - bei einem Java-Typ: vor der Zeile mit seiner schließenden `}`. Steht auf dieser Zeile vor der `}` etwas
    anderes als Leerraum (z.B. `record P(int x) {}` oder `;}`), scheitert die Aktion mit `ans ende: schließende
    Klammer nicht allein auf ihrer Zeile`.
  - bei einem Java-Mitglied: nicht erlaubt; die Aktion scheitert mit `ans ende nur für Java-Typen`.
  - bei jedem anderen Bereich: nach der letzten Zeile des Bereichs, die nicht nur aus Leerraum besteht; gibt es
    keine, vor der ersten Zeile des Bereichs. Leere Zeilen am Ende des Bereichs bleiben nach dem eingefügten Text
    stehen.
  - Beispiel: `@ spec 10.6 unsafe_static` mit `ans ende` fügt einen neuen Punkt hinter den letzten Punkt dieses
    Unterteils ein, vor die Leerzeile, die ihn von der nächsten Überschrift trennt.
- **Leerzeilen beim Löschen:** Stehen nach `lösche` (auch nach dem Löschen bei `verschiebe`) zwei leere Zeilen
  direkt untereinander, die vorher durch den gelöschten Bereich getrennt waren, wird die untere entfernt. Sonst
  bleibt jede Zeile außerhalb des Bereichs, wie sie war.
- **`kopiere` und `verschiebe`:**
  1. Bereich und `<Ziel>` werden auf dem aktuellen Stand bestimmt.
  2. Liegt die Einfügestelle innerhalb des Bereichs oder direkt an seinem Rand in derselben Datei, scheitert die
     Aktion mit `Ziel liegt im Bereich`.
  3. Die Zeilen des Bereichs werden unverändert eingefügt: keine Anpassung der Einrückung, keine Imports, keine
     Anpassung von `,` und `;` (z.B. zwischen Enum-Konstanten). Fehler daraus zeigt der nächste Lauf von
     `./gradlew`.
  4. Bei `verschiebe` werden danach **genau die in Schritt 1 bestimmten Zeilen** gelöscht; der Bereich wird nicht
     neu bestimmt. Lag die Einfügestelle in derselben Datei vor diesen Zeilen, sind ihre Nummern um die Zahl der
     eingefügten Zeilen gewachsen. *Klarstellung:* So löscht `verschiebe` immer das Original, auch wenn die Kopie
     dieselbe Adresse hat (z.B. beim Umordnen zweier Methoden mit `verschiebe davor java <Pfad> <Typ>#<andere>`).
- **Rückmeldung:** `Z. <Zeile>` in der `ok`-Zeile ist die erste eingefügte Zeile, bei `kopiere` und `verschiebe`
  in der Zieldatei von `<Ziel>` (Form der Zeile: 4.8). Bei `lösche` gilt die Regel für leeren Ersatztext aus 4.8.
- **Neuumbruch (4.7):** Als geänderte Zeilen gelten die eingefügten Zeilen; bei `lösche` die Zeile nach der
  Löschstelle; bei `verschiebe` beides, jeweils in seiner Datei. `WARN`-Zeilen zu Zeilen in der Zieldatei von
  `<Ziel>` enden mit zwei Leerzeichen und `in <Ziel>`, wenn diese Datei nicht die Zieldatei der Adresszeile ist.
- Mehrere Aktionen unter derselben Adresszeile sind erlaubt. Jede bestimmt den Bereich neu (4.5). Nach `ersetze`,
  `lösche` oder `verschiebe` kann die Adresse auf nichts mehr zeigen; dann scheitern die folgenden Blöcke dieser
  Adresse mit `Adresse nicht gefunden`.

### 4.11 Java-Adressen

**Gleiche Schreibweise wie beim Lesen:** Java-Adressen schreiben Typ und Mitglied so wie `graph_read` von DevTools
seine Knoten: `IppLexer`, `IppLexer#number`, `IppLexer#<init>`, `IppLexer#open(SourceFile,DiagnosticReporter)`.
Was ein Agent mit `graph_read(node=["IppLexer#number"])` gelesen hat, ändert er mit
`@ java <Pfad> IppLexer#number`. Zwei Unterschiede zu `graph_read`, beide zur Sicherheit:
- `graph_read` liefert ohne `(…)` alle Überladungen. `ippgen` verlangt dann eine eindeutige Adresse (Regeln:
  *Treffer und Überladungen*). Die volle
  Adresse steht in der Kopfzeile der Ausgabe von `graph_read` und kann übernommen werden.
- Der Bereich hat zwei Größen (unten): Der *Kernbereich* sind genau die Zeilen, die `graph_read` für ein Mitglied
  zeigt (ab der ersten Annotation, ohne Javadoc; geprüft am 19.11.2026: `IppLexer#open` beginnt bei `@Override`).
  So ersetzt `ersetze` genau den gelesenen Text, und der Javadoc bleibt stehen.

- **Lesen der Datei:** `ippgen` zerlegt vor jedem Block den aktuellen Stand der Datei mit dem Parser des JDK
  (Abschnitt 3), ohne Typen aufzulösen. Meldet der Parser einen Fehler, scheitert der Block mit
  `Java nicht lesbar: Z. <Zeile>` (die Zeile des ersten Fehlers).
- **`<Typ>`:** der einfache Name eines Typs auf oberster Ebene der Datei (Klasse, Interface, Enum, Record,
  Annotation). Ein Mitgliedstyp wird mit den einfachen Namen aller umgebenden Typen geschrieben, von außen nach
  innen, getrennt durch `.` (`Außen.Innen`); `Innen` allein trifft ihn nicht. Lokale und anonyme Klassen haben
  keine Adresse. Gibt es den Typ nicht: `Adresse nicht gefunden: Typ <Typ>`.
- **`<Mitglied>`:** der Name einer Methode, eines Felds oder einer Enum-Konstante des Typs, oder `<init>` für einen
  Konstruktor. Ein geschachtelter Typ ist kein Mitglied (er wird als `<Typ>` geschrieben). Initialisierungsblöcke
  haben keine Adresse. Gibt es das Mitglied nicht: `Adresse nicht gefunden: Mitglied <Mitglied>`; mit `(…)`:
  `Adresse nicht gefunden: Mitglied <Mitglied>(<Parametertypen>)`, so wie in der Adresse geschrieben.
- **`(<Parametertypen>)`:** je Parameter sein Typ, getrennt durch `,` **ohne** Leerzeichen; `()` für keinen
  Parameter. Jeder Typ wird so geschrieben:
  - ohne Leerraum, ohne `final` und ohne Annotationen;
  - ohne Typargumente: `<…>` samt Inhalt entfällt (`List<Token>` → `List`);
  - nur der einfache Name, ohne Paket und ohne äußere Typen (`java.util.List` → `List`, `Map.Entry` → `Entry`);
  - Array-Klammern hinter dem Parameternamen gehören zum Typ (`int a[]` → `int[]`);
  - Varargs: der Elementtyp mit `...` oder mit `[]`; beides passt (`String... args` → `String...` oder
    `String[]`).

  Beispiel: `LexerState#matchAll(char[],int)`.
- **Treffer und Überladungen:**
  - `(…)` passt nur auf Methoden und Konstruktoren. Es muss genau eine passen; passen mehrere (z.B. `f(a.List)` und
    `f(b.List)` ergeben beide `f(List)`), scheitert der Block mit `Name mehrdeutig: Z. <Zeilen>`.
  - Ohne `(…)`: Gibt es ein Feld oder eine Enum-Konstante dieses Namens, ist es der Treffer. Sonst muss der Name
    genau eine Methode bzw. genau einen Konstruktor treffen; trifft er mehrere, scheitert der Block mit
    `Name mehrdeutig: Z. <Zeilen>`.
  - `<Zeilen>` sind hier die ersten Zeilen der Kernbereiche der Kandidaten.
- **Ein Feld mit mehreren Variablen** (`int a, b;`): `#a` und `#b` meinen beide die ganze Deklaration.
- **Kernbereich eines Typs oder Mitglieds:** ganze Zeilen, von der Zeile seines ersten Tokens (erste Annotation,
  sonst erster Modifizierer, sonst erstes Token der Deklaration) bis zur Zeile seines letzten Zeichens (`}` bzw.
  `;`; bei einer Enum-Konstante ihr letztes Zeichen; ein `,` oder `;` danach auf derselben Zeile gehört mit dazu).
- **Voller Bereich:** der Kernbereich und davor der Javadoc-Kommentar, wenn zwischen dem Ende des letzten `/**`-
  Kommentars vor dem ersten Token und diesem Token nur Leerraum steht. Andere Kommentare davor (`//`, `/* */`)
  gehören nie dazu; `/**/` ist kein Javadoc-Kommentar.
- **Gleiche Namen:** Gibt es ohne `(…)` mehrere Felder oder Enum-Konstanten dieses Namens (nur in fehlerhaftem
  Java möglich, das der Parser noch annimmt), scheitert der Block mit `Name mehrdeutig: Z. <Zeilen>`.
- **Welche Größe wofür:**

| Block | Bereich |
|---|---|
| `ersetze` | Kernbereich |
| SEARCH/REPLACE (4.4) | voller Bereich (so ist auch der Javadoc mit kurzem Suchtext erreichbar) |
| `davor`, `danach`, `lösche`, `kopiere`, `verschiebe` | voller Bereich (der Javadoc wandert mit) |
| `ans ende` (nur Typen) | Lage nach 4.10 |
| `<Ziel>` mit `davor`/`danach` | voller Bereich des Ziels |

- **Geteilte Zeilen:** Kommentare zählen nicht als anderer Code; ein Kommentar auf der ersten oder letzten Zeile
  gehört mit zum Bereich (z.B. `int x; // Grund`). Steht auf der ersten Zeile vor dem Anfang oder auf der letzten
  Zeile nach dem Ende anderer Code (außer `,`, `;`, Leerraum und Kommentaren), scheitert der Block mit
  `Deklaration teilt eine Zeile mit anderem Code`. Beispiel: In `int a; int b;` auf einer Zeile hat weder `#a`
  noch `#b` einen Bereich. Geprüft wird der Bereich, den der Block benutzt (Tabelle *Welche Größe wofür*); für
  `ans ende` und für jedes `<Ziel>` ist das der volle Bereich.
- Innerhalb eines Java-Bereichs wirken auch SEARCH/REPLACE-Blöcke (4.4); ihr Suchtext muss nur in diesem Mitglied
  eindeutig sein und kann deshalb kurz sein.

**Beispiel** (Pfade gekürzt; `…` ist ein Platzhalter):

```
@ java src/main/java/…/frontend/ipp/IppLexer.java IppLexer#number
ersetze
<<<<<<< TEXT
  private void number() {
    …
  }
>>>>>>> TEXT
@ java src/main/java/…/frontend/ipp/IppLexer.java IppLexer#hexDigits
verschiebe ans ende java src/main/java/…/frontend/LexerState.java LexerState
@ spec 10.6 unsafe_static
ans ende
<<<<<<< TEXT
- **…** …
>>>>>>> TEXT
```

## 5. Anbindung über DevTools (lokal)

- Ein DevTools-Skriptmodul `ippgen` (Groovy) mit dem Tool `ippgen_edit`:
  - Parameter: `liste` (Text der Liste), `worktree` (Ordner), `dryRun` (ja/nein, Standard nein), `allow`
    (Ordnerliste, optional).
  - Es startet `<worktree>/generator/build/install/ippgen/bin/ippgen.bat edit --root <worktree> [--allow
    <Ordner>]… [--dry-run] -` (alle Optionen vor `-`) mit der Liste auf der Standardeingabe, in UTF-8, und gibt die
    Rückmeldung aus 4.8 und den Exit-Code zurück.
  - Fehlt das Startskript, meldet es: `zuerst ./gradlew :generator:installDist im Worktree`.
- Gewinn gegenüber einer Datei plus Shell-Aufruf: ein Schritt statt zwei.
- Das Modul ist eine lokale Einrichtung beim Besitzer. Ohne DevTools ruft man `ippgen` direkt in der Shell auf.

## 6. Tests

JUnit-Tests im Teilprojekt, je Regel mindestens ein Beispiel und ein Gegenbeispiel:
- Liste lesen: `\r\n`, `\n`, BOM, einzelnes `\r`; jede Zeilenart aus 4.1; jeder Syntaxfehler aus 4.1, 4.2 und 4.4.
- Adresszeilen: jede Form aus 4.2; Wörter in `"…"`, fehlendes schließendes `"`; `./spec`; Pfad mit `..` außerhalb
  von `--root`; zwei Adressen auf dieselbe Datei teilen einen Stand.
- Bereiche: jede Form aus 4.3 an kleinen Beispieldateien, darunter `10.6` gegen `10.60` und `10.6.1`, Überschrift
  in einem Code-Block, genauer Treffer gegen Präfix, mehrdeutiger Name, Rangstufen, Plan-Zeilen, die nicht
  nebeneinander stehen, ungültige `zeilen`.
- Genau einmal: die drei Beispiele aus 4.5; Vorkommen, das über den Bereich hinausreicht.
- Alles oder nichts: ein gescheiterter Block in einer Liste mit mehreren Dateien → keine Datei geändert (Inhalt und
  Änderungszeit); die übrigen Blöcke werden trotzdem gemeldet.
- Reihenfolge: zweiter Block sieht den ersten; `zeilen` nach einem Block, der Zeilen einfügt.
- Kodierung: `\r\n`, `\n`, gemischt, einzelnes `\r`; BOM; ungültiges UTF-8; Dateiende mit und ohne Umbruch.
- Neuumbruch: Fließtext, Aufzählungspunkt mit Folgezeilen und mit einer Zeile, Tabelle, Code-Block, `>`-Zeile,
  harter Umbruch, langes Wort, Schutz der Markdown-Struktur, Nicht-`.md`-Datei, leerer Ersatztext.
- Rückmeldung: jede Zeilenart aus 4.8; Zusatz bei 0-mal; Exit-Codes 0, 1, 2.
- Aktionen: jede Aktion aus 4.10 an Markdown und Java; `ans ende` je Bereichsart, auch die beiden Fehlerfälle;
  Leerzeilen beim Löschen; `kopiere`/`verschiebe` innerhalb einer Datei und zwischen zwei Dateien; `Ziel liegt im
  Bereich`; Plan-Adresse mit mehreren Zeilen; jeder Syntaxfehler zu `TEXT`.
- Java-Adressen: Typ, geschachtelter Typ, Methode, Feld, Enum-Konstante, Konstruktor `<init>`; Überladung mit
  und ohne `(…)`; Typargumente und Varargs in `(…)`; Javadoc und Annotationen im Bereich; Feld mit mehreren
  Variablen; geteilte Zeile; Datei mit Syntaxfehler; SEARCH/REPLACE innerhalb eines Mitglieds.

## 7. Folgen für andere Regeln

Alle vier Punkte sind freigegeben (Abschnitt 2, Punkt 5); die Ergänzung zu Python-Skripten in Punkt 1 gilt nach
Abschnitt 2, Punkt 6.

1. **`CLAUDE.md` 2.4** erlaubt Unteragenten nur bestimmte Befehle. Ergänzt wird ein Punkt: `ippgen` und das
   DevTools-Tool `ippgen_edit` sind erlaubt; *Prüfer-Unteragenten* benutzen beide nicht. Prüfer-Unteragenten sind
   die nur lesenden Prüfer aus `CLAUDE.md` 2.3, auch Nachprüfer und frische Leser nach `CLAUDE.md` 2.2; sie ändern
   keine Datei des Projekts (Projekt: das Repository und jeder seiner Worktrees). Dazu (Abschnitt 2, Punkt 6):
   Eigene Python-Skripte dürfen sie schreiben und ausführen, wenn diese keine Datei des Projekts ändern; außerhalb
   des Projekts dürfen die Skripte schreiben, z.B. im Temp-Ordner der Sitzung. Der genaue Wortlaut steht in
   `CLAUDE.md` 2.4.
2. **`CLAUDE.md` 2.6** nennt die Testzahlen von M0 (17 Tests). Die Tests des Teilprojekts kommen hinzu.
   Festgelegt: Sie werden in einer eigenen Zeile gemeldet
   ("Generator: N ausgeführt / M übersprungen / K fehlgeschlagen"),
   damit die Zahlen des Compilers vergleichbar bleiben. `m0check.py` im Ledger wird so angepasst, dass es beide
   getrennt zählt (Generator-Zahlen aus `generator/build/test-results/test/`).
3. **Lokale Sparregeln** (`rules-digest.md` und die Vorlagen im Ledger, Skill `ipp-m0-runde`): Der Satz
   "Änderungen bündelst du in einem eigenen Skript" wird zu "Änderungen schreibst du als eine Änderungsliste und
   wendest sie mit `ippgen_edit` an; ein eigenes Skript nur, wo die Liste nicht reicht".
4. **CI:** `junit-tests.yml` liest Testberichte nur aus `build/test-results/test/`. Fehlschläge des Teilprojekts
   lassen den Lauf trotzdem scheitern, erscheinen aber nicht im Bericht. Festgelegt: Das Pfadmuster `report_paths`
   in `junit-tests.yml` (bisher `build/test-results/test/TEST-*.xml`) wird zu
   `**/build/test-results/test/TEST-*.xml`.

## 8. Spätere Stufen (nicht Teil dieses Entwurfs)

In der Rangfolge der geschätzten Ersparnis:
- **Stufe 2 – Java aus `.gen`-Dateien:** AST aus ASDL (Records, `children()`, Printer, Gerüste der
  Analyzer-Schritte), dazu `src/main/resources/generatorFiles/` mit Ordnern nach Java-Paketen, `index.gen` und den
  Mitteln zur Wiederverwendung. Eigener Entwurf vor M3.
- **Stufe 3:** COFF/PE aus C-Structs, x86-64 aus der Opcode-Tabelle des Intel-Handbuchs, IR aus einer Tabelle.
- **Stufe 4:** HTML für den Leitfaden aus einer kurzen Quelle, nur wenn der Besitzer Leitfaden-Arbeit anordnet.
- **Auf Wunsch:** `ippgen edit --emit-python <Datei>` schreibt zusätzlich ein gleichwertiges Python-Skript.

**Platzhalter und Einfügestellen in allen Generatoren** (Anregung des Besitzers vom 19.11.2026, wörtlich: "man
will klassen ja nicht immer von grund auf neu bauen. Wäre es sinnvoll in das musster platzhalter für den zukunft
anzulegen oder zu sagen das es an bestimmte stellen insertiert werden soll? Und das man einzelne funktionen aus
klassen rausziehen kann. Wenn es sich lohnt soll das in alle generatoren wo es sich lohnt. Denk daran, die tools
sind vor allem für KI."). Bewertung des Bauenden:

- **Platzhalter im Voraus** legt kein Generator an, mit einer Ausnahme (Tabelle unten: `ippgen:cases`). Gründe:
  Strukturadressen (4.3, 4.11) erreichen fast jede Stelle ohne Marke (keine Adresse haben z.B.
  Initialisierungsblöcke und Deklarationen, die eine Zeile teilen; dort hilft ein SEARCH/REPLACE-Block); eine
  Marke müsste gepflegt werden, steht in jedem Kontext, der die Datei liest, und veraltet.
- **Einfügen an bestimmten Stellen und einzelne Funktionen herausziehen** leisten die Aktionen aus 4.10 mit den
  Adressen aus 4.3 und 4.11. Gelesen wird eine einzelne Funktion schon heute mit `graph_read` (`Typ#methode`).
- **Wo es sich lohnt, je Generator:**

| Generator | Strukturadressen und Aktionen | Marken im erzeugten Text |
|---|---|---|
| Änderungslisten (Stufe 1) | ja: Markdown (4.3), Java (4.11) | keine |
| Java aus `.gen` (Stufe 2), vollständig erzeugte Dateien | nicht nötig: Eine Änderung ist eine Zeile in der `.gen`-Datei und ein neuer Lauf | keine; erzeugte Dateien ändert niemand von Hand |
| Java-Gerüste (Stufe 2), einmal erzeugt, danach von Hand gefüllt | ja, wie Stufe 1 | **ja, eine Art:** `// ippgen:cases <Interface>` im `switch` eines Analyzer-Schritts. `ippgen cases <Pfad>` ergänzt dort für jeden Record des versiegelten Interfaces, der im `switch` fehlt, den Fall `case <Record> x -> throw new UnsupportedOperationException("TODO <Record>");`. Grund: Jeder neue AST-Knoten braucht in jedem Schritt einen neuen Fall, und ohne Werkzeug schreibt der Agent jeden einzeln. |
| `.gen`-Dateien selbst | ja: Adresse `@ gen <Pfad> <Eintrag>` (ein Eintrag samt Folgezeilen) | keine |
| HTML für den Leitfaden (Stufe 4) | ja, wenn Leitfaden-Arbeit kommt: Adresse über das `id`-Attribut eines Elements | keine |
| Python-Skripte im Ledger | nein: wenige, kleine Dateien | keine |

Die Zeilen für Stufe 2 und 4 werden in deren eigenen Entwürfen genau geregelt.

## 9. Offene Punkte für den Besitzer

Keine. Freigegeben am 19.11.2026 (Abschnitt 2, Punkt 5).
