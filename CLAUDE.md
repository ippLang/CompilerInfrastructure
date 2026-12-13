# CLAUDE.md – Referenz-Compiler für i++

> **Art dieses Dokuments:** Einstieg für jede KI-Instanz (und jeden Menschen), die an diesem Projekt arbeitet.
> Es legt **kein Sprachverhalten** fest. Es fasst die Arbeitsregeln des Besitzers und den Projektstand zusammen.
>
> **Vorrang:** Widerspricht dieses Dokument einem der in Abschnitt 1 genannten Dokumente, gilt das genannte: für
> die Sprache die Spec, für den Ablauf der Entwurf, für die Aufgaben der Arbeitsplan. **Ausnahme:** Diese Regeln
> sind spätere Anweisungen des Besitzers:
> - die Regeln in Abschnitt 2.4;
> - die Regeln in Abschnitt 2.5 und der ganze Abschnitt 3 *dieses* Dokuments (Arbeit zu zweit). Sie gelten auch
>   dort, wo etwas anderes steht:
>   - in Entwurf 3 (*Pushen*);
>   - im Arbeitsplan unter *Vorgehen* ("in der Reihenfolge ihrer Nummern");
>   - in Arbeitsplan Teil 2.1 ("nächste freie Nummer");
>   - in Arbeitsplan Teil 3, *Globale Vorgaben* (Worktree, *Commits*);
>   - in Aufgabe M0.13, Schritt 8;
> - die Meldeform für Tests in Abschnitt 2.6.
>
> Sie gehen dem Entwurf und dem Arbeitsplan vor, bis sie dort eingetragen sind.
>
> **Stand:** 12.11.2026. Abschnitt 5 *Projektstand* gilt für diesen Tag, und jeder spätere Commit kann ihn überholen.
> Für den Stand danach ist `git log` maßgeblich. Teil 1 des Arbeitsplans ist seit dem 02.11.2026 nicht nachgeführt
> (dort steht noch "M0, nicht begonnen"). Er gilt erst wieder, wenn er aktualisiert ist.

**Begriffe:**
- *Besitzer*: der Eigentümer des Repositorys. Er entwirft die Sprache und trifft **allein** jede Entscheidung über
  sie. Ein anderer Mensch, für den du arbeitest, ist nicht der Besitzer. Er beantwortet keine Sprachfrage, und
  seine Fragen gehen wie jede Lücke ins Fragen-Dokument (Abschnitt 2.1).
- *Bauender*: wer den Compiler baut, also du (die KI) und deine Unteragenten.
- *Etappe*: einer der Arbeitsabschnitte M0 bis M12 (Entwurf 5).
- *Strang*: einer der zwei Arbeitsstränge aus Abschnitt 3.
- Nummernangaben:
  - *Spec <Nummer>* meint einen Abschnitt der Spec.
  - *Entwurf <Nummer>* meint einen Abschnitt des Entwurfs.
  - *F<n>* meint die Frage n im Fragen-Dokument.

  Alle Angaben in spitzen Klammern, etwa `<Nummer>`, `<n>`, `<alt>`, `<neu>` oder `<Ordner>`, sind Platzhalter.

---

## 1. Worum es geht

i++ ist eine Programmiersprache des Besitzers. Dieses Repository baut ihren **Referenz-Compiler** `ippc` in Java 21
mit Gradle (Paket `org.example.compiler`).

**Ziel:** Er übersetzt i++ in Windows-x86-64-Programme (`.exe`), mit eigenem COFF-Schreiber und eigenem Linker, ohne
fremde Werkzeuge. **Derzeit** (Etappe M0) gibt es nur Lexer-Teile und Gerüstklassen. Der Compiler erzeugt noch
keinen Code.

| Dokument | Pfad | verbindlich für |
|---|---|---|
| **Spec** (englisch) | `src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md` | die Sprache. Allein sie legt fest, was i++ ist. |
| **Entwurf** (deutsch) | `docs/superpowers/specs/2026-10-28-ipp-reference-compiler-design.md` | Ablauf, Etappen, Architektur, Tests, Schreibregeln (Entwurf 3.2), Code-Stil (Entwurf 9) |
| **Fragen-Dokument** (deutsch) | `docs/superpowers/specs/2026-10-28-open-questions.md` | Fragen an den Besitzer und seine Antworten (K1–K4, F1 …) |
| **Arbeitsplan** (deutsch) | `docs/superpowers/plans/2026-11-02-arbeitsplan.md` | Aufgaben je Etappe, offene Lücken (Teil 2.1), verworfene Prüfer-Funde (Teil 2.2), Zuordnung Spec → Tests (Teil 2.4) |
| **Test-README** (englisch) | `src/test/resources/ipp/README.md` | Aufbau der `.ipp`-Tests, Markierungen, Etappen |
| **Leitfaden** (HTML, englisch) | Repository `ippLang/ippLang.github.io` (https://github.com/ippLang/ippLang.github.io), Dateien `*.html` im Wurzelverzeichnis. Seit dem 10.12.2026 liegt er nicht mehr in diesem Repository. | nichts. Er erklärt nur und darf keine Regel enthalten, die nicht in der Spec steht. |

**Vor jeder Arbeit liest du:**
- den Kopf des Entwurfs (bis vor Entwurf 1);
- Entwurf 3, 3.1, 3.2 und 5;
- den Kopf und Teil 3, *Globale Vorgaben*, des Arbeitsplans;
- die Test-README;
- den Abschnitt der Spec, den deine Aufgabe betrifft.

**Einrichten:**
- Du brauchst JDK 21.
- Programme (`.exe`) laufen nur unter Windows (Entwurf 3).
- Die absoluten Pfade in Arbeitsplan Teil 3, *Globale Vorgaben*, gelten nur auf dem Rechner des Besitzers. Gemeint
  ist: Gearbeitet wird nur in einem Checkout bzw. Worktree eines i++-Arbeitsbranches (Abschnitt 2.5), nie in einem
  Checkout von `0-String-UTF8-UTF16-Numbers`.

---

## 2. Regeln des Besitzers (gelten für dich und jeden Unteragenten)

### 2.1 Die Spec ist bindend

- Es gibt **keine Abweichung** von der Spec, auch keine gekennzeichnete. Ein Verhalten, das nur in Javadoc, im
  Entwurf oder im Leitfaden steht, zählt ebenfalls als Abweichung.
  - **Ausnahme:** Entwurf 4 und die freigegebenen Zeilen aus Entwurf 4.1 sind Änderungsaufträge an die Spec.
  - Gebaut wird davon nur, was schon in der Spec steht.
- Widersprechen Test, Leitfaden oder Javadoc der Spec, wird das Gegenstück angepasst, nicht die Spec.
- **Der Bauende entscheidet keine Sprachfrage.** Legt weder die Spec noch eine Antwort des Besitzers einen Fall
  eindeutig fest (Lücke oder Widerspruch), geschieht Folgendes:
  1. Eine neue Frage (Nummer nach Abschnitt 3) oder ein neuer Teil einer passenden Frage kommt ins
     Fragen-Dokument. Sie hat neutrale Optionen, eine Empfehlung und **keine Antwort**.
  2. Eine Zeile kommt in Arbeitsplan Teil 2.1.
  3. Die Spec bekommt einen Satz, dass der Fall *is not fixed yet*.
  4. Kein Test erwartet etwas für den offenen Fall.
  5. Nichts, was davon abhängt, wird gebaut, bis die Antwort in der Spec steht.
- Schreibe dem Besitzer nie mehr zu, als er beantwortet hat. Was du aus einer Antwort folgerst, kennzeichnest du
  als Folgerung des Bauenden.
- Offene Fragen werden gesammelt und am Ende einer Etappe gemeinsam vorgelegt (K4 A). Nur eine Lücke, die die
  ganze Etappe aufhält, geht sofort an den Besitzer.
- Frei wählen darf der Bauende nur:
  - die Punkte aus Entwurf 8;
  - jede Einzelheit, die der Entwurf nicht festlegt, solange sich nichts von außen Sichtbares ändert.

  Was Entwurf 6 festlegt, ist Vorgabe, auch die Klassennamen `ModuleLoader`, `PassManager`, `IrPrinter` und
  `AsmPrinter`. Eine Abweichung von einer ausdrücklichen Aussage des Entwurfs braucht vorher die Zustimmung des
  Besitzers.

### 2.2 Jeder Text hat genau eine Lesart

- Spec, Entwurf, Plan, READMEs und jede `.md`-Datei müssen für einen Leser ohne Gesprächskontext, besonders
  eine andere KI-Instanz, **nur auf eine Weise** lesbar sein.
- Es gelten die Schreibregeln in Entwurf 3.2. Dazu gehören:
  - ein Begriff, eine Bedeutung;
  - jedes einzelne Token in einem eigenen Backtick-Paar (`*`, `/`), ein zusammenhängendes Code-Stück wie
    `x & 0xFF` in einem Paar;
  - `…` (ein Zeichen) ist ein Platzhalter, `...` (drei Punkte) das Token `ELLIPSIS`;
  - kein "wie in C/Java" statt einer Regel;
  - Beispiel und Gegenbeispiel;
  - *Klarstellung*- bzw. *Clarification*-Absätze.
- **Prüfung von Texten:** Vor jedem Commit, der einen solchen Text ändert, liest ihn ein neu gestarteter Prüfer
  ohne Kontext (Entwurf 3.2, *Prüfung*; Arbeitsplan Teil 3, *Prüfung pro Aufgabe*).
  - Er bekommt jede geänderte Datei vollständig, dazu die Spec und den ganzen Entwurf.
  - Verworfene Funde kommen mit Begründung in Arbeitsplan Teil 2.2.

### 2.3 Arbeitsweise (subagent-gesteuert)

- **Ablauf je Aufgabe:**
  1. Ein Implementer-Unteragent schreibt.
  2. Ein nur lesender Prüfer-Unteragent prüft.
  3. Meldet der Prüfer Funde, folgt eine Korrekturrunde durch denselben Implementer.
  4. Danach prüft ein **neuer** Prüfer nur die Änderungen dieser Runde (`<alt>..<neu>`).

  Die Schritte 3 und 4 wiederholen sich, bis eine Nachprüfung keinen Fund mehr meldet.
- Bisherige Praxis: Nach fünf Korrekturrunden wird der Besitzer gefragt, wie es weitergeht. In M0.7 hat er
  daraufhin die Runden 6 bis 9 erlaubt und die Restfunde nach M0.13 übertragen lassen.
- **Schwere der Funde** (Entscheidung des Besitzers vom 17.11.2026):
  - Kritische und wichtige Funde lösen eine Korrekturrunde aus, ebenso kleine Funde in festen Regeln (Spec
    außerhalb von *not fixed yet*-Sätzen, Tests, Antwortzeilen).
  - Kleine Funde, die **nur** Texte offener Fragen betreffen (Kopf, Beispiele und Optionen eines offenen Teils im
    Fragen-Dokument, Zeilen in Arbeitsplan Teil 2.1), lösen keine eigene Runde aus. Sie gehen als Übertrag nach
    M0.13 und stehen im Ledger.
- **Vorgehen des Controllers** (Vorschlag des Controllers, keine Entscheidung des Besitzers): Erzeugt ein offener
  Teil Runde um Runde neue Funde, legt der Controller ihn dem Besitzer früher vor.
- **Mechanische Prüfung:** Der Implementer lässt am Ende jeder Runde `m0check.py` aus dem Ordner `tools/` des
  Ledgers laufen und hängt die Ausgabe an seinen Bericht. Das Skript prüft Tests, die Marken zu Arbeitsplan Teil
  2.4, Zeilenlänge, Strangregeln, `.idea/`, die Commit-E-Mail und Firmenbegriffe, und schreibt die Diff-Datei. Der
  Prüfer bekommt die Ausgabe und wiederholt diese Prüfungen nicht. Der Ledger ist lokal; ein Strang ohne diese
  Dateien bittet den Besitzer um eine Kopie.
- **Kurzregeln und Vorlagen:** Korrekturrunden und Nachprüfungen lesen statt dieser ganzen Datei
  `tools/rules-digest.md` im Ledger. Die Aufträge folgen den Vorlagen in `tools/prompts/`. Die erste Prüfung einer
  Aufgabe liest diese Datei vollständig.
- Prüfer bekommen die vollständigen Dateien, keine Zusammenfassung der Sitzung. Ein Prüfer meldet jeden Fund
  - als Critical, Important oder Minor;
  - mit `datei:zeile`;
  - mit einem Vorschlag. Der Vorschlag für eine Lücke heißt immer "neue Frage / not fixed yet", nie eine
    Entscheidung.
- **Prüfung am Ende einer Etappe** (Entwurf 3.1, Punkt 4):
  - Mindestens zwei voneinander unabhängige Unteragenten prüfen.
  - Eine Etappe mit offenen Abweichungen gilt nicht als fertig.
- **Nach jeder Etappe** beginnt die nächste in einer **frischen Sitzung**. Sie bekommt eine in sich
  abgeschlossene Etappen-Beschreibung mit:
  - dem Ziel aus Entwurf 5;
  - diesen Regeln;
  - den Orten der Dokumente;
  - den offenen Fragen dieser Etappe;
  - den Überträgen aus früheren Etappen;
  - einer Liste zu `.gen`-Dateien für die **neue** Etappe (Entscheidung des Besitzers vom 20.11.2026). Wer die
    Etappen-Beschreibung schreibt, schreibt auch diese Liste, aus Entwurf 5 und 6 und dem Arbeitsplan. Grundlage
    ist der Generatoren-Entwurf Stufe 2 (`docs/superpowers/specs/2026-11-20-generatoren-stufe2-design.md`, im
    Folgenden *Gen-Entwurf*) mit seiner Erweiterung Stufe 2b
    (`docs/superpowers/specs/2026-11-20-generatoren-stufe2b-design.md`, im Folgenden *Gen-Entwurf 2b*). Die Liste steht
    in der Datei der Etappen-Beschreibung im Ledger (`.superpowers/`, Abschnitt 6) der Sitzung, die die
    Etappen-Beschreibung schreibt. Dort hält der Controller auch die Gruppen aus Fall B (unten) und die Antworten des
    Besitzers dazu fest. Die Liste hat zwei Teile:
    - **Teil 1** enthält genau die neuen Java-Typen der Etappe unter `src/main/java/org/example/compiler/`, die
      alle drei Bedingungen erfüllen, und die Typen, die Fall A (unten) einträgt:
      - Sie sind mit den Deklarationsarten aus Gen-Entwurf 5.3, 5.4 und 9.1 (`klasse`, `enum`, `sealed`, Record
        in `sealed`, `drucker`) oder aus Gen-Entwurf 2b 3 bis 5 (`objekt` für eine normale Klasse,
        `schnittstelle` für ein Interface, `enum` mit Feldern für ein Enum mit Argumenten an den Konstanten)
        beschreibbar.
      - Sie erfüllen das Kriterium aus Gen-Entwurf 10. Macht eigener Text (z.B. Javadoc je Enum-Konstante wie in
        `ir/Opcode`) oder Logik in `methode`-Blöcken den Hauptteil eines Typs aus, ist das Kriterium nicht
        erfüllt, auch wenn sein Paket schon eine `.gen`-Datei hat. `FileSource` und `TargetTriple` stehen nur
        wegen der Freigabe der Tabelle in Gen-Entwurf 10 (dort *Hinweis des Bauenden*) und sind kein Vorbild
        (Entscheidung des Besitzers vom 20.11.2026).
      - Sie fallen nicht unter die Liste *Keine Beschreibung* in Gen-Entwurf 10. Ein Record, ein Enum, ein `objekt` oder
        eine `schnittstelle` mit `methode`-Blöcken ist dort keine "Klasse mit Verhalten"; für sie entscheidet allein das
        Kriterium aus Gen-Entwurf 10 (Bedingung davor; Entscheidung des Besitzers vom 21.11.2026 für `objekt` und
        `schnittstelle`). Ein verschachtelter Typ in einem von Hand geschriebenen Typ (weder in Teil 1 noch aus einer
        `.gen`-Datei erzeugt) fällt weiter unter die Liste *Keine Beschreibung*, denn eine Beschreibung erzeugt immer
        eine ganze Datei (Gen-Entwurf 10). Beispiel: Ein `record Operand` in einer von Hand geschriebenen Klasse
        `InstructionSelector` bleibt von Hand geschrieben. Ein neuer verschachtelter Typ in einem erzeugten Typ wird in
        dessen `.gen`-Datei beschrieben (Gen-Entwurf 6.4, `klasse-innen` und `enum-innen`).

      Maßgeblich ist der Typ so, wie der Bauende ihn ohne Generator entwerfen würde. Er wird nicht umgeplant,
      etwa von einer normalen Klasse zu einem Record, nur damit er beschreibbar wird (Entscheidung des Besitzers
      vom 20.11.2026). Eine normale Klasse wird deshalb mit `objekt` beschrieben, nicht als Record mit
      `klasse`.

      Diese Typen werden nicht von Hand geschrieben. Sie entstehen aus einer `.gen`-Datei unter
      `src/main/resources/generatorFiles/` mit `ippgen java`. Beispiele, sofern alle drei Bedingungen erfüllt
      sind: ein versiegeltes Interface, dessen Records nur Felder haben; ein Enum ohne Argumente an den
      Konstanten; eine normale Klasse, die nur Felder, einen Konstruktor und Getter hat.
    - **Teil 2** enthält jede Gruppe gleich gebauter Java-Typen oder Methoden unter
      `src/main/java/org/example/compiler/`, für die beides gilt:
      - Mindestens ein Mitglied ist in dieser Etappe neu.
      - Bis zum Ende von M12 gibt es voraussichtlich mindestens drei Mitglieder: vorhandene, in dieser Etappe
        noch geplante und solche, die nach Entwurf 5 und 6 und dem Arbeitsplan in späteren Etappen dazukommen
        (Entscheidung des Besitzers vom 20.11.2026). Beispiel: Schreibt der Bauende in M4 für die Befehlsauswahl
        (Entwurf 6.7, *pro IR-Befehl ein festes Muster*) für die IR-Befehle `ADD` und `SUB` je eine eigene Methode
        mit derselben Folge von Anweisungen, die sich nur im Maschinenbefehl unterscheiden, und bringt dieselbe
        Etappe nach Entwurf 5 (Zeile M4, *Ausdrücke*) weitere solche Methoden (z.B. für `AND`, `OR`, `XOR`), ist
        das schon bei der ersten dieser Methoden eine Gruppe. Gegenbeispiel: Die Methode für `SDIV` braucht unter
        x86-64 zusätzliche Anweisungen (`cqo` vor `idiv`) und ist kein Mitglied dieser Gruppe.
      - Vorhandene Typen und Methoden zählen mit. Erzeugte Typen (Gen-Entwurf 8.1), Typen aus Teil 1 und
        Methoden in diesen Typen zählen nicht mit und sind kein Mitglied.
      - *Gleich gebaut* heißt: Typen haben dieselbe Folge von Feldern **und** von Methoden, Methoden dieselbe
        Folge von Anweisungen. Sie unterscheiden sich nur in Namen, Typen und Konstanten (Entscheidung des
        Besitzers vom 20.11.2026). Gegenbeispiel: Drei Klassen mit denselben Feldern, aber je einer eigenen
        Methode mit anderem Inhalt, sind keine Gruppe.
      - Die Mitglieder einer Gruppe dürfen in verschiedenen Dateien stehen.
      - **Fall A:** Ein neues Muster nach Gen-Entwurf 6.5, das nur Werte aus Gen-Entwurf 7 und Gen-Entwurf 2b 6 benutzt,
        deckt die Gruppe ab. Außerdem erfüllt danach jeder Typ der Gruppe die drei Bedingungen von Teil 1; bei einer
        Gruppe von Methoden gilt das für jeden Typ, der eine Methode der Gruppe enthält. Dann legt der Bauende das
        Muster ohne Freigabe an und trägt diese Typen in Teil 1 ein. Vorhandene, von Hand geschriebene Typen der Gruppe
        stellt er dabei mit `ippgen java --übernehme` auf die `.gen`-Datei um (Gen-Entwurf 8.1, 8.2; Entscheidung des
        Besitzers vom 20.11.2026). *Nicht umgestellt* in Gen-Entwurf 2b 2 gilt nur für den Bau von Stufe 2b und steht
        dem nicht entgegen. `--übernehme` meldet je Datei nur die erste abweichende Zeile (Gen-Entwurf 8.3), und ohne
        `--dry-run` stellt es jede Datei sofort um, die schon gleicht (Gen-Entwurf 8.2). Zum Beurteilen ruft der Bauende
        deshalb `ippgen java --übernehme --dry-run` auf. Jede gemeldete `ABWEICHUNG` beurteilt er einzeln, bevor er sie
        angleicht. Ändert sie kein Verhalten (z.B. nur Javadoc-Text, die Reihenfolge der Importe oder Leerzeichen
        innerhalb einer Zeile außerhalb von Zeichenketten- und Zeichenliteralen), gleicht er nur diese Zeile von Hand an
        das Muster an und ruft den Befehl erneut auf. Ändert sie Verhalten, gleicht er nichts mehr an und stellt nichts
        um; für die Gruppe gilt Fall B. Erst wenn `--übernehme --dry-run` für keinen vorhandenen Typ der Gruppe mehr
        eine `ABWEICHUNG` meldet, stellt er sie mit `ippgen java --übernehme` um. Verhalten ändert jede Abweichung, nach
        der das Programm etwas anderes tut, z.B. eine andere Reihenfolge der Parameter eines Konstruktors (bei Records
        die Reihenfolge der Komponenten, bei Enums mit Feldern die der Felder, bei einem `objekt` mit dem Muster
        `konstruktor` die seiner `fest`-Felder ohne Startwert) oder eine andere Reihenfolge von Feldern mit Startwert,
        wenn ein Startwert ein anderes Feld benutzt.
      - **Fall B:** In jedem anderen Fall legt der Controller die Gruppe dem Besitzer **sofort** vor, sobald sie
        erkannt ist, nicht erst am Ende der Etappe (Entscheidung des Besitzers vom 20.11.2026). Erkennt ein
        Unteragent sie, meldet er sie dem Controller.
        - Die Vorlage ist ein Vorschlag für eine Erweiterung des Generators. Sie nennt ein Beispiel aus der Gruppe, die
          erwartete Zahl der Mitglieder bis zum Ende von M12 mit Quelle (Abschnitt in Entwurf 5 oder 6 oder Aufgabe im
          Arbeitsplan), die geschätzte Ersparnis und, wenn Mitglieder keine ganzen Dateien sind (z.B. Methoden in einer
          von Hand geschriebenen Klasse), wie sie aus `.gen`-Dateien entstehen sollen. Sie kommt nicht ins
          Fragen-Dokument und nicht in Arbeitsplan Teil 2.1.
        - Bis zur Antwort arbeitet der Bauende an anderen Teilen der Etappe weiter. Schon geschriebene Mitglieder
          bleiben bis zur Antwort stehen; weitere Mitglieder schreibt er erst nach der Antwort.
        - Gibt der Besitzer die Erweiterung frei, legt er dabei fest, wer den Generator ergänzt. Danach entsteht die
          Gruppe aus `.gen`-Dateien. Auch die schon geschriebenen Mitglieder, aus dieser wie aus früheren Etappen,
          stellt der Bauende auf die `.gen`-Datei um (Entscheidungen des Besitzers vom 20.11.2026 zu Fall A und vom
          21.11.2026): mit `ippgen java --übernehme`, wenn das Mitglied eine ganze Datei ist (Gen-Entwurf 8.2), sonst
          auf dem Weg, den die Vorlage für die Erweiterung nennt. Für `ABWEICHUNG` gilt die Regel aus Fall A; ändert
          eine Abweichung Verhalten, legt der Controller sie dem Besitzer vor. Lehnt der Besitzer ab, schreibt der
          Bauende die Gruppe von Hand.
        - Eine abgelehnte Gruppe steht in Teil 2 mit *abgelehnt am <Datum>, erwartet <n> Mitglieder*. Neue Mitglieder
          schreibt der Bauende ohne neue Vorlage von Hand, außer Fall A trifft inzwischen zu (z.B. weil eine andere
          freigegebene Erweiterung die nötigen Werte gebracht hat); dann gilt Fall A. Grund: Ziel des Besitzers ist,
          Tokens zu sparen, ohne dass die Qualität des Compilers leidet (21.11.2026), und erzeugter Code ist nicht
          schlechter als derselbe Code von Hand. Erneut vorgelegt wird sie nur, wenn die erwartete Zahl der Mitglieder
          bis zum Ende von M12 mindestens doppelt so groß ist wie bei der Ablehnung. Wer eine Liste für eine spätere
          Etappe schreibt, übernimmt jede früher abgelehnte Gruppe mit diesem Vermerk in Teil 2, sobald die Etappe ein
          neues Mitglied von ihr bringt.
    - Kommt während der Etappe ein Java-Typ oder eine Methode dazu, ordnet der Bauende sie nach Teil 1 und
      Teil 2 ein und ergänzt die Liste.
    - Sind beide Teile leer, steht dort: "Keine `.gen`-Dateien in dieser Etappe."
- **Pause-Protokoll:** Sagt der Besitzer "Pause", beendet jeder Agent nur seinen laufenden Schritt.
  - Schlägt dann kein Test in `./gradlew test` fehl, committet er den Stand. Sonst committet er nichts.
  - In beiden Fällen schreibt er auf, was erledigt ist, was offen ist und wo es weitergeht: in seine Antwort und,
    falls vorhanden, in den lokalen Ledger (Abschnitt 6).
  - Danach startet er nichts Neues.
- Mit dem Besitzer wird **deutsch** gesprochen. Spec, Leitfaden und Kommentare in Testdateien sind englisch,
  Arbeitsdokumente deutsch, Commit-Nachrichten englisch.

### 2.4 Verbote

- **Nie etwas in einem Browser oder GUI-Programm öffnen**, etwa mit `start`, `explorer` oder `open`, auch keine
  Testberichte unter `build/reports/`. Testergebnisse kommen aus der Konsole oder aus
  `build/test-results/test/*.xml`.
- **Keine `.html`- oder `.htm`-Hilfsdateien schreiben.** Eine vorhandene `.html`-Datei wird nur über ein eigenes
  Skript geändert (z.B. Python), nicht mit einem Edit/Write-Werkzeug. Beides öffnet sonst in der Desktop-App eine
  Browser-Vorschau, die den Besitzer stört.
- **Den Leitfaden nur auf Anfrage ändern** (Anweisung des Besitzers vom 11.11.2026).
  - Bis der Besitzer ausdrücklich ein Leitfaden-Update verlangt, ändert niemand die `.html`-Seiten. Das setzt
    Schritt 3 der M0-Aufgaben und die Leitfaden-Prüfung in M0.13 aus.
  - Implementer listen stattdessen die Stellen auf, die nicht mehr zur Spec passen (Abschnitt 5.3).
  - Prüfer werten ein fehlendes Leitfaden-Update nicht als Fund.
  - Die Regeln dieses Abschnitts zu `.html`-Dateien und zum Leitfaden gelten auch für den Leitfaden im
    Repository `ippLang/ippLang.github.io`. Commits und Pushes in dieses Repository macht nur, wer vom
    Besitzer ausdrücklich dazu aufgefordert wurde.
- **Kein `./gradlew test` bei reinen HTML-Änderungen.** Kein Test liest den Leitfaden.
- Unteragenten führen nur diese Befehle aus:
  - `./gradlew`;
  - lesende `git`-Befehle;
  - `git add` und `git commit` auf dem eigenen Arbeitsbranch;
  - Skripte, die sie selbst geschrieben haben. Diese Skripte liegen außerhalb des Projekts (Projekt: das
    Repository und jeder seiner Worktrees), z.B. im temporären Ordner der Sitzung.
  - die Skripte im Ordner `tools/` des Ledgers, die der Controller dort ablegt, z.B. `m0check.py` (Entscheidung
    des Besitzers vom 17.11.2026).
  - `generator/build/install/ippgen/bin/ippgen` (bzw. `ippgen.bat`) und das DevTools-Tool `ippgen_edit` für
    Änderungslisten (`docs/superpowers/specs/2026-11-19-generatoren-design.md`); Prüfer-Unteragenten (unten)
    benutzen beide nicht (Entscheidung des Besitzers vom 19.11.2026).
  - dasselbe `ippgen` mit den Befehlen `java` und `cases` und die DevTools-Tools `ippgen_java` und `ippgen_cases`
    (`docs/superpowers/specs/2026-11-20-generatoren-stufe2-design.md`). Ausnahme für Prüfer-Unteragenten:
    `ippgen java --check` (bzw. `ippgen_java` mit `check=true`) dürfen sie aufrufen, weil es keine Datei schreibt.

  **Erzeugte Java-Dateien:** Eine Java-Datei, deren erste Zeile mit `// ERZEUGT aus` beginnt, entsteht aus der dort
  genannten Beschreibung unter `src/main/resources/generatorFiles/`. Niemand ändert sie von Hand: Geändert wird die
  Beschreibung, danach erzeugt `ippgen java` die Datei neu. Ein Test im Teilprojekt `generator/` schlägt fehl, wenn
  eine erzeugte Datei nicht zu ihrer Beschreibung passt.

  **Prüfer-Unteragenten** sind die nur lesenden Prüfer aus Abschnitt 2.3, auch Nachprüfer und frische Leser nach
  Abschnitt 2.2. Sie ändern keine Datei des Projekts. Eigene Python-Skripte dürfen sie schreiben und ausführen,
  wenn diese keine Datei des Projekts ändern; außerhalb des Projekts dürfen die Skripte schreiben, z.B. im
  temporären Ordner der Sitzung (Entscheidung des Besitzers vom 19.11.2026).

  `git fetch`, `git merge`, `git push`, `git worktree` und Pull Requests führt nur die Hauptsitzung des Strangs aus.
- Nie `git stash`, `git reset`, `git rebase` oder `--force`.
- Erzeugte Dokumente gehören ins Projekt, neben die zugehörigen Dateien. Einzige Ausnahme ist der Leitfaden: Er
  liegt im Repository `ippLang/ippLang.github.io` (Tabelle in Abschnitt 1). Nichts wird unaufgefordert extern
  veröffentlicht.

### 2.5 Branches, Commits, Push

- **`ipp-reference`** ist der gemeinsame Branch des Referenz-Compilers. Auf dem Branch des Besitzers
  `0-String-UTF8-UTF16-Numbers` wird nichts geändert. Änderungen von dort werden nur übernommen, wenn der Besitzer
  es verlangt (Entwurf 3).
- **Arbeitsbranches** (Entscheidung des Besitzers vom 12.11.2026):
  - Jeder Strang (Abschnitt 3) arbeitet auf einem eigenen Branch, der von `ipp-reference` abzweigt.
  - Eine Aufgabe kommt erst per Pull Request mit Merge-Commit nach `ipp-reference`, wenn ihre letzte Nachprüfung
    keinen Fund mehr meldet. Kein Squash, kein Rebase.
  - Auf den eigenen Arbeitsbranch darf jederzeit gepusht werden, nie mit `--force`.
  - Direkt nach `ipp-reference` wird nur ein Commit gepusht, der weder die Spec noch Tests noch Code ändert (also
    nur `CLAUDE.md`, Entwurf, Arbeitsplan oder eine README). Dafür gilt:
    - Seine Prüfung nach Abschnitt 2.2 ist abgeschlossen.
    - Sein einziger Vorgänger ist `origin/ipp-reference`.
    - Gepusht wird er mit `git push origin <Commit>:ipp-reference`.

    Alles andere kommt per Pull Request.
- **Ablauf eines Pull Requests:**
  1. `git fetch`, `git merge origin/ipp-reference`, dann `./gradlew test --rerun-tasks`. Kein Test darf
     fehlschlagen.
  2. `git push origin <Arbeitsbranch>`, dann einen Pull Request mit Basis `ipp-reference` öffnen, nie `main`. Die
     Beschreibung nennt:
     - die Aufgabe;
     - ihre Commits;
     - jede Spec-Änderung außerhalb der eigenen Spalte (Abschnitt 3).
  3. `junit-tests.yml` muss grün sein. `coverage.yml` schlägt in M0 erwartungsgemäß fehl und hält den Merge nicht
     auf (Abschnitt 5).
  4. Gemergt wird mit Merge-Commit, und zwar durch den Besitzer.
  5. Die nächste Aufgabe beginnt erst nach diesem Merge, damit jeder Pull Request nur die Commits seiner Aufgabe
     enthält.
- **Einrichten eines Arbeitsbranches:** Erlaubt sind `git fetch` und dann
  `git worktree add <Ordner> -b <Branch> origin/ipp-reference` (oder `git clone` und `git switch -c <Branch>
  origin/ipp-reference`). Danach wechselt man in diesem Checkout nicht mehr den Branch.
- **Neuen Stand von `ipp-reference` holen:** `git fetch` und `git merge origin/ipp-reference` in den eigenen
  Arbeitsbranch.
  - **Fügen beide Seiten nur Zeilen hinzu** (neue Fragen, neue Gruppen, neue Zeilen in Arbeitsplan Teil 2.1 oder
    2.4), bleiben die Zeilen beider Seiten erhalten. Die Zeilen von `origin/ipp-reference` stehen zuerst.
  - **Ändern beide Seiten dieselbe Stelle**, also denselben Satz, dieselbe Tabellenzeile oder dieselbe Code-Stelle
    in irgendeiner Datei, bricht der Strang den Merge mit `git merge --abort` ab und fragt den Besitzer.
  - **Löst ein Merge-Commit einen Konflikt in einem Text nach Abschnitt 2.2**, wird er vor dem Push nach
    Abschnitt 2.2 geprüft.
- **Commits:** Eine Aufgabe ergibt einen Commit oder wenige. Commit-Nachrichten:
  - Spec-Aufgaben: `Spec <Abschnitte>: <Thema> (M<n>)`.
  - Korrekturrunden: `Spec <Abschnitte>: <Thema>, fix round <k> (review of <alt>..<neu>) (M<n>)`.
  - Andere Commits beginnen mit dem Bereich: `Tests:`, `Guide:`, `CI:`, `CLAUDE.md:`.

  Jede Nachricht endet mit der Co-Authored-By-Zeile, die deine Umgebung für Commits vorgibt; bisher war das
  `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.

### 2.6 Tests ehrlich melden

- Starte nie zwei Gradle-Läufe gleichzeitig, auch nicht in Unteragenten. Warte, bis ein Lauf beendet ist.
- Ein Ergebnis wird als **"N ausgeführt / M übersprungen / K fehlgeschlagen"** gemeldet, nie nur als "grün".
  N zählt nur die Tests, die wirklich gelaufen sind, ohne die übersprungenen. N + M ist die Gesamtzahl, die Gradle
  meldet.
- Die Tests des Teilprojekts `generator/` (Werkzeug `ippgen`) werden in einer eigenen Zeile gemeldet:
  "Generator: N ausgeführt / M übersprungen / K fehlgeschlagen", aus `generator/build/test-results/test/*.xml`.
  Alle anderen Zahlen in diesem Dokument zählen nur den Compiler (`build/test-results/test/*.xml`). Gibt es unter
  `generator/` noch keine Testergebnisse, entfällt die Zeile.
- Für einen echten Lauf benutzt du `--rerun-tasks`. Sonst meldet Gradle evtl. `UP-TO-DATE` mit alten Zahlen.
- **Warum "grün" wenig sagt:** Jede `.ipp`-Testdatei trägt eine Etappe (`// stage: M<n>`), ein Java-Test ggf.
  `@Stage("M<n>")`.
  - Tests einer späteren Etappe als der aktuellen (`src/test/resources/ipp/current-stage.txt`) werden
    übersprungen.
  - **Ausnahme** (Entwurf 5): Ab M1 läuft die Lexer-Phase für jede `.ipp`-Datei, ab M2 auch die
    Präprozessor-Phase, egal welche Etappe die Datei hat.
  - In M0 laufen nur `StagesTest` (14 Tests) und `ListDiagnosticReporterTest` (3 Tests), zusammen 17.
  - Übersprungen werden in M0:
    - die `.ipp`-Phasen-Tests aus `IppSourceFileTest`. Die Klasse hat kein `@Stage`, aber jede `.ipp`-Datei hat
      eine Etappe ab M1.
    - `IppLexerTest` und `IppLexerTokenTest`, beide mit `@Stage("M1")`.

---

## 3. Arbeit zu zweit (Entscheidung des Besitzers vom 12.11.2026)

Der Rest von M0 ist auf zwei Stränge aufgeteilt. Jeder Strang arbeitet seine Aufgaben nach Abschnitt 2.3 ab und
bringt jede fertige Aufgabe per Pull Request nach `ipp-reference` (Abschnitt 2.5).

| Strang | Aufgaben (Arbeitsplan Teil 3) | Spec-Abschnitte, die der Strang ändert | Nummern neuer Fragen | Arbeitsbranch |
|---|---|---|---|---|
| **A** (Sitzung des Besitzers) | M0.8 Klassen (zu Ende führen), M0.9 Generics, M0.11 Funktionen und Threads | 10, 11, neu 19, 13, 14 | F127 bis F199 | `ipp-m0-a` |
| **B** (zweite Person) | M0.10 Module, M0.12 Rest | 12; 5.1 (oberste Ebene), 15, 16, 18, neu 20 | F200 bis F299 | `ipp-m0-b` |

**Regeln für die Zusammenarbeit:**
- **Fragenummern:**
  - Jeder Strang vergibt neue Fragen nur aus seinem Bereich, in aufsteigender Reihenfolge. Das ersetzt für M0 die
    Regel "nächste freie Nummer".
  - Ein neuer *Teil* einer bestehenden Frage behält deren Nummer.
  - Neue Fragen aus M0.13, auch zu den Überträgen in Abschnitt 5.2, bekommen Nummern ab F300, in aufsteigender
    Reihenfolge.
- **Gruppen im Fragen-Dokument:**
  - Strang A schreibt neue Fragen zu M0.8 an das Ende von Gruppe Q. Er legt Gruppe R (M0.9) und Gruppe S (M0.11)
    an.
  - Strang B legt Gruppe T (M0.10) und Gruppe U (M0.12) an.
  - Jede neue Gruppe steht am Ende des Dokuments. Ihre Überschrift hat die Form
    `## <Buchstabe> – Nachfragen beim Schreiben von Spec <Abschnitte> (M0.<n>)`.
- **Spec-Abschnitte anderer Stränge:**
  - Ein Strang ändert Spec-Abschnitte außerhalb seiner Spalte (z.B. Spec 0, 4.1, 6) nur, soweit seine Aufgabe es
    verlangt.
  - Jede solche Änderung nennt er in der Beschreibung seines Pull Requests.
- **Arbeitsplan:** Zeilen in Teil 2.1 und 2.4 werden nur hinzugefügt oder in der eigenen Aufgabe geändert.
- **Abhängigkeiten:**
  - Strang B beginnt auf dem Stand von `origin/ipp-reference`. Dort ist M0.8 noch nicht fertig geprüft.
  - Strang B ändert Spec 10, 11, 13, 14 und 19 nicht.
  - Strang A ändert Spec 12, 15, 16, 18 und 20 nicht.
  - Spec 17 bleibt in M0 ganz unverändert (Arbeitsplan Teil 3, *Globale Vorgaben*).
  - Verlangt eine Aufgabe eine Änderung in einem dieser gesperrten Abschnitte, ändert der Strang ihn nicht. Er
    fragt den Besitzer.
- **Strang B und der Besitzer:**
  - Wo dieses Dokument sagt, dass der Besitzer gefragt wird, schreibt die KI in Strang B die Frage in ihre
    Antwort an ihren Menschen.
  - Dieser leitet sie an den Besitzer weiter.
  - Am betroffenen Punkt geht es erst nach der Antwort des Besitzers weiter.
  - Sagt der Mensch von Strang B "Pause", gilt das Pause-Protokoll aus Abschnitt 2.3 ebenso.
- **Überträge je Strang:**
  - A: Spec 10.6 braucht die Ausnahme `&(K.m)` (in M0.11).
  - B: `#target`-Kurzform (Idee des Besitzers vom 19.11.2026; betrifft Spec 15 und 16, also M0.12). Fällig ist die
    Vorlage der sechs Punkte unten jetzt, in M0.12.
    - Wortlaut des Besitzers (gekürzt): kompakte `#target`-Schreibweise
      `DLL_PATH = #target(win: "kernel32.dll", unix: "libc.so.6")`.
    - Heute braucht derselbe Fall einen Block mit `#switch-start` (Beispiel in Spec 16.3).
    - Zuordnung: Am 19.11.2026 war gezeigt (Wortlaut des Controllers): "jetzt = #target-Kurzform an Strang B". Der
      Besitzer antwortete wörtlich "Ja, so übernehmen".
    - Zeitpunkt: Am 02.12.2026 hat der Besitzer die Option mit der Beschriftung "Sofort bei Spec 15/16" gewählt.
      Die Beschriftung stammt vom Controller, nicht vom Besitzer. Sinngemäß heißt die Wahl: Strang B legt dem
      Besitzer die offenen Punkte der Kurzform vor, sobald er an Spec 15 und 16 arbeitet. An Spec 15 und 16
      arbeitet Strang B in M0.12 (PR #14).
    - Stand 09.12.2026: Der Auftrag war bis dahin nicht bei Strang B angekommen; PR #14 (9940299) nannte die Kurzform
      noch nicht. Nach der Ergänzung zum Review-Kommentar zu PR #14 stehen die sechs Punkte jetzt als offene Frage
      `F218` in Gruppe U.
    - Ablauf nach Abschnitt 2.1 und 3: Strang B schreibt die sechs Punkte als Fragen nach Abschnitt 2.1 (neutrale
      Optionen, Empfehlung, keine Antwort), mit Nummern aus seinem Bereich und in Gruppe U (Abschnitt 3). Er legt
      sie dem Besitzer auf dem Weg aus *Strang B und der Besitzer* (Abschnitt 3) vor. Erst nach den Antworten des
      Besitzers kommt das Sprachmittel in Spec 15 und 16 und in Tests (Abschnitt 2.1: "Der Bauende entscheidet keine
      Sprachfrage.").
    - Die sechs Punkte stammen aus dem Weitergabetext vom 19.11.2026. Ihn hat eine KI-Sitzung für Strang B
      geschrieben; er kam bis 09.12.2026 nicht bei Strang B an. Die Punkte 2, 5 und 6 sind an den Wortlaut von
      Spec 16.1 bis 16.3 angepasst.
      1. Name: Spec 15 schreibt `DLL_PATH name = "path";`. Im Wortlaut des Besitzers fehlt der Name. Der
         Weitergabetext vermutet `DLL_PATH system = #target(win: "kernel32.dll", unix: "libc.so.6");`.
      2. Kein passender Wert: Ist es ein Fehler, wenn kein Wert zum Ziel passt? Beispiel:
         `#target(win: "kernel32.dll", linux: "libc.so.6")` beim Ziel `macos`. Nach Spec 16.2 passt `linux` nur
         zu `linux`; `unix` würde zu `linux` und `macos` passen, steht hier aber nicht. Gibt es einen Zweig
         `default:`?
      3. Andere Namen: Gibt es die Kurzform nur für `Target` oder auch für `Arch` (Spec 16.2), zum Beispiel
         `#arch(x86_64: …, aarch64: …)`?
      4. Ort: Ist `#target(…)` nur als Wert von `DLL_PATH` erlaubt oder überall, wo ein Ausdruck oder eine
         Token-Folge stehen darf?
      5. Ebene: Ist `#target(…)` eine Direktive des Präprozessors (Spec 16), obwohl sie nicht das erste Token
         ihrer Zeile ist (Spec 16.1)? Dann braucht Spec 16.1 eine Ausnahme.
      6. Doppelte Werte: Ist ein Wert, der zweimal vorkommt (zweimal `win:`), ein Fehler wie bei `#case` (Spec
         16.3: "the same value twice are errors")? Was gilt für zwei Werte, die zum selben Ziel passen (`unix:`
         neben `linux:`)? Bei `#case` gilt der erste passende Fall (Spec 16.3).
  - B (erledigt in M0.10): `programs/valid/geometry` an Spec 10.1 und 10.2 angeglichen.
  - B (erledigt in M0.12): Nach Spec 5.1 besteht der Startwert einer globalen Konstante nur aus *literals*,
    `true`, `false`, `null` (Schlüsselwörter aus Spec 2.3, ergänzt in Spec 5.1), globalen Konstanten, Casts,
    Klammern und Operatoren.
- **M0.13** beginnt, wenn beide Stränge alle ihre Aufgaben in `ipp-reference` gemergt haben. Wer M0.13 durchführt,
  legt der Besitzer fest.
  - M0.13 umfasst die acht Schritte aus Arbeitsplan Teil 3, Aufgabe M0.13. Dazu gehören:
    - die Etappen-Prüfung durch mindestens zwei unabhängige Unteragenten;
    - das Vorlegen aller offenen Fragen beider Stränge.
  - Die Arbeit entsteht auf einem eigenen Arbeitsbranch `ipp-m0-13`. Er zweigt nach dem letzten Merge beider
    Stränge von `origin/ipp-reference` ab.
  - Statt Schritt 8 (`git push origin ipp-reference`) kommt das Ergebnis per Pull Request nach Abschnitt 2.5 nach
    `ipp-reference`.
- **Angekündigte Nachträge des Besitzers (Stand 09.12.2026):**
  - Ein *Nachtrag* ist ein Paket neuer Sprachmittel, das der Besitzer zusätzlich zum Arbeitsplan bestellt. Die
    Entwürfe zu N1 bis N3 hat Strang A geschrieben, N1 und N2 hat Strang A gebaut. N3 und N4 hat der Besitzer am
    19.11.2026 dem Controller von Strang A aufgetragen, sie in einer neuen Sitzung zu machen (wörtlich "wenn N2
    fertig ist mache N3 und N4 in einem Neuen Kontext/Sitzung …"). Die N3-Teile in der Spalte von Strang B
    schreibt ebenfalls Strang A (unten, N3, Regeln vom 09.12.2026).
  - **N1 und N2** (Nachtrag vom 18.11.2026, Abschnitt 5.1; N1 = F137 bis F139, N2 = F140 bis F142) liegen auf
    `ipp-reference`. Dort liegen auch die Runden K, K2 und K3 von Strang A (PR #13 und #16, Antworten zu F119 Teil
    5, 7 und 8 und zu F123 Teil 2); sie sind keine Nachträge.
  - **Kennungen:** `O<n>`, `P<n>`, `FL<n>`, *N3-Frage <n>* und *Nachfrage <n>* sind Nummern im N3-Entwurf
    (`docs/superpowers/specs/2026-11-19-n3-syntaxzucker-design.md`, noch nicht committet).
    - `O1` bis `O26` und `P1` bis `P3` sind dort Punkte, die der Besitzer am 19.11.2026 beantwortet hat. Der
      Buchstabe dahinter ist die gewählte Option, zum Beispiel `O11 A`.
    - *N3-Frage 1* bis *N3-Frage 12* sind die Fragen an den Besitzer vom 19.11.2026, die der Entwurf *Frage <n>*
      nennt; *Nachfrage 14* und *Nachfrage 16* sind Nachfragen an ihn vom selben Tag. Beide tragen den Buchstaben
      der gewählten Option.
    - `FL1` bis `FL6` sind *Festlegungen*: Der Bauende des N3-Entwurfs hat sie festgelegt und legt sie dem Besitzer
      mit dem Entwurf vor. Bis zur Freigabe des Entwurfs ist keine von ihnen eine Antwort des Besitzers.
  - **N3 (Syntaxzucker):**
    - Stand 09.12.2026: Der Entwurf ist geschrieben; seine Freigabe durch den Besitzer steht aus. Drei kleine
      Lücken klärt die N3-Sitzung vorher mit dem Besitzer. Mit dem Entwurf legt sie ihm `FL1` bis `FL6` vor. Nach
      der Freigabe kommt N3 wie jede Arbeit von Strang A über `ipp-m0-a` per Pull Request nach `ipp-reference`
      (Abschnitt 2.5).
    - Die N3-Sitzung hat am 09.12.2026 empfohlen, nach Freigabe und Commit des Entwurfs die Umsetzung von N3 und N4
      zu pausieren und auf dem neuen Gerät fortzusetzen. Der Besitzer hat darüber noch nicht entschieden.
    - Antworten des Besitzers vom 19.11.2026 im N3-Entwurf, die Abschnitte in der Spalte von Strang B betreffen.
      Abschnitt 6 des N3-Entwurfs listet sie unter *Strang B*; Punkte dort, nach denen sich in der Spalte von Strang
      B nichts ändert (z.B. Spec 17 bleibt unverändert), fehlen hier. Den Spec-Abschnitt in Klammern nennt der
      N3-Entwurf; diese Zuordnung ist eine Folgerung des Bauenden des N3-Entwurfs, keine Antwort des Besitzers.
      - Eine Deklaration darf mehrere Namen haben, auch die Deklaration einer globalen Konstante (`O11 A`; Spec
        5.1, oberste Ebene). Ein Modifikator vor einer solchen Deklaration gilt für jeden ihrer Namen, auch
        `export` (`P2 A`; Spec 12). Beispiel: In `export const i32 LOW = 0, HIGH = 9;` gilt `export` für `LOW` und
        für `HIGH`.
      - Ein einzelnes `;` ist auch auf oberster Ebene erlaubt; der Compiler gibt dafür eine Info (`O26 B`; Spec
        5.1, oberste Ebene).
      - Im Startwert einer globalen Konstante dürfen `<T>.min` und `<T>.max` stehen, zum Beispiel `i32.max`
        (`O18 A`; Spec 5.1). Für `f32` und `f64` sind das der kleinste und der größte endliche Wert (`O16 B`).
        Für `chr` und `bool` sind sie ein Fehler (`O17 A`), ebenso für einen Typparameter mit `primitive_num`
        (`O19 B`). Für `str` sind sie nach der Festlegung `FL4` des Entwurfs ein Fehler; das ist keine Antwort
        des Besitzers.
      - Im Startwert einer globalen Konstante darf auch `nameof(…)` stehen, wie ein String-Literal (`O25 A`;
        Spec 5.1).
      - Der Operand von `nameof` ist ein einzelner Name oder ein qualifizierter Name wie `a.b` oder `a.b.c`; das
        Ergebnis ist der Text des letzten Teils (`O22`, wörtlich "Alles gültig.", Restfrage wörtlich `"balance"`; der
        N3-Entwurf liest das als Option B). Ob ein Modulname der erste Teil sein darf (`nameof(point.Point)`; Spec 12),
        legt keine Antwort des Besitzers fest. Der N3-Entwurf überlässt diesen Punkt Strang B. Diese Lücke geht als
        Frage an den Besitzer (Stand 09.12.2026 ohne Antwort).
      - `assert` wird in jeder Übersetzung geprüft, mit jeder Optimierungsstufe; der Compiler darf die Prüfung
        nicht weglassen (*N3-Frage 2 A*). Der N3-Entwurf folgert daraus für Spec 20: Keine Option des Compilers
        schaltet `assert` ab, solange der Besitzer diese Antwort nicht ändert.
      - Neue Schlüsselwörter (Spec 2.3, außerhalb beider Spalten): `do` (Wahl des Besitzers vom 18.11.2026; gezeigt
        war "`do … while` mit neuem Schlüsselwort `do`"), `assert` (`O7 A`) und `nameof` (`O24 A`). Folgerung beim
        Schreiben dieses Abschnitts (09.12.2026): Ein Spec-Beispiel oder Test, der eines dieser Wörter als Namen
        benutzt, widerspricht der Spec, sobald N3 in ihr steht.
    - **Regeln des Besitzers vom 09.12.2026 für die N3-Teile in der Spalte von Strang B** (Antwort "A" auf zwei
      Fragen der Steuerung):
      - Strang B: Gezeigt war für A (Wortlaut der Steuerung): "Strang B lässt N3 ganz weg. Spec 5.1 bleibt wie in
        PR #14. Der N3-PR erweitert die Liste später um `T.min`, `T.max`, `nameof`. Bis dahin wäre `i32.max` dort
        nach der Spec ein Fehler – so wie für jedes N3-Sprachmittel, das noch nicht in der Spec steht." Folgerung
        beim Schreiben dieses Abschnitts (09.12.2026): Zu N3-Fällen in seinen Abschnitten schreibt Strang B keinen
        Satz, keinen Test, keine Frage und kein *not fixed yet*.
      - Strang A (gezeigte Option A, sinngemäß wiedergegeben): Strang A schreibt alle N3-Teile im Pull Request von N3,
        auch die in der Spalte von Strang B. Spec 5.1 (oberste Ebene) ändert er, soweit N3 es verlangt (Abschnitt 3,
        *Spec-Abschnitte anderer Stränge*). In Spec 12 schreibt er genau einen Satz: den zu `P2 A` (`export` vor einer
        Deklaration mit mehreren Namen gilt für jeden Namen). Dieser Satz ist eine einmalige Ausnahme von der Regel
        "Strang A ändert Spec 12, 15, 16, 18 und 20 nicht" (Abschnitt 3, *Abhängigkeiten*). Sie gilt nur für diesen
        einen Satz und nur im Pull Request von N3. Strang B muss nichts nachziehen.
  - **Meldungsart Info:** Sie kommt mit M0.12 (PR #14, Strang B), nicht mit N3; N3 benutzt sie.
    - Der Besitzer hat am 09.12.2026 auf die Frage, wann die Info in die Spec kommt, "A" geantwortet. Gezeigt war
      für A (Wiedergabe der Steuerung): jetzt mit M0.12; Spec 20 bekommt den Satz "A diagnostic is an error, a
      warning or an info"; eine Info stoppt die Übersetzung nicht; Info für toten Code nach der Antwort zu F74 vom
      02.12.2026. Im Dialog stand dabei versehentlich die Testmarke `// info:`; es gilt `// expect-info` (nächster
      Punkt).
    - Eine Zeile `// expect-info` markiert wie `// expect-warning` die nächste Zeile. Diese Testmarke hat der
      Besitzer am 19.11.2026 festgelegt (*Nachfrage 16 A*). Eine Info darf allein stehen, ohne vorherige Meldung
      (*Nachfrage 14 A*, 19.11.2026).
  - **`true`, `false` und `null` im Startwert einer globalen Konstante** (Spec 5.1): Der Besitzer hat am 08.12.2026
    "A" geantwortet; gezeigt war für A: alle drei sind erlaubt, wie in PR #14. Damit ist der Widerspruch aus dem
    Übertrag B zu Spec 5.1 unter *Überträge je Strang* entschieden. Die Antwortzeile steht als `F212` in Gruppe U
    (nach dem Review-Kommentar zu PR #14, den der Besitzer am 09.12.2026 freigegeben hat).
  - **N4:** Der Besitzer hat ihn am 19.11.2026 als eigenen Nachtrag nach N3 bestellt (wörtlich "Ja, als N4").
    Inhalt nach der Notiz des Controllers zu dieser Antwort: sättigende Operatoren, `infinity`, `bitcast`, `fits`,
    `unsafe_assume` und Suffixe mit SI-Präfixen für Zahl-Literale (Wahl des Besitzers vom selben Tag, wörtlich
    "Zahl-Suffix wie 64Ki"); dazu der Leak-Report als Zeile im N4-Entwurf. Einen N4-Entwurf gibt es noch
    nicht. Welche Spec-Abschnitte N4 ändert, legt erst dieser Entwurf fest.
- **Ab M1** wird die Aufteilung neu festgelegt.

---

## 4. Etappen (Kurzfassung von Entwurf 5)

Die Tabelle ist eine Kurzfassung. Für die Etappe einer Testdatei und für das Fertig-Kriterium gilt allein die
Tabelle in Entwurf 5.

| Etappe | Inhalt |
|---|---|
| **M0** | Texte: Antworten des Besitzers sowie Entwurf 4 und 4.1 in Spec, Tests und Leitfaden; Etappen im Testgerüst; neue Token-Arten. Kaum Code. |
| M1 | Lexer vollständig |
| M2 | Präprozessor |
| M3 | Durchstich: `fn i64 main() { return 42; }` wird eine `.exe` mit Exit-Code 42 |
| M4 | Ausdrücke, Zahltypen, Casts, Variablen, Konstanten, Kontrollfluss, Labels und `goto`, Funktionen, Überladen |
| M5 | Arrays, `u8[]`, `str`, `print`, `println`, Pointer, `main(argc, argv)`, `new` und `delete` für Arrays, `defer`, `import X from <std/…>;` ohne `export` (`X` ist ein Platzhalter für den Namen einer Deklaration) |
| M6 | Klassen: Felder, Methoden, Konstruktor, Destruktor, Vererbung, virtuelle Aufrufe, Interfaces, `static` und `unsafe_static`, Downcasts, `instanceof`, `with` |
| M7 | Module, Pakete, Sichtbarkeit, die übrigen Importe, Import-Zyklen, Re-Export |
| M8 | Generics mit Einschränkungen und variablen Typlisten |
| M9 | Referenzparameter und `ref`, Lambdas, Funktions- und Methodenzeiger |
| M10 | `DLL_PATH`, `import_from` für beliebige DLLs, Ersetzen der vorläufigen `kernel32`-Hilfsfunktionen |
| M11 | Threads, `synchronized`, `volatile`, threadsichere lazy Statics |
| M12 | Optimierungen `-O1`/`-O2`, restliche Warnungen, Aufräumen |

M0 ist in die Aufgaben M0.1 bis M0.13 geteilt (Arbeitsplan, Teil 3). Die Aufgaben M0.2, M0.3 und M0.5 bis M0.12
haben je Spec-Kapitel dieselben Schritte:

| Schritt | Inhalt |
|---|---|
| 1 | Spec schreiben |
| 2 | Tests schreiben |
| 3 | Leitfaden anpassen (derzeit ausgesetzt, Abschnitt 2.4) |
| 4 | Zeilen in Arbeitsplan Teil 2.4 eintragen |
| 5 | `./gradlew test` |
| 6 | Prüfen |
| 7 | Commit |

---

## 5. Projektstand (12.11.2026)

- **Aktuelle Etappe:** M0 (`current-stage.txt` = `M0`).
- **Fertig:** M0.1 bis M0.7. M0.7 (Speicher, Spec 6.3, 8, 9) ist abgeschlossen. Restfunde seiner letzten Prüfung
  stehen in Abschnitt 5.2.
- **In Arbeit:** M0.8 (Klassen, Spec 10 und 11), Strang A. Es gibt vier Commits:
  - `0d3bcfa`: Umsetzung;
  - `cd057d7`, `1c6621d`, `70d51b3`: Korrekturrunden 1 bis 3.

  Als Nächstes kommt eine frische, eingegrenzte Nachprüfung von `1c6621d..70d51b3`.
- **Push:** `origin/ipp-reference` enthält am 12.11.2026 die CI-Workflows (`4c3b129`) und darauf den Commit, der
  dieses Dokument einführt.
  - Damit liegt auch der noch nicht fertig geprüfte Stand von M0.8 (bis `70d51b3`) auf `ipp-reference`. Strang A
    führt M0.8 auf `ipp-m0-a` zu Ende.
  - Strang B richtet seinen Arbeitsbranch erst ein, wenn dieses Dokument auf `origin/ipp-reference` liegt.
  - Maßgeblich ist danach `git log origin/ipp-reference`.
- **Tests (Stand `70d51b3`):** 17 ausgeführt / 383 übersprungen / 0 fehlgeschlagen (400 insgesamt).
- **CI:** Zwei GitHub-Actions-Workflows unter `.github/workflows/`, beide laufen bei jedem Push und Pull Request:
  - `junit-tests.yml` führt `./gradlew test` aus.
  - `coverage.yml` führt JaCoCo aus. Die Grenze liegt bei 90 % abgedeckten Instruktionen.

  Der Besitzer hat JaCoCo am 11.11.2026 ausdrücklich verlangt. Das ist keine Erlaubnis für weitere Plugins oder
  Abhängigkeiten. Die Grenze ist auf seinen Wunsch sofort scharf: Bei derzeit 5,8 % Abdeckung schlägt
  `coverage.yml` fehl, bis der Compiler gebaut ist. Das ist bekannt und gewollt.

### 5.1 Offene Fragen an den Besitzer

**Offen (ohne Antwort):**
- F72;
- F84 bis F101. F90 ist mit F89 zusammengelegt und hat keinen eigenen Inhalt.
- F103 bis F110;
- F112 bis F117, F119 bis F123, F125, F126. F123 hat seit dem 16.11.2026 einen neuen Teil 4 (Stellung von
  `unsynced` unter den Modifikatoren). Von F119 sind Teil 5 und 7, von F123 Teil 2 am 02.12.2026 beantwortet; von
  F119 ist Teil 8 (nicht sichtbare Funktionen bei `&f`) am 03.12.2026 beantwortet.
- F128 bis F133 (Gruppe R, Generics, aus M0.9).
- F134 bis F136 (Gruppe S, Funktionen und Threads, aus M0.11); dazu F100 Teil 3 und 4 (neu in M0.11).
- F200 bis F206 und F208 (Gruppe T, Module, aus M0.10). Von F200 ist Teil 4, von F203 Teil 1 am 02.12.2026
  beantwortet.
- F209 bis F211 und F218 bis F224 (Gruppe U, Nachfragen aus M0.12, Spec 15, 16, 20).

**F74** und **F207** sind am 02.12.2026 beantwortet (Strang B, M0.10; F74 steht in Spec 12.1 und 20, F207 in Spec 2.3).
**F212 bis F217** sind am 08.12. und 09.12.2026 beantwortet (Strang B, M0.12: Q1–Q6 in Spec 5.1, 15, 16.3, 20).

**F111** ist teilweise beantwortet: Teil 3 und 4 sind beantwortet, die Teile 1, 2, 5 und 6 sind offen.

**Statische Initialisierung:** Am 16.11.2026 hat der Besitzer das `static`-Verhalten neu angegangen und den Entwurf
`docs/superpowers/specs/2026-11-16-static-initialization-design.md` freigegeben (Klasse wird bei der ersten Benutzung
initialisiert, andere Threads warten, neues Schlüsselwort `unsynced`). Spec 0.2, 2.3, 10.1, 10.2, 10.6, 10.8, 13.2 und
14.1 sind danach angepasst; Spec 0.2 und 2.3 liegen außerhalb der Spalte von Strang A (Abschnitt 3) und gehören in die
Beschreibung des Pull Requests; die Punkte von Spec 10.6 *Initialization* heißen jetzt *Terms*, *Initialization of a
class*, *Order and starting value*, *Reading before the line*, *Warnings*, *Other threads*, *Objects of the class during
initialization*, *unsynced*, *Cycles at compile time*, *Cycles at runtime*; *unsafe_static* enthält jetzt auch *Constant
starting values*.

**F118** ist teilweise beantwortet: Teil 1 am 16.11.2026 mit C (ein Feld eines Zahltyps, `chr`, `bool` oder eines
Funktionszeigertyps braucht einen Startwert). Teil 2 (Typparameter) ist offen und gehört zu M0.9.

**F124** ist teilweise beantwortet:
- Teil 6 am 13.11.2026 mit B; Teil 9 (B) und Teil 11 (A) am 16.11.2026 ("Jeder Weg").
- Teil 2 (B), 3 (A, aber Threads, die im Kreis warten, hängen), 4 (A), 5 (B), 8 (A, soweit vorgelegt: nur `join()`),
  10 (B), 12 (C) und 13 (A) am 16.11.2026 (Gespräch und Freigabe des Entwurfs). Teil 7 und 14 entfallen nach Teil 4 A.
- Der Rest von Teil 4 ist am 17.11.2026 mit einer eigenen Regel des Besitzers beantwortet: Benutzt der Startwert
  eines `unsafe_static`-Felds sichtbar seine eigene Klasse, gibt es eine Warnung, und das Feld wird ein
  `static`-Feld (Spec 10.6, *unsafe_static*, *Use of its own class*).
- Offen sind Teil 1 und die neuen Teile 15 bis 22 (15 bis 20 vom 16.11.2026, 21 und 22 vom 17.11.2026).

**F127** ist am 16.11.2026 mit A beantwortet (mit Freigabe des Entwurfs).

**F137 bis F142** (Gruppe V, neue Sprachmittel des Besitzers, Nachtrag vom 18.11.2026; Entwurf
`docs/superpowers/specs/2026-11-18-switch-match-design.md`) sind teilweise beantwortet: F137 Teil 1 bis 4, F138 Teil 1
und 2, F139 Teil 1, 2 und 4, F140 Teil 1 bis 3, F141 Teil 1 bis 5 und F142 Teil 1 und 2 am 18.11.2026. Offen sind
F137 Teil 5 bis 20, F138 Teil 3, F139 Teil 3, F140 Teil 4 bis 7, F141 Teil 6 bis 17 und F142 Teil 3 und 4.

**F36** (beantwortet am 30.10.2026 mit A) hat der Besitzer am 16.11.2026 bestätigt: Ein Feld, das über eine Methode
vor seiner Zeile gelesen wird, ergibt den Nullwert. Nach dem Entwurf vom 16.11.2026 gilt das auf jedem Weg außer dem
direkten Lesen (Fehler), und die Warnung folgt F124 Teil 12 C.

Die offenen Fragen der letzten sieben Gruppen im Fragen-Dokument:
- **P** (F103–F116): Speicher, `defer`, Pfade;
- **Q** (F117–F127): Klassen und statische Initialisierung;
- **R** (F128–F133): Generics (Spec 19);
- **S** (F134–F136): Funktionen und Threads (Spec 13 und 14);
- **V** (F137–F142): neue Sprachmittel (`switch`, `match`, `yield`, for-each, Typmuster, `synchronized`-Methoden,
  Default-Methoden);
- **T** (F200–F208): Module (Spec 12) und ein Compiler-Flag (Spec 20, F208);
- **U** (F209–F224): Nachfragen aus M0.12 (Spec 5.1, 15, 16, 18, 20; F212–F217 beantwortet, F209–F211 und F218–F224
  offen).

**Fragen, die Teile von M4 zurückhalten** (Arbeitsplan Teil 2.1): F85, F86, F87, F88, F91, F93, F94, F95 Teil 1,
F97, F98, F99, F100, F101. Was davon abhängt, wird in M4 erst gebaut, wenn die Antwort in der Spec steht.

### 5.2 Überträge nach M0.13 (aus der letzten Prüfung von M0.7)

- **Spec 8.8, Aufrufe:** Ein Pfad läuft nach jedem Aufruf weiter, auch nach einem, der nie zurückkehrt. Dafür
  fehlt eine Quelle. Das braucht eine Frage und *not fixed yet*.
- **Spec 8.8, Reichweite der Fälle:** Es gibt zwei Lesarten.
  - Eng: Spec 8.4 Fall 2 und Spec 9.4 Warnung 2.
  - Weit: Spec 8.8, F95 Teil 2, F116.
  - Betroffen sind `pointer_warnings.ipp:55`, `pointer_warnings.ipp:60` und Spec 8.4 Fall 1.
- **Wertabhängige Wege:** Der Begriff *the way that a value gives* (Spec 8.8, Punkt *Condition*) ist bei `&&`,
  `||` und beim Bedingungsoperator `c ? a : b` unklar.
- **Threads:** Unklar ist das Verhältnis einer nicht freigegebenen Variable zu einem Argument von `new Thread(…)`.
- **F95 und F116 nachschärfen:**
  - F95 (d) bietet für Spec 8.4 keine echte Wahl.
  - F116 Teil 1 B: Konstruktor und Destruktor als Aufruf.
  - F116 Teil 2: Es fehlt eine Option, bei der ein anderer Thread zählt.

### 5.3 Leitfaden-Stellen, die nicht mehr zur Spec passen (für das spätere Update)

- `classes.html`:
  - "as if in a method": Zeilen ~36, ~272;
  - Methodenaufrufe und `super`: ~81, ~113–124, ~132, ~171;
  - `final` ohne `override`: ~139–142;
  - Reihenfolge der Modifikatoren: ~146;
  - Interfaces: ~159–165;
  - statische Felder und Initialisierung (F36 A, F124, Entwurf vom 16.11.2026): ~171–219, besonders ~196–216
    ("never reads a static field before it has its value", "constant expression"); es fehlen die Initialisierung bei
    der ersten Benutzung (auch `&(K.e)`), der Nullwert auf jedem Leseweg vor der Zeile, der Fehler beim direkten
    Lesen eines Felds darunter, das Setzen an der Zeile nach einem Schreiben, die Warnungen in jeder Tiefe und mit
    Lambdas, das Warten anderer Threads (Kreis: das Programm hängt), das Singleton und die offenen Teile 1 und 15
    bis 22; `unsynced` steht seit dem 17.11.2026 im eigenen Unterabschnitt ~242–286;
  - `unsafe_static` (~218–239): ~238 ("Reading a normal `static` field from the starting value of an `unsafe_static`
    field is always safe") gilt nicht mehr für die eigene Klasse; es fehlt, dass ein Startwert, der die eigene Klasse
    benutzt, eine Warnung gibt und das Feld zu einem `static`-Feld macht (F124 Teil 4, Antwort vom 17.11.2026); das
    Beispiel ~221 (`unsafe_static Log out = new Log();` in `Log`) und ~225 (`create()` in `Registry`) benutzen die
    eigene Klasse;
  - Felder ohne Startwert (F118 Teil 1 C): ~41 (`i32 value;`), ~97 (`f64 radius;`), ~174 (`i32 value;`);
  - Reihenfolge der Modifikatoren: ~192 nennt `unsynced` nicht;
  - `static`-Mitglied mit dem Namen allein in einem Lambda im Rumpf seiner Klasse (F127 A): fehlt;
  - Downcasts: ~289–308;
  - `return` im `with`-Block: ~366–376;
  - es fehlt ein Abschnitt zu Destruktoren und zu F8 Teil b.
- `reference.html`: ~64–71 (Z. 71: `import_from` nennt nur statische Methode in einer Klasse, noch keine
  Modulfunktion auf oberster Ebene nach Entwurf 4 / Spec 15), ~107–109.
- `preprocessor.html` (Stand Spec 15, 16 und 0.2, M0.12):
  - ~25 (*What the preprocessor does*): es fehlen die `\`-Zeilenfortsetzung für jede Direktive (`F35 A`), die
    Klarstellung zu `\` in Kommentaren (`F82 Teil 2`) und der offene Punkt `F84` (Tabs vor einer Direktive);
  - ~77–94 (*#ifdef and #ifndef*): es fehlt, dass `#ifdef Target`, `#ifdef Arch`, `#ifndef Target` und
    `#ifndef Arch` Fehler sind (`F35 A`);
  - ~100–134 (*Native libraries*): `import_from` wird nur in Klassen als statische Methode beschrieben, nicht auf
    oberster Ebene (Entwurf 4); ~113 (`"The path is relative to the source folder unless it is absolute"`) ist
    veraltet gegenüber Entwurf 4.1 (Unterscheidung System-DLL ohne `/` und `\` vs. Ordner-DLL, Existenz beim
    Kompilieren unabhängig von `--emit`, Kopieren neben `.exe`, Import-Tabelle nur Dateiname, doppelter Dateiname
    und Konflikt mit System-DLL inkl. `kernel32.dll`, Export-Tabellenprüfung `F32 A`, nur aufrufbare oder mit `&`
    genommene Symbole `F45 A`/`F60 Teil 1 A`, Startverhalten *is unspecified*, offenes `F209`); zudem fehlt der
    Hinweis auf Spec 0.2, 3. Klarstellung (`F75 Teil 3 A`, `F76 A`: Schreibvorgang über `import_from` außerhalb
    der Standardbibliothek ist kein Laufzeitfehler).
- `threads.html`: ~126 (`protected static synchronized volatile i64 count;` ohne Startwert, F118 Teil 1 C); das Warten
  auf die Initialisierung einer Klasse steht nur in einem Satz (~47, mit Verweis auf `unsynced`); es fehlt das Warten
  im Kreis mit `join()` (Spec 10.6, *Other threads*; Spec 14.1). Seit M0.11 (Spec 14):
  - ~27 und ~118–119 nennen ein ungeschütztes Lesen und Schreiben aus zwei Threads und die Rückgabe von Ergebnissen
    als offen; jetzt gelten Spec 14.4 (Data Race, F20 C) und Spec 14.1 (*Results*: `join()`, Referenzparameter); es
    fehlen die offenen Fälle F135 und F136;
  - ~78 ("allowed, as in Java", `++` auf `volatile`): zwei ungeordnete Schreibzugriffe, auch `++`, sind ein Data Race
    (Spec 14.2, F20 C); ebenso ~96 in der Tabelle;
  - ~31 und ~53 benutzen "access" bzw. sagen nicht, dass ein Referenzparameter den Lock der Variable des Aufrufers
    benutzt (Spec 14.2, 14.3, F39 A); ~53 nennt keine Fehler für Array-Elemente und lässt Konstanten nicht offen
    (F100 Teil 4);
  - ~104–107: es fehlen `&synchronized i32` und `&volatile i32` (F7 A), der Fehler bei einem Parameter ohne `&`, und
    dass eine andere Reihenfolge und ein doppelter Modifikator offen sind (Spec 10.8);
  - ~110–115: das Beispiel übergibt `total` ohne `ref` (F6 A) und benutzt `sum += step` mit einem Startwert davor
    (F135 Teil 1 und 5).
- `modules.html` (Stand Spec 12, M0.10):
  - ~22–30 (*One file is one module*): ~23 leitet den Modulnamen nur vom Pfad unter dem Quellordner her und lässt die
    Standardbibliothek und `--path`-Ordner weg (Spec 12.1); außerdem fehlen das Verbot von `std/` und `std.ipp` direkt
    im Quellordner und in `--path`-Ordnern (F30 A, F59 A), dass ein Modul und ein Paket denselben Namen haben dürfen
    (F31 A), die Regel zu allen `.ipp`-Dateien im Quellordner (F74 A) sowie die offene Frage F204 (Pakete/Pfade über
    Quellordner und `--path`);
  - ~46–47 (nicht ~62–63): `f64 x;` und `f64 y;` ohne Startwert (F118 Teil 1 C) und ohne `protected`/`export` für
    den Zugriff aus `geometry.line` (Spec 10.2);
  - ~57–72 (*Importing a module*): ~59–60 und ~70 zeigen noch die alte Punkt-Syntax (`import geometry.point;`,
    `import geometry.line as ln;`, `import first.text;`, `import second.text;`) statt Pfaden in `"…"` oder `<…>` mit
    `/` und `.ipp` (F54); ~58 und ~69 ("last part of the module name", "The prefix (`point.`, `ln.`) is always
    required") sind veraltet (Kurzname ist der Dateiname ohne `.ipp`, ungültiger Bezeichner wie `3D` braucht `as`,
    Einzelimport `import X from …;` hat kein Präfix); es fehlen `import X from …;` (F53, F54), `export import …`
    (Entwurf 4.1, F53, F54, F68), `import <std.ipp>;` (F31 A, F64 A), `as std` und `import "lib/std.ipp";` ohne `as`
    als Fehler (F30), `from` als Schlüsselwort (F207), Suche über `"…"` (relativ zum jeweiligen Wurzelordner) vs.
    `<…>` (`std` bzw. `--path`) samt Verbot von `..` und absoluten Pfaden inkl. `/` (F54, F59), Sichtbarkeitsregeln beim
    Einzelimport (F67 A) und beim Re-Export (F68 A), Namenskonflikt auf oberster Ebene vs. Verdecken (F63 A, F66 A)
    sowie die offenen Fragen F200 (Teil 1–3), F201, F202, F203 (Teil 2–4), F205 und F206; (~63:
    `new point.Point(0.0, 0.0)` passt nicht zu Z. 45–48 ohne Konstruktor);
  - ~81–84 (*Not fixed yet*): nennt Re-Export und das Finden der Standardbibliothek noch als offen (jetzt in Spec 12
    geregelt), dafür fehlen F200 (Teil 1–3) und F201–F206 (F203 Teil 2–4).
- `classes.html` (Stand Spec 12, M0.10):
  - *Inheriting across modules* (~398–402): ~399 schreibt `import shapes.shape;` statt `import "shapes/shape.ipp";`
    (F54).
- `arrays.html`: ~126, ~156–163, ~175. Es fehlen die Fälle aus Spec 8.8.
- `pointers.html`: ~178, ~185. Es fehlen die Fälle aus Spec 8.8. ~217 (`i32 value;` ohne Startwert, F118 Teil 1 C).
- `statements.html`: ~48. Es fehlt die Ausnahme für `const` und Arrays mit eigenem Speicher auf der linken Seite.
- `variables.html`: ~54–55 (Z. 54: `import_from` fehlt auf oberster Ebene nach Spec 5.1 / Entwurf 4; Z. 55:
  `true`, `false` und `null` aus Spec 2.3 fehlen im Startwert globaler Konstanten und ihrer Array-Literale nach
  Spec 5.1); ~153 (Lambdas). Es fehlt, dass ein Lambda im Rumpf einer Klasse ein `static`-Mitglied mit
  seinem Namen allein nennen darf (F127 A). Seit M0.11 (Spec 13):
  - Abschnitt *Reference parameters* (~113–128): ~114 "another name for the caller's variable", ~123 `swap(x, y);`
    ohne `ref` und "no & at the call" (F6 A: `swap(ref x, ref y)`); ~126 nennt `ref` und die offenen Formen (F100
    Teil 3) nicht; es fehlen `&synchronized i32`/`&volatile i32` (F7 A);
  - ~134 ("the same rules as any function"): nur die zwei Regeln sind fest, der Rest ist offen (F117 Teil 2); ~131–138
    nennen nicht, dass auch Parameter und lokale Konstanten der Umgebung unsichtbar sind;
  - *Function pointers* (~141–170): es fehlen der Aufruf jedes Ausdrucks vom Typ `@fn …` (`make()(3)`, `o.cb(3)`),
    `(@f)(3)` als Fehler (F8 Teil a A), `ref` beim Aufruf über einen Funktionszeiger, Methodenzeiger `&(K.m)` (F9 A)
    und die offenen Teile F134.
- `reference.html`: ~127–136 (*Open questions*, Stand Spec 18, M0.12): Z. 130 (Punkt 1) nennt noch `join`,
  Ergebnisse und ungeschützten Zugriff als offen (erledigt in Spec 14.1 und Spec 14.4 / F20 C; offen bleibt nur
  noch die übrige API von `Thread`); Z. 131–133 und Z. 136 (alte Punkte 2–7) sind aus Spec 18 gestrichen;
  Z. 134 (alter Punkt 8) nennt noch Re-Export als offen (erledigt in Spec 12.3; offen bleibt nur noch die übrige
  Standardbibliothek).
- Zu Spec 8.8 *Paths* und Spec 20 *Diagnostics* gibt es im Leitfaden noch nichts.
- Generics (Spec 19, M0.9): Die Seite `generics.html` fehlt, ebenso ihr Eintrag in der Navigation aller Seiten.
  `reference.html` ~79 sagt, die Spec beschreibe `primitive_type` und `primitive_num` nicht (das tut jetzt Spec 19.1
  und 19.4). `variables.html` ~123 nennt nur Spec 5.4, Schritt 3; es fehlen das Ableiten der Typargumente aus den
  Argumenten (Spec 19.3) und die offenen Fälle F129 und F130. `index.html` ~105–107 (Begriffe) nennt die neuen
  Begriffe aus Spec 19 nicht (*generic class*, *binding*, *constraint* …).
- Nachtrag N2 vom 18.11.2026 (Spec 0.2, 10.5, 10.7, 10.8, 14.2 bis 14.5). Der Leitfaden-Commit 9c25880 hat die neuen
  Sprachmittel schon nach dem Entwurf aufgenommen; hier steht nur, was nicht zur Spec passt:
  - `classes.html` *Default methods* (~153–178): es fehlen die Fehler `default fn …;` und `default` vor einer Methode
    einer Klasse, dass `super<I>.m(…)` außerhalb der umsetzenden Methode offen ist (F142 Teil 3) und dass der Name
    einer Methode des Interfaces allein offen ist (F142 Teil 4); ~167: der Fehler bei zwei Default-Methoden gilt nur,
    wenn auch keine Oberklasse die Methode deklariert;
  - `classes.html` *instanceof with a name* (~316–338): "A test with the name c where a variable c is already visible
    is an error" ist fest nur für lokale Variablen, lokale Konstanten, Parameter und Mustervariablen (Feld und globale
    Namen offen: F120 Teil 2, F94 Teil 2); es fehlt, dass nur `!`, `&&`, `||` und Klammern den Weg von `true` geben
    (kein Zweig des Bedingungsoperators, kein `==`), und die offene Frage F140 Teil 7 (Namen neben einer
    Mustervariable);
  - `classes.html` *Type patterns in switch* (~353–372): unter *Not fixed yet* fehlen F140 Teil 4 (Wege, wo Spec 8.8
    offen ist, auch für das Durchfallen), Teil 5 (Typmuster, das nie passen kann), Teil 6 (Warnung bei `when`) und
    Teil 7;
  - `threads.html` (~64–105): `threadlocker` ist auch in einem Interface und in einem Rumpf ein Fehler, nicht nur auf
    oberster Ebene (~81); unter *Not fixed yet* (~105) fehlen F141 Teil 11 bis 16 (nicht sichtbare Felder bei `this+`,
    weitere Einträge der Liste und Formen im Block, Sichtbarkeit, Vererbung und Namen benannter Sperren,
    `synchronized` vor einer Methode ohne Rumpf, Sperrliste vor einem Feld, Reihenfolge über diese Sperren);
  - `index.html` und `terms.js`: die Begriffe *pattern variable*, *default method*, *method lock* und *lock list*
    (Spec 0.2) fehlen.
- Antworten vom 02.12.2026 zu F119 Teil 5 und F123 Teil 2 (Spec 10.2, 10.3, 10.8; Nachtrag vor M0.13):
  - `classes.html` ~48 ("A class without a constructor gets an empty one without parameters, as in Java"): es fehlt,
    dass dieser leere Konstruktor die Sichtbarkeit der Klasse hat; es fehlen die Sichtbarkeit von Konstruktoren
    (`protected P()`, `export P()`, ohne Modifikator nur im Modul der Klasse), der Fehler bei `new` und `super(…)` mit
    einem Konstruktor, der dort nicht sichtbar ist (~40, ~107), und dass beim Überladen nur Konstruktoren und
    Methoden Kandidaten sind, die an der Stelle des Aufrufs sichtbar sind (F119 Teil 7 A, Spec 5.4 und 10.2);
  - `classes.html` ~130 und ~236 (Reihenfolge der Modifikatoren): es fehlt, welche Modifikatoren vor welchen
    Deklarationen stehen dürfen (vor einem Konstruktor nur `protected` und `export`) und welche Kombinationen Fehler
    sind (doppelt, zwei Sichtbarkeiten, zwei von `abstract`, `final`, `const`, `static` mit `override` oder
    `unsafe_static`); dass eine andere Reihenfolge offen ist (F123 Teil 1), fehlt ebenfalls;
  - `classes.html` ~329: `unsynced` vor einer anderen Deklaration als einer Klasse oder einem Interface und doppelt
    geschrieben ist jetzt ein Fehler; offen ist nur noch seine Stellung unter den Modifikatoren;
  - `modules.html` ~37–40 (Tabelle der Sichtbarkeit): Konstruktoren fehlen;
  - `threads.html` ~104–107 und ~188: `synchronized` oder `volatile` doppelt und vor einem Konstruktor ist ein Fehler;
    offen ist nur noch eine andere Reihenfolge (der Punkt "dass eine andere Reihenfolge und ein doppelter Modifikator
    offen sind" weiter oben gilt damit nur noch für die Reihenfolge).
- Antwort vom 02.12.2026 zu F119 Teil 7 mit Zusatz für Funktionen (Spec 5.4, 10.2): `variables.html` *Overloading*
  (~100–106) nennt als Kandidaten alle Funktionen mit passenden Parametern; es fehlt, dass nur Funktionen, Methoden
  und Konstruktoren zählen, die an der Stelle des Aufrufs sichtbar sind, und dass derselbe Aufruf im eigenen Modul eine
  andere Funktion wählen kann als in einem anderen Modul.
- Antwort vom 03.12.2026 zu F119 Teil 8 (Spec 13.3): `variables.html` ~167 nennt nicht, dass bei `&twice` nur die
  Funktionen zählen, die an der Stelle sichtbar sind, sowohl unter den Funktionen mit dem Namen als auch bei der
  Frage, ob die aufgerufene Funktion nicht überladen ist (und damit einen Zieltyp gibt).

---

## 6. Praktisches

- **Bauen und testen:** `./gradlew test`. Die Ergebnisse stehen in `build/test-results/test/*.xml`. Mit
  Abdeckungsprüfung: `./gradlew check`; das schlägt derzeit wegen der 90-%-Grenze erwartungsgemäß fehl
  (Abschnitt 5).
- **Code-Stil** (Entwurf 9):
  - 2 Leerzeichen Einrückung;
  - `if(` ohne Leerzeichen;
  - `else` auf neuer Zeile;
  - Javadoc deutsch.
- **Abhängigkeiten:** Es kommt keine neue Abhängigkeit hinzu (Entwurf 2, Anti-Ziele, und Entwurf 3). Die
  JUnit-Version aus `build.gradle` (`junit-bom:6.0.0`) bleibt.
- **Testdateien:**
  - Jede `.ipp`-Datei trägt `// stage: M<n>` und nennt im Kopfkommentar die Spec-Abschnitte, die sie prüft.
  - Eine Zeile `// expect-error`, `// expect-warning` bzw. `// expect-info` markiert die **nächste** Zeile (Test-README,
    *Markers*).
  - Wo eine Meldung steht, regelt Spec 20.1 (Test-README, *Where an error is reported*, verweist darauf).
  - Die Folgefehler-Regel des Parsers (nach einem Syntaxfehler ab dem auslösenden Token bis einschließlich zum
    nächsten `;` oder bis vor das nächste `}` überspringen) steht in Spec 20.2 und in der Test-README.
  - Programme unter `run/` prüfen den Exit-Code mit `// expect-exit: <n>`. Fehlt die Markierung, wird 0 erwartet.
    Die Standardausgabe prüfen sie mit `// expect-output: <text>` (Entwurf 7).
- **Lokaler Ledger:** Der Fortschritts-Ledger (`.superpowers/`, mit Aufgabenbeschreibungen, Prüfberichten und Diffs)
  ist git-ignoriert und nur auf dem Rechner seines Strangs vorhanden. Maßgeblich für andere sind `git log`, die
  Pull Requests und dieses Dokument. Jeder Strang darf einen eigenen Ledger unter `.superpowers/` führen.
