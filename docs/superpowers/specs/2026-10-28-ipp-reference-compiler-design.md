# Referenz-Compiler für i++ – Entwurf

Stand: 28.10.2026 · Branch: `ipp-reference`

> **Art dieses Dokuments:** Arbeitsdokument im Sinn von Abschnitt 3.2, Regel 9. *Nicht verbindlich* heißt hier
> nur: Es legt **kein Sprachverhalten** fest. Was die Sprache i++ ist, legt allein
> `src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md` fest (im Folgenden *die Spec*).
>
> **Für den Bauenden verbindlich** sind Abschnitt 1 und 2 (Vorgaben, Ziele, Nicht-Ziele, Anti-Ziele),
> Abschnitt 3, 3.1 und 3.2 (Rahmen, Ablauf, Schreibregeln), Abschnitt 5 (Etappen und Fertig-Kriterien),
> Abschnitt 6 mit allen Unterabschnitten (Architektur), Abschnitt 7 (Tests), Abschnitt 8 (Freiheiten des
> Bauenden) und Abschnitt 9 (Code-Stil). Abschnitt 4 und 4.1 sind Änderungsaufträge an die Spec (siehe unten).
> Abschnitt 10 ist nur Information.
>
> Frei ist, was Abschnitt 8 aufzählt, und jede Einzelheit, die dieses Dokument nicht festlegt, solange sie
> nichts ändert, was nach Abschnitt 8 von außen sichtbar ist. Will der Bauende von einer ausdrücklichen Aussage
> dieses Dokuments abweichen, braucht er vorher die Zustimmung des Besitzers. Die Klassennamen in Abschnitt 6
> (`ModuleLoader`, `PassManager`, `IrPrinter`, `AsmPrinter`) sind verbindlich.
>
> **Verhältnis zur Spec:** Widerspricht dieses Dokument der Spec, gilt die Spec. **Ausnahme:** Abschnitt 4 und die
> freigegebenen Zeilen aus Abschnitt 4.1 sind **Änderungsaufträge an die Spec**. Etappe M0 trägt sie in die Spec
> ein, außer den Teilen, die nach Abschnitt 4 bzw. der Klarstellung in Abschnitt 4.1 erst später hineinkommen
> (nach der Antwort auf eine Frage, oder in M5 bzw. M11). Danach gibt es keinen Widerspruch mehr.
> **Klarstellung:** Nichts, was von Abschnitt 4 oder 4.1 abhängt, wird gebaut, bevor der betreffende Teil in der
> Spec steht. Das Anti-Ziel in Abschnitt 2 ("ein Verhalten, das nur in diesem Dokument steht") meint Verhalten,
> das noch immer nur hier steht, **nachdem** es nach diesen Regeln in die Spec hätte kommen müssen.
>
> **Freigabe:**
> - Entwurf als Ganzes: **erteilt am 30.10.2026**. Der Besitzer hat sich vorbehalten, den Entwurf nach dem Nachlesen
>   noch zu ändern. Eine solche Änderung gilt ab ihrem Commit.
> - Vorschläge aus Abschnitt 4.1: **erteilt am 02.11.2026**. Die Zeile *Import der Standardbibliothek* (vorher
>   *Automatisch sichtbar*) hat der Besitzer dabei geändert. Daraus entstanden F62–F66: F62 ändert diese Zeile und
>   die Zeilen *Thread* und *print*, F63, F64 und F66 die Zeile *Module* in Abschnitt 4, F65 die Zeile
>   *Standardbibliothek* und Abschnitt 5. Die Zeilen *Thread*, *print* und *Standardbibliothek* hat er unverändert
>   freigegeben; sie sind danach an die Antworten zu F62 und F65 angepasst. F67 und F68 kamen am selben Tag aus einer
>   Klarstellung des Besitzers zu F53 hinzu und ändern ebenfalls die Zeile *Module*.
> - Offene Fragen: in `docs/superpowers/specs/2026-10-28-open-questions.md` (F1–F71, K1–K4), **beantwortet am 28.10.
>   bis 02.11.2026**. Jede Antwort steht dort unter ihrer Frage. Sprachantworten kommen in M0 in die Spec, außer
>   Antworten zu einer Zeile aus Abschnitt 4.1: Sie kommen mit dieser Zeile in die Spec, also in M0, für die Zeilen
>   *print* und *Import der Standardbibliothek* erst in M5 und für die Zeile *Thread* erst in M11 (Klarstellung in
>   Abschnitt 4.1).
>
> Nach einer Freigabe steht an der jeweiligen Stelle "erteilt am <Datum>" (`<Datum>` ist ein Platzhalter).
>
> Solange bei "Entwurf als Ganzes" *ausstehend* steht, ändert der Bauende nur diesen Entwurf, das
> Fragen-Dokument und den Arbeitsplan. Er beginnt keine Etappe, auch nicht M0, und pusht nichts außer diesen
> drei Texten (Abschnitt 3, Punkt *Pushen*).
>
> **Begriffe in diesem Dokument:**
> - *Besitzer*: der Eigentümer des Projekts. Er entwirft die Sprache und trifft die Entscheidungen.
> - *Bauender*: wer den Referenz-Compiler nach diesem Dokument baut.
> - *Referenz-Compiler*: der Compiler auf dem Branch `ipp-reference`.
> - *Referenzparameter*: ein Parameter der Form `&T` (Spec 13.1). Das Wort *Referenz* allein wird in diesem
>   Dokument nicht benutzt. In der Spec heißt er *reference parameter*.
> - *Verweis*: ein Wert vom Typ einer Klasse, eines Interfaces, `T[]` (ohne Länge) oder `str`. Er zeigt auf ein
>   Objekt, ein Array oder einen `str`, oder er ist `null`. Ein Verweis ist kein Referenzparameter. In der Spec
>   heißt er *object reference*.
> - *Typparameterliste*: die Liste `<T, U>` in einer Deklaration (`class Box<T>`, `fn <T> T first(T[] a)`).
> - *Typargumentliste*: die Liste `<i32, str>` bei einer Benutzung (`Box<i32>`).
> - *Variable Typliste*: ein Typparameter `A...`. Ein Parameter oder Feld `A... args` hat den *Typ einer
>   variablen Typliste*.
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
Standardbibliothek benutzen nach außen nur `kernel32.dll` von Windows. Ein Programm benutzt zusätzlich nur
DLLs, die es selbst mit `DLL_PATH` angibt. Importiert wird von diesen nur eine DLL, von der das übersetzte
Programm mindestens ein `import_from`-Symbol aufrufen kann (F45, beantwortet: A).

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
- Für jede Sprachregel gibt es Tests (Abschnitt 3.1, Punkt 2), für jedes Sprachmittel mit Laufzeitverhalten ein
  Programm, das als `.exe` läuft und geprüft wird.
- Die vorhandenen Interfaces (`frontend`, `ir`, `middleend`, `backend`, `object`, `linker`, `driver`) werden
  umgesetzt. Reichen sie nicht, werden sie geändert. Der Bauende begründet jede Änderung im Javadoc des
  Interfaces und im Arbeitsplan. Eine Zustimmung des Besitzers ist dafür nicht nötig (K1, beantwortet: A).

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

- Java 21, Gradle, Paket `org.example.compiler`. Tests mit JUnit Jupiter in der Version aus `build.gradle`
  (derzeit `junit-bom:6.0.0`). Die Version wird nicht geändert.
- Basis ist Commit `1ae5caa` auf `ipp-reference`. Er übernimmt `IppLexer` und `FileSource` in dem Stand, den
  `0-String-UTF8-UTF16-Numbers` am 28.10.2026 hatte (einschließlich der damals noch nicht committeten Änderungen).
  Spätere Änderungen auf dem Branch des Besitzers werden **nicht** übernommen, außer der Besitzer verlangt es
  ausdrücklich.
- Ausführbare Programme werden nur unter Windows gestartet. Tests, die eine `.exe` ausführen, werden auf anderen
  Systemen übersprungen (`@EnabledOnOs(WINDOWS)`).
- **Pushen:** Der Bauende pusht selbst und ohne Rückfrage nach `origin/ipp-reference`, sobald eine Etappe nach
  Abschnitt 3.1, Punkt 4 fertig ist. Das ist die ausdrückliche Erlaubnis des Besitzers vom 28.10.2026
  ("ipp-reference, pushen"). Zwischenstände werden lokal committet, aber nicht gepusht. Gepusht wird nie ein
  anderer Branch und nie mit `--force`. Ein Commit, der nur Texte (Abschnitt 3.2) ändert, darf vor dem Ende
  einer Etappe gepusht werden, wenn seine Prüfung nach Abschnitt 3.2 abgeschlossen ist und auf dem Branch vor
  ihm kein ungepushter Commit liegt, der Code oder Tests ändert. Sonst wird er mit dem nächsten Etappen-Push
  gepusht. Umsortieren lokaler Commits (`git rebase`) ist dafür nicht erlaubt.

## 3.1 Spec-Treue: wie sie abgesichert wird

1. **Die Spec zuerst.** Was gebaut wird, steht vorher in der Spec. Gibt es dort eine Lücke (ein Verhalten ist
   nicht festgelegt, oder zwei Stellen widersprechen sich), wird nicht weitergebaut, was davon abhängt. Die
   Lücke kommt in `docs/superpowers/specs/2026-10-28-open-questions.md` und wird dem Besitzer vorgelegt. Seine
   Antwort kommt in die Spec, erst danach in den Code. Wann vorgelegt wird und ob eine Etappe mit offenen Lücken
   als fertig gilt, legt K4 fest (beantwortet: A): Lücken werden gesammelt und am Ende der Etappe gemeinsam
   vorgelegt. Eine Lücke, die die ganze Etappe aufhält, wird sofort vorgelegt. Eine Etappe darf mit offenen
   Lücken abgeschlossen und gepusht werden, wenn jede Lücke im Arbeitsplan steht und vorgelegt ist. Der abhängige
   Teil wird nachgeholt, sobald die Antwort kommt. Spätere Etappen dürfen beginnen.
2. **Jede Regel hat Tests.** Zu jeder Regel der Spec gibt es mindestens einen Test, der sie einhält, und einen,
   der sie verletzt (Ausnahmen in Abschnitt 3.2, Regel 7). Eine *Regel* ist ein Satz oder Aufzählungspunkt der
   Spec mit einer Formulierung aus Abschnitt 3.2, Regel 2, oder ein beschreibender Satz nach derselben Regel.
   Ein *Test* einer Regel ist eine markierte Zeile (`// expect-error`, `// expect-warning`), eine Datei unter
   `valid/` oder ein Programm unter `run/`. Eine Datei darf mehrere Regeln prüfen und nennt dann im
   Kopfkommentar jeden Spec-Abschnitt, den sie prüft. Ein Programm unter `run/` brauchen nur Sprachmittel mit
   Laufzeitverhalten (Abschnitt 2, Ziele). Sprachmittel ohne Laufzeitverhalten brauchen keines. Regeln mit
   *is unspecified* brauchen keinen Test. Eine Liste im Arbeitsplan ordnet Spec-Abschnitte ihren Tests zu, damit fehlende Tests
   auffallen. Jede Warnung der Spec wird in der Etappe gebaut und mit `// expect-warning` getestet, die das
   zugehörige Sprachmittel baut.
3. **Widerspruch zwischen Spec und anderem Text.** Beantwortet die Spec eine Frage eindeutig, gewinnt sie, und
   das Gegenstück (Test, Beispiel im Leitfaden, Javadoc) wird angepasst. Ist die Spec an dieser Stelle selbst
   unklar, ist das eine Lücke nach Punkt 1. Hält der Bauende eine eindeutige Spec-Regel für einen Fehler, legt
   er das dem Besitzer vor. Bis zur Antwort ändert er weder die Spec noch das Gegenstück.
4. **Prüfung am Ende jeder Etappe.** Bevor eine Etappe als fertig gilt, prüfen **mindestens zwei**
   Claude-Unteragenten, die nichts voneinander wissen, Implementierung, Tests und Leitfaden gegen die
   betroffenen Spec-Abschnitte. Sie suchen gezielt nach Abweichungen, auch nach Verhalten, das die Spec gar
   nicht vorsieht. Jeder Fund wird behoben, als Lücke nach Punkt 1 vorgelegt oder, wenn der Bauende ihn nach
   Prüfung gegen die Spec für falsch hält, mit Begründung im Arbeitsplan verworfen. Nach Korrekturen prüft ein
   neuer, unabhängiger Unteragent die geänderten Stellen. Eine Etappe mit offenen Abweichungen gilt nicht als
   fertig.
5. **Leitfaden und Spec bleiben gleich.** Der Leitfaden darf erklären und Beispiele geben, aber keine Regel
   enthalten, die nicht in der Spec steht.

## 3.2 Unmissverständliche Texte: Schreibregeln

Gilt für die Spec, dieses Dokument, den Arbeitsplan, das Fragen-Dokument, alle READMEs und `.md`-Dateien sowie
für die Kopfkommentare der Testdateien. Der HTML-Leitfaden folgt denselben Regeln, soweit sie auf HTML passen.

1. **Ein Begriff, eine Bedeutung.** Jeder Fachbegriff wird einmal definiert und danach immer gleich benutzt.
   Keine Synonyme für dasselbe (nicht abwechselnd "reference", "handle" und "pointer") und kein Wort für zwei
   Dinge. Die Spec bekommt dafür einen Abschnitt *Terms* als **Spec 0**, vor Spec 1. Die Nummern der übrigen
   Spec-Abschnitte ändern sich dadurch nicht. Ein später eingefügter Abschnitt bekommt die nächste freie Nummer
   am Ende seines übergeordneten Abschnitts, damit bestehende Verweise gültig bleiben. Eine Nummer wird nie neu
   vergeben, auch wenn ihr Abschnitt entfällt.
2. **Feste Formulierungen in der Spec.** Die Spec drückt Regeln nur mit diesen Formulierungen aus und erklärt
   jede in Spec 0:
   - *must* / *must not*: eine Anforderung an das Programm. Jeder Satz mit *must* nennt im selben Satz die
     Folge eines Verstoßes (*…; otherwise it is an error* oder *…; otherwise the behaviour is undefined*). Legt
     die Spec die Folge bisher nicht fest, ist das eine Lücke nach Abschnitt 3.1, Punkt 1.
   - *may*: erlaubt, nicht verlangt
   - *is an error*: der Compiler lehnt das Programm ab
   - *gives a warning*: der Compiler meldet eine Warnung und übersetzt das Programm
   - *stops the program with a runtime error*: Meldung auf der Fehlerausgabe, Exit-Code 70 (Abschnitt 4.1,
     Zeile *Laufzeitfehler*)
   - *is undefined behaviour*: die Spec legt für das Programm von diesem Zeitpunkt an nichts mehr fest. Ausgabe,
     die vorher geschrieben wurde, bleibt geschrieben.
   - *is unspecified*: eine von mehreren zulässigen Möglichkeiten; ein Programm darf sich auf keine verlassen

   Beschreibende Sätze im Präsens ("Overflow wraps around") legen ebenfalls Verhalten fest und bleiben erlaubt.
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
   echte Syntax (Typparameter- und Typargumentlisten wie `Box<T>`, `<A...>`, `unsafe_cast<T>(x)`). Benannte Platzhalter in spitzen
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
3. Danach liest eine **neue** frische Instanz dieselben Unterlagen wie in Punkt 1, dazu den Hinweis, welche
   Stellen geändert wurden. Punkt 1 ist Runde 1. Die Prüfung ist *ohne offene Funde*, wenn die letzte Runde
   keine neue plausible Stelle gemeldet hat. Meldet Runde 3 noch plausible Stellen, trägt der Bauende sie als
   offen in den Arbeitsplan ein und legt sie dem Besitzer vor. Die Prüfung gilt dann als *abgeschlossen* (das
   genügt für Abschnitt 3, Punkt *Pushen*), aber nicht als *ohne offene Funde* (das verlangt M0 in
   Abschnitt 5). Eine Prüfung ohne offene Funde ist immer auch abgeschlossen. Mehrere Änderungen dürfen in einer Prüfung zusammen geprüft werden.
4. Die Prüfung am Ende einer Etappe (Abschnitt 3.1, Punkt 4) umfasst diese Prüfung ebenfalls.

## 4. Sprachänderungen, die zuerst nachgezogen werden

Die Entwurfsrunde vom 27. und 28.10.2026 hat Entscheidungen des Besitzers ergeben, die noch nicht in Spec, Tests
und Leitfaden stehen. Etappe M0 trägt sie nach und stellt die bisherigen Beispiele um. Die Tabelle fasst die
Entscheidungen zusammen. Wo eine Zusammenfassung noch nicht genau genug für eine Spec-Regel ist, nennt die
letzte Spalte die offene Frage aus dem Fragen-Dokument. Diese Einzelheiten kommen erst nach der Antwort in die
Spec.

**Klarstellung:** Steht in der Spalte *Offen* "beantwortet (…)", ist jede dort genannte Frage beantwortet. Ein
Buchstabe hinter der Nummer nennt die gewählte Option, "eigene Antwort" oder eine Nummer ohne Buchstaben verweist
auf den Wortlaut und die Bedeutung unter der Frage. Die Einzelheiten stehen dann in der Antwort im Fragen-Dokument,
nicht in der Spalte *Entscheidung des Besitzers*, und kommen mit dieser Zeile in die Spec. Dasselbe gilt für die
Spalte *Offen* in Abschnitt 4.1.

| Thema | Entscheidung des Besitzers | Offen |
|---|---|---|
| Speicher | manuell, mit `new` und `delete` und einem Destruktor `~K()` (`K` ist ein Platzhalter für den Klassennamen). `delete x;` tut bei `null` nichts, gibt sonst frei, und setzt danach `x` auf `null`. Jeder Zugriff über einen anderen Verweis auf das freigegebene Objekt ist danach undefiniertes Verhalten (Einzelheiten und Warnung: F22). Destruktoren laufen von der Unterklasse zur Oberklasse. Eine Klasse ohne Destruktor hat einen leeren. | beantwortet (F21 A, F22 A, F23 A) |
| Arrays mit eigenem Speicher | `i32[] s = {1, 2, 3};` und `u8[] t = u8"…";` (Länge aus dem Startwert) oder `u8[256] b;` (Länge angegeben, mit Nullen gefüllt). Ist die angegebene Länge größer als der Startwert, wird mit Nullen aufgefüllt. Lokal liegt der Speicher auf dem Stack, als Feld direkt im Objekt. Ein solches Array kann nicht Ziel einer Zuweisung sein (`s = t;` ist ein Fehler) und nicht mit `delete` freigegeben werden. `return s;` mit einem Array `s` mit eigenem Speicher ist ein Fehler, auch bei einem Feld (`return this.buf;`). Ob und wie ein Verweis ein solches Array bekommt (`i32[] r = s;`), legt F25 fest. Muster zum Befüllen (`{$0 - $39 = $}`) legt F55 fest. | beantwortet (F24 A, F25 A, F55, F56 A) |
| Array-Verweise | `T[]` **ohne** Länge und ohne Startwert-Literal ist ein Verweis wie eine Variable vom Typ einer Klasse, anfangs `null`. Beispiele: Feld `u8[] pixels;`, spätes Zuweisen `x = new i32[5];`, Rückgabe `fn i32[] make()`, Parameter `fn sum(i32[] v)`. Ein Verweis kann auf ein Heap-Array (`new i32[n]`, `new i32[] {…}`, `new u8"…"`) oder auf ein übergebenes Array mit eigenem Speicher zeigen. `delete` über einen Verweis auf ein Array mit eigenem Speicher ist undefiniertes Verhalten. Ob die `null`-Warnungen aus Spec 9.4 auch für Verweise gelten, legt F47 fest. | beantwortet (F25 A, F26 A, F47 A mit Zusatz) |
| Arrays allgemein | Der Index wird **zur Laufzeit nicht** geprüft. Ein Zugriff außerhalb von 0 bis `length - 1` (beide eingeschlossen) ist undefiniertes Verhalten. Das gilt auch für `s[i]` auf `str`. Wann ein Index außerhalb einer beim Kompilieren bekannten Länge ein Fehler und wann er eine Warnung ist, legt F44 fest. `.length` hat den Typ `i64`. | beantwortet (K3 A, F44 eigene Antwort, F58 A) |
| Text | `str` ist UTF-16, `u8[]` ist UTF-8. `str`-Literale stehen fest im Programm, `delete` gibt sie nicht frei. Zur Laufzeit erzeugte `str` gibt man mit `delete` frei. `==` und `!=` auf `str` vergleichen **Adressen**. Den Inhalt vergleicht eine Funktion der Standardbibliothek. | beantwortet (F27 A, F28 A) |
| Überladen | Funktionen, Methoden und Konstruktoren dürfen gleiche Namen mit verschiedenen Parametern haben. Ein mehrdeutiger Aufruf ist ein Fehler. `&square` (`square` ist ein Beispielname) wählt die Überladung über den Zieltyp. Ohne Zieltyp ist es bei mehreren Kandidaten ein Fehler. (Zum Vergleich: wie in Java.) | beantwortet (F10 A mit Warnung, F11 A) |
| Referenzparameter | Parameter `&T`. Beim Aufruf steht vor dem Argument immer `ref`: `swap(ref a, ref b)`. Die Zusätze `synchronized` und `volatile` gehören zum Typ eines Referenzparameters (`&synchronized i32`, `&volatile i32`) und müssen genau zum Argument passen. Ein Parameter ohne `&` kann nicht `synchronized` oder `volatile` sein. | beantwortet (F6 A, F7 A) |
| Funktionszeiger | Aufruf über den Zeiger direkt: `f(3)`. `(@f)(3)` ist ein Fehler. Methodenzeiger über `&(K.m)` (`K` und `m` sind Platzhalter): Das Objekt ist der erste Parameter, aufgerufen wird die Methode der tatsächlichen Klasse des Objekts. | beantwortet (F8 Teil a A, Teil b eigene Antwort, F9 A) |
| Generics | Schreibweise `class Box<T>` und `fn <T> T first(T[] a)`. Einschränkungen `<T extends K implements (I, J)>` (`K`, `I`, `J` sind Platzhalter). Eine variable Typliste `A...` steht in der Typparameterliste zuletzt und höchstens einmal (`<A...>`, `<T, A...>`). Einen Parameter vom Typ einer variablen Typliste kann man innerhalb des Rumpfs nur als Ganzes weiterreichen (`work(args...)`). Für jede benutzte Belegung der Typparameter entsteht eine eigene Kopie (Monomorphisierung). Die Typen werden aus den Argumenten abgeleitet. Was außer Klassen und Funktionen generisch sein kann, legt F42 fest. Ob jede Belegung eigene `static`-Felder hat, legt F41 fest. Die Typparameter-Arten `primitive_type` und `primitive_num` legt F52 fest. | beantwortet (F12 B, F13 A, F14 A und D, F17 A, F41 A, F42 A, F52, F57) |
| Threads | `new Thread(&add, ref total, 5)`, möglich über Generics. `Thread` hat eine Methode `join()`, Ergebnisse kommen über Referenzparameter zurück. Ein Data Race ist undefiniertes Verhalten. Was ein Data Race ist, legt F20 fest. Was `synchronized (a)` bei einem Referenzparameter `a` sperrt, legt F39 fest. | beantwortet (F18 A, F19 B, F20 C, F39 A) |
| Neue Operatoren | `<<`, `>>`, `&`, `\|`, `^`, `~` sowie `&=`, `\|=`, `^=`, `<<=`, `>>=`, nur für Ganzzahlen. `>>` schiebt bei Typen mit Vorzeichen das Vorzeichen nach, bei Typen ohne Vorzeichen Nullen. Schiebeweiten werden **nicht** maskiert: Was bei einer zu großen oder negativen Weite gilt, legen F3 und F49 fest. Neu sind außerdem die Rotationen `<<<` und `>>>` mit `<<<=` und `>>>=` (F50). Innerhalb einer Typparameterliste oder Typargumentliste schließt `>>` zwei solche Listen. Wann zwei `>` zu `>>` werden, steht unten unter *Shift nach rechts*. | beantwortet (F3 eigene Antwort, F43 A, F49, F50) |
| Klammer-Pflicht | Eine Rangfolge gibt es nur noch für einstellige Operatoren, für `*`, `/`, `%`, für `+`, `-`, für Vergleiche und für `&&` oder `\|\|`. Alle anderen Mischungen von Operatoren müssen geklammert werden. Der **Operand** des **Präfix**-Operators `&` (Adresse) und des Präfix-Operators `@` (Dereferenz) in einem Ausdruck ist nach der Rangfolge (Postfix bindet stärker, F1) entweder ein einzelner unqualifizierter Name oder eine Klammer `( … )`, an die kein Postfix-Teil (`.`, `->`, `[ ]`, Aufruf) anschließt. **Ausnahme** (K2, beantwortet: B): Mehrere `@` dürfen direkt hintereinander stehen (`@@pp = 9;`). Dann gilt die Regel für den Operanden des letzten `@`. Eine Kette aus `&` und `@` gemischt (`&@p`, `@&x`) ist ein Fehler. Daher sind `@p.x`, `@p->x`, `@p[i]`, `@f()`, `@(p).x`, `&a[i]`, `&(a)[i]` und `&o.f` Fehler. Man schreibt `(@p).x` oder `@(p.x)`, `(@p)[i]` oder `@(p[i])`, `&(a[i])`, `&(o.f)`. `@p++;` ist `(@p)++;`, weil `++` nur als eigene Anweisung steht (Spec 6). **Klarstellung:** Die Regel für `&` und `@` gilt nicht für das zweistellige `&` (Bit-Und): `x & 0xFF` ist erlaubt. Sie gilt nicht in Typen: `@@i32`, `@i32[]`, `@fn i32 (i32)` und `&synchronized i32` sind gültige Typen. Ein qualifizierter Name ist kein einzelner Name: `&ln.helper` und `&Counter.created` sind Fehler, man schreibt `&(ln.helper)` und `&(Counter.created)`. Einen Cast `(T) x` gibt es nach F48 nicht mehr, jeder Cast heißt `cast<T>(x)`. `( … )` in einem Ausdruck ist deshalb immer eine Klammer. | beantwortet (F1 A und C, F2 A, K2 B, F48 C) |
| Präprozessor | Es gibt kein `#if`. Makros dürfen über mehrere Zeilen gehen, mit `\` am Zeilenende. | beantwortet (F35 A, Teil a und b) |
| Module | Re-Export mit `export import`. Die Standardbibliothek wird mit dem Compiler installiert, ein anderer Pfad lässt sich per Option angeben. Das Paket `std` ist für sie reserviert. Die Schreibweise der Import-Zeilen (Dateipfad statt Modulname, `"…"` und `<…>`) legt F54 fest, das Weitergeben einer einzelnen Deklaration F53. Deklariert ein Modul auf oberster Ebene (Funktion, Klasse, Interface, globale Konstante) etwas mit dem Namen einer Deklaration, die es einzeln importiert (`import X from …;`, `X` ist ein Platzhalter), ist das ein Fehler auf der Zeile der eigenen Deklaration, auch wenn sich die Parameter unterscheiden (F63, F66). Beispiel: Nach `import print from <std/io.ipp>;` ist `fn print(i32 x) { … }` ein Fehler auf der Zeile von `fn print`; `fn println(str s) { … }` ist gültig. Eine Methode, ein Feld, ein Parameter oder eine lokale Variable mit diesem Namen ist kein Fehler und verdeckt den importierten Namen in ihrem Gültigkeitsbereich (F66). Einzeln importieren (`import X from …;`, auch mit `export` davor) darf man eine Deklaration nur, wenn sie nach Spec 12.2 im importierenden Modul sichtbar ist: mit `export` immer, mit `protected` nur, wenn das importierende Modul im selben Paket liegt wie das Modul der Deklaration. Sonst ist der Import ein Fehler auf seiner Zeile (F67). Eine mit `export import X from …;` weitergegebene Deklaration zählt im weitergebenden Modul wie eine eigene Deklaration mit `export` und lässt sich auch dort einzeln importieren (F68). Weitergeben (`export import X from …;`) kann man eine einzelne Deklaration nur, wenn sie `export` trägt, sonst ist das ein Fehler auf der Zeile von `export import` (F68). `import <std.ipp>;` macht jedes Modul der Standardbibliothek mit dem Präfix `std.` erreichbar, z.B. `std.io.println("a");`. Dazu gibt die Datei `std.ipp` jedes Modul der Standardbibliothek mit `export import` weiter (F31, F64). | beantwortet (F30 A, F31 A, F53, F54, F59 A, F63 A, F64 A, F66 A, F67 A, F68 A) |
| `import_from` | auch auf oberster Ebene einer Datei, dann ist es eine Funktion des Moduls. In einer Klasse ist es eine statische Methode. | – |
| `3.` | bleibt eine gültige Zahl (`f64`). | beantwortet (F4 eigene Antwort, F51) |
| Block-Kommentare und Bedingungsoperator `c ? a : b` | Block-Kommentare `/*` … `*/` sind erlaubt, nicht verschachtelt; ein Block-Kommentar zählt wie Leerraum zwischen Tokens und darf über mehrere Zeilen gehen, ein Zeilenumbruch in ihm beendet trotzdem eine Direktive wie jeder andere Zeilenumbruch (F82). Neu ist der Bedingungsoperator `c ? a : b` (`c`, `a`, `b` sind Platzhalter) mit dem Token `?`: niedrigste Rangfolge (unter `&&` und `\|\|`), rechtsassoziativ, braucht keine Klammern (eine Ergänzung der Zeile *Klammer-Pflicht*: `x > 0 && y > 0 ? 1 : 2` ist erlaubt); ausgewertet wird nur der gewählte Zweig. Die Bedingung hat den Typ `bool`, beide Zweige haben denselben Typ, mit denselben Ausnahmen wie bei `=` (F83). (Zum Vergleich: wie in Java, aber ohne Angleichung der Zahltypen.) | beantwortet (F82 Teil 1 A, Teil 2 eigene Antwort mit Rückfrage; F83 Teil 1 A, Teil 2 A) |
| `defer` | Neues Schlüsselwort `defer`. Hinter `defer` steht genau eine Anweisung oder ein Block, die *aufgeschobene Anweisung*. Sie läuft nicht an der Stelle des `defer`, sondern wenn der umgebende Block `{ … }` verlassen wird, egal wie (Ende, `return`, `break`, `continue`), in einer Schleife also in jedem Durchlauf. Die Klammer zählt genau die Fälle auf, die die Antwort nennt. **Klarstellung:** `goto` gehört nicht dazu: Was gilt, wenn ein `goto` den Block verlässt, in ihn hineinspringt, ein `defer` überspringt oder aus einem `defer` herausführt, ist offen (Arbeitsplan, Zeile M0.7). Mehrere `defer` laufen in umgekehrter Reihenfolge, das zuletzt geschriebene zuerst. Die aufgeschobene Anweisung liest ihre Werte erst, wenn sie läuft: `defer delete p;` gibt frei, worauf `p` dann zeigt. Beispiel: `{ i32[] p = new i32[4]; defer delete p; … }` (`p` ist ein Platzhalter). `return`, `break` und `continue`, die aus einem `defer` herausführen, sind ein Fehler; ein `defer` in einem `defer`-Block ist erlaubt. Bei einem Laufzeitfehler laufen ausstehende `defer` nicht. Gebaut wird `defer` in M5 mit `new` und `delete` (Abschnitt 5). (Zum Vergleich: wie in Zig und Swift.) | beantwortet (F102 Teil 1 A, Teil 2 A, Teil 3 A) |

**Neue Schlüsselwörter.** Jedes Wort ist ein eigenes Token. Die Zeilen `cast`, `primitive_type` und `primitive_num`
kommen aus den Antworten auf F48 und F52, die Zeile `defer` aus der Antwort auf F102:

| Schlüsselwort | Token-Art | Bedeutung |
|---|---|---|
| `delete` | `DELETE` | gibt ein Objekt, ein Heap-Array oder einen `str` frei: `delete x;` |
| `ref` | `REF` | kennzeichnet beim Aufruf ein Argument für einen Referenzparameter: `swap(ref a, ref b)` |
| `cast` | `CAST` | Cast: `cast<i64>(x)` (F48) |
| `primitive_type` | `PRIMITIVE_TYPE` | Art eines Typparameters: `<primitive_type C>` (F52) |
| `primitive_num` | `PRIMITIVE_NUM` | Art eines Typparameters: `<primitive_num D>` (F52) |
| `defer` | `DEFER` | schiebt eine Anweisung oder einen Block auf, bis der umgebende Block verlassen wird: `defer delete p;` (F102) |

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
| `<<<` | `LESS_LESS_LESS` | Rotation nach links (F50) |
| `<<<=` | `LESS_LESS_LESS_EQUAL` | `a <<<= b` (F50) |
| `$` | `DOLLAR` | Index in einem Muster: `new i32[40] {$0 - $39 = $}` (F55) |
| `?` | `QUESTION` | Bedingungsoperator `c ? a : b` (F83) |

**Shift nach rechts.** Für `>>` und `>>=` gibt es **keine** eigene Token-Art. Der Lexer liefert `>>` als die zwei
Tokens `GREATER`, `GREATER` und `>>=` als die zwei Tokens `GREATER`, `GREATER_EQUAL`. Der Parser setzt sie zu `>>`
bzw. `>>=` zusammen, wenn beide Tokens laut `SourceSpan` ohne Zeichen dazwischen stehen **und** der Parser an
dieser Stelle nach einem vollständigen Operanden einen zweistelligen Operator oder einen Zuweisungsoperator
erwartet. Innerhalb einer Typparameterliste oder Typargumentliste, die mit `<` geöffnet wurde, setzt er nie
zusammen, auch wenn die Liste in einem Ausdruck steht. Dieselben Regeln gelten für `>>>` (drei Tokens `GREATER`)
und `>>>=` (`GREATER`, `GREATER`, `GREATER_EQUAL`) aus F50. **Klarstellung:** Erfüllen drei Tokens diese
Bedingungen, setzt der Parser sie zu `>>>` bzw. `>>>=` zusammen, nie zu `>>` und einem folgenden `>` oder `>=`. Welche `SourceSpan` bei Tokens aus einer
Makro-Ersetzung zählt, legt F43 fest (beantwortet: A). **Klarstellung:** `x >>= 2;` ist eine Anweisung und wird trotzdem zusammengesetzt.
`new Box<Box<i32>>()` und `unsafe_cast<Box<i32>>(x)` enthalten zwei schließende `>`. `a > > b` (mit Leerzeichen)
ist kein Shift, sondern ein Fehler.

### 4.1 Vorschläge für Lücken der Spec

Diese Punkte hat die Spec bisher nicht oder anders festgelegt. Eine Zeile, die eine bestehende Spec-Regel
ändert, sagt das in der Spalte *Offen* ("ändert Spec <Nummer>"). Die Zeile *Ziel der Phasen-Tests* ändert keine
Spec-Regel, sondern nur `src/test/resources/ipp/README.md`, und kommt nicht in die Spec. Sie steht hier, damit
der Besitzer sie freigibt.

Die Zeilen sind **Vorschläge des Bauenden an den Besitzer**. Solange im Kopf dieses Dokuments bei "Vorschläge
aus Abschnitt 4.1" *ausstehend* steht, sind sie offene Lücken nach Abschnitt 3.1, Punkt 1 und kommen nicht in
die Spec. Mit der Freigabe gilt jede Zeile, die der Besitzer nicht gestrichen hat, in der Fassung, die dann in
der Tabelle steht. Eine geänderte Zeile gilt also in der geänderten Fassung. Streichungen und Änderungen macht
er direkt in der Tabelle und markiert jede geänderte Zeile in der Spalte *Offen* mit "geändert am <Datum>". Was
er streicht, wird nicht gebaut. Freigegebene Zeilen kommen als **normale Regeln** in die Spec, ohne
Sondermarkierung, und zwar in M0, soweit der folgende Absatz nichts anderes sagt.

**Klarstellung:** In die Spec kommen nur die Sprachregeln einer Zeile. Sätze über den Ablauf (wer entwirft,
wann vorgelegt wird) kommen nicht hinein. Ein Vergleich "(Zum Vergleich: …)" kommt höchstens als zusätzlicher
Hinweis nach Abschnitt 3.2, Regel 3 hinein. Ein Teil mit "siehe F<n>", "Einzelheiten: F<n>", "entscheidet
F<n>" oder "(F<n>)" kommt erst mit der Antwort auf F<n> hinein (`<n>` ist ein Platzhalter für die Nummer). Die
Zeile *Standardbibliothek* ist nur Ablauf und kommt nicht in die Spec. Die Zeilen *print* und *Import der
Standardbibliothek* kommen erst in M5 in die Spec, die Zeile *Thread* erst in M11, jeweils wenn der zugehörige Teil der
API nach der Zeile *Standardbibliothek* entschieden ist. **Ausnahme:** Die Antworten F15 und F16 (variable
Typlisten), die in der Spalte *Offen* der Zeile *Thread* stehen, kommen schon in M0 in die Spec (F70, beantwortet: A). F18 und F19 stehen auch in der Spalte *Offen* der Zeile
*Threads* in Abschnitt 4. Sie kommen trotzdem nicht in M0, sondern F19 mit der Zeile *Import der
Standardbibliothek* in M5 und F18 mit der Zeile *Thread* in M11 (F71, beantwortet: A).

| Thema | Vorschlag | Offen |
|---|---|---|
| Generische Methoden | Eine *generische Methode* ist eine Methode mit eigener Typparameterliste (`fn <U> U map(…)`). Methoden einer generischen Klasse ohne eigene Typparameterliste sind keine generischen Methoden: Sie dürfen `abstract` sein, `override` tragen und Interface-Methoden umsetzen, weil jede Belegung wie `Box<i32>` eine eigene vtable bekommt. Eine generische Methode darf nicht `abstract` sein, trägt nie `override` und steht nicht in einem Interface. Deklariert eine Unterklasse eine Methode mit dem Namen einer geerbten generischen Methode und mit gleich vielen Typparametern und Parametern, deren Typen nach Umbenennen der Typparameter gleich sind, ist das ein Fehler (Spec 10.3). Beispiel: Erbt die Klasse `fn <U> U map(U x)`, ist `fn <V> V map(V x)` ein Fehler, `fn i32 map(i32 x)` eine erlaubte Überladung. (Zum Vergleich: wie Templates in C++, die nicht virtuell sein können.) | – |
| Prüfen generischer Rümpfe | Der Rumpf wird **einmal** gegen die Einschränkungen geprüft, nicht pro Belegung. Bei uneingeschränktem `T` ist z.B. `a + b` ein Fehler. Was genau erlaubt ist: siehe F13 und F52. Ob Aufrufe überladener Funktionen im Rumpf dabei einmal oder in jeder Kopie neu aufgelöst werden und ob Warnungen pro Kopie entstehen, legt F40 fest. (Zum Vergleich: wie Java.) | beantwortet (F13 A, F40 A, F52, F57) |
| `Thread` | `Thread<A...>` ist eine generische Klasse der Standardbibliothek im Modul `std.thread` (Datei `std/thread.ipp`, F19, F62). Sie speichert den Funktionszeiger und die Argumente in einem Feld vom Typ ihrer variablen Typliste (`A... args`). | beantwortet (F15 A, F16 A, F18 A, F19 B, F62 Teil 2 A) |
| Import der Standardbibliothek | Kein Modul der Standardbibliothek ist ohne `import` sichtbar. Eine Deklaration der Standardbibliothek ist in einem Modul nur erreichbar, wenn das Modul sie oder ihr Modul mit einer Import-Zeile nach F54 importiert: einzeln (`import println from <std/io.ipp>;`, dann `println("a");`), als ganzes Modul (`import <std/io.ipp>;`, dann `io.println("a");`) oder über `import <std.ipp>;` (dann `std.io.println("a");`). `print` und `println` stehen im Modul `std.io`, `Thread` steht im Modul `std.thread` (F62). Ein Modul `std.lang` gibt es nicht. | geändert am 02.11.2026: Der Vorschlag lautete, dass ein Modul `std.lang` mit `print`, `println` und `Thread` in jedem Modul ohne `import` sichtbar ist. Wortlaut des Besitzers: „std.lang muss auch ein import sein.“ Beantwortet (F19 B, F62 Teil 1 B, Teil 2 A). Die Regel bei gleichem Namen (F63) und `import <std.ipp>;` (F64) stehen in Abschnitt 4, Zeile *Module*. |
| `str` | `s.length` hat den Typ `i64` und ist die Anzahl der **UTF-16-Einheiten**, nicht der Zeichen: `"😀".length` ist 2. `s[i]` liefert die UTF-16-Einheit an Position `i` als `chr`. Gültig ist `i` von 0 bis `s.length - 1`, beide eingeschlossen. `s[i]` hat keine Adresse: `s[i] = 'a';`, `&(s[i])` und `ref s[i]` sind Fehler. Es gibt kein `+` für `str`. Zusammensetzen und Vergleichen des Inhalts übernimmt das Modul `std.text`. Ein `str` kann `null` sein. Ob die `null`-Warnungen aus Spec 9.4 für `str` gelten, legt F47 fest. | beantwortet (F47 A mit Zusatz) |
| `export import` | Ein weitergegebenes Modul ist unter dem importierenden Modul erreichbar: Enthält `facade.ipp` die Zeile `export import "geometry/point.ipp";`, schreibt ein Modul mit `import "facade.ipp";` den Namen `facade.point.Point`. Die Schreibweise der Import-Zeilen legt F54 fest, das Weitergeben einer einzelnen Deklaration F53. | beantwortet (F31 A, F53, F54) |
| `DLL_PATH` | Ein Pfad (der Text in Anführungszeichen) **ohne** Ordner, z.B. `"kernel32.dll"`, bezeichnet eine System-DLL. Windows sucht sie beim Start des Programms, der Compiler kopiert sie nicht. Ein **relativer** Pfad mit Ordner, z.B. `"libs/x.dll"`, gilt relativ zum Quellordner, also zu dem Ordner, den `ippc` als `<Quellordner>` bekommt (Abschnitt 6.10, Spec 12.1). Ein **absoluter** Pfad gilt so, wie er ist (Spec 15). Ordner-Trenner sind `/` und der Backslash. Eine DLL mit Ordner muss beim Kompilieren existieren, sonst ist das ein Fehler auf der Zeile des `DLL_PATH`. Der Analyzer meldet ihn, unabhängig von `--emit`. Sie wird neben die `.exe` kopiert, und in die Import-Tabelle kommt nur ihr Dateiname. Kann das übersetzte Programm kein `import_from`-Symbol einer DLL aufrufen, wird diese DLL weder importiert noch kopiert (F45). **Klarstellung:** Nur Kopieren und Import entfallen dann. Die übrigen Regeln dieser Zeile gelten auch für eine solche DLL, z.B. muss eine DLL mit Ordner beim Kompilieren existieren. Haben zwei DLLs mit Ordner denselben Dateinamen (ohne Beachtung der Groß- und Kleinschreibung), oder hat eine DLL mit Ordner den Dateinamen einer System-DLL, die das Programm oder die Laufzeit importiert (z.B. `kernel32.dll`), ist das ein Fehler auf der Zeile des zweiten `DLL_PATH` bzw. des `DLL_PATH` mit Ordner. Das Wort *Name* bezeichnet hier nur den Bezeichner, z.B. `kernel32` in `DLL_PATH kernel32 = "kernel32.dll";`. Programme unter `run/` benutzen nur System-DLLs. Ein Test unter `invalid/analyzer/`, der eine fehlende DLL mit Ordner als Fehler prüft, ist erlaubt. | beantwortet (F32 A, F45 A, F60 Teil 1 A); ändert Spec 15 ("relative to the source folder" gilt nur noch für Pfade mit Ordner) |
| Standardbibliothek | Die API von `std.*` (Namen, Signaturen, Verhalten, auch das Format Zahl → Text, z.B. für `1.0`, NaN, `-0.0`) entwirft der Bauende **als Vorschlag**. Jede Etappe legt den Teil, den sie braucht, nach Abschnitt 3.1, Punkt 1 dem Besitzer vor: M5 `print` und `println` im Modul `std.io` sowie die Art, wie ein Modul der Bibliothek gefunden und geladen wird, M7 die übrige API von `std.io` und die API von `std.text`, M11 `Thread`. M5 baut von den Importen nur `import X from <std/…>;` ohne `export` (`X` ist ein Platzhalter für den Namen einer Deklaration), alle anderen Importe baut M7 (F65). Nach seiner Entscheidung kommt dieser Teil in die Spec, erst danach in den Code. In der Spec steht er in Spec 17. Dieser Abschnitt heißt dann *Standard Library* und ersetzt den bisherigen Inhalt *Built-in Functions (Draft)*. | beantwortet (F65 A) |
| Division | Division durch 0 und Minimum / −1: siehe F5. Bei Gleitkomma gilt IEEE 754. | beantwortet (F5 B) |
| `print` | `print(s)` schreibt den Text ohne Zeilenumbruch, `println(s)` mit Zeilenumbruch. Beide stehen im Modul `std.io` (F62). Die Ausgabe ist UTF-16 auf die Konsole und UTF-8, wenn sie umgeleitet wird. Einzelheiten: F33. | beantwortet (F33 A, F62 Teil 1 B) |
| Laufzeitfehler | Die Fehler, die die Spec zur Laufzeit vorsieht (ein Zyklus bei der statischen Initialisierung, Spec 10.6; dazu nach F46: Der Speicher für `new` reicht nicht, ein Thread kann nicht gestartet werden, oder das Schreiben der Ausgabe schlägt fehl), schreiben eine Meldung auf die Fehlerausgabe und beenden das Programm mit Exit-Code 70. Der Fall aus F36 ist kein Laufzeitfehler. | beantwortet (F34 A, F36 A, F46 A, F60 Teil 2 A) |
| Folgefehler des Parsers | Nach einem Syntaxfehler überspringt der Parser Tokens nach Abschnitt 6.2 (Panic-Mode). Danach meldet er keinen weiteren Parser-Fehler, bis er ein `;` oder `}` gelesen hat, das er nicht übersprungen hat. Das übersprungene `;` beendet diese Zeit also nicht. Eine Datei unter `invalid/parser/` markiert nur die Zeilen der Fehler selbst. M0 ergänzt das in `src/test/resources/ipp/README.md` und in den Regeln für die Zeile einer Meldung in der Spec. | – |
| Ziel der Phasen-Tests | Phasen-Tests (`IppSourceFileTest`, `programs/`) übersetzen ab M0 für das Ziel `Target` = `win`, `Arch` = `x86_64` (Spec 16.2), wie `ippc` (Abschnitt 6.10). M0 ändert den Satz über `x86_64-unknown-linux-gnu` in `src/test/resources/ipp/README.md` entsprechend. Dadurch gilt in Testdateien der Zweig `#case(win)` von `#switch-start Target`. | – (Bemerkung des Besitzers bei der Freigabe: „vorerst nur windows code. Später sollen aber noch andere Betriebssysteme als target dienen können.“ Das entspricht Abschnitt 2, Nicht-Ziele.) |

## 5. Wie gebaut wird: erst ein Durchstich, dann in die Breite

Die Arbeit ist in Etappen geteilt. Jede endet mit grünen Tests und, wenn sie nach Abschnitt 3.1, Punkt 4 fertig
ist, einem Push.

**Etappe einer Testdatei:** Jede `.ipp`-Testdatei nennt im Kopfkommentar ihre Etappe, z.B. `// stage: M6`. Die
Etappe einer `.ipp`-Datei ist die späteste Etappe aller Sprachmittel, die sie benutzt. Bei einem Programm aus
mehreren Dateien (`programs/<name>/`, `run/<name>/`) trägt jede Datei eine Markierung, und für das Programm
zählt die späteste. Die *aktuelle Etappe* ist die, an der gerade gearbeitet wird. Sie steht in einer Datei, die
der Arbeitsplan festlegt. Das Testgerüst geht so vor:
- Ist die aktuelle Etappe M1 oder später, läuft die Lexer-Phase für jede Datei, egal welche Etappe die Datei
  hat. Ist sie M2 oder später, gilt dasselbe für die Präprozessor-Phase.
- In allen anderen Fällen und in allen anderen Phasen (Parser, Analyzer, End-to-End-Lauf) wird eine Datei
  übersprungen, deren Etappe später ist als die aktuelle Etappe.

**Etappe eines Java-Tests** (F69, beantwortet: A): Eine Java-Testklasse oder -methode mit der Annotation
`@Stage("M<n>")` hat die Etappe `M<n>` (`<n>` ist ein Platzhalter für die Nummer). Ist sie später als die aktuelle
Etappe, wird der Test übersprungen. Das gilt als Etappen-Kennzeichnung im Sinn von Grund (a) unten. Ein Java-Test
ohne `@Stage` läuft immer.

Tests der aktuellen Etappe dürfen fehlschlagen, solange die Etappe nicht fertig ist.

**Was "grün" heißt:** Kein Test schlägt fehl, und kein Test wird übersprungen, außer
- (a) wegen der Etappen-Kennzeichnung,
- (b) weil eine frühere Phase in einer `invalid/`-Datei die erwarteten Fehler meldet (`skipIfErrors`),
- (c) bis zu der Etappe, die die jeweilige Phase baut, durch das vorhandene Überspringen von Phasen, die noch
  `UnsupportedOperationException("TODO…")` werfen, und durch die vorhandene Umgehung des Präprozessors für
  Dateien ohne Direktiven. Diese Etappe entfernt das Überspringen bzw. die Umgehung. Für den Präprozessor ist
  das M2, für Parser und Analyzer M3.

Das gilt auch für M0: *Tests kompilieren* heißt dort, dass die Java-Testquellen kompilieren und kein Test
fehlschlägt.

| Etappe | Inhalt | fertig, wenn |
|---|---|---|
| **M0** | Abschnitt 4 und die freigegebenen Zeilen aus 4.1 in Spec, Tests, Leitfaden und `IppTokenKind`, soweit sie nach Abschnitt 4 und der Klarstellung in Abschnitt 4.1 schon in M0 hineinkommen. Antworten auf die bis dahin beantworteten Fragen aus F1–F71 und K1–K4 in die Spec bzw. in diesen Entwurf. Überarbeitung der **vorhandenen** Spec, READMEs und `.md`-Dateien nach Abschnitt 3.2: Spec 0 *Terms*, feste Formulierungen, Beispiel und Gegenbeispiel, Klarstellungen. Die Regeln für die Zeile einer Meldung aus `src/test/resources/ipp/README.md` kommen in die Spec. Aus Spec 18 *Open Questions* werden beantwortete Punkte gestrichen. Der Abschnitt bleibt mit Nummer 18 bestehen, notfalls leer mit dem Satz "No open questions." Verweise auf gestrichene Punkte (z.B. in Spec 14.1) werden durch Verweise auf die neue Regel ersetzt. Etappen-Kennzeichnung `// stage: …` in allen `.ipp`-Testdateien. Lücken, die dabei auffallen, gehen nach Abschnitt 3.1, Punkt 1 an den Besitzer. | Spec und Leitfaden enthalten Abschnitt 4 und die freigegebenen Zeilen aus 4.1, soweit sie schon in M0 hineinkommen, und jede bis dahin beantwortete Frage. Unbeantwortete Fragen (Stand 02.11.2026: keine) und neue Lücken stehen als offen im Arbeitsplan. M0 gilt trotzdem als fertig, unabhängig von der Antwort auf K4. Was von einer offenen Frage abhängt, wird nach Abschnitt 3.1, Punkt 1 nicht gebaut. Prüfung nach Abschnitt 3.2 ohne offene Funde. Tests kompilieren, kein Test schlägt fehl. |
| **M1** | Lexer vollständig, auf Basis von `IppLexer` | alle Lexer- und Token-Tests grün |
| **M2** | Präprozessor | alle Präprozessor-Tests grün |
| **M3** | **Durchstich:** `fn i64 main() { return 42; }` wird zu einer `.exe` mit Exit-Code 42. Jede Stufe existiert in einfachster Form: Parser, AST, Analyzer, IR, Pass-Pipeline mit `mem2reg`, Backend, COFF-Schreiber, Linker, Laufzeit-Einstieg (vorläufig, Abschnitt 6.9), Treiber. | der End-to-End-Test für dieses Programm ist grün |
| **M4** | Ausdrücke, alle Zahltypen, Casts, Variablen, Konstanten, Kontrollfluss, Labels und `goto`, Funktionen, Überladen | die `.ipp`-Tests mit `// stage: M4` sind in allen Phasen grün, die zugehörigen Programme in `run/` laufen |
| **M5** | Arrays, `str`, `u8[]`, `print`, `println`, von den Importen nur `import X from <std/…>;` ohne `export` (`X` ist ein Platzhalter für den Namen einer Deklaration) (F65), Pointer, `main(argc, argv)`, `new` und `delete` für Arrays, `defer` (F102). Jede Testdatei, die `print` oder `println` ohne `import` benutzt, bekommt am Dateianfang für jeden dieser beiden Namen, den sie benutzt, eine eigene Zeile: `import print from <std/io.ipp>;` bzw. `import println from <std/io.ipp>;`. | wie M4, für `// stage: M5` |
| **M6** | Klassen: Felder, Methoden, Konstruktor, Destruktor, Vererbung, virtuelle Aufrufe, Interfaces, `static` und `unsafe_static`, Downcasts, `instanceof`, `with` | wie M4, für `// stage: M6` |
| **M7** | Module, Pakete, Sichtbarkeit, alle Importe außer dem aus M5 (also auch `import X from "…";`, `export import …`, `import "…";` und `import <std.ipp>;`), Import-Zyklen, Re-Export, Laden von Modulen der Standardbibliothek über jeden Import nach Abschnitt 6.2 | wie M4, für `// stage: M7`, und zusätzlich alle `programs/`-Tests mit Etappe bis M7 grün (Abschnitt 7) |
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
  durchsetzt: Wer zwei Operatoren ohne festgelegte Rangfolge mischt, bekommt einen Fehler. Einen Cast `(T) x`
  gibt es nach F48 nicht mehr, `( … )` in einem Ausdruck ist immer eine Klammer.
- **Nach einem Syntaxfehler** (Panic-Mode) überspringt der Parser Tokens bis einschließlich zum nächsten `;`
  oder bis vor das nächste `}`, je nachdem, was zuerst kommt. Das `}` schließt dann den umgebenden Block. Danach
  macht der Parser mit der nächsten Anweisung bzw. Deklaration weiter. Er meldet keinen weiteren Parser-Fehler,
  bis er ein `;` oder `}` gelesen hat, das er nicht übersprungen hat (Abschnitt 4.1, Zeile *Folgefehler des
  Parsers*).
- **AST:** unveränderliche Records unter `ipp.ast`, gruppiert in versiegelten Interfaces (`Declaration`,
  `Statement`, `Expression`, `TypeNode`). Jeder Knoten trägt seine `SourceSpan`.
- **Mehrere Module:** `Frontend` und `StagedFrontend` arbeiten bisher auf einer einzelnen Datei. Dazu kommt eine
  Ebene **Programm**: Ein `ModuleLoader` liest jede `.ipp`-Datei unter `<Quellordner>`. Jede ist ein Modul des
  Programms (Spec 12.1), auch wenn kein anderes Modul sie importiert. Aus der Standardbibliothek lädt er
  jedes Modul, das ein geladenes Modul importiert, transitiv. Jedes geladene Modul wird
  vollständig geprüft und übersetzt, einschließlich seiner `unsafe_static`-Felder. Der Linker darf Funktionen
  weglassen, die nie aufgerufen werden. Parser und Analyzer laufen über alle Module zusammen, weil
  Import-Zyklen erlaubt sind.
- **Ein-Datei-API:** Sie bleibt für die bestehenden Tests erhalten. Ab M5 lädt sie zusätzlich jedes Modul der
  Standardbibliothek, das die Datei importiert, und transitiv jedes Modul, das ein so geladenes Modul importiert
  (Abschnitt 6.9), sodass `import println from <std/io.ipp>;` auch in
  Einzeldatei-Tests gilt. In Tests ist
  der Wurzelordner der Standardbibliothek `src/main/stdlib/` (Abschnitt 6.9).

### 6.3 Analyzer

Der Analyzer hat fünf Schritte. Jeder Schritt ist eine eigene Klasse, und sie laufen in dieser Reihenfolge.
Hilfsklassen innerhalb eines Schritts sind frei (Abschnitt 8, erster Punkt).
1. Deklarationen einsammeln (Module, Klassen, Funktionen, Konstanten, Labels). Doppelte Namen melden, wo
   Überladen nicht erlaubt ist: bei Klassen, Interfaces, Konstanten, Feldern, Labels und Modulen.
2. Typen auflösen (Imports, Sichtbarkeit, Vererbung, Zyklen, `override`-Regeln). Danach Funktionen, Methoden
   und Konstruktoren mit gleichen Parametertypen als doppelte Deklarationen melden.
3. Ausdrücke und Anweisungen typprüfen, inklusive Literal-Bereichen, Überladen (auch mit generischen Kandidaten
   und dem Ableiten der Typargumente) und `ref`. Rümpfe generischer Funktionen und Klassen werden hier einmal
   gegen ihre Einschränkungen geprüft (Abschnitt 4.1, Zeile *Prüfen generischer Rümpfe*).
4. Flussanalysen: Rückgabe auf jedem Pfad, `goto`-Regeln, Variablen, die auf manchen oder auf jedem Weg `null`
   sind (F47),
   Benutzung nach `delete`, bewiesene Downcasts, Zyklen bei statischer Initialisierung, Indizes außerhalb einer
   bekannten Länge (F44).
5. Generics: für jede benutzte Belegung eine Kopie anlegen. Eine Kopie wird dabei nicht erneut geprüft: Aufrufe
   werden nicht neu aufgelöst, und Warnungen entstehen nur aus dem Rumpf (F40, beantwortet: A).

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
    Variablen, die gleichzeitig bestehen, teilen sich nie einen Lock. Erhält eine neue Variable die Adresse
    einer nicht mehr bestehenden, darf sie deren Lock weiterbenutzen. Das ist nicht beobachtbar, weil jeder
    Block seine Locks beim Verlassen freigibt. Angelegte Locks bleiben bis zum Programmende bestehen.
  - Ist `a` ein Referenzparameter, sperrt `synchronized (a)` die Variable des Aufrufers, auf die `a` verweist
    (F39, beantwortet: A).
  - Ein `synchronized`-Block ermittelt zuerst den Lock jeder genannten Variable, nimmt jeden Lock nur einmal und
    sperrt dann in aufsteigender Reihenfolge der **Lock-Adressen**, nicht der Variablen-Adressen. Das ergibt die
    feste Sperr-Reihenfolge aus Spec 14.3.
- **`volatile`:** Eine `volatile`-Variable wird nie in einem Register gehalten. Ein Schreibzugriff ist `xchg`
  (auf x86 ein vollständiger Speicherzaun), ein Lesezugriff ein normales `mov`.
- **Lazy Statics:** Jede Klasse mit `static`-Feldern, die zur Laufzeit berechnet werden, hat einen Zustand
  (0 = offen, 1 = läuft, 2 = fertig), eine Init-Funktion und einen Lock gegen andere Threads. Geprüft wird nur an
  den Stellen, die nach Spec 10.6 die Initialisierung anstoßen: Ein statisches Mitglied wird von außerhalb der
  Klasse erreicht, oder das erste Objekt wird erzeugt. Das Erzeugen eines Objekts initialisiert zuerst die
  Oberklassen, von der obersten nach unten (F38, beantwortet: A). Trifft eine solche Stelle in dem Thread, der die Init-Funktion gerade
  ausführt, auf Zustand 1, ist das ein Laufzeitfehler (Abschnitt 4.1, Zeile *Laufzeitfehler*). Zugriffe
  innerhalb der Klasse, auch aus der Init-Funktion selbst, werden nicht geprüft. Die Berechnung des Startwerts
  eines `unsafe_static`-Felds vor `main` stößt die Initialisierung seiner eigenen Klasse nicht an; nur eine
  Benutzung der Klasse, die sie dabei ausführt, tut das wie sonst (Spec 10.6, *unsafe_static*; F124 Teil 4,
  Antwort vom 17.11.2026). Benutzt der Startwert die eigene Klasse sichtbar, wird das Feld mit Warnung ein
  `static`-Feld und in der Init-Funktion an seiner Zeile berechnet (Spec 10.6, *Use of its own class*).
  Trifft eine Prüfstelle in einem **anderen** Thread auf Zustand 1, wartet sie auf den Lock.
  Vorher trägt sie in eine Warte-Tabelle ein, auf welche Klasse ihr Thread wartet. Ergibt die Tabelle einen
  Kreis aus Threads, ist das ein Laufzeitfehler (Abschnitt 4.1, Zeile *Laufzeitfehler*). Liest die Init-Funktion über einen Methodenaufruf ein eigenes, noch nicht berechnetes Feld, hat es noch
  seinen Nullwert (F36, beantwortet: A).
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
Vereinfachen des Kontrollflusses dazu. `-O2` darf vorerst dieselben Pässe ausführen wie `-O1`. Für diese Pässe
werden der Dominatorbaum und eine Verifikation der IR gebaut. M3 baut den `PassManager` und `mem2reg`, M12 die
Pässe ab `-O1`. Bis M12 führt `-O1` dieselben Pässe aus wie `-O0`.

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
  an, wendet Relokationen an und baut die **Import-Tabelle**. Dort werden die Symbole aus
  `DLL_PATH`/`import_from` und die Laufzeit-Importe aus `kernel32.dll` eingetragen. Aus `DLL_PATH`/`import_from`
  kommen nur Symbole hinein, die das Programm aufrufen kann, und deren DLLs (F45, beantwortet: A). Import-Libraries (`.lib`)
  braucht er nicht, weil der Compiler aus `DLL_PATH` weiß, welche DLL ein Symbol liefert.
- **PE32+-Schreiber:** Kopf, Abschnittstabelle, Einstiegspunkt.

### 6.9 Laufzeit und Standardbibliothek

- **Laufzeit-Einstieg, vorläufig bis M10:** M3 erzeugt den Einstieg direkt als IR im Compiler: `main` aufrufen,
  das Ergebnis an `ExitProcess` geben. Eingebaute Hilfsfunktionen des Compilers (Liste im Arbeitsplan) rufen
  `kernel32` ohne `import_from` auf. M5 erweitert den Einstieg um `GetCommandLineW` → Aufteilen in Argumente
  (Regeln: F37, beantwortet: A) → UTF-8 per `WideCharToMultiByte` → `main(argc, argv)`. M10 ersetzt die Hilfsfunktionen durch `import_from`, soweit möglich,
  und der Einstieg wird dann in i++ geschrieben. Das Laufzeit-Objekt wird bei jedem Übersetzen aus diesen
  Quellen erzeugt.
- **Standardbibliothek** in i++. Die Quellen liegen unter `src/main/stdlib/`: darin der Ordner `std/` (z.B.
  `src/main/stdlib/std/io.ipp`) und die Datei `std.ipp` (F31 und F64, beantwortet: A). Der Gradle-Build
  (`installDist` des `application`-Plugins) kopiert den Inhalt von `src/main/stdlib/` in den Ordner
  `<Installation>/stdlib/`, neben den Ordner `bin/` mit dem Startskript von `ippc` (`<Installation>` ist ein
  Platzhalter für den Installationsordner). Dort sucht `ippc` sie, wenn `--stdlib` fehlt (Abschnitt 6.10). Beim
  Übersetzen eines Programms wird **nichts** neben die `.exe` kopiert: Die geladenen Module der Bibliothek
  (Abschnitt 6.2) werden in die `.exe` übersetzt.
- **Module der Standardbibliothek** (Vorschlag, API nach Abschnitt 4.1, Zeile *Standardbibliothek*):
  - `std.thread`: deklariert `Thread` (Abschnitt 4.1, Zeile `Thread`)
  - `std.text`: UTF-8 ↔ UTF-16, Vergleichen und Zusammensetzen von `str`, Zahl → Text
  - `std.io`: deklariert `print` und `println` (F62); Schreiben auf Konsole und Fehlerausgabe (an der Konsole über
    `WriteConsoleW`, umgeleitet über `WriteFile`)
- **Reihenfolge:** M5 baut `print` und `println` in `std.io` über die vorläufigen Hilfsfunktionen. M5 baut den
  `ModuleLoader` nur so weit, dass er `import X from <std/…>;` ohne `export` auflöst (`X` ist ein Platzhalter für den Namen einer Deklaration)
  und das importierte Modul lädt (F65), einschließlich der Antwort auf F63. M7 vervollständigt den `ModuleLoader`
  (Importe, Pakete, Zyklen) und lädt Module der Standardbibliothek über jeden Import.

### 6.10 Treiber

- Ein Kommandozeilenprogramm `ippc`:

  `ippc <Quellordner> -o <Ausgabedatei> [--emit=ir|asm|obj|exe] [-O0|-O1|-O2] [--stdlib <Pfad>] [--path <Ordner>]`

  **Klarstellung:** In dieser Zeile heißt `[ … ]` "optional" und `|` "eine Wahl zwischen den Möglichkeiten".
  Beides tippt man nicht mit. `<Quellordner>`, `<Ausgabedatei>`, `<Pfad>` und `<Ordner>` sind Platzhalter.
  `--path <Ordner>` darf mehrmals stehen. Ein relativer `<Ordner>` oder `<Pfad>` gilt relativ zum Arbeitsordner, in dem `ippc` gestartet wird (F61, beantwortet: A). Beispiel: `ippc src -o app.exe -O1 --path libs --path C:/ipp/extra`.
- `--path <Ordner>` nennt einen Ordner, in dem `import <…>` sucht. Gesucht wird in der Reihenfolge der
  Kommandozeile, der erste Treffer gilt. `<std/…>` und `<std.ipp>` sucht `ippc` immer im Wurzelordner der
  Standardbibliothek (F54, beantwortet). `CompilerOptions` bekommt dafür `List<Path> importPaths()`.
- `-o <Ausgabedatei>` ist Pflicht und benennt auch bei `--emit=ir`, `--emit=asm` oder `--emit=obj` die
  geschriebene Datei. Ohne `--emit` gilt `exe`, ohne `-O…` gilt `-O0`.
- `ippc` übersetzt immer für das Ziel `Target` = `win`, `Arch` = `x86_64` (Spec 16.2), auch auf einem anderen
  Rechner.
- `ippc` schreibt Fehler und Warnungen auf die Fehlerausgabe, je eine Zeile `<Datei>:<Zeile>: <Meldung>`.
  `<Datei>`, `<Zeile>` und `<Meldung>` sind Platzhalter. `<Meldung>` beginnt mit dem Präfix der Stufe
  (Abschnitt 9). `ippc` endet mit Exit-Code 0, wenn kein Fehler gemeldet wurde (Warnungen zählen nicht), mit 1
  bei Fehlern im Programm und mit 2 bei falschen Kommandozeilen-Argumenten. Das gehört zum Treiber, nicht zur
  Sprache, und kommt nicht in die Spec.
- Hauptklasse über das `application`-Plugin von Gradle. Das gehört zu Gradle selbst und ist keine neue
  Abhängigkeit.
- `CompilerOptions` bekommt `Path standardLibrary()`. Das ist der **Wurzelordner** der Bibliothek: der Pfad aus
  `--stdlib`, sonst `<Installation>/stdlib/` (Abschnitt 6.9). Modulnamen ergeben sich nach Spec 12.1 relativ zu
  diesem Ordner, `<Wurzel>/std/io.ipp` ist also das Modul `std.io` (`<Wurzel>` ist ein Platzhalter für
  diesen Ordner).

## 7. Tests

- Die bestehenden Phasen-Tests (`IppSourceFileTest`, Token-Tests) bleiben das Rückgrat.
- **Ziel der Phasen-Tests:** Phasen-Tests (`IppSourceFileTest`, `programs/`) übersetzen ab M0 ebenfalls für
  `Target` = `win`, `Arch` = `x86_64` (Abschnitt 4.1, Zeile *Ziel der Phasen-Tests*).
- **Etappen-Kennzeichnung:** Jede `.ipp`-Testdatei nennt im Kopfkommentar ihre Etappe (`// stage: M4` usw.).
  Siehe Abschnitt 5, *Etappe einer Testdatei* und *Was "grün" heißt*.
- **End-to-End-Tests:** Neu ist der Ordner `src/test/resources/ipp/run/`. Eine Datei `run/<name>.ipp` ist ein
  Programm aus einem Modul. Ein Ordner `run/<name>/` ist ein Programm aus mehreren Modulen. Markierungen in
  Kommentaren:
  - `// expect-exit: 42` – erwarteter Exit-Code als Dezimalzahl mit Vorzeichen, so wie Java
    `Process.exitValue()` ihn liefert: die untersten 32 Bit des Rückgabewerts von `main` (Spec 5.3) als `i32`.
    `return -1;` und `return 4294967295;` ergeben beide `// expect-exit: -1`. Ohne diese Markierung wird 0
    erwartet. `expect-exit` steht höchstens einmal.
  - `// expect-output: Hallo` – eine Zeile der erwarteten Standardausgabe. Das Leerzeichen direkt nach dem
    Doppelpunkt gehört nicht zum Text. Gibt es mindestens eine `expect-output`-Markierung, werden ihre Texte in
    der Reihenfolge der Datei mit U+000A verbunden. Der Test besteht dann, wenn die umgeleitete Standardausgabe
    (UTF-8) genau diesen Text ergibt, mit oder ohne ein abschließendes U+000A.
  - Ohne `expect-output` wird eine Ausgabe aus null Bytes erwartet; eine Ausgabe aus einem einzelnen U+000A
    besteht dann nicht. Das abschließende U+000A aus dem vorigen Punkt ist nur erlaubt, wenn es mindestens eine
    `expect-output`-Markierung gibt.
  - Verglichen wird byteweise, ohne Umwandlung von Zeilenenden. Eine Markierungszeile, die mit Leerzeichen
    endet, meldet das Testgerüst als Fehler.
  - Bei `run/<name>/` stehen `expect-output` und `expect-exit` nur in der Datei mit `main`. In anderen Dateien
    sind sie ein Fehler des Testgerüsts.
  - Meldet der Compiler einen Fehler, schlägt der Test fehl. Warnungen werden in `run/` nicht verglichen, und
    `// expect-error` und `// expect-warning` kommen dort nicht vor.
  - Die Fehlerausgabe des Programms wird nicht verglichen.
  - Jeder End-to-End-Test läuft ab M3 einmal mit `-O0` und einmal mit `-O1` (Abschnitt 6.6).
- **`programs/`:** Ab M7 nimmt `IppSourceFileTest` die Programme unter `programs/valid/<name>/` und
  `programs/invalid/<name>/` auf. Lexer, Präprozessor, Parser und Analyzer laufen über alle Module des Programms,
  und die Markierungen `// expect-error` und `// expect-warning` werden wie bei Einzeldateien verglichen. Diese
  Programme werden **nicht** zur `.exe` übersetzt.
- **Einheitentests** für Bausteine mit genau bekannten Ergebnissen: x86-64-Encoder (Bytes gegen bekannte
  Kodierungen), IR-Printer, `mem2reg`, Registerzuteilung, COFF- und PE-Aufbau (Feldwerte).

## 8. Was dem Bauenden überlassen bleibt

Dem Bauenden ausdrücklich überlassen sind **genau** die folgenden fünf Punkte. Dazu kommt jede Einzelheit, die
dieses Dokument nicht festlegt (siehe Kopf, Absatz "Frei ist …" nach *Für den Bauenden verbindlich*). Was Abschnitt 6 festlegt, ist Vorgabe.
Keine dieser Freiheiten darf etwas ändern, das man von außen sieht. Das legt die Spec fest (Abschnitt 3.1): ob
ein Programm angenommen oder abgelehnt wird, ob es Warnungen gibt, auf welcher Zeile Fehler und Warnungen
stehen, Ausgabe (außer dem Wortlaut einer Laufzeitmeldung, Punkt 5) und Exit-Code des übersetzten i++-Programms.
Die Regeln für die Zeile einer Meldung stehen bisher nur in `src/test/resources/ipp/README.md`. M0 übernimmt sie in
die Spec. Das Verhalten von `ippc` selbst legt Abschnitt 6.10 fest.

1. die Aufteilung in Hilfsklassen innerhalb einer Stufe bzw. eines Analyzer-Schritts, und deren Namen
2. die konkreten Optimierungs-Pässe ab `-O1`, über die in Abschnitt 6.6 genannten hinaus
3. das Format der Name-Mangling-Namen und der IR-Textform (dokumentiert im Arbeitsplan)
4. die Reihenfolge der Arbeit innerhalb einer Etappe
5. der Wortlaut von Compiler-Meldungen (Präfix nach Abschnitt 9, Zeilenformat nach Abschnitt 6.10) und von Laufzeitmeldungen auf der
   Fehlerausgabe (F34, beantwortet: A; Tests vergleichen die Fehlerausgabe nicht, Abschnitt 7)

## 9. Code-Stil (aus den Dateien des Besitzers)

- 2 Leerzeichen Einrückung. `if(`, `while(`, `switch(` ohne Leerzeichen vor der Klammer. `else` steht auf einer
  neuen Zeile nach `}`.
- `switch` mit Pfeil-Fällen (`case X ->`).
- Records für Daten, `final class` für Implementierungen, `private enum` für interne Modi.
- Kleine `private static`-Hilfsprädikate (`isDigit`, `isIdentifierKeywordStarter`).
- Fehlermeldungen auf Englisch mit Präfix der Stufe: `"[Lexer] : " + message`, entsprechend `[Preprocessor]`,
  `[Parser]`, `[Analyzer]`, `[Linker]` usw.
- Jeder neue Top-Level-Typ (Klasse, Record, Interface, Enum) im Hauptcode bekommt einen erklärenden deutschen
  Javadoc mit Abschnitt **Recherche**, wie die vorhandenen Interfaces (z.B. `frontend/Lexer.java`).
  Verschachtelte Typen, die Records des AST unter `ipp.ast` und Testklassen bekommen einen kurzen deutschen
  Javadoc ohne Abschnitt Recherche. Die vom Besitzer übernommenen
  Klassen (`IppLexer`, `LexerState`, `FileSource`) behalten ihren Javadoc.

## 10. Risiken

- **Umfang:** Das Projekt erstreckt sich über viele Sitzungen. Gegenmittel: der Durchstich M3 früh, danach kleine
  Etappen, jede gepusht. Der Arbeitsplan hält den Stand fest.
- **PE/COFF-Details:** Ein falsches Feld lässt Windows das Programm ablehnen, oft ohne Meldung. Gegenmittel:
  zuerst eine winzige `.exe` mit festen Bytes zum Laufen bringen, dann schrittweise erzeugen. Dazu Tests auf
  Feldebene.
- **Nur unter Windows ausführbar:** Wer die Tests unter Linux startet, sieht nur die Phasen-Tests.
- **Viele neue Sprachregeln:** F1–F71 sind beantwortet (28.10. bis 02.11.2026). Einige Antworten führen neue
  Sprachmittel ein (`cast<T>(x)`, `<<<` und `>>>`, `primitive_type` und `primitive_num`, Import mit Dateipfad,
  Muster mit `$`). Beim Eintragen in die Spec in M0 können neue Lücken auffallen. Gegenmittel: Abschnitt 3.1,
  Punkt 1 und die Antwort auf K4. Bis zur Antwort wird nichts gebaut, was von der jeweiligen Lücke abhängt.
