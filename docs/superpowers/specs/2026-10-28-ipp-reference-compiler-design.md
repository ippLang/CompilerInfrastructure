# Referenz-Compiler für i++ – Entwurf

Stand: 28.10.2026 · Branch: `ipp-reference`

> **Art dieses Dokuments:** Arbeitsdokument im Sinn von Abschnitt 3.2, Regel 9. *Nicht verbindlich* heißt hier
> nur: Es legt **kein Sprachverhalten** fest. Was die Sprache i++ ist, legt allein
> `src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md` fest (im Folgenden *die Spec*).
>
> **Für den Bauenden verbindlich** sind Abschnitt 3, 3.1 und 3.2 (Rahmen, Ablauf, Schreibregeln), Abschnitt 5
> (Etappen und Fertig-Kriterien), Abschnitt 6 (Architektur), Abschnitt 7 (Tests) und Abschnitt 9 (Code-Stil).
> Frei ist nur, was Abschnitt 8 aufzählt. Jede andere Abweichung von diesem Dokument braucht vorher die
> Zustimmung des Besitzers.
>
> **Verhältnis zur Spec:** Widerspricht dieses Dokument der Spec, gilt die Spec. **Ausnahme:** Abschnitt 4 und die
> freigegebenen Zeilen aus Abschnitt 4.1 sind **Änderungsaufträge an die Spec**. Etappe M0 trägt sie in die Spec
> ein, danach gibt es keinen Widerspruch mehr. **Klarstellung:** Bis M0 abgeschlossen ist, wird nichts gebaut,
> was von Abschnitt 4 oder 4.1 abhängt. Das Anti-Ziel in Abschnitt 2 ("ein Verhalten, das nur in diesem
> Dokument steht") meint Verhalten, das **nach** M0 noch immer nur hier steht.
>
> **Freigabe:**
> - Entwurf als Ganzes: **ausstehend**
> - Vorschläge aus Abschnitt 4.1: **ausstehend**
> - Offene Fragen: in `docs/superpowers/specs/2026-10-28-open-questions.md` (F1–F36, K1–K4), **unbeantwortet**
>
> Nach einer Freigabe steht an der jeweiligen Stelle "erteilt am <Datum>" (`<Datum>` ist ein Platzhalter).
>
> **Begriffe in diesem Dokument:**
> - *Besitzer*: der Eigentümer des Projekts. Er entwirft die Sprache und trifft die Entscheidungen.
> - *Bauender*: wer den Referenz-Compiler nach diesem Dokument baut.
> - *Referenz-Compiler*: der Compiler auf dem Branch `ipp-reference`.
> - *Referenzparameter*: ein Parameter der Form `&T` (Spec 13.1). Das Wort *Referenz* allein wird in diesem
>   Dokument nicht benutzt.
> - *Stufe*: eine Stufe der Pipeline aus Abschnitt 6.1 (Lexer, Präprozessor, Parser …).
> - *Etappe*: einer der Arbeitsabschnitte M0 bis M12 aus Abschnitt 5.
>
> **Abschnittsnummern:** Eine Nummer ohne Zusatz ("Abschnitt 4.1") meint einen Abschnitt **dieses** Dokuments.
> Abschnitte der Spec heißen immer *Spec <Nummer>*, z.B. Spec 13.3 (`<Nummer>` ist ein Platzhalter).
>
> **Klarstellung zur Schreibweise:**
> - In allen Tabellen steht `\|` für das einzelne Zeichen `|` (senkrechter Strich). Der Backslash gehört nicht
>   dazu, Markdown braucht ihn nur, weil `|` sonst eine Spaltengrenze wäre. `\|\|` ist also der Operator `||`.
> - `…` (**ein** Zeichen, U+2026) steht in Beispielen für beliebigen passenden Inhalt, z.B. `u8"…"` für ein
>   beliebiges UTF-8-Literal oder `new i32[] {…}` für eine beliebige Liste von Startwerten. Die **drei** Punkte
>   `...` sind dagegen immer das Token `ELLIPSIS` für variable Typlisten.
> - Spitze Klammern sind in i++-Code immer echte Syntax (`Box<T>`, `<A...>`). Nur in Kommandozeilen und
>   Fließtext sind `<Name>` Platzhalter.

## 1. Worum es geht

Auf dem Branch `ipp-reference` entsteht ein **vollständiger Compiler für i++**: vom Quelltext bis zu einer
lauffähigen Windows-`.exe`. Der Branch ist eine **Vorlage**: Der Besitzer programmiert seinen eigenen Compiler
auf einem anderen Branch weiter und übernimmt von hier, was ihm gefällt. Übernommen wird nur in diese Richtung,
vom Referenz-Compiler zum Besitzer. Daraus folgt:

- Der Code muss **lesbar und nachvollziehbar** sein, nicht maximal schnell oder clever.
- Jede Stufe muss **für sich verständlich** sein, damit man sie einzeln übernehmen kann.
- Der Code folgt dem **Stil des Besitzers** (Abschnitt 9).

Es wird **alles selbst gebaut**, auch Objektdatei-Schreiber, Linker und Laufzeit. Laufzeit und
Standardbibliothek benutzen nach außen nur `kernel32.dll` von Windows. Ein Programm benutzt zusätzlich genau
die DLLs, die es selbst mit `DLL_PATH` angibt.

## 2. Ziele, Nicht-Ziele, Anti-Ziele

**Ziele**
- **Oberste Priorität: keine Abweichung von der Spec.** Die Spec ist verbindlich. Der Compiler nimmt genau die
  Programme an, die die Spec erlaubt, lehnt genau die ab, die sie verbietet, und übersetzt jedes Programm mit
  genau dem Verhalten, das sie beschreibt. Geht diese Priorität gegen eine andere (Termin, Bequemlichkeit,
  Leistung), gewinnt die Spec. Wie das abgesichert wird, steht in Abschnitt 3.1.
- **Zweite Priorität: Unmissverständlichkeit aller Texte.** Die Spec, dieses Dokument, der Arbeitsplan, die
  READMEs und alle anderen `.md`-Dateien werden so geschrieben, dass ein Leser ohne anderes Vorwissen als die
  Dateien des Projekts – insbesondere eine andere Claude-Instanz – jede Stelle nur auf **eine** Weise verstehen
  kann. Das wird durch klare Formulierung und durch ergänzende **Klarstellungen** erreicht. Die Regeln stehen in
  Abschnitt 3.2.
- Die ganze Sprache aus der Spec wird übersetzt, inklusive Abschnitt 4 und der freigegebenen Vorschläge aus
  Abschnitt 4.1.
- Ziel ist Windows x86-64: PE32+-Programme, die ohne weitere Dateien laufen, solange sie kein `DLL_PATH` mit
  Ordner benutzen. Eine solche DLL wird neben die `.exe` kopiert (Abschnitt 4.1, Zeile `DLL_PATH`).
- Für jede Sprachregel gibt es Tests, für jedes Sprachmittel ein Programm, das als `.exe` läuft und geprüft
  wird.
- Die vorhandenen Interfaces (`frontend`, `ir`, `middleend`, `backend`, `object`, `linker`, `driver`) werden
  umgesetzt. Reichen sie nicht, werden sie geändert. Der Bauende begründet jede Änderung im Javadoc des
  Interfaces und im Arbeitsplan. Ob dafür eine Zustimmung des Besitzers nötig ist, entscheidet Frage K1.

**Nicht-Ziele** (vorerst)
- Linux, macOS, ELF, Mach-O, ARM. Die Architektur lässt Platz dafür, gebaut wird es nicht.
- Debug-Informationen (PDB/DWARF), inkrementelles Kompilieren, IDE-Unterstützung.
- Aggressive Optimierung. Es gibt eine kleine Pass-Pipeline (Abschnitt 6.6), mehr nicht.

**Anti-Ziele** – das wäre ein Fehlschlag, auch wenn es funktioniert:
- fremde Werkzeuge oder Bibliotheken: kein LLVM, kein externer Assembler oder Linker, keine C-Laufzeit, keine
  neuen Gradle-Abhängigkeiten außer JUnit
- Code, den ein Einsteiger nicht nachvollziehen kann (Tricks ohne Erklärung, unnötige Abstraktionen)
- **jede Abweichung von der Spec**, auch eine markierte oder begründete. Ein Verhalten, das nur im Javadoc oder
  in diesem Dokument steht und nicht in der Spec, gilt als Abweichung (siehe Klarstellung im Kopf).
- Entscheidungen über das Verhalten von Programmen, die der Bauende allein trifft. Lässt die Spec ein Verhalten
  offen, entscheidet der Besitzer, und die Entscheidung kommt in die Spec, bevor sie gebaut wird.

## 3. Rahmen

- Java 21, Gradle, Paket `org.example.compiler`. Tests mit JUnit 5.
- Basis ist Commit `1ae5caa` auf `ipp-reference`. Er übernimmt `IppLexer` und `FileSource` in dem Stand, den
  `0-String-UTF8-UTF16-Numbers` am 28.10.2026 hatte (einschließlich der damals noch nicht committeten Änderungen).
  Spätere Änderungen auf dem Branch des Besitzers werden **nicht** übernommen, außer der Besitzer verlangt es
  ausdrücklich.
- Ausführbare Programme werden nur unter Windows gestartet. Tests, die eine `.exe` ausführen, werden auf anderen
  Systemen übersprungen (`@EnabledOnOs(WINDOWS)`).
- **Pushen:** Der Bauende pusht selbst und ohne Rückfrage nach `origin/ipp-reference`, sobald eine Etappe nach
  Abschnitt 3.1, Punkt 4 fertig ist. Das ist die ausdrückliche Erlaubnis des Besitzers vom 28.10.2026
  ("ipp-reference, pushen"). Zwischenstände werden lokal committet, aber nicht gepusht. Gepusht wird nie ein
  anderer Branch und nie mit `--force`. Änderungen nur an Texten (Abschnitt 3.2) dürfen außerhalb einer Etappe
  gepusht werden, wenn ihre Prüfung nach Abschnitt 3.2 abgeschlossen ist.

## 3.1 Spec-Treue: wie sie abgesichert wird

1. **Die Spec zuerst.** Was gebaut wird, steht vorher in der Spec. Gibt es dort eine Lücke (ein Verhalten ist
   nicht festgelegt, oder zwei Stellen widersprechen sich), wird nicht weitergebaut, was davon abhängt. Die
   Lücke kommt in `docs/superpowers/specs/2026-10-28-open-questions.md` und wird dem Besitzer vorgelegt. Seine
   Antwort kommt in die Spec, erst danach in den Code. Wann vorgelegt wird und ob eine Etappe mit offenen Lücken
   als fertig gilt, entscheidet Frage K4.
2. **Jede Regel hat Tests.** Zu jeder Regel der Spec gibt es mindestens einen Test, der sie einhält, und einen,
   der sie verletzt (Ausnahmen in Abschnitt 3.2, Regel 7). Jeder Test nennt in seinem Kopfkommentar den
   Spec-Abschnitt. Eine Liste im Arbeitsplan ordnet Spec-Abschnitte ihren Tests zu, damit fehlende Tests
   auffallen. Jede Warnung der Spec wird in der Etappe gebaut und mit `// expect-warning` getestet, die das
   zugehörige Sprachmittel baut.
3. **Widerspruch zwischen Spec und anderem Text.** Beantwortet die Spec eine Frage eindeutig, gewinnt sie, und
   das Gegenstück (Test, Beispiel im Leitfaden, Javadoc) wird angepasst. Ist die Spec an dieser Stelle selbst
   unklar, ist das eine Lücke nach Punkt 1. Hält der Bauende eine eindeutige Spec-Regel für einen Fehler, legt
   er das dem Besitzer vor. Bis zur Antwort ändert er weder die Spec noch das Gegenstück.
4. **Prüfung am Ende jeder Etappe.** Bevor eine Etappe als fertig gilt, prüfen **mindestens zwei**
   Claude-Unteragenten, die nichts voneinander wissen, Implementierung, Tests und Leitfaden gegen die
   betroffenen Spec-Abschnitte. Sie suchen gezielt nach Abweichungen, auch nach Verhalten, das die Spec gar
   nicht vorsieht. Jeder Fund wird behoben oder als Lücke nach Punkt 1 vorgelegt. Eine Etappe mit offenen
   Abweichungen gilt nicht als fertig.
5. **Leitfaden und Spec bleiben gleich.** Der Leitfaden darf erklären und Beispiele geben, aber keine Regel
   enthalten, die nicht in der Spec steht.

## 3.2 Unmissverständliche Texte: Schreibregeln

Gilt für die Spec, dieses Dokument, den Arbeitsplan, das Fragen-Dokument, alle READMEs und `.md`-Dateien sowie
für die Kopfkommentare der Testdateien. Der HTML-Leitfaden folgt denselben Regeln, soweit sie auf HTML passen.

1. **Ein Begriff, eine Bedeutung.** Jeder Fachbegriff wird einmal definiert und danach immer gleich benutzt.
   Keine Synonyme für dasselbe (nicht abwechselnd "reference", "handle" und "pointer") und kein Wort für zwei
   Dinge. Die Spec bekommt dafür einen Abschnitt *Terms* als **Spec 0**, vor Spec 1. Die Nummern der übrigen
   Spec-Abschnitte ändern sich dadurch nicht. Ein später eingefügter Abschnitt bekommt die nächste freie Nummer
   am Ende seines übergeordneten Abschnitts, damit bestehende Verweise gültig bleiben.
2. **Feste Formulierungen in der Spec.** Die Spec drückt Regeln nur mit diesen Formulierungen aus und erklärt
   jede in Spec 0:
   - *must* / *must not*
   - *may*
   - *is an error*: der Compiler lehnt das Programm ab
   - *gives a warning*: der Compiler meldet eine Warnung und übersetzt das Programm
   - *is undefined behaviour*: die Spec legt für das ganze Programm nichts mehr fest
   - *is unspecified*: eine von mehreren zulässigen Möglichkeiten; ein Programm darf sich auf keine verlassen

   Weiche Wörter wie *usually*, *normally* oder *should* stehen nicht in Regeln.
3. **Keine Verweise statt Regeln.** "wie in C", "wie Java", "etc.", "und so weiter" oder "dito" ersetzen nie die
   Regel selbst. Ein Vergleich mit einer anderen Sprache darf nur **zusätzlich** zur vollständig
   ausgeschriebenen Regel stehen.
4. **Code ist Code.** Schlüsselwörter, Tokens, Typen, Namen und Code-Stücke stehen in Backticks, **jedes Token
   in einem eigenen Backtick-Paar**: `*`, `/`, `%` statt `* / %`. Im Fließtext und in Tabellenzellen dürfen
   mehrere Tokens nebeneinander stehen, mit Komma getrennt (`rcx`, `rdx`). Außerhalb von Tabellen wird eine
   Liste mit mehr als fünf Tokens eine Aufzählung mit einem Eintrag pro Zeile. Ein zusammenhängendes Code-Stück
   wie `x & 0xFF` oder `delete x;` steht in **einem** Backtick-Paar.
5. **Platzhalter sind gekennzeichnet.** In Beispielen steht `…` (ein Zeichen, U+2026) für "beliebiger passender
   Inhalt". Die drei Punkte `...` sind immer das i++-Token `ELLIPSIS`. In i++-Code sind spitze Klammern immer
   echte Syntax (Typlisten wie `Box<T>`, `<A...>`, `unsafe_cast<T>(x)`). Benannte Platzhalter in spitzen
   Klammern gibt es nur in Kommandozeilen und im Fließtext (`<Pfad>`). Steht ein Name in i++-Code als
   Platzhalter, wird das direkt danach gesagt, z.B.: "`&(K.m)`, wobei `K` und `m` Platzhalter sind".
6. **Grenzen sind ausdrücklich.** Bereiche sagen, ob die Grenzen dazugehören ("0 bis 255, beide
   eingeschlossen"). Zahlen nennen ihre Einheit (Bytes, Elemente, UTF-16-Einheiten).
7. **Jede Regel mit Beispiel und Gegenbeispiel.** Zu jeder Regel gehört ein Code-Beispiel, das gilt, und eines,
   das gegen sie verstößt.
   - In Spec, Leitfaden und READMEs ist das Gegenbeispiel mit `// error: …` oder `// warning: …` markiert.
   - Testdateien benutzen weiter `// expect-error` und `// expect-warning` (Test-README).
   - Eine Regel über Laufzeitverhalten bekommt statt des Gegenbeispiels ein Beispiel mit `// output: …` und
     einen End-to-End-Test unter `run/` (Abschnitt 7).
   - Eine Regel über undefiniertes Verhalten bekommt ein Beispiel mit `// undefined behaviour`.
   - Regeln über Laufzeitverhalten und undefiniertes Verhalten brauchen keinen verletzenden Test nach
     Abschnitt 3.1, Punkt 2.
8. **Klarstellungen.** Wo eine Stelle trotzdem missverstanden werden kann, folgt direkt danach ein
   hervorgehobener Absatz **Klarstellung:** (in der englischen Spec **Clarification:**). Er sagt, was die Stelle
   *nicht* bedeutet. Beispiel: "**Klarstellung:** `>>` ist kein eigenes Token. Der Lexer liefert zwei Tokens
   `GREATER`."
9. **Jede Datei sagt, was sie ist.** Jede `.md`-Datei beginnt mit Zweck und Verbindlichkeit: *verbindlich* (nur
   die Spec), *beschreibend* (Leitfaden, READMEs) oder *Arbeitsdokument* (Entwurf, Plan, Fragen-Dokument). Bei
   einem Widerspruch gilt die verbindliche Datei.
10. **Bezüge mit Nummer.** Verweise nennen Datei und Abschnittsnummer ("Spec 13.3"), nicht "siehe oben".
11. **Markdown-Fallen benennen.** Wo Markdown die Darstellung verändert (z.B. `\|` für `|` in Tabellen), steht
    das einmal als Klarstellung am Anfang der Datei.

**Prüfung:**
1. Jede Änderung an einem dieser Texte liest vor dem Push ein unabhängiger Prüfer. Das ist eine neu gestartete
   Claude-Instanz (z.B. ein Unteragent). Sie bekommt die geänderte Datei vollständig, dazu die Spec und dieses
   Dokument, aber keine Zusammenfassung der laufenden Sitzung und keine Begründungen des Bauenden. Sie meldet
   jede Stelle, die sie auf mehr als eine Weise verstehen kann.
2. Der Bauende prüft jede gemeldete Stelle selbst gegen das ganze Dokument. Ist die zweite Lesart plausibel,
   wird die Stelle umformuliert oder bekommt eine Klarstellung. Hängt die Auflösung am Verhalten der Sprache, ist
   sie eine Lücke nach Abschnitt 3.1, Punkt 1. Ist die zweite Lesart nicht plausibel, notiert er im Arbeitsplan,
   warum er die Meldung verwirft.
3. Danach liest eine **neue** frische Instanz die geänderten Stellen. Die Prüfung ist ohne offene Funde, wenn die
   letzte Runde keine neue plausible Stelle gemeldet hat. Nach drei Runden legt der Bauende den Rest dem
   Besitzer vor.
4. Die Prüfung am Ende einer Etappe (Abschnitt 3.1, Punkt 4) umfasst diese Prüfung ebenfalls.

## 4. Sprachänderungen, die zuerst nachgezogen werden

Die Entwurfsrunde vom 27. und 28.10.2026 hat Entscheidungen des Besitzers ergeben, die noch nicht in Spec, Tests
und Leitfaden stehen. Etappe M0 trägt sie nach und stellt die bisherigen Beispiele um. Die Tabelle fasst die
Entscheidungen zusammen. Wo eine Zusammenfassung noch nicht genau genug für eine Spec-Regel ist, nennt die
letzte Spalte die offene Frage aus dem Fragen-Dokument. Diese Einzelheiten kommen erst nach der Antwort in die
Spec.

| Thema | Entscheidung des Besitzers | Offen |
|---|---|---|
| Speicher | manuell, mit `new` und `delete` und einem Destruktor `~K()` (`K` ist ein Platzhalter für den Klassennamen). `delete x;` tut bei `null` nichts, gibt sonst frei, und setzt danach `x` auf `null`. Andere Verweise auf das freigegebene Objekt sind danach ungültig. Destruktoren laufen von der Unterklasse zur Oberklasse. Eine Klasse ohne Destruktor hat einen leeren. | F21, F22, F23 |
| Arrays mit eigenem Speicher | `i32[] s = {1, 2, 3};` und `u8[] t = u8"…";` (Länge aus dem Startwert) oder `u8[256] b;` (Länge angegeben, mit Nullen gefüllt). Ist die angegebene Länge größer als der Startwert, wird mit Nullen aufgefüllt. Lokal liegt der Speicher auf dem Stack, als Feld direkt im Objekt. Ein solches Array kann nicht als Ganzes zugewiesen, nicht mit `return` zurückgegeben und nicht mit `delete` freigegeben werden. | F24, F25 |
| Array-Verweise | `T[]` **ohne** Länge und ohne Startwert-Literal ist ein Verweis wie eine Variable vom Typ einer Klasse, anfangs `null`. Beispiele: Feld `u8[] pixels;`, spätes Zuweisen `x = new i32[5];`, Rückgabe `fn i32[] make()`, Parameter `fn sum(i32[] v)`. Ein Verweis kann auf ein Heap-Array (`new i32[n]`, `new i32[] {…}`, `new u8"…"`) oder auf ein übergebenes Array mit eigenem Speicher zeigen. `delete` über einen Verweis auf ein Array mit eigenem Speicher ist undefiniertes Verhalten. | F25, F26 |
| Arrays allgemein | Der Index wird **zur Laufzeit nicht** geprüft. Ein Zugriff außerhalb von 0 bis `length - 1` (beide eingeschlossen) ist undefiniertes Verhalten. Das gilt auch für `s[i]` auf `str`. Die Warnung aus Spec 9.4 bei einem Index außerhalb einer beim Kompilieren bekannten Länge bleibt. `.length` hat den Typ `i64`. | K3 |
| Text | `str` ist UTF-16, `u8[]` ist UTF-8. `str`-Literale stehen fest im Programm, `delete` gibt sie nicht frei. Zur Laufzeit erzeugte `str` gibt man mit `delete` frei. `==` und `!=` auf `str` vergleichen **Adressen**. Den Inhalt vergleicht eine Funktion der Standardbibliothek. | F27, F28 |
| Überladen | Funktionen, Methoden und Konstruktoren dürfen gleiche Namen mit verschiedenen Parametern haben. Ein mehrdeutiger Aufruf ist ein Fehler. `&square` (`square` ist ein Beispielname) wählt die Überladung über den Zieltyp. Ohne Zieltyp ist es bei mehreren Kandidaten ein Fehler. (Zum Vergleich: wie in Java.) | F10, F11 |
| Referenzparameter | Parameter `&T`. Beim Aufruf steht vor dem Argument immer `ref`: `swap(ref a, ref b)`. Die Zusätze `synchronized` und `volatile` gehören zum Typ eines Referenzparameters (`&synchronized i32`, `&volatile i32`) und müssen genau zum Argument passen. Ein Parameter ohne `&` kann nicht `synchronized` oder `volatile` sein. | F6, F7 |
| Funktionszeiger | Aufruf über den Zeiger direkt: `f(3)`. `(@f)(3)` ist ein Fehler. Methodenzeiger über `&(K.m)` (`K` und `m` sind Platzhalter): Das Objekt ist der erste Parameter, aufgerufen wird die Methode der tatsächlichen Klasse des Objekts. | F8, F9 |
| Generics | Schreibweise `class Box<T>` und `fn <T> T first(T[] a)`. Einschränkungen `<T extends K implements (I, J)>` (`K`, `I`, `J` sind Platzhalter). Variable Typlisten `<A...>` stehen in der Typliste zuletzt und höchstens einmal. Innerhalb des Rumpfs kann man sie nur als Ganzes weiterreichen (`work(args...)`). Für jede benutzte Belegung der Typparameter entsteht eine eigene Kopie (Monomorphisierung). Die Typen werden aus den Argumenten abgeleitet. | F12, F13, F14, F17 |
| Threads | `new Thread(&add, ref total, 5)`, möglich über Generics. `Thread` hat eine Methode `join()`, Ergebnisse kommen über Referenzparameter zurück. Ein Data Race ist undefiniertes Verhalten. | F18, F19, F20 |
| Neue Operatoren | `<<`, `>>`, `&`, `\|`, `^`, `~` sowie `&=`, `\|=`, `^=`, `<<=`, `>>=`, nur für Ganzzahlen. `>>` schiebt bei Typen mit Vorzeichen das Vorzeichen nach, bei Typen ohne Vorzeichen Nullen. Zu große Schiebeweiten werden maskiert. In einer Typliste schließt `>>` zwei Typlisten. | F3 |
| Klammer-Pflicht | Eine Rangfolge gibt es nur noch für einstellige Operatoren, für `*`, `/`, `%`, für `+`, `-`, für Vergleiche und für `&&` oder `\|\|`. Alle anderen Mischungen von Operatoren müssen geklammert werden. Hinter dem **Präfix**-Operator `&` (Adresse) und dem Präfix-Operator `@` (Dereferenz) steht in einem Ausdruck ein einzelner unqualifizierter Name oder eine Klammer `( … )`. **Klarstellung:** Die Regel für `&` und `@` gilt nicht für das zweistellige `&` (Bit-Und): `x & 0xFF` ist erlaubt. Sie gilt nicht in Typen: `@@i32`, `@i32[]`, `@fn i32 (i32)` und `&synchronized i32` sind gültige Typen. Ein qualifizierter Name ist kein einzelner Name: `&ln.helper` und `&Counter.created` sind Fehler, man schreibt `&(ln.helper)` und `&(Counter.created)`. Ebenso sind `@p.x`, `&a[i]` und `&o.f` Fehler, man schreibt `(@p).x` oder `@(p.x)`, `&(a[i])`, `&(o.f)`. | F1, F2, K2 |
| Präprozessor | Es gibt kein `#if`. Makros dürfen über mehrere Zeilen gehen, mit `\` am Zeilenende. | F35 |
| Module | Re-Export mit `export import`. Die Standardbibliothek wird mit dem Compiler installiert, ein anderer Pfad lässt sich per Option angeben. Das Paket `std` ist für sie reserviert. | F30, F31 |
| `import_from` | auch auf oberster Ebene einer Datei, dann ist es eine Funktion des Moduls. In einer Klasse ist es eine statische Methode. | – |
| `3.` | bleibt eine gültige Zahl (`f64`). | F4 |

**Neue Schlüsselwörter.** Es sind zwei getrennte Wörter, jedes ein eigenes Token:

| Schlüsselwort | Token-Art | Bedeutung |
|---|---|---|
| `delete` | `DELETE` | gibt ein Objekt, ein Heap-Array oder einen `str` frei: `delete x;` |
| `ref` | `REF` | kennzeichnet beim Aufruf ein Argument für einen Referenzparameter: `swap(ref a, ref b)` |

**Neue Tokens für Operatoren.** Jede Zeile ist genau ein Token. Die Zeichen stehen in Backticks, ohne
Platzhalter:

| Zeichen | Token-Art | Bedeutung |
|---|---|---|
| `\|` | `PIPE` | Bit-Oder |
| `^` | `CARET` | Exklusiv-Oder |
| `~` | `TILDE` | Bit-Nicht; außerdem vor dem Namen eines Destruktors: `~Counter()` |
| `<<` | `LESS_LESS` | Shift nach links |
| `&=` | `AMPERSAND_EQUAL` | `a &= b` |
| `\|=` | `PIPE_EQUAL` | `a \|= b` |
| `^=` | `CARET_EQUAL` | `a ^= b` |
| `<<=` | `LESS_LESS_EQUAL` | `a <<= b` |
| `...` | `ELLIPSIS` | drei Punkte als **ein** Token, für variable Typlisten: `<A...>`, `A... args`, `work(args...)` |

**Shift nach rechts.** Für `>>` und `>>=` gibt es **keine** eigene Token-Art. Der Lexer liefert `>>` als die zwei
Tokens `GREATER`, `GREATER` und `>>=` als die zwei Tokens `GREATER`, `GREATER_EQUAL`. Der Parser setzt sie zu `>>`
bzw. `>>=` zusammen, wenn beide Tokens laut `SourceSpan` ohne Zeichen dazwischen stehen **und** der Parser an
dieser Stelle nach einem vollständigen Operanden einen zweistelligen Operator oder einen Zuweisungsoperator
erwartet. Innerhalb einer Typliste, die mit `<` geöffnet wurde, setzt er nie zusammen, auch wenn die Typliste in
einem Ausdruck steht. **Klarstellung:** `x >>= 2;` ist eine Anweisung und wird trotzdem zusammengesetzt.
`new Box<Box<i32>>()` und `unsafe_cast<Box<i32>>(x)` enthalten zwei schließende `>`. `a > > b` (mit Leerzeichen)
ist kein Shift, sondern ein Fehler.

### 4.1 Vorschläge für Lücken der Spec

Diese Punkte hat die Spec bisher nicht festgelegt. Sie sind **Vorschläge des Bauenden an den Besitzer**.
Solange im Kopf dieses Dokuments bei "Vorschläge aus Abschnitt 4.1" *ausstehend* steht, sind sie offene Lücken
nach Abschnitt 3.1, Punkt 1 und kommen nicht in die Spec. Mit der Freigabe gilt jede Zeile, die der Besitzer in
dieser Tabelle nicht gestrichen oder geändert hat. Streichungen und Änderungen macht er direkt in der Tabelle.
Was er streicht, wird nicht gebaut. Freigegebene Zeilen kommen in M0 als **normale Regeln** in die Spec, ohne
Sondermarkierung.

| Thema | Vorschlag | Offen |
|---|---|---|
| Generische Methoden | Eine *generische Methode* ist eine Methode mit eigener Typliste (`fn <U> U map(…)`). Methoden einer generischen Klasse ohne eigene Typliste sind keine generischen Methoden: Sie dürfen `abstract` sein, `override` tragen und Interface-Methoden umsetzen, weil jede Belegung wie `Box<i32>` eine eigene vtable bekommt. Eine generische Methode darf nicht `abstract` sein, trägt nie `override` und steht nicht in einem Interface. Eine Unterklasse darf keine Methode mit gleichem Namen und gleichen Parametern deklarieren (Fehler nach Spec 10.3). (Zum Vergleich: wie Templates in C++, die nicht virtuell sein können.) | – |
| Prüfen generischer Rümpfe | Der Rumpf wird **einmal** gegen die Einschränkungen geprüft, nicht pro Belegung. Bei uneingeschränktem `T` ist z.B. `a + b` ein Fehler. Was genau erlaubt ist: siehe F13. (Zum Vergleich: wie Java.) | F13 |
| `Thread` | `Thread<A...>` ist eine generische Klasse der Standardbibliothek. Sie speichert den Funktionszeiger und die Argumente in einem Feld vom Typ der Typliste (`A... args`). | F15, F16, F18, F19 |
| Automatisch sichtbar | Das Modul `std.lang` ist in jedem Modul ohne `import` und ohne Präfix sichtbar. Es enthält **genau** `print`, `println` und `Thread`. Jede andere Deklaration der Standardbibliothek braucht `import`. (Zum Vergleich: wie `java.lang`.) | F19, F29 |
| `str` | `s.length` hat den Typ `i64` und ist die Anzahl der **UTF-16-Einheiten**, nicht der Zeichen: `"😀".length` ist 2. `s[i]` liefert die UTF-16-Einheit an Position `i` als `chr`. Gültig ist `i` von 0 bis `s.length - 1`, beide eingeschlossen. `s[i]` hat keine Adresse: `s[i] = 'a';`, `&(s[i])` und `ref s[i]` sind Fehler. Es gibt kein `+` für `str`. Zusammensetzen und Vergleichen des Inhalts übernimmt das Modul `std.text`. Ein `str` kann `null` sein. | – |
| `export import` | Ein weitergegebenes Modul ist unter dem importierenden Modul erreichbar: Enthält `facade` die Zeile `export import geometry.point;`, schreibt ein Modul mit `import facade;` den Namen `facade.point.Point`. | F31 |
| `DLL_PATH` | Ein Pfad (der Text in Anführungszeichen) **ohne** Ordner, z.B. `"kernel32.dll"`, bezeichnet eine System-DLL. Windows sucht sie beim Start des Programms, der Compiler kopiert sie nicht. Ein **relativer** Pfad mit Ordner, z.B. `"libs/x.dll"`, gilt relativ zum Quellordner, also zu dem Ordner, den `ippc` als `<Quellordner>` bekommt (Abschnitt 6.10, Spec 12.1). Ein **absoluter** Pfad gilt so, wie er ist (Spec 15). Eine DLL mit Ordner muss beim Kompilieren existieren, sonst ist das ein Fehler. Sie wird neben die `.exe` kopiert, und in die Import-Tabelle kommt nur ihr Dateiname. Das Wort *Name* bezeichnet hier nur den Bezeichner, z.B. `kernel32` in `DLL_PATH kernel32 = "kernel32.dll";`. Tests benutzen nur System-DLLs. | F32 |
| Standardbibliothek | Die API von `std.*` (Namen, Signaturen, Verhalten, auch das Format Zahl → Text, z.B. für `1.0`, NaN, `-0.0`) entwirft der Bauende **als Vorschlag**. Jede Etappe legt den Teil, den sie braucht, nach Abschnitt 3.1, Punkt 1 dem Besitzer vor: M5 `print` und `println`, M7 das Laden der Bibliothek, M11 `Thread`. Nach seiner Entscheidung kommt dieser Teil in die Spec (neuer Abschnitt *Standard Library*), erst danach in den Code. | – |
| Division | Division durch 0 und Minimum / −1: siehe F5. Bei Gleitkomma gilt IEEE 754. | F5 |
| `print` | `print(s)` schreibt den Text ohne Zeilenumbruch, `println(s)` mit Zeilenumbruch. Die Ausgabe ist UTF-16 auf die Konsole und UTF-8, wenn sie umgeleitet wird. Einzelheiten: F33. | F33 |
| Laufzeitfehler | Die Fehler, die die Spec zur Laufzeit vorsieht (z.B. ein Zyklus bei der statischen Initialisierung, Spec 10.6), schreiben eine Meldung auf die Fehlerausgabe und beenden das Programm mit Exit-Code 70. | F34, F36 |

## 5. Wie gebaut wird: erst ein Durchstich, dann in die Breite

Die Arbeit ist in Etappen geteilt. Jede endet mit grünen Tests und, wenn sie nach Abschnitt 3.1, Punkt 4 fertig
ist, einem Push.

**Was "grün" heißt:** Kein Test schlägt fehl. Ein `.ipp`-Test, dessen Sprachmittel erst in einer späteren Etappe
gebaut wird, wird bis dahin übersprungen. Dafür nennt jede `.ipp`-Testdatei im Kopfkommentar ihre Etappe, z.B.
`// stage: M6`. Das Testgerüst überspringt jede Datei, deren Etappe später ist als die aktuelle Etappe. Die
aktuelle Etappe steht in einer Datei, die der Arbeitsplan festlegt. Das gilt auch für M0: *Tests kompilieren*
heißt dort, dass die Java-Testquellen kompilieren und kein Test fehlschlägt.

| Etappe | Inhalt | fertig, wenn |
|---|---|---|
| **M0** | Abschnitt 4 und die freigegebenen Zeilen aus 4.1 in Spec, Tests, Leitfaden und `IppTokenKind`. Antworten auf die Fragen F1–F36 in die Spec. Überarbeitung der **vorhandenen** Spec, READMEs und `.md`-Dateien nach Abschnitt 3.2: Spec 0 *Terms*, feste Formulierungen, Beispiel und Gegenbeispiel, Klarstellungen. Die Regeln für die Zeile einer Meldung aus `src/test/resources/ipp/README.md` kommen in die Spec. Etappen-Kennzeichnung `// stage: …` in allen `.ipp`-Testdateien. Lücken, die dabei auffallen, gehen nach Abschnitt 3.1, Punkt 1 an den Besitzer. | Spec und Leitfaden vollständig bis auf vorgelegte Lücken, die im Arbeitsplan stehen. Prüfung nach Abschnitt 3.2 ohne offene Funde. Tests kompilieren, kein Test schlägt fehl. |
| **M1** | Lexer vollständig, auf Basis von `IppLexer` | alle Lexer- und Token-Tests grün |
| **M2** | Präprozessor | alle Präprozessor-Tests grün |
| **M3** | **Durchstich:** `fn i64 main() { return 42; }` wird zu einer `.exe` mit Exit-Code 42. Jede Stufe existiert in einfachster Form: Parser, AST, Analyzer, IR, Backend, COFF-Schreiber, Linker, Laufzeit-Einstieg (vorläufig, Abschnitt 6.9), Treiber. | der End-to-End-Test für dieses Programm ist grün |
| **M4** | Ausdrücke, alle Zahltypen, Casts, Variablen, Konstanten, Kontrollfluss, Labels und `goto`, Funktionen, Überladen | die `.ipp`-Tests mit `// stage: M4` sind in allen Phasen grün, die zugehörigen Programme in `run/` laufen |
| **M5** | Arrays, `str`, `u8[]`, `print`, `println`, Pointer, `main(argc, argv)`, `new` und `delete` für Arrays | wie M4, für `// stage: M5` |
| **M6** | Klassen: Felder, Methoden, Konstruktor, Destruktor, Vererbung, virtuelle Aufrufe, Interfaces, `static` und `unsafe_static`, Downcasts, `instanceof`, `with` | wie M4, für `// stage: M6` |
| **M7** | Module, Pakete, Sichtbarkeit, Import-Zyklen, Re-Export, Laden der Standardbibliothek | wie M4, für `// stage: M7`, und zusätzlich alle `programs/`-Tests grün (Abschnitt 7) |
| **M8** | Generics inklusive Einschränkungen und variabler Typlisten | wie M7, für `// stage: M8` |
| **M9** | Referenzparameter und `ref`, Lambdas, Funktionszeiger, Methodenzeiger | wie M7, für `// stage: M9` |
| **M10** | `DLL_PATH` und `import_from` für beliebige DLLs; Ersetzen der vorläufigen `kernel32`-Hilfsfunktionen (Abschnitt 6.9) | wie M7, für `// stage: M10` |
| **M11** | Threads, `synchronized`, `volatile`, threadsichere lazy Statics | wie M7, für `// stage: M11` |
| **M12** | Optimierungen für `-O1` und `-O2`; Warnungen, die zu keinem Sprachmittel einer früheren Etappe gehören; Aufräumen | alle Tests grün; der Leitfaden beschreibt Aufruf und Optionen von `ippc` |

Fortschritt, aktuelle Etappe, offene Lücken und verworfene Prüfer-Meldungen stehen im Arbeitsplan unter
`docs/superpowers/plans/`.

## 6. Architektur

### 6.1 Ablauf

```
Quelldateien ──Lexer──> Tokens ──Präprozessor──> Tokens ──Parser──> AST (pro Modul)
  ──Analyzer (alle Module zusammen)──> geprüfter AST + Symbole/Typen
  ──IR-Generator──> IR (SSA, LLVM-ähnlich) ──Pass-Pipeline──> optimierte IR
  ──Backend x86-64──> Maschinencode ──COFF-Schreiber──> .obj
  ──Linker (mit Laufzeit-Objekt)──> .exe (PE32+, importiert kernel32.dll)
```

Die Pfeile zeigen die Stufen. Jede Stufe ist ein eigenes Paket bzw. eine eigene Gruppe von Klassen und kann
einzeln übernommen werden.

### 6.2 Frontend

- **Lexer:** Er wird aus dem vorhandenen `IppLexer` und `LexerState` fertiggestellt. Der Aufbau des Besitzers
  (ein `switch` über das erste Zeichen, Hilfsmethoden wie `number()` und `identifierKeyword()`) bleibt.
- **Präprozessor:** `IppPreprocessor`, wie in Spec 16 beschrieben. Er arbeitet auf Tokens und gibt einen
  `TokenStream` zurück.
- **Parser:** rekursiver Abstieg. Ausdrücke laufen über eine Rangfolge-Tabelle, die die Klammer-Pflicht
  durchsetzt: Wer zwei Operatoren ohne festgelegte Rangfolge mischt, bekommt einen Fehler. Nach einem
  Syntaxfehler überspringt der Parser Tokens bis zum nächsten `;` oder `}` und macht dort weiter (Panic-Mode).
- **AST:** unveränderliche Records unter `ipp.ast`, gruppiert in versiegelten Interfaces (`Declaration`,
  `Statement`, `Expression`, `TypeNode`). Jeder Knoten trägt seine `SourceSpan`.
- **Mehrere Module:** `Frontend` und `StagedFrontend` arbeiten bisher auf einer einzelnen Datei. Dazu kommt eine
  Ebene **Programm**: Ein `ModuleLoader` findet zu jedem `import` die Datei (im Quellordner oder in der
  Standardbibliothek), und Parser sowie Analyzer laufen über alle Module zusammen, weil Import-Zyklen erlaubt
  sind. Die Ein-Datei-API bleibt für die bestehenden Tests erhalten.

### 6.3 Analyzer

Der Analyzer hat fünf Schritte. Jeder Schritt ist eine eigene Klasse, und sie laufen in dieser Reihenfolge.
Hilfsklassen innerhalb eines Schritts sind frei (Abschnitt 8, erster Punkt).
1. Deklarationen einsammeln (Module, Klassen, Funktionen, Konstanten, Labels), doppelte Deklarationen melden.
2. Typen auflösen (Imports, Sichtbarkeit, Vererbung, Zyklen, `override`-Regeln).
3. Ausdrücke und Anweisungen typprüfen, inklusive Literal-Bereichen, Überladen und `ref`.
4. Flussanalysen: Rückgabe auf jedem Pfad, `goto`-Regeln, mögliche `null`-Werte, Benutzung nach `delete`,
   bewiesene Downcasts, Zyklen bei statischer Initialisierung.
5. Generics: Rümpfe gegen die Einschränkungen prüfen und für jede benutzte Belegung eine Kopie anlegen.

Das Ergebnis ist der AST plus Tabellen (Symbol → Deklaration, Ausdruck → Typ), die der IR-Generator liest.

### 6.4 Speicherlayout und Laufzeitmodell

Das hier ist Umsetzung, kein Sprachverhalten: Ein Programm kann diese Details nicht beobachten, außer über
undefiniertes Verhalten. Was beobachtbar ist, legt die Spec fest. Bis M0 abgeschlossen ist, stehen die neuen
Regeln in Abschnitt 4 und 4.1.

- **Objekte:** Ein Objekt beginnt mit einem Zeiger auf die vtable seiner Klasse. Danach folgen die Felder in
  Deklarationsreihenfolge, mit natürlicher Ausrichtung.
- **vtable:** Sie enthält Klassen-ID, einen Zeiger auf die vtable der Oberklasse (für `instanceof`), den
  Destruktor, die virtuellen Methoden und Zeiger auf die Interface-Tabellen.
- **Arrays:** Jedes Array hat dieselbe Form: zuerst die Länge (`i64`), danach die Elemente. Ein Array-Verweis
  zeigt auf das erste Element, die Länge liegt direkt davor. Das gilt auf dem Heap, im Stack-Rahmen, als Feld
  im Objekt und im statischen Datenbereich. So kann ein Verweis `T[]` bei jedem Array `.length` lesen.
- **`str`:** ein Zeiger auf einen Kopf aus Länge und Herkunft (Literal oder Heap), danach die UTF-16-Einheiten.
  `delete` erkennt an der Herkunft, ob es etwas freizugeben gibt.
- **Heap:** `HeapAlloc` und `HeapFree` auf `GetProcessHeap()`.
- **Locks:** Jede Variable hat ihren **eigenen** Lock (Spec 14.2), eine `CRITICAL_SECTION` (reentrant).
  - Eine `synchronized`-Variable hat ihn direkt neben sich.
  - Für eine Variable ohne `synchronized`, die ein `synchronized`-Block sperrt, legt die Laufzeit den Lock beim
    ersten Sperren an und merkt ihn sich in einer Tabelle unter der **genauen** Adresse der Variable. Zwei
    Variablen teilen sich nie einen Lock. Angelegte Locks bleiben bis zum Programmende bestehen.
  - Ein `synchronized`-Block ermittelt zuerst den Lock jeder genannten Variable, nimmt jeden Lock nur einmal und
    sperrt dann in aufsteigender Reihenfolge der **Lock-Adressen**, nicht der Variablen-Adressen. Das ergibt die
    feste Sperr-Reihenfolge aus Spec 14.3.
- **`volatile`:** Eine `volatile`-Variable wird nie in einem Register gehalten. Ein Schreibzugriff ist `xchg`
  (auf x86 ein vollständiger Speicherzaun), ein Lesezugriff ein normales `mov`.
- **Lazy Statics:** Jede Klasse mit `static`-Feldern, die zur Laufzeit berechnet werden, hat einen Zustand
  (0 = offen, 1 = läuft, 2 = fertig), eine Init-Funktion und einen Lock gegen andere Threads. Geprüft wird nur an
  den Stellen, die nach Spec 10.6 die Initialisierung anstoßen: Ein statisches Mitglied wird von außerhalb der
  Klasse erreicht, oder das erste Objekt wird erzeugt. Trifft eine solche Stelle in dem Thread, der die
  Init-Funktion gerade ausführt, auf Zustand 1, ist das ein Laufzeitfehler (Abschnitt 4.1, Zeile
  *Laufzeitfehler*). Zugriffe innerhalb der Klasse, auch aus der Init-Funktion selbst, werden nicht geprüft.
  Was gilt, wenn die Init-Funktion über einen Methodenaufruf ein eigenes, noch nicht berechnetes Feld liest,
  entscheidet F36.
- **Laufzeitfehler** (Verhalten: Abschnitt 4.1, Zeile *Laufzeitfehler*): Meldung über `WriteFile` auf
  `STD_ERROR_HANDLE`, dann `ExitProcess(70)`.

### 6.5 IR

- Die `ir`-Interfaces bekommen Implementierungen in `ir.impl`. Dazu kommt ein `IrPrinter` mit LLVM-ähnlicher
  Textform, für `--emit=ir` und zum Testen.
- Der IR-Generator legt jede lokale Variable mit `alloca` an. Ein `mem2reg`-Pass macht daraus SSA-Werte mit
  Phi-Knoten. So macht es Clang, und es hält den IR-Generator einfach.
- Jede Kopie einer generischen Funktion oder Klasse wird zu eigenen Funktionen mit eindeutigem Namen (Name
  Mangling, das Format ist im Arbeitsplan dokumentiert).

### 6.6 Mittelteil

`PassManager` mit `-O0`: nur `mem2reg`. Ab `-O1` kommen Konstantenfaltung, Entfernen toten Codes und das
Vereinfachen des Kontrollflusses dazu. `-O2` darf vorerst dieselben Pässe ausführen wie `-O1`. Dafür werden der
Dominatorbaum und eine Verifikation der IR gebaut.

### 6.7 Backend x86-64 (Windows)

- **Aufrufkonvention Win64:** Die Register werden nach der **Position** des Arguments vergeben. Das erste
  Argument kommt in `rcx` (Ganzzahl, Zeiger) oder `xmm0` (Gleitkomma), das zweite in `rdx` oder `xmm1`, das
  dritte in `r8` oder `xmm2`, das vierte in `r9` oder `xmm3`. Ab dem fünften Argument geht es über den Stack.
  Beispiel: `f(i32 a, f64 b)` übergibt `a` in `rcx` und `b` in `xmm1`. **Klarstellung:** Anders als bei System V
  (Linux) werden Ganzzahl- und Gleitkomma-Register nicht getrennt gezählt. Dazu kommen 32 Bytes Shadow Space, ein
  Stack, der vor jedem Aufruf auf 16 Bytes ausgerichtet ist, und die Rückgabe in `rax` bzw. `xmm0`.
- **Befehlsauswahl:** pro IR-Befehl ein festes Muster, das virtuelle Register benutzt.
- **Registerzuteilung:** Linear Scan mit Auslagern auf den Stack.
- **Rahmen:** Prolog und Epilog mit `rbp`, Sichern der callee-saved Register.
- **Ausgabe:** ein eigener **x86-64-Encoder** für die Bytes der Befehle. Dazu kommt ein `AsmPrinter` in
  Intel-Syntax, für `--emit=asm` und zum Nachvollziehen.

### 6.8 Objektdatei und Linker

- **COFF-Schreiber:** die Abschnitte `.text`, `.rdata`, `.data` und `.bss`, mit Symbolen und Relokationen
  (`REL32`, `ADDR64`).
- **Linker:** Er liest die eigenen COFF-Dateien (Programm und Laufzeit), löst Symbole auf, ordnet die Abschnitte
  an, wendet Relokationen an und baut die **Import-Tabelle** für jede benutzte DLL. Dort werden die Symbole aus
  `DLL_PATH`/`import_from` und die Laufzeit-Importe aus `kernel32.dll` eingetragen. Import-Libraries (`.lib`)
  braucht er nicht, weil der Compiler aus `DLL_PATH` weiß, welche DLL ein Symbol liefert.
- **PE32+-Schreiber:** Kopf, Abschnittstabelle, Einstiegspunkt.

### 6.9 Laufzeit und Standardbibliothek

- **Laufzeit-Einstieg, vorläufig bis M10:** M3 erzeugt den Einstieg direkt als IR im Compiler: `main` aufrufen,
  das Ergebnis an `ExitProcess` geben. Eingebaute Hilfsfunktionen des Compilers (Liste im Arbeitsplan) rufen
  `kernel32` ohne `import_from` auf. M5 erweitert den Einstieg um `GetCommandLineW` → Aufteilen → UTF-8 per
  `WideCharToMultiByte` → `main(argc, argv)`. M10 ersetzt die Hilfsfunktionen durch `import_from`, soweit möglich,
  und der Einstieg wird dann in i++ geschrieben. Das Laufzeit-Objekt wird bei jedem Übersetzen aus diesen
  Quellen erzeugt.
- **Standardbibliothek** in i++. Die Quellen liegen unter `src/main/resources/std/`. Der Gradle-Build
  (`installDist` des `application`-Plugins) kopiert sie als Ordner `std/` in die Installation des Compilers,
  neben das Startskript von `ippc`. Dort sucht `ippc` sie, wenn `--stdlib` fehlt. Beim Übersetzen eines Programms
  wird **nichts** neben die `.exe` kopiert: Die benutzten Teile der Bibliothek werden in die `.exe` übersetzt.
- **Module der Standardbibliothek** (Vorschlag, API nach Abschnitt 4.1, Zeile *Standardbibliothek*):
  - `std.lang`: automatisch sichtbar (Abschnitt 4.1, Zeile *Automatisch sichtbar*), enthält `print`, `println`,
    `Thread`
  - `std.text`: UTF-8 ↔ UTF-16, Vergleichen und Zusammensetzen von `str`, Zahl → Text
  - `std.io`: Schreiben auf Konsole und Fehlerausgabe (an der Konsole über `WriteConsoleW`, umgeleitet über
    `WriteFile`)
- **Reihenfolge:** M5 baut `print` und `println` in `std.lang` über die vorläufigen Hilfsfunktionen und lädt dafür
  schon `std.lang`. M7 lädt die übrige Bibliothek.

### 6.10 Treiber

- Ein Kommandozeilenprogramm `ippc`:

  `ippc <Quellordner> -o <Ausgabedatei> [--emit=ir|asm|obj|exe] [-O0|-O1|-O2] [--stdlib <Pfad>]`

  **Klarstellung:** In dieser Zeile heißt `[ … ]` "optional" und `|` "eine Wahl zwischen den Möglichkeiten".
  Beides tippt man nicht mit. `<Quellordner>`, `<Ausgabedatei>` und `<Pfad>` sind Platzhalter. Beispiel:
  `ippc src -o app.exe -O1`.
- `-o <Ausgabedatei>` ist Pflicht und benennt auch bei `--emit=ir`, `--emit=asm` oder `--emit=obj` die
  geschriebene Datei. Ohne `--emit` gilt `exe`, ohne `-O…` gilt `-O0`.
- Hauptklasse über das `application`-Plugin von Gradle. Das gehört zu Gradle selbst und ist keine neue
  Abhängigkeit.
- `CompilerOptions` bekommt `Path standardLibrary()`: der Pfad aus `--stdlib`, sonst der Ordner `std/` aus
  Abschnitt 6.9.

## 7. Tests

- Die bestehenden Phasen-Tests (`IppSourceFileTest`, Token-Tests) bleiben das Rückgrat.
- **Etappen-Kennzeichnung:** Jede `.ipp`-Testdatei nennt im Kopfkommentar ihre Etappe (`// stage: M4` usw.).
  Siehe Abschnitt 5, "Was grün heißt".
- **End-to-End-Tests:** Neu ist der Ordner `src/test/resources/ipp/run/`. Eine Datei `run/<name>.ipp` ist ein
  Programm aus einem Modul. Ein Ordner `run/<name>/` ist ein Programm aus mehreren Modulen. Markierungen in
  Kommentaren:
  - `// expect-exit: 42` – erwarteter Exit-Code. Ohne diese Markierung wird 0 erwartet.
  - `// expect-output: Hallo` – eine Zeile der erwarteten Standardausgabe. Die Texte aller `expect-output`-
    Markierungen werden in der Reihenfolge der Datei mit U+000A verbunden. Der Test besteht, wenn die umgeleitete
    Standardausgabe (UTF-8) genau diesen Text ergibt, mit oder ohne ein abschließendes U+000A. Ohne
    `expect-output` wird eine leere Ausgabe erwartet. Das Leerzeichen direkt nach dem Doppelpunkt gehört nicht
    zum Text.
  - Die Fehlerausgabe wird nicht verglichen.
  - Jeder End-to-End-Test läuft einmal mit `-O0` und einmal mit `-O1`.
- **`programs/`:** Ab M7 nimmt `IppSourceFileTest` die Programme unter `programs/valid/<name>/` und
  `programs/invalid/<name>/` auf. Lexer, Präprozessor, Parser und Analyzer laufen über alle Module des Programms,
  und die Markierungen `// expect-error` und `// expect-warning` werden wie bei Einzeldateien verglichen. Diese
  Programme werden **nicht** zur `.exe` übersetzt.
- **Einheitentests** für Bausteine mit genau bekannten Ergebnissen: x86-64-Encoder (Bytes gegen bekannte
  Kodierungen), IR-Printer, `mem2reg`, Registerzuteilung, COFF- und PE-Aufbau (Feldwerte).

## 8. Was dem Bauenden überlassen bleibt

Dem Bauenden überlassen sind **genau** die folgenden vier Punkte. Alles andere aus Abschnitt 6 ist Vorgabe.
Keiner dieser Punkte darf etwas ändern, das man von außen sieht. Das legt die Spec fest (Abschnitt 3.1): ob ein
Programm angenommen oder abgelehnt wird, ob es Warnungen gibt, auf welcher Zeile Fehler und Warnungen stehen,
Ausgabe und Exit-Code. Die Regeln für die Zeile einer Meldung stehen bisher nur in
`src/test/resources/ipp/README.md`. M0 übernimmt sie in die Spec. Der Wortlaut von Compiler-Meldungen bleibt dem
Bauenden überlassen. Für den Wortlaut von Laufzeitmeldungen siehe F34.

1. die Aufteilung in Hilfsklassen innerhalb einer Stufe bzw. eines Analyzer-Schritts, und deren Namen
2. die konkreten Optimierungs-Pässe ab `-O1`, über die in Abschnitt 6.6 genannten hinaus
3. das Format der Name-Mangling-Namen und der IR-Textform (dokumentiert im Arbeitsplan)
4. die Reihenfolge der Arbeit innerhalb einer Etappe

## 9. Code-Stil (aus den Dateien des Besitzers)

- 2 Leerzeichen Einrückung. `if(`, `while(`, `switch(` ohne Leerzeichen vor der Klammer. `else` steht auf einer
  neuen Zeile nach `}`.
- `switch` mit Pfeil-Fällen (`case X ->`).
- Records für Daten, `final class` für Implementierungen, `private enum` für interne Modi.
- Kleine `private static`-Hilfsprädikate (`isDigit`, `isIdentifierKeywordStarter`).
- Fehlermeldungen auf Englisch mit Präfix der Stufe: `"[Lexer] : " + message`, entsprechend `[Preprocessor]`,
  `[Parser]`, `[Analyzer]`, `[Linker]` usw.
- Jede Klasse, die der Bauende neu schreibt, bekommt einen erklärenden deutschen Javadoc mit Abschnitt
  **Recherche**, wie die vorhandenen Interfaces (z.B. `frontend/Lexer.java`). Die vom Besitzer übernommenen
  Klassen (`IppLexer`, `LexerState`, `FileSource`) behalten ihren Javadoc.

## 10. Risiken

- **Umfang:** Das Projekt erstreckt sich über viele Sitzungen. Gegenmittel: der Durchstich M3 früh, danach kleine
  Etappen, jede gepusht. Der Arbeitsplan hält den Stand fest.
- **PE/COFF-Details:** Ein falsches Feld lässt Windows das Programm ablehnen, oft ohne Meldung. Gegenmittel:
  zuerst eine winzige `.exe` mit festen Bytes zum Laufen bringen, dann schrittweise erzeugen. Dazu Tests auf
  Feldebene.
- **Nur unter Windows ausführbar:** Wer die Tests unter Linux startet, sieht nur die Phasen-Tests.
- **Viele offene Sprachfragen:** F1–F36 betreffen Einzelheiten fast aller Themen aus Abschnitt 4. Gegenmittel:
  Sie werden vor bzw. in M0 beantwortet. Bis dahin wird nichts gebaut, was davon abhängt.
