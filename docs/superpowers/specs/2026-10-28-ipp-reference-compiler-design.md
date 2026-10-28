# Referenz-Compiler für i++ – Entwurf

Stand: 28.10.2026 · Branch: `ipp-reference`

## 1. Worum es geht

Auf dem Branch `ipp-reference` entsteht ein **vollständiger Compiler für i++**: vom Quelltext bis zu einer
lauffähigen Windows-`.exe`. Der Branch ist eine **Referenz**: Der Besitzer des Projekts programmiert seinen
eigenen Compiler auf einem anderen Branch weiter und übernimmt von hier, was ihm gefällt. Daraus folgt:

- Der Code muss **lesbar und nachvollziehbar** sein, nicht maximal schnell oder clever.
- Jede Stufe muss **für sich verständlich** sein, damit man sie einzeln übernehmen kann.
- Der Code folgt dem **Stil des Besitzers** (Abschnitt 9).

Es wird **alles selbst gebaut**, auch Objektdatei-Schreiber, Linker und Laufzeit. Die einzige Verbindung nach
außen ist `kernel32.dll` von Windows, die das fertige Programm zur Laufzeit lädt.

## 2. Ziele, Nicht-Ziele, Anti-Ziele

**Ziele**
- **Oberste Priorität: keine Abweichung von der Spezifikation.** `ipp-Specification.md` ist verbindlich. Der
  Compiler nimmt genau die Programme an, die die Spec erlaubt, lehnt genau die ab, die sie verbietet, und
  übersetzt jedes Programm mit genau dem Verhalten, das sie beschreibt. Geht diese Priorität gegen eine andere
  (Termin, Bequemlichkeit, Leistung), gewinnt die Spec. Wie das abgesichert wird, steht in Abschnitt 3.1.
- Die ganze Sprache aus `ipp-Specification.md` (inklusive der Entscheidungen aus Abschnitt 4) wird übersetzt.
- Ziel ist Windows x86-64: PE32+-Programme, die ohne weitere Dateien laufen.
- Für jede Sprachregel gibt es Tests, für jedes Sprachmittel ein Programm, das als `.exe` läuft und geprüft wird.
- Die vorhandenen Interfaces (`frontend`, `ir`, `middleend`, `backend`, `object`, `linker`, `driver`) werden
  umgesetzt. Wo sie nicht reichen, werden sie geändert, und die Änderung wird begründet.

**Nicht-Ziele** (vorerst)
- Linux, macOS, ELF, Mach-O, ARM. Die Architektur lässt Platz dafür, gebaut wird es nicht.
- Debug-Informationen (PDB/DWARF), inkrementelles Kompilieren, IDE-Unterstützung.
- Aggressive Optimierung. Es gibt eine kleine Pass-Pipeline (Abschnitt 6.6), mehr nicht.

**Anti-Ziele** – das wäre ein Fehlschlag, auch wenn es funktioniert:
- fremde Werkzeuge oder Bibliotheken: kein LLVM, kein externer Assembler oder Linker, keine C-Laufzeit, keine
  neuen Gradle-Abhängigkeiten außer JUnit
- Code, den ein Einsteiger nicht nachvollziehen kann (Tricks ohne Erklärung, unnötige Abstraktionen)
- **jede Abweichung von der Spezifikation**, auch eine markierte oder begründete. Ein Verhalten, das nur im
  Javadoc oder in diesem Dokument steht und nicht in der Spec, gilt als Abweichung.
- Entscheidungen über das Verhalten von Programmen, die der Bauende allein trifft. Füllt eine Lücke der Spec
  das Verhalten, entscheidet der Besitzer, und die Entscheidung kommt in die Spec, bevor sie gebaut wird.

## 3. Rahmen

- Java 21, Gradle, Paket `org.example.compiler`. Tests mit JUnit 5.
- Basis ist der Stand von `0-String-UTF8-UTF16-Numbers`, inklusive des unfertigen `IppLexer` und `FileSource`
  des Besitzers (Commit `1ae5caa`).
- Ausführbare Programme werden nur unter Windows gestartet. Tests, die eine `.exe` ausführen, sind auf anderen
  Systemen übersprungen (`@EnabledOnOs(WINDOWS)`).
- Gepusht wird nach jeder abgeschlossenen Etappe nach `origin/ipp-reference`.

## 3.1 Spec-Treue: wie sie abgesichert wird

1. **Die Spec zuerst.** Was gebaut wird, steht vorher in der Spec. Gibt es dort eine Lücke (das Verhalten ist
   nicht festgelegt, oder zwei Stellen widersprechen sich), wird nicht weitergebaut, was davon abhängt. Die
   Lücke wird gesammelt und dem Besitzer vorgelegt. Seine Antwort kommt in die Spec, erst danach in den Code.
   Unabhängige Teile laufen in der Zwischenzeit weiter.
2. **Jede Regel hat Tests.** Zu jeder Regel der Spec gibt es mindestens einen Test, der sie einhält, und einen,
   der sie verletzt. Jeder Test nennt in seinem Kopfkommentar den Spec-Abschnitt. Eine Liste im Arbeitsplan
   ordnet Spec-Abschnitte ihren Tests zu, damit Lücken auffallen.
3. **Bei einem Widerspruch gewinnt die Spec.** Widerspricht ein vorhandener Test, ein Beispiel im Leitfaden
   oder eine Javadoc-Zeile der Spec, wird nicht die Spec angepasst, sondern das Gegenstück. Ist unklar, welche
   Seite richtig ist, entscheidet der Besitzer.
4. **Prüfung am Ende jeder Etappe.** Bevor eine Etappe gepusht wird, prüfen mehrere unabhängige Prüfer
   Implementierung, Tests und Leitfaden gegen die betroffenen Spec-Abschnitte. Sie suchen gezielt nach
   Abweichungen, auch nach Verhalten, das die Spec gar nicht vorsieht. Jeder Fund wird behoben oder als Lücke
   nach Punkt 1 vorgelegt. Eine Etappe mit offenen Abweichungen gilt nicht als fertig.
5. **Leitfaden und Spec bleiben gleich.** Der Leitfaden darf erklären und Beispiele geben, aber keine Regel
   enthalten, die nicht in der Spec steht.

## 4. Sprachänderungen, die zuerst nachgezogen werden

Die letzte Entwurfsrunde hat Entscheidungen getroffen, die noch nicht in Spec, Tests und Leitfaden stehen.
Etappe M0 trägt sie nach und stellt die bisherigen Beispiele um. (In allen Tabellen dieses Dokuments steht
`\|

| Thema | Entscheidung |
|---|---|
| Speicher | manuell: `new`/`delete`, Destruktor `~Name()`. `delete x;` tut bei `null` nichts und setzt `x` auf `null`. Andere Verweise sind danach undefiniert (Warnung, wo erkennbar). Destruktoren laufen von der Unterklasse zur Oberklasse, ohne Destruktor gibt es einen leeren. |
| Arrays: eigener Speicher | `i32[] s = {1, 2, 3};`, `u8[] t = u8"…";` (Länge aus dem Startwert) oder `u8[256] b;` (Länge angegeben, mit Nullen gefüllt). Eine längere angegebene Länge wird mit Nullen aufgefüllt. Lokal liegt der Speicher auf dem Stack, als Feld direkt im Objekt. Kein Zuweisen als Ganzes, kein `return`, kein `delete`. |
| Arrays: Verweis | `T[]` **ohne** Länge und ohne Startwert-Literal ist ein Verweis wie bei Objekten, anfangs `null`: Felder `u8[] pixels;`, spätes Zuweisen `x = new i32[5];`, Rückgabe `fn i32[] make()`, Parameter `fn sum(i32[] v)`. Ein Verweis kann auf ein Heap-Array (`new i32[n]`, `new i32[] {…}`, `new u8"…"`) oder auf ein übergebenes Array mit eigenem Speicher zeigen. `delete` über einen Verweis auf eigenen Speicher ist undefiniert (Warnung, wo erkennbar). |
| Arrays: allgemein | Der Index wird **nicht** geprüft. `.length` hat den Typ `i64`. |
| Text | `str` = UTF-16, `u8[]` = UTF-8. `str`-Literale stehen fest im Programm, `delete` darauf tut nichts. Zur Laufzeit erzeugte `str` gibt man mit `delete` frei. `==` auf `str` vergleicht **Adressen**, den Inhalt vergleicht eine Funktion der Standardbibliothek. |
| Überladen | wie Java: Funktionen, Methoden und Konstruktoren mit gleichem Namen und verschiedenen Parametern. Ein mehrdeutiger Aufruf ist ein Fehler. `&square` wählt die Überladung über den Zieltyp; ohne Zieltyp ist es bei mehreren Kandidaten ein Fehler. |
| Referenzen | Parameter `&T`, beim Aufruf immer `ref x`. `&synchronized T` / `&volatile T` gehören zum Typ und müssen genau passen. Normale Parameter können nicht `synchronized`/`volatile` sein. |
| Funktionszeiger | Aufruf nur `f(3)`. Methoden über `&(Klasse.methode)`: Das Objekt ist der erste Parameter, aufgerufen wird die Methode des tatsächlichen Objekts. |
| Generics | Java-Schreibweise `class Box<T>`, `fn <T> T first(T[] a)`, Einschränkungen `<T extends C implements (I, J)>`. Variable Typlisten `<A...>`, immer zuletzt und höchstens einmal, innerhalb nur als Ganzes weiterreichbar (`work(args...)`). Monomorphisierung, Typen werden aus den Argumenten abgeleitet. |
| Threads | `new Thread(&add, ref total, 5)` über Generics. `Thread` hat `join()`, Ergebnisse kommen über `ref`. Ein Data Race ist undefiniertes Verhalten. |
| Operatoren | Neu: `<<` `>>` `&` `\|` `^` `~`, dazu `&=` `\|=` `^=` `<<=` `>>=`, nur für Ganzzahlen. `>>` schiebt bei Typen mit Vorzeichen das Vorzeichen nach, zu große Schiebeweiten werden maskiert (wie Java). In Typlisten schließt `>>` zwei Listen. |
| Klammer-Pflicht | Rangfolge nur noch: unär · `* / %` · `+ -` · Vergleiche · `&&` *oder* `\|\|`. Alles andere muss geklammert werden. Gleiche Operatoren hintereinander sind erlaubt. Hinter `&` und `@` steht ein einzelner Name oder eine Klammer. |
| Präprozessor | Kein `#if`. Mehrzeilige Makros mit `\`. |
| Module | Re-Export mit `export import`. Die Standardbibliothek liegt beim Compiler (Paket `std`, reserviert), ein anderer Pfad per Option. |
| `import_from` | auch auf oberster Ebene (dann eine normale Funktion). In einer Klasse ist es eine statische Methode. |
| `3.` | bleibt erlaubt. |

**Neue Schlüsselwörter.** Es sind zwei getrennte Wörter, jedes ein eigenes Token:

| Schlüsselwort | Token-Art | Bedeutung |
|---|---|---|
| `delete` | `DELETE` | gibt ein Objekt, ein Heap-Array oder einen `str` frei: `delete x;` |
| `ref` | `REF` | kennzeichnet beim Aufruf ein Argument, das als Referenz übergeben wird: `swap(ref a, ref b)` |

**Neue Tokens für Operatoren.** Jede Zeile ist genau ein Token; die Zeichen stehen in Backticks, ohne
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

\|` für das Zeichen `|`, weil Markdown es sonst als Spaltengrenze liest.)

**Shift nach rechts.** Für `>>` und `>>=` gibt es **keine** eigene Token-Art. Der Lexer liefert `>>` als zwei
Tokens `GREATER GREATER` und `>>=` als `GREATER GREATER_EQUAL`. Der Parser setzt zwei Tokens zu einem Shift
zusammen, wenn sie laut `SourceSpan` direkt aneinander stehen (ohne Leerzeichen) und ein Ausdruck erwartet
wird. In einer Typliste wie `Box<Box<i32>>` bleiben es zwei schließende Klammern.

### 4.1 Vorschläge für Lücken der Spec

Diese Punkte hat die Spec bisher nicht festgelegt. Sie sind **Vorschläge an den Besitzer**. Mit der Freigabe
dieses Entwurfs gelten sie als seine Entscheidung und kommen in M0 als **normale Regeln** in die Spec, ohne
Sondermarkierung. Was er hier streicht oder ändert, wird so nicht gebaut.

| Thema | Entscheidung |
|---|---|
| `@p.x`, `&a[i]`, `&o.f` | Fehler nach der Klammer-Pflicht. Man schreibt `(@p).x`, `@(p.x)`, `&(a[i])`, `&(o.f)`. |
| Generics prüfen | wie Java: Der Rumpf wird einmal gegen die Einschränkungen geprüft (bei uneingeschränktem `T` geht `a + b` nicht). Primitive Typen sind als Typargument erlaubt. Generische Methoden sind nicht `abstract`, nicht `override`-bar und stehen nicht in Interfaces, denn bei einer Kopie pro Typ gibt es keinen vtable-Eintrag dafür (wie Templates in C++). |
| `Thread` | Eine generische Klasse `Thread<A...>` in `std.thread` speichert den Funktionszeiger und die Argumente als Feld `A... args`. Ein `ref`-Argument wird intern als Adresse gespeichert. Ein Feld vom Typ einer Typliste ist die einzige Erweiterung über "nur weiterreichen" hinaus, und nur die Standardbibliothek braucht sie. |
| Automatisch sichtbar | Das Modul `std.lang` ist in jedem Modul ohne `import` und ohne Präfix sichtbar, wie `java.lang`. Es enthält `print` und `Thread`. Alles andere braucht `import`. |
| `str` | `s.length` (`i64`) und `s[i]` (liefert `chr`, nur lesen). Es gibt kein `+`. Zusammensetzen und Vergleichen des Inhalts übernimmt `std.text`. Ein `str` kann `null` sein. |
| `export import` | Ein weitergegebenes Modul ist unter dem importierenden Modul erreichbar: `facade` mit `export import geometry.point;` → `facade.point.Point`. So bündelt `import std;` alles als `std.text.…`, `std.io.…`. |
| `DLL_PATH` | Ein Name ohne Ordner (`"kernel32.dll"`) ist eine System-DLL, die Windows beim Start sucht. Ein Pfad mit Ordner ist relativ zum Quellordner. Die Datei muss beim Kompilieren existieren und wird neben die `.exe` kopiert. In die Import-Tabelle kommt nur der Dateiname. Existiert die DLL beim Kompilieren, prüft der Compiler die Symbole gegen ihre Export-Tabelle. Tests benutzen nur System-DLLs. |
| Standardbibliothek | Die API von `std.*` entwirft die Referenz. Dazu gehören Zahl→Text-Umwandlungen für die Ausgabe-Tests. |
| Division durch 0 | bei Ganzzahlen undefiniertes Verhalten, wie in C (auf x86 bricht das Programm ab). Bei Gleitkomma IEEE 754. |
| `print` | schreibt den Text ohne Zeilenumbruch, es gibt zusätzlich `println`. Die Ausgabe ist UTF-16 auf die Konsole und UTF-8, wenn sie umgeleitet wird. |
| Laufzeitfehler | Die Fehler, die die Spec zur Laufzeit vorsieht (z.B. ein Zyklus bei der statischen Initialisierung), schreiben eine Meldung auf die Fehlerausgabe und beenden das Programm mit Exit-Code 70. |

## 5. Wie gebaut wird: erst ein Durchstich, dann in die Breite

Die Arbeit ist in Etappen geteilt. Jede endet mit grünen Tests und einem Push.

| Etappe | Inhalt | fertig, wenn |
|---|---|---|
| **M0** | Sprachänderungen aus Abschnitt 4 in Spec, Tests, Leitfaden, `IppTokenKind` | Spec/Leitfaden vollständig, Tests kompilieren |
| **M1** | Lexer vollständig, auf Basis von `IppLexer` | alle Lexer- und Token-Tests grün |
| **M2** | Präprozessor | alle Präprozessor-Tests grün |
| **M3** | **Durchstich:** `fn i64 main() { return 42; }` → `.exe` mit Exit-Code 42. Jede Stufe existiert in einfachster Form: Parser, AST, Analyzer, IR, Backend, COFF-Schreiber, Linker, Laufzeit-Einstieg, Treiber | End-to-End-Test grün |
| **M4** | Ausdrücke, alle Zahltypen, Casts, Variablen, Konstanten, Kontrollfluss, Labels/`goto`, Funktionen | zugehörige `.ipp`-Tests aller Phasen grün, Programme laufen |
| **M5** | Arrays, `str`, `u8[]`, `print`, Pointer, `main(argc, argv)`, `new`/`delete` für Arrays | dito |
| **M6** | Klassen: Felder, Methoden, Konstruktor, Destruktor, Vererbung, virtuelle Aufrufe, Interfaces, `static`/`unsafe_static`, Downcasts, `instanceof`, `with` | dito |
| **M7** | Module, Pakete, Sichtbarkeit, Import-Zyklen, Re-Export, Laden der Standardbibliothek | `programs/`-Tests laufen mit |
| **M8** | Generics inklusive Einschränkungen und variabler Typlisten | dito |
| **M9** | Referenzen (`ref`), Lambdas, Funktionszeiger, Methodenzeiger | dito |
| **M10** | `DLL_PATH`/`import_from` für beliebige DLLs | dito |
| **M11** | Threads, `synchronized`, `volatile`, threadsichere lazy Statics | dito |
| **M12** | Optimierungen für `-O1`/`-O2`, Warnungen vervollständigen, Aufräumen | alle Tests grün, Leitfaden nennt den Compiler |

Fortschritt und offene Punkte stehen in `docs/superpowers/plans/` (der Arbeitsplan zu diesem Entwurf).

## 6. Architektur

### 6.1 Ablauf

```
Quelldateien ──Lexer──> Tokens ──Präprozessor──> Tokens ──Parser──> AST (pro Modul)
  ──Analyzer (alle Module zusammen)──> geprüfter AST + Symbole/Typen
  ──IR-Generator──> IR (SSA, LLVM-ähnlich) ──Pass-Pipeline──> optimierte IR
  ──Backend x86-64──> Maschinencode ──COFF-Schreiber──> .obj
  ──Linker (mit Laufzeit-Objekt)──> .exe (PE32+, importiert kernel32.dll)
```

### 6.2 Frontend

- **Lexer:** Er wird aus dem vorhandenen `IppLexer` und `LexerState` fertiggestellt. Der Aufbau des Besitzers
  (Schalter über das erste Zeichen, Hilfsmethoden wie `number()` und `identifierKeyword()`) bleibt.
- **Präprozessor:** `IppPreprocessor` wie in Spec Abschnitt 16 beschrieben. Er arbeitet auf Tokens und gibt
  einen `TokenStream` zurück.
- **Parser:** rekursiver Abstieg. Ausdrücke laufen über eine kleine Rangfolge-Tabelle, die die Klammer-Pflicht
  durchsetzt: Wer zwei Operatoren ohne festgelegte Rangfolge mischt, bekommt einen Fehler. Fehler werden im
  Panic-Mode behandelt (bis `;` oder `}` überspringen).
- **AST:** unveränderliche Records unter `ipp.ast`, gruppiert in versiegelten Interfaces (`Declaration`,
  `Statement`, `Expression`, `TypeNode`). Jeder Knoten trägt seine `SourceSpan`.
- **Mehrere Module:** `Frontend`/`StagedFrontend` arbeiten bisher auf einer einzelnen Datei. Dazu kommt eine
  Ebene **Programm**: Ein `ModuleLoader` findet zu jedem `import` die Datei (im Quellordner oder in der
  Standardbibliothek), und Parser sowie Analyzer laufen über alle Module zusammen, weil Import-Zyklen erlaubt
  sind. Die Ein-Datei-API bleibt für die bestehenden Tests erhalten.

### 6.3 Analyzer

In dieser Reihenfolge, jeder Schritt in einer eigenen Klasse:
1. Deklarationen einsammeln (Module, Klassen, Funktionen, Konstanten, Labels), Doppelte melden.
2. Typen auflösen (Imports, Sichtbarkeit, Vererbung, Zyklen, `override`-Regeln).
3. Ausdrücke und Anweisungen typprüfen, inklusive Literal-Bereichen und `ref`.
4. Flussanalysen: Rückgabe auf jedem Pfad, `goto`-Regeln, mögliche `null`-Werte, Nutzung nach `delete`,
   bewiesene Downcasts, Zyklen bei statischer Initialisierung.
5. Generics: prüfen und für jede genutzte Typbelegung eine Instanz anlegen.

Das Ergebnis ist der AST plus Tabellen (Symbol → Deklaration, Ausdruck → Typ), die der IR-Generator liest.

### 6.4 Speicherlayout und Laufzeitmodell

Das hier ist Umsetzung, kein Sprachverhalten: Ein Programm kann diese Details nicht beobachten, außer über
undefiniertes Verhalten. Was beobachtbar ist, steht in der Spec (Abschnitt 4 und 4.1).

- **Objekte:** Ein Objekt beginnt mit einem Zeiger auf die vtable seiner Klasse. Danach folgen die Felder in
  Deklarationsreihenfolge, mit natürlicher Ausrichtung.
- **vtable:** Sie enthält Klassen-ID, Zeiger auf die Oberklassen-vtable (für `instanceof`), Destruktor,
  virtuelle Methoden und Zeiger auf die Interface-Tabellen.
- **Arrays auf dem Heap:** zuerst die Länge (`i64`), danach die Elemente. Eine Array-Variable zeigt auf die
  Elemente, die Länge liegt davor. Stack-Arrays liegen genauso im Stack-Rahmen.
- **`str`:** ein Zeiger auf einen Kopf aus Länge und Herkunft (Literal oder Heap), danach UTF-16-Einheiten.
  `delete` sieht an der Herkunft, ob es nichts zu tun gibt.
- **Heap:** `HeapAlloc`/`HeapFree` auf `GetProcessHeap()`.
- **Locks:** Eine `synchronized`-Variable hat direkt neben sich eine `CRITICAL_SECTION` (reentrant). Für
  Variablen ohne `synchronized`, die ein Block sperrt, gibt es eine feste Tabelle von Locks, die über die
  Adresse ausgewählt wird. Gesperrt wird in aufsteigender Adress-Reihenfolge, das ergibt die feste
  Sperr-Reihenfolge.
- **`volatile`:** wird nie in einem Register gehalten. Ein Schreibzugriff ist `xchg` (auf x86 ein
  vollständiger Speicherzaun), ein Lesezugriff ein normales `mov`.
- **Lazy Statics:** pro Klasse ein Zustand (0 = offen, 1 = läuft, 2 = fertig) und eine Init-Funktion. Ein Zugriff
  auf eine Klasse im Zustand 1 aus demselben Thread bricht mit einer Meldung ab. Gegen andere Threads schützt
  ein Lock pro Klasse.
- **Laufzeitfehler** (Verhalten siehe 4.1): Meldung über `WriteFile` auf `STD_ERROR_HANDLE`, dann
  `ExitProcess(70)`.

### 6.5 IR

- Die `ir`-Interfaces bekommen Implementierungen in `ir.impl`. Dazu kommt ein `IrPrinter` mit LLVM-ähnlicher
  Textform, für `--emit=ir` und zum Testen.
- Der IR-Generator legt jede lokale Variable mit `alloca` an. Ein `mem2reg`-Pass macht daraus SSA-Werte mit
  Phi-Knoten. So macht es Clang, und es hält den IR-Generator einfach.
- Generische Instanzen werden zu eigenen Funktionen mit eindeutigem Namen (Name Mangling, dokumentiert).

### 6.6 Mittelteil

`PassManager` mit `-O0`: `mem2reg`. Ab `-O1` kommen Konstantenfaltung, Entfernen toten Codes und das
Vereinfachen des Kontrollflusses dazu. Dafür werden der Dominatorbaum und eine Verifikation der IR gebaut.

### 6.7 Backend x86-64 (Windows)

- **Aufrufkonvention Win64:** Argumente in den Registern `rcx`, `rdx`, `r8`, `r9` bzw. `xmm0` bis `xmm3`, 32 Byte Shadow Space, Stack
  16-Byte-ausgerichtet, Rückgabe in `rax`/`xmm0`.
- **Befehlsauswahl:** pro IR-Befehl ein festes Muster, das virtuelle Register benutzt.
- **Registerzuteilung:** Linear Scan mit Auslagern auf den Stack.
- **Rahmen:** Prolog/Epilog mit `rbp`, gesicherte Register.
- **Ausgabe:** ein eigener **x86-64-Encoder** für die Bytes der Befehle. Dazu kommt ein `AsmPrinter` in
  Intel-Syntax, für `--emit=asm` und zum Nachvollziehen.

### 6.8 Objektdatei und Linker

- **COFF-Schreiber:** die Abschnitte `.text`, `.rdata`, `.data` und `.bss` mit Symbolen und Relokationen (`REL32`, `ADDR64`).
- **Linker:** Er liest die eigenen COFF-Dateien (Programm und Laufzeit), löst Symbole auf, ordnet die
  Abschnitte an, wendet Relokationen an und baut die **Import-Tabelle** für jede benutzte DLL. Symbole aus
  `DLL_PATH`/`import_from` und die Laufzeit-Importe aus `kernel32.dll` werden dort eingetragen. Import-Libraries
  (`.lib`) braucht er nicht, weil der Compiler aus `DLL_PATH` weiß, welche DLL ein Symbol liefert.
- **PE32+-Schreiber:** Kopf, Abschnittstabelle, Einstiegspunkt.

### 6.9 Laufzeit und Standardbibliothek

- **Laufzeit-Einstieg** (in i++ geschrieben, mit wenigen eingebauten Hilfsfunktionen des Compilers):
  `GetCommandLineW` → Aufteilen → UTF-8 per `WideCharToMultiByte` → `main(argc, argv)` → `ExitProcess(Ergebnis)`.
- **Standardbibliothek** in i++, ausgeliefert mit dem Compiler (unter `src/main/resources/std/`, beim Bauen
  neben das Programm kopiert): `std.text` (UTF-8/UTF-16, Zahl → Text), `std.thread` (die Klasse `Thread`),
  `std.io` (Schreiben auf Konsole und Fehlerausgabe: an der Konsole über `WriteConsoleW`, umgeleitet über
  `WriteFile`) und `std.lang` (automatisch sichtbar, siehe unten). Die Option `--stdlib <Pfad>` ersetzt den Ort.
- `print(str)` und `println(str)` sind gewöhnliche Funktionen aus `std.lang`, das automatisch sichtbar ist
  (siehe 4.1). Sie benutzen `std.io`.

### 6.10 Treiber

- Ein Kommandozeilenprogramm `ippc`:
  `ippc <Quellordner> -o app.exe [--emit=ir|asm|obj|exe] [-O0|-O1|-O2] [--stdlib <Pfad>]`.
- Als Hauptklasse über das `application`-Plugin von Gradle; das gehört zu Gradle selbst und ist keine neue
  Abhängigkeit.
- `CompilerOptions` bekommt `Path standardLibrary()`.

## 7. Tests

- Die bestehenden Phasen-Tests (`IppSourceFileTest`, Token-Tests) bleiben das Rückgrat.
- **End-to-End-Tests:** Neu ist `src/test/resources/ipp/run/*.ipp`, mit Markierungen im Kommentar:
  `// expect-exit: 42` und `// expect-output: Hallo`. Der Test kompiliert, startet die `.exe` und vergleicht.
  Programme aus mehreren Modulen liegen in Unterordnern.
- **Einheitentests** für Bausteine mit genau bekannten Ergebnissen: x86-64-Encoder (Bytes gegen bekannte
  Kodierungen), IR-Printer, `mem2reg`, Registerzuteilung, COFF- und PE-Aufbau (Feldwerte).
- Die `programs/`-Ordner werden ab M7 von den Tests ausgeführt.

## 8. Was dem Bauenden überlassen bleibt

Nur Dinge, die das Verhalten nicht ändern. Was man von außen sieht, legt die Spec fest (Abschnitt 3.1): ob
ein Programm angenommen oder abgelehnt wird, ob es Warnungen gibt, auf welcher Zeile Fehler und Warnungen
stehen, Ausgabe und Exit-Code. Die Regeln für die Zeile einer Meldung stehen bisher nur in
`src/test/resources/ipp/README.md`; M0 übernimmt sie in die Spec. Der genaue Wortlaut einer Meldung bleibt
dem Bauenden überlassen.

- interne Klassenaufteilung innerhalb einer Stufe und Namen von Hilfsklassen
- die konkreten Optimierungs-Pässe ab `-O1` (über die genannten hinaus)
- das Format der Name-Mangling-Namen und der IR-Textform (Hauptsache dokumentiert)
- die Reihenfolge innerhalb einer Etappe

## 9. Code-Stil (aus den Dateien des Besitzers)

- 2 Leerzeichen Einrückung; `if(`, `while(`, `switch(` ohne Leerzeichen vor der Klammer; `else` steht auf
  einer neuen Zeile nach `}`.
- `switch` mit Pfeil-Fällen (`case X ->`).
- Records für Daten, `final class` für Implementierungen, `private enum` für interne Modi.
- Kleine `private static`-Hilfsprädikate (`isDigit`, `isIdentifierKeywordStarter`).
- Fehlermeldungen auf Englisch mit Phasen-Präfix: `"[Lexer] : " + message`, entsprechend `[Parser]`,
  `[Analyzer]`, `[Linker]` usw.
- Kurze deutsche Javadoc-Zeile an der Klasse. Weil der Code eine Referenz zum Lernen ist, bekommen Klassen der
  späteren Stufen zusätzlich einen erklärenden deutschen Javadoc mit Abschnitt **Recherche**, wie die
  vorhandenen Interfaces.

## 10. Risiken

- **Umfang:** Das Projekt erstreckt sich über viele Sitzungen. Gegenmittel: der Durchstich M3 früh, danach
  kleine Etappen, jede gepusht. Der Arbeitsplan hält den Stand fest.
- **PE/COFF-Details:** Ein falsches Feld lässt Windows das Programm ablehnen, oft ohne Meldung. Gegenmittel:
  zuerst eine winzige `.exe` mit festen Bytes zum Laufen bringen, dann schrittweise erzeugen. Dazu Tests auf
  Feldebene.
- **Nur unter Windows ausführbar:** Wer die Tests unter Linux startet, sieht nur die Phasen-Tests.
