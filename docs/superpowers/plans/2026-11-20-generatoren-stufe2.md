# Generatoren Stufe 2 – Arbeitsplan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or
> superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** `ippgen java` erzeugt Java aus `.gen`-Beschreibungen; die vorhandenen Datentypen aus Entwurf 10 werden
umgestellt; AST-Werkzeuge (`sealed`, `astknoten`, `drucker`, `ippgen cases`) und die Adresse `@ gen` stehen bereit.

**Architecture:** Teilprojekt `generator/` (Stufe 1). Neue, voneinander getrennte Teile: eine Mustache-Teilmenge
ohne Wissen über Java, ein Leser der Beschreibungen, die Berechnung der Werte je Rahmen, der Befehl `java` mit
Schreiben/Prüfen/Übernehmen. Die Muster selbst stehen in `src/main/resources/generatorFiles/common/muster.gen`.

**Tech Stack:** Java 21, nur JDK (auch `javax.tools` in Tests), Gradle, JUnit aus `junit-bom:6.0.0`.

**Spec:** `docs/superpowers/specs/2026-11-20-generatoren-stufe2-design.md` (im Folgenden *E2*); baut auf
`docs/superpowers/specs/2026-11-19-generatoren-design.md` (*E1*). Abschnittsnummern unten beziehen sich auf E2.

## Global Constraints

- Keine neue Abhängigkeit (E2 Abschnitt 3, Weg A).
- Code-Stil: Compiler-Entwurf 9 (2 Leerzeichen, `if(`, `else` auf neuer Zeile, deutscher Javadoc), Ausnahme wie E1
  Abschnitt 3: Rückmeldungen deutsch nach E2 8.3.
- Exit-Codes 0/1/2 wie E1; Alles-oder-nichts beim Schreiben wie E1 4.5 (Temp-Datei + Umbenennen).
- Kopfzeile genau: `// ERZEUGT aus <datei> – nicht von Hand ändern.` (E2 8.1).
- Identität: jedes Original aus E2 10 = erzeugte Datei ohne Kopfzeile, ohne leere Zeilen verglichen, `\r\n` = `\n`.
- Die Optionen `--übernehme` und `--check` usw. sind wörtlich; `--uebernehme` wird zusätzlich angenommen
  (Windows-Konsolen geben Umlaute in Argumenten nicht immer richtig weiter).
- Prüfer-Unteragenten ändern nichts im Projekt (CLAUDE.md 2.3/2.4).

## Review Focus

1. Umlaute in Argumenten und Pfaden unter Windows (`--übernehme`, `muster körper`): Argument kommt verstümmelt an →
   `--uebernehme` muss gleich wirken; `.gen` wird immer als UTF-8 gelesen (Test in Task 4).
2. Eine Datei **ohne** Kopfzeile am Zielpfad wird nie überschrieben oder gelöscht, auch nicht als "verwaist"
   (Test in Task 4).
3. Zwei Deklarationen erzeugen denselben Typ, oder eine Deklaration heißt wie ein Typ aus `typen.gen` → `FEHL` mit
   beiden Zeilen, nichts geschrieben (Test in Task 2).
4. Von Hand geänderte erzeugte Datei → `--check` meldet `ABWEICHUNG <Pfad> Z. <n>` mit der richtigen Zeile, auch
   wenn die Datei `\r\n` hat (Test in Task 4).
5. `ippgen java` zweimal hintereinander → der zweite Lauf schreibt nichts und meldet nur die Schlusszeile
   (Test in Task 4).

---

### Task 1: Mustache-Teilmenge

**Files:** Create `generator/src/main/java/org/example/generator/Mustache.java`; Test `…/MustacheTest.java`

**Interfaces – Produces:**
- `final class Mustache` mit `static String render(String template, List<Object> contextStack, Function<String, String>
  partials)`.
  Kontextwerte sind `Map<String, Object>`, `List<?>`, `Boolean`, `String`, `Integer` oder `null`.
- `final class MustacheException extends RuntimeException` mit `int line()` (Zeile im Muster, ab 1).
- Kein Wissen über Java oder `.gen`; `körper`/`methoden` sind für Mustache gewöhnliche Partials.

- [ ] Tests (je ein `@Test`, Erwartung als Text): Variable ohne Maskierung (`{{x}}` mit `a<b&` → `a<b&`); Liste;
  Wahrheitswert wahr/falsch; `null` = nichts; Objekt als Kontext; `{{^x}}` bei leerer Liste und bei `null`;
  `{{.}}`; strenge Namen (`{{y}}` fehlt → `MustacheException` mit Zeile); Wert `null` vorhanden → kein Fehler;
  eigenständige Tag-Zeilen verschwinden samt Zeilenende; `{{> p}}` eingerückt mit 4 Leerzeichen rückt jede Zeile
  von `p` um 4 ein; `{{=<% %>=}}` danach `<%x%>`; `{{! c}}`, `{{a.b}}`, `{{{x}}}` → Fehler.
- [ ] Tests laufen rot; `Mustache` umsetzen nach E2 6.1; Tests grün:
  `./gradlew :generator:test --tests '*MustacheTest'`.
- [ ] Commit `Generator: Mustache subset for stage 2`.

### Task 2: Leser der Beschreibungen

**Files:** Create `GenReader.java`, `GenModel.java` (Records der Deklarationen); Test `GenReaderTest.java`

**Interfaces – Produces:**
- `GenModel.Project read(Path generatorFiles)` in `GenReader`: liest alle `*.gen` außer `index.gen`, löst `use`,
  `satz`, `vorlage` auf, prüft Typnamen (E2 5.5).
- `record GenModel.Project(List<Decl> decls, Map<String, Muster> muster, Map<String, String> typen, String wurzel)`;
  `sealed interface Decl` mit `KlasseDecl`, `EnumDecl`, `SealedDecl`, `RecordDecl`, `DruckerDecl`; jede kennt
  `datei`, `zeile`, `paket`, `name`. Felder: `record Feld(String name, String typ, boolean liste, boolean optional,
  String standard, Integer min, Integer max, String doc)`.
- `final class GenException extends Exception` mit `List<String> fehler()` im Format `FEHL  <datei>:<zeile>  <Grund>`.

- [ ] Tests: jede Zeilenart aus E2 5.2–5.4 (eine Beschreibung je Test als Text in eine Temp-Ordner-Datei);
  Javadoc-Regel V9 (`= "x" "doc"`, Recherche-Titel); wörtliche Blöcke ziehen die Einrückung der öffnenden Zeile ab,
  leere Zeilen und `#` zählen dort als Inhalt; Fehler mit Zeile: Tabulator, unbekannter Typ, `doc` + `"…"`
  gemischt, `"…"` + `doc` an einer Konstante, `use` doppelt und im Kreis, Vorlage in Vorlage, doppelter Typname
  (Review Focus 3), `paket` fehlt.
- [ ] Umsetzen nach E2 5; Tests grün; Commit `Generator: reader for .gen descriptions`.

### Task 3: Werte, Rahmen, Muster für `klasse` und `enum`

**Files:** Create `Values.java`, `JavaGenerator.java`; Create `src/main/resources/generatorFiles/common/muster.gen`
(Rahmen `klasse`, `klasse-innen`, `enum`, `enum-innen`; Muster `wert`, `with`, `builder`) und
`common/typen.gen`; Test `JavaGeneratorTest.java` mit Paaren in `generator/src/test/resources/stufe2/`.

**Interfaces:**
- Consumes: Task 1 `Mustache.render`, Task 2 `GenModel`.
- Produces: `JavaGenerator.Result JavaGenerator.generate(GenModel.Project project)` mit `record Result(Map<Path, String>
  dateien, List<String> warnungen)`; `dateien`: relativer Pfad
  (`src/main/java/…/X.java`) → Text **mit** Kopfzeile, Zeilenende `\n`.

- [ ] Tests mit erwarteten Dateien: Record Kurzform (einzeiliger Javadoc, `javadocEinzeilig`), Kurzform mit
  `recherche` und `@param`, `form einzeilig|umbruch|untereinander`, `doc`, `doc einzeilig`, `methode` (zwei
  Blöcke, ein Block mit zwei Methoden), verschachteltes `enum` (Einrückung), Enum mit `"…"` und mit `doc` je
  Konstante, Muster `wert with builder` (das Beispiel `CompilerOptions` aus der Analyse mit `prüfe 0..2`,
  `prüfe 1..`, Enum-Standardwert `Emit.EXE`), Importe sortiert ohne `java.lang` und eigenes Paket, Maskierung
  nach 7.3, `WARN` bei Javadoc-Zeile über 120.
- [ ] Werte nach E2 7.1–7.3 berechnen; Muster schreiben, bis alle Paare gleich sind; Commit
  `Generator: values and templates for klasse and enum`.

### Task 4: Befehl `ippgen java`

**Files:** Create `JavaCommand.java`; Modify `Main.java` (Befehl `java`, Optionen `--root`, `--check`,
`--dry-run`, `--übernehme`/`--uebernehme`); Test `JavaCommandTest.java`

**Interfaces – Produces:** `int JavaCommand.run(Path root, boolean check, boolean dryRun, boolean uebernehme,
PrintStream out)`.

- [ ] Tests: neue Datei → `neu`; geänderte → `geändert`; unveränderte erscheint nicht (Review Focus 5); verwaiste
  mit Kopfzeile → `gelöscht`; Datei ohne Kopfzeile wird nie überschrieben oder gelöscht (Review Focus 2);
  `--übernehme` mit Original, das nur in leeren Zeilen abweicht → `übernommen`; mit abweichender Zeile →
  `ABWEICHUNG <Pfad> Z. <n>`, nichts geschrieben; `--check` mit von Hand geänderter `\r\n`-Datei (Review Focus 4);
  vorhandene `\r\n`-Datei behält `\r\n`; `index.gen` nach E2 4; Fehler in einer Beschreibung → nichts geschrieben,
  Exit 1; `--uebernehme` wirkt wie `--übernehme` (Review Focus 1); Schlusszeilen nach 8.3.
- [ ] Umsetzen nach E2 8; `./gradlew :generator:test` grün; Commit `Generator: command java`.

### Task 5: Originale umstellen und dauerhaft prüfen

**Files:** Create die Beschreibungen aus E2 10 (`common/common.gen`, `driver/driver.gen`, `frontend/ipp/ipp.gen`,
`frontend/ipp/ast/program.gen`, `backend/backend.gen`, `ir/ir.gen`, `object/object.gen`), Einträge in
`common/typen.gen`; Modify die 14 Originale (nur durch `ippgen java --übernehme`); Create
`generator/src/test/java/…/GeneratedFilesTest.java`; Modify `generator/build.gradle` (System-Property
`ippgen.root` = Wurzel des Repositorys für den Test).

- [ ] `./gradlew :generator:installDist`, dann `ippgen java --root . --dry-run --übernehme` bis keine
  `ABWEICHUNG` mehr kommt (Muster aus Task 3 nach Bedarf ergänzen, nie die Originale von Hand ändern).
- [ ] `ippgen java --root . --übernehme`; `git diff --stat` zeigt je Original nur Kopfzeile (bei `FileSource`
  dazu Leerzeilen, Entscheidung 5).
- [ ] `GeneratedFilesTest`: `JavaCommand.run(root, check=true, …)` liefert 0.
- [ ] `./gradlew test` (Compiler und Generator) grün; Commit `Generator: convert data types to .gen`.

### Task 6: AST – `sealed`, `astknoten`, `drucker`

**Files:** Modify `Values.java`, `JavaGenerator.java`, `muster.gen` (Rahmen `sealed`, `record`, `drucker`; Muster
`astknoten`); Create `src/main/java/org/example/compiler/frontend/AstNodes.java` mit
`static List<AstNode> children(Object... parts)` und Test
`src/test/java/org/example/compiler/frontend/AstNodesTest.java`
(Abdeckung 90 % gilt im Hauptprojekt); Test `AstGeneratorTest.java` mit `generator/src/test/resources/ast/`.

- [ ] Tests: 5 Knoten (`Binary`, `Unary`, `Call` mit Liste, `If` mit `?`, verschachteltes `sealed Literal`),
  erwartete Dateien; `kinder` nach 7.4; Printer-Ausgabe für
  `(Binary ADD (Name "a") (Binary MUL (Name "b") (Name "c")))`
  über kompilierte Klassen (`javax.tools`, Stubs für `AstNode`, `AstNodes`, `SourceSpan`, Enum `BinaryOperator`);
  `AstNodesTest`: Knoten, Liste ausgerollt, `null` übersprungen.
- [ ] Umsetzen nach E2 5.4, 7.4, 9.1; Tests grün; Commit `Generator: sealed AST records, children and printer`.

### Task 7: `ippgen cases` und Adresse `@ gen`

**Files:** Create `CasesCommand.java`; Modify `Main.java`, `Address.java`/`Regions.java` (Adresse `@ gen`);
Tests `CasesCommandTest.java`, Ergänzung in `AddressTest`/`EditCommandTest`.

- [ ] Tests `cases` nach E2 9.2: fehlende Fälle eingefügt in Reihenfolge der Beschreibung, mit Einrückung der
  Marke; vorhandene `case X x` und `case X(var a)` erkannt; zwei Marken in einer Datei; Rückmeldung
  `ok  <Datei>  <k> Fälle ergänzt`.
- [ ] Tests `@ gen` nach E2 11.6: Deklaration oben, Record in `sealed` (`<Interface>.<Record>`), `muster … ende`,
  kein/mehrere Treffer → `FEHL`.
- [ ] Umsetzen; `./gradlew test` grün; Commit `Generator: cases command and @ gen address`.

### Task 8: Regeln und Anbindung

**Files:** Modify `CLAUDE.md` Abschnitt 2.4 (E2 11.5). Außerhalb des Repositorys (Controller, nicht Implementer):
`m0check.py` (E2 11.2), DevTools-Modul `ippgen` (11.4), Regel-Auszug und Skill (11.1).

- [ ] CLAUDE.md-Satz; ein frischer Leser prüft ihn (Regel "unmissverständliche Texte"); Commit
  `CLAUDE.md: generated Java files`.
