# Offene Fragen an den Besitzer – Referenz-Compiler für i++

Stand: 28.10.2026 · Branch: `ipp-reference`

> **Art dieses Dokuments:** Arbeitsdokument, **nicht verbindlich**. Es sammelt Fragen, die nur der Besitzer
> entscheiden kann, weil die Antwort das Verhalten der Sprache i++ oder den Ablauf der Arbeit festlegt. Eine
> Antwort wird erst verbindlich, wenn sie in der Spec steht (Sprachfragen) bzw. im Entwurf
> `2026-10-28-ipp-reference-compiler-design.md` (Ablauffragen).
>
> **Wie antworten:** Pro Frage eine Option nennen (z.B. "F1: A, C"), eine eigene Antwort geben oder "Empfehlung"
> schreiben. Die Empfehlung ist jeweils mit **(Empfehlung)** markiert.
>
> **Schreibweise:** *Spec 7* meint Abschnitt 7 von `ipp-Specification.md`. *Entwurf 4* meint Abschnitt 4 des
> Entwurfs. `…` (ein Zeichen) steht in Beispielen für beliebigen passenden Inhalt, `...` (drei Punkte) ist
> immer das i++-Token `ELLIPSIS`. In Tabellen steht `\|` für das Zeichen `|`. Die Begriffe *Verweis*,
> *Referenzparameter*, *Typparameterliste*, *Typargumentliste* und *variable Typliste* sind im Kopf des Entwurfs
> definiert und bedeuten hier dasselbe.
>
> **Herkunft:** Die Fragen F1–F48 stammen aus der Unmissverständlichkeits-Prüfung des Entwurfs. F1–F36 kommen
> aus der ersten Runde: Drei unabhängige Leser haben Stellen gesucht, die man auf mehr als eine Weise verstehen
> kann, ein vierter hat die Funde gegengeprüft. F37–F48 kommen aus der zweiten Runde. Die Nummern sind nach
> Entstehung vergeben, nicht nach Gruppe: Innerhalb einer Gruppe stehen die neuen Fragen am Ende. K1–K4 sind
> Bestätigungen zum Ablauf.

---

## K – Bestätigungen zum Ablauf

**K1 – Interface-Änderungen.** Wenn der Bauende ein vorhandenes Interface (z.B. `Frontend`, `CompilerOptions`)
ändern muss: Reicht eine Begründung im Javadoc und im Arbeitsplan?
- A: Ja, ohne Rückfrage. **(Empfehlung)**
- B: Nein, jede Interface-Änderung braucht vorher die Zustimmung des Besitzers.

**K2 – `@@pp` nach der Klammer-Pflicht.** Nach der Regel aus Entwurf 4, Zeile *Klammer-Pflicht* ("der Operand
von Präfix-`&` und Präfix-`@` ist ein einzelner unqualifizierter Name oder eine Klammer") ist `@@pp` (Zeiger auf Zeiger zweimal dereferenzieren) ein Fehler, man schreibt
`@(@pp)`. Bisher steht `@@pp = 9;` als gültiges Beispiel im Leitfaden (Kapitel 7).
- A: `@@pp` ist ein Fehler, man schreibt `@(@pp)`. Der Leitfaden wird angepasst. **(Empfehlung, folgt dem
  Wortlaut der Regel)**
- B: Mehrere `@` hintereinander sind erlaubt (Ausnahme von der Regel). Nach dem letzten `@` einer Kette steht
  ein Operand nach der Regel aus Entwurf 4, Zeile *Klammer-Pflicht*. Eine Kette aus `&` und `@` gemischt
  (`&@p`, `@&x`) ist ein Fehler.

**K3 – Typ eines Array-Index.** Welche Typen darf `i` in `a[i]` haben?
- A: jeden Ganzzahltyp (`i8` bis `u64`), wie ein Zeiger-Offset in Spec 9.2. **(Empfehlung)**
- B: nur `i64`, passend zu `.length`.

**K4 – Umgang mit offenen Lücken während einer Etappe.**
- A: Lücken werden gesammelt und am Ende der Etappe gemeinsam vorgelegt. Eine Lücke, die die ganze Etappe
  aufhält, wird sofort vorgelegt. Eine Etappe darf mit offenen Lücken abgeschlossen und gepusht werden, wenn
  jede Lücke im Arbeitsplan steht und vorgelegt ist. Der abhängige Teil wird nachgeholt, sobald die Antwort
  kommt. Spätere Etappen dürfen beginnen. **(Empfehlung)**
- B: Eine Etappe bleibt offen, bis alle ihre Lücken beantwortet und umgesetzt sind. Die nächste beginnt erst
  danach.
- In beiden Optionen gilt für M0 die Regel aus Entwurf 5 (Spalte *fertig, wenn*): M0 gilt auch mit
  unbeantworteten Fragen als fertig.

---

## A – Operatoren und Ausdrücke

**F1 – Vollständige Rangfolge-Tabelle (ersetzt Spec 7).** Festgelegt ist bisher: "Rangfolge nur noch: unär,
`*` `/` `%`, `+` `-`, Vergleiche, `&&` oder `||`. Alles andere muss geklammert werden." Vorschlag für die
ganze Tabelle, von stark nach schwach bindend:

| Stufe | Operatoren |
|---|---|
| 1 Postfix | Aufruf `f()`, Index `a[i]`, Mitglied `x.y`, `p->x`, `new`, `unsafe_cast<T>(x)`, `lambda` |
| 2 Präfix | `-`, `!`, `~`, Cast `(T) x`, `@`, `&` |
| 3 | `*`, `/`, `%` |
| 4 | `+`, `-` |
| 5 Vergleiche | siehe Option A/B |
| 6 Logik | siehe Option C/D |

Stufe 1 und 2 binden stärker als **jeder** zweistellige Operator, auch als `<<`, `>>`, `&`, `|`, `^`. Damit
brauchen `-a[i]`, `(i64) a.length`, `-x << 2` und `(u8) x & 0xFF` keine Klammern. Die zweistelligen
Operatoren `<<`, `>>`, `&`, `|`, `^` stehen in keiner Stufe: Mischt man einen davon mit einem anderen
zweistelligen Operator, ist das ein Fehler (`a + b << 2`, `x & 0xFF == 0`).
- Vergleiche:
  - A: eine einzige Stufe für `<`, `<=`, `>`, `>=`, `instanceof`, `==`, `!=`.
  - B: zwei Stufen wie in Spec 7: erst `<` `<=` `>` `>=` `instanceof`, dann `==` `!=`. **(Empfehlung, weil
    `a < b == c < d` damit wie bisher funktioniert)**
- Logik:
  - C: `&&` und `||` dürfen nicht gemischt werden: `a && b || c` ist ein Fehler, man schreibt
    `(a && b) || c`. **(Empfehlung, folgt deiner Entscheidung "Klammerpflicht stur")**
  - D: `&&` bindet stärker als `||`, wie bisher.
- In allen Optionen bleibt `x instanceof T && y` (Spec 10.7) ohne Klammern gültig.

**F2 – Mehrere Operatoren hintereinander.** Festgelegt ist "Gleiche Operatoren hintereinander sind erlaubt".
- A: Operatoren **derselben Stufe** dürfen hintereinander stehen, von links nach rechts zusammengefasst:
  `a + b - c` ist `(a + b) - c`, `a * b / c % d` ist `((a * b) / c) % d`. Von `<<`, `>>`, `&`, `|`, `^` darf
  nur **derselbe** Operator hintereinander stehen: `a & b & c` und `a << b << c` sind erlaubt, `a & b | c` und
  `a << b >> c` sind Fehler. Vergleiche dürfen nicht hintereinander stehen: `a == b == c` und `a < b < c` sind
  Fehler. **(Empfehlung)**
- B: Nur **dasselbe Token** darf hintereinander stehen: `a + b + c` ist erlaubt, `a + b - c` braucht Klammern.

**F3 – Schiebeweite bei `<<` und `>>`.** Festgelegt ist "zu große Schiebeweiten werden maskiert (wie Java)".
- A: Die Weite wird mit (Bitbreite des linken Typs − 1) verundet: 7 bei `i8`/`u8`, 15 bei `i16`/`u16`, 31 bei
  `i32`/`u32`, 63 bei `i64`/`u64`. `u8 x = 1; x << 9` ergibt 2. Bei `i32` ist `x << -1` dasselbe wie
  `x << 31`. **(Empfehlung)**
- B: Genau wie Java: `i8`, `u8`, `i16`, `u16` werden vorher auf 32 Bit erweitert und mit 31 maskiert, danach
  gekürzt. `u8 x = 1; x << 9` ergibt 0.
- Typ der Weite:
  - C: jeder Ganzzahltyp, unabhängig vom linken Operanden. Das Ergebnis hat den Typ des linken Operanden.
    **(Empfehlung)**
  - D: derselbe Typ wie der linke Operand.

**F4 – Zahlen wie `3.f`, `3.e5`, `3._`.** Festgelegt ist "`3.` bleibt erlaubt". Spec 2.5 sagt nicht, was gilt,
wenn direkt nach dem Punkt ein Buchstabe oder `_` folgt.
- A: Das ist ein Fehler. Man schreibt `3.0f` und `3.0e5`. `3.` allein ist das `f64`-Literal 3,0.
  **(Empfehlung)**
- B: `3.f` ist das `f32`-Literal 3,0, und `3.e5` ist `3.0e5`. `3._` ist ein Fehler.

**F5 – Division durch 0 und Minimum / −1.**
- A: Bei Ganzzahlen sind `/` und `%` durch 0 undefiniertes Verhalten. Minimum / −1 ergibt nach Spec 4.3
  (Überlauf läuft über) wieder das Minimum, bei `i32` also −2147483648, und Minimum % −1 ergibt 0. Der
  Compiler erzeugt dafür eigenen Code, weil der Befehl `idiv` sonst abbricht. **(Empfehlung)**
- B: Auch Minimum / −1 und Minimum % −1 sind undefiniertes Verhalten.
- Bei Gleitkomma gilt in beiden Fällen IEEE 754 (z.B. 1.0 / 0.0 ist +∞).

**F43 – `>>` aus Makros.** (Entwurf 4, *Shift nach rechts*; Spec 16.4) Der Parser setzt zwei `>` zu `>>`
zusammen, wenn sie laut `SourceSpan` ohne Zeichen dazwischen stehen. Bei Tokens aus einer Makro-Ersetzung zeigt
ein Token auf zwei Stellen (Spec 16.4): die Stelle in der `#define`-Zeile und die Stelle der Benutzung. Welche
zählt?
- A: Zusammengesetzt wird nur, wenn beide `>` aus derselben Quelle stammen und dort ohne Zeichen dazwischen
  stehen: beide aus dem Quelltext, oder beide aus derselben Stelle einer `#define`-Zeile. `#define SHR >>` und
  dann `x SHR 2` ist ein Shift. `#define G >` und dann `a G> b` ist kein Shift, sondern ein Fehler.
  **(Empfehlung)**
- B: Tokens aus Makros werden nie zusammengesetzt.

**F48 – Cast oder Klammer?** (Spec 7, Rangfolge Stufe 2 aus F1) Der Parser läuft vor der Namensauflösung und
weiß nicht, ob `a` in `(a) & b`, `(a) - b`, `(f)(3)` ein Typ ist.
- A: `( Name )` ist ein Cast, wenn `Name` ein eingebauter Typ ist (`i32`, `str` …), oder wenn auf `)` ein Name,
  ein Literal, `!`, `~` oder `@` folgt. Sonst ist es kein Cast, insbesondere wenn `-`, `&` oder `(` folgt.
  `Name` darf auch ein qualifizierter Name sein (`(point.Point) x`). Damit sind `(a) & b` Bit-Und, `(a) - b`
  Subtraktion und `(f)(3)` ein Aufruf. Ein Cast auf eine Klasse oder ein Interface vor `-`, `&` oder `(` wird
  nie gebraucht: Ein Upcast braucht keinen Cast (Spec 4.1), und ein Downcast ist nur auf eine Variable oder
  einen Parameter erlaubt (Spec 10.7). Man schreibt also `(K) x` (`K` ist ein Platzhalter für einen
  Klassennamen). `(K) (x)` ist ein Aufruf und damit ein Fehler. **(Empfehlung, rein syntaktisch)**
- B: Der Parser fragt eine Tabelle der Typnamen ab, die der `ModuleLoader` vorher einsammelt.

---

## B – Referenzparameter, Funktionszeiger, Überladen

**F6 – Was hinter `ref` stehen darf.**
- A: Alles, was Spec 13.1 als Argument erlaubt (Variable, Parameter, Feld, Array-Element), ohne Klammer-Pflicht:
  `ref x`, `ref o.f`, `ref a[i]`. Ein `&T`-Parameter verlangt bei **jedem** Aufruf `ref`, auch über einen
  Funktionszeiger. `ref` vor einem Argument, dessen Parameter kein `&T` (und kein Parameter vom Typ einer
  variablen Typliste, siehe F16) ist, ist ein Fehler. **(Empfehlung)**
- B: wie A, aber mit Klammer-Pflicht wie bei `&`: `ref (o.f)`, `ref (a[i])`.
- C: nur einfache Namen: `ref x`.

**F7 – `&synchronized volatile T`.**
- A: Erlaubt. Ein Referenzparameter trägt dieselben Zusätze wie die Variable, auf die er zeigt: `&i32`,
  `&synchronized i32`, `&volatile i32` oder `&synchronized volatile i32`. Das Argument muss genau dieselben
  Zusätze haben, in beide Richtungen: `synchronized i32` an `&i32` ist ein Fehler, `i32` an
  `&synchronized i32` ebenso. Die Zusätze gehören auch zu `@fn`-Typen: `@fn (&synchronized i32)`.
  **(Empfehlung)**
- B: Nur einer der beiden Zusätze ist erlaubt.

**F8 – Was man aufrufen kann.** Festgelegt ist "Aufruf nur `f(3)`", gemeint war: nicht `(@f)(3)`.
- A: Jeder Ausdruck vom Typ `@fn …` kann aufgerufen werden: `f(3)`, `handlers[i](3)`, `make()(3)`, `o.cb(3)`.
  `(@f)(3)` ist ein Fehler. Ein Feld und eine Methode mit gleichem Namen in derselben Klasse (auch geerbt)
  sind ein Fehler, damit `o.cb(3)` eindeutig ist. **(Empfehlung)**
- B: Nur ein einfacher Name einer Variable oder eines Parameters kann aufgerufen werden.

**F9 – Methodenzeiger `&(K.m)`.** (`K` und `m` sind Platzhalter für einen Klassen- und einen Methodennamen.)
- A: `&(K.m)` mit einem Klassen- **oder Interface**namen `K` und einer Instanzmethode `m` ergibt einen Zeiger,
  dessen erster Parameter vom Typ `K` ist. Bei `fn i32 m(i32 x)` hat er den Typ `@fn i32 (K, i32)`.
  Aufgerufen wird die Methode der tatsächlichen Klasse des übergebenen Objekts. Bei einer statischen Methode
  ergibt `&(K.m)` einen Zeiger ohne Objekt-Parameter (`@fn i32 (i32)`). `&(o.m)` mit einem **Objekt** `o` ist
  ein Fehler, gebundene Zeiger gibt es nicht. Das ist die einzige Stelle, an der eine Instanzmethode über den
  Klassennamen erreicht wird (Ausnahme von Spec 10.6). **(Empfehlung)**
- B: wie A, aber nur Klassennamen, keine Interfaces.

**F10 – Welche Überladung gewinnt.** Festgelegt: Überladen wie Java, ein mehrdeutiger Aufruf ist ein Fehler.
Vorschlag für die ausgeschriebene Regel (ohne "wie Java"):
- A: Überladungen unterscheiden sich in der Anzahl oder in den Typen der Parameter. `&T` und `T` gelten als
  verschieden. Unterscheiden sich zwei Deklarationen nur im Rückgabetyp, ist das ein Fehler. Kandidaten sind
  die Überladungen, auf die jedes Argument passt: gleicher Typ, Upcast (Spec 4.1) oder Literal (Spec 4.2).
  1. Passt ein Kandidat ohne Upcast, wobei jedes Literal seinen Standardtyp hat (`i32`, `f64`), gewinnt er.
  2. Sonst gewinnt der Kandidat, dessen Parametertypen für jeden anderen Kandidaten jeweils gleich oder eine
     Unterklasse sind.
  3. Gibt es keinen solchen Kandidaten, ist der Aufruf ein Fehler.
  4. Eine nicht generische Überladung gewinnt gegen eine generische, die genauso passt.

  Beispiel: `f(5)` bei `f(i32)` und `f(i64)` ruft `f(i32)` auf. Gegenbeispiel: `f(5)` bei `f(i8)` und `f(i16)`
  ist ein Fehler. **(Empfehlung)**
- B: Strenger: Passt mehr als eine Überladung, ist der Aufruf immer ein Fehler.

**F11 – Woher `&square` den Zieltyp bekommt, wenn `square` überladen ist.**
- A: Einen Zieltyp gibt es bei Deklaration und Zuweisung (der deklarierte Typ), bei `return` (Rückgabetyp), als
  Argument einer **nicht überladenen** Funktion mit **nicht generischem** Parametertyp, im Cast
  `(@fn …) &square` und bei `==`/`!=`, wenn der andere Operand einen festen Typ hat. Sonst nicht. Damit ist
  `new Thread(&add, ref total, 5)` mit überladenem `add` ein Fehler. Man schreibt
  `@fn (&i32, i32) f = &add;` und übergibt `f`. **(Empfehlung)**
- B: Nur bei Deklaration und Zuweisung.

---

## C – Generics und Threads

**F12 – Schreibweise der Einschränkungen.**
- A: Ein Typparameter steht als `T`, `T extends K`, `T implements (I, …)` oder `T extends K implements (I, …)`.
  Die Klammern nach `implements` sind Pflicht, auch bei einem einzigen Interface (`implements (I)`), weil ein
  Komma sonst den nächsten Typparameter beginnt. **(Empfehlung)**
- B: Klammern nur bei mehreren Interfaces: `T implements I` und `T implements (I, J)`.

**F13 – Was ein Rumpf mit einem uneingeschränkten `T` tun darf, und welche Typargumente erlaubt sind.**
- A: Mit uneingeschränktem `T` nur: Variablen, Felder, Parameter und Rückgaben vom Typ `T`, Zuweisen,
  Weiterreichen. `==`, `!=`, `null`, `delete`, Operatoren und Mitglieder sind Fehler. Mit `T extends K` kommen
  die Mitglieder von `K` sowie `==`, `!=`, `null` und `delete` dazu, mit `implements (I, …)` die Methoden der
  Interfaces. Typargument darf **jeder** Typ sein: Zahltypen, `chr`, `bool`, `str`, Arrays, `@T`, `@fn …`,
  Klassen, Interfaces. `&T` nur als Element einer variablen Typliste (F16). `Box<&i32>` ist ein Fehler.
  **(Empfehlung)**
- B: Wie A, aber `==` und `!=` sind auch bei uneingeschränktem `T` erlaubt (bei Klassen und `str` vergleichen
  sie Adressen, bei Zahlen Werte).

**F14 – Wie Typargumente bestimmt werden.**
- A: Bei generischen Funktionen nur aus den Argumenten. `first<i32>(a)` ist ein Fehler, ebenso eine Funktion,
  deren Typparameter in keinem Parameter vorkommt. Ein Literal hat dabei seinen Standardtyp, also ist
  `i64 y = id(5);` ein Fehler. Leiten zwei Argumente verschiedene Typen ab, ist das ein Fehler. Bei `new K(…)`
  werden sie aus den Konstruktor-Argumenten abgeleitet, `new Box<i32>(5)` ist ebenfalls erlaubt.
  **(Empfehlung)**
- B: Wie A, aber Typargumente dürfen bei Funktionen auch ausdrücklich geschrieben werden: `first<i32>(a)`.
- Zusätzlich: Wie schreibt man den Variablentyp, z.B. für `Thread t = new Thread(&add, ref total, 5);`?
  - C: Er nennt alle Typargumente: `Thread<&i32, i32> t = …`.
  - D: Hat die Variable einen Startwert, darf man die Typargumente weglassen: `Thread t = new Thread(…);`.
    **(Empfehlung)**

**F15 – Felder vom Typ einer variablen Typliste (`A... args`).**
- A: Jede generische Klasse darf ein solches Feld deklarieren. Es kann nur als Ganzes weitergereicht werden
  (`f(args...)`). **(Empfehlung)**
- B: Nur in Modulen des Pakets `std`. Anderswo ist es ein Fehler.

**F16 – `ref` an eine variable Typliste.**
- A: An einen Parameter vom Typ einer variablen Typliste darf jedes Argument mit `ref` übergeben werden, auch
  im Anwendercode. Das zugehörige Element der variablen Typliste ist dann `&T` (bei `ref total` mit
  `i32 total` also `&i32`). Beim Weiterreichen mit `args...` wird dieses Element an einen Referenzparameter
  übergeben und muss deshalb zu einem `&T`-Parameter passen. **(Empfehlung)**
- B: Nur `Thread` aus der Standardbibliothek darf das (wo `Thread` deklariert ist: F19). Im Anwendercode ist
  `ref` an eine variable Typliste ein Fehler.

**F17 – Wohin `args...` weitergereicht werden darf.**
- A: An eine Funktion, einen Konstruktor oder einen Funktionszeiger, dessen Parameterliste mit einem Parameter
  vom Typ **derselben** variablen Typliste endet (`fn <A...> work(A... a)` oder `@fn (A...)`). Davor dürfen
  andere Argumente stehen, dahinter keine: `work(1, args...)` ist erlaubt, `work(args..., 1)` ist ein Fehler.
  An eine Funktion ohne variable Typliste ist es ein Fehler. Der Typ `@fn (A...)` kommt in die Spec. **(Empfehlung)**
- B: Wie A, aber auch an eine nicht generische Funktion, wenn die Typen nach dem Einsetzen passen (dann wird
  erst nach dem Einsetzen geprüft).

**F18 – Verhalten von `Thread`.**
- A: Der Konstruktor nimmt einen Funktionszeiger **ohne** Rückgabetyp (`@fn (A...)`), einer mit Rückgabetyp ist
  ein Fehler. Der Thread startet im Konstruktor. `join()` wartet, bis er endet. Ein weiteres `join()` kehrt
  sofort zurück. `delete t` wartet vorher wie `join()`. **(Empfehlung)**
- B: Wie A, aber ein Funktionszeiger mit Rückgabetyp ist erlaubt, und der Rückgabewert wird verworfen.

**F19 – Wo `Thread` deklariert ist.**
- A: In `std.lang`. Ein Modul `std.thread` gibt es nicht. **(Empfehlung, weil B eine neue Sprachform braucht)**
- B: In `std.thread`. `std.lang` macht genau diese Klasse ohne Präfix sichtbar. Dafür bräuchte es eine neue
  Form, die eine einzelne Deklaration weitergibt (z.B. `export import std.thread.Thread;`).

**F20 – Was ein Data Race ist.** Festgelegt: Ein Data Race ist undefiniertes Verhalten.
- A: Ein Data Race liegt vor, wenn zwei Threads ohne festgelegte Reihenfolge auf dieselbe Variable zugreifen,
  mindestens einer schreibt, die Variable weder `synchronized` noch `volatile` ist und nicht beide Zugriffe in
  `synchronized`-Blöcken stehen, die diese Variable sperren. Ein Zugriff auf eine `volatile`-Variable ist nie
  Teil eines Data Race: `++` aus zwei Threads kann ein Update verlieren (Spec 14.2), das Ergebnis ist aber
  einer der möglichen Werte. **(Empfehlung)**
- B: Jeder gleichzeitige Zugriff ohne Lock mit mindestens einem Schreibzugriff ist ein Data Race, auch auf
  `volatile`.

**F39 – Was sperrt `synchronized (a)`, wenn `a` ein Referenzparameter ist?** (Spec 14.3; Entwurf 6.4, *Locks*)
- A: die Variable des Aufrufers, auf die `a` verweist. Das ist derselbe Lock wie bei `synchronized (x)` im
  Aufrufer. **(Empfehlung, passt zu `&synchronized i32` aus F7)**
- B: den Parameter selbst. Das schließt den Aufrufer nicht aus.

**F40 – Überladen und Warnungen in generischen Rümpfen.** (Entwurf 4.1, Zeile *Prüfen generischer Rümpfe*)
Beispiel: `f(x)` mit `x` vom Typ `T extends K`, dazu die Überladungen `f(K)` und `f(Circle)`.
- A: Aufrufe im Rumpf werden einmal aufgelöst, mit den Einschränkungen als Typen (`T extends K` zählt als
  `K`). Eine Kopie ruft immer dieselbe Überladung auf, auch `Box<Circle>` ruft `f(K)`. Warnungen entstehen nur
  aus dem Rumpf, nicht pro Kopie. **(Empfehlung, passt zu "einmal geprüft")**
- B: Jede Kopie löst neu auf: `Box<Circle>` ruft `f(Circle)`. Warnungen entstehen pro Kopie.

**F41 – Statische Mitglieder generischer Klassen.** (Entwurf 4, Zeile *Generics*)
- A: Jede Belegung hat eigene `static`-Felder und eigene `static`-Methoden. Man erreicht beide nur mit
  vollständigen Typargumenten (`Box<i32>.count`, `Box<i32>.make()`), und `Box.count` ist ein Fehler.
  **(Empfehlung, folgt der Monomorphisierung)**
- B: Eine generische Klasse darf keine `static`-Felder haben. `static`-Methoden erreicht man wie in A.
- C: Alle Belegungen teilen sich die `static`-Felder und `static`-Methoden (`Box.count`, `Box.make()`). Dann
  darf weder der Typ eines solchen Felds noch die Signatur einer solchen Methode `T` enthalten.

**F42 – Was generisch sein kann.** (Entwurf 4, Zeile *Generics*; Entwurf 4.1, Zeile *Generische Methoden*)
- A: Klassen (auch `abstract`), Interfaces, Funktionen und Methoden (Entwurf 4.1). Lambdas nicht. Eine Klasse
  setzt eine bestimmte Belegung eines generischen Interfaces um: `class C implements Comparable<C>`.
  **(Empfehlung)**
- B: nur Klassen, Funktionen und Methoden. `interface I<T>` ist ein Fehler.

---

## D – Speicher, Arrays, Text

**F21 – Was hinter `delete` stehen darf.**
- A: Ein Ort, dem man zuweisen kann: Variable, Parameter, Feld, Array-Element (`delete x;`, `delete o.f;`,
  `delete a[i];`). Sein Typ ist eine Klasse, ein Interface, ein Array-Verweis `T[]` oder `str`. Fehler sind:
  andere Ausdrücke (`delete make();`), `const`-Variablen, nur lesbare `with`-Argumente, Arrays mit eigenem
  Speicher, `@T`, `@fn …` und ein uneingeschränktes `T`. `delete` auf ein Heap-Array gibt nur das Array frei,
  nicht die Objekte, auf die seine Elemente zeigen. **(Empfehlung)**
- B: Jeder Ausdruck. Das Setzen auf `null` entfällt, wo es nicht möglich ist.

**F22 – Verweise nach `delete` und die Warnung.** Festgelegt: Andere Verweise sind danach undefiniert
(Warnung, wo erkennbar).
- A: Jeder **Zugriff** auf das freigegebene Objekt über einen anderen Verweis, einen `@T`-Zeiger oder einen
  Referenzparameter (Feld, Methode, Index, `delete`) ist undefiniertes Verhalten. Den Verweis selbst zu
  vergleichen oder zu kopieren ist erlaubt. Gewarnt wird **genau** dann, wenn in derselben Funktion eine
  lokale Variable oder ein Parameter `y` aus `x` kopiert wurde, danach `delete x;` steht und `y` ohne
  Zuweisung dazwischen benutzt wird. **(Empfehlung, weil das Testgerüst Warnungen zeilengenau vergleicht und
  "wo erkennbar" dafür zu ungenau ist)**
- B: Wie A, aber jede Benutzung des alten Verweises (auch Vergleich und Kopie) ist undefiniert.

**F23 – Form des Destruktors.**
- A: `~K()` (K = Klassenname): ohne `fn`, ohne Parameter, ohne Rückgabetyp, ohne Modifikatoren, höchstens
  einmal pro Klasse. Kein `override`, nicht aufrufbar (`c.~K()` ist ein Fehler). `delete x` ruft den
  Destruktor der tatsächlichen Klasse auf, danach automatisch die der Oberklassen bis zur obersten, auch wenn
  `x` als Oberklasse oder Interface deklariert ist. **(Empfehlung)**
- B: Ein Destruktor ist eine Methode `fn ~K()` mit `override` in Unterklassen und kann aufgerufen werden.

**F24 – Arrays mit eigenem Speicher im Detail.**
- A: Die Länge in `T[N]` steht beim Kompilieren fest (Literal oder globale Konstante) und ist mindestens 1. Ein
  längerer Startwert als `N` ist ein Fehler. Aufgefüllt wird mit dem Nullwert des Elementtyps: `0`, `0.0`,
  `false`, das Zeichen U+0000 oder `null`. Arrays mit eigenem Speicher gibt es als lokale Variable (Speicher
  bis zum Ende des Blocks), als Instanzfeld, als `static`-Feld und als globale Konstante (die beiden letzten im
  statischen Datenbereich). Bei `const` sind auch die Elemente unveränderlich. `T[N]` als Typ eines Parameters,
  einer Rückgabe oder als Typargument ist ein Fehler. **(Empfehlung)**
- B: Wie A, aber `N` darf auch ein Laufzeitwert sein (Array variabler Länge auf dem Stack).

**F25 – Array-Literale außerhalb von Deklarationen, und Verweise auf eigenen Speicher.**
- A: *Startwert-Literal* heißt `{…}` oder `u8"…"` direkt nach `=` in einer Deklaration. `new i32[] {…}` und
  `new u8"…"` sind keine Startwert-Literale, `u8[] t = new u8"abc";` ist also ein Verweis. Ohne `new` stehen
  Array-Literale **nur** als Startwert einer Deklaration: `sum({1, 2})`, `r = {1, 2};` und `return u8"abc";`
  sind Fehler. Ein Verweis bekommt ein Array mit eigenem Speicher durch Übergabe als Argument oder durch
  Zuweisung (`i32[] r = s;`). Man darf ihn einem Feld zuweisen oder zurückgeben. Benutzt man ihn, nachdem der
  Speicher nicht mehr besteht, ist das undefiniertes Verhalten. `return s;` mit einem Array mit eigenem
  Speicher ist ein Fehler (Entwurf 4). Gibt eine Funktion einen Verweis zurück, der in derselben Funktion aus
  einem lokalen Array mit eigenem Speicher kopiert wurde (`i32[] r = s; return r;`), warnt der Compiler auf der
  Zeile des `return`. Ein Array mit eigenem Speicher steht nie links von `=`. **(Empfehlung)**
- B: Ein Literal außerhalb einer Deklaration erzeugt ein vorübergehendes Array mit eigenem Speicher bis zum Ende
  der Anweisung: `sum({1, 2})` ist erlaubt.

**F26 – `new T[n]`.**
- A: Füllt mit dem Nullwert des Elementtyps. `n` darf jeden Ganzzahltyp haben. `n = 0` ergibt ein leeres Array,
  ein negatives `n` ist undefiniertes Verhalten. `new i32[3] {1}` ist ein Fehler: mit `new` entweder Länge oder
  Startwerte. **(Empfehlung)**
- B: Wie A, aber der Inhalt ist nicht festgelegt (schneller). Lesen vor dem Schreiben ist undefiniert.

**F27 – Haben gleiche `str`-Literale dieselbe Adresse?** Festgelegt: `==` auf `str` vergleicht Adressen.
- A: Ja. Gleiche Literale liegen im ganzen Programm (auch über Module hinweg) nur einmal im Speicher:
  `"ab" == "ab"` ist `true`. **(Empfehlung, weil das Ergebnis dann vorhersehbar ist)**
- B: *unspecified*. Ein Programm darf sich auf keines von beiden verlassen.

**F28 – `delete` auf einen `str`, der auf ein Literal zeigt.**
- A: `delete s;` setzt `s` immer auf `null`. Zeigt `s` auf ein Literal, entfällt nur das Freigeben, und andere
  Verweise auf dasselbe Literal bleiben gültig. `delete "x";` direkt auf ein Literal ist ein Fehler.
  **(Empfehlung)**
- B: `delete s;` bei einem Literal tut gar nichts, auch `s` bleibt unverändert.

**F44 – Warnung bei einem Index außerhalb der Länge.** (Spec 9.4; Entwurf 4, Zeile *Arrays allgemein*) Spec 9.4
warnt bei "an index or offset" außerhalb eines Arrays bekannter Länge und nimmt "one position behind the last
element" aus, für Index und Offset. Nach Entwurf 4 ist ein Index `a[3]` bei drei Elementen aber undefiniertes
Verhalten.
- A: Bei einem Array mit eigenem Speicher und einem Index, der beim Kompilieren feststeht, warnt der Compiler,
  wenn der Index kleiner als 0 oder größer als `length - 1` ist. Die Ausnahme "eine Position hinter dem letzten
  Element" gilt nur noch für Zeiger-Offsets (ändert Spec 9.4). Verweise (`T[]`) werden nicht geprüft.
  **(Empfehlung)**
- B: wie A, aber auch bei Verweisen, deren Länge durch `new` in derselben Funktion bekannt ist.
- C: wie A, aber die Ausnahme gilt weiter auch für einen Index, wie Spec 9.4 es heute sagt: `a[3]` bei drei
  Elementen gibt keine Warnung.

**F47 – Gelten die `null`-Warnungen aus Spec 9.4 auch für Verweise?** (Spec 9.4, 13.3; Entwurf 4, Zeile
*Array-Verweise*; Entwurf 6.3, Schritt 4) Gemeint sind beide Warnungen aus Spec 9.4: deklariert ohne Wert, und
benutzt, während der Wert `null` sein kann. Ein *Verweis* ist ein Wert vom Typ einer Klasse, eines Interfaces,
`T[]` oder `str`.
- A: Nein. Sie gelten nur für `@T` und `@fn` (Spec 9.4, 13.3). Ein Zugriff über `null` bei Objekten, Arrays und
  `str` ist undefiniertes Verhalten ohne Warnung. **(Empfehlung)**
- B: Ja, beide Warnungen gelten auch für Verweise, außer bei Feldern.

---

## E – Module, Standardbibliothek, Präprozessor, Laufzeit

**F29 – Eigene Deklaration mit einem Namen aus `std.lang` (z.B. eine eigene Funktion `print`).**
- A: Die eigene Deklaration verdeckt den Namen aus `std.lang` in ihrem ganzen Gültigkeitsbereich. Das ist kein
  Fehler und keine Überladung: Mit einem eigenen `fn print(i32 x)` ist `print("a")` ein Fehler. Mit
  `import std.lang;` bleibt das Original als `lang.print` erreichbar. **(Empfehlung)**
- B: Eine eigene Deklaration mit gleichem Namen ist ein Fehler.
- C: Sie bildet mit der Funktion aus `std.lang` eine Überladung.

**F30 – Was "`std` ist reserviert" genau heißt.**
- A: `std` ist kein Schlüsselwort und als Name einer Variable, eines Feldes oder einer Funktion erlaubt. Ein
  Ordner `std/` oder eine Datei `std.ipp` direkt im Quellordner ist ein Fehler, ebenso `import … as std;`. Das
  gilt auch, wenn `--stdlib <Pfad>` angegeben ist. Die Regel betrifft nur den Quellordner des Programms, nicht
  den Ordner aus `--stdlib`, der selbst den Ordner `std/` enthält (Entwurf 6.10). **(Empfehlung)**
- B: `std` ist überall als Name verboten.

**F31 – `import std;`.**
- A: Die Bibliothek enthält ein Modul `std` (Datei `std.ipp` neben dem Ordner `std/`), das jedes andere Modul
  mit `export import` weitergibt. Ein Modul und ein Paket mit gleichem Namen dürfen nebeneinander bestehen,
  auch in Anwenderprogrammen. **(Empfehlung, weil keine neue Sprachform nötig ist)**
- B: `import <Paket>;` macht alle Module eines Pakets unter dem Paketnamen erreichbar, für jedes Paket.
- Welche Module umfasst `import std;`: alle außer `std.lang` (das ist ohnehin sichtbar)? **(Empfehlung: ja)**

**F32 – Prüfen der Symbole einer DLL beim Kompilieren.**
- A: Geprüft werden nur DLLs mit Ordner (die beim Kompilieren existieren müssen). Fehlt ein Symbol aus
  `import_from` in ihrer Export-Tabelle, ist das ein **Fehler**. System-DLLs (ohne Ordner) werden nie geprüft,
  damit das Ergebnis nicht vom Rechner abhängt. **(Empfehlung)**
- B: wie A, aber nur eine **Warnung**.

**F33 – Einzelheiten von `print` und `println`.**
- A: `println(s)` schreibt `s` und danach genau U+000A (LF), auch unter Windows (kein CR LF). Bei umgeleiteter
  Ausgabe wird UTF-8 ohne BOM geschrieben, eine einzelne Surrogat-Einheit als U+FFFD. `print(null)` und
  `println(null)` sind undefiniertes Verhalten. **(Empfehlung)**
- B: wie A, aber `println` schreibt unter Windows CR LF (U+000D U+000A).

**F34 – Text der Meldung bei einem Laufzeitfehler.**
- A: Der Wortlaut bleibt dem Bauenden überlassen. Die Spec legt nur fest: eine Meldung auf der Fehlerausgabe,
  Exit-Code 70. Tests vergleichen die Fehlerausgabe nicht. **(Empfehlung)**
- B: Die Spec legt den Text jeder Laufzeitmeldung fest.

**F35 – Fortsetzung mit `\` und `#ifdef` auf die Zielinformationen.**
- A: Steht ein Backslash als **letztes Zeichen** einer Direktivenzeile (direkt vor dem Zeilenumbruch, ohne
  Leerzeichen und ohne Kommentar dahinter), setzt die nächste Zeile die Direktive fort. Das gilt für jede
  Direktive. Der Zeilenumbruch zählt dann als Leerraum zwischen Tokens. Ein Backslash außerhalb von
  Direktiven, Strings und Textblöcken ist ein Fehler. `#ifdef Target` und `#ifdef Arch` sind Fehler, die
  Zielinformationen fragt man nur mit `#switch-start` ab (Spec 16.3). **(Empfehlung)**
- B: wie A, aber die Fortsetzung gilt nur für `#define`.
- C: wie A, aber `#ifdef Target` ist erlaubt und immer wahr.

**F36 – Statische Initialisierung, die über einen Methodenaufruf ein eigenes, noch nicht berechnetes Feld
liest.** Spec 10.6 erlaubt einem `static`-Feld nur das Lesen von Feldern **darüber**. Liest der Startwert aber
über einen Methodenaufruf ein Feld **darunter**, sagt die Spec nicht, was passiert.
- A: Das Feld hat dann noch seinen Nullwert (`0`, `null` …). Das ist festgelegtes Verhalten, und der Compiler
  warnt, wenn er es direkt sieht. **(Empfehlung)**
- B: Das Programm bricht mit einem Laufzeitfehler ab (Exit-Code 70).
- C: undefiniertes Verhalten.

**F37 – Aufteilen der Kommandozeile unter Windows.** (Spec 5.3; Entwurf 6.9) Der Laufzeit-Einstieg holt die
Kommandozeile mit `GetCommandLineW` und teilt sie in `argv` auf. `CommandLineToArgvW` liegt in `shell32.dll` und
ist nach Entwurf 1 nicht erlaubt.
- A: nach den Regeln der Microsoft-C-Laufzeit:
  - Leerzeichen und Tabulator trennen Argumente außerhalb von Anführungszeichen.
  - Ein Anführungszeichen `"` beginnt oder beendet einen Abschnitt in Anführungszeichen. Es gehört nicht zum
    Argument. Innerhalb eines solchen Abschnitts ergibt `""` ein Anführungszeichen im Argument, und der
    Abschnitt geht weiter.
  - 2n Backslashes vor einem Anführungszeichen ergeben n Backslashes. Das Anführungszeichen wirkt dann wie im
    vorigen Punkt (n ist eine Anzahl ab 1).
  - 2n + 1 Backslashes vor einem Anführungszeichen ergeben n Backslashes und ein Anführungszeichen im Argument
    (n ist eine Anzahl ab 0). `\"` ergibt also ein Anführungszeichen.
  - Backslashes, auf die kein Anführungszeichen folgt, bleiben unverändert.
  - `argv[0]` reicht bis zum ersten Leerzeichen oder Tabulator außerhalb von Anführungszeichen.
    Anführungszeichen werden entfernt, Backslashes bleiben dort immer unverändert.
  - Eine einzelne Surrogat-Einheit wird bei der Umwandlung nach UTF-8 zu U+FFFD.

  **(Empfehlung)**
- B: nur an Leerraum trennen, ohne Regeln für Anführungszeichen.

**F38 – Stößt ein Objekt einer Unterklasse die statische Initialisierung der Oberklassen an?** (Spec 10.6,
*Initialization*; Entwurf 6.4, *Lazy Statics*) Die Antwort kommt nach Spec 10.6, *Initialization*.
- A: Ja. Das Erzeugen eines Objekts initialisiert zuerst die Oberklassen, von der obersten nach unten, danach
  die Klasse selbst. Ein Zugriff auf ein geerbtes statisches Mitglied über die Unterklasse initialisiert die
  Klasse, die das Mitglied deklariert. **(Empfehlung)**
- B: Nein, nur die Klasse des Objekts. Der Konstruktor der Oberklasse liest dann die Nullwerte ihrer zur
  Laufzeit berechneten `static`-Felder, wenn sie noch nicht initialisiert ist.

**F45 – Welche DLLs und Symbole ein Programm beim Start braucht.** (Spec 15; Entwurf 1, 4.1 Zeile *DLL_PATH*,
6.8)
- A: In die Import-Tabelle kommen genau die `import_from`-Symbole, die das übersetzte Programm aufrufen kann,
  und ihre DLLs. Ein `DLL_PATH` ohne benutztes Symbol wird weder importiert noch kopiert. Fehlt beim Start eine
  importierte DLL oder ein Symbol, startet das Programm nicht. Das legt Windows fest. Die Spec sagt dazu
  bisher nichts, in Spec 15 kommt es als *is unspecified*. **(Empfehlung)**
- B: Jede deklarierte DLL und jedes deklarierte Symbol wird importiert, und jede DLL mit Ordner wird kopiert.

**F46 – Erschöpfte Ressourcen.** (Entwurf 4.1, Zeile *Laufzeitfehler*)
- A: Reicht der Speicher für `new` nicht, kann ein Thread nicht gestartet werden oder schlägt das Schreiben der
  Ausgabe fehl, ist das ein Laufzeitfehler (Meldung auf der Fehlerausgabe, Exit-Code 70). **(Empfehlung)**
- B: undefiniertes Verhalten.
