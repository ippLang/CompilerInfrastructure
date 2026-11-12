# CLAUDE.md – Referenz-Compiler für i++

> **Art dieses Dokuments:** Einstieg für jede Claude-Instanz (und jeden Menschen), die an diesem Projekt arbeitet.
> Es legt **kein Sprachverhalten** fest. Es fasst die Arbeitsregeln des Besitzers und den Projektstand zusammen.
> Widerspricht es einem der unten genannten Dokumente, gilt dieses Dokument nicht, sondern das genannte:
> für die Sprache die Spec, für den Ablauf der Entwurf, für die Aufgaben der Arbeitsplan.
>
> Stand: 12.11.2026. Der Abschnitt *Projektstand* veraltet; maßgeblich ist danach `git log` und Teil 1 des Arbeitsplans.

**Begriffe:**
- *Besitzer*: der Eigentümer des Projekts. Er entwirft die Sprache und trifft jede Entscheidung über sie.
- *Bauender*: wer den Compiler baut, also du (Claude) und deine Unteragenten.
- *Etappe*: einer der Arbeitsabschnitte M0 bis M12 (Entwurf 5).
- *Spec <Nummer>* meint einen Abschnitt der Spec, *Entwurf <Nummer>* einen Abschnitt des Entwurfs, *F<n>* die
  Frage n im Fragen-Dokument (`<Nummer>` und `<n>` sind Platzhalter).

---

## 1. Worum es geht

i++ ist eine Programmiersprache des Besitzers. Dieses Repository baut ihren **Referenz-Compiler** `ippc` in Java 21
mit Gradle (Paket `org.example.compiler`). Er erzeugt x86-64-Code für Windows (COFF, eigener Linker), ohne fremde
Werkzeuge.

| Dokument | Pfad | verbindlich für |
|---|---|---|
| **Spec** (englisch) | `src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md` | die Sprache. Allein sie legt fest, was i++ ist. |
| **Entwurf** (deutsch) | `docs/superpowers/specs/2026-10-28-ipp-reference-compiler-design.md` | Ablauf, Etappen, Architektur, Tests, Schreibregeln (Abschnitt 3.2), Code-Stil (Abschnitt 9) |
| **Fragen-Dokument** (deutsch) | `docs/superpowers/specs/2026-10-28-open-questions.md` | Fragen an den Besitzer und seine Antworten (F1 …, K1–K4) |
| **Arbeitsplan** (deutsch) | `docs/superpowers/plans/2026-11-02-arbeitsplan.md` | Aufgaben je Etappe, offene Lücken (Teil 2.1), Zuordnung Spec → Tests (Teil 2.4) |
| **Test-README** (englisch) | `src/test/resources/ipp/README.md` | Aufbau der `.ipp`-Tests, Markierungen, Etappen |
| **Leitfaden** (HTML, englisch) | `src/main/java/org/example/compiler/frontend/ipp/guide/*.html` | nichts; er erklärt nur und darf keine Regel enthalten, die nicht in der Spec steht |

Lies vor jeder Arbeit mindestens die Kopfabschnitte von Entwurf und Arbeitsplan und den Abschnitt der Spec, den
deine Aufgabe betrifft.

---

## 2. Regeln des Besitzers (gelten für dich und jeden Unteragenten)

### 2.1 Die Spec ist bindend

- Es gibt **keine Abweichung** von der Spec, auch keine gekennzeichnete. Ein Verhalten, das nur in Javadoc, im
  Entwurf oder im Leitfaden steht, zählt ebenfalls als Abweichung.
- Widersprechen Test, Leitfaden oder Javadoc der Spec, wird das Gegenstück angepasst, nicht die Spec.
- **Der Bauende entscheidet keine Sprachfrage.** Legt weder die Spec noch eine Antwort des Besitzers einen Fall
  eindeutig fest (Lücke oder Widerspruch), geschieht Folgendes:
  1. Eine neue Frage `F<n>` (nächste freie Nummer) oder ein neuer Teil einer passenden Frage ins
     Fragen-Dokument, mit neutralen Optionen, einer Empfehlung und **ohne Antwort**.
  2. Eine Zeile im Arbeitsplan, Teil 2.1.
  3. In der Spec ein Satz, dass der Fall *is not fixed yet*.
  4. Kein Test erwartet etwas für den offenen Fall.
  5. Nichts, was davon abhängt, wird gebaut, bis die Antwort in der Spec steht.
- Schreibe dem Besitzer nie mehr zu, als er beantwortet hat. Was du aus einer Antwort folgerst, kennzeichnest du
  als Folgerung des Bauenden.
- Offene Fragen werden gesammelt und am Ende einer Etappe gemeinsam vorgelegt (K4 A). Nur eine Lücke, die die
  ganze Etappe aufhält, geht sofort an den Besitzer.
- Interne Einzelheiten, die ein Programm nicht beobachten kann, darf der Bauende frei wählen (Entwurf 8).

### 2.2 Jeder Text hat genau eine Lesart

- Spec, Entwurf, Plan, READMEs und jede `.md`-Datei müssen für einen Leser ohne Gesprächskontext, besonders
  eine andere Claude-Instanz, **nur auf eine Weise** lesbar sein.
- Es gelten die Schreibregeln in Entwurf 3.2. Dazu gehören:
  - ein Begriff, eine Bedeutung;
  - ein Token pro Backtick-Paar;
  - `…` ist ein Platzhalter, `...` das Token `ELLIPSIS`;
  - kein "wie in C/Java" statt einer Regel;
  - Beispiel und Gegenbeispiel;
  - *Klarstellung*/*Clarification*-Absätze.
- Bevor ein geänderter Text gepusht wird, sucht ein frischer Prüfer ohne Kontext nach Stellen mit zwei Lesarten.

### 2.3 Arbeitsweise (subagent-gesteuert)

- Ablauf je Aufgabe: Implementer-Unteragent → nur lesender Prüfer-Unteragent → Korrekturrunden (an denselben
  Implementer) → eingegrenzte Nachprüfung durch einen **neuen** Prüfer.
- Nach höchstens fünf Korrekturrunden wird der Besitzer gefragt, wie es weitergeht.
- Prüfer bekommen die vollständigen Dateien, keine Zusammenfassung der Sitzung.
- Ein Prüfer meldet Funde als Critical, Important oder Minor, mit `datei:zeile` und einem Vorschlag. Der Vorschlag
  für eine Lücke heißt immer "neue Frage / not fixed yet", nie eine Entscheidung.
- **Nach jeder Etappe** beginnt die nächste in einer **frischen Sitzung**. Sie bekommt eine in sich
  abgeschlossene Etappen-Beschreibung mit:
  - Ziel aus Entwurf 5;
  - diesen Regeln;
  - den Orten der Dokumente;
  - den offenen Fragen dieser Etappe;
  - den Überträgen aus früheren Etappen.
- **Pause-Protokoll:** Sagt der Besitzer "Pause", beendet jeder Agent nur seinen laufenden Schritt, committet
  einen Stand mit grünem `./gradlew test` (oder nichts) und schreibt auf, was erledigt ist, was offen ist und wo
  es weitergeht. Danach wird nichts Neues gestartet.
- Mit dem Besitzer wird **deutsch** gesprochen. Spec, Leitfaden und Kommentare in Testdateien sind englisch,
  Arbeitsdokumente deutsch.

### 2.4 Verbote

- **Nie etwas in einem Browser oder GUI-Programm öffnen** (`start`, `explorer`, `open`, Testberichte unter
  `build/reports/`). Testergebnisse kommen aus der Konsole oder aus `build/test-results/test/*.xml`.
- **Keine `.html`/`.htm`-Hilfsdateien schreiben.** Eine vorhandene `.html`-Datei nur über ein eigenes Skript ändern
  (z.B. Python), nicht mit einem Edit/Write-Werkzeug. Beides öffnet sonst in der Desktop-App eine
  Browser-Vorschau, die den Besitzer stört.
- **Den Leitfaden nur auf Anfrage ändern.** Bis der Besitzer ausdrücklich ein Leitfaden-Update verlangt, ändert
  niemand die `.html`-Seiten. Implementer listen stattdessen die Stellen auf, die nicht mehr zur Spec passen.
  Prüfer werten ein fehlendes Leitfaden-Update nicht als Fund.
- **Kein `./gradlew test` bei reinen HTML-Änderungen.** Kein Test liest den Leitfaden.
- Unteragenten führen nur Skripte aus, die sie selbst geschrieben haben, und legen diese in ihrem eigenen
  Arbeitsordner ab, nicht im Repository.
- Nie `git stash`, `git reset`, `git rebase`, Branch-Wechsel oder `--force`.
- Erzeugte Dokumente (z.B. der Leitfaden) gehören ins Projekt, neben die zugehörigen Dateien. Nichts wird
  unaufgefordert extern veröffentlicht.

### 2.5 Branches, Commits, Push

- Gearbeitet wird auf dem Branch **`ipp-reference`**. Auf dem Branch des Besitzers `0-String-UTF8-UTF16-Numbers`
  wird nichts geändert. Änderungen von dort werden nur übernommen, wenn der Besitzer es verlangt (Entwurf 3).
- Eine Aufgabe ergibt einen Commit (oder wenige), lokal. Die Commit-Nachricht folgt dem Muster
  `Spec <Abschnitte>: <Thema> (M0)` und endet mit der Zeile
  `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.
- **Pushen** nach `origin/ipp-reference` erst, wenn eine Etappe fertig ist (Entwurf 3, *Pushen*; Entwurf 3.1,
  Punkt 4). Nie einen anderen Branch, nie mit `--force`.
- Ein Commit, der nur Texte ändert, darf früher gepusht werden, wenn vor ihm kein ungepushter Commit liegt, der
  Code oder Tests ändert.

### 2.6 Tests ehrlich melden

- `./gradlew test` läuft seriell, immer nur ein Gradle-Lauf zur selben Zeit.
- Ein Ergebnis wird als **"N ausgeführt / M übersprungen / K fehlgeschlagen"** gemeldet, nie nur als "grün".
  - **Warum:** Jede `.ipp`-Testdatei trägt eine Etappe (`// stage: M<n>`), Java-Tests ggf. `@Stage("M<n>")`.
    Tests einer späteren Etappe als der aktuellen (`src/test/resources/ipp/current-stage.txt`) werden
    übersprungen.
  - In M0 laufen deshalb nur die Tests des Testgerüsts; alle Compiler-Tests werden übersprungen.
  - "Grün" sagt in M0 also nichts über den Compiler.
- Für einen echten Lauf `--rerun-tasks` benutzen; sonst meldet Gradle evtl. `UP-TO-DATE` mit alten Zahlen.

---

## 3. Etappen (Entwurf 5)

| Etappe | Inhalt |
|---|---|
| **M0** | Texte: Antworten des Besitzers und Entwurf 4/4.1 in Spec, Tests und Leitfaden; Etappen im Testgerüst; neue Token-Arten. Kaum Code. |
| M1 | Lexer vollständig |
| M2 | Präprozessor |
| M3 | Durchstich: `fn i64 main() { return 42; }` wird eine `.exe` mit Exit-Code 42 |
| M4 | Ausdrücke, Zahltypen, Casts, Variablen, Kontrollfluss, `goto`, Funktionen, Überladen |
| M5 | Arrays, `str`, `print`, Pointer, `new`/`delete` für Arrays, `defer`, `import X from <std/…>;` |
| M6 | Klassen, Vererbung, Interfaces, `static`, Downcasts, `with` |
| M7 | Module, Pakete, Importe, Re-Export |
| M8 | Generics |
| M9 | Referenzparameter, Lambdas, Funktions- und Methodenzeiger |
| M10 | `DLL_PATH`, `import_from` |
| M11 | Threads, `synchronized`, `volatile` |
| M12 | Optimierungen `-O1`/`-O2`, restliche Warnungen, Aufräumen |

M0 ist in die Aufgaben M0.1 bis M0.13 geteilt (Arbeitsplan, Teil 3).

Die Aufgaben M0.2, M0.3 und M0.5–M0.12 haben je Spec-Kapitel dieselben Schritte:
1. Spec schreiben.
2. Tests schreiben.
3. (Leitfaden, derzeit ausgesetzt.)
4. Zeilen in Teil 2.4 eintragen.
5. `./gradlew test`.
6. Prüfen.
7. Commit.

M0.13 umfasst:
- die Schlussprüfung;
- das Vorlegen aller offenen Fragen beim Besitzer;
- den Push.

---

## 4. Projektstand (12.11.2026)

- **Aktuelle Etappe:** M0 (`current-stage.txt` = `M0`).
- **Fertig:** M0.1 bis M0.7. M0.7 (Speicher, Spec 6.3, 8, 9) ist abgeschlossen. Ein Teil der Prüffunde der letzten
  Runde wurde nach M0.13 übertragen (siehe unten).
- **In Arbeit: M0.8** (Klassen, Spec 10 und 11), Commits `0d3bcfa`, `cd057d7`, `1c6621d`, `70d51b3`.
  - Drei Korrekturrunden sind erledigt.
  - Als Nächstes kommt eine frische, eingegrenzte Nachprüfung von `1c6621d..70d51b3`.
  - Bis zur Grenze von fünf Korrekturrunden bleiben noch die Runden 4 und 5.
- **Danach:** M0.9 (Generics, neu Spec 19), M0.10 (Module), M0.11 (Funktionen, Threads), M0.12 (Rest, neu Spec 20),
  M0.13 (Abschluss). Danach beginnt M1 in einer frischen Sitzung.
- **Push:** `origin/ipp-reference` steht auf `4c3b129` (CI-Workflows), also einschließlich des Zwischenstands von
  M0.8. Weitere Pushes folgen der Regel in Abschnitt 2.5.
- **Tests (Stand `70d51b3`):** 400 ausgeführt / 383 übersprungen / 0 fehlgeschlagen.
- **CI:** Zwei GitHub-Actions-Workflows unter `.github/workflows/`:
  - `junit-tests.yml` führt `./gradlew test` aus.
  - `coverage.yml` führt JaCoCo aus, mit einer Grenze von 90 % abgedeckten Instruktionen.

  Die Grenze ist auf Wunsch des Besitzers sofort scharf. Bei derzeit 5,8 % Abdeckung schlägt `coverage.yml`
  fehl, bis der Compiler gebaut ist. Das ist bekannt und gewollt.
- **Leitfaden-Update ausgesetzt:** Die Stellen, an denen der Leitfaden nicht mehr zur Spec passt, werden für ein
  späteres Update gesammelt. Betroffen sind vor allem:
  - `classes.html`: Konstruktoren und `super`, Reihenfolge der Modifikatoren, statische Initialisierung,
    Downcasts mit `cast<T>(x)`, `return` im `with`-Block, fehlender Abschnitt zu Destruktoren;
  - `arrays.html` und `pointers.html`: Fälle von Spec 8.8 *Paths*;
  - `statements.html`: Ausnahme für `const` und Arrays mit eigenem Speicher auf der linken Seite;
  - `reference.html`.

### 4.1 Offene Fragen an den Besitzer

Offen (ohne Antwort):
- F72, F74, F84–F110, F112–F126;
- F111: beantwortet sind Teil 3 und 4, offen sind die Teile 1, 2, 5 und 6.

Gruppen im Fragen-Dokument:
- **P** (F103–F116): Speicher, `defer`, Pfade;
- **Q** (F117–F126): Klassen.

**Vor M4 müssen beantwortet sein:** F85, F86, F88, F97, F98.

### 4.2 Überträge nach M0.13 (aus der letzten Prüfung von M0.7)

- **Spec 8.8:** Ein Pfad läuft nach jedem Aufruf weiter, auch nach einem, der nie zurückkehrt. Dafür fehlt eine
  Quelle. Es braucht eine Frage und den Satz *not fixed yet*.
- **Reichweite der Fälle aus 8.8:** zwei Lesarten (eng: Spec 8.4 Fall 2 / 9.4 Warnung 2; weit: Spec 8.8, F95
  Teil 2, F116). Betroffen sind `pointer_warnings.ipp:55`/`:60` und Spec 8.4 Fall 1.
- **Wertabhängige Wege:** "Goes the way this value gives" ist bei `&&`, `||` und `?:` unklar.
- **Variablen und Threads:** Eine nicht freigegebene Variable gegenüber einem Argument von `new Thread(…)` ist
  unklar.
- **F95 und F116 nachschärfen:** F95 (d) bietet für Spec 8.4 keine echte Wahl. F116 Teil 1 B: Konstruktor und
  Destruktor als Aufruf. F116 Teil 2: Es fehlt eine Option, bei der ein anderer Thread zählt.
- **Weitere Funde:**
  - Spec 5.1 erlaubt als Startwert globaler Konstanten nur *literals*. `true`, `false` und `null` sind aber
    Schlüsselwörter.
  - `programs/valid/geometry` widerspricht Spec 10.2 (M0.10).
  - Spec 10.6 braucht die Ausnahme `&(K.m)` (M0.11).

---

## 5. Praktisches

- Bauen und testen: `./gradlew test` (Ergebnisse in `build/test-results/test/*.xml`); mit Abdeckungsprüfung
  `./gradlew check`.
- Code-Stil (Entwurf 9):
  - 2 Leerzeichen Einrückung;
  - `if(` ohne Leerzeichen;
  - `else` auf neuer Zeile;
  - Javadoc deutsch.
- Keine neue Abhängigkeit (Entwurf 2/3). JUnit-Version aus `build.gradle` (`junit-bom:6.0.0`) bleibt. JaCoCo ist
  ein Gradle-Plugin, keine Bibliotheksabhängigkeit.
- Testdateien:
  - Jede `.ipp`-Datei trägt `// stage: M<n>` und nennt im Kopf die Spec-Abschnitte, die sie prüft.
  - Fehler werden mit `// expect-error` markiert, Warnungen mit `// expect-warning`.
  - Es gilt die Folgefehler-Regel des Parsers (Test-README, *Where an error is reported*).
  - Programme unter `run/` erwarten einen Exit-Code (`expect-exit`).
- Der lokale Fortschritts-Ledger (`.superpowers/`) ist git-ignoriert und nicht im Repository. Maßgeblich für
  andere sind `git log`, Teil 1 des Arbeitsplans und dieses Dokument.
