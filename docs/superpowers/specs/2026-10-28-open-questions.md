# Offene Fragen an den Besitzer – Referenz-Compiler für i++

Stand: 15.12.2026 · Branch: `ipp-m0-b` · **Alle Fragen außer F72, F84, F85 bis F89, F91 bis F101, F103 bis F126,
F128 bis F133, F134 bis F136, F137 bis F142, F200 bis F206, F208 bis F211 und F219 bis F225 sind beantwortet**
(28.10. bis 15.12.2026; F74 und F207 am 02.12.2026; F212 bis F214 am 08.12.2026; F215 bis F217 am 09.12.2026; F218 am
14./15.12.2026).
F72, F84, F85 bis F89, F91 bis F101, F103 bis F126, F128 bis F133, F134 bis F136, F137 bis F142, F200 bis F206, F208
bis F211 und F219 bis F225 sind offen oder teilweise offen (von F111 sind Teil 3 und Teil 4
am 09.11.2026 beantwortet; von F118 Teil 1 am 16.11.2026; von F124 Teil 6 am 13.11.2026, die Teile 2 bis 5 und 8 bis 13
am 16.11.2026 und der Rest von Teil 4 am 17.11.2026, Teil 7 und 14 entfallen; von F137 Teil 1 bis 4, von F138 Teil 1
und 2, von F139 Teil 1, 2 und 4, von F140 Teil 1 bis 3, von F141 Teil 1 bis 5 und von F142 Teil 1 und 2 am 18.11.2026;
von F119 Teil 5 und 7, von F123 Teil 2, von F200 Teil 4 und von F203 Teil 1 am 02.12.2026; von F119 Teil 8 am
03.12.2026); zu F30 und F59 gibt es Ergänzungen vom 02.12.2026; F127 ist am 16.11.2026 beantwortet; F90 ist mit F89
zusammengelegt.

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
> Bestätigungen zum Ablauf. F49–F55 sind beim Beantworten aus den Antworten des Besitzers entstanden, F56–F61 bei
> der Prüfung der Antworten (Gruppe F), F62–F66 bei der Freigabe der Vorschläge aus Entwurf 4.1 und F67 und F68 aus
> einer Klarstellung des Besitzers zu F53 (F62–F68: Gruppe G), F69 bis F72 beim Schreiben des Arbeitsplans (Gruppe H),
> F73 bis F76 beim Schreiben von Spec 0 in Aufgabe M0.2 (Gruppe I), F77 bis F79 beim Schreiben von Spec 1 und 2 in
> Aufgabe M0.3 und F80, F81 bei der Prüfung dieser Aufgabe (Gruppe J), F82 und F83 aus Änderungen, die der Besitzer
> beim Lesen des Leitfadens verlangt hat, F84 bei der Prüfung dieser Änderungen (Gruppe L), F85 bis F92 beim
> Schreiben von Spec 3 und 4 in Aufgabe M0.5 (Gruppe M), F93 bis F101 beim Schreiben von Spec 5, 6, 7, 9.1 und 13.3
> in Aufgabe M0.6 und bei ihrer Prüfung (Gruppe N), F102 aus einem neuen Sprachmittel, das der Besitzer verlangt hat
> (Gruppe O), F103 bis F116 beim Schreiben von Spec 6.3, 8 und 9 in Aufgabe M0.7 und bei ihrer Prüfung (Gruppe P),
> F117 bis F127 beim Schreiben von Spec 10 und 11 in Aufgabe M0.8 und bei ihrer Prüfung (Gruppe Q), F128 bis F133
> beim Schreiben von Spec 19 in Aufgabe M0.9 (Gruppe R), F134 bis F136 sowie die Teile 3 und 4 von F100 beim Schreiben
> von Spec 13 und 14 in Aufgabe M0.11 (Gruppe S), F137 bis F142 aus neuen Sprachmitteln, die der Besitzer am
> 18.11.2026 verlangt hat (Gruppe V), F200 bis F208 beim Überarbeiten von Spec 12 in Aufgabe M0.10 (Gruppe T) und
> F209 bis F225 beim Überarbeiten von Spec 5.1, 15, 16, 18 und 20 in Aufgabe M0.12 und im Review zu PR #14 (Gruppe U).
> F49–F55 stehen am Ende ihrer Gruppe.
>
> **Antworten:** Jede Antwort steht direkt unter ihrer Frage in einem Absatz **Antwort (<Datum>):** (`<Datum>` ist
> ein Platzhalter für den Tag der Antwort). Ein Buchstabe nennt die gewählte Option. Weicht der Besitzer von den
> Optionen ab, steht sein Wortlaut in „…“, danach die Regel, die daraus folgt, so wie der Besitzer sie auf
> Rückfrage bestätigt hat: unter **Bedeutung:** (auch *Bedeutung von Teil …* oder *Bedeutung des Zusatzes*), in
> den Sätzen direkt nach dem Wortlaut oder in einer eigenen Frage, die die Antwort mit Nummer nennt (z.B. F52).
> Eine Frage mit mehreren Teilen nennt die Antwort für jeden Teil. Wurden die Teile an verschiedenen Tagen
> beantwortet, steht das Datum hinter jedem Teil statt hinter **Antwort**. Eine
> Option, die erst beim Beantworten hinzukam, heißt "beim Beantworten ergänzt". Gilt eine Antwort, die einer
> früheren Antwort widerspricht, sagt die spätere Frage das ausdrücklich. Für eine Antwort gilt dieselbe
> Verbindlichkeit wie für die Frage (siehe oben): Sie wird erst verbindlich, wenn sie in der Spec bzw. im Entwurf
> steht.

---

## K – Bestätigungen zum Ablauf

**K1 – Interface-Änderungen.** Wenn der Bauende ein vorhandenes Interface (z.B. `Frontend`, `CompilerOptions`)
ändern muss: Reicht eine Begründung im Javadoc und im Arbeitsplan?
- A: Ja, ohne Rückfrage. **(Empfehlung)**
- B: Nein, jede Interface-Änderung braucht vorher die Zustimmung des Besitzers.

**Antwort (28.10.2026):** A.

**K2 – `@@pp` nach der Klammer-Pflicht.** Nach der Regel aus Entwurf 4, Zeile *Klammer-Pflicht* ("der Operand
von Präfix-`&` und Präfix-`@` ist ein einzelner unqualifizierter Name oder eine Klammer") ist `@@pp` (Zeiger auf Zeiger zweimal dereferenzieren) ein Fehler, man schreibt
`@(@pp)`. Bisher steht `@@pp = 9;` als gültiges Beispiel im Leitfaden (Kapitel 7).
- A: `@@pp` ist ein Fehler, man schreibt `@(@pp)`. Der Leitfaden wird angepasst. **(Empfehlung, folgt dem
  Wortlaut der Regel)**
- B: Mehrere `@` hintereinander sind erlaubt (Ausnahme von der Regel). Nach dem letzten `@` einer Kette steht
  ein Operand nach der Regel aus Entwurf 4, Zeile *Klammer-Pflicht*. Eine Kette aus `&` und `@` gemischt
  (`&@p`, `@&x`) ist ein Fehler.

**Antwort (28.10.2026):** B. `@@pp = 9;` bleibt gültig, `@@p.x` ist ein Fehler (nach dem letzten `@` steht `p.x`,
also kein einzelner Name), man schreibt `@@(p.x)` oder `(@@p).x`.

**K3 – Typ eines Array-Index.** Welche Typen darf `i` in `a[i]` haben?
- A: jeden Ganzzahltyp (`i8` bis `u64`), wie ein Zeiger-Offset in Spec 9.2. **(Empfehlung)**
- B: nur `i64`, passend zu `.length`.

**Antwort (28.10.2026):** A.

**K4 – Umgang mit offenen Lücken während einer Etappe.**
- A: Lücken werden gesammelt und am Ende der Etappe gemeinsam vorgelegt. Eine Lücke, die die ganze Etappe
  aufhält, wird sofort vorgelegt. Eine Etappe darf mit offenen Lücken abgeschlossen und gepusht werden, wenn
  jede Lücke im Arbeitsplan steht und vorgelegt ist. Der abhängige Teil wird nachgeholt, sobald die Antwort
  kommt. Spätere Etappen dürfen beginnen. **(Empfehlung)**
- B: Eine Etappe bleibt offen, bis alle ihre Lücken beantwortet und umgesetzt sind. Die nächste beginnt erst
  danach.
- In beiden Optionen gilt für M0 die Regel aus Entwurf 5 (Spalte *fertig, wenn*): M0 gilt auch mit
  unbeantworteten Fragen als fertig.

**Antwort (28.10.2026):** A.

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

**Antwort (28.10.2026):** Vergleiche: A. Logik: C. Zusammen mit F2 A folgt: `a < b == c < d` ist ein Fehler, man
schreibt `(a < b) == (c < d)`. Wegen F48 enthält Stufe 2 keinen Cast `(T) x` mehr. `cast<T>(x)` steht in Stufe 1
neben `unsafe_cast<T>(x)`. Die neuen Operatoren `<<<` und `>>>` (F50) stehen wie `<<` und `>>` in keiner Stufe.

**F2 – Mehrere Operatoren hintereinander.** Festgelegt ist "Gleiche Operatoren hintereinander sind erlaubt".
- A: Operatoren **derselben Stufe** dürfen hintereinander stehen, von links nach rechts zusammengefasst:
  `a + b - c` ist `(a + b) - c`, `a * b / c % d` ist `((a * b) / c) % d`. Von `<<`, `>>`, `&`, `|`, `^` darf
  nur **derselbe** Operator hintereinander stehen: `a & b & c` und `a << b << c` sind erlaubt, `a & b | c` und
  `a << b >> c` sind Fehler. Vergleiche dürfen nicht hintereinander stehen: `a == b == c` und `a < b < c` sind
  Fehler. **(Empfehlung)**
- B: Nur **dasselbe Token** darf hintereinander stehen: `a + b + c` ist erlaubt, `a + b - c` braucht Klammern.

**Antwort (28.10.2026):** A. Für `<<<` und `>>>` gilt dasselbe wie für `<<` und `>>` (F50, Teil 4).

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

**Antwort (28.10.2026):** Maskierung: weder A noch B, eigene Antwort: „einmal << für shift und <<< für ein roll. bei
<< 9 für u8 wird somit alles 0 während bei <<< die bits rotieren. das selbe gilt für die andere richtung.“
Typ der Weite: C.
**Bedeutung:** `<<` und `>>` maskieren die Weite **nicht**. Ist die Weite mindestens die Bitbreite des linken Typs,
ergibt `<<` den Wert 0. `>>` ergibt bei Typen ohne Vorzeichen 0, bei Typen mit Vorzeichen den Wert aus F49, Teil 1.
`u8 x = 1; x << 9` ergibt 0. Eine negative Weite regelt F49, Teil 2. Neu sind die Operatoren `<<<` (Rotation nach
links) und `>>>` (Rotation nach rechts), Einzelheiten in F50. Der Satz "Zu große Schiebeweiten werden maskiert" in
Entwurf 4, Zeile *Neue Operatoren*, entfällt damit.

**F4 – Zahlen wie `3.f`, `3.e5`, `3._`.** Festgelegt ist "`3.` bleibt erlaubt". Spec 2.5 sagt nicht, was gilt,
wenn direkt nach dem Punkt ein Buchstabe oder `_` folgt.
- A: Das ist ein Fehler. Man schreibt `3.0f` und `3.0e5`. `3.` allein ist das `f64`-Literal 3,0.
  **(Empfehlung)**
- B: `3.f` ist das `f32`-Literal 3,0, und `3.e5` ist `3.0e5`. `3._` ist ein Fehler.

**Antwort (28.10.2026):** eigene Antwort: „alles gültig, aber das _ ist nur an jeder dritten stelle erlaubt. Das
zwingt den Programmierer die Zahlen ordentlich zu schreiben. "1_000", "0.000_1" sind gültig aber nicht "10_0"
0._1 ist nicht gültig.“
**Bedeutung:** Für `3.f` und `3.e5` gilt B: `3.f` ist das `f32`-Literal 3,0, `3.e5` ist `3.0e5`. `3._` ist ein
Fehler, weil `_` direkt nach dem Punkt steht. Die neue Regel für `_` steht in F51.

**F5 – Division durch 0 und Minimum / −1.**
- A: Bei Ganzzahlen sind `/` und `%` durch 0 undefiniertes Verhalten. Minimum / −1 ergibt nach Spec 4.3
  (Überlauf läuft über) wieder das Minimum, bei `i32` also −2147483648, und Minimum % −1 ergibt 0. Der
  Compiler erzeugt dafür eigenen Code, weil der Befehl `idiv` sonst abbricht. **(Empfehlung)**
- B: Auch Minimum / −1 und Minimum % −1 sind undefiniertes Verhalten.
- Bei Gleitkomma gilt in beiden Fällen IEEE 754 (z.B. 1.0 / 0.0 ist +∞).
- C (beim Beantworten ergänzt): wie Java. `/` und `%` durch 0 beenden das Programm mit einem Laufzeitfehler
  (Exit-Code 70), Minimum / −1 wie A.

**Antwort (28.10.2026):** B. Ganzzahl-`/` und -`%` durch 0 sowie Minimum / −1 und Minimum % −1 sind undefiniertes
Verhalten.

**F43 – `>>` aus Makros.** (Entwurf 4, *Shift nach rechts*; Spec 16.4) Der Parser setzt zwei `>` zu `>>`
zusammen, wenn sie laut `SourceSpan` ohne Zeichen dazwischen stehen. Bei Tokens aus einer Makro-Ersetzung zeigt
ein Token auf zwei Stellen (Spec 16.4): die Stelle in der `#define`-Zeile und die Stelle der Benutzung. Welche
zählt?
- A: Zusammengesetzt wird nur, wenn beide `>` aus derselben Quelle stammen und dort ohne Zeichen dazwischen
  stehen: beide aus dem Quelltext, oder beide aus derselben Stelle einer `#define`-Zeile. `#define SHR >>` und
  dann `x SHR 2` ist ein Shift. `#define G >` und dann `a G> b` ist kein Shift, sondern ein Fehler.
  **(Empfehlung)**
- B: Tokens aus Makros werden nie zusammengesetzt.

**Antwort (28.10.2026):** A. Die Regel gilt genauso für die drei `>` von `>>>` und für `>>>=` (F50, Teil 3): Alle
beteiligten Tokens stammen aus derselben Quelle und stehen dort ohne Zeichen dazwischen.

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
- C (beim Beantworten ergänzt): Die Form `(T) x` entfällt. Jeder Cast heißt `cast<T>(x)`.

**Antwort (28.10.2026):** C. Anlass war der Einwand des Besitzers „wir haben doch cast<T>(x) und unsafe_cast<T>(x)“.
`cast<T>(x)` stand bis dahin weder in der Spec noch im Entwurf.
**Bedeutung:** Die Form `(T) x` entfällt ganz, für Zahl-Umwandlungen und für Downcasts. Man schreibt
`cast<i64>(x)` statt `(i64) x`. `cast` ist ein Schlüsselwort (Token-Art `CAST`). `cast<T>(x)` steht in Rangstufe 1
neben `unsafe_cast<T>(x)` (F1). Die Downcast-Regeln aus Spec 10.7 gelten für `cast<T>(x)` statt für `(T) x`. Jede
Klammer `( … )` in einem Ausdruck ist damit eine Klammer: `(a) & b` ist Bit-Und, `(a) - b` eine Subtraktion,
`(f)(3)` ein Aufruf.

**F49 – Schiebeweite bei `<<` und `>>` ohne Maskierung.** (entstanden aus F3; Entwurf 4, Zeile *Neue Operatoren*)
Nach F3 maskieren `<<` und `>>` die Weite nicht.
- Teil 1 – Was ergibt `>>` bei einem Typ mit Vorzeichen, wenn die Weite mindestens die Bitbreite ist?
  - A: Jedes Bit ist gleich dem Vorzeichenbit: 0 bei einem Wert ≥ 0, −1 bei einem Wert < 0. `i8 x = -4; x >> 9`
    ergibt −1. Das ist dasselbe wie neunmal um 1 schieben. **(Empfehlung)**
  - B: immer 0.
- Teil 2 – Was gilt bei einer negativen Weite (z.B. `x << -1`)?
  - A: wie eine zu große Weite: 0, bzw. bei `>>` auf einem Typ mit Vorzeichen der Wert aus Teil 1.
    **(Empfehlung, kein Mehraufwand)**
  - B: undefiniertes Verhalten (wie C und C++).
  - C: Schieben in die andere Richtung: `x << -n` ist `x >> n`, und `x >> -n` ist `x << n`. `n` ist der
    mathematische Betrag der Weite, ohne Überlauf. Ist `n` mindestens die Bitbreite, gilt die Regel für zu große
    Weiten in der neuen Richtung.
  - D: Laufzeitfehler (Exit-Code 70).
- Aufwand auf x86-64 bei einer Weite, die erst zur Laufzeit feststeht: Die Regel aus F3 kostet etwa 2 Befehle
  (`cmp` und `cmov`). A und B kosten nichts zusätzlich, C kostet etwa 4 bis 6 Befehle statt 2, D einen Vergleich
  mit Sprung. Bei einer Weite, die beim Kompilieren feststeht, kostet keine Option etwas.

**Antwort (28.10.2026):** Teil 1: A. Teil 2: C, mit dem Zusatz: „der Compiler soll es möglichst wegoptimieren, wenn
erkannt werden kann das es immer positiv an einer stelle ist.“
**Bedeutung des Zusatzes:** Kann der Compiler an einer Stelle beweisen, dass die Weite nie negativ ist (z.B. weil
ihr Typ kein Vorzeichen hat oder ihr Wert beim Kompilieren feststeht), erzeugt er dort keinen Code für die andere
Richtung. Das ändert kein Verhalten, nur den erzeugten Code, und kommt nicht in die Spec.

**F50 – Rotation mit `<<<` und `>>>`.** (entstanden aus F3) `<<<` rotiert nach links, `>>>` nach rechts. Die Weite
darf jeden Ganzzahltyp haben, das Ergebnis hat den Typ des linken Operanden (F3, C).
- Teil 1 – Wie wirkt die Weite?
  - A: Sie wird mathematisch modulo Bitbreite genommen (Ergebnis 0 bis Bitbreite − 1, beide eingeschlossen), auch
    wenn sie negativ ist. Bei `u8`: `x <<< 9` ist `x <<< 1`, `x <<< -1` ist `x <<< 7` und damit `x >>> 1`.
    **(Empfehlung, auf x86-64 genau ein Befehl `rol` bzw. `ror`)**
  - B: wie A, aber eine negative Weite ist undefiniertes Verhalten.
- Teil 2 – Für welche Typen?
  - A: alle Ganzzahltypen. Rotiert wird das Bitmuster: `i8` mit Wert −128 `<<< 1` ergibt 1. **(Empfehlung)**
  - B: nur Typen ohne Vorzeichen (`u8` bis `u64`).
- Teil 3 – Zuweisungsformen und Tokens:
  - A: `<<<=` und `>>>=` gibt es. `<<<` ist ein Token `LESS_LESS_LESS`, `<<<=` ein Token `LESS_LESS_LESS_EQUAL`.
    `>>>` sind drei Tokens `GREATER`, `>>>=` die Tokens `GREATER`, `GREATER`, `GREATER_EQUAL`. Der Parser setzt
    sie nach denselben Regeln zusammen wie `>>` (Entwurf 4, *Shift nach rechts*; F43). Grund: In
    `Box<Box<Box<i32>>>` stehen am Ende drei schließende `>`. **(Empfehlung)**
  - B: keine Zuweisungsformen.
- Teil 4 – Dürfen sie hintereinander stehen?
  - A: nur derselbe Operator, wie bei `<<` nach F2 A: `a <<< b <<< c` ist `(a <<< b) <<< c`. `a <<< b >>> c` und
    `a <<< b << c` sind Fehler. **(Empfehlung)**
  - B: nie, immer mit Klammern.
  - C: `<<`, `>>`, `<<<` und `>>>` frei mischbar, von links nach rechts (wie Java und C; ändert F2 A).
- **Klarstellung:** `>>>` ist in i++ eine Rotation, nicht wie in Java ein Shift nach rechts ohne Vorzeichen.

**Antwort (28.10.2026):** Teil 1: A. Teil 2: A. Teil 3: A. Teil 4: A.

**F51 – Wo `_` in Zahlen stehen darf.** (entstanden aus F4; Spec 2.4, 2.5) Spec 2.4 erlaubt `_` heute zwischen zwei
Ziffern, nicht am Anfang, nicht am Ende und nicht direkt nach dem Präfix (`1_000_000`, `0xFF_FF`). Nach F4 darf
`_` in Dezimalzahlen nur nach je drei Ziffern stehen. Gezählt wird vor dem Punkt (und in einer Zahl ohne Punkt) von
rechts, nach dem Punkt vom Punkt aus nach rechts: `1_000` und `0.000_1` sind gültig, `10_0` und `0._1` Fehler.
- Teil 1 – Gilt die Dreier-Regel auch für Hex-, Binär- und Oktal-Literale?
  - A: Hex und Binär in Vierergruppen, Oktal in Dreiergruppen. `0xFF_FF` wird ein Fehler. **(Empfehlung)**
  - B: alle in Dreiergruppen.
  - C: nur Dezimalzahlen. Hex-, Binär- und Oktal-Literale behalten die Regel aus Spec 2.4.
- Teil 2 – Muss `_` an **jeder** Gruppengrenze stehen?
  - A: alle oder keine, getrennt für den Teil vor und den Teil nach dem Punkt: `1_000_000` gültig, `1000_000`
    Fehler. **(Empfehlung)**
  - B: Jedes `_` muss an einer Gruppengrenze stehen, aber nicht an jeder Grenze steht eines: `1000_000` gültig.
- Teil 3 – Darf `_` im Exponenten stehen?
  - A: nein, Fehler. **(Empfehlung)**
  - B: ja, mit der Dreier-Regel wie vor dem Punkt.

**Antwort (28.10.2026):** Teil 1: C, Wortlaut: „Aber ich will das es nur bei Dezimal verbindlich ist. Ansonsten soll
der Programmierer frei entscheiden düfen wo er _ setzt.“ Teil 2: B. Teil 3: B.
**Bedeutung:** *Dezimalzahl* heißt hier: ein Ganzzahl-Literal ohne Präfix oder ein Gleitkomma-Literal. Ein Literal
besteht aus bis zu drei Ziffernteilen: dem Teil vor dem Punkt, dem Teil nach dem Punkt und dem Exponenten (die
Ziffern nach `e`, ohne Vorzeichen). In einer Dezimalzahl steht `_` nur zwischen zwei Ziffern desselben Teils (Spec
2.4) und zusätzlich nur an einer Gruppengrenze:
- im Teil vor dem Punkt und im Exponenten: Rechts vom `_` folgen bis zum Ende des Teils eine durch 3 teilbare
  Anzahl Ziffern (3, 6, 9 und jedes weitere Vielfache von 3). `_` zählt dabei nicht als Ziffer.
- im Teil nach dem Punkt: Links vom `_` stehen bis zum Punkt eine durch 3 teilbare Anzahl Ziffern (wie oben).
`1_000`, `1000_000`, `0.000_1`, `1_000.000_1` und `1_000f` sind gültig. `10_0`, `1_0000`, `0._1`, `3._` und
`1_000_.5` sind Fehler.

---

## B – Referenzparameter, Funktionszeiger, Überladen

**F6 – Was hinter `ref` stehen darf.**
- A: Alles, was Spec 13.1 als Argument erlaubt (Variable, Parameter, Feld, Array-Element), ohne Klammer-Pflicht:
  `ref x`, `ref o.f`, `ref a[i]`. Ein `&T`-Parameter verlangt bei **jedem** Aufruf `ref`, auch über einen
  Funktionszeiger. `ref` vor einem Argument, dessen Parameter kein `&T` (und kein Parameter vom Typ einer
  variablen Typliste, siehe F16) ist, ist ein Fehler. **(Empfehlung)**
- B: wie A, aber mit Klammer-Pflicht wie bei `&`: `ref (o.f)`, `ref (a[i])`.
- C: nur einfache Namen: `ref x`.

**Antwort (28.10.2026):** A.

**F7 – `&synchronized volatile T`.**
- A: Erlaubt. Ein Referenzparameter trägt dieselben Zusätze wie die Variable, auf die er zeigt: `&i32`,
  `&synchronized i32`, `&volatile i32` oder `&synchronized volatile i32`. Das Argument muss genau dieselben
  Zusätze haben, in beide Richtungen: `synchronized i32` an `&i32` ist ein Fehler, `i32` an
  `&synchronized i32` ebenso. Die Zusätze gehören auch zu `@fn`-Typen: `@fn (&synchronized i32)`.
  **(Empfehlung)**
- B: Nur einer der beiden Zusätze ist erlaubt.

**Antwort (28.10.2026):** A.

**F8 – Was man aufrufen kann.** Festgelegt ist "Aufruf nur `f(3)`", gemeint war: nicht `(@f)(3)`.
- A: Jeder Ausdruck vom Typ `@fn …` kann aufgerufen werden: `f(3)`, `handlers[i](3)`, `make()(3)`, `o.cb(3)`.
  `(@f)(3)` ist ein Fehler. Ein Feld und eine Methode mit gleichem Namen in derselben Klasse (auch geerbt)
  sind ein Fehler, damit `o.cb(3)` eindeutig ist. **(Empfehlung)**
- B: Nur ein einfacher Name einer Variable oder eines Parameters kann aufgerufen werden.
- Beim Beantworten in zwei Teile getrennt, weil Option A zwei Fragen enthielt: Teil a – welche Ausdrücke man
  aufrufen kann. Teil b – ob ein Feld und eine Methode in derselben Klasse gleich heißen dürfen.

**Antwort (28.10.2026):** Teil a: A (jeder Ausdruck vom Typ `@fn …`). Teil b: eigene Antwort: „Wenn es eine funktion
gibt und man ein feld nach ihr benennen will oder umgekehrt ist das ein fehler. außer das feld/methode ist in der
Erbung nicht sichtbar,“
**Bedeutung von Teil b:** Ein Feld und eine Methode mit gleichem Namen in derselben Klasse sind ein Fehler, auch
wenn eines von beiden geerbt ist. Ein geerbtes Feld oder eine geerbte Methode zählt nicht mit, wenn sie in der
Unterklasse nach Spec 10.2 nicht sichtbar ist. Beispiel: Die Klasse `Base` im Modul `a` hat das Feld
`f64 cache;` (ohne `protected` und ohne `export`, also nur im Modul `a` sichtbar). Eine Unterklasse von `Base` in
einem anderen Modul darf eine Methode `cache` haben. (Hinweis vom 16.11.2026: Seit F118 Teil 1 C braucht das Feld
einen Startwert, `f64 cache = 0.0;`; die Bedeutung von Teil b ändert sich dadurch nicht.)

**F9 – Methodenzeiger `&(K.m)`.** (`K` und `m` sind Platzhalter für einen Klassen- und einen Methodennamen.)
- A: `&(K.m)` mit einem Klassen- **oder Interface**namen `K` und einer Instanzmethode `m` ergibt einen Zeiger,
  dessen erster Parameter vom Typ `K` ist. Bei `fn i32 m(i32 x)` hat er den Typ `@fn i32 (K, i32)`.
  Aufgerufen wird die Methode der tatsächlichen Klasse des übergebenen Objekts. Bei einer statischen Methode
  ergibt `&(K.m)` einen Zeiger ohne Objekt-Parameter (`@fn i32 (i32)`). `&(o.m)` mit einem **Objekt** `o` ist
  ein Fehler, gebundene Zeiger gibt es nicht. Das ist die einzige Stelle, an der eine Instanzmethode über den
  Klassennamen erreicht wird (Ausnahme von Spec 10.6). **(Empfehlung)**
- B: wie A, aber nur Klassennamen, keine Interfaces.

**Antwort (28.10.2026):** A.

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

**Antwort (28.10.2026):** A, mit dem Zusatz: „es muss ein Warning geben beim Compiler.“ Auf Rückfrage festgelegt,
wann: Der Compiler warnt auf der Zeile des Aufrufs, wenn mehr als eine Überladung passt und der Gewinner nicht jedes
Argument genau trifft. Ein Argument trifft genau, wenn es kein Literal ist und sein Typ gleich dem Parametertyp
ist. Beispiele: `f(5)` bei `f(i32)` und `f(i64)` ruft `f(i32)` auf und gibt eine Warnung. `f(c)` mit `Circle c`
bei `f(Circle)` und `f(Shape)` ruft `f(Circle)` auf, ohne Warnung.

**F11 – Woher `&square` den Zieltyp bekommt, wenn `square` überladen ist.**
- A: Einen Zieltyp gibt es bei Deklaration und Zuweisung (der deklarierte Typ), bei `return` (Rückgabetyp), als
  Argument einer **nicht überladenen** Funktion mit **nicht generischem** Parametertyp, im Cast
  `(@fn …) &square` und bei `==`/`!=`, wenn der andere Operand einen festen Typ hat. Sonst nicht. Damit ist
  `new Thread(&add, ref total, 5)` mit überladenem `add` ein Fehler. Man schreibt
  `@fn (&i32, i32) f = &add;` und übergibt `f`. **(Empfehlung)**
- B: Nur bei Deklaration und Zuweisung.

**Antwort (29.10.2026):** A. Wegen F48 heißt der Cast in Option A jetzt `cast<@fn …>(&square)`.

---

## C – Generics und Threads

**F12 – Schreibweise der Einschränkungen.**
- A: Ein Typparameter steht als `T`, `T extends K`, `T implements (I, …)` oder `T extends K implements (I, …)`.
  Die Klammern nach `implements` sind Pflicht, auch bei einem einzigen Interface (`implements (I)`), weil ein
  Komma sonst den nächsten Typparameter beginnt. **(Empfehlung)**
- B: Klammern nur bei mehreren Interfaces: `T implements I` und `T implements (I, J)`.

**Antwort (28.10.2026):** B. Klarstellung des Besitzers am 29.10.2026 zu seinem Beispiel `T extends (A, B)` (siehe
F13): Es war nur ein Beispiel für die Liste. `extends` nimmt nur eine Klasse, Interfaces stehen hinter
`implements`. Diese Aufteilung ist dieselbe wie bei Klassen (Spec 10.5). **Klarstellung:** Die Klammern um mehrere
Interfaces gelten nur in einer Typparameterliste. Eine Klasse schreibt weiter ohne Klammern
`class Circle extends Shape implements Drawable, Sized` (Spec 10.5). Gültig sind also `T`, `T extends K`, `T implements I`,
`T implements (I, J)`, `T extends K implements I` und `T extends K implements (I, J)`. Dazu kommen
`primitive_type T` und `primitive_num T` (F52).

**F13 – Was ein Rumpf mit einem uneingeschränkten `T` tun darf, und welche Typargumente erlaubt sind.**
- A: Mit uneingeschränktem `T` nur: Variablen, Felder, Parameter und Rückgaben vom Typ `T`, Zuweisen,
  Weiterreichen. `==`, `!=`, `null`, `delete`, Operatoren und Mitglieder sind Fehler. Mit `T extends K` kommen
  die Mitglieder von `K` sowie `==`, `!=`, `null` und `delete` dazu, mit `implements (I, …)` die Methoden der
  Interfaces. Typargument darf **jeder** Typ sein: Zahltypen, `chr`, `bool`, `str`, Arrays, `@T`, `@fn …`,
  Klassen, Interfaces. `&T` nur als Element einer variablen Typliste (F16). `Box<&i32>` ist ein Fehler.
  **(Empfehlung)**
- B: Wie A, aber `==` und `!=` sind auch bei uneingeschränktem `T` erlaubt (bei Klassen und `str` vergleichen
  sie Adressen, bei Zahlen Werte).
- Beim Beantworten in zwei Teile getrennt: Teil a – was ein Rumpf mit einem uneingeschränkten `T` tun darf (A oder
  B). Teil b – welche Typargumente erlaubt sind (der Satz "Typargument darf **jeder** Typ sein …" aus A, oder nur
  Klassen und Interfaces wie in Java).

**Antwort (28.10.2026):** Teil a: A, mit eigener Erweiterung: „Ich habe erst zu allgemein "Nein" Tendiert aber,
erweitern wir das konzept der Generics: primitive_type und primitive_num. beispiel der liste in den klammern:
<T extends (A, B), primitive_type C, primitive_num D, E>“. Die Erweiterung steht in F52. Teil b: A.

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

**Antwort (30.10.2026):** A und D.

**F15 – Felder vom Typ einer variablen Typliste (`A... args`).**
- A: Jede generische Klasse darf ein solches Feld deklarieren. Es kann nur als Ganzes weitergereicht werden
  (`f(args...)`). **(Empfehlung)**
- B: Nur in Modulen des Pakets `std`. Anderswo ist es ein Fehler.

**Antwort (30.10.2026):** A.

**F16 – `ref` an eine variable Typliste.**
- A: An einen Parameter vom Typ einer variablen Typliste darf jedes Argument mit `ref` übergeben werden, auch
  im Anwendercode. Das zugehörige Element der variablen Typliste ist dann `&T` (bei `ref total` mit
  `i32 total` also `&i32`). Beim Weiterreichen mit `args...` wird dieses Element an einen Referenzparameter
  übergeben und muss deshalb zu einem `&T`-Parameter passen. **(Empfehlung)**
- B: Nur `Thread` aus der Standardbibliothek darf das (wo `Thread` deklariert ist: F19). Im Anwendercode ist
  `ref` an eine variable Typliste ein Fehler.

**Antwort (30.10.2026):** A.

**F17 – Wohin `args...` weitergereicht werden darf.**
- A: An eine Funktion, einen Konstruktor oder einen Funktionszeiger, dessen Parameterliste mit einem Parameter
  vom Typ **derselben** variablen Typliste endet (`fn <A...> work(A... a)` oder `@fn (A...)`). Davor dürfen
  andere Argumente stehen, dahinter keine: `work(1, args...)` ist erlaubt, `work(args..., 1)` ist ein Fehler.
  An eine Funktion ohne variable Typliste ist es ein Fehler. Der Typ `@fn (A...)` kommt in die Spec. **(Empfehlung)**
- B: Wie A, aber auch an eine nicht generische Funktion, wenn die Typen nach dem Einsetzen passen (dann wird
  erst nach dem Einsetzen geprüft).

**Antwort (30.10.2026):** A.

**F18 – Verhalten von `Thread`.**
- A: Der Konstruktor nimmt einen Funktionszeiger **ohne** Rückgabetyp (`@fn (A...)`), einer mit Rückgabetyp ist
  ein Fehler. Der Thread startet im Konstruktor. `join()` wartet, bis er endet. Ein weiteres `join()` kehrt
  sofort zurück. `delete t` wartet vorher wie `join()`. **(Empfehlung)**
- B: Wie A, aber ein Funktionszeiger mit Rückgabetyp ist erlaubt, und der Rückgabewert wird verworfen.

**Antwort (30.10.2026):** A.

**F19 – Wo `Thread` deklariert ist.**
- A: In `std.lang`. Ein Modul `std.thread` gibt es nicht. **(Empfehlung, weil B eine neue Sprachform braucht)**
- B: In `std.thread`. `std.lang` macht genau diese Klasse ohne Präfix sichtbar. Dafür bräuchte es eine neue
  Form, die eine einzelne Deklaration weitergibt (z.B. `export import std.thread.Thread;`).

**Antwort (30.10.2026):** B. Die neue Form legen F53 und F54 fest. Nach F54 steht in `std/lang.ipp` die Zeile
`export import Thread from <std/thread.ipp>;`. **Geändert durch F62 (02.11.2026):** `Thread` steht weiter im Modul
`std.thread`. Ein Modul `std.lang` gibt es nicht, also auch diese Zeile nicht.

**F20 – Was ein Data Race ist.** Festgelegt: Ein Data Race ist undefiniertes Verhalten.
- A: Ein Data Race liegt vor, wenn zwei Threads ohne festgelegte Reihenfolge auf dieselbe Variable zugreifen,
  mindestens einer schreibt, die Variable weder `synchronized` noch `volatile` ist und nicht beide Zugriffe in
  `synchronized`-Blöcken stehen, die diese Variable sperren. Ein Zugriff auf eine `volatile`-Variable ist nie
  Teil eines Data Race: `++` aus zwei Threads kann ein Update verlieren (Spec 14.2), das Ergebnis ist aber
  einer der möglichen Werte. **(Empfehlung)**
- B: Jeder gleichzeitige Zugriff ohne Lock mit mindestens einem Schreibzugriff ist ein Data Race, auch auf
  `volatile`.
- C (beim Beantworten ergänzt): wie A, aber bei einer `volatile`-Variable sind zwei ungeordnete Schreibzugriffe ein
  Data Race.

**Antwort (30.10.2026):** zuerst B, nach Rückfrage C. Grund der Rückfrage: B macht auch das Muster "ein Thread setzt
ein Flag, ein anderer liest es" zu undefiniertem Verhalten und widerspricht Spec 14.2 ("every read sees the latest
value written by any thread").
**Bedeutung:** Ein Data Race liegt vor, wenn zwei Threads ohne festgelegte Reihenfolge auf dieselbe Variable
zugreifen, mindestens einer davon schreibt, die Variable nicht `synchronized` ist und nicht beide Zugriffe in
`synchronized`-Blöcken stehen, die diese Variable sperren. Bei einer `volatile`-Variable (ohne `synchronized`) ist
es nur dann ein Data Race, wenn **beide** Zugriffe schreiben. Schreiben schließt `++`, `--`, `+=` und die übrigen
Zuweisungsformen ein. Beispiel: `volatile bool done;` – ein Thread schreibt `done = true;`, ein anderer liest
`done` in einer Schleife: kein Data Race. `volatile i32 v;` – zwei Threads führen `v++;` aus: Data Race,
undefiniertes Verhalten. Der Satz zu `++` in Spec 14.2 ("`++` and `+=` are allowed, but they are not one step:
another thread can write in between") wird in M0 entsprechend angepasst.

**F39 – Was sperrt `synchronized (a)`, wenn `a` ein Referenzparameter ist?** (Spec 14.3; Entwurf 6.4, *Locks*)
- A: die Variable des Aufrufers, auf die `a` verweist. Das ist derselbe Lock wie bei `synchronized (x)` im
  Aufrufer. **(Empfehlung, passt zu `&synchronized i32` aus F7)**
- B: den Parameter selbst. Das schließt den Aufrufer nicht aus.

**Antwort (30.10.2026):** A.

**F40 – Überladen und Warnungen in generischen Rümpfen.** (Entwurf 4.1, Zeile *Prüfen generischer Rümpfe*)
Beispiel: `f(x)` mit `x` vom Typ `T extends K`, dazu die Überladungen `f(K)` und `f(Circle)`.
- A: Aufrufe im Rumpf werden einmal aufgelöst, mit den Einschränkungen als Typen (`T extends K` zählt als
  `K`). Eine Kopie ruft immer dieselbe Überladung auf, auch `Box<Circle>` ruft `f(K)`. Warnungen entstehen nur
  aus dem Rumpf, nicht pro Kopie. **(Empfehlung, passt zu "einmal geprüft")**
- B: Jede Kopie löst neu auf: `Box<Circle>` ruft `f(Circle)`. Warnungen entstehen pro Kopie.

**Antwort (30.10.2026):** A.

**F41 – Statische Mitglieder generischer Klassen.** (Entwurf 4, Zeile *Generics*)
- A: Jede Belegung hat eigene `static`-Felder und eigene `static`-Methoden. Man erreicht beide nur mit
  vollständigen Typargumenten (`Box<i32>.count`, `Box<i32>.make()`), und `Box.count` ist ein Fehler.
  **(Empfehlung, folgt der Monomorphisierung)**
- B: Eine generische Klasse darf keine `static`-Felder haben. `static`-Methoden erreicht man wie in A.
- C: Alle Belegungen teilen sich die `static`-Felder und `static`-Methoden (`Box.count`, `Box.make()`). Dann
  darf weder der Typ eines solchen Felds noch die Signatur einer solchen Methode `T` enthalten.

**Antwort (30.10.2026):** A.

**F42 – Was generisch sein kann.** (Entwurf 4, Zeile *Generics*; Entwurf 4.1, Zeile *Generische Methoden*)
- A: Klassen (auch `abstract`), Interfaces, Funktionen und Methoden (Entwurf 4.1). Lambdas nicht. Eine Klasse
  setzt eine bestimmte Belegung eines generischen Interfaces um: `class C implements Comparable<C>`.
  **(Empfehlung)**
- B: nur Klassen, Funktionen und Methoden. `interface I<T>` ist ein Fehler.

**Antwort (30.10.2026):** A.

**F52 – Typparameter-Arten `primitive_type` und `primitive_num`.** (entstanden aus F13; Entwurf 4, Zeile
*Generics*; Entwurf 4.1, Zeile *Prüfen generischer Rümpfe*) Der Besitzer erweitert die Typparameterliste um zwei
Arten. Sein Beispiel: `<T extends (A, B), primitive_type C, primitive_num D, E>` (zu `extends (A, B)` siehe F12).
Das Wort steht vor dem Namen des Typparameters. Ein uneingeschränktes `T` bleibt nach F13 A.
- Teil 1 – Welche Typen darf `primitive_num D` annehmen?
  - A: alle Zahltypen: `i8`, `i16`, `i32`, `i64`, `u8`, `u16`, `u32`, `u64`, `f32`, `f64`. **(Empfehlung)**
  - B: nur Ganzzahltypen (`i8` bis `u64`).
- Teil 2 – Welche Typen darf `primitive_type C` annehmen? Im Rumpf erlaubt `primitive_type` `==` und `!=`.
  - A: alle Zahltypen sowie `chr` und `bool` (Spec 3), keine Verweise und keine Zeiger. **(Empfehlung)**
  - B: wie A und zusätzlich `str`.
- Teil 3 – Was darf ein Rumpf mit `primitive_num D`?
  - A: genau die Operationen, die die Spec für **jeden** der zehn Zahltypen erlaubt. Der Rumpf wird einmal geprüft
    (Entwurf 4.1). Erlaubt sind z.B. `+`, `-`, `*`, `/`, `+=`, `<`, `==` und `cast<…>` zwischen `D` und einem
    Zahltyp. Fehler sind `%` (nur Ganzzahlen, Spec 4.3), einstelliges `-` (nicht für `u8` bis `u64`, Spec 4.3) und
    die Bit-Operatoren. **(Empfehlung)**
  - B: Jede Belegung wird einzeln geprüft: `%` im Rumpf ist erlaubt, ein Fehler entsteht erst bei einer Belegung wie
    `f64`.
- Teil 4 – Darf ein Literal direkt als `D` stehen (`D x = 0;`)?
  - A: Nein. Ein Literal hat im generischen Rumpf seinen Standardtyp (`i32`, `f64`). Man schreibt
    `D x = cast<D>(0);`. **(Empfehlung)**
  - B: Ja, ein Ganzzahl-Literal von 0 bis 127 (beide eingeschlossen), bei `f32` und `f64` als Gleitkommawert.
- Teil 5 – Sind `primitive_type` und `primitive_num` Schlüsselwörter?
  - A: Ja, Token-Arten `PRIMITIVE_TYPE` und `PRIMITIVE_NUM`. `i32 primitive_num = 1;` ist ein Fehler.
    **(Empfehlung)**
  - B: Nein, nur innerhalb einer Typparameterliste haben sie diese Bedeutung.

**Antwort:** Teil 1: A (29.10.2026). Teil 2: A (29.10.2026). Teil 3: A (30.10.2026). Teil 4: A (30.10.2026).
Teil 5: A (30.10.2026).

---

## D – Speicher, Arrays, Text

**F21 – Was hinter `delete` stehen darf.**
- A: Ein Ort, dem man zuweisen kann: Variable, Parameter, Feld, Array-Element (`delete x;`, `delete o.f;`,
  `delete a[i];`). Sein Typ ist eine Klasse, ein Interface, ein Array-Verweis `T[]` oder `str`. Fehler sind:
  andere Ausdrücke (`delete make();`), `const`-Variablen, nur lesbare `with`-Argumente, Arrays mit eigenem
  Speicher, `@T`, `@fn …` und ein uneingeschränktes `T`. `delete` auf ein Heap-Array gibt nur das Array frei,
  nicht die Objekte, auf die seine Elemente zeigen. **(Empfehlung)**
- B: Jeder Ausdruck. Das Setzen auf `null` entfällt, wo es nicht möglich ist.

**Antwort (30.10.2026):** A.

**F22 – Verweise nach `delete` und die Warnung.** Festgelegt: Andere Verweise sind danach undefiniert
(Warnung, wo erkennbar).
- A: Jeder **Zugriff** auf das freigegebene Objekt über einen anderen Verweis, einen `@T`-Zeiger oder einen
  Referenzparameter (Feld, Methode, Index, `delete`) ist undefiniertes Verhalten. Den Verweis selbst zu
  vergleichen oder zu kopieren ist erlaubt. Gewarnt wird **genau** dann, wenn in derselben Funktion eine
  lokale Variable oder ein Parameter `y` aus `x` kopiert wurde, danach `delete x;` steht und `y` ohne
  Zuweisung dazwischen benutzt wird. **(Empfehlung, weil das Testgerüst Warnungen zeilengenau vergleicht und
  "wo erkennbar" dafür zu ungenau ist)**
- B: Wie A, aber jede Benutzung des alten Verweises (auch Vergleich und Kopie) ist undefiniert.

**Antwort (30.10.2026):** A.

**F23 – Form des Destruktors.**
- A: `~K()` (K = Klassenname): ohne `fn`, ohne Parameter, ohne Rückgabetyp, ohne Modifikatoren, höchstens
  einmal pro Klasse. Kein `override`, nicht aufrufbar (`c.~K()` ist ein Fehler). `delete x` ruft den
  Destruktor der tatsächlichen Klasse auf, danach automatisch die der Oberklassen bis zur obersten, auch wenn
  `x` als Oberklasse oder Interface deklariert ist. **(Empfehlung)**
- B: Ein Destruktor ist eine Methode `fn ~K()` mit `override` in Unterklassen und kann aufgerufen werden.

**Antwort (30.10.2026):** A.

**F24 – Arrays mit eigenem Speicher im Detail.**
- A: Die Länge in `T[N]` steht beim Kompilieren fest (Literal oder globale Konstante) und ist mindestens 1. Ein
  längerer Startwert als `N` ist ein Fehler. Aufgefüllt wird mit dem Nullwert des Elementtyps: `0`, `0.0`,
  `false`, das Zeichen U+0000 oder `null`. Arrays mit eigenem Speicher gibt es als lokale Variable (Speicher
  bis zum Ende des Blocks), als Instanzfeld, als `static`-Feld und als globale Konstante (die beiden letzten im
  statischen Datenbereich). Bei `const` sind auch die Elemente unveränderlich. `T[N]` als Typ eines Parameters,
  einer Rückgabe oder als Typargument ist ein Fehler. **(Empfehlung)**
- B: Wie A, aber `N` darf auch ein Laufzeitwert sein (Array variabler Länge auf dem Stack).

**Antwort (30.10.2026):** A.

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

**Antwort (30.10.2026):** A. Ein Muster nach F55 direkt nach `=` in einer Deklaration, also ohne `new`
(`i32[40] a = {$0 - $39 = $};`, F55 Teil 4), ist ebenfalls ein Startwert-Literal. `new i32[40] {$0 - $39 = $}` ist
wie jedes `new` kein Startwert-Literal.

**F26 – `new T[n]`.**
- A: Füllt mit dem Nullwert des Elementtyps. `n` darf jeden Ganzzahltyp haben. `n = 0` ergibt ein leeres Array,
  ein negatives `n` ist undefiniertes Verhalten. `new i32[3] {1}` ist ein Fehler: mit `new` entweder Länge oder
  Startwerte. **(Empfehlung)**
- B: Wie A, aber der Inhalt ist nicht festgelegt (schneller). Lesen vor dem Schreiben ist undefiniert.

**Antwort (30.10.2026):** A, mit dem Zusatz: „schreibweisen für muster und array befüllung will ich zusätzlich
haben.“ Die Muster stehen in F55. Ein Muster ist die einzige Ausnahme von "mit `new` entweder Länge oder
Startwerte": `new i32[40] {$0 - $39 = $}` nennt beides.

**F27 – Haben gleiche `str`-Literale dieselbe Adresse?** Festgelegt: `==` auf `str` vergleicht Adressen.
- A: Ja. Gleiche Literale liegen im ganzen Programm (auch über Module hinweg) nur einmal im Speicher:
  `"ab" == "ab"` ist `true`. **(Empfehlung, weil das Ergebnis dann vorhersehbar ist)**
- B: *unspecified*. Ein Programm darf sich auf keines von beiden verlassen.

**Antwort (30.10.2026):** A.

**F28 – `delete` auf einen `str`, der auf ein Literal zeigt.**
- A: `delete s;` setzt `s` immer auf `null`. Zeigt `s` auf ein Literal, entfällt nur das Freigeben, und andere
  Verweise auf dasselbe Literal bleiben gültig. `delete "x";` direkt auf ein Literal ist ein Fehler.
  **(Empfehlung)**
- B: `delete s;` bei einem Literal tut gar nichts, auch `s` bleibt unverändert.
- C (beim Beantworten ergänzt): `delete` auf einen `str`, der auf ein Literal zeigt, ist undefiniertes Verhalten.

**Antwort (30.10.2026):** A, nach der Rückfrage des Besitzers, wie das ohne GC prüfbar ist. Erklärung dazu: Ein
`str`-Literal liegt im Datenbereich der `.exe`, nicht auf dem Heap. Die Laufzeit erkennt es daran, dass seine
Adresse im Bereich der Literale liegt (zwei Vergleiche). Dafür braucht es weder GC noch VM.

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

**Antwort (30.10.2026):** eigene Antwort: „wenn es dazu kommen kann: Warning. Wenn an einer stelle definitiv außerhalb
des bereichs gelesen oder geschrieben wird, kommt es zu einem Compile time error. Der Compiler sollte das erkennen
können.“ Auf Rückfrage als fester Rahmen festgelegt, weil "kann dazu kommen" sonst bei fast jedem `a[i]` mit
unbekanntem `i` warnen würde.
**Bedeutung:** Die Länge eines Arrays ist *bekannt* bei einem Array mit eigenem Speicher und bei einem Verweis, dem
in derselben Funktion `new T[N]` mit beim Kompilieren festem `N` zugewiesen wurde und der danach in dieser Funktion
nicht neu zugewiesen wird. Bei bekannter Länge gilt:
- **Fehler:** Der Index steht beim Kompilieren fest und liegt außerhalb von 0 bis `length - 1` (beide
  eingeschlossen). Beispiel: `i32[3] a; a[3] = 1;`.
- **Warnung:** Der Index ist die Zählvariable einer `for`-Schleife der Form `for (T i = A; i < B; i++)` (statt `<`
  auch `<=`, `>`, `>=`, statt `i++` auch `i--`; `T`, `A` und `B` sind Platzhalter für einen Typ und zwei
  Ausdrücke), `A` und `B` stehen beim Kompilieren fest, `i` wird im Rumpf nicht zugewiesen, und mindestens ein Wert, den `i` dabei annimmt, liegt außerhalb. Beispiel:
  `for (i32 i = 0; i <= 3; i++) { a[i] = 0; }` bei drei Elementen.
- Sonst (z.B. der Index ist ein Parameter): weder Fehler noch Warnung.
Die Ausnahme "eine Position hinter dem letzten Element" aus Spec 9.4 gilt nur noch für Zeiger-Offsets. Das ändert
Spec 9.4.

**F47 – Gelten die `null`-Warnungen aus Spec 9.4 auch für Verweise?** (Spec 9.4, 13.3; Entwurf 4, Zeile
*Array-Verweise*; Entwurf 6.3, Schritt 4) Gemeint sind beide Warnungen aus Spec 9.4: deklariert ohne Wert, und
benutzt, während der Wert `null` sein kann. Ein *Verweis* ist ein Wert vom Typ einer Klasse, eines Interfaces,
`T[]` oder `str`.
- A: Nein. Sie gelten nur für `@T` und `@fn` (Spec 9.4, 13.3). Ein Zugriff über `null` bei Objekten, Arrays und
  `str` ist undefiniertes Verhalten ohne Warnung. **(Empfehlung)**
- B: Ja, beide Warnungen gelten auch für Verweise, außer bei Feldern.

**Antwort (30.10.2026):** A, mit dem Zusatz: „Bei vorschlag A währe das sogar ein error in der letzten zeile, weil der
Compiler wissen kann das hier auf etwas undefiniertes garantiert zugegriffen wird.“ (Die letzte Zeile des gezeigten
Beispiels war `Point q;` gefolgt von `q.x = 1;`.) Auf Rückfrage festgelegt:
**Bedeutung:** Es gilt A. Zusätzlich ist ein Zugriff ein **Fehler**, wenn er über eine lokale Variable geht, die auf
**jedem** Weg von ihrer Deklaration bis zum Zugriff `null` ist. Das ist sie, wenn sie ohne Wert deklariert wurde,
mit `= null` zugewiesen wurde oder `delete` auf sie angewendet wurde, und danach auf keinem dieser Wege eine andere
Zuweisung folgt. *Zugriff* heißt: Feld, Methode, Index, `->`, Dereferenz mit `@` oder Aufruf über `@fn`. Die Regel
gilt für Verweise und für Zeiger (`@T`, `@fn`). Bei einem Zeiger, der auf jedem Weg `null` ist, tritt dieser Fehler
an die Stelle der Warnung aus Spec 9.4 (ändert Spec 9.4). Ist die Variable nur auf manchen Wegen `null`, gilt für
Verweise nichts, für Zeiger weiter die Warnung aus Spec 9.4. Beispiele: `Point q; q.x = 1;` ist ein Fehler.
`delete r; r.x = 1;` ist ein Fehler. `Point s; if (c) { s = new Point(); } s.x = 1;` ist weder Fehler noch Warnung.

**F55 – Muster zum Befüllen von Arrays.** (entstanden aus F26) Wortlaut des Besitzers mit seinen Beispielen:
„schreibweisen für muster und array befüllung will ich zusätzlich haben.“

```
new i32[40]{$0 = 1, $1-$39 = 0} // erster index = 1 der rest 0
new i32[40]{$0 - $39 = $} // hochzählen
new i32[40]{$0 - $39 = 39-$} // runterzählen
new i32[40]{$0 - $39 = $*$ + 4} // quadratisch runterzählen und +4
new i32[40]{$0 - $39 = myFunction($)}//mit funktion
```

- Teil 1 – Grundregeln. Vorschlag **(Empfehlung)**:
  - Nach `new T[N]` steht in `{ … }` eine durch Kommas getrennte Liste von Einträgen. Ein Eintrag ist
    `$a = Ausdruck` oder `$a - $b = Ausdruck` (`a`, `b` und `Ausdruck` sind Platzhalter). `a` und `b` sind
    Ganzzahl-Literale oder globale Konstanten. Der Bereich `$a - $b` enthält die Indizes `a` bis `b`, beide
    eingeschlossen.
  - Im Ausdruck steht `$` für den Index des Elements, das gerade befüllt wird.
  - Ein Index, den kein Eintrag abdeckt, bekommt den Nullwert des Elementtyps (F26 A).
  - Wird ein Index von zwei Einträgen abgedeckt, oder liegt ein Index außerhalb von 0 bis `N - 1` (beide
    eingeschlossen), ist das ein
    Fehler: `new i32[40] {$0 - $5 = 1, $5 = 2}` und `new i32[40] {$40 = 1}`.
  - Die Ausdrücke werden aufsteigend nach Index ausgewertet, für jedes Element einmal. Bei
    `{$0 - $39 = myFunction($)}` wird also `myFunction(0)`, dann `myFunction(1)` … aufgerufen.
  - `$` ist ein neues Token mit der Token-Art `DOLLAR`. In `$0` folgt auf `DOLLAR` ein Ganzzahl-Literal.
  - Andere Antwort: Grundregeln anders, im Freitext.
- Teil 2 – Welchen Typ hat `$`?
  - A: Ist der Elementtyp ein Zahltyp, ist `$` der Index, umgewandelt in den Elementtyp wie `cast<T>(…)`:
    `new f64[4] {$0 - $3 = $ * 0.5}` ergibt 0.0, 0.5, 1.0, 1.5. Sonst ist `$` ein `i64`. **(Empfehlung)**
  - B: immer `i64`. Dann braucht `new i32[40] {$0 - $39 = $}` ein `cast<i32>($)`.
- Teil 3 – Gibt es Muster bei einer Länge, die erst zur Laufzeit feststeht (`new i32[n] {…}`)?
  - A: Nein. `N` muss ein Ganzzahl-Literal oder eine globale Konstante sein, sonst ist das Muster ein Fehler.
    **(Empfehlung, weil der Compiler dann Überlappung und Grenzen vollständig prüft)**
  - B: Ja, die Grenzen dürfen dann Laufzeitwerte sein (`$0 - $(n - 1)`). Überlappung oder ein Index außerhalb ist
    dann undefiniertes Verhalten.
- Teil 4 – Gibt es Muster auch als Startwert eines Arrays mit eigenem Speicher?
  - A: Ja, mit denselben Regeln: `i32[40] a = {$0 - $39 = $};`. **(Empfehlung)**
  - B: Nein, nur mit `new`.

**Antwort (30.10.2026):** Teil 1: Empfehlung angenommen. Teil 2: A. Teil 3: A. Teil 4: A.

---

## E – Module, Standardbibliothek, Präprozessor, Laufzeit

**F29 – Eigene Deklaration mit einem Namen aus `std.lang` (z.B. eine eigene Funktion `print`).**
- A: Die eigene Deklaration verdeckt den Namen aus `std.lang` in ihrem ganzen Gültigkeitsbereich. Das ist kein
  Fehler und keine Überladung: Mit einem eigenen `fn print(i32 x)` ist `print("a")` ein Fehler. Mit
  `import std.lang;` bleibt das Original als `lang.print` erreichbar. **(Empfehlung)**
- B: Eine eigene Deklaration mit gleichem Namen ist ein Fehler.
- C: Sie bildet mit der Funktion aus `std.lang` eine Überladung.

**Antwort (30.10.2026):** A, mit dem Zusatz „+ Warning“ und „Bei Deklaration und dann verweis auf den import.“ Auf
Rückfrage bestätigt: Die eigene Deklaration gibt eine Warnung auf ihrer eigenen Zeile. Der Text der Warnung nennt
den Import, über den das Original erreichbar bleibt. Wegen F54 heißt dieser Import `import <std/lang.ipp>;`, danach
ist das Original `lang.print`. **Diese Antwort gilt nicht mehr (F62, F63, 02.11.2026).**

**F30 – Was "`std` ist reserviert" genau heißt.**
- A: `std` ist kein Schlüsselwort und als Name einer Variable, eines Feldes oder einer Funktion erlaubt. Ein
  Ordner `std/` oder eine Datei `std.ipp` direkt im Quellordner ist ein Fehler, ebenso `import … as std;`. Das
  gilt auch, wenn `--stdlib <Pfad>` angegeben ist. Die Regel betrifft nur den Quellordner des Programms, nicht
  den Ordner aus `--stdlib`, der selbst den Ordner `std/` enthält (Entwurf 6.10). **(Empfehlung)**
- B: `std` ist überall als Name verboten.

**Antwort (30.10.2026):** A. In den Import-Formen aus F54 sind `import "…" as std;` und `import <…> as std;` ein
Fehler. Ein Import `import "std/…";` in einem Modul des Programms sucht nach F54 im Quellordner. Weil dort kein Ordner `std/` stehen darf, findet er nie ein Modul
und ist deshalb ein Fehler (Spec 12.3: "Importing a module that does not exist is an error").
**Antwort Teil 2 (Besitzer `RikaCPP`, 02.12.2026):** `std` ist als Name auch für Klasse, Interface, globale
Konstante und Parameter erlaubt. `import "lib/std.ipp";` (Kurzname `std` ohne `as`) ist wie `as std` ein Fehler.

**F31 – `import std;`.**
- A: Die Bibliothek enthält ein Modul `std` (Datei `std.ipp` neben dem Ordner `std/`), das jedes andere Modul
  mit `export import` weitergibt. Ein Modul und ein Paket mit gleichem Namen dürfen nebeneinander bestehen,
  auch in Anwenderprogrammen. **(Empfehlung, weil keine neue Sprachform nötig ist)**
- B: `import <Paket>;` macht alle Module eines Pakets unter dem Paketnamen erreichbar, für jedes Paket.
- Welche Module umfasst `import std;`: alle außer `std.lang` (das ist ohnehin sichtbar)? **(Empfehlung: ja)**

**Antwort (30.10.2026):** A, und ja (alle Module außer `std/lang.ipp`). In der Import-Form aus F54 heißt die Zeile
`import <std.ipp>;`, danach schreibt man z.B. `std.text.concat("a", "b")` (`concat` ist ein Beispielname).
`<std.ipp>` wird wie `<std/…>` immer im Ordner der Standardbibliothek gesucht. **Geändert durch F64
(02.11.2026):** `import <std.ipp>;` umfasst alle Module der Standardbibliothek.

**F32 – Prüfen der Symbole einer DLL beim Kompilieren.**
- A: Geprüft werden nur DLLs mit Ordner (die beim Kompilieren existieren müssen). Fehlt ein Symbol aus
  `import_from` in ihrer Export-Tabelle, ist das ein **Fehler**. System-DLLs (ohne Ordner) werden nie geprüft,
  damit das Ergebnis nicht vom Rechner abhängt. **(Empfehlung)**
- B: wie A, aber nur eine **Warnung**.

**Antwort (30.10.2026):** A.

**F33 – Einzelheiten von `print` und `println`.**
- A: `println(s)` schreibt `s` und danach genau U+000A (LF), auch unter Windows (kein CR LF). Bei umgeleiteter
  Ausgabe wird UTF-8 ohne BOM geschrieben, eine einzelne Surrogat-Einheit als U+FFFD. `print(null)` und
  `println(null)` sind undefiniertes Verhalten. **(Empfehlung)**
- B: wie A, aber `println` schreibt unter Windows CR LF (U+000D U+000A).

**Antwort (30.10.2026):** A.

**F34 – Text der Meldung bei einem Laufzeitfehler.**
- A: Der Wortlaut bleibt dem Bauenden überlassen. Die Spec legt nur fest: eine Meldung auf der Fehlerausgabe,
  Exit-Code 70. Tests vergleichen die Fehlerausgabe nicht. **(Empfehlung)**
- B: Die Spec legt den Text jeder Laufzeitmeldung fest.

**Antwort (30.10.2026):** A.

**F35 – Fortsetzung mit `\` und `#ifdef` auf die Zielinformationen.**
- A: Steht ein Backslash als **letztes Zeichen** einer Direktivenzeile (direkt vor dem Zeilenumbruch, ohne
  Leerzeichen und ohne Kommentar dahinter), setzt die nächste Zeile die Direktive fort. Das gilt für jede
  Direktive. Der Zeilenumbruch zählt dann als Leerraum zwischen Tokens. Ein Backslash außerhalb von
  Direktiven, Strings und Textblöcken ist ein Fehler. `#ifdef Target` und `#ifdef Arch` sind Fehler, die
  Zielinformationen fragt man nur mit `#switch-start` ab (Spec 16.3). **(Empfehlung)**
- B: wie A, aber die Fortsetzung gilt nur für `#define`.
- C: wie A, aber `#ifdef Target` ist erlaubt und immer wahr.
- Beim Beantworten in zwei Teile getrennt: Teil a – für welche Direktiven die Fortsetzung gilt (A oder B). Teil b –
  ob `#ifdef Target` und `#ifdef Arch` Fehler sind (A) oder erlaubt und immer wahr (C).

**Antwort (30.10.2026):** Teil a: A. Teil b: A.

**F36 – Statische Initialisierung, die über einen Methodenaufruf ein eigenes, noch nicht berechnetes Feld
liest.** Spec 10.6 erlaubt einem `static`-Feld nur das Lesen von Feldern **darüber**. Liest der Startwert aber
über einen Methodenaufruf ein Feld **darunter**, sagt die Spec nicht, was passiert.
- A: Das Feld hat dann noch seinen Nullwert (`0`, `null` …). Das ist festgelegtes Verhalten, und der Compiler
  warnt, wenn er es direkt sieht. **(Empfehlung)**
- B: Das Programm bricht mit einem Laufzeitfehler ab (Exit-Code 70).
- C: undefiniertes Verhalten.

**Antwort (30.10.2026):** A. "Wenn er es direkt sieht" heißt (so in der Rückfrage vorgelegt): Der Startwert eines
`static`-Felds ruft direkt eine Methode derselben Klasse auf, und diese Methode liest ein `static`-Feld, das weiter
unten steht. Die Warnung steht auf der Zeile dieses Startwerts. Beispiel: `static i32 a = f();` vor
`static i32 b = 5;`, und `f` gibt `b` zurück. `a` ist dann 0.

**Bestätigt (16.11.2026, im Chat):** Vorgelegt war das Beispiel `static i32 g = readE(); static i32 e = 5;` (`readE()`
gibt `e` zurück). Der Besitzer schrieb zuerst: "g liest e und e ist noch nicht gesetzt, das heißt der wert von g kann
nicht vorhersagbar". Auf den Hinweis, dass das F36 A widerspricht (Nullwert, festgelegtes Verhalten, Warnung),
antwortete er: "ok, dann mach doch g zu 0 damit es garantiert bleibt." F36 A gilt damit unverändert.

**Ergänzt mit Freigabe des Entwurfs vom 16.11.2026** (`2026-11-16-static-initialization-design.md`, Abschnitt 4.3
und 4.4): Der Nullwert gilt vor der Zeile des Felds auf jedem Leseweg außer dem direkten Lesen mit dem Namen im
Startwert; das direkte Lesen ist nach F124 Teil 2 B ein Fehler. Gewarnt wird nach F124 Teil 12 C nicht nur bei einem
direkten Aufruf (wie in der Rückfrage zu F36), sondern über jede Kette von Aufrufen von Methoden der Klasse, mit
Lambdas. Spec 10.6 (*Reading before the line*, *Warnings*) enthält beides.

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

**Antwort (30.10.2026):** A.

**F38 – Stößt ein Objekt einer Unterklasse die statische Initialisierung der Oberklassen an?** (Spec 10.6,
*Initialization*; Entwurf 6.4, *Lazy Statics*) Die Antwort kommt nach Spec 10.6, *Initialization*.
- A: Ja. Das Erzeugen eines Objekts initialisiert zuerst die Oberklassen, von der obersten nach unten, danach
  die Klasse selbst. Ein Zugriff auf ein geerbtes statisches Mitglied über die Unterklasse initialisiert die
  Klasse, die das Mitglied deklariert. **(Empfehlung)**
- B: Nein, nur die Klasse des Objekts. Der Konstruktor der Oberklasse liest dann die Nullwerte ihrer zur
  Laufzeit berechneten `static`-Felder, wenn sie noch nicht initialisiert ist.

**Antwort (30.10.2026):** A.

**F45 – Welche DLLs und Symbole ein Programm beim Start braucht.** (Spec 15; Entwurf 1, 4.1 Zeile *DLL_PATH*,
6.8)
- A: In die Import-Tabelle kommen genau die `import_from`-Symbole, die das übersetzte Programm aufrufen kann,
  und ihre DLLs. Ein `DLL_PATH` ohne benutztes Symbol wird weder importiert noch kopiert. Fehlt beim Start eine
  importierte DLL oder ein Symbol, startet das Programm nicht. Das legt Windows fest. Die Spec sagt dazu
  bisher nichts, in Spec 15 kommt es als *is unspecified*. **(Empfehlung)**
- B: Jede deklarierte DLL und jedes deklarierte Symbol wird importiert, und jede DLL mit Ordner wird kopiert.

**Antwort (30.10.2026):** A.

**F46 – Erschöpfte Ressourcen.** (Entwurf 4.1, Zeile *Laufzeitfehler*)
- A: Reicht der Speicher für `new` nicht, kann ein Thread nicht gestartet werden oder schlägt das Schreiben der
  Ausgabe fehl, ist das ein Laufzeitfehler (Meldung auf der Fehlerausgabe, Exit-Code 70). **(Empfehlung)**
- B: undefiniertes Verhalten.

**Antwort (30.10.2026):** A.

**F53 – Eine einzelne Deklaration weitergeben.** (entstanden aus F19 B; Spec 12.3; Entwurf 4.1, Zeile
`export import`) Nach F19 B gibt `std.lang` die Klasse `Thread` aus `std.thread` weiter. Dafür braucht es eine Form,
die eine einzelne Deklaration weitergibt. Die Frage wurde in der damaligen Schreibweise gestellt
(`export import std.thread.Thread;`). F54 hat die Schreibweise danach ersetzt.
- Teil 1 – Wo darf diese Form stehen?
  - A: in jedem Modul. Der Importeur erreicht die Deklaration wie ein weitergegebenes Modul über das
    importierende Modul: `facade.Point`. **(Empfehlung)**
  - B: nur in Modulen des Pakets `std`.
- Teil 2 – `a.b.C` kann das Modul `a.b.C` (Datei `a/b/C.ipp`) oder die Deklaration `C` im Modul `a.b` sein. Was
  gilt, wenn beides existiert?
  - A: Fehler. **(Empfehlung)**
  - B: Das Modul gewinnt.
- Teil 3 – Darf man eine einzelne Deklaration auch ohne `export` importieren?
  - A: Nein, `import` nimmt nur Module. **(Empfehlung)**
  - B: Ja.

**Antwort (30.10.2026):** Teil 1: A. Teil 2: eigene Antwort: „man muss bei dateien explizit die endung schreiben,
dann gibt es auch das Problem nicht.“ Daraus entstand F54. Mit der Schreibweise aus F54 gibt es das Problem nicht
mehr. Teil 3: zuerst A. **Die Antwort zu F54 ändert Teil 3 auf B.**
**Klarstellung (02.11.2026):** *Ohne `export`* meint in dieser Frage das Wort `export` vor `import`. Teil 3 fragt also, ob
`import X from …;` ohne `export` davor erlaubt ist, also ohne dass man die Deklaration weitergibt. Ob die importierte Deklaration in ihrem eigenen Modul `export` trägt, war nicht gefragt. Dazu der
Besitzer: „import Cube from "geometry/3D.ipp" soll nur gehen, wenn Cube auch exportiert wird.“ Was genau gilt, legt
F67 fest.

**F54 – Import-Zeilen mit Dateipfad.** (entstanden aus F53; ändert Spec 12.3 und Entwurf 4.1, Zeile
`export import`) Wortlaut des Besitzers: „pfade sollen mit "/" angegeben werden und die datei endung mit "." wie
normal. beispiel: import Cube from geometry/3D.ipp“ und zur Suche: „standard relativ. mit <> wird von angegebenen
PATH Variablen und in std geschaut.“ Die beiden zuerst gestellten Teilfragen (in welchen Zeilen die Endung `.ipp`
steht, und ob Ordner `ipp` heißen dürfen) sind durch diesen Wortlaut erledigt. Die folgenden Teile wurden danach
gestellt.
- Teil 1 – Steht der Pfad in Anführungszeichen?
  - A: Ja, als String wie bei `DLL_PATH`: `import Cube from "geometry/3D.ipp";`. **(Empfehlung)**
  - B: Nein, wie im Beispiel. Dann setzt der Parser den Pfad aus Tokens zusammen.
- Teil 2 – Gilt der Import einer einzelnen Deklaration ohne `export`? Das ändert F53, Teil 3.
  - A: Ja. `import Cube from "geometry/3D.ipp";` macht `Cube` ohne Präfix sichtbar. **(Empfehlung)**
  - B: Nein, nur mit `export import`.
- Teil 3 – Wie importiert man ein ganzes Modul?
  - A: `import "geometry/point.ipp";`. Das Präfix ist der Dateiname ohne `.ipp`: `point.Point`. Mit `as` ein
    anderes Präfix: `import "geometry/line.ipp" as ln;`, dann `ln.Line`. Ist der Dateiname kein gültiger Name
    (z.B. `3D`), ist der Import ohne `as` ein Fehler. **(Empfehlung)**
  - B: gar nicht mehr, nur einzelne Deklarationen.
- Teil 4 – Wovon ist ein Pfad in `"…"` relativ?
  - A: vom Ordner der importierenden Datei; `..` ist erlaubt, solange der Pfad im Quellordner bleibt.
    **(Empfehlung)**
  - B: vom Quellordner; `..` ist ein Fehler.
- Teil 5 – Was sind die "angegebenen PATH-Variablen" für `<…>`?
  - A: die Ordner aus der Compiler-Option `--path <Ordner>`, die mehrfach stehen darf. **(Empfehlung)**
  - B: die Umgebungsvariable `IPP_PATH`.
  - C: beides, erst `--path`, dann `IPP_PATH`.
- Teil 6 – Wie wird bei `<…>` gesucht?
  - A: `<std/…>` immer im Ordner der Standardbibliothek. Jeder andere Pfad in den `--path`-Ordnern in der Reihenfolge
    der Kommandozeile; der erste Treffer gilt. **(Empfehlung)**
  - B: wie A, aber ein Treffer in zwei Ordnern ist ein Fehler.
- Teil 7 – Wie gibt man in der neuen Form weiter?
  - A: `export` steht vor jeder Import-Form: `export import "geometry/point.ipp";`,
    `export import "geometry/line.ipp" as ln;`, `export import Cube from "geometry/3D.ipp";`,
    `export import Thread from <std/thread.ipp>;`. Die Bedeutung bleibt wie in Entwurf 4.1, Zeile
    `export import`, und F53. **(Empfehlung)**
  - B: anders, im Freitext.
- Teil 8 – Wovon ist `"…"` in einem Modul der Standardbibliothek oder eines `--path`-Ordners relativ?
  - A: von dem Ordner, in dem dieses Modul gefunden wurde (Ordner der Standardbibliothek bzw. der `--path`-Ordner).
    **(Empfehlung)**
  - B: immer vom Quellordner des Programms.

**Antwort (30.10.2026):** Teil 1: A. Teil 2: A. Teil 3: A. Teil 4: B. Teil 5: A. Teil 6: A. Teil 7: A, nach einer
Erklärung, was `export import` bedeutet. Teil 8: A.
**Klarstellung zu Teil 2 (02.11.2026):** wie bei F53, Teil 3: Gemeint war das Wort `export` vor `import`. Ob
`import Cube from "geometry/3D.ipp";` auch gilt, wenn `Cube` in `geometry/3D.ipp` kein `export` trägt, legt F67 fest.
**Bedeutung (zusammengefasst):**
- Die drei Formen an Beispielen: `import "geometry/point.ipp";` (ganzes Modul), `import "geometry/line.ipp" as ln;`
  (ganzes Modul mit eigenem Präfix), `import Cube from "geometry/3D.ipp";` (eine Deklaration, ohne Präfix). In
  jeder Form darf der Pfad statt in Anführungszeichen in spitzen Klammern stehen: `import <json/parser.ipp>;`,
  `import Thread from <std/thread.ipp>;`. Vor jeder Form darf `export` stehen.
- Ordner-Trenner ist `/`, die Endung `.ipp` gehört zum Pfad.
- `"…"` gilt in einem Modul des Programms relativ zum Quellordner. In einem Modul, das über `<…>` gefunden wurde,
  gilt `"…"` relativ zu dem Ordner, in dem die Suche es gefunden hat: dem Wurzelordner der Standardbibliothek bzw.
  dem `--path`-Ordner, nicht dem Ordner der Datei selbst (Teil 8). `..` ist ein Fehler.
- `<std/…>` und `<std.ipp>` (F31) suchen immer im Ordner der Standardbibliothek. Jeder andere Pfad in `<…>` sucht
  in den Ordnern aus `--path` in der Reihenfolge der Kommandozeile; der erste Treffer gilt.
- Die Modulnamen aus Spec 12.1 (`geometry.point`) stehen nicht mehr in Import-Zeilen. Sie bleiben die Namen der
  Module in Texten wie diesem (z.B. `std.io`).

---

## F – Nachfragen aus der Prüfung der Antworten

Die Fragen F56–F61 hat die Prüfung nach Entwurf 3.2 am 30.10.2026 in den Antworten zu F30, F36, F44, F45, F52, F54
und F55 gefunden. Sie ergänzen diese Antworten. Alle sind am selben Tag beantwortet.

**F56 – Muster ohne Länge und umgekehrte Bereiche.** (ergänzt F55)
- A: Beides ist ein Fehler. Ein Muster braucht eine angegebene Länge: `i32[] a = {$0 - $39 = $};` ist ein Fehler,
  `i32[40] b = {$0 - $39 = $};` ist gültig. Ein Bereich `$a - $b` mit `a` größer als `b` ist ein Fehler:
  `new i32[40] {$5 - $3 = 1}`. **(Empfehlung)**
- B: Beides ist erlaubt. Ohne Länge ist die Länge der größte Index + 1. `$5 - $3` ist dasselbe wie `$3 - $5`.

**Antwort (30.10.2026):** A.

**F57 – Was ein Rumpf mit `primitive_type C` noch darf, und `implements (I)`.** (ergänzt F52 und F12)
- Teil 1 – Darf ein Rumpf mit `primitive_type C` außer `==` und `!=` noch etwas?
  - A: Nein, die Liste ist abschließend. `a < b` und `cast<…>(c)` sind Fehler. **(Empfehlung)**
  - B: Zusätzlich `cast<…>` zwischen `C` und einem Typ `X`, wenn die Spec den Cast zwischen `X` und **jedem** Typ
    erlaubt, den `C` annehmen kann (alle Zahltypen, `chr`, `bool`).
- Teil 2 – Ist `T implements (I)` mit Klammern um ein einziges Interface nach F12 B gültig?
  - A: Ja. Bei einem Interface sind Klammern erlaubt, aber nicht nötig: `T implements I` und `T implements (I)`
    sind gleichbedeutend. **(Empfehlung)**
  - B: Nein, Fehler.

**Antwort (30.10.2026):** Teil 1: B. Teil 2: A.

**F58 – Wann die Länge bei F44 bekannt ist und was "steht beim Kompilieren fest" heißt.** (ergänzt F44)
- A: Bekannt ist die Länge nur bei einer **lokalen** Variable (nicht bei einem Feld), der `new T[N]` zugewiesen
  wurde und die auf **keinem** Weg zwischen dieser Zuweisung und dem Zugriff neu zugewiesen wird, und bei einem
  Array mit eigenem Speicher. Ein Wert *steht beim Kompilieren fest*, wenn er ein Ganzzahl-Literal, eine globale
  Konstante oder ein Ausdruck nur aus solchen ist. Beispiel mit der globalen Konstante `N` = 3:
  `i32[] r = new i32[N]; r[N] = 1;` ist ein Fehler. Steht dazwischen `if (c) { r = other; }`, gilt für `r[5]`
  nichts. `this.buf[5]` (Feld) wird nie geprüft. **(Empfehlung)**
- B: Nur Literale stehen fest, und jede Zuweisung an die Variable irgendwo in der Funktion hebt die bekannte Länge
  auf.

**Antwort (30.10.2026):** A.

**F59 – `std/` in einem `--path`-Ordner, `..` und absolute Pfade.** (ergänzt F30 und F54)
- A: Enthält ein Ordner aus `--path` einen Ordner `std/` oder eine Datei `std.ipp` direkt in sich, ist das ein
  Fehler. In `"…"` und in `<…>` sind `..` und absolute Pfade (z.B. `"C:/libs/x.ipp"`) Fehler. **(Empfehlung)**
- B: Absolute Pfade und `..` sind erlaubt. Ein `std/` in einem `--path`-Ordner wird nicht beachtet.

**Antwort (30.10.2026):** A.
**Antwort Teil 2 (Besitzer `RikaCPP`, 02.12.2026):** Auch ein Import-Pfad, der mit `/` beginnt (z.B. `"/libs/x.ipp"`),
ist ein absoluter Pfad und damit wie `"C:/libs/x.ipp"` ein Fehler.

**F60 – Wann ein Programm ein Symbol "aufrufen kann" (F45), und wie tief F36 schaut.** (ergänzt F45 und F36)
- Teil 1 – F45:
  - A: Ein `import_from`-Symbol gilt als benutzt, wenn es irgendwo im übersetzten Programm aufgerufen oder mit `&`
    genommen wird, auch wenn diese Stelle zur Laufzeit nie erreicht wird. Beispiel: Ruft eine nie aufgerufene
    Funktion `MessageBoxW` auf (Beispielname), wird `MessageBoxW` trotzdem importiert. **(Empfehlung)**
  - B: Nur Symbole, die übrig bleiben, nachdem nie aufgerufene Funktionen weggelassen wurden.
- Teil 2 – F36:
  - A: Gewarnt wird nur, wenn die **direkt** im Startwert aufgerufene Methode das Feld selbst liest. Liest sie es
    erst über eine weitere Methode, gibt es keine Warnung. **(Empfehlung)**
  - B: Auch über weitere Aufrufe von Methoden derselben Klasse, beliebig tief.

**Antwort (30.10.2026):** Teil 1: A. Teil 2: A.

**F61 – Wovon ein relativer Ordner in `--path` und `--stdlib` relativ ist.** (Treiber, Entwurf 6.10; keine
Sprachfrage, kommt nicht in die Spec)
- A: vom Arbeitsordner, in dem `ippc` gestartet wird. **(Empfehlung)**
- B: vom `<Quellordner>`, den `ippc` bekommt.

**Antwort (30.10.2026):** A.

---

## G – Nachfragen aus der Freigabe von Entwurf 4.1 und zu F53

Die Fragen F62–F66 sind am 02.11.2026 bei der Freigabe der Vorschläge aus Entwurf 4.1 entstanden, aus der Antwort
des Besitzers zur Zeile *Automatisch sichtbar* (heute *Import der Standardbibliothek*): „std.lang muss auch ein import sein.“ Die Zeile schlug vor, dass
das Modul `std.lang` in jedem Modul ohne `import` sichtbar ist. F62–F65 kommen aus dieser Antwort, F66 aus der Prüfung der Antworten zu F62–F65. F67 entstand am selben Tag aus einer Klarstellung des Besitzers
zu F53, Teil 3 und F54, Teil 2, F68 aus der Prüfung der Antwort zu F67. Alle sind am selben Tag beantwortet.
**Diese Antworten ändern die Antworten zu F19, F29 und F31.** Wo eine Antwort hier einer früheren widerspricht,
gilt die Antwort hier.

**F62 – Wo `print`, `println` und `Thread` stehen, wenn kein Modul ohne `import` sichtbar ist.** (ändert F19 und
Entwurf 4.1, Zeile *Import der Standardbibliothek*, vorher *Automatisch sichtbar*)
- Teil 1 – Wo stehen `print` und `println`?
  - A: weiter im Modul `std.lang` (Datei `std/lang.ipp`). `std.lang` ist ein Modul wie jedes andere:
    `import print from <std/lang.ipp>;`. **(Empfehlung)**
  - B: im Modul `std.io` (Datei `std/io.ipp`). Ein Modul `std.lang` gibt es nicht mehr:
    `import println from <std/io.ipp>;`.
- Teil 2 – Gibt `std.lang` die Klasse `Thread` weiter (Zeile `export import Thread from <std/thread.ipp>;`)?
  - A: Nein. `Thread` erreicht man nur über das Modul `std.thread`: `import Thread from <std/thread.ipp>;`.
    **(Empfehlung, weil das Weitergeben nur nötig war, damit `Thread` ohne `import` sichtbar ist)**
  - B: Ja.

**Antwort (02.11.2026):** Teil 1: B. Teil 2: A.
**Bedeutung:** Kein Modul der Standardbibliothek ist ohne `import` sichtbar. Jede Deklaration der
Standardbibliothek braucht einen `import` nach F54. `print` und `println` stehen im Modul `std.io`. `Thread` steht
nur im Modul `std.thread`. Ein Modul `std.lang` und eine Datei `std/lang.ipp` gibt es nicht. Von der Antwort zu F19
bleibt: `Thread` steht im Modul `std.thread`. Der Satz, dass `std/lang.ipp` die Zeile
`export import Thread from <std/thread.ipp>;` enthält, gilt nicht mehr. Die Antwort zu F29 gilt nicht mehr, weil es kein
Modul gibt, das ohne `import` sichtbar ist. Was bei gleichem Namen gilt, legen F63 und F66 fest.

**F63 – Eigene Deklaration mit dem Namen einer einzeln importierten Deklaration.** (ersetzt F29; Spec 12.3)
Ein Modul importiert eine einzelne Deklaration (`import X from …;`, F54) und deklariert selbst etwas mit dem Namen
`X`.
- A: Fehler auf der Zeile der eigenen Deklaration, wie bei zwei Deklarationen gleichen Namens im selben Modul.
  **(Empfehlung)**
- B: Die eigene Deklaration verdeckt die importierte und gibt eine Warnung auf ihrer Zeile.

**Antwort (02.11.2026):** A.
**Bedeutung:** Beispiel: `import print from <std/io.ipp>;` und danach `fn print(i32 x) { … }` im selben Modul ist
ein Fehler auf der Zeile von `fn print`. `fn println(str s) { … }` ist in diesem Modul gültig, weil `println` nicht
einzeln importiert ist. **Klarstellung:** Der Fehler gilt auch, wenn sich die Parameter unterscheiden. Die eigene
und die importierte Funktion bilden keine Überladung; der Vergleich in Option A betrifft nur, dass es ein Fehler
ist. Welche eigenen Deklarationen gemeint sind, legt F66 fest. Ein Import eines ganzen Moduls (`import <std/io.ipp>;`) macht die Namen nur mit Präfix
sichtbar (`io.print`). Eine eigene Deklaration `print` ist dann gültig.

**F64 – Welche Module `import <std.ipp>;` umfasst.** (ändert F31)
- A: alle Module der Standardbibliothek. **(Empfehlung)**
- B: alle außer `std.lang`, wie bisher in der Antwort zu F31.

**Antwort (02.11.2026):** A.
**Bedeutung:** Die Datei `std.ipp` gibt jedes Modul der Standardbibliothek mit `export import` weiter. Die
Ausnahme für `std/lang.ipp` aus der Antwort zu F31 entfällt; nach F62 gibt es dieses Modul ohnehin nicht.

**F65 – In welcher Etappe der `import` für `print` und `println` gebaut wird.** (Ablauffrage, Entwurf 5 und 6.9;
kommt nicht in die Spec) Nach F62 braucht `println` einen `import`. `print` und `println` baut M5, den `import` bisher
erst M7.
- A: M5 baut nur den Import einer einzelnen Deklaration aus der Standardbibliothek
  (`import println from <std/io.ipp>;`). Alle anderen Import-Formen baut M7. Eine Testdatei, die außer dieser
  Form keinen `import` benutzt, gehört deshalb nicht allein wegen des `import` zu M7. **(Empfehlung)**
- B: M5 baut das ganze Import-System, das bisher zu M7 gehört.

**Antwort (02.11.2026):** A.
**Bedeutung:** M5 baut genau `import X from <std/…>;` ohne `export` (`X` ist ein Platzhalter für den Namen einer
Deklaration). Alle anderen Importe baut M7, auch `export import X from <std/…>;` und `import X from "…";`.

**F66 – Welche eigenen Deklarationen F63 meint.** (ergänzt F63; entstanden bei der Prüfung der Antworten)
- A: nur Deklarationen auf oberster Ebene des Moduls (Funktionen, Klassen, Interfaces, globale Konstanten). Eine
  Methode, ein Feld, ein Parameter oder eine lokale Variable mit dem Namen einer einzeln importierten Deklaration
  ist kein Fehler und verdeckt den importierten Namen in ihrem Gültigkeitsbereich. **(Empfehlung)**
- B: jede Deklaration im Modul, auch Methoden, Felder, Parameter und lokale Variablen.

**Antwort (02.11.2026):** A.
**Bedeutung:** Beispiel: Nach `import print from <std/io.ipp>;` ist `fn print(i32 x) { … }` auf oberster Ebene ein
Fehler. Die Methode `fn print() { … }` in einer Klasse und der Parameter in `fn f(str print) { … }` sind gültig.

**F67 – Welche Deklarationen man einzeln importieren darf.** (ergänzt F53 Teil 3 und F54 Teil 2; Spec 12.2 und 12.3; Entwurf 4, Zeile *Module*)
Entstanden aus der Klarstellung des Besitzers vom 02.11.2026: „import Cube from "geometry/3D.ipp" soll nur gehen, wenn
Cube auch exportiert wird.“ Spec 12.2 kennt drei Stufen: ohne Wort nur das eigene Modul, `protected` alle Module
desselben Pakets, `export` jedes Modul.
- A: Man darf eine Deklaration einzeln importieren, wenn sie nach Spec 12.2 im importierenden Modul sichtbar ist:
  mit `export` immer, mit `protected` nur aus einem Modul desselben Pakets. Sonst ist der Import ein Fehler auf der
  Zeile des Imports. **(Empfehlung)**
- B: nur mit `export`, auch im selben Paket.

**Antwort (02.11.2026):** A.
**Bedeutung:** In `geometry/3D.ipp` stehen `export class Cube`, `protected class Prism` und `class Helper`. In
`geometry/scene.ipp` (dasselbe Paket `geometry`) sind `import Cube from "geometry/3D.ipp";` und
`import Prism from "geometry/3D.ipp";` gültig, `import Helper from "geometry/3D.ipp";` ist ein Fehler auf dieser
Zeile. In `main.ipp` (anderes Paket) ist `import Prism from "geometry/3D.ipp";` ein Fehler auf dieser Zeile.

**F68 – Weitergegebene Deklarationen und F67.** (ergänzt F53 und F67; Entwurf 4, Zeile *Module*; entstanden bei der
Prüfung der Antwort zu F67)
- Teil 1 – `facade.ipp` enthält `export import Cube from "geometry/3D.ipp";`. Darf `main.ipp` `Cube` einzeln aus
  `facade.ipp` importieren?
  - A: Ja. Eine weitergegebene Deklaration zählt in `facade.ipp` wie eine eigene Deklaration mit `export`:
    `import Cube from "facade.ipp";` ist gültig. **(Empfehlung)**
  - B: Nein. Über `facade.ipp` erreicht man `Cube` nur als `facade.Cube` (F53).
- Teil 2 – Darf ein Modul eine `protected` Deklaration weitergeben? Beispiel: In `geometry/facade.ipp` steht
  `export import Prism from "geometry/3D.ipp";`, und in `geometry/3D.ipp` steht `protected class Prism`.
  - A: Nein, das ist ein Fehler auf der Zeile von `export import`. Weitergeben kann man eine einzelne Deklaration
    nur, wenn sie `export` trägt. **(Empfehlung)**
  - B: Ja. `Prism` bleibt auch über `facade.ipp` nur im Paket `geometry` sichtbar.

**Antwort (02.11.2026):** Teil 1: A. Teil 2: A.

---

## H – Nachfragen beim Schreiben des Arbeitsplans

**F69 – Etappe eines Java-Tests.** (Ablauffrage, Entwurf 5; kommt nicht in die Spec) Am 02.11.2026 schlagen 97
Java-Tests des Lexers fehl (`IppLexerTest`, `IppLexerTokenTest`), weil der Lexer erst in M1 fertig wird. M0 verlangt
„kein Test schlägt fehl“, die Etappen-Kennzeichnung `// stage:` gibt es aber nur für `.ipp`-Dateien.
- A: Eine Java-Testklasse oder -methode bekommt die Annotation `@Stage("M1")`. Ist die aktuelle Etappe früher, wird
  der Test übersprungen, wie eine `.ipp`-Datei mit `// stage: M1`. Das zählt als Etappen-Kennzeichnung im Sinn von
  Entwurf 5. **(Empfehlung)**
- B: Die Java-Tests des Lexers dürfen in M0 fehlschlagen; das Fertig-Kriterium von M0 bekommt diese Ausnahme.

**Antwort (02.11.2026):** A.

**F70 – Wann F15 und F16 in die Spec kommen.** (Ablauffrage, Entwurf 4.1, Klarstellung; kommt nicht in die Spec)
F15 (Felder vom Typ einer variablen Typliste) und F16 (`ref` an eine variable Typliste) stehen im Entwurf nur in der
Spalte *Offen* der Zeile *Thread* aus Entwurf 4.1. Nach der Klarstellung in Entwurf 4.1 kämen sie damit erst in M11
in die Spec. Variable Typlisten baut aber M8.
- A: in M0, zusammen mit den übrigen Regeln zu Generics. M8 baut sie. **(Empfehlung)**
- B: in M11, mit der Zeile *Thread*. M8 baut variable Typlisten bis dahin ohne Felder und ohne `ref`.

**Antwort (02.11.2026):** A.

**F71 – Wann F18 und F19 in die Spec kommen.** (Ablauffrage, Entwurf 4 und 4.1; kommt nicht in die Spec) F18
(Verhalten von `Thread`) und F19 (`Thread` steht im Modul `std.thread`) stehen in der Spalte *Offen* der Zeile *Threads*
in Entwurf 4, die ganz in M0 in die Spec kommt, und zugleich bei den Zeilen *Thread* (M11) und *Import der
Standardbibliothek* (M5) aus Entwurf 4.1.
- A: F19 in M5 mit der Zeile *Import der Standardbibliothek*, F18 in M11 mit der Zeile *Thread*. Aus der Zeile
  *Threads* schreibt M0 das Beispiel `new Thread(&add, ref total, 5)`, `join()`, Ergebnisse über Referenzparameter
  und den Satz zum Data Race. **(Empfehlung)**
- B: beide in M0.

**Antwort (02.11.2026):** A.

**F72 – Etappe von `chr` und `bool`; was für die Etappe einer Datei zählt.** (Ablauffrage, Entwurf 5; kommt nicht in
die Spec) Die Tabelle der Etappen in Entwurf 5 nennt weder `chr` noch `bool`; in Spec 3 stehen beide neben den
Zahltypen. M0.1 hat 10 `.ipp`-Dateien, die `chr` benutzen, vorläufig mit `// stage: M12` gekennzeichnet, bis diese
Frage beantwortet ist. `bool` wird bis zur Antwort wie "Ausdrücke" und "Kontrollfluss" zu M4 gezählt.

Teil 1: Zu welcher Etappe gehören `chr` und `bool`?
- A: Beide gehören zu M4, zusammen mit Ausdrücken und allen Zahltypen. **(Empfehlung)**
- B: `chr` gehört zu M5, zusammen mit `str`; `bool` gehört zu M4.

Teil 2: Entwurf 5 sagt: "Die Etappe einer `.ipp`-Datei ist die späteste Etappe aller Sprachmittel, die sie
benutzt." Eine Datei mit Präprozessor-Direktiven hat Zweige, die der Präprozessor verwirft (z.B. `#case(unix)` für
das Ziel `win`). Zählt für die Etappe nur der Code, der für `Target` = `win` (mit `Arch` = `x86_64`) nach dem
Präprozessor übrig bleibt? Vorläufig gilt A (Entscheidung des Bauenden, bis zur Antwort).
- A: Ja, nur der übrig bleibende Code zählt. Endet der Präprozessor mit einem Fehler, zählt der Code, den er bis
  dahin behalten hat (z.B. hat `invalid/preprocessor/unterminated_switch.ipp` damit die Etappe M2).
  **(Empfehlung)**
- B: Sprachmittel in verworfenen Zweigen zählen ebenfalls.

---

## I – Nachfragen beim Schreiben von Spec 0

**F73 – Stack-Überlauf.** (Spec 0, Begriff *runtime error*; Entwurf 4, Zeile *Arrays mit eigenem Speicher*:
„Lokal liegt der Speicher auf dem Stack“; Entwurf 4.1, Zeile *Laufzeitfehler*; F46) Entwurf 4.1, Zeile
*Laufzeitfehler*, nennt genau diese Laufzeitfehler: einen Zyklus bei der statischen Initialisierung, zu wenig
Speicher für `new`, einen Thread, der nicht gestartet werden kann, und das Schreiben der Ausgabe, das fehlschlägt
(F46). Was gilt, wenn der Stack eines Threads nicht reicht, sagen weder die Spec noch eine Antwort. Das passiert
bei zu tiefer Rekursion oder bei einem großen lokalen Array mit eigenem Speicher, z.B. `u8[100000000] b;` (das
sind 100 000 000 Bytes). Unter Windows beendet das Betriebssystem das Programm dann mit dem Exit-Code
`0xC00000FD` (Ausnahme *stack overflow*), wenn das Programm nichts dagegen tut. Wie groß der Stack ist, fragt
diese Frage nicht.
- A: Laufzeitfehler (Meldung auf der Fehlerausgabe, Exit-Code 70), wie die erschöpften Ressourcen aus F46. Die
  Laufzeit fängt den Überlauf mit Funktionen aus `kernel32` ab (`AddVectoredExceptionHandler`,
  `SetThreadStackGuarantee`). **(Empfehlung, passt zu F46)**
- B: undefiniertes Verhalten.
- C: *unspecified* zwischen genau zwei Möglichkeiten: (1) ein Laufzeitfehler wie in A, oder (2) das Programm
  endet ohne Meldung mit dem Exit-Code, den das Betriebssystem vergibt (unter Windows `0xC00000FD`).

**Antwort (02.11.2026):** A.

**F74 – Welche Module zu einem Programm gehören.** (Spec 0, Begriff *program*; Spec 12.1; Entwurf 6.2) Spec 12.1
sagt nur, dass jede `.ipp`-Datei ein Modul ist. Welche Module zusammen ein Programm bilden, sagt die Spec nicht.
Entwurf 6.2 legt es für den `ModuleLoader` fest: Jede `.ipp`-Datei unter dem Quellordner ist ein Modul des
Programms, auch wenn kein anderes Modul sie importiert. Aus der Standardbibliothek wird jedes Modul geladen, das ein
geladenes Modul importiert, auch über weitere Importe, und jedes geladene Modul wird vollständig geprüft und
übersetzt. Das ist von außen sichtbar, z.B. bei einem Fehler oder einem zweiten `main` in einer Datei, die kein
Modul importiert. Entwurf 6.2 ist aber kein Änderungsauftrag an die Spec (Entwurf, Kopf: nur Abschnitt 4 und 4.1),
und Verhalten, das nur im Entwurf steht, gilt als Abweichung (Entwurf 2, Anti-Ziele).
- A: wie Entwurf 6.2 und 6.10 (Ordner aus `--path`): Zu einem Programm gehört jede `.ipp`-Datei im Quellordner und in allen seinen
  Unterordnern, auch wenn kein Modul sie importiert. Dazu gehört jedes Modul der Standardbibliothek und jedes
  Modul aus einem Ordner aus `--path`, das ein Modul des Programms importiert, auch über weitere Importe. Jedes
  dieser Module wird vollständig geprüft und übersetzt. **(Empfehlung, wie Entwurf 6.2 und 6.10)**
- B: Zu einem Programm gehören nur das Modul mit `main` und jedes Modul, das es importiert, auch über weitere
  Importe. Andere Dateien im Quellordner liest der Compiler nicht.

**Antwort (02.12.2026):** A (steht in Spec 12.1). Zusätzlich (Meldungsart *Info* kommt erst mit N3 in die Spec;
Einzelheiten zu totem Code gehören in Spec 20 / Aufgabe M0.12):
- Standard: Der Compiler gibt eine *Info* für ein Modul, das von keinem anderen Modul importiert wird (außer dem
  Modul mit `main`), und für jede Funktion, Klasse, jedes Interface und jede globale Konstante, die im Programm nie
  genannt wird.
- Mit einem Compiler-Flag zusätzlich eine *Info* für nie benutzte Felder, Methoden, Parameter und lokale Variablen.
  Den Flag-Namen (Entwurf 6.10) fragt `F208`.

**Nachtrag (09.12.2026, `F217`):** Die Meldungsart *Info* und die Regeln zu totem Code kommen nicht erst mit N3,
sondern schon mit M0.12 in Spec 0.1 und 20 (Antwort A zu `F217`). Offen sind der Flag-Name (`F208`) und weitere
Einzelheiten (`F222`).

**F75 – Welches Schreiben der Fall „Schreiben der Ausgabe schlägt fehl“ meint.** (Spec 0, Begriff *runtime
error*, Fall 4; Entwurf 4.1, Zeile *Laufzeitfehler*; F46) F46 A macht einen Laufzeitfehler daraus, dass „das
Schreiben der Ausgabe fehlschlägt“. Spec 0 enthält davon nur den sicheren Teil: Das Schreiben auf die
Standardausgabe schlägt fehl. Offen ist:
- Teil 1 – Welche Schreibvorgänge über die Standardbibliothek zählen außerdem? (Schreibvorgänge, die das
  Programm selbst über `import_from` macht, fragt Teil 3.)
  - A: jedes Schreiben, das das Programm über die Standardbibliothek ausführt: auf die Standardausgabe, auf die
    Fehlerausgabe und, falls `std.io` später Dateien schreiben kann, in Dateien. **(Empfehlung, ein Fehler wird
    nie still übergangen)**
  - B: nur die Standardausgabe und die Fehlerausgabe; Dateien legt die API von `std.io` selbst fest (M7).
  - C: nur die Standardausgabe; ein Fehler beim Schreiben auf die Fehlerausgabe wird übergangen.
- Teil 2 – Was gilt, wenn das Schreiben der Meldung eines Laufzeitfehlers selbst fehlschlägt?
  - A: Das Programm endet trotzdem mit Exit-Code 70, ohne Meldung. **(Empfehlung)**
  - B: undefiniertes Verhalten.
- Teil 3 – Ist es ein Laufzeitfehler, wenn ein Schreibvorgang fehlschlägt, den das Programm selbst über eine mit
  `import_from` gebundene Funktion einer DLL macht (Spec 15), also nicht über die Standardbibliothek? Beispiel:
  Ein Modul bindet `WriteFile` aus `kernel32.dll` mit `import_from` und ruft es selbst auf. **Überschneidung:**
  Ab M10 schreibt die Standardbibliothek selbst über `import_from` (Entwurf 6.9 und Entwurf 5, Zeile M10). Die
  Antwort auf diesen Teil betrifft nur Aufrufe, die das Programm außerhalb der Standardbibliothek macht; für die
  Standardbibliothek gilt Teil 1, egal wie sie intern schreibt.
  - A: Nein. Das Programm bekommt den Rückgabewert der DLL-Funktion und wertet ihn selbst aus.
    **(Empfehlung: Nach Spec 15 kann der Compiler das Verhalten einer DLL-Funktion nicht prüfen und weiß nicht,
    welche Funktion schreibt.)**
  - B: Ja.

**Antwort (02.11.2026):** Teil 1: A. Teil 2: A. Teil 3: A.
**Bedeutung von Teil 3:** Der Laufzeitfehler „das Schreiben der Ausgabe schlägt fehl“ aus F46 A gilt nur für
Schreibvorgänge über die Standardbibliothek, gleich wie die Standardbibliothek intern schreibt. Ein Schreibvorgang,
den ein Modul außerhalb der Standardbibliothek über eine mit `import_from` gebundene Funktion macht, ist kein
Laufzeitfehler, auch wenn er fehlschlägt; das Programm bekommt den Rückgabewert der DLL-Funktion. Damit gilt F46 A
für das Schreiben nur in dieser Einschränkung. Der Besitzer hat diese Einschränkung bewusst gewählt: Der Text von
Teil 3 nennt sie.

**F76 – Schreiben über eine Funktion, die die Standardbibliothek mit `import_from` bindet.** (Spec 0, Begriff
*runtime error*, Fall 4 und 3. Klarstellung; Spec 15; F75 Teil 1 A und Teil 3 A) Nach F75 ist ein fehlschlagender
Schreibvorgang über die Standardbibliothek ein Laufzeitfehler (Teil 1), ein fehlschlagender Schreibvorgang über
eine Funktion, die ein Modul außerhalb der Standardbibliothek mit `import_from` bindet, nicht (Teil 3). Offen ist
der Fall dazwischen: Ein Modul der Standardbibliothek bindet eine DLL-Funktion, die schreibt, mit `import_from` und
gibt sie mit `export` weiter (Spec 15: `import_from kernel32.WriteFile as export …;`). Ein Modul des Programms
außerhalb der Standardbibliothek importiert diese Funktion und ruft sie selbst auf; der Schreibvorgang schlägt
fehl. Ist das ein Laufzeitfehler? Ob die Standardbibliothek solche Funktionen überhaupt weitergibt, legt erst ihre
API fest (Entwurf 4.1, Zeile *Standardbibliothek*; ab M10 schreibt sie selbst über `import_from`, Entwurf 6.9).
- A: Nein. Es gilt dasselbe wie in F75 Teil 3: Das Programm bekommt den Rückgabewert der DLL-Funktion und wertet ihn
  selbst aus. Fall 4 meint nur Funktionen der Standardbibliothek, die nicht selbst mit `import_from` gebunden sind.
  **(Empfehlung: Wie in F75 Teil 3 kann der Compiler nach Spec 15 das Verhalten einer DLL-Funktion nicht prüfen;
  daran ändert nichts, welches Modul sie bindet.)**
- B: Ja, Laufzeitfehler nach Fall 4: Die Funktion ist eine Deklaration der Standardbibliothek. Der Compiler bzw.
  die Standardbibliothek muss dann für jede so weitergegebene Funktion, die schreibt, den Rückgabewert prüfen.

**Antwort (02.11.2026):** A.
**Bedeutung:** Ruft ein Modul außerhalb der Standardbibliothek eine Funktion direkt auf, die ein Modul der
Standardbibliothek mit `import_from` bindet und mit `export` weitergibt, und schlägt deren Schreibvorgang fehl, ist
das kein Laufzeitfehler; das Programm bekommt den Rückgabewert der DLL-Funktion. Ein Laufzeitfehler nach Fall 4
(F46 A, F75 Teil 1 A) entsteht nur, wenn eine Funktion der Standardbibliothek selbst den Schreibvorgang ausführt,
auch wenn sie dafür intern eine mit `import_from` gebundene Funktion aufruft.

---

## J – Nachfragen beim Schreiben von Spec 1 und 2

**F77 – Zerlegung in Tokens und Schreibweisen von Zahl-Literalen.** (Spec 2.2, 2.4, 2.5, 2.8, 2.9; entstanden in
Aufgabe M0.3) Spec 2 zählt die Tokens auf, legt aber nicht fest, wie eine Zeichenfolge ohne Leerraum in Tokens
zerlegt wird, und zeigt Zahl-Literale nur an Beispielen. Die Antworten F4 und F51 regeln nur `3.`, `3.f`, `3.e5`
und `_`.
- Teil 1 – Zerlegung ohne Leerraum. Manche Tokens beginnen mit einem anderen Token (`+` und `++`, `&` und `&&`,
  `<<` und `<<<=`). Wie wird z.B. `a+++b` zerlegt?
  - A: längste Übereinstimmung: An jeder Stelle wird das längste Token gebildet, das dort beginnt; für Bezeichner,
    Schlüsselwörter und Zahl-Literale ebenso (Spec 2.2 sagt das schon für `classic`). `a+++b` ist `a`, `++`, `+`,
    `b`; `&&&b` ist `&&`, `&`, `b`; `x-->0` ist `x`, `--`, `>`, `0`; `....` ist `...`, `.`. Weil es kein Token
    `>>` gibt, ist `>>=` dann `>`, `>=`, wie Entwurf 4 (*Shift nach rechts*) verlangt. **(Empfehlung; so erwarten
    es die vorhandenen Java-Tests, z.B. `IppLexerTokenTest.longestMatchWins`, und so stand es vor Aufgabe M0.3 im
    Leitfaden `basics.html`)**
  - B: wie A, aber zwei Operator-Tokens direkt hintereinander, deren Zeichen sich auch anders in Tokens zerlegen
    lassen, sind ein Fehler: `a+++b` ist ein Fehler, `a++ + b` gültig.
- Teil 2 – Zeichen direkt nach einem Zahl-Literal, die es nicht fortsetzen können: `2fast`, `3.x`, `1fx`,
  `0xFFg`, `0b12`, `0o78`, `0b1f`, `1.5.3`. Nicht gemeint ist `_` nach einem Zahl-Literal: Nach Spec 2.4 gehört
  es zum Literal und ist an falscher Stelle ein Fehler (`100_`).
  - A: Fehler. Folgt auf ein Zahl-Literal direkt ein Buchstabe, eine Ziffer oder `.`, die nicht zum Literal
    gehören können, ist das ein Fehler. **(Empfehlung)**
  - B: Das Literal endet dort, das Folgende beginnt ein neues Token: `2fast` ist `2` und `fast`, `0b12` ist `0b1`
    und `2`. Meist folgt dann ein Syntaxfehler. In einem Zweig, den der Präprozessor verwirft, ist es aber kein
    Fehler (Spec 16.4: verworfene Zweige brauchen nur gültige Tokens).
  - Folge für Tests: `invalid/lexer/number_literals.ipp` erwartet für `0x`, `0b`, `0b2`, `0o8` und `1e` einen
    Fehler des Lexers; bei B wären einige davon Parser-Fehler. `IppLexerTokenTest.identifierCannotStartWithDigit`
    erwartet für `2fast` die Tokens `INT_LITERAL`, `IDENT` (passt zu B).
- Teil 3 – Darf ein Gleitkomma-Literal mit dem Punkt beginnen (`.5`)?
  - A: Nein. `.5` ist das Token `.` und das Literal `5` (meist ein Syntaxfehler). **(Empfehlung: `.` ist schon
    ein Token, und Spec 2.5 zeigt nur Formen mit einer Ziffer vor dem Punkt)**
  - B: Ja, `.5` ist das `f64`-Literal 0,5.
- Teil 4 – Darf der Exponent ein `+` haben (`1e+5`)?
  - A: Ja, `1e+5` ist dasselbe wie `1e5`. **(Empfehlung)**
  - B: Nein, nur `-` (`2e-3`).
- Teil 5 – Groß- und Kleinschreibung in Zahl-Literalen und in `\uXXXX` (`XXXX` ist ein Platzhalter für die vier
  Hex-Ziffern).
  - A: Hex-Ziffern in beiden Schreibweisen (`0xff`, `0xFF`, `0xaBcD`, `\u00e4`); die Präfixe `0x`, `0b`, `0o`, das
    `e` des Exponenten und das Suffix `f` nur klein. `0XFF`, `1E5` und `1F` sind dann keine Literale (ein Fehler
    bzw. nach Teil 2 B mehrere Tokens). **(Empfehlung; `valid/integer_literals.ipp` benutzt schon `0xaBcD`)**
  - B: überall beide Schreibweisen (`0XFF`, `1E5`, `1F` sind gültig).
  - C: Hex-Ziffern nur groß (`A` bis `F`), alles andere nur klein.

**Antwort (02.11.2026):** Teil 1: A. Teil 2: A. Teil 3: B. Teil 4: A. Teil 5: A.
Folgerung aus Teil 3 B und Teil 1 A (vom Bauenden, nicht vom Besitzer bestätigt): `.5` ist das `f64`-Literal 0,5. Ein
Gleitkomma-Literal beginnt nur dann mit dem Punkt, wenn direkt eine Ziffer folgt; das Beispiel aus Teil 1 A bleibt
richtig: `....` ist `...` und `.`. Wie jedes andere Gleitkomma-Literal kann es Exponent und Suffix haben (`.5e3`,
`.5f`).

**F78 – Kodierung der Quelldatei und Zeichen in Bezeichnern.** (Spec 1, 2.2; entstanden in Aufgabe M0.3) Spec 1
sagt "encoding UTF-8", Spec 2.2 sagte "letter (Unicode)" und "digits".
- Teil 1 – Was gilt für eine Datei, die kein gültiges UTF-8 ist?
  - A: Das ist ein Fehler. **(Empfehlung)**
  - B: undefiniertes Verhalten.
- Teil 2 – Darf am Anfang der Datei eine Byte-Reihenfolge-Marke stehen (BOM, die Bytes EF BB BF, also U+FEFF)?
  - A: Ja, sie wird überlesen. An anderer Stelle ist U+FEFF außerhalb von Kommentaren und Literalen ein Fehler
    (Spec 2). **(Empfehlung: Windows-Editoren schreiben sie oft)**
  - B: Nein, auch am Anfang ein Fehler (U+FEFF ist weder Leerraum noch Teil eines Tokens).
- Teil 3 – Welche Zeichen sind Ziffern in einem Bezeichner?
  - A: nur `0` bis `9`, wie in Zahl-Literalen. **(Empfehlung; so arbeitet der vorhandene `IppLexer`)**
  - B: zusätzlich jede Unicode-Ziffer (allgemeine Kategorie Nd, z.B. U+0663).
- Teil 4 – Unicode-Normalisierung von Bezeichnern. `größe` lässt sich mit `ö` (U+00F6) schreiben oder mit `o`
  und dem Kombinationszeichen U+0308.
  - A: keine Normalisierung. Zwei Bezeichner sind gleich, wenn ihre Zeichen gleich sind. Ein Kombinationszeichen
    (allgemeine Kategorie M) ist kein Buchstabe nach Spec 2.2, die zerlegte Schreibweise von `größe` ist also ein
    Fehler. **(Empfehlung)**
  - B: Der Compiler bringt Bezeichner vor dem Vergleich in die Normalform NFC; die zerlegte Schreibweise ist dann
    derselbe Bezeichner.

**Antwort (02.11.2026):** Teil 1: A. Teil 2: A. Teil 3: A. Teil 4: A.

**F79 – Zeilenumbrüche in Literalen und Wert eines Textblocks.** (Spec 2.6, 2.7, 2.8; entstanden in Aufgabe M0.3)
Spec 2.7 sagte bisher nur: "The common indentation of all lines is removed (as in Java)". Nach Entwurf 3.2, Regel 3
ersetzt "wie in Java" die Regel nicht, und offen ist, ob es nur das Entfernen der Einrückung oder Javas ganzes
Verfahren meint. Die Spec enthält jetzt nur den sicheren Teil: Die gemeinsame Einrückung wird entfernt.
- Teil 1 – Wie entsteht der Wert eines Textblocks?
  - A: nach Javas Verfahren (Java Language Specification, Abschnitt 3.10.6), ausgeschrieben:
    (1) Der Inhalt beginnt nach dem Zeilenumbruch hinter dem öffnenden `"""` und endet vor dem schließenden `"""`.
    (2) Für die gemeinsame Einrückung zählen alle Zeilen, die nicht nur aus Leerzeichen und Tabs bestehen, und
    zusätzlich die Zeile des schließenden `"""`, wenn vor ihm nur Leerzeichen und Tabs stehen. Ein Leerzeichen und
    ein Tab zählen je als ein Zeichen.
    (3) Von jeder Zeile werden so viele Zeichen am Anfang entfernt; eine Zeile nur aus Leerzeichen und Tabs wird
    leer.
    (4) Leerzeichen und Tabs am Ende jeder Zeile werden entfernt.
    (5) Steht das schließende `"""` auf einer eigenen Zeile, endet der Wert mit einem Zeilenumbruch, sonst nicht.
    (6) Erst danach werden Escape-Sequenzen ersetzt.
    Der Textblock `poem` aus Spec 2.7 hat dann den Wert `Roses are "red",`, Zeilenumbruch,
    `violets are ""blue"".`, Zeilenumbruch. **(Empfehlung, weil die Spec bisher "wie in Java" sagte)**
  - B: wie A, aber Leerzeichen und Tabs am Ende einer Zeile bleiben erhalten (Schritt 4 entfällt).
- Teil 2 – Darf eine Zeilenfortsetzung (`\` direkt vor einem Zeilenumbruch) in einem Textblock stehen? Spec 2.8
  sagte "line continuation (strings only)" und nannte Textblöcke in ihrer Überschrift getrennt von "strings";
  `valid/text_blocks.ipp` benutzt die Zeilenfortsetzung aber in einem Textblock.
  - A: Ja, wie in Java: `\` und der Zeilenumbruch gehören nicht zum Wert. Ersetzt wird sie wie jede
    Escape-Sequenz erst nach dem Entfernen der Einrückung (Teil 1, Schritt 6); die Einrückung der nächsten Zeile
    ist dann schon entfernt. **(Empfehlung; passt zu `valid/text_blocks.ipp`)**
  - B: Nein, das ist ein Fehler; `valid/text_blocks.ipp` wird angepasst.
- Teil 3 – Darf ein Zeichen-Literal einen Zeilenumbruch enthalten (`'`, Zeilenumbruch, `'`)?
  - A: Nein, das ist ein Fehler, wie in einem regulären String-Literal. **(Empfehlung)**
  - B: Ja, der Wert ist U+000A.

**Antwort (02.11.2026):** Teil 1: A. Teil 2: B. Teil 3: A.
Folgerung aus Teil 2 B (vom Bauenden, nicht vom Besitzer bestätigt): Eine Zeilenfortsetzung (`\` direkt vor einem Zeilenumbruch) in einem Textblock ist ein
Fehler. `valid/text_blocks.ipp` wird angepasst.

**F80 – Zwei `_` nebeneinander in einem Zahl-Literal.** (Spec 2.4; F51; entstanden bei der Prüfung von Aufgabe
M0.3) Spec 2.4 sagte vor Aufgabe M0.3 "`_` may be used as a separator between digits"; die Bedeutung von F51 sagt
"zwischen zwei Ziffern". Die Prüfung von M0.3 hat gemeldet, dass damit nicht sicher entschieden ist, ob `1__000` und
`0xF__F` Fehler sind, zumal F51 Teil 1 C den Programmierer in Hex-, Binär- und Oktal-Literalen frei entscheiden
lässt, wo er `_` setzt.
- A: In jedem Zahl-Literal ein Fehler: `_` steht nur direkt zwischen zwei Ziffern (`1__000`, `0xF__F`).
  **(Empfehlung)**
- B: In Hex-, Binär- und Oktal-Literalen erlaubt, in Dezimalzahlen ein Fehler.

**Antwort (02.11.2026):** A.

**F81 – Wert von Gleitkomma-Literalen.** (Spec 2.5; entstanden bei der Prüfung von Aufgabe M0.3) Spec 2.5 sagt
nicht, wie ein Literal, das sich nicht genau darstellen lässt (z.B. `0.1`), zu einem Wert vom Typ `f64` bzw. `f32`
wird, und was für `1e999` oder `1e-999` gilt.
- A: Der Wert wird auf den nächsten darstellbaren Wert des Typs gerundet (IEEE 754, round to nearest). Ein Literal,
  das nach dem Runden unendlich wäre (`1e999`, bei `f32` `1e39f`), ist ein Fehler. Ein zu kleines Literal wird 0.
  **(Empfehlung)**
- B: wie A, aber ein zu großes Literal ergibt den Wert unendlich (kein Fehler).

**Antwort (02.11.2026):** A.

## L – Änderungen des Besitzers beim Lesen des Leitfadens

**Klarstellung:** Der Buchstabe K ist schon für die Gruppe *K – Bestätigungen zum Ablauf* (K1–K4) vergeben. Diese
Gruppe heißt deshalb L. F82 und F83 sind entstanden, als der Besitzer am 04.11.2026 den Leitfaden gelesen und dabei
zwei Änderungen der Sprache verlangt hat; F84 bei der Prüfung dieser Änderungen. Die Optionstexte von F82 und F83
sind die, die dem Besitzer vorgelegt wurden, in der Schreibweise dieses Dokuments.

**F82 – Block-Kommentare `/*` … `*/`.** (Spec 2, 2.1, 16.1; entstanden beim Lesen des Leitfadens) Befund des
Besitzers zu `basics.html`, das bisher sagte, es gebe keine Block-Kommentare: „Es muss /* note*/ möglich sein“.
Ein Block-Kommentar beginnt mit `/*` und endet mit `*/`.
- Teil 1 – Dürfen Block-Kommentare verschachtelt werden?
  - A: Nein, wie in Java. In `/* a /* b */ c */` endet der Kommentar beim ersten `*/`, danach ist `c */`
    gewöhnlicher Code (meist ein Fehler). Ein nicht geschlossenes `/*` ist ein Fehler auf der Zeile des `/*`. In
    Strings ist `/*` nur Text. **(Empfehlung)**
  - B: Ja, verschachtelt. Jedes `/*` braucht sein eigenes `*/`; so kann man Code, der Kommentare enthält,
    auskommentieren.
- Teil 2 – Was gilt für einen Block-Kommentar in einer Direktivenzeile (`#define X 1 /* Grund */`)?
  - A: erlaubt, nur einzeilig. Er zählt wie Leerraum. Geht er über das Zeilenende hinaus, ist das ein Fehler, weil
    die Direktive am Zeilenende endet. **(Empfehlung)**
  - B: erlaubt, auch mehrzeilig. Ein Block-Kommentar darf die Direktive über mehrere Zeilen verlängern.
  - C: dort nicht erlaubt. In einer Direktivenzeile ist ein Block-Kommentar ein Fehler.

**Antwort (04.11.2026):** Teil 1: A. Teil 2: keine der Optionen, eigene Antwort: „Kommentare sind kein Code. Es ist
so als wären sie nicht da. Ob sie jetzt über mehrere Zeilen gehen sollte egal sein. Ich sehe auch keinen Grund warum
sie Direktiven beeinflussen sollten.“

**Rückfrage zu Teil 2 (04.11.2026):** „F82 Teil 2, so verstanden: Ein Block-Kommentar wird entfernt, als wäre er
nicht da, bevor der Präprozessor Direktiven erkennt. Geht er über mehrere Zeilen, gilt der Code nach `*/` noch als
Teil derselben Zeile. Beispiel: `#define X 1 /* Grund` (neue Zeile) `noch Grund */ + 2` definiert `X` als `1 + 2`.
Stimmt das?“
- Ja, so. Kommentare sind nicht da; ein mehrzeiliger Kommentar verbindet die Zeilen davor und danach.
  **(Empfehlung)**
- Nein, das Zeilenende zählt. Der Kommentar verschwindet, aber jeder Zeilenumbruch in ihm beendet trotzdem die
  Direktive: `X` ist `1`, und `+ 2` steht auf einer eigenen Zeile (gewöhnlicher Code).

Antwort auf die Rückfrage: „Nein: Zeilenende zählt“.

**Bedeutung von Teil 2** (Antwort und Rückfrage zusammen): Ein Block-Kommentar zählt, als wäre er nicht da, wie
Leerraum zwischen Tokens. Er darf über mehrere Zeilen gehen, auch in einer Direktive. Jeder Zeilenumbruch in ihm
zählt trotzdem als Zeilenumbruch und beendet deshalb auch eine Direktive: `#define X 1 /* a`, Zeilenumbruch,
` b */ + 2` definiert `X` als `1`, und `+ 2` ist gewöhnlicher Code auf der nächsten Zeile.

Folgerung aus Teil 1 A (wie in Java; vom Bauenden aufgeschrieben, nicht einzeln vom Besitzer bestätigt): Ein
Block-Kommentar endet am ersten `*/` nach seinem `/*`; in `/*/` gehört der `*` zum `/*`, `/*/` schließt den Kommentar
also nicht, `/**/` ist ein vollständiger Kommentar. Wie in Strings ist `/*` auch in Zeichen-Literalen und Textblöcken
nur Text. `//` in einem Block-Kommentar und `/*` in einem Zeilen-Kommentar haben keine Bedeutung, weil der Inhalt
eines Kommentars überlesen wird (Spec 2.1).

**F83 – Bedingungsoperator `c ? a : b`.** (Spec 2, 2.9, 4, 7; entstanden beim Lesen des Leitfadens) Befund des
Besitzers zu `basics.html`, das `?` als Zeichen nannte, das kein Token ist: „Es sollte "?" als Ternärer Operator
ergänzt werden. Selbe regeln wie in Java.“ `?` wird ein neues Token. `c`, `a` und `b` sind hier Platzhalter für
Ausdrücke.
- Teil 1 – Der Bedingungsoperator und die Klammer-Pflicht (Entwurf 4: Mischungen ohne Rangfolge müssen geklammert
  werden). Was gilt bei `x > 0 && y > 0 ? a : b` und `a ? b : c ? d : e`?
  - A: wie in Java. Der Bedingungsoperator hat die niedrigste Rangstufe (unter `&&` und `||`) und ist
    rechtsassoziativ: Beide Beispiele sind ohne Klammern gültig, das zweite bedeutet `a ? b : (c ? d : e)`. Nur der
    gewählte Zweig wird ausgewertet. **(Empfehlung)**
  - B: Bedingung frei, Verschachtelung klammern. Wie A, aber ein Bedingungsoperator direkt in einem anderen muss
    geklammert werden: `a ? b : (c ? d : e)`.
- Teil 2 – Welche Typen müssen die beiden Zweige von `c ? a : b` haben? (i++ hat keine impliziten Umwandlungen,
  Spec 4.1.)
  - A: gleicher Typ. Die Bedingung hat den Typ `bool`; `a` und `b` haben denselben Typ, mit denselben Ausnahmen wie
    bei `=`: Upcast auf eine gemeinsame Oberklasse oder ein Interface des Zieltyps und `null` bei Verweisen. Eine
    Mischung wie ein Zweig vom Typ `i32` und einer vom Typ `i64` ist ein Fehler. **(Empfehlung)**
  - B: wie in Java, mit Anpassung der Zahltypen: Ein Zweig vom Typ `i32` und einer vom Typ `i64` ergeben einen Wert
    vom Typ `i64`, entsprechend für die anderen Zahltypen. Das widerspricht „keine impliziten Umwandlungen“ aus
    Spec 4.1.

**Antwort (04.11.2026):** Teil 1: A. Teil 2: A.

**Bedeutung:** Das neue Token `?` heißt `QUESTION` und kommt in Entwurf 4, Tabelle *Neue Tokens für Operatoren*,
und in Spec 2.9. Spec 2.9 sagt nur, dass `?` das Token des Bedingungsoperators ist, und verweist auf Spec 7.
Rangfolge und Auswertung (Teil 1) schreibt Aufgabe M0.6 in Spec 7, die Typen (Teil 2) Aufgabe M0.5 in Spec 4.

**F84 – Tabs vor einer Direktive.** (Spec 2.1, 16.1; entstanden bei der Prüfung von F82) Spec 16.1 sagt: "A
directive is the first token on its line (spaces before it are allowed)". Spec 2.1 erlaubt vor jedem Token beliebig
viel Leerraum und Kommentare; Leerraum ist Leerzeichen, Tab und Zeilenumbruch. Nach F82 Teil 2 dürfen Kommentare vor
dem Namen einer Direktive stehen. Offen ist, ob "spaces" in Spec 16.1 nur Leerzeichen (U+0020) meint oder nur ein
Beispiel für Leerraum ist. Beispiel: eine Zeile aus einem Tab, gefolgt von `#ifdef LOGGING`.
- A: Vor dem Namen einer Direktive darf auf ihrer Zeile jeder Leerraum außer einem Zeilenumbruch stehen, also
  Leerzeichen und Tabs, dazu Kommentare (Spec 2.1). Die Zeile mit Tab ist eine Direktive. Spec 16.1 sagt dann
  "whitespace and comments" statt "spaces". **(Empfehlung: passt zu Spec 2.1, nach der Leerraum vor jedem Token
  steht, und zu F82 Teil 2; Einrückung mit Tabs ist verbreitet)**
- B: Vor dem Namen einer Direktive dürfen nur Leerzeichen (U+0020) und Kommentare stehen. Ein Tab davor ist ein
  Fehler.

---

## M – Nachfragen beim Schreiben von Spec 3 und 4

**Klarstellung:** Der Buchstabe M benennt hier nur die Gruppe. Er hat nichts mit den Etappen M0 bis M12 des Entwurfs
(Abschnitt 5) zu tun. F85 bis F92 sind in Aufgabe M0.5 entstanden, als die Antworten F5 B, F48 C und F83 Teil 2 A
in Spec 3 und 4 geschrieben wurden. Spec 4 enthält zu jeder dieser Fragen einen Satz "… is not fixed yet" (erklärt in
Spec 0.1), aber keine Entscheidung. F90 ist bei der Prüfung der Aufgabe mit F89 zusammengelegt worden; die Nummer
bleibt frei, damit die späteren Nummern gleich bleiben.

**F85 – Was `cast<T>(x)` umwandelt.** (Spec 4.1; F48 C; entstanden in Aufgabe M0.5) F48 C legt nur die Schreibweise
fest. Die alte Spec 4.1 sagte nur "Conversion by cast: `(i64) x`", direkt nach der Regel, dass beide Seiten eines
Operators denselben Typ haben. Spec 4.1 sagt deshalb jetzt nur: Ein Cast ist erlaubt, wenn `x` einen Ganzzahl- oder
Gleitkommatyp hat und `T` ein **anderer** Ganzzahl- oder Gleitkommatyp ist; kann `T` den Wert von `x` genau
darstellen, ist das Ergebnis dieser Wert. Geregelt sind außerdem der Downcast (`T` ist eine Unterklasse des Typs von
`x` bzw. eine Klasse, die dessen Interface umsetzt; F48 C, Spec 10.7) und der Cast `cast<@fn …>(&f)`, der eine
Überladung von `f` wählt (F11 A, Spec 13.3; `f` ist ein Platzhalter für den Namen einer Funktion). Das gilt in allen Optionen unten. `x` ist in den Beispielen eine Variable,
kein Literal (Literale im Cast: F88 Teil 2).
- Teil 1 – Welche Casts sind außerdem erlaubt?
  - A: ein Cast in denselben Typ (`cast<i32>(x)` mit `i32 x`, ohne Wirkung), ein Cast in eine Oberklasse oder ein
    Interface des Typs von `x` (Upcast, ohne Wirkung) und Casts zwischen `chr` und jedem Ganzzahltyp, in beide
    Richtungen. Der Wert eines `chr` ist dabei die Nummer seiner UTF-16-Einheit (Spec 3); passt sie nicht in den
    Zieltyp bzw. ein Ganzzahlwert nicht in `chr` (0 bis 65535, beide eingeschlossen), gilt Teil 2. Nicht erlaubt
    sind, außer als Cast in denselben Typ, Casts von und nach `bool`, zwischen `chr` und den Gleitkommatypen, von
    und nach `str`, Arrays und Zeigern, und ein Cast in einen Funktionszeigertyp, dessen Ausdruck nicht `&f` ist
    (z.B. von `@fn i32 (i32)` nach `@fn i64 (i64)` oder von einem Lambda).
    **(Empfehlung; deckt die vorhandenen Tests ab: `valid/types_and_casts.ipp` benutzt `cast<u8>(k)` und
    `cast<i32>(k)` mit `chr k`)**
  - B: wie A, zusätzlich zwischen `bool` und jedem Ganzzahltyp: `true` wird 1, `false` wird 0; eine Ganzzahl
    ungleich 0 wird `true`, 0 wird `false`. Für Funktionszeigertypen gilt dasselbe wie in A.
  - C: wie A, aber ein Cast in denselben Typ und ein Cast in eine Oberklasse oder ein Interface sind Fehler (man
    schreibt den Wert ohne Cast hin). Der Cast `cast<@fn …>(&f)` nach F11 A bleibt erlaubt, auch wenn `&f` schon
    genau diesen Typ hat; jeder andere Cast in einen Funktionszeigertyp ist ein Fehler.
- Teil 2 – Ganzzahl in Ganzzahl, wenn der Zieltyp den Wert nicht darstellen kann (`i32 x = 300;` und
  `cast<u8>(x)`; `i32 y = 200;` und `cast<i8>(y)`; `i32 z = -1;` und `cast<u32>(z)`):
  - A: Umlauf wie bei einem Überlauf (Spec 4.3): Das Ergebnis ist der Wert im Bereich des Zieltyps, der sich vom
    Ausgangswert um ein Vielfaches von 2^N unterscheidet (N ist die Bitzahl des Zieltyps). `cast<u8>(x)` ist 44,
    `cast<i8>(y)` ist −56, `cast<u32>(z)` ist 4294967295. **(Empfehlung; wie C, C++ und Java, kein zusätzlicher
    Befehl)**
  - B: undefiniertes Verhalten.
  - C: Laufzeitfehler (Exit-Code 70). Das wäre ein neuer Fall in der Liste von Spec 0.2, *runtime error*.
- Teil 3 – Ganzzahl in Gleitkomma und `f64` in `f32`, wenn der Zieltyp den Wert nicht genau darstellen kann
  (`i32 a = 16_777_217;` und `cast<f32>(a)`; `f64 b = 0.1;` und `cast<f32>(b)`; `f64 c = 1e300;` und
  `cast<f32>(c)`). Hinweis: Mit derselben Begründung, mit der Spec 4.3 jetzt die Gleitkomma-Rechenarten nach
  IEEE 754 festlegt (die alte Spec 3 nannte `f32` und `f64` "floating point (IEEE 754)"), spricht der alte Wortlaut
  auch hier für Option A, die Umwandlung nach IEEE 754. Die Frage steht trotzdem, weil der alte Wortlaut Casts nicht
  nennt; Option B weicht von IEEE 754 ab.
  - A: wie bei Literalen (Spec 2.5) mit roundTiesToEven auf den Zieltyp gerundet; ein Wert, der dabei zu unendlich
    wird, ergibt +∞ bzw. −∞ (anders als beim Literal kein Fehler). `cast<f32>(a)` ist 16777216, `cast<f32>(c)` ist
    +∞. NaN bleibt NaN. **(Empfehlung; so rechnet IEEE 754, und so rechnen die Befehle `cvtsi2ss` und `cvtsd2ss`
    auf x86-64)**
  - B: zur Null hin gerundet; zu große Werte ergeben den größten endlichen Wert des Zieltyps.
- Teil 4 – Gleitkomma in Ganzzahl, Nachkommastellen (`f64 d = 2.7;` und `cast<i32>(d)`; `f64 e = -2.7;` und
  `cast<i32>(e)`):
  - A: abgeschnitten (zur Null hin): `cast<i32>(d)` ist 2, `cast<i32>(e)` ist −2. **(Empfehlung; wie C, C++ und
    Java, Befehl `cvttsd2si`)**
  - B: zur nächsten Ganzzahl gerundet, bei genau .5 zur geraden: 3 und −3.
- Teil 5 – Gleitkomma in Ganzzahl, wenn der Wert nach Teil 4 außerhalb des Bereichs des Zieltyps liegt, oder +∞,
  −∞ oder NaN ist (`f64 g = 1e10;` und `cast<i32>(g)`; `f64 h = 0.0 / 0.0;` und `cast<i32>(h)`):
  - A: gesättigt wie in Java: zu große Werte und +∞ ergeben den größten Wert des Zieltyps, zu kleine Werte und −∞
    den kleinsten, NaN ergibt 0. `cast<i32>(g)` ist 2147483647. **(Empfehlung; alles festgelegt, kostet auf
    x86-64 einige Befehle mehr als ein einzelnes `cvttsd2si`)**
  - B: undefiniertes Verhalten (wie C und C++).
  - C: Laufzeitfehler (Exit-Code 70). Das wäre ein neuer Fall in der Liste von Spec 0.2, *runtime error*.

**F86 – Ergebnis der Ganzzahl-Division und der Gleitkomma-Rechnung.** (Spec 3, 4.3; F5; entstanden in Aufgabe M0.5)
F5 B legt für Ganzzahlen nur die Division durch 0 und Minimum / −1 fest; F5 und Entwurf 4.1, Zeile *Division*,
legen IEEE 754 für die Gleitkomma-Division fest. Teil 2 wurde bei der Prüfung der Aufgabe eingeengt: Die alte
Spec 3 ("floating point (IEEE 754)") legt die übrigen Gleitkomma-Rechenarten schon fest (Spec 4.3).
- Teil 1 – Welches Ergebnis haben `/` und `%` auf Ganzzahltypen, wenn die Division nicht aufgeht (`7 / 2`, `-7 / 2`,
  `-7 % 2`, `7 % -2`)?
  - A: `/` rundet zur Null hin, `%` hat das Vorzeichen des linken Operanden, und `(a / b) * b + a % b` ist `a`
    (`a` und `b` sind Platzhalter): `7 / 2` ist 3, `-7 / 2` ist −3, `-7 % 2` ist −1, `7 % -2` ist 1.
    **(Empfehlung; wie C99, C++ und Java, so rechnet `idiv` auf x86-64)**
  - B: `/` rundet ab, `%` hat das Vorzeichen des rechten Operanden (wie Python): `7 / 2` ist 3, `-7 / 2` ist −4,
    `-7 % 2` ist 1, `7 % -2` ist −1.
- Teil 2 – Darf der Compiler mehrere Gleitkomma-Operationen mit einer einzigen Rundung oder genauer als im Typ
  berechnen? Die alte Spec 3 nannte `f32` und `f64` "floating point (IEEE 754)"; Spec 4.3 sagt deshalb jetzt, dass
  `+`, `-`, `*`, `/`, unäres `-` und die Vergleiche auf `f32` und `f64` nach IEEE 754 im Format des Typs rechnen
  (Rundung roundTiesToEven, NaN ist zu nichts gleich, Überlauf ergibt ±∞). Offen ist nur, ob der Compiler davon
  abweichen darf, z.B. `a * b + c` (`a`, `b`, `c` sind Platzhalter für Ausdrücke vom Typ `f64`) mit einer einzigen
  Rundung (FMA) oder ein `f32`-Zwischenergebnis mit der Genauigkeit von `f64`.
  - A: nein. Jede Operation wird für sich im Format ihres Typs gerundet. **(Empfehlung; Ergebnisse hängen nicht von
    Optimierung oder Rechner ab)**
  - B: ja, der Compiler darf `a * b + c` mit einer Rundung berechnen und Zwischenergebnisse genauer als im Typ
    halten (z.B. eine `f32`-Rechnung mit der Genauigkeit von `f64`). Ergebnisse können dann je nach `-O1` oder
    `-O2` in der letzten Stelle abweichen.

**F87 – Vergleiche bei `chr`, `bool` und Klassen.** (Spec 4.1, 4.3; entstanden in Aufgabe M0.5) Die alte Spec 4.3
sagte "`chr` and `bool` cannot be used in arithmetic, only compared", ohne zu sagen, welche Vergleiche gemeint
sind. Die alte Spec 4.1 erlaubte den Upcast, "where one of its superclasses or interfaces is expected", und sagte
nicht, ob das für einen Operanden von `==` gilt.
- Teil 1 – Dürfen `<`, `<=`, `>`, `>=` zwei Werte vom Typ `chr` bzw. zwei Werte vom Typ `bool` vergleichen? (`==`
  und `!=` dürfen es in allen Optionen, so steht es jetzt in Spec 4.3.) Hinweis: Nach der naheliegenden Lesart des
  alten Wortlauts ("only compared") sind alle sechs Vergleiche erlaubt; das ist Option B. Option A (bei `bool`) und
  Option C schränken den alten Wortlaut ein (Entwurf 3.1, Punkt 3); sie stehen hier, weil "compared" nicht sagt,
  welche Vergleiche gemeint sind.
  - A: bei `chr` ja, nach der Nummer der UTF-16-Einheit (mit `chr a = 'a';` ist `a < 'b'` `true`); bei `bool`
    nein, `t < f` ist ein Fehler (`t` und `f` sind Variablen vom Typ `bool`). **(Empfehlung)**
  - B: bei beiden ja; bei `bool` gilt `false < true`.
  - C: bei beiden nein.
- Teil 2 – Dürfen die Operanden von `==` und `!=` verschiedene Klassen- oder Interface-Typen haben? Beispiele mit
  `class Circle extends Shape implements Drawable`, `class Square extends Shape` und `Circle c`, `Shape s`,
  `Drawable d`, `Square q`: `c == s` (Unterklasse und Oberklasse), `c == d` (Klasse und Interface, das sie
  umsetzt), `c == q` (zwei Geschwister).
  - A: erlaubt, wenn ein Operand per Upcast (Spec 4.1, 10.3) in den Typ des anderen passt: `c == s` und `c == d`
    sind erlaubt, `c == q` ist ein Fehler (die beiden können nur als `null` gleich sein). Das passt zu Spec 10.7:
    Ein `instanceof`, der nie wahr sein kann, ist ein Fehler. **(Empfehlung)**
  - B: nur bei gleichem Typ; alle drei Beispiele sind Fehler. Man legt vorher eine Variable vom Typ der Oberklasse
    an (`Shape t = c;`, dann `t == s`).

**F88 – Typ eines Literals in einem zusammengesetzten Ausdruck.** (Spec 4.2; entstanden in Aufgabe M0.5) Die alte
Spec 4.2 sagte "Without context: integer = `i32`", ohne zu sagen, was ein Kontext ist, und "the range check of
`-literal` uses the value of the whole expression". Spec 4.2 legt jetzt nur fest: Ein Ganzzahl- oder
Zeichen-Literal bekommt den Ganzzahltyp seiner Stelle (Startwert, rechte Seite von `=`, Argument, `return`, Element
von `{…}`) oder den Ganzzahltyp des anderen Operanden, wenn dieser kein Literal ist; `-` direkt vor einem
Ganzzahl-Literal zählt mit ihm als ein Literal mit negativem Wert; außerhalb der Fälle dieser Frage hat es sonst den
Typ `i32` bzw. `chr`. Teil 3 kam bei der Prüfung der Aufgabe hinzu.
- Teil 1 – Literale, deren anderer Operand auch ein Literal ist, und Literale in Klammern: `i64 x = 1 + 2;`,
  `u8 y = 200 + 100;`, `i32 z = 2_000_000_000 + 2_000_000_000;`, `i8 v = -(128);`, `i64 w = (5);`. In allen
  Optionen ist `i32 r = 1 + 2 * 3;` gültig mit dem Wert 7.
  - A: Ein Ausdruck, der nur aus Ganzzahl-Literalen, Klammern und den Operatoren `+`, `-`, `*`, `/`, `%`, `&`, `|`,
    `^` und unärem `-` besteht (auch gemischt, z.B. `(1 + 2) | 4`), wird beim Kompilieren mit dem genauen Wert ohne Überlauf berechnet und zählt dann wie ein einziges
    Literal mit diesem Wert (Spec 4.2): `i64 x = 1 + 2;`, `i8 v = -(128);` und `i64 w = (5);` sind gültig,
    `u8 y = 200 + 100;` und `i32 z = 2_000_000_000 + 2_000_000_000;` sind Fehler (300 bzw. 4000000000 liegen
    außerhalb des Bereichs). `/` und `%` rechnen dabei wie nach F86 Teil 1. Eine Division durch 0 in einem solchen
    Ausdruck ist ein Fehler; das weicht für Ausdrücke nur aus Literalen bewusst von F5 B ab (dort undefiniertes
    Verhalten), weil der Compiler den Wert hier schon beim Kompilieren berechnet. `&`, `|` und `^` rechnen dabei auf
    dem Zweierkomplement mit beliebig vielen Bits (`u8 m = 0xF0 | 0x0F;` ist gültig mit dem Wert 255). Mit genauen
    Werten rechnen ebenso die Vergleiche zwischen zwei Literalen (`bool b = 1 < 2;` ist gültig, `true`). Das
    verallgemeinert die Regel für `-` vor einem Literal. **(Empfehlung)**
  - B: Ein solches Literal hat den Typ `i32`, gerechnet wird in `i32` mit Umlauf (Spec 4.3): `i64 x = 1 + 2;` und
    `u8 y = 200 + 100;` sind Fehler (`i32` statt `i64` bzw. `u8`); `i32 z = 2_000_000_000 + 2_000_000_000;` ist
    gültig mit dem Wert −294967296. Klammern ändern am Typ eines einzelnen Literals nichts: `i64 w = (5);` ist
    gültig, `i8 v = -(128);` ein Fehler (128 liegt außerhalb von `i8`).
  - C: Die Stelle gibt ihren Typ durch Operatoren und Klammern an alle Literale weiter; jedes Literal muss in den
    Typ passen, gerechnet wird im Typ der Stelle mit Umlauf: `i64 x = 1 + 2;` ist gültig, `u8 y = 200 + 100;` ist
    gültig mit dem Wert 44, `i8 v = -(128);` ist ein Fehler. Das gilt auch für `&`, `|` und `^`
    (`u8 m = 0xF0 | 0x0F;` ist gültig). Ein Vergleich gibt keinen Ganzzahltyp weiter; zwei Literale darin haben den
    Typ `i32` (`bool b = 1 < 2;` ist gültig).
- Teil 2 – Literal als Ausdruck eines Casts: `cast<u8>(300)`, `cast<i64>(3_000_000_000)`.
  - A: Der Cast gibt keinen Typ an das Literal weiter. Es hat den Typ `i32` (bei Teil 1 A gilt das für den Wert des
    ganzen Literal-Ausdrucks). `cast<u8>(300)` wandelt das `i32` 300 um (Wert nach F85 Teil 2);
    `cast<i64>(3_000_000_000)` ist ein Fehler, man schreibt `i64 big = 3_000_000_000;`. **(Empfehlung; ein Cast
    wandelt immer einen Wert um, der schon einen Typ hat)**
  - B: Das Literal bekommt den Typ `T` des Casts: `cast<u8>(300)` ist ein Fehler, `cast<i64>(3_000_000_000)` ist
    gültig.

- Teil 3 – Literal als linker Operand von `<<`, `>>`, `<<<`, `>>>`, als Operand von `~`, und ein Literal außerhalb
  des Bereichs von `i32` als Schiebeweite oder Index: `i64 m = 1 << n;` und `u8 k = ~0;` (`n` ist eine Variable vom
  Typ `i32`), `x << 5_000_000_000` und `a[5_000_000_000]` (`x` eine Variable vom Typ `i64`, `a` ein Array). Diese
  Operatoren stehen nicht in der zweiten Tabelle von Spec 4.1: Die Weite und der Index dürfen jeden Ganzzahltyp
  haben (F3 C, K3 A), das Ergebnis eines Schiebens hat den Typ des linken Operanden (F3 C).
  - A: Der linke Operand der Schiebe- und Rotationsoperatoren und der Operand von `~` bekommen als Literal den
    Ganzzahltyp der Stelle des ganzen Ausdrucks, wenn diese einen erwartet (erste Tabelle von Spec 4.1), sonst
    `i32`: `i64 m = 1 << n;` ist gültig (`1` hat den Typ `i64`), `u8 k = ~0;` ist gültig mit dem Wert 255. Ein
    Literal als Weite oder Index hat den Typ `i32`, wenn sein Wert in `i32` passt, sonst `i64` bzw. `u64`.
    **(Empfehlung)**
  - B: Solche Literale haben immer den Typ `i32` und müssen in `i32` passen: `i64 m = 1 << n;` ist ein Fehler (das
    Ergebnis hat den Typ `i32`), `u8 k = ~0;` ebenso; `x << 5_000_000_000` und `a[5_000_000_000]` sind Fehler. Man
    schreibt `i64 one = 1;` und dann `one << n`.

**F89 – Typ von `c ? a : b` bei Zweigen mit Klassen- oder Interface-Typen.** (Spec 4.4; F83 Teil 2 A; entstanden in
Aufgabe M0.5; enthält seit der Prüfung der Aufgabe auch F90) F83 Teil 2 A sagt: Beide Zweige haben denselben Typ,
"mit denselben Ausnahmen wie bei `=`: Upcast auf eine gemeinsame Oberklasse oder ein Interface des Zieltyps und
`null` bei Verweisen". Bei `=` gibt die linke Seite den Zieltyp vor; beim Bedingungsoperator steht nicht fest, ob
sein Typ aus den Zweigen oder aus seiner Stelle kommt. Beispiele mit `class Circle extends Shape implements
Drawable`, `class Square extends Shape`, `Circle circle`, `Square square`, `Shape shape`, `bool ok`. Die beiden Teile
hängen zusammen; sinnvoll sind die Kombinationen 1 A mit 2 A, 1 A mit 2 B, 1 A mit 2 C und 1 B mit 2 B.
- Teil 1 – Unterklasse und Oberklasse (bzw. Klasse und eines ihrer Interfaces): Welchen Typ hat
  `ok ? circle : shape`, und wo ist der Ausdruck erlaubt?
  - A: Er hat den Typ des Zweigs, in dessen Typ der andere Zweig per Upcast passt, hier `Shape`; bei einer Klasse
    und einem Interface, das sie umsetzt, den Typ des Interfaces. Das gilt an jeder Stelle, auch ohne erwarteten
    Typ: `(ok ? circle : shape).area()` ist erlaubt, `Shape s = ok ? circle : shape;` ebenso;
    `Circle k = ok ? circle : shape;` ist ein Fehler. **(Empfehlung; der Typ des Ausdrucks hängt dann nur vom
    Ausdruck ab, wie überall sonst in Spec 4)**
  - B: Der Typ kommt von der Stelle: An einer Stelle der ersten Tabelle von Spec 4.1 wird jeder Zweig wie der Wert
    bei `=` gegen den erwarteten Typ geprüft; `Shape s = ok ? circle : shape;` ist erlaubt, ebenso
    `Drawable d = ok ? circle : shape;`, wenn auch `Shape` das Interface `Drawable` umsetzt. An jeder anderen Stelle
    ist ein solcher Ausdruck ein Fehler, z.B. `(ok ? circle : shape).area()`.
- Teil 2 – Zwei andere verschiedene Klassen- oder Interface-Typen, z.B. zwei Geschwisterklassen: Ist
  `ok ? circle : square` ein Fehler? Dieselbe Frage gilt für zwei verschiedene Interfaces.
  - A: immer ein Fehler, auch in `Shape s = ok ? circle : square;`. Man schreibt `Shape c1 = circle;` und dann
    `ok ? c1 : square` (dafür gilt Teil 1).
  - B: erlaubt an einer Stelle der ersten Tabelle von Spec 4.1, wenn jeder Zweig per Upcast in den erwarteten Typ
    passt: `Shape s = ok ? circle : square;` ist erlaubt. Ohne erwarteten Typ (z.B. `(ok ? circle :
    square).area()`) ist es ein Fehler. **(Empfehlung; so liest sich F83 Teil 2 A, "Upcast auf eine gemeinsame
    Oberklasse … des Zieltyps")**
  - C: immer erlaubt, wenn die beiden Klassen eine nächste gemeinsame Oberklasse haben; der Ausdruck hat deren Typ
    (hier `Shape`), auch ohne erwarteten Typ. Zwei Klassen ohne gemeinsame Oberklasse und zwei Interfaces sind ein
    Fehler.

**F90 – zusammengelegt mit F89.** Die Frage nach zwei Geschwisterklassen (`c ? circle : square`) ist jetzt F89,
Teil 2. Diese Nummer hat keine eigene Antwort.

**F91 – `c ? a : b` mit einem Literal als Zweig.** (Spec 4.2, 4.4; F83 Teil 2 A; entstanden in Aufgabe M0.5) Hängt
mit F88 zusammen. Beispiele mit `i64 x` und `bool ok`: `ok ? 1 : x`, `i64 y = ok ? 1 : 2;`,
`u8 z = ok ? 200 : 300;`. In beiden Optionen ist `i32 d = ok ? 1 : 2;` gültig, und `f64 w = ok ? 1 : 2.5;` ist ein
Fehler (ein Ganzzahl-Literal hat nie einen Gleitkommatyp, Spec 4.2).
- A: Ein Literal-Zweig bekommt seinen Typ wie ein Operand nach Spec 4.2: Ist der andere Zweig kein Literal, den
  Typ des anderen Zweigs (`ok ? 1 : x` hat den Typ `i64`); sind beide Zweige Literale, den Typ der Stelle des
  ganzen Ausdrucks, an einer Stelle ohne erwarteten Ganzzahltyp `i32` (`i64 y = ok ? 1 : 2;` ist gültig,
  `u8 z = ok ? 200 : 300;` ein Fehler, weil 300 außerhalb von `u8` liegt). **(Empfehlung)**
- B: Ein Literal-Zweig hat immer den Typ `i32` bzw. `chr`: `ok ? 1 : x` ist ein Fehler (`i32` und `i64`), ebenso
  `i64 y = ok ? 1 : 2;` (der Ausdruck hat den Typ `i32`). Man schreibt `i64 one = 1;` und dann `ok ? one : x`.

**F92 – `c ? a : b` mit `null` neben einem Zeiger, und zwei Zweige `null`.** (Spec 4.4; F83 Teil 2 A; Spec 9.3;
entstanden in Aufgabe M0.5) F83 Teil 2 A nennt "dieselben Ausnahmen wie bei `=`" und zählt dann "`null` bei
Verweisen" auf; bei `=` passt `null` auch zu Zeigern und Funktionszeigern (Spec 9.3, Spec 0.2). Spec 4.4 legt nur
fest: `null` und ein Zweig mit Verweistyp ergeben den Typ dieses Zweigs.
- Teil 1 – `ok ? null : p` mit `@i32 p` und `ok ? null : f` mit `@fn i32 (i32) f`:
  - A: wie bei Verweisen: Der Ausdruck hat den Typ des anderen Zweigs (`@i32` bzw. `@fn i32 (i32)`).
    **(Empfehlung; dieselbe Ausnahme wie bei `=`)**
  - B: ein Fehler; `null` ist als Zweig nur neben einem Verweis erlaubt.
- Teil 2 – Beide Zweige sind `null`: `ok ? null : null`.
  - A: erlaubt an einer Stelle der ersten Tabelle von Spec 4.1, deren erwarteter Typ ein Zeiger-, Funktionszeiger-
    oder Verweistyp ist (`Shape s = ok ? null : null;`); an jeder anderen Stelle ein Fehler. **(Empfehlung)**
  - B: immer ein Fehler (man schreibt `null`).

---

## N – Nachfragen beim Schreiben von Spec 5, 6, 7, 9.1 und 13.3

**Klarstellung:** F93 bis F99 sind in Aufgabe M0.6 entstanden, als Spec 5, 6, 7, 9.1 und 13.3 nach Entwurf 3.2
überarbeitet und die Antworten F1, F2, K2, F3, F10, F11, F37, F43, F49, F50 und F83 Teil 1 eingetragen wurden; F100,
F101, F96 Teil 4 und F98 Teil 5 kamen bei der Prüfung der Aufgabe hinzu, F93 Teil 2 ist dabei nach F94 Teil 3
gewandert. Die Spec enthält zu jeder dieser Fragen einen Satz "… is not fixed yet" (erklärt in Spec 0.1), aber keine
Entscheidung; nur F98 Teil 5 bittet um die Bestätigung einer Regel, die schon in der Spec steht. F99 verlangt die
Zeile M0.6 des Arbeitsplans ausdrücklich.

**F93 – Lokale Variable ohne Startwert.** (Spec 5.1; entstanden in Aufgabe M0.6) Spec 5.1 erlaubt eine lokale Variable
ohne Startwert (`f64 value;`). Festgelegt ist ihr Wert bis zur ersten Zuweisung nur bei Zeigern (Spec 9.3: "A pointer
declared without a value is `null`") und bei Typen, deren Werte Verweise sind (Entwurf 4, Zeile *Array-Verweise*:
"wie eine Variable vom Typ einer Klasse, anfangs `null`"); so steht es jetzt in Spec 5.1. Für die Ganzzahltypen,
`f32`, `f64`, `chr`, `bool` und die Funktionszeigertypen steht nichts da. Felder und Arrays mit eigenem Speicher
gehören nicht zu dieser Frage (Spec 10 und 8, Aufgaben M0.8 und M0.7).
- Teil 1 – Was gilt, wenn eine lokale Variable eines dieser Typen ohne Startwert gelesen wird, bevor ihr ein Wert
  zugewiesen wurde (`i32 x;` und danach `i32 y = x + 1;`)?
  - A: Sie hat den Nullwert ihres Typs: 0 bei den Ganzzahltypen, +0.0 bei `f32` und `f64`, `false` bei `bool`, die
    UTF-16-Einheit mit der Nummer 0 bei `chr` und `null` bei Funktionszeigern. **(Empfehlung; passt zu Zeigern und
    Verweisen, die `null` sind, und zu Arrays mit eigenem Speicher, die mit Nullen gefüllt werden)**
  - B: Das Lesen ist ein Fehler, wenn der Compiler nicht zeigen kann, dass der Variable auf jedem Pfad vorher ein
    Wert zugewiesen wurde (wie in Java). Welche Pfade zählen, braucht dann eine eigene Regel (vgl. F95). Zeiger und
    Verweise bleiben bei `null`.
  - C: undefiniertes Verhalten (wie in C). Zeiger und Verweise bleiben bei `null`.
- **Teil 2 – verschoben nach F94 Teil 3.** (Die Frage, ob der Name einer lokalen Variable in ihrem eigenen Startwert
  steht, gehört dazu, wo ein Name gilt.)

**F94 – Gleiche Namen für lokale Variablen und Konstanten.** (Spec 5.1; entstanden in Aufgabe M0.6) Die alte Spec 5.1
sagte "The same name twice in one block is an error" und "Local variables are valid from their declaration". Offen
ist, ob ein innerer Block oder ein `for`-Kopf als derselbe Block zählt, was für Parameter gilt, was für Namen der
obersten Ebene des eigenen Moduls und ob der Name schon im eigenen Startwert gilt. F66 regelt nur
importierte Namen: Eine lokale Variable mit dem Namen einer einzeln importierten Deklaration verdeckt diese.
- Teil 1 – Darf eine lokale Variable oder lokale Konstante den Namen einer lokalen Variable, lokalen Konstante oder
  eines Parameters haben, die oder der an ihrer Deklaration gültig ist? Beispiele: `fn f(i32 n) { i32 n = 1; }`;
  `i32 x = 1;` und danach `if (ok) { i32 x = 2; }`; `i32 i = 0;` und danach `for (i32 i = 0; i < 3; i++) { }`.
  - A: nein, jede dieser Deklarationen ist ein Fehler auf der Zeile der zweiten Deklaration (wie in Java).
    **(Empfehlung; ein Name bedeutet innerhalb einer Funktion immer dieselbe Variable)**
  - B: ja, die innere Deklaration verdeckt die äußere bis zum Ende ihres Gültigkeitsbereichs (wie in C). Ein Parameter
    und eine lokale Variable mit demselben Namen direkt im Rumpf sind trotzdem ein Fehler (wie in C).
- Teil 2 – Darf eine lokale Variable, eine lokale Konstante oder ein Parameter den Namen einer globalen Konstante oder
  einer Funktion desselben Moduls haben (`const i32 MAX = 10;` und `fn f() { i32 MAX = 5; }`)?
  - A: ja; sie oder er verdeckt den Namen in ihrem bzw. seinem Gültigkeitsbereich, wie bei importierten Namen (F66).
    **(Empfehlung; dieselbe Regel wie F66)**
  - B: nein, das ist ein Fehler.
- Teil 3 (früher F93 Teil 2) – Darf der Name einer lokalen Variable in ihrem eigenen Startwert stehen
  (`i32 x = x + 1;`)?
  - A: nein, das ist ein Fehler, auch wenn an dieser Stelle eine andere Deklaration mit diesem Namen gilt (z.B. nach
    Teil 1 B oder Teil 2 A). **(Empfehlung)**
  - B: ja; der Name hat dort den Wert, den die Variable ohne Startwert hätte (Spec 5.1, F93).
  - C: ja, und dort bezeichnet der Name noch die Deklaration, die vorher galt (z.B. eine globale Konstante gleichen
    Namens, je nach Teil 2); gibt es keine, ist es ein Fehler.

**F95 – Wann das Ende eines Funktionsrumpfs erreichbar ist, und welche Wege die Regeln aus Spec 8.4, 8.6, 8.7 und 9.4
zählen.** (Spec 5.2, 8.4, 8.6, 8.7, 8.8, 9.4; Teil 1 entstanden in Aufgabe M0.6, Teil 2 bei der Prüfung von Aufgabe
M0.7)
- Teil 1 – Spec 5.2 sagt: Das Ende des Rumpfs einer Funktion mit Rückgabetyp darf nicht erreichbar sein, jeder Pfad
  endet mit `return` und einem Wert. Offen ist, welche Pfade zählen, wenn eine Bedingung nie `false` sein kann.
  Beispiele: `fn i32 f() { while (true) { return 1; } }`, `fn i32 g() { for (;;) { } }` und
  `fn i32 h() { again: goto again; }`. In allen Optionen zählt bei `if` ohne `else` auch der Pfad, auf dem der Block
  nicht ausgeführt wird, und ein `goto` führt zu seinem Label.
  - A: Nur eine Schleife, deren Bedingung das Literal `true` ist (`while (true)`), und eine `for`-Schleife mit leerer
    Bedingung enden allein über `break`; jede andere Bedingung kann `false` sein. Alle drei Beispiele sind gültig;
    `fn i32 k() { while (1 == 1) { return 1; } }` ist ein Fehler. **(Empfehlung; einfach zu prüfen und deckt die
    übliche Endlosschleife ab)**
  - B: wie A, aber jede Bedingung, deren Wert der Compiler beim Kompilieren berechnen kann (z.B. `1 == 1` oder eine
    globale Konstante vom Typ `bool` mit dem Wert `true`), zählt mit diesem Wert (wie in Java). Dann ist auch `k`
    gültig.
  - C: Jede Bedingung kann `false` sein. `f` und `g` sind Fehler (sie brauchen ein `return` nach der Schleife), `h`
    ist gültig.
- Teil 2 – Welche Wege zählen die Regeln aus Spec 8.4 (bekannte Länge), 8.6 (Warnung nach `delete`, F22 A, F111),
  8.7 (Fehler "null on every path", F47 Zusatz) und 9.4 (Warnung 2, "möglicherweise `null`"), wenn eine Bedingung
  einen festen Wert hat oder haben könnte? Spec 8.8 legt dafür fest: Ein *Weg* geht bei jedem `if`, `while` und `for`
  in jede Richtung, ohne Rücksicht auf den Wert der Bedingung, und eine Anweisung liegt mit ihrem ganzen Ausdruck auf
  dem Weg, auch mit dem rechten Operanden von `&&` und `||` und beiden Zweigen von `c ? a : b`. *Bedingung* heißt dort
  die Bedingung von `if`, `while` und `for` (die leere Bedingung eines `for` zählt als `true`), der linke Operand von
  `&&` und `||` und die Bedingung von `c ? a : b`. Eine Bedingung hat einen *festen Wert*, wenn sie nur aus Ganzzahl-,
  Gleitkomma- und Zeichen-Literalen, `true`, `false`, globalen Konstanten eines Ganzzahl-, Gleitkommatyps, `chr` oder
  `bool`, Casts `cast<T>(…)`, Klammern und den Operatoren unäres `-`, `!`, `~`, `*`, `/`, `%`, `+`, `-`, `<<`, `>>`,
  `<<<`, `>>>`, `&`, `|`, `^`, `<`, `<=`, `>`, `>=`, `==`, `!=`, `&&`, `||` und `c ? a : b` darauf besteht (die
  Bestandteile des Startwerts einer globalen Konstante nach Spec 5.1, ohne Aufruf, `new` und `lambda`, und ohne Index,
  `.`, `->`, `@`, Präfix-`&`, `instanceof`, String-Literal und `null`), oder wenn sie die leere Bedingung eines `for`
  ist. Legt die Spec den Wert nicht fest oder ist seine Berechnung undefiniert (`7 / 2 == 3`, `1 / 0 == 0`, eine
  globale Konstante in einem Zyklus, F101), hat die Bedingung keinen Wert, den die Spec festlegt. Eine Bedingung *kann
  Wege einschränken*, wenn sie einen festen Wert hat oder wenn in ihr kein Aufruf, kein `new`, kein `lambda` und –
  außer als Operand von Präfix-`&` – keine lokale Variable außer einer lokalen Konstante, kein Parameter und kein Feld
  außer einem `const`-Feld steht (z.B. `D` nach `const bool D = true;`, `PRIMES[0] == 2`, `PRIMES.length == 4`,
  `null == null`, `"ab" == "ab"`). Fest ist in Spec 8.6: Ein Warnweg, auf dem jede solche Bedingung einen festen
  Wert hat, den die Spec festlegt, und in die Richtung dieses Werts führt, gibt die Warnung, wenn die übrigen
  Bedingungen aus Spec 8.6 erfüllt sind; gibt es gar keinen Warnweg, gibt es keine Warnung. In Spec 8.4, 8.7 und 9.4
  ist das Ergebnis offen, sobald eine solche Bedingung auf einem Weg von der Deklaration der Variable zur Stelle liegt
  oder kein Weg die Stelle erreicht. Beispiele (`q` ein Parameter vom Typ `i32[]` in (h1)–(h5); sonst eine lokale
  Variable wie gezeigt; `s` ein Parameter vom Typ `i32[]`; `x` eine lokale Variable vom Typ `i32`; `c` ein Parameter
  vom Typ `bool`; `PRIMES` die globale Konstante `const i32[] PRIMES = {2, 3, 5, 7};`; jede Funktion ohne
  Rückgabetyp):
  (h1) `i32[] y = q; if (false) { delete q; } i32 v = y[0];` (8.6),
  (h2) `i32[] y = q; delete q; while (true) { } i32 v = y[0];` (8.6; ebenso mit `for (;;) { }`),
  (h3) `i32[] y = q; delete q; while (1 == 1) { } i32 v = y[0];` (8.6),
  (n1) `i32[] q = new i32[2]; if (true) { q = null; } q[0] = 1;` (8.7),
  (n2) `@i32 p = null; if (false) { p = &x; } @p = 1;` (9.4 Warnung 2 bzw. 8.7),
  (n3) `i32[] r = new i32[3]; if (false) { r = s; } r[5] = 1;` (8.4),
  (n4) `i32[] r; if (true) { r = new i32[3]; } r[5] = 1;` (8.4; mit jeder Richtung ist das F115 Beispiel (3)),
  (h4) `const bool D = false; i32[] y = q; if (D) { delete q; } i32 v = y[0];` (8.6),
  (n5) `i32[] q = new i32[2]; if (PRIMES[0] == 2) { q = null; } q[0] = 1;` (8.7),
  (h5) `i32[] y = q; delete q; bool b = false && y[0] > 0;` (8.6),
  (n6) `@i32 p = null; if (c) { p = &x; } bool b = false && @p == 1;` (9.4 Warnung 2),
  (n7) `i32[] q = new i32[2]; return; q[0] = 1;` (8.7),
  (n8) `i32[] r = new i32[3]; return; r[5] = 1;` (8.4).
  - (a) Bedingungen mit festem Wert bei `if`, `while` und `for`:
    - A: Jede Bedingung zählt, als könne sie `true` und `false` sein; jeder Weg zählt. (h1), (h2), (h3): Warnung;
      (n1): kein Fehler (auf dem `false`-Weg ist `q` nicht `null`); (n2): Warnung; (n3): kein Fehler (Länge nicht
      bekannt); (n4): wie F115 Beispiel (3).
    - B: Wie in Teil 1 A: Nur eine Schleife, deren Bedingung das Literal `true` ist, und eine `for`-Schleife mit
      leerer Bedingung haben keinen Weg hinter sich außer über `break`; jede andere Bedingung (auch `if (false)`)
      zählt, als könne sie `true` und `false` sein. (h1): Warnung; (h2): keine Warnung; (h3): Warnung; (n1) bis (n4)
      wie A. **(Empfehlung; derselbe Begriff von Weg wie in der Empfehlung zu Teil 1)**
    - C: Jede Bedingung mit festem Wert, dessen Wert die Spec festlegt, zählt nur mit diesem Wert: Ein Weg geht dort
      nur in die Richtung, die ihr Wert ergibt. Eine Bedingung mit festem Wert, dessen Wert die Spec nicht festlegt
      oder dessen Berechnung undefiniert ist, zählt in beide Richtungen. (h1), (h2), (h3): keine Warnung; (n1):
      Fehler; (n2): Fehler nach 8.7 (`p` ist auf jedem Weg `null`); (n3): Fehler (Länge 3 bekannt); (n4): Fehler
      (Länge 3 bekannt).
  - (b) Bedingungen, die Wege einschränken können, aber keinen festen Wert haben (nur von Bedeutung, wenn für (a) C
    gilt):
    - i: Sie zählen in beide Richtungen. (h4): Warnung; (n5): kein Fehler. **(Empfehlung; dieselben Bestandteile wie
      beim Startwert einer globalen Konstante, Spec 5.1, sind einfach abzugrenzen)**
    - ii: Sie zählen wie in (a) C mit dem Wert, den die Spec für sie festlegt; legt sie keinen fest, in beide
      Richtungen. (h4): keine Warnung; (n5): Fehler.
  - (c) Gelten (a) und (b) auch für den linken Operanden von `&&` und `||` und die Bedingung von `c ? a : b` (nur von
    Bedeutung, wenn für (a) C gilt)?
    - i: Ja: Ein Weg geht dort nur in die Richtung, die ihr Wert ergibt, wie bei `if`. (h5): keine Warnung; (n6):
      keine Warnung (kein gezählter Weg erreicht den Zugriff). **(Empfehlung; `false && …` wertet den rechten
      Operanden nie aus, wie `if (false)` seinen Block)**
    - ii: Nein: Eine Anweisung liegt mit ihrem ganzen Ausdruck auf dem Weg. (h5): Warnung; (n6): Warnung.
  - (d) Was geben Spec 8.4 und 8.7 an einer Stelle, die kein gezählter Weg von der Deklaration der Variable erreicht
    (nach `return;`, und je nach (a) bis (c) auch nach `while (true) { }` oder im rechten Operanden von `false && …`)?
    - i: Keinen Fehler nach 8.7 und keine bekannte Länge nach 8.4. (n7): kein Fehler; (n8): kein Fehler.
      **(Empfehlung; Code, der nie läuft, kann nicht über `null` zugreifen)**
    - ii: 8.7 gilt wörtlich: Gibt es keinen Weg, ist die Variable "auf jedem Weg `null`", und der Zugriff ist ein
      Fehler. Die Länge nach 8.4 ist nicht bekannt. (n7): Fehler; (n8): kein Fehler.

**F96 – Einzelheiten beim Überladen.** (Spec 5.4, 13.3; F10 A, F11 A; entstanden in Aufgabe M0.6) Spec 5.4 schreibt
F10 A aus, Spec 13.3 F11 A. Vier Stellen legen F10 A und F11 A nicht eindeutig fest. Beispiele mit
`class Circle extends Shape implements Drawable` und `Circle circle`.
- Teil 1 – Passt `null` als Argument? F10 A zählt als passende Argumente nur gleichen Typ, Upcast und Literal; `null`
  ist nach Spec 2 kein Literal. Beispiele: `fn g(@i32 p)` und `fn g(i32 x)` mit dem Aufruf `g(null)`; `fn f(@i32 p)`
  und `fn f(Shape s)` mit dem Aufruf `f(null)`. (Hat nur eine Funktion den Namen, gilt Spec 4.1, Ausnahme 2: `null`
  ist erlaubt.)
  - A: ja. `null` passt in Schritt 1 zu jedem Parameter mit einem Zeiger-, Funktionszeiger- oder Verweistyp. In
    Schritt 4 zählt ein Argument `null` nicht als "ohne Upcast passend"; Schritt 5 vergleicht die Parametertypen wie
    sonst. `g(null)` wählt `g(@i32 p)` (einziger Kandidat), `f(null)` ist ein Fehler (Schritt 5 wählt keinen).
    **(Empfehlung; dieselbe Ausnahme wie bei `=`)**
  - B: nein. Haben mehrere Funktionen den Namen, passt `null` zu keinem Parameter; `g(null)` und `f(null)` sind
    Fehler. Man schreibt `@i32 none = null;` und dann `g(none)`.
- Teil 2 – Zählt in Schritt 5 eine Klasse, die ein Interface umsetzt, wie eine Unterklasse dieses Interfaces? F10 A
  sagt "gleich oder eine Unterklasse". Beispiel: `fn h(Drawable d, i64 n)` und `fn h(Circle c, i64 n)` mit dem Aufruf
  `h(circle, 5)` (Schritt 4 wählt keinen, weil `5` dort den Typ `i32` hat).
  - A: ja, wie beim Upcast (Spec 4.1, Ausnahme 3): `h(circle, 5)` wählt `h(Circle c, i64 n)`, mit Warnung (`5` ist
    ein Literal). **(Empfehlung; wie in Java)**
  - B: nein, nur Unterklassen einer Klasse; `h(circle, 5)` ist ein Fehler.
- Teil 3 – Gibt ein Argument einer nicht überladenen **Methode**, eines nicht überladenen **Konstruktors** oder eines
  Aufrufs **über einen Funktionszeiger** `&f` einen Zieltyp? F11 A nennt nur "Argument einer nicht überladenen
  Funktion mit nicht generischem Parametertyp". Beispiele mit zwei Funktionen `twice`: `o.apply(&twice)` mit
  `fn i32 apply(@fn i32 (i32) g)` in der Klasse von `o`; `fp(&twice)` mit `@fn i32 (@fn i32 (i32)) fp`.
  - A: ja in allen drei Fällen, wie bei Funktionen; beim Aufruf über einen Funktionszeiger ist der Parametertyp im
    Typ des Zeigers der Zieltyp. **(Empfehlung; Spec 5.4 behandelt Methoden und Konstruktoren beim Überladen wie
    Funktionen, und ein Funktionszeiger ist nie überladen)**
  - B: ja bei Methoden und Konstruktoren, nein beim Aufruf über einen Funktionszeiger.
  - C: nein, nur bei Funktionen; `o.apply(&twice)` und `fp(&twice)` sind Fehler.
- Teil 4 – Was heißt in F10 A, Punkt 4 ("Eine nicht generische Überladung gewinnt gegen eine generische, die genauso
  passt") *genauso passt*? Spec 5.4, Schritt 3 legt nur den Fall fest, in dem beide Lesarten übereinstimmen: Hat die
  generische Funktion nach dem Einsetzen ihrer Typargumente dieselben Parametertypen wie die nicht generische, fällt
  sie weg. Beispiel, in dem die Lesarten verschieden ausgehen: `fn <T> f(T a, Shape b)` und `fn f(Shape a, Circle b)`
  mit dem Aufruf `f(circle, circle)`. Die generische hat mit `T = Circle` die Parametertypen `(Circle, Shape)`, die
  nicht generische `(Shape, Circle)`; jede braucht für ein Argument einen Upcast. Ein zweites Beispiel, in dem beide
  Optionen gleich ausgehen: `fn <T> g(T x)` und `fn g(Shape s)` mit dem Aufruf `g(circle)`; die generische passt mit
  `T = Circle` ohne Upcast, die nicht generische nur mit einem. Wie Typargumente aus Argumenten abgeleitet werden
  (z.B. bei einem Literal), legt erst Spec 19 fest (Aufgabe M0.9).
  - A: *genauso passt* heißt: dieselben Parametertypen nach dem Einsetzen der Typargumente. In allen anderen Fällen
    zählt die generische Funktion in Schritt 4 und 5 wie jede andere. `f(circle, circle)` ist ein Fehler (Schritt 5
    wählt keine); `g(circle)` wählt die generische `g` (Schritt 4). **(Empfehlung; einfach und genau, ändert die
    übrigen Schritte nicht)**
  - B: *genauso passt* heißt: im selben Schritt passend. Schritt 4 läuft zuerst nur mit den nicht generischen
    Kandidaten und, wählt er dort keinen, mit allen Kandidaten; danach läuft Schritt 5 ebenso, zuerst nur mit den nicht
    generischen, dann mit allen. `f(circle, circle)` wählt `f(Shape a, Circle b)` (Schritt 5 unter den nicht
    generischen); `g(circle)` wählt die generische `g` (Schritt 4 mit allen Kandidaten, weil er unter den nicht
    generischen keinen wählt).

**F97 – Reihenfolge der Auswertung.** (Spec 7.3; entstanden in Aufgabe M0.6) Die Spec legt nur für `&&`, `||` und
`c ? a : b` fest, was zuerst ausgewertet wird. Offen ist die Reihenfolge bei `f() + g()`, bei den Argumenten von
`h(f(), g())` und bei `a[f()] = g();`, und ob in `a[next()] += 1` der Aufruf `next()` einmal oder zweimal stattfindet
(`f`, `g`, `h`, `next` sind Funktionen, `a` ist ein Array). Das ist sichtbar, sobald eine dieser Funktionen etwas
ausgibt oder eine Variable ändert.
- A: von links nach rechts (wie in Java): die Operanden eines Operators von links nach rechts, die Argumente eines
  Aufrufs von links nach rechts, bei einer Zuweisung zuerst die Teile der linken Seite (z.B. ihr Index), danach die
  rechte Seite. In einer Verbundzuweisung `x op= y` wird `x` mit seinen Teilen einmal ausgewertet (`op` ist ein
  Platzhalter). **(Empfehlung; ein Programm verhält sich auf jedem Rechner und mit jeder Optimierung gleich)**
- B: Die Reihenfolge *is unspecified* (wie in C und C++): Sie ist eine der möglichen, und ein Programm darf sich auf
  keine verlassen. In `x op= y` wird `x` trotzdem einmal ausgewertet.

**F98 – Anweisungen ohne Regel.** (Spec 6; entstanden in Aufgabe M0.6) Die alte Spec 6 zeigte die Anweisungen nur in
einem Beispiel und sagte nicht, ob die Liste vollständig ist.
- Teil 1 – Welche Ausdrücke dürfen als Anweisung stehen? Die alte Spec 6 zeigt nur einen Aufruf (`call();`).
  - A: nur Aufrufe (einer Funktion, einer Methode oder über einen Funktionszeiger) und `new K(…)` (`K` ist ein
    Platzhalter für eine Klasse); jeder andere Ausdruck ist ein Fehler, z.B. `a + b;`, `x;` und `ok ? f() : g();`
    (wie in Java). **(Empfehlung)**
  - B: nur Aufrufe; auch `new K(…);` ist ein Fehler (man schreibt `K k = new K(…);`).
  - C: jeder Ausdruck; sein Wert wird verworfen (wie in C).
- Teil 2 – Was darf im ersten und im dritten Teil eines `for`-Kopfs stehen? Spec 6 schreibt jetzt fest, was die
  vorhandenen Tests benutzen (das kommt nicht aus einer Antwort; jede Option unten behält es): im ersten Teil die
  Deklaration einer lokalen Variable, eine Zuweisung, eine Verbundzuweisung, `x++` oder `x--`; im dritten Teil eine
  Zuweisung, eine Verbundzuweisung, `x++` oder `x--`.
  - A: zusätzlich ein Aufruf, in beiden Teilen; jeder Teil enthält höchstens eine Anweisung. **(Empfehlung; wie in
    Java, aber ohne Listen mit `,`, weil i++ keinen Komma-Operator hat)**
  - B: kein Aufruf; nur das, was Spec 6 jetzt festlegt.
  - C: wie A, und im dritten Teil zusätzlich mehrere Anweisungen getrennt durch `,` (`i++, j--`).
- Teil 3 – Darf ein Block `{ … }` für sich als Anweisung stehen (z.B. um den Gültigkeitsbereich einer Variable zu
  begrenzen), und darf ein einzelnes `;` als leere Anweisung stehen?
  - A: ein Block ja, ein einzelnes `;` nein (es ist ein Fehler). **(Empfehlung; ein Block ist nützlich, ein leeres
    `;` hat in i++ keinen Zweck, weil jeder Rumpf ein Block ist)**
  - B: beides ja (wie in Java).
  - C: beides nein.
- Teil 4 – Dürfen `++` und `--` auf einer Variable vom Typ `f32` oder `f64` stehen (`f64 x = 1.5;` und dann `x++;`)?
  Die alte Spec 4.3 nannte `++` und `--` nur beim Umlauf der Ganzzahltypen; der Leitfaden (`reference.html`) sagte
  "integer variables".
  - A: nein, das ist ein Fehler; man schreibt `x += 1.0;`. **(Empfehlung; passt zum Leitfaden)**
  - B: ja; `x++` gibt `x` den Wert von `x + 1.0` (Spec 4.3, IEEE 754).
- Teil 5 – Bitte um Bestätigung: Spec 6 sagt jetzt "An empty condition counts as `true`" für den `for`-Kopf. Die alte
  Spec 6 erlaubte jeden Teil leer, und `valid/statements.ipp` benutzt `for (;;) { break; }` als Schleife; ausdrücklich
  beantwortet ist es aber nicht.
  - A: ja, eine leere Bedingung zählt als `true` (wie in C und Java); `for (;;) { … }` läuft, bis `break`, `return`
    oder `goto` sie verlässt. **(Empfehlung; so steht es jetzt in Spec 6)**
  - B: nein, eine leere Bedingung ist ein Fehler; man schreibt `for (; true; )` bzw. `while (true)`.

**F99 – Operator ohne Rangstufe neben dem Bedingungsoperator.** (Spec 7.1; F1 A, F83 Teil 1 A; Zeile M0.6 des
Arbeitsplans) F1 A sagt: Mischt man `<<`, `>>`, `&`, `|` oder `^` (nach F50 auch `<<<` und `>>>`) mit einem anderen
**zweistelligen** Operator, ist das ein Fehler. Entwurf 4, Zeile *Klammer-Pflicht*, sagt allgemein: "Alle anderen
Mischungen von Operatoren müssen geklammert werden." F83 Teil 1 A gibt dem Bedingungsoperator die niedrigste Rangstufe
und sagt, er brauche keine Klammern (Beispiel nur mit `&&`). Ob ein Operator ohne Rangstufe ohne Klammern Bedingung
oder Zweig des Bedingungsoperators sein darf, folgt daraus nicht eindeutig: Der Bedingungsoperator ist nicht
zweistellig (F1 trifft nicht zu), aber es ist eine Mischung (Entwurf 4 trifft zu). Beispiele mit `bool ok` und `u32 a`,
`u32 b`, `u32 d`: `ok ? a | b : d`, `ok ? d : a << 1` und `a & b ? a : d`. Das letzte Beispiel ist in jeder Option ein
Fehler, weil die Bedingung den Typ `u32` statt `bool` hat (Spec 4.4); die Optionen entscheiden nur, ob es zusätzlich
ein Fehler der Syntax ist.
- A: erlaubt. `ok ? a | b : d` ist `ok ? (a | b) : d`. **(Empfehlung; der Bedingungsoperator hat die niedrigste
  Rangstufe, es gibt nur eine Lesart, und F83 Teil 1 A sagt, er brauche keine Klammern)**
- B: ein Fehler; man schreibt `ok ? (a | b) : d` und `ok ? d : (a << 1)`, wie bei den zweistelligen Operatoren.
- C: als Zweig erlaubt, als Bedingung ein Fehler der Syntax (dort steht in einem gültigen Programm ohnehin ein
  Vergleich in Klammern, z.B. `(a & b) != 0 ? a : d`).

**F100 – Was links von `=` steht und was eine Adresse hat.** (Spec 6, 9.1; entstanden bei der Prüfung von Aufgabe
M0.6) Spec 6 sagt, dass `x = y;` der linken Seite `x` den Wert von `y` gibt, und `x++;` 1 addiert, aber nicht, welche
Ausdrücke `x` sein dürfen. Festgelegt ist nur: eine Konstante nicht (Spec 5.1), `@p` ja (Spec 9.1, "readable and
assignable"); dazu kommen mit Aufgabe M0.7 `s[i]` auf `str` (nein, Entwurf 4.1 Zeile `str`) und ein Array mit eigenem
Speicher als Ganzes (nein, Entwurf 4, Zeile *Arrays mit eigenem Speicher*); Aufgabe M0.7 hat außerdem `a.length`
(nein, weil sich die Länge nie ändert: Spec 3 und 8.4, alte Spec 8 "Fixed length"), `p[i]` (ja, Spec 9.2) und ein
Array-Element `a[i]` (ja, F21 A, außer bei einem konstanten Array mit eigenem Speicher, F24 A) eingetragen, bei ihrer
Prüfung außerdem eine lokale Variable, einen Parameter (auch einen Referenzparameter) und ein Feld, auch über `.` und
`->` erreicht (ja: F21 A nennt "Ein Ort, dem man zuweisen kann: Variable, Parameter, Feld, Array-Element"; Spec 13.1
weist einem Referenzparameter zu, Spec 11.2 einer an einen `with`-Block übergebenen Variable). In beiden Optionen
von Teil 1 dürfen sie links stehen; offen bleiben die anderen Ausdrücke und Klammern um das Ziel. Spec 9.1 sagt für den Operanden von `&`
"a variable, a parameter, a field or an array element" und nennt Konstanten und `@p` nicht. Beispiele: `f() = 1;`,
`a + b = 1;`, `(x) = 1;`, `cast<i32>(y) = 1;`, `ok ? a : b = 1;`, `5++;`, `(p->x) = 1;`, `&(@p)`, `&LIMIT` (`LIMIT` eine
lokale Konstante).
- Teil 1 – Was darf links von `=` und einer Verbundzuweisung und als Operand von `++` und `--` stehen?
  - A: der Name einer lokalen Variable, eines Parameters (auch eines Referenzparameters) oder eines Felds
    (auch `K.s` für ein `static`-Feld, `K` und `s` sind Platzhalter), ein Feldzugriff `o.f` und `p->f`, ein
    Array-Element `a[i]` (außer den Ausnahmen aus Entwurf 4 und 4.1), `@p`, jeweils auch in Klammern; jeder andere
    Ausdruck ist ein Fehler. **(Empfehlung; wie Java und C, ohne Aufrufe und Casts)**
  - B: wie A, aber ohne Klammern um das Ziel: `(x) = 1;` ist ein Fehler.
- Teil 2 – Darf der Operand von Präfix-`&` auch eine Konstante oder eine Dereferenz `@p` sein?
  - A: `&(@p)` ja (es ergibt `p`); eine Konstante nein, weil über den Zeiger sonst der Wert der Konstante geändert
    werden könnte. **(Empfehlung)**
  - B: beides ja; Schreiben über einen Zeiger auf eine Konstante ist undefiniertes Verhalten.
  - C: beides nein.
- Teil 3 – (neu in Aufgabe M0.11) Was darf hinter `ref` stehen (Spec 13.1)? F6 A erlaubt "alles, was Spec 13.1 als
  Argument erlaubt (Variable, Parameter, Feld, Array-Element), ohne Klammer-Pflicht: `ref x`, `ref o.f`, `ref a[i]`".
  Wie die Liste in Spec 9.1 bei `&` (Teil 2) nennt diese Liste Konstanten und `@p` nicht, und "ohne Klammer-Pflicht"
  sagt nicht, ob Klammern erlaubt sind. Beispiele mit `fn inc(&i32 v) { v++; }`, `i32 x = 1;`, `@i32 p = &x;` und der
  lokalen Konstante `const i32 LIMIT = 3;` (`inc`, `x`, `p`, `LIMIT` sind Platzhalter): `inc(ref LIMIT);`,
  `inc(ref @p);`, `inc(ref p[0]);`, `inc(ref (x));`. Dasselbe gilt für eine globale Konstante und ein mit `const`
  deklariertes Feld.
  - A: `@p`, `p[i]` und Klammern um eine der erlaubten Formen ja, eine Konstante nein. `inc(ref LIMIT);` ist ein
    Fehler, die drei anderen Aufrufe sind gültig und erhöhen `x`. **(Empfehlung; wie Teil 1 A und Teil 2 A: `@p` und
    `p[i]` sind Orte, denen man zuweisen kann, eine Konstante nicht)**
  - B: Nur die Formen aus F6 A, ohne Klammern. Alle vier Aufrufe sind Fehler.
  - C: Wie A, und eine Konstante ist ebenfalls erlaubt; ein Schreiben über den Referenzparameter in die Konstante ist
    undefiniertes Verhalten (wie Teil 2 B). Alle vier Aufrufe übersetzt der Compiler; `inc(ref LIMIT);` ist beim
    Ausführen undefiniertes Verhalten.
- Teil 4 – (neu in Aufgabe M0.11) Darf ein `synchronized`-Block eine Konstante sperren (Spec 14.3)? Spec 14.3 sagt, ein
  Block sperrt "local variables, parameters, fields or static fields". Ein mit `const` deklariertes Feld ist ein Feld
  und zugleich eine Konstante (Spec 8.1); lokale und globale Konstanten nennt Spec 14.3 nicht. Beispiel (`K`, `SIZE`,
  `LIMIT`, `k` sind Platzhalter): `class K { const i32 SIZE = 4; }`, dann in einer Funktion mit dem Parameter `K k`:
  `const i32 LIMIT = 3; synchronized (LIMIT) { }` und `synchronized (k.SIZE) { }`.
  - A: Ein Fehler; beide Blöcke sind Fehler. **(Empfehlung; eine Konstante ändert sich nie, es gibt nichts zu
    schützen)**
  - B: Erlaubt; eine Konstante hat einen eigenen Lock wie eine Variable (ein mit `const` deklariertes Feld einen je
    Objekt). Beide Blöcke sind gültig.

**F101 – Zyklus zwischen globalen Konstanten.** (Spec 5.1; entstanden bei der Prüfung von Aufgabe M0.6) Spec 5.1: Der
Startwert einer globalen Konstante besteht aus Literalen, globalen Konstanten, Casts, Klammern und Operatoren, sein Wert
wird beim Kompilieren berechnet, und eine globale Konstante gilt im ganzen Modul, auch oberhalb ihrer Deklaration.
Damit lassen sich Zyklen schreiben: `const i32 A = B + 1;` und `const i32 B = A;`, auch `const i32 C = C;`. Für
`static`-Felder regelt Spec 0.2, *runtime error*, Fall 1 einen Zyklus zur Laufzeit; für globale Konstanten steht
nichts da.
- A: ein Fehler, gemeldet auf der Zeile jeder Konstante im Zyklus (wie bei einem Zyklus zwischen `static`-Feldern in
  `src/test/resources/ipp/README.md`, *Where an error is reported*). **(Empfehlung; der Wert lässt sich nicht
  berechnen, und jede beteiligte Zeile ist eine mögliche Stelle für die Korrektur)**
- B: ein Fehler, gemeldet nur auf der Zeile der Konstante, deren Deklaration im Modul als erste im Zyklus steht.

---

## O – Neue Sprachmittel des Besitzers

**Klarstellung:** Der Buchstabe O benennt hier nur die Gruppe. F102 ist entstanden, als der Besitzer am 05.11.2026 ein
neues Sprachmittel verlangt hat. Die Optionstexte sind die, die dem Besitzer vorgelegt wurden; nur die Form (Liste mit
Buchstaben, Markierung **(Empfehlung)**) folgt diesem Dokument.

**F102 – Aufgeschobene Anweisungen mit `defer`.** (Spec 2.3, 6, 8; entstanden aus einem Wunsch des Besitzers) Wortlaut
des Besitzers (05.11.2026): „ich will das du das schlüsselwort defer einführst, wenn der Zeitpunkt geeignet ist. Wie in
Go, swift Odin oder Zig. delete wird dann dort eingesetzt wo der Scope verlassen wird. Das macht die Sprache
sicherer.“ `defer` wird ein neues Schlüsselwort. Die Frage wurde in drei Teilen gestellt. In den Beispielen sind `p`,
`x` und `f` Platzhalter für Variablen, `close` und das `f` in `defer f(…);` Platzhalter für Funktionen.

**Klarstellung:** Das vorgelegte Beispiel in Teil 1 schreibt `i32* p` in der Schreibweise von C. In i++ hat
`new i32[4]` den Typ `i32[]` (Entwurf 4, Zeile *Array-Verweise*); das Beispiel lautet in i++ also
`{ i32[] p = new i32[4]; defer delete p; … }`. Für die Frage ändert das nichts.

- Teil 1 – Wann läuft eine mit `defer` aufgeschobene Anweisung? Beispiel: `{ i32* p = new i32[4]; defer delete p; … }`
  - A: Blockende. Wie Zig, Swift, Odin: beim Verlassen des umgebenden `{ … }`-Blocks, egal wie (Ende, `return`,
    `break`, `continue`). In einer Schleife also in jedem Durchlauf. Mehrere `defer` laufen in umgekehrter
    Reihenfolge (zuletzt geschrieben zuerst). **(Empfehlung)**
  - B: Funktionsende. Wie Go: erst beim Verlassen der ganzen Funktion, auch wenn `defer` in einem inneren Block oder
    einer Schleife steht. Ein `defer` in einer Schleife sammelt sich bis zum Funktionsende an. Ebenfalls umgekehrte
    Reihenfolge.
- Teil 2 – Was darf hinter `defer` stehen?
  - A: Anweisung oder Block. Wie Zig, Swift, Odin: genau eine Anweisung (`defer delete p;`, `defer close(f);`) oder
    ein Block `defer { … }`. Die Werte werden erst beim Ausführen am Ende gelesen: `defer delete p;` gibt frei, worauf
    `p` dann zeigt. **(Empfehlung)**
  - B: Nur Aufruf oder delete. Enger: nur `defer delete x;` oder `defer f(…);`. Kein Block. Werte ebenfalls erst am
    Ende gelesen.
  - C: Wie Go. Nur ein Funktionsaufruf; seine Argumente werden schon beim `defer` ausgewertet, der Aufruf selbst erst
    am Ende.
- Teil 3 – Darf eine aufgeschobene Anweisung den Block selbst verlassen, z.B. `defer { return 1; }` oder
  `defer break;`?
  - A: Nein, Fehler. Wie Zig und Swift: `return`, `break` und `continue`, die aus dem `defer` herausführen, sind ein
    Fehler beim Übersetzen. Ein `defer` innerhalb des `defer`-Blocks ist erlaubt. Bei einem Laufzeitfehler endet das
    Programm, ohne dass ausstehende `defer` laufen. **(Empfehlung)**
  - B: Erlaubt. Sprünge aus einem `defer` sind erlaubt; die Spec muss dann festlegen, was mit den übrigen ausstehenden
    `defer` passiert.

**Antwort (05.11.2026):** Teil 1: A. Teil 2: A. Teil 3: A.

**Bedeutung von Teil 1:** Eine aufgeschobene Anweisung läuft nicht an der Stelle ihres `defer`, sondern wenn der Block
`{ … }` verlassen wird, in dem das `defer` steht, egal wie: an seinem Ende, mit `return`, mit `break` oder mit
`continue`. Steht das `defer` im Block einer Schleife, gilt das für jeden Durchlauf. Mehrere `defer` laufen in
umgekehrter Reihenfolge: das zuletzt geschriebene zuerst. Die Antwort sagt nicht ausdrücklich, was gilt, wenn ein
`goto` (Spec 6.1) den Block verlässt, in ihn hineinspringt oder ein `defer` überspringt.

**Bedeutung von Teil 2:** Hinter `defer` steht genau eine Anweisung oder ein Block. Die aufgeschobene Anweisung liest
die Werte, die sie benutzt, erst, wenn sie läuft, nicht schon beim `defer`: `defer delete p;` gibt frei, worauf `p`
beim Verlassen des Blocks zeigt. Die Antwort sagt nicht, ob jede Anweisung aus Spec 6 hinter `defer` stehen darf (zum
Beispiel die Deklaration einer lokalen Variable, ein Label oder `goto`).

**Bedeutung von Teil 3:** `return`, `break` und `continue`, die aus der aufgeschobenen Anweisung oder dem
aufgeschobenen Block herausführen, sind ein Fehler: `defer { return 1; }` und `defer break;` werden nicht übersetzt.
Ein `defer` innerhalb eines `defer`-Blocks ist erlaubt. Stoppt ein Laufzeitfehler (Spec 0.2, *runtime error*) das
Programm, laufen die ausstehenden `defer` nicht. Die Antwort nennt `goto` nicht: Ob ein `goto` aus einem `defer`
herausführen darf, legt sie nicht fest.

**Zeitpunkt** (vom Bauenden festgelegt; der Besitzer hat ihn mit „wenn der Zeitpunkt geeignet ist“ offengelassen):
`defer` kommt in Etappe M0 in die Spec. Ein Nachtrag nach Aufgabe M0.6 trägt nur das Schlüsselwort ein: Entwurf 4
(Tabelle *Neue Schlüsselwörter* und Zeile `defer`), Entwurf 5 (Zeile M5), Spec 2.3, die Liste der Anweisungen in
Spec 6 mit einem Verweis auf Spec 6.3, den Arbeitsplan (Zeile M0.7 und Teil 2.4), den Leitfaden (`basics.html` mit
einem Verweis auf Spec 6.3, die Hervorhebung in `guide.js`), `IppTokenKind.DEFER`, den Lexer-Test und die Testdateien
`invalid/parser/keywords_as_identifiers.ipp` und `valid/identifiers.ipp` (`defer` nur als Schlüsselwort). Die Bedeutung schreibt Aufgabe M0.7 (*Speicher*) zusammen mit
`delete`: in einem neuen Unterabschnitt Spec 6.3 und in Spec 8. Der Compiler baut `defer` in Etappe M5 zusammen mit
`new` und `delete` (Entwurf 5). Was die Antworten nicht festlegen, legt Aufgabe M0.7 als neue Fragen vor und entscheidet
es nicht (Arbeitsplan, Zeile M0.7).

---

## P – Nachfragen beim Schreiben von Spec 6.3, 8 und 9

**Klarstellung:** F103 bis F116 sind in Aufgabe M0.7 entstanden, als Spec 6.3 (`defer`), Spec 8 (Arrays, `str`,
`delete`) und Spec 9.2 bis 9.4 nach Entwurf 3.2 geschrieben und die Antworten K3, F21, F22, F24 bis F28, F44, F46,
F47, F55, F56, F58 und F102 eingetragen wurden; F114, F115, F116, F111 Teil 3 bis Teil 6, die Erweiterungen von F108 Teil 1
und Teil 2, F109 Teil 3 und F113 Teil 3 und F95 Teil 2 (Gruppe N) kamen bei der Prüfung der Aufgabe hinzu. Als die
Fragen gestellt wurden, enthielt die Spec zu jeder einen Satz "… is not fixed yet" (Spec 0.1), aber keine Entscheidung.
Seit der Antwort vom 09.11.2026 enthält Spec 8.6 die Entscheidung zu F111 Teil 3 und Teil 4; zu allen anderen offenen
Fragen und Teilen der Gruppe enthält sie weiter nur den Satz "… is not fixed yet". In den Beispielen sind `p`, `q`, `r`,
`s`, `x`, `y` Platzhalter für Variablen, `f`, `g`, `close` Platzhalter für Funktionen, `c` und `d` für Parameter vom
Typ `bool` (eine Bedingung `c` ist also keine Bedingung mit festem Wert nach F95 Teil 2).

**F103 – Wert von `return y;` und ausstehende aufgeschobene Anweisungen.** (Spec 6.3; F102 Teil 1 A) F102 sagt, dass
die ausstehenden aufgeschobenen Anweisungen laufen, wenn `return` den Block verlässt. Offen ist, ob der Wert `y` von
`return y;` vorher oder nachher berechnet wird. Beispiel: `fn i32[] f() { i32[] p = new i32[4]; defer delete p; return p; }`
und `fn i64 main() { i64 code = 1; defer code = 5; return code; }`.
- A: Zuerst wird `y` berechnet, danach laufen die ausstehenden aufgeschobenen Anweisungen, danach kehrt die Funktion
  mit dem schon berechneten Wert zurück. `f` gibt einen Verweis auf das schon freigegebene Array zurück (jeder Zugriff
  darüber ist undefiniertes Verhalten, Spec 8.6), `main` endet mit dem Exit-Code 1. Eine aufgeschobene Anweisung kann
  den Rückgabewert und den Exit-Code also nicht ändern. **(Empfehlung; wie Zig, Swift und Go ohne benannte
  Rückgabewerte)**
- B: Zuerst laufen die ausstehenden aufgeschobenen Anweisungen, danach wird `y` berechnet. `f` gibt `null` zurück
  (`delete p` hat `p` auf `null` gesetzt), `main` endet mit dem Exit-Code 5.

**F104 – `goto` und `defer`.** (Spec 6.1, 6.3; F102 Teil 1 und 3 A) Die Antwort auf F102 nennt `goto` nicht; das ist
dort ausdrücklich festgehalten (Bedeutung von Teil 1 und 3).
- Teil 1 – Darf ein `goto` in einer aufgeschobenen Anweisung zu einem Label außerhalb von ihr springen
  (`defer { goto done; }` und weiter unten `done:`)?
  - A: Nein, Fehler, wie `return`, `break` und `continue` (F102 Teil 3 A). **(Empfehlung)**
  - B: Ja; die übrigen ausstehenden aufgeschobenen Anweisungen laufen dann nicht.
- Teil 2 – Darf ein `goto` von außen zu einem Label innerhalb einer aufgeschobenen Anweisung springen?
  - A: Nein, Fehler, wie ein Sprung in einen `with`- oder `synchronized`-Block (Spec 6.1). **(Empfehlung)**
  - B: Ja; die Anweisungen ab dem Label laufen dann sofort, nicht aufgeschoben.
- Teil 3 – Laufen die ausstehenden aufgeschobenen Anweisungen eines Blocks, wenn ein `goto` den Block verlässt
  (`{ defer f(); goto out; }` und danach `out:`)?
  - A: Ja, wie beim Verlassen mit `break`: Jeder verlassene Block führt seine aus, der innerste zuerst. **(Empfehlung;
    sonst wäre `goto` der einzige Weg, ein `defer` zu umgehen)**
  - B: Nein.
  - C: Ein `goto`, das einen Block mit ausstehenden aufgeschobenen Anweisungen verlässt, ist ein Fehler.
- Teil 4 – Was gilt für ein `goto`, das innerhalb eines Blocks über ein `defer` springt, vorwärts
  (`goto skip; defer f(); skip: g();`) oder rückwärts an eine Stelle vor dem `defer`, sodass es noch einmal ausgeführt
  wird (`again: defer f(); if (c) { goto again; }`)?
  - A: Erlaubt. Ein übersprungenes `defer` macht nichts ausstehend; ein `defer`, das zweimal ausgeführt wird, macht
    seine aufgeschobene Anweisung zweimal ausstehend, und beide laufen beim Verlassen des Blocks. **(Empfehlung;
    folgt der Regel "nur ein ausgeführtes `defer` macht etwas ausstehend" aus Spec 6.3)**
  - B: Ein `goto`, das über ein `defer` im selben Block springt (vorwärts oder rückwärts), ist ein Fehler, wie ein
    Sprung über eine Deklaration (Spec 6.1).

**F105 – Was ohne Block direkt hinter `defer` stehen darf.** (Spec 6.3; F102 Teil 2 A) F102 Teil 2 A erlaubt "genau eine
Anweisung oder einen Block", sagt aber nicht, ob jede Anweisung aus Spec 6 erlaubt ist (Bedeutung von Teil 2). Offen
sind: die Deklaration einer lokalen Variable oder Konstante (`defer i32 x = 1;`), eine Anweisung mit Label davor
(`defer done: f();`) und ein weiteres `defer` (`defer defer f();`). `goto` hinter `defer` gehört zu F104 Teil 1. Im
Block `defer { … }` ist jede Anweisung erlaubt.
- A: Alle drei sind ohne Block ein Fehler. Eine Deklaration wäre dort sinnlos (ihr Gültigkeitsbereich endet sofort),
  ein Label gehört nach F104 Teil 2 ohnehin nicht in eine aufgeschobene Anweisung, und `defer defer f();` schreibt man
  als `defer { defer f(); }`. **(Empfehlung)**
- B: Alle drei sind erlaubt; `defer defer f();` ist dasselbe wie `defer { defer f(); }`.

**F106 – `defer` in einem `synchronized`-Block.** (Spec 6.3, 14.3) Spec 14.3 gibt die Sperren auf jedem Weg aus dem
Block frei, Spec 6.3 führt beim Verlassen die ausstehenden aufgeschobenen Anweisungen aus. Welches zuerst?
Beispiel: `synchronized (x) { defer x = 0; … }`.
- A: Zuerst laufen die ausstehenden aufgeschobenen Anweisungen, danach werden die Sperren freigegeben. Die
  aufgeschobene Anweisung läuft also noch unter der Sperre. **(Empfehlung; sie steht im Block und sieht ihn wie jede
  andere Anweisung darin)**
- B: Zuerst werden die Sperren freigegeben, danach laufen die aufgeschobenen Anweisungen.

**F107 – Ausstehende aufgeschobene Anweisungen, wenn das Programm anders endet.** (Spec 6.3, 0.2, 5.3, 15; F102 Teil 3
A regelt nur den Laufzeitfehler)
- Teil 1 – Ein Programm ruft eine mit `import_from` gebundene Funktion auf, die den Prozess beendet (z.B. `ExitProcess`
  aus `kernel32.dll`). Laufen die ausstehenden aufgeschobenen Anweisungen?
  - A: Nein; die Spec sagt das ausdrücklich: Beendet eine Funktion den Prozess, endet das Programm sofort, ohne
    ausstehende aufgeschobene Anweisungen. **(Empfehlung; der Compiler kann nicht wissen, was eine DLL-Funktion tut)**
  - B: Das ist undefiniertes Verhalten.
- Teil 2 – `main` wird verlassen, während ein anderer Thread noch ausstehende aufgeschobene Anweisungen hat (z.B. weil
  er gerade in einem Block mit `defer` wartet). Laufen sie?
  - A: Nein; wenn `main` verlassen ist, endet das Programm, und die ausstehenden aufgeschobenen Anweisungen anderer
    Threads laufen nicht. **(Empfehlung)**
  - B: Erst wird auf alle Threads gewartet. (Das legt zugleich fest, ob das Programm auf andere Threads wartet; das
    gehört eigentlich zu Spec 14 und M11.)

**F108 – Deklaration von Arrays mit eigenem Speicher.** (Spec 8.1, 8.3, 5.1; F24 A, F25 A, F55, F56 A, F58 A)
- Teil 1 – Darf die Länge `N` in `T[N]` ein Ausdruck sein (`i32[MAX + 1] a;` mit einer globalen Konstante `MAX`), und
  welche Typen darf `N` haben? F24 A sagt "steht beim Kompilieren fest (Literal oder globale Konstante)", F58 A
  definiert später "steht beim Kompilieren fest" auch für Ausdrücke aus solchen Werten, aber nur für F44. Offen ist
  zugleich, ob ein Cast in einem solchen Ausdruck zählt (`i32[cast<i64>(MAX)] a;`, ebenso der Index
  `a[cast<i64>(3)]` für den Fehler aus Spec 8.4): F58 A sagt "ein Ausdruck nur aus solchen", Spec 5.1 erlaubt im
  Startwert einer globalen Konstante Casts.
  - A: Ja, jeder Wert, der nach F58 A beim Kompilieren feststeht, auch mit Casts zwischen Ganzzahltypen, mit einem
    beliebigen Ganzzahltyp; dieselbe Definition gilt in Spec 8.4. **(Empfehlung; eine Definition für denselben
    Ausdruck, passend zu den globalen Konstanten)**
  - B: wie A, aber ohne Casts.
  - C: Nein, nur ein Ganzzahl-Literal oder eine globale Konstante (beliebiger Ganzzahltyp); in Spec 8.4 ohne Casts.
- Teil 2 – Leere Array-Literale: `i32[] a = {};`, `u8[] b = u8"";` (auch ein `u8`-Textblock mit leerem Wert),
  `new i32[] {}`, `new u8""` und `new` vor einem `u8`-Textblock mit leerem Wert. Ein `u8`-Textblock mit leerem Wert
  zählt in jeder Option wie `u8""`. F24 A verlangt für `T[N]` eine
  Länge von mindestens 1, F26 A erlaubt `new T[0]`.
  - A: Als Startwert-Literal eines Arrays mit eigenem Speicher ein Fehler (Länge mindestens 1, wie bei `T[N]`); nach
    `new` erlaubt (leeres Heap-Array, wie `new T[0]`). **(Empfehlung)**
  - B: Überall erlaubt; ein Array mit eigenem Speicher kann dann die Länge 0 haben.
  - C: Überall ein Fehler.
- Teil 3 – Darf eine **lokale Konstante** ein Array mit eigenem Speicher sein (`const i32[] L = {1, 2};` in einem
  Rumpf)? F24 A zählt nur lokale Variable, Instanzfeld, `static`-Feld und globale Konstante auf.
  - A: Ja; ihre Elemente sind wie bei jeder Konstante unveränderlich. **(Empfehlung)**
  - B: Nein, Fehler.
- Teil 4 – Darf der Startwert einer **globalen Konstante** ein Muster sein (`const i32[40] SQ = {$0 - $39 = $ * $};`)?
  Spec 5.1 erlaubt im Startwert einer globalen Konstante nur Literale, globale Konstanten, Casts, Klammern und
  Operatoren; `$` gehört nicht dazu.
  - A: Ja, wenn jeder Ausdruck des Musters nur aus diesen und `$` besteht; der Compiler berechnet die Werte beim
    Kompilieren. **(Empfehlung)**
  - B: Nein, Fehler.
- Teil 5 – Darf eine Deklaration mit `T[N]` einen Startwert haben, der kein Startwert-Literal ist
  (`i32[3] d = r;` mit `i32[] r`, oder `i32[3] e = new i32[3];`)?
  - A: Nein, Fehler. **(Empfehlung; ein Array mit eigenem Speicher steht nach F25 A nie links von `=`, und eine Kopie
    der Elemente gibt es sonst nirgends)**
  - B: Ja; die Elemente werden kopiert. Ist das Array rechts kürzer oder länger, ist das undefiniertes Verhalten.
- Teil 6 – Wo darf `T[N]` außer in der Deklaration eines Arrays mit eigenem Speicher stehen? F24 A verbietet es als Typ
  eines Parameters, als Rückgabetyp und als Typargument. Offen sind der Elementtyp (`i32[3][2] m;`), ein Zeigertyp
  (`@(i32[3]) p;`) und der Typ eines Casts.
  - A: Nirgends sonst; jede andere Stelle ist ein Fehler. **(Empfehlung)**
  - B: Als Elementtyp erlaubt (ein Array aus Arrays mit eigenem Speicher, z.B. eine Matrix), sonst ein Fehler.

**F109 – Verweise auf Arrays mit eigenem Speicher.** (Spec 8.1, 9.1, 13.1; F24 A, F25 A)
- Teil 1 – `&s` und ein Referenzparameter für ein Array `s` mit eigenem Speicher. Spec 9.1 erlaubt `&` auf jede
  Variable; `valid/pointers.ipp` (`pointerToArray`) schreibt `@(i32[]) toArray = &numbers;` mit einem Array
  `numbers` mit eigenem Speicher. Ein `@(i32[])` zeigt sonst auf eine Variable, die einen Verweis hält; `numbers` hält
  aber keinen Verweis. Ebenso könnte eine Funktion mit Referenzparameter `&i32[] a` mit `a = new i32[2];` dem Array
  mit eigenem Speicher etwas zuweisen, was F25 A verbietet.
  - A: Beides ist ein Fehler. Man schreibt `i32[] r = s;` und dann `&r` bzw. `r` als Argument. **(Empfehlung)**
  - B: `&s` ist erlaubt und zeigt auf eine unsichtbare Variable, die einen Verweis auf `s` hält und nicht verändert
    werden darf; als Argument für `&T[]` ist `s` ein Fehler.
- Teil 2 – F25 A: "Benutzt man ihn [den Verweis], nachdem der Speicher nicht mehr besteht, ist das undefiniertes
  Verhalten." Gilt das auch für das Kopieren und Vergleichen des Verweises (`i32[] y = r;`, `r == null`)?
  - A: Nein; undefiniert ist nur ein Zugriff (Spec 8.7), wie nach `delete` (F22 A). **(Empfehlung)**
  - B: Ja, jede Benutzung.
- Teil 3 – Schreiben in ein konstantes Array mit eigenem Speicher auf einem Umweg
  (`const i32[] PRIMES = {2, 3};`): über einen Verweis (`i32[] r = PRIMES; r[0] = 1;`), über einen Zeiger auf ein
  Element (`@i32 p = &(PRIMES[0]); @p = 1;`) und über einen Referenzparameter (`fn set(&i32 v) { v = 1; }` mit dem
  Argument `PRIMES[0]`). F24 A: "Bei const sind auch die Elemente unveränderlich." Spec 9.1 erlaubt `&` auf jedes
  Array-Element, Spec 13.1 ein Array-Element als Argument für einen Referenzparameter.
  - A: Alle drei Umwege sind bereits beim Herausgeben ein Fehler: `i32[] r = PRIMES;` (auch als Argument),
    `&(PRIMES[0])` und `PRIMES[0]` als Argument für einen Referenzparameter. **(Empfehlung; der Compiler kann es dann
    vollständig prüfen, wie F100 Teil 2 A für Konstanten)**
  - B: Erlaubt; das Schreiben über den Umweg ist undefiniertes Verhalten.
- Teil 4 – Die Warnung aus F25 A ("`i32[] r = s; return r;`") – gilt sie auch, wenn `r` zwischen der Kopie und dem
  `return` einen anderen Wert bekommt (`i32[] r = s; if (c) { r = new i32[3]; } return r;`)?
  - A: Gewarnt wird, wenn `r` auf **mindestens einem** Weg von der Kopie bis zum `return` keinen anderen Wert bekommt.
    Im Beispiel also mit Warnung. **(Empfehlung)**
  - B: Gewarnt wird nur, wenn `r` auf **keinem** Weg einen anderen Wert bekommt.

**F110 – Bekannte Länge bei einem Feld, das ein Array mit eigenem Speicher ist.** (Spec 8.4; F44, F58 A) F44
(Bedeutung) und F58 A sagen: Die Länge ist bekannt "bei einem Array mit eigenem Speicher". F58 A sagt dazu als
Beispiel: "`this.buf[5]` (Feld) wird nie geprüft." Ist `buf` ein Feld `i32[3] buf;` mit eigenem Speicher, widersprechen
sich die beiden Sätze; ist `buf` ein Feld mit Verweis (`i32[] buf;`), nicht. Gemeint ist die Frage, ob `this.buf[5]`
mit `i32[3] buf;` ein Fehler ist.
- A: Ja. Auch bei einem Feld mit eigenem Speicher ist die Länge bekannt; das Beispiel aus F58 A meint ein Feld mit
  Verweis. **(Empfehlung; die Länge steht im Typ des Felds)**
- B: Nein. Felder werden nie geprüft, auch Instanz- und `static`-Felder mit eigenem Speicher; bekannt ist die Länge
  dann nur bei lokalen Variablen und globalen Konstanten mit eigenem Speicher und im Fall `new` aus F58 A.
- C: Nein bei Instanzfeldern, ja bei `static`-Feldern und globalen Konstanten.

**F111 – Was als Zugriff und als Benutzung zählt.** (Spec 8.4, 8.5, 8.6, 8.7; F22 A, F47 A mit Zusatz)
- Teil 1 – Ist `a.length` ein Zugriff? F47 (Bedeutung) zählt als Zugriff "Feld, Methode, Index, `->`, Dereferenz mit
  `@` oder Aufruf über `@fn`", F22 A "Feld, Methode, Index, `delete`"; `.length` steht in keiner Liste. Davon hängt ab,
  ob `i32[] q; i64 n = q.length;` ein Fehler ist, ob `a.length` bei `a == null` undefiniertes Verhalten ist und ob
  `y.length` nach `delete x;` (mit `y` als Kopie von `x`) undefiniertes Verhalten ist.
  - A: Ja, `.length` ist in allen drei Fällen ein Zugriff. **(Empfehlung; das Programm liest dabei aus dem Array)**
  - B: Nein; `a.length` bei `a == null` ist 0.
- Teil 2 – Die Warnung aus F22 A gilt, wenn `y` nach `delete x;` "benutzt" wird. Zählt jede Benutzung (auch
  `y == null` oder `i32[] z = y;`) oder nur Feld, Methode, Index und `delete` über `y`?
  - A: Nur Feld, Methode, Index und `delete` über `y` (dieselbe Liste wie für das undefinierte Verhalten in F22 A),
    nach Teil 1 auch `.length`. **(Empfehlung; Vergleichen und Kopieren sind nach F22 A erlaubt)**
  - B: Jede Benutzung.
- Teil 3 – Lesarten von "danach" und "dazwischen" in der Warnung aus F22 A ("aus `x` kopiert …, danach `delete x;`
  steht und `y` ohne Zuweisung dazwischen benutzt wird"). Als dieser Teil gestellt wurde, legte Spec 8.6 genau zwei
  Ergebnisse fest, in denen jede Lesart dasselbe ergab: (1) Warnung im geradlinigen Fall – Kopie (Deklaration von `y`
  mit dem Startwert `x` oder `y = x;`), genau ein `delete x;` und Benutzung stehen in dieser Reihenfolge direkt im
  selben Block; keine Anweisung dazwischen ist `if`, `while`, `for`, `return`, `break`, `continue`, `goto`, eine
  Anweisung mit Label, ein Block, ein `with`-Block, ein `synchronized`-Block oder `defer`; keine weist `x` oder `y`
  etwas zu, und außer dem einen `delete x;` ist keine ein `delete x;`; die Benutzung ist Feld, Methode, Index oder
  `delete` über `y`. (2) Keine Warnung, wenn Kopie, `delete x;` und Benutzung weder im Quelltext noch auf einem Weg in
  dieser Reihenfolge stehen. Alles andere war offen und gehörte zu genau einem der Teile 3 und 4: zu Teil 4, wenn
  zwischen einer Kopie und einem späteren `delete x;` (im Quelltext oder auf einem Weg) eine Zuweisung `x = …;` steht;
  sonst zu Teil 3. Ein `delete x;` zählt dabei **nicht** als Zuweisung an `x`; mehrere `delete x;` gehören also zu
  Teil 3. Was als Benutzung zählt, fragt Teil 2; die Beispiele benutzen `y[0]`, das in jeder Option von Teil 2 zählt.
  (Seit der Antwort vom 09.11.2026 enthält Spec 8.6 die Regel aus Teil 3 (a) A, (b) i und Teil 4 A, siehe die
  Folgerung nach der Antwort.) Beispiele für Teil 3 (`r` ist eine Variable vom Typ `i32[]`):
  (e1) `i32[] y; if (c) { y = q; } else { delete q; } i32 v = y[0];`,
  (e2) `i32[] y = q; if (c) { delete q; } i32 v = y[0];`,
  (e3) `i32[] y = q; delete q; if (c) { y = r; } i32 v = y[0];`,
  (e4) `i32[] y = q; y = r; delete q; i32 v = y[0];`,
  (e5) `i32[] y = q; if (c) { delete q; } else { delete q; } i32 v = y[0];`,
  (e6) `i32[] y; if (c) { y = q; } else { y = q; } delete q; i32 v = y[0];`,
  (e7) `i32[] y = q; delete q; q = new i32[2]; i32 v = y[0];`,
  (e8) `i32[] y = q; delete q; delete q; i32 v = y[0];`,
  (e9) `i32[] y; if (c) { y = q; delete q; y = r; } else { y = q; delete q; } i32 v = y[0];`.
  - (a) "Danach" – welche Reihenfolge zählt?
    - A: Gewarnt wird, wenn es **mindestens einen** Weg zur Benutzung gibt, auf dem eine Kopie, danach ein
      `delete x;`, danach die Benutzung liegen, ohne Zuweisung an `y` dazwischen (auf diesem Weg). Mit (b) i:
      (e1) nein, (e2) ja, (e3) ja, (e4) nein, (e5) ja, (e6) ja, (e7) ja, (e8) ja, (e9) ja. **(Empfehlung; wie die
      Wege in F47)**
    - B: Gewarnt wird nur, wenn das auf **jedem** Weg zur Benutzung gilt. Mit (b) i: (e1) nein, (e2) nein, (e3) nein,
      (e4) nein, (e5) ja, (e6) ja, (e7) ja, (e8) ja, (e9) nein.
    - C: Es zählt die Reihenfolge im Quelltext: Gewarnt wird, wenn im Quelltext eine Kopie, danach ein `delete x;`,
      danach die Benutzung stehen und dazwischen im Quelltext keine Zuweisung an `y` steht außer einer Kopie aus `x`.
      Mit (b) i: (e1) ja, (e2) ja, (e3) nein, (e4) nein, (e5) ja, (e6) ja, (e7) ja, (e8) ja, (e9) ja (mit der Kopie
      und dem `delete q;` des `else`-Zweigs).
  - (b) "Dazwischen" – zwischen welchen Stellen darf keine Zuweisung an `y` stehen?
    - i: zwischen der Kopie und der Benutzung. **(Empfehlung; nach einer Zuweisung zwischen Kopie und `delete x;` ist
      `y` keine Kopie mehr)**
    - ii: zwischen `delete x;` und der Benutzung. Unter den Beispielen ändert sich nur (e4): Warnung in jeder Option
      von (a).
- Teil 4 – Die Warnung aus F22 A in jedem Fall, in dem zwischen einer Kopie und einem späteren `delete x;` eine
  Zuweisung `x = …;` steht, im Quelltext oder auf einem Weg (ein `delete x;` zählt hier nicht als Zuweisung). Was
  "zwischen" für eine Option unten heißt, richtet sich nach der Option, die für Teil 3 (a) gilt: bei A und B auf dem
  jeweils betrachteten Weg, bei C in der Reihenfolge im Quelltext. F22 A sagt wörtlich "aus `x` kopiert …, danach
  `delete x;` …, `y` … benutzt" und nennt Zuweisungen an `x` nicht. Beispiele: (f1) `i32[] y = q; q = new i32[2];
  delete q; i32 v = y[0];` (`y` zeigt nicht auf das, was `delete q;` freigibt), (f2) `i32[] y = q; q = y; delete q;
  i32 v = y[0];` (`y` zeigt auf das freigegebene Array), (f3) `i32[] y = q; delete q; q = r; delete q;
  i32 v = y[0];` (das erste `delete q;` hat keine Zuweisung `q = …;` vor sich).
  - A: Eine Kopie zählt zusammen mit einem `delete x;` nicht, wenn zwischen beiden eine Zuweisung `x = …;` steht;
    gewarnt wird, wenn ein anderes Paar aus einer Kopie und einem `delete x;`, zwischen denen kein `x = …;` steht, die
    Bedingung nach Teil 3 erfüllt. (f1) und
    (f2): keine Warnung; (f3): Warnung (Kopie und erstes `delete q;`). **(Empfehlung; die Warnung soll den Verweis auf
    das freigegebene Objekt treffen, und ob `x` nach der Zuweisung wieder auf dasselbe zeigt, kann der Compiler im
    Allgemeinen nicht wissen)**
  - B: Die Zuweisung an `x` ändert nichts; gewarnt wird wie in Teil 3, wörtlich nach F22 A. (f1), (f2) und (f3):
    Warnung.

- Teil 5 – Was zählt in der Warnung aus F22 A (mit den Antworten zu Teil 3 und 4) als Zuweisung an `y` zwischen Kopie
  und Benutzung und als Zuweisung an `x` zwischen Kopie und `delete x;`? Festgelegt ist: eine Anweisung `y = …;` bzw.
  `x = …;` zählt (Teil 3 (a) A, Teil 4 A); ein `delete x;` zählt nicht als Zuweisung an `x` (Teil 4). "Zwischen" heißt
  auf dem betrachteten Weg (Teil 3 (a) A). Offen ist, ob eine Variable `v` (`y` oder `x`) auch auf einem der folgenden
  Wege einen Wert bekommt, der genauso zählt:
  - (w1) `v` ist das Argument für einen Referenzparameter (`g(ref v)`);
  - (w2) eine Zuweisung über einen Zeiger vom Typ `@T`, wobei `T` der Typ von `v` ist: `@e = …;` oder `e[i] = …;` (`e`
    ein Ausdruck vom Typ `@T`, `i` ein Ausdruck eines Ganzzahltyps), und zwar nur, wenn `&v` irgendwo in der Funktion
    steht (im Quelltext vor oder nach der Zuweisung, gleich ob auf dem Weg oder nicht) oder `v` ein Referenzparameter
    ist; welcher Zeiger es ist, spielt keine Rolle;
  - (w3) `delete y;` (nur für `y`; `delete y;` setzt `y` auf `null`, Spec 8.6);
  - (w4) die Deklaration von `v`, auch wenn sie selbst eine Kopie ist (sie liegt nur dann zwischen den beiden Stellen,
    wenn sie erneut läuft, z.B. in einer Schleife);
  - (w5) ein Aufruf, auch in einem Ausdruck, wenn `v` ein Referenzparameter ist (die aufgerufene Funktion kann die
    Variable ändern, auf die `v` verweist), und ein Aufruf zwischen Kopie und `delete x;`, wenn `x` ein Feld oder ein
    Array-Element ist (nur von Bedeutung, wenn die Warnung nach Teil 6 für ein solches `x` gilt);
  - (w6) ein Aufruf, auch in einem Ausdruck, wenn `&v` irgendwo in der Funktion steht (die aufgerufene Funktion kann
    über einen Zeiger zuweisen, den `&v` geliefert hat);
  - (w7) eine Zuweisung durch einen anderen Thread, wenn `v` nach Spec 8.8 *exposed* ist (ein Referenzparameter, `&v`
    irgendwo in der Funktion, irgendwo Argument für einen Referenzparameter oder an einen `with`-Block übergeben); sie
    kann zu jeder Zeit kommen und zählt deshalb in B und C als Zuweisung zwischen Kopie und Benutzung bzw. zwischen
    Kopie und `delete x;` auf jedem Weg.

  (w1), (w2) und (w5) bis (w7) betreffen nur exposed Variablen; Spec 8.6 nennt jeden Fall mit einer solchen Variable
  "not fixed yet". Ob ein `delete`, eine Kopie oder eine Benutzung in einer aufgerufenen Funktion zählt, fragt F116
  Teil 2; ob `z = r;` in `with n(y as z) { … }` eine Anweisung `y = …;` ist, fragt Teil 6. Beispiele (`q`, `r`
  Variablen vom Typ `i32[]`; `g` eine Funktion `fn g(&i32[] a) { a = new i32[2]; }`; `set` eine Funktion
  `fn set(@(i32[]) a) { @a = new i32[2]; }`; `reset` eine Funktion ohne Parameter; das Argument für einen
  Referenzparameter schreibt Spec 13.1 nach F6 A mit `ref`, das trägt Aufgabe M0.11 ein):
  (g1) `i32[] y = q; delete q; g(ref y); i32 v = y[0];` (w1 an `y`),
  (g2) `i32[] y; @(i32[]) p = &y; y = q; delete q; @p = r; i32 v = y[0];` (w2 an `y`),
  (g3) `i32[] y = q; delete y; delete q; i32 v = y[0];` (w3),
  (g4) `while (c) { i32[] y = r; i32 v = y[0]; y = q; delete q; }` (w4 an `y`: auf dem Weg über zwei Durchläufe liegen
  die Kopie `y = q;`, `delete q;`, die Deklaration `i32[] y = r;` und die Benutzung),
  (g5) `i32[] y; while (c) { i32[] q = new i32[2]; if (d) { y = q; } else { delete q; i32 v = y[0]; } }` (w4 an `x`:
  zwischen der Kopie in einem Durchlauf und `delete q;` in einem späteren läuft `i32[] q = new i32[2];`; `y` zeigt dann
  nicht auf das freigegebene Array),
  (g6) `i32[] y = q; g(ref q); delete q; i32 v = y[0];` (w1 an `x`),
  (g7) `@(i32[]) p = &q; i32[] y = q; @p = new i32[2]; delete q; i32 v = y[0];` (w2 an `x`),
  (g8) `fn h(&i32[] y, i32[] q) { y = q; delete q; reset(); i32 v = y[0]; }` (w5 an `y`),
  (z1) `i32[] y = q; delete q; set(&y); i32 v = y[0];` (w6 an `y`),
  (z2) `i32[] y = q; set(&q); delete q; i32 v = y[0];` (w6 an `x`; `y` zeigt nicht auf das freigegebene Array),
  (z3) `fn h2(&i32[] y, i32[] q) { y = q; delete q; i32 v = y[0]; }` (w7 an `y`: `y` ist ein Referenzparameter, ein
  anderer Thread könnte der Variable des Aufrufers zuweisen).
  - A: Nur eine Anweisung `y = …;` bzw. `x = …;` zählt. (g1) bis (g8), (z1) bis (z3): Warnung. **(Empfehlung; syntaktisch und
    einfach zu prüfen, wie die Grenze `x = …;` in Teil 4; nach (g3) ist der Zugriff über `y` ohnehin undefiniert oder
    ein Fehler nach F47)**
  - B: Zusätzlich zählen (w1) bis (w7), jeweils auf dem betrachteten Weg zwischen Kopie und Benutzung (für `y`) bzw.
    zwischen Kopie und `delete x;` (für `x`). (g1) bis (g8), (z1) bis (z3): keine Warnung.
  - C: Wie B, aber (w3) zählt nicht. (g3): Warnung; (g1), (g2), (g4) bis (g8), (z1) bis (z3): keine Warnung.

- Teil 6 – (nach der Antwort vom 09.11.2026 ergänzt) Wann betreffen zwei Ausdrücke dasselbe `x`, und wann meinen
  zwei Namen dasselbe `y`? F22 A sagt "`y` aus `x` kopiert …, danach `delete x;`". Offen ist das in zwei Fällen,
  die Spec 8.6 als "not fixed yet" nennt, und eindeutig in jedem Fall, der unter keinen der beiden fällt (dann ist
  jedes `x`, aus dem `y` kopiert wird, eine lokale Variable oder ein Parameter, und jeder Name bezieht sich auf
  dieselbe Deklaration, Spec 5.1): (1) `y` bekommt auf einem Weg zur
  Benutzung den Wert eines Felds oder eines Array-Elements als Startwert oder mit `y = …;` (der Operand von `delete`
  darf beides sein, Spec 8.6); (2) auf einem Weg zur Benutzung liegt ein `with`-Block, dem `y` übergeben wird oder eine
  Variable, deren Wert `y` auf diesem Weg bekommt (Spec 11.2), mit oder ohne `as`. Beispiele (`a` vom Typ `i32[][]`,
  `i`, `j` vom Typ `i64`; `n` ein Objekt; `buf` ein Feld vom Typ `i32[]` der Klasse, in deren Methode der Code steht;
  `r` eine Variable vom Typ `i32[]`):
  (k1) `i32[] y = a[i]; i = j; delete a[i]; i32 v = y[0];` (nach `i = j;` gibt `delete a[i];` das Element mit dem neuen
  Index frei; `y` zeigt nur dann darauf, wenn beide Elemente dasselbe Array enthalten),
  (k2) `i32[] y = buf; delete this.buf; i32 v = y[0];`,
  (k3) `i32[] y = buf; delete buf; i32 v = y[0];`,
  (k4) `i32[] y = q; with n(q as w) { delete w; } i32 v = y[0];`,
  (k5) `i32[] y = q; delete q; with n(y as z) { z = r; } i32 v = y[0];`,
  (k6) `i32[] y = q; delete q; with n(y) { i32 v = y[0]; }`,
  (k7) `i32[] y = q; delete q; with n(y as z) { i32 v = z[0]; }`,
  (k8) `i32[] y = this.buf; if (c) { y = q; } delete q; i32 v = y[0];` (Fall (1), obwohl der Warnweg über `c` nur die
  lokale Kopie `y = q;` benutzt).
  - A: Gleicher Text: Zwei Ausdrücke betreffen dasselbe `x` bzw. `y`, wenn sie aus denselben Tokens bestehen und
    sich jeder Name darin auf dieselbe Variable, denselben Parameter oder dasselbe Feld bezieht; ein Name, der einem
    `with`-Block ohne `as` übergeben wird, bezieht sich im Block auf die übergebene Variable (Spec 11.2), ein Name
    nach `as` ist ein anderer Text. Was zwischen den beiden Stellen anderen Variablen zugewiesen wird (`i = j;` in
    (k1)), ändert nichts. (k1): Warnung; (k2): keine Warnung; (k3): Warnung; (k4): keine Warnung; (k5): Warnung
    (`z = r;` ist kein `y = …;`); (k6): Warnung; (k7): keine Warnung; (k8): Warnung. **(Empfehlung; syntaktisch und einfach zu
    prüfen, wie Teil 5 A)**
  - B: Gleiche Stelle: Zwei Ausdrücke betreffen dasselbe, wenn sie
    - Namen derselben Variable oder desselben Parameters sind; dazu zählt auch ein Name, unter dem eine Variable einem
      `with`-Block übergeben wird, mit oder ohne `as`, zusammen mit dieser Variable;
    - Feldzugriffe auf dasselbe Feld sind, deren Objekte nach diesen Regeln dasselbe betreffen: `f` allein (in einer
      Methode) und `this.f` betreffen dasselbe Feld; bei `e.f` und `e2.f` bekommt außerdem keine Variable in `e` und
      `e2` auf dem betrachteten Weg zwischen beiden Stellen mit einer Anweisung `v = …;` einen Wert;
    - Array-Elemente `e[i]` und `e2[i2]` sind, bei denen `e` und `e2` nach diesen Regeln dasselbe betreffen, `i` und
      `i2` aus denselben Tokens bestehen und keine Variable in `e`, `e2`, `i` und `i2` auf dem betrachteten Weg zwischen
      beiden Stellen mit einer Anweisung `v = …;` einen Wert bekommt.

    Alle anderen Ausdrücke betreffen Verschiedenes. (k1): keine Warnung; (k2) bis (k4): Warnung; (k5): keine Warnung
    (`z = r;` zählt als `y = …;`); (k6), (k7), (k8): Warnung.
  - C: In den Fällen (1) und (2) gibt es an der Benutzung keine Warnung; in jedem anderen Fall gilt Spec 8.6
    unverändert. (k1) bis (k8): keine Warnung.

**Antwort (09.11.2026):** Teil 3 (a): A. Teil 3 (b): i. Teil 4: A. Die Teile 1, 2 und 5 sind offen.

Folgerung aus Teil 3 (a) A, Teil 3 (b) i und Teil 4 A (vom Bauenden, nicht vom Besitzer bestätigt): Gewarnt wird,
wenn es mindestens einen Weg zur Benutzung gibt, auf dem eine Kopie, danach ein `delete x;`, danach die Benutzung
liegen, ohne Zuweisung an `y` zwischen Kopie und Benutzung; eine Kopie zählt zusammen mit einem `delete x;` nicht,
wenn zwischen beiden eine Zuweisung `x = …;` steht. Gibt es keinen solchen Weg, wird nach F22 A ("genau dann") nicht
gewarnt. Offen bleiben, was als Benutzung zählt (Teil 1 und 2), was außer `y = …;` und `x = …;` als Zuweisung zählt
(Teil 5), wann zwei Ausdrücke dasselbe `x` oder `y` betreffen (Teil 6, nach der Antwort ergänzt), welche Wege bei
einer Bedingung zählen, die Wege einschränken kann (F95 Teil 2), und was eine aufgerufene Funktion oder ein anderer
Thread bei einer exposed Variable bewirkt (Teil 5, F116 Teil 2). Spec 8.6 legt die Warnung deshalb nur für die Fälle fest, die
keiner dieser offenen Punkte berührt, und nennt die anderen "not fixed yet". Ergebnisse der Beispiele, in jeder
Option dieser offenen Punkte gleich: (e1) nein, (e2) ja, (e3) ja, (e4) nein, (e5) ja, (e6) ja, (e7) ja, (e8) ja,
(e9) ja; (f1) nein, (f2) nein, (f3) ja.

**F112 – Einzelheiten zu `str`.** (Spec 8.5; Entwurf 4.1, Zeile `str`; F27 A)
- Teil 1 – Welchen Typ darf `i` in `s[i]` haben? K3 A (jeder Ganzzahltyp) spricht nur von Arrays.
  - A: jeden Ganzzahltyp, wie bei Arrays (K3 A). **(Empfehlung)**
  - B: nur `i64`, passend zu `s.length`.
- Teil 2 – F27 A: "Gleiche Literale liegen im ganzen Programm nur einmal im Speicher." Zählen Literale als gleich, die
  verschieden geschrieben sind, aber denselben Wert haben (`"ab"`, `"a\u0062"`, ein Textblock mit dem Wert `ab`)?
  - A: Ja; gleich heißt: dieselbe Folge von UTF-16-Einheiten. **(Empfehlung; der Wert ist, was im Programm liegt)**
  - B: Nein; nur gleich geschriebene Literale haben sicher dieselbe Adresse, bei anderen *is unspecified*.

**F113 – Zeiger außerhalb ihres Ziels und die Zeiger-Warnungen.** (Spec 9.2, 9.4; F44, F47 A) Spec 9.2 sagte "As in C"
ohne die Regeln auszuschreiben; Spec 9.4 nannte Warnungen, ohne zu sagen, wann der Compiler einen Zeiger als
"`null` auf manchen Wegen", als Zeiger "auf eine einzelne Variable" oder "in ein Array bekannter Länge" erkennt.
- Teil 1 – Was gilt, wenn `p + n` einen Zeiger aus seinem Array oder seiner Variable hinausbewegt, wenn über einen
  solchen Zeiger gelesen oder geschrieben wird, und was ergeben `p - q`, `<`, `<=`, `>`, `>=` bei zwei Zeigern, die nicht
  in dasselbe Array zeigen?
  - A: Wie in C: Ein Zeiger darf auf jedes Element und auf die Stelle direkt hinter dem letzten Element zeigen; jede
    andere Bewegung ist undefiniertes Verhalten, ebenso Lesen oder Schreiben über die Stelle hinter dem letzten Element
    und `p - q`, `<`, `<=`, `>`, `>=` bei Zeigern in verschiedene Arrays. Ein Zeiger auf eine einzelne Variable zählt
    wie ein Array mit einem Element. **(Empfehlung)**
  - B: Die Bewegung selbst ist immer erlaubt; undefiniert ist nur Lesen und Schreiben außerhalb. `p - q` und `<` bei
    verschiedenen Arrays vergleichen die Adressen.
- Teil 2 – Wann zählt ein Zeiger für die Warnungen 3 bis 5 aus Spec 9.4 als Zeiger auf eine einzelne Variable, auf ein
  bestimmtes Element eines Arrays oder auf eine lokale Variable, und gilt Warnung 5 auch für `@i32 p = &local; return p;`?
  - A: Nur bei einer lokalen Variable, der in derselben Funktion `&x` bzw. `&(a[k])` (mit `k` beim Kompilieren
    fest, Spec 8.4) zugewiesen wurde und die auf keinem Weg bis zur Stelle einen anderen Wert bekommt, wie bei der
    bekannten Länge in F58 A; Warnung 5 gilt für `return &x;` und für das `return` einer solchen Variable.
    **(Empfehlung)**
  - B: Nur, wenn `&x` bzw. `&(a[k])` direkt im Ausdruck steht (`(&x)[1]`, `return &x;`).
- Teil 3 – Die Warnung "möglicherweise `null`" (Spec 9.4, Warnung 2). Festgelegt ist sie für einen Zugriff über eine
  lokale Zeigervariable, die auf manchen, aber nicht allen Wegen nach F47 `null` ist, ohne Vergleich mit `null` davor
  (weder im Quelltext noch auf einem Weg von der Deklaration zum Zugriff), außer in den Fällen, die Spec 8.8 offen
  lässt (F95 Teil 2, F116 Teil 1); im Block von `if (p != null) { … }` gibt es keine Warnung. (Bis zur Fix-Runde 8 von Aufgabe M0.7 nannte Spec 9.4 "no comparison … stands before the access" als
  Bedingung der Warnung und zugleich (d) offen; die Bedingung legte (d) schon fest. Jetzt nennt Spec 9.4 jeden Zugriff,
  vor dem ein Vergleich steht und der nicht im Block von `if (p != null)` liegt, "not fixed yet".) Die alte Spec 9.4 sagte "a pointer is used that is
  `null`, or may be `null` on some path". Offen sind vier Punkte:
  - (a) Warnen auch andere Benutzungen als ein Zugriff, z.B. Kopieren (`@i32 q = p;`) oder Übergeben als Argument
    (`g(p)`), und zwar bei einer Variable, die auf manchen **oder auf jedem** Weg `null` ist (bei jedem Weg ist nach
    F47 nur der Zugriff ein Fehler)?
    - A: Nein, nur Zugriffe. **(Empfehlung; Kopieren und Übergeben von `null` sind erlaubt und oft gewollt)**
    - B: Ja, jede Benutzung außer dem Vergleich mit `null`.
  - (b) Gilt die Warnung auch für Parameter und Felder?
    - A: Nein, nur für lokale Variablen, wie der Fehler aus F47. **(Empfehlung)**
    - B: Ja; ein Parameter oder Feld zählt als "auf manchen Wegen `null`", solange es nicht geprüft ist.
  - (c) Macht ein anderer Wert als die aus F47 (z.B. das Ergebnis eines Aufrufs, `@i32 q = f();`) eine Variable
    "auf einem Weg `null`"?
    - A: Nein, nur die Fälle aus F47. **(Empfehlung)**
    - B: Ja, jeder Wert, der nicht sicher von `&` stammt.
  - (d) Welche Prüfungen außer dem Block von `if (p != null)` heben die Warnung auf, z.B. der rechte Operand von
    `p != null && @p > 0`, der Block von `if (p != null && c)` oder alles nach `if (p == null) { return; }`? Das
    betrifft jeden Zugriff, vor dem ein Vergleich der Variable mit `null` steht (im Quelltext oder auf einem Weg) und
    der nicht im Block von `if (p != null)` liegt. Ein Vergleich, der keine der in einer Option genannten Prüfungen ist
    (z.B. `bool b = p == null;` oder `if (p == null) { g(); }` mit einem `g`, das zurückkehrt), hebt die Warnung in
    keiner Option auf.
    - A: Zusätzlich der rechte Operand von `p != null && …`, der Block eines `if`, dessen Bedingung mit
      `p != null &&` beginnt, und alles nach einem `if (p == null) { … }`, dessen Block den umgebenden Block auf jedem
      Weg verlässt. **(Empfehlung)**
    - B: Nur der Block von `if (p != null) { … }`.

**F114 – Zugriff im Block einer Prüfung auf `null`, wenn die Variable auf jedem Weg `null` ist.** (Spec 8.7, 9.3; F47 A
mit Zusatz) F47 macht einen Zugriff zum Fehler, wenn die lokale Variable auf **jedem** Weg von der Deklaration bis zum
Zugriff `null` ist. Ob ein Weg durch eine Prüfung wie `if (p != null)` zählt, sagt F47 nicht. Beispiel:
`@i32 p = null; if (p != null) { @p = 1; }` – der Block läuft nie, `p` ist auf dem einzigen Weg dorthin `null`.
- A: Kein Fehler: Ein Zugriff im Block eines `if`, dessen Bedingung `p != null` ist (bzw. eine Prüfung, die nach F113
  Teil 3 (d) die Warnung aufhebt), zählt nicht für den Fehler. **(Empfehlung; eine Prüfung soll nie zu einem Fehler
  führen, und ohne Wertanalyse der Bedingung bleibt die Regel einfach)**
- B: Fehler: Die Wege werden ohne Rücksicht auf die Bedingung gezählt; der Programmierer entfernt den toten Block.
- C: Kein Fehler und keine Warnung, aber eine eigene Warnung "Block wird nie ausgeführt".

**F115 – Bekannte Länge, wenn nicht jeder Weg durch dieselbe Zuweisung `new T[N]` geht.** (Spec 8.4; F44, F58 A)
F58 A: Die Länge ist bekannt bei einer lokalen Variable, "der `new T[N]` zugewiesen wurde und die auf keinem Weg
zwischen dieser Zuweisung und dem Zugriff neu zugewiesen wird". Geht nicht jeder Weg zum Zugriff durch dieselbe
Zuweisung – weil verschiedene Wege verschiedene `new T[N]` zuweisen oder weil ein Weg gar keine Zuweisung `new T[N]`
enthält –, gibt es mehrere Lesarten. Beispiele:
(1) `i32[] r = new i32[10]; if (c) { r = new i32[3]; } r[5] = 1;`,
(2) `i32[] r; if (c) { r = new i32[3]; } else { r = new i32[5]; } r[4] = 1;`,
(3) `i32[] r; if (c) { r = new i32[3]; } r[5] = 1;` (ebenso mit `i32[] r = null;`),
(4) `i32[] r = new i32[3]; if (c) { r = new i32[10]; } r[5] = 1;`,
(5) `i32[] r = new i32[3]; if (c) { r = s; } r[5] = 1;` (`s` ein Parameter vom Typ `i32[]`; nach Spec 8.4 ist die
Länge hier schon nicht bekannt, weil `r` nach `new i32[3]` auf einem Weg einen anderen Wert bekommt),
(6) `i32[] r = new i32[3]; if (c) { r = new i32[10]; } r[5] = 1; r = s;` (die Zuweisung `r = s;` steht nach dem
Zugriff),
(7) `i32[] r = new i32[3]; r = s; r = new i32[4]; if (c) { r = new i32[5]; } r[4] = 1;`.
- A: Bekannt ist die Länge nur, wenn auf **jedem** Weg zum Zugriff die letzte Zuweisung `new T[N]` ist und alle diese
  Zuweisungen dieselbe Länge ergeben; sonst ist sie nicht bekannt. Alle sieben Beispiele: weder Fehler noch Warnung.
  **(Empfehlung; F44 verlangt einen Fehler nur, wenn "definitiv außerhalb" gelesen oder geschrieben wird)**
- B: Es genügt eine Zuweisung, nach der auf keinem Weg bis zum Zugriff neu zugewiesen wird (wörtlich F58 A). Beispiel (1): Länge 3
  bekannt, `r[5]` ist ein Fehler, obwohl das Programm bei `c == false` korrekt ist. Beispiel (2): beide Zuweisungen
  erfüllen die Bedingung, jede ihrer Längen gilt; `r[4]` ist mit der Länge 3 ein Fehler. Beispiel (3): Länge 3
  bekannt, `r[5]` ist ein Fehler. Beispiel (4): nur `new i32[10]` erfüllt die Bedingung (nach `new i32[3]` wird auf
  einem Weg neu zugewiesen); Länge 10 bekannt, `r[5]` liegt innerhalb, weder Fehler noch Warnung. Beispiel (5): keine
  Zuweisung erfüllt die Bedingung; nicht bekannt, weder Fehler noch Warnung. Beispiel (6): nur `new i32[10]` erfüllt
  die Bedingung; Länge 10, `r[5]` liegt innerhalb, weder Fehler noch Warnung. Beispiel (7): nur `new i32[5]` erfüllt
  die Bedingung; Länge 5, `r[4]` liegt innerhalb, weder Fehler noch Warnung.
- C: Betrachtet wird jeder Weg vom Anfang der Funktion zum Zugriff, und auf ihm die letzte Zuweisung an `r` vor dem
  Zugriff (ein Startwert zählt als Zuweisung). Ist auf einem dieser Wege diese letzte Zuweisung ein Wert, der nicht
  `new T[N]` mit beim Kompilieren festem `N` ist (z.B. `r = s;` oder `r = null;`), und steht auf demselben Weg vor ihr
  eine Zuweisung `new T[N]`, ist die Länge nicht bekannt (wie in F58 A: nach dieser Zuweisung `new T[N]` wird auf dem
  Weg zum Zugriff neu zugewiesen). Sonst zählt jeder Weg, dessen letzte Zuweisung `new T[N]` ist, mit deren Länge; ein
  Weg ohne Zuweisung `new T[N]` zählt nicht; bekannt ist die kleinste der gezählten Längen. Beispiel (1): Fehler
  (`r[5]` mit Länge 3); (2): Fehler (`r[4]` mit Länge 3); (3): Fehler (`r[5]` mit Länge 3); (4): Fehler (`r[5]` mit
  Länge 3, obwohl das Programm bei `c == true` korrekt ist); (5): nicht bekannt, weder Fehler noch Warnung; (6): Fehler
  (`r[5]` mit Länge 3; `r = s;` liegt auf keinem Weg zum Zugriff); (7): Fehler (`r[4]` mit Länge 4; `r = s;` steht vor
  der letzten Zuweisung `new T[N]` jedes Wegs).

**F116 – Variablen, die eine aufgerufene Funktion oder ein anderer Thread erreichen kann.** (Spec 8.4, 8.6, 8.7, 8.8,
9.4; F22 A, F47 A mit Zusatz, F58 A; entstanden bei der Prüfung von Aufgabe M0.7) Spec 8.8 nennt eine lokale Variable
oder einen Parameter `v` *exposed*, wenn `v` ein Referenzparameter ist, wenn Präfix-`&` irgendwo in der Funktion auf
`v` angewendet wird, wenn `v` irgendwo in der Funktion das Argument für einen Referenzparameter ist oder wenn `v`
irgendwo in der Funktion einem `with`-Block übergeben wird. Nur eine solche Variable kann einen Wert anders als durch
die Anweisungen der Funktion selbst bekommen (Spec 8.8, Klarstellung). Spec 8.8 sagt: Ein Weg besteht aus den
Anweisungen der Funktion selbst; ein Aufruf, `new` und `delete` sind Teil ihrer Anweisung, und der Weg geht danach
weiter. Für eine exposed Variable nennt die Spec die Ergebnisse von 8.4, 8.6, 8.7 und 9.4 "not fixed yet". Das
Argument für einen Referenzparameter schreibt Spec 13.1 nach F6 A mit `ref`, das trägt Aufgabe M0.11 ein. In den
Beispielen sind `init` die Funktion `fn init(&i32[] a) { a = new i32[2]; }`, `setp` die Funktion
`fn setp(@@i32 a, @i32 t) { @a = t; }`, `x` eine lokale Variable vom Typ `i32`, `n` ein Objekt und `q` ein Parameter
vom Typ `i32[]`, wo nichts anderes steht.
- Teil 1 – Spec 8.4 (bekannte Länge), 8.7 (Fehler "null on every path") und 9.4 (Warnung 2) bei einer exposed
  Variable. Beispiele:
  (m1) `i32[] q; init(ref q); q[0] = 1;` (8.7),
  (m2) `@i32 p = null; setp(&p, &x); @p = 1;` (8.7 bzw. 9.4 Warnung 2),
  (m3) `i32[] r = new i32[3]; init(ref r); r[5] = 1;` (8.4),
  (m4) `i32[] q; @(i32[]) pq = &q; @pq = new i32[2]; q[0] = 1;` (8.7; Zuweisung über einen Zeiger in der Funktion
  selbst),
  (m5) `i32[] q; with n(q as w) { w = new i32[2]; } q[0] = 1;` (8.7),
  (m6) `@i32 p = null; @p = 1; setp(&p, &x);` (8.7; der Zugriff steht vor dem Aufruf).
  - A: Es zählen nur die Formen, die Spec 8.4 und 8.7 nennen, in der Funktion selbst und unter dem Namen von `v`:
    Deklaration, Anweisung `v = …;` und `delete v;`. Ein Argument für einen Referenzparameter, eine Zuweisung über
    einen Zeiger, eine Zuweisung unter einem `as`-Namen, eine aufgerufene Funktion und ein anderer Thread zählen
    nicht. (m1): Fehler; (m2): Fehler nach 8.7; (m3): Fehler (Länge 3 bekannt); (m4): Fehler; (m5): Fehler; (m6):
    Fehler.
  - B: Zusätzlich zählt als Zuweisung eines anderen Werts (nicht `null`) an seiner Stelle auf dem Weg: ein Aufruf
    (auch in einem Ausdruck), in dem `v` das Argument für einen Referenzparameter ist; jeder Aufruf, wenn `&v` irgendwo
    in der Funktion steht oder `v` ein Referenzparameter ist; eine Zuweisung `@e = …;` oder `e[i] = …;` über einen
    Zeiger vom Typ `@T` (`T` der Typ von `v`), wenn `&v` irgendwo in der Funktion steht; eine Zuweisung an den Namen,
    unter dem `v` einem `with`-Block übergeben ist (auch nach `as`). Ein anderer Thread zählt nicht. (m1) bis (m5):
    kein Fehler, keine Warnung, Länge nicht bekannt; (m6): Fehler (auf dem Weg zum Zugriff liegt noch kein Aufruf).
  - C: Für eine exposed Variable geben Spec 8.4, 8.7 und 9.4 weder einen Fehler noch eine Warnung noch eine bekannte
    Länge, weil eine aufgerufene Funktion oder ein anderer Thread ihr zu jeder Zeit einen Wert geben kann. (m1) bis
    (m6): kein Fehler, keine Warnung, Länge nicht bekannt. **(Empfehlung; einfach abzugrenzen, und ein Fehler kommt
    nur, wo der Zugriff sicher über `null` geht, wie im Zusatz zu F47)**
- Teil 2 – Spec 8.6: Zählt ein `delete`, eine Kopie oder eine Benutzung in einer aufgerufenen Funktion als
  `delete x;`, Kopie oder Benutzung im Sinn von F22 A, wenn die aufgerufene Funktion `x` bzw. `y` über einen
  Referenzparameter erreicht? (Ob eine Zuweisung in der aufgerufenen Funktion zählt, fragt F111 Teil 5.) F22 A: "in
  derselben Funktion … aus `x` kopiert …, danach `delete x;` steht und `y` … benutzt wird". Beispiele (`kill` die
  Funktion `fn kill(&i32[] a) { delete a; }`, `look` die Funktion `fn look(&i32[] a) { i32 v = a[0]; }`, `copyTo`
  die Funktion `fn copyTo(&i32[] d, i32[] s2) { d = s2; }`; Ergebnisse mit F111 Teil 2 A und Teil 5 A):
  (z4) `i32[] y = q; kill(ref q); i32 v = y[0];` (`delete` in der aufgerufenen Funktion),
  (z5) `i32[] y = q; delete q; look(ref y);` (Benutzung in der aufgerufenen Funktion),
  (z6) `i32[] y; copyTo(ref y, q); delete q; i32 v = y[0];` (Kopie in der aufgerufenen Funktion).
  - A: Nein; nur Kopie, `delete x;` und Benutzung in der Funktion selbst zählen. (z4), (z5), (z6): keine Warnung.
    **(Empfehlung; F22 A spricht von derselben Funktion)**
  - B: Ja: ein `delete` des Referenzparameters, dessen Argument `x` ist, zählt als `delete x;` an der Stelle des
    Aufrufs; eine Benutzung des Referenzparameters, dessen Argument `y` ist, zählt als Benutzung von `y` an der Stelle
    des Aufrufs (Warnung auf der Zeile des Aufrufs); eine Zuweisung an den Referenzparameter, dessen Argument `y` ist,
    mit einem Parameter, dessen Argument `x` ist, zählt als Kopie an der Stelle des Aufrufs. Über einen Zeiger oder in
    einem anderen Thread zählt nichts davon. (z4): Warnung bei `y[0]`; (z5): Warnung auf der Zeile von `look(ref y);`;
    (z6): Warnung bei `y[0]`.

---

## Q – Nachfragen beim Schreiben von Spec 10 und 11

**Klarstellung:** F117 bis F127 sind in Aufgabe M0.8 entstanden (F127 in Fix-Runde 6), als Spec 10 (Klassen) und
Spec 11 (`with`-Block) nach Entwurf 3.2 geschrieben und die Antworten F8 Teil b, F23 A, F36 A, F38 A, F48 C und F60 Teil 2 A eingetragen wurden.
Die Spec enthält zu jeder dieser Fragen einen Satz "… is not fixed yet" (Spec 0.1), aber keine Entscheidung; seit der
Antwort vom 13.11.2026 enthält Spec 10.6 die Entscheidung zu F124 Teil 6, seit der Antwort vom 16.11.2026 die zu Teil 9
und 11, und seit der Freigabe des Entwurfs vom 16.11.2026 (`2026-11-16-static-initialization-design.md`) die
Antworten zu F36 (ergänzt), F118 Teil 1, F124 Teil 2 bis 5, 8, 10, 12 und 13 und F127; F124 Teil 15 bis 22 und F123
Teil 4 sind dabei neu entstanden; am 17.11.2026 kam die Antwort zum Rest von F124 Teil 4 dazu. Am 02.12.2026 kamen
die Antworten zu F119 Teil 5 und F123 Teil 2 dazu (Spec 10.2 und 10.8); F119 Teil 7 ist dabei neu entstanden. Am
selben Tag kam die Antwort zu F119 Teil 7 mit einem Zusatz für Funktionen dazu (Spec 5.4 und 10.2); F119 Teil 8 ist
dabei neu entstanden. Am 03.12.2026 kam die Antwort zu F119 Teil 8 dazu (Spec 13.3). In den
Beispielen sind `Shape` eine Klasse, `Circle` und `Square` zwei Unterklassen von `Shape`, von denen keine eine
Unterklasse der anderen ist, `Drawable` ein Interface und `c` ein Parameter vom Typ `bool`, wo nichts anderes steht.

**F117 – Regeln, die *Funktion* sagen, in Methoden, Konstruktoren, Destruktoren und Lambdas.** (Spec 5.2, 6.1, 8.1,
8.4, 8.6, 8.7, 8.8, 9.4, 10.1, 13.2) Spec 5.4 sagt ausdrücklich, dass *Funktion* dort auch Methoden und Konstruktoren
meint; die anderen Abschnitte sagen das nicht. Festgelegt ist: Eine Methode folgt Spec 5.2 wie eine Funktion (alte
Spec 10.1: Methoden werden mit `fn` wie Funktionen geschrieben; alte 10.3: "same parameters and return type"; alte
11.4: "`return` exits the enclosing method"). Für Lambdas sagt die alte Spec 13.2: "The same rules as for functions
apply: every parameter has a name, and a lambda with a return type needs a `return` with a value on every path." Der
Satz ist zweideutig: Nach der engen Lesart meint "the same rules" nur die beiden Regeln nach dem Doppelpunkt; nach der
weiten Lesart gelten alle Regeln für Funktionen auch für Lambdas, und Teil 2 wäre für Lambdas schon im Sinn von
Option A festgelegt. Die Frage legt deshalb auch Lambdas vor.
- Teil 1 – Darf `return;` im Rumpf eines Konstruktors oder des Destruktors stehen? Beispiel:
  `K(i32 n) { if (n < 0) { return; } size = n; }` (`K` ist ein Platzhalter für den Klassennamen).
  - A: Ja, wie in einer Funktion ohne Rückgabetyp: `return;` beendet den Rumpf vorzeitig, `return y;` ist ein Fehler.
    Das Beispiel ist gültig. **(Empfehlung; Konstruktor und Destruktor haben keinen Rückgabetyp)**
  - B: Nein, jedes `return` im Rumpf eines Konstruktors oder Destruktors ist ein Fehler. Das Beispiel ist ein Fehler.
- Teil 2 – Gelten Spec 6.1 (Labels, `goto`), 8.1 (Warnung bei der Rückgabe einer Kopie), 8.4 (bekannte Länge), 8.6
  (Warnung nach `delete`), 8.7 (Fehler "null on every path"), 8.8 (Wege) und 9.4 (Warnungen) im Rumpf einer Methode,
  eines Konstruktors, des Destruktors und eines Lambdas? Beispiel in einer Methode:
  `fn m() { i32[] q; q[0] = 1; }` (Spec 8.7) und `fn n() { goto end; i32 x = 1; end: }` (Spec 6.1).
  - A: Ja. Jeder dieser Rümpfe zählt wie der Rumpf einer Funktion; Wege laufen nur durch den eigenen Rumpf, der Rumpf
    eines Lambdas gehört nicht zu den Wegen des Rumpfs, in dem das Lambda steht. Beide Beispiele sind Fehler.
    **(Empfehlung; dieselben Regeln überall, wo Anweisungen stehen)**
  - B: Spec 6.1 gilt in allen diesen Rümpfen, die Fehler und Warnungen aus Spec 8.1, 8.4, 8.6, 8.7 und 9.4 gelten nur
    in Funktionen und Methoden, nicht in Konstruktoren, Destruktoren und Lambdas. Beide Beispiele sind Fehler; dasselbe
    `q[0] = 1;` in einem Konstruktor ist kein Fehler (undefiniertes Verhalten zur Laufzeit, Spec 8.7).
  - In beiden Optionen gilt Spec 6.1 in allen diesen Rümpfen. Spec 10.1 und 8.8 nennen 6.1 trotzdem offen, weil die
    Frage unbeantwortet ist; für 6.1 bittet sie nur um Bestätigung.

**F118 – Felder ohne Startwert.** (Spec 10.1; ergänzt F93, das nur lokale Variablen betrifft) Festgelegt ist: Ein Feld
ohne Startwert ist `null`, wenn sein Typ ein Zeigertyp ist (alte Spec 9.3) oder seine Werte object references sind
(Entwurf 4, Zeile *Array-Verweise*: "wie eine Variable vom Typ einer Klasse, anfangs `null`", mit dem Beispiel eines
Felds); ein Feld, das ein Array mit eigenem Speicher ist, hat Nullwerte (F24 A).
- Teil 1 – Wert eines Instanzfelds oder `static`-Felds ohne Startwert vom Typ einer Ganzzahl, eines Gleitkommatyps,
  `chr`, `bool` oder eines Funktionszeigertyps, bevor ihm etwas zugewiesen wird. Beispiel:
  `class K { i32 n; bool b; @fn i32 () f; }` (`K` ist ein Platzhalter), danach `K o = new K(); i32 v = o.n;`.
  - A: Das Feld hat den Nullwert seines Typs (Spec 8): `v` ist 0, `o.b` ist `false`, `o.f` ist `null`. **(Empfehlung;
    passt zu Zeigern, Verweisen und Arrays mit eigenem Speicher, und F36 A setzt für noch nicht berechnete
    `static`-Felder ebenfalls den Nullwert voraus)**
  - B: Das Lesen vor der ersten Zuweisung ist undefiniertes Verhalten; `i32 v = o.n;` ist undefiniertes Verhalten.
  - C: Ein Feld dieser Typen ohne Startwert ist ein Fehler; man schreibt `i32 n = 0;`. Die Klasse `K` ist ein Fehler.
  - F36 A legt den Nullwert nur für diesen einen Fall fest (Spec 10.6, *Reading before the line*): Ein mit `static`
    deklariertes Feld wird nur über Methoden seiner Klasse aus dem Startwert eines `static`-Felds gelesen, das über ihm steht, während
    die `static`-Felder der Klasse berechnet werden und bevor ihm ein Wert zugewiesen wurde, und kein anderer Thread
    schreibt vor der Zeile des Felds in das Feld. Option B gilt für diesen Fall nicht; unter Option C kommt er nicht
    vor, weil es ein solches Feld ohne Startwert nicht gibt. Jeder andere Fall bleibt bei Teil 1 mit allen Optionen,
    auch das Lesen eines `static`-Felds ohne Startwert, das über dem lesenden Feld steht, jedes Lesen eines solchen
    Felds vor seiner Zeile auf einem anderen Weg (Zeiger, Lambda, Funktion außerhalb der Klasse über einen Zeiger; über
    den Namen der Klasse hält eine Funktion außerhalb das Programm an, Spec 10.6, *Cycles at runtime*) und jedes Lesen eines
    solchen Felds, in das ein anderer Thread vor seiner Zeile schreibt (dafür gilt Teil 1 zusammen mit F20 C; F124
    Teil 8 und Teil 11 gelten für ein Feld ohne Startwert nicht). (Die letzten beiden Fälle in Fix-Runde 7 von M0.8
    ausdrücklich genannt.)
- Teil 2 – Wert eines Felds ohne Startwert, dessen Typ ein Typparameter (`T item;` in `class Box<T>`) oder der Typ
  einer variablen Typliste (`A... args;`) ist (Spec 0.2, Generics; Spec 19 kommt in Aufgabe M0.9). Beispiel:
  `class Box<T> { T item; }`, danach `Box<i32> b = new Box<i32>(); i32 v = b.item;` und `Box<Shape> c = new
  Box<Shape>(); Shape w = c.item;`.
  - A: Das Feld hat den Wert, den ein Feld ohne Startwert vom Typ des Typarguments hätte (Teil 1 bzw. `null` bei
    Verweisen und Zeigern); bei einer variablen Typliste gilt das für jedes Element. `w` ist `null`, `v` nach Teil 1.
    **(Empfehlung; folgt der Monomorphisierung, jede Belegung ist eine eigene Klasse)**
  - B: Ein solches Feld ohne Startwert ist ein Fehler; es bekommt seinen Wert nur über einen Startwert. `class Box<T>
    { T item; }` ist ein Fehler.
  - **Klarstellung (16.11.2026, nach der Antwort zu Teil 1):** Nach Teil 1 C gibt es kein Feld ohne Startwert vom
    Typ einer Ganzzahl, eines Gleitkommatyps, `chr`, `bool` oder eines Funktionszeigertyps; ein solches Feld ist ein
    Fehler. Option A heißt deshalb jetzt: Für ein Typargument, dessen Werte object references sind, und für einen
    Zeigertyp hat das Feld den Wert `null` (`w` ist `null`); eine Belegung mit einem Typ aus Teil 1 ist ein Fehler wie
    `i32 item;` nach Teil 1 C, gemeldet auf der Zeile, auf der die Belegung steht (`Box<i32>` ist ein Fehler, die
    Zeile mit `v` gibt es dann nicht). Die Empfehlung bleibt bei A. Eine weitere Option kam hinzu:
  - C: (am 16.11.2026 ergänzt) Wie A, aber eine Belegung mit einem Typ aus Teil 1 ist erlaubt, und das Feld hat dann
    den Nullwert dieses Typs (Spec 8): `v` ist 0, `w` ist `null`.

  **Antwort zu Teil 1 (16.11.2026, im Chat):** C. Vorgelegt war sinngemäß (nach dem Protokoll der Hauptsitzung, dort
  englisch festgehalten): Ein Feld ohne Startwert vom Typ einer Ganzzahl, eines Gleitkommatyps, `chr`, `bool` oder eines
  Funktionszeigertyps (`static i32 c; i32 n; bool b; @fn i32 () f;`) wird vor der ersten Zuweisung gelesen. A: der
  Nullwert (empfohlen); B: undefiniertes Verhalten; C: ein solches Feld braucht einen Startwert, `i32 n;` ist ein
  Fehler. Der Entwurf vom 16.11.2026 (Abschnitt 4.2) hält fest, dass das für `static`-Felder und für Instanzfelder gilt.
  Dass es auch für ein `unsafe_static`-Feld gilt, ist eine Folgerung des Bauenden: Spec 10.1 nennt auch ein solches Feld
  ein *static field*. Teil 2 ist offen und gehört zu Aufgabe M0.9 (Entwurf vom 16.11.2026, Abschnitt 5).

**F119 – Konstruktoren, `super` und Instanzfelder.** (Spec 10.1, 10.2, 10.3; Teil 7 auch 5.4; Teil 8 auch 13.3)
Die alte Spec sagte nur: "`super(…)`
calls the constructor of the superclass; only inside a constructor", "`super.m()` calls the superclass version of
`m`" und "A class without a constructor gets an empty constructor without parameters". Beispielklassen:
`class Base { i32 a = 1; Base() { … } Base(i32 x) { … } }` und `class Derived extends Base { i32 b = a + 1; … }`.
- Teil 1 – Wo darf `super(…)` im Rumpf eines Konstruktors stehen? Beispiel:
  `Derived() { i32 t = 2; super(t); }`.
  - A: Nur als erste Anweisung des Rumpfs, höchstens einmal; sonst ein Fehler. Das Beispiel ist ein Fehler.
    **(Empfehlung; wie Java, der Teil der Oberklasse ist vor dem eigenen Code fertig)**
  - B: Als Anweisung an beliebiger Stelle des Rumpfs, auf jedem Weg höchstens einmal. Das Beispiel ist gültig.
- Teil 2 – Was geschieht, wenn ein Konstruktor einer Klasse mit Oberklasse kein `super(…)` enthält, auch beim leeren
  Konstruktor einer Klasse ohne Konstruktor? Beispiel: `class D2 extends Base { D2() { } }` und
  `class D3 extends Base { }`.
  - A: Er ruft zuerst den Konstruktor der Oberklasse ohne Parameter auf; hat die Oberklasse keinen, ist das ein Fehler
    auf der Zeile des Konstruktors bzw. der Klasse. Mit `Base()` sind beide gültig und rufen `Base()`; ohne `Base()`
    sind beide Fehler. **(Empfehlung; wie Java)**
  - B: Dann läuft kein Konstruktor der Oberklasse; ihre Felder haben ihre Startwerte bzw. die Werte ohne Startwert.
    Beide sind gültig, `Base()` läuft nicht.
- Teil 3 – Wann werden die Startwerte der Instanzfelder berechnet? Beispiel:
  `class Base { i32 a = 1; Base() { a = 5; } }`, `class Derived extends Base { i32 b = a + 1; Derived() { super(); } }`;
  welchen Wert hat `new Derived().b`?
  - A: Beim Erzeugen eines Objekts: zuerst der Konstruktor der Oberklasse (`super(…)`, mit Startwerten der
    Oberklasse vor ihrem Rumpf), danach die Startwerte der eigenen Instanzfelder in der Reihenfolge im Quelltext,
    danach der Rest des Rumpfs. `b` ist 6. **(Empfehlung; wie Java)**
  - B: Alle Startwerte aller Instanzfelder (Oberklasse zuerst) werden berechnet, bevor ein Konstruktor läuft. `b` ist
    2.
- Teil 4 – Was darf im Startwert eines Instanzfelds stehen? Beispiele: `i32 c = this.a;`, `i32 d = compute();` (eine
  Methode der Klasse), `i32 e = f + 1;` mit einem Feld `f`, das darunter steht.
  - A: Jeder Ausdruck seines Typs, auch `this`, Methoden und andere Felder; ein Feld, dessen Startwert noch nicht
    berechnet ist, hat dann den Nullwert seines Typs (Spec 8). Alle drei sind gültig; `e` ist 1. **(Empfehlung)**
    (Am 16.11.2026 nach der Antwort zu F118 Teil 1 genauer gefasst. Vorher hieß es: "hat dann seinen Wert ohne
    Startwert (Spec 10.1, F118) … `e` ist 1, wenn `f` nach F118 A 0 ist". Nach F118 Teil 1 C hat ein Feld vom Typ
    `i32` immer einen Startwert, also gibt es keinen "Wert ohne Startwert" mehr, auf den A verweisen könnte.)
  - B: Wie A, aber ein Feld, das im Quelltext darunter steht, ist im Startwert ein Fehler (wie bei `static`-Feldern,
    Spec 10.6). `c` und `d` sind gültig, `e` ist ein Fehler.
  - C: Nur konstante Startwerte (Spec 10.6, *Constant starting values*); `c`, `d` und `e` sind Fehler.
- Teil 5 – Dürfen Modifikatoren vor einem Konstruktor stehen, und wo ist ein Konstruktor sichtbar (auch der leere
  Konstruktor einer Klasse ohne Konstruktor)? Beispiel: `export class P { P() { } }` im Modul `a`, und
  `new a.P()` in einem anderen Modul (`a` ist ein Platzhalter für den Kurznamen des Moduls).
  - A: Für Konstruktoren gilt die Tabelle aus Spec 10.2 (`protected P()`, `export P()`); der leere Konstruktor einer
    Klasse ohne Konstruktor hat den Modifikator der Klasse. Das Beispiel ist ein Fehler (`P()` hat keinen
    Modifikator), mit `export P() { }` gültig. **(Empfehlung; dieselbe Regel wie für Methoden)**
  - B: Ein Konstruktor ist überall sichtbar, wo seine Klasse sichtbar ist; ein Modifikator vor einem Konstruktor ist
    ein Fehler. Das Beispiel ist gültig.

  **Antwort (02.12.2026):** A.

  Folgerungen des Bauenden, keine Aussagen des Besitzers (eingetragen in Spec 10.2 und 10.3):
  - „den Modifikator der Klasse“ in Option A meint die Sichtbarkeit der Klasse (`protected`, `export` oder keine).
    Grund: Nach F123 Teil 2 A (Antwort vom selben Tag) hat vor einem Konstruktor nur eine Sichtbarkeit eine Bedeutung;
    `abstract`, `final` und `unsynced` der Klasse gehen nicht auf ihren leeren Konstruktor über.
  - `new K(…)` und `super(…)` benennen einen Konstruktor (`K` ist ein Platzhalter für den Klassennamen). Einen
    Konstruktor dort zu benennen, wo er nicht sichtbar ist, ist ein Fehler, wie bei einer Methode (Spec 10.2, erster
    Absatz). Welche Konstruktoren beim Überladen Kandidaten sind, wenn nicht alle sichtbar sind, fragt Teil 7.
- Teil 6 – `super.m(…)` und `super.f`. Beispiele: `abstract class A2 { abstract fn f64 area(); }`,
  `class B2 extends A2 { override fn f64 area() { return super.area(); } }`, und `i32 v = super.a;` in einem Rumpf von
  `Derived`.
  - A: `super.m(…)` mit einer abstrakten Methode `m` ist ein Fehler; `super.f` mit einem Feld ist ein Fehler, man
    schreibt `f` oder `this.f`. Beide Beispiele sind Fehler. **(Empfehlung; Felder werden nicht überschrieben)**
  - B: `super.m(…)` mit einer abstrakten Methode ist ein Fehler; `super.f` ist erlaubt und meint das Feld, das die
    Oberklasse deklariert oder erbt. Das erste Beispiel ist ein Fehler, das zweite gültig.
- Teil 7 – (neu am 02.12.2026, beim Eintragen der Antwort zu Teil 5) Sind Konstruktoren und Methoden, die an der
  Stelle eines Aufrufs nicht sichtbar sind (Spec 10.2), Kandidaten beim Überladen (Spec 5.4, Schritt 1)? Spec 5.4
  nennt als Kandidaten jede Funktion mit dem Namen des Aufrufs, die so viele Parameter hat, wie der Aufruf Argumente
  hat, und zu deren Parametern jedes Argument passt; von der Sichtbarkeit sagt sie nichts. Seit Teil 5 A haben auch
  Konstruktoren eine Sichtbarkeit; für Methoden besteht dieselbe Lücke schon seit Aufgabe M0.8. Beispiel: Im Modul
  `a` steht `export class P { export P(i64 n) { } P(i32 n) { } }`, in einem anderen Modul
  `a.P p = new a.P(5);` (`a` ist ein Platzhalter für den Kurznamen des Moduls).
  - A: Nur Konstruktoren und Methoden, die an der Stelle des Aufrufs sichtbar sind, sind Kandidaten. `P(i32 n)` ist
    im anderen Modul kein Kandidat; der Aufruf wählt `P(i64 n)` und ist gültig. Im Modul `a` selbst wählt derselbe
    Aufruf `P(i32 n)` (Schritt 4). **(Empfehlung; ein nicht sichtbares Mitglied zählt auch bei den Namen nicht,
    Spec 10.1, und ein Aufruf hängt dann nicht von Mitgliedern ab, die er nicht benennen darf)**
  - B: Jeder Konstruktor bzw. jede Methode mit dem Namen ist Kandidat, ob sichtbar oder nicht; ist der gewählte
    Konstruktor bzw. die gewählte Methode an der Stelle des Aufrufs nicht sichtbar, ist der Aufruf ein Fehler.
    Schritt 4 wählt `P(i32 n)`; das Beispiel ist ein Fehler.

  **Antwort (02.12.2026):** A („für die erste frage A“). Im Chat war außer A und B eine Option C vorgelegt, die hier
  nicht steht (beim Beantworten ergänzt): wie A, dazu eine Warnung.

  **Zusatz (02.12.2026):** Auf Rückfrage (Funktionen anderer Module, vorgelegt mit `util.f(5)` und den Optionen A, B
  und C) gewählt: A gilt auch für Funktionen. Eine Funktion, die an der Stelle eines Aufrufs nach Spec 12.2 nicht
  sichtbar ist, ist kein Kandidat im Sinn von Spec 5.4.

  Vorgelegt war sinngemäß (Seite `f119-t7-funktionen.html`): Im Modul `util` stehen
  `export fn i64 f(i64 n) { return n; }` und `fn i32 f(i32 n) { return n; }`, in einem anderen Modul `main` steht
  `i64 a = util.f(5);`. A: Nur die Funktionen, die `main` sehen darf, zählen; der Aufruf ruft `f(i64 n)` und ist
  gültig (dieselbe Regel wie in Teil 7). B: Jede Funktion mit dem Namen zählt;
  Schritt 4 wählt `f(i32 n)`, die `main` nicht aufrufen darf, und der Aufruf ist ein Fehler. C: wie A, dazu eine
  Warnung, dass `util` eine passendere Funktion hat, die `main` nicht aufrufen darf. Zu A hieß es, dass eine
  `protected`-Funktion genauso behandelt wird, mit dem Paket statt des Moduls als Grenze.

  Folgerungen des Bauenden, keine Aussagen des Besitzers (eingetragen in Spec 5.4 und 10.2):
  - Eine Funktion, eine Methode oder ein Konstruktor, die an der Stelle eines Aufrufs nicht sichtbar ist, zählt für
    diesen Aufruf auch nicht als Funktion mit dem Namen des Aufrufs (Spec 5.4, *Selecting the function of a call*).
    Ist nur eine sichtbar, gilt deshalb die Regel für eine einzige Funktion mit dem Namen (jedes Argument hat den Typ
    seines Parameters, mit den Ausnahmen aus Spec 4.1); ist keine sichtbar, ist der Aufruf ein Fehler. Gründe: Option
    A des Zusatzes hieß „Der Compiler sieht nur, was main sehen darf“ und sagte „Für main gibt es nur f(i64).“; die
    Seite des Zusatzes begründete A mit „Mit A bleibt main gültig. Interne Funktionen ändern nichts für andere
    Module.“; für Konstruktoren und Methoden begründete die Empfehlung zu Teil 7 die gewählte Option A mit „ein Aufruf
    hängt dann nicht von Mitgliedern ab, die er nicht benennen darf“. Einen
    Unterschied zu einer Regel, die nur die Kandidaten einschränkt, gibt es nur bei einem Argument, das Spec 4.1
    zulässt, das Spec 5.4, Schritt 1, aber nicht als passend nennt, z.B. `null` (F96 Teil 1).
  - Die Warnung aus Spec 5.4 (F10 A) setzt mehr als einen Kandidaten nach Schritt 1 voraus, also mehr als eine
    sichtbare Funktion, zu deren Parametern jedes Argument passt: `util.f(5)` im Modul `main` gibt keine Warnung,
    `f(5)` im Modul `util` gibt sie. Das folgt aus dem Wortlaut von Spec 5.4; eine neue Regel zur Warnung gibt es
    nicht.
- Teil 8 – (neu am 02.12.2026, in der Prüfung der Antwort zu Teil 7) Zählt bei einem Funktionszeiger `&f` (Spec 13.3)
  eine Funktion mit, die an dieser Stelle nicht sichtbar ist? Teil 7 A mit Zusatz legt nur fest, welche Funktionen
  bei einem **Aufruf** zählen und Kandidaten sind (Spec 5.4). Spec 13.3 sagt: Haben mehrere Funktionen den Namen
  `f`, braucht `&f` einen Zieltyp; als Argument eines Aufrufs gibt es diesen Zieltyp nur, wenn die aufgerufene
  Funktion nicht überladen ist (F11 A). Offen ist, ob eine nicht sichtbare Funktion dabei mitzählt: unter den
  Funktionen mit dem Namen `f` und bei der Frage, ob die aufgerufene Funktion überladen ist. Beispiel: Im Modul
  `util` stehen `export fn i64 apply(@fn i64 (i64) g) { return g(1); }` und
  `fn i64 apply(@fn i32 (i32) g) { return 2; }` sowie `export fn i64 f(i64 n) { return n; }` und
  `fn i32 f(i32 n) { return n; }` (die zweite Funktion jedes Paars ist nur in `util` sichtbar, Spec 12.2). Im Modul
  `main` stehen `fn i64 twice(i64 x) { return x * 2; }`, `fn i32 twice(i32 x) { return x * 2; }`,
  `fn i64 use(@fn i64 (i64) g) { return g(1); }` und `fn i64 use(i32 x) { return 0; }`, dazu
  (1) `i64 r = util.apply(&twice);` und (2) `i64 s = use(&(util.f));` (Schreibweise `&(util.f)` nach Spec 7.2).
  - A: Es zählen nur Funktionen, die an der Stelle sichtbar sind, wie bei Teil 7 A mit Zusatz. (1): In `main` ist
    nur ein `apply` sichtbar, es ist dort nicht überladen; `&twice` bekommt den Zieltyp `@fn i64 (i64)` und wählt
    `twice(i64 x)`; gültig. (2): In `main` ist nur ein `f` sichtbar; `&(util.f)` hat den Typ `@fn i64 (i64)`, der
    Aufruf wählt `use(@fn i64 (i64) g)`; gültig. **(Empfehlung; dieselbe Regel wie in Teil 7 und im Zusatz: eine
    Funktion, die nur in `util` sichtbar ist, ändert nichts für andere Module)**
  - B: Jede deklarierte Funktion zählt, ob sichtbar oder nicht. (1): `apply` ist überladen, `&twice` hat keinen
    Zieltyp; Fehler. (2): Zwei Funktionen heißen `f`, `use` ist überladen, `&(util.f)` hat keinen Zieltyp; Fehler.
    Man schreibt `@fn i64 (i64) t = &twice;` und dann `util.apply(t)` bzw. `@fn i64 (i64) u = &(util.f);` und
    `use(u)`.

  **Antwort (03.12.2026):** A.

  Vorgelegt sinngemäß im Chat und auf einer Seite (`f119-t8-funktionszeiger.html`): ein Auszug aus Spec 13.3, die
  Antworten F11 A und F119 Teil 7 A mit Zusatz, die Beispiele (1) und (2) und die Optionen A und B mit denselben
  Ergebnissen wie oben, dazu die Empfehlung A mit Begründung.

  Folgerung des Bauenden, keine Aussage des Besitzers (eingetragen in Spec 13.3): Weil nach A eine nicht sichtbare
  Funktion nicht mitzählt, wählt `&f` sie auch mit einem Zieltyp nie. `@fn i32 (i32) q = &(util.f);` im Modul `main`
  ist ein Fehler: Dort ist nur `f(i64 n)` sichtbar, also hat `&(util.f)` den Typ `@fn i64 (i64)`.

**F120 – Gleiche Namen in Klassen.** (Spec 10.1) F8 Teil b legt fest: Feld und Methode gleichen Namens in einer Klasse
(auch geerbt, außer nicht sichtbar) sind ein Fehler. Die alte Spec 11.3 sagt, dass ein Parameter ein Feld gleichen
Namens verdeckt. F94 betrifft nur lokale Namen untereinander und globale Namen, F66 nur importierte Namen.
- Teil 1 – Darf eine Klasse ein Feld mit dem Namen eines sichtbaren geerbten Felds deklarieren? Beispiel:
  `class Base { i32 size = 0; }` und `class Sub extends Base { i32 size = 0; }` (Startwerte am 16.11.2026 nach F118
  Teil 1 C ergänzt).
  - A: Nein, ein Fehler auf der Zeile des Felds in `Sub`, wie zwei Felder gleichen Namens in einer Klasse.
    **(Empfehlung; ein Name bezeichnet in einem Objekt genau ein Feld)**
  - B: Ja; in `Sub` bezeichnet `size` das eigene Feld, das geerbte ist nur über einen Ausdruck vom Typ `Base`
    erreichbar (wie Java).
- Teil 2 – Darf eine lokale Variable oder lokale Konstante den Namen eines Felds oder einer Methode ihrer Klasse haben?
  Beispiel: `class K { i32 count = 0; fn f() { i32 count = 1; count++; } }` (Startwert von `count` am 16.11.2026 nach
  F118 Teil 1 C ergänzt).
  - A: Ja; sie verdeckt das Feld bzw. die Methode in ihrem Gültigkeitsbereich wie ein Parameter (alte Spec 11.3), das
    Mitglied bleibt über `this.` erreichbar. Im Beispiel erhöht `count++` die lokale Variable. **(Empfehlung; dieselbe
    Regel wie für Parameter)**
  - B: Nein, ein Fehler auf der Zeile der lokalen Deklaration.
- Teil 3 – Darf ein Feld oder eine Methode den Namen einer globalen Konstante, einer Funktion, einer Klasse oder eines
  Interfaces des eigenen Moduls haben? Beispiel: `const i32 MAX = 10;` und `class K { i32 MAX = 5; fn i32 g() { return
  MAX; } }`.
  - A: Ja; im Rumpf der Klasse verdeckt das Mitglied den Namen der obersten Ebene (Spec 11.1 sucht im `with`-Block
    ebenfalls erst die Mitglieder, dann die globalen Namen). `g` gibt 5 zurück. **(Empfehlung)**
  - B: Nein, ein Fehler auf der Zeile des Mitglieds.

**F121 – `==` und `!=` bei Klassen- und Interface-Typen.** (Spec 4.1, 4.3, 10.1; ergänzt F87 Teil 2, das nur zwei
verschiedene Typen betrifft) Spec 8.5 legt für `str` fest, dass `==` Adressen vergleicht; für Werte vom Typ einer Klasse
oder eines Interfaces sagt die Spec nicht, was `==` und `!=` ergeben, auch nicht für `x == null`. Beispiel:
`Shape a = new Circle(); Shape b = a; Shape d = new Circle();` und `a == b`, `a == d`, `a == null`.
- A: `x == y` ist `true`, wenn beide auf dasselbe Objekt zeigen oder beide `null` sind, sonst `false`; `x != y` ist das
  Gegenteil. `a == b` ist `true`, `a == d` und `a == null` sind `false`. **(Empfehlung; wie `str` in Spec 8.5 und wie
  Java)**
- B: Wie A für den Vergleich mit `null`; ein Vergleich zweier Werte, von denen keiner `null` ist, ist ein Fehler (der
  Inhalt wird mit einer Methode verglichen). `a == b` und `a == d` sind Fehler.

**F122 – Überschreiben und Interfaces.** (Spec 10.2, 10.3, 10.5) Die alte Spec 10.5 sagt nur: "An interface has only
methods without bodies", "A non-abstract class implements every method of its interfaces, with `override`" und
"`extends` only takes a class, `implements` only interfaces".
- Teil 1 – Darf die überschreibende Methode einen anderen Modifikator aus Spec 10.2 haben als die überschriebene?
  Beispiel: `class Base { export fn f() { } }` und `class Sub extends Base { override fn f() { } }`.
  - A: Sie muss mindestens so weit sichtbar sein (keiner < `protected` < `export`); das Beispiel ist ein Fehler, mit
    `export override fn f()` gültig. **(Empfehlung; ein Aufruf über den Typ `Base` erreicht sonst eine Methode, die
    dort nicht sichtbar ist)**
  - B: Sie muss genau denselben Modifikator haben; das Beispiel ist ein Fehler, auch `protected override fn f()` wäre
    einer.
  - C: Jeder Modifikator ist erlaubt; das Beispiel ist gültig.
- Teil 2 – Modifikatoren vor Methoden eines Interfaces und die umsetzende Methode. Beispiel: im Modul `a`
  `export interface I { fn run(); }` und `export class C implements I { override fn run() { } }`, im Modul `b`
  `fn use(a.I x) { x.run(); }` (`a` ist ein Platzhalter für den Kurznamen des Moduls).
  - A: Vor einer Methode eines Interfaces steht kein Modifikator (sonst ein Fehler); sie ist überall sichtbar, wo das
    Interface sichtbar ist. Die umsetzende Methode muss `export` tragen. `x.run()` ist gültig, `C` ohne `export` vor
    `run` ist ein Fehler. **(Empfehlung)**
  - B: Für Methoden eines Interfaces gilt Spec 10.2 wie für Methoden einer Klasse; ohne Modifikator ist `run` nur im
    Modul `a` sichtbar und `x.run()` im Modul `b` ein Fehler. Für die umsetzende Methode gilt Teil 1.
- Teil 3 – Darf ein Interface andere Interfaces erweitern? Beispiel: `interface Shape2 extends Drawable { fn f64
  area(); }`.
  - A: Nein; `extends` und `implements` in der Deklaration eines Interfaces sind Fehler. **(Empfehlung; die alte Spec
    nennt nur Klassen nach `extends`)**
  - B: Ja, mit `extends` und einem oder mehreren Interfaces; eine Klasse, die `Shape2` umsetzt, hat auch `Drawable`
    unter ihren Interfaces und setzt `draw` und `area` um.

  **Verweis (18.11.2026):** Die Antwort gilt auch für Default-Methoden über mehrere Stufen solcher Interfaces (F142;
  Entwurf switch-match 5.8, *Offen*).
- Teil 4 – Zwei Interfaces einer Klasse mit einer Methode gleichen Namens und gleicher Parametertypen. Beispiele:
  `interface I1 { fn i32 size(); }`, `interface I2 { fn i32 size(); }`, `interface I3 { fn f64 size(); }`; dazu
  `class K1 implements I1, I2 { override fn i32 size() { return 1; } }` und `class K2 implements I1, I3 { … }`.
  - A: Bei gleichem Rückgabetyp setzt eine Methode beide um (`K1` gültig); bei verschiedenem Rückgabetyp ist die Klasse
    ein Fehler auf ihrer Zeile (`K2` ist ein Fehler). **(Empfehlung)**
  - B: Beides ist ein Fehler auf der Zeile der Klasse.

  **Verweis (18.11.2026):** Haben beide Interfaces eine Default-Methode, ist der Fall durch F142 Teil 1 beantwortet.
  Offen bleiben hier zwei Methoden ohne Rumpf und der Mischfall, dass das eine Interface eine Default-Methode und das
  andere dieselbe Methode ohne Rumpf hat (F142; Entwurf switch-match 5.8, *Offen*).
- Teil 5 – Eine Methode der Unterklasse hat Namen und Parametertypen einer Methode der Oberklasse, die in der
  Unterklasse nach Spec 10.2 nicht sichtbar ist. Die alte Spec 10.3 sagte "All visible fields and methods are
  inherited" und "A method with the same name and parameters without `override` is an error", ohne Einschränkung auf
  sichtbare Methoden; F8 Teil b regelt nur Feld und Methode gleichen Namens. Beispiel: im Modul `a`
  `export class Base { fn f() { } export fn call() { f(); } }`, im Modul `b` `class Sub extends a.Base { fn f() { } }`
  bzw. `class Sub2 extends a.Base { override fn f() { } }` (`a` ist ein Platzhalter für den Kurznamen des Moduls).
  Spec 10.3 (*Calls*) lässt bis zur Antwort auch offen, welche Methode der Aufruf `f()` in `call()` für ein Objekt der
  Unterklasse ausführt.
  - A: `Base.f` wird nicht geerbt und nicht überschrieben; `Sub.f` ist eine neue Methode, `override` davor ist ein
    Fehler. `Sub` ist gültig, `Sub2` ein Fehler; `call()` ruft für ein Objekt von `Sub` die Methode `Base.f`.
    **(Empfehlung; folgt "All visible fields and methods are inherited" und dem Gedanken von F8 Teil b)**
  - B: `Base.f` wird überschrieben wie eine sichtbare Methode, `override` ist Pflicht. `Sub` ist ein Fehler, `Sub2`
    gültig; `call()` ruft für ein Objekt von `Sub2` die Methode `Sub2.f`.
  - C: Eine solche Methode ist ein Fehler, mit und ohne `override`. `Sub` und `Sub2` sind Fehler; ein Objekt einer
    solchen Unterklasse gibt es also nicht, und die Frage, welche Methode `call()` für es ruft, stellt sich nicht.
- Teil 6 – Eine geerbte Methode setzt eine Methode eines Interfaces um, das erst die Unterklasse nennt. Beispiel:
  `class Base { fn draw() { } }` und `class Sub extends Base implements Drawable { }`; `Base.draw` trägt kein
  `override`, weil `Base` `Drawable` nicht unter seinen Interfaces hat.
  Die alte Spec 10.5 sagte: "A non-abstract class implements every method of its interfaces, with `override`".
  Dazu gehört die Frage nach dem Rückgabetyp der geerbten Methode, z.B. wenn `Base` `fn i32 draw()` hat und `Drawable`
  `fn draw();`.
  - A: Erlaubt: die geerbte Methode setzt `draw` um, ohne `override`; `Sub` ist gültig. Hat die geerbte Methode einen
    anderen Rückgabetyp als die Methode des Interfaces (`fn i32 draw()`), ist `Sub` ein Fehler auf seiner Zeile.
    Weicht vom alten Wortlaut "with `override`" ab. **(Empfehlung; wie Java)**
  - B: Ein Fehler auf der Zeile von `Sub`, unabhängig vom Rückgabetyp der geerbten Methode; `Sub` muss
    `override fn draw()` selbst deklarieren (z.B. mit `super.draw();` im Rumpf). Folgt dem alten Wortlaut. Hat
    `Base.draw` einen anderen Rückgabetyp, kann `Sub` das nicht (Spec 10.3: gleicher Rückgabetyp beim Überschreiben)
    und bleibt ein Fehler.

  **Verweis (18.11.2026):** Dazu gehört auch, ob eine solche geerbte Methode vor eine Default-Methode des Interfaces
  geht (F142; Entwurf switch-match 5.8, *Offen*), z.B. `class Base { fn i32 size() { return 5; } }` und
  `class Sub extends Base implements Box { }` mit `interface Box { default fn i32 size() { return 1; } }`.

**F123 – Modifikatoren.** (Spec 10.8; Entwurf 3.2, Regel 2) Die alte Spec 10.8 nannte nur eine Reihenfolge
(Sichtbarkeit → `static` oder `unsafe_static` → `synchronized` → `volatile` → `abstract` / `final` / `const` →
`override`), aber keine Folge eines Verstoßes. Welche Modifikatoren vor welchen Deklarationen stehen dürfen, sagen
Spec 10.1, 10.4, 10.6, 12.2 und 14 nur teilweise.
- Teil 1 – Ist eine andere Reihenfolge ein Fehler? Beispiel: `static export i32 x = 0;`, `override final fn f()`
  (Startwert am 16.11.2026 nach F118 Teil 1 C ergänzt).
  - A: Ja, ein Fehler auf der Zeile der Deklaration. **(Empfehlung; eine Schreibweise für jede Deklaration)**
  - B: Nein, die Reihenfolge ist beliebig; die Liste in Spec 10.8 zeigt nur die übliche.
- Teil 2 – Welche Modifikatoren dürfen vor welchen Deklarationen stehen, und welche Kombinationen sind erlaubt?
  Beispiele: `export export fn f()`, `protected export fn f()`, `abstract final class K`, `final i32 x = 0;`,
  `abstract i32 y = 0;`, `static class K`, `static K() { }`, `static override fn g()` (Startwerte am 16.11.2026 nach
  F118 Teil 1 C ergänzt).
  - A: Ein Modifikator steht nur vor den Deklarationen, für die Spec 10.1, 10.2, 10.4, 10.6, 12.2 und 14 ihm eine
    Bedeutung geben (`abstract` und `final` vor Klassen und Methoden, `final` vor einer Methode ohne `override` nach
    Teil 3, `const` vor Feldern, Variablen und globalen
    Konstanten, `override` vor Methoden, `static` vor Feldern und Methoden); jeder Modifikator höchstens einmal,
    höchstens eine Sichtbarkeit, höchstens einer von `abstract`, `final`, `const`, und `static` nicht zusammen mit
    `override`. Jede andere Form ist ein Fehler; alle acht Beispiele sind Fehler. **(Empfehlung)**
  - B: Wie A, aber ein Modifikator ohne Bedeutung an einer Stelle gibt nur eine Warnung und wird überlesen (`final i32
    x = 0;` ist dann ein gewöhnliches Feld); doppelte und widersprüchliche Modifikatoren bleiben Fehler.
  - **Klarstellung (16.11.2026):** Seit dem Entwurf vom 16.11.2026 (`2026-11-16-static-initialization-design.md`,
    Abschnitt 4.7) gibt es den Modifikator `unsynced`. Er hat eine Bedeutung vor `class` und vor `interface`, auch
    zusammen mit `abstract` oder `final` (Spec 10.6, *unsynced*). Teil 2 gilt auch für ihn: Unter A ist `unsynced` vor
    einer anderen Deklaration (z.B. `unsynced static i32 x = 0;` oder `unsynced fn f()`) und doppelt geschrieben ein
    Fehler, unter B gibt `unsynced` vor einer anderen Deklaration eine Warnung.

  **Antwort (02.12.2026):** A.

  Nach der *Klarstellung (16.11.2026)* oben sind damit auch `unsynced` vor einer Deklaration, die weder eine Klasse
  noch ein Interface ist, und `unsynced` doppelt geschrieben Fehler. Folgerungen des Bauenden, keine Aussagen des
  Besitzers (eingetragen in Spec 10.8, mit Verweisen in Spec 10.4, 10.6 und 14.2):
  - Vor einem Konstruktor haben nur `protected` und `export` eine Bedeutung (F119 Teil 5 A); jeder andere Modifikator
    dort (`static`, `abstract`, `final`, `const`, `override`, `synchronized`, `volatile`, `unsafe_static`,
    `unsynced`) ist ein Fehler. Geprüft an Spec 10.1, 10.4, 10.6, 14.2 und 14.5: Keiner dieser Abschnitte gibt einem
    dieser Modifikatoren vor einem Konstruktor eine Bedeutung.
  - `static unsafe_static …` ist ein Fehler. Spec 10.6 (*unsafe_static*) sagt, dass `unsafe_static` vor einem Feld an
    der Stelle von `static` steht, und hatte diese Form schon als Gegenbeispiel; unter A hat die Form mit beiden keine
    Bedeutung.
  - Vor einem Parameter hat kein Modifikator eine Bedeutung: Keiner der Abschnitte, die Option A nennt, gibt einem
    Modifikator dort eine Bedeutung (`const` steht nur in der Deklaration einer Konstante, Spec 5.1 und 10.1; Spec 14.2
    nennt `synchronized` und `volatile` vor einem Parameter ohne `&` schon Fehler, nach `&` stehen sie im Typ, Spec
    14.2 und 13.3). Unter A ist deshalb auch `const` vor einem Parameter ein Fehler (Gegenbeispiel in Spec 10.8).
  - A legt nur fest, was die anderen offenen Teile nicht fragen. Offen bleiben und in Spec 10.8 als *not fixed yet*
    genannt sind: Teil 1 (andere Reihenfolge), Teil 3 (`final` vor einer Methode ohne `override`; Option A von Teil 2
    verweist dafür auf Teil 3), Teil 4 (Stellung von `unsynced`), Modifikatoren vor Methoden eines Interfaces, auch
    vor Default-Methoden (F122 Teil 2, Spec 10.5), `synchronized` vor einer Methode ohne Rumpf und vor einer
    Default-Methode (F141 Teil 14), eine Sperrliste vor einer anderen Deklaration als einer Methode (F141 Teil 15),
    eine Sichtbarkeit vor `threadlocker` (F141 Teil 13) und die Stellung einer Sperrliste (F141 Teil 9).
- Teil 3 – `final` vor einer Methode ohne `override`. Die alte Spec 10.4 kannte nur `final override fn f64 area()`
  ("cannot be overridden again"). Beispiel: `class Base { final fn i32 id() { return 1; } }` und
  `class Sub extends Base { override fn i32 id() { return 2; } }`.
  - A: Erlaubt; die Methode kann nicht überschrieben werden. `Base` ist gültig, `Sub` ein Fehler auf der Zeile von
    `override fn i32 id()`. **(Empfehlung; `final` bedeutet bei Klassen und Methoden dasselbe: nicht weiter
    veränderbar)**
  - B: Ein Fehler; `final` steht vor einer Methode nur zusammen mit `override`. `Base` ist ein Fehler auf der Zeile von
    `final fn i32 id()`.
- Teil 4 – (neu am 16.11.2026, beim Eintragen des Entwurfs zur statischen Initialisierung) Wo steht `unsynced` in der
  Reihenfolge der Modifikatoren? Der Entwurf vom 16.11.2026 (Abschnitt 4.7) legt fest, dass `unsynced` vor `class`
  und vor `interface` steht und mit `abstract` und `final` zusammen stehen darf; seine Beispiele zeigen `unsynced`
  nur allein vor `class` bzw. `interface` (`unsynced class Config { … }`, `unsynced interface Plugin { … }`). Die
  Reihenfolge in Spec 10.8 nennt `unsynced` nicht. Beispiele (`Plugin` und `Audio` sind Platzhalter):
  `export unsynced abstract class Plugin { }` und `export abstract unsynced class Plugin { }`, ebenso
  `unsynced final class Audio { }` und `final unsynced class Audio { }`.
  - A: `unsynced` steht direkt nach der Sichtbarkeit, an der Stelle von `static` und `unsafe_static` (Stelle 2 in
    Spec 10.8), also vor `abstract` und `final`: `export unsynced abstract class Plugin { }` und
    `unsynced final class Audio { }` halten die Reihenfolge ein, die beiden anderen Beispiele nicht. **(Empfehlung;
    die Modifikatoren, die die Initialisierung betreffen, stehen an einer Stelle)**
  - B: `unsynced` steht als letzter Modifikator direkt vor `class` bzw. `interface`, also nach `abstract` und
    `final`: `export abstract unsynced class Plugin { }` und `final unsynced class Audio { }` halten die Reihenfolge
    ein, die beiden anderen Beispiele nicht.

  Ob ein Verstoß gegen die Reihenfolge ein Fehler ist, fragt Teil 1.

**F124 – Statische Initialisierung.** (Spec 10.6, 0.2 Fall 1; F36 A, F38 A, F60 Teil 2 A; Entwurf 6.4, *Lazy Statics*)
Die alte Spec 10.6 nannte einen Startwert konstant, wenn er aus "literals, constants and operators on them" besteht,
und zur Laufzeit berechnet, wenn er "a call, `new`, or a static field computed at runtime" benutzt. Spec 2 zählt
`true`, `false` und `null` nicht zu den Literalen (sie sind Schlüsselwörter, Spec 2.3), und Spec 7.1 zählt Aufruf,
`new` und Cast zu den Operatoren der Stufe 1. Spec 10.6 legt jetzt nur den gemeinsamen Kern fest (Ganzzahl-,
Gleitkomma-, Zeichen- und String-Literale, globale Konstanten, Klammern und die Operatoren, die Spec 10.6 aufzählt:
dieselben wie für eine Bedingung mit festem Wert in Spec 8.8); in jeder Option unten ist ein Startwert, der nicht konstant ist, zur Laufzeit berechnet.

**Klarstellung (16.11.2026):** Am 16.11.2026 hat der Besitzer das `static`-Verhalten neu angegangen und den Entwurf
`2026-11-16-static-initialization-design.md` freigegeben (im Folgenden *Entwurf vom 16.11.2026*). Die Antworten unten
mit diesem Datum kommen aus dem Gespräch dazu bzw. aus der Freigabe; Spec 10.6 (*Initialization*) ist danach neu
gegliedert. Die Fragetexte der Teile nennen Punkte von Spec 10.6 in der Fassung, in der die Teile entstanden sind (z.B.
*Reading in a starting value*, *Reading through a method*, *Writing before the line*, *Warning*, *From the start*).
Diese Punkte gibt es in der neuen Spec 10.6 nicht mehr; die Antwortzeilen nennen die neuen Punkte. Mehrere Antworten
wurden im Chat mit kürzeren Fragen gegeben, als hier stehen; dann steht unter der Antwort die vorgelegte Fassung nach
dem Protokoll der Hauptsitzung. Die Teile 15 bis 22 sind beim Eintragen der Antworten neu entstanden und offen (Teil 20
in der ersten Korrekturrunde, Teil 21 und 22 am 17.11.2026). Der Rest von Teil 4 ist am 17.11.2026 beantwortet.
- Teil 1 – Welche Startwerte sind außerdem konstant? Beispiele (`Limits.MAX` ist `static const i32 MAX = 100;`,
  `LIMIT` ist `static i32 LIMIT = 10;` derselben Klasse): `static bool v = false;`, `static Shape s = null;`,
  `static i64 w = cast<i64>(7);`, `static i32 m = Limits.MAX + 1;`, `static i32 n = LIMIT + 1;`.
  - A: Zusätzlich `true`, `false`, `null`, Casts und Felder mit `static const`, deren eigener Startwert konstant ist.
    `v`, `s`, `w`, `m` sind konstant, `n` wird zur Laufzeit berechnet. **(Empfehlung; dieselbe Liste wie für globale
    Konstanten in Spec 5.1 plus `const`-Felder, die die alte Spec als "constants" mitzählte)**
  - B: Zusätzlich nur `true`, `false`, `null` und Casts; ein Feld macht den Startwert immer zur Laufzeit berechnet.
    `v`, `s`, `w` sind konstant, `m` und `n` werden zur Laufzeit berechnet (`m` initialisiert `Limits`).
  - C: Wie A, und zusätzlich ein `static`-Feld ohne `const`, dessen eigener Startwert konstant ist. Alle fünf sind
    konstant.

  **Befund (16.11.2026, Prüfung nach Entwurf vom 16.11.2026, Abschnitt 5):** Teil 1 bleibt offen. Nach den Antworten
  vom 16.11.2026 ändert der Unterschied zwischen konstantem und zur Laufzeit berechnetem Startwert kein Verhalten
  eines mit `static` deklarierten Felds mehr: Jedes solche Feld bekommt seinen Wert, wenn die Initialisierung seiner
  Klasse seine Zeile erreicht, vorher ergibt ein Lesen auf jedem Weg außer dem direkten den Nullwert, und das direkte
  Lesen eines Felds darunter ist immer ein Fehler (Teil 2 B). Der Unterschied wirkt nur noch auf die Warnung bei
  einem `unsafe_static`-Feld mit konstantem Startwert (Spec 10.6, *unsafe_static*) und in Option C von F119 Teil 4.
  Gestrichen ist nichts; Spec 10.6 definiert den Begriff jetzt unter *unsafe_static*, Punkt *Constant starting
  values*. Der Klammersatz in Option B ("`m` initialisiert `Limits`") gilt nach Teil 4 A in jeder Option: `Limits.MAX`
  ist eine Benutzung von `Limits` (Spec 10.6, *Terms*); er unterscheidet die Optionen nicht mehr. (Am 17.11.2026
  ergänzt:) Nach der Antwort zum Rest von Teil 4 zählt ein `unsafe_static`-Feld, dessen Startwert seine eigene Klasse
  benutzt, als `static`-Feld; für ein solches Feld gilt die Warnung für einen konstanten Startwert nicht (Folgerung des
  Bauenden, siehe dort). Teil 1 wirkt damit nur noch auf `unsafe_static`-Felder, deren Startwert die eigene Klasse
  nicht benutzt.
- Teil 2 – **F36 A und die alte Spec 10.6.** F36 A (mit der Rückfrage): "Das Feld hat dann noch seinen Nullwert (`0`,
  `null` …)"; "Der Startwert eines `static`-Felds ruft direkt eine Methode derselben Klasse auf, und diese Methode
  liest ein `static`-Feld, das weiter unten steht. Die Warnung steht auf der Zeile dieses Startwerts. Beispiel:
  `static i32 a = f();` vor `static i32 b = 5;`, und `f` gibt `b` zurück. `a` ist dann 0." Die alte Spec 10.6 sagte:
  "A field whose starting value is a constant expression (literals, constants and operators on them) has its value
  from the start" und "A static field may only read the runtime-computed static fields of its own class that are
  declared above it", erlaubte also, ein Feld mit konstantem Startwert auch darunter zu lesen. Für das Lesen über eine
  Methode widerspricht F36 A dem alten Text; nach Plan, Aufgabe M0.8, Schritt 1, gilt dort die Antwort. Spec 10.6
  legt deshalb fest: Liest ein Startwert über Methoden ein `static`-Feld darunter, hat es seinen Nullwert, auch mit
  konstantem Startwert, und die Warnung gilt für jedes solche Feld darunter. Offen ist, was gilt, wenn ein Startwert
  ein Feld mit konstantem Startwert, das darunter steht, **direkt** liest (mit seinem Namen allein oder über den Namen
  der Klasse, ohne Methode); dafür gibt es keine Antwort, und der alte Text allein ergibt einen anderen Wert als
  F36 A beim Lesen über eine Methode. Beispiel: `static i32 a = b + 1;` vor `static i32 b = 5;`. (In Fix-Runde 7 von
  M0.8 ergänzt:) Teil 2 meint nur ein Lesen, das außerhalb jedes Lambdas im Startwert steht. Ob ein Lesen im Rumpf
  eines Lambdas, das im Startwert steht, ein solches direktes Lesen ist, fragt Teil 10. (In Fix-Runde 8 ergänzt:)
  Teil 2 betrifft den Fall, dass kein anderer Thread vor der Zeile in das Feld schreibt; schreibt einer, gehört das
  Lesen zu Teil 8. Teil 2 umfasst auch das direkte Lesen, nachdem dem Feld im selben Thread ein Wert geschrieben wurde,
  z.B. in (w1) aus Teil 6 mit `static i32 a = e + 1;` zwischen `x` und `e` (`setE` hat 9 geschrieben). Die Antwort zu
  Teil 9 und 11 (16.11.2026: jeder andere Leseweg ergibt vor der Zeile den Nullwert) deckt das direkte Lesen nicht.
  Für die Optionen B und C gibt es je einen weiteren Beleg: Die Frage F36 ging davon aus, dass "Spec 10.6 … einem
  `static`-Feld nur das Lesen von Feldern **darüber**" erlaubt, und der Besitzer hat sie mit A beantwortet (stützt B).
  Der Satz "Das Feld hat dann noch seinen Nullwert" aus F36 A lässt sich als Aussage über das Feld zu diesem Zeitpunkt
  lesen, nicht nur über das Lesen über eine Methode; dann hätte `b` auch beim direkten Lesen 0 (stützt C).
  - A: Erlaubt, `b` hat schon seinen Wert: `a` ist 6 (alte Spec 10.6). Nach einem Schreiben im selben Thread ergibt
    das direkte Lesen den zuletzt geschriebenen Wert (im Beispiel aus (w1): `a` ist 10). Der Wert von `b` hängt dann
    zur selben Zeit vom Leseweg ab: 5 beim direkten Lesen, 0 auf jedem anderen Weg (F36 A; Antwort zu Teil 9).
  - B: Ein Fehler auf der Zeile von `a`, wie beim Lesen eines zur Laufzeit berechneten Felds darunter, auch nach einem
    Schreiben. Weicht vom alten Wortlaut ("may only read the runtime-computed … above") ab, nicht von F36 A.
  - C: Erlaubt, `b` hat noch seinen Nullwert: `a` ist 1, wie auf jedem anderen Weg (F36 A; Antwort zu Teil 9). Nach
    einem Schreiben im selben Thread ergibt das direkte Lesen den zuletzt geschriebenen Wert (im Beispiel aus (w1):
    `a` ist 10). Weicht vom alten Wortlaut ("has its value from the start") ab, nicht von F36 A. **(Empfehlung; in
    Fix-Runde 8 von A auf C geändert: nach der Antwort zu Teil 9 und 11 hat ein Feld vor seiner Zeile dann auf jedem
    Leseweg denselben Wert)**

  **Antwort (16.11.2026, im Chat):** B. Vorgelegt war sinngemäß (nach dem Protokoll der Hauptsitzung, dort englisch
  festgehalten): `static i32 a = b + 1; static i32 b = 5;` – A: erlaubt, `a` ist 6; B: ein Compilerfehler auf der Zeile
  von `a`, wie "illegal forward reference" in Java (empfohlen); C: erlaubt, `a` ist 1, mit Warnung. Im Chat war B
  empfohlen, nicht C wie hier. Spec 10.6 (*Reading before the line*, Punkt *Direct read*) macht das direkte Lesen des
  eigenen Felds und eines mit `static` deklarierten Felds darunter zum Fehler.
  - Folgerung des Bauenden, keine Aussage des Besitzers: Das gilt auch für ein Lesen über den Namen einer Unterklasse
    von `K` (`Sub.b` nennt `b` ebenso direkt wie `K.b`; der Entwurf vom 16.11.2026, Abschnitt 4.3, sagt "Direkt mit
    Namen"), für ein Feld darunter mit zur Laufzeit berechnetem Startwert oder ohne Startwert (der Entwurf
    unterscheidet nicht nach dem Startwert) und auch, nachdem dem Feld im selben Thread ein Wert geschrieben wurde (ein
    Fehler beim Übersetzen kann nicht davon abhängen, was zur Laufzeit geschrieben wird).
- Teil 3 – Was gilt, wenn ein **anderer** Thread eine Stelle erreicht, die die Klasse initialisiert, während ihre
  Felder gerade berechnet werden? Entwurf 6.4 beschreibt: Der Thread wartet; ergibt das Warten einen Kreis aus
  Threads, ist das ein Laufzeitfehler. Entwurf 6.4 ist aber kein Sprachverhalten.
  - A: Wie Entwurf 6.4: Der andere Thread wartet, bis die Initialisierung fertig ist; warten Threads im Kreis
    aufeinander, hält das Programm mit einem Laufzeitfehler an (Spec 0.2, Fall 1). **(Empfehlung)**
  - B: Undefiniertes Verhalten (ein Data Race nach F20).

  **Antwort (16.11.2026, im Chat):** A für das Warten, aber abweichend von A: Warten Threads im Kreis aufeinander,
  hängt das Programm; es hält nicht mit einem Laufzeitfehler an. Vorgelegt war in zwei Schritten, sinngemäß (nach dem
  Protokoll der Hauptsitzung, dort englisch festgehalten):
  1. Was passiert, wenn ein anderer Thread `K` benutzt, während `K` initialisiert wird? A: Thread 2 wartet, bis `K`
     fertig initialisiert ist, danach ist `e` 5 (wie Java; hängt, wenn die Initialisierung mit `join()` auf Thread 2
     wartet) (empfohlen); B: kein Warten, Thread 2 sieht die aktuellen Werte, ungeordnet ein Data Race (F20 C);
     C: Exit-Code 70. Antwort: A. Diese Frage war im Chat als "Teil 8" bezeichnet; inhaltlich ist sie Teil 3. Mit
     ihr wurde der Sonderfall aus Teil 8 vorgelegt (siehe dort).
  2. Die Initialisierung von `K` wartet mit `join()` auf Thread 2, und Thread 2 wartet auf `K`. Der Entwurf vom
     16.11.2026 (Abschnitt 4.5) hält fest: gezeigt war "A: Das Programm hängt für immer, wie in Java" gegen "B:
     Exit-Code 70 wie Entwurf 6.4"; nach dem Protokoll der Hauptsitzung war B empfohlen. Antwort: "1 A", also A.

  Spec 10.6 (*Other threads*, Punkte *Waiting* und *Waiting in a circle*) und Spec 0.2 (*runtime error*,
  Klarstellung) enthalten das. Für eine mit `unsynced` deklarierte Klasse gilt das Warten nicht (Entwurf vom
  16.11.2026, Abschnitt 4.7; Spec 10.6, *unsynced*).
- Teil 4 – Welche weiteren Benutzungen initialisieren eine Klasse `K`? Festgelegt sind: ein `static`-Mitglied von `K`
  wird von außerhalb des Rumpfs von `K` gelesen, zugewiesen oder aufgerufen; ein Objekt von `K` oder einer Unterklasse
  wird erzeugt (F38 A). Offen sind: `&(K.s)` (Adresse eines `static`-Felds), `&(K.m)` (Zeiger auf eine statische
  Methode), ein Aufruf einer statischen Methode von `K` über einen Funktionszeiger von außerhalb, und der Startwert
  eines `unsafe_static`-Felds von `K`, der kein `static`-Feld von `K` liest (Entwurf 6.4: "Der Startwert eines
  `unsafe_static`-Felds stößt die Initialisierung seiner eigenen Klasse an").
  - A: `&(K.s)` und `&(K.m)` initialisieren `K` wie ein Lesen bzw. Aufruf; der Aufruf über einen Funktionszeiger
    initialisiert `K` ebenfalls, bevor die Methode läuft; der Startwert eines `unsafe_static`-Felds von `K`
    initialisiert `K` immer (wie Entwurf 6.4). Geschieht eine dieser Benutzungen im selben Thread von außerhalb des
    Rumpfs von `K`, während die `static`-Felder von `K` berechnet werden, hält das Programm wie in Fall 1 mit einem
    Laufzeitfehler an (Spec 10.6, *Cycles at runtime*; in Fix-Runde 8 von M0.8 ergänzt). **(Empfehlung; keine
    statische Methode läuft vor ihrer Klasse)**
  - B: Nur die festgelegten Benutzungen und das Lesen eines `static`-Felds aus einem `unsafe_static`-Startwert
    initialisieren; eine statische Methode, die über einen Funktionszeiger aufgerufen wird, kann dann noch
    nicht berechnete Felder ihrer Klasse mit dem Nullwert lesen. Während der Berechnung von `K` ist eine solche
    Benutzung kein Laufzeitfehler.

  **Antwort (16.11.2026, im Chat):** A. Vorgelegt war sinngemäß (nach dem Protokoll der Hauptsitzung, dort englisch
  festgehalten): "Was zählt als erste Benutzung?" mit dem Beispiel
  `class K { static i32 e = 5; static fn i32 get() { return e; } }` und einem `main`, das `&(K.e)` und `&(K.get)` nimmt
  und `@p` liest. A: Jede Nennung von `K` oder eines Mitglieds initialisiert `K`: `K.e` lesen oder schreiben, `K.get()`
  aufrufen, `new K()`, und auch `&(K.e)` und `&(K.get)`; `v` ist 5; Teil 7 und 14 entfallen (empfohlen). B: Nur Lesen,
  Schreiben, Aufruf und `new`, nicht das Nehmen eines Zeigers; `v` ist 0. Dabei wurde dem Besitzer gesagt, dass eine
  Benutzung von `K` von außerhalb des Rumpfs von `K` im selben Thread während der Initialisierung von `K` das Programm
  wie bisher mit Exit-Code 70 anhält; er hat nicht widersprochen, und mit Freigabe des Entwurfs vom 16.11.2026
  (Abschnitt 4.1) gilt das als seine Antwort. Spec 10.6 (*Terms*, *Initialization of a class*, *Cycles at runtime*)
  enthält das.
  - Ein Aufruf über einen Funktionszeiger nennt weder `K` noch ein Mitglied und ist deshalb keine Benutzung; der
    Entwurf vom 16.11.2026 (Abschnitt 4.3) nennt ihn als Leseweg, der den Nullwert ergibt.
  - Ob `&(K.m)` mit einer Instanzmethode `m` eine Benutzung ist, deckt die vorgelegte Frage nicht; das fragt Teil 18.
  - **Offener Rest von Teil 4** (Entwurf vom 16.11.2026, Abschnitt 5: "Stößt der Startwert eines
    `unsafe_static`-Felds von K, der kein static-Feld von K liest, die Initialisierung von K an?"; am 16.11.2026 beim
    Eintragen genauer gefasst): Initialisiert die Berechnung des Startwerts eines `unsafe_static`-Felds von `K` die
    Klasse `K`, wenn der Startwert selbst (außerhalb jedes Lambdas) kein mit `static` deklariertes Feld von `K` liest?
    Dazu gehört jede andere Benutzung von `K` während der Berechnung des Startwerts: im Startwert selbst (Aufruf einer
    statischen Methode von `K`, `new K()` oder `new` einer Unterklasse von `K`), im Rumpf eines Lambdas, das dabei
    läuft, oder im Rumpf einer Methode oder Funktion, die dabei aufgerufen wird (auch ein Lesen eines `static`-Felds
    von `K` dort). Die vorgelegte Option A (sinngemäß: jede
    Nennung von `K` oder eines Mitglieds initialisiert `K`) würde eine solche Benutzung decken; der Entwurf nennt den
    Fall aber in Abschnitt 5 als offen. Dieser Teil fragt deshalb, welche Benutzungen im Startwert eines
    `unsafe_static`-Felds `K` initialisieren. Bei `new` einer Unterklasse von `K` (und bei `new K()`, wenn `K` eine
    Oberklasse hat) gehört dazu, welche Klassen das Erzeugen des Objekts dann initialisiert. Das Lesen eines
    `static`-Felds von `K` im Startwert selbst (außerhalb jedes Lambdas) initialisiert `K` in jeder Option (Spec 10.6,
    *unsafe_static*). Beispiel
    (`Log`, `order`, `K`, `e`, `limit`, `twice`, `s`, `mark`, `twiceOf`, `Sub`, `u`, `note`, `v`, `w` sind
    Platzhalter), in drei Fassungen, je mit nur einer der drei `unsafe_static`-Zeilen: (r1) nur `limit`, (r2) nur
    `twice`, (r3) nur `s`:
    ```
    class Log {
      static i32 order = 0;
    }

    class K {
      static i32 e = mark();
      unsafe_static i32 limit = 10;            // (r1): benutzt K nicht
      unsafe_static i32 twice = twiceOf(3);    // (r2): ruft eine statische Methode von K auf
      unsafe_static Sub s = new Sub();         // (r3): erzeugt ein Objekt der Unterklasse Sub
      static fn i32 mark() { Log.order = Log.order * 10 + 1; return 7; }
      static fn i32 twiceOf(i32 x) { return x * 2; }
    }

    class Sub extends K {
      static i32 u = note();
      static fn i32 note() { Log.order = Log.order * 10 + 3; return 0; }
    }

    fn i64 main() {
      Log.order = Log.order * 10 + 2;
      i32 v = K.e;
      i32 w = Sub.u;
      return cast<i64>(Log.order);
    }
    ```
    - A: Die Berechnung jedes `unsafe_static`-Startwerts von `K` initialisiert `K` vor diesem Startwert (wie Entwurf
      6.4); danach wirkt jede Benutzung während der Berechnung wie überall sonst. Exit-Code: (r1) 123, (r2) 123,
      (r3) 132.
    - B: Nur eine Benutzung nach Spec 10.6 (*Terms*) initialisiert, wie überall sonst, auch während der Berechnung;
      `new Sub()` initialisiert zuerst `K`, dann `Sub`. Exit-Code: (r1) 213, (r2) 123, (r3) 132. **(Empfehlung;
      dieselbe Regel für jede Benutzung, Entwurf 4.1)**
    - C1: Nur das Lesen eines `static`-Felds von `K` im Startwert selbst (außerhalb jedes Lambdas) initialisiert `K`.
      Jede andere Benutzung von `K` während der Berechnung des Startwerts – im Startwert selbst, im Rumpf eines
      Lambdas, das dabei läuft, oder im Rumpf einer Methode oder Funktion, die dabei aufgerufen wird – tut es nicht;
      ein Lesen eines `static`-Felds von `K` dort ergibt dann den Nullwert seines Typs. Erzeugt die Berechnung des
      Startwerts an einer dieser Stellen ein Objekt mit `new`, initialisiert das alle Klassen, die das Erzeugen sonst
      initialisiert, außer `K` (bei `new Sub()` also `Sub`). Exit-Code: (r1) 213, (r2) 213, (r3) 321.
    - C2: Wie C1, aber das Erzeugen eines solchen Objekts während der Berechnung des Startwerts initialisiert keine
      Klasse. Exit-Code: (r1) 213, (r2) 213, (r3) 213.

    **Antwort zum offenen Rest (17.11.2026, Besitzer, im Chat):** keine der Optionen A, B, C1 und C2, sondern eine
    eigene Regel des Besitzers. Vorgelegt war das Beispiel mit (r1) bis (r3) und den Optionen A, B, C1 und C2
    (Empfehlung B). Der Besitzer, wörtlich: "Das sollte einen Compiler Warning geben, da es den vertrag von
    unsafe_static und static verstößt. Der Compiler macht damm aus dem unsafe_static ein static: unsafe_static Sub s =
    new Sub();"
    - Nachfrage zum Umfang, vorgelegt (nach dem Protokoll der Hauptsitzung wörtlich im Dialog): "Deine Regel: Benutzt
      ein unsafe_static-Startwert seine eigene Klasse K, warnt der Compiler und macht aus dem Feld ein normales
      static-Feld. Es wird dann bei der Initialisierung von K an seiner Zeile berechnet, nicht vor main. … Eine
      Benutzung, die der Compiler nicht sehen kann (über einen Funktionszeiger oder eine Funktion außerhalb von K),
      stößt K zur Laufzeit wie sonst an, in jeder Option." Optionen, sinngemäß: "Jede sichtbare" (im Startwert selbst
      und wie die Warnungen nach Teil 12 über Methoden von `K` in jeder Tiefe und über Lambdas; empfohlen), "Nur im
      Startwert", "Nur `new`". Gewählte vorgelegte Option: "Jede sichtbare (Empfehlung)" (17.11.2026).
    - Nachfrage zum Lesen, vorgelegt (nach dem Protokoll der Hauptsitzung wörtlich im Dialog): "Ein
      unsafe_static-Startwert liest direkt ein static-Feld seiner Klasse K, zum Beispiel `unsafe_static i32 x = K.e +
      1;` (oder nur `e + 1`). Bisher legt die Spec fest: Dieses Lesen stößt K an, und zwar schon vor main … Ist das
      auch eine Benutzung, die das Feld mit Warnung zu einem static-Feld macht?" Optionen, sinngemäß: "Ja, auch
      static" (Warnung, `x` wird `static` und bei der Initialisierung von `K` an seiner Zeile berechnet; die Regel gilt
      ohne Ausnahme für jede sichtbare Benutzung; empfohlen) und "Nein, wie bisher". Gewählte vorgelegte Option: "Ja,
      auch static (Empfehlung)" (17.11.2026).
    - Nachfrage zum Fall (r1) nach Prüfung 6 von M0.8 (17.11.2026), sinngemäß: Initialisiert die Berechnung des
      Startwerts eines `unsafe_static`-Felds von `K`, der `K` gar nicht benutzt, die Klasse `K` trotzdem? Vorgelegt
      mit dem Beispiel in Fassung (r1) (`Log`, `K` mit `e = mark()` und `unsafe_static i32 limit = 10;`, `Sub`,
      `main`). Optionen (nach `progress.md` wörtlich): "A: Nein (Empfehlung)" mit "K wird erst bei `K.e` in main
      initialisiert, Exit-Code 213. Passt zu deinem Entwurf vom 16.11. ("unsafe_static kennt gar keine
      Initialisierung der Klasse"). Die Spec bleibt so; der Entwurf vom 28.10. (6.4) wird angepasst." und "B: Ja, wie
      Entwurf 6.4: K schon vor main initialisiert, Exit-Code 123; Spec bekommt Ausnahme". Gewählte vorgelegte Option:
      "A: Nein (Empfehlung)" (17.11.2026).

    Spec 10.6 (*unsafe_static*, Punkt *Use of its own class*) enthält das. Im Beispiel werden `twice` (r2) und `s`
    (r3) zu `static`-Feldern mit Warnung; `limit` (r1) bleibt ein `unsafe_static`-Feld, und seine Berechnung
    initialisiert `K` nicht (Nachfrage zu (r1), Option A). Alle drei Fassungen enden mit Exit-Code 213. Folgerungen
    des Bauenden, keine Aussagen des Besitzers:
    - Ein so entstandenes `static`-Feld zählt in jeder Regel von Spec 10.6 als mit `static` deklariert (aus "Der
      Compiler macht … aus dem unsafe_static ein static"); deshalb gilt die Warnung für einen konstanten Startwert
      eines `unsafe_static`-Felds für es nicht.
    - Eine Benutzung über einen Zeiger oder einen Referenzparameter ist nach Spec 10.6 (*Terms*) keine Benutzung;
      `&(K.e)` selbst ist eine (Teil 4 A).

    Neu offen sind die Zeile der Warnung, wenn die gefundene Benutzung nicht auf der Zeile des Felds steht (Teil 21),
    und die Liste `unsafe_static(L1, L2)` eines solchen Felds (Teil 22). Ob `&(K.get)` mit einer Instanzmethode das
    Feld zu einem `static`-Feld macht, hängt an Teil 18.
- Teil 5 – Ein Objekt von `K` oder einer Unterklasse von `K` wird erzeugt, während die `static`-Felder von `K` im
  selben Thread berechnet werden. Beispiele: `class S { static S inst = make(); static fn S make() { return new S(); } }`
  und `abstract class Base2 { static Base2 unit = new Sub2(); }` mit `class Sub2 extends Base2 { }` (`S`, `Base2`,
  `Sub2` sind Platzhalter). Die alte Spec 10.6 nannte als Zyklus zur Laufzeit "A cycle the compiler cannot see (for
  example through function calls)" zwischen Feldern verschiedener Klassen; F38 A regelt das Erzeugen eines Objekts
  nur, solange die Klasse noch nicht initialisiert ist. Entwurf 6.4 prüft auch das Erzeugen eines Objekts, ist aber
  kein Sprachverhalten. Festgelegt ist nur Fall 1 (ein `static`-Mitglied von `K` wird von außerhalb erreicht).
  - A: Ein Laufzeitfehler (Spec 0.2, Fall 1), wie Entwurf 6.4. Beide Beispiele halten mit Exit-Code 70 an.
  - B: Kein Laufzeitfehler: Das Objekt wird erzeugt (sein Konstruktor läuft), danach geht die Berechnung der Felder
    weiter; `static`-Felder von `K`, die noch nicht berechnet sind, haben dabei ihren Nullwert wie nach F36 A. Beide
    Beispiele laufen, `S.inst` und `Base2.unit` zeigen danach auf das neue Objekt. **(Empfehlung; ein Objekt der
    eigenen Klasse in einem `static`-Feld ist ein übliches Muster)**

  **Antwort (16.11.2026, im Chat):** B. Vorgelegt war das Beispiel
  `class S { static S inst = make(); static fn S make() { return new S(); } }`. Der Besitzer schrieb zuerst: "So
  schreibt man kein Singleton … unendliche Rekursion … Stack overflow"; das war keine Antwort. Nach der Erklärung,
  dass die Initialisierung genau einmal läuft und `new S()` sie nicht neu startet, antwortete er: "warte ich habe dich
  falsch verstanden bei dem Singleton Option 2 B nehme ich." Option B hieß dort: `new S()` während der
  Initialisierung von `S` im selben Thread ist erlaubt, `S.inst` zeigt danach auf das Objekt, Felder, deren Zeile noch
  nicht erreicht ist, haben den Nullwert. Spec 10.6 (*Objects of the class during initialization*) enthält das für ein
  `new`, das im Rumpf der Klasse steht, wie in beiden Beispielen dieses Teils. Ob dasselbe für ein `new` außerhalb
  des Rumpfs gilt, fragt Teil 15.
- Teil 6 – (Kopf in Fix-Runde 5 von M0.8 nach dem Vorlegen umformuliert, siehe *Klarstellung* unter der Antwort)
  Während der Initialisierung von `K` wird einem mit `static` deklarierten Feld mit konstantem Startwert, das
  weiter unten steht, im selben Thread ein Wert zugewiesen, bevor die Berechnung seine Zeile erreicht hat, auf
  irgendeinem Weg, zum Beispiel durch eine Methode von `K`, durch ein Lambda, über einen Zeiger oder über einen
  Referenzparameter. Beispiele (`K`, `setE`, `readE`, `addrE`, `poke` sind Platzhalter):
  (w1) `static i32 x = setE();` vor `static i32 e = 5;` vor `static i32 g = readE();`; `setE` ist eine Methode von `K`
  und führt `e = 9; return 0;` aus, `readE` gibt `e` zurück;
  (w2) wie (w1), aber `x` ist `static i32 x = setter();` mit `static @fn i32 () setter = lambda i32 () { K.e = 9;
  return 0; };` darüber;
  (w3) (in Fix-Runde 5 von M0.8 nach dem Vorlegen geändert) wie (w1), aber `x` ist `static i32 x = poke(addrE());` mit der Methode `static fn @i32 addrE() { return &e; }`
  von `K` und der Funktion `fn i32 poke(@i32 p) { @p = 9; return 0; }` außerhalb von `K`.
  F36 A sagt "Das Feld hat dann **noch** seinen Nullwert" und setzt voraus, dass dem Feld vorher nichts zugewiesen
  wurde. Fest war vor der Antwort: Bevor die Berechnung die Zeile von `e` erreicht, ergibt im selben Thread jedes Lesen
  nach der Zuweisung 9 (Spec 6), außer einem direkten Lesen (Teil 2). Offen war, welchen Wert `e` von dem Moment an
  hat, in dem die Berechnung seine Zeile erreicht, also auch für `g` und nach der Initialisierung.
  - A: Die Zuweisung bleibt; ein Feld mit konstantem Startwert wird an seiner Zeile nicht noch einmal gesetzt. Gilt
    für jeden Weg der Zuweisung: In (w1), (w2) und (w3) ist `g` 9, und `e` ist nach der Initialisierung 9. (Spec 10.6,
    *From the start*, wie in Aufgabe M0.8 geschrieben: "has this value from the start of the program until another
    value is assigned to it"; die alte Spec 10.6 sagte nur "has its value from the start".)
  - B: Die Initialisierung setzt `e` auf seinen Startwert, wenn sie seine Zeile erreicht, wie ein zur Laufzeit
    berechnetes Feld; die Zuweisung geht verloren. Gilt für jeden Weg der Zuweisung: In (w1), (w2) und (w3) ist `g`
    5, und `e` ist nach der Initialisierung 5. **(Empfehlung; passt dazu, dass `e` nach F36 A vorher noch seinen
    Nullwert hat, also erst an seiner Zeile seinen Wert bekommt)**
  - C: (in Fix-Runde 5 von M0.8 nach dem Vorlegen genauer gefasst) B, wenn die Anweisung, die zuweist, im Rumpf
    einer Methode von `K` steht und das Feld mit seinem Namen allein oder über den Namen von `K` nennt; A bei jedem
    anderen Weg (auch bei einer Methode von `K`, die über einen Zeiger oder einen Referenzparameter zuweist). In (w1)
    ist `g` 5 und `e` danach 5, in (w2) und (w3) ist `g` 9 und `e` danach 9.

  **Antwort (13.11.2026):** B. Vorgelegt war Option B so: "B: Die Zeile setzt `e` auf 5 zurück, also sind `e` und `g`
  5 (empfohlen)" (Wortlaut siehe *Klarstellung* unten). Dass B für jeden Weg gilt, auf dem der frühere Wert geschrieben
  wurde (Methode, Lambda, Zeiger), ist eine Lesart der Hauptsitzung (des Bauenden) aus den vorgelegten Optionen: Option
  C ("B bei einer Methode, A bei Lambda oder Zeiger") war die Alternative, die B auf Methoden beschränkt hätte. Es ist
  kein Wortlaut des Besitzers. (In Fix-Runde 7 von M0.8 so gekennzeichnet; bis dahin stand die Lesart als Teil der
  vorgelegten Option B da.)

  **Klarstellung (Fix-Runde 6 von M0.8):** Dem Besitzer wurde Teil 6 am 13.11.2026 im Chat in einer kürzeren Fassung
  vorgelegt, nicht im Wortlaut oben. Das vorgelegte Beispiel war:
  ```
  class K {
    static i32 a = setE();   // setE() schreibt e = 9, bevor die Zeile von e erreicht ist
    static i32 e = 5;        // fester Startwert 5
    static i32 g = readE();  // readE() gibt e zurück
  }
  ```
  Die vorgelegten Optionen waren: A: Die 9 bleibt. B: Die Zeile setzt `e` auf 5 zurück, also sind `e` und `g` 5
  (empfohlen; B war im Chat als Empfehlung gekennzeichnet). C: B bei einer Methode, A bei Lambda oder Zeiger.
  - Das vorgelegte Beispiel hat nur einen Thread. Die Eingrenzung "im selben Thread" im Kopf von Teil 6 hat die
    Hauptsitzung (der Bauende) in Fix-Runde 5 von M0.8 vorgenommen, nach Fund I2 der Nachprüfung 4. Sie ist keine
    Entscheidung des Besitzers.
  - Ebenfalls in Fix-Runde 5, im selben Commit wie die Antwort und damit nach dem Vorlegen, wurden umformuliert: der
    Kopf von Teil 6 ("auf irgendeinem Weg", der Referenzparameter, der Satz "Fest war vor der Antwort …"), das
    Beispiel (w3) und Option C.
  - Ein Schreiben vor dem Beginn der Berechnung und ein Schreiben durch einen anderen Thread deckt die Antwort nicht;
    diese Fälle sind in Teil 7 und Teil 8 offen.
- Teil 7 – (in Fix-Runde 6 von M0.8 auf denselben Thread eingegrenzt und um den Mischfall ergänzt) Im Thread, der
  danach die `static`-Felder einer Klasse `K` berechnet, wird einem mit `static` deklarierten Feld von `K` mit
  konstantem Startwert ein Wert zugewiesen, **bevor** diese Berechnung beginnt. Das kann nur geschehen, wenn eine
  Benutzung `K` nicht initialisiert, z.B. `&(K.e)` unter Teil 4, Option B. Ein Schreiben eines anderen Threads vor dem
  Beginn gehört zu Teil 8. Beispiele (`K`, `compute`, `setE` sind Platzhalter):
  (t7a) `class K { static i32 x = compute(); static i32 e = 5; static fn i32 compute() { return 1; } }` und
  `fn i64 main() { @i32 p = &(K.e); @p = 9; i32 v = K.x; return cast<i64>(K.e); }`. `K.x` initialisiert `K` im
  Thread von `main`, die Berechnung erreicht dabei die Zeile von `e`.
  (t7b) **Mischfall:** Nach der Zuweisung vor dem Beginn wird dem Feld außerdem während der Berechnung im selben Thread
  vor seiner Zeile ein Wert zugewiesen (der Fall von Teil 6). Dasselbe `main` wie in (t7a), aber mit
  `class K { static i32 x = setE(); static i32 e = 5; static fn i32 setE() { e = 7; return 0; } }`.
  Offen ist in beiden Fällen der Wert von `e` von dem Moment an, in dem die Berechnung seine Zeile erreicht, bis ihm
  wieder etwas zugewiesen wird.
  - A: Wie Teil 6 B: Die Zeile setzt `e` auf seinen Startwert, auch im Mischfall. (t7a) und (t7b) enden mit Exit-Code
    5. **(Empfehlung; dieselbe Regel für jede Zuweisung vor der Zeile)**
  - B: Die Zeile setzt `e` nicht, wenn ihm vor dem Beginn der Berechnung ein Wert zugewiesen wurde; `e` behält den
    zuletzt zugewiesenen Wert, auch im Mischfall. (t7a) endet mit Exit-Code 9, (t7b) mit Exit-Code 7.

  **Entfällt nach Teil 4 A (16.11.2026).** Jede Benutzung von `K`, auch `&(K.e)`, initialisiert `K`; vor dem Beginn
  der Initialisierung kann deshalb niemand einem mit `static` deklarierten Feld von `K` einen Wert zuweisen. So stand
  es in der vorgelegten Option A von Teil 4 ("Teil 7 und 14 entfallen").
- Teil 8 – (in Fix-Runde 6 von M0.8 um das Schreiben vor dem Beginn, das Lesen vor einem Schreiben, den Mischfall,
  `synchronized`/`volatile` und Option C ergänzt) Ein **anderer** Thread als der, der die `static`-Felder von `K`
  berechnet, weist einem mit `static` deklarierten Feld von `K` einen Wert zu, bevor die Berechnung seine Zeile
  erreicht: während der Berechnung oder schon vor ihrem Beginn. Für (2) und (3) unten geht es um ein Feld mit
  konstantem Startwert; für (1) um ein Feld mit konstantem oder mit zur Laufzeit berechnetem Startwert (in Fix-Runde 7
  von M0.8 eingegrenzt: ein Feld ohne Startwert gehört mit F20 C zu F118 Teil 1). Schreibt der andere Thread über den
  Namen (`K.e = 9;`), gilt zuerst Teil 3. Offen ist:
  (1) welchen Wert ein Lesen vor der Zeile ergibt, auf jedem Weg (direkt, Teil 2; nur über Methoden von `K`, Spec
  10.6, *Reading through a method*; auf einem der Wege aus Teil 9, 10, 11 und 13), auch wenn das Lesen vor dem
  Schreibvorgang des anderen Threads liegt (in Fix-Runde 8 von M0.8 um das direkte Lesen ergänzt);
  (2) welchen Wert das Feld von dem Moment an hat, in dem die Berechnung seine Zeile erreicht, bis ihm wieder etwas
  zugewiesen wird;
  (3) beides auch im **Mischfall**: Der rechnende Thread weist dem Feld zusätzlich während der Berechnung vor seiner
  Zeile einen Wert zu (der Fall von Teil 6).

  Dazu gehört F20 C: Ein Data Race ist undefiniertes Verhalten. Ein Zugriff auf eine `synchronized`-Variable ist nie
  Teil eines Data Race; bei einer `volatile`-Variable ist es nur dann ein Data Race, wenn beide Zugriffe schreiben. Spec
  14 sagt heute nicht allgemein, wann ein Schreibvorgang eines anderen Threads vor einem Zugriff geordnet ist; eine
  Regel, die ein Schreiben sichtbar macht, hat Spec 14 nur für `volatile` (Spec 14.2). (Am 17.11.2026 angeglichen;
  vorher stand hier, dass Spec 14 das "noch nicht" festlege, mit Verweis auf F20 C und Aufgabe M0.11.) Die Optionen
  sagen "geordnet" in diesem Sinn. Die Beispiele nehmen an, dass `join()` ordnet (alles, was der andere Thread getan
  hat, ist vor jedem Zugriff nach `join()` geordnet) und dass ein Zugriff vor dem Start eines Threads vor jedem Zugriff
  dieses Threads geordnet ist (in Fix-Runde 7 von M0.8 ergänzt). Die Thread-API ist nur skizziert (Spec 14.1; noch nicht
  festgelegt, Spec 18); der `import` von `Thread` aus dem Modul `std.thread` ist in den Beispielen weggelassen.
  Beispiele (`K`, `startWriter`, `readE`, `setE`, `r`, `g`, `w`, `x` sind Platzhalter):
  ```
  class K {
    static i32 x = startWriter();   // ein anderer Thread schreibt 9 in e; join() wartet auf ihn
    static i32 r = readE();         // liest e nur über Methoden, vor der Zeile von e
    static i32 e = 5;
    static i32 g = readE();         // liest e nach der Zeile von e
    static fn i32 startWriter() {
      Thread t = new Thread(lambda (@i32 p) { @p = 9; }, &e);
      t.join();
      return 0;
    }
    static fn i32 readE() { return e; }
  }
  ```
  (t8a) die Klasse wie oben (geordnet, während der Berechnung);
  (t8b) wie (t8a), aber ohne `t.join();` (nicht geordnet), mit `e` als `static i32 e = 5;`, als
  `static synchronized i32 e = 5;` oder als `static volatile i32 e = 5;`;
  (t8c) wie (t8a), aber `r` steht über `x` (das Lesen liegt vor dem Start des Threads und ist damit vor dem Schreiben
  geordnet);
  (t8d) Mischfall: wie (t8a), aber zwischen `x` und `r` steht `static i32 w = setE();` mit der Methode
  `static fn i32 setE() { e = 7; return 0; }`;
  (t8e) vor dem Beginn (nur möglich, wenn `&(K.e)` die Klasse nicht initialisiert, z.B. unter Teil 4 B): die Klasse
  ohne `x` und `startWriter`, und `fn i64 main() { Thread t = new Thread(lambda (@i32 p) { @p = 9; }, &(K.e));
  t.join(); i32 v = K.r; return cast<i64>(K.g); }`;
  (t8f) direktes Lesen: wie (t8a), aber zwischen `x` und `e` steht `static i32 a = e + 1;`.
  - A: Ein Schreibvorgang des anderen Threads, der vor einem Zugriff des rechnenden Threads geordnet ist, zählt für
    diesen Zugriff wie ein Schreiben im selben Thread. Ein Lesen ergibt dann, was es nach einem Schreiben im selben
    Thread ergäbe: den zuletzt geschriebenen Wert, ein direktes Lesen nach der Antwort zu Teil 2 (unter Teil 2 B ein
    Fehler). Ohne Schreiben davor ergibt ein direktes Lesen den Wert nach der Antwort zu Teil 2, ein Lesen während der
    Berechnung des eigenen Startwerts den Wert nach der Antwort zu Teil 13, ein Lesen in einem Lambda im Startwert
    zuerst den Wert nach der Antwort zu Teil 10, und jedes andere Lesen den Nullwert (F36 A; Antwort zu Teil 9 und
    11). Für den Wert ab der
    Zeile gilt bei einem Feld mit konstantem Startwert und einem Schreiben während der Berechnung Teil 6 B (die Zeile
    setzt den Startwert), bei einem Schreiben vor dem Beginn die Antwort zu Teil 7; ein Feld mit zur Laufzeit
    berechnetem Startwert bekommt an seiner Zeile seinen berechneten Wert (Spec 10.6). Ohne
    festgelegte Reihenfolge gilt F20 C, und das Setzen an der Zeile zählt dabei als Schreiben des rechnenden Threads:
    Bei einem Feld ohne `synchronized` und `volatile` ist das ein Data Race, also undefiniertes Verhalten. Bei einem
    `synchronized`-Feld ist es keines: Ein Lesen ergibt den Wert des zeitlich letzten Schreibens davor, und ab der
    Zeile hat das Feld den Wert des zeitlich letzten der beiden Schreibvorgänge. Bei einem `volatile`-Feld ist das
    Lesen gegen das Schreiben kein Data Race, das Schreiben gegen das Setzen an der Zeile schon (beide schreiben).
    Werte: (t8a) `r` 9, `g` 5. (t8b) ohne Modifikator undefiniert; mit `synchronized` ist `r` 0 oder 9 und `g` 5 oder
    9, je nach zeitlicher Reihenfolge; mit `volatile` undefiniert. (t8c) `r` 0, `g` 5. (t8d) `r` 7, `g` 5. (t8e) `r`
    9; `g` 5 unter Teil 7 A, 9 unter Teil 7 B. (t8f) `a` 10 unter Teil 2 A und C, ein Fehler unter Teil 2 B.
    **(Empfehlung; eine Regel für jeden Thread, F20 C für den Rest)**
  - B: Jeder Schreibvorgang eines anderen Threads auf ein Feld mit konstantem Startwert während der Berechnung, bevor
    die Berechnung seine Zeile erreicht, ist undefiniertes Verhalten, auch geordnet und auch bei `synchronized` und
    `volatile`. Für einen Schreibvorgang vor dem Beginn der Berechnung und für ein Feld mit zur Laufzeit berechnetem
    Startwert gilt dasselbe wie in A. Werte: (t8a), (t8b), (t8c), (t8d) und (t8f) undefiniert (unter Teil 2 B ist
    (t8f) schon ein Fehler); (t8e) wie in A.
  - C: Die Zuweisung bleibt: Ein Schreibvorgang des anderen Threads auf ein Feld mit konstantem Startwert, der vor dem
    Erreichen der Zeile geordnet ist, wird an der Zeile nicht überschrieben; das Feld behält ab der Zeile den zuletzt
    geschriebenen Wert, auch im Mischfall. Ein Lesen vor der Zeile wie in A. Ohne festgelegte Reihenfolge und für ein
    Feld mit zur Laufzeit berechnetem Startwert wie in A. Werte: (t8a) `r` 9, `g` 9. (t8b) wie in A. (t8c) `r` 0,
    `g` 9. (t8d) `r` 7, `g` 7. (t8e) `r` 9, `g` 9. (t8f) wie in A.

  **Antwort (16.11.2026):** A, soweit vorgelegt, mit Freigabe des Entwurfs vom 16.11.2026 (Abschnitt 4.5). Vorgelegt war
  im Chat, zusammen mit der Frage, die inhaltlich Teil 3 ist (siehe dort), sinngemäß (nach dem Protokoll der
  Hauptsitzung, dort englisch festgehalten) dieser Sonderfall: Ein anderer Thread bekommt einen Zeiger auf das Feld und
  schreibt, ohne `K` zu nennen; ist das Schreiben durch `join()` geordnet, gilt es wie ein Schreiben im selben Thread
  (die Zeile setzt den Startwert), sonst ist es ein Data Race; dazu die Frage, ob das so passt. Der Besitzer hat mit A
  auf die Frage zu Teil 3 geantwortet und dem Sonderfall nicht widersprochen; mit der Freigabe des Entwurfs gilt er als
  seine Antwort. Der Entwurf sagt: "Ist sein Schreiben durch join() vor der Zeile des Felds geordnet, zählt es wie ein
  Schreiben im selben Thread: Die Zeile setzt den Startwert. Sonst gelten die Thread-Regeln: ein Data Race nach F20 C."
  Spec 10.6 (*Other threads*, Punkt *Writing without a use*) enthält das nur für `join()`. Option A dieses Teils sagt
  allgemeiner "geordnet"; ein Schreiben, das nicht über `join()`, sondern über eine Regel von Spec 14 sichtbar wird,
  deckt die Antwort nicht, das fragt Teil 20.
  - Schreibt der andere Thread über eine Benutzung von `K` (z.B. `K.e = 9;`), wartet er nach Teil 3.
  - (t8e) entfällt nach Teil 4 A, wie Teil 7. (t8f) ist nach Teil 2 B ein Fehler.
  - Welchen Wert ein Lesen ergibt, das der andere Thread ohne Benutzung von `K` ausführt (z.B. über einen Zeiger),
    deckt die Antwort nicht; das fragt Teil 17.
- Teil 9 – (in Fix-Runde 6 von M0.8 um das Lambda im Rumpf einer Methode und den Aufruf über einen Funktionszeiger
  ergänzt) Was ergibt ein Lesen eines mit `static` deklarierten Felds mit konstantem Startwert während der
  Berechnung der `static`-Felder seiner Klasse, bevor die Berechnung seine Zeile erreicht hat und bevor ihm ein Wert
  zugewiesen wurde, wenn das Lesen weder direkt (Teil 2) noch nur über Methoden von `K` geschieht? Nur über Methoden
  von `K` liest ein Startwert nach Spec 10.6 (*Reading through a method*), wenn eine Kette von Aufrufen, die Methoden
  von `K` nennen (nicht über einen Funktionszeiger) und nicht im Rumpf eines Lambdas stehen, zu einer Methode von `K`
  führt, deren Rumpf selbst das Feld mit seinem Namen allein oder über den Namen von `K` liest, nicht in einem Lambda
  darin; dafür legt F36 A den Nullwert fest. Teil 9 betrifft den Fall, dass kein anderer Thread vor der Zeile in das
  Feld schreibt; schreibt einer, gehört das Lesen zu Teil 8. Ein Lesen im Rumpf eines Lambdas, das im Startwert steht,
  gehört nur dann zu Teil 9, wenn es nach der Antwort zu Teil 10 kein Lesen des Startwerts ist (in Fix-Runde 7 von M0.8
  ergänzt). Beispiele: über einen Zeiger, in einem Lambda (auch in einem Lambda im Rumpf einer Methode von `K`), in
  einer Funktion außerhalb von `K` (über einen Zeiger oder einen Referenzparameter; liest sie das Feld über den Namen
  von `K`, hält das Programm nach Spec 10.6, *Cycles at runtime*, an), in einer Methode von `K`, die das Feld über
  einen Zeiger liest, oder in einer Methode von `K`, die über einen Funktionszeiger aufgerufen wird (steht dieser
  Aufruf außerhalb des Rumpfs von `K`, gilt zuerst Teil 4) (Klammern in Fix-Runde 8 von M0.8 ergänzt):
  `fn i32 peek(@i32 p) { return @p; }` und `class K { static i32 y = peek(addrE()); static i32 z = readE(); static i32
  e = 5; static fn @i32 addrE() { return &e; } static fn i32 readE() { return e; } }`. Nach F36 A ist `z` 0. Bis zur
  Fix-Runde 5 von M0.8 hätte die alte Regel "has its value from the start" für `y` 5 ergeben, zur selben Zeit wie 0
  für `z`; deshalb ist der Fall jetzt offen. Beispiel mit einem Lambda im Rumpf einer Methode (`L`, `v`, `viaLambda`,
  `r` sind Platzhalter; das Lambda nennt das Feld als `L.e`, damit das Beispiel nicht von F127 abhängt):
  ```
  class L {
    static i32 v = viaLambda();
    static i32 e = 5;
    static fn i32 viaLambda() {
      @fn i32 () r = lambda i32 () { return L.e; };   // das Lambda liest e, nicht der Rumpf von viaLambda selbst
      return r();
    }
  }
  ```
  Ob es bei `v` eine Warnung gibt, fragt Teil 12; ein Feld mit zur Laufzeit berechnetem Startwert fragt Teil 11 (beides
  in Fix-Runde 7 von M0.8 aus Teil 9 herausgelöst).
  - A: Der Startwert: `y` ist 5, `v` ist 5 (alte Spec 10.6, "has its value from the start"). Der Wert von `e` hängt
    dann zur selben Zeit vom Leseweg ab.
  - B: Der Nullwert: `y` ist 0, `v` ist 0, wie beim Lesen über Methoden nach F36 A; vor seiner Zeile ergibt jedes
    Lesen des Felds auf einem der Wege dieses Teils, dem noch nichts zugewiesen wurde, den Nullwert. Das direkte Lesen
    bleibt bei Teil 2. **(Empfehlung; ein Feld hat zu einer Zeit nur einen Wert)**

  **Antwort (16.11.2026, im Chat, zusammen mit Teil 11):** "Jeder Weg", also B. Vorgelegt war die Frage sinngemäß so
  (nach dem Protokoll der Hauptsitzung): Gilt die garantierte 0 nur beim Lesen über eine Methode der Klasse (F36 A),
  oder bei jedem Leseweg? "Jeder Leseweg" hieß: Wer `e` vor seiner Zeile über einen Zeiger, ein Lambda oder eine
  Funktion außerhalb von `K` liest, bekommt ebenfalls 0; das gilt für `static i32 e = 5;` ebenso wie für `static i32 e = compute();`. Die Optionen waren "Jeder Weg" (die
  meisten Unterfälle von F124 entfallen, Teil 9 und 11; empfohlen) und "Nur die Methode" (die anderen Wege bleiben
  offene Fragen). Vorher wurde dem Besitzer gesagt, dass das zur Laufzeit praktisch nichts kostet: Der Lader setzt
  `static`-Felder auf 0, jede Zeile kostet einen Speicherbefehl, und ein konstanter Startwert kann nicht fest im
  Programmabbild stehen.
  - Die Antwort deckt nicht: das direkte Lesen (Teil 2); ob ein Lesen in einem Lambda im Startwert ein direktes Lesen
    ist (Teil 10); das Lesen während der Berechnung des eigenen Startwerts (Teil 13); ein Lesen vor dem Beginn der
    Berechnung (Teil 14); ein Feld ohne Startwert (F118 Teil 1); ein Schreiben vor dem Beginn und die Mischfälle
    (Teil 7); jeden Fall mit einem anderen Thread (Teil 8); die Warnungen (Teil 12). Diese Teile bleiben offen.
  - Folgerung des Bauenden, keine Aussage des Besitzers: Liest eine Funktion außerhalb von `K` das Feld über den Namen
    von `K`, hält das Programm schon nach Spec 10.6 (*Cycles at runtime*, Fall 1) an; die Antwort gibt den Wert der
    Wege, auf denen das Programm nicht vorher anhält.
- Teil 10 – (neu in Fix-Runde 7 von M0.8) Ist ein Lesen im Rumpf eines Lambdas, das im Startwert eines `static`-Felds
  steht, ein Lesen dieses Startwerts? Spec 10.6 (*Reading in a starting value*) macht es zum Fehler, wenn der
  Startwert mit dem Namen allein oder über den Namen von `K` das eigene Feld oder ein zur Laufzeit berechnetes Feld
  darunter liest, und lässt für ein Feld mit konstantem Startwert darunter offen, ob das erlaubt ist (Teil 2). Spec
  10.6 (*Reading through a method*) sagt, ein Lesen im Rumpf eines Lambdas führt das Lambda aus. Beides zusammen hat
  zwei Lesarten. (In Fix-Runde 8 von M0.8 ergänzt:) Dieselbe Frage stellt sich für zwei weitere Regeln, die
  danach fragen, was ein Startwert "nennt" bzw. "liest": Spec 10.6, *Cycles at compile time* ("names the next field of
  the cycle directly"), und bei `unsafe_static` *Order* ("names another `unsafe_static` field directly") und die Regel,
  dass die Klasse eines `static`-Felds, das ein `unsafe_static`-Startwert liest, zuerst initialisiert wird. Teil 10
  fragt für alle drei Regeln zusammen. Beispiele (`K`, `y`, `getB`, `u`, `b`, `e`, `run`, `compute` sind
  Platzhalter; das Lambda nennt die Felder über `K`, damit die Beispiele nicht von F127 abhängen):
  ```
  class K {
    static i32 y = run(lambda i32 () { return K.b; });   // läuft während der Berechnung, vor der Zeile von b
    static @fn i32 () getB = lambda i32 () { return K.b; };   // wird hier nicht aufgerufen
    static i32 u = run(lambda i32 () { return K.e; });   // e hat einen konstanten Startwert
    static i32 b = compute();
    static i32 e = 5;
    static fn i32 run(@fn i32 () f) { return f(); }
    static fn i32 compute() { return 7; }
  }
  ```
  Beispiel zum Zyklus (`P`, `Q`, `f`, `y`, `call` sind Platzhalter):
  ```
  fn i32 call(@fn i32 () g) { return g(); }
  class P { static @fn i32 () f = lambda i32 () { return Q.y; }; }
  class Q { static i32 y = call(P.f); }
  fn i64 main() { return cast<i64>(Q.y); }
  ```
  - A: Ja. Das Lesen zählt als Lesen des Startwerts, wie wenn `K.b` bzw. `K.e` außerhalb des Lambdas stünde. `y` und
    `getB` sind Fehler auf ihrer Zeile (zur Laufzeit berechnetes Feld darunter), auch `getB`, obwohl das Lambda dort
    nicht während der Berechnung läuft. Für `u` gilt die Antwort zu Teil 2. Der Name `Q.y` im Lambda nennt `Q.y`
    direkt: `P.f` und `Q.y` bilden einen Zyklus, ein Fehler auf beiden Zeilen. Bei `unsafe_static` zählt ein Name im
    Lambda für die Reihenfolge, und eine Klasse, deren `static`-Feld das Lambda liest, wird vor der Berechnung des
    Startwerts initialisiert.
  - B: Nein. Das Lesen gehört zum Lambda, nicht zum Startwert; *Reading in a starting value* gilt dafür nicht, und
    es gibt keinen Fehler. `getB` ist gültig, und ein Aufruf des Lambdas aus `K.getB` nach der Initialisierung
    ergibt 7. Läuft das Lambda während der Berechnung vor der Zeile des gelesenen Felds, ergibt das Lesen nach der
    Antwort zu Teil 9 und 11 den Nullwert: `y` und `u` sind 0. Liest das Lambda das Feld, dessen Startwert es ist,
    gilt Teil 13. Zum Zyklus: kein Fehler beim Übersetzen; `Q.y` in `main` initialisiert `Q`, `call(P.f)`
    initialisiert `P`, und das Lambda erreicht `Q.y` von außerhalb des Rumpfs von `Q`, während `Q` im selben Thread
    berechnet wird: Laufzeitfehler, Exit-Code 70 (Spec 10.6, *Cycles at runtime*). Bei `unsafe_static` zählt ein Name
    im Lambda nicht für die Reihenfolge, und eine Klasse wird erst initialisiert, wenn das Lambda läuft und sie nach
    den gewöhnlichen Regeln erreicht. **(Empfehlung; ein Lambda läuft oft erst nach der Initialisierung, und ein Fehler
    träfe auch solche Lambdas wie `getB`)**

  **Antwort (16.11.2026, im Chat):** B. Vorgelegt war sinngemäß (nach dem Protokoll der Hauptsitzung, dort englisch
  festgehalten): `getB` = ein Lambda, das `K.b` liest und später läuft, und `y = run(…)` mit einem Lambda, das `K.b`
  liest und sofort läuft, beide über `static i32 b = 5;`. A: zählt als direktes Lesen, beide sind Compilerfehler; B: ein
  Lambda ist ein Umweg wie eine Methode: `getB` ist gültig (später 5), `y` ist 0, weil das Lambda vor der Zeile von `b`
  läuft, mit Warnung (empfohlen); dieselbe Entscheidung für die Zyklus-Erkennung: Namen nur in Lambdas ergeben keinen
  Zyklusfehler beim Übersetzen, ein Zyklus zur Laufzeit hält mit Exit-Code 70 an. Der Entwurf vom 16.11.2026 (Abschnitt
  4.3) sagt: "Ein Lambda ist ein Umweg und kein direktes Lesen, auch wenn es im Startwert steht" und "Für die
  Zyklus-Erkennung beim Übersetzen zählen Namen in Lambdas nicht". Spec 10.6 (*Reading before the line*, *Cycles at
  compile time*) enthält das. `unsafe_static` war im Chat nicht genannt. Dass ein Name im Lambda auch für die
  Reihenfolge der `unsafe_static`-Felder nicht zählt und ein Lesen im Lambda kein Lesen des `unsafe_static`-Startwerts
  ist (Spec 10.6, *unsafe_static*), ist eine Folgerung des Bauenden aus diesen beiden allgemeinen Sätzen: Ein Zyklus der
  `unsafe_static`-Reihenfolge ist ein Fehler beim Übersetzen, also eine Zyklus-Erkennung beim Übersetzen. Ob ein Lambda,
  das während der Berechnung eines `unsafe_static`-Startwerts von `K` läuft und `K` benutzt, `K` initialisiert, gehörte
  zum Rest von Teil 4; nach dessen Antwort vom 17.11.2026 macht ein solches Lambda im Startwert das Feld (mit Warnung)
  zu einem `static`-Feld.
- Teil 11 – (neu in Fix-Runde 7 von M0.8) Was ergibt ein Lesen eines mit `static` deklarierten Felds mit zur Laufzeit
  berechnetem Startwert während der Berechnung der `static`-Felder seiner Klasse, bevor die Berechnung seine Zeile
  erreicht hat und bevor ihm ein Wert zugewiesen wurde, wenn das Lesen weder nur über Methoden von `K` geschieht
  (F36 A: Nullwert) noch ein Fehler nach Spec 10.6 (*Reading in a starting value*) ist? Wege: über einen Zeiger, in
  einem Lambda im Rumpf einer Methode von `K`, in einem Lambda im Startwert (nur unter Teil 10 B), in einer Funktion
  außerhalb von `K` (über einen Zeiger oder einen Referenzparameter; über den Namen von `K` hält das Programm nach
  Spec 10.6, *Cycles at runtime*, an) oder in einer Methode von `K`, die über einen Funktionszeiger aufgerufen wird
  (steht dieser Aufruf außerhalb des Rumpfs von `K`, gilt zuerst Teil 4). Das Lesen während der Berechnung des
  eigenen Startwerts gehört zu Teil 13 (Klammern und Satz in Fix-Runde 8 von M0.8 ergänzt). Kein anderer Thread
  schreibt vor der Zeile in das Feld (sonst Teil 8). Ein Feld ohne Startwert gehört zu F118 Teil 1. Beispiel (`M`,
  `y`, `w`, `b`, `addrB`, `viaLambda`, `compute`, `r` sind Platzhalter; `peek` wie in Teil 9):
  ```
  class M {
    static i32 y = peek(addrB());        // über einen Zeiger
    static i32 w = viaLambda();          // in einem Lambda im Rumpf einer Methode
    static i32 b = compute();
    static fn @i32 addrB() { return &b; }
    static fn i32 viaLambda() {
      @fn i32 () r = lambda i32 () { return M.b; };
      return r();
    }
    static fn i32 compute() { return 7; }
  }
  ```
  - A: Der Nullwert, wie beim Lesen nur über Methoden nach F36 A: `y` und `w` sind 0. **(Empfehlung; dann hat ein
    Feld vor seiner Zeile für jeden Leseweg denselben Wert)**
  - B: Undefiniertes Verhalten, wie ein Lesen vor der ersten Zuweisung nach F118 Teil 1, Option B: `y` und `w` sind
    undefiniert.

  **Antwort (16.11.2026, im Chat, zusammen mit Teil 9):** "Jeder Weg", also A. Die vorgelegte Frage steht unter der
  Antwort zu Teil 9; was die Antwort nicht deckt, steht dort ebenfalls.
- Teil 12 – (neu in Fix-Runde 7 von M0.8, aus Teil 9 herausgelöst; in Fix-Runde 8 um das Lambda im Startwert und das
  Feld ohne Startwert erweitert und nach der Antwort zu Teil 9 und 11 neu gefasst) Gibt es eine Warnung in diesen
  zwei Fällen?
  (1) Der Startwert eines `static`-Felds ruft eine Methode von `K` direkt auf, und ein Lambda im Rumpf dieser Methode
  liest ein mit `static` deklariertes Feld von `K`, das unter dem Feld steht. Beispiele: `v` in `class L` (Teil 9,
  Feld mit konstantem Startwert) und `w` in `class M` (Teil 11, Feld mit zur Laufzeit berechnetem Startwert).
  (2) Ein Lambda im Startwert selbst liest ein solches Feld darunter, und das Lesen ist nach der Antwort zu Teil 10
  kein direktes Lesen (nur unter Teil 10 B). Beispiele: `y` und `u` in `class K` aus Teil 10.
  Spec 10.6 (*Warning*) warnt nur, wenn der Rumpf der Methode selbst liest (F36 A: "der Compiler warnt, wenn er es
  direkt sieht"), und nennt beide Fälle "not fixed yet". Nach der Antwort zu Teil 9 und 11 ergibt das Lesen in beiden
  Fällen den Nullwert, wenn das Feld einen Startwert hat. Jede Option gilt für jedes mit `static` deklarierte Feld
  darunter, auch für eines ohne Startwert (dessen Wert F118 Teil 1 fragt).
  - A: Keine Warnung, weder in (1) noch in (2).
  - B: Eine Warnung auf der Zeile des lesenden Felds nur in (1), wie bei einem Lesen im Rumpf der Methode selbst: bei
    `v` und `w`, nicht bei `y` und `u`.
  - C: Eine Warnung auf der Zeile des lesenden Felds in (1) und in (2): bei `v`, `w`, `y` und `u`. **(Empfehlung; in
    beiden Fällen steht das Lesen im Quelltext des Startwerts bzw. der direkt aufgerufenen Methode, und es ergibt den
    Nullwert, vor dem F36 A warnt)**

  **Antwort (16.11.2026, im Chat):** C. Vorgelegt war sinngemäß (nach dem Protokoll der Hauptsitzung, dort englisch
  festgehalten): `v1 = getE()` (die Methode liest `e`), `v2 = viaLambda()` (die Methode ruft ein Lambda, das `e` liest),
  `v3 = outer()` (die Methode ruft eine weitere Methode, die `e` liest), alle über `static i32 e = 5;`, alle 0. A: nur
  (1); B: (1) und (2); C: (1), (2) und (3): Der Compiler folgt allen Aufrufen innerhalb von `K` in jeder Tiefe, Lambdas
  eingeschlossen; keine Warnung über Zeiger oder Funktionen außerhalb von `K` (empfohlen). Die Warnung für ein Lambda im
  Startwert, das vor der Zeile läuft (`y` und `u` aus Teil 10), stand in der vorgelegten Option B von Teil 10. Spec 10.6
  (*Warnings*) enthält das. Damit warnt der Compiler auch bei einem Lesen über eine weitere Methode (`c` im Beispiel von
  Spec 10.6); das ändert die Rückfrage zu F36 ("ruft direkt eine Methode") für die Warnung.
  - Ob es eine Warnung gibt, wenn das Lambda der ganze Startwert ist und während der Initialisierung nicht läuft
    (`getB` aus Teil 10), deckt die Antwort nicht: Im Chat hieß es bei Teil 10 B nur "`getB` ist gültig (später 5)",
    die Warnung war nur für `y` genannt. Das fragt Teil 19.
  - Ob es eine Warnung gibt, wenn ein Startwert sein eigenes Feld auf einem anderen Weg als über eine direkt
    aufgerufene Methode liest, fragt Teil 16.
- Teil 13 – (neu in Fix-Runde 8 von M0.8) Was ergibt ein Lesen eines mit `static` deklarierten Felds mit zur Laufzeit
  berechnetem Startwert im selben Thread, während sein **eigener** Startwert berechnet wird und bevor ihm ein Wert
  geschrieben wurde, wenn das Lesen kein Fehler nach Spec 10.6 (*Reading in a starting value*) ist? Spec 10.6 legt den
  Nullwert für ein Lesen "before the computation reaches the line" fest (Antwort zu Teil 9 und 11; F36 A nur für ein
  Feld **darunter**). Ob die Berechnung die Zeile eines Felds schon erreicht hat, während sie dessen Startwert
  berechnet, sagt die Spec nicht; die Antwort zu Teil 9 und 11 nennt den Fall nicht. Kein anderer Thread schreibt
  (sonst Teil 8). Beispiele (`K`, `a`, `getA`, `c`, `addrC`, `y`, `run` sind Platzhalter, `peek` wie in Teil 9, `run`
  wie in Teil 10):
  ```
  class K {
    static i32 a = getA();                               // liest a nur über Methoden
    static i32 c = peek(addrC());                        // liest c über einen Zeiger
    static i32 y = run(lambda i32 () { return K.y; });   // liest y in einem Lambda (nur unter Teil 10 B kein Fehler)
    static fn i32 getA() { return a; }
    static fn @i32 addrC() { return &c; }
    static fn i32 run(@fn i32 () f) { return f(); }
  }
  ```
  Ob es dann eine Warnung gibt, gehört zu diesem Teil.
  - A: Der Nullwert, wie vor der Zeile: `a`, `c` und `y` sind 0. Eine Warnung auf der Zeile des Felds, wenn der
    Startwert eine Methode direkt aufruft, deren Rumpf selbst das Feld liest (bei `a`), wie in Spec 10.6
    (*Warning*). **(Empfehlung; dann ergibt ein Feld, dem noch nichts geschrieben wurde, bis zu seinem Wert auf jedem
    Weg den Nullwert, wie nach der Antwort zu Teil 9 und 11)**
  - B: Undefiniertes Verhalten: `a`, `c` und `y` sind undefiniert. Warnung wie in A.
  - C: Ein Laufzeitfehler (Spec 0.2, Fall 1): Das Programm hält mit Exit-Code 70 an, sobald ein solches Lesen
    geschieht. Keine Warnung.

  **Antwort (16.11.2026):** A, mit Freigabe des Entwurfs vom 16.11.2026 (Abschnitt 4.3: "Ein Feld liest sich über eine
  Methode selbst, während sein eigener Startwert berechnet wird. Beispiel: `static i32 a = getA();`, wobei `getA()` `a`
  zurückgibt. Das ergibt 0, mit Warnung."). Im Chat war der Vorschlag sinngemäß (nach dem Protokoll der Hauptsitzung,
  dort englisch festgehalten) so gezeigt: Lesen des eigenen Felds über eine Methode während der eigenen Berechnung
  ergibt 0, mit Warnung; der Besitzer hat nicht widersprochen. Spec 10.6 (*Reading before the line*, Punkt *Zero value*;
  *Warnings*, Punkt *The field itself*) enthält das: `a`, `c` und `y` sind 0, eine Warnung gibt es bei `a`. Ob es bei
  `y` (Lesen in einem Lambda) und bei einem Lesen über eine weitere Methode eine Warnung gibt, deckt Option A nicht
  eindeutig; das fragt Teil 16. `c` liest über einen Zeiger; dafür gibt es nach Teil 12 C keine Warnung.
- Teil 14 – (neu in Fix-Runde 8 von M0.8) Welchen Wert hat ein mit `static` deklariertes Feld mit konstantem
  Startwert, **bevor** die Berechnung der `static`-Felder seiner Klasse beginnt und bevor ihm ein Wert geschrieben
  wurde? Ein Lesen ist dann nur möglich, wenn
  eine Benutzung die Klasse nicht initialisiert (z.B. `&(K.e)` unter Teil 4 B). Bis Fix-Runde 8 legte Spec 10.6
  (*From the start*) nach der alten Spec 10.6 ("has its value from the start") den Startwert fest. Die Antwort zu
  Teil 9 und 11 sagt für ein Lesen vor der Zeile während der Berechnung den Nullwert; ob sie auch für die Zeit vor dem
  Beginn der Berechnung gilt, sagt sie nicht, denn die vorgelegte Frage betraf das Lesen während der Initialisierung.
  Beispiel (`K`, `x`, `e`, `compute` sind Platzhalter):
  `class K { static i32 x = compute(); static i32 e = 5; static fn i32 compute() { return 1; } }` und
  `fn i64 main() { @i32 p = &(K.e); i32 v = @p; i32 w = K.x; return cast<i64>(v); }`.
  - A: Der Startwert, wie in der alten Spec 10.6: Das Programm endet mit Exit-Code 5. Das Feld hat dann vor dem
    Beginn 5, während der Berechnung vor seiner Zeile 0 und ab seiner Zeile wieder 5.
  - B: Der Nullwert: Das Programm endet mit Exit-Code 0. Das Feld hat vor seiner Zeile immer 0 und bekommt seinen
    Startwert erst, wenn die Berechnung seine Zeile erreicht. **(Empfehlung; ein Wert für die ganze Zeit vor der
    Zeile; passt dazu, dass der Startwert erst an der Zeile gespeichert wird)**

  **Entfällt nach Teil 4 A (16.11.2026).** Jede Benutzung von `K`, auch `&(K.e)`, initialisiert `K`; vor dem Beginn
  der Initialisierung kann deshalb niemand ein mit `static` deklariertes Feld von `K` lesen. So stand es in der
  vorgelegten Option A von Teil 4 ("Teil 7 und 14 entfallen").
- Teil 15 – (neu am 16.11.2026, beim Eintragen des Entwurfs vom 16.11.2026) Ein Objekt von `K` oder einer
  Unterklasse von `K` wird mit `new` erzeugt, während `K` im selben Thread initialisiert wird, und das `new` steht
  **außerhalb** des Rumpfs von `K`. Der Entwurf vom 16.11.2026 sagt in Abschnitt 4.1: "Benutzt derselbe Thread K von
  außerhalb des Rumpfs von K, während K initialisiert wird, hält das Programm mit Exit-Code 70 an"; `new K()` und
  `new` einer Unterklasse sind dort Benutzungen. In Abschnitt 4.6 (Antwort zu Teil 5) sagt er: "Wird ein Objekt von K
  erzeugt, während K im selben Thread initialisiert wird, ist das erlaubt", mit einem Beispiel, in dem das `new` im
  Rumpf von `K` steht. Für ein `new` außerhalb des Rumpfs gelten beide Sätze, und sie ergeben Verschiedenes.
  Spec 10.6 legt nur den Fall im Rumpf fest (*Objects of the class during initialization*). Beispiel (`K`, `make`,
  `inst`, `Base2`, `Sub2`, `Factory`, `makeSub`, `unit` sind Platzhalter):
  ```
  fn K make() { return new K(); }                     // steht außerhalb des Rumpfs von K

  class K {
    static K inst = make();
  }

  abstract class Base2 {
    static Base2 unit = Factory.makeSub();
  }

  class Sub2 extends Base2 { }

  class Factory {
    static fn Base2 makeSub() { return new Sub2(); }  // steht außerhalb des Rumpfs von Base2
  }

  fn i64 main() {
    K k = K.inst;
    Base2 b = Base2.unit;
    return 0;
  }
  ```
  - A: Wie jede andere Benutzung von außerhalb des Rumpfs (Abschnitt 4.1): Das Programm hält mit einem Laufzeitfehler
    an (Exit-Code 70), schon bei `K.inst`. Abschnitt 4.6 gilt nur für ein `new` im Rumpf von `K`. **(Empfehlung; eine
    Regel für jede Benutzung von außerhalb, und das Beispiel aus Teil 5 steht im Rumpf)**
  - B: Wie im Rumpf (Abschnitt 4.6): Die Objekte werden erzeugt, die Initialisierung von `K` bzw. `Base2` beginnt
    nicht neu, `K.inst` und `Base2.unit` zeigen danach auf die neuen Objekte. Das Programm endet mit Exit-Code 0.
- Teil 16 – (neu am 16.11.2026) Gibt es eine Warnung, wenn ein Startwert sein **eigenes** Feld auf einem anderen Weg
  liest als über eine direkt aufgerufene Methode? Nach Teil 13 A ergibt ein solches Lesen den Nullwert, und es gibt
  eine Warnung, "wenn der Startwert eine Methode direkt aufruft, deren Rumpf selbst das Feld liest". Nach Teil 12 C
  folgt der Compiler für ein Feld **darunter** allen Aufrufen von Methoden der Klasse in jeder Tiefe, Lambdas
  eingeschlossen; für das eigene Feld sagt Teil 12 nichts. Teil 13 A nennt die Warnung nur für den direkten Aufruf und
  verweist dabei auf die Warnregel der Spec, die seit Teil 12 C weiter reicht. Beispiel (`K`, `a`, `y`, `outer`,
  `getA`, `run` sind Platzhalter):
  ```
  class K {
    static i32 a = outer();                              // liest a über eine weitere Methode
    static i32 y = run(lambda i32 () { return K.y; });   // liest y in einem Lambda
    static fn i32 outer() { return getA(); }
    static fn i32 getA() { return a; }
    static fn i32 run(@fn i32 () f) { return f(); }
  }
  ```
  In beiden Optionen sind `a` und `y` 0 (Teil 13 A).
  - A: Eine Warnung auf der Zeile von `a` und auf der Zeile von `y`: Für das eigene Feld sucht der Compiler wie für
    ein Feld darunter (Teil 12 C). **(Empfehlung; dieselbe Suche für jedes Feld, das vor seiner Zeile gelesen wird)**
  - B: Keine Warnung bei `a` und `y`: Für das eigene Feld warnt der Compiler nur, wenn der Startwert eine Methode
    direkt aufruft, deren Rumpf selbst das Feld liest (Wortlaut von Teil 13 A).
- Teil 17 – (neu am 16.11.2026) Welchen Wert ergibt ein Lesen, das ein **anderer** Thread ohne Benutzung von `K` (z.B.
  über einen Zeiger) ausführt, während `K` initialisiert wird und bevor das gelesene Feld seinen Wert bekommt? Der
  Entwurf vom 16.11.2026 regelt in Abschnitt 4.5 nur das Schreiben eines anderen Threads über einen Zeiger (Teil 8 A:
  durch `join()` geordnet wie im selben Thread, sonst ein Data Race nach F20 C) und in Abschnitt 4.3 das Lesen im
  selben Thread. Wie in Teil 8 ist die Thread-API nur skizziert (Spec 14.1, Spec 18), und der `import` von `Thread`
  ist weggelassen; "geordnet" ist wie in Teil 8 gemeint. Beispiel (`K`, `r`, `x`, `e`, `startReader`, `t`, `p`, `out`
  sind Platzhalter):
  ```
  class K {
    static i32 r = 0;
    static i32 x = startReader();
    static i32 e = 5;
    static fn i32 startReader() {
      Thread t = new Thread(lambda (@i32 p, @i32 out) { @out = @p; }, &e, &r);   // der andere Thread liest e
      t.join();
      return r;                                                                  // was der andere Thread gelesen hat
    }
  }

  fn i64 main() {
    return cast<i64>(K.x);
  }
  ```
  - A: Wie ein Lesen im selben Thread, wenn das Lesen geordnet ist: Ist es vor dem Moment geordnet, in dem `e` seinen
    Wert bekommt (im Beispiel durch `t.join()`), ergibt es den Nullwert bzw. den Wert, den der rechnende Thread zuletzt
    vorher geschrieben hat. Ohne festgelegte Reihenfolge gelten die Thread-Regeln, und der Moment, in dem `e` seinen
    Wert bekommt, zählt als Schreiben des rechnenden Threads: bei einem Feld ohne `synchronized` und ohne `volatile`
    ist das ein Data Race, also undefiniertes Verhalten (F20 C). Im Beispiel ist `x` 0, das Programm endet mit
    Exit-Code 0. **(Empfehlung; dieselbe Regel wie für das Schreiben ohne Benutzung nach Teil 8 A)**
  - B: Undefiniertes Verhalten, auch wenn das Lesen geordnet ist: Ein anderer Thread darf ein Feld von `K` vor dessen
    Zeile nicht ohne Benutzung von `K` lesen. Im Beispiel ist das Programm undefiniert.
- Teil 18 – (neu am 16.11.2026) Ist `&(K.m)` mit einer **Instanzmethode** `m` (F9 A: ein Zeiger, dessen erster Parameter
  vom Typ `K` ist) eine Benutzung, die `K` initialisiert? Teil 4 A nennt `&(K.e)` und `&(K.get)` mit einer statischen
  Methode `get`; die Frage zu Teil 4 betraf nur Zeiger auf statische Methoden. Die vorgelegte Option A von Teil 4
  (sinngemäß: jede Nennung von `K` oder eines Mitglieds initialisiert `K`) würde eine Instanzmethode decken; der
  Entwurf vom 16.11.2026 benutzt in Abschnitt 4.1 den Platzhalter `m` aber zuvor für eine statische Methode
  (`K.m()`). Dieser Teil fragt deshalb, ob Teil 4 A auch für eine Instanzmethode gilt. (Am 17.11.2026 ergänzt:) Nach
  der Antwort zum Rest von Teil 4 entscheidet die Antwort auf diesen Teil auch, ob `&(K.get)` im Startwert eines
  `unsafe_static`-Felds von `K` dieses Feld zu einem `static`-Feld macht (mit Warnung).
  Beispiel (`Log`, `order`, `K`, `e`, `get`, `mark`, `p`, `k` sind Platzhalter):
  ```
  class Log {
    static i32 order = 0;
  }

  class K {
    static i32 e = mark();
    fn i32 get() { return 1; }
    static fn i32 mark() { Log.order = Log.order * 10 + 1; return 7; }
  }

  fn i64 main() {
    @fn i32 (K) p = &(K.get);                // ein Zeiger auf die Instanzmethode get
    Log.order = Log.order * 10 + 2;
    K k = new K();
    return cast<i64>(Log.order);
  }
  ```
  - A: Ja, wie `&(K.m)` mit einer statischen Methode: `&(K.get)` initialisiert `K`, `mark` läuft vor der Zeile mit
    `* 10 + 2`. Das Programm endet mit Exit-Code 12. **(Empfehlung; Teil 4 A, sinngemäß: jede Nennung von `K` oder
    eines Mitglieds)**
  - B: Nein. Ein solcher Zeiger lässt sich nur mit einem Objekt aufrufen, und das Erzeugen des Objekts initialisiert
    `K`. Hier initialisiert erst `new K()` die Klasse; das Programm endet mit Exit-Code 21.
- Teil 19 – (neu am 16.11.2026) Gibt es eine Warnung, wenn ein Lambda, das der **ganze** Startwert eines Felds ist,
  ein Feld darunter liest? Ein solches Lambda wird während der Initialisierung nicht aufgerufen, nur gespeichert. Im
  Chat hieß es bei Teil 10 B: "`getB` ist gültig (später 5), `y` ist 0 …, mit Warnung"; eine Warnung bei `getB` war
  nicht genannt. Teil 12 C ("der Compiler folgt allen Aufrufen innerhalb von `K` in jeder Tiefe, Lambdas
  eingeschlossen") lässt sich so lesen, dass er jedes Lambda im Quelltext durchsucht. Beispiel (`K`, `getB`, `y`, `b`,
  `run` sind Platzhalter):
  ```
  class K {
    static @fn i32 () getB = lambda i32 () { return K.b; };   // läuft während der Initialisierung nicht
    static i32 y = run(lambda i32 () { return K.b; });        // läuft vor der Zeile von b: Warnung (Teil 10 B, 12 C)
    static i32 b = 5;
    static fn i32 run(@fn i32 () f) { return f(); }
  }
  ```
  In beiden Optionen ist `getB` gültig, ein Aufruf nach der Initialisierung ergibt 5, und `y` ist 0 mit Warnung.
  - A: Eine Warnung auch auf der Zeile von `getB`: Der Compiler durchsucht jedes Lambda im Startwert, ob es während
    der Initialisierung läuft oder nicht; das weiß er beim Übersetzen im Allgemeinen nicht. **(Empfehlung; eine
    einfache Regel, wie für ein Lambda im Rumpf einer Methode nach Teil 12 C)**
  - B: Keine Warnung bei `getB`: Ein Lambda, das der ganze Startwert eines Felds ist, durchsucht der Compiler nicht;
    jedes andere Lambda im durchsuchten Quelltext zählt nach Teil 12 C.
- Teil 20 – (neu am 16.11.2026, erste Korrekturrunde des Eintragens) Ein **anderer** Thread schreibt ohne Benutzung von
  `K` (z.B. über einen Zeiger) in ein `static`-Feld `e` von `K`, während `K` initialisiert wird und bevor `e` seinen
  Wert bekommt. Der rechnende Thread wartet nicht mit `join()` auf den anderen Thread, aber eine Regel von Spec 14 macht
  ihm das Schreiben vor diesem Moment sichtbar. Spec 14.2 legt das für `volatile` fest: "Everything a thread wrote
  before writing a `volatile` variable is visible to another thread once it has read that value". Im Beispiel folgt das
  deshalb schon jetzt aus Spec 14.2. Spec 14 hat eine solche Regel heute außer bei `join()` (Spec 14.1, in diesem Teil
  ausgeschlossen) nur für `volatile` (Spec 14.2); für `synchronized` sagt Spec 14.2 nur "every single read and every
  single write takes the lock of the variable". Ob weitere Fälle eine Reihenfolge festlegen, fragt F135. Bekommt Spec
  14 weitere solche Regeln, gilt für sie dieser Teil. Wartet der rechnende Thread nicht mit `join()` und macht keine
  Regel von Spec 14 das Schreiben sichtbar, gilt nach Spec 10.6 (*Writing without a use*) in jeder Option: Ist `e` nicht
  mit `synchronized` deklariert, sind das Schreiben des anderen Threads und der Moment, in dem `e` seinen Wert bekommt,
  ein Data Race. Teil 8 A legt
  den Fall mit `join()` fest: Das Schreiben zählt wie ein Schreiben im selben Thread, und `e` bekommt danach seinen
  Startwert. Für den Fall ohne `join()` sagt Teil 8 A (Entwurf vom 16.11.2026, Abschnitt 4.5) nur "Sonst gelten die
  Thread-Regeln: ein Data Race nach F20 C"; ob ein Schreiben, das eine Regel von Spec 14 sichtbar macht, unter dieses
  "Sonst" fällt, deckt die Antwort nicht (Antwortzeile zu Teil 8). Wie in Teil 8 ist die Thread-API nur skizziert (Spec
  14.1, Spec 18), und der `import` von `Thread` ist weggelassen. Beispiel (`Flag`, `done`, `K`, `x`, `r`, `e`,
  `startWriter`, `readE`, `t`, `p` sind Platzhalter):
  ```
  class Flag {
    static volatile bool done = false;
  }

  class K {
    static i32 x = startWriter();
    static i32 r = readE();                  // liest e vor seiner Zeile, nach dem Schreiben des anderen Threads
    static i32 e = 5;
    static fn i32 startWriter() {
      Thread t = new Thread(lambda (@i32 p) { @p = 9; Flag.done = true; }, &e);
      while (!Flag.done) { }                 // wartet, bis der andere Thread done geschrieben hat
      return 0;
    }
    static fn i32 readE() { return e; }
  }

  fn i64 main() {
    return cast<i64>(K.r * 10 + K.e);
  }
  ```
  - A: Wie bei `join()`: Macht eine Regel von Spec 14 das Schreiben dem rechnenden Thread vor dem Moment sichtbar, in
    dem `e` seinen Wert bekommt (hier Spec 14.2 über die `volatile`-Variable), zählt es wie ein Schreiben im selben
    Thread. `r` ist 9, `e` danach 5; das Programm endet mit Exit-Code 95. **(Empfehlung; eine Regel für jede Übergabe,
    die Spec 14 sichtbar macht)**
  - B: Nur `join()` zählt in diesem Sinn. Jede andere Übergabe gilt hier als Data Race zwischen dem Schreiben des
    anderen Threads und dem Moment, in dem `e` seinen Wert bekommt, also als undefiniertes Verhalten, auch wenn eine
    Regel von Spec 14 das Schreiben sichtbar macht. Das ist eine eigene Regel für diesen Fall; F20 C nennt einen Data
    Race nur bei Zugriffen ohne festgelegte Reihenfolge. Das Programm im Beispiel ist undefiniert.
- Teil 21 – (neu am 17.11.2026, aus der Antwort zum Rest von Teil 4) Auf welcher Zeile steht die Warnung, wenn die
  Suche nach Spec 10.6 (*unsafe_static*, *Use of its own class*) die Benutzung der eigenen Klasse `K` nicht auf der
  Zeile des `unsafe_static`-Felds findet, sondern auf einer anderen Zeile, etwa im Rumpf einer Methode von `K`? Steht
  die Benutzung auf der Zeile des Felds, ist die Zeile in jeder Option dieselbe. Beispiel (`K`, `e`, `deep`, `outer`,
  `readE` sind Platzhalter):
  ```
  class K {
    static i32 e = 5;
    unsafe_static i32 deep = outer();      // outer ruft readE, readE liest e: eine Benutzung von K
    static fn i32 outer() { return readE(); }
    static fn i32 readE() { return e; }    // hier steht die gefundene Benutzung
  }
  ```
  - A: Auf der Zeile des Felds (`deep`), wie die Warnungen nach Spec 10.6 (*Warnings*), die auf der Zeile des
    Startwerts stehen. **(Empfehlung; die Warnung betrifft das Feld, das zu einem `static`-Feld wird)**
  - B: Auf der Zeile der gefundenen Benutzung (`return e;` in `readE`).
- Teil 22 – (neu am 17.11.2026, aus der Antwort zum Rest von Teil 4) Was gilt für die Liste `unsafe_static(L1, L2)`
  eines Felds, das nach Spec 10.6 (*unsafe_static*, *Use of its own class*) zu einem `static`-Feld wird? Die Liste
  ordnet sonst die Berechnung vor `main`; ein solches Feld wird aber bei der Initialisierung von `K` berechnet. Beispiel
  (`Entry`, `lines`, `Log`, `out`, `K`, `n`, `m`, `count` sind Platzhalter):
  ```
  class Entry {
    i32 lines = 0;
  }

  class Log {
    unsafe_static Entry out = new Entry();
  }

  class K {
    unsafe_static(Log) i32 n = count();        // ruft eine statische Methode von K: wird static
    unsafe_static(Missing) i32 m = count();    // ebenso; Missing ist keine Klasse
    static fn i32 count() { return Log.out.lines; }
  }
  ```
  - A: Die Liste wird weiter geprüft wie bei jedem `unsafe_static`-Feld (`Missing` ist ein Fehler, ebenso ein Zyklus
    über Listen), hat aber keine Wirkung auf die Reihenfolge. `n` ist gültig, `m` ein Fehler. **(Empfehlung; die
    bisherigen Fehler bleiben, die Warnung zeigt die Umwandlung schon an)**
  - B: Eine Liste an einem Feld, das zu einem `static`-Feld wird, ist ein Fehler auf seiner Zeile. `n` und `m` sind
    Fehler.
  - C: Die Liste wird nicht geprüft und hat keine Wirkung. `n` und `m` sind gültig.

**F125 – Typtests und Downcasts.** (Spec 10.7, 4.1; F48 C; alte Spec 10.7) Die alte Spec 10.7 legte fest: "`x
instanceof T` is a `bool`: whether the object `x` is a `T`", Fehler bei einem Test, der nie wahr sein kann, die drei
erlaubten Downcasts ("Any other downcast is a compile-time error") und `unsafe_cast` mit undefiniertem Verhalten, "If
`x` is not a `T`". `s` ist in den Beispielen ein Parameter vom Typ `Shape`.
- Teil 1 – `null`. Was ergeben `x instanceof T` und `unsafe_cast<T>(x)`, wenn `x` gleich `null` ist? Beispiel:
  `Shape n = null;`, `bool b = n instanceof Circle;`, `Circle k = unsafe_cast<Circle>(n);`.
  - A: `n instanceof Circle` ist `false`; `unsafe_cast<Circle>(n)` ist `null`. **(Empfehlung; wie Java, und der
    Then-Block von `if (x instanceof T)` sieht nie `null`)**
  - B: `false`; `unsafe_cast` auf `null` ist undefiniertes Verhalten ("`x` is not a `T`").
- Teil 2 – Typtests und Casts mit Interfaces. Wann ist `x instanceof T` ein Fehler ("can never be true"), wenn `T` oder
  der Typ von `x` ein Interface ist, und welche Casts mit einem Interface sind erlaubt, die weder Downcast (Spec 4.1)
  noch Cast in ein Interface der Klasse sind? Beispiele (`Square` ist `final` und setzt `Drawable` nicht um, `Circle`
  ist nicht `final` und setzt `Drawable` nicht um, `Sized` ist ein zweites Interface, `d` ein Parameter vom Typ
  `Drawable`): `q instanceof Drawable` mit `Square q`, `ci instanceof Drawable` mit `Circle ci`, `d instanceof Sized`,
  `cast<Sized>(d)`.
  - A: Ein Test mit einem Interface ist nur ein Fehler, wenn die Klasse `final` ist und das Interface nicht unter ihren
    Interfaces hat (bzw. wenn der Typ von `x` ein Interface und `T` eine solche `final`-Klasse ist). Casts zwischen
    Klasse und Interface oder zwischen zwei Interfaces, die weder Downcast noch Cast in ein Interface der Klasse
    sind, sind Fehler. `q instanceof Drawable` ist ein Fehler, `ci instanceof Drawable` und `d instanceof Sized` sind
    gültig, `cast<Sized>(d)` ist ein Fehler. **(Empfehlung; wie Java bei `instanceof`, Casts nur mit Beweis)**
  - B: Ein Test mit einem Interface ist nie ein Fehler; Casts wie in A. `q instanceof Drawable` ist gültig.
- Teil 3 – Downcast-Beweis in den Fällen, die Spec 10.7 offen lässt: wenn `x` nach Spec 8.8 exposed ist, wenn eine
  Bedingung, die Wege einschränken kann (Spec 8.8), auf dem Weg liegt, wenn in Fall 3 nicht jeder Weg durch dieselbe
  Zuweisung `new T(…)` geht, und in einer `&&`-Kette. Die alte Spec 10.7 sagte: "inside the then-block of `if (x
  instanceof T)`, or to the right of `x instanceof T &&`", "or when `x` was assigned `new T(…)` and not changed since"
  und "This applies to local variables and parameters that are not assigned in between". Dem Wortlaut nach erfüllen
  (d4) ("to the right of `x instanceof T &&`") und (d3) ("was assigned `new T(…)` and not changed since") ihn;
  Option A verengt den alten Wortlaut dort, Option B folgt ihm. Beispiele:
  (d1) `if (s instanceof Circle) { g(ref s); Circle k = cast<Circle>(s); }` (`g` ein Platzhalter für eine Funktion
  mit Referenzparameter vom Typ `&Shape`),
  (d2) `if (s instanceof Circle) { if (false) { s = new Square(); } Circle k = cast<Circle>(s); }`,
  (d3) `Shape t; if (c) { t = new Circle(); } else { t = new Circle(); } Circle k = cast<Circle>(t);`,
  (d4) `bool b = s instanceof Circle && c && cast<Circle>(s).radius > 1.0;`.
  - A: Keiner dieser Fälle gilt als Beweis; alle vier Downcasts sind Fehler, man schreibt `unsafe_cast` oder prüft
    erneut. **(Empfehlung; ein Downcast kann dann nie zur Laufzeit scheitern, und die Regel bleibt einfach)**
  - B: (d1) ist ein Fehler, (d2) gültig (die Bedingung mit festem Wert `false` lässt den Weg nicht zu), (d3) gültig
    (jeder Weg endet mit einer Zuweisung `new Circle(…)`), (d4) gültig (`(x instanceof T && c) && …`: der linke
    Operand ist auf dem Weg dorthin `true`).
- Teil 4 – Welche anderen Formen von `unsafe_cast<T>(x)` sind erlaubt? Beispiele: `unsafe_cast<Shape>(ci)` mit
  `Circle ci` (in eine Oberklasse), `unsafe_cast<Shape>(s)` (derselbe Typ), `unsafe_cast<i64>(n)` mit `i32 n`.
  - A: Nur die Form eines Downcasts; alle drei Beispiele sind Fehler. **(Empfehlung; für alles andere gibt es
    `cast<T>(x)` oder keinen Cast)**
  - B: Jeder Cast, den `cast<T>(x)` erlaubt, ist auch mit `unsafe_cast` erlaubt und bedeutet dasselbe.

**F126 – Einzelheiten des `with`-Blocks.** (Spec 11, 11.1, 11.2) Die alte Spec 11 legte fest: "as if they were written
in a method of the context object", die Reihenfolge der Namenssuche (lokale Variablen im Block, übergebene Namen,
Felder und Methoden des Kontextobjekts, "globals (global constants and functions)"), und als Argumente "a variable
(local, parameter or field of the surrounding context)", "a method of the surrounding context" und "a method call with
arbitrary arguments – only together with `as`"; andere Ausdrücke sind Fehler. `n` ist in den Beispielen ein Feld vom
Typ `N`, einer Klasse mit dem Feld `i32 size` und der Methode `fn grow()`.
- Teil 1 – Was darf das Kontextobjekt sein, und wann wird es ausgewertet? Beispiele: `with this.n { … }`,
  `with list[0] { … }`, `with (make()) { … }`, `with n() { … }`, und `with n { n2 = …; size = 1; }`, wenn im Block
  über einen übergebenen Namen `n` einen anderen Wert bekommen könnte.
  - A: Nur der Name einer lokalen Variable, eines Parameters oder eines Felds; die vier ersten Beispiele sind Fehler.
    Das Kontextobjekt wird einmal ausgewertet, bevor der Block beginnt; jedes Mitglied im Block gehört zu diesem
    Objekt. **(Empfehlung; "contextObject" steht in der alten Spec als Name, und der Block arbeitet mit einem Objekt)**
  - B: Jeder Ausdruck vom Typ einer Klasse oder eines Interfaces, der nicht mit einer Argumentliste `( … )` endet
    (sonst in Klammern); `with n() { … }` ist ein Fehler. Einmal ausgewertet wie in A.
- Teil 2 – Mitglieder des Kontextobjekts, die nach Spec 10.2 an der Stelle des Blocks nicht sichtbar sind, und
  statische Mitglieder seiner Klasse. Beispiel: `N` steht in einem anderen Modul, `size` hat keinen Modifikator;
  `with n { size = 1; }`; und `N` hat `static i32 count`, `with n { count++; }`.
  - A: Nicht sichtbare Mitglieder sind auch im Block nicht sichtbar (Spec 10.2 gilt an der Stelle des Blocks);
    statische Mitglieder der Klasse sind im Block mit ihrem Namen allein erreichbar, wenn sie sichtbar sind.
    `size = 1;` ist ein Fehler, `count++;` gültig. **(Empfehlung; ein `with`-Block soll die Sichtbarkeit nicht
    umgehen)**
  - B: Im Block ist jedes Mitglied der Klasse sichtbar, als stünden die Anweisungen in einer Methode der Klasse;
    beide Beispiele sind gültig.
- Teil 3 – Welche weiteren Namen sind im Block sichtbar? Beispiel: `with n { Counter k = new Counter(); m.f(); }`
  (`Counter` eine Klasse des Moduls, `m` ein importiertes Modul mit der Funktion `f`).
  - A: Alle Namen der obersten Ebene des Moduls (Klassen, Interfaces, globale Konstanten, Funktionen) und die Namen
    importierter Module (Spec 12.3), nach den Mitgliedern des Kontextobjekts. Das Beispiel ist gültig.
    **(Empfehlung; sonst könnte man im Block keine lokale Variable eines Klassentyps deklarieren)**
  - B: Nur globale Konstanten und Funktionen, wie die alte Spec sie aufzählt; `Counter` und `m.f()` sind Fehler.
- Teil 4 – Welche Argumente sind außerdem erlaubt? Beispiele: `with n(helper(1) as h)` (`helper` eine Funktion des
  Moduls), `with n(Config.read() as r)` (statische Methode), `with n(o.get() as g)` (Methode über ein anderes Objekt
  `o`), `with n(this.x)`, `with n(o.f)`, `with n(MAX)` (`MAX` eine globale Konstante).
  - A: Jeder Aufruf mit Rückgabewert zählt als "method call" (mit `as`); als Variable zählt nur ein Name allein (lokale
    Variable, Parameter, Feld der umgebenden Klasse, auch ein `static`-Feld); `this.x`, `o.f` und globale Konstanten
    sind Fehler. Die drei ersten Beispiele sind gültig, die drei letzten Fehler. **(Empfehlung)**
  - B: Nur Aufrufe von Methoden der umgebenden Klasse (`getStart(5)`), wie im Wortlaut "a method call"; die drei
    ersten Beispiele sind Fehler, die drei letzten ebenso.
- Teil 5 – Gleiche Namen im Block. Beispiele: `with n(x) { i32 x = 2; }`, `with n { i32 size = 2; }` (`size` ein Feld
  von `N`), `with n(x, x) { }`, `with n(a as b, c as b) { }`.
  - A: Eine lokale Deklaration mit dem Namen eines übergebenen Namens ist ein Fehler; eine mit dem Namen eines
    Mitglieds des Kontextobjekts verdeckt es (Mitglied über `this.` erreichbar); ein Name zweimal unter den Argumenten
    ist ein Fehler. Gültig ist nur das zweite Beispiel. **(Empfehlung)**
  - B: Lokale Deklarationen verdecken beides; ein Name zweimal unter den Argumenten ist ein Fehler. Gültig sind die
    ersten beiden Beispiele.
- Teil 6 – Verschachtelte `with`-Blöcke und überladene Methoden als Argument. Beispiele: `with n { with m2 { grow(); } }`
  (`grow` eine Methode von `N`, nicht von der Klasse von `m2`), `with n { with m2(size) { … } }`, und `with n(put) { put(1);
  put(1, 2); }`, wenn die umgebende Klasse zwei Methoden `put` hat.
  - A: Im inneren Block sind die Mitglieder des äußeren Kontextobjekts nicht sichtbar, können aber übergeben werden
    wie Felder (`with m2(size)` gültig, `grow();` ein Fehler); ein übergebener Methodenname steht für alle Methoden
    dieses Namens, und der Aufruf wählt nach Spec 5.4. Gültig sind das zweite und das dritte Beispiel.
    **(Empfehlung)**
  - B: Im inneren Block sind die Mitglieder des äußeren Kontextobjekts nach denen des inneren sichtbar (`grow();`
    gültig); ein überladener Methodenname als Argument ist ein Fehler.

**F127 – Ein `static`-Mitglied mit dem Namen allein in einem Lambda im Rumpf seiner Klasse.** (Spec 10.6, *Reaching*;
Spec 13.2; entstanden in Fix-Runde 6 von M0.8) Spec 10.6 sagt: "In the body of its class, and in the body of a
subclass that inherits it, its name may also stand alone." Spec 13.2 sagt über ein Lambda: "It cannot see the local
variables or `this` of the code around it, only global declarations." Ein Lambda im Rumpf einer Klasse `K` steht im
Quelltext im Rumpf von `K`. Ein `static`-Mitglied von `K` ist weder eine lokale Variable noch `this`, aber auch keine
Deklaration der obersten Ebene; was "global declarations" umfasst, sagt die Spec nicht. Damit hat der Text zwei
Lesarten. In beiden Lesarten erreicht ein Lambda ein `static`-Mitglied über den Namen der Klasse, als `K.e` oder
`K.get()`: `K` ist auf der obersten Ebene deklariert (Spec 0.2, 5.1), und Spec 10.6 erlaubt diesen Weg überall.
Beispiele im Fragen-Dokument, die nicht von F127 abhängen sollen, nennen das Mitglied deshalb über den Namen der
Klasse (`K.e` in F124 Teil 6 (w2) und Teil 10, `L.e` in Teil 9, `M.b` in Teil 11); die Beispiele von F127 selbst und
das Beispiel in Spec 10.6 *Reaching* schreiben absichtlich `e` allein.
Beispiel (`K`, `S`, `e`, `get`, `viaSub`, `r`, `q` sind Platzhalter):
```
class K {
  static i32 e = 5;
  static fn i32 get() {
    @fn i32 () r = lambda i32 () { return e; };   // e mit dem Namen allein, im Rumpf von K
    return r();
  }
}

class S extends K {
  static fn i32 viaSub() {
    @fn i32 () q = lambda i32 () { return e; };   // das geerbte e, im Rumpf der Unterklasse S
    return q();
  }
}
```
- A: Erlaubt. Im Rumpf eines Lambdas, das im Rumpf von `K` oder einer Unterklasse steht, die das Mitglied erbt, darf
  ein `static`-Mitglied von `K` mit seinem Namen allein stehen, wie überall sonst in diesen Rümpfen. Beide Beispiele
  sind gültig, `K.get()` und `S.viaSub()` geben 5 zurück. **(Empfehlung; ein `static`-Mitglied braucht weder eine
  lokale Variable noch `this`, und im ganzen Rumpf der Klasse gilt dieselbe Regel)**
- B: Nicht erlaubt. Ein Lambda sieht nur die Deklarationen der obersten Ebene; ein `static`-Mitglied erreicht es nur
  über den Namen der Klasse, als `K.e`. In beiden Beispielen ist `return e;` ein Fehler, weil der Name `e` an dieser
  Stelle keine Deklaration nennt (Spec 5.1). Gibt es auf der obersten Ebene eine Deklaration mit dem Namen `e`, meint
  der Name im Lambda diese.

**Antwort (16.11.2026):** A, mit Freigabe des Entwurfs vom 16.11.2026 (Abschnitt 4.3: "Ein Lambda innerhalb von `K`
darf ein `static`-Feld mit Namen allein nennen, also `e` statt `K.e`."). Im Chat war A als Vorschlag gezeigt; der
Besitzer hat nicht widersprochen. Vor der Freigabe wurde ihm dieses Beispiel gezeigt:
`static fn i32 viaLambda() { @fn i32 () r = lambda i32 () { return e; }; return r(); }` in `class K`, und
`return e;` ist dort gültig. Spec 10.6 (*Reaching*) und Spec 13.2 enthalten das, wie Option A es sagt, auch für eine
Unterklasse, die das Mitglied erbt, und für ein `static`-Mitglied, das eine Methode ist.

---

## R – Nachfragen beim Schreiben von Spec 19 (M0.9)

Die Fragen F128 bis F133 sind beim Schreiben von Spec 19 (*Generics*) in Aufgabe M0.9 entstanden. Spec 19 schreibt
Entwurf 4, Zeile *Generics*, Entwurf 4.1, Zeilen *Generische Methoden* und *Prüfen generischer Rümpfe*, sowie F12 B,
F13, F14 A und D, F15 A, F16 A, F17 A, F40 A, F41 A, F42 A, F52 und F57 aus. Die folgenden Stellen legen diese
Antworten nicht eindeutig fest; Spec 19 sagt dort "is not fixed yet". In allen Beispielen sind `Shape`, `Circle`,
`Drawable`, `Box`, `Holder`, `Money` und die Namen von Funktionen, Variablen und Feldern Platzhalter: `Shape` ist eine
Klasse mit der Methode `fn f64 area()`, `Circle` eine Unterklasse von `Shape` mit dem Interface `Drawable` (Methode
`fn draw()`), `class Box<T>` und `class Holder<A...>` sind generische Klassen, und `Money` setzt `Comparable<Money>`
um (`interface Comparable<T> { fn i32 compareTo(T other); }`).

**F128 – Einschränkungen und Typparameter in Deklarationen.** (Spec 19.1, 19.2; F12 B, F13 Teil b A, F42 A, F52;
entstanden in Aufgabe M0.9) F12 B legt die Schreibweise der Einschränkungen fest, F13 Teil b A und F52 die Typargumente
ohne Einschränkung und mit `primitive_type` und `primitive_num`. Offen ist, welche Typargumente `extends` und
`implements` genau nehmen, was in einer Einschränkung stehen darf, welche Namen ein Typparameter haben darf und wie
eine Klasse eine generische Klasse erweitert.
- Teil 1 – Nimmt `T extends K` auch `K` selbst? Beispiel:
  ```
  fn <T extends Shape> f64 measure(T s) { return s.area(); }

  fn use(Shape shape, Circle circle) {
    f64 a = measure(circle);   // T = Circle: in jeder Option gültig
    f64 b = measure(shape);    // T = Shape
  }
  ```
  - A: Ja. `T extends K` nimmt `K` und jede Unterklasse von `K`; `measure(shape)` ist gültig. Ebenso nimmt
    `T extends K implements (I, …)` die Klasse `K` selbst, wenn `K` diese Interfaces hat. **(Empfehlung; ein Wert vom
    Typ `K` darf überall stehen, wo `K` erwartet wird, und F40 A zählt `T` im Rumpf als `K`)**
  - B: Nein, nur echte Unterklassen von `K`; `measure(shape)` ist ein Fehler.
- Teil 2 – Nimmt `T implements I` (auch `T implements (I)`) das Interface `I` selbst als Typargument? Beispiel:
  `fn <T implements Drawable> paint(T d) { d.draw(); }` und der Aufruf `paint(drawable)` mit `Drawable drawable`.
  - A: Nein, nur Klassen, die alle genannten Interfaces haben; `paint(drawable)` ist ein Fehler, `paint(circle)` ist
    gültig.
  - B: Ja, wenn genau ein Interface genannt ist, nimmt der Typparameter auch dieses Interface selbst; `paint(drawable)`
    ist gültig (`T` = `Drawable`). **(Empfehlung; im Rumpf sind ohnehin nur die Methoden des Interfaces erlaubt)**
- Teil 3 – Darf eine Einschränkung einen Typparameter derselben Typparameterliste nennen? Beispiele:
  `fn <T implements Comparable<T>> T larger(T a, T b) { … }` und `fn <T, U extends Box<T>> T unpack(U box) { … }`.
  (`<T, U extends T>` ist in beiden Optionen ein Fehler, weil nach `extends` eine Klasse stehen muss und `T` keine ist.)
  - A: Ja, als Typargument in einer Belegung nach `extends` oder `implements`; beide Beispiele sind gültig.
    **(Empfehlung; `T implements Comparable<T>` ist die übliche Form für "vergleichbar mit sich selbst")**
  - B: Nein, eine Einschränkung nennt keinen Typparameter; beide Beispiele sind Fehler.
- Teil 4 – Darf eine variable Typliste eine Einschränkung haben? Beispiele: `<A... extends Shape>`,
  `<primitive_num A...>`.
  - A: Nein, beides ist ein Fehler; eine variable Typliste steht nur als `A...`. **(Empfehlung; F12 B und F52 nennen
    keine solche Form)**
  - B: Ja; die Einschränkung gilt für jedes Element der Liste, und im Rumpf gilt für `args...` nichts weiter, weil
    eine variable Typliste nur als Ganzes weitergereicht wird.
- Teil 5 – Namen von Typparametern. Beispiele: (a) `fn <T, T> f(T x) { … }`; (b) `class Box<T> { fn <T> T keep(T x)
  { … } }` (der Typparameter der Methode hat den Namen des Typparameters der Klasse); (c) `fn <Shape> f(Shape x)
  { … }` in einem Modul mit der Klasse `Shape` (ebenso mit dem Namen eines Interfaces, einer Funktion oder einer
  globalen Konstante des Moduls).
  - A: (a), (b) und (c) sind Fehler. **(Empfehlung; ein Name meint dann im ganzen Rumpf nur eine Deklaration)**
  - B: (a) ist ein Fehler; in (b) und (c) verdeckt der Typparameter den anderen Namen dort, wo er gilt (Spec 19.1,
    *Where a type parameter is valid*).
- Teil 6 – Generische Klassen nach `extends`, und Typparameter einer Klasse in ihren Belegungen nach `extends` und
  `implements`. F42 A erlaubt `class C implements Comparable<C>`; für `extends` mit einer generischen Klasse und für
  eigene Typparameter in diesen Belegungen gibt es keine Antwort. Beispiele: (a) `class IntBox extends Box<i32>`;
  (b) `class Sub<T> extends Box<T>`; (c) `class Pair<T> implements Comparable<Pair<T>>`.
  - A: (a), (b) und (c) sind erlaubt. In (b) und (c) hat jede Belegung die Oberklasse bzw. das Interface mit ihren
    Typargumenten: `Sub<i32>` erweitert `Box<i32>`, `Pair<str>` setzt `Comparable<Pair<str>>` um. **(Empfehlung;
    Entwurf 4.1, Zeile *Generische Methoden*, erlaubt `abstract` und `override` in generischen Klassen, und das setzt
    Unterklassen von Belegungen voraus)**
  - B: (a) ist erlaubt, (b) und (c) sind Fehler: Nach `extends` und `implements` stehen nur Belegungen ohne
    Typparameter.
  - C: (a) und (b) sind Fehler: Eine generische Klasse steht nie nach `extends`. (c) ist ein Fehler wie in B.

**F129 – Ableiten der Typargumente.** (Spec 19.2, 19.3, 5.4; F14 A und D, F10 A; entstanden in Aufgabe M0.9) F14 A:
"Bei generischen Funktionen nur aus den Argumenten. `first<i32>(a)` ist ein Fehler, ebenso eine Funktion, deren
Typparameter in keinem Parameter vorkommt. Ein Literal hat dabei seinen Standardtyp, also ist `i64 y = id(5);` ein
Fehler. Leiten zwei Argumente verschiedene Typen ab, ist das ein Fehler. Bei `new K(…)` werden sie aus den
Konstruktor-Argumenten abgeleitet, `new Box<i32>(5)` ist ebenfalls erlaubt." F14 D: "Hat die Variable einen
Startwert, darf man die Typargumente weglassen". Spec 19.3 leitet einen Typparameter `T` so ab: `T` bekommt den Typ,
der an der Stelle von `T` im Typ des Parameters den Typ des Arguments ergibt. Offen sind die folgenden Fälle.
- Teil 1 – `null` als Argument für einen Parameter, dessen Typ einen Typparameter enthält. Beispiele:
  `fn <T extends Shape> f64 measure(T s)` mit `measure(null)`, und `fn <T extends Shape> T pick(T a, T b)` mit
  `pick(circle, null)`.
  - A: Ein solches Argument `null` ist immer ein Fehler; beide Aufrufe sind Fehler.
  - B: `null` gibt keinen Typ. Der Typparameter bekommt seinen Typ von den anderen Argumenten, und `null` steht dann
    dort, wo der eingesetzte Typ erwartet wird (Spec 4.1, Ausnahme 2). `pick(circle, null)` ist gültig (`T` =
    `Circle`); `measure(null)` ist ein Fehler, weil kein Argument `T` einen Typ gibt. **(Empfehlung; `null` passt
    sonst überall, wo ein Verweis erwartet wird)**
- Teil 2 – Ein Argument, dessen Typ nicht die Form des Parametertyps hat, aber über einen Upcast passen würde.
  Beispiel: `fn <T> i32 rank(Comparable<T> c, T other) { return c.compareTo(other); }` mit dem Aufruf
  `rank(money, money)` und `Money money`. `Money` ist keine Belegung von `Comparable`, hat aber `Comparable<Money>`
  unter seinen Interfaces.
  - A: Fehler; man schreibt `Comparable<Money> c = money;` und dann `rank(c, money)`.
  - B: Der Typparameter bekommt seinen Typ aus der Belegung, die der Typ des Arguments unter seinen Oberklassen und
    Interfaces hat: `T` = `Money`, der Aufruf ist gültig. Hat der Typ des Arguments zwei solche Belegungen mit
    verschiedenen Typargumenten, ist der Aufruf ein Fehler. **(Empfehlung)**
- Teil 3 – `new K(…)`, wenn die Argumente nicht jedem Typparameter von `K` einen Typ geben. Beispiel: `class Box<T>`
  hat nur einen Konstruktor ohne Parameter (oder gar keinen, Spec 10.1); `Box<i32> b = new Box();`.
  - A: Fehler; man schreibt `new Box<i32>()`. **(Empfehlung; F14 A nennt nur die Konstruktor-Argumente als Quelle)**
  - B: Die fehlenden Typargumente kommen aus dem erwarteten Typ der Stelle (Startwert, Zuweisung, Argument eines nicht
    überladenen Aufrufs, `return`): `Box<i32> b = new Box();` ist gültig; ohne erwarteten Typ mit Typargumenten
    (`Box c = new Box();`) ist es ein Fehler.
- Teil 4 – Mehrere Funktionen mit dem Namen eines Aufrufs, und bei einer generischen lassen sich die Typargumente
  nicht ableiten. Beispiel: `fn <T> T pick(T a, T b)` und `fn Shape pick(Shape a, Shape b)` mit
  `pick(circle, shape)`; die Argumente geben `T` die Typen `Circle` und `Shape`.
  - A: Die generische Funktion ist dann kein Kandidat (Spec 5.4, Schritt 1). Der Aufruf wählt `pick(Shape a,
    Shape b)` als einzigen Kandidaten. **(Empfehlung; so behandelt Schritt 1 auch eine Funktion, zu deren Parametern
    ein Argument nicht passt)**
  - B: Der Aufruf ist ein Fehler, wie F14 A für eine einzelne generische Funktion sagt, auch wenn eine andere Funktion
    passt.
- Teil 5 – Weglassen der Typargumente bei einem Startwert (F14 D). Fälle: (a) eine Konstante, `const Box b =
  new Box<i32>();` (lokal oder als Feld); (b) der Startwert `null`, `Box b = null;`; (c) ein Startwert, dessen Typ
  keine Belegung ist, aber eine unter seinen Oberklassen oder Interfaces hat: `Comparable c = new Money();` (und
  `Box b = new IntBox();`, falls F128 Teil 6 (a) erlaubt).
  - A: (a) gilt wie bei einer Variable; (b) ist ein Fehler; (c) die Variable bekommt diese Belegung
    (`Comparable<Money>`), hat der Typ zwei solche Belegungen, ist es ein Fehler. **(Empfehlung)**
  - B: (a) ist ein Fehler (F14 D nennt nur Variablen); (b) ist ein Fehler; (c) ist ein Fehler, man schreibt
    `Comparable<Money> c = new Money();`.

**F130 – Überladen mit generischen Funktionen und Methoden.** (Spec 5.4, 19.3; F10 A, Entwurf 4.1, Zeile
*Generische Methoden*; Übertrag aus Aufgabe M0.6; entstanden in Aufgabe M0.9) Spec 5.4 sagt, dass zwei Funktionen mit
gleichem Namen und gleichen Parametertypen ein Fehler sind. Für geerbte generische Methoden sagt Entwurf 4.1: gleich
viele Typparameter und Parameter, "deren Typen nach Umbenennen der Typparameter gleich sind", sind ein Fehler; die
Einschränkungen nennt die Zeile nicht. Für zwei generische Funktionen eines Moduls (oder zwei generische Methoden
einer Klasse) und für Belegungen generischer Klassen fehlt eine Regel.
- Teil 1 – Wann haben zwei generische Funktionen "the same parameter types"? Beispiele in einem Modul:
  (a) `fn <T> i32 f(T x)` und `fn <U> i32 f(U x)`; (b) `fn <T> i32 g(T x)` und `fn <T extends Shape> i32 g(T x)`;
  (c) `fn <T, U> h(T a, U b)` und `fn <X, Y> h(Y a, X b)` (nach Umbenennen von `X` zu `U` und `Y` zu `T` gleich, nach
  Umbenennen nach der Stellung, `X` zu `T` und `Y` zu `U`, nicht).
  - A: Gleich sind sie, wenn ein Umbenennen, das jedem Typparameter der einen Funktion genau einen der anderen
    zuordnet, die Parametertypen gleich macht; die Einschränkungen zählen nicht. (a), (b) und (c) sind Fehler.
    Dasselbe Umbenennen gilt für die Regel zu geerbten generischen Methoden (Spec 19.3). **(Empfehlung; wie Entwurf
    4.1 für geerbte Methoden, ohne Einschränkungen)**
  - B: Wie A, aber nur bei gleichen Einschränkungen: (a) und (c) sind Fehler, (b) ist erlaubt; welche `g` ein Aufruf
    wählt, sagt dann Spec 5.4 mit Teil 2.
  - C: Umbenannt wird nur nach der Stellung in der Typparameterliste (erster zu erstem, zweiter zu zweitem …); die
    Einschränkungen zählen nicht. (a) und (b) sind Fehler, (c) ist erlaubt.
- **Teil 2 – entfällt (Folgerung des Bauenden aus F10).** (Zwei generische Kandidaten mit denselben Parametertypen
  nach dem Einsetzen, z.B. `fn <T> i32 f(T x, i32 y)` und `fn <T> i32 f(i32 x, T y)` mit `f(1, 2)`.) F10 legt im Kopf
  fest: "ein mehrdeutiger Aufruf ist ein Fehler". F10 A (Punkte 1–4) nennt zwei generische Kandidaten nicht; keine der
  Regeln wählt einen von beiden: Punkt 1 trifft beide, und Punkt 4 betrifft nur eine generische gegen eine nicht
  generische Überladung. Folgerung des Bauenden: Der Aufruf ist mehrdeutig und ein Fehler; so steht es seit der
  Fix-Runde 1 von M0.9 in Spec 19.3. Die Nummer des Teils bleibt.
- Teil 3 – Methoden oder Konstruktoren einer generischen Klasse, die in einer Belegung gleiche Parametertypen haben.
  Beispiel: `class Box<T> { fn put(T x) { … } fn put(i32 x) { … } }` mit `Box<i32> b` und dem Aufruf `b.put(5)`;
  ebenso zwei Konstruktoren `Box(T v)` und `Box(i32 v)`.
  - A: Die Belegung ist ein Fehler, auf der Zeile, auf der sie steht (`Box<i32> b` ist ein Fehler); andere
    Belegungen wie `Box<str>` sind gültig.
  - B: Erlaubt. Ein Aufruf wählt wie Schritt 3 von Spec 5.4: Die Methode, deren Parametertyp einen Typparameter der
    Klasse enthält, ist kein Kandidat mehr, wenn sie dieselben Parametertypen hat wie eine ohne Typparameter;
    `b.put(5)` ruft `put(i32 x)`. **(Empfehlung; dieselbe Regel wie für generische Funktionen)**
  - C: Schon die Klasse ist ein Fehler, wenn zwei ihrer Methoden oder Konstruktoren in irgendeiner Belegung gleiche
    Parametertypen bekommen können.

**F131 – Werte vom Typ eines Typparameters im Rumpf.** (Spec 19.4, 4.1, 5.4, 7.2, 13.2; F13 Teil a A, F40 A, F42 A;
entstanden in Aufgabe M0.9) F13 Teil a A: "Mit uneingeschränktem `T` nur: Variablen, Felder, Parameter und Rückgaben
vom Typ `T`, Zuweisen, Weiterreichen. `==`, `!=`, `null`, `delete`, Operatoren und Mitglieder sind Fehler. Mit
`T extends K` kommen die Mitglieder von `K` sowie `==`, `!=`, `null` und `delete` dazu, mit `implements (I, …)` die
Methoden der Interfaces." F40 A: Aufrufe im Rumpf werden einmal aufgelöst, "mit den Einschränkungen als Typen
(`T extends K` zählt als `K`)". Damit steht fest, dass ein Wert vom Typ `T` mit `extends K` als Argument für einen
Parameter vom Typ `K` passt. Offen ist Folgendes.
- Teil 1 – Ein Wert vom Typ `T` mit `extends K` an den übrigen Stellen, an denen `K` erwartet wird. Beispiel:
  ```
  fn <T extends Shape> Shape widen(T t, Shape other) {
    Shape s = t;                 // Startwert
    bool same = t == other;      // Operand von == neben einem Shape
    return t;                    // return in einer Funktion mit dem Rückgabetyp Shape
  }
  ```
  - A: Erlaubt wie ein Upcast: An jeder Stelle der ersten Tabelle von Spec 4.1 darf ein Wert vom Typ `T` stehen, wo
    `K`, eine Oberklasse von `K` oder ein Interface von `K` erwartet wird, und `==` und `!=` vergleichen ihn mit einem
    Wert vom Typ `K` wie zwei Werte vom Typ `K`. Das Beispiel ist gültig. **(Empfehlung; F40 A zählt `T` schon als
    `K`)**
  - B: Nur als Argument (F40 A). Die drei markierten Zeilen sind Fehler.
- Teil 2 – Ein Wert vom Typ `T` mit `implements (I, …)` dort, wo eines dieser Interfaces erwartet wird. Beispiel:
  ```
  fn render(Drawable d) { … }
  fn render(Circle c) { … }

  fn <T implements Drawable> show(T t) {
    render(t);
    Drawable d = t;
  }
  ```
  - A: `T` zählt wie eine Klasse mit diesen Interfaces: Ein Wert vom Typ `T` passt über einen Upcast (Spec 4.1,
    Ausnahme 3) zu jeder Stelle, an der eines dieser Interfaces erwartet wird; in Spec 5.4, Schritt 4 passt er dort
    nicht "ohne Upcast". `render(t)` ruft `render(Drawable d)`; `Drawable d = t;` ist gültig. **(Empfehlung)**
  - B: `T` zählt als jedes dieser Interfaces ohne Upcast (wie `T extends K` als `K`); sonst wie A.
  - C: Ein Wert vom Typ `T` passt zu keinem Parameter und keiner Variable vom Typ eines Interfaces; erlaubt sind nur
    Aufrufe der Methoden (F13 Teil a A wörtlich). Beide Zeilen im Rumpf von `show` sind Fehler.
- Teil 3 – Darf ein Lambda im Rumpf einer generischen Deklaration deren Typparameter in seinen Typen nennen?
  Beispiel: `fn <T> @fn T (T) same(T x) { return lambda T (T y) { return y; }; }`.
  - A: Ja. Die Typparameter dürfen in den Typen des Lambdas stehen (Rückgabetyp, Parameter, lokale Variablen); jede
    Kopie hat ihr eigenes Lambda mit den eingesetzten Typen. Das Lambda selbst bleibt ohne Typparameterliste (F42 A).
    **(Empfehlung; ein Typparameter ist kein Wert, den das Lambda aus seiner Umgebung liest)**
  - B: Nein, ein Lambda sieht nur globale Deklarationen (Spec 13.2); das Beispiel ist ein Fehler.
- Teil 4 – Präfix-`&` auf eine Variable vom Typ eines Typparameters. Beispiel: `fn <T> T viaPointer(T t) { @T p = &t;
  return @p; }`. F13 Teil a A nennt "Operatoren" als Fehler; Spec 7.2 nennt `&` einen Präfix-Operator.
  - A: Erlaubt für jeden Typparameter: `&t` gibt einen Zeiger vom Typ `@T`, `@p` einen Wert vom Typ `T`; die Adresse
    einer Variable ist keine Operation mit ihrem Wert. **(Empfehlung)**
  - B: Fehler für jeden Typparameter, weil keine Einschränkung `&` nennt.
- Teil 5 – `==` und `!=` zwischen einem Wert vom Typ `T extends K` und einem Wert vom Typ einer Unter- oder Oberklasse
  von `K`, eines Interfaces oder eines anderen Typparameters mit `extends` (`K` selbst fragt Teil 1; jeder andere Typ,
  z.B. `t == 5`, ist nach Spec 4.1 und 19.4 ein Fehler). F13 Teil a A erlaubt mit `extends K` die Operatoren `==`
  und `!=`, nennt aber keine Operanden; Spec 19.4 legt nur `T` neben `T` und neben `null` fest, `T` neben `K` fragt
  Teil 1. Für zwei Werte ohne Typparameter ist offen, ob die Operanden zwei verschiedene Klassen- oder Interface-Typen
  haben dürfen (F87 Teil 2). Beispiel (`Base` ist eine Klasse, `Shape` eine Unterklasse von `Base`, `Circle` eine
  Unterklasse von `Shape`):
  ```
  fn <T extends Shape, U extends Shape> bool compare(T t, U u, Circle c, Base b) {
    bool x = t == u;     // ein anderer Typparameter mit extends Shape
    bool y = t == c;     // eine Unterklasse von Shape
    bool z = t == b;     // eine Oberklasse von Shape
    return x;
  }
  ```
  - A: `T` zählt hier wie `K` (wie bei F40 A); es gilt, was für zwei Werte vom Typ `K` und vom anderen Typ gilt, und
    `t == u` gilt wie zwei Werte vom Typ `Shape`. Ergebnis: `t == u` ist gültig; `t == c` und `t == b` sind gültig, wenn
    F87 Teil 2 verschiedene Klassentypen erlaubt, sonst Fehler. **(Empfehlung; passt zu F40 A und zur Empfehlung A von
    Teil 1)**
  - B: Nur `T` neben `T` oder neben `null`. Ergebnis: alle drei Zeilen sind Fehler, unabhängig von F87.

**F132 – Lokale Variable ohne Startwert vom Typ eines Typparameters.** (Spec 19.4, 5.1; F93, F118 Teil 2; Übertrag
aus Aufgabe M0.6; entstanden in Aufgabe M0.9) Spec 5.1 sagt, welchen Wert eine lokale Variable ohne Startwert hat:
`null` bei Zeiger- und Verweistypen, offen (F93 Teil 1) bei Ganzzahl- und Gleitkommatypen, `chr`, `bool` und
Funktionszeigern. Für den Typ eines Typparameters sagt sie nichts. F118 Teil 2 fragt dasselbe nur für Felder, nicht
für lokale Variablen. Beispiel:
```
fn <T> T later(T a) {
  T x;                         // ohne Startwert
  x = a;
  return x;
}

fn <T extends Shape> bool unset(T a) {
  T y;                         // ohne Startwert
  return y == null;
}
```
- A: Die Variable hat in jeder Kopie den Wert, den eine lokale Variable vom Typ des Typarguments ohne Startwert hätte
  (Spec 5.1): `null` bei Zeiger- und Verweistypen (`unset(circle)` gibt `true`), und bei den Typen aus F93 Teil 1, was
  die Antwort darauf festlegt. Beide Funktionen sind gültig. **(Empfehlung; folgt den Kopien, die Spec 19.2 festlegt,
  und passt zu F118 Teil 2 A)**
- B: Eine lokale Variable vom Typ eines Typparameters braucht einen Startwert; `T x;` und `T y;` sind Fehler.
- C: Wie A, aber bei den Typen aus F93 Teil 1 hat die Variable den Nullwert ihres Typs (Spec 8), auch wenn F93 Teil 1
  etwas anderes festlegt.

**F133 – Variable Typlisten im Einzelnen.** (Spec 19.5, 19.2; Entwurf 4, Zeile *Generics*; F15 A, F16 A, F17 A,
F118 Teil 2; entstanden in Aufgabe M0.9) F17 A: `args...` darf an eine Funktion, einen Konstruktor oder einen
Funktionszeiger weitergereicht werden, "dessen Parameterliste mit einem Parameter vom Typ derselben variablen
Typliste endet (`fn <A...> work(A... a)` oder `@fn (A...)`). Davor dürfen andere Argumente stehen, dahinter keine:
`work(1, args...)` ist erlaubt, `work(args..., 1)` ist ein Fehler." F15 A: "Jede generische Klasse darf ein solches
Feld deklarieren. Es kann nur als Ganzes weitergereicht werden (`f(args...)`)." F16 A: Mit `ref` wird das Element `&T`.
- Teil 1 – Wo steht ein Parameter vom Typ einer variablen Typliste, und wie oft? Dieselbe Frage gilt für `A...` unter
  den Parametertypen eines Funktionszeigertyps. Beispiele: `fn <A...> f(A... a, i32 x) { … }`,
  `fn <A...> g(A... a, A... b) { … }` und der Typ `@fn (A..., i32)`.
  - A: Nur als letzter Parameter bzw. letzter Parametertyp, höchstens einmal; alle drei Beispiele sind Fehler.
    **(Empfehlung; F17 A setzt eine Parameterliste voraus, die damit endet)**
  - B: An jeder Stelle, aber höchstens einmal; die Argumente hinter der Liste gehören zu den Parametern hinter ihr,
    von hinten gezählt: `f(1, 2, 3)` gibt `A` die Liste `i32`, `i32` und `x` den Wert 3, und `@fn (A..., i32)` ist
    ein gültiger Typ. `g` ist ein Fehler.
- **Teil 2 – entfällt (F17 A).** (Argumente vor `args...` bei `fn <B...> work(B... b)`.) F17 A sagt wörtlich: "Davor
  dürfen andere Argumente stehen, dahinter keine: `work(1, args...)` ist erlaubt", mit dem Ziel `fn <A...> work(A...
  a)`. Weil `work` nur den einen Parameter hat, wird die `1` das erste Element seiner Liste; bei
  `fn <C, B...> workAfter(C c, B... b)` gehört die `1` zum Parameter `c`. So steht es seit der Fix-Runde 1 von M0.9 in
  Spec 19.5. Die Nummer des Teils bleibt.
- Teil 3 – Wie bekommt ein Feld vom Typ einer variablen Typliste einen Wert, und in welcher Form steht es? Entwurf 4
  und F15 A sagen nur, dass ein solcher Parameter oder ein solches Feld "nur als Ganzes weitergereicht" wird
  (`f(args...)`); ob das Zuweisen als Ganzes dazugehört (in (1) steht der Parameter `a` ohne `...`), sagen sie nicht.
  Beispiel (ob das Feld ohne Startwert überhaupt erlaubt ist, fragt F118 Teil 2):
  ```
  class Holder<A...> {
    A... args;
    Holder(A... a) {
      args = a;                // (1)
    }
    fn run(@fn (A...) f) {
      f(args...);              // (2)
      f(this.args...);         // (3)
    }
  }
  ```
  - A: (1) ist erlaubt: Ein Parameter oder Feld vom Typ derselben variablen Typliste darf einem solchen Feld als Ganzes
    zugewiesen werden, in jedem Rumpf, in dem das Feld einen Wert bekommen darf. (2) und (3) sind erlaubt, ebenso
    `o.args...` mit einem Objekt `o` der Klasse. **(Empfehlung; Zuweisen als Ganzes ist ein Weiterreichen als Ganzes)**
  - B: (1) ist nur im Rumpf eines Konstruktors der Klasse erlaubt. (2) ist erlaubt; (3) und `o.args...` sind Fehler.
- Teil 4 – Ein Element `&T` in einem solchen Feld, wenn die Variable, auf die es verweist, nicht mehr besteht.
  Beispiel (mit `class Holder<A...>` aus Teil 3 und Antwort A dort):
  ```
  fn Holder<&i32> make() {
    i32 local = 1;
    return new Holder(ref local);   // das Feld hält einen Verweis auf local
  }

  fn bump(&i32 v) { v += 1; }

  fn use() {
    Holder<&i32> h = make();
    h.run(&bump);                   // local besteht nicht mehr
  }
  ```
  - A: Undefiniertes Verhalten, sobald das Element benutzt wird (hier beim Aufruf von `bump` über `h.run`).
    **(Empfehlung; der Compiler kann die Lebensdauer im Allgemeinen nicht sehen)**
  - B: Ein Feld vom Typ einer variablen Typliste nimmt kein Element `&T` auf: Eine Belegung einer Klasse mit einem
    solchen Feld, deren Liste ein Element `&T` hat, ist ein Fehler (`Holder<&i32>` und `new Holder(ref local)` sind
    Fehler). Hinweis: Entwurf 4.1, Zeile *Thread*, speichert so übergebene Argumente in einem solchen Feld.
- Teil 5 – Leere Liste, und eine variable Typliste in einer Typargumentliste. Beispiel (mit einem Konstruktor
  `Holder(A... a)`):
  ```
  fn <A...> forward(A... args) { … }

  fn use() {
    forward();                                  // (1) kein Argument für die Liste
    Holder<> h = new Holder();                  // (2) leere Belegung
  }

  fn <A...> wrap(A... args) {
    Holder<A...> h = new Holder<A...>(args...); // (3) A... in einer Typargumentliste
  }
  ```
  - A: (1), (2) und (3) sind erlaubt: Eine variable Typliste darf leer sein, eine leere Belegung schreibt man
    `Holder<>`, und `A...` steht in einer Typargumentliste für die ganze Liste. **(Empfehlung)**
  - B: (1) ist erlaubt (die Liste ist leer); (2) und (3) sind Fehler: Eine Belegung mit einer variablen Typliste
    entsteht nur durch Ableiten (`new Holder(args...)`, und mit F14 D `Holder h = new Holder(args...);`).
  - C: Eine variable Typliste ist nie leer: (1) und (2) sind Fehler; (3) ist erlaubt wie in A.

---

## S – Nachfragen beim Schreiben von Spec 13 und 14 (M0.11)

Die Fragen F134 bis F136 und die Teile 3 und 4 von F100 sind beim Schreiben von Spec 13 (*Lambdas and Function
Pointers*) und Spec 14 (*Threads and Synchronization*) in Aufgabe M0.11 entstanden. Spec 13 und 14 schreiben Entwurf 4,
Zeilen *Referenzparameter*, *Funktionszeiger* und *Threads*, sowie F6 A, F7 A, F8 Teil a A, F9 A, F11 A, F20 C und
F39 A aus. Die folgenden Stellen legen diese Antworten nicht eindeutig fest; Spec 13 und 14 sagen dort "is not fixed
yet". Wie in F124 Teil 8 und Teil 20 ist die Thread-API nur skizziert (Spec 14.1, Spec 18): `new Thread(f, …)` startet
einen Thread mit dem Funktionszeiger `f` und den Argumenten danach, `t.join()` wartet, bis der Thread `t` geendet hat;
der `import` von `Thread` ist weggelassen. In allen Beispielen sind die Namen von Klassen, Funktionen, Variablen und
Feldern Platzhalter; `Shape` ist eine Klasse mit der Methode `fn f64 area()`.

**F134 – Methoden- und Funktionszeiger im Einzelnen.** (Spec 13.3; F8 Teil a A, F9 A, F11 A; entstanden in Aufgabe
M0.11) F9 A legt `&(K.m)` mit einer Instanz- oder einer statischen Methode `m` fest, F11 A den Zieltyp von `&f`, wenn
mehrere **Funktionen** `f` heißen. Drei Fälle legen diese Antworten nicht fest.
- Teil 1 – `&(K.m)`, wenn `K` mehrere Methoden mit dem Namen `m` hat (Spec 5.4 erlaubt das). Beispiel:
  ```
  class Printer {
    fn i32 put(i32 x) { return 1; }
    fn i32 put(i64 x) { return 2; }
  }

  fn choose() {
    @fn i32 (Printer, i32) a = &(Printer.put);
    @fn i32 (Printer, i64) b = &(Printer.put);
  }
  ```
  - A: Wie bei `&f` (Spec 13.3, *Overloaded functions*): `&(K.m)` braucht dann einen Zieltyp, an denselben sechs
    Stellen. Gewählt wird die Methode, deren Zeigertyp nach F9 A (bei einer Instanzmethode mit `K` als erstem
    Parameter) gleich dem Zieltyp ist; ohne Zieltyp oder ohne passende Methode ist es ein Fehler. `a` zeigt auf
    `put(i32 x)`, `b` auf `put(i64 x)`. **(Empfehlung; dieselbe Regel wie bei Funktionen, und Spec 5.4 behandelt
    Methoden beim Überladen wie Funktionen)**
  - B: `&(K.m)` ist ein Fehler, wenn `K` mehr als eine Methode mit dem Namen `m` hat (auch geerbte). Beide Zeilen sind
    Fehler; man schreibt ein Lambda, das die Methode aufruft:
    `lambda i32 (Printer p, i32 x) { return p.put(x); }`.
- Teil 2 – `&f` mit einer generischen Funktion `f` und `&(K.m)` mit einer generischen Methode `m` (Spec 19.3). Ein
  Aufruf hat keine Typargumentliste; die Typargumente kommen aus den Argumenten (F14 A). Bei `&f` gibt es keine
  Argumente. Beispiel:
  ```
  fn <T> T first(T[] a) { return a[0]; }

  fn take() {
    @fn i32 (i32[]) p = &first;
  }
  ```
  - A: Erlaubt, wenn `&f` bzw. `&(K.m)` einen Zieltyp hat (an denselben Stellen wie in Teil 1 A): Der Zieltyp legt die
    Typargumente fest, und der Zeiger zeigt auf die Kopie dieser Belegung (hier `T` = `i32`). Ohne Zieltyp ist es ein
    Fehler. Das Beispiel ist gültig. **(Empfehlung; der Zieltyp legt alles fest, was die Argumente sonst festlegen)**
  - B: Immer ein Fehler. Man schreibt `lambda i32 (i32[] a) { return first(a); }`. Das Beispiel ist ein Fehler.
- Teil 3 – Ein Aufruf über einen Funktionszeiger, der `null` ist, und ein Aufruf über einen Zeiger auf eine
  Instanzmethode, dessen erstes Argument `null` ist. Spec 8.7 nennt den Aufruf über einen Funktionszeiger einen
  Zugriff, legt aber undefiniertes Verhalten nur für einen Zugriff über ein *object reference* fest, das `null` ist;
  ein Funktionszeiger ist kein *object reference* (Spec 0.2). F9 A sagt nur, dass die Methode der Klasse des
  übergebenen Objekts aufgerufen wird. Beispiel:
  ```
  fn i32 call(@fn i32 (i32) f) {
    return f(3);                             // mit call(null): ein Aufruf über einen Funktionszeiger, der null ist
  }

  fn f64 measure(Shape s) {
    @fn f64 (Shape) a = &(Shape.area);
    return a(s);                             // mit measure(null): das Objekt ist null
  }
  ```
  - A: Beides ist undefiniertes Verhalten, wie ein Zugriff über ein *object reference*, das `null` ist (Spec 8.7), und
    wie `@p` mit einem Zeiger `p`, der `null` ist (Spec 9.3). **(Empfehlung; dieselbe Regel für jeden Zugriff über
    `null`)**
  - B: Beides hält das Programm mit einem Laufzeitfehler an (neuer Fall 6 unter *runtime error* in Spec 0.2: Meldung
    auf der Fehlerausgabe, Exit-Code 70).

**F135 – Was die Reihenfolge von Zugriffen verschiedener Threads festlegt.** (Spec 14.1, 14.2, 14.3, 14.4; F20 C;
Entwurf 4, Zeile *Threads*; entstanden in Aufgabe M0.11) Nach F20 C (Bedeutung) ist ein Data Race ein Lesen und
Schreiben bzw. zweimal Schreiben derselben Variable durch zwei Threads "ohne festgelegte Reihenfolge"; ein Data Race ist
undefiniertes Verhalten (Entwurf 4). Wann die Reihenfolge festgelegt ist, sagen F20 C und Entwurf 4 nicht allgemein.
Entwurf 4 sagt: "`Thread` hat eine Methode `join()`, Ergebnisse kommen über Referenzparameter zurück." Daraus steht in
Spec 14.1 (Folgerung des Bauenden): Die Schreibzugriffe eines Threads `t` auf eine Variable, die er als Argument für
einen Referenzparameter bekommen hat, kommen vor jedem Lesen und Schreiben dieser Variable nach `t.join()` in dem
Thread, der `t.join()` aufruft. Fest sind außerdem zwei Sonderfälle bei der Initialisierung einer Klasse (Spec 10.6,
*Other threads*): Nach F124 Teil 3 A sieht ein Thread, der auf die Initialisierung einer Klasse wartet, danach jeden
Wert, den ein `static`-Feld der Klasse am Ende der Initialisierung hat (*Waiting*). Nach F124 Teil 8 A zählt ein
Schreiben eines anderen Threads ohne Benutzung der Klasse (z.B. über einen Zeiger) in ein `static`-Feld vor seiner
Zeile wie ein Schreiben im rechnenden Thread, wenn dieser danach mit `join()` auf den anderen Thread wartet; ohne
`join()` zählt der Moment, in dem das Feld seinen Wert bekommt, als Schreiben des rechnenden Thread (*Writing without a
use*). Diese Fälle fragt F135 nicht; jede Option unten gilt nur außerhalb von ihnen. Alles andere ist offen. Die Teile
hängen nicht voneinander ab; jedes Beispiel betrifft nur seinen Teil. Mit "kommt vor" ist gemeint: Die Reihenfolge der
beiden Zugriffe ist festgelegt, sie sind kein Data Race, und ein Lesen danach gibt den vorher geschriebenen Wert, wenn
kein anderer Thread dazwischen schreibt.
- Teil 1 – Start: Kommt alles, was ein Thread vor `new Thread(…)` tut, vor allem, was der neue Thread tut? Beispiel:
  ```
  fn addTo(&i32 total, i32 n) { total += n; }

  fn i32 startAfterWrite() {
    i32 total = 0;
    total = 7;
    Thread t = new Thread(&addTo, ref total, 1);
    t.join();
    return total;
  }
  ```
  - A: Ja. `total = 7;` kommt vor `total += n;` im neuen Thread; kein Data Race, `startAfterWrite()` gibt 8.
    **(Empfehlung; sonst kann ein Thread keinen Wert lesen, den der startende Thread vorbereitet hat)**
  - B: Nein. Beim Start werden nur die Werte der Argumente ohne `ref` übergeben. `total = 7;` und `total += n;` sind ein
    Data Race, also undefiniertes Verhalten.
- Teil 2 – `join()` und andere Variablen: Kommt alles, was ein Thread `t` tut, vor allem, was der Thread, der
  `t.join()` aufruft, danach tut, auch bei Variablen, die `t` nicht als Argument für einen Referenzparameter bekommen
  hat (z.B. Felder eines Objekts, `static`-Felder, Variablen hinter einem Zeiger)? Beispiel (nur das Schreiben in `t`
  und das Lesen nach `join()` sind gemeint):
  ```
  class Box {
    i32 value = 0;
  }

  fn fill(Box b) { b.value = 9; }

  fn i32 afterJoin(Box b) {
    Thread t = new Thread(&fill, b);
    t.join();
    return b.value;
  }
  ```
  - A: Ja. `b.value = 9;` kommt vor `return b.value;`; `afterJoin` gibt 9. **(Empfehlung; `join()` wartet ohnehin, bis
    `t` geendet hat)**
  - B: Nein, nur bei den Variablen der Referenzparameter (und im Fall von Spec 10.6, *Writing without a use*, F124
    Teil 8 A). `b.value = 9;` und `return b.value;` sind ein Data Race, also undefiniertes Verhalten; man gibt das
    Ergebnis über einen Referenzparameter zurück.
- Teil 3 – `volatile`: Spec 14.2 sagt: "Everything a thread wrote before writing a `volatile` variable is visible to
  another thread once it has read that value." Legt das auch die Reihenfolge im Sinn von Spec 14.4 fest? Beispiel
  (zwei Threads; der eine führt `produce`, der andere `consume` mit demselben Objekt aus):
  ```
  class Shared {
    i32 data = 0;
    volatile bool ready = false;
  }

  fn produce(Shared s) { s.data = 42; s.ready = true; }

  fn i32 consume(Shared s) {
    while (!s.ready) { }
    return s.data;
  }
  ```
  - A: Ja. `s.data = 42;` kommt vor `return s.data;`; kein Data Race, `consume` gibt 42. **(Empfehlung; so hat der Satz
    in Spec 14.2 eine Wirkung)**
  - B: Nein. Der Satz in Spec 14.2 gilt, aber `s.data = 42;` und `return s.data;` sind trotzdem ein Data Race, also
    undefiniertes Verhalten; nur `s.ready` selbst ist geschützt.
- Teil 4 – `synchronized`: Legt das Freigeben eines Locks (Ende eines `synchronized`-Blocks, Spec 14.3, oder Schreiben
  einer `synchronized`-Variable, Spec 14.2) die Reihenfolge gegenüber einem späteren Nehmen desselben Locks in einem
  anderen Thread fest, mit allem, was die beiden Threads davor bzw. danach tun? Nach F20 C ist ein Zugriff nur
  geschützt, wenn beide Zugriffe in Blöcken stehen, die **diese** Variable sperren. Beispiel wie in Teil 3, aber mit
  `synchronized bool ready = false;` statt `volatile bool ready = false;`; ebenso zwei Threads, die
  `synchronized (s.ready) { s.data = 42; }` bzw. `synchronized (s.ready) { v = s.data; }` ausführen (`v` ist eine
  lokale Variable).
  - A: Ja. Kein Data Race; `consume` gibt 42, und `v` ist 0 oder 42, je nachdem, welcher Block zuerst läuft.
    **(Empfehlung; ein Lock ordnet die Blöcke, die ihn nehmen)**
  - B: Nein. `synchronized` schützt nur die gesperrte Variable selbst; die Zugriffe auf `s.data` sind ein Data Race,
    also undefiniertes Verhalten.
- Teil 5 – Ist die Berechnung des Startwerts einer Deklaration ein Schreiben im Sinn von F20 C? F20 C (Bedeutung) sagt:
  "Schreiben schließt `++`, `--`, `+=` und die übrigen Zuweisungsformen ein"; ein Startwert ist keine Zuweisung (Spec
  5.1, Spec 6). Das wirkt, wenn ein anderer Thread die Variable ohne festgelegte Reihenfolge liest oder schreibt, z.B.
  ein Feld eines Objekts, das ein Thread erzeugt und über eine `volatile`-Variable einem anderen Thread übergibt, oder
  (mit Teil 1 B) eine lokale Variable mit Startwert, die ein neuer Thread über `ref` liest.
  - A: Ja, ein Startwert ist ein Schreiben; er kann Teil eines Data Race sein. **(Empfehlung; jeder Wert, den eine
    Variable bekommt, zählt gleich)**
  - B: Nein, ein Startwert ist nie Teil eines Data Race, außer im Fall von Spec 10.6 (*Writing without a use*, F124
    Teil 8 A), in dem der Moment, in dem ein `static`-Feld seinen Wert bekommt, als Schreiben zählt.
- Teil 6 – Ist ein Element eines Arrays eine Variable im Sinn von F20 C? Beispiel: Zwei Threads führen ohne festgelegte
  Reihenfolge `a[0] = 1;` und `a[0] = 2;` mit demselben Array `a` aus, zwei andere `a[0] = 1;` und `a[1] = 2;`.
  - A: Ja, jedes Element ist eine eigene Variable: `a[0] = 1;` und `a[0] = 2;` sind ein Data Race, `a[0] = 1;` und
    `a[1] = 2;` nicht. **(Empfehlung; dieselbe Regel wie bei Feldern eines Objekts)**
  - B: Nein. Zugriffe auf Elemente sind nie ein Data Race; ein Lesen gibt einen der geschriebenen Werte, und nach den
    beiden Schreibzugriffen hat `a[0]` den Wert 1 oder 2.

**F136 – Referenzparameter eines Threads nach dem Ende der Variable.** (Spec 14.1, 13.1; Entwurf 4, Zeile *Threads*;
verwandt mit F133 Teil 4; entstanden in Aufgabe M0.11) Ein Referenzparameter steht für die Variable des Aufrufers
(Spec 13.1). Bei einem gewöhnlichen Aufruf besteht diese Variable, solange die aufgerufene Funktion läuft. Ein Thread
kann aber weiterlaufen, wenn die Funktion, die ihn gestartet hat, ohne `join()` zurückkehrt; ihre lokalen Variablen
und Parameter bestehen dann nicht mehr. Was gilt, wenn der Thread dann über den Referenzparameter liest oder schreibt,
sagt keine Antwort. Beispiel:
```
fn addTo(&i32 total, i32 n) { total += n; }

fn startOnly() {
  i32 total = 0;
  Thread t = new Thread(&addTo, ref total, 1);
}                                            // kehrt ohne t.join() zurück; der Thread kann total noch schreiben
```
- A: Ein Lesen oder Schreiben über den Referenzparameter, nachdem die Variable nicht mehr besteht, ist undefiniertes
  Verhalten. Der Compiler übersetzt das Beispiel ohne Meldung. **(Empfehlung; wie bei einem *object reference* auf ein
  Array mit eigenem Speicher, das nicht mehr besteht, F25 A und Spec 8.1)**
- B: Wie A zur Laufzeit; zusätzlich gibt der Compiler eine Warnung auf der Zeile von `new Thread(…)`, wenn eine
  Funktion eine eigene lokale Variable oder einen eigenen Parameter mit `ref` an `new Thread(…)` übergibt und nicht auf
  jedem Weg danach `join()` dieses Threads aufruft. Das Beispiel gibt eine Warnung.

---

## V – Neue Sprachmittel des Besitzers (Nachtrag 18.11.2026)

**Klarstellung:** Der Buchstabe V benennt hier nur die Gruppe. Ihre Fragen sind entstanden, als der Besitzer am
18.11.2026 neue Sprachmittel verlangt hat. Das Gespräch fasst der Entwurf
`docs/superpowers/specs/2026-11-18-switch-match-design.md` zusammen (im Folgenden *Entwurf switch-match*). Der Besitzer
hat ihn am 18.11.2026 freigegeben, mit dem Wortlaut: „ich werde jetzt jetzt nicht nochmal das durchlesen, was du
gemacht hast. Da wir hier das ganze mit frage anwort gemacht haben mit Beispielen, winke ich das ausnahmsweise mal
durch.“ Für die Antworten dieser Gruppe gilt:
- Wo der Besitzer zwischen Optionen gewählt hat, stehen die Optionen so, wie sie ihm gezeigt wurden; nur die Form
  (Liste mit Buchstaben, Markierung **(Empfehlung)**) folgt diesem Dokument. Der Wortlaut seiner Antwort steht in
  „…“.
- Ein *Vorschlag* wurde dem Besitzer im Gespräch gezeigt, und er hat ihm nicht widersprochen. Eine *Festlegung* hat
  der Bauende nach dem Gespräch getroffen und dem Besitzer mit dem Entwurf vorgelegt. Eine *Folgerung* hat der Bauende
  vor der Freigabe aus einer Antwort oder der Spec gezogen und in den Entwurf geschrieben. Mit der Freigabe gelten
  Vorschläge, Festlegungen und diese Folgerungen als Antworten des Besitzers vom 18.11.2026.
- Eine *Folgerung des Bauenden* ist erst nach der Freigabe entstanden (im Entwurf switch-match "Folgerung nach der
  Freigabe") oder beim Schreiben der Spec. Sie ist **keine** Antwort des Besitzers. Sie schreibt nur aus, was aus einer
  Antwort oder der Spec folgt, und nennt ihre Quelle.
- Jeder Punkt, den der Entwurf switch-match "Offen" nennt, und jede Lücke, die beim Schreiben der Spec gefunden wurde,
  ist ein eigener Teil mit Optionen und Empfehlung, ohne Antwort.

In der Spec heißt der Wert hinter `switch` *selector* (hier: Wahlwert), ein Fall *case clause*, ein Wert hinter `case`
*case value*, eine Bedingung hinter `case` in `match` *match condition*, ein Wert, den ein Ausdruck liefert, *result*.
In den Beispielen sind `k`, `n`, `s`, `a`, `b`, `x`, `t`, `count`, `item`, `values`, `queue` und die Namen von Funktionen
Platzhalter, soweit nicht anders gesagt; `LIMIT` ist eine globale Konstante.

**F137 – `switch` und `yield`.** (Spec 0.2, 2.3, 4.2, 4.5, 6, 6.1, 6.2, 6.3, 6.4, 7.6, 8.8; Entwurf switch-match 5.1,
5.3 und 5.4; entstanden aus einem Wunsch des Besitzers) Wortlaut des Besitzers (18.11.2026): „ich will es wie in
Java(also wie der neue und alte switch) machen und zusätzlich den Java switch selbst übernehmen sowie das yield
schlüsselwort.“ `switch`, `case`, `default` und `yield` werden neue Schlüsselwörter. Beispiel aus dem Gespräch:
```
switch (k) {                       // neue Form
  case 1, 2 -> retry();
  case 3    -> { log(k); stop(); }
  default   -> fail();
}

switch (k) {                       // alte Form
  case 1:
    i32 n = 5;
    defer log(n);
  case 2:                          // Durchfallen aus case 1
    count++;
    break;
  default:
    fail();
}

i32 size = switch (k) {            // als Ausdruck
  case 1 -> 10;
  case 2 -> { i32 t = compute(); yield t * 2; }
  default -> 0;
};
```
- Teil 1 – Formen. Der Besitzer hat die Formen selbst genannt (Wortlaut oben); Optionen wurden nicht gezeigt.

  **Antwort (18.11.2026):** Wortlaut oben. **Bedeutung** (Entwurf switch-match 5.1 und 5.3, *Besitzer*): Es gibt zwei
  Formen: die alte mit `case …:` und Durchfallen bis `break`, die neue mit `case … ->` ohne Durchfallen. Beide gibt es
  als Anweisung und als Ausdruck. `yield` wird ein neues Schlüsselwort.
- Teil 2 – Gültigkeitsbereich in der alten Form. Gezeigt mit dem Beispiel
  `case 1: i32 n = 5; defer log(n); case 2: n = n + 1;`:
  - A: Der ganze Rumpf des `switch` ist ein Block (wie in Java): `n` gilt bis zum Ende des `switch`, und `log(n)`
    läuft am Ende des `switch`. **(Empfehlung)**
  - B: Jede Gruppe von `case …:` bis zum nächsten `case` ist ein eigener Block: `n` gilt nur in `case 1`, und `log(n)`
    läuft beim Übergang zu `case 2`.

  **Antwort (18.11.2026):** „B“. **Bedeutung** (Entwurf switch-match 5.1, *Besitzer*): Jede Gruppe von `case …:` bis
  zum nächsten `case` bzw. `default` ist ein eigener Block. Im Beispiel gilt `n` nur in `case 1`; `n = n + 1;` in
  `case 2` ist ein Fehler. Beim Durchfallen endet der Block von `case 1`, sein `defer` läuft, dann beginnt der Block
  von `case 2`.
- Teil 3 – `switch` mit dem Wert `null`. Gezeigt:
  - A: `case null` ist erlaubt; fehlt er und ist der Wert `null`, ist das ein Laufzeitfehler mit Exit-Code 70 (neuer
    Fall in Spec 0.2). **(Empfehlung)**
  - B: `null` geht an `default`; ohne `default` geschieht nichts.
  - C: undefiniertes Verhalten, wie ein Zugriff über `null` (Spec 8.7).

  **Antwort (18.11.2026):** „A nehme ich“. **Bedeutung** (Entwurf switch-match 5.4, *Besitzer* und *Folgerung*):
  `case null` ist erlaubt, auch als `case null, default ->`. Ist der Wert hinter `switch` `null` und gibt es kein
  `case null`, stoppt das Programm mit einem Laufzeitfehler (Spec 0.2, Fall 6), auch wenn es ein `default` gibt. Das
  gilt für jeden `switch`, dessen Wert `null` sein kann, also auch für einen `switch` über `str` (Spec 8.5). Was für
  `null` zusammen mit einem Typmuster gilt, steht in F140.
- Teil 4 – Vorschläge, Festlegung und Folgerungen zu `switch` und `yield` (Entwurf switch-match 5.1 und 5.3):
  1. (Vorschlag) In einem `switch` stehen nur `:`-Fälle oder nur `->`-Fälle; Mischen ist ein Fehler.
  2. (Vorschlag) Der Wert hinter `switch` hat einen Ganzzahltyp, `chr`, `str` oder den Typ einer Klasse bzw. eines
     Interfaces (für Typmuster, F140). `bool`, `f32` und `f64` sind Fehler.
  3. (Vorschlag) Die Werte hinter `case` sind zur Übersetzungszeit fest (Literale und globale Konstanten, Begriff
     *fixed at compile time* aus Spec 8.4). Mehrere Werte stehen durch `,` getrennt. Derselbe Wert zweimal ist ein
     Fehler. `str` wird nach dem Inhalt verglichen (Spec 8.5 kennt sonst nur `==` nach Adresse).
  4. (Vorschlag) `default` ist optional. Pflicht ist es bei einem `switch`-Ausdruck und bei jedem `switch` mit
     Typmustern; fehlt es dort, ist das ein Fehler.
  5. (Vorschlag) Ein Fall, der nie erreicht werden kann, ist ein Fehler. (Festlegung) Das ist nur dann so, wenn (a)
     derselbe Wert schon in einem früheren Fall steht oder (b) ein früherer Fall dasselbe oder ein allgemeineres
     Typmuster **ohne** `when` hat (F140). Ein `when` und eine `match`-Bedingung sind nie ein Grund für "nie
     erreichbar", auch wenn ihr Wert schon beim Übersetzen feststeht (z.B. `case true ->`).
  6. (Vorschlag) `break` beendet den `switch` in beiden Formen. In einem `switch`-Ausdruck sind `break`, `continue`
     und `return`, die aus dem Ausdruck herausführen, Fehler. (Folgerung) `continue` in einer `switch`-Anweisung
     innerhalb einer Schleife bezieht sich auf die Schleife.
  7. (Vorschlag) `yield x;` steht nur in einem `switch`- oder `match`-Ausdruck und liefert dessen Wert. In der alten
     Form muss jeder Weg durch einen Fall mit `yield` enden; ein Durchfallen bis zum Ende ist ein Fehler. (Folgerung)
     `yield` bezieht sich auf den innersten `switch`- bzw. `match`-Ausdruck, der es umgibt. (Folgerung) Alle
     Schlüsselwörter sind reserviert (Spec 2.3), also auch `yield`.

  **Antwort (18.11.2026):** angenommen mit der Freigabe des Entwurfs switch-match („… winke ich das ausnahmsweise mal
  durch.“; voller Wortlaut in der Klarstellung dieser Gruppe). Die Vorschläge 1, 2, 3, 6 und 7 wurden im Gespräch
  zusammen mit Teil 2 gezeigt, die Vorschläge 4 und 5 und die Werte mit `,` aus Vorschlag 3 zusammen mit Teil 3.

  **Folgerungen des Bauenden** (keine Antworten des Besitzers):
  - (Entwurf switch-match 5.1, *Folgerung nach der Freigabe*; Quelle: Punkt 6) Spec 6 sagte "`break;` ends the
    innermost `while` or `for` loop … A `break;` … that no loop encloses is an error". Jetzt beendet `break;` die
    innerste Schleife, `switch`- oder `match`-Anweisung, die es umgibt; ein `break;`, das keine davon umgibt, ist ein
    Fehler. Den Satz "Section 6 has no `switch` statement" in Spec 6.3 ersetzt ein Satz zu `#case`.
  - (Entwurf switch-match 5.3, *Folgerung nach der Freigabe*; Quelle: Punkt 7) In der alten Form darf ein Fall in einen
    späteren durchfallen; jeder Weg vom Beginn eines Falls muss vor dem Ende des Ausdrucks ein `yield` erreichen. In
    der neuen Form hat ein Fall mit Block kein Durchfallen; jeder Weg durch den Block muss mit `yield` enden. "Weg"
    meint die Wege von Spec 8.8.
  - (Quelle: Teil 1 und 2, Punkt 7 und der vorige Punkt; Spec 8.8, *Path*) Spec 8.8 zählt Wege nun auch an `switch` und
    `match`: ein Weg darf in jeden Fall gehen und, ohne `default`, an der Anweisung vorbei, egal welchen Wert der
    Wahlwert und die Bedingungen haben; in der alten Form geht er vom Ende eines Falls in den nächsten. Ob Wahlwert und
    Bedingungen Wege einschränken können, ist Teil 6.
  - (Quelle: Teil 1, "der Wert hinter `switch`"; Punkt 2) Der Wahlwert wird einmal ausgewertet, bevor ein Fall gewählt
    wird.
  - (Quelle: Punkt 2) Die Typen in Punkt 2 sind abschließend: auch ein Wahlwert eines Zeiger-, Funktionszeiger- oder
    Array-Typs ist ein Fehler.
  - (Quelle: Punkt 3, "Literale und globale Konstanten"; Spec 8.4) Hinter `case` darf jedes Literal stehen (auch ein
    Zeichen- oder String-Literal), eine globale Konstante oder ein Ausdruck, der nach Spec 8.4 *fixed at compile time*
    ist; ob ein Ausdruck mit Cast dazugehört, ist nach Spec 8.4 offen (F108).
  - (Quelle: Punkt 3, "Derselbe Wert"; Spec 4.2, erster Punkt, zweiter Unterpunkt) Ein Ganzzahl- oder Zeichen-Literal
    hinter `case` bekommt den Typ des Wahlwerts, wenn dieser ein Ganzzahltyp ist und der Wert hineinpasst, so wie ein
    Literal neben einem Operanden dieses Typs bei `==`; passt er nicht hinein, gilt Teil 7.
  - (Quelle: Teil 3 und Punkt 3) `case null` passt nur bei einem Wahlwert, der `null` sein kann (`str`, Klasse,
    Interface); bei einem anderen Wahlwert ist `case null` ein Fehler, weil `null` kein Literal ist (Spec 2.3) und dort
    auch sonst kein Wert hinter `case` stehen darf.
- Teil 5 – Wird `when` ein Schlüsselwort? (Spec 2.3; Entwurf switch-match 5.1, *Offen*) `when` steht hinter einem
  Typmuster (F140): `case Circle c when c.radius > 1.0 -> big(c);`. Bisher ist jedes Wort mit fester Stelle in der
  Syntax ein Schlüsselwort (Spec 2.3). Bis zur Antwort steht `when` nicht in der Tabelle von Spec 2.3, und die Spec
  sagt nicht, ob `when` ein Bezeichner ist; kein Test prüft `when` (kein Java-Test, keine `.ipp`-Datei).
  - A: `when` wird ein Schlüsselwort und ist reserviert; `i32 when = 1;` ist ein Fehler. **(Empfehlung; wie alle
    bisherigen Wörter mit fester Stelle in der Syntax)**
  - B: `when` bleibt ein Bezeichner und hat nur direkt hinter einem Typmuster in einem `case` eine Bedeutung;
    `i32 when = 1;` bleibt erlaubt.
- Teil 6 – Wahlwert, `match`-Bedingung und `when` als Bedingung im Sinn von Spec 8.8. (Spec 8.8, 7.6, 6.4, 6.5;
  Entwurf switch-match 5.1 und 5.3, *Offen*) Spec 8.8 lässt einen Weg an `if`, `while` und `for` in jede Richtung
  gehen. Nur eine *condition* kann einen *fixed value* haben oder Wege einschränken (*may restrict paths*), und welche
  Wege dann zählen, ist offen (F95 Teil 1, F116). Beispiel:
  ```
  const i32 MODE = 1;

  fn i32 pick(i32 a) {
    i32 v = switch (MODE) {
      case 1 -> a;
      default -> { if (a > 0) { yield a; } }
    };
    return v;
  }
  ```
  Der Block nach `default` hat einen Weg ohne `yield`; mit `MODE` = 1 wird `default` aber nie gewählt.
  - A: Wahlwert, `match`-Bedingung und `when` sind keine *conditions*: ein Weg geht immer in jeden Fall, auch wenn ihr
    Wert beim Übersetzen feststeht. Im Beispiel ist der Block nach `default` ein Fehler.
  - B: Sie sind *conditions* wie die Bedingung von `if`: wo sie einen *fixed value* haben oder Wege einschränken
    können, gelten dieselben offenen Fälle von Spec 8.8 (F95 Teil 1, F116); ob das Beispiel ein Fehler ist, hängt dann
    an deren Antwort. **(Empfehlung; dieselbe Regel wie bei `if`)**

  Bis zur Antwort ist an diesen Stellen auch die Regel "jeder Weg endet mit `yield`" (Spec 7.6) nicht festgelegt
  (Entwurf switch-match 5.3, *Offen*), ebenso die Sichtbarkeit einer Bindung von `instanceof` (F140).
- Teil 7 – Ein Wert hinter `case`, der nicht zum Wahlwert passt. (Spec 6.4, 4.2; Entwurf switch-match 5.1, *Offen*)
  Beispiele: `case 300` bei einem Wahlwert vom Typ `u8`; `case "a"` bei einem Wahlwert vom Typ `i32`; eine globale
  Konstante vom Typ `i64` bei einem Wahlwert vom Typ `i32`.
  - A: Fehler. **(Empfehlung; ein solcher Fall ist fast immer ein Schreibfehler)**
  - B: Erlaubt; der Wert passt nie. Der Fall ist kein Fehler, weil Teil 4 Punkt 5 nur doppelte Werte und verdeckte
    Typmuster als "nie erreichbar" zählt.
  - C: Ein Literal außerhalb des Bereichs wie B, ein Wert eines anderen Typs wie A.
- Teil 8 – Stellung und Anzahl von `default`. (Spec 6.4, 6.5; Stellung: Entwurf switch-match 5.1, *Offen*; Anzahl beim
  Schreiben der Spec gefunden) Beispiel in der alten Form:
  ```
  switch (k) {
    case 1:
      first();
    default:
      other();
    case 2:
      second();
  }
  ```
  - A: `default` darf an jeder Stelle stehen; in der alten Form fällt die Ausführung aus `default` in den folgenden
    Fall durch (im Beispiel nach `other()` in `second()`). **(Empfehlung)**
  - B: `default` steht nur als letzter Fall; sonst ist es ein Fehler.

  In beiden Optionen ist ein zweites `default` (auch als `case null, default`) ein Fehler, weil nur eines gewählt
  werden kann.
- Teil 9 – Typ eines `switch`- oder `match`-Ausdrucks. (Spec 4.5, 4.2; Entwurf switch-match 5.1, *Offen*; die Literale
  beim Schreiben der Spec gefunden) Spec 4.5 legt nur fest: Haben alle Ergebnisse denselben Typ und ist keins ein
  Ganzzahl-Literal, Zeichen-Literal oder `null`, hat der Ausdruck diesen Typ. Beispiele (`Circle` ist eine
  Unterklasse von `Shape`, beide Platzhalter):
  ```
  fn f(i32 k, i32 a, i64 b, Circle c, Shape s) {
    i64 x = switch (k) { case 1 -> a; default -> b; };       // i32 und i64
    i64 y = switch (k) { case 1 -> 10; default -> b; };      // Literal und i64
    i64 z = switch (k) { case 1 -> 10; default -> 20; };     // zwei Literale
    Shape t = switch (k) { case 1 -> c; default -> s; };     // Unterklasse und Oberklasse
    str u = switch (k) { case 1 -> null; default -> "x"; };  // null und str
  }
  ```
  - A: Die Regeln von Spec 4.4 gelten für die Ergebnisse wie für die zwei Zweige von `c ? a : b`: gleicher Typ →
    dieser Typ; `null` neben einem Typ, dessen Werte *object references* sind → dieser Typ; die in Spec 4.4 offenen
    Fälle (F89, F91, F92) sind auch hier offen; jeder andere Unterschied ist ein Fehler. Im Beispiel: `x` ist ein
    Fehler, `u` hat den Typ `str`, `y`, `z` und `t` bleiben offen wie F91 bzw. F89.
  - B: Der Ausdruck hat den erwarteten Typ seiner Stelle (Spec 4.1, erste Tabelle), und jedes Ergebnis muss diesen Typ
    haben wie ein Wert an dieser Stelle (Literale bekommen ihn nach Spec 4.2, `null` und Upcasts nach Spec 4.1,
    *Exceptions*). An einer Stelle ohne erwarteten Typ gilt A. Im Beispiel: `x` ist ein Fehler (`a` hat den Typ
    `i32`, nicht `i64`), `y`, `z`, `t` und `u` sind erlaubt. **(Empfehlung; ein Ausdruck steht meist an einer Stelle
    mit erwartetem Typ, und Literale bekommen dort ohne Sonderregel ihren Typ)**
- Teil 10 – Was heißt "nach dem Inhalt" bei `str`? (Spec 6.4, 8.5; Entwurf switch-match 5.1, *Offen*) Beispiel:
  `switch (s) { case "ab" -> f(); case "é" -> g(); default -> h(); }`, einmal mit `s` = `"a\u0062"`, einmal mit
  einem `s`, das `é` als `e` und U+0301 (kombinierender Akut) schreibt. `"é"` ist im Beispiel U+00E9.
  - A: Gleiche Länge (`s.length`) und an jeder Stelle dieselbe UTF-16-Einheit. `"a\u0062"` passt zu `"ab"`; `e` mit
    U+0301 passt nicht zu `"é"`. Zwei Werte hinter `case` sind derselbe Wert, wenn sie so gleich sind:
    `case "ab", "a\u0062"` ist ein Fehler. **(Empfehlung; einfach und schnell, wie ein Vergleich zweier Arrays)**
  - B: Wie A, aber nach einer Unicode-Normalisierung (NFC) beider Texte: auch `e` mit U+0301 passt zu `"é"`.
- Teil 11 – `->` und `:` in einem Wert hinter `case`. (Spec 6.4, 6.5; Entwurf switch-match 5.1, *Offen*) `->` ist auch
  der Zugriff über einen Zeiger (Spec 9.1), und `:` steht auch im Bedingungsoperator. Beispiele: `case p->ok -> f();`
  in einem `match` (`p` ist ein Zeiger auf ein Objekt mit dem Feld `bool ok`) und `case c ? a : b:` in der alten Form.
  - A: Ein Wert hinter `case`, der `->` oder einen Bedingungsoperator außerhalb von Klammern enthält, ist ein Fehler;
    man schreibt `case (p->ok) -> f();` bzw. `case (c ? a : b):`. **(Empfehlung; eindeutig für Leser und Parser)**
  - B: Erlaubt ohne Klammern: das letzte `->` bzw. `:` vor dem Rumpf des Falls trennt den Wert vom Rumpf, davor
    stehende gehören zum Wert. `case p->ok -> f();` hat den Wert `p->ok`.
- Teil 12 – `goto` und Fälle. (Spec 6.1, 6.4, 6.5, 7.6; Entwurf switch-match 5.1, *Offen*) Spec 6.1 verbietet heute
  nur, eine Deklaration zu überspringen und in einen `with`- oder `synchronized`-Block zu springen. Beispiel:
  ```
  fn jumps(i32 k) {
    goto inside;                   // (1) in einen Fall hinein
    switch (k) {
      case 1:
  inside:
        f();
      case 2:
        goto inside;               // (2) von einem Fall in einen anderen desselben switch
    }
    i32 v = switch (k) {
      case 1 -> { goto out; }      // (3) aus einem switch-Ausdruck heraus
      default -> { yield k; }
    };
  out:
  }
  ```
  - A: Alle drei sind Fehler: ein Fall wird nur über seinen `case` betreten, ein Ausdruck nur mit `yield` verlassen.
    **(Empfehlung; wie beim `with`-Block)**
  - B: (1) und (2) sind erlaubt, soweit Spec 6.1 (Deklaration überspringen) nicht greift; (3) ist ein Fehler.
  - C: Alle drei sind erlaubt, soweit Spec 6.1 nicht greift. Bei (3) bekommt `v` keinen Wert, und der Rest der
    Anweisung, in der der Ausdruck steht, läuft nicht.
- Teil 13 – Gelabeltes `break` für `switch` und `match`. (Spec 6.2; Entwurf switch-match 5.1, *Offen*) Beispiel:
  ```
  fn search(i32 k) {
  pick:
    switch (k) {
      case 0 -> {
        for (i32 i = 0; i < 3; i++) {
          if (i == k) {
            break pick;
          }
        }
      }
      default -> f();
    }
  }
  ```
  - A: Ein Label darf direkt vor einer `switch`- oder `match`-Anweisung stehen; `break name;` beendet sie, auch aus
    einer Schleife darin. `continue name;` mit diesem Label bleibt ein Fehler. **(Empfehlung)**
  - B: Fehler wie bisher: ein Label für `break name;` steht nur vor einer Schleife.
- Teil 14 – Warnung bei einer Bedingung mit festem Wert. (Spec 6.5; für `when`: F140; Entwurf switch-match 5.1,
  *Offen*) Beispiel: `match { case true -> f(); case x > 0 -> g(); }`. Der zweite Fall ist nach Teil 4 Punkt 5 kein
  Fehler.
  - A: Keine Warnung. **(Empfehlung; Teil 4 Punkt 5 behandelt diese Fälle bewusst als erreichbar)**
  - B: Eine Warnung auf der Zeile der Bedingung, wenn ihr Wert beim Übersetzen feststeht.
- Teil 15 – `yield` im Rumpf eines Lambdas. (Spec 7.6, 13.2; Entwurf switch-match 5.3, *Offen*) Beispiel:
  ```
  i32 v = switch (k) {
    case 1 -> {
      @fn i32 () g = lambda i32 () { yield k; };
      yield g();
    }
    default -> k;
  };
  ```
  - A: Fehler: ein `yield` im Rumpf eines Lambdas bezieht sich nie auf einen Ausdruck außerhalb des Lambdas, so wie
    ein `return` dort nur das Lambda beendet (Spec 6.3). **(Empfehlung)**
  - B: Das `yield` bezieht sich auf den `switch`-Ausdruck um das Lambda.
- Teil 16 – `yield` und `defer`. (Spec 6.3, 7.6; Entwurf switch-match 5.3, *Offen*) Spec 6.3 zählt die Wege aus einem
  Block abschließend auf (Ende, `return`, `break`, `continue`); `yield` fehlt dort. Das Durchfallen ist durch Teil 2
  entschieden. Beispiel:
  ```
  i32 v = switch (k) {
    case 1 -> {
      defer log(1);
      yield a;                     // (1) läuft log(1)?
    }
    case 2 -> {
      defer { yield b; }           // (2) yield in einer aufgeschobenen Anweisung
      yield a;
    }
    default -> k;
  };
  ```
  - A: Wie bei `return`: (1) verlässt `yield` Blöcke, laufen ihre ausstehenden aufgeschobenen Anweisungen; (2) ein
    `yield`, das aus einer aufgeschobenen Anweisung herausführt, ist ein Fehler. **(Empfehlung)**
  - B: (1) wie A; (2) erlaubt: das `yield` in der aufgeschobenen Anweisung ersetzt den Wert des ersten `yield`.
- Teil 17 – Anweisungen direkt nach `->`. (Spec 6.4, 6.5; beim Schreiben der Spec gefunden) Fest sind nur ein Block und
  ein Aufruf mit `;` (die Beispiele des Gesprächs). Beispiele: `case 1 -> x = 0;`, `case 1 -> count++;`,
  `case 1 -> return;`, `case 1 -> break;`, `case 1 -> i32 n = 5;`, `case 1 -> defer f();`.
  - A: Jede Anweisung aus Spec 6 darf ohne Block stehen, außer der Deklaration einer lokalen Variable oder Konstante,
    einer Anweisung mit Label und `defer`; diese drei sind ein Fehler. **(Empfehlung; eine Deklaration und ein `defer`
    hätten ohne Block keine Wirkung über die Anweisung hinaus)**
  - B: Nur ein Block oder ein Aufruf mit `;`; alles andere ist ein Fehler (man schreibt `case 1 -> { x = 0; }`).
  - C: Wie B, zusätzlich eine Zuweisung, eine Verbundzuweisung, `x++` und `x--`.
- Teil 18 – `switch` und `match` ohne Fall. (Spec 6.4, 6.5; beim Schreiben der Spec gefunden) Beispiele:
  `switch (k) { }` und `match { }`.
  - A: Fehler. **(Empfehlung; eine solche Anweisung tut nichts)**
  - B: Erlaubt; ein `switch` wertet nur den Wahlwert aus (bei `null` ein Laufzeitfehler nach Teil 3), ein `match` tut
    nichts.
- Teil 19 – `null` zusammen mit Werten in einem Fall. (Spec 6.4; beim Schreiben der Spec gefunden; zu Typmustern: F140)
  Teil 3 nennt `case null` und `case null, default`. Beispiel mit `s` vom Typ `str`:
  `switch (s) { case null, "" -> empty(); default -> other(); }`.
  - A: Erlaubt: der Fall passt zu `null` und zu den Werten. **(Empfehlung; anders als bei einem Typmuster entsteht
    keine Variable, die dann `null` wäre)**
  - B: Fehler, wie `case null, Circle c` bei Typmustern (Entwurf switch-match 5.4, *Festlegung*): neben `null` darf
    nur `default` stehen.
- Teil 20 – Stellung eines `switch`- oder `match`-Ausdrucks. (Spec 7.6, 7.1, 7.2; beim Schreiben der Spec gefunden)
  Spec 7.1 gibt beiden keine Stufe. Beispiele: `i32 n = 1 + switch (k) { case 1 -> a; default -> b; };` und
  `i64 m = switch (k) { case 1 -> s; default -> t; }.length;` (`s` und `t` vom Typ `str`).
  - A: Als Operand eines Operators und mit einem Postfix-Teil nur in Klammern: `1 + (switch (k) { … })`; ohne
    Klammern ist das ein Fehler. **(Empfehlung)**
  - B: Ein `switch`- und ein `match`-Ausdruck sind Operanden wie ein Name: `1 + switch (k) { … }` und
    `switch (k) { … }.length` sind erlaubt.

**F138 – `match`.** (Spec 2.3, 6, 6.5, 7.6, 8.8; Entwurf switch-match 5.2; entstanden aus einem Wunsch des Besitzers)
Wortlaut des Besitzers (18.11.2026): „Für jeden case gibt man einen Ausdruck ein, der auch eine Funktion sein kann. Der
Block des ersten ausdrucks der true ergibt wird ausgeführt.“ `match` wird ein neues Schlüsselwort. Beispiel:
```
match {
  case isEmpty(queue)  -> wait();
  case count > LIMIT   -> flush();
  default              -> push(item);
}
```
- Teil 1 – Ausdruck oder Funktionswert hinter `case`. Gezeigt:
  - A: Hinter `case` steht immer ein Ausdruck vom Typ `bool`, wie die Bedingung von `if`. `case check ->` mit
    `@fn bool () check` ist ein Fehler; man schreibt `case check() ->`. **(Empfehlung)**
  - B: Hinter `case` darf auch ein Funktionswert vom Typ `@fn bool ()` stehen; `match` ruft ihn auf.

  **Antwort (18.11.2026):** „A“. **Bedeutung** (Entwurf switch-match 5.2, *Besitzer*): Hinter jedem `case` steht ein
  Ausdruck; der Block des ersten, der `true` ergibt, wird ausgeführt. Der Ausdruck hat immer den Typ `bool`; einen
  Funktionswert ruft `match` nicht auf.
- Teil 2 – Formen und Vorschläge (Entwurf switch-match 5.2). (Besitzer) `match` hat dieselben zwei Formen wie `switch`
  (F137 Teil 1, „wie in Java (also wie der neue und alte switch)“). Gezeigt im Gespräch, vom Besitzer nicht
  widersprochen:
  1. (Vorschlag) Die Bedingungen werden von oben nach unten ausgewertet; nach der ersten, die `true` ergibt, wird keine
     weitere ausgewertet.
  2. (Vorschlag) In der alten Form fällt die Ausführung nach dem gewählten Fall in die folgenden Blöcke durch, bis
     `break`; deren Bedingungen werden dabei nicht ausgewertet. Jede Gruppe ist ein eigener Block wie bei `switch`
     (Folgerung aus F137 Teil 2).
  3. (Vorschlag) `default` läuft, wenn kein Fall `true` ergibt; optional bei einer Anweisung, Pflicht bei einem
     `match`-Ausdruck.
  4. (Vorschlag) `match` gibt es auch als Ausdruck mit `yield` (F137).
  5. (Vorschlag) Kein `when` und keine Typmuster in `match`.
  6. (Vorschlag) Schreibweise: `match` steht ohne Klammer und ohne Wert direkt vor `{`.
  7. (Festlegung, F137 Teil 4 Punkt 5) Eine `match`-Bedingung ist nie ein Grund für "nie erreichbar".

  **Antwort (18.11.2026):** angenommen mit der Freigabe des Entwurfs switch-match (Wortlaut in der Klarstellung dieser
  Gruppe).

  **Folgerungen des Bauenden** (keine Antworten des Besitzers):
  - (Entwurf switch-match 5.2, *Folgerung nach der Freigabe*; Quelle: "dieselben zwei Formen wie bei `switch`") Das
    Mischverbot, `break` sowie `break`, `continue` und `return` in einem Ausdruck gelten für `match` wie in F137 Teil 4
    Punkt 1 und 6 für `switch`.
  - (Quelle: Punkt 1; F137, Folgerungen zu Spec 8.8) An einem `match` geht ein Weg in jeden Fall; dabei liegen die
    Bedingung dieses Falls und alle Bedingungen darüber auf dem Weg.
- Teil 3 – Mehrere Bedingungen in einem Fall. (Spec 6.5; beim Schreiben der Spec gefunden) Bei `switch` stehen mehrere
  Werte durch `,` getrennt. Beispiel: `match { case a < 0, b < 0 -> f(); default -> g(); }`.
  - A: Fehler; man schreibt `case a < 0 || b < 0 ->`. **(Empfehlung; `||` sagt dasselbe)**
  - B: Erlaubt: der Fall wird gewählt, wenn eine der Bedingungen `true` ergibt; sie werden von links nach rechts
    ausgewertet, nach der ersten, die `true` ergibt, keine weitere.

Die offenen Teile 6, 8, 11, 12, 13, 14, 17 und 18 von F137 gelten auch für `match` (Spec 6.5 nennt sie), die Teile 9,
15, 16 und 20 auch für den `match`-Ausdruck.

**F139 – for-each.** (Spec 6, 6.2, 6.6; Entwurf switch-match 5.7; entstanden aus einer Vorschlagsliste des Bauenden, aus
der der Besitzer am 18.11.2026 „for-each“ gewählt hat) Beispiel:
```
i32[] values = {1, 2, 3};
for (i32 x : values) { x = 0; }      // x ist eine Kopie, values bleibt {1, 2, 3}
for (&i32 x : values) { x = 0; }     // x steht für das Element, values wird {0, 0, 0}
```
- Teil 1 – Formen. Gezeigt:
  - A: Nur die Kopie: `for (i32 x : a)`.
  - B: Zusätzlich `for (&i32 x : a)`: `x` steht für das Element und schreibt es; bei einem konstanten Array und bei
    `str` ist diese Form ein Fehler. **(Empfehlung)**

  **Antwort (18.11.2026):** „bei den for each nehme ich Option B“. **Bedeutung** (Entwurf switch-match 5.7,
  *Besitzer*): Beide Formen. Bei `&` steht `x` für das Element wie ein Referenzparameter (Spec 13.1). Bei einem
  *constant owned array* (Spec 8.1) und bei `str` ist die `&`-Form ein Fehler, weil man dort keine Elemente schreiben
  darf (Spec 8.4).
- Teil 2 – Vorschläge und Folgerung (Entwurf switch-match 5.7):
  1. (Vorschlag) for-each über einen `str` liefert `chr`.
  2. (Folgerung) Die Länge kommt zur Laufzeit aus `a.length` (Spec 8.4); for-each geht deshalb auch bei `T[]`.
  3. (Vorschlag) Der Ausdruck hinter `:` wird einmal ausgewertet; eine Zuweisung an die Array-Variable in der Schleife
     ändert nicht, worüber die Schleife läuft. `break`, `continue` und Labels (Spec 6.2) gelten wie bei `for`.

  Kein Teil dieser Frage ist for-each über eigene Klassen (etwa Listen); das braucht die Standardbibliothek (M5) und ist
  ein Nicht-Ziel des Entwurfs switch-match (Abschnitt 2).

  **Antwort (18.11.2026):** angenommen mit der Freigabe des Entwurfs switch-match (Wortlaut in der Klarstellung dieser
  Gruppe). Vorschlag 1 wurde im Gespräch zusammen mit Teil 1 gezeigt.

  **Folgerungen des Bauenden** (keine Antworten des Besitzers):
  - (Quelle: Teil 1, "für das Element", und das Beispiel) In der Kopie-Form hat `x` in jedem Durchlauf eine Kopie des
    Elements dieses Durchlaufs. In welcher Reihenfolge die Schleife die Elemente nimmt und wann die Kopie entsteht,
    sagen Teil 1 und 2 nicht; das ist Teil 4 (beantwortet am 18.11.2026).
  - (Quelle: Teil 1, "wie ein Referenzparameter"; Spec 13.1, *Type*) In der `&`-Form muss der Typ genau der Elementtyp
    sein.
  - (Quelle: Punkt 2; Spec 8.7) Ist der Wert hinter `:` `null`, gilt, was Spec 8.7 für `a.length` mit dem Wert `null`
    sagt (dort offen, F111).
  - (Quelle: Teil 1; Spec 8.1) Zeigt der Ausdruck als *object reference* auf ein *constant owned array*, ist eine
    Zuweisung an `x` in der `&`-Form ein Schreiben über diesen Verweis; was dafür gilt, ist nach Spec 8.1 offen.
  - (Quelle: Teil 1 und 2; Nicht-Ziel oben) Ein Ausdruck hinter `:`, der weder ein Array noch ein `str` ist, ist ein
    Fehler.
  - (Quelle: Punkt 3, "wie bei `for`"; Spec 6) Der Kopf steht in Klammern, der Rumpf ist ein Block; ein `defer` im Rumpf
    läuft am Ende jedes Durchlaufs (Spec 6.3).
- Teil 3 – Typ der Variable in der Kopie-Form. (Spec 6.6, 4.1; Entwurf switch-match 5.7, *Offen*) Beispiel mit
  `Circle[] circles`, wobei `Circle` eine Unterklasse von `Shape` ist (beide Platzhalter): `for (Shape s : circles)`.
  Ein Typ, dem ein Wert des Elementtyps auch mit Zuweisung nicht ohne Cast gegeben werden kann (z.B. `str` bei `i32[]`),
  ist nach beiden Optionen ein Fehler.
  - A: Der Typ muss genau der Elementtyp sein; `for (Shape s : circles)` ist ein Fehler.
  - B: Erlaubt ist auch ein Typ, dem ein Wert des Elementtyps ohne Cast zugewiesen werden darf (Spec 4.1);
    `for (Shape s : circles)` ist erlaubt. **(Empfehlung; wie bei `Shape s = c;`)**
- Teil 4 – Reihenfolge der Durchläufe und Zeitpunkt der Kopie. (Spec 6.6; bei der Prüfung von N1 gefunden) Teil 1 und
  2 sagen nicht, in welcher Reihenfolge die Schleife die Elemente nimmt, und nicht, wann in der Kopie-Form die Kopie
  eines Elements entsteht. Beides wird sichtbar, wenn der Rumpf ein Element schreibt, das ein späterer Durchlauf
  nimmt. Beispiel (`show`, `values` und `sum` sind Platzhalter):
  ```
  fn i32 show() {
    i32[] values = {1, 2, 3};
    i32 sum = 0;
    for (i32 x : values) {
      sum = sum * 10 + x;
      values[2] = 9;
    }
    return sum;
  }
  ```
  Nach allen Optionen hat die Schleife drei Durchläufe (Spec 6.6: `values.length`), nimmt jedes Element in genau
  einem Durchlauf, und eine Zuweisung an `x` ändert kein Element (Teil 1). In der `&`-Form gibt es keine Kopie; dort
  zählt nur die Reihenfolge (A und B gleich).
  - A: Die Durchläufe nehmen die Elemente nach ihren Stellen, von 0 bis zur Länge minus 1; `x` bekommt die Kopie am
    Anfang jedes Durchlaufs. `show()` liefert 129 (`x` ist 1, 2, dann 9). **(Empfehlung; wie eine `for`-Schleife über
    die Stellen, deren Rumpf mit `i32 x = values[i];` beginnt)**
  - B: Reihenfolge wie A; die Kopien aller Elemente entstehen vor dem ersten Durchlauf. `show()` liefert 123 (`x` ist
    1, 2, dann 3).
  - C: Die Reihenfolge ist nicht festgelegt (der Compiler wählt sie); `x` bekommt die Kopie am Anfang jedes
    Durchlaufs. `show()` liefert je nach Compiler z.B. 129 (Stellen 0, 1, 2) oder 321 (Stellen 2, 1, 0); ein Programm
    darf sich nicht auf eine Reihenfolge verlassen.

  **Antwort (18.11.2026):** zur Reihenfolge „von stelle 0 aufwärts.“, gefolgt von den zwei Zeilen
  `for (i32 x : values) //Kopie` und `for (&i32 x : values)  //Keine Kopie`; auf die Rückfrage zum Zeitpunkt der Kopie
  (gezeigt: am Anfang jedes Durchlaufs, `show()` liefert 129, oder alle Kopien vor dem ersten Durchlauf, 123) „je
  durchlauf.“ **Bedeutung:** Option A: Die Durchläufe nehmen die Elemente von Stelle 0 aufwärts, und `x` bekommt die
  Kopie am Anfang jedes Durchlaufs (Spec 6.6, *Order*). B und C sind damit erledigt.

**F140 – Typmuster und `instanceof` mit Bindung.** (Spec 0.2, 6.4, 8.8, 10.7; Entwurf switch-match 5.4 und 5.5;
entstanden aus einem Wunsch des Besitzers und aus einer Vorschlagsliste des Bauenden, aus der der Besitzer am 18.11.2026
„instanceof mit Bindung“ gewählt hat) In der Spec heißt ein Typmuster *type pattern* und die neue Variable eines
Typmusters oder eines Typtests *pattern variable* (hier: Mustervariable). In den Beispielen sind `Shape`, `Circle` und
`Square` die Klassen aus Spec 10.7 (`Circle` und `Square` sind Unterklassen von `Shape`, keine ist eine Unterklasse der
anderen); `none`, `big`, `small`, `square`, `other` und `use` sind Platzhalter für Funktionen. Beispiel aus dem
Gespräch:
```
switch (s) {
  case null                          -> none();
  case Circle c when c.radius > 1.0 -> big(c);
  case Circle c                      -> small(c);
  case Square q                      -> square(q.side);
  default                            -> other();
}

if (s instanceof Circle c) { use(c.radius); }
if (s instanceof Circle c && c.radius > 1.0) { big(c); }
if (!(s instanceof Circle c)) { return; }
use(c.radius);
```
- Teil 1 – Typmuster in `switch`. Der Besitzer hat die Typmuster selbst verlangt, nachdem ihm erklärt wurde, dass ein
  Typmuster einen Typtest, einen Downcast und eine neue Variable zusammenfasst; Optionen wurden nicht gezeigt.

  **Antwort (18.11.2026):** „switch soll Typmuster bekommen wie in Java 21“. **Bedeutung** (Entwurf switch-match 5.4,
  *Besitzer*): Ein Fall eines `switch` kann ein Typmuster haben. Die Regeln dazu stehen in Teil 3 und, ausgeschrieben
  ohne Verweis auf Java, in Spec 10.7. Was für `null` gilt, steht in F137 Teil 3.
- Teil 2 – Wo ist die Mustervariable von `instanceof` sichtbar? Gezeigt mit drei Stellen: (1) der Block nach der
  Bedingung von `if (s instanceof Circle c)`, (2) rechts von `&&` in `s instanceof Circle c && c.radius > 1.0`, (3) nach
  `if (!(s instanceof Circle c)) { return; }`:
  - A: Nur an (1) und (2), wie die Fälle 1 und 2 des Downcasts in Spec 10.7. **(Empfehlung)**
  - B: Wie in Java 16 und später auch an (3): überall, wo der Test nach den Wegen von Spec 8.8 sicher `true` war.

  **Antwort (18.11.2026):** „B“. **Bedeutung** (Entwurf switch-match 5.5, *Besitzer*): `c` ist überall sichtbar, wo der
  Test nach den Wegen von Spec 8.8 sicher `true` war, also auch nach `if (!(s instanceof Circle c)) { return; }`.
- Teil 3 – Vorschläge, Festlegungen und Folgerung zu Typmustern und zur Mustervariable (Entwurf switch-match 5.4 und
  5.5):
  1. (Vorschlag) `case T v` passt, wenn `s instanceof T` gilt; `v` ist dann eine neue Variable vom Typ `T`, die auf
     dasselbe Objekt zeigt, und gilt nur in diesem Fall. Sie braucht keine Wegeprüfung wie der Downcast in Spec 10.7.
  2. (Vorschlag) `when` mit einer `bool`-Bedingung steht nur hinter einem Typmuster.
  3. (Vorschlag) Durchfallen in der alten Form in einen Fall mit Typmuster ist ein Fehler (die Variable hätte keinen
     Wert).
  4. (Festlegung) `case Circle ->` ohne Variable ist erlaubt (es gibt dann keine Variable). Ein Fall mit mehreren
     Typmustern (`case Circle c, Square q`) und `case null, Circle c` sind Fehler; erlaubt ist nur `case null, default`.
     Ein Typmuster darf in beiden Formen stehen.
  5. (Vorschlag, F137 Teil 4 Punkt 4) Ein `switch` mit Typmustern braucht `default`. (Festlegung, F137 Teil 4 Punkt 5)
     Ein Fall ist nie erreichbar und ein Fehler, wenn ein früherer Fall dasselbe oder ein allgemeineres Typmuster ohne
     `when` hat; ein `when` ist nie ein Grund dafür.
  6. (Vorschlag) Die Mustervariable `c` von `instanceof` ist eine neue lokale Variable vom Typ `Circle`, die auf
     dasselbe Objekt zeigt wie `s`. Ist dort schon eine Variable `c` sichtbar, ist das ein Fehler.
  7. (Festlegung) Wo der Test nicht sicher `true` war, ist `c` nicht sichtbar; dort darf also ein anderes `c`
     deklariert werden, auch durch ein zweites `if (… instanceof Circle c)`. `c` darf wie jede lokale Variable einen
     neuen Wert bekommen.
  8. (Folgerung) Was `null instanceof T` ergibt, ist in Spec 10.7 offen (F125 Teil 1); die Mustervariable erbt diese
     Frage.

  **Antwort (18.11.2026):** angenommen mit der Freigabe des Entwurfs switch-match (Wortlaut in der Klarstellung dieser
  Gruppe). Punkt 6 wurde im Gespräch zusammen mit Teil 2 gezeigt; Punkt 4 und 7 sind Festlegungen nach dem Gespräch.

  **Folgerungen des Bauenden** (keine Antworten des Besitzers):
  - (Quelle: Punkt 1 und F137 Teil 3) Ein Typmuster passt nur zu einem Wert, der nicht `null` ist; für `null` gilt
    F137 Teil 3 (`case null` oder Laufzeitfehler). Was `null instanceof T` ergibt (F125 Teil 1), ändert deshalb nichts
    an einem `switch`.
  - (Quelle: Punkt 5, "früherer Fall", und das Beispiel `case Shape x` vor `case Circle c` im Entwurf switch-match
    5.1) Die Fälle mit Typmuster werden von oben nach unten versucht; gewählt wird der erste, dessen Typmuster passt und
    dessen `when`-Bedingung, falls es eine gibt, `true` ergibt. Eine `when`-Bedingung wird nur ausgewertet, wenn ihr
    Typmuster passt.
  - (Quelle: Punkt 5, "allgemeineres Typmuster") Ein Typ ist allgemeiner als ein Typ `T`, wenn er eine Oberklasse von
    `T` ist oder, wenn `T` eine Klasse ist, eines ihrer Interfaces (Spec 10.5).
  - (Quelle: Punkt 1, "neue Variable", und Punkt 7) Auch die Mustervariable eines Typmusters darf einen neuen Wert
    bekommen; sichtbar ist sie in der `when`-Bedingung und im Rest ihres Falls.
  - (Quelle: F137 Teil 4 Punkt 2, "für Typmuster", und Punkt 2) Ein Typmuster in einem `switch`, dessen Wahlwert weder
    den Typ einer Klasse noch eines Interfaces hat, ist ein Fehler; eine `when`-Bedingung, die nicht den Typ `bool`
    hat, ebenso.
  - (Quelle: Punkt 4 und Spec 5.1) Eine globale Konstante kann nach Spec 5.1 keinen Wert vom Typ einer Klasse haben
    (`null` ist kein Literal, `new` ist dort ein Fehler). Bei einem Wahlwert vom Typ einer Klasse oder eines Interfaces
    kann ein anderer Wert hinter `case` als `null` also nur ein Literal sein, das nicht zum Wahlwert passt; dafür gilt
    F137 Teil 7.
  - (Quelle: Teil 2, Option B "wie in Java 16 und später", und Spec 8.8 *Condition*) "Sicher `true`" heißt: Jeder Weg
    vom Anfang des Rumpfs zur Stelle geht durch den Test und ist danach an einer Bedingung den Weg gegangen, den ein
    Wert gibt, den die Bedingung nur haben kann, wenn der Test `true` war. Verfolgt wird das nur über `!`, `&&`, `||`
    und Klammern; ein Test in einem Zweig des Bedingungsoperators oder als Operand von `==` gibt keinen solchen Weg (in
    Java ebenso).
  - (Quelle: Punkt 6, "Variable", und Spec 5.1, 10.1) Fest ist der Fehler für eine lokale Variable, eine lokale
    Konstante, einen Parameter und eine Mustervariable mit dem Namen `c`. Ob `c` den Namen eines Felds, einer Methode,
    einer globalen Konstante oder einer Funktion haben darf, bleibt wie für jede lokale Variable offen (F120 Teil 2,
    F94 Teil 2).
  - (Quelle: Punkt 7) Für die Namensregeln von Spec 5.1 zählt die Mustervariable nur dort, wo sie sichtbar ist; der
    Gültigkeitsbereich (*scope*) von Spec 5.1 gilt für sie nicht.
- Teil 4 – Sichtbarkeit, wo Spec 8.8 offen ist. (Spec 10.7, 8.8; Entwurf switch-match 5.5, *Offen*) Spec 8.8 lässt
  offen, welche Wege bei einer Bedingung zählen, die Wege einschränken kann (F95 Teil 1, F116), und ob Spec 8.8 in
  Rümpfen von Methoden, Konstruktoren, Destruktoren und Lambdas gilt (F117 Teil 2). Beispiele (`D` ist eine lokale
  Konstante):
  ```
  class Painter {
    fn paint(Shape s) {
      if (!(s instanceof Circle c)) {
        return;
      }
      use(c.radius);                   // (1) in einer Methode
    }
  }

  fn check(Shape s) {
    const bool D = true;
    if (D) {
      if (!(s instanceof Circle c)) {
        return;
      }
    }
    use(c.radius);                     // (2) nach einer Bedingung, die Wege einschränken kann
  }
  ```
  - A: Die Sichtbarkeit folgt den Antworten auf F117 Teil 2, F95 Teil 1 und F116: Gilt Spec 8.8 in Methoden, ist `c`
    an (1) sichtbar; ob `c` an (2) sichtbar ist, entscheiden F95 Teil 1 und F116. Bis dahin bleibt beides offen.
    **(Empfehlung; eine Antwort für alle Regeln, die Wege zählen, auch für den Downcast in Spec 10.7)**
  - B: Für die Mustervariable zählen die Wege von Spec 8.8 in jedem Rumpf (Funktion, Methode, Konstruktor, Destruktor,
    Lambda), unabhängig von F117 Teil 2, und an jeder Bedingung geht ein Weg in jede Richtung, unabhängig von F95 Teil 1
    und F116: `c` ist an (1) sichtbar, an (2) nicht.

  Bis zur Antwort ist an diesen Stellen auch nicht festgelegt, ob in der alten Form ein Fall in einen Fall mit Typmuster
  durchfällt (Teil 3 Punkt 3); das Durchfallen bestimmen die Wege von Spec 8.8.
- Teil 5 – Ein Typmuster, das nie passen kann. (Spec 10.7; beim Schreiben der Spec gefunden) Beispiel:
  `fn f(Square q) { switch (q) { case Circle c -> small(c); default -> other(); } }`. Spec 10.7 macht den Typtest
  `q instanceof Circle` zum Fehler ("can never be true"); die Festlegung zu "nie erreichbar" (Teil 3 Punkt 5) nennt
  diesen Fall nicht. Ist einer der beiden Typen ein Interface, gilt bis zur Antwort auf F125 Teil 2 dasselbe wie beim
  Typtest (offen).
  - A: Fehler, wie der Typtest `q instanceof Circle`. **(Empfehlung; dieselbe Regel wie beim Typtest)**
  - B: Erlaubt; der Fall wird nie gewählt.
- Teil 6 – Warnung bei einer `when`-Bedingung mit festem Wert. (Spec 10.7; Entwurf switch-match 5.1, *Offen*; für
  `match`: F137 Teil 14) Beispiel: `case Circle c when true -> small(c);`. Ein späterer Fall ist deshalb kein Fehler
  (Teil 3 Punkt 5).
  - A: Keine Warnung. **(Empfehlung; dieselbe Empfehlung wie F137 Teil 14)**
  - B: Eine Warnung auf der Zeile der Bedingung, wenn ihr Wert beim Übersetzen feststeht.
- Teil 7 – Namen neben einer Mustervariable. (Spec 10.7, 5.1; beim Schreiben der Spec gefunden) Teil 3 Punkt 6 regelt
  nur den Typtest, dessen Mustervariable einen Namen bekommt, der dort schon gilt. Offen sind zwei Fälle:
  (1) die Mustervariable eines Typmusters bekommt den Namen einer lokalen Variable oder eines Parameters, der dort gilt:
  `fn f(Shape s, Circle c) { switch (s) { case Circle c -> small(c); default -> other(); } }`;
  (2) eine lokale Variable wird dort deklariert, wo eine Mustervariable gleichen Namens sichtbar ist:
  `if (!(s instanceof Circle c)) { return; } i32 c = 1;`.
  - A: Beides ist ein Fehler. **(Empfehlung; dieselbe Regel wie Teil 3 Punkt 6)**
  - B: Für beides gilt die Regel von Spec 5.1 für eine lokale Variable, deren Name schon für eine gültige lokale
    Variable oder einen Parameter steht (F94 Teil 1, offen); die Mustervariable zählt dabei, als wäre sie am Typmuster
    bzw. am Typtest deklariert.

**F141 – `synchronized`-Methoden und `threadlocker`.** (Spec 0.2, 10.8, 14.2, 14.3, 14.4, 14.5; Entwurf switch-match
5.6; entstanden aus einer Vorschlagsliste des Bauenden, aus der der Besitzer am 18.11.2026 „synchronized-Methoden“
gewählt hat) In der Spec heißt die eigene Sperre einer `synchronized`-Methode ohne Liste *method lock* (hier:
Methoden-Sperre), eine mit `threadlocker` deklarierte Sperre *named lock* (benannte Sperre) und die Liste in `< >` *lock
list* (Sperrliste). `Account`, `Base`, die Namen von Methoden, Feldern und Sperren sowie `a` und `b` sind Platzhalter.
Beispiel aus dem Entwurf (dort steht `fn void …`; i++ hat kein `void`, eine Methode ohne Rückgabewert hat keinen
Rückgabetyp, Spec 5.2):
```
class Account {
  threadlocker money;              // eine benannte Sperre, kein Wert
  i64 balance = 0;
  i64 limit = 100;

  synchronized fn deposit(i64 n) { balance += n; }
  synchronized<money> fn withdraw(i64 n) { balance -= n; }
  synchronized<balance, limit> fn reset() { balance = 0; limit = 100; }
  synchronized<this> fn audit() { … }
  synchronized<this+> fn auditAll() { … }
}
```
- Teil 1 – Form. Gezeigt wurden drei Optionen, die im Ledger nur mit diesen Stichworten vermerkt sind: A eine Sperre
  für das Objekt, B alle Felder, C eine Liste. Der Besitzer hat mit einem eigenen Entwurf geantwortet; danach wurde ihm
  `( )` statt `< >` vorgeschlagen.

  **Antwort (18.11.2026):** „wenn ich eine Synchronized methode aufrufe will ich nur diese Methode sperren. Wenn ich
  mehr sperren will muss ich das so machen: threadlocker Locker1, Locker2 //sind keine Objekte in dem Sinne das man auf
  sie zugreifen kann. Sie existieren nur Um den compiler mitzuteilen, wie man Locken will. Also ein neues
  Schlüsselwort. WEnn die idee schwachsinnig ist sei ehrlich. Synchronized<Locker1, Locker2> fn .... //Siehe
  threadlocker idee / Synchronized<field1, field2> fn ... //Lock felder und / Synchronized<this> fn ... //lock ganze
  klasse“; zur Klammer: „ZU den klammern. Es bleibt bei <>“. **Bedeutung** (Entwurf switch-match 5.6, *Besitzer*): Ein
  einfaches `synchronized fn` sperrt nur diese Methode (Teil 2 und 3). `threadlocker L1, L2;` deklariert benannte
  Sperren; sie sind keine Werte und sagen dem Compiler nur, was gesperrt wird. Eine Liste in `< >` nach `synchronized`
  sperrt benannte Sperren (`synchronized<L1, L2> fn …`), Felder (`synchronized<f1, f2> fn …`, wie
  `synchronized (f1, f2)` in Spec 14.3) oder mit `this` mehr (Teil 4). Es bleibt bei `< >`.
- Teil 2 – Sperre einer einfachen `synchronized`-Methode: je Objekt oder für alle Objekte? Gezeigt:
  - A: Je Objekt eine eigene Sperre für die Methode: `a.deposit(5)` und `b.deposit(7)` auf zwei Konten laufen
    gleichzeitig. **(Empfehlung)**
  - B: Eine Sperre für die Methode über alle Objekte.

  **Antwort (18.11.2026):** „A“. **Bedeutung** (Entwurf switch-match 5.6, *Besitzer*): Ein einfaches `synchronized fn`
  sperrt die Methode je Objekt: `a.deposit(5)` und `b.deposit(7)` laufen gleichzeitig, zwei Aufrufe auf demselben Konto
  warten aufeinander.
- Teil 3 – Eine Sperre je Methode oder eine gemeinsame für alle `synchronized`-Methoden eines Objekts? Gezeigt mit
  `a.deposit` und `a.withdraw` auf demselben Konto (eine Empfehlung ist im Ledger nicht vermerkt):
  - A: Je Methode eine eigene Sperre: die beiden Aufrufe laufen gleichzeitig; ändern beide `balance`, ist das ohne
    weitere Sperre ein Data Race.
  - B: Eine gemeinsame Sperre für alle `synchronized`-Methoden eines Objekts (wie in Java).

  **Antwort (18.11.2026):** „je methode“ (= A). **Bedeutung** (Entwurf switch-match 5.6, *Besitzer*): Jede
  `synchronized`-Methode hat ihre eigene Sperre; `a.deposit` und `a.withdraw` schließen einander nicht aus. Ändern beide
  dasselbe Feld, ist das ohne weitere Sperre ein Data Race (Spec 14.4); dafür gibt es `synchronized<balance>` oder einen
  `threadlocker`. Die Spec hat dazu eine Klarstellung mit diesem Beispiel (Spec 14.5).
- Teil 4 – Was sperrt `synchronized<this>`? Gezeigt:
  - A: Alle Felder dieses Objekts, so als stünde `synchronized (balance, limit)` um den Rumpf (ob auch die geerbten
    Felder, blieb offen). **(Empfehlung)**
  - B: Eine Sperre für alle Objekte der Klasse.
  - C: Wie A, dazu die geerbten Felder der Oberklassen.

  **Antwort (18.11.2026):** „wenn nur "this" da steht wie A / wenn "this+" dasteht wie C“. **Bedeutung** (Entwurf
  switch-match 5.6, *Besitzer*): `synchronized<this>` sperrt wie A, `synchronized<this+>` wie C. Was genau zu `<this>`
  gehört, legt Teil 5 Punkt 3 fest; was `this+` von den Oberklassen sperrt, ist Teil 10 und 11.
- Teil 5 – Vorschläge, Festlegungen und Folgerung (Entwurf switch-match 5.6):
  1. (Folgerung) Bei einer `static`-Methode gibt es eine Sperre je Methode für die Klasse.
  2. (Festlegung) Eine Methode mit Liste sperrt genau, was in der Liste steht.
  3. (Festlegung) `<this>` umfasst die Instanzfelder der Klasse der Methode außer `const`-Feldern; `static`-Felder und
     `threadlocker` gehören nicht dazu. `<this>` und `<this+>` in einer `static`-Methode sind Fehler.
  4. (Festlegung) Alle Sperren eines Aufrufs (Methoden-Sperre, `threadlocker`, Felder) werden in einer festen
     Reihenfolge genommen, die für das ganze Programm gleich ist; Spec 14.3 wird dafür auf alle Sperren erweitert.
  5. (Vorschlag) `threadlocker` vorerst nur als Mitglied einer Klasse: ohne `static` eine Sperre je Objekt, mit
     `static` eine je Klasse; auf oberster Ebene nicht.
  6. (Vorschlag) Eine benannte Sperre kann auch ein Block sperren: `synchronized (money) { … }`. Sonst darf ihr Name
     nirgends stehen.
  7. (Vorschlag) Die Liste darf Sperren, Felder, `this` und `this+` mischen. Alle Sperren einer Methode werden auf
     jedem Weg aus der Methode freigegeben; eine Sperre, die der Thread schon hält, kann er erneut nehmen (Folgerung aus
     Spec 14.3).

  **Antwort (18.11.2026):** angenommen mit der Freigabe des Entwurfs switch-match (Wortlaut in der Klarstellung dieser
  Gruppe). Die Vorschläge 5 und 6 wurden im Gespräch zusammen mit Teil 2 gezeigt; Punkt 2, 3 und 4 sind Festlegungen
  nach dem Gespräch.

  **Folgerungen des Bauenden** (keine Antworten des Besitzers):
  - (Quelle: Teil 1, `Synchronized<field1, field2>` mit Bezug auf Spec 14.3, und Spec 10.1, 10.3) Ein Feld in der Liste
    ist ein Feld, das die Klasse deklariert oder erbt; sein Name steht für das Feld des Objekts, für das die Methode
    läuft (bei einem `static`-Feld für das der Klasse). Ein Name, der weder ein Feld noch eine benannte Sperre der
    Klasse noch ein Parameter der Methode ist, ist ein Fehler (ein Parameter: Teil 12). Die Liste hat mindestens einen
    Eintrag, wie die Klammer von Spec 14.3.
  - (Quelle: Punkt 5 und Spec 10.6) Eine benannte Sperre ohne `static` und ein Instanzfeld in der Liste oder in einem
    Block einer `static`-Methode sind Fehler, wie jedes Instanzmitglied ohne Objekt.
  - (Quelle: Punkt 5, "nur als Mitglied einer Klasse") `threadlocker` in einem Interface und in einem Rumpf ist ein
    Fehler.
  - (Quelle: Teil 1, "keine Objekte … auf die man zugreifen kann", und Punkt 6) Eine benannte Sperre ist kein Wert; an
    jeder anderen Stelle als in der Liste und in der Klammer eines `synchronized`-Blocks ist ihr Name ein Fehler (z.B.
    `i64 x = money;`).
  - (Quelle: Teil 2, "warten aufeinander", Teil 3, "ohne weitere Sperre ein Data Race; dafür gibt es
    `synchronized<balance>` oder einen `threadlocker`") Spec 14.4 zählt zwei Zugriffe nicht als Data Race, die beide
    unter derselben Methoden-Sperre oder derselben benannten Sperre geschehen, und den Rumpf einer Methode mit Feldern
    in der Liste wie einen `synchronized`-Block, der diese Felder sperrt (Spec 14.5: "as if `synchronized (f)` stood
    around its body"). Ob das Freigeben einer solchen Sperre auch die Reihenfolge festlegt, ist Teil 16.
  - (Quelle: Punkt 7 und Spec 14.3, *reentrant*) Eine `synchronized`-Methode, die sich selbst aufruft, wartet nicht auf
    sich.
  - (Quelle: Entwurf switch-match 5.1, *Folgerung nach der Freigabe*, zu Spec 14.2) Nur `synchronized` darf vor einer
    Methode stehen; `volatile` vor einer Methode und beide Wörter vor einer Funktion bleiben Fehler.
- Teil 6 – Eine Liste, die nichts sperrt. (Spec 14.5; Entwurf switch-match 5.6, *Offen*) Beispiel:
  `class Config { const i32 MAX = 10; synchronized<this> fn read() { … } }`. `<this>` umfasst keine `const`-Felder
  (Teil 5 Punkt 3) und sperrt hier also nichts.
  - A: Zwei Aufrufe von `read` schließen einander nicht aus; die Methode sperrt nichts. **(Empfehlung; folgt Teil 5
    Punkt 2 "genau, was in der Liste steht")**
  - B: Die Methode nimmt dann ihre Methoden-Sperre wie ein einfaches `synchronized fn`; zwei Aufrufe für dasselbe Objekt
    warten aufeinander.
  - C: Eine Liste, die nichts sperrt, ist ein Fehler.
- Teil 7 – Überschreiben einer `synchronized`-Methode. (Spec 14.5, 10.3; Entwurf switch-match 5.6, *Offen*) Beispiel:
  `class Base { synchronized fn work() { } }` und `class Sub extends Base { override fn work() { } }`.
  - A: Die überschreibende Methode übernimmt `synchronized` samt Liste: `Sub.work` nimmt eine eigene Methoden-Sperre,
    als stünde `synchronized` davor.
  - B: Sie nimmt nur die Sperren, die sie selbst nennt: `Sub.work` sperrt nichts. **(Empfehlung; was eine Methode
    sperrt, steht an ihr selbst)**
  - C: Eine überschreibende Methode muss dasselbe `synchronized` mit derselben Liste tragen; `Sub` ist ein Fehler.
- Teil 8 – Aufruf über einen Funktionszeiger `&(K.m)`. (Spec 14.5, 13.3; Entwurf switch-match 5.6, *Offen*) Beispiel:
  `@fn (Account, i64) f = &(Account.deposit); f(a, 5);` mit `synchronized fn deposit(i64 n)`.
  - A: Der Aufruf nimmt die Sperren der Methode wie `a.deposit(5)`. **(Empfehlung; so im Entwurf)**
  - B: Der Aufruf nimmt keine Sperre.
- Teil 9 – Stellung von `synchronized<…>` unter den Modifikatoren. (Spec 10.8; Entwurf switch-match 5.6, *Offen*; ob
  eine andere Reihenfolge ein Fehler ist, fragt F123 Teil 1) Beispiele: `protected synchronized<money> override fn
  work()` und `protected override synchronized<money> fn work()`.
  - A: An der Stelle von `synchronized` (Platz 3 in Spec 10.8): das erste Beispiel. **(Empfehlung; dieselbe Stelle wie
    ohne Liste)**
  - B: Direkt vor `fn`, nach allen anderen Modifikatoren: das zweite Beispiel.
- Teil 10 – Was `this+` von den Oberklassen sperrt: `const`-Felder, `static`-Felder und benannte Sperren. (Spec 14.5;
  beim Schreiben der Spec gefunden; Teil 4 und Teil 5 Punkt 3 regeln das nur für `<this>`) Beispiel:
  ```
  class Base {
    threadlocker vault;
    const i64 MAX = 1000;
    static i64 created = 0;
    i64 total = 0;
  }

  class Account extends Base {
    i64 balance = 0;
    synchronized<this+> fn auditAll() { total = balance; }
  }
  ```
  Nach Teil 4 C sperrt `auditAll` sicher `balance` und `total`. Ob ein `const`-Feld überhaupt gesperrt werden kann, ist
  für Blöcke offen (F100 Teil 4).
  - A: Für die Oberklassen gilt dasselbe wie für `<this>`: nur Instanzfelder außer `const`-Feldern; `MAX`, `created` und
    `vault` gehören nicht dazu. **(Empfehlung; eine Regel für `this` und `this+`)**
  - B: Zusätzlich die `static`-Felder der Oberklassen (`created`); `const`-Felder und benannte Sperren nicht.
  - C: Alles, was die Oberklassen deklarieren: auch `MAX`, `created` und `vault`.
- Teil 11 – `this+` und Felder einer Oberklasse, die in der Klasse nicht sichtbar sind. (Spec 14.5, 10.2, 10.3; beim
  Schreiben der Spec gefunden) Spec 10.3 nennt nur die in der Unterklasse sichtbaren Felder *inherited*; ein Objekt der
  Unterklasse hat aber alle Felder der Oberklassen. Beispiel: im Modul `shapes.shape`
  `export class Shape { f64 cache = 0.0; protected f64 area = 0.0; }`, in einem Modul eines anderen Pakets
  `class Square extends shape.Shape { synchronized<this+> fn update() { area = 1.0; } }`; `cache` ist in `Square` nicht
  sichtbar (Spec 10.2).
  - A: `this+` sperrt nur die geerbten, also sichtbaren Felder: `area`, nicht `cache`.
  - B: `this+` sperrt alle Felder der Oberklassen, die das Objekt hat, auch `cache`. **(Empfehlung; so ist auch ein
    Feld gesperrt, das eine Methode der Oberklasse schreibt)**
- Teil 12 – Was in der Liste und in der Klammer eines Blocks stehen darf. (Spec 14.5, 14.3; beim Schreiben der Spec
  gefunden) Fest sind in der Liste die Namen von Feldern und benannten Sperren der Klasse, `this` und `this+`, im Block
  eine benannte Sperre mit ihrem Namen allein (`synchronized (money)`). Beispiele:
  ```
  class Account {
    threadlocker money;
    i64 balance = 0;

    synchronized<other.money> fn takeFrom(Account other) { … }   // (1) Sperre eines anderen Objekts
    synchronized<this.balance> fn clear() { … }                  // (2) mit this.
    synchronized<balance> fn set(i64 balance) { … }              // (3) Parameter mit dem Namen eines Felds
    fn move(Account other) {
      synchronized (money, other.money) { … }                    // (4) im Block über ein anderes Objekt
    }
  }
  ```
  - A: In der Liste nur Namen allein (Felder und benannte Sperren der Klasse, `this`, `this+`); ein Name steht dort
    immer für das Mitglied der Klasse, auch wenn ein Parameter so heißt: (1) und (2) sind Fehler, (3) sperrt das Feld.
    Im Block darf eine benannte Sperre wie ein Feld auch über `.` oder `->` eines Objekts und, mit `static`, über den
    Namen der Klasse stehen: (4) ist erlaubt. **(Empfehlung; die Liste nennt, was die Klasse sperrt; für zwei Objekte
    gibt es den Block)**
  - B: Liste und Block wie Spec 14.3: (1), (2) und (4) sind erlaubt; in (3) steht `balance` für den Parameter wie im
    Rumpf (Spec 10.1).
  - C: In Liste und Block nur Namen allein: (1), (2) und (4) sind Fehler; (3) sperrt das Feld.
- Teil 13 – Sichtbarkeit, Vererbung und Namen benannter Sperren. (Spec 14.5, 10.1, 10.2, 10.3; beim Schreiben der Spec
  gefunden) Beispiel:
  ```
  class Base {
    protected threadlocker money;
    i64 total = 0;
  }

  class Account extends Base {
    threadlocker total;                               // (1) Name eines geerbten Felds
    synchronized<money> fn add(i64 n) { }             // (2) benannte Sperre aus Base
  }
  ```
  - A: Eine benannte Sperre ist ein Mitglied wie ein Feld: sie darf einen Modifikator aus Spec 10.2 haben, ist danach
    sichtbar und wird geerbt, (2) ist erlaubt; sie darf nicht den Namen eines Felds, einer Methode oder einer anderen
    benannten Sperre ihrer Klasse haben, auch nicht eines geerbten: (1) ist ein Fehler. **(Empfehlung; in der Liste muss
    ein Name eindeutig sein)**
  - B: Eine benannte Sperre hat keinen Modifikator und kann nur in der Klasse genannt werden, die sie deklariert:
    `protected` in `Base` und (2) sind Fehler; für ihren Namen gilt dasselbe wie in A.
  - C: Wie A, aber eine benannte Sperre darf den Namen eines geerbten Felds oder einer geerbten benannten Sperre haben
    und verdeckt es bzw. sie in der Liste und im Block: (1) ist erlaubt, `<total>` in `Account` meint die Sperre.
- Teil 14 – `synchronized` vor einer Methode ohne Rumpf und vor einer Default-Methode. (Spec 14.5, 10.4, 10.5; beim
  Schreiben der Spec gefunden; für Methoden eines Interfaces zusätzlich F122 Teil 2) Beispiele:
  `abstract class Job { synchronized abstract fn run(); }`, `interface Task { synchronized fn run(); }` und
  `interface Greeter { synchronized default fn greet() { } }`.
  - A: Vor einer Methode ohne Rumpf ist `synchronized` ein Fehler, weil es keinen Rumpf gibt, um den gesperrt wird; vor
    einer Default-Methode ist es erlaubt und wirkt wie vor einer Methode einer Klasse. **(Empfehlung)**
  - B: Alle drei sind Fehler.
  - C: Alle drei sind erlaubt; bei einer Methode ohne Rumpf gilt `synchronized` für jede Methode, die sie umsetzt oder
    überschreibt.
- Teil 15 – Eine Sperrliste vor anderen Deklarationen als Methoden. (Spec 14.5, 14.2; beim Schreiben der Spec gefunden)
  Beispiel: `class Account { threadlocker money; synchronized<money> i64 balance = 0; }`.
  - A: Fehler; eine Sperrliste steht nur vor einer Methode. **(Empfehlung; der Besitzer hat die Liste nur vor `fn`
    geschrieben)**
  - B: Erlaubt; jedes Lesen und Schreiben von `balance` nimmt die Sperre `money` statt der eigenen Sperre des Felds
    (Spec 14.2).
- Teil 16 – Reihenfolge über Methoden-Sperren und benannte Sperren. (Spec 14.4, 14.5; beim Schreiben der Spec gefunden;
  zu Sperren von Variablen: F135 Teil 4) Zwei Zugriffe, die beide unter derselben Methoden-Sperre oder derselben
  benannten Sperre geschehen, sind kein Data Race (Folgerung des Bauenden in Teil 5). Offen ist, ob das Freigeben einer
  solchen Sperre auch die Reihenfolge gegenüber dem festlegt, was ein anderer Thread nach dem Nehmen derselben Sperre
  tut. Beispiel:
  ```
  class Mailbox {
    threadlocker slot;
    i32 data = 0;
    bool ready = false;
    synchronized<slot> fn put(i32 v) { data = v; ready = true; }
    synchronized<slot> fn i32 take() { if (ready) { return data; } return -1; }
  }
  ```
  Ein Thread ruft `put(42)`, ein anderer `take()`, ohne andere festgelegte Reihenfolge.
  - A: Ja: das Freigeben legt die Reihenfolge fest; `take()` gibt 42 oder -1, je nachdem, welcher Aufruf die Sperre
    zuerst bekommt. **(Empfehlung; eine benannte Sperre hat keinen anderen Zweck)**
  - B: Es gilt dieselbe Antwort wie für die Sperre einer Variable (F135 Teil 4).
- Teil 17 – Aufgeschobene Anweisungen im Rumpf einer `synchronized`-Methode. (Spec 6.3, 14.5; in der Prüfung von
  82e915b..23ee1d0 gefunden; für einen `synchronized`-Block: F106) Spec 14.5 gibt alle Sperren eines Aufrufs auf jedem
  Weg aus der Methode frei; Spec 6.3 lässt beim Verlassen eines Blocks seine ausstehenden aufgeschobenen Anweisungen
  laufen. Offen ist, was zuerst geschieht. Für die Sperren von Feldern sagt Spec 14.5, die Methode verhalte sich, als
  stünde ein `synchronized`-Block um ihren Rumpf; ob der Rumpf dabei der Block dieses `synchronized`-Blocks ist (dann
  gilt die Antwort auf F106) oder ein Block in ihm, legt keine Quelle fest. Für die Methoden-Sperre und für benannte
  Sperren gibt es keine Regel. Beispiel (`a` ist ein Platzhalter für ein Objekt der Klasse):
  ```
  class Account {
    threadlocker money;
    i64 balance = 0;
    i64 calls = 0;
    synchronized fn close() { defer calls += 1; balance = 0; }
    synchronized<money> fn pay(i64 n) { defer calls += 1; balance -= n; }
    synchronized<calls> fn count() { defer calls += 1; }
  }
  ```
  Zwei Threads rufen ohne andere festgelegte Reihenfolge zweimal dieselbe Methode für `a`: `a.close()` und
  `a.close()`, `a.pay(5)` und `a.pay(7)` oder `a.count()` und `a.count()`.
  - A: Alle Sperren eines Aufrufs (Methoden-Sperre, benannte Sperren, Sperren von Feldern) werden erst freigegeben,
    nachdem die ausstehenden aufgeschobenen Anweisungen des Rumpfs gelaufen sind, unabhängig von der Antwort auf F106.
    `calls += 1` läuft in allen drei Methoden noch unter den Sperren des Aufrufs (Methoden-Sperre von `close`,
    `money`, Sperre von `calls`); zwei Aufrufe derselben Methode für dasselbe Objekt schreiben `calls` ohne Data Race
    (Spec 14.4). **(Empfehlung; eine Regel für alle Sperren eines Aufrufs, und die aufgeschobene Anweisung steht im
    Rumpf und läuft wie jede andere Anweisung darin unter seinen Sperren, wie die Empfehlung zu F106 für einen Block)**
  - B: Der Rumpf ist der Block des gedachten `synchronized`-Blocks; für alle Sperren eines Aufrufs gilt die Antwort auf
    F106. Wird F106 mit A beantwortet, ergibt das dasselbe wie A. Wird F106 mit B beantwortet, sind alle Sperren des
    Aufrufs schon frei, wenn `calls += 1` läuft; zwei Aufrufe derselben Methode für dasselbe Objekt können `calls` dann
    ohne festgelegte Reihenfolge schreiben, das ist ein Data Race (Spec 14.4), und das Verhalten ist undefiniert.
  - C: Methoden-Sperre und benannte Sperren werden nach der Antwort auf F106 freigegeben, die Sperren von Feldern erst
    nach den ausstehenden aufgeschobenen Anweisungen des Rumpfs. Wird F106 mit A beantwortet, ergibt das dasselbe wie
    A. Wird F106 mit B beantwortet, läuft `calls += 1` in `count` noch unter der Sperre von `calls`, in `close` und
    `pay` aber nicht mehr unter der Methoden-Sperre bzw. unter `money`; zwei Aufrufe `a.close()` (ebenso `a.pay(5)`
    und `a.pay(7)`) sind dann ein Data Race (Spec 14.4), und das Verhalten ist undefiniert.

**F142 – Default-Methoden in Interfaces.** (Spec 10.5; Entwurf switch-match 5.8; entstanden aus einer Vorschlagsliste
des Bauenden, aus der der Besitzer am 18.11.2026 „Default-Methoden“ gewählt hat) `Box`, `Crate`, `Parcel`, `Named` und
die Namen der Methoden sind Platzhalter. Beispiel aus dem Gespräch:
```
interface Box   { default fn i32 size() { return 1; } }
interface Crate { default fn i32 size() { return 2; } }
class Parcel implements Box, Crate {
  override fn i32 size() { return super<Box>.size() + 1; }
}
```
- Teil 1 – Zwei Interfaces einer Klasse mit derselben Default-Methode. Gezeigt:
  - A: Wie in Java ein Fehler, außer die Klasse schreibt die Methode selbst (`override fn`); darin kann sie eine der
    beiden mit `super<Box>.size()` aufrufen. **(Empfehlung)**
  - B: Ein Fehler; die Default-Methoden sind dann nicht aufrufbar.
  - C: Das erste Interface gewinnt.

  **Antwort (18.11.2026):** „A“. **Bedeutung** (Entwurf switch-match 5.8, *Besitzer*): Bringen zwei Interfaces einer
  Klasse dieselbe Default-Methode mit, ist das ein Fehler, außer die Klasse schreibt die Methode selbst (mit
  `override`); darin darf sie eine der beiden mit `super<I>.m()` aufrufen.
- Teil 2 – Vorschläge (Entwurf switch-match 5.8):
  1. Schreibweise `default fn …` im Interface. Eine Klasse darf die Methode weglassen; schreibt sie sie, steht
     `override` davor wie heute (Spec 10.5). Eine Methode, die die Klasse selbst schreibt, geht vor eine
     Default-Methode.
  2. Der Rumpf einer Default-Methode kann andere Methoden des Interfaces über `this` aufrufen; Felder hat ein Interface
     nicht.
  3. `super<I>.m()` nur für ein Interface, das die Klasse selbst hinter `implements` nennt.

  Was an F122 hängt, bleibt offen; F122 Teil 3, 4 und 6 haben dazu je einen Verweis auf diese Frage (Entwurf
  switch-match 5.8, *Offen*).

  **Antwort (18.11.2026):** angenommen mit der Freigabe des Entwurfs switch-match (Wortlaut in der Klarstellung dieser
  Gruppe). Vorschlag 1 wurde im Gespräch zusammen mit Teil 1 gezeigt, dort noch mit "Methode der Klasse/Oberklasse geht
  vor Default"; die Oberklasse wurde vor der Freigabe gestrichen, weil sie F122 Teil 6 entschieden hätte.

  **Folgerungen des Bauenden** (keine Antworten des Besitzers):
  - (Quelle: Vorschlag 1, "darf die Methode weglassen") Lässt die Klasse die Methode weg und deklariert auch keine ihrer
    Oberklassen eine Methode mit diesem Namen und diesen Parametertypen, *hat* die Klasse die Default-Methode: sie kann
    im Rumpf der Klasse und über ein Objekt der Klasse genannt werden wie eine geerbte Methode, ein Aufruf führt ihren
    Rumpf aus, auch über den Typ der Klasse, und eine Unterklasse kann sie überschreiben.
  - (Quelle: Vorschlag 1 und Spec 10.5) Deklariert eine Oberklasse, die das Interface unter ihren Interfaces hat, die
    Methode selbst, setzt diese Methode die Default-Methode auch für ihre Unterklassen um. Hat die Oberklasse das
    Interface nicht, gilt F122 Teil 6 (offen).
  - (Quelle: Vorschlag 1, "im Interface") `default` vor einer Methode einer Klasse und eine Default-Methode mit `;`
    statt Rumpf sind Fehler.
  - (Quelle: Teil 1 und Spec 10.5, *interfaces of a class*) Zu den zwei Interfaces einer Klasse zählt auch ein
    Interface, das die Klasse nur über eine Oberklasse hat; der Fehler entfällt, wenn eine Oberklasse die Methode
    deklariert (dann gilt das vorige Stichwort).
  - (Quelle: Vorschlag 2) In einer Default-Methode zeigt `this` auf das Objekt, für das sie läuft; sein Typ ist das
    Interface.
  - (Quelle: Teil 1, "darin", und Vorschlag 3) `super<I>.m(…)` im Rumpf der Methode der Klasse, die `m` umsetzt, ruft
    die Default-Methode `m` von `I` für `this`. Hat `I` keine Default-Methode `m`, ist der Aufruf ein Fehler, weil es
    nichts gibt, was er ausführen könnte.
  - (Quelle: Spec 10.5, Aufruf über den Typ eines Interfaces) Ein solcher Aufruf führt die Default-Methode aus, wenn
    weder die Klasse des Objekts noch eine ihrer Oberklassen eine Methode deklariert, die `m` umsetzt.
- Teil 3 – Wo darf `super<I>.m(…)` stehen? (Spec 10.5; beim Schreiben der Spec gefunden) Teil 1 erlaubt den Aufruf im
  Rumpf der Methode, mit der die Klasse `m` selbst schreibt. Beispiele:
  ```
  class Parcel implements Box, Crate {
    override fn i32 size() { return super<Box>.size() + 1; }   // fest (Teil 1)
    fn i32 boxSize() { return super<Box>.size(); }             // (1) in einer anderen Methode
    Parcel() { i32 s = super<Crate>.size(); }                  // (2) im Konstruktor
  }

  class Tin implements Box {
    fn i32 twice() { return super<Box>.size() * 2; }           // (3) Tin schreibt size nicht selbst
  }
  ```
  - A: Überall, wo `super.m(…)` stehen darf (im Rumpf einer Instanzmethode, eines Konstruktors oder des Destruktors der
    Klasse, Spec 10.3): (1), (2) und (3) sind erlaubt. **(Empfehlung; dieselbe Regel wie für `super.m(…)`)**
  - B: Nur im Rumpf der Methode, die `m` selbst umsetzt: (1), (2) und (3) sind Fehler.
- Teil 4 – Name einer Methode des Interfaces allein im Rumpf einer Default-Methode. (Spec 10.5, 10.1; beim Schreiben der
  Spec gefunden) Vorschlag 2 sagt "über `this`". Spec 10.1 lässt den Namen eines Mitglieds allein für das Mitglied von
  `this` stehen, aber nur in den Rümpfen einer Klasse. Beispiel:
  `interface Named { fn str name(); default fn str greeting() { return name(); } }`.
  - A: Erlaubt; `name()` steht für `this.name()`. **(Empfehlung; dieselbe Regel wie in einer Klasse)**
  - B: Fehler; man schreibt `this.name()`.

---

## T – Nachfragen beim Schreiben von Spec 12 (M0.10)

> **Klarstellung:** Die Fragen `F200` bis `F208` sind beim Überarbeiten von Spec 12 (*Modules*) in Aufgabe M0.10 und
> ihrer Prüfung am 02.12.2026 entstanden. `F200` Teil 4, `F203` Teil 1 und `F207` sind am 02.12.2026 beantwortet;
> die übrigen Teile sind offen.

**F200 – Namenskonflikte ganzer Modul-Importe, mehrfache Importe und Selbstimport.** (Spec 12.3; entstanden in
Aufgabe M0.10) Spec 12.3 regelt sonst nur Konflikte zwischen Kurznamen ganzer Modul-Importe, Teil 4 (02.12.2026)
sowie `F63`/`F66` für Einzelimporte (`import X from …;`, `X` als Platzhalter). Offen sind die Teile 1 bis 3
(`util`, `u`, `helper` und `self` sind Platzhalter für Namen):
- Teil 1 – Darf ein Modul neben einem ganzen Modul-Import (`import "util.ipp";` mit Kurzname `util` oder
  `import "a.ipp" as u;` mit Kurzname `u`) selbst eine Deklaration mit dem Namen `util` bzw. `u` enthalten (auf
  oberster Ebene `fn util() { }`, `class util { }`, `interface util { }`, `const i32 util = 1;` oder als Methode, Feld,
  Parameter oder lokale Variable `i32 util = 1;`)?
  - A: Genau wie bei einem Einzelimport (`F63` A, `F66` A): Eine eigene Deklaration auf oberster Ebene mit dem Namen
    `util` bzw. `u` ist ein Fehler auf der Zeile der eigenen Deklaration; eine Methode, ein Feld, ein Parameter oder
    eine lokale Variable mit diesem Namen ist kein Fehler und verdeckt den Kurznamen des Imports in ihrem
    Gültigkeitsbereich. **(Empfehlung; einheitliche Regel für alle Namen auf oberster Ebene eines Moduls)**
  - B: Eine Deklaration auf oberster Ebene mit dem Namen `util` bzw. `u` ist ein Fehler auf ihrer Zeile, und auch eine
    Methode, ein Feld, ein Parameter oder eine lokale Variable mit diesem Namen ist ein Fehler.
  - C: Der Kurzname eines ganzen Modul-Imports steht nur vor `.` und kollidiert nicht mit Deklarationen des Moduls:
    `fn util() { }` auf oberster Ebene ist erlaubt, `util.x` nutzt das importierte Modul.
- Teil 2 – Mehrfacher Import desselben Namens oder desselben Moduls:
  ```
  import helper from "a.ipp";
  import helper from "b.ipp";          // (1) zwei Einzelimporte mit demselben Namen
  import "a.ipp";
  import "a.ipp" as a2;                // (2) dasselbe Modul mit anderem Kurznamen
  import helper from "a.ipp";          // (3) Einzelimport neben Import desselben Moduls
  ```
  (`a`, `b`, `a2` und `helper` sind Platzhalter.)
  - A: (1) ist ein Fehler auf der Zeile des zweiten Imports (auch wenn beide Male dasselbe Modul `"a.ipp"` genannt ist);
    (2) und (3) sind erlaubt, weil sich die Kurznamen unterscheiden bzw. der Einzelimport keinen Kurznamen einführt.
    **(Empfehlung; eindeutige Namen pro Modul und direkte Folge aus der Kurznamen-Regel)**
  - B: (1) ist nur ein Fehler, wenn zwei verschiedene Deklarationen gemeint sind (zweimal `import helper from "a.ipp";`
    ist erlaubt); (2) und (3) sind Fehler, weil ein Modul nur einmal importiert werden darf.
- Teil 3 – Import des eigenen Moduls (`import "self.ipp";`, `import helper from "self.ipp";` oder
  `export import "self.ipp";` in `self.ipp`).
  - A: Fehler auf der Zeile des Imports (ein Modul darf sich nicht selbst importieren). **(Empfehlung; verhindert
    Re-Export-Schleifen über sich selbst wie `self.self.x`)**
  - B: Erlaubt wie jeder andere Import-Zyklus (bei `import helper from "self.ipp";` greift `F63` A bei gleichnamiger
    eigener Deklaration).
- Teil 4 – Ganzer Modul-Import und Einzelimport mit demselben Namen (z.B. `import "geometry/point.ipp";` und
  `import point from "util.ipp";`):
  **Antwort Teil 4 (Besitzer `RikaCPP`, 02.12.2026):** Ein ganzer Modul-Import und ein Einzelimport mit demselben Namen
  sind ein Fehler auf der Zeile des zweiten Imports (steht in Spec 12.3).

**F201 – Einzelimport und Weitergeben überladener Funktionen.** (Spec 12.3, 5.4; entstanden in Aufgabe M0.10; Kontext:
`F119` Teil 7 A (02.12.2026) mit dem Zusatz „gilt auch für Funktionen anderer Module“, Spec 5.4 und 12.2) Ein Modul
`ops.ipp` deklariert mehrere Funktionen mit demselben Namen `calc` (`calc` ist ein Platzhalter).
- Teil 1 – `ops.ipp` enthält `export fn i32 calc(i32 x) { return x; }` und
  `export fn f64 calc(f64 x) { return x; }`. Ein anderes Modul schreibt `import calc from "ops.ipp";` (oder
  `export import calc from "ops.ipp";`).
  - A: Der Import umfasst alle im importierenden Modul sichtbaren Überladungen namens `calc` zusammen (bei
    `export import` alle mit `export`); ein Aufruf wählt nach Spec 5.4. **(Empfehlung; Überladungen gehören als Gruppe
    zu einem Funktionsnamen)**
  - B: `import calc from "ops.ipp";` ist ein Fehler auf der Zeile des Imports, weil `calc` in `ops.ipp` nicht eindeutig
    eine einzelne Deklaration bezeichnet.
- Teil 2 – `ops.ipp` enthält `export fn i32 calc(i32 x) { return x; }` und `protected fn f64 calc(f64 x) { return x; }`
  (oder eine Version ohne Modifikator). Ein Modul eines anderen Pakets schreibt `import calc from "ops.ipp";` (oder ein
  Modul desselben Pakets schreibt `export import calc from "ops.ipp";`).
  - A: Übernommen bzw. weitergegeben werden nur die an dieser Stelle nach Spec 12.2 sichtbaren (bzw. mit `export`
    versehenen) Überladungen; nur wenn gar keine passende sichtbare (bzw. `export` tragende) Deklaration existiert,
    ist der Import ein Fehler auf seiner Zeile. **(Empfehlung)**
  - B: Sobald mindestens eine Überladung namens `calc` nicht sichtbar ist (bzw. bei `export import` kein `export`
    trägt), ist der Import ein Fehler auf seiner Zeile.

**F202 – `as` beim Einzelimport und `protected import`.** (Spec 12.3; entstanden in Aufgabe M0.10) Die bisherigen
Festlegungen (`F54` und Entwurf 4.1) beschreiben `as` nur beim Import eines ganzen Moduls und nur `export` vor
`import`. Beispiel (`helper`, `util`, `h` und `facade` sind Platzhalter):
```
import helper from "util.ipp" as h;    // (1) as bei Einzelimport
protected import "util.ipp";           // (2) protected vor import
```
- Teil 1 – Form (1) (`as` bei `import X from …;` und `export import X from …;`):
  - A: Fehler (Syntaxfehler); nur ganze Modul-Importe bekommen einen eigenen Kurznamen per `as`, Einzelimporte behalten
    ihren Namen ohne zusätzliche Grammatikform. **(Empfehlung)**
  - B: Erlaubt; die einzeln importierte Deklaration ist im importierenden Modul unter dem Namen `h` sichtbar (und bei
    `export import` für Importeure als `facade.h`).
- Teil 2 – Form (2) (`protected` vor `import` oder `import X from …;`):
  - A: Fehler (Syntaxfehler); die Sichtbarkeit beim Weitergeben ist auf `export import` beschränkt. **(Empfehlung)**
  - B: Erlaubt; das weitergegebene Modul bzw. die weitergegebene Deklaration ist über das weitergebende Modul nur in
    Modulen desselben Pakets sichtbar.

**F203 – Weitergeben ganzer Module und Deklarationen (`export import`) im Detail.** (Spec 12.2, 12.3; Entwurf 4.1,
Zeile `export import`; entstanden in Aufgabe M0.10) Entwurf 4.1 legt fest: Enthält `facade.ipp` die Zeile
`export import "geometry/point.ipp";`, schreibt ein Modul mit `import "facade.ipp";` den Namen `facade.point.Point`.
- Teil 1 – Darf `facade.ipp` selbst das mit `export import` weitergegebene Modul bzw. die einzeln weitergegebene
  Deklaration ohne weiteres `import` benutzen (also `point.Point` bzw. `Cube` in `facade.ipp`), und zählen deren Namen
  in `facade.ipp` für Kurznamen- und Namenskonflikte (`F63`, `F200`)?
  - A: Ja: `export import` importiert das Modul bzw. die Deklaration auch für `facade.ipp` selbst mit demselben
    Kurznamen bzw. Namen und denselben Konfliktregeln und gibt es zusätzlich nach außen weiter. **(Empfehlung;
    Re-Export ist Import plus Weitergabe)**
  - B: Nein: `export import` reicht nur nach außen weiter; für die eigene Nutzung braucht `facade.ipp` einen eigenen
    `import`.
  **Antwort Teil 1 (02.12.2026):** A (steht in Spec 12.3).
- Teil 2 – Darf ein anderes Modul ein mit `export import "geometry/point.ipp";` weitergegebenes Modul über
  `import point from "facade.ipp";` (oder `export import point from "facade.ipp";`) einzeln importieren?
  - A: Nein, das ist ein Fehler auf der Zeile des Imports (`import X from …;` und `export import X from …;` nehmen nur
    Deklarationen, keine weitergegebenen Module). **(Empfehlung)**
  - B: Ja, `point` zählt in `facade.ipp` wie eine `export`-Deklaration und lässt sich dort einzeln importieren.
- Teil 3 – Sind mehrstufige `export import`-Ketten (`api.ipp` mit `export import "facade.ipp";` führt zu
  `api.facade.point.Point`) erlaubt, und was gilt bei einem `export import`-Zyklus (entweder ganze Module `a.ipp`:
  `export import "b.ipp";` / `b.ipp`: `export import "a.ipp";`, oder einzelne Deklarationen `a.ipp`:
  `export import x from "b.ipp";` / `b.ipp`: `export import x from "a.ipp";`, wobei `api`, `facade`, `point`, `Point`,
  `a`, `b` und `x` Platzhalter sind)?
  - A: Mehrstufige `export import`-Ketten sind erlaubt; ein Zyklus aus `export import` ganzer Module ist ebenfalls
    erlaubt (jeder Schritt ist ein expliziter Präfix-Name im Code), während ein Zyklus aus `export import X from …;`
    ohne eigene Deklaration von `X` ein Fehler auf der Zeile jedes `export import` im Zyklus ist. **(Empfehlung)**
  - B: Mehrstufige Weitergabe ist erlaubt, aber jeder `export import`-Zyklus (auch ganzer Module) ist ein Fehler.
- Teil 4 – Welche Sichtbarkeit gilt für `protected`-Deklarationen eines weitergegebenen Moduls? Beispiel:
  `geometry/point.ipp` enthält `protected fn f64 square(f64 v)`, `geometry/facade.ipp` (im Paket `geometry`) enthält
  `export import "geometry/point.ipp";`, `geometry/user.ipp` (im Paket `geometry`) und `main.ipp` (außerhalb von
  `geometry`) enthalten `import "geometry/facade.ipp";`.
  - A: Die Sichtbarkeit jeder Deklaration richtet sich nach ihrem Ursprungsmodul (`point.ipp`, Spec 12.2):
    `facade.point.square(2.0)` ist in `geometry/user.ipp` sichtbar und in `main.ipp` ein Fehler. **(Empfehlung;
    Sichtbarkeit hängt am Ursprungspaket)**
  - B: Über `export import` eines ganzen Moduls sind nur `export`-Deklarationen von `point.ipp` erreichbar; auch
    `geometry/user.ipp` darf `facade.point.square` nicht benutzen.

**F204 – Paket-Zugehörigkeit, Modulnamen und Überdeckung zwischen Quellordner und `--path`-Ordnern.** (Spec 12.1, 12.2;
entstanden in Aufgabe M0.10)
- Teil 1 – Ein Programm hat `src/geometry/a.ipp` im Quellordner und `libs/geometry/b.ipp` in einem `--path`-Ordner
  `libs/`. Gehören `a.ipp` und `b.ipp` für `protected` (Spec 12.2) zu demselben Paket `geometry`? (Entsprechend für
  zwei `--path`-Ordner `libs1/geometry/` und `libs2/geometry/`.)
  - A: Nein: Ein Paket ist ein konkreter Ordner im Dateisystem; `src/geometry/` und `libs/geometry/` sind verschiedene
    Pakete (ebenso zwei gleichnamige Unterordner in verschiedenen `--path`-Ordnern). **(Empfehlung; Spec 12.1: „A
    folder is a package“)**
  - B: Ja: Pakete bestimmen sich über den relativen Pfad unterhalb des jeweiligen Wurzelordners, sodass beide zum
    Paket `geometry` gehören.
- Teil 2 – Darf ein relativer Pfad (z. B. `json/parser.ipp`) sowohl im Quellordner als auch in einem `--path`-Ordner
  existieren, sodass `import "json/parser.ipp";` das Modul im Quellordner und `import <json/parser.ipp>;` das Modul aus
  `--path` lädt? (Spec 12.1 leitet zudem den Modulnamen auch unter `--path` relativ zum jeweiligen Suchordner her.)
  - A: Ja, beide Suchräume sind getrennt (Quellordner über `"…"`, `--path` über `<…>`), und jedes Modul erhält seinen
    Modulnamen relativ zu seinem Wurzelordner, hier jeweils `json.parser`. **(Empfehlung)**
  - B: Ein gleicher relativer Modulpfad im Quellordner und in einem benutzten `--path`-Ordner ist ein Fehler.

**F205 – Randformen von Import-Pfaden.** (Spec 12.3; entstanden in Aufgabe M0.10) `F54` und `F59` legen `/` als
Ordnertrenner und `.ipp` als Endung fest und verbieten `..` sowie absolute Pfade. Offen sind die folgenden Randformen:
- Teil 1 – Pfadsegment `.` und leere Pfadsegmente (`"./point.ipp"`, `"geometry/./point.ipp"`, `"geometry//point.ipp"`):
  - A: Fehler auf der Zeile des Imports (nur einfache Segmentnamen getrennt durch genau ein `/`, ohne `.`, `..` oder
    leere Segmente). **(Empfehlung; eindeutige kanonische Schreibweise)**
  - B: `.` wird normalisiert (bleibt im selben Ordner); doppelte `/` sind ebenfalls erlaubt (oder wie OS-Pfade).
- Teil 2 – Groß- und Kleinschreibung von Import-Pfaden unter Windows (z. B. Datei heißt `geometry/point.ipp`, Import
  schreibt `import "Geometry/Point.ipp";`, oder zwei Importe schreiben `"geometry/point.ipp"` und
  `"Geometry/Point.ipp" as p2;`):
  - A: Fehler beim Vergleich gegen den tatsächlichen Dateinamen (Pfade müssen auch in der Groß- und Kleinschreibung
    genau mit den Ordner- und Dateinamen übereinstimmen, damit Programme auf allen Systemen gleich geprüft werden).
    **(Empfehlung)**
  - B: Auf Windows wird Groß- und Kleinschreibung nicht unterschieden; `"Geometry/Point.ipp"` findet
    `geometry/point.ipp`.

**F206 – String-Literal-Formen für `"path"` und lexikalische/syntaktische Behandlung von `<path>`.** (Spec 12.3, 2,
2.1, 2.4, 2.7; entstanden in Aufgabe M0.10) Spec 12.3 schreibt für Import-Zeilen die Formen `"path"` und `<path>`
(`path` ist ein Platzhalter für einen Modulpfad).
- Teil 1 – Welche String-Literal-Formen aus Spec 2.7 sind für `"path"` in `import` und `export import` erlaubt? Spec 2.7
  umfasst reguläre `str`-Literale (`"…"`), reguläre `u8`-Literale (`u8"…"`), `str`-Textblöcke (`"""…"""`) und
  `u8`-Textblöcke (`u8"""…"""`). `F54` Teil 1 nennt nur Beispiele mit regulärem `str`-Literal („als String wie bei
  `DLL_PATH`“). Beispiel (`util` ist ein Platzhalter): `import u8"util.ipp";` und `import """util.ipp""";`.
  - A: Nur ein reguläres `str`-Literal (`"…"`), keine `u8`-Literale und keine Textblöcke (`u8"…"`, `"""…"""` und
    `u8"""…"""` sind Fehler). **(Empfehlung; einfach und eindeutig für Import-Zeilen, entspricht den Beispielen in
    `F54`)**
  - B: Alle regulären String-Literale (`"…"` und `u8"…"`), keine Textblöcke.
  - C: Alle vier String-Literal-Formen aus Spec 2.7 (`"…"`, `u8"…"`, `"""…"""`, `u8"""…"""`).
- Teil 2 – Wie wird `<path>` in `import <path>;` und `export import … <path>;` lexikalisch und syntaktisch gelesen?
  Spec 2 und `IppTokenKind` kennen kein eigenes `<path>`-Token. Liest der Lexer `<…>` als normale Tokens nach Spec 2,
  wäre z. B. `<geometry/3D.ipp>` wegen `3D` nach Spec 2.4 (*End of a number literal*, wie `2fast`) ein Lexer-Fehler, und
  Leerraum sowie Kommentare nach Spec 2.1 wären zwischen `<` und `>` erlaubt (z. B. `import < std.ipp >;` oder
  `import <std/ /* c */ io.ipp>;`, wobei `geometry`, `3D` und `c` Platzhalter bzw. Beispielnamen sind).
  - A: Eigene oder kontextabhängige Lexer-/Parser-Regel zwischen `<` und `>`: Alle Zeichen zwischen `<` und `>` (ohne
    Zeilenumbruch) bilden den rohen Pfad ohne Spec-2.1-Kommentar-/Leerraumtrennung und ohne Spec-2.4-Zahlenprüfung;
    `<geometry/3D.ipp>` ist gültig, während Leerraum oder Kommentarzeichen im rohen Pfad Teil des Pfadnamens sind und
    deshalb kein Modul finden (Fehler). **(Empfehlung; behandelt Pfadnamen wie `3D` unter `<…>` wie unter `"…"`)**
  - B: Eigene oder kontextabhängige Regel zwischen `<` und `>` wie A, aber Leerzeichen und Kommentare innerhalb
    von `<…>` sind bereits ein Syntaxfehler (nicht erst über „Modul nicht gefunden“).
  - C: Normale Tokens nach Spec 2 zwischen `<` und `>`: Leerraum und Kommentare nach Spec 2.1 zwischen `<` und `>` sind
    erlaubt und werden überlesen, der Parser setzt den Pfad aus den Tokens zusammen, und `3D` in `<geometry/3D.ipp>`
    ist ein Lexer-Fehler nach Spec 2.4 (wie `2fast`).

**F207 – Ist `from` ein Schlüsselwort?** (Spec 2.3, 12.3; entstanden bei Prüfung PR #11 am 02.12.2026) Gilt `from` wie
`as` als Schlüsselwort (sodass z. B. `i32 from = 1;` ein Fehler ist) oder nur kontextabhängig in `import X from …;`?

**Antwort (Besitzer `RikaCPP`, 02.12.2026):** `from` ist ein Schlüsselwort (wie `as`). `i32 from = 1;` ist ein Fehler
(steht in Spec 2.3).

**F208 – Name des Compiler-Flags für zusätzliche Dead-Code-`Info`-Meldungen.** (Spec 20, Entwurf 6.10; entstanden aus
Antwort zu `F74` am 02.12.2026) Laut `F74` gibt der Compiler standardmäßig eine `Info` für ein Modul ohne Importeur
(außer `main`-Modul) und ungenannte Top-Level-Deklarationen aus; mit einem Flag zusätzlich für nie benutzte Felder,
Methoden, Parameter und lokale Variablen. Wie heißt dieses Flag in `ippc` (Entwurf 6.10 nutzt `--…`-Flags wie
`--emit=…`, `--stdlib`, `--path`)?
- A: `--dead-code=all` (Standard entspricht `--dead-code=top-level`, bei Bedarf später erweiterbar auf `off`).
  **(Empfehlung; passt zum `--<name>=<wert>`-Muster wie `--emit=…` in Entwurf 6.10)**
- B: `--unused-members` (einzelner Schalter ohne Wert zusätzlich zur Standardprüfung).
- C: `-Wunused-all` (Anlehnung an C-/GCC-Flags statt `--…`-Form in Entwurf 6.10).

---

## U – Nachfragen beim Schreiben von Spec 5.1, 15, 16, 18 und 20 (M0.12)

**F209 – `DLL_PATH` unterhalb von `import_from` und modulübergreifende Ordner-DLL-Reihenfolge.** (Spec 15; entstanden
in Aufgabe M0.12)
- Teil 1 – Darf eine `DLL_PATH`-Deklaration im selben Modul auch *unterhalb* einer `import_from`-Deklaration (oder
  einer Klasse mit `import_from`) stehen, die ihren Namen benutzt? Globale Konstanten, Funktionen und Klassen gelten im
  ganzen Modul auch oberhalb ihrer Deklaration; nur `import` muss laut Spec 12.3 vor allem anderen stehen. Spec 15
  sagt zur Stellung von `DLL_PATH` wörtlich: „must stand at the top level … after all `import` declarations (section
  12.3)“. Der Satz nennt nur `import`-Deklarationen und sagt nichts zu `import_from`. Deshalb ist Option A (ganzes
  Modul) damit nicht schon entschieden.
  - A: Ja, `DLL_PATH` gilt im ganzen Modul (also auch oberhalb seiner Deklaration; alle `import`-Deklarationen müssen
    davor stehen). **(Empfehlung; wie globale Konstanten, Funktionen und Klassen)**
  - B: Nein, `DLL_PATH` muss vor jeder `import_from`-Deklaration stehen, die ihn benutzt; sonst Fehler auf der Zeile
    von `import_from`.
- Teil 2 – Wenn zwei Ordner-DLLs in zwei verschiedenen Modulen denselben Dateinamen haben (ohne Beachtung der
  Groß- und Kleinschreibung, Entwurf 4.1): Welcher der beiden `DLL_PATH`-Einträge zählt als „der zweite“, auf dessen
  Zeile der Fehler gemeldet wird?
  - A: Sortierung nach dem relativen Modulpfad (Pfad relativ zum Quellordner, nach Codepunkten; lexikographisch: das
    spätere Modul erhält den Fehler auf der Zeile seines `DLL_PATH`). **(Empfehlung; deterministisch und unabhängig von
    der Reihenfolge auf der Kommandozeile)**
  - B: Fehler auf der Zeile jedes beteiligten `DLL_PATH` (analog zu Zyklen in Spec 10.3 und 10.6).

**F210 – Zeile der Meldung für Fehler innerhalb eines geschlossenen Textblocks.** (Spec 20.1, 2.7, 2.8; Übertrag aus
den Zeilen zu Spec 2.7, 2.8 von Arbeitsplan Teil 2.4, Spalte *verletzend*; entstanden in Aufgabe M0.12)
- Teil 1 – Auf welcher Zeile wird ein Lexer-Fehler *innerhalb* eines geschlossenen Textblocks (`"""…"""` oder
  `u8"""…"""`) gemeldet, z. B. eine ungültige Escape-Sequenz (`\q`) oder `\` direkt vor einem Zeilenumbruch? (Bei einem
  *nicht geschlossenen* Textblock meldet Spec 20.1 die Zeile der öffnenden `"""` bzw. `u8"""`; innerhalb eines
  Textblocks kann kein `// expect-error` stehen.)
  - A: Auf der Zeile der öffnenden `"""` bzw. `u8"""` (wie bei einem nicht geschlossenen Textblock; kompatibel mit
    `// expect-error` direkt über dem Textblock). **(Empfehlung; passt zum Start-Span des Tokens und erlaubt
    `.ipp`-Tests mit `// expect-error`)**
  - B: Auf der inneren Zeile im Textblock, auf der die fehlerhafte Stelle steht.
- Teil 2 – Auf welcher Zeile wird der Parser-Fehler für ein einzelnes Surrogat (`\uD800` bis `\uDFFF`) innerhalb eines
  geschlossenen `u8"""…"""`-Textblocks gemeldet?
  - A: Auf der Zeile der öffnenden `u8"""` (gleiche Zeile wie das `U8_STRING_LITERAL`-Token). **(Empfehlung; passt zu
    Teil 1 A und `// expect-error` außerhalb des Textblocks)**
  - B: Auf der inneren Zeile im Textblock, auf der das einzelne Surrogat steht.

**F211 – Folgefehler nach `\` + Zeilenumbruch in einem Zeichen-Literal.** (Spec 20.1, 2.6, 2.8; Übertrag aus der
Zeile zu Spec 2.8, Regel Zeilenfortsetzung im Zeichen-Literal, von Arbeitsplan Teil 2.4, Spalte *verletzend*;
entstanden in Aufgabe M0.12) Nach Spec 2.6 und 2.8 ist `\` direkt vor einem Zeilenumbruch in einem Zeichen-Literal
(`chr c = '\` + Zeilenumbruch + `a';`) ein Fehler.
Entwurf 4.1 und Spec 20.2 regeln Folgefehler nur für den Parser, nicht für den Lexer. Was meldet der Lexer bei
`chr c = '\` + Zeilenumbruch + `a';`?
- A: Das fehlerhafte Zeichen-Literal endet am Zeilenumbruch (Fehler auf der Öffnungszeile), und das schließende `'` auf
  der Folgezeile beginnt ein neues Zeichen-Literal und verursacht dort eine zweite Fehlermeldung.
- B: Nur ein Lexer-Fehler auf der Zeile des öffnenden `'`; die Folgezeile erhält keine eigene Folgemeldung aus dem
  abgebrochenen Literal. **(Empfehlung; ein einziger Schreibfehler erzeugt genau eine Meldung)**

**Hinweis zu F212 bis F217 (Quelle und Wortlaut).** Diese sechs Fragen stammen aus Abschnitt 2 des Review-Kommentars zu
PR #14 (`#issuecomment-7553548072`, dort `Q1` bis `Q6`). Die Optionen entsprechen diesem Review-Kommentar; formuliert
hat sie die Steuerung von Strang A (KI). Vom Besitzer stammt wörtlich nur der Buchstabe der Antwort (`"A"` bei `Q1`,
`Q2`, `Q3`, `Q5`, `Q6`, `"B"` bei `Q4`) mit dem Datum. Welche Option die Steuerung empfohlen hat, ist hier nicht
überliefert; die Marke **(Empfehlung)** fehlt deshalb. Jede Folgerung des Bauenden ist als solche gekennzeichnet.

**F212 – `true`, `false` und `null` im Startwert einer globalen Konstante.** (Spec 5.1, 2.3; Review zu PR #14, `Q1`)
Spec 2.3 macht `true`, `false` und `null` zu Schlüsselwörtern. Spec 5.1 zählt für den Startwert einer globalen
Konstante Literale, globale Konstanten, Casts, Klammern und Operatoren auf. Beispiel (`ENABLED`, `OFF`, `EMPTY` und
`NO_INT` sind Beispielnamen):
```
const bool ENABLED = true;
const bool OFF = false;
const str EMPTY = null;
const @i32 NO_INT = null;
```
- A: Alle drei sind erlaubt: `true`, `false` und `null`, z. B. `const str EMPTY = null;` und
  `const @i32 NO_INT = null;`.
- B: `null` ist im Startwert ein Fehler.
- C: Keines der drei ist im Startwert erlaubt.

**Antwort (08.12.2026):** Besitzer wörtlich: `"A"`.

**Folgerung des Bauenden:** Spec 5.1 nennt `true`, `false` und `null` im Startwert einer globalen Konstante. Der
Widerspruch aus `CLAUDE.md` Abschnitt 3, *Überträge je Strang*, zu Spec 5.1 ist damit entschieden.

**F213 – Stringform in `DLL_PATH name = "path";`.** (Spec 15, 2.7, 2.8; Review zu PR #14, `Q2`) Spec 2.7 kennt vier
Formen von String-Literalen. Spec 15 schreibt `DLL_PATH name = "path";`. Beispiel (`a` und `b` sind Beispielnamen):
```
DLL_PATH a = "kernel32.dll";           // (1) reguläres str-Literal
DLL_PATH b = u8"kernel32.dll";         // (2) reguläres u8-Literal
                                       // (3) ein str-Textblock """…""" und (4) ein u8-Textblock u8"""…"""
```
- A: Nur `"…"`; `u8"…"` und Textblöcke sind Fehler.
- B: `"…"` und `u8"…"`.
- C: Alle vier Formen.

**Antwort (08.12.2026):** Besitzer wörtlich: `"A"`.

**Folgerung des Bauenden:**
- Nach `DLL_PATH name =` steht nur ein reguläres `str`-Literal `"…"`. `u8"…"`, ein `str`-Textblock und ein
  `u8`-Textblock sind dort Fehler.
- Die Antwort gilt nur für `DLL_PATH`. `F206` Teil 1 (welche String-Literal-Formen bei `import` und `export import`
  stehen dürfen, Spec 12.3) bleibt offen.
- Klarstellung zu `\\` im Quelltext (Spec 2.8): Der Pfad ist der Wert des Literals, und `\\` im Quelltext steht für ein
  `\`. `DLL_PATH imaging = "native\\imaging.dll";` hat den Wert `native\imaging.dll`; dieser Wert enthält ein `\` und
  ist deshalb eine Ordner-Bibliothek (Spec 15). Ein einzelnes `\` vor einem Zeichen, das keine Escape-Sequenz bildet
  (`"native\imaging.dll"`, `\i`), ist nach Spec 2.8 ein Fehler.

**F214 – Zwei `DLL_PATH` in verschiedenen Modulen mit derselben aufgelösten Datei.** (Spec 15; Review zu PR #14, `Q3`)
Spec 15 verbietet zwei Ordner-Bibliotheken mit demselben Dateinamen (ohne Beachtung der Groß- und Kleinschreibung).
Beispiel: Zwei Module deklarieren ein `DLL_PATH`, dessen Pfad nach dem Auflösen relativ zum Quellordner dieselbe Datei
nennt (`a.ipp` und `b.ipp` sind Beispielnamen):
```
// a.ipp
DLL_PATH imaging = "native/imaging.dll";
// b.ipp
DLL_PATH img = "native/imaging.dll";       // dieselbe Datei <Quellordner>/native/imaging.dll
```
- A: Dieselbe Datei nach dem Auflösen relativ zum Quellordner ist eine Bibliothek und wird einmal kopiert
  (`"native/imaging.dll"` und `"native\\imaging.dll"` sind dieselbe Datei). Nur verschiedene Dateien mit demselben
  Dateinamen sind ein Fehler.
- B: Jede `DLL_PATH`-Zeile ist eine eigene Bibliothek; zwei mit demselben Dateinamen sind ein Fehler, auch wenn sie
  dieselbe Datei nennen.

**Antwort (08.12.2026):** Besitzer wörtlich: `"A"`.

**Folgerung des Bauenden:** Die Regel aus Spec 15 (kein doppelter Dateiname) gilt nur für zwei verschiedene Dateien.
Für sie bleibt offen, welches `DLL_PATH` als das zweite zählt (`F209` Teil 2).

**F215 – Ordner-Bibliothek mit dem Dateinamen einer deklarierten System-Bibliothek ohne benutzte Symbole.** (Spec 15;
Review zu PR #14, `Q4`) Spec 15: Eine Ordner-Bibliothek darf nicht denselben Dateinamen (ohne Beachtung der Groß- und
Kleinschreibung) haben wie eine System-Bibliothek, die das Programm oder die Laufzeit importiert. Beispiel (`sys` und
`mine` sind Beispielnamen; `native/user32.dll` ist eine vorhandene Datei im Quellordner; mit `kernel32.dll` wäre der
Konflikt ohnehin ein Fehler, weil die Laufzeit sie importiert):
```
DLL_PATH sys = "user32.dll";               // System-Bibliothek, aber kein import_from benutzt sie
DLL_PATH mine = "native/user32.dll";       // Ordner-Bibliothek mit demselben Dateinamen
```
- A: Fehler nur bei Benutzung: Die Regel gilt nur für eine System-Bibliothek, von der das Programm mindestens ein
  Symbol benutzt.
- B: Fehler für jede deklarierte System-Bibliothek, ob benutzt oder nicht (Fehler auf der Zeile des `DLL_PATH` mit dem
  Ordner, hier `mine`).
- C: Wie A, dazu eine Warnung, wenn die System-Bibliothek nicht benutzt wird.
- D: Nur bei einem Konflikt erhält die Kopie der Ordner-Bibliothek ein Schlüssel-Präfix.

**Antwort (09.12.2026):** Besitzer wörtlich: `"B"`.

**Folgerung des Bauenden:** Eine deklarierte System-Bibliothek zählt für diese Regel, auch wenn kein benutztes Symbol
sie in die Import-Tabelle bringt. Das gilt für jede `DLL_PATH`-Deklaration einer System-Bibliothek im Programm, nicht
nur im selben Modul.

**F216 – `#default` mehrfach in einem `#switch-start`.** (Spec 16.3; Review zu PR #14, `Q5`) Beispiel:
```
#switch-start Target
#case(win)
const i32 K = 1;
#default
const i32 K = 2;
#default                                   // zweites #default im selben #switch-start
const i32 K = 3;
#switch-end
```
- A: Das zweite `#default` ist ein Fehler.
- B: Das erste `#default` zählt.
- C: Wie B, dazu eine Warnung.

**Antwort (09.12.2026):** Besitzer wörtlich: `"A"`.

**Folgerung des Bauenden:** Ein zweites `#default` im selben `#switch-start` ist ein Fehler (Spec 16.3).

**F217 – Wann die Meldungsart `Info` und die Dead-Code-Regeln aus `F74` in die Spec kommen.** (Spec 0.1, 20, 20.1,
Test-README; Review zu PR #14, `Q6`) Die Antwort zu `F74` vom 02.12.2026 vermerkt, die Meldungsart *Info* komme erst
mit N3 in die Spec. Die maßgeblichen früheren Worte des Besitzers:
- 19.11.2026: „Es gibt eine Info, die habe ich auch geschrieben, sie fehlt in der Spec“.
- 02.12.2026 zu `F74`: „Wie A, aber es soll eine Info geben, das etwas existiert was nie benutzt wird. Sinn dahinter
  ist es, dass der Programmier Toten Code finden kann.“
- 02.12.2026 zu `F74`: „wie Option Module + Oberste Ebene. Plus Eine Compiler Flag die Alles als davon als info gibt.
  Grund, man schaut nur ab und zu mal nach Toten Code und muss nicht jedes mal so viele info generieren.“
- Bestätigung: „Ja, genau so“.

- A: Jetzt mit M0.12: Spec 20 sagt „A diagnostic is an error, a warning or an info“; eine Info stoppt die
  Übersetzung nicht; der Testmarker ist `// expect-info` (Korrektur aus `CLAUDE.md` Abschnitt 3: im Dialog stand
  versehentlich `// info:`); die Dead-Code-Infos nach `F74` stehen in Spec 20:
  - Standard: eine Info für ein Modul, das von keinem anderen Modul importiert wird (außer dem Modul mit `main`), und
    für jede Funktion, Klasse, jedes Interface und jede globale Konstante, die nie genannt wird.
  - Mit einem Compiler-Flag zusätzlich eine Info für nie benutzte Felder, Methoden, Parameter und lokale Variablen;
    der Name des Flags ist offen (`F208`).
- B: Nur die Meldungsart jetzt; der tote Code (Dead-Code-Infos nach `F74`) kommt später.
- C: Alles erst mit N3.

**Antwort (09.12.2026):** Besitzer wörtlich: `"A"`.

**Folgerung des Bauenden:**
- Korrektur zu `CLAUDE.md` Abschnitt 3: Im Dialog stand versehentlich die Testmarke `// info:`. Es gilt
  `// expect-info`: Die Zeile markiert wie `// expect-warning` die nächste Zeile (Besitzer, 19.11.2026, *Nachfrage 16
  A*). Eine Info darf allein stehen, ohne vorherige Meldung (*Nachfrage 14 A*, 19.11.2026).
- Der Name des Flags für die zusätzlichen Infos (nie benutzte Felder, Methoden, Parameter und lokale Variablen) bleibt
  offen: `F208`.
- Der Makro-Satz in Spec 16.4 und 20.1 (eine Meldung in ersetzten Makro-Tokens) gilt für Fehler, Warnung und Info:
  Review-Punkt `M1` zu PR #14.

**F218 – `#target`-Kurzform für den Wert von `DLL_PATH`.** (Spec 15, 16; Idee des Besitzers vom 19.11.2026, `CLAUDE.md`
Abschnitt 3, *Überträge je Strang*; sechs Punkte aus dem Review-Kommentar zu PR #14, `#issuecomment-7553705749`)
Wortlaut des Besitzers (gekürzt): kompakte `#target`-Schreibweise `DLL_PATH = #target(win: "kernel32.dll", unix:
"libc.so.6")` (Stand vor der Antwort vom 14.12.2026: bis dahin brauchte derselbe Fall einen Block mit `#switch-start`,
Beispiel in Spec 16.3). In den Teilen 1 bis 6 sind `win`, `unix`, `linux` und `macos` Werte aus Spec 16.2.
- Teil 1 – Name. Spec 15 schreibt `DLL_PATH name = "path";`; `import_from` nennt die Bibliothek mit diesem Namen. Im
  Wortlaut des Besitzers fehlt der Name. Muss er auch bei der Kurzform vor `=` stehen?
  ```
  DLL_PATH system = #target(win: "kernel32.dll", unix: "libc.so.6");   // (1) mit Name
  DLL_PATH = #target(win: "kernel32.dll", unix: "libc.so.6");          // (2) ohne Name
  ```
  - A: Der Name steht wie in Spec 15 vor `=`; Form (2) ist ein Fehler. **(Empfehlung; `import_from` braucht den Namen,
    und die Werte haben je Ziel verschiedene Dateinamen, also gäbe es keinen eindeutigen abgeleiteten Namen)**
  - B: Der Name darf fehlen. Er ist dann der Dateiname des Werts, der zum Ziel passt, ohne Ordner und ohne den Teil ab
    dem letzten `.` (`kernel32` für `"kernel32.dll"`); ist das kein Bezeichner nach Spec 2.2, ist es ein Fehler.
- Teil 2 – Kein passender Wert und `default:`. Was gilt, wenn kein Wert zum Ziel passt? Nach Spec 16.2 passt `linux`
  nur zu `linux`, `unix` zu `linux` und `macos`.
  ```
  DLL_PATH system = #target(win: "kernel32.dll", linux: "libc.so.6");                      // Ziel macos: kein Wert
  DLL_PATH system = #target(win: "kernel32.dll", unix: "libc.so.6", default: "libc.so");   // mit default:
  ```
  - A: Es gibt keinen Zweig `default:`; passt kein Wert zum Ziel, ist es ein Fehler auf der Zeile der Deklaration.
  - B: Ein Zweig `default:` ist erlaubt und gilt, wenn kein anderer Wert passt (wie `#default` in Spec 16.3); ohne
    `default:` ist es ein Fehler, wenn kein Wert passt. **(Empfehlung; ein Fehler an dieser Stelle statt einer
    fehlenden Bibliothek erst später)**
  - C: Es gibt keinen Zweig `default:`; ein `default:` ist ein Fehler. Passt kein Wert zum Ziel, ist das kein Fehler:
    Die Deklaration entfällt für dieses Ziel (wie ein verworfener Zweig in Spec 16.3), und ein `import_from` auf ihren
    Namen ist dann ein Fehler (Spec 15: der Name ist nicht deklariert).
- Teil 3 – Weitere Namen. Gibt es die Kurzform nur für `Target` oder auch für `Arch` (Spec 16.2)?
  ```
  DLL_PATH system = #target(win: "kernel32.dll", unix: "libc.so.6");     // Target
  DLL_PATH system = #arch(x86_64: "lib64.dll", aarch64: "libarm.dll");   // Arch
  ```
  - A: Nur `#target(…)`. **(Empfehlung; nur das hat der Besitzer genannt)**
  - B: `#target(…)` und `#arch(…)`; bei `#arch(…)` stehen die Werte von `Arch` aus Spec 16.2 vor dem `:`.
- Teil 4 – Wo erlaubt, und Form der Werte. Das Beispiel nennt `#target(…)` nur als Wert von `DLL_PATH`.
  - (a) Ort:
    ```
    DLL_PATH system = #target(win: "kernel32.dll", unix: "libc.so.6");   // (1) Wert von DLL_PATH
    const str LIB = #target(win: "a.dll", unix: "b.so");                 // (2) Ausdruck (Startwert)
    ```
    - A: Nur als Wert von `DLL_PATH`; Form (2) ist ein Fehler. **(Empfehlung; so weit reicht der Wortlaut des
      Besitzers)**
    - B: Überall, wo ein Ausdruck vom Typ `str` stehen darf; Form (2) ist gültig.
    - C: Überall, wo eine Token-Folge stehen darf; `#target(…)` wird durch die Tokens des passenden Werts ersetzt.
  - (b) Form der Werte, Bezug auf `F213`. Spec 15 verlangt nach `F213` (`Q2` A) als Wert von `DLL_PATH` ein reguläres
    `str`-Literal `"…"`, kein `u8"…"` und keinen Textblock. Gilt das für jeden Wert in `#target(…)`, wenn dieses als
    Wert von `DLL_PATH` steht?
    ```
    DLL_PATH system = #target(win: "kernel32.dll", unix: u8"libc.so.6");   // unix: kein reguläres str-Literal
    ```
    - A: Ja, jeder Wert muss ein reguläres `"…"` sein, auch der Wert eines Ziels, das nicht zum Ziel des Compilers
      passt. **(Empfehlung; gleiche Regel überall, unabhängig vom Ziel)**
    - B: Ja, aber nur der Wert, der zum Ziel passt, wird geprüft; die anderen müssen nur gültige Tokens sein
      (Spec 16.3, verworfene Zweige).
    - C: Nein, im Wert dürfen auch die anderen Formen aus Spec 2.7 stehen.
- Teil 5 – Ebene und Ausnahme in Spec 16.1. Ist `#target(…)` eine Direktive des Präprozessors (Spec 16, wirkt auf
  Tokens)? Spec 16.1 verlangt, dass eine Direktive das erste Token ihrer Zeile ist; `#target(…)` steht hinter
  `DLL_PATH system =`.
  - A: Eine Direktive des Präprozessors; Spec 16.1 bekommt für `#target` eine Ausnahme von der Pflicht, das erste
    Token der Zeile zu sein. **(Empfehlung; die Ziel-Information gehört zum Präprozessor, Spec 16.2)**
  - B: Eine eigene Syntaxform des Parsers, keine Direktive; Spec 16.1 bleibt unverändert.
- Teil 6 – Doppelte und überlappende Werte. Spec 16.3 sagt: Ein Wert, der in `#case` zweimal steht, ist ein Fehler;
  der erste passende `#case` gilt.
  ```
  DLL_PATH a = #target(win: "x.dll", win: "y.dll");             // (1) derselbe Wert zweimal
  DLL_PATH b = #target(unix: "libc.so.6", linux: "libc.so");    // (2) beide passen zum Ziel linux
  ```
  - A: Beide Fälle sind Fehler.
  - B: (1) ist ein Fehler, bei (2) gilt der erste passende Wert (`unix:`). **(Empfehlung; dieselbe Regel wie bei
    `#case`)**
  - C: Beide Fälle sind kein Fehler; es gilt der erste passende Wert.

**Antwort:**
- Teil 1 (14.12.2026): `A` (Name vor `=` bleibt Pflicht).
- Teil 2 (14.12.2026): `B` (`default:` ist erlaubt; ohne passenden Zweig und ohne `default:` ein Fehler).
- Teil 3 (14.12.2026): `B` (`#target(…)` und `#arch(…)`).
- Teil 4 (a) (14.12.2026, Rückfrage 15.12.2026), eigene Regel des Besitzers: „Überall bei strings und DLL_Paths reicht
  die Form "STRING". `i32 SYS = #arch(x86_64: 0, aarch64: 1) + #target(win: 0, unix: 2);` Bei mehreren Tokens mit angles
  brackets und hashtag Form `<#TOKEN, TOKEN... TOKEN#>` Beispiel: `i32 example = #arch(x86_64: #<e.getFileName+"ed",
  >#, aarch64: 1)`“ (Rückfrage 15.12.2026: `#< … >#` ist die richtige Klammerform; `<#…#>` und das Komma direkt vor
  `>#` waren Tippfehler, und `...` im Wortlaut meint dort „weitere Tokens“, nicht das Token `ELLIPSIS`). *Folgerung
  des Bauenden:* `#target(…)` und `#arch(…)` sind Inline-Direktiven an beliebiger Token-Stelle außerhalb von
  Zeilendirektiven; ein Zweigwert ist ein einzelnes Token oder eine Folge von Tokens in `#<` und `>#`; `#<` und `>#`
  sind zwei-Zeichen-Tokens in Spec 2 und 2.10 und außerhalb einer solchen Zweigstelle ein Fehler (da außerhalb von
  Kommentaren und Literalen nach Spec 2.10 kein `#` außerhalb definierter Direktivenformen stehen darf). Offene
  Randformen stehen in `F225`.
- Teil 4 (b) (14.12.2026), eigene Regel des Besitzers: „`DLL_Path`'s an sich wollen einen normale string. Das ist nichts
  präprozessor Spezifisches.“ *Folgerung des Bauenden:* Der Präprozessor ersetzt `#target(…)` / `#arch(…)` durch die
  Tokens des gewählten Zweigs, danach prüft Spec 15 auf ein reguläres `str`-Literal `"…"`; verworfene Zweige müssen nur
  aus gültigen Tokens bestehen (wie `#switch-start`, Spec 16.3).
- Teil 5 (14.12.2026, Rückfrage 15.12.2026), eigene Regel des Besitzers: „"Spec 16.1 verlangt, dass eine Direktive das
  erste Token ihrer Zeile ist;" ist ein Fehler in der Spec“ (Rückfrage 15.12.2026: „mitten in der Zeile dürfen nur
  `#target`. ansonsten bis zur ende der Zeile.“). *Folgerung des Bauenden:* Alle übrigen Direktiven aus der Tabelle
  in Spec 2.10 (*Zeilendirektiven*) stehen weiter als erstes Token ihrer Zeile bis zum Zeilenende (mit
  `\`-Fortsetzung); Inline-Direktiven (`#target`, und nach dem Teil-4a-Beispiel auch `#arch`) dürfen an jeder
  Token-Stelle außerhalb einer Zeilendirektive stehen und enden an ihrer schließenden `)`.
- Teil 6 (14.12.2026): `B` (doppelter Schlüssel = Fehler, überlappende Schlüssel = erster Treffer gilt). *Folgerung des
  Bauenden:* Auch ein zweites `default:` in demselben `#target(…)` oder `#arch(…)` ist ein Fehler (aus Teil 2 B „wie
  `#default` in Spec 16.3“ zusammen mit F216 A).

Eingetragen in Spec 0.2, 2, 2.1, 2.10, 15, 16.1–16.3 und 20.1; offene Randformen in `F225`.

**F219 – Mehrfache Bindung desselben `Symbol` über `import_from`.** (Spec 15; Review zu PR #14, `M5`) Spec 15 legt
nicht fest, ob dasselbe Symbol derselben Bibliothek mehrmals gebunden werden darf (*is not fixed yet*).
- Teil 1 – Mehrfache Bindung desselben `Symbol` derselben Bibliothek unter verschiedenen oder gleichen Namen und
  Signaturen, im selben Modul oder in verschiedenen Modulen. Beispiel (`sleepMs`, `pause`, `badSleep`, `Sys`, `sleep`
  und `a.ipp` sind Beispielnamen). Unabhängig von der Antwort gilt: Zwei Funktionen mit gleichem Namen und gleichen
  Parametertypen im selben Modul sind ein Fehler (Spec 5.4), ebenso zwei Methoden in derselben Klasse (Spec 10.1);
  das gilt auch für `import_from`-Deklarationen, also schon für Fall (4).
  ```
  // a.ipp
  DLL_PATH kernel32 = "kernel32.dll";
  import_from kernel32.Sleep as sleepMs(u32 milliseconds);        // (1) Sleep als sleepMs
  import_from kernel32.Sleep as pause(u32 milliseconds);          // (2) dasselbe Symbol unter einem anderen Namen
  import_from kernel32.Sleep as badSleep(i64 wrongType);          // (3) dasselbe Symbol mit anderer Signatur
  import_from kernel32.Sleep as sleepMs(u32 milliseconds);        // (4) dasselbe Symbol, gleicher Name und Signatur
  export class Sys {
    import_from kernel32.Sleep as protected sleep(u32 milliseconds);   // (5) dasselbe Symbol als static-Methode
  }
  ```
  Dazu ein zweites Modul, das dieselbe Bibliothek mit demselben Symbol bindet:
  ```
  // b.ipp
  DLL_PATH k = "kernel32.dll";
  import_from k.Sleep as sleepMs(u32 milliseconds);               // (6) dasselbe Symbol in einem anderen Modul
  ```
  - A: Erlaubt. Jede Bindung ist eine eigene Deklaration mit eigenem Namen und eigener Signatur (Überladen nach
    Spec 5.4, wenn der Name gleich ist; der Fehler für Fall (4) bleibt, siehe oben). **(Empfehlung; der Compiler prüft
    die Signatur ohnehin nicht, Spec 15 *Signatures and writes*, und jede Bindung hat ihren eigenen Namen)**
  - B: Erlaubt, aber alle Bindungen desselben Symbols müssen dieselben Parametertypen und denselben Rückgabetyp haben;
    sonst ist es ein Fehler auf der Zeile der Bindung, die abweicht (hier (3)).
  - C: Fehler auf der Zeile der zweiten Bindung desselben `Symbol` aus derselben Bibliothek, auch unter anderem
    Namen, auch in einem anderen Modul.
- Teil 2 – Zählen zwei `DLL_PATH`-Deklarationen mit derselben System-Bibliothek (hier `"kernel32.dll"` in `a.ipp` und
  in `b.ipp`) für Teil 1 als dieselbe Bibliothek? Für zwei Ordner-Bibliotheken mit derselben aufgelösten Datei gilt
  `F214` A (eine Bibliothek); für System-Bibliotheken sagt Spec 15 das nicht.
  - A: Ja. Gleiche Dateinamen (ohne Beachtung der Groß- und Kleinschreibung) nennen dieselbe System-Bibliothek, auch
    unter verschiedenen `DLL_PATH`-Namen und in verschiedenen Modulen; Teil 1 gilt dann auch für (6).
    **(Empfehlung; dieselbe Regel wie für Ordner-Bibliotheken nach `F214`)**
  - B: Nein. Jede `DLL_PATH`-Deklaration ist eine eigene Bibliothek; Teil 1 gilt nur für Bindungen über denselben
    `DLL_PATH`-Namen im selben Modul, also nicht für (6).

**F220 – Randformen von `#switch-start`.** (Spec 16.3; Review zu PR #14, `M6`)
- Teil 1 – `#switch-start` innerhalb eines `#case`- oder `#default`-Zweigs:
  ```
  #switch-start Target
  #case(win)
  #switch-start Arch                         // verschachtelter Block im Zweig win
  #case(x86_64)
  const i32 BITS = 64;
  #switch-end
  #case(unix)
  const i32 BITS = 32;
  #switch-end
  ```
  - A: Erlaubt. `#case`, `#default` und `#switch-end` gehören zum innersten offenen `#switch-start`. **(Empfehlung;
    wie `#ifdef`, das nach Spec 16.4 auch in `#case` und `#default` stehen darf)**
  - B: Fehler auf der Zeile des inneren `#switch-start`.
- Teil 2 – Tokens zwischen `#switch-start` und dem ersten `#case` oder `#default`. Leerraum und Kommentare zählen
  nicht als Token:
  ```
  #switch-start Target
  const i32 STRAY = 1;                       // Token vor dem ersten #case
  #case(win)
  const i32 K = 1;
  #switch-end
  ```
  - A: Fehler auf der Zeile des Tokens. **(Empfehlung; kein Zweig gehört dem Token)**
  - B: Die Tokens gehören zu keinem Zweig und werden wie ein verworfener Zweig überlesen (Spec 16.3: nur gültige
    Tokens).
  - C: Die Tokens bleiben für jedes Ziel erhalten.
- Teil 3 – `#ifdef`, `#ifndef`, `#else` und `#endif`, das über `#case`, `#default` oder `#switch-end` hinweggeht:
  ```
  #switch-start Target
  #case(win)
  #ifdef LOGGING                             // (1) im Zweig win geöffnet …
  const i32 A = 1;
  #case(unix)                                // … und erst nach diesem #case geschlossen
  #endif
  #switch-end

  #ifdef LOGGING                             // (2) vor #switch-start geöffnet …
  #switch-start Target
  #case(win)
  #endif                                     // … und im #switch-start geschlossen
  #switch-end
  ```
  - A: Fehler: Ein `#ifdef` oder `#ifndef` muss in demselben Zweig (`#case`, `#default`) schließen, in dem es steht;
    ein `#switch-start` muss in demselben Zweig von `#ifdef` oder `#ifndef` schließen. **(Empfehlung; die beiden
    Verschachtelungen sind sauber ineinander gesetzt)**
  - B: Erlaubt. Die beiden Verschachtelungen sind voneinander unabhängig; `#case`, `#default` und `#switch-end`
    gehören zum innersten offenen `#switch-start`, `#else` und `#endif` zum innersten offenen `#ifdef` oder `#ifndef`.

**F221 – Abgrenzung von *syntax error* für die Folgefehler-Unterdrückung (Spec 20.2).** (Spec 20.2, 15; Review zu
PR #14, Punkt 3.4b) Spec 20.2 nennt *syntax error* einen Fehler, den der Parser in einem der folgenden grammatischen
Fälle meldet (abschließende Aufzählung): fehlende oder unerwartete Tokens oder unzulässiges Mischen von Operatoren
(Spec 7.1); `import` außerhalb der obersten Ebene oder nach einer anderen Deklaration der obersten Ebene; `import_from`
in einer Funktion, einem Konstruktor, Destruktor, Lambda oder `interface` oder ohne `.Symbol`, `as`, vollständige
Signatur oder Parameternamen oder mit Rumpf; `DLL_PATH` ohne `=`, ohne reguläres String-Literal `"…"` vom Typ `str`
oder ohne `;`. Fehler, die erst nach dem Parsen geprüft werden (unbekannte Namen, Typfehler, Sichtbarkeit, doppelte
Namen, fehlende Dateien), sind keine. Nach einem *syntax error* überspringt der Parser Tokens und meldet keinen
weiteren Syntaxfehler, bis er ein `;` oder `}` liest, das er nicht übersprungen hat. Spec 20.2 sagt, dass die
Einordnung von `DLL_PATH` außerhalb der obersten Ebene oder vor einem `import` und von unzulässigen Modifikatoren vor
`DLL_PATH` oder `import_from` *is not fixed yet* ist. Drei getrennte Beispiele (jedes steht in einem eigenen Modul):
```
// Modul 1
fn inside() {
  DLL_PATH local = "user32.dll";             // (1) DLL_PATH nicht auf der obersten Ebene
  i32 x = ;                                  // weiterer Syntaxfehler direkt danach
}
```
```
// Modul 2
DLL_PATH early = "user32.dll";               // (2) DLL_PATH vor einem import
import "util.ipp";                           // Syntaxfehler nach Spec 20.2: import nach einer anderen Deklaration
```
```
// Modul 3
DLL_PATH kernel32 = "kernel32.dll";
export DLL_PATH user32 = "user32.dll";       // (3) Modifikator vor DLL_PATH
const i32 OK = 1;                            // dieses ; wird nicht übersprungen und beendet die Unterdrückung
static import_from kernel32.Sleep as s(u32 ms);   // (4) Modifikator vor import_from
```
- A: Die Fälle (1) bis (4) sind Syntaxfehler des Parsers; nach ihnen gilt die Folgefehler-Unterdrückung nach
  Spec 20.2. In Modul 1 meldet die Zeile `i32 x = ;` keinen eigenen Fehler, weil das `;` der `DLL_PATH`-Zeile beim
  Überspringen gelesen wurde; in Modul 2 meldet auch die `import`-Zeile keinen eigenen Fehler. **(Empfehlung; der
  Parser erkennt alle vier Fälle ohne Namensauflösung)**
- B: Die Fälle (1) bis (4) sind semantische Fehler des Analyzers; der Parser liest die Deklaration vollständig, und
  die Unterdrückung gilt nicht. In Modul 1 meldet die Zeile `i32 x = ;` einen eigenen Syntaxfehler, in Modul 2 die
  `import`-Zeile.
- C: Die Fälle (1) und (2) (Stellung) sind Syntaxfehler des Parsers; die Fälle (3) und (4) (Modifikatoren) sind
  semantische Fehler des Analyzers.

**F222 – Einzelheiten der Dead-Code-`Info`-Meldungen, Meldezeilen und Etappe.** (Spec 20, 20.1; Entwurf 5; Antwort zu
`F74` und `F217`; entstanden im Review zu PR #14) `F74` und `F217` legen fest, dass der Compiler standardmäßig eine
`Info` für ein Modul gibt, das von keinem anderen Modul importiert wird (außer dem Modul mit `main`), und für jede
Funktion, Klasse, jedes Interface und jede globale Konstante, die nie genannt wird; mit einem Flag (`F208`)
zusätzlich für nie benutzte Felder, Methoden, Parameter und lokale Variablen. Folgende Einzelheiten sagen beide
Antworten nicht. Spec 20 (Liste *For dead-code infos*) und Spec 20.1 (Liste *Not fixed yet*) sagen dazu *is not
fixed yet*; Teil 4 (c) betrifft Entwurf 5, nicht die Spec. Kein Test prüft die Einzelheiten.
- Teil 1 – Gilt die Info für eine nie genannte Funktion auch für `main`? `F74` nimmt nur das *Modul* mit `main` aus,
  die Funktion `main` nennt es nicht:
  ```
  fn i64 main() { return 0; }      // main wird nirgends genannt (Spec 5.3: der Einstieg des Programms)
  ```
  - A: Nein, für `main` gibt es keine Info. **(Empfehlung; `main` wird vom Programmstart aufgerufen, Spec 5.3)**
  - B: Ja, wie für jede andere Funktion, die nie genannt wird.
- Teil 2 – Was zählen „nie genannt“ und „nie benutzt“ in Randfällen?
  ```
  import helper from "util.ipp";                                // (c) Einzelimport, der nie genannt wird
  fn i32 fact(i32 n) { return n <= 1 ? 1 : n * fact(n - 1); }   // (a) nur im eigenen Rumpf genannt
  fn show(i32 v) { }                                            // (b) Überladung, die ein Aufruf wählt
  fn show(f64 v) { }                                            //     Überladung, die kein Aufruf wählt
  fn i32 onlyHere() { return 1; }                               // (d) genannt nur im verworfenen Zweig
  #ifdef OFF
  fn nothing() { onlyHere(); }                                  //     diese Nennung steht im verworfenen Zweig
  #endif
  fn use() { show(1); i32 w = 0; w = 5; @i32 p = &w; }          // (e) Schreiben ohne Lesen; `&w`
  ```
  - (a) Selbstrekursion: A: Eine Nennung im eigenen Rumpf zählt nicht, `fact` bekommt eine Info.
    **(Empfehlung; sonst wäre jede rekursive Funktion „genannt“)** B: Sie zählt, `fact` bekommt keine Info.
  - (b) Überladungen: A: Nur die Deklaration, die ein Aufruf nach Spec 5.4 wählt, ist genannt; `show(f64)` bekommt eine
    Info. **(Empfehlung)** B: Der Name zählt; ein Aufruf von `show` nennt alle Überladungen.
  - (c) Einzelimport `import X from …;`, der nie genannt wird: A: Info auf der Zeile des Imports. B: Keine Info.
    **(Empfehlung; die Info gehört zu Deklarationen und Modulen, `F74`)**
  - (d) Eine Nennung in einem verworfenen Präprozessor-Zweig (Spec 16): A: Sie zählt nicht, nur die Tokens, die nach
    dem Präprozessor bleiben, nennen; `onlyHere` bekommt eine Info. **(Empfehlung; der Parser sieht den Zweig nie)**
    B: Sie zählt; `onlyHere` bekommt keine Info.
  - (e) Mit dem Flag: Ein Schreibzugriff ohne Lesen (`w = 5;`) und `&w`: A: Nur Lesen und `&w` zählen als Benutzung.
    **(Empfehlung; ein nur beschriebener Wert wird nie gelesen, aber über `&w` kann ein Zeiger ihn lesen)**
    B: Jeder Zugriff zählt, auch das Schreiben. C: Nur Lesen zählt; `&w` zählt nicht.
- Teil 3 – Gilt die Info auch für Deklarationen in Modulen der Standardbibliothek und aus `--path`-Ordnern, die nach
  Spec 12.1 zum Programm gehören?
  - A: Nur für Module im Quellordner. **(Empfehlung; der Programmierer kann nur dort aufräumen)**
  - B: Für jedes Modul des Programms.
- Teil 4 – Zeile und Etappe:
  - (a) Auf welcher Zeile steht die Info für ein Modul, das von keinem anderen importiert wird (Spec 20.1; eine Datei
    hat keine Deklarationszeile dafür)? A: Auf Zeile 1 der Datei. **(Empfehlung; die Zeile ist eindeutig)** B: Auf der
    Zeile der ersten Deklaration. C: Ohne Zeile.
  - (b) Auf welcher Zeile steht die Info für eine Deklaration über mehrere Zeilen (`export`, Modifikatoren und `fn` auf
    verschiedenen Zeilen)? A: Auf der Zeile mit `fn`, `class`, `interface` bzw. `const` (wie bei einem fehlenden
    `return`, Spec 20.1). **(Empfehlung)** B: Auf der Zeile des ersten Tokens der Deklaration.
  - (c) Ab welcher Etappe (Entwurf 5) wird die Info gebaut, und ab wann prüft das Testgerüst `// expect-info`? A: In
    der Etappe des Sprachmittels, wie jede Warnung (Entwurf 3.1, Punkt 2): Funktionen und globale Konstanten `M4`,
    Klassen und Interfaces `M6`, Module `M7`. **(Empfehlung)** B: Alles in `M12` (Entwurf 5: restliche Warnungen).

**F223 – Was „resolve to the same file“ bei `DLL_PATH` bedeutet.** (Spec 15; entstanden im Review zu PR #14, zu
`F214`) Nach `F214` A nennen zwei `DLL_PATH`-Deklarationen mit Pfaden, die zur selben Datei auflösen, eine
Bibliothek. Nicht festgelegt ist, wann zwei Pfade dieselbe Datei nennen. Beispiel (`native/imaging.dll` ist eine
vorhandene Datei im Quellordner, `link` ein symbolischer Link auf `native`):
```
DLL_PATH a = "native/imaging.dll";
DLL_PATH b = "native\\imaging.dll";           // anderer Trenner
DLL_PATH c = "native//imaging.dll";           // doppelter Trenner
DLL_PATH d = "native/../native/imaging.dll";  // Umweg über ..
DLL_PATH e = "NATIVE/Imaging.dll";            // andere Groß- und Kleinschreibung
DLL_PATH f = "link/imaging.dll";              // über den symbolischen Link
```
- A: Dateisystem-Identität: dieselbe Datei nach dem kanonischen Dateipfad (symbolische Links aufgelöst, Groß- und
  Kleinschreibung nach dem Dateisystem des Rechners, auf dem der Compiler läuft). Alle sechs Pfade nennen dieselbe
  Datei (`e` nur auf einem Dateisystem ohne Unterscheidung der Schreibweise).
- B: Normalisierter Pfadtext: `/` und `\` gelten gleich, doppelte Trenner und `.` entfallen, `..` wird aufgelöst;
  Groß- und Kleinschreibung zählt. Die Pfade `a` bis `d` nennen dieselbe Datei; `e` und `f` nicht.
  **(Empfehlung; der Vergleich hängt nicht vom Rechner ab, und er passt zu den Randformen in `F205`)**
- C: Wie B, aber ohne Unterscheidung der Groß- und Kleinschreibung (wie beim Vergleich des Dateinamens in Spec 15);
  `a` bis `e` nennen dieselbe Datei, `f` nicht.

**F224 – Erholung des Parsers an `}` außerhalb von Anweisungsblöcken.** (Spec 20.2, 6, 10; entstanden im Review zu
PR #14) Spec 20.2 sagt: Nach einem Syntaxfehler überspringt der Parser Tokens bis einschließlich des nächsten `;`
oder bis vor das nächste `}`; kommt `}` zuerst „inside a block (section 6)“, schließt es den umgebenden Block. Was
geschieht, wenn die Erholung vor `}` im Rumpf einer `class` oder eines `interface` oder auf der obersten Ebene hält,
sagt Spec 20.2 mit *is not fixed yet*: Spec 6 definiert *block* nur für Anweisungen. Bis zur Antwort prüft kein Test
diese Fälle. Beispiel (`Box` und `f` sind Beispielnamen):
```
class Box {
  i32 size =                       // (1) Syntaxfehler im Rumpf einer Klasse; das nächste Token ist }
}
fn i32 f() { return 1; }
```
```
i32 bad =                          // (2) Syntaxfehler auf der obersten Ebene; kein umgebender Block
}                                  // dieses } steht ohne offenen Block
fn i32 g() { return 1; }
```
- A: In einer `class` oder einem `interface` gilt `}` wie in einem Anweisungsblock: Es wird nicht übersprungen und
  schließt den Rumpf. Auf der obersten Ebene gibt es keinen umgebenden Block: Der Parser überspringt bis einschließlich
  des nächsten `;`, ein `}` davor wird mit übersprungen. **(Empfehlung; hält die Deklaration `f` im Beispiel (1)
  lesbar und braucht keinen Halt auf oberster Ebene)**
- B: Außerhalb von Anweisungsblöcken überspringt der Parser nur bis einschließlich des nächsten `;`, auch über ein `}`
  hinweg; vor `}` hält er nur in Anweisungsblöcken.
- C: Wie A, aber auch auf der obersten Ebene hält der Parser vor `}`, ohne es zu überspringen, und meldet das `}`
  als nächsten Syntaxfehler, sobald die Unterdrückung endet.

**F225 – Randformen von `#target(…)`, `#arch(…)` und `#< … >#`.** (Spec 2, 2.10, 16.1, 16.3, 16.4, 20.1; entstanden
bei der Einarbeitung von `F218` im Review zu PR #14) Spec 2, 2.10, 16.1, 16.3 und 20.1 nennen folgende Punkte
*is not fixed yet*; bis zur Antwort prüft kein Test diese Fälle.
- Teil 1 – Mehrzeilige Inline-Direktiven und Zeilenfortsetzung:
  - (a) Darf eine Inline-Direktive `#target(…)` oder `#arch(…)` (samt `#< … >#`) ohne `\` am Zeilenende über mehrere
    Zeilen laufen?
    - A: Ja (Zeilenumbruch als Leerraum, wie in Ausdrücken). **(Empfehlung; sonst bricht jede längere Liste die
      Zeilenlänge)**
    - B: Nein, sie ist ein Fehler auf der Öffnungszeile.
  - (b) Gilt `\` direkt vor Zeilenumbruch oder ein Zeilenumbruch in einem Block-Kommentar (Spec 2.1) innerhalb einer
    Inline-Direktive?
    - A: In Inline-Direktiven ist `\` ein Fehler, ein Zeilenumbruch im Block-Kommentar zählt wie ein normaler
      Zeilenumbruch. **(Empfehlung)**
    - B: Wie bei Zeilendirektiven: `\` direkt vor dem Zeilenumbruch setzt fort, und ein Zeilenumbruch in einem
      Block-Kommentar beendet die Inline-Direktive vor `)` (was dort ein Fehler ist).
- Teil 2 – Mindestzahl der Tokens in `#< … >#` (z. B. `#target(win: #< >#, unix: export)` und
  `#target(win: #<1>#, unix: 2)`):
  - A: `0` Tokens (`#< >#`) sind erlaubt; der Zweig ersetzt durch null Tokens. **(Empfehlung; nützlich für bedingte
    Modifikatoren wie `export`)**
  - B: Mindestens `1` Token muss zwischen `#<` und `>#` stehen; `#< >#` ist ein Fehler.
  - C: Mindestens `2` Tokens müssen zwischen `#<` und `>#` stehen; `#< >#` und `#<1>#` sind Fehler.
- Teil 3 – Verschachtelung und Zusammenspiel mit Zeilendirektiven und Makros:
  - (a) Darf ein Zweig von `#target(…)` oder `#arch(…)` selbst ein `#target(…)` oder `#arch(…)` enthalten?
    - A: Nein, ein Fehler.
    - B: Ja. **(Empfehlung)**
  - (b) Darf eine Inline-Direktive innerhalb einer Zeilendirektive (etwa `#ifdef`, `#switch-start`, `#case`, `#define`,
    `#error`) stehen?
    - A: Nein, Fehler. **(Empfehlung; Zeilendirektiven werten vor oder unabhängig aus)**
    - B: Ja, nur in `#define`-Ersetzungen (als Makrotext).
    - C: Ja, in jeder Zeilendirektive außer `#define`.
  - (c) Werden vorher per `#define` definierte Makros innerhalb des ausgewählten Zweigs von `#target(…)` oder `#arch(…)`
    ersetzt?
    - A: Ja (wie in Spec 16.3 `#switch-start`, nach der Auswahl des Zweigs). **(Empfehlung)**
    - B: Nein.
- Teil 4 – Leere Liste, fehlendes `(`, abschließendes Komma und Begrenzer als Wert:
  - (a) `#target()` / `#arch()` ohne Zweig und `#target` / `#arch` ohne `(` direkt dahinter:
    - A: Beides sind Fehler. **(Empfehlung)**
    - B: `#target()` ersetzt durch null Tokens; ohne `(` ist ein Fehler.
  - (b) Abschließendes Komma nach dem letzten Zweig (`#target(win: 1, unix: 2,)`):
    - A: Fehler. **(Empfehlung; wie bei Argumentlisten in Spec 5.2)**
    - B: Erlaubt; das letzte Komma wird überlesen.
  - (c) Ein einzelnes `,`, `)`, `#<`, `>#` direkt nach `:` (`#target(win: ,)`), sowie `,`, `)` oder verschachteltes
    `#<`/`>#` innerhalb von `#< … >#` (z. B. `#target(win: #<f(a, b)>#, aarch64: 1)` oder `#target(win: #<1, >#,
    aarch64: 2)`):
    - A: Als Einzel-Token direkt nach `:` sind `,`, `)`, `#<` und `>#` Fehler; innerhalb von `#< … >#` sind `,` und `)`
      erlaubt (auch ein `,` direkt vor `>#`), während verschachteltes `#<` und `>#` Fehler sind. **(Empfehlung)**
    - B: Wie A, aber innerhalb von `#< … >#` gilt für `(`/`#target`/`#arch` und `#<`/`>#` nur ausgewogene Klammerung;
      ein `,` direkt vor `>#` bleibt ein Fehler.
- Teil 5 – `>` direkt vor `#target` oder `#arch` ohne Leerraum (`x>#arch(x86_64: 1, aarch64: 2)`) und Erkennung von
  `#<` / `>#`:
  - A: `#<` und `>#` sind überall Token-Arten nach Spec 2 (*Longest match*), daher wird `x>#arch(…)` zu `x`, `>#`,
    `arch` (Fehler), und `#<`/`>#` außerhalb von `#target(…)`/`#arch(…)` meldet der Präprozessor als Fehler.
    **(Empfehlung; keine Ausnahme von *Longest match*)**
  - B: `#<` und `>#` werden nur innerhalb von `#target(…)`/`#arch(…)` gebildet; `x>#arch(…)` ist `x`, `>`, `#arch`, …,
    und ein `#<` außerhalb meldet bereits der Lexer als `#`-Fehler (Spec 2.10).
- Teil 6 – Zeile der Diagnose (Spec 20.1), falls Inline-Direktiven mehrzeilig sein dürfen (Teil 1 A oder B):
  - A: Immer auf der Zeile des öffnenden `#target` oder `#arch`. **(Empfehlung; wie bei `#switch-start` in Spec 20.1)**
  - B: Jeweils auf der Zeile des fehlerhaften Schlüssels bzw. Tokens (`windoze:`, zweites `win:`, zweites `default:`).
