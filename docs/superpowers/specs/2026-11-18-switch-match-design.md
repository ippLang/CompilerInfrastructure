# `switch`, `match`, `yield` und weitere Sprachmittel in i++ – Entwurf

Stand: 18.11.2026 · Branch: `ipp-m0-a` · Nachtrag Strang A (vor M0.13)

> **Art dieses Dokuments:** Arbeitsdokument. Es legt **kein Sprachverhalten** fest; das tut allein
> `src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md` (im Folgenden *die Spec*). Es fasst das
> Gespräch mit dem Besitzer vom 18.11.2026 zusammen und ist der Auftrag für einen Nachtrag auf Strang A, nach dem
> die Spec, das Fragen-Dokument `2026-10-28-open-questions.md`, der Arbeitsplan und die Tests ergänzt werden. Der
> Wortlaut jeder Antwort steht im Ledger (`progress.md`, Zeilen vom 18.11.2026).
>
> **Kennzeichnung:** In Abschnitt 5 steht bei jedem Punkt, woher er kommt:
> - **Besitzer:** vom Besitzer gewählt oder selbst formuliert;
> - **Vorschlag:** vom Bauenden im Gespräch gezeigt, vom Besitzer nicht widersprochen. Mit der Freigabe dieses
>   Dokuments gilt er als Antwort des Besitzers;
> - **Folgerung:** Folgerung des Bauenden aus einer Antwort oder der Spec; mit der Freigabe bestätigt;
> - **Festlegung:** vom Bauenden nach dem Gespräch festgelegt (Rückfragen des Builder-Checks), dem Besitzer mit dem
>   Entwurf zur Prüfung vorgelegt; mit der Freigabe gilt sie als Antwort des Besitzers;
> - **Folgerung nach der Freigabe:** vom Bauenden nach der Freigabe ergänzt (Prüfung nach CLAUDE.md 2.2). Sie
>   schreibt nur aus, was aus einem anderen markierten Punkt oder der Spec folgt, und gilt **nicht** als Antwort des
>   Besitzers; wo mehr nötig wäre, steht "Offen";
> - **Offen:** wird ein neuer Fragenteil (Nummer ab F137) mit neutralen Optionen und Empfehlung, ohne Antwort, und
>   in der Spec ein Satz *is not fixed yet*.
>
> **Freigabe:** erteilt am 18.11.2026, ohne erneutes Lesen des Dokuments. Wortlaut: "ich werde jetzt jetzt nicht
> nochmal das durchlesen, was du gemacht hast. Da wir hier das ganze mit frage anwort gemacht haben mit Beispielen,
> winke ich das ausnahmsweise mal durch." Damit gelten alle Punkte in Abschnitt 5, die als "Vorschlag", "Folgerung"
> oder "Festlegung" markiert sind, als Antworten des Besitzers vom 18.11.2026. Die Festlegungen wurden ihm vor der
> Freigabe im Gespräch als Liste gezeigt.
>
> **Verweise:** *Entwurf <n>* meint einen Abschnitt des Projekt-Entwurfs
> `docs/superpowers/specs/2026-10-28-ipp-reference-compiler-design.md`, nicht einen Abschnitt dieses Dokuments.

## 1. Warum

Der Besitzer will die Auswahl-Anweisungen aus Java in i++ haben. Wortlaut: "ich will es wie in Java(also wie der
neue und alte switch) machen und zusätzlich den Java switch selbst übernehmen sowie das yield schlüsselwort." Dazu
kommt `match`, eine Auswahl über Bedingungen: "Für jeden case gibt man einen Ausdruck ein, der auch eine Funktion
sein kann. Der Block des ersten ausdrucks der true ergibt wird ausgeführt." Im selben Gespräch hat er vier weitere
Sprachmittel aus einer Vorschlagsliste gewählt: `instanceof` mit Bindung, `synchronized`-Methoden, Default-Methoden
in Interfaces und for-each. Einen weiteren Grund hat der Besitzer nicht genannt.

## 2. Ziele, Nicht-Ziele, Anti-Ziele

**Ziele:** die acht Sprachmittel aus Abschnitt 5 in Spec, Fragen-Dokument, Arbeitsplan und Tests, vor M0.13, so
dass der Lexer in M1 die neuen Schlüsselwörter von Anfang an kennt.

**Nicht-Ziele** (bewusst nicht in diesem Nachtrag):
- `enum`. Besitzer: "enum will ich als ausnahme nach fertigstellung beider stränge erst dann anfangen."
- `sealed` (vom Besitzer nicht gewählt). Ohne `sealed` und `enum` kann der Compiler nie prüfen, dass alle Typen
  oder Werte abgedeckt sind; deshalb ist `default` an manchen Stellen Pflicht (5.1).
- Record-Muster aus Java 21 (i++ hat keine Records).
- for-each über eigene Klassen (etwa Listen); das braucht die Standardbibliothek (M5).
- Der Leitfaden. Er wird nur auf Anfrage des Besitzers geändert; Abweichungen kommen in CLAUDE.md 5.3.

**Anti-Ziele** (das Ergebnis wäre falsch, auch wenn es sonst funktioniert):
- Ein Satz "wie in Java" oder "wie in Java 21" in der Spec statt einer ausgeschriebenen Regel (Entwurf 3.2).
- Eine Änderung an Spec 12, 15, 16, 17, 18 oder 20 (Strang B bzw. gesperrt).
- Eine Entscheidung über eine heute offene Frage, die dieser Nachtrag nur berührt: Spec 8.8 (*Paths*), Spec 10.7
  (`null instanceof T`), F98 (Ausdrücke als Anweisung), F122 (Überschreiben und Interfaces).

## 3. Rahmen

- Arbeit auf Strang A (`ipp-m0-a`), ein Nachtrag wie damals `defer` (F102): eine neue Aufgabenzeile im
  Arbeitsplan, Implementer, Prüfer, Korrekturrunden, ein eigener Pull Request.
- Die Antworten des Besitzers kommen als neue Fragen mit Antwortzeile ins Fragen-Dokument, Nummern ab F137
  (Bereich von Strang A). Ablauf, vom Bauenden festgelegt: eine neue Gruppe **V – Neue Sprachmittel des
  Besitzers (Nachtrag 18.11.2026)** am Ende des Dokuments (die Gruppen T und U gehören Strang B).
- Geänderte Spec-Abschnitte außerhalb der Spalte von Strang A (Spec 0, 2, 4, 6, 7, 8) nennt der Pull Request.

## 4. Wege (Approaches)

Gezeigt am 18.11.2026; der Besitzer hat Weg 1 gewählt ("Weg 1").

1. **Nachtrag auf Strang A jetzt, vor M0.13.** Strang A hat keine offene Aufgabe; Strang B merkt nur neue
   reservierte Wörter. Nachteil: M0.13 beginnt später.
2. **Als Teil von M0.13.** Verworfen: M0.13 ist Abschlussprüfung, ein großes Sprachmittel macht sie unübersichtlich.
3. **Nach M0, als Änderungsauftrag wie Entwurf 4.** Verworfen: Lexer-Tests (M1) und Anweisungs-Tests (M4) müssten
   später nachgezogen werden.

## 5. Regeln

Platzhalter in Beispielen: `k`, `s`, `a`, `x`, `n`, `L1`, `L2`, `f1`, `f2` und die Namen von Klassen, Methoden und
Funktionen sind Platzhalter, soweit nicht anders gesagt.

### 5.1 `switch`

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

- **Besitzer:** zwei Formen wie in Java: die alte mit `case …:` und Durchfallen bis `break`, die neue mit
  `case … ->` ohne Durchfallen. Beides als Anweisung und als Ausdruck.
- **Besitzer:** In der alten Form ist jede Gruppe von `case …:` bis zum nächsten `case` bzw. `default` ein eigener
  Block. Im Beispiel gilt `n` nur in `case 1`; beim Durchfallen endet dieser Block, sein `defer` läuft, dann beginnt
  der Block von `case 2`.
- **Vorschlag:** In einem `switch` stehen nur `:`-Fälle oder nur `->`-Fälle; Mischen ist ein Fehler.
- **Folgerung nach der Freigabe:** Spec 14.2 sagt heute "Before a function, a method … [`synchronized`] is an
  error" (der Satz gilt für `synchronized` und `volatile`; Gegenbeispiel `synchronized fn f() { }`, eine Funktion
  auf oberster Ebene). Nach 5.6 ist nur `synchronized` vor einer Methode erlaubt. `volatile` vor einer Methode und
  beide Wörter vor einer Funktion bleiben Fehler; das Gegenbeispiel bleibt, ein Gegenbeispiel `volatile fn` in einer
  Klasse und ein Beispiel mit einer `synchronized`-Methode kommen dazu. Spec 6.3 sagt "Section 6 has no `switch`
  statement"; der Satz wird nach 5.1 geändert.
- **Folgerung nach der Freigabe:** Die Regel in Spec 6 "`break;` ends the innermost `while` or `for` loop … A
  `break;` … that no loop encloses is an error" wird geändert: `break;` beendet die innerste Schleife, `switch`- oder
  `match`-Anweisung, die es umgibt; ein `break;`, das keine davon umgibt, ist ein Fehler (Vorschlag oben,
  freigegeben).
- **Offen:** ob `when` ein Schlüsselwort wird (wie alle bisherigen Wörter mit fester Stelle in der Syntax, Spec 2.3)
  oder nur hinter einem Typmuster eine Bedeutung hat. Empfehlung: Schlüsselwort.
- **Offen:** ob der Wert hinter `switch`, eine `match`-Bedingung und ein `when` als *condition* im Sinne von Spec 8.8
  gelten (mit *fixed value* bzw. *may restrict paths*).
- **Vorschlag:** Der Wert hinter `switch` hat einen Ganzzahltyp, `chr`, `str` oder den Typ einer Klasse bzw. eines
  Interfaces (für Typmuster, 5.4). `bool`, `f32` und `f64` sind Fehler.
- **Vorschlag:** Die Werte hinter `case` sind zur Übersetzungszeit fest (Literale und globale Konstanten, Begriff
  *fixed at compile time* aus Spec 8.4). Mehrere Werte stehen durch `,` getrennt. Derselbe Wert zweimal ist ein
  Fehler. `str` wird nach dem Inhalt verglichen (fest; Spec 8.5 kennt heute nur `==` nach Adresse).
- **Vorschlag:** `default` ist optional. Pflicht ist es bei einem `switch`-Ausdruck und bei jedem `switch` mit
  Typmustern; fehlt es dort, ist das ein Fehler.
- **Vorschlag:** Ein Fall, der nie erreicht werden kann, ist ein Fehler (z.B. `case Shape x` vor `case Circle c`,
  wenn `Circle` eine Unterklasse von `Shape` ist).
- **Vorschlag:** `break` beendet den `switch` in beiden Formen. In einem `switch`-Ausdruck sind `break`, `continue`
  und `return`, die aus dem Ausdruck herausführen, Fehler.
- **Folgerung:** `continue` in einer `switch`-Anweisung innerhalb einer Schleife bezieht sich auf die Schleife.
- **Festlegung:** Ein Fall ist nur dann nie erreichbar und ein Fehler, wenn (a) derselbe Wert schon in einem
  früheren Fall steht oder (b) ein früherer Fall dasselbe oder ein allgemeineres Typmuster **ohne** `when` hat. Ein
  `when` und eine `match`-Bedingung sind nie ein Grund für "nie erreichbar", auch wenn ihr Wert schon beim
  Übersetzen feststeht (z.B. `case true ->`).
- **Offen:**
  - Ein Wert hinter `case`, der nicht in den Typ des Werts hinter `switch` passt (z.B. `case 300` bei einem `u8`):
    Fehler oder nie erreichbarer Fall.
  - Ob `default` an jeder Stelle stehen darf oder nur am Ende.
  - Der Typ eines `switch`-Ausdrucks, wenn die Fälle verschiedene Typen liefern (z.B. die Regeln von Spec 4.4 für
    alle Fälle).
  - Was "nach dem Inhalt" bei `str` genau heißt (z.B. gleiche Länge und gleiche UTF-16-Einheiten, oder mehr).
  - Schreibweise: `->` ist auch der Operator für den Zugriff über einen Zeiger (`case p->ok -> f();`), und `:` steht
    auch im Bedingungsoperator (`case c ? a : b:`); wie solche Fälle gelesen werden oder ob sie Fehler sind.
  - `goto` und Fälle: Spec 6.1 verbietet heute nur, eine Deklaration zu überspringen und in einen `with`- oder
    `synchronized`-Block zu springen. Offen ist, ob ein `goto` in einen Fall hinein, von einem Fall in einen
    anderen desselben `switch` bzw. `match` und aus einem `switch`- oder `match`-Ausdruck heraus erlaubt ist.
  - Ob ein gelabeltes `break L;` (Spec 6.2, Label heute nur vor einer Schleife) einen `switch` beenden darf.
  - Ob eine `match`-Bedingung oder ein `when`, dessen Wert schon beim Übersetzen feststeht, eine Warnung gibt.

### 5.2 `match`

```
match {
  case isEmpty(queue)  -> wait();
  case count > LIMIT   -> flush();
  default              -> push(item);
}
```

- **Besitzer:** Hinter jedem `case` steht ein Ausdruck; der Block des ersten, der `true` ergibt, wird ausgeführt.
- **Besitzer:** Der Ausdruck hat immer den Typ `bool`, wie die Bedingung von `if`. Ein Funktionswert wird nicht
  von `match` aufgerufen: `case check ->` mit `@fn bool () check` ist ein Fehler, man schreibt `case check() ->`.
- **Besitzer:** dieselben zwei Formen wie bei `switch` ("wie in Java (also wie der neue und alte switch)").
- **Vorschlag:** Die Bedingungen werden von oben nach unten ausgewertet; nach der ersten, die `true` ergibt, wird
  keine weitere ausgewertet.
- **Vorschlag:** In der alten Form fällt die Ausführung nach dem gewählten Fall in die folgenden Blöcke durch, bis
  `break`; deren Bedingungen werden dabei nicht ausgewertet. Jede Gruppe ist ein eigener Block wie bei `switch`
  (Folgerung aus der Antwort zu 5.1).
- **Vorschlag:** `default` läuft, wenn kein Fall `true` ergibt; optional bei einer Anweisung, Pflicht bei einem
  `match`-Ausdruck.
- **Vorschlag:** `match` gibt es auch als Ausdruck mit `yield` (5.3).
- **Vorschlag:** kein `when` und keine Typmuster in `match`.
- **Vorschlag (Schreibweise):** `match` steht ohne Klammer und ohne Wert direkt vor `{`.
- **Folgerung nach der Freigabe** (aus "dieselben zwei Formen wie bei `switch`"): Mischverbot, `break` sowie
  `break`, `continue` und `return` in einem Ausdruck gelten für `match` wie in 5.1 für `switch`.

### 5.3 `yield`

- **Besitzer:** neues Schlüsselwort `yield`.
- **Vorschlag:** `yield x;` steht nur in einem `switch`- oder `match`-Ausdruck und liefert dessen Wert. In der
  alten Form muss jeder Weg durch einen Fall mit `yield` enden; ein Durchfallen bis zum Ende ist ein Fehler.
- **Folgerung nach der Freigabe:** In der alten Form darf ein Fall in einen späteren durchfallen; jeder Weg vom
  Beginn eines Falls muss vor dem Ende des Ausdrucks ein `yield` erreichen. In der neuen Form hat ein Fall mit Block
  kein Durchfallen; jeder Weg durch den Block muss mit `yield` enden. "Weg" meint die Wege von Spec 8.8.
- **Offen:** wo Spec 8.8 *not fixed yet* sagt (z.B. bei Bedingungen, die Wege einschränken können), ist auch diese
  Regel nicht festgelegt.
- **Folgerung:** `yield` bezieht sich auf den innersten `switch`- bzw. `match`-Ausdruck, der es umgibt.
- **Offen:** ob ein `yield` im Rumpf eines Lambdas, das selbst in einem `switch`- oder `match`-Ausdruck steht, sich
  auf diesen Ausdruck bezieht oder ein Fehler ist. Empfehlung: ein Fehler (wie ein `return` in einem Lambda nur das
  Lambda beendet, Spec 6.3).
- **Offen:** ob ausstehende `defer`-Anweisungen (Spec 6.3) beim Verlassen eines Blocks mit `yield` laufen wie bei
  `return`, und ob `yield` in einer `defer`-Anweisung ein Fehler ist (Spec 6.3 zählt die Wege aus einem Block heute
  abschließend auf). Empfehlung: wie `return`. Beim Durchfallen ist es entschieden (5.1: der Block endet, sein
  `defer` läuft) und kommt als Regel nach Spec 6.3.
- **Folgerung:** Alle Schlüsselwörter von i++ sind reserviert (Spec 2.3); `yield` ist es also auch (in Java ist
  `yield` nur eingeschränkt reserviert).

### 5.4 Typmuster in `switch`

```
switch (s) {
  case null                          -> none();
  case Circle c when c.radius > 1.0 -> big(c);
  case Circle c                      -> small(c);
  case Square q                      -> square(q.side);
  default                            -> other();
}
```

- **Besitzer:** "switch soll Typmuster bekommen wie in Java 21".
- **Besitzer:** `case null` ist erlaubt, auch als `case null, default ->`. Ist der Wert hinter `switch` `null` und
  gibt es kein `case null`, ist das ein **Laufzeitfehler** (neuer Fall in Spec 0.2, Exit-Code 70).
- **Folgerung:** Das gilt für jeden `switch`, dessen Wert `null` sein kann, also auch für einen `switch` über `str`
  (Spec 8.5).
- **Vorschlag:** `case T v` passt, wenn `s instanceof T` gilt; `v` ist dann eine neue Variable vom Typ `T`, die auf
  dasselbe Objekt zeigt, und gilt nur in diesem Fall. Sie braucht keine Wegeprüfung wie der Downcast in Spec 10.7.
- **Vorschlag:** `when` mit einer `bool`-Bedingung steht nur hinter einem Typmuster.
- **Vorschlag:** Durchfallen in der alten Form in einen Fall mit Typmuster ist ein Fehler (die Variable hätte keinen
  Wert).
- **Festlegung (Formen):** `case Circle ->` ohne Variable ist erlaubt (es gibt dann keine Variable). Ein Fall mit
  mehreren Typmustern (`case Circle c, Square q`) und `case null, Circle c` sind Fehler; erlaubt ist nur
  `case null, default`. Ein Typmuster darf in beiden Formen stehen.

### 5.5 `instanceof` mit Bindung

```
if (s instanceof Circle c) { use(c.radius); }
if (s instanceof Circle c && c.radius > 1.0) { big(c); }
if (!(s instanceof Circle c)) { return; }
use(c.radius);
```

- **Besitzer:** `c` ist überall sichtbar, wo der Test nach den Wegen von Spec 8.8 sicher `true` war, also auch nach
  `if (!(s instanceof Circle c)) { return; }`.
- **Vorschlag:** `c` ist eine neue lokale Variable vom Typ `Circle`, die auf dasselbe Objekt zeigt wie `s`. Ist
  dort schon eine Variable `c` sichtbar, ist das ein Fehler.
- **Festlegung:** Wo der Test nicht sicher `true` war, ist `c` nicht sichtbar; dort darf also ein anderes `c`
  deklariert werden, auch durch ein zweites `if (… instanceof Circle c)`. `c` darf wie jede lokale Variable einen
  neuen Wert bekommen.
- **Offen:** Wo Spec 8.8 heute *not fixed yet* sagt, ist auch die Sichtbarkeit von `c` nicht festgelegt. Dazu
  gehört, ob Spec 8.8 in Rümpfen von Methoden und Lambdas gilt.
- **Folgerung:** Was `null instanceof T` ergibt, ist in Spec 10.7 offen; die Bindung erbt diese Frage.

### 5.6 `synchronized`-Methoden und `threadlocker`

```
class Account {
  threadlocker money;              // eine benannte Sperre, kein Wert
  i64 balance = 0;
  i64 limit = 100;

  synchronized fn void deposit(i64 n) { balance += n; }
  synchronized<money> fn void withdraw(i64 n) { balance -= n; }
  synchronized<balance, limit> fn void reset() { balance = 0; limit = 100; }
  synchronized<this> fn void audit() { … }
  synchronized<this+> fn void auditAll() { … }
}
```

- **Besitzer:** Ein einfaches `synchronized fn` sperrt "nur diese Methode", und zwar je Objekt: `a.deposit(5)` und
  `b.deposit(7)` auf zwei Konten laufen gleichzeitig, zwei Aufrufe auf demselben Konto warten aufeinander.
- **Besitzer** (Rückfrage, Antwort "je methode"): Jede `synchronized`-Methode hat ihre eigene Sperre;
  `a.deposit` und `a.withdraw` auf demselben Objekt schließen einander nicht aus. Ändern beide dasselbe Feld, ist das
  ohne weitere Sperre ein Data Race (Spec 14.4); dafür gibt es `synchronized<balance>` oder einen `threadlocker`.
  Die Spec bekommt dazu eine Klarstellung mit genau diesem Beispiel.
- **Folgerung:** Bei einer `static`-Methode gibt es eine Sperre je Methode für die Klasse.
- **Besitzer:** neues Schlüsselwort `threadlocker`: `threadlocker L1, L2;` deklariert benannte Sperren. Wortlaut:
  "sind keine Objekte in dem Sinne das man auf sie zugreifen kann. Sie existieren nur Um den compiler mitzuteilen,
  wie man Locken will."
- **Besitzer:** Wer mehr sperren will, schreibt eine Liste in `< >` (es bleibt bei `< >`):
  - `synchronized<L1, L2> fn …` sperrt die benannten Sperren;
  - `synchronized<f1, f2> fn …` sperrt die Felder (wie `synchronized (f1, f2)` in Spec 14.3);
  - `synchronized<this> fn …` sperrt alle Felder dieses Objekts aus der Klasse der Methode, so als stünde
    `synchronized (f1, f2, …)` mit allen diesen Feldern um den Rumpf;
  - `synchronized<this+> fn …` sperrt zusätzlich die geerbten Felder der Oberklassen.
- **Festlegung:** Eine Methode mit Liste sperrt genau, was in der Liste steht (ob die eigene Methoden-Sperre
  dazukommt, ändert nichts am Verhalten, weil zwei Aufrufe derselben Methode schon wegen der Liste aufeinander
  warten).
- **Offen:** ob sich zwei Aufrufe ausschließen, wenn die Liste nichts sperrt, z.B. `synchronized<this>` in einer
  Klasse ohne Instanzfelder außer `const`-Feldern.
- **Festlegung:** `<this>` umfasst die Instanzfelder der Klasse der Methode außer `const`-Feldern; `static`-Felder
  und `threadlocker` gehören nicht dazu. `<this>` und `<this+>` in einer `static`-Methode sind Fehler.
- **Festlegung:** Alle Sperren eines Aufrufs (Methoden-Sperre, `threadlocker`, Felder) werden in einer festen
  Reihenfolge genommen, die für das ganze Programm gleich ist; Spec 14.3 wird dafür von "die Variablen eines Blocks"
  auf alle Sperren erweitert.
- **Vorschlag:** `threadlocker` vorerst nur als Mitglied einer Klasse: ohne `static` eine Sperre je Objekt, mit
  `static` eine je Klasse. Auf oberster Ebene nicht (das berührte Spec 5.1 und 12 von Strang B).
- **Vorschlag:** Eine benannte Sperre kann auch ein Block sperren: `synchronized (money) { … }`. Sonst darf ihr Name
  nirgends stehen.
- **Vorschlag:** Die Liste darf Sperren, Felder, `this` und `this+` mischen. Alle Sperren einer Methode werden auf
  jedem Weg aus der Methode freigegeben; eine Sperre, die der Thread schon hält, kann er erneut nehmen (Folgerung
  aus Spec 14.3).
- **Offen:**
  - Ob eine überschreibende Methode `synchronized` erbt oder es selbst schreiben muss.
  - Ob ein Aufruf über einen Zeiger `&(K.m)` (Spec 13.3) die Sperren ebenfalls nimmt (Empfehlung: ja).
  - Stellung von `synchronized<…>` unter den Modifikatoren (Spec 10.8).

### 5.7 for-each

```
i32[] values = {1, 2, 3};
for (i32 x : values) { x = 0; }      // x ist eine Kopie, values bleibt {1, 2, 3}
for (&i32 x : values) { x = 0; }     // x steht für das Element, values wird {0, 0, 0}
```

- **Besitzer:** beide Formen. Bei `&` steht `x` für das Element wie ein Referenzparameter (Spec 13.1). Bei einem
  *constant owned array* (Spec 8.1) und bei `str` ist die `&`-Form ein Fehler, weil man dort keine Elemente
  schreiben darf (Spec 8.4).
- **Vorschlag:** for-each über einen `str` liefert `chr`.
- **Folgerung:** Die Länge kommt zur Laufzeit aus `a.length` (Spec 8.4); for-each geht deshalb auch bei `T[]`.
- **Vorschlag:** Der Ausdruck hinter `:` wird einmal ausgewertet; eine Zuweisung an die Array-Variable in der
  Schleife ändert nicht, worüber die Schleife läuft. `break`, `continue` und Labels (Spec 6.2) gelten wie bei `for`.
- **Offen:** ob der Typ vor dem Namen genau der Elementtyp sein muss oder ein Typ, in den er ohne Cast umgewandelt
  wird (Spec 4.1), bei der Kopie-Form.

### 5.8 Default-Methoden in Interfaces

```
interface Box   { default fn i32 size() { return 1; } }
interface Crate { default fn i32 size() { return 2; } }
class Parcel implements Box, Crate {
  override fn i32 size() { return super<Box>.size() + 1; }
}
```

- **Besitzer:** Bringen zwei Interfaces einer Klasse dieselbe Default-Methode mit, ist das ein Fehler, außer die
  Klasse schreibt die Methode selbst (mit `override`); darin darf sie eine der beiden mit `super<I>.m()` aufrufen.
- **Vorschlag:** Schreibweise `default fn …` im Interface. Eine Klasse darf die Methode weglassen; schreibt sie sie,
  steht `override` davor wie heute (Spec 10.5). Eine Methode, die die Klasse selbst schreibt, geht vor eine
  Default-Methode.
- **Vorschlag:** Der Rumpf einer Default-Methode kann andere Methoden des Interfaces über `this` aufrufen; Felder
  hat ein Interface nicht.
- **Vorschlag:** `super<I>.m()` nur für ein Interface, das die Klasse selbst hinter `implements` nennt.
- **Offen:** alles, was an F122 hängt, bleibt offen; das Fragen-Dokument bekommt dort nur einen Verweis:
  - Teil 3: Interface erweitert Interface, also auch Default-Methoden über mehrere Stufen;
  - Teil 4: zwei Interfaces mit Methode gleichen Namens **ohne** Rumpf, und der Mischfall, dass das eine Interface
    eine Default-Methode und das andere dieselbe Methode ohne Rumpf hat;
  - Teil 6: ob eine geerbte Methode einer Oberklasse, die das Interface nicht hat, vor die Default-Methode geht.

## 6. Berührte Spec-Abschnitte und Strang B

| Spec | Änderung | Spalte |
|---|---|---|
| 0.2 | neuer Fall *runtime error* (`switch` auf `null`); Begriffe *case*, *type pattern* | außerhalb |
| 2.3 | neue Schlüsselwörter `switch`, `case`, `default`, `yield`, `match`, `threadlocker`; `when` offen (5.1) | außerhalb |
| 6.3 | Satz "Section 6 has no `switch` statement"; die Wege aus einem Block (*Several blocks*, *Leaving a deferred statement*) um das Durchfallen (5.1) und um `yield` (offen, 5.3) | außerhalb |
| 4 | Typ eines `switch`- bzw. `match`-Ausdrucks | außerhalb |
| 6 | neue Abschnitte zu `switch`, `match`, for-each; Regel zu `break`: Ziel auch `switch`/`match` | außerhalb |
| 7 | `switch`- und `match`-Ausdruck | außerhalb |
| 8.8 | Wege durch Fälle, Durchfallen, Bindung von `instanceof` | außerhalb |
| 10.5, 10.7, 10.8 | Default-Methoden, Typmuster und Bindung, Modifikatoren | Strang A |
| 14.2 | `synchronized` vor einer Methode erlaubt; `volatile` vor einer Methode und beide vor einer Funktion bleiben Fehler | Strang A |
| 14.3, neu 14.x | `synchronized`-Methoden, `threadlocker` | Strang A |

**Strang B** ändert nichts davon. Er muss nur wissen:
- Die neuen Wörter `switch`, `case`, `default`, `yield`, `match` und `threadlocker` (und `when`, falls es ein
  Schlüsselwort wird, 5.1) sind reserviert; Tests und Module von Strang B dürfen sie nicht als Namen benutzen (heute
  benutzt keine `.ipp`-Datei sie als Namen; sie stehen nur in Kommentaren und in Direktiven wie `#case`).
- Spec 20 (Folgefehler-Regel: überspringen bis einschließlich `;` oder bis vor `}`) muss auch nach einem Fehler in
  einem Fall greifen; mit `case …:`- und `case … ->`-Fällen geht das ohne Sonderfall.
- `#case` und `#default` des Präprozessors (Spec 2.10, 16.3) sind eigene Tokens und kollidieren nicht mit `case`
  und `default`.

## 7. Etappen der Tests

| Sprachmittel | Etappe |
|---|---|
| `switch` mit Werten, `match`, `yield` | M4 (Kontrollfluss) |
| for-each | M5 (Arrays) |
| Typmuster, `instanceof` mit Bindung, Default-Methoden | M6 (Klassen) |
| `synchronized`-Methoden, `threadlocker` | M11 (Threads) |
| Laufzeitfehler bei `switch` auf `null` (`run/`-Test, Exit-Code 70) | M6 |

## 8. Was der Bauende tut

1. Neue Aufgabenzeile im Arbeitsplan (Teil 3) für den Nachtrag, mit Verweis auf dieses Dokument.
2. Fragen-Dokument: Gruppe V (Vorschlag, 3.), je Sprachmittel eine Frage ab F137 mit den gezeigten Optionen, der
   Antwortzeile des Besitzers vom 18.11.2026 und den Punkten "Vorschlag" und "Folgerung" aus Abschnitt 5; dazu je
   Punkt "Offen" ein Teil ohne Antwort.
3. Spec nach Abschnitt 6, jede Regel ausgeschrieben mit Beispiel und Gegenbeispiel, *not fixed yet* für jeden
   offenen Punkt; Zeilen in Arbeitsplan Teil 2.1 und 2.4.
4. Tests nach Abschnitt 7; kein Test erwartet etwas für einen offenen Punkt.
5. `IppTokenKind` und die Lexer-Tests (Etappe M1) um die neuen Schlüsselwörter.
6. Leitfaden: nur Abweichungen in CLAUDE.md 5.3 auflisten.

Dem Bauenden überlassen ist nur, was Entwurf 8 (Projekt-Entwurf) erlaubt; jede weitere Lücke wird ein Fragenteil.
