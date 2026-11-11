# Arbeitsplan – Referenz-Compiler für i++

Stand: 02.11.2026 · Branch: `ipp-reference`

> **Art dieses Dokuments:** Arbeitsdokument im Sinn von Entwurf 3.2, Regel 9. Es legt **kein Sprachverhalten**
> fest. Verbindlich für die Sprache ist allein `src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md`
> (*die Spec*), für den Ablauf der Entwurf `docs/superpowers/specs/2026-10-28-ipp-reference-compiler-design.md`
> (*der Entwurf*). Widerspricht dieser Plan dem Entwurf, gilt der Entwurf.
>
> **Für agentische Ausführende:** PFLICHT-SKILL: superpowers:subagent-driven-development (empfohlen) oder
> superpowers:executing-plans, Aufgabe für Aufgabe. Schritte haben Checkboxen (`- [ ]`).
>
> **Schreibweise:** wie im Entwurf (Kopf, *Klarstellung zur Schreibweise*). *Entwurf 5* meint Abschnitt 5 des
> Entwurfs, *Spec 12.3* Abschnitt 12.3 der Spec, *F54* die Frage 54 im Fragen-Dokument
> `docs/superpowers/specs/2026-10-28-open-questions.md`. In Tabellen steht `\|` für das Zeichen `|`.

**Ziel:** den Referenz-Compiler nach dem Entwurf in den Etappen M0 bis M12 bauen; dieser Stand plant M0 im
Einzelnen (Antworten in Spec, Tests, Leitfaden und `IppTokenKind`, Etappen im Testgerüst).

**Vorgehen:** M0 ändert vor allem Texte. Code ändern nur M0.1 (Testgerüst) und M0.4 (Token-Arten, erst nachdem M0.3 die Tokens in die Spec geschrieben hat). Die Aufgaben laufen in der Reihenfolge ihrer Nummern. Ab M1 wird
Etappe für Etappe gebaut, jede mit eigenem Abschnitt in Teil 3.

**Technik:** Java 21, Gradle, JUnit Jupiter; Spec und Leitfaden englisch, Arbeitsdokumente deutsch.

Dieser Plan enthält, was der Entwurf dem Arbeitsplan zuweist: Fortschritt und aktuelle Etappe (Teil 1), die
Listen aus Entwurf 2, 3.1, 3.2, 6.5, 6.9 und 8 (Teil 2) und die Aufgaben der Etappen (Teil 3). Die Aufgaben von
M1 bis M12 schreibt der Bauende zu Beginn der jeweiligen Etappe als eigenen Abschnitt in Teil 3, nach denselben
Regeln wie M0.

---

## Teil 1 – Stand

| Was | Stand |
|---|---|
| Aktuelle Etappe | M0, nicht begonnen |
| Datei der aktuellen Etappe | `src/test/resources/ipp/current-stage.txt` (eine Zeile, z.B. `M0`; entsteht in Aufgabe M0.1). Sie ist die Datei aus Entwurf 5, *Etappe einer Testdatei*. |
| Fertige Etappen | keine |
| Letzter Push | `491eada` (nur Texte) |
| Prüfung dieses Plans | Drei Runden nach Entwurf 3.2 am 02.11.2026. Die zehn Funde der Runde 3 sind eingearbeitet, aber nicht mehr geprüft. Die Prüfung ist damit *abgeschlossen*, aber nicht *ohne offene Funde*; die nächste Runde läuft mit Aufgabe M0.13, Schritt 4. |

**Fortschritt M0:** Jede Aufgabe aus Teil 3 wird hier mit Datum und Commit abgehakt.

- [ ] M0.1 – M0.13 (Einträge folgen beim Abarbeiten)

---

## Teil 2 – Listen

### 2.1 Offene Lücken (Entwurf 3.1, Punkt 1)

Eine neue Lücke bekommt im Fragen-Dokument die nächste freie Nummer (F72, F73 …) mit Optionen und
Empfehlung und hier eine Zeile: Nummer, Etappe, betroffene Spec-Abschnitte, was bis zur Antwort nicht gebaut
bzw. nicht in die Spec geschrieben wird. Vorgelegt wird nach K4 A gesammelt am Ende der Etappe, sofort nur bei
einer Lücke, die die ganze Etappe aufhält.

| Frage | Etappe | Spec | zurückgehalten bis zur Antwort |
|---|---|---|---|
| F72 | M0 | – (Entwurf 5) | Etappe der 10 Dateien mit `chr` (vorläufig M12) und der Datei `invalid/analyzer/str_index.ipp` aus M0.7 (vorläufig M12, bei jeder Antwort M5); Teil 2 vorläufig A — bei Antwort B wird `invalid/preprocessor/unterminated_switch.ipp` M4 |
| F74 | M0 | 0 (Begriff *program*), 12.1 | der Satz, welche Module zu einem Programm gehören; das Lesen von `.ipp`-Dateien im Quellordner, die kein Modul importiert (`ModuleLoader`, M5 und M7) |
| F84 | M0 | 16.1 (mit 2.1) | der Satz in Spec 16.1, welche Zeichen vor dem Namen einer Direktive stehen dürfen (nur, ob Tabs erlaubt sind; Leerzeichen und Kommentare sind geregelt); ein Test mit Tab vor `#` (M2) |
| F85 | M0 | 4.1 | welche Casts außer denen zwischen Ganzzahl- und Gleitkommatypen, dem Downcast (Spec 10.7) und dem Cast in einen Funktionszeigertyp (Spec 13.3) erlaubt sind (gleicher Typ, Oberklasse, `chr`, `bool`), und der Wert eines Casts zwischen Zahltypen, wenn `T` den Wert von `x` nicht genau darstellen kann; Casts im Analyzer und Backend (M4) nur für die festgelegten Fälle; `valid/types_and_casts.ipp` (`cast<u8>(k)`, `cast<i32>(k)` mit `chr k`) hängt an Teil 1 und wird bei einer Antwort ohne `chr`-Casts geändert |
| F86 | M0 | 3, 4.3 | das Ergebnis von Ganzzahl-`/` und -`%`, wenn die Division nicht aufgeht; ob der Compiler mehrere Gleitkomma-Operationen mit einer Rundung oder genauer als im Typ berechnen darf (FMA); die zugehörigen `run/`-Tests (M4) und die Optimierungen in M12 |
| F87 | M0 | 4.1, 4.3 | `<`, `<=`, `>`, `>=` auf `chr` und `bool` (Analyzer M4); `==` und `!=` zwischen zwei verschiedenen Klassen- oder Interface-Typen (Analyzer M6) |
| F88 | M0 | 4.2 | Typ und Bereichsprüfung eines Ganzzahl- oder Zeichen-Literals, dessen anderer Operand auch ein Literal ist, das in Klammern steht, das der Ausdruck eines Casts ist, das linker Operand von `<<`, `>>`, `<<<`, `>>>` oder Operand von `~` ist, oder das als Schiebeweite oder Index außerhalb von `i32` liegt (Analyzer M4) |
| F89 | M0 | 4.4 | Typ von `c ? a : b`, wenn beide Zweige Klassen- oder Interface-Typen haben: Teil 1 Unterklasse und Oberklasse bzw. Klasse und eines ihrer Interfaces, Teil 2 zwei andere verschiedene Typen wie Geschwisterklassen (Analyzer M6) |
| F90 | M0 | 4.4 | zusammengelegt mit F89 (Teil 2); nichts eigenes zurückgehalten |
| F91 | M0 | 4.2, 4.4 | `c ? a : b` mit einem Ganzzahl- oder Zeichen-Literal als Zweig, wenn der andere Zweig auch ein solches Literal ist oder einen Ganzzahltyp hat (Analyzer M4) |
| F92 | M0 | 4.4 | `c ? a : b` mit `null` neben einem Zeiger oder Funktionszeiger, und mit zwei Zweigen `null` (Analyzer M5 und M9) |
| F93 | M0 | 5.1 | der Wert einer lokalen Variable ohne Startwert vom Typ einer Ganzzahl, eines Gleitkommatyps, `chr`, `bool` oder eines Funktionszeigers, bevor ihr etwas zugewiesen wird (Analyzer und Backend M4; Zeiger und Verweise: `null`, festgelegt); kein Test dazu; Teil 2 nach F94 Teil 3 verschoben |
| F94 | M0 | 5.1 | ob eine lokale Variable, Konstante oder ein Parameter den Namen einer gültigen lokalen Variable, Konstante oder eines Parameters, einer globalen Konstante oder einer Funktion des Moduls haben darf, und ob der Name im eigenen Startwert stehen darf (Teil 3, früher F93 Teil 2) (Analyzer M4); kein Test dazu |
| F95 | M0 | 5.2, 8.4, 8.6, 8.7, 8.8, 9.4 | Teil 1: welche Pfade bei einer Schleife zählen, deren Bedingung nie `false` ist (`while (true)`, `for (;;)`), für die Regel, dass das Ende eines Rumpfs mit Rückgabetyp nicht erreichbar ist (Analyzer M4); Teil 2: welche Wege Spec 8.4 (bekannte Länge), 8.6 (Warnung nach `delete`), 8.7 (Fehler "null on every path") und 9.4 (Warnung 2) zählen, wenn eine Bedingung, die Wege einschränken kann (Spec 8.8: fester Wert wie `if (false)`, `while (true)`, `for (;;)`, `while (1 == 1)`, oder ohne Variablen, Parameter, Aufrufe wie `PRIMES[0] == 2`), auf dem Weg liegt: (a) Bedingungen mit festem Wert, (b) die anderen, (c) linker Operand von `&&`, `\|\|` und Bedingung von `c ? a : b`, (d) Stellen, die kein Weg erreicht (Analyzer M5); kein Test dazu (unter `invalid/` steht keine solche Bedingung) |
| F96 | M0 | 5.4, 13.3 | `null` als Argument, wenn mehrere Funktionen den Namen haben (Analyzer M5); ob eine Klasse in Schritt 5 wie eine Unterklasse ihres Interfaces zählt (Analyzer M6); ob das Argument einer nicht überladenen Methode, eines Konstruktors oder eines Aufrufs über einen Funktionszeiger `&f` einen Zieltyp gibt (Analyzer M9); wann eine generische Kandidatin außer bei gleichen Parametertypen gegen eine nicht generische verliert (Teil 4, Analyzer M8); keine Tests dazu |
| F97 | M0 | 7.3 | Reihenfolge der Auswertung von Operanden, Argumenten und den Seiten einer Zuweisung; ob die linke Seite einer Verbundzuweisung einmal ausgewertet wird (IR und Backend M4; `run/`-Tests dazu) |
| F98 | M0 | 6 | Ausdrücke außer Aufrufen als Anweisung, ein Block und `;` als Anweisung, ein Aufruf und Listen in den Teilen eines `for`-Kopfs, `++` und `--` auf Gleitkommatypen (Parser und Analyzer M4); keine Tests dazu. Teil 5 bittet nur um Bestätigung der Regel "leere Bedingung zählt als `true`", die schon in Spec 6 steht und gebaut wird |
| F99 | M0 | 7.1 | ob `&`, `\|`, `^`, `<<`, `>>`, `<<<`, `>>>` ohne Klammern Bedingung oder Zweig von `c ? a : b` sein dürfen (Parser M4); kein Test dazu |
| F100 | M0 | 6, 9.1 | welche Ausdrücke links von `=`, einer Verbundzuweisung und als Operand von `++`/`--` stehen dürfen, auch in Klammern (festgelegt: Konstante, Array mit eigenem Speicher, `.length` und `s[i]` eines `str` nein; lokale Variable, Parameter, Referenzparameter, Feld (auch über `.` und `->`), eine an einen `with`-Block übergebene Variable, `@p`, `p[i]` und ein Array-Element `a[i]` ja, außer bei einem konstanten Array mit eigenem Speicher – Spec 6, 8.1, 8.4, 8.5, 9.2, 11.2, 13.1; F21 A); ob der Operand von Präfix-`&` eine Konstante oder `@p` sein darf (Parser und Analyzer M4, M5); kein Test dazu |
| F101 | M0 | 5.1 | ob ein Zyklus zwischen globalen Konstanten ein Fehler ist und auf welcher Zeile er gemeldet wird (Analyzer M4); kein Test dazu |
| F103 | M0 | 6.3 | ob `return y;` den Wert `y` vor oder nach den ausstehenden aufgeschobenen Anweisungen berechnet (damit auch, ob ein `defer` Rückgabewert und Exit-Code ändern kann); `defer` zusammen mit `return y;` in IR und Backend (M5); kein Test dazu |
| F104 | M0 | 6.1, 6.3 | `goto` aus einer aufgeschobenen Anweisung heraus, in sie hinein, aus einem Block mit ausstehenden aufgeschobenen Anweisungen und über ein `defer` vorwärts oder zurück (Analyzer, IR M5); keine Tests dazu |
| F105 | M0 | 6.3 | Deklaration, Anweisung mit Label und weiteres `defer` direkt hinter `defer` ohne Block (Parser, Analyzer M5); kein Test dazu |
| F106 | M0 | 6.3, 14.3 | ob die aufgeschobenen Anweisungen eines `synchronized`-Blocks vor oder nach dem Freigeben der Sperren laufen (M11); kein Test dazu |
| F107 | M0 | 6.3 | ausstehende aufgeschobene Anweisungen, wenn eine `import_from`-Funktion den Prozess beendet (M10) und wenn `main` verlassen wird, während ein anderer Thread welche hat (M11); kein Test dazu |
| F108 | M0 | 8.1, 8.3, 5.1 | Länge `N` als Ausdruck (auch mit Cast; ebenso *fixed at compile time* in Spec 8.4) und ihr Typ; leere Array-Literale (`{}`, `u8""` und leerer `u8`-Textblock, je als Startwert-Literal und nach `new`, `new T[] {}`); lokale Konstante als Array mit eigenem Speicher; Muster als Startwert einer globalen Konstante; Startwert von `T[N]`, der kein Startwert-Literal ist; `T[N]` als Elementtyp, in einem Zeigertyp oder in einem Cast (Parser und Analyzer M5); keine Tests dazu |
| F109 | M0 | 8.1, 9.1, 13.1 | `&s` und `s` als Argument für `&T[]` bei einem Array `s` mit eigenem Speicher; andere Benutzungen als ein Zugriff (z.B. Kopieren und Vergleichen) eines Verweises auf ein nicht mehr bestehendes Array mit eigenem Speicher; Schreiben in ein konstantes Array mit eigenem Speicher über einen Verweis, über `&(PRIMES[0])` oder über einen Referenzparameter; Warnung "Kopie zurückgegeben", wenn die Variable dazwischen einen anderen Wert bekommt (Analyzer M5, M9); `valid/pointers.ipp` (`pointerToArray`: `&numbers`) und das Beispiel *Pointer to an array* in `pointers.html` hängen an Teil 1 |
| F110 | M0 | 8.4 | ob die Länge bei einem Feld mit eigenem Speicher bekannt ist (`this.buf[5]` mit `i32[3] buf;`) (Analyzer M6); kein Test dazu |
| F111 | M0 | 8.4, 8.5, 8.6, 8.7 | ob `.length` ein Zugriff ist (Fehler bei einer Variable, die auf jedem Weg `null` ist; undefiniert bei `null` und nach `delete`); ob die Warnung nach `delete` bei jeder Benutzung der Kopie kommt (Teil 2); ob ein Wert, den `y` zwischen Kopie und Benutzung oder `x` zwischen Kopie und `delete x;` anders als durch `y = …;` bzw. `x = …;` bekommt (Argument für einen Referenzparameter, Zuweisung über einen Zeiger, `delete y;`, erneut laufende Deklaration, Aufruf bei einem Referenzparameter oder wenn `&v` in der Funktion steht, Zuweisung durch einen anderen Thread), wie eine solche Zuweisung zählt (Teil 5); ob und wann die Warnung gilt, wenn `y` den Wert eines Felds oder Array-Elements bekommt oder ein `with`-Block mit `y` oder der kopierten Variable auf dem Weg liegt, und wann zwei Ausdrücke dasselbe `x` bzw. `y` betreffen (Teil 6); Teil 3 und Teil 4 sind beantwortet (09.11.2026: Teil 3 (a) A, (b) i, Teil 4 A) und stehen in Spec 8.6 (Analyzer M5); `invalid/analyzer/array_warnings.ipp:34`, `:43`, `:53`, `:67`, `:76` (Warnung) und die Funktionen `noWarningAfterReassignment`, `noWarningWithoutOrder`, `noWarningAfterAssignmentToX` (keine Warnung) benutzen nur `y[0]` (zählt in jeder Option von Teil 1 und 2) und nichts, wovon Teil 5, Teil 6, F95 Teil 2 oder F116 handeln (kein `ref`, kein `&`, kein Zeiger, kein `delete y;`, keine Schleife, kein Referenzparameter, kein Aufruf, kein Feld, kein Array-Element als Kopie, kein `with`, keine Bedingung, die Wege einschränken kann; keine Variable ist nach Spec 8.8 exposed) |
| F112 | M0 | 8.5 | Typ des Index in `s[i]`; ob verschieden geschriebene `str`-Literale mit gleichem Wert dieselbe Adresse haben (Analyzer und Backend M5); `valid/arrays.ipp` (`strIndex`: `s[0]`) und `invalid/analyzer/str_index.ipp` hängen an Teil 1 (bei Option B ist der Index `0` vom Typ `i32` ein Fehler) |
| F113 | M0 | 9.2, 9.4 | Zeiger außerhalb ihres Arrays oder ihrer Variable; wann ein Zeiger für die Warnungen 3 bis 5 als Zeiger auf eine einzelne Variable, ein bestimmtes Element oder eine lokale Variable zählt; Umfang der Warnung "möglicherweise `null`", auch für Nicht-Zugriffe auf eine Variable, die auf jedem Weg `null` ist, und für einen Zugriff, vor dem ein Vergleich mit `null` steht (im Quelltext oder auf einem Weg) und der nicht im Block von `if (p != null)` liegt (Teil 3 (d)) (Analyzer M5); `invalid/analyzer/pointer_warnings.ipp:35`, `:37`, `:45`, `:47` hängen an Teil 2 (bei Option B ohne Warnung) |
| F114 | M0 | 8.7, 9.3 | ob der Fehler "auf jedem Weg `null`" auch für einen Zugriff im Block einer Prüfung wie `if (p != null)` gilt (Analyzer M5); kein Test dazu; das Beispiel in Spec 9.3 benutzt deshalb eine Variable, die nur auf manchen Wegen `null` ist |
| F115 | M0 | 8.4 | ob die Länge bekannt ist, wenn nicht jeder Weg durch dieselbe Zuweisung `new T[N]` geht (verschiedene Zuweisungen, oder ein Weg ohne eine solche Zuweisung) (Analyzer M5); kein Test dazu |
| F116 | M0 | 8.4, 8.6, 8.7, 8.8, 9.4 | Teil 1: was Spec 8.4, 8.7 und 9.4 für eine nach Spec 8.8 *exposed* Variable geben (Referenzparameter, `&v` irgendwo in der Funktion, Argument für einen Referenzparameter, an einen `with`-Block übergeben): ob ein Aufruf, eine Zuweisung über einen Zeiger, ein `as`-Name oder ein anderer Thread als Zuweisung zählt; Teil 2: ob `delete`, Kopie oder Benutzung in einer aufgerufenen Funktion für Spec 8.6 zählen (Analyzer M5, M11); die Testdateien `invalid/analyzer/null_access.ipp`, `array_index.ipp`, `pointer_warnings.ipp` und `array_warnings.ipp` enthalten keine exposed Variable, deren Ergebnis geprüft wird (`&x` in `pointer_warnings.ipp` betrifft `x`, nicht den geprüften Zeiger) |

### 2.2 Verworfene Prüfer-Meldungen (Entwurf 3.1, Punkt 4 und 3.2, Prüfung Punkt 2)

| Datum | Etappe | Datei und Stelle | Meldung | Grund für das Verwerfen |
|---|---|---|---|---|
| 04.11.2026 | M0 | Spec 2.1, Gegenbeispiel zum nicht geschlossenen Block-Kommentar (Prosa nach dem Code-Block) | Das Gegenbeispiel steht als Prosa, nicht im Code-Block mit `// error: …` (Entwurf 3.2, Regel 7). | Ein `// error: …` hinter einem nicht geschlossenen `/*` gehörte selbst zum Kommentar; im Code-Block wäre die Markierung also Teil des Fehlers, den sie erklären soll. Die Prosa nennt den Fehler und seinen Grund vollständig. |
| 02.11.2026 | vor M0 | Entwurf 5, *Etappe eines Java-Tests* | Es fehlt, welche `@Stage` gilt, wenn Klasse und Methode eine tragen. | Das ist eine Einzelheit des Testgerüsts, die nach außen nichts ändert (Entwurf, Kopf: "Frei ist … jede Einzelheit, die dieses Dokument nicht festlegt"). Aufgabe M0.1 legt sie fest: Der Test ist deaktiviert, wenn eine der beiden Annotationen später ist als die aktuelle Etappe. |

### 2.3 Geänderte Interfaces (Entwurf 2, K1 A)

| Datum | Interface | Änderung | Begründung (steht auch im Javadoc) |
|---|---|---|---|

### 2.4 Zuordnung Spec-Abschnitt → Tests (Entwurf 3.1, Punkt 2)

Eine Zeile pro Regel. *Regel* ist im Sinn von Entwurf 3.1, Punkt 2 gemeint. Spalte *einhaltend* nennt eine Datei
unter `valid/`, `programs/valid/` oder `run/`, Spalte *verletzend* eine Datei mit Zeilennummer einer markierten
Zeile. *entfällt (Laufzeit)* bzw. *entfällt (undefiniert)* steht dort, wo Entwurf 3.2, Regel 7 keinen
verletzenden Test verlangt, *entfällt (unspecified)* bei Regeln mit *is unspecified*. Die Liste entsteht in M0
(jede Aufgabe M0.2, M0.3 und M0.5 – M0.12 trägt ihre Zeilen ein) und wird in jeder Etappe ergänzt.

| Spec | Regel (Kurzform) | einhaltend | verletzend |
|---|---|---|---|
| 0.2 *runtime error* | Ein Laufzeitfehler schreibt eine Meldung auf die Fehlerausgabe und beendet das ganze Programm mit Exit-Code 70 | – (kommt mit dem `run/`-Test zu Fall 1 aus M0.8) | entfällt (Laufzeit) |
| 0.2 *runtime error*, Fall 1 (mit 10.6) | Zyklus bei der Initialisierung von `static`-Feldern zur Laufzeit → Laufzeitfehler | – (M0.8, Spec 10.6) | entfällt (Laufzeit) |
| 0.2 *runtime error*, Fall 2 | zu wenig Speicher für `new` → Laufzeitfehler | – (M5: `run/`-Test mit `new u8[n]` und `n` = 2^62 als `i64`, erwartet Exit-Code 70; Spec 8.2) | entfällt (Laufzeit) |
| 0.2 *runtime error*, Fall 3 | ein Thread kann nicht gestartet werden → Laufzeitfehler | – (kein Test bekannt, der das sicher auslöst; Prüfung in M0.13, Schritt 3) | entfällt (Laufzeit) |
| 0.2 *runtime error*, Fall 4 | ein Schreibvorgang, den eine eingebaute Funktion (Spec 17, z.B. `print`) oder eine Funktion der Standardbibliothek ausführt, schlägt fehl (Standardausgabe, Fehlerausgabe und, falls die Standardbibliothek Dateien schreibt, Dateien; F75 Teil 1 A) → Laufzeitfehler | – (kein Test bekannt, der das sicher auslöst; Prüfung in M0.13, Schritt 3) | entfällt (Laufzeit) |
| 0.2 *runtime error*, Fall 5 | der Stack eines Threads reicht nicht (F73 A) → Laufzeitfehler | – (M0.11: `run/`-Test mit einer Funktion, die sich ohne Ende selbst aufruft und ihr Ergebnis benutzt) | entfällt (Laufzeit) |
| 0.1 und 0.2 *runtime error* | das Schreiben der Meldung eines Laufzeitfehlers schlägt fehl → Exit-Code 70 ohne Meldung (F75 Teil 2 A) | – (kein Test bekannt, der das sicher auslöst; Prüfung in M0.13, Schritt 3) | entfällt (Laufzeit) |
| 0.1 *is not fixed yet* | ein Satz "… is not fixed yet" nennt eine offene Frage; ein Programm kann sich dort auf kein Verhalten verlassen | entfällt (die Formulierung legt kein Verhalten fest) | entfällt (die Formulierung legt kein Verhalten fest) |
| 0.2 *runtime error*, 2. Klarstellung (mit 10.6) | Startwert liest nur über Aufrufe von Methoden der eigenen Klasse ein eigenes, noch nicht berechnetes `static`-Feld → kein Laufzeitfehler | – (M0.8, Spec 10.6) | entfällt (Laufzeit) |
| 0.2 *runtime error*, 3. Klarstellung (mit 15) | ein Modul außerhalb der Standardbibliothek ruft eine mit `import_from` gebundene Funktion auf (auch eine, die ein Modul der Standardbibliothek bindet und mit `export` weitergibt), und deren Schreibvorgang schlägt fehl → kein Laufzeitfehler, das Programm bekommt den Rückgabewert (F75 Teil 3 A, F76 A) | – (M0.12: `run/`-Test, der `WriteFile` mit einem ungültigen Handle aufruft) | entfällt (Laufzeit) |
| 1 | ein Modul ist eine Datei mit der Endung `.ipp`; sie muss gültiges UTF-8 sein, sonst Fehler (F78 Teil 1 A) | jede Datei unter `valid/` | – (eine `.ipp`-Datei mit ungültigem UTF-8 kann das Testgerüst nicht lesen, `FileSource.read` und `Stages` lesen sie vorher; Java-Test im Lexer in M1) |
| 1 | ein BOM (EF BB BF) am Dateianfang wird überlesen; U+FEFF an anderer Stelle außerhalb von Kommentaren und Literalen ist ein Fehler (F78 Teil 2 A) | – (eine `.ipp`-Datei mit BOM scheitert heute an `Stages.ofFile`, weil die erste Zeile dann nicht mit `//` beginnt; Java-Test im Lexer in M1) | `invalid/lexer/illegal_characters.ipp:25` |
| 1 | Zeilenumbruch ist U+000A, U+000D U+000A (ein Umbruch) oder U+000D allein, alle mit derselben Bedeutung | jede Datei unter `valid/` (im Repository U+000A, im Windows-Checkout U+000D U+000A); U+000D allein: – (eine `.ipp`-Datei damit setzt git um; Java-Test im Lexer in M1) | `invalid/lexer/illegal_characters.ipp:22` (U+2028 ist kein Zeilenumbruch) |
| 1 | ein Zeilenumbruch im Wert eines Textblocks ist U+000A | `valid/text_blocks.ipp`; Wert: – (`run/`-Test, sobald `str` ausgegeben werden kann, M5) | entfällt (Laufzeit) |
| 2 | längste Übereinstimmung: an jeder Stelle das längste Token (F77 Teil 1 A) | `valid/operator_tokens.ipp` (`>>=` als `>`, `>=`), `valid/identifiers.ipp` (`iffy`, `classic`-artige Namen) | `invalid/parser/whitespace_and_comments.ipp:9` (`+ =` ist nicht `+=`); `invalid/lexer/number_literals.ipp:47` (`2fast` ist ein Literal und ein Fehler, kein Literal mit folgendem Namen) |
| 2 | ein Zeichen außerhalb von Kommentaren und Literalen, das weder Leerraum noch Teil eines Tokens ist, ist ein Fehler; `\` nur in Literalen und am Ende einer fortgesetzten Direktivenzeile (F35 A) | jede Datei unter `valid/`; `\` am Ende einer Direktivenzeile: – (Spec 16, M0.12) | `invalid/lexer/illegal_characters.ipp:8`, `:10`, `:12` |
| 2.1 | Leerraum ist genau Leerzeichen, Tab und Zeilenumbruch | `valid/comments_and_whitespace.ipp` | `invalid/lexer/illegal_characters.ipp:19` (U+00A0) |
| 2.1 | Leerraum und Kommentare zwischen Tokens haben keine Bedeutung, trennen aber Tokens (`+ =` ist nicht `+=`; ein Block-Kommentar trennt wie Leerraum, F82 Teil 2) | `valid/comments_and_whitespace.ipp`, `valid/block_comments.ipp` (`i32/**/b`) | `invalid/parser/whitespace_and_comments.ipp:9` |
| 2.1 | ein Zeilen-Kommentar reicht von `//` bis zum Zeilenende, sein Inhalt wird überlesen; `/*` in ihm hat keine Bedeutung (F82 Teil 1 A) | `valid/comments_and_whitespace.ipp`, `valid/block_comments.ipp` (Zeile mit `e`) | entfällt (die Regel erlaubt nur; jeder Text nach `//` hält sie ein) |
| 2.1 | ein Block-Kommentar reicht von `/*` bis zum ersten `*/` danach, darf Zeilenumbrüche enthalten und zwischen Tokens stehen, sein Inhalt wird überlesen; `//` und `/*` in ihm haben keine Bedeutung (F82 Teil 1 A, Teil 2) | `valid/block_comments.ipp` | `invalid/parser/whitespace_and_comments.ipp:12` (das zweite `/*` beginnt keinen neuen Kommentar, `+ 2 */` ist Code) |
| 2.1 | ein Block-Kommentar, der bis zum Dateiende nicht mit `*/` geschlossen ist, ist ein Fehler, gemeldet auf der Zeile des `/*` (F82 Teil 1 A; Zeile nach README, *Where an error is reported*) | `valid/block_comments.ipp` | `invalid/lexer/unterminated_block_comment.ipp:5` |
| 2.1, 1. Klarstellung | Block-Kommentare sind nicht verschachtelt; in `/*/` gehört `*` zum `/*`, `/**/` ist vollständig (F82 Teil 1 A) | `valid/block_comments.ipp` (`/**/`, `/*/ … */`) | `invalid/parser/whitespace_and_comments.ipp:12`; `invalid/lexer/unterminated_block_comment_slash.ipp:6` |
| 2.1 und 2. Klarstellung (mit 16.1) | ein Zeilenumbruch in einem Block-Kommentar ist ein Zeilenumbruch und beendet eine Direktive; ein Block-Kommentar vor dem Namen einer Direktive auf derselben Zeile hindert die Direktive nicht (F82 Teil 2) | `valid/block_comments.ipp` (`ONE`, `TWO`, `THREE`, `FIVE`) | `invalid/parser/block_comment_ends_directive.ipp:7` |
| 2.1 | `//` und `/*` in einem Literal beginnen keinen Kommentar (F82 Teil 1 A) | `valid/string_literals.ipp` (`notAComment`), `valid/block_comments.ipp` (`s`, `t`) | entfällt (die Regel erlaubt nur; jede Schreibweise mit `//` oder `/*` in einem Literal hält sie ein) |
| 2.2 | ein Bezeichner beginnt mit einem Buchstaben (Unicode-Kategorie L) oder `_`, danach Buchstaben, Ziffern, `_` | `valid/identifiers.ipp` | `invalid/lexer/illegal_characters.ipp:14` (`€` ist kein Buchstabe) |
| 2.2 | Ziffern in Bezeichnern sind nur `0` bis `9` (F78 Teil 3 A) | `valid/identifiers.ipp` (`_tmp2`, `i32value`) | `invalid/lexer/illegal_characters.ipp:31` (U+0663) |
| 2.2 | keine Unicode-Normalisierung; Kombinationszeichen sind keine Buchstaben (F78 Teil 4 A) | `valid/identifiers.ipp` (`größe` mit U+00F6) | `invalid/lexer/illegal_characters.ipp:28` (`o` und U+0308) |
| 2.2, 2.3 | ein Schlüsselwort ist nie ein Bezeichner; ein Wort, das ein Schlüsselwort nur als Teil enthält, ist ein Bezeichner | `valid/identifiers.ipp` (`deleted`, `refs`, `casting`, `primitive_types`, `deferred` …) | `invalid/parser/keywords_as_identifiers.ipp:7`, `:10`, `:13`, `:16`, `:19`, `:22`, `:28` |
| 2.3 | die Schlüsselwörter der Tabelle, darunter neu `delete`, `ref`, `cast`, `primitive_type`, `primitive_num` (Entwurf 4, *Neue Schlüsselwörter*; F48 C, F52 Teil 5 A), sind je ein Token | `valid/keywords.ipp` (M9) | `invalid/parser/keywords_as_identifiers.ipp:7`, `:10`, `:13`, `:16`, `:19` |
| 2.3 | Schlüsselwörter unterscheiden Groß- und Kleinschreibung | `valid/identifiers.ipp` (`Delete`, `dll_path`) | `invalid/parser/keywords_as_identifiers.ipp:25` (`DLL_PATH`) |
| 2.3 | `defer` ist ein Schlüsselwort und ein Token (`DEFER`); `deferx`, `deferred`, `Defer` sind Bezeichner (F102; Entwurf 4, *Neue Schlüsselwörter*) | `valid/identifiers.ipp` (`deferred`, `Defer`); Token: Java-Test `IppLexerTokenTest.keyword`, `.identifier`, `.deferKeyword` (M1); `defer` an seiner Stelle als Anweisung: `valid/defer.ipp` (Spec 6.3) | `invalid/parser/keywords_as_identifiers.ipp:28` |
| 2.4 | die vier Formen (dezimal, `0x`, `0b`, `0o`) und ihre Ziffern; Hex-Ziffern in beiden Schreibweisen (F77 Teil 5 A); ihr Wert | `valid/integer_literals.ipp` (`0xaBcD`, `0xff`, `0x1f`); Wert: – (`run/`-Test in M4) | `invalid/lexer/number_literals.ipp:15`, `:17` (Ziffer außerhalb der Basis) |
| 2.4 | Präfixe nur klein; nach dem Präfix mindestens eine Ziffer (F77 Teil 5 A) | `valid/integer_literals.ipp` | `invalid/lexer/number_literals.ipp:11`, `:13`, `:63`, `:65`, `:67` |
| 2.4 | auf ein Zahl-Literal folgt kein Buchstabe, keine Ziffer und kein `.`, die nicht dazugehören können (F77 Teil 2 A) | `valid/integer_literals.ipp`, `valid/float_literals.ipp` | `invalid/lexer/number_literals.ipp:47`, `:49`, `:51`, `:53`, `:55`, `:57`, `:59`, `:61` |
| 2.4 | eine führende `0` hat keine Bedeutung (`017` ist 17) | `valid/integer_literals.ipp` | entfällt (Laufzeit) |
| 2.4 | keine negativen Literale, `-` ist ein Operator | `valid/types_and_casts.ipp` (`-128`) | `invalid/analyzer/literal_ranges.ipp:13` (`u32 negative = -1;`: `-` wirkt auf das Literal `1`) |
| 2.4 | `_` steht in jedem Ganzzahl-Literal nur direkt zwischen zwei Ziffern: nicht nach dem Präfix, nicht am Ende, nicht neben einem anderen `_` (F80 A) | `valid/integer_literals.ipp` | `invalid/lexer/number_literals.ipp:7`, `:9`, `:21`, `:23`, `:25` |
| 2.4 | in Hex-, Binär- und Oktal-Literalen darf `_` zwischen zwei beliebigen Ziffern stehen (F51 Teil 1 C) | `valid/integer_literals.ipp` (`0xF_FFF`, `0b1_0_1`, `0o7_77`) | entfällt (die Regel erlaubt nur; Verstöße gegen die Regel davor: `invalid/lexer/number_literals.ipp:9`, `:23`, `:25`) |
| 2.4 | Dezimalzahl, Teil vor dem Punkt: rechts vom `_` bis zum Ende des Teils 3, 6, 9 … Ziffern (F4, F51) | `valid/integer_literals.ipp` (`1_000_000`), `valid/float_literals.ipp` (`1_000.5`, `1_000f`) | `invalid/lexer/number_literals.ipp:27`, `:29`, `:35`, `:43`, `:45` |
| 2.4 | Dezimalzahl: nicht jede Gruppengrenze braucht ein `_` (F51 Teil 2 B) | `valid/integer_literals.ipp` (`1000_000`, `1_000000`), `valid/float_literals.ipp` (`0.000000_1`) | entfällt (die Regel erlaubt nur; Verstöße gegen die Dreier-Regel: `invalid/lexer/number_literals.ipp:27`, `:29`) |
| 2.4 | Dezimalzahl, Teil nach dem Punkt: links vom `_` bis zum Punkt 3, 6, 9 … Ziffern; kein `_` direkt nach dem Punkt (F4, F51) | `valid/float_literals.ipp` (`0.000_1`, `1_000.000_1`, `.000_1`) | `invalid/lexer/number_literals.ipp:31`, `:33`, `:37`, `:39` |
| 2.4 | Dezimalzahl, Exponent: rechts vom `_` bis zum Ende 3, 6, 9 … Ziffern (F51 Teil 3 B) | `valid/float_literals.ipp` (`1e0_100`, `2e-0_010`) | `invalid/lexer/number_literals.ipp:41` |
| 2.5 | Form 1 und Form 2 (`.5`, F77 Teil 3 B); Typ `f32` mit Suffix `f`, sonst `f64` | `valid/float_literals.ipp` | `invalid/analyzer/type_conversions.ipp:29` (`f32 f = 2.5;`) |
| 2.5 | Exponent: `e`, optional `+` oder `-` (F77 Teil 4 A), mindestens eine Ziffer; `e` und `f` nur klein (F77 Teil 5 A) | `valid/float_literals.ipp` (`1e+5`, `2.5e+3f`, `2e-3`) | `invalid/lexer/number_literals.ipp:19`, `:69`, `:71`, `:73` |
| 2.5 | `3.` ist 3,0 (`f64`), `.5` ist 0,5; auf den Punkt dürfen direkt `e` oder `f` folgen: `3.e5` ist `3.0e5`, `3.f` das `f32`-Literal 3,0 (Entwurf 4, Zeile *`3.`*; F4) | `valid/float_literals.ipp` (`3.`, `.5`, `3.e5`, `3.f`) | entfällt (Laufzeit) für den Wert; `3._`: `invalid/lexer/number_literals.ipp:33` |
| 2.5 | Wert: mit roundTiesToEven (IEEE 754) auf den Typ gerundet; ein zu kleines Literal ist kein Fehler und wird zum nächsten Wert, auch subnormal oder 0 (F81 A) | `valid/float_literals.ipp` (`largestF64`, `largestF32`, `becomesZero`); Wert: – (`run/`-Test in M4) | entfällt (Laufzeit) |
| 2.5 | ein Literal, das nach IEEE 754 zu unendlich gerundet wird, ist ein Fehler (F81 A) | `valid/float_literals.ipp` (`largestF64`, `largestF32`) | `invalid/parser/float_literal_range.ipp:6`, `:9` |
| 2.6 | ein Zeichen oder eine Escape-Sequenz zwischen `'`, Typ `chr`, eine UTF-16-Einheit; leer, mehrere Zeichen oder ohne schließendes `'` ist ein Fehler | `valid/char_literals.ipp` | `invalid/lexer/char_literals.ipp:6`, `:8`, `:14` |
| 2.6 | ein Zeichen über U+FFFF ist im Zeichen-Literal ein Fehler | `valid/char_literals.ipp` (`'€'`) | `invalid/lexer/char_literals.ipp:10` |
| 2.6 | kein Zeilenumbruch im Zeichen-Literal (F79 Teil 3 A) | `valid/char_literals.ipp` | `invalid/lexer/char_literals.ipp:14` (`'a;` und Zeilenende) |
| 2.6 | `'` als `\'`, `"` ohne `\` | `valid/char_literals.ipp` (`'\''`, `'"'`) | `invalid/lexer/char_literals.ipp:12` (`'''`) |
| 2.7 | die vier Formen, Typ und Kodierung (`str` UTF-16, `u8[]` UTF-8) | `valid/string_literals.ipp`, `valid/u8_strings.ipp`, `valid/text_blocks.ipp`; Wert: – (`run/`-Test, M5) | entfällt (Laufzeit) |
| 2.7 | `u8` steht direkt vor `"`; `u8 "…"` ist das Schlüsselwort `u8` und ein `str`-Literal | `valid/u8_strings.ipp` | `invalid/parser/string_literal_syntax.ipp:8` |
| 2.7 | `"` in einem regulären String-Literal als `\"`; ein `"` ohne `\` beendet es | `valid/string_literals.ipp` (`withQuotes`) | `invalid/parser/string_literal_syntax.ipp:11` |
| 2.7 | ein reguläres String-Literal enthält keinen Zeilenumbruch außer direkt nach `\` | `valid/string_literals.ipp` (`continued`) | `invalid/lexer/string_line_break.ipp:5`, `invalid/lexer/unterminated_string.ipp:5` |
| 2.7 | Zeilenfortsetzung: `\`, Zeilenumbruch und Leerzeichen und Tabs am Anfang der nächsten Zeile gehören nicht zum Wert | `valid/string_literals.ipp`, `valid/u8_strings.ipp`; Wert: – (`run/`-Test, M5) | entfällt (Laufzeit) |
| 2.7 | nach dem öffnenden `"""` nur Leerzeichen und Tabs bis zum Zeilenende | `valid/text_blocks.ipp` | `invalid/lexer/text_block_same_line.ipp:5` |
| 2.7 | ein Textblock endet am nächsten `"""`, das nicht zu einer Escape-Sequenz gehört; nicht geschlossen ist ein Fehler | `valid/text_blocks.ipp` (`"red"`, `""blue""`, `\"""`, `sameLine`) | `invalid/lexer/unterminated_text_block.ipp:5` |
| 2.7, 2.8 | keine Zeilenfortsetzung in einem Textblock (F79 Teil 2 B) | `valid/text_blocks.ipp` | – (Test in M0.12 nach Spec 20: ein Marker kann nicht in einem Textblock stehen, Spec 20 legt die Zeile der Meldung für einen Fehler in einem Textblock fest) |
| 2.7 | Wert eines Textblocks in sechs Schritten (F79 Teil 1 A) | `valid/text_blocks.ipp`; Wert: – (`run/`-Test, M5) | entfällt (Laufzeit) |
| 2.8 | nur die Escape-Sequenzen der Tabelle; Hex-Ziffern in `\uXXXX` in beiden Schreibweisen | `valid/string_literals.ipp`, `valid/char_literals.ipp` | `invalid/lexer/invalid_escapes.ipp:5`, `:7`, `:9`, `:11`, `:13` |
| 2.8 | Zeilenfortsetzung im Zeichen-Literal ist ein Fehler | `valid/char_literals.ipp` | – (Test in M0.12 nach Spec 20; nach `\` und Zeilenumbruch beginnt in der nächsten Zeile ein neues Zeichen-Literal mit eigenem Fehler; die Zeile dieser Folgemeldung legt erst Spec 20 fest, M0.12) |
| 2.8 | in `u8`-String-Literalen werden auch Escape-Sequenzen zu UTF-8-Bytes; ein Surrogat-Paar ist ein Zeichen; ein einzelnes Surrogat ist ein Fehler | `valid/u8_strings.ipp` (`escaped`, `surrogatePair`, `escapedUmlaut`) | `invalid/parser/u8_lone_surrogate.ipp:6`; im `u8`-Textblock: – (Zeile der Meldung erst mit Spec 20, M0.12) |
| 2.8 | in `str` und `chr` ist ein einzelnes Surrogat erlaubt | `valid/string_literals.ipp` (`loneSurrogate`), `valid/char_literals.ipp` (`highSurrogate`) | entfällt (die Regel erlaubt nur) |
| 2.9 | die Operator- und Satzzeichen-Tokens der Tabelle, darunter neu `\|`, `^`, `~`, `<<`, `<<<`, `&=`, `\|=`, `^=`, `<<=`, `<<<=`, `...`, `$` (Entwurf 4, *Neue Tokens für Operatoren*) | `valid/operator_tokens.ipp`, `valid/variable_type_list_and_pattern_tokens.ipp` (M8) | `invalid/lexer/illegal_characters.ipp:8`, `:10` |
| 2.9 | `?` ist ein Token, das Token des Bedingungsoperators `c ? a : b` (F83; Entwurf 4, *Neue Tokens für Operatoren*) | Java-Test `IppLexerTokenTest.operator`; `valid/conditional_operator.ipp` (M4, aus M0.5) | entfällt (die Regel erlaubt nur ein Zeichen; Fehler bei der Benutzung von `?` gehören zu Spec 4 und 7, M0.5 und M0.6) |
| 2.9, Klarstellung | `>>`, `>>=`, `>>>`, `>>>=` sind keine Tokens, sondern Folgen aus `>` und `>=` (Entwurf 4, *Shift nach rechts*, Lexer-Teil) | `valid/operator_tokens.ipp`; Zusammensetzen: `valid/shift_composition.ipp` | `invalid/parser/shift_composition.ipp:10` (`a > > b`; weitere Zeilen unter Spec 7.5) |
| 2.9, Klarstellung | `...` ist ein Token, `…` (U+2026) ist keins | `valid/variable_type_list_and_pattern_tokens.ipp` | `invalid/lexer/illegal_characters.ipp:16` |
| 2.10 | `#` direkt gefolgt von einem Namen der Tabelle, Groß- und Kleinschreibung zählt, sonst Fehler; kein `#if` | `valid/preprocessor.ipp` | `invalid/lexer/directives.ipp:5`, `:7`, `:9`, `:11`, `:13`, `:15` |
| 3 | ein Ganzzahltyp hält genau die ganzen Zahlen seines Bereichs (Tabelle in Spec 3, beide Grenzen eingeschlossen) | `valid/type_rules.ipp` (`smallestAndLargestValues`), `valid/types_and_casts.ipp` (`types`, `minimumValues`) | `invalid/analyzer/type_rules.ipp:7`, `:9`, `:11`, `:13`, `:15`, `:17`, `:19`; `invalid/analyzer/literal_ranges.ipp:5`, `:7`, `:9`, `:11`, `:17` |
| 3 | `chr` und `bool` sind weder Ganzzahl- noch Gleitkommatypen; der Wert eines `chr` ist die Nummer seiner UTF-16-Einheit (0 bis 65535) | `valid/types_and_casts.ipp` (`literalsAndChr`: `u8 code = 'a';`) | `invalid/analyzer/type_conversions.ipp:33` (`chr fromInteger = 65;`); `invalid/analyzer/operators.ipp:17`, `:22`; `invalid/analyzer/literal_ranges.ipp:15` (`'€'` passt nicht in `u8`) |
| 3 | `f32` und `f64` sind die Formate binary32 und binary64 von IEEE 754 | `valid/type_rules.ipp`, `valid/float_literals.ipp`; Werte: – (`run/`-Test in M4) | entfällt (die Regel nennt nur die Formate; Grenzen der Literale: Zeilen zu Spec 2.5) |
| 3 | `T[]` ist ein Array-Typ, seine Werte sind Verweise außer in der Deklaration eines Arrays mit eigenem Speicher; `T[N]` steht in der Deklaration eines Arrays mit eigenem Speicher (andere Stellen: F108 Teil 6 offen); die Werte von `str` sind Verweise | `valid/owned_arrays.ipp`, `valid/heap_arrays.ipp`, `valid/str_values.ipp` | `invalid/analyzer/owned_arrays.ipp:67`, `:71` |
| 4.1 | ein Cast ist `cast<T>(x)`: nach `cast` folgen `<`, genau ein Typ, `>`, `(`, genau ein Ausdruck, `)`; jede andere Form ist ein Fehler (F48 C) | `valid/type_rules.ipp` (`casts`), `valid/keywords.ipp` | `invalid/parser/cast_forms.ipp:11`, `:14`, `:17`, `:20`, `:23` |
| 4.1 | die Form `(T) x` gibt es nicht; `(` und `)` in einem Ausdruck umschließen immer einen Ausdruck (F48 C) | `valid/type_rules.ipp` (`parenthesesAreNoCast`) | `invalid/parser/cast_forms.ipp:8` |
| 4.1 | das Ergebnis von `cast<T>(x)` hat den Typ `T`; erlaubt ist ein Cast von einem Ganzzahl- oder Gleitkommatyp in einen anderen solchen Typ; kann `T` den Wert genau darstellen, bleibt er gleich | `valid/type_rules.ipp` (`casts`, `widen`), `valid/types_and_casts.ipp` (`casts`); Wert: – (`run/`-Test in M4) | `invalid/analyzer/type_rules.ipp:42` (das Ergebnis hat den Typ `i64`, nicht `i32`); andere Casts: – (F85 offen) |
| 4.1 | ein Cast von einem Klassen-Typ in eine Unterklasse oder von einem Interface-Typ in eine umsetzende Klasse ist ein Downcast (Spec 10.7); ein Cast `cast<@fn …>(&f)` gibt `&f` den Zieltyp für die Wahl einer Überladung (Spec 13.3; F48 C, F11 A); jeder andere Cast in einen Funktionszeigertyp ist offen (F85 Teil 1) | Downcast: – (M0.8: Downcast-Tests mit `cast<T>(x)`); F11: `valid/function_pointer_target_types.ipp` (`b`) | Downcast: – (M0.8); F11: `invalid/analyzer/function_pointer_target_types.ipp:14` |
| 4.1, erste Tabelle | an jeder Stelle der Tabelle (Startwert, Element von `{…}`, `x = y`, Verbundzuweisung, Argument für einen Parameter ohne `&`, `return`) hat der Wert den erwarteten Typ, sonst Fehler | `valid/type_rules.ipp`, `valid/functions.ipp` | `invalid/analyzer/type_rules.ipp:29`, `:34`, `:36`, `:38`, `:40`; `invalid/analyzer/type_conversions.ipp:6`, `:12`, `:18`; Element von `{…}`: `invalid/analyzer/arrays.ipp:7`, `:12`, `invalid/analyzer/owned_arrays.ipp:133` |
| 4.1, zweite Tabelle | die beiden Operanden von `+`, `-`, `*`, `/`, `%`, `==`, `!=`, `<`, `<=`, `>`, `>=`, `&&`, `\|\|`, `&`, `\|`, `^` haben denselben Typ, sonst Fehler | `valid/type_rules.ipp`, `valid/expressions.ipp` | `invalid/analyzer/type_rules.ipp:47`, `:49`, `:51`, `:53`, `:55`, `:57`; `invalid/analyzer/operators.ipp:48` |
| 4.1, 1. Klarstellung | Ganzzahltypen mit und ohne Vorzeichen werden nie gemischt, auch wenn jeder Wert passt (`i64` und `u8`) | `valid/types_and_casts.ipp` (`compared`), `valid/type_rules.ipp` (`mixed`) | `invalid/analyzer/signed_unsigned.ipp:7`, `:14`, `:20`; `invalid/analyzer/type_rules.ipp:53` |
| 4.1, Ausnahme 2 | `null` an einer Stelle der ersten Tabelle mit Zeiger-, Funktionszeiger- oder Verweistyp und als Operand von `==` oder `!=` neben einem solchen Typ | `valid/pointers.ipp:72`, `valid/lambdas_and_function_pointers.ipp:35`, `:36`, `valid/conditional_operator_references.ipp` | `invalid/analyzer/pointers.ipp:46` (`i32 x = null;`) |
| 4.1, Ausnahme 3 | Upcast an Stellen der ersten Tabelle: ein Wert vom Typ einer Klasse, wo eine ihrer Oberklassen oder eines ihrer Interfaces erwartet wird | `valid/inheritance.ipp:70`, `:74` | `invalid/analyzer/inheritance.ipp:98` (Oberklasse, wo die Unterklasse erwartet wird); Operanden von `==` mit verschiedenen Klassen: – (F87 Teil 2 offen) |
| 4.1, Ausnahme 4 | Zeigerarithmetik `p + n`, `p - n`, `p += n`, `p -= n` mit `n` von beliebigem Ganzzahltyp (Spec 9.2) | `valid/pointers.ipp:51`, `:56` | `invalid/analyzer/pointers.ipp:77` (Gleitkomma-Offset), `:54` (zwei Zeiger) |
| 4.2 | ein Ganzzahl- oder Zeichen-Literal bekommt den Ganzzahltyp seiner Stelle (erste Tabelle von 4.1) oder des anderen Operanden, wenn dieser kein Literal ist; sein Wert muss im Bereich liegen, sonst Fehler | `valid/type_rules.ipp` (`literalsGetTheTypeOfTheirPlace`, `returnsLiteral`), `valid/types_and_casts.ipp` (`literalsAndChr`), `valid/functions.ipp` (`add(1, 2)`) | `invalid/analyzer/literal_ranges.ipp:5`, `:7`, `:15`, `:17`; `invalid/analyzer/type_rules.ipp:7`, `:11`, `:13`, `:15`, `:19` |
| 4.2 | unäres `-` direkt vor einem Ganzzahl-Literal zählt mit ihm als ein Literal mit negativem Wert; Leerraum und Kommentare dazwischen ändern nichts | `valid/types_and_casts.ipp` (`minimumValues`, `spaced`), `valid/type_rules.ipp` (`negative`, `spaced`, `decreased`) | `invalid/analyzer/literal_ranges.ipp:9`, `:11`, `:13`; `invalid/analyzer/type_rules.ipp:9`, `:17`, `:21` |
| 4.2 | ein Ganzzahl-Literal ohne Typ nach dem ersten Punkt hat außerhalb der offenen Fälle (F88, F91) den Typ `i32` (Wert muss in `i32` passen), ein Zeichen-Literal den Typ `chr` | Zeichen-Literal: `valid/types_and_casts.ipp` (`isA`, `isNotB`); Ganzzahl-Literal: `valid/bit_operators.ipp` (Weiten `3`, `9`, `1`, `-1`, `-2`) | `invalid/analyzer/operators.ipp:34` (`while (1)`: `1` hat den Typ `i32`, nicht `bool`); `invalid/analyzer/type_conversions.ipp:23` (`str s = 5;`) |
| 4.2 | ein Ganzzahl-Literal hat nie einen Gleitkommatyp oder den Typ `chr`; ein Gleitkomma-Literal hat immer den Typ nach Spec 2.5 | `valid/float_literals.ipp`, `valid/type_rules.ipp` (`2.0f`) | `invalid/analyzer/type_conversions.ipp:29`, `:31`, `:33`; `invalid/analyzer/type_rules.ipp:62`, `:64` |
| 4.3 | die Operanden von `+`, `-`, `*`, `/` und unärem `-` haben einen Ganzzahl- oder Gleitkommatyp (außer Zeigerarithmetik nach Spec 9.2), die von `%` einen Ganzzahltyp; sonst Fehler | `valid/type_rules.ipp` (`arithmetic`) | `invalid/analyzer/operators.ipp:11`, `:17`, `:22`, `:27`; `invalid/analyzer/type_rules.ipp:69`, `:73` |
| 4.3 | der Operand von unärem `-` hat einen Ganzzahltyp mit Vorzeichen oder einen Gleitkommatyp, sonst Fehler | `valid/type_rules.ipp` (`negated`, `negatedFloat`) | `invalid/analyzer/operators.ipp:6`; `invalid/analyzer/type_rules.ipp:71` |
| 4.3 | Überlauf bei `+`, `-`, `*` (auch in `+=`, `-=`, `*=`), unärem `-`, `++` und `--` auf Ganzzahltypen läuft um (modulo 2^N) | `valid/type_rules.ipp` (`wrapAround`), `valid/types_and_casts.ipp` (`overflowWrapsAround`); Wert: – (`run/`-Test in M4) | entfällt (Laufzeit) |
| 4.3 | Ganzzahl-`/` und -`%` mit dem Teiler 0 sowie kleinster Wert `/` bzw. `%` −1 sind undefiniertes Verhalten (F5 B) | `valid/type_rules.ipp` (`arithmetic`) | entfällt (undefiniert) |
| 4.3 | auf `f32` und `f64` rechnen `+`, `-`, `*`, `/` nach IEEE 754 mit roundTiesToEven, unäres `-` dreht das Vorzeichen, Vergleiche nach IEEE 754; Division durch 0 ist weder Fehler noch undefiniertes Verhalten noch Laufzeitfehler; Überlauf ergibt ±∞ (F5, Entwurf 4.1, Zeile *Division*, alte Spec 3 "(IEEE 754)") | `valid/type_rules.ipp` (`floatQuotient`, `infinity`, `negatedFloat`); Werte: – (`run/`-Test in M4) | entfällt (Laufzeit) |
| 4.3 | Bedingungen von `if`, `while` und `for` haben den Typ `bool`; die Operanden von `&&`, `\|\|`, `!` haben den Typ `bool`, das Ergebnis ebenso | `valid/type_rules.ipp` (`conditions`), `valid/expressions.ipp` | `invalid/analyzer/operators.ipp:32`, `:34`, `:36`, `:41`, `:43`; Ergebnis `bool`: `invalid/analyzer/type_rules.ipp:80` |
| 4.3 | Vergleiche ergeben `bool`; `chr` und `bool` dürfen mit `==` und `!=` verglichen werden; die Operanden von `<`, `<=`, `>`, `>=` haben einen Ganzzahl-, Gleitkomma- oder Zeigertyp oder den Typ `chr` oder `bool` (ob `chr` und `bool` dort erlaubt sind: F87 Teil 1 offen), sonst Fehler | `valid/types_and_casts.ipp` (`literalsAndChr`), `valid/expressions.ipp` (`comparisons`) | `invalid/analyzer/operators.ipp:53` (`str` mit `<`); Ergebnis `bool`: `invalid/analyzer/type_rules.ipp:78` |
| 4.4 | die Bedingung von `c ? a : b` hat den Typ `bool`, sonst Fehler (F83 Teil 2 A) | `valid/conditional_operator.ipp` | `invalid/analyzer/conditional_operator.ipp:6` |
| 4.4 | haben beide Zweige denselben Typ, hat `c ? a : b` diesen Typ; der Ausdruck muss wie jeder Wert den erwarteten Typ seiner Stelle haben (F83 Teil 2 A) | `valid/conditional_operator.ipp`, `valid/conditional_operator_references.ipp` (`v`) | `invalid/analyzer/conditional_operator.ipp:22` |
| 4.4 | `null` und ein Zweig mit Verweistyp ergeben den Typ dieses Zweigs (F83 Teil 2 A) | `valid/conditional_operator_references.ipp` (`t`, `u`, `w`) | `invalid/analyzer/conditional_operator_references.ipp:9`, `:11` |
| 4.4 | verschiedene Typen der Zweige sind außerhalb der offenen Fälle (F89, F91, F92) ein Fehler, z.B. `i32` und `i64` (F83 Teil 2 A) | entfällt (die Regel verbietet nur) | `invalid/analyzer/conditional_operator.ipp:11`, `:13`, `:15`, `:17`; `invalid/analyzer/conditional_operator_references.ipp:13`, `:15` |
| 5.1 | eine Konstante braucht einen Startwert | `valid/variables_and_constants.ipp` | `invalid/parser/const_without_value.ipp:4`, `:8` |
| 5.1 | eine Konstante steht nicht links von `=` oder einer Verbundzuweisung und ist nicht Operand von `++` oder `--` | `valid/variables_and_constants.ipp` | `invalid/analyzer/constants.ipp:14`, `:16`, `:18`, `:20`, `:25` |
| 5.1 | der Gültigkeitsbereich (*scope*) einer lokalen Variable oder Konstante reicht von ihrer Deklaration bis zum Ende ihres Blocks, bei einer Variable eines `for`-Kopfs über den Rest des Kopfs und den Rumpf; außerhalb bezeichnet ihr Name sie nicht, und ein Name ohne gültige Deklaration an dieser Stelle ist ein Fehler | `valid/variables_and_constants.ipp` (`scopes`) | `invalid/analyzer/names_and_scopes.ipp:19`, `:26`, `:31` |
| 5.1 | zwei lokale Variablen oder Konstanten mit demselben Namen direkt im selben Block sind ein Fehler (Verdecken: F94 offen) | `valid/variables_and_constants.ipp` (`b` in zwei Blöcken, `i` in zwei Schleifen) | `invalid/analyzer/names_and_scopes.ipp:11` |
| 5.1 | Startwert einer globalen Konstante nur aus Literalen, globalen Konstanten, Casts, Klammern und Operatoren; ein Aufruf ist ein Fehler; eine globale Konstante gilt im ganzen Modul, auch oberhalb ihrer Deklaration (Zyklus: F101 offen) | `valid/variables_and_constants.ipp` (`DOUBLE_MAX`, `BIG`, `LATER`) | `invalid/analyzer/constants.ipp:5` |
| 5.1 | eine lokale Variable ohne Startwert mit Zeiger- oder Verweistyp ist `null`, bis ihr etwas zugewiesen wird (Spec 9.3; Entwurf 4, Zeile *Array-Verweise*; übrige Typen: F93 offen) | `valid/pointers.ipp` (`withoutStartingValue`); Wert: – (`run/`-Test in M5) | entfällt (Laufzeit) |
| 5.1 | der Startwert einer lokalen Konstante darf jeder Ausdruck ihres Typs sein | `valid/variables_and_constants.ipp` (`LOCAL`, `FROM_CALL`) | entfällt (die Regel erlaubt nur) |
| 5.1 | eine globale Konstante darf ein Array mit eigenem Speicher sein; ihr Startwert ist ein Array-Literal, dessen Elemente nur aus Literalen, globalen Konstanten, Casts, Klammern und Operatoren bestehen, oder ein `u8`-String-Literal (F24 A; Muster: F108 Teil 4 offen) | `valid/owned_arrays.ipp` (`PRIMES`, `GREETING`) | `invalid/analyzer/owned_arrays.ipp:13` |
| 5.2 | jedes `return` in einer Funktion mit Rückgabetyp hat einen Wert | `valid/functions.ipp` | `invalid/analyzer/functions.ipp:46` |
| 5.2 | das Ende des Rumpfs einer Funktion mit Rückgabetyp ist nicht erreichbar, außer bei `main` (Schleifen, deren Bedingung nie `false` ist: F95 Teil 1 offen) | `valid/functions.ipp` (`sign`, `factorial`), `valid/main_implicit_return.ipp` | `invalid/analyzer/functions.ipp:4` |
| 5.2 | in einer Funktion ohne Rückgabetyp beendet `return;` die Funktion; `return` mit Wert ist dort ein Fehler | `valid/functions.ipp` (`earlyExit`) | `invalid/analyzer/functions.ipp:12` |
| 5.2 | ein Aufruf einer Funktion ohne Rückgabetyp gibt keinen Wert; an jeder Stelle, die einen Wert braucht, ist er ein Fehler | `valid/functions.ipp` (`sayHello();`) | `invalid/analyzer/functions.ipp:37`, `:53`, `:55`, `:57` |
| 5.2 | ein Parameter ohne `&` bekommt eine Kopie des Arguments; bei einem Verweis eine Kopie des Verweises (Klarstellung) | `valid/functions.ipp`; Wert: – (`run/`-Test in M4, Verweis in M6) | entfällt (Laufzeit) |
| 5.3 | genau zwei Formen von `main`; jede andere Form ist ein Fehler | `valid/main_without_arguments.ipp`, `valid/main_with_arguments.ipp` | `invalid/analyzer/main_signature.ipp:8`, `:12`, `:17`, `:22`, `:27`, `:32` |
| 5.3 | ein Programm hat genau ein `main`; ein Modul ohne `main` ist erlaubt | `valid/main_without_arguments.ipp`; Modul ohne `main`: jede andere Datei unter `valid/` | `invalid/analyzer/duplicate_main.ipp:8`; Programm ohne `main`: – (`programs/`, M7) |
| 5.3 | der Rückgabewert von `main` ist der Exit-Code (Windows: die niedrigsten 32 Bits); das Ende von `main` ist `return 0;` | `valid/main_without_arguments.ipp`, `valid/main_implicit_return.ipp`; Wert: – (`run/`-Test in M3 bzw. M5) | entfällt (Laufzeit) |
| 5.3 | `argc`, `argv[0]` bis `argv[argc - 1]`, `argv[argc]` ist `null`, `argv.length` ist `argc + 1` | `valid/main_with_arguments.ipp`; Werte: – (`run/`-Test in M5) | entfällt (Laufzeit) |
| 5.3 | Windows: Aufteilen der Kommandozeile nach Regel 1 bis 7 und Umwandlung nach UTF-8, ein einzelnes Surrogat wird U+FFFD (F37 A) | – (`run/`-Test mit Kommandozeile und einzelnem Surrogat in M5) | entfällt (Laufzeit) |
| 5.4 | Funktionen, Methoden und Konstruktoren dürfen denselben Namen haben, wenn sich ihre Parameter in Anzahl oder Typ unterscheiden; `&T` und `T` sind verschiedene Typen (F10 A) | `valid/overloading.ipp`, `valid/overloading_classes.ipp`, `valid/function_pointer_target_types.ipp` (`bump`) | `invalid/analyzer/overloading.ipp:8`, `:12`; `invalid/analyzer/overloading_classes.ipp:32` |
| 5.4 | gleiche Parametertypen sind ein Fehler, auch mit anderem Rückgabetyp; eine überschreibende Methode zählt nicht als zweite (F10 A) | `valid/overloading_classes.ipp` (`override fn put`) | `invalid/analyzer/overloading.ipp:8`, `:12`; `invalid/analyzer/overloading_classes.ipp:32` |
| 5.4 | hat nur eine Funktion den Namen, gilt Spec 4.1 für jedes Argument | `valid/functions.ipp` | `invalid/analyzer/functions.ipp:26` |
| 5.4, Schritt 1 und 2 | Kandidaten (gleicher Typ, Upcast, Ganzzahl- oder Zeichen-Literal im Bereich); kein Kandidat ist ein Fehler, genau einer wird gewählt (`null`: F96 Teil 1 offen) | `valid/overloading.ipp` (`r2`, `r6`, `r7`), `valid/overloading_classes.ipp` (`r2`) | `invalid/analyzer/overloading.ipp:23`, `:25`, `:27` |
| 5.4, Schritt 3 | eine generische Funktion mit denselben Parametertypen nach dem Einsetzen der Typargumente wie eine nicht generische ist kein Kandidat mehr (F10 A, Punkt 4; andere Fälle von "genauso passt": F96 Teil 4 offen) | `valid/overloading_generic.ipp` (M8) | entfällt (die Regel nimmt nur einen Kandidaten weg; ohne sie wäre `kind(a)` ein Fehler nach Schritt 6) |
| 5.4, Schritt 4 | ein Kandidat, der ohne Upcast passt (Literale mit `i32` bzw. `chr`), wird gewählt | `invalid/analyzer/overloading_warnings.ipp` (`show(5)`, `put(b, 7)`), `invalid/analyzer/overloading_classes.ipp` (`mark(circle)`) | entfällt (die Regel wählt nur; der Fehler, wenn kein Schritt wählt, steht unter Schritt 5 und 6) |
| 5.4, Schritt 5 und 6 | sonst der Kandidat, dessen Parametertypen gleich oder Unterklassen der Typen jedes anderen sind; wählt keiner, ist der Aufruf ein Fehler (Interfaces: F96 Teil 2 offen) | `invalid/analyzer/overloading_classes.ipp` (`place`, `draw`) | `invalid/analyzer/overloading.ipp:21`; `invalid/analyzer/overloading_classes.ipp:21` |
| 5.4, Warnung | mehr als ein Kandidat, und der gewählte trifft nicht jedes Argument genau (kein Literal, gleicher Typ) → Warnung auf der Zeile des Aufrufs (F10 A mit Warnung) | `invalid/analyzer/overloading_warnings.ipp` (`show(a)`, `show(b)`, `put(b, a)`, `put(b, b)` ohne Warnung), `invalid/analyzer/overloading_classes.ipp` (`mark(circle)` ohne Warnung) | `invalid/analyzer/overloading_warnings.ipp:15`, `:17`; `invalid/analyzer/overloading_classes.ipp:23`, `:25` |
| 6 | Anweisungen: Deklaration, Zuweisung, Verbundzuweisung, `x++`, `x--`, Aufruf, `if`, `while`, `for`, `return`, `break`, `continue`, `goto`, Label, `with`, `synchronized`, `defer` (Spec 6.3), `delete` (Spec 8.6) (weitere Ausdrücke, Block und `;`: F98 Teil 1 und 3 offen) | `valid/statements.ipp`; `defer`: `valid/defer.ipp`; `delete`: `valid/heap_arrays.ipp` | `invalid/parser/control_flow_syntax.ipp:11`, `:16`; `defer`: `invalid/parser/defer_syntax.ipp:15`; `delete`: `invalid/analyzer/delete_operands.ipp:18` |
| 6 | `x = y` und die Verbundzuweisungen der Tabelle geben `x` den Wert der Operation; Typ von `y` nach Spec 4.1, 7.5, 9.2; links eine Konstante (auch ein `const`-Feld), ein Array mit eigenem Speicher, `.length` und `s[i]` eines `str` nicht – das gilt auch, wenn es eine lokale Variable, ein Parameter oder ein Feld ist; sonst eine lokale Variable, ein Parameter (auch ein Referenzparameter), ein Feld (auch über `.` und `->`), im `with`-Block eine übergebene Variable (auch unter dem `as`-Namen), `@p`, `p[i]` und `a[i]` ja (F21 A, Spec 11.2, 13.1; sonst und in Klammern: F100 Teil 1 offen) | `valid/statements.ipp`, `valid/bit_operators.ipp` (`compound`), `valid/operator_tokens.ipp`, `valid/owned_arrays.ipp` (`s[0] = 10;`), `valid/pointers.ipp` (`p[1] = 21;`); Werte: – (`run/`-Test in M4) | `invalid/analyzer/bit_operators.ipp:38`, `:40`, `:42`; `invalid/analyzer/owned_arrays.ipp:36`; `invalid/analyzer/arrays.ipp:30`; `invalid/analyzer/str_index.ipp:6` |
| 6 | `x++` und `x--` auf Ganzzahl- und Zeigertypen; jeder andere Typ außer den Gleitkommatypen ist ein Fehler (Gleitkomma: F98 Teil 4 offen) | `valid/statements.ipp`, `valid/pointers.ipp` (`p++`, `@p++`) | `invalid/analyzer/increment_operands.ipp:10`, `:12` |
| 6 | Zuweisung, Verbundzuweisung, `x++` und `x--` sind Anweisungen; in einem Ausdruck sind sie ein Fehler | `valid/statements.ipp` | `invalid/parser/assignment_as_expression.ipp:9`, `:12`, `:15`, `:18`, `:21` |
| 6 | `if`, `else`, `else if`, `while`, `for`: Ablauf; eine leere Bedingung im `for`-Kopf zählt als `true` | `valid/statements.ipp`; Ablauf: – (`run/`-Test in M4) | entfällt (Laufzeit) |
| 6 | erster Teil eines `for`-Kopfs: Deklaration, Zuweisung, Verbundzuweisung, `x++`, `x--`; dritter Teil: Zuweisung, Verbundzuweisung, `x++`, `x--`; jeder Teil darf leer sein (Aufruf und Listen: F98 Teil 2 offen) | `valid/statements.ipp` (`forLoops`) | `invalid/parser/control_flow_syntax.ipp:48` (`break` im ersten Teil) |
| 6 | Bedingung von `if` und `while` und Kopf von `for` zwischen `(` und `)`; jeder Rumpf ist ein Block, außer bei `else if` | `valid/statements.ipp` (`conditions`) | `invalid/parser/control_flow_syntax.ipp:6`, `:21`, `:26`, `:31`, `:38`, `:43` |
| 6 | `break;` beendet, `continue;` beendet die Runde der innersten Schleife; ohne umschließende Schleife ein Fehler | `valid/statements.ipp`; Ablauf: – (`run/`-Test in M4) | `invalid/analyzer/break_continue.ipp:5`, `:7`, `:13` |
| 6.1 | ein Label steht vor einer Anweisung oder am Ende eines Blocks und gilt in der ganzen Funktion; zwei gleiche Labels in einer Funktion sind ein Fehler; Labels haben eigene Namen | `valid/labels_and_goto.ipp` (`labelAtEndOfBlock`, `labelWithSameNameAsVariable`) | `invalid/analyzer/labels.ipp:12` |
| 6.1 | ein Label, das kein `goto`, `break` oder `continue` nennt, gibt eine Warnung | `valid/labels_and_goto.ipp` | `invalid/analyzer/unused_label.ipp:5` |
| 6.1 | `goto` zu einem Namen ohne Label in der eigenen Funktion ist ein Fehler | `valid/labels_and_goto.ipp` | `invalid/analyzer/labels.ipp:5`, `:43` |
| 6.1 | ein `goto` darf nicht in den Gültigkeitsbereich einer lokalen Variable oder Konstante springen, also auch nicht in den Rumpf einer `for`-Schleife, deren Kopf eine Variable deklariert | `valid/labels_and_goto.ipp` (`jumpIntoWhileBody`, `jumpBehindEndedScope`) | `invalid/analyzer/goto_jumps.ipp:5`, `:13`, `:21` |
| 6.1 | ein `goto` aus einem `with`- oder `synchronized`-Block heraus ist erlaubt, hinein ein Fehler | – (`with`: Test für den Sprung hinaus in M0.8; `synchronized`: M0.11) | `invalid/analyzer/goto_jumps.ipp:37`; `synchronized`: – (M0.11) |
| 6.2 | `break name;` und `continue name;` beziehen sich auf die Schleife direkt nach dem Label; das Label muss vor einer umschließenden Schleife stehen | `valid/labels_and_goto.ipp` (`labeledBreakAndContinue`, `labeledWhile`) | `invalid/analyzer/labels.ipp:20`, `:30`, `:37` |
| 6.3 | `defer` mit genau einer Anweisung oder einem Block; ein ausgeführtes `defer` macht die aufgeschobene Anweisung in dem Block ausstehend, in dem es direkt steht; ein nie ausgeführtes `defer` macht nichts ausstehend (F102 Teil 1 und 2 A) | `valid/defer.ipp` (`order`, `deferredBlock`, `notReached`) | `invalid/parser/defer_syntax.ipp:15` |
| 6.3 | beim Verlassen eines Blocks (Ende, `return`, `break`, `continue`) laufen seine ausstehenden aufgeschobenen Anweisungen, die zuletzt ausstehend gewordene zuerst; im Rumpf einer Schleife in jedem Durchlauf vor dem dritten Teil des `for`-Kopfs; mehrere Blöcke von innen nach außen (F102 Teil 1 A) | `valid/defer.ipp` (`order`, `eachIteration`, `nested`, `leaveLoops`, `returnWithValue`); Ablauf: – (`run/`-Test mit `print` in M5) | entfällt (Laufzeit) |
| 6.3 | die aufgeschobene Anweisung liest ihre Werte erst, wenn sie läuft; die lokalen Variablen des Blocks bestehen dann noch (F102 Teil 2 A) | `valid/defer.ipp` (`freeLater`, `namesDeclaredBefore`); Ablauf: – (`run/`-Test in M5) | entfällt (Laufzeit) |
| 6.3 | ein Name in der aufgeschobenen Anweisung bezieht sich auf die Deklaration, die an der Stelle des `defer` gilt; ein erst danach im Block deklarierter Name ist ein Fehler (Spec 5.1); im `with`-Block nach Spec 11.1 | `valid/defer.ipp` (`namesDeclaredBefore`), `valid/defer_in_with_block.ipp` (M6) | `invalid/analyzer/defer.ipp:48` |
| 6.3 | `return`, `break` und `continue`, die aus der aufgeschobenen Anweisung herausführen, sind ein Fehler; `break` und `continue` zu einer Schleife darin und `return` im Rumpf eines Lambdas darin sind erlaubt (F102 Teil 3 A) | `valid/defer.ipp` (`loopInsideDeferredBlock`), `valid/defer_in_lambda.ipp` (M9) | `invalid/analyzer/defer.ipp:7`, `:15`, `:23`, `:30`, `:40` |
| 6.3 | ein `defer` in einem `defer`-Block ist erlaubt und läuft, wenn dieser Block verlassen wird (F102 Teil 1 und 3 A) | `valid/defer.ipp` (`innerDefer`); Ablauf: – (`run/`-Test in M5) | entfällt (die Regel erlaubt nur; der Ablauf ist Laufzeit) |
| 6.3 | stoppt ein Laufzeitfehler das Programm, laufen ausstehende aufgeschobene Anweisungen nicht (F102 Teil 3 A) | – (`run/`-Test in M5: `defer print(…)` und danach `new u8[n]` mit `n` = 2^62; erwartet Exit-Code 70 ohne diese Ausgabe) | entfällt (Laufzeit) |
| 6.3, Klarstellungen | `defer` steht nur, wo eine Anweisung steht: nicht auf oberster Ebene (Spec 5.1), nicht als Rumpf von `if` ohne Block (Spec 6); im Rumpf eines Lambdas gilt dieser Rumpf als Block; ein `with`-Block ist ein Block | `valid/defer.ipp` (`nested`), `valid/defer_in_lambda.ipp` (M9), `valid/defer_in_with_block.ipp` (M6) | `invalid/parser/defer_syntax.ipp:6`, `:10` |
| 7.1 | Rangstufen 1 bis 7; mehrere Operatoren der Stufen 1, 3 und 4 von links nach rechts, Präfix-Operatoren von rechts nach links (F1 A, F2 A, F48 C) | `valid/operator_precedence.ipp` (`levels`), `valid/expressions.ipp` | `invalid/analyzer/operator_levels.ipp:7` (Stufe 2 vor Stufe 5); `invalid/parser/operator_mixing.ipp:24`, `:27`, `:48` (Stufe 3 und 4 neben einem Operator ohne Stufe) |
| 7.1, Stufe 5 | ein Vergleich ist kein Operand eines Vergleichs ohne Klammern (F1 A, F2 A) | `valid/operator_precedence.ipp` (`r3`) | `invalid/parser/operator_mixing.ipp:9`, `:12`, `:15` |
| 7.1, Stufe 6 | `&&` und `\|\|` hintereinander nur derselbe Operator; gemischt nur mit Klammern (F1 C) | `valid/operator_precedence.ipp` (`r4` bis `r7`), `valid/expressions.ipp` (`mixed`) | `invalid/parser/operator_mixing.ipp:18`, `:21` |
| 7.1, Stufe 7 | der Bedingungsoperator hat die größte Stufe, gruppiert von rechts nach links, seine Bedingung braucht für Stufe 1 bis 6 keine Klammern (F83 Teil 1 A) | `valid/operator_precedence.ipp` (`conditional`) | `invalid/analyzer/conditional_operator_grouping.ipp:7`, `:10` |
| 7.1, ohne Stufe | `&`, `\|`, `^`, `<<`, `>>`, `<<<`, `>>>`: als Operand nur derselbe Operator links; kein Operand der Stufen 3 bis 6; Stufen 1 und 2 binden stärker (F1 A, F2 A, F50 Teil 4 A; neben `c ? a : b`: F99 offen) | `valid/operator_precedence.ipp` (`withoutLevel`) | `invalid/parser/operator_mixing.ipp:24`, `:27`, `:30`, `:33`, `:36`, `:39`, `:42`, `:45`, `:48` |
| 7.1, Klarstellung | Klammern gruppieren nur und sind immer erlaubt; sie bilden nie einen Cast | `valid/operator_precedence.ipp` (`r5`), `valid/type_rules.ipp` (`parenthesesAreNoCast`) | `invalid/parser/cast_forms.ipp:8` |
| 7.2 | der Operand von Präfix-`&` und -`@` ist ein einzelner Name ohne Qualifizierung oder eine Klammer, jeweils ohne folgenden Postfix-Teil (Entwurf 4, *Klammer-Pflicht*; F1) | `valid/address_and_dereference_operands.ipp`, `valid/pointers.ipp`, `valid/pointers_to_objects.ipp` | `invalid/parser/address_and_dereference_operands.ipp:19`, `:22`, `:25`, `:28`, `:31`, `:34`, `:37`, `:40`, `:43` |
| 7.2, Ausnahme | mehrere `@` hintereinander sind erlaubt, die Regel gilt für den Operanden des letzten; eine Kette aus `&` und `@` ist ein Fehler (K2 B) | `valid/address_and_dereference_operands.ipp` (`@@pp`), `valid/pointers.ipp` (`@@pp`) | `invalid/parser/address_and_dereference_operands.ipp:46`, `:49`, `:52` |
| 7.2, Klarstellungen | die Regel gilt nicht für das zweistellige `&` und nicht in Typen; `@p++;` ist `(@p)++;` | `valid/address_and_dereference_operands.ipp` (`v & 0xFF`, `@p2++`), `valid/pointers.ipp` (`@p++`) | entfällt (die Klarstellungen erlauben nur) |
| 7.3 | `&&` und `\|\|` werten den rechten Operanden nur aus, wenn er das Ergebnis noch ändern kann; `c ? a : b` wertet nur den gewählten Zweig aus (F83 Teil 1 A); übrige Reihenfolge: F97 offen | `valid/expressions.ipp` (`shortCircuit`), `valid/operator_precedence.ipp` (`conditional`); Ablauf: – (`run/`-Test mit Ausgabe in M5) | entfällt (Laufzeit) |
| 7.4 | die Operanden von `&`, `\|`, `^` und `~` haben einen Ganzzahltyp; das Ergebnis hat ihren Typ (Entwurf 4, *Neue Operatoren*) | `valid/bit_operators.ipp` (`bits`) | `invalid/analyzer/bit_operators.ipp:8`, `:10`, `:12`, `:14`, `:16`, `:18` |
| 7.4 | die Bit-Operatoren arbeiten auf dem Bitmuster (Zweierkomplement bei Typen mit Vorzeichen) | `valid/bit_operators.ipp`; Werte: – (`run/`-Test in M4) | entfällt (Laufzeit) |
| 7.5 | linker Operand und Weite haben Ganzzahltypen, die verschieden sein dürfen; das Ergebnis hat den Typ des linken Operanden (F3 C, F50) | `valid/bit_operators.ipp` (`shifts`, `compound`), `valid/operator_tokens.ipp` | `invalid/analyzer/bit_operators.ipp:20`, `:22`, `:24`, `:26`, `:28`, `:30`, `:32` |
| 7.5 | Werte: `<<` und `>>` mit Weite ab N ergeben 0 bzw. das Vorzeichenbit, eine negative Weite schiebt in die andere Richtung; `<<<` und `>>>` rotieren, Weite modulo N; Weiten werden nie maskiert (F3, F49 Teil 1 A und Teil 2 C, F50 Teil 1 bis 3 A) | `valid/bit_operators.ipp` (`a << 9`, `d >> 9`, `a << -2`, `a <<< 9`, `a >>> -1`, `d <<< 1`); Werte: – (`run/`-Test in M4) | entfällt (Laufzeit) |
| 7.5 | `>>`, `>>=`, `>>>`, `>>>=` entstehen aus `>` und `>=` nur ohne Zeichen dazwischen, aus derselben Quelle (F43 A) und wo ein zweistelliger Operator oder Zuweisungsoperator erwartet wird; nie in einer Typparameter- oder Typargumentliste; drei Tokens bilden `>>>` bzw. `>>>=` (Entwurf 4, *Shift nach rechts*, Parser-Teil; F50 Teil 3 A) | `valid/shift_composition.ipp`, `valid/operator_tokens.ipp`, `valid/shift_composition_in_type_lists.ipp` (M8) | `invalid/parser/shift_composition.ipp:10`, `:13`, `:16`, `:19`, `:22` |
| 8 | Array-Literal: die Elemente mit `,` getrennt, jedes vom Elementtyp | `valid/owned_arrays.ipp`, `valid/arrays.ipp` | `invalid/analyzer/arrays.ipp:7`, `:12` |
| 8 | ein Array-Literal und ein `u8`-String-Literal stehen nur als Startwert-Literal oder nach `new`, auch nicht als Element eines Array-Literals (F25 A; leere Literale: F108 Teil 2 offen) | `valid/owned_arrays.ipp`, `valid/heap_arrays.ipp` | `invalid/parser/array_literal_places.ipp:11`, `:17`, `:22`; `invalid/analyzer/owned_arrays.ipp:88`, `:90`, `:95` |
| 8 | Nullwert: `0`, `0.0`, `false`, U+0000, `null` (F24 A) | `valid/owned_arrays.ipp` (`buffer`, `reals`, `flags`, `names`), `valid/heap_arrays.ipp` (`names`); Werte: – (`run/`-Test in M5) | entfällt (Laufzeit) |
| 8.1 | genau zwei Fälle deklarieren ein Array mit eigenem Speicher (`T[N]`; `T[]` mit Startwert-Literal), jede andere Deklaration mit Array-Typ hält einen Verweis (Entwurf 4, F24 A, F25 A) | `valid/owned_arrays.ipp`, `valid/heap_arrays.ipp` (`u8[] e = new u8"abc";`, `later`) | `invalid/analyzer/owned_arrays.ipp:36`, `:40` (die Zuweisung zeigt den Unterschied) |
| 8.1 | ein Feld vom Typ `T[]`, das einen Verweis hält und keinen Startwert hat, ist `null`, bis ihm etwas zugewiesen wird (Entwurf 4 *Array-Verweise*) | `valid/memory_in_classes.ipp` (`heap`, M6); Wert: – (`run/`-Test in M6) | entfällt (Laufzeit) |
| 8.1 | als lokale Variable, Instanzfeld, `static`-Feld und globale Konstante (F24 A; lokale Konstante: F108 Teil 3 offen) | `valid/owned_arrays.ipp`, `valid/memory_in_classes.ipp` (M6) | entfällt (die Regel erlaubt nur) |
| 8.1 | `N` ist ein Literal oder eine globale Konstante, steht beim Kompilieren fest und ist mindestens 1 (Ausdrücke und Typ: F108 Teil 1 offen) | `valid/owned_arrays.ipp` (`i32[SIZE] sized`) | `invalid/analyzer/owned_arrays.ipp:24`, `:29` |
| 8.1 | ein zu langes Startwert-Literal ist ein Fehler; ein kürzeres wird mit Nullwerten aufgefüllt; ohne Startwert lauter Nullwerte (F24 A) | `valid/owned_arrays.ipp` (`padded`, `names`, `buffer`); Werte: – (`run/`-Test in M5) | `invalid/analyzer/owned_arrays.ipp:17`, `:19` |
| 8.1 | Speicher: lokal bis zum Verlassen des Blocks, als Instanzfeld im Objekt, als `static`-Feld und globale Konstante die ganze Laufzeit (F24 A) | `valid/owned_arrays.ipp`, `valid/memory_in_classes.ipp` (M6) | entfällt (Laufzeit) |
| 8.1 | der Name eines Arrays mit eigenem Speicher als Wert ist ein Verweis vom Typ `T[]`; ein solcher Verweis darf einem Feld zugewiesen und zurückgegeben werden (F25 A) | `valid/owned_arrays.ipp` (`i32[] r = s;`, `sum(s)`, `keep(padded)`), `valid/memory_in_classes.ipp` (`view`, M6) | `invalid/analyzer/arrays.ipp:24` (`i64[] b = a;`: der Wert hat den Typ `i32[]`) |
| 8.1 | jeder Zugriff über einen Verweis auf ein Array mit eigenem Speicher, dessen Speicher nicht mehr besteht, ist undefiniert (F25 A; andere Benutzungen wie Kopieren und Vergleichen: F109 Teil 2 offen) | entfällt (undefiniert) | entfällt (undefiniert) |
| 8.1 | bei `const` sind die Elemente unveränderlich (F24 A; über einen Verweis: F109 Teil 3 offen) | `valid/owned_arrays.ipp` (`PRIMES[0]` lesen) | `invalid/analyzer/owned_arrays.ipp:76`, `:78`, `:80` |
| 8.1 | ein Array mit eigenem Speicher steht nie links von `=` oder einer Verbundzuweisung, wird nie mit `delete` freigegeben und nie mit `return` zurückgegeben, auch nicht als Feld oder in Klammern (Entwurf 4, F21 A, F25 A) | `valid/owned_arrays.ipp` | `invalid/analyzer/owned_arrays.ipp:36`, `:40`, `:46`, `:52`, `:58`, `:63`; `invalid/analyzer/owned_array_fields.ipp:9`, `:14`, `:19` (M6) |
| 8.1 | Warnung, wenn eine Funktion einen Verweis zurückgibt, den sie aus einer lokalen Variable mit eigenem Speicher kopiert hat (F25 A; neue Zuweisung dazwischen: F109 Teil 4 offen) | `valid/owned_arrays.ipp` (`keep` gibt einen Parameter zurück: keine Warnung) | `invalid/analyzer/array_warnings.ipp:26` |
| 8.1 | `T[N]` als Parametertyp, Rückgabetyp oder Typargument ist ein Fehler (F24 A; andere Stellen: F108 Teil 6 offen) | `valid/owned_arrays.ipp` | `invalid/analyzer/owned_arrays.ipp:67`, `:71`; Typargument: – (M8, Spec 19) |
| 8.2 | `new T[n]` mit `n` beliebigen Ganzzahltyps, Nullwerte, `n` = 0 leer; `new T[] {…}`, `new u8"…"`; Typ `T[]` bzw. `u8[]` (F26 A, F25 A) | `valid/heap_arrays.ipp` | `invalid/analyzer/owned_arrays.ipp:133` (Element vom falschen Typ) |
| 8.2 | ein negatives `n` ist undefiniert (F26 A) | entfällt (undefiniert) | entfällt (undefiniert) |
| 8.2 | `new T[n] {…}` mit Länge und Array-Literal ist ein Fehler, außer bei einem Muster (F26 A mit Zusatz) | `valid/heap_arrays.ipp` (`heapPatterns`) | `invalid/analyzer/owned_arrays.ipp:100` |
| 8.2 | zu wenig Speicher → Laufzeitfehler; ein Heap-Array besteht bis `delete` (F46 A, Entwurf 4 *Speicher*) | – (`run/`-Test zu Spec 0.2, Fall 2, in M5) | entfällt (Laufzeit) |
| 8.3 | Einträge `$a = e` und `$a - $b = e` mit Literalen oder globalen Konstanten als Grenzen, beide Grenzen eingeschlossen; nur nach `new T[N]` oder als Startwert-Literal von `T[N]` (F55 Teil 1 und 4 A) | `valid/owned_arrays.ipp` (`patterns`, `$LAST`), `valid/heap_arrays.ipp` (`heapPatterns`, `$LAST`) | `invalid/analyzer/owned_arrays.ipp:105`, `:107` |
| 8.3 | `N` eines Musters ist ein Literal oder eine globale Konstante; ein Muster ohne Länge ist ein Fehler (F55 Teil 3 A, F56 A) | `valid/heap_arrays.ipp` (`COUNT`) | `invalid/analyzer/owned_arrays.ipp:105`, `:107`, `:112` |
| 8.3 | ein umgekehrter Bereich, ein doppelt abgedeckter Index und ein Index außerhalb von 0 bis `N - 1` sind Fehler; nicht abgedeckte Indizes bekommen den Nullwert (F55 Teil 1, F56 A) | `valid/owned_arrays.ipp` (`some`, `marks`) | `invalid/analyzer/owned_arrays.ipp:117`, `:119`, `:121`, `:123` |
| 8.3 | `$` hat bei einem Ganzzahl- oder Gleitkomma-Elementtyp diesen Typ (Wert wie `cast<T>(i)`), sonst `i64`; `e` hat den Elementtyp, ein Literal als `e` bekommt ihn (F55 Teil 2 A; Spec 4.1, erste Tabelle) | `valid/owned_arrays.ipp` (`halves`, `doubled`, `marks`), `valid/heap_arrays.ipp` (`calls`) | `invalid/analyzer/owned_arrays.ipp:128` |
| 8.3 | die Ausdrücke werden aufsteigend nach Index ausgewertet, einmal je Element (F55 Teil 1) | `valid/heap_arrays.ipp` (`compute($)`); Reihenfolge: – (`run/`-Test mit Ausgabe in M5) | entfällt (Laufzeit) |
| 8.4 | `a[i]` mit `i` beliebigen Ganzzahltyps (K3 A); Elemente von 0 bis Länge − 1 | `valid/owned_arrays.ipp` (`s[small]`, `s[medium]`), `valid/arrays.ipp` | `invalid/analyzer/arrays.ipp:18`, `:36` |
| 8.4 | ein Index außerhalb ist undefiniert und wird zur Laufzeit nicht geprüft (Entwurf 4 *Arrays allgemein*) | `invalid/analyzer/array_index.ipp` (`parameterNotChecked`) | entfällt (undefiniert) |
| 8.4 | `a[i]` darf links von `=` und einer Verbundzuweisung stehen und Operand von `++`/`--` sein, außer bei einem konstanten Array mit eigenem Speicher (F21 A, F24 A) | `valid/owned_arrays.ipp` (`s[0] = 10;`, `s[1] += 1;`, `s[2]++;`) | `invalid/analyzer/owned_arrays.ipp:76`, `:78`, `:80` |
| 8.4 | `a.length` hat den Typ `i64` und steht nie links von `=` oder einer Verbundzuweisung und nie als Operand von `++`/`--` (Typ: Entwurf 4 *Arrays allgemein*; nie links von `=`: Spec 3 und alte Spec 8 "Fixed length", die Länge ändert sich nie) | `valid/owned_arrays.ipp`, `valid/arrays.ipp`, `valid/heap_arrays.ipp` | `invalid/analyzer/arrays.ipp:30` |
| 8.4 | bekannte Länge: Array mit eigenem Speicher, oder lokale Variable mit `new T[N]`, die auf keinem Weg (Spec 8.8) einen anderen Wert bekommt; *fixed at compile time* (F44, F58 A; Feld: F110 offen; nicht jeder Weg durch dieselbe Zuweisung: F115 offen; Cast: F108 Teil 1 offen; Bedingung, die Wege einschränken kann, auf einem Weg, und Stelle, die kein Weg erreicht: F95 Teil 2 offen; exposed Variable: F116 Teil 1 offen) | `invalid/analyzer/array_index.ipp` (`notKnownAfterAnotherValue`, `parameterNotChecked`: kein Fehler) | `invalid/analyzer/array_index.ipp:14`, `:17` |
| 8.4 | ein beim Kompilieren fester Index außerhalb einer bekannten Länge ist ein Fehler (F44 eigene Antwort) | `valid/owned_arrays.ipp` (`buffer[255]`) | `invalid/analyzer/array_index.ipp:10`, `:12`, `:14`, `:17`, `:20` |
| 8.4 | nimmt die Zählvariable einer `for`-Schleife bei bekannter Länge einen Wert außerhalb an → Warnung (F44 eigene Antwort) | `invalid/analyzer/array_warnings.ipp` (Schleife mit `i < 3`: keine Warnung) | `invalid/analyzer/array_warnings.ipp:11`, `:18` |
| 8.5 | `str` ist UTF-16 und unveränderlich, seine Werte sind Verweise und können `null` sein; `s.length` ist die Zahl der UTF-16-Einheiten als `i64` (Entwurf 4.1 *`str`*) | `valid/str_values.ipp`, `valid/arrays.ipp` (`strIndex`); Werte: – (`run/`-Test in M5) | entfällt (Laufzeit) |
| 8.5 | `s[i]` ist ein `chr`; ein Index außerhalb ist undefiniert (Entwurf 4 *Arrays allgemein*, 4.1 *`str`*; Typ von `i`: F112 Teil 1 offen) | `valid/arrays.ipp` (`strIndex`) | entfällt (undefiniert) |
| 8.5 | `s[i]` hat keine Adresse: nicht links von `=` oder einer Verbundzuweisung, nicht Operand von `++`, `--` oder `&`, nicht Argument für einen Referenzparameter (Entwurf 4.1 *`str`*) | `valid/arrays.ipp` (`strIndex`: nur lesen) | `invalid/analyzer/str_index.ipp:6`, `:8`; Referenzparameter: – (M9) |
| 8.5 | kein `+` für `str` (Entwurf 4.1 *`str`*, Spec 4.3) | `valid/str_values.ipp` | `invalid/analyzer/str_operators.ipp:6` |
| 8.5 | `==` und `!=` auf `str` vergleichen Adressen; gleich geschriebene Literale haben im ganzen Programm dieselbe Adresse (Entwurf 4 *Text*, F27 A; andere Schreibweise: F112 Teil 2 offen) | `valid/str_values.ipp` (`sameLiteral`); Wert: – (`run/`-Test in M5, mit zwei Modulen in M7) | entfällt (Laufzeit) |
| 8.6 | Operand von `delete`: Variable, Parameter, Feld oder Array-Element vom Typ einer Klasse, eines Interfaces, `T[]` oder `str`; sonst ein Fehler (F21 A) | `valid/heap_arrays.ipp` (`delete names[1];`), `valid/str_values.ipp`, `valid/keywords.ipp` (Objekt, M9), `valid/memory_in_classes.ipp` (Feld, M6) | `invalid/analyzer/delete_operands.ipp:13`, `:18`, `:23`, `:28`, `:35`; `invalid/analyzer/owned_arrays.ipp:46`; `@fn`, `with`-Argument, Typparameter: – (M9, M6, M8) |
| 8.6 | `delete x;` tut bei `null` nichts, gibt sonst frei und setzt `x` auf `null`; Destruktoren von der Unterklasse zur Oberklasse; ein Heap-Array gibt nur sich selbst frei (Entwurf 4 *Speicher*, F21 A) | `valid/heap_arrays.ipp` (`delete later;` zweimal); Ablauf: – (`run/`-Test in M5, Destruktoren in M6) | entfällt (Laufzeit) |
| 8.6 | `delete` auf einen `str`, der auf ein Literal zeigt, gibt nichts frei und setzt `null`; `delete "x";` ist ein Fehler (F28 A) | `valid/str_values.ipp` (`delete s;`) | `invalid/analyzer/delete_operands.ipp:13` |
| 8.6 | `delete` über einen Verweis auf ein Array mit eigenem Speicher und jedes Feld, jede Methode, jeder Index und jedes `delete` über einen anderen Verweis nach `delete` sind undefiniert; Kopieren und Vergleichen sind erlaubt (Entwurf 4 *Array-Verweise*, F22 A) | entfällt (undefiniert) | entfällt (undefiniert) |
| 8.6 | *Warnweg* zu einer Benutzung von `y`: ein Weg vom Anfang der Funktion zu ihr (jede Richtung bei `if`, `while`, `for`), auf dem in dieser Reihenfolge eine Kopie (`y` mit Startwert `x` oder `y = x;`), ein `delete x;` und die Benutzung liegen, ohne `y = …;` zwischen Kopie und Benutzung und ohne `x = …;` zwischen Kopie und `delete x;`; Benutzung: Feld, Methode, Index, `delete`. Außer wenn `y` oder eine Variable, deren Wert `y` auf einem Weg zur Benutzung bekommt, nach Spec 8.8 *exposed* ist (dann offen: F111 Teil 5, F116 Teil 2), oder wenn `y` auf einem Weg zur Benutzung den Wert eines Felds oder Array-Elements bekommt oder dort ein `with`-Block liegt, dem `y` oder eine Variable übergeben wird, deren Wert `y` bekommt (dann offen: F111 Teil 6): Warnung, wenn es einen Warnweg gibt, auf dem jede Bedingung, die Wege einschränken kann (Spec 8.8), einen festen Wert hat, den die Spec festlegt, und der Warnweg in die Richtung dieses Werts führt, und auf dem kein `delete y;` zwischen Kopie und Benutzung und keine erneut laufende Deklaration von `y` (zwischen Kopie und Benutzung) bzw. `x` (zwischen Kopie und `delete x;`) liegt; keine Warnung, wenn es keinen Warnweg gibt; sonst offen (F22 A; F111 Teil 3 (a) A, (b) i, Teil 4 A; andere Benutzungen: F111 Teil 2 offen; `delete y;` und Deklaration: F111 Teil 5 offen; Bedingungen: F95 Teil 2 offen) | `invalid/analyzer/array_warnings.ipp` (`noWarningAfterReassignment`, `noWarningWithoutOrder`, `noWarningAfterAssignmentToX`) | `invalid/analyzer/array_warnings.ipp:34`, `:43`, `:53`, `:67`, `:76` |
| 8.6 | `defer delete p;` gibt frei, worauf `p` beim Verlassen zeigt (F102 Teil 2 A) | `valid/defer.ipp` (`freeLater`), `valid/heap_arrays.ipp`; Ablauf: – (`run/`-Test in M5) | entfällt (Laufzeit) |
| 8.7 | ein Zugriff über einen Verweis, der `null` ist, ist undefiniert, ohne Warnung (F47 A) | `invalid/analyzer/null_access.ipp` (`nullOnlyOnSomePaths`) | entfällt (undefiniert) |
| 8.7 | ein Zugriff über eine lokale Variable, die auf jedem Weg `null` ist, ist ein Fehler, bei Verweisen und Zeigern (F47 Zusatz; Wege nach Spec 8.8; `.length`: F111 Teil 1 offen; Zugriff im Block einer Prüfung: F114 offen; Bedingung, die Wege einschränken kann, auf einem Weg, und Zugriff, den kein Weg erreicht: F95 Teil 2 offen; exposed Variable: F116 Teil 1 offen) | `invalid/analyzer/null_access.ipp` (`nullOnlyOnSomePaths`) | `invalid/analyzer/null_access.ipp:8`, `:14`, `:21`, `:28`, `:34`; `@fn`: – (M9) |
| 8.8 | Weg: jede Richtung bei `if`, `while`, `for`, ohne Rücksicht auf den Wert der Bedingung; eine Anweisung liegt mit ihrem ganzen Ausdruck darauf; nur die Anweisungen der Funktion selbst, ein Aufruf ist Teil seiner Anweisung und der Weg geht danach weiter (F22 A "in derselben Funktion", F47 Zusatz, F58 A); Begriffe *condition with a fixed value*, *condition that may restrict paths*, *exposed*; Ergebnisse von 8.4, 8.7, 9.4 offen bei exposed Variable, bei einer Bedingung, die Wege einschränken kann, auf einem Weg, und an einer Stelle, die kein Weg erreicht (F95 Teil 2, F116 offen) | entfällt (Begriffe; die Regeln werden über 8.4, 8.6, 8.7, 9.4 geprüft) | entfällt (Begriffe) |
| 9.1 | der Operand von `&` ist eine Variable, ein Parameter, ein Feld, ein Array-Element oder der Name einer Funktion (Konstante und `@p`: F100 Teil 2 offen); der Operand von `@` hat einen Zeigertyp; `@` ist nur Präfix; `&` zwischen zwei Operanden ist das Bit-Und | `valid/pointers.ipp`, `valid/bit_operators.ipp`, `invalid/parser/pointer_syntax.ipp` (`x & 2`) | `invalid/analyzer/pointers.ipp:6`, `:11`; `invalid/parser/pointer_syntax.ipp:7` |
| 9.2 | `p + n`, `p - n`, `p++`, `p--`, `p += n`, `p -= n`, `p[i]` mit beliebigem Ganzzahltyp, `p - q` als `i64`, Vergleiche gleicher Zeigertypen; `p + q`, `p * 2`, `p + 1.5` sind Fehler (außerhalb des Arrays: F113 Teil 1 offen) | `valid/pointers.ipp` (`arithmeticAndIndexing`); Werte: – (`run/`-Test in M5) | `invalid/analyzer/pointers.ipp:54`, `:61`, `:70`, `:77`, `:86` |
| 9.3 | `null` passt zu jedem Zeigertyp; eine lokale Variable und ein Feld vom Zeigertyp ohne Startwert sind `null`, bis ihnen etwas zugewiesen wird (alte Spec 9.3); Lesen oder Schreiben über einen Zeiger, der `null` ist, ist undefiniert | `valid/pointers.ipp` (`nullPointers`, `withoutStartingValue`); Feld: `invalid/analyzer/pointer_field_warnings.ipp` (M6); Werte: – (`run/`-Test in M5 bzw. M6) | entfällt (undefiniert); der Fehler bei `null` auf jedem Weg steht in der Zeile zu Spec 8.7 |
| 9.4, Warnung 1 | lokale Variable oder Feld mit Zeiger- oder Funktionszeigertyp ohne Startwert | `valid/pointers.ipp` (`nullPointers`: `= null`, keine Warnung) | `invalid/analyzer/pointer_warnings.ipp:7`; Feld: `invalid/analyzer/pointer_field_warnings.ipp:7` (M6) |
| 9.4, Warnung 2 | Zugriff über eine lokale Zeigervariable, die auf manchen, aber nicht allen Wegen `null` ist, ohne Vergleich mit `null` davor (weder im Quelltext noch auf einem Weg); im Block von `if (p != null)` keine Warnung (F47 A; Wege nach Spec 8.8; mit Vergleich davor außerhalb dieses Blocks, andere Benutzungen auch bei `null` auf jedem Weg, Parameter, Felder, Aufrufergebnisse: F113 Teil 3 offen; Bedingung, die Wege einschränken kann, auf einem Weg, und Zugriff, den kein Weg erreicht: F95 Teil 2 offen; exposed Variable: F116 Teil 1 offen) | `invalid/analyzer/pointer_warnings.ipp` (`nullCheckRemovesTheWarning`) | `invalid/analyzer/pointer_warnings.ipp:17` |
| 9.4, Warnung 3 und 4 | Zeiger auf eine einzelne Variable mit Offset ungleich 0; Zeiger in ein Array bekannter Länge mit Offset nach außerhalb, die Stelle direkt hinter dem letzten Element gilt als innerhalb (F44; wann ein Zeiger zählt: F113 Teil 2 offen) | `invalid/analyzer/pointer_warnings.ipp` (`p[0]`, `p + 3`, `p[2]` ohne Warnung) | `invalid/analyzer/pointer_warnings.ipp:35`, `:37`, `:45`, `:47` |
| 9.4, Warnung 5 | eine Funktion gibt die Adresse einer ihrer lokalen Variablen oder Parameter zurück (über eine Kopie: F113 Teil 2 offen) | `valid/pointers.ipp` (`swap` gibt nichts zurück) | `invalid/analyzer/pointer_warnings.ipp:55`, `:60` |
| 13.3 | `&f` mit mehreren Funktionen `f` hat einen Zieltyp nur an den sechs Stellen und wählt die Funktion dieses Typs; ohne Zieltyp oder ohne passende Funktion ein Fehler; mit nur einer Funktion `f` hat `&f` ihren Typ (F11 A; Methoden, Konstruktoren und Aufruf über einen Funktionszeiger: F96 Teil 3 offen) | `valid/function_pointer_target_types.ipp` (auch Startwert eines Felds) | `invalid/analyzer/function_pointer_target_types.ipp:14`, `:16`, `:18`, `:20`, `:22` |
| 13.3 | Rückgabetyp, Anzahl und Typen der Parameter und bei jedem Parameter, ob er ein Referenzparameter ist, stimmen zwischen Funktionszeigertyp und Funktion oder Lambda überein, sonst Fehler | `valid/lambdas_and_function_pointers.ipp` | `invalid/analyzer/lambdas.ipp:11`, `:13`, `:15` |

### 2.5 Eingebaute Hilfsfunktionen des Compilers (Entwurf 6.9)

Entsteht in M3 und M5. Je Zeile: Name, Signatur, aufgerufene `kernel32`-Funktion, Etappe, in der sie durch
`import_from` ersetzt wird (M10).

### 2.6 Name-Mangling und IR-Textform (Entwurf 6.5, 8 Punkt 3)

Entsteht in M3 (IR-Textform, Mangling von Funktionen) und wird in M6 (Methoden), M7 (Module) und M8 (Belegungen
von Typparametern) ergänzt.

---

## Teil 3 – Aufgaben

### Globale Vorgaben (gelten für jede Aufgabe)

- Gearbeitet wird nur im Worktree `C:\Users\richard.reinhardt\IdeaProjects\compiler-ipp-reference` auf dem Branch
  `ipp-reference`. Im Ordner `C:\Users\richard.reinhardt\IdeaProjects\compiler` (Branch
  `0-String-UTF8-UTF16-Numbers`) wird nichts geändert.
- Java 21, Gradle, JUnit aus `build.gradle` (`junit-bom:6.0.0`), keine neue Abhängigkeit (Entwurf 2, Anti-Ziele;
  Entwurf 3).
- Code-Stil nach Entwurf 9: 2 Leerzeichen, `if(` ohne Leerzeichen, `else` auf neuer Zeile, deutscher Javadoc
  (Testklassen kurz, ohne *Recherche*).
- **Keine Sprachentscheidung durch den Bauenden.** Was weder die Spec noch die Antworten (K1–K4, F1–F71) noch
  Entwurf 4 / 4.1 eindeutig festlegen, ist eine Lücke nach Entwurf 3.1, Punkt 1 (Teil 2.1). Der betroffene Satz kommt nicht in die Spec.
- Die Spec ist englisch. Jede Antwort wird sinngleich übersetzt. Regeln benutzen nur die festen Formulierungen
  aus Entwurf 3.2, Regel 2 (nach Aufgabe M0.2 in Spec 0 erklärt).
- **Nicht in M0:** die Zeilen *print* und *Import der Standardbibliothek* aus Entwurf 4.1 mit den Antworten F19 B,
  F33 A, F62 Teil 1 B und Teil 2 A kommen erst in M5 in die Spec, die Zeile *Thread* aus 4.1 mit F18 A erst in M11
  (Entwurf 4.1, Klarstellung; F71 A). Was auch in Entwurf 4, Zeile *Module*, steht (z.B. `import <std.ipp>;`, F31,
  F64), kommt trotzdem in M0. Ausnahme: F15 und F16 kommen in M0 (F70 A, Aufgabe M0.9). F29 gilt nicht mehr (F62,
  F63). Spec 17 bleibt in M0 unverändert. Nie in die Spec kommen K1, K4, F61, F65, F69, F70, F71; von F34 nur der
  Satz "Meldung auf der Fehlerausgabe, Exit-Code 70" (Aufgabe M0.2), der Wortlaut der Meldung bleibt frei.
- **Nummern der Spec:** Bestehende Nummern bleiben. Neue Abschnitte bekommen die nächste freie Nummer am Ende
  ihres übergeordneten Abschnitts (Entwurf 3.2, Regel 1). Diese Aufgaben legen dafür fest: **Spec 0** *Terms*
  (M0.2), **Spec 19** *Generics* (M0.9), **Spec 20** *Diagnostics* (M0.12).
- **Testdateien:** Jede neue oder geänderte `.ipp`-Datei trägt `// stage: M<n>` nach Aufgabe M0.1 und nennt im
  Kopfkommentar jeden Spec-Abschnitt, den sie prüft (Entwurf 3.1, Punkt 2). Ihre Etappe ist die späteste Etappe
  aller Sprachmittel, die sie benutzt, nach der Tabelle in Entwurf 5. Kommentare in Testdateien sind englisch.
- **Leitfaden:** HTML unter `src/main/java/org/example/compiler/frontend/ipp/guide/`, englisch. Er enthält keine
  Regel, die nicht in der Spec steht (Entwurf 3.1, Punkt 5), und kein Beispiel in alter Schreibweise.
- **Prüfung pro Aufgabe:** Vor dem Commit liest ein neu gestarteter Unteragent die geänderten Texte nach Entwurf
  3.2, *Prüfung* Punkt 1: jede geänderte Datei vollständig (Spec, README, Leitfaden-Seiten, geänderte
  Testdateien), dazu die Spec und den ganzen Entwurf, keine Zusammenfassung der Sitzung. Funde werden nach Punkt 2 behandelt, verworfene Funde in Teil 2.2 eingetragen. Die weiteren Runden
  nach Punkt 3 laufen gesammelt in Aufgabe M0.13.
- **Commits:** eine Aufgabe, ein Commit (oder wenige), lokal. Gepusht wird erst am Ende von M0 (Entwurf 3,
  *Pushen*), weil M0.1 Code ändert. Commit-Nachrichten enden mit
  `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.
- **Prüfbefehl** nach jeder Aufgabe: `./gradlew test` im Worktree. Erwartet: `BUILD SUCCESSFUL`. Weil die
  aktuelle Etappe M0 ist und jede `.ipp`-Datei eine Etappe ab M1 hat, werden alle Phasen-Tests übersprungen
  (Entwurf 5, *Was "grün" heißt*, Grund a); der Befehl prüft also, dass alles kompiliert, die Etappen-Regeln
  greifen und kein Test ohne Etappe fehlschlägt.

### Prüf-Schwerpunkte (Fehler, die kein einzelner Test sicher fängt)

1. **Übersetzungsdrift:** Eine englische Spec-Regel sagt etwas anderes als die deutsche Antwort, z.B. *may*
   statt *must*, eine fehlende Ausnahme (K2 B: `@@pp`), eine fehlende Grenze. Gegenmittel: In jeder Aufgabe
   M0.2, M0.3 und M0.5 – M0.12 vergleicht der Prüfer jede neue Regel mit der genannten Antwort (Schritt *Prüfen*).
2. **Zu früh eingetragen:** Teile von *print*, *Import der Standardbibliothek* oder *Thread* stehen schon nach
   M0 in der Spec. Gegenmittel: Absatz **Abgrenzung** in den Tabellenzeilen M0.10, M0.11 und M0.12, geprüft in Schritt 6
   *Prüfen*.
3. **Alte Schreibweise übrig:** `(i64) x`, `import geometry.point;`, `import std;`, `#if`, maskierte
   Schiebeweiten in Tests, Leitfaden oder Spec-Beispielen. Gegenmittel: Suchbefehle in M0.13, Schritt 1, für
   Schiebeweiten die Prüfung in M0.6, Schritt 6.
4. **Falsche Etappe einer Testdatei:** zu früh (die Datei schlägt in einer früheren Etappe fehl) oder zu spät
   (ein Test läuft erst spät). Gegenmittel: M0.13, Schritt 2.
5. **Regel ohne Test:** Teil 2.4 hat für eine Regel keinen einhaltenden oder verletzenden Test. Gegenmittel:
   M0.13, Schritt 3.

---

### Aufgabe M0.1: Etappen im Testgerüst und Ziel `win`

**Dateien:**
- Neu: `src/test/java/org/example/compiler/testing/Stage.java` (Annotation)
- Neu: `src/test/java/org/example/compiler/testing/StageCondition.java` (JUnit `ExecutionCondition`)
- Neu: `src/test/java/org/example/compiler/testing/Stages.java` (Lesen und Vergleichen)
- Neu: `src/test/java/org/example/compiler/testing/StagesTest.java`
- Neu: `src/test/resources/ipp/current-stage.txt` mit genau der Zeile `M0`
- Ändern: `src/test/java/org/example/compiler/frontend/ipp/IppSourceFileTest.java`
- Ändern: `src/test/java/org/example/compiler/frontend/ipp/IppLexerTest.java`,
  `src/test/java/org/example/compiler/frontend/ipp/IppLexerTokenTest.java` (je `@Stage("M1")` an der Klasse)
- Ändern: `src/test/resources/ipp/README.md`, alle 101 `.ipp`-Dateien unter `src/test/resources/ipp/`

**Schnittstellen:**
- Erzeugt: `@Stage(String value)` (Ziel `TYPE` und `METHOD`, `@ExtendWith(StageCondition.class)` als
  Meta-Annotation), `Stages.parse(String text) : int` (`"M0"` → 0 … `"M12"` → 12, sonst
  `IllegalArgumentException`), `Stages.current() : int` (liest `current-stage.txt` vom Test-Classpath unter
  `/ipp/current-stage.txt`), `Stages.ofFile(List<String> lines) : int` (Etappe einer `.ipp`-Datei).
- Regel für `Stages.ofFile`: Der *Kopfkommentar* sind die Zeilen vom Dateianfang bis vor die erste Zeile, die
  weder leer ist noch (nach `strip()`) mit `//` beginnt. Darin steht genau eine Zeile, die nach `strip()` mit
  `// stage: ` beginnt; der Rest ist eine Etappe für `Stages.parse`. Fehlt sie, steht sie zweimal oder ist der
  Rest ungültig, wirft `ofFile` eine `IllegalStateException` mit dem Grund. Der Test der Datei schlägt dann fehl
  (Fehler des Testgerüsts, nicht übersprungen).
- Regel für `IppSourceFileTest` (Entwurf 5): Phase `LEXER` läuft für jede Datei, wenn `Stages.current() >= 1`;
  Phase `PREPROCESSOR` läuft für jede Datei, wenn `Stages.current() >= 2`. Sonst, und in den Phasen `PARSER` und
  `ANALYZER` immer, wird die Datei mit `Assumptions.abort("stage M<d> is later than current stage M<c>")`
  übersprungen, wenn ihre Etappe größer ist als `Stages.current()` (`<d>` und `<c>` sind Platzhalter). Die
  Etappe wird **vor** jeder Phase gelesen, damit eine fehlende Kennzeichnung auch in übersprungenen Phasen
  auffällt.
- Regel für `StageCondition`: Ein Test ist deaktiviert, wenn die `@Stage(x)` seiner Klasse oder seiner Methode
  später ist als die aktuelle Etappe (`Stages.parse(x) > Stages.current()`); Grund
  `"stage x is later than current stage M<c>"` (`x` und `<c>` sind Platzhalter). Ohne `@Stage` an Klasse und
  Methode läuft der Test immer (F69 A).

- [ ] **Schritt 1: Fehlschlagenden Test schreiben** – `StagesTest` mit
  ```java
  @Test void parsesStages() { assertEquals(0, Stages.parse("M0")); assertEquals(12, Stages.parse("M12")); }
  @Test void rejectsOtherText() { assertThrows(IllegalArgumentException.class, () -> Stages.parse("M13"));
                                  assertThrows(IllegalArgumentException.class, () -> Stages.parse("m1")); }
  @Test void readsStageFromHeaderComment() {
    assertEquals(4, Stages.ofFile(List.of("// Feature: casts (spec 4.1)", "// stage: M4", "", "fn f() {}"))); }
  @Test void rejectsMissingStage() {
    assertThrows(IllegalStateException.class, () -> Stages.ofFile(List.of("// Feature: x", "fn f() {}"))); }
  @Test void ignoresStageBelowCode() {
    assertThrows(IllegalStateException.class, () -> Stages.ofFile(List.of("fn f() {}", "// stage: M4"))); }
  @Test void rejectsTwoStages() {
    assertThrows(IllegalStateException.class, () -> Stages.ofFile(List.of("// stage: M4", "// stage: M5"))); }
  ```
- [ ] **Schritt 2: Laufen lassen.** `./gradlew test --tests org.example.compiler.testing.StagesTest` → schlägt
  fehl (Klasse `Stages` fehlt, Kompilierfehler).
- [ ] **Schritt 3: `Stages`, `Stage`, `StageCondition` schreiben** nach den Schnittstellen oben;
  `current-stage.txt` mit `M0` anlegen.
- [ ] **Schritt 4: Laufen lassen.** Derselbe Befehl → `BUILD SUCCESSFUL`, 6 Tests bestanden.
- [ ] **Schritt 5: `IppSourceFileTest` umstellen:** Etappen-Regel aus den Schnittstellen; `TARGET` wird
  `TargetTriple.parse("x86_64-pc-windows-msvc")` (Entwurf 4.1, Zeile *Ziel der Phasen-Tests*; Spec 16.2:
  `Target` = `win`, `Arch` = `x86_64`); Javadoc der Klasse auf Deutsch mit dem Verweis auf Entwurf 5.
  `@Stage("M1")` an `IppLexerTest` und `IppLexerTokenTest`.
- [ ] **Schritt 6: Jede `.ipp`-Datei kennzeichnen.** Je Datei die späteste Etappe ihrer Sprachmittel nach der
  Tabelle in Entwurf 5 bestimmen (z.B. eine Datei, die außer Tokens kein Sprachmittel benutzt → `M1`;
  Präprozessor-Direktiven → mindestens `M2`; Funktionen → mindestens `M4`; Klassen → mindestens `M6`; unter
  `programs/` → mindestens `M7`). Fehlt ein Sprachmittel in der Tabelle von Entwurf 5, ist das eine Lücke
  (Teil 2.1); bis zur Antwort bekommt die Datei `// stage: M12`. Dann `// stage: M<n>` in den Kopfkommentar schreiben. Dateien mit
  `#switch-start Target` (`valid/preprocessor.ipp`, `invalid/preprocessor/switch.ipp`,
  `invalid/preprocessor/unterminated_switch.ipp`) auf das Ziel `win` prüfen: Markierungen und Kommentare
  müssen für den Zweig `#case(win)` stimmen.
- [ ] **Schritt 7: README anpassen** (`src/test/resources/ipp/README.md`): Satz über
  `x86_64-unknown-linux-gnu` durch das Ziel `Target` = `win`, `Arch` = `x86_64` ersetzen; neuer Abschnitt
  *Stages* mit der Regel für `// stage:`, dem Kopfkommentar, `current-stage.txt`, `@Stage` für Java-Tests und
  den Gründen für Überspringen (Entwurf 5); die übrige README nach Entwurf 3.2 überarbeiten (Regeln 2 bis 8,
  z.B. keine Regel nur über einen Vergleich wie "(like `javac`)"). Kopf der Datei mit Zweck und Verbindlichkeit *beschreibend*
  (Entwurf 3.2, Regel 9).
- [ ] **Schritt 8: Prüfbefehl.** `./gradlew test` → `BUILD SUCCESSFUL`; im Bericht unter
  `build/reports/tests/test/index.html` 0 Fehlschläge; `IppLexerTest` und `IppLexerTokenTest` deaktiviert,
  alle Phasen-Tests übersprungen. Probe: `current-stage.txt` kurz auf `M1` setzen → `IppLexerTest` und
  `IppLexerTokenTest` laufen und schlagen fehl, die Lexer-Phase von `IppSourceFileTest` läuft für jede Datei
  (keine feste Anzahl von Fehlschlägen); danach wieder `M0`.
- [ ] **Schritt 9: Prüfung der README und der geänderten Kopfkommentare aller `.ipp`-Dateien** (Globale
  Vorgaben, *Prüfung pro Aufgabe*), dann Commit
  `Tests: stage marks for .ipp files and Java tests, phase tests target win`.

### Aufgaben M0.2, M0.3 und M0.5 – M0.12: Spec, Tests und Leitfaden je Kapitel

Jede dieser Aufgaben hat dieselben Schritte. Was sie betrifft, steht in der Tabelle darunter.

- [ ] **Schritt 1: Spec schreiben.** Die genannten Antworten und Zeilen aus Entwurf 4 / 4.1 als Regeln in die
  genannten Spec-Abschnitte schreiben, den vorhandenen Text dieser Abschnitte nach Entwurf 3.2 überarbeiten
  (feste Formulierungen, Begriffe aus Spec 0, Beispiel und Gegenbeispiel mit `// error: …` / `// warning: …` /
  `// output: …` / `// undefined behaviour`, Klarstellungen, Grenzen, Tokens je in eigenem Backtick-Paar).
  Widerspricht der vorhandene Text einer Antwort, gilt die Antwort. Eine Stelle, die keine Antwort und kein
  Satz aus Entwurf 4 / 4.1 eindeutig macht, wird eine Lücke (Teil 2.1).
- [ ] **Schritt 2: Tests schreiben.** Je neue oder geänderte Regel mindestens eine einhaltende Datei bzw. Zeile
  und eine verletzende markierte Zeile (Ausnahmen Entwurf 3.2, Regel 7). Vorhandene Testdateien in alter
  Schreibweise umstellen. Etappe jeder Datei nach Globale Vorgaben. Die Zeile einer erwarteten Meldung folgt der
  Spec (bis M0.12: `src/test/resources/ipp/README.md`, Abschnitt *Where an error is reported*).
- [ ] **Schritt 3: Leitfaden anpassen.** Genannte Seiten auf die neue Spec bringen; keine Regel ohne Spec.
- [ ] **Schritt 4: Zuordnung eintragen.** Je Regel eine Zeile in Teil 2.4.
- [ ] **Schritt 5: Prüfbefehl** `./gradlew test` → `BUILD SUCCESSFUL`.
- [ ] **Schritt 6: Prüfen.** Ein neu gestarteter Unteragent bekommt jede geänderte Datei vollständig (Spec,
  Leitfaden-Seiten, geänderte Testdateien), dazu die Spec und den ganzen Entwurf, keine Zusammenfassung der
  Sitzung, und zusätzlich die genannten Antworten im Wortlaut des Fragen-Dokuments. Er meldet (a) jede Regel, die etwas
  anderes sagt als ihre Antwort, (b) jede Stelle mit zwei Lesarten, (c) jede Regel ohne Test in Teil 2.4,
  (d) Leitfaden-Sätze ohne Spec-Regel, (e) jeden Satz, den der Absatz **Abgrenzung** dieser Zeile oder die Globale
  Vorgabe *Nicht in M0* ausschließt. Behandeln nach Globale Vorgaben, *Prüfung pro Aufgabe*.
- [ ] **Schritt 7: Commit** `Spec <Abschnitte>: <Thema> (M0)` (`<Abschnitte>` und `<Thema>` sind Platzhalter).

| Aufgabe | Spec | Inhalt (Antworten und Zeilen) | Leitfaden |
|---|---|---|---|
| **M0.2** Rahmen | Kopf, neu Spec 0 | Kopf mit Zweck und Verbindlichkeit *verbindlich* (Entwurf 3.2, Regel 9); Markdown-Hinweis zu `\|` (Regel 11); Spec 0 *Terms*: jeder Fachbegriff der Spec (mindestens *object reference*, *reference parameter*, *type parameter list*, *type argument list*, *variable type list*, *module*, *package*, *owned array*, *runtime error*) und die festen Formulierungen aus Entwurf 3.2, Regel 2, mit *stops the program with a runtime error* = Meldung auf der Fehlerausgabe und Exit-Code 70 (Entwurf 4.1, Zeile *Laufzeitfehler*; F34 A, F46 A, F60 Teil 2 A); unter *runtime error* steht die vollständige Liste der Fälle ("exactly the following cases"): ein Zyklus bei der statischen Initialisierung (Zeile *Laufzeitfehler*, mit der Klarstellung aus F36 A), zu wenig Speicher für `new` und ein Thread kann nicht gestartet werden (F46 A), ein Schreibvorgang, den eine eingebaute Funktion (Spec 17, z.B. `print`) oder eine Funktion der Standardbibliothek ausführt, schlägt fehl – jede Ausgabe: Standardausgabe, Fehlerausgabe und, falls die Standardbibliothek Dateien schreibt, Dateien (F46 A, F75 Teil 1 A), der Stack eines Threads reicht nicht (F73 A); dazu: Schlägt das Schreiben der Meldung selbst fehl, endet das Programm mit Exit-Code 70 ohne Meldung (F75 Teil 2 A); ruft ein Modul außerhalb der Standardbibliothek eine mit `import_from` gebundene Funktion auf und schlägt deren Schreibvorgang fehl, ist das kein Laufzeitfehler, das Programm bekommt den Rückgabewert, auch wenn ein Modul der Standardbibliothek die Funktion bindet und mit `export` weitergibt (F75 Teil 3 A, F76 A); Regel für Nummern neuer Abschnitte. | `index.html` (Begriffe) |
| **M0.3** Lexik | 1, 2.1 – 2.10 | Entwurf 4: Tabellen *Neue Schlüsselwörter*, *Neue Tokens für Operatoren*, *Shift nach rechts* (Lexer-Teil: kein Token `>>`, Klarstellung), Zeile *`3.`*; F4 (eigene Antwort), F51 (Teil 1 C, Teil 2 B, Teil 3 B; Bedeutung im Fragen-Dokument). | `basics.html`, `literals.html` |
| **M0.5** Typen | 3, 4 | F48 C (`cast<T>(x)`, `(T) x` entfällt); Zeile *Division* aus 4.1 mit F5 B und IEEE 754; F83 Teil 2 A (Typen des Bedingungsoperators `c ? a : b`). Legt die Spec dann nicht eindeutig fest, welchen Typ `c ? circle : shape` hat (ein Zweig vom Typ einer Unterklasse, der andere vom Typ der Oberklasse), ob Zweige vom Typ zweier Geschwisterklassen (`c ? circle : square`) ein Fehler sind und ob sich ein Literal-Zweig nach Spec 4.2 an den anderen Zweig anpasst (`c ? 1 : x` mit `i64 x`), wird jeder offene Punkt als neue Frage (nächste freie Nummer) vorgelegt und nicht entschieden. | `types.html`, `index.html` |
| **M0.6** Ausdrücke | 5, 6, 7, 9.1, 13.3 (nur F11) | Entwurf 4: Zeilen *Überladen*, *Neue Operatoren*, *Klammer-Pflicht*, *Shift nach rechts* (Parser-Teil); F1 A und C, F2 A, K2 B, F3, F43 A, F49, F50, F10 A mit Warnung (Bedeutung im Fragen-Dokument), F11 A; F37 A (Spec 5.3, Aufteilen der Kommandozeile); F83 Teil 1 A (Rangfolge und Auswertung des Bedingungsoperators `c ? a : b`, Entwurf 4, Zeile *Block-Kommentare und Bedingungsoperator `c ? a : b`*). Legt die Spec dann nicht eindeutig fest, ob neben dem Bedingungsoperator ein Operator ohne Rangfolge Klammern braucht (z.B. `a & b ? 1 : 2`, `c ? a \| b : d`), wird das als neue Frage (nächste freie Nummer) vorgelegt und nicht entschieden. In Schritt 6 prüft der Prüfer zusätzlich, dass keine Spec-Stelle, kein Test und kein Leitfaden-Beispiel Schiebeweiten maskiert (F3, F49). | `variables.html`, `statements.html` |
| **M0.7** Speicher | 3 (Zeile `T[]`), 6.3 (neu), 8, 9 | Entwurf 4: Zeilen *Speicher*, *Arrays mit eigenem Speicher*, *Array-Verweise*, *Arrays allgemein*, *Text*; 4.1 Zeile `str`; K3 A, F21 A, F22 A, F24 A, F25 A, F26 A, F27 A, F28 A, F44, F47 A mit Zusatz, F55, F56 A, F58 A; F46 A für `new`. F102 (Teil 1–3 A): Bedeutung von `defer` in Spec 6 (neuer Unterabschnitt) und Spec 8 (Zusammenspiel mit `delete`), Tests, Leitfaden. Der neue Unterabschnitt ist Spec 6.3 (Spec 0.4); Spec 2.3, die Liste der Anweisungen in Spec 6 und `basics.html` verweisen schon auf ihn (Nachtrag F102 nach M0.6). Entwurf 4, Zeile `defer`, fasst die Antworten zusammen. Was die Antworten nicht festlegen, wird als neue Frage (nächste freie Nummer, ab F103) vorgelegt und nicht entschieden. Zu prüfen sind mindestens: `defer` außerhalb einer Funktion (oberste Ebene, statische Initialisierung, Spec 10.6); die Reihenfolge der ausstehenden `defer` gegenüber der Auswertung des Werts von `return x;` (sieht oder ändert ein aufgeschobenes `delete` den zurückgegebenen Wert; `x` ist ein Platzhalter); `defer` direkt in einem Fall eines `switch` (Spec 6 kennt keine `switch`-Anweisung, `#case` aus Spec 16.3 wählt nur Text aus; zu prüfen ist, ob dazu etwas offen bleibt); `defer` als einzige Anweisung eines `if` ohne Block (Spec 6 verlangt einen Block als Rumpf; zu prüfen ist, ob das genügt); `defer` in einem Lambda (welcher Block gilt, ob ein `return` im Rumpf eines Lambdas, das in einem `defer`-Block steht, aus dem `defer` herausführt); `defer` in einem `defer`-Block (beantwortet: erlaubt, F102 Teil 3 A; offen kann nur sein, wann das innere läuft); was mit ausstehenden `defer` geschieht, wenn das Programm anders endet als durch das Verlassen des Rumpfs von `main` (z.B. über eine mit `import_from` gebundene Funktion wie `ExitProcess`), und ob ein `defer` den Exit-Code ändern kann (für einen Laufzeitfehler beantwortet: ausstehende `defer` laufen nicht, F102 Teil 3 A). Dazu, weil die Antworten `goto` nicht nennen: ein `goto` (Spec 6.1) aus einem `defer`-Block heraus, in einen hinein, aus einem Block mit ausstehendem `defer` heraus und über ein `defer` hinweg; und welche Anweisungen hinter `defer` ohne Block stehen dürfen (Deklaration einer lokalen Variable, Label, `goto`, ein weiteres `defer`). Ebenfalls zu prüfen: `defer` in einem `synchronized`-Block (Spec 14.3 gibt die Sperren auf jedem Weg aus dem Block frei; laufen ausstehende `defer` vor oder nach dem Freigeben?) und in einem `with`-Block (Spec 11); eine aufgeschobene Anweisung, die einen Namen benutzt, der im selben Block erst nach dem `defer` deklariert wird (F102 Teil 2 A: Werte werden erst gelesen, wenn sie läuft; Gültigkeitsbereich nach Spec 5.1). | `arrays.html`, `pointers.html`, `statements.html` (Abschnitt zu `defer`), `reference.html` (Zeile `defer`) |
| **M0.8** Klassen | 10, 11 | Destruktor (Entwurf 4, Zeile *Speicher*; F23 A); F8 Teil b (Feld und Methode gleichen Namens); Downcasts in 10.7 mit `cast<T>(x)` (F48); statische Initialisierung F36 A, F38 A, F60 Teil 2 A, Zyklus = runtime error (4.1 Zeile *Laufzeitfehler*). | `classes.html` |
| **M0.9** Generics | neu Spec 19 | Entwurf 4, Zeile *Generics*; 4.1 Zeilen *Generische Methoden*, *Prüfen generischer Rümpfe*; F12 B, F13 Teil a A und Teil b A, F14 A und D, F15 A und F16 A (F70 A: in M0, obwohl der Entwurf sie bei 4.1, Zeile *Thread*, nennt), F17 A, F40 A, F41 A, F42 A, F52, F57. **Abgrenzung:** kein Satz, dass `Thread` generisch ist oder ein Feld `A... args` hat (4.1, Zeile *Thread*, M11). **Übernahme aus M0.5:** Spec 4.1 zählt die Ausnahmen von „gleicher Typ“ abschließend auf; für Argumente zu Parametern vom Typ eines Typparameters (F14) und für `args...` (F17) braucht Spec 4.1, erste Tabelle, eine weitere Ausnahme oder den Satz, dass der Typ des Parameters nach dem Einsetzen der Typargumente gilt, sonst widerspricht die Liste Spec 19. **Übernahme aus M0.6:** Spec 5.4 sagt nicht, ob `fn <T> f(T x)` und `fn <U> f(U x)` "the same parameter types" haben (Umbenennen der Typparameter; Entwurf 4.1 regelt es nur für geerbte generische Methoden); Spec 19 muss das klären, ebenso wie Typargumente aus einem Literal-Argument abgeleitet werden (Spec 5.4, Schritt 3; F96 Teil 4) und welchen Wert eine lokale Variable ohne Startwert vom Typ eines Typparameters (`T x;`) hat (Spec 5.1 nennt nur die übrigen Typen). | neu `generics.html`, Navigation in allen Seiten |
| **M0.10** Module | 12 | Entwurf 4, Zeile *Module*; 4.1 Zeile `export import`; F30 A, F31 A, F53, F54, F59 A, F63 A, F64 A, F66 A, F67 A, F68 A. **Abgrenzung:** nichts aus 4.1, Zeile *Import der Standardbibliothek*, und kein Satz, dass `print` in `std.io` steht (M5). Beispiele der Zeile *Module*, die `print`, `println` oder `std.io` nennen, werden in M0 mit Modulen des Programms geschrieben (z.B. `import helper from "util.ipp";`); die Regeln selbst kommen vollständig hinein. Für `import <std.ipp>;` steht das Beispiel mit Platzhaltern nach Entwurf 3.2, Regel 5 (`std.m.f();`, wobei `m` und `f` Platzhalter sind); eine Testdatei prüft nur, dass `import <std.ipp>;` angenommen und `import <std.ipp> as std;` abgelehnt wird (F30). Mehrdatei-Tests unter `programs/` umstellen (Etappe nach Globale Vorgaben, mindestens M7). | `modules.html`, `classes.html` |
| **M0.11** Funktionen, Threads | 13, 14 | Entwurf 4, Zeilen *Referenzparameter*, *Funktionszeiger*, *Threads*; F6 A, F7 A, F8 Teil a A, F9 A, F20 C (Satz zu `++` in Spec 14.2 anpassen), F39 A. Entwurf 4 kommt ganz in M0, also auch die Zeile *Threads*: Beispiel `new Thread(&add, ref total, 5)`, Methode `join()`, Ergebnisse über Referenzparameter, `new Thread(…)` ist über Generics möglich (ohne die Form von `Thread`), Data Race ist undefiniertes Verhalten; das Beispiel in Spec 14.1 bekommt `ref total`. Dazu der `run/`-Test zu Spec 0.2, *runtime error*, Fall 5 (Stack-Überlauf, F73 A): eine Funktion, die sich ohne Ende selbst aufruft und das Ergebnis des Aufrufs benutzt (z.B. `return f(n + 1) + 1;`), damit das Backend mit `-O1` den Aufruf nicht entfernen kann; erwartet Exit-Code 70 (Teil 2.4). **Abgrenzung:** der Ort von `Thread` (F19 B, F62 Teil 2 A) kommt erst in M5 mit 4.1, Zeile *Import der Standardbibliothek*; die übrige API (4.1, Zeile *Thread*; F18 A) erst in M11 (F71 A). Testdateien, die `Thread` benutzen, bekommen in M5 die Zeile `import Thread from <std/thread.ipp>;`, wie Testdateien mit `print` (Entwurf 5, Zeile M5). Spec 14.1 behält den Hinweis, dass die übrige API noch nicht festgelegt ist, mit Verweis auf Spec 18. **Übernahme aus M0.6:** `variables.html` (Abschnitt *Reference parameters*) zeigt noch `swap(x, y)` ohne `ref`, und Spec 13.1 sagt noch "is a reference to the caller's variable"; beides mit F6 A umstellen. | `pointers.html`, `threads.html`, `variables.html` (Abschnitt *Reference parameters*) |
| **M0.12** Rest | 5.1 (oberste Ebene), 15, 16, 18, neu Spec 20 | 4.1 Zeile `DLL_PATH` (ändert Spec 15), Entwurf 4 Zeilen *`import_from`* und *Präprozessor*; F32 A, F35 A, F45 A, F60 Teil 1 A. Spec 18: Punkte 2 bis 7 streichen; Punkt 1 auf die übrige API von `Thread` kürzen (außer `join()` und Ergebnissen über Referenzparameter; bleibt bis M11; der Teil zum ungeschützten Zugriff ist durch F20 beantwortet); Punkt 8: Re-Export streichen; offen bleibt nur, was über Entwurf 4, Zeile *Module*, F54 und F59 hinaus festzulegen ist (Entwurf 4.1, Zeile *Standardbibliothek*, M5); Verweise auf gestrichene Punkte ersetzen (Entwurf 5, Zeile M0). Spec 20 *Diagnostics*: Regeln für die Zeile einer Meldung aus der README und 4.1 Zeile *Folgefehler des Parsers* samt der Überspring-Regel aus Entwurf 6.2 (Parser, nach einem Syntaxfehler: bis einschließlich zum nächsten `;` oder bis vor das nächste `}`), ausgeschrieben ohne Verweis auf den Entwurf; die README verweist danach auf Spec 20 und ergänzt die Folgefehler-Regel. Dazu der `run/`-Test zu Spec 0.2, *runtime error*, 3. Klarstellung (F75 Teil 3 A): Ein Modul bindet `WriteFile` aus `kernel32.dll` mit `import_from` und ruft es mit einem ungültigen Handle auf; erwartet kein Laufzeitfehler, das Programm wertet den Rückgabewert aus (Teil 2.4). F82 Teil 2 in Spec 16: Spec 16.1 an Spec 2.1, 2. Klarstellung angleichen (Kommentare dürfen vor dem Namen einer Direktive stehen, auch ein Block-Kommentar, der auf einer früheren Zeile beginnt; ein Zeilenumbruch in einem Block-Kommentar beendet die Direktive); die Fortsetzung mit `\` (F35 A) so schreiben, dass ein `\` in einem Kommentar keine Direktive fortsetzt (Spec 2.1: jedes Zeichen eines Kommentars wird überlesen). Ob vor einer Direktive Tabs stehen dürfen, ist F84 (offen, Teil 2.1). **Abgrenzung:** Spec 17 bleibt unverändert. | `preprocessor.html`, `reference.html` |

### Aufgabe M0.4: Neue Token-Arten (nach M0.3)

**Dateien:** Ändern `src/main/java/org/example/compiler/frontend/ipp/IppTokenKind.java`,
`src/test/java/org/example/compiler/frontend/ipp/IppLexerTokenTest.java`.

**Schnittstellen:** Erzeugt die Enum-Konstanten aus Entwurf 4, Tabellen *Neue Schlüsselwörter* und *Neue Tokens
für Operatoren*: `DELETE("delete")`, `REF("ref")`, `CAST("cast")`, `PRIMITIVE_TYPE("primitive_type")`,
`PRIMITIVE_NUM("primitive_num")` (Schlüsselwörter mit Text, wie `UNSAFE_CAST("unsafe_cast")`) und `PIPE`,
`CARET`, `TILDE`, `LESS_LESS`, `AMPERSAND_EQUAL`, `PIPE_EQUAL`, `CARET_EQUAL`, `LESS_LESS_EQUAL`, `ELLIPSIS`,
`LESS_LESS_LESS`, `LESS_LESS_LESS_EQUAL`, `DOLLAR` (mit `null` wie die übrigen Operatoren). Es gibt **keine**
Token-Art für `>>`, `>>=`, `>>>`, `>>>=` (Entwurf 4, *Shift nach rechts*). Jede Konstante bekommt einen kurzen
deutschen Javadoc mit Beispiel, wie die vorhandenen.

- [ ] **Schritt 1: Tests schreiben** in `IppLexerTokenTest` (Klasse trägt `@Stage("M1")`, läuft also erst ab
  M1): je Schlüsselwort `assertSingleToken("<wort>", <ART>)`; je Operator `assertSingleToken`; dazu
  `kinds("a >> b")` = `IDENT, GREATER, GREATER, IDENT, EOF`, `kinds("a >>= b")` =
  `IDENT, GREATER, GREATER_EQUAL, IDENT, EOF`, `kinds("a >>> b")` = `IDENT, GREATER, GREATER, GREATER, IDENT, EOF`,
  `kinds("a <<<= b")` = `IDENT, LESS_LESS_LESS_EQUAL, IDENT, EOF`, `kinds("<A...>")` =
  `LESS, IDENT, ELLIPSIS, GREATER, EOF`, `kinds("$0 - $39")` = `DOLLAR, INT_LITERAL, MINUS, DOLLAR, INT_LITERAL, EOF`.
  Vorhandene Tests, die einem Ergebnis aus Entwurf 4 widersprechen, werden angepasst (Entwurf 3.1, Punkt 3).
- [ ] **Schritt 2: Laufen lassen.** `./gradlew compileTestJava` → Kompilierfehler (Konstanten fehlen).
- [ ] **Schritt 3: Konstanten in `IppTokenKind` ergänzen.** Den Lexer nicht ändern (das ist M1).
- [ ] **Schritt 4: Prüfbefehl** → `BUILD SUCCESSFUL`. Probe mit `current-stage.txt` = `M1`: Die neuen Tests
  laufen und schlagen fehl, weil der Lexer sie noch nicht kennt; danach wieder `M0`.
- [ ] **Schritt 5: Commit** `IppTokenKind: keywords and operator tokens from design section 4`.

### Aufgabe M0.13: Abschluss von M0

- [ ] **Schritt 1: Alte Schreibweise suchen.** Jeder Befehl liefert keine Zeile, außer in Gegenbeispielen mit
  `// error: …` bzw. `// expect-error` und (erster Befehl) in Funktionszeiger-Typen wie `@fn i32 (i32) g`:
  ```bash
  grep -rnE "\((i8|i16|i32|i64|u8|u16|u32|u64|f32|f64|chr|bool|str)\) *[A-Za-z0-9(]" src/test/resources/ipp src/main/java/org/example/compiler/frontend/ipp
  grep -rnE "(^|>)\s*(export )?import [a-z_.]+( as [a-z_]+)?;" src/test/resources/ipp src/main/java/org/example/compiler/frontend/ipp
  grep -rnE "[=(,] *\([A-Z][A-Za-z0-9_]*\) *[a-z(]" src/test/resources/ipp src/main/java/org/example/compiler/frontend/ipp
  grep -rnE "#if\b|std\.lang|std/lang" src/test/resources/ipp src/main/java/org/example/compiler/frontend/ipp
  ```
  Außerdem die Begriffe aus Spec 0 (Klarstellung zu *object reference* in Spec 0.2, Begriff *starting value*,
  Klarstellung zu *error* in Spec 0.1). Der erste Befehl entfernt in jeder Zeile zuerst die erlaubten Begriffe
  *object reference*, *reference parameter* und den Dateinamen `reference.html` und sucht dann das Wort
  *reference* (Groß- und Kleinschreibung egal); die Zeilennummern bleiben dabei erhalten:
  ```bash
  for f in src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md src/main/java/org/example/compiler/frontend/ipp/guide/*.html; do sed -E 's/object references?|reference parameters?|reference\.html//gI' "$f" | grep -niwE "references?" | sed "s|^|$f:|"; done
  grep -niE "initial value|compile-time error|reference or copy" src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md src/main/java/org/example/compiler/frontend/ipp/guide/*.html
  ```
  Der Bauende prüft jeden Treffer von Hand. Jeder Treffer außerhalb von Spec 0 ist ein Fund. **Ausnahme:** Ist ein
  erlaubter Begriff über einen Zeilenumbruch getrennt (`object` am Ende einer Zeile, `reference` am Anfang der
  nächsten), ist der Treffer kein Fund; das prüft der Bauende ebenfalls von Hand.
- [ ] **Schritt 2: Etappen prüfen.** Ein Unteragent prüft für jede `.ipp`-Datei die Etappe gegen Entwurf 5 und
  meldet Abweichungen; der Bauende korrigiert sie.
- [ ] **Schritt 3: Zuordnung prüfen.** Ein Unteragent geht jede Regel der Spec durch und meldet jede, die in
  Teil 2.4 fehlt oder keinen Test hat; der Bauende ergänzt Tests.
- [ ] **Schritt 4: Unmissverständlichkeit, Runden 2 und 3** nach Entwurf 3.2, *Prüfung* Punkt 3, über alle in
  M0 geänderten Texte (Spec, README, Leitfaden, dieser Plan, Kopfkommentare der Testdateien). M0 verlangt
  *ohne offene Funde* (Entwurf 3.2, Prüfung Punkt 3).
- [ ] **Schritt 5: Prüfung am Ende der Etappe** nach Entwurf 3.1, Punkt 4: mindestens zwei voneinander
  unabhängige Unteragenten prüfen Spec, Tests und Leitfaden gegen Entwurf 4, 4.1 und die Antworten; nach
  Korrekturen prüft ein neuer Unteragent die geänderten Stellen.
- [ ] **Schritt 6: Lücken vorlegen.** Jede Zeile aus Teil 2.1 dem Besitzer vorlegen (K4 A).
- [ ] **Schritt 7: Fertig-Kriterium** aus Entwurf 5, Zeile M0, abhaken; Teil 1 auf *M0 fertig* setzen,
  `current-stage.txt` bleibt `M0`, bis M1 beginnt.
- [ ] **Schritt 8: Push** `git push origin ipp-reference` (Entwurf 3, *Pushen*).
