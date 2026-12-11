# Nachtrag N3: 16 Sprachmittel (Syntaxzucker) in i++ – Entwurf

Stand: 09.12.2026 (Entwurf vom 19.11.2026, fünfte Korrektur) · Branch: `ipp-m0-a` · Nachtrag N3 auf Strang A (vor M0.13)

> **Art dieses Dokuments:** Arbeitsdokument. Es legt **kein Sprachverhalten** fest; das tut allein
> `src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md` (im Folgenden *die Spec*). Es fasst die Wahl
> des Besitzers vom 18.11.2026 (16 Sprachmittel aus sechs Runden mit Vorschlägen), seine Antworten vom 19.11.2026 auf
> zwölf Fragen, drei Nachfragen (14 bis 16), die 26 offenen Punkte O1 bis O26 und die daraus entstandenen Punkte P1 bis
> P3 und seine Antworten vom 09.12.2026 auf die Punkte L1 bis L5, M1, M2, Q1 und Q2, auf die Fragen N-1 und N-2
> (Abschnitt 3) und auf Review-Frage 6 zu PR #14 (5.17) zusammen. Es ist der Auftrag für den Nachtrag N3 auf Strang A,
> nach dem die Spec, das Fragen-Dokument `2026-10-28-open-questions.md`, der Arbeitsplan und die Tests ergänzt werden.
> Der Wortlaut jeder Antwort steht im Ledger (`progress.md`, Zeilen vom 18.11.2026, 19.11.2026 und 09.12.2026).
>
> **Kennzeichnung:** In Abschnitt 5 steht bei jedem Punkt, woher er kommt:
> - **Besitzer:** vom Besitzer gewählt oder selbst formuliert. Bei einer Wahl unter gezeigten Optionen gilt die
>   gewählte Option in der gezeigten Form, nicht mehr;
> - **Vorschlag:** vom Bauenden im Gespräch gezeigt, vom Besitzer nicht widersprochen. Mit der Freigabe dieses
>   Dokuments gilt er als Antwort des Besitzers. In diesem Entwurf steht keiner mehr (die Vorschläge vom 19.11.2026 zu
>   Spec 0.1 und 0.3 sind als Vorschläge entfallen; ob N3 Spec 0.1 und 0.3 ergänzt, regeln die Antworten auf Q1 und
>   M1, 5.17);
> - **Folgerung:** Folgerung des Bauenden aus einer Antwort oder der Spec, mit Quelle; mit der Freigabe bestätigt;
> - **Festlegung:** vom Bauenden nach dem Gespräch festgelegt, dem Besitzer mit dem Entwurf zur Prüfung vorgelegt
>   (Liste in 5.19); mit der Freigabe gilt sie als Antwort des Besitzers;
> - **Offen:** wird ein Fragenteil mit neutralen Optionen und Empfehlung, ohne Antwort, und in der Spec ein Satz *is not
>   fixed yet*. Der Fragenteil ist ein Teil einer neuen Frage (Nummer ab F143) oder, wo der Punkt es sagt, ein neuer
>   oder ergänzter Teil einer bestehenden Frage. In diesem Entwurf steht kein Punkt mehr so: die Punkte `P1` bis `P3`,
>   `L1` bis `L4`, `M1`, `M2`, `Q1` und `Q2` waren offen und sind beantwortet (unten).
>
> **Antworten auf O1 bis O26, P1 bis P3, L1 bis L4, M1, M2, Q1 und Q2:** Der zweite Entwurf hatte 26 offene Punkte mit
> den Kennungen `O1` bis `O26`. Der Besitzer hat sie am 19.11.2026 alle vor der Freigabe beantwortet. Die Punkte `P1`
> bis `P3` sind aus diesen Antworten entstanden und ebenfalls am 19.11.2026 vor der Freigabe beantwortet. Die Punkte
> `L1` bis `L4` sind bei der Prüfung des dritten Entwurfs entstanden (`L1` bis `L3` aus Lücken, die ein frischer Leser
> gefunden hat, `L4` aus dem früheren Hinweis an Strang B zu einem Modul als erstem Teil in `nameof`), die Punkte `M1`
> und `M2` bei der vierten Korrektur, die Punkte `Q1` und `Q2` bei der Prüfung der vierten Korrektur durch einen
> frischen Leser; der Besitzer hat sie alle am 09.12.2026 vor der Freigabe beantwortet. Jeder steht jetzt in Abschnitt 5
> als **Besitzer (O<n>, 19.11.2026)**, **Besitzer (P<n>, 19.11.2026)**, **Besitzer (L<n>, 09.12.2026)**,
> **Besitzer (M<n>, 09.12.2026)** bzw. **Besitzer (Q<n>, 09.12.2026)** mit der Antwort, ihrem Wortlaut und den
> gezeigten Optionen; die Kennung nennt nur die Herkunft. Der Anhang listet alle Antworten. Offene Punkte hat dieser
> Entwurf keine.
>
> **Freigabe:** erteilt am 11.12.2026 (Besitzer, wörtlich "Freigegeben"). Umsetzung nach Freigabe pausiert bis zum
> Gerätewechsel (Besitzer 09.12.2026). Grundlage ist
> die Antwort auf L5, die nur den Ablauf betrifft, kein Sprachverhalten (gezeigt: A nur den Entwurf klären, freigeben
> und committen, die Umsetzung von N3 und N4 pausieren / B N3 hier umsetzen / C N3 und N4 hier umsetzen; Antwort "A",
> Abschnitt 4).
>
> **Verweise:** *Entwurf <n>* meint einen Abschnitt des Projekt-Entwurfs
> `docs/superpowers/specs/2026-10-28-ipp-reference-compiler-design.md`, nicht einen Abschnitt dieses Dokuments.
> *Entwurf switch-match <n>* meint `docs/superpowers/specs/2026-11-18-switch-match-design.md`.

## 1. Warum

Am 18.11.2026 wurden dem Besitzer in sechs Runden Ideen für Syntaxzucker gezeigt, jede mit einem Beispiel. Er hat
16 davon gewählt. Wortlaut je Runde:

| Runde | Gezeigte Ideen | Wortlaut des Besitzers | Gewählt |
|---|---|---|---|
| 1 | 1–4 | "1, 2 und 3." und in der nächsten Zeile "Klingen gut. Sammle mehr ideen." | 1, 2, 3 |
| 2 | 5–11 | "5, 6, 7 und 8 sind gut. weiter." | 5, 6, 7, 8 |
| 3 | 12–17 | "12 bis 15" | 12, 13, 14, 15 |
| 4 | 18–22 | "18, 19" | 18, 19 |
| 5 | 23–27 | "23, 24" | 23, 24 |
| 6 | 28–32 | "31 klingt gut, darüber habe ich auch schon nachgedacht." | 31 |

Die Nummern sind die der Ideenliste vom 18.11.2026; Abschnitt 5 nennt bei jedem Sprachmittel die gezeigte Form.
Einen weiteren Grund hat der Besitzer nicht genannt.

## 2. Ziele, Nicht-Ziele, Anti-Ziele

**Ziele:** die 16 Sprachmittel aus Abschnitt 5 (1, 2, 3, 5, 6, 7, 8, 12, 13, 14, 15, 18, 19, 23, 24, 31), dazu die
Antwort auf F98 Teil 3 (Block und einzelnes `;`, 5.16), die Info beim einzelnen `;` und bei `??` mit der Meldungsart
*Info*, die PR #14 von Strang B in die Spec bringt (5.17), und der Nachtrag zu N2 (5.18), in Spec, Fragen-Dokument,
Arbeitsplan und Tests, vor M0.13, so dass der Lexer in M1 die neuen Tokens und das neue Schlüsselwort `do` von Anfang an
kennt.

**Nicht-Ziele** (bewusst nicht in diesem Nachtrag):
- Die gezeigten, aber nicht gewählten Ideen: 4 Zahlenbereich `for (i32 i : 0 ..< n)`; 9 `?.`; 10 for-each mit
  Stelle; 11 `if` mit Deklaration; 16 Rohtext `r"…"`; 17 Konstruktor-Kurzform `Punkt(this.x, this.y) { }`;
  20 verkettete Zuweisung `a = b = 0;`; 21 variable Parameterzahl `i32...`; 22 Index vom Ende `werte[^1]`;
  25 Anweisung `unreachable;`; 26 `sealed`; 27 lokale Funktionen; 28 `new` mit Zieltyp `Punkt p = new(1, 2);`;
  29 Diamant `new Box<>(5)`; 30 Pipe `|>`; 32 Konstruktor ruft Konstruktor `this(…)`.
- Die als "nicht empfohlen" gezeigten Ideen (z.B. `**`, Vergleichsketten, `+` für `str`, Rumpf ohne Klammern,
  Lambda ohne Typangaben, `record`, Elvis `?:`).
- `enum`. Besitzer am 18.11.2026 auf die Frage nach weiteren Sprachmitteln (Ledger `progress.md`, Zeile vom
  18.11.2026 zu weiteren Features): "enum will ich als ausnahme nach fertigstellung beider stränge erst dann
  anfangen."
- Ausnahmen (`throw`, Ausnahmeklassen, `try`/`catch`/`finally`, fangbare Laufzeitfehler). Besitzer am 18.11.2026 auf
  die Frage, ob das ganze Sprachmittel verschoben wird: "Ja, verschieben".
- Die Sprachmittel von N4 (sättigende Operatoren, `infinity`, `bitcast`, `fits`, `unsafe_assume`, SI-Suffixe; Leak-
  Report als Entwurfszeile). Sie bekommen einen eigenen Entwurf (Abschnitt 4).
- Der Leitfaden. Er wird nur auf Anfrage des Besitzers geändert; Abweichungen kommen in CLAUDE.md 5.3.

**Anti-Ziele** (das Ergebnis wäre falsch, auch wenn es sonst funktioniert):
- Ein Satz "wie in Java" oder "wie in C#" in der Spec statt einer ausgeschriebenen Regel (Entwurf 3.2).
- Eine Änderung an Spec 15, 16, 17, 18 oder 20, an Spec 12 über den einen Satz zu P2 hinaus oder an Spec 5.1 auf
  oberster Ebene über die Teile von N3 hinaus (Strang B bzw. gesperrt; Abschnitt 3).
- Eine Entscheidung über eine heute offene Frage, die dieser Nachtrag nur berührt (z.B. F89, F92, F95 Teil 1, F97,
  F98 Teil 1 und 2, F117 Teil 2, F125 Teil 1, F137 Teil 5 und 13, F139 Teil 3, F141 Teil 16 und 17). Ausnahmen:
  F98 Teil 3 ist mit den Antworten vom 19.11.2026 beantwortet (5.16); F98 Teil 2 ist nur für die Listen mit `,`
  festgelegt (Wahl 13, 5.9), der Aufruf im `for`-Kopf bleibt offen; F141 Teil 6 wird mit der Festlegung FL6
  beantwortet, die mit der Freigabe dieses Dokuments gilt (5.18).

## 3. Rahmen

- Die Spec ist bindend (CLAUDE.md 2.1). Jede Regel dieses Nachtrags wird in der Spec ausgeschrieben, mit Beispiel und
  Gegenbeispiel (Entwurf 3.2); jeder offene Punkt bekäme dort einen Satz *is not fixed yet*, N3 hat nach den Antworten
  vom 19.11.2026 keinen.
- Arbeit auf Strang A (`ipp-m0-a`), ein Nachtrag wie N1 und N2: eine neue Aufgabenzeile im Arbeitsplan,
  Implementer, Prüfer, Korrekturrunden.
- Strang A ändert Spec 10, 11, 13, 14 und 19. Er ändert nie Spec 15, 16, 17, 18 und 20 (CLAUDE.md 3).
- Für die Spalte von Strang B gelten die Antworten des Besitzers vom 09.12.2026 auf N-1 und N-2: Strang A schreibt alle
  Teile von N3 im Pull Request von N3, auch die in Spec 5.1 auf oberster Ebene, und als einmalige Ausnahme von CLAUDE.md
  3 den einen Satz in Spec 12 zu P2 (`export` vor einer Deklaration mit mehreren Namen, 5.6). Sonst ändert er Spec 12
  nicht. Gezeigt war: N-1 (N3-Fälle in Spec 5.1, solange N3 nicht in der Spec steht): A Strang B lässt N3 ganz weg, der
  Pull Request von N3 erweitert Spec 5.1 später / B die Antworten zu N3 schon jetzt in Spec 5.1 / C jeder Fall einzeln
  an den Besitzer; N-2 (wer die Teile von N3 in der Spalte von Strang B schreibt): A Strang A im Pull Request von N3,
  Spec 5.1 soweit nötig, dazu die einmalige Ausnahme von CLAUDE.md 3 für den Satz zu P2 in Spec 12 / B Spec 5.1 durch
  Strang A, Spec 12 durch Strang B nach dem Merge / C alles durch Strang B nach dem Merge. Antwort je "A". Was Strang B
  wissen muss, steht in Abschnitt 6 und im Text des Pull Requests (Abschnitt 8, Punkt 9).
- **Folgerung** (Quelle: Antworten auf N-1 und auf Review-Frage 6 zu PR #14, 5.17): Die Umsetzung von N3 beginnt erst,
  wenn PR #14 (Strang B, M0.12) nach `ipp-reference` gemergt und in `ipp-m0-a` übernommen ist. N3 benutzt die
  Meldungsart Info aus PR #14 und ergänzt Spec 5.1 auf oberster Ebene auf dem Stand von PR #14.
- Geänderte Spec-Abschnitte außerhalb der Spalte von Strang A (Spec 0, 2, 3, 4, 5, 6, 7, 8 und 12) nennt der Pull
  Request (CLAUDE.md 3).
- Neue Fragen bekommen Nummern ab F143 (Bereich von Strang A, CLAUDE.md 3) und stehen am Ende von Gruppe V. Ein
  neuer Teil einer bestehenden Frage behält deren Nummer.

## 4. Wege (Approaches)

1. **Ein Nachtrag N3 auf Strang A vor M0.13.** Gezeigt am 18.11.2026 als Empfehlung "als N3 nach N2 im selben PR";
   der Besitzer hat die Sprachmittel danach gewählt und dem Weg nicht widersprochen. Verworfen: die Sprachmittel in
   M0.13 aufnehmen (M0.13 ist die Abschlussprüfung) oder nach M0 (Lexer-Tests in M1 und Anweisungs-Tests in M4
   müssten nachgezogen werden).
2. **Vorgehen beim Entwurf.** Gezeigt am 19.11.2026: Eine nur lesende Vorerkundung sammelt je Sprachmittel die
   Spec-Abschnitte, den Wortlaut des Besitzers und die offenen Einzelheiten; dem Besitzer werden jetzt nur die
   Fragen vorgelegt, die den Entwurf blockieren, in Blöcken mit Beispiel, Optionen und Empfehlung; alles Übrige wird
   ein offener Fragenteil ab F143 bis M0.13. Alternative: alles jetzt fragen. Besitzer: "Ja, so vorgehen". Dazu der
   Besitzer am 19.11.2026: "du schreibst das punkte offen sind und machst trotzdem weiter. Ich muss das doch auch im
   kopft behalten. Sei Ordentlich und nicht chaotisch." Deshalb listet der Anhang jeden offenen Punkt in einer Zeile.
3. **N4 getrennt.** Gezeigt am 19.11.2026: N3 um die Sprachmittel vom 19.11.2026 erweitern oder einen eigenen
   Nachtrag N4 nach N3 schreiben (Empfehlung). Besitzer: "Ja, als N4".

Die blockierenden Fragen hat der Besitzer am 19.11.2026 in zwölf Fragen beantwortet: Block 1 (Fragen 1 bis 5)
wörtlich "1 A\n2 A\n3 A ein Block aus {} kann auch ohne label stehen\n4 A\n5 B (Gilt ohne static logischerweise pro
instanz) also accountA.pay(12); accountB.pay(34) sperren sich selbst aber nicht gegenseitig." (`\n` steht für einen
Zeilenumbruch); Frage 11 und 12 einzeln (5.16, 5.17); Block 2 (Fragen 6 bis 10) wörtlich "6 C\n7 A\n8 A\n9 A\n10 A".
Abschnitt 5 nennt bei jeder Antwort die gezeigten Optionen.

Nach dem ersten Entwurf wurden dem Besitzer am 19.11.2026 vier Nachfragen vorgelegt. Nachfrage 13 war die Korrektur
eines Beispiels zu Frage 11 (5.16). Die Nachfragen 14 bis 16 hat der Besitzer wörtlich beantwortet mit "14 A\n15 Ich
meine das definiert zu haben oder es liegt ein missverständniss vor\n16 A Das ist Teil der Spec natürlich muss
getestet werden ob ein feature/definition der Spec richtig funktioniert." (5.17, 5.18).

Danach hat der Besitzer am 19.11.2026 die 26 offenen Punkte O1 bis O26 des zweiten Entwurfs beantwortet, auf seinen
Wunsch vor der Freigabe und in fünf Blöcken; jeder Punkt war in sich geschlossen gezeigt, mit Beispiel, Optionen und
Empfehlung. Wortlaut: Block A (O1 bis O5) "O1 A\nO2 A\nO3 B\nO4 A\nO5 A"; Block B (O6 bis O10)
"O6 A\nO7 A\nO8a A\nO8b A\nO8c A\nO9 A\nO10 B"; Block C (O11 bis O15)
"O11 A, beinflusst zwar Strang b ist aber wichtig\nO12 A\nO13 A\nO14 A\nO15 A"; Block D (O16 bis O20)
"O16 B\nO17 A\nO18 A\nO19 B\nO20 B"; Block E (O21 bis O26) "O21 A\nO22 Alles gültig.\nO23 A\nO24 A\nO25 A\nO26 B". Auf
die Restfrage zum Ergebnis von `nameof(a.balance)` (O22) hat er wörtlich `"balance"` geantwortet. Abschnitt 5 nennt bei
jedem Punkt die Antwort und die gezeigten Optionen; der Anhang listet alle Antworten.

Am 09.12.2026 hat der Besitzer die Punkte L1 bis L5 beantwortet; jeder war in sich geschlossen gezeigt, mit Optionen und
Empfehlung (Empfehlungen: L1 B, L2 a) A und b) A, L3 A, L4 A, L5 A). Antwort wörtlich "Alle Empfehlungen". L1 bis L4
stehen in Abschnitt 5 (5.3, 5.9, 5.15); L5 betrifft nur den Ablauf (Kopf dieses Dokuments). Am selben Tag hat er die
Fragen N-1 und N-2 je mit "A" beantwortet (Abschnitt 3) und Review-Frage 6 zu PR #14 mit "A" (5.17). Ebenfalls am
09.12.2026 hat er die Punkte M1 und M2 aus der vierten Korrektur beantwortet (M1 in 5.17, M2 in 5.3, je mit Wortlaut)
und die Punkte Q1 und Q2 aus deren Prüfung, wörtlich "Q1 A" und, nach einer Rückfrage zu L2 b, "Q2 A" (Q1 in 5.17, Q2
in 5.15).

## 5. Regeln

Platzhalter in Beispielen: die Namen von Variablen, Parametern, Feldern, Funktionen, Methoden, Klassen und Labels
sind Platzhalter, soweit nicht anders gesagt. `Circle` ist eine Unterklasse von `Shape` (wie in Spec 10.7).

### 5.1 `%=` (Idee 1)

```
fn i32 rest(i32 x, i32 y) {
  x %= y;                          // x gets the value of x % y
  return x;
}

fn wrong(f64 s, @i32 p) {
  s %= 2.0;                        // error: % takes only integer types
  p %= 2;                          // error: a pointer has only + and - (section 9.2)
}
```

- **Besitzer** (gezeigt am 18.11.2026: "1 '%=' fehlt in Spec 2.9"; gewählt in Runde 1): neue Verbundzuweisung `%=`.
- **Folgerung** (Quelle: Spec 6, Tabelle der Verbundzuweisungen; 4.3; 9.2): `x %= y;` gibt `x` den Wert von `x % y`.
  Sie ist nur eine Anweisung, wie jede Verbundzuweisung. `x` und `y` haben Ganzzahltypen; den Typ von `y` gibt die
  erste Tabelle von Spec 4.1 wie bei `+=`. Die Fälle mit undefiniertem Verhalten aus Spec 4.3 (Divisor 0, kleinster
  Wert `%` −1) gelten. Auf einem Zeiger ist `%=` ein Fehler.
- **Folgerung** (Quelle: Spec 7.3, F97): Ob `x` einmal oder zweimal ausgewertet wird, hängt an F97 wie bei jeder
  Verbundzuweisung.
- **Folgerung** (Quelle: Spec 19, *`primitive_num`*: "`%` … errors with values of type `T`"): `%=` mit Werten vom
  Typ eines Typparameters ist ein Fehler; Spec 19 bekommt `%=` in der Liste neben `%`.
- **Folgerung** (Quelle: Spec 6, *for*, und F98 Teil 2): Im ersten und dritten Teil eines `for`-Kopfs darf eine
  Verbundzuweisung stehen; das gilt für `%=`, `&&=`, `||=` und `??=` wie für die bisherigen.

### 5.2 `do … while` (Idee 2)

```
fn i32 countSteps(i32 n) {
  i32 steps = 0;
  do {
    steps++;
    n = n - 1;
  } while (n > 0);
  return steps;
}

fn wrongLoops(i32 n) {
  do {
    n--;
  } while (n > 0)                  // error: ; is missing
  do {
    i32 k = n;
  } while (k > 0);                 // error: k is not valid in the condition
}
```

- **Besitzer** (gezeigt am 18.11.2026: "2 'do … while' mit neuem Schlüsselwort do"; gewählt in Runde 1): Schleife
  `do { … } while (c);` mit dem neuen Schlüsselwort `do`.
- **Besitzer** (Frage 1 vom 19.11.2026, Antwort "A"; gezeigt: A `;` Pflicht / B kein `;` / C `;` darf stehen oder
  fehlen): Nach `while (c)` steht `;`; fehlt es, ist das ein Fehler.
- **Folgerung** (Quelle: Spec 6, *Parentheses and braces*; 4.3): Der Rumpf ist ein Block, die Bedingung steht in `(`
  `)` und hat den Typ `bool`.
- **Folgerung** (Quelle: Bedeutung von do-while, gewählt in Runde 1): Zuerst läuft der Rumpf, dann wird die Bedingung
  ausgewertet; ergibt sie `true`, folgt der nächste Durchlauf, sonst endet die Schleife.
- **Folgerung** (Quelle: Spec 6, *break and continue*: "as if the end of its block had been reached"): `continue;`
  führt zur Bedingung.
- **Folgerung** (Quelle: Spec 6.3, *When a deferred statement runs*: "before the condition is evaluated again"):
  Aufgeschobene Anweisungen des Rumpfs laufen am Ende jedes Durchlaufs vor der Bedingung.
- **Folgerung** (Quelle: Spec 5.1, *Scope*: Gültigkeit endet am `}` des Blocks): Ein im Rumpf deklarierter Name gilt
  in der Bedingung nicht (Gegenbeispiel `k` oben).
- **Folgerung** (Quelle: Spec 6, 6.2; do-while ist eine Schleife): `break;`, `continue;` und Labels gelten wie bei
  `while`; ein Label darf direkt vor `do` stehen, und `break name;`/`continue name;` beziehen sich dann auf diese
  Schleife. Spec 6.2 bekommt `do` neben `while` und `for`; Spec 8.8 (*Path*) bekommt `do` neben `if`, `while`
  und `for`. Spec 8.8 (*Condition*) nennt die Bedingung von `do … while` neben der von `while` (O1, unten).
- **Besitzer (O1, 19.11.2026):** Die Bedingung von `do … while` ist eine *condition* im Sinne von Spec 8.8, wie die von
  `while`. Antwort wörtlich "O1 A" (Block A); gezeigt: A ja / B nein (nie *fixed value*, keine eingeschränkten Wege,
  kein *way of `true`*). Nach Option A nennt Spec 8.8 (*Condition*) die Bedingung von `do … while` neben der von
  `while`, und *the way that a value gives* ist wie bei `while` der Weg, den die Schleife mit diesem Wert nimmt. Daran
  hängen *fixed value* und *may restrict paths* (Spec 8.8) und der *way of `true`* eines Typtests in der Bedingung (Spec
  10.7). In jeder Option von F95 Teil 1 zählt `do … while (true)` wie `while (true)`; F95 Teil 1 selbst (welche Pfade
  zählen, wenn eine Bedingung nie `false` sein kann) bleibt offen. Gezeigtes Beispiel; nach Option A von F95 Teil 1 ist
  `f` gültig:

  ```
  fn i32 f(bool b) {
    do {
      if (b) { return 1; }
    } while (true);
  }
  ```

### 5.3 `??` und `??=` (Ideen 3 und 14)

```
fn str label(str name, Shape s, Shape other, @i32 p, @i32 q, @fn i32 (i32) g, @fn i32 (i32) h) {
  Shape t = s ?? other;            // class
  @i32 r = p ?? q;                 // pointer
  @fn i32 (i32) k = g ?? h;        // function pointer
  name ??= "unknown";              // assigns only when name is null
  return name ?? "unknown";        // str
}

fn wrongOperands(i32 n, bool ok) {
  i32 m = n ?? 0;                  // error: an i32 is never null
  ok ??= true;                     // error: a bool is never null
}
```

- **Besitzer** (gezeigt am 18.11.2026: "3 '??' Ersatzwert bei null für Objekte/Zeiger", gewählt in Runde 1; "14 '??='
  weist nur bei null zu", gewählt in Runde 3): `a ?? b` ergibt `a`, wenn `a` nicht `null` ist, sonst `b`.
  `x ??= y;` weist `x` den Wert von `y` nur zu, wenn `x` `null` ist.
- **Besitzer** (Frage 6 vom 19.11.2026, Antwort "C"; gezeigt: A nur Klassen-, Interface- und Zeigertypen / B alle
  Typen, deren Werte *object references* sind, und Zeigertypen / C B und Funktionszeigertypen): Der linke Operand von
  `??` und `x` in `x ??= y` dürfen jeden Typ haben, dessen Wert `null` sein kann: Klasse, Interface, `str`,
  Array-Typ ohne Länge (Spec 0.2), Zeigertyp, Funktionszeigertyp. In allen gezeigten Optionen sind Ganzzahltypen,
  Gleitkommatypen, `chr` und `bool` ein Fehler.
- **Besitzer** (Frage 7 vom 19.11.2026, Antwort "A"; gezeigt: A dieselben Regeln wie für `?:` in Spec 4.4 / B Typ des
  linken Operanden / C beide Operanden genau gleicher Typ): `a ?? b` hat den Typ, den Spec 4.4 für `c ? a : b` gibt.
  Gezeigt war dazu: Haben die Operanden eine Ober- und eine Unterklasse oder zwei verschiedene Klassen als Typ, ist
  der Typ wie bei `?:` nicht festgelegt (F89); `null` neben einem Zeiger wie F92. Beispiel mit `Circle c; Shape s;
  str name;`: `str w = name ?? null;` ist gültig; `Shape u = s ?? c;` und `Shape v = c ?? s;` hängen an F89.
- **Folgerung** (Quelle: Antwort auf Frage 7; F92): F92 betrifft `null` neben einem Zeiger oder einem Funktionszeiger
  und zwei Zweige `null`. Daher hängen auch `g ?? null` (`g` ein Funktionszeiger) und `null ?? null` an F92.
- **Besitzer** (Frage 8 vom 19.11.2026, Antwort "A"; gezeigt: A neue Stufe zwischen `&&`/`||` und `?:`, von rechts
  gruppiert / B ohne Stufe, nur `??` hintereinander / C wie A, von links gruppiert): `??` bekommt in Spec 7.1 eine
  eigene Stufe zwischen der Stufe von `&&` und `||` und der Stufe von `?:` und wird von rechts gruppiert. Beispiel
  (`a`, `b`, `c` vom Typ `str`, `ok` vom Typ `bool`): `a ?? b ?? "x"` ist `a ?? (b ?? "x")`; `ok ? a : b ?? "x"` ist
  `ok ? a : (b ?? "x")`; `a ?? b == c` ist `a ?? (b == c)` und damit ein Fehler (`bool` neben `str`).
- **Besitzer** (Frage 9 vom 19.11.2026, Antwort "A"; gezeigt: A Kurzschluss überall / B rechter Operand immer
  ausgewertet / C Kurzschluss nur bei `??` und `??=`): Der rechte Operand von `??` wird nur ausgewertet, wenn der linke
  `null` ist; `y` in `x ??= y` nur, wenn `x` `null` ist. Der linke Operand von `??` wird genau einmal ausgewertet. Für
  `x` in `x ??= y`, `x &&= y` und `x ||= y` gilt, wie für jede Verbundzuweisung, F97 (einmal oder zweimal). Gezeigtes
  Beispiel:

  ```
  fn str says(str text, str value) {
    print(text);
    return value;
  }

  fn bool check(str text, bool value) {
    print(text);
    return value;
  }

  fn evaluation(str s) {
    str r = says("a", "x") ?? says("b", "y");   // left operand not null
    s = "set";
    s ??= says("c", "z");                        // s is not null
    bool ok = false;
    ok &&= check("d", true);                     // ok is false
    bool done = true;
    done ||= check("e", false);                  // done is true
  }
  ```

  Ausgabe: `a`. (Die Zeilen mit `&&=` und `||=` gehören zu 5.7.)
- **Folgerung** (Quelle: gezeigte Form "weist nur bei null zu"): Ist `x` nicht `null`, wird `x` nicht geschrieben,
  auch nicht mit demselben Wert.
- **Folgerung** (Quelle: Spec 6, *Left side*): `x ??= y;` ist nur eine Anweisung; für `x` gelten die Regeln der
  linken Seite einer Verbundzuweisung. Für den Typ von `y` gilt O2 (unten).
- **Folgerung** (Quelle: Spec 7.3, F97): Ob `x` in `x ??= y` einmal oder zweimal ausgewertet wird, hängt an F97.
- **Folgerung** (Quelle: Spec 8.7, Liste der *accesses*): `??` ist kein *access*. `p ?? q` mit einem `p`, das *null on
  every path* ist, ist kein Fehler.
- **Folgerung** (Quelle: Spec 8.8, *Path*: "A statement lies on a path with its whole expression, also with the right
  operand of `&&` and of `||`"): Der rechte Operand von `??` und `y` in `x ??= y` liegen wie der rechte Operand von
  `&&` und `||` mit der ganzen Anweisung auf dem Pfad; Spec 8.8 (*Path*) bekommt `??` und `??=` neben `&&` und
  `||`. Einen Weg an ihnen vorbei gibt es nicht (O4 und O5, unten). (Das Verhältnis von *Path*
  und *the way that a value gives* bei `&&` und `||` ist schon ein Übertrag nach M0.13, CLAUDE.md 5.2,
  *Wertabhängige Wege*.)
- **Folgerung** (Quelle: Spec 2.9): neue Tokens `??` und `??=`. `? ?` mit Leerraum sind zwei Tokens `?`; `a ? ? b`
  ist ein Fehler.
- **Besitzer (O2, 19.11.2026):** Für `y` in `x ??= y` gilt dieselbe Regel wie für `x = y`: `y` muss dem Typ von `x` nach
  der ersten Tabelle von Spec 4.1 ohne Cast zuweisbar sein; Spec 4.1 nennt `??=` in dieser Tabelle. Antwort wörtlich
  "O2 A" (Block A); gezeigt: A wie bei `x = y` / B der Typ von `x ?? y` nach Spec 4.4 muss `x` zuweisbar sein (dann
  hingen die Zeilen des Beispiels an F89 bzw. F92). Gezeigtes Beispiel; nach Option A sind beide Zeilen gültig,
  `s ??= c;` als Upcast (Spec 4.1, Ausnahme 3):

  ```
  fn fill(Shape s, Circle c, @i32 p) {
    s ??= c;
    p ??= null;
  }
  ```
- **Besitzer (O3, 19.11.2026):** Ein linker Operand von `??`, dessen Wert schon beim Übersetzen feststeht, ist erlaubt;
  der Compiler gibt dafür eine Info (5.17), keine Warnung und keinen Fehler. Gezeigt waren als solche Operanden: nie
  `null` (ein String-Literal, `new K()`, ein *owned array*) oder immer `null` (das Literal `null`). Antwort wörtlich
  "O3 B" (Block A; die Empfehlung war A); gezeigt: A erlaubt, ohne Meldung / B erlaubt, der Compiler gibt eine Info / C
  erlaubt, der Compiler gibt eine Warnung / D ein Fehler. Option B kam im Block A neu hinzu. Gezeigtes Beispiel (`K` ist
  eine Klasse), mit den Marken nach 5.17:

  ```
  fn pick(K k, str s) {
    str a = "x" ?? s;              // info: the left operand is never null
    K b = new K() ?? k;            // info: the left operand is never null
    str c = null ?? s;             // info: the left operand is always null
  }
  ```
- **Besitzer (P1, 19.11.2026):** Die Info aus O3 gibt es außer bei den in O3 gezeigten Formen (ein String-Literal, ein
  Ausdruck mit `new`, ein *owned array*, das Literal `null`, auch in Klammern) auch bei `nameof(…)`, einem Lambda, `&x`,
  einer globalen Konstante (ihr Wert steht beim Übersetzen fest, Spec 5.1) und einem Ausdruck `a ?? b`, dessen `b` eine
  dieser Formen ist und nie `null` ist. Antwort wörtlich "P1 B"; gezeigt: A nur die in O3 gezeigten Formen, auch in
  Klammern / B A und außerdem `nameof(…)`, ein Lambda, `&x`, eine globale Konstante und `a ?? b` mit einem solchen `b`.
  Den genauen Umfang legt L1 fest (unten). Gezeigtes Beispiel (`DEFAULT_NAME` ist eine globale Konstante vom Typ `str`);
  nach Option B gibt jede Zeile eine Info. In der Spec bekommt jede Zeile die Kennzeichnung einer Info (5.17):

  ```
  fn more(str s, str t, @i32 q, @fn i32 (i32) g, i32 x) {
    i32 y = 0;
    str a = ("x") ?? s;                               // a string literal in parentheses
    str b = nameof(x) ?? s;                           // nameof (5.15)
    str c = DEFAULT_NAME ?? s;                        // a global constant
    @i32 d = &y ?? q;                                 // the address of a variable
    @fn i32 (i32) e = (lambda i32 (i32 v) => v) ?? g; // a lambda
    str f = (s ?? "x") ?? t;                          // a ?? whose right operand is never null
  }
  ```
- **Besitzer (L1, 09.12.2026):** Die Info gibt es bei einem linken Operanden von `??`, der beim Übersetzen *fest* ist
  (Grundsatz), nach festen Regeln: Fest sind die in O3 und P1 gezeigten Formen und zusätzlich `this`, `?:` mit zwei
  festen Zweigen, ein Cast eines festen Ausdrucks und `??` mit festem Teil. Wissen aus der Prüfung der Wege (Spec 8.7,
  8.8) zählt nicht: `@i32 p = null; … p ?? q` gibt keine Info, obwohl `p` auf jedem Pfad `null` ist. Antwort wörtlich
  "Alle Empfehlungen" (09.12.2026, Empfehlung B); gezeigt: A die Aufzählung ist abschließend (enger als P1) / B
  Grundsatz mit festen Regeln: zusätzlich `this`, `?:` mit zwei festen Zweigen, Cast eines festen Ausdrucks, `??` mit
  festem Teil; Wissen aus der Prüfung der Wege zählt nicht / C wie B, und Wissen aus der Prüfung der Wege zählt.

  Die Regeln im Einzelnen. Was über den gezeigten Wortlaut hinausgeht, ist als **Folgerung** gekennzeichnet; Quelle ist
  jeweils der gezeigte Grundsatz "beim Übersetzen fest": Fest ist ein Operand nur, wenn schon beim Übersetzen
  feststeht, ob sein Wert `null` ist. Die Regeln legen abschließend fest, was als fest zählt (**Folgerung** aus "mit
  festen Regeln"); bei jedem anderen linken Operanden gibt es keine Info.
  1. die in O3 gezeigten Formen: ein String-Literal, ein Ausdruck mit `new`, ein *owned array*, das Literal `null`.
     **Folgerung:** "Ein Ausdruck mit `new`" (O3, P1) heißt: der Ausdruck ist selbst ein `new`-Ausdruck. `new K().next`
     ist keiner; sein Wert ist der Wert eines Felds, der erst beim Ausführen feststeht und `null` sein kann;
  2. die Formen aus P1: `nameof(…)`, ein Lambda, `&x`, eine globale Konstante; `&x` umfasst auch die Adresse einer
     Funktion (`&square ?? h` gibt eine Info; Besitzer M2, 09.12.2026, wörtlich "M2 A"; gezeigt: A ja / B nur die
     Adresse einer Variable; Empfehlung A);
  3. `this`;
  4. `c ? y : z`, wenn `y` und `z` beide fest sind (`?:` mit zwei festen Zweigen). **Folgerung:** Außerdem müssen `y`
     und `z` beide nie `null` oder beide `null` sein. `ok ? null : "x"` ist nicht fest: Ob das Ergebnis `null` ist,
     hängt von `ok` ab und steht erst beim Ausführen fest;
  5. ein Cast `cast<T>(y)` eines festen `y`;
  6. `y ?? z` mit festem Teil; nach P1 gehört dazu `y ?? z`, wenn `z` eine der Formen aus O3 und P1 ist und nie `null`
     ist. **Folgerung:** Ebenso ist `y ?? z` fest, wenn `z` sonst fest ist und nie `null` ist, wenn `y` fest ist und nie
     `null` ist (das Ergebnis ist `y`) oder wenn `y` fest ist und immer `null` ist, z.B. das Literal `null`, und `z`
     fest ist (das Ergebnis ist `z`). Sonst genügt ein fester Teil nicht: `(null ?? s) ?? t` gibt keine Info, weil erst
     beim Ausführen feststeht, ob `null ?? s` `null` ist; zu `a ?? null` siehe die Folgerung nach dem Beispiel;
  7. jede dieser Formen in Klammern. Für die Formen aus O3 sagt das P1 ("auch in Klammern"); für die übrigen Formen ist
     es eine **Folgerung**: Klammern ändern nicht, ob ein Wert `null` ist.

  Beispiel des Bauenden zu diesen Regeln (`square` ist ein Platzhalter für eine Funktion
  `fn i32 square(i32 x)`); die Zeilen a) bis d) geben eine Info, e) keine:

  ```
  class Node {
    fn Node pick(Node other) { return this ?? other; }   // a) info: this is never null
  }

  fn fixed(bool ok, str s, str t, @fn i32 (i32) g, @i32 q) {
    str b = (ok ? "x" : "y") ?? s;                       // b) info: both branches are never null
    @fn i32 (i32) c = cast<@fn i32 (i32)>(&square) ?? g; // c) info: a cast of a fixed expression
    str d = ("x" ?? s) ?? t;                             // d) info: a ?? with a fixed left operand
    @i32 p = null;
    @i32 e = p ?? q;                                     // e) no info: knowledge from paths does not count
  }
  ```

  In Zeile d) gibt außerdem der innere linke Operand `"x"` eine Info (Regel 1).
- **Folgerung** (Quelle: Grundsatz von L1, Folgerung zu Regel 6): `a ?? null` mit einem `a`, das nicht fest ist, gibt
  als linker Operand keine Info: `null` ist fest, aber nicht nie `null`, und erst beim Ausführen steht fest, ob `a` und
  damit der ganze Ausdruck `null` ist.
- **Besitzer (O4, 19.11.2026):** Der linke Operand von `??` ist keine *condition* im Sinne von Spec 8.8; Spec 8.8 bleibt
  bei Bedingungen vom Typ `bool`. Der rechte Operand liegt nach Spec 8.8 (*Path*) mit der ganzen Anweisung auf dem Pfad;
  einen Weg daran vorbei gibt es nicht. Antwort wörtlich "O4 A" (Block A); gezeigt: A keine *condition* / B eine
  *condition*, deren *way that a value gives* für `null` durch den rechten Operanden führt, sonst daran vorbei.
  Gezeigtes Beispiel (`DEFAULT_NAME` ist eine globale Konstante vom Typ `str`); nach Option A bleibt `@p = 1;` ein
  Fehler. Nach P1 B gibt außerdem die Zeile mit `DEFAULT_NAME ?? name` eine Info (globale Konstante); das gezeigte
  Beispiel hat dafür keine Marke, in der Spec bekommt die Zeile die Kennzeichnung einer Info (5.17):

  ```
  fn greet(str name) {
    @i32 p = null;
    str n = DEFAULT_NAME ?? name;
    @p = 1;                        // today an error: p is null on every path (section 8.7)
  }
  ```
- **Besitzer (O5, 19.11.2026):** Ist `p` eine lokale Variable, zählt `p ??= y;` für Spec 8.7 wie `p = y;`, weil `y` nach
  Spec 8.8 (*Path*) mit der ganzen Anweisung auf dem Pfad liegt. Antwort wörtlich "O5 A" (Block A); gezeigt: A wie
  `p = y;` / B die Anweisung teilt den Pfad (ein Weg durch `y`, einer ohne Zuweisung). Gezeigtes Beispiel; nach Option A
  ist `p` nach `p ??= &x;` auf keinem Pfad `null`, und `@p = 1;` gibt keine Meldung:

  ```
  fn store() {
    i32 x = 0;
    @i32 p = null;
    p ??= &x;
    @p = 1;
  }
  ```
- **Besitzer (O6, 19.11.2026):** `??` und `??=` mit einem Wert, dessen Typ ein Typparameter ist (Spec 19), sind mit
  `extends K` erlaubt und bei jedem anderen Typparameter ein Fehler; Spec 19 nennt `??` und `??=` in der Zeile
  `extends K` der Tabelle. Für `T[]` und `@T` gelten die Regeln für Array- und Zeigertypen (Antwort auf Frage 6).
  Antwort wörtlich "O6 A" (Block B); gezeigt: A mit `extends K` erlaubt / B bei jedem Typparameter ein Fehler. Gezeigtes
  Beispiel; nach Option A ist `get` gültig:

  ```
  class Holder<T extends Shape> {
    T item = null;
    fn T get(T fallback) { return item ?? fallback; }
  }
  ```

### 5.4 `assert` (Idee 5)

```
fn i32 average(i32 sum, i32 count) {
  assert(count > 0, "count must be positive");
  return sum / count;
}

fn wrongAsserts(i32 n) {
  assert(n);                       // error: the condition must have the type bool
  i32 ok = assert(n > 0);          // error: assert is a statement, not an expression
}
```

- **Besitzer** (gezeigt am 18.11.2026: "5 assert(cond[, "msg"]) als Anweisung Spec 6, Laufzeitfehler Exit 70";
  gewählt in Runde 2): neue Anweisung `assert(c);` bzw. `assert(c, m);`. Ist `c` `false`, endet das Programm mit
  einem Laufzeitfehler (Exit-Code 70).
- **Besitzer** (Frage 2 vom 19.11.2026, Antwort "A"; gezeigt: A immer geprüft / B standardmäßig an, abschaltbar / C
  standardmäßig aus / D nur ohne `-O1`/`-O2`): Die Prüfung findet in jeder Übersetzung statt, mit jeder
  Optimierungsstufe; der Compiler darf sie nicht weglassen. Im Beispiel endet `average(10, 0)` immer mit Exit-Code 70.
- **Folgerung** (Quelle: gezeigte Form "als Anweisung"; Spec 4.3 für Bedingungen; Spec 0.2 *runtime error*, die Liste
  ist abschließend: "exactly the following cases"): `assert` steht nur als Anweisung, genau in den Formen `assert(c);`
  und `assert(c, m);`. `c` muss den Typ `bool` haben; sonst ist es ein Fehler. Spec 0.2 bekommt den neuen Fall 7:
  die Bedingung einer `assert`-Anweisung ergibt `false`.
- **Folgerung** (Quelle: Spec 6.3, *Runtime errors*; Spec 0.2, *Clarification*): Ausstehende aufgeschobene
  Anweisungen laufen dabei nicht, und das ganze Programm endet, nicht nur der Thread.
- **Folgerung** (Quelle: Antwort auf Frage 2): Spec 0.2 nennt für Fall 7 keine Ausnahme für Optionen des Compilers.
- **Festlegung (FL1):** Hat die `assert`-Anweisung ein `m` und ergibt es einen `str`, enthält die Meldung des
  Laufzeitfehlers auf der Standardfehlerausgabe den Text dieses `str`. Wie die übrige Meldung aussieht, bleibt offen wie
  bei jedem Laufzeitfehler (Spec 0.1), und kein Test vergleicht sie (Entwurf 7). Ergibt `m` `null`, gilt O8 c (unten).
- **Besitzer (O7, 19.11.2026):** `assert` ist ein Schlüsselwort (reserviert, Spec 2.3). Antwort wörtlich "O7 A" (Block
  B); gezeigt: A Schlüsselwort / B kein Schlüsselwort, nur `assert(` am Anfang einer Anweisung hat die neue Bedeutung.
  Nach Option A sind `i32 assert = 1;` in einem Rumpf und `fn assert(bool c) { }` auf oberster Ebene Fehler.
- **Besitzer (O8, 19.11.2026):** Für `m` gilt: a) `m` darf jeder Ausdruck vom Typ `str` sein; b) `m` wird nur
  ausgewertet, wenn `c` `false` ergibt, und zwar nach `c`; c) ergibt `m` `null`, enthält die Meldung keinen Text aus
  `m`, sonst geschieht dasselbe wie ohne `m`. Antwort wörtlich "O8a A\nO8b A\nO8c A" (Block B); gezeigt: a) A jeder
  Ausdruck vom Typ `str` / B nur ein String-Literal; b) A nur, wenn `c` `false` ergibt, nach `c` / B immer, nach `c`; c)
  A die Meldung enthält keinen Text aus `m` / B undefiniertes Verhalten. Gezeigtes Beispiel (`describe` ist ein
  Platzhalter für eine Funktion, die einen `str` liefert); nach a) A sind alle drei Zeilen gültig:

  ```
  fn withdraw(i64 balance, i64 n, str reason) {
    assert(n <= balance, "not enough money");   // a string literal
    assert(n > 0, reason);                      // a variable; its value may be null
    assert(n < 1000, describe(n));              // a call
  }
  ```
- **Besitzer (O9, 19.11.2026):** `assert` beeinflusst die Wege von Spec 8.8 nicht: Eine Mustervariable aus der Bedingung
  ist nach der Anweisung nicht sichtbar, und `assert(false);` beendet keinen Pfad. Antwort wörtlich "O9 A" (Block B);
  gezeigt: A kein Einfluss / B `assert(b);` zählt wie `if (!(b)) { … }` mit einem Block, der das Programm beendet.
  Gezeigtes Beispiel; nach Option A ist `use(c.radius);` in `area` ein Fehler (`c` ist nicht sichtbar), und `sign` ist
  ein Fehler, weil ein Pfad das Ende ohne `return` erreicht (Spec 5.2):

  ```
  fn area(Shape s) {
    assert(s instanceof Circle c);
    use(c.radius);                 // is c visible here?
  }

  fn i32 sign(i32 x) {
    if (x > 0) { return 1; }
    if (x < 0) { return -1; }
    if (x == 0) { return 0; }
    assert(false);                 // does this end the path?
  }
  ```
- **Folgerung** (Quelle: Antwort auf O9; Spec 8.8, *Condition*): Die Bedingung von `assert` ist keine *condition* im
  Sinne von Spec 8.8; Spec 8.8 (*Condition*) nennt sie nicht. In der Bedingung selbst gelten Spec 8.8 und 10.7 wie in
  jedem Ausdruck, z.B. für den rechten Operanden von `&&` in `assert(s instanceof Circle c && c.radius > 0);`.

### 5.5 Kurzes Lambda `=>` (Idee 6)

```
fn lambdas() {
  @fn i32 (i32) square = lambda i32 (i32 x) => x * x;
  @fn i32 (i32) abs = lambda i32 (i32 x) => x > 0 ? x : -x;
}
```

- **Besitzer** (gezeigt am 18.11.2026: "6 kurzes Lambda 'lambda i32 (i32 x) => x * x' mit neuem Token =>"; gewählt in
  Runde 2): `lambda T (P…) => e` mit dem neuen Token `=>`.
- **Folgerung** (Folgerung des Bauenden aus der gezeigten Form; Quelle Spec 13.2, 4.1): `lambda T (P…) => e`
  bedeutet dasselbe wie `lambda T (P…) { return e; }`. `e` muss nach Spec 4.1 den Typ `T` haben; was `e` sehen darf,
  regelt Spec 13.2 wie für den Rumpf mit Block.
- **Folgerung** (Quelle: Spec 2.9): neues Token `=>`. Bisher folgte `>` nie gültig direkt auf `=`; kein bestehender
  Text ändert seine Bedeutung.
- **Folgerung** (Quelle: `e` ist ein Ausdruck; Spec 7.6): In `e` steht kein `return`. Ein `switch`- oder
  `match`-Ausdruck in `e` behält seine Regeln für `yield` (Spec 7.6).
- **Festlegung (FL2):** `e` ist der längste Ausdruck, der nach `=>` beginnt. Im Beispiel `abs` ist `e` also
  `x > 0 ? x : -x`, obwohl `lambda` in Spec 7.1 auf Stufe 1 steht. Grund: Das gezeigte Beispiel verlangt mindestens
  `x * x` als `e`.
- **Besitzer (O10, 19.11.2026):** `=>` ohne Rückgabetyp ist erlaubt, wenn `e` ein Aufruf ist, und bedeutet dann
  `{ e; }`; ist `e` kein Aufruf, ist es ein Fehler. Das gilt für Lambdas und für Funktionen und Methoden (5.8). Antwort
  wörtlich "O10 B" (Block B); gezeigt: A `=>` nur mit Rückgabetyp / B erlaubt, wenn `e` ein Aufruf ist, und bedeutet
  `{ e; }` / C erlaubt für jeden Ausdruck, der als Anweisung stehen darf (für andere Ausdrücke als Aufrufe hinge es an
  F98 Teil 1). Gezeigtes Beispiel (`forEach` ist ein Platzhalter für eine Funktion, die ein Lambda nimmt; `names` hat
  den Typ `str[]`); nach Option B sind beide Zeilen gültig, und `lambda (i32 x) => x + 1` ist ein Fehler:

  ```
  forEach(names, lambda (str n) => print(n));
  fn log(str s) => print(s);
  ```

### 5.6 Mehrere Variablen in einer Deklaration (Idee 7)

```
fn declarations() {
  i32 a = 1, b = a + 1, c;         // three i32; b is 2
  @i32 p, q;                       // two pointers @i32
  i32[] s = {1, 2}, t;             // s is an owned array, t a reference
  i32 d, @e;                       // error: the type stands once and holds for every name
}
```

- **Besitzer** (gezeigt am 18.11.2026: "7 mehrere Variablen 'i32 a = 1, b = 2, c;' / '@i32 p, q;' beide Zeiger";
  gewählt in Runde 2): Der Typ steht einmal und gilt für jeden Namen; `@i32 p, q;` deklariert zwei Zeiger; jeder Name
  steht mit oder ohne `= e`.
- **Folgerung** (Folgerung des Bauenden; Quelle Spec 5.1, *Scope*, ab der eigenen Deklaration): Die Deklaration
  wirkt wie getrennte Deklarationen von links nach rechts. In `i32 a = 1, b = a + 1;` ist `b` 2; in
  `i32[] s = {1, 2}, t;` ist `s` ein *owned array* und `t` ein Verweis ohne Startwert.
- **Folgerung** (Quelle: gezeigte Form "beide Zeiger", der Typ steht einmal): `i32 d, @e;` und `@i32 p, @q;` sind
  Fehler.
- **Folgerung** (Quelle: Spec 5.1, eine Konstante braucht einen Startwert; Antwort auf O11): In einer Deklaration mit
  `const` braucht jeder Name einen Startwert, bei lokalen wie bei globalen Konstanten und bei Feldern; sonst ist es ein
  Fehler. Beispiel: In `const i32 X = 1, Y;` hat `Y` keinen Startwert.
- **Folgerung** (Quelle: Spec 5.2, "Each parameter consists of its type and its name"): Parameterlisten bleiben
  unverändert; `fn f(i32 a, b)` ist ein Fehler.
- **Besitzer (O11, 19.11.2026):** Eine Deklaration darf überall mehrere Namen haben, wo eine Variable, eine Konstante
  oder ein Feld deklariert wird: lokale Variablen (auch im ersten Teil eines `for`-Kopfs, 5.9), lokale Konstanten,
  globale Konstanten und Felder, auch `static`. Spec 10.6 ordnet die Felder einer solchen Zeile von links nach rechts.
  Antwort wörtlich "O11 A, beinflusst zwar Strang b ist aber wichtig" (Block C; die Empfehlung war B); gezeigt: A
  überall (berührt Spec 5.1 auf oberster Ebene und Spec 12, `export`, beide Strang B) / B nur lokale Variablen und
  lokale Konstanten / C nur lokale Variablen. Gezeigtes Beispiel; nach Option A sind alle Zeilen gültig:

  ```
  const i32 LOW = 1, HIGH = 9;          // top level: global constants
  class Range {
    i32 from = 0, to = 10;              // fields
    static i32 made = 0, used = 0;      // static fields
  }
  fn f() {
    i32 a = 1, b = 2;                   // local variables
    const i32 X = 1, Y = 2;             // local constants
  }
  ```
- **Folgerung** (Quelle: Antwort auf O11; Folgerung oben: getrennte Deklarationen von links nach rechts): Bei Feldern
  und globalen Konstanten gilt jede Regel der Spec für jeden Namen einzeln, als stünde er in einer eigenen Deklaration
  an seiner Stelle in der Reihenfolge von links nach rechts. Wo Spec 10.6 von der Zeile eines Felds spricht (*Order and
  starting value*, *Before the line*, *Reading before the line*), ist diese Stelle gemeint. Beispiel: In
  `static i32 a = b + 1, b = 2;` liest der Startwert von `a` das Feld `b` vor dessen Zeile.
- **Folgerung** (Quelle: Spec 14.5, *Named locks*): `threadlocker L1, L2;` hat schon heute mehrere Namen; Spec 14.5
  bleibt dafür unverändert.
- **Folgerung** (Quelle: Spec 6.6, Form `for (T x : a)`; Spec 10.7, Mustervariable in `s instanceof Circle c`; Spec 5.2,
  Parameter): Die Antwort auf O11 betrifft Deklarationen von Variablen, Konstanten und Feldern. Die Variable im Kopf
  eines for-each, eine Mustervariable und ein Parameter bleiben bei einem Namen: `for (i32 x, y : values)` ist ein
  Fehler.
- **Folgerung** (Quelle: Antwort auf O11; Antwort auf N-2, Abschnitt 3): Strang A schreibt die Regel für lokale
  Variablen, lokale Konstanten und Felder und im Pull Request von N3 auch die für globale Konstanten (Spec 5.1, oberste
  Ebene). Für `export` vor einer solchen Deklaration gilt P2 (unten).
- **Besitzer (P2, 19.11.2026):** Jeder Modifikator vor dem Typ einer Deklaration mit mehreren Namen gilt wie der Typ für
  jeden Namen. Das betrifft neben `static` und `const` (O11) jeden Modifikator, den die Spec vor der jeweiligen
  Deklaration erlaubt (heute z.B. `protected`, `export`, `unsafe_static`, `synchronized` und `volatile`). Antwort
  wörtlich "P2 A"; gezeigt: A jeder Modifikator vor dem Typ gilt wie der Typ für jeden Namen / B mehrere Namen nur ohne
  Modifikator oder mit `static` oder `const`, jeder andere Modifikator davor ein Fehler. Gezeigtes Beispiel; nach Option
  A sind alle Zeilen gültig, `LOW` und `HIGH` werden beide exportiert, `hits` und `misses` sind beide `synchronized` und
  `volatile`:

  ```
  export const i32 LOW = 1, HIGH = 9;
  class Counter {
    protected synchronized volatile i64 hits = 0, misses = 0;
    unsafe_static i64 started = 0, stopped = 0;
  }
  fn count() {
    volatile i32 a = 0, b = 0;
  }
  ```

  Strang A schreibt diese Regel in Spec 10.8 (statt eines Satzes *not fixed yet*) und, als einmalige Ausnahme von
  CLAUDE.md 3 (Antwort auf N-2, Abschnitt 3), den einen Satz zu `export` in Spec 12 (Abschnitt 12.2, *Visibility*).

### 5.7 `&&=` und `||=` (Idee 8)

```
fn update(bool ok, bool done) {
  ok &&= ready();                  // ready() runs only when ok is true
  done ||= ready();                // ready() runs only when done is false
}
```

- **Besitzer** (gezeigt am 18.11.2026: "8 &&= und ||= (Kurzschluss offen)"; gewählt in Runde 2): neue
  Verbundzuweisungen `x &&= y;` und `x ||= y;`.
- **Besitzer** (Frage 9 vom 19.11.2026, Antwort "A", wie in 5.3): Kurzschluss: `y` wird bei `&&=` nur ausgewertet, wenn
  `x` `true` ist, bei `||=` nur, wenn `x` `false` ist. Für `x` gilt, wie für jede Verbundzuweisung, F97 (einmal oder
  zweimal). Im gezeigten Beispiel in 5.3 geben `ok &&= check("d", true);` und `done ||= check("e", false);` nichts aus.
- **Folgerung** (Quelle: Spec 4.3, Operanden von `&&` und `||`; Spec 6): `x` und `y` haben den Typ `bool`; sonst ist
  es ein Fehler. Beide sind nur Anweisungen; für `x` gelten die Regeln der linken Seite einer Verbundzuweisung; ob
  `x` einmal oder zweimal ausgewertet wird, hängt an F97.
- **Besitzer (O12, 19.11.2026):** `x` wird nicht geschrieben, wenn `y` nicht ausgewertet wird (wie `x ??= y` bei `x`
  ungleich `null`). Antwort wörtlich "O12 A" (Block C); gezeigt: A `x` wird nicht geschrieben / B `x` wird immer
  geschrieben, auch mit demselben Wert. Sichtbar wird das nur bei Threads (Spec 14.4: ein Schreiben zählt für Data
  Races). Gezeigtes Beispiel; ist `ok` schon `false`, wird `fresh` nicht ausgewertet und `ok` nicht geschrieben:

  ```
  class Flags {
    volatile bool ok = true;
    fn update(bool fresh) { ok &&= fresh; }
  }
  ```

### 5.8 Funktion und Methode mit Ausdruck-Rumpf (Idee 12)

```
fn i32 square(i32 x) => x * x;

class Account {
  i64 balance = 0;
  fn i64 get() => balance;
  synchronized<balance> fn i64 take(i64 n) => n;
}

interface Sized {
  fn i32 size() => 1;              // error: a method with a body in an interface needs default
}
```

- **Besitzer** (gezeigt am 18.11.2026: "12 Funktion/Methode mit Ausdruck-Rumpf 'fn i32 quadrat(i32 x) => x * x;'";
  gewählt in Runde 3): `fn T f(P…) => e;` mit `;` nach `e`.
- **Folgerung** (Quelle: gezeigte Form; Spec 5.2): `fn T f(P…) => e;` bedeutet dasselbe wie
  `fn T f(P…) { return e; }`. Das gilt auch für Methoden mit `override`, `static`, `default`, `synchronized` und für
  generische Funktionen und Methoden.
- **Folgerung** (Quelle: Spec 10.5): Eine Methode mit Ausdruck-Rumpf in einem Interface ohne `default` ist ein Fehler
  (Gegenbeispiel oben); eine abstrakte Methode und eine Interface-Methode ohne Rumpf behalten `;`.
- **Festlegung (FL5):** `main` hat nur die zwei Formen aus Spec 5.3 (mit Block-Rumpf); ein Ausdruck-Rumpf für `main`
  ist ein Fehler; Spec 5.3 bleibt unverändert. Beispiel: `fn i64 main() => 42;` ist ein Fehler. Grund: Spec 5.3
  zeigt beide Formen mit `{ … }`; gezeigt und gewählt war nur "Funktion/Methode" allgemein.
- **Besitzer (O10, 19.11.2026)** (gemeinsam mit 5.5): `fn f(P…) => e;` ohne Rückgabetyp ist erlaubt, wenn `e` ein Aufruf
  ist, und bedeutet dann `fn f(P…) { e; }`; das gilt auch für Methoden. `fn log(str s) => print(s);` ist gültig,
  `fn next(i32 x) => x + 1;` ist ein Fehler.
- **Besitzer (O13, 19.11.2026):** Konstruktor und Destruktor haben immer einen Block; ein Ausdruck-Rumpf `=>` bei einem
  Konstruktor oder Destruktor ist ein Fehler. Antwort wörtlich "O13 A" (Block C); gezeigt: A ein Fehler / B erlaubt,
  `=> e;` bedeutet `{ e; }`. Gezeigtes Beispiel; nach Option A sind die Zeilen mit `Point(f64 v)` und `~Point()` Fehler:

  ```
  class Point {
    f64 x = 0.0;
    Point(f64 v) => init(v);
    ~Point() => log("gone");
    fn init(f64 v) { x = v; }
  }
  ```

### 5.9 Komma im `for`-Kopf (Idee 13)

```
fn reverse(i32[] values) {
  for (i64 i = 0, j = values.length - 1; i < j; i++, j--) {
    i32 t = values[i];
    values[i] = values[j];
    values[j] = t;
  }
}
```

- **Besitzer** (gezeigt am 18.11.2026: "13 Komma im for-Kopf 'for (i32 i = 0, j = n - 1; i < j; i++, j--)'"; gewählt
  in Runde 3): Im ersten Teil steht eine Deklaration mit mehreren Namen, im dritten Teil stehen mehrere Anweisungen
  wie `i++, j--`, getrennt durch `,`.
- **Folgerung** (Quelle: Spec 6, *for*: "The third part may be an assignment, a compound assignment, `x++` or `x--`"):
  Jedes Element der Liste im dritten Teil ist, was der dritte Teil heute allein sein darf: eine Zuweisung, eine
  Verbundzuweisung, `x++` oder `x--`.
- **Folgerung** (Quelle: 5.6; Spec 5.1, *Scope*): Ist der erste Teil eine Deklaration, ist sie eine Deklaration nach
  5.6. Ihre Namen gelten im Rest des Kopfs und im Rumpf.
- **Folgerung** (Quelle: Spec 6, *for*, Punkt 3; Spec 6.3): Nach `continue;` läuft die ganze Liste des dritten Teils;
  die aufgeschobenen Anweisungen des Rumpfs laufen vorher.
- **Folgerung** (Quelle: Wahl 13 vom 18.11.2026; F98 Teil 2): F98 Teil 2 fragt, ob im ersten und dritten Teil ein
  Aufruf stehen darf **und** ob ein Teil mehrere Anweisungen enthalten darf; seine Empfehlung A sagt "ohne Listen mit
  `,`". Die Wahl 13 legt die Listen fest. F98 Teil 2 bleibt offen, nur noch für den Aufruf (auch als Element einer
  Liste: `i++, log(i)`); seine Optionen werden darauf eingeengt. Diese Einengung wird dem Besitzer mit dem Entwurf
  gezeigt; sie ist keine Antwort auf F98 Teil 2.
- **Festlegung (FL3):** Die Elemente des dritten Teils laufen von links nach rechts. Sichtbar bei
  `for (…; …; i = j, j = i + 1)`: `j = i + 1` benutzt das neue `i`. Nach L3 (unten) gilt FL3 erweitert auch für die
  Liste im ersten Teil.
- **Besitzer (O14, 19.11.2026):** Im ersten Teil darf auch ohne Deklaration eine Liste stehen: Zuweisungen,
  Verbundzuweisungen, `x++` und `x--`, getrennt durch `,`, ohne Mischung mit einer Deklaration. Antwort wörtlich "O14 A"
  (Block C); gezeigt: A erlaubt / B als Liste im ersten Teil nur eine Deklaration mit mehreren Namen. Gezeigtes
  Beispiel, nach Option A gültig: `for (i = 0, j = n - 1; i < j; i++, j--)` mit `i` und `j` vorher deklariert. Ein
  Fehler ist `for (i = 0, i32 j = n - 1; i < j; i++, j--)` (Mischung mit einer Deklaration).
- **Besitzer (L3, 09.12.2026):** Die Elemente der Liste im ersten Teil (O14) laufen von links nach rechts, wie die des
  dritten Teils (FL3). Sichtbar bei `for (i = 0, j = i + 1; …; …)`: `j = i + 1` benutzt das neue `i`. Antwort wörtlich
  "Alle Empfehlungen" (09.12.2026, Empfehlung A); gezeigt: A von links nach rechts (FL3 erweitern) / B offen. Damit
  ist FL3 auf die Liste im ersten Teil erweitert (5.19): Für den ersten Teil ist die Reihenfolge die Antwort des
  Besitzers auf L3, für den dritten Teil bleibt sie die Festlegung FL3, die mit der Freigabe dieses Dokuments gilt.
- **Verweis:** Der Aufruf im ersten und dritten Teil ist F98 Teil 2 (bestehend, offen).

### 5.10 Komma nach dem letzten Listenelement (Idee 15)

```
fn literals() {
  i32[] primes = {
    2,
    3,
    5,
  };
  i32[] squares = new i32[3] {$0 = 0, $1 = 1, $2 = 4,};
}

fn i32 add(i32 a, i32 b,) { return a + b; }   // error: only array literals and patterns
```

- **Besitzer** (gezeigt am 18.11.2026: "15 Komma nach letztem Listenelement, offen ob auch Parameter/Argumente";
  gewählt in Runde 3): Nach dem letzten Element einer Liste darf ein `,` stehen.
- **Besitzer** (Frage 4 vom 19.11.2026, Antwort "A"; gezeigt: A nur Array-Literale und Muster / B A und Parameter- und
  Argumentlisten / C B und `<…>`-Listen): Ein `,` nach dem letzten Element steht nur in Array-Literalen (Spec 8) und
  Mustern (Spec 8.3). An jeder anderen Stelle ist es ein Fehler, also auch nach dem letzten Parameter, Argument,
  Typparameter und Typargument. In allen gezeigten Optionen ein Fehler waren außerdem: Fallwerte `case 1, 2,`,
  `implements A, B,`, der letzte Name einer Deklaration mit mehreren Namen `i32 a, b,;`, der dritte Teil eines
  `for`-Kopfs `i++, j--,`, `cast<T>(x,)`, `assert(c, m,)` und `nameof(x,)`.
- **Folgerung** (Quelle: Antwort auf Frage 4, Array-Literal): In verschachtelten Array-Literalen darf jedes innere
  Literal ein `,` am Ende haben: `{{1, 2,}, {3,},}`.
- **Besitzer (O15, 19.11.2026):** Ein `,` ohne Element ist ein Fehler: `i32[] a = {,};` und `i32[] b = {1,,};` sind
  Fehler. Antwort wörtlich "O15 A" (Block C); gezeigt: A ein Fehler / B `{,}` ist erlaubt und bedeutet dasselbe wie
  `{}`, `{1,,}` ist ein Fehler. (Ob `{}` selbst erlaubt ist, ist in Spec 8 schon offen.)

### 5.11 Grenzwerte `i32.min`, `u8.max` (Idee 18)

```
fn limits() {
  i32 a = i32.max;                 // 2147483647
  i64 c = cast<i64>(i32.max) + 1;  // 2147483648
  i64 b = i32.max;                 // error: i32 and i64 are different types
  u8 d = u16.max;                  // error: the type is u16, not u8
  i32 e = i32.foo;                 // error: only min and max
}
```

- **Besitzer** (gezeigt am 18.11.2026: "18 i32.min/u8.max, offen f64.min"; gewählt in Runde 4): `T.min` und `T.max`
  für die Ganzzahltypen `T` ergeben den kleinsten und den größten Wert von `T`.
- **Besitzer** (Frage 10 vom 19.11.2026, Antwort "A"; gezeigt: A Typ `T` / B wie ein Ganzzahl-Literal mit diesem Wert,
  Typ aus der Stelle nach Spec 4.2): `T.min` und `T.max` haben den Typ `T`.
- **Folgerung** (Quelle: Spec 3, Bereichstabelle): Die Werte stehen in der Tabelle von Spec 3.
- **Folgerung** (Quelle: kein neues Schlüsselwort gezeigt, anders als bei `do`; Spec 4.3 und 13.2 und eine
  Testdatei benutzen `min` und `max` als Namen): `min` und `max` bleiben Bezeichner. Nach einem Typ-Schlüsselwort
  stehen nur `.min` und `.max`; `i32.foo` ist ein Fehler. Für `f32` und `f64` gilt O16, für `chr` und `bool` O17.
- **Festlegung (FL4):** `str.min` und `str.max` sind Fehler. Gezeigt und gewählt waren nur die Ganzzahltypen, `str` hat
  keinen kleinsten und keinen größten Wert, und keine Antwort auf O16 bis O19 nennt `str`.
- **Besitzer (O16, 19.11.2026):** `f64.min` ist der kleinste **endliche** Wert von `f64` (−1.7976931348623157E308),
  `f64.max` der größte endliche; ebenso für `f32`. Die Spec benutzt dafür das Wort *finite*. Antwort wörtlich "O16 B"
  (Block D); gezeigt: A ein Fehler / B kleinster und größter endlicher Wert / C `f64.min` der kleinste positive Wert
  (4.9E−324), `f64.max` der größte endliche.
- **Folgerung** (Quelle: Antwort auf Frage 10, "`T.min` und `T.max` haben den Typ `T`"; Antwort auf O16): `f32.min` und
  `f32.max` haben den Typ `f32`, `f64.min` und `f64.max` den Typ `f64`.
- **Besitzer (O17, 19.11.2026):** `chr.min`, `chr.max`, `bool.min` und `bool.max` sind Fehler. Antwort wörtlich "O17 A"
  (Block D); gezeigt: A alle vier sind Fehler / B `chr.min` ist das Zeichen mit dem Wert 0, `chr.max` das mit 65535, bei
  `bool` ein Fehler.
- **Besitzer (O18, 19.11.2026):** `T.min` und `T.max` sind überall erlaubt, wo eine globale Konstante vom Typ `T` stehen
  darf: im Startwert einer globalen Konstante (Spec 5.1), in `T[N]` (Spec 8.1), als `$a` in Mustern (Spec 8.3), als
  Fallwert (Spec 6.4) und in einer Bedingung mit *fixed value* (Spec 8.8). Antwort wörtlich "O18 A" (Block D); gezeigt:
  A erlaubt überall, wo eine globale Konstante vom Typ `T` stehen darf / B an keiner dieser Stellen. Gezeigtes Beispiel;
  nach Option A sind `LIMIT` und `case i32.max` gültig:

  ```
  const i64 LIMIT = cast<i64>(i32.max);
  fn pick(i32 k) {
    switch (k) { case i32.max -> stop(); default -> go(); }
  }
  ```

- **Folgerung** (Quelle: Antwort auf O18; Spec 8.8, *Condition with a fixed value*, nennt heute `.` als Beispiel für
  etwas, das einen *fixed value* ausschließt): Spec 8.8 nennt `T.min` und `T.max` neben den globalen Konstanten eines
  Ganzzahl- oder Gleitkommatyps; der `.` in `T.min` und `T.max` schließt den *fixed value* nicht aus. Beispiel: Die
  Bedingung in `while (i32.max > 0) { … }` hat einen *fixed value*.
- **Folgerung** (Quelle: Antwort auf O18; Spec 8.4, *fixed at compile time*, worauf Spec 6.4 *Case values* verweist):
  Spec 8.4 nennt `T.min` und `T.max` neben den globalen Konstanten.
- **Folgerung** (Quelle: Antworten auf O18 und O25; Antwort auf N-2, Abschnitt 3): Spec 5.1 (*Global constants*, oberste
  Ebene) zählt abschließend auf, woraus der Startwert einer globalen Konstante bestehen darf ("literals, global
  constants, casts, parentheses and operators"). Strang A ergänzt dort im Pull Request von N3 `T.min`, `T.max` und
  `nameof(…)` (O25).
- **Besitzer (O19, 19.11.2026):** `D.min` und `D.max` für einen Typparameter `D` mit `primitive_num` (Spec 19) sind
  Fehler. Antwort wörtlich "O19 B" (Block D); gezeigt: A erlaubt, in jeder Bindung der Wert des gebundenen Typs / B ein
  Fehler. Beispiel: `fn <primitive_num D> D top() { return D.max; }` ist ein Fehler.
- **Folgerung** (Quelle: Wahl 18, `T.min` und `T.max` für die Ganzzahltypen; Antworten auf O16, O17 und O19): `T.min`
  und `T.max` gibt es nur für die Ganzzahltypen, `f32` und `f64`. Ein Typparameter ist keiner dieser Typen; `T.min` und
  `T.max` sind daher für jeden Typparameter `T` ein Fehler, mit jeder Einschränkung.
### 5.12 `!instanceof` (Idee 19)

```
fn draw(Shape s) {
  if (s !instanceof Circle c) {
    return;
  }
  use(c.radius);                   // c is visible: the test was surely true here
  Circle d = cast<Circle>(s);      // error: no downcast case of section 10.7 applies
}
```

- **Besitzer** (gezeigt am 18.11.2026: "19 's !instanceof Kreis k' = !(s instanceof Kreis k), Bindung danach sichtbar
  wie F140-Antwort B"; gewählt in Runde 4): `x !instanceof T c` bedeutet `!(x instanceof T c)`; `c` ist danach dort
  sichtbar, wo der Test nach Spec 10.7 sicher `true` war, z.B. nach `if (s !instanceof Circle c) { return; }`.
- **Folgerung** (Quelle: gezeigte Bedeutung `!(…)`; Spec 10.7, *Way of `true`*): Spec 10.7 (*Way of `true`*)
  bekommt `x !instanceof T c` neben `!(x instanceof T c)`; beide geben den *way of `true`* für den Wert `false`.
- **Folgerung** (Quelle: gezeigte Bedeutung `!(…)`; Spec 10.7): `!instanceof` steht auch ohne Variable
  (`s !instanceof Circle`). Es gelten dieselben Fehler wie bei `instanceof` (nicht verwandte Klassen, linker Operand
  ohne Klassentyp); was `null !instanceof T` ergibt, hängt an F125 Teil 1.
- **Folgerung** (Folgerung des Bauenden; Quelle Spec 7.1): `!instanceof` steht auf Stufe 5 wie `instanceof`, so dass
  `s !instanceof Circle c && b` als `(s !instanceof Circle c) && b` gruppiert.
- **Folgerung** (Quelle: Spec 10.7, die Downcast-Fälle 1 und 2 verlangen wörtlich `x instanceof T`): Die
  Downcast-Fälle gelten nicht für `!instanceof`, wie sie für `!(x instanceof T)` nicht gelten (Gegenbeispiel `d`
  oben); man nimmt die Mustervariable.
- **Folgerung** (Quelle: gezeigte Form als Operator): `!instanceof` ist nur ein Operator; Typmuster nach `case`
  bleiben unverändert.
- **Besitzer (O20, 19.11.2026):** `!instanceof` sind die zwei Tokens `!` und `instanceof`; dazwischen darf Leerraum
  stehen. Antwort wörtlich "O20 B" (Block D; die Empfehlung war A); gezeigt: A ein Token ohne Leerraum,
  `s ! instanceof Circle` ist ein Fehler / B die Tokens `!` und `instanceof`, Leerraum dazwischen ist erlaubt. Beispiel:
  `s ! instanceof Circle` bedeutet dasselbe wie `s !instanceof Circle`.
- **Folgerung** (Quelle: Antwort auf O20; Spec 2.1: zwischen zwei Tokens dürfen Leerraum und Kommentare stehen): Spec
  2.9 bekommt kein Token `!instanceof`. Zwischen `!` und `instanceof` dürfen wie zwischen zwei beliebigen Tokens
  Leerraum, Zeilenumbrüche und Kommentare stehen: `s !/* c */instanceof Circle` ist gültig.
- **Folgerung** (Quelle: Antwort auf O20; Spec 7.1, Stufe 2: ein Präfix gilt für den Ausdruck nach ihm): Nur ein `!` an
  der Stelle eines zweistelligen Operators, also direkt nach einem vollständigen Operanden, bildet mit dem folgenden
  `instanceof` den Operator `!instanceof`. Ein `!` am Anfang eines Operanden bleibt das Präfix `!`:
  `!s instanceof Circle` ist `(!s) instanceof Circle` und ein Fehler (`!` verlangt einen Operanden vom Typ `bool`).

### 5.13 `break` aus einem benannten Block (Idee 23)

```
fn find(i32[] values, i32 target) {
search: {
    for (i64 i = 0; i < values.length; i++) {
      if (values[i] == target) {
        break search;              // leaves the block search
      }
    }
    print("not found");
  }
  print("done");
}

fn nested(bool a, bool b) {
test:
  if (a) {
    if (b) {
      break test;                  // error: test stands in front of an if, not of a loop or a block
    }
  }
}
```

- **Besitzer** (gezeigt am 18.11.2026: "23 break aus benanntem Block (6.2 erlaubt Label heute nur vor Schleifen)";
  gewählt in Runde 5): `break name;` darf einen benannten Block verlassen.
- **Besitzer** (Frage 3 vom 19.11.2026, Antwort "A ein Block aus {} kann auch ohne label stehen"; gezeigt: A nur ein
  alleinstehender Block `name: { … }` und wie bisher Schleifen / B jede Anweisung, die einen Block enthält / C wie A,
  ein alleinstehender Block aber nur mit Label): `break name;` bezieht sich auf eine Schleife (wie bisher) oder auf
  einen alleinstehenden Block, vor dem das Label `name:` direkt steht. Vor jeder anderen Anweisung außer `switch` und
  `match` (z.B. `if`, `with`, `synchronized`) ist ein solches `break name;` ein Fehler (`nested` oben). Für `switch`
  und `match` bleibt F137 Teil 13 (gezeigt in Option A: "F137 T13 bleibt eigene Frage"). Den Satz zum Block ohne
  Label behandelt 5.16.
- **Folgerung** (Quelle: Spec 6, 6.2: `continue` braucht eine Schleife): `continue name;` mit dem Label eines Blocks
  ist ein Fehler. (Gezeigt in allen Optionen.)
- **Folgerung** (Quelle: Spec 6, `break;` ohne Label): `break;` ohne Label beendet nie einen benannten Block.
  (Gezeigt in allen Optionen.)
- **Folgerung** (Quelle: Spec 6.2, "must enclose"): Der benannte Block muss das `break` umgeben; sonst ist es ein
  Fehler. Ob ein `break` im Rumpf eines Lambdas einen Block außerhalb verlassen kann, hängt an Spec 13.2 und F117
  Teil 2.
- **Folgerung** (Quelle: Spec 6.2, "ends that loop, together with every loop inside it"): `break name;` beendet den
  Block zusammen mit jeder Anweisung darin, die das `break` umgibt.
- **Folgerung** (Quelle: Spec 6.3, *Several blocks*; Spec 14.3, Sperren werden auf jedem Weg aus dem Block frei):
  Beim Verlassen laufen die aufgeschobenen Anweisungen jedes verlassenen Blocks, und Sperren verlassener
  `synchronized`-Blöcke werden frei.
- **Folgerung** (Quelle: Spec 6.3, *Leaving a deferred statement*; Spec 7.6): `break name;` aus einer aufgeschobenen
  Anweisung nach außen ist ein Fehler; in `switch`- und `match`-Ausdrücken gelten die Regeln von Spec 7.6.
- **Folgerung** (Quelle: Spec 11.4, "these statements behave in it as in any other block"): Spec 11.4 sagt heute
  "`break` and `continue` refer to a loop around the `with` block, or to a loop inside it". Der Satz wird erweitert:
  `break name;` darf sich auch auf einen benannten Block um den `with`-Block oder in ihm beziehen.
- **Verweis:** F98 Teil 3 (Block allein) ist mit dieser Antwort teilweise beantwortet; vollständig in 5.16.

### 5.14 `const` in for-each (Idee 24)

```
fn sum(i32[] values) {
  i32 total = 0;
  for (const i32 x : values) {
    total += x;
    x = 0;                         // error: x is a constant
  }
}
```

- **Besitzer** (gezeigt am 18.11.2026: "24 const in for-each 'for (const i32 x : werte)'"; gewählt in Runde 5):
  `for (const T x : a)`.
- **Folgerung** (Quelle: Spec 5.1, lokale Konstante): `x` ist je Durchlauf eine lokale Konstante. Zuweisung,
  Verbundzuweisung, `x++` und `x--` an `x` sind Fehler.
- **Folgerung** (Quelle: Spec 6.6, Kopie-Form, *Order*): Sonst gilt die Kopie-Form: `x` bekommt am Anfang jedes
  Durchlaufs eine Kopie des Elements. Die Form ist auch über einem *constant owned array* und einem `str` erlaubt.
- **Folgerung** (Quelle: Spec 5.1, "A local constant only guarantees that its value does not change after its
  declaration"; Spec 6, *Left side*): Bei Elementen vom Typ einer Klasse ist `x.f = 1;` erlaubt.
- **Folgerung** (Quelle: Spec 13.1; F139 Teil 3): Ob `ref x` erlaubt ist, hängt an Spec 13.1 (*not fixed yet*:
  Konstante nach `ref`); ob der Typ genau der Elementtyp sein muss, an F139 Teil 3.
- **Besitzer (O21, 19.11.2026):** `const` mit der `&`-Form ist ein Fehler: `for (const &i32 x : values) { … }` ist ein
  Fehler. Antwort wörtlich "O21 A" (Block E); gezeigt: A ein Fehler / B erlaubt, `x` steht für das Element und darf
  nicht geschrieben werden.

### 5.15 `nameof` (Idee 31)

```
fn report(i64 balance) {
  str label = nameof(balance);     // "balance"
}
```

- **Besitzer** (gezeigt am 18.11.2026: "31 nameof(saldo) -> "saldo""; gewählt in Runde 6 mit "31 klingt gut, darüber
  habe ich auch schon nachgedacht."): `nameof(n)` ergibt einen `str` mit dem Text des Namens `n`, z.B.
  `nameof(saldo)` ergibt `"saldo"`.
- **Folgerung** (Quelle: gezeigte Form `nameof(saldo)`, `saldo` ist der Name einer Variable): Der Name einer lokalen
  Variable oder eines Parameters ist als Operand erlaubt. Welche Operanden außerdem erlaubt sind, sagt O22.
- **Folgerung** (Folgerung des Bauenden; Quelle: gezeigte Form, das Ergebnis ist der Name, nicht der Wert): Der Operand
  wird nicht ausgewertet. `nameof(n)` ist kein *access* (Spec 8.7) und keine Benutzung des Operanden im Sinne von Spec
  8.7 und 8.8; wie `nameof(…)` in einer Bedingung zählt, sagt P3 d (unten).
- **Besitzer (O22, 19.11.2026):** Als Operand ist ein einzelner Name erlaubt, der an der Stelle eine Deklaration
  bezeichnet (Variable, Konstante, Parameter, Feld, Methode, Funktion, Klasse, Interface), und ein qualifizierter Name
  aus Namen mit `.` dazwischen (`a.b`, auch `a.b.c`). Das Ergebnis ist der Text des letzten Teils: `nameof(a.balance)`
  ergibt `"balance"`, `nameof(a.b.c)` ergibt `"c"`. Antwort in Block E wörtlich "O22 Alles gültig." (gezeigt:
  `nameof(Account)`, `nameof(a.balance)`, `nameof(f)`; Optionen: A nur ein einzelner Name / B A und `a.b`, das Ergebnis
  ist der Text des letzten Teils / C A und `a.b`, das Ergebnis ist der ganze Text). Auf die Restfrage nach dem Ergebnis
  (gezeigt: `"balance"`, empfohlen, oder `"a.balance"`) wörtlich `"balance"`. Damit gilt Option B. Die Liste der
  Deklarationen ist abschließend (L2 a, unten); zu `this` als erstem Teil siehe P3 a, zu einem Modul als erstem Teil L4.
- **Folgerung** (Quelle: Antworten auf O22 und O23): Jeder Teil eines qualifizierten Namens muss etwas bezeichnen; sonst
  ist es ein Fehler. Beispiel: `nameof(a.missing)` ist ein Fehler, wenn die Klasse von `a` kein Mitglied `missing` hat.
- **Folgerung** (Quelle: Antworten auf O22, P3 a und L4; keine gezeigte Option erlaubte mehr): Ein Operand, der weder
  ein Name noch Namen mit `.` dazwischen ist, ist ein Fehler; als erster Teil sind außerdem `this` (P3 a) und ein Modul
  (L4) erlaubt. Fehler sind z.B. `nameof(f().x)`, `nameof(a[0])` und `nameof(i32.max)` (`i32` ist ein Schlüsselwort,
  kein Name, und anders als `this` von keiner Antwort erlaubt).
- **Besitzer (L4, 09.12.2026):** Nach `import "geometry/point.ipp";` ist `nameof(point.Point)` erlaubt; das Ergebnis ist
  der Text des letzten Teils, `"Point"`. Der erste Teil eines qualifizierten Namens darf also ein Modul nennen. Antwort
  wörtlich "Alle Empfehlungen" (09.12.2026, Empfehlung A); gezeigt: A erlaubt, das Ergebnis ist der letzte Teil / B ein
  Fehler.
- **Folgerung** (Quelle: Antwort auf L4; Spec 12.3, *Short names and qualification*): Der erste Teil steht so, wie Spec
  12.3 eine Deklaration eines als Ganzes importierten Moduls in Ausdrücken nennt: mit dem *short name* des Imports (ohne
  `as` der Dateiname ohne `.ipp`, im Beispiel `point`; mit `as name` der Name `name`). Für jeden Teil gelten die
  Folgerung zu O22 und O23 (er muss etwas bezeichnen) und L2.
- **Folgerung** (Quelle: Antworten auf O22, P3 a, L2 a und L4): "Erster Teil" meint den ersten Teil eines Namens mit
  mindestens zwei Teilen. `nameof(this)` und `nameof(point)` (`point` ein importiertes Modul wie in L4) ohne weiteren
  Teil sind Fehler: `this` ist kein Name, und ein Modul steht nicht in der Liste aus O22, die nach L2 a abschließend
  ist.
- **Besitzer (P3, 19.11.2026):** Für den Operanden von `nameof` zählt nur sein Name, er wird nie ausgewertet: a) `this`
  als erster Teil ist erlaubt; b) der Name einer Klasse vor einem Instanzmitglied ist erlaubt; c)
  `nameof(values.length)` (`length` eines Arrays, Spec 8) ist ein Fehler; d) `nameof(x)` zählt in einer Bedingung für
  Spec 8.8 (*may restrict paths*) wie ein String-Literal (im gezeigten Beispiel ist `x` ein Parameter). Antwort wörtlich
  "P3a A", "P3b A", "P3c A", "P3d A"; gezeigt: a) A erlaubt / B Fehler, weil `this` ein Schlüsselwort ist; b) A erlaubt
  / B Fehler wie beim Zugriff `Account.balance` (Spec 10.6, *Reaching*); c) A Fehler / B erlaubt, das Ergebnis ist
  `"length"`; d) A wie ein String-Literal / B `x` zählt als lokale Variable, die Bedingung schränkt keine Wege ein.
  Gezeigtes Beispiel (`Account` ist eine Klasse mit dem Instanzfeld `balance`); nach Option A ergeben a) und b)
  `"balance"`, c) ist ein Fehler, und die Bedingung in d) zählt wie eine Bedingung mit einem String-Literal an der
  Stelle von `nameof(x)`:

  ```
  class Account {
    i64 balance = 0;
    fn str field() { return nameof(this.balance); }   // a)
  }

  fn names(i32[] values, i32 x) {
    str b = nameof(Account.balance);                  // b)
    str c = nameof(values.length);                    // c)
    if (nameof(x) == "x") { print(c); }               // d)
  }
  ```
- **Folgerung** (Quelle: Antwort auf P3, "nur sein Name zählt"; Antwort auf O25, "wie ein String-Literal"): Jedes
  `nameof(…)` zählt in einer Bedingung wie ein String-Literal, mit jedem erlaubten Operanden (lokale Variable,
  Parameter, Feld, qualifizierter Name).
- **Besitzer (L2, 09.12.2026):** a) Die Liste aus O22 ist abschließend: Ein Name im Operanden darf nur eine Variable,
  eine Konstante, einen Parameter, ein Feld, eine Methode, eine Funktion, eine Klasse oder ein Interface bezeichnen; als
  erster Teil kommen nur `this` (P3 a) und ein Modul (L4) hinzu. Ein Typparameter, eine eingebaute Funktion (Spec 17),
  eine benannte Sperre (`threadlocker`, Spec 14.5) und ein Label sind Fehler. b) Die Sichtbarkeit (Spec 10.2) zählt
  nicht: `nameof(acc.secret)` mit einem `protected` Feld `secret` ist auch an einer Stelle erlaubt, an der `secret` nach
  Spec 10.2 nicht sichtbar ist. Antwort wörtlich "Alle Empfehlungen" (09.12.2026, Empfehlungen a) A und b) A); gezeigt:
  a) Typparameter, eingebaute Funktion, benannte Sperre, Label: A alle Fehler (die Liste aus O22 ist abschließend) / B
  erlaubt außer Label; b) Sichtbarkeit: A zählt nicht / B Fehler.
- **Folgerung** (Quelle: Antwort auf L2 a; Spec 8.4 und 8.5: `a.length` und `s.length` sind kein Feld):
  `nameof(s.length)` mit einem `s` vom Typ `str` ist wie `nameof(values.length)` (P3 c) ein Fehler.
- **Besitzer (Q2, 09.12.2026):** `nameof(point.hidden)` (`point` ein importiertes Modul wie in L4) ist erlaubt, auch
  wenn `hidden` in `point` nicht exportiert ist (Spec 12.2); das Ergebnis ist `"hidden"`. Wie bei L2 b zählt nur der
  Name. Antwort wörtlich "Q2 A", nachdem der Besitzer gefragt hatte "Was steht bei L2b?" und L2 b im Wortlaut gezeigt
  bekommen hatte; gezeigt: A erlaubt, das Ergebnis ist `"hidden"`, nur der Name zählt / B ein Fehler; Empfehlung A.
- **Folgerung** (Quelle: Antworten auf L2 b und Q2): Für `nameof` zählt die Sichtbarkeit weder nach Spec 10.2 noch
  nach Spec 12.2. Ein Name, der an der Stelle nur wegen seiner Sichtbarkeit nicht genannt werden dürfte, bezeichnet in
  `nameof` trotzdem seine Deklaration (O22).
- **Besitzer (O23, 19.11.2026):** Ein Name, der an der Stelle nichts bezeichnet, ist in `nameof` ein Fehler:
  `str s = nameof(missing);` ohne Deklaration `missing` ist ein Fehler. Antwort wörtlich "O23 A" (Block E); gezeigt: A
  ein Fehler / B erlaubt, das Ergebnis ist `"missing"`.
- **Besitzer (O24, 19.11.2026):** `nameof` ist ein Schlüsselwort (reserviert, Spec 2.3); `i32 nameof = 1;` in einem
  Rumpf ist ein Fehler. Antwort wörtlich "O24 A" (Block E); gezeigt: A Schlüsselwort / B kein Schlüsselwort, nur
  `nameof(` an der Stelle eines Ausdrucks hat die neue Bedeutung.
- **Besitzer (O25, 19.11.2026):** `nameof(n)` ist an Stellen, die einen beim Übersetzen festen Wert verlangen, erlaubt
  wie ein String-Literal: im Startwert einer globalen Konstante und als Fallwert eines `switch` über `str`. Beispiel:
  `case nameof(balance) -> …` ist gültig. Antwort wörtlich "O25 A" (Block E); gezeigt: A erlaubt wie ein String-Literal
  / B nicht erlaubt. Für den Startwert einer globalen Konstante ergänzt Strang A Spec 5.1 (5.11).

### 5.16 Block allein und einzelnes `;` (F98 Teil 3)

```
fn i32 countDown(i32 n) {
  n--;;                            // info: the second ; is an empty statement
  {
    i32 t = n * 2;                 // t is valid only in this block
  }
  return n;
}
```

F98 Teil 3 fragt, ob ein Block `{ … }` für sich als Anweisung stehen darf und ob ein einzelnes `;` als leere
Anweisung stehen darf (Optionen: A Block ja, `;` nein / B beides ja / C beides nein). Mit den Antworten vom
19.11.2026 ist F98 Teil 3 beantwortet. Spec 6 ersetzt im Satz "Whether an expression other than a call may stand as a
statement, …, and whether a block or a single `;` may stand as a statement of its own, is not fixed yet." nur den Teil
"and whether a block or a single `;` may stand as a statement of its own" durch Regeln; der Teil zu F98 Teil 1 bleibt.

- **Besitzer** (Frage 3 vom 19.11.2026, Zusatz zur Antwort "A": "ein Block aus {} kann auch ohne label stehen"): Ein
  Block steht als Anweisung für sich, mit oder ohne Label.
- **Besitzer** (Frage 11 vom 19.11.2026, gezeigt: A einzelnes `;` ein Fehler / B erlaubt; Antwort wörtlich "B es soll
  nur eine info geben vom compiler. Kein warning und kein error bei ;"): Ein einzelnes `;` steht als leere Anweisung.
  Der Compiler gibt dafür eine Info (5.17), keine Warnung und keinen Fehler.
- **Folgerung** (Quelle: Antworten auf Frage 3 und 11): F98 Teil 3 bekommt die Antwortzeile "B" vom 19.11.2026 mit dem
  Zusatz, dass ein einzelnes `;` eine Info gibt.
- **Folgerung** (Quelle: Spec 6, "A block is `{`, any number of statements and `}`"; Spec 5.1; Spec 6.3): Ein Block
  allein ist ein Block im Sinne von Spec 6: Seine Namen gelten bis zu seinem `}`, und seine aufgeschobenen
  Anweisungen laufen, wenn er verlassen wird.
- **Folgerung** (Quelle: Spec 6, Syntax der Anweisungen): Ein `;`, das eine andere Anweisung beendet, die beiden `;`
  im Kopf von `for`, und das `;` nach `} while (c)` (5.2) sind keine leeren Anweisungen. Im Beispiel ist nur das
  zweite `;` nach `n--` eine leere Anweisung.
- **Folgerung** (Quelle: Spec 6, *Parentheses and braces*: der Rumpf von `if`, `else`, `while` und `for` ist ein
  Block; 5.2): Die Antwort auf Frage 11 gilt für ein einzelnes `;` an einer Stelle, an der eine Anweisung stehen darf,
  z.B. das zweite `;` in `n--;;`. An der Stelle eines Rumpfs bleibt ein einzelnes `;` ein Fehler, weil der Rumpf ein
  Block sein muss. Eines der mit Frage 11 gezeigten Beispiele hatte ein `;` an der Stelle des Rumpfs einer
  `while`-Schleife; das wurde dem Besitzer am 19.11.2026 mit Nachfrage 13 berichtigt.
- **Folgerung** (Quelle: keine Regel der Spec gibt eine Meldung dafür): Ein Block allein gibt keine Info und keine
  Warnung, auch wenn er leer ist.
- **Besitzer (O26, 19.11.2026):** Ein einzelnes `;` ist auch außerhalb eines Rumpfs erlaubt, also auf oberster Ebene und
  in einem Klassen- oder Interface-Rumpf; der Compiler gibt dafür eine Info wie bei der leeren Anweisung. Antwort
  wörtlich "O26 B" (Block E); gezeigt: A ein Fehler, das einzelne `;` ist nur als Anweisung erlaubt / B erlaubt, der
  Compiler gibt eine Info. Gezeigtes Beispiel, mit den Marken nach 5.17:

  ```
  fn f() { };                      // info: a single ; at the top level, after a function
  class K {
    i32 n = 0;;                    // info: a single ; in a class body
  }
  ```
- **Folgerung** (Quelle: Antwort auf O26; Spec 5.1 und 10.1, Form der Deklarationen): Ein `;`, das eine Deklaration
  beendet (z.B. `i32 n = 0;`, eine Methode ohne Rumpf, eine Methode mit Ausdruck-Rumpf nach 5.8), ist kein einzelnes
  `;`. Im Beispiel gibt das `;` nach `}` eine Info und das zweite `;` nach `i32 n = 0`.
- **Folgerung** (Quelle: Antwort auf O26; Antwort auf N-2, Abschnitt 3): Strang A schreibt die Regel im Pull Request von
  N3 in Spec 5.1 (oberste Ebene) und in Spec 10 (Klassen- und Interface-Rümpfe).

### 5.17 Meldungsart Info

Die Spec im Stand von `ipp-m0-a` vom 09.12.2026 kennt zwei Meldungen beim Übersetzen: *is an error* und *gives a
warning* (Spec 0.1), mit den Marken `// error: …` und `// warning: …` in Beispielen (Spec 0.3); Spec 20 gibt es dort
noch nicht. Der Compiler kennt eine dritte Art: `org.example.compiler.common.Diagnostic.Severity.INFO`, gemeldet über
`DiagnosticReporter.info(…)`. Die Meldungsart Info kommt mit PR #14 von Strang B (M0.12) in die Spec, nicht mit N3. N3
setzt den Merge von PR #14 voraus und verlangt eine Info an zwei Stellen: beim einzelnen `;` (5.16) und beim linken
Operanden von `??`, der nach L1 beim Übersetzen fest ist (5.3).

- **Besitzer** (Review-Frage 6 zu PR #14 vom 09.12.2026, Antwort "A"; gezeigt: A jetzt mit M0.12: Spec 20
  error/warning/info, Testmarke, Info für toten Code nach F74, Name der Flagge offen (F208) / B nur die Meldungsart
  jetzt, toter Code später / C alles mit N3): Strang B legt mit M0.12 (PR #14) die Meldungsart Info in Spec 20 an
  (error, warning, info), dazu die Testmarke. In der Frage war die Testmarke als `// info:` gezeigt; festgelegt ist seit
  19.11.2026 `// expect-info` (Nachfrage 16, unten), und so steht sie im Kommentar zu PR #14.
- **Folgerung** (Quelle: Antworten auf Review-Frage 6, M1 und Q1): N3 legt die Meldungsart nicht selbst an und ändert
  Spec 20 nicht. Spec 0.1 und Spec 0.3 ergänzt N3 nur, soweit PR #14 dort keine feste Formulierung bzw. keine
  Kennzeichnung für eine Info bringt (Q1 und M1, unten). Die Umsetzung von N3 setzt den Merge von PR #14 voraus
  (Abschnitt 3).
- **Besitzer** (Frage 12 vom 19.11.2026, wörtlich "Es gibt eine Info, die habe ich auch geschrieben, sie fehlt in der
  Spec"; Hintergrund): Die Info ist eine bestehende Meldungsart des Compilers; sie fehlt in der Spec.
- **Besitzer** (Frage 11, 5.16; O3, P1 und L1, 5.3; O26, 5.16): Der Compiler gibt eine Info für ein einzelnes `;`, auch
  außerhalb eines Rumpfs, und für einen linken Operanden von `??`, der nach L1 beim Übersetzen fest ist.
- **Besitzer** (Nachfrage 14 vom 19.11.2026, Antwort "A"; Hintergrund; gezeigt: Die Javadoc von `Severity.INFO`
  beschreibt heute nur eine "Zusatzinformation zu einer vorherigen Meldung, z.B. 'erste Deklaration war hier'", die Info
  zum einzelnen `;` stünde aber allein; Option A: eine Info darf allein stehen, die Javadoc wird ergänzt): Eine Info
  darf allein stehen, nicht nur als Zusatz zu einer vorherigen Meldung. Die Javadoc von `Severity.INFO` wird ergänzt.
- **Folgerung** (Quelle: Antwort auf Nachfrage 14): Die ergänzte Javadoc sagt, dass eine Info auch eine eigene Meldung
  ist, wie Spec 20 sie nach PR #14 nennt.
- **Folgerung** (Quelle: Antwort auf Review-Frage 6): Die Vorschläge vom 19.11.2026 zu Spec 0.1 (feste Formulierung
  *gives an info* mit *Clarification*) und zu Spec 0.3 (Marke `// info: …` in Beispielen der Spec) entfallen als
  Vorschläge. N3 benutzt die Formulierung und die Kennzeichnung einer Info in Beispielen, die nach dem Merge von PR #14
  in der Spec stehen. Fehlt danach eine von beiden, ergänzt N3 sie nach den Antworten auf Q1 (Spec 0.1) und M1 (Spec
  0.3), unten.
- **Besitzer (M1, 09.12.2026):** In den Beispielen der Spec wird eine Info gleich gekennzeichnet wie ein Fehler und
  eine Warnung: mit dem Kommentar `// info: …` (Spec 0.3, Liste *Comments in examples*, neben `// error: …` und
  `// warning: …`); der Text nach `info:` erklärt den Grund und ist nicht die Meldung des Compilers. Legt PR #14 diese
  Marke nicht schon an, ergänzt N3 sie in Spec 0.3. Antwort wörtlich "info error und warning gleich."; gezeigt: A mit
  `// info: …` wie `// error:` und `// warning:` / B ohne Marke, nur im Text; Empfehlung A.
- **Besitzer (Q1, 09.12.2026):** Bringt PR #14 in Spec 0.1 (*Fixed Formulations*) keine feste Formulierung für eine
  Info, ergänzt N3 dort *gives an info*, wie N3 nach M1 die Marke in Spec 0.3 ergänzt. Spec 0.1 nennt im Stand von
  `ipp-m0-a` vom 09.12.2026 *is an error* und *gives a warning* (oben). Antwort wörtlich "Q1 A"; gezeigt: A N3 ergänzt
  *gives an info* in Spec 0.1 / B warten auf Strang B / C keine feste Formulierung; Empfehlung A.
- **Folgerung** (Quelle: Antwort auf Frage 11, "Kein warning"): Eine Info ist keine Warnung. Regeln über Warnungen (z.B.
  Entwurf 3.1, "Jede Warnung der Spec wird … mit `// expect-warning` getestet") gelten für sie nicht; wie eine Info
  getestet wird, regelt die Antwort auf Nachfrage 16 (unten).
- **Folgerung** (Quelle: Antwort auf Nachfrage 14; CLAUDE.md 2.1, das Gegenstück wird an die Spec angepasst): Es ändert
  sich nur die Javadoc; der Code des Compilers kennt die Info schon (`DiagnosticReporter.info(…)`).
- **Folgerung** (Quelle: Antwort auf Review-Frage 6; CLAUDE.md 3): Wie eine Info ausgegeben wird und ob eine Option des
  Compilers Infos abschaltet oder anders behandelt, regelt Spec 20 (PR #14; Name der Flagge: F208). N3 ändert Spec 20
  nicht.
- **Besitzer** (Nachfrage 16 vom 19.11.2026, Antwort wörtlich "A Das ist Teil der Spec natürlich muss getestet werden ob
  ein feature/definition der Spec richtig funktioniert."; gezeigt: A neue Marke `// expect-info` wie
  `// expect-warning`, Entwurf 7, Test-README und `IppSourceFileTest` werden ergänzt / B keine Marke, Infos werden in
  Tests nicht geprüft): Testdateien bekommen die Marke `// expect-info`; sie steht wie `// expect-warning` auf der Zeile
  vor der Zeile, für die der Compiler mindestens eine Info gibt. Die Info wird getestet. Die Marke kommt mit PR #14
  (Spec 20, Test-README `src/test/resources/ipp/README.md`); was danach noch fehlt, ergänzt N3 (Abschnitt 8, Punkt 6).
  Beispiel einer Testdatei:

  ```
  // stage: M4
  fn i64 main() {
    i64 n = 1;
    // expect-info
    n--;;
    return n;
  }
  ```
- **Folgerung** (Quelle: Entwurf 3.2, Regel 7: Testdateien benutzen `// expect-error` und `// expect-warning`, nicht die
  Marken der Spec): Testdateien benutzen `// expect-info`, nicht die Kennzeichnung einer Info in Beispielen der Spec.
- **Folgerung** (Quelle: Antwort auf Nachfrage 16; Entwurf 3.1 für Warnungen): Jede Info der Spec bekommt einen Test mit
  `// expect-info`.

### 5.18 Nachtrag zu N2: Methode mit Sperrliste und Methoden-Sperre (Spec 14.5, F141)

```
class Account {
  i64 balance = 0;
  i64 fee = 0;
  synchronized<balance> fn pay(i64 n) { balance -= n; fee += 1; }
}
```

Spec 14.5 sagt heute (*Lock list*): "each call of a method with a lock list takes exactly the locks that the list
names, and no method lock". Das folgt der Festlegung vom 18.11.2026 "Eine Methode mit Liste sperrt genau, was in der
Liste steht" (Entwurf switch-match 5.6; F141 Teil 5, Punkt 2), die mit der Begründung vorgelegt wurde, die
Methoden-Sperre ändere nichts am Verhalten. Die Prüfung von N2 (Fund 4) hat gezeigt, dass das nach Spec 14.4 nicht
mehr stimmt: Zwei Zugriffe unter derselben Methoden-Sperre sind kein Data Race, und `fee` steht nicht in der Liste.
Gezeigt: A wie heute, keine Methoden-Sperre / B eine Methode mit Liste nimmt zusätzlich ihre Methoden-Sperre.

- **Besitzer** (Frage 5 vom 19.11.2026, Antwort wörtlich "B (Gilt ohne static logischerweise pro instanz) also
  accountA.pay(12); accountB.pay(34) sperren sich selbst aber nicht gegenseitig."): Eine Methode mit Sperrliste nimmt
  zusätzlich ihre Methoden-Sperre, bei einer Instanzmethode je Objekt. `a.pay(5)` und `a.pay(7)` für dasselbe Objekt
  `a` warten aufeinander; Aufrufe für zwei verschiedene Objekte nicht über die Methoden-Sperre.
- **Folgerung** (Quelle: Spec 14.5, *Method lock*: "an instance method one per object, a static method one for its
  class"): Bei einer `static`-Methode mit Sperrliste ist es die Methoden-Sperre der Klasse. Das ist keine offene
  Frage.
- **Folgerung** (Quelle: Antwort auf Frage 5): Der Satz in Spec 14.5 (*Lock list*) wird geändert: Jeder Aufruf nimmt
  die Sperren der Liste und die Methoden-Sperre der Methode. Ebenso wird *Method lock* geändert, das heute nur von
  einer Methode "declared with `synchronized` without a lock list" spricht: Jede `synchronized`-Methode, mit oder ohne
  Sperrliste, hat eine Methoden-Sperre. Der erste Punkt der Liste *Not fixed yet* in Spec 14.5 ("whether two calls of
  a method wait for each other when its lock list takes no lock") entfällt (F141 Teil 6, FL6 unten). Die Festlegung
  in F141 Teil 5, Punkt 2 ist damit ersetzt; F141 bekommt einen neuen Teil (nächste freie Teilnummer) mit den Optionen
  A und B und der Antwortzeile "B" vom 19.11.2026, und Teil 5, Punkt 2 verweist darauf.
- **Folgerung** (Quelle: Spec 14.4, Ausnahme für Zugriffe unter derselben Methoden-Sperre): Im Beispiel ist
  `fee += 1` in zwei Aufrufen `a.pay(…)` für dasselbe Objekt kein Data Race, wie bei `synchronized fn pay`.
- **Folgerung** (Quelle: F141 Teil 5, Punkt 4, und Spec 14.5, *Taking and releasing*): Die Methoden-Sperre wird mit
  den anderen Sperren des Aufrufs in der festen Reihenfolge von Spec 14.3 genommen und auf jedem Weg aus der Methode
  freigegeben.
- **Festlegung (FL6):** Eine Sperrliste, die nichts sperrt (z.B. `synchronized<this>` in einer Klasse nur mit
  `const`-Feldern), ist kein Fehler; die Methode nimmt ihre Methoden-Sperre wie jede Methode mit Sperrliste (Antwort
  zu N2-Fund 4). Beispiel: In `class Config { const i32 MAX = 10; synchronized<this> fn read() { … } }` sperrt
  `<this>` kein Feld (F141 Teil 5, Punkt 3); zwei Aufrufe `k.read()` für dasselbe Objekt `k` warten trotzdem
  aufeinander. Damit ist F141 Teil 6 (eine Liste, die nichts sperrt) mit seiner Option B beantwortet: Option A
  ("Zwei Aufrufe von `read` schließen einander nicht aus") widerspricht der Antwort auf Frage 5; Option C (eine
  Liste, die nichts sperrt, ist ein Fehler) wird nicht gewählt. F141 Teil 6 bekommt mit der Freigabe dieses
  Dokuments die Antwortzeile "B" mit dem Vermerk, dass sie aus der Festlegung FL6 stammt. Hintergrund: Auf
  Nachfrage 15 vom 19.11.2026 (gezeigt: Option A von F141 Teil 6 ist durch die Antwort auf Frage 5 ausgeschlossen,
  B und C bleiben) hat der Besitzer wörtlich geantwortet "Ich meine das definiert zu haben oder es liegt ein
  missverständniss vor". Diese Antwort wählt nicht zwischen B und C; deshalb steht B hier als Festlegung.
- **Verweis:** F141 Teil 16 (Reihenfolge über Methoden-Sperren) und Teil 17 (aufgeschobene Anweisungen und Freigeben)
  bleiben offen und unverändert.

### 5.19 Festlegungen (dem Besitzer mit dem Entwurf vorgelegt)

| Kennung | Abschnitt | Festlegung |
|---|---|---|
| FL1 | 5.4 | Ein `m` vom Typ `str` erscheint mit seinem Text in der Meldung des Laufzeitfehlers von `assert`. |
| FL2 | 5.5 | `e` nach `=>` ist der längste Ausdruck, der dort beginnt (`=> x > 0 ? x : -x`). |
| FL3 | 5.9 | Die Elemente des dritten Teils eines `for`-Kopfs laufen von links nach rechts; erweitert durch die Antwort auf L3 (Besitzer, 09.12.2026) auf die Liste im ersten Teil (O14). |
| FL4 | 5.11 | `str.min` und `str.max` sind Fehler. |
| FL5 | 5.8 | `main` hat nur die zwei Formen aus Spec 5.3 (mit Block-Rumpf); `fn i64 main() => 42;` ist ein Fehler; Spec 5.3 bleibt unverändert. |
| FL6 | 5.18 | Eine Sperrliste, die nichts sperrt, ist kein Fehler; die Methode nimmt ihre Methoden-Sperre (F141 Teil 6, Option B). |

FL1 bis FL5 nehmen keine bestehende offene Frage vorweg: FL1 passt zur Antwort auf O8 (ergibt `m` `null`, enthält die
Meldung keinen Text aus `m`), FL2 gilt mit und ohne Rückgabetyp (O10), FL3 lässt den Aufruf aus F98 Teil 2 offen, FL4
betrifft nur `str`, das keine Antwort auf O16 bis O19 nennt, FL5 betrifft nur `main`, das keine Antwort nennt. FL6
beantwortet die bestehende offene Frage F141 Teil 6 mit Option B; mit der Freigabe dieses Dokuments gilt sie als Antwort
des Besitzers.

## 6. Berührte Spec-Abschnitte und Strang B

| Spec | Änderung | Spalte |
|---|---|---|
| 0.1 | nur wenn PR #14 dort keine feste Formulierung für eine Info bringt: *gives an info* (Q1, 5.17) | außerhalb |
| 0.3 | nur wenn PR #14 dort keine Marke für eine Info anlegt: `// info: …` in *Comments in examples* neben `// error: …` und `// warning: …` (M1, 5.17) | außerhalb |
| 0.2 | *runtime error* Fall 7: Bedingung von `assert` ergibt `false` (5.4); *starting value* je Name einer Deklaration mit mehreren Namen: der Ausdruck nach dem `=` dieses Namens (5.6) | außerhalb |
| 2.3 | neue Schlüsselwörter `do`, `assert` (O7) und `nameof` (O24) | außerhalb |
| 2.9 | neue Tokens `%=`, `??`, `??=`, `&&=`, `\|\|=`, `=>`; kein Token `!instanceof` (O20: `!` und `instanceof`) | außerhalb |
| 3 | nur Verweis aus `T.min`/`T.max` auf die Bereichstabelle (5.11) | außerhalb |
| 4, 4.1, 4.3 | Typ von `a ?? b` (Muster 4.4); erste Tabelle von 4.1 um `%=`, `&&=`, `\|\|=` und `??=` (O2); Typ von `T.min`/`T.max`, auch für `f32` und `f64` (O16); 4.3 *`bool`*: auch die Bedingung von `do … while` (5.2) und von `assert` (5.4) und die Operanden von `&&=` und `\|\|=` (5.7) | außerhalb |
| 5.1, 5.2 | Deklaration mit mehreren Namen bei lokalen Variablen, lokalen Konstanten und globalen Konstanten (O11, P2); auf oberster Ebene (Antwort auf N-2) außerdem `T.min`/`T.max` (O18) und `nameof(…)` (O25) im Startwert einer globalen Konstante (*Global constants*) und das einzelne `;` mit Info (O26); Ausdruck-Rumpf `=>` bei Funktionen, ohne Rückgabetyp nur mit einem Aufruf (O10) | außerhalb (oberste Ebene: Spalte von Strang B) |
| 5.3 | keine Änderung, nur geprüft: `main` behält die zwei Formen mit Block-Rumpf; ein Ausdruck-Rumpf für `main` ist ein Fehler (FL5, 5.8) | keine (unverändert) |
| 6 | Liste der Anweisungen (`do … while`, `assert`, Block allein, leere Anweisung mit Info); Tabelle der Verbundzuweisungen; Listen im `for`-Kopf, im ersten Teil auch ohne Deklaration (O14), die Elemente beider Listen von links nach rechts (L3, FL3); Satz zu F98 Teil 3 ersetzt; F98 Teil 2 nur noch Aufruf | außerhalb |
| 6.4 | Fallwerte `T.min`/`T.max` (O18) und `nameof(…)` (O25) | außerhalb |
| 6.1, 6.2 | Label vor `do`; `break name;` auf einen benannten Block | außerhalb |
| 6.6 | `const` in for-each; `const` mit der `&`-Form ein Fehler (O21); die Variable im Kopf hat nur einen Namen (5.6) | außerhalb |
| 7, 7.1, 7.3 | `T.min`/`T.max` und `nameof` als Ausdruck (`nameof` mit qualifiziertem Namen, O22; erster Teil auch `this`, P3 a, oder ein Modul, L4; Fehler: O23, L2 a; Sichtbarkeit zählt nicht, L2 b und Q2; Einzelheiten: P3); Info bei einem linken Operanden von `??`, der nach L1 fest ist (O3, P1, L1); Stufe von `??`; `!instanceof` aus `!` und `instanceof` auf Stufe 5 (O20); Ausdehnung von `e` nach `=>`; Auswertung von `??`, `??=`, `&&=`, `\|\|=` (O12) | außerhalb |
| 8, 8.1, 8.3, 8.4 | `,` nach dem letzten Element in Array-Literalen und Mustern, `,` ohne Element ein Fehler (O15); *starting-value literal* steht direkt nach dem `=` eines Namens (5.6); `T.min`/`T.max` in `T[N]`, in Mustern und als *fixed at compile time* (O18) | außerhalb |
| 8.7, 8.8 | *Path*: `do … while`, `??` und `??=` neben `&&` und `\|\|`; *Condition*: Bedingung von `do … while` (O1), nicht der linke Operand von `??` (O4) und nicht die Bedingung von `assert` (O9); `nameof(…)` in einer Bedingung wie ein String-Literal (P3 d); `p ??= y;` wie `p = y;` (O5); *fixed value* mit `T.min`/`T.max` (O18) | außerhalb |
| 10.1, 10.5 | Methoden mit Ausdruck-Rumpf, ohne Rückgabetyp nur mit einem Aufruf (O10); Konstruktor und Destruktor nie mit `=>` (O13); Felder mit mehreren Namen (O11); einzelnes `;` in Klassen- und Interface-Rümpfen mit Info (O26) | Strang A |
| 10.6 | Felder einer Deklaration mit mehreren Namen von links nach rechts (O11) | Strang A |
| 10.7 | `!instanceof` (*Type test*, *Way of `true`*), zwei Tokens (O20) | Strang A |
| 10.8 | Modifikatoren vor einer Deklaration mit mehreren Namen gelten wie der Typ für jeden Namen (P2) | Strang A |
| 11.4 | `break name;` auf einen benannten Block um oder in einem `with`-Block | Strang A |
| 12.2 | ein Satz: `export` vor einer Deklaration mit mehreren Namen gilt für jeden Namen (P2); einmalige Ausnahme von CLAUDE.md 3 (Antwort auf N-2) | außerhalb (Spalte von Strang B) |
| 13.2 | kurzes Lambda `=>`, ohne Rückgabetyp nur mit einem Aufruf (O10) | Strang A |
| 14.5 | Methode mit Sperrliste nimmt ihre Methoden-Sperre (*Method lock*, *Lock list*); erster Punkt von *Not fixed yet* entfällt (F141 Teil 6, FL6) (5.18) | Strang A |
| 19 | `%=` mit `primitive_num` ein Fehler; `??` und `??=` in der Zeile `extends K` (O6); `T.min`/`T.max` mit einem Typparameter ein Fehler (O19) | Strang A |
| 20 | keine Änderung; N3 setzt die Meldungsart Info aus PR #14 voraus (5.17) | keine (unverändert) |

Der Pull Request nennt jede Zeile mit "außerhalb" als Änderung außerhalb der Spalte von Strang A (CLAUDE.md 3). Bei 5.1
(oberste Ebene) und 12.2 nennt er außerdem die Antworten auf N-1 und N-2 (Abschnitt 3), bei 12.2 als einmalige Ausnahme
von CLAUDE.md 3.

**Strang B** ändert nichts davon (Antwort auf N-1: Strang B lässt die Fälle von N3 in Spec 5.1 weg). Er muss nur wissen;
der Text des Pull Requests nennt es (Abschnitt 8, Punkt 9):
- Die neuen Wörter `do`, `assert` und `nameof` sind reserviert (O7, O24). Tests und Module von Strang B dürfen sie nicht
  als Namen benutzen (heute benutzt keine `.ipp`-Datei sie als Namen; sie stehen nur in Kommentaren). `min` und `max`
  bleiben Namen.
- Neue Tokens: `%=`, `??`, `??=`, `&&=`, `||=`, `=>`. `!instanceof` ist kein Token, sondern `!` und `instanceof` (O20).
- Eine Funktion mit Ausdruck-Rumpf (5.8) darf wie jede Funktion mit `export` stehen, z.B.
  `export fn i32 square(i32 x) => x * x;` (nur Syntax); Spec 12 braucht dafür keine Änderung.
- N3 benutzt die Meldungsart Info aus PR #14 (Spec 20) für das einzelne `;` und für `??` (5.17); N3 ändert Spec 20
  nicht. Bringt PR #14 in Spec 0.1 keine feste Formulierung oder in Spec 0.3 keine Marke für eine Info, ergänzt N3 sie
  dort (Q1, M1).
- Spec 0.2 bekommt den Laufzeitfehler-Fall 7 (`assert`). `assert` ist immer aktiv; Spec 20 darf keine Option zum
  Abschalten einführen, ohne dass der Besitzer die Antwort auf Frage 2 ändert.
- Spec 17 bleibt unverändert: `assert` und `nameof` sind keine eingebauten Funktionen.
- Spec 20 (Folgefehler-Regel: überspringen bis einschließlich `;` oder bis vor `}`) greift auch nach einem Fehler in
  `do … while`, weil die Anweisung mit `;` endet (Antwort auf Frage 1); keine Änderung nötig.
- In der Spalte von Strang B schreibt Strang A im Pull Request von N3 (Antworten auf N-1 und N-2, Abschnitt 3):
  - Spec 5.1, oberste Ebene: globale Konstanten mit mehreren Namen (O11, P2); `T.min`, `T.max` und `nameof(…)` im
    Startwert einer globalen Konstante (O18, O25, 5.11); das einzelne `;` auf oberster Ebene mit Info (O26, 5.16);
  - Spec 12.2: einen Satz, dass `export` vor einer Deklaration mit mehreren Namen für jeden Namen gilt (P2; einmalige
    Ausnahme von CLAUDE.md 3).
- `nameof` mit einem Modul als erstem Teil (`nameof(point.Point)`, L4), auch mit einer nicht exportierten Deklaration
  (`nameof(point.hidden)`, Q2), regelt N3 in Spec 7; Spec 12 ändert sich dafür nicht.

## 7. Etappen der Tests

| Sprachmittel | Etappe |
|---|---|
| `%=`, `&&=`, `\|\|=`, `do … while`, Komma im `for`-Kopf (auch ohne Deklaration, O14; Reihenfolge FL3 und L3), `T.min`/`T.max` (auch `f32`, `f64`; `chr`, `bool` als Fehler), Block allein, leere Anweisung (mit `// expect-info`) | M4 |
| Schlüsselwörter `assert` und `nameof`, `!` und `instanceof` als zwei Tokens (Lexer) | M1 |
| Deklaration mit mehreren Namen | M4 (mit Zeigern M5), auch globale Konstanten (Spec 5.1, oberste Ebene, von N3 ergänzt); Felder M6, `static`-Felder M7; mit einem weiteren Modifikator (P2) in der Etappe dieses Modifikators, mit `export` M7 |
| `assert(c);` (`run/`, `// expect-exit: 70`) | M4; mit `m` (String-Literal, Variable, Aufruf, `null`; O8) M5; Mustervariable nach `assert` als Fehler (O9) M6 |
| Funktion mit Ausdruck-Rumpf | M4 (auch der Fehler `fn i64 main() => 42;`, FL5, und ohne Rückgabetyp mit Aufruf, O10); Methoden M6, auch Konstruktor und Destruktor mit `=>` als Fehler (O13); generisch M8; `synchronized` M11 |
| `break` aus einem benannten Block | M4 (mit `defer` M5, mit `with` M6, mit einem `synchronized`-Block M11) |
| `??`, `??=` | M5 (`str`, Zeiger; Info bei einem linken Operanden mit festem Wert, O3, P1 und L1, mit `// expect-info`, je Form in deren Etappe); mit Klassen M6; mit Typparametern `extends K` (O6) M8; mit Funktionszeigern M9 |
| Komma am Listenende (Array-Literale, Muster); `,` ohne Element als Fehler (O15) | M5 |
| `const` in for-each (`const &` als Fehler, O21), `nameof` (einzelner Name, O23, O24, O25; in einer Bedingung, P3 d) | M5; `nameof` mit qualifiziertem Namen (O22, P3 a bis c) M6, mit einem Modul als erstem Teil (L4) M7, zur Sichtbarkeit (L2 b, Q2) M7, weil ein Name nur in einem anderen Modul nicht sichtbar sein kann (Spec 10.2, 12.2); `nameof(this)` als Fehler M6, `nameof(point)` als Fehler M7; die Fehler aus L2 a in der Etappe des Bezeichneten (Label M4, eingebaute Funktion M5, Typparameter M8, benannte Sperre M11) |
| `!instanceof` (auch mit Leerraum oder Kommentar zwischen `!` und `instanceof`, O20) | M6 |
| einzelnes `;` auf oberster Ebene und in Klassen- und Interface-Rümpfen (mit `// expect-info`, O26) | oberste Ebene M4; Klassen- und Interface-Rümpfe M6 |
| `T.min`/`T.max` mit einem Typparameter als Fehler (O19) | M8 |
| kurzes Lambda `=>` (ohne Rückgabetyp mit Aufruf, O10) | M9 |
| Methode mit Sperrliste und Methoden-Sperre (5.18) | M11 |

Die Antworten auf O1 bis O26, P1 bis P3, L1 bis L4, M2 und Q2 werden getestet wie jede andere Regel der Spec (M1 und
Q1 betreffen nur den Text der Spec); `T.min`/`T.max` (O18) und `nameof(…)` (O25) an Stellen mit festem Wert in der
Etappe dieser Stelle, im Startwert einer globalen
Konstante also `T.min`/`T.max` in M4 und `nameof(…)` in M5. Zu P3 d prüft ein Test nur, dass `nameof(x)` in einer
Bedingung erlaubt ist: Was eine Bedingung, die *may restrict paths*, für die Wege bewirkt, ist in der Spec in Teilen
*not fixed yet*. Kein Test erwartet etwas für eine bestehende offene Frage, z.B. F95 Teil 1 bei `do … while (true)`
(O1). Jede Info wird mit der Marke `// expect-info` getestet (5.17); diese Tests setzen den Merge von PR #14 voraus.

Vorschlag für den Test zu FL5, eine eigene Testdatei (ein Programm hat genau ein `main`, Spec 5.3):

```
// stage: M4
// expect-error
fn i64 main() => 42;
```

## 8. Was der Bauende tut

1. Neue Aufgabenzeile im Arbeitsplan (Teil 3) für den Nachtrag N3, mit Verweis auf dieses Dokument.
2. Fragen-Dokument, am Ende von Gruppe V: je Sprachmittel eine Frage ab F143 mit der gezeigten Form, der Antwortzeile
   des Besitzers (Wahl vom 18.11.2026, bei den Fragen 1 bis 4 und 6 bis 10 die Antwort vom 19.11.2026) und den Punkten
   "Folgerung" und "Festlegung" aus Abschnitt 5. Dazu je Punkt O1 bis O26, P1 bis P3, L1 bis L4, M1, M2, Q1 und Q2
   ein Fragenteil mit dem gezeigten Beispiel (soweit eines gezeigt war), den gezeigten Optionen, der damaligen
   Empfehlung und der Antwortzeile des Besitzers vom 19.11.2026 bzw. 09.12.2026 (Wortlaut wie in Abschnitt 4 und 5);
   O18 und O25 werden ein gemeinsamer Fragenteil mit beiden Antworten. Außerdem:
   - F98 Teil 3: Antwortzeile "B" vom 19.11.2026 mit Info für das einzelne `;` (5.16);
   - F98 Teil 2: Optionen auf den Aufruf eingeengt (5.9), ohne Antwort;
   - F95 Teil 1: Ergänzung um `do … while` (Beispiel und Optionen nennen `do`; nach der Antwort auf O1 zählt
     `do … while (true)` in jeder Option wie `while (true)`), mit Verweis auf den Fragenteil zu O1; F95 Teil 1 bleibt
     ohne Antwort;
   - F141: neuer Teil mit Antwort "B" (5.18), Verweis in Teil 5 Punkt 2, Teil 6 mit der Antwortzeile "B" aus der
     Festlegung FL6, die mit der Freigabe dieses Dokuments gilt (5.18);
   - eine eigene Frage "Meldungsart Info" (ab F143) mit den Antworten auf Frage 12 und auf die Nachfragen 14 und 16, den
     Punkten "Folgerung" aus 5.17 und dem Verweis auf Spec 20 (PR #14, Antwort "A" auf Review-Frage 6);
   - F98: ein neuer Teil (nächste freie Teilnummer) für O26 mit der Antwortzeile "B" vom 19.11.2026.
3. Spec nach Abschnitt 6, jede Regel ausgeschrieben mit Beispiel und Gegenbeispiel; kein neuer Satz *not fixed yet*,
   weil P1 bis P3, L1 bis L4, M1, M2, Q1 und Q2 beantwortet sind. Arbeitsplan Teil 2.1: je eine Zeile für jeden
   Fragenteil zu O1 bis O26, zu P1 bis P3, zu L1 bis L4 und zu M1, M2, Q1 und Q2 (mit der Antwort vom 19.11.2026 bzw.
   09.12.2026); Teil 2.4: je Test eine Zeile.
4. Tests nach Abschnitt 7; kein Test erwartet etwas für eine bestehende offene Frage.
5. `IppTokenKind` und die Lexer-Tests (Etappe M1): Schlüsselwörter `do`, `assert` und `nameof` (O7, O24); Tokens `%=`,
   `??`, `??=`, `&&=`, `||=`, `=>`; `min` und `max` als Bezeichner; `s !instanceof Circle` und `s ! instanceof Circle`
   ergeben beide die Tokens `!` und `instanceof` (O20).
6. Nach dem Merge von PR #14 (5.17): Javadoc von `Diagnostic.Severity.INFO` nach 5.17 ergänzen (Antwort auf Nachfrage
   14), soweit PR #14 sie nicht schon ergänzt hat. Die Marke `// expect-info` (Antwort auf Nachfrage 16) bringt PR #14
   in Spec 20 und in die Test-README `src/test/resources/ipp/README.md`. Wo sie danach in der Test-README, in
   `IppSourceFileTest`, in Entwurf 7, in Entwurf 3.1 (Aufzählung der Marken eines Tests: `// expect-error`,
   `// expect-warning`) oder in Entwurf 3.2 Regel 7 (Marken der Spec und der Testdateien, dort auch die Kennzeichnung
   einer Info in Beispielen der Spec) noch fehlt, ergänzt N3 sie.
7. CLAUDE.md 5.1 (offene Fragen) um F143 ff. und die geänderten Teile von F95, F98 und F141 nachführen (die neuen
   Fragenteile sind alle beantwortet, auch die zu P1 bis P3, L1 bis L4, M1, M2, Q1 und Q2 und der neue Teil von F98 zu
   O26; F98 Teil 3 ist beantwortet; F141 Teil 6 ist mit der Freigabe dieses Dokuments über FL6 beantwortet).
8. Leitfaden: nicht ändern; Abweichungen nur in CLAUDE.md 5.3 auflisten.
9. Der Text des Pull Requests nennt als Information für Strang B alle Punkte der Liste in Abschnitt 6 (Absatz
   *Strang B* am Ende von Abschnitt 6), darunter die neuen reservierten Wörter `do`, `assert` und `nameof`, die neuen
   Tokens, die Änderungen in Spec 5.1 auf oberster Ebene, den Satz in Spec 12.2 und die Ergänzungen in Spec 0.1 und
   0.3, falls N3 sie nach Q1 und M1 schreibt.

Dem Bauenden überlassen ist nur, was CLAUDE.md 2.1 erlaubt: die Punkte aus Entwurf 8 (Projekt-Entwurf) und jede
Einzelheit, die der Entwurf nicht festlegt, solange sich nichts von außen Sichtbares ändert, etwa die Namen neuer
Token-Arten. Die Stufe von `??` steht in Spec 7.1 direkt nach der Stufe von `&&` und `||` (Antwort auf Frage 8); die
Nummern der folgenden Stufen steigen um eins. Jede weitere Lücke wird ein Fragenteil.

## Anhang: Antworten zu den offenen Punkten

Der Besitzer hat am 19.11.2026 alle 26 offenen Punkte des zweiten Entwurfs und die daraus entstandenen Punkte P1 bis P3
beantwortet und am 09.12.2026 die Punkte L1 bis L4, M1, M2, Q1 und Q2, jeweils vor der Freigabe (Wortlaut in Abschnitt
4 und 5, Einzelheiten bei jedem Punkt in Abschnitt 5).

| Kennung | Abschnitt | Frage in einer Zeile | Antwort des Besitzers (19.11.2026; L1 bis L4, M1, M2, Q1, Q2: 09.12.2026) |
|---|---|---|---|
| O1 | 5.2 | Ist die Bedingung von `do … while` eine *condition* in Spec 8.8 wie die von `while` (auch für F95 Teil 1)? | A: ja |
| O2 | 5.3 | Typregel für `y` in `x ??= y`: erste Tabelle von Spec 4.1 oder Typ von `x ?? y` nach Spec 4.4? | A: wie `x = y` (erste Tabelle von 4.1) |
| O3 | 5.3 | Linker Operand von `??` beim Übersetzen fest (nie/immer `null`): erlaubt, Info, Warnung oder Fehler? | B: erlaubt, der Compiler gibt eine Info (Option B kam in Block A neu hinzu; Empfehlung war A) |
| O4 | 5.3 | Ist der linke Operand von `??` eine *condition* in Spec 8.8? | A: nein |
| O5 | 5.3 | Zählt `p ??= y;` für Spec 8.7 wie `p = y;` oder mit einem Weg ohne Zuweisung? | A: wie `p = y;` |
| O6 | 5.3 | `??`/`??=` mit einem Typparameter `T`? | A: nur mit `extends K` |
| O7 | 5.4 | Ist `assert` ein Schlüsselwort? | A: ja |
| O8 | 5.4 | `m` in `assert(c, m)`: welche Ausdrücke, wann ausgewertet, `null`? | a) A jeder `str`, b) A nur bei `false`, nach `c`, c) A ohne Text aus `m` |
| O9 | 5.4 | Beeinflusst `assert` die Wege (Mustervariable, `assert(false)`)? | A: nein |
| O10 | 5.5, 5.8 | `=>` ohne Rückgabetyp (Lambda, Funktion, Methode)? | B: nur wenn `e` ein Aufruf ist; bedeutet `{ e; }` |
| O11 | 5.6 | Wo darf eine Deklaration mehrere Namen haben? | A: überall (auch globale Konstanten und Felder; Empfehlung war B) |
| O12 | 5.7 | Wird `x` bei `&&=`/`\|\|=` geschrieben, wenn `y` nicht ausgewertet wird? | A: nein |
| O13 | 5.8 | Ausdruck-Rumpf bei Konstruktor und Destruktor? | A: Fehler |
| O14 | 5.9 | Liste im ersten Teil des `for`-Kopfs ohne Deklaration? | A: erlaubt, ohne Mischung mit einer Deklaration |
| O15 | 5.10 | `,` ohne Element (`{,}`, `{1,,}`)? | A: Fehler |
| O16 | 5.11 | `f32.min`/`f64.max` usw.? | B: kleinster/größter endlicher Wert |
| O17 | 5.11 | `chr.min`/`chr.max`, `bool.min`/`bool.max`? | A: Fehler |
| O18 | 5.11 | `T.min`/`T.max` an Stellen mit festem Wert (globale Konstante, `T[N]`, Fallwert …)? | A: erlaubt |
| O19 | 5.11 | `D.max` für `primitive_num D`? | B: Fehler |
| O20 | 5.12 | `!instanceof` ein Token oder `!` und `instanceof`? | B: `!` und `instanceof`, Leerraum dazwischen erlaubt (Empfehlung war A) |
| O21 | 5.14 | `for (const &T x : a)`? | A: Fehler |
| O22 | 5.15 | Welche Operanden hat `nameof`? | ein einzelner Name und `a.b` (auch `a.b.c`); Ergebnis der Text des letzten Teils (`"balance"`); entspricht Option B (Empfehlung war A) |
| O23 | 5.15 | `nameof` eines Namens ohne Deklaration? | A: Fehler |
| O24 | 5.15 | Ist `nameof` ein Schlüsselwort? | A: ja |
| O25 | 5.15 | `nameof(n)` an Stellen mit festem Wert (globale Konstante, Fallwert)? | A: erlaubt |
| O26 | 5.16 | Einzelnes `;` auf oberster Ebene und in Klassen- und Interface-Rümpfen? | B: erlaubt mit Info |
| P1 | 5.3 | Welche linken Operanden von `??` außer den gezeigten geben die Info aus O3 (`nameof`, Lambda, `&x`, globale Konstante, `a ?? "x"`)? | B: auch diese; Umfang nach L1 |
| P2 | 5.6 | Gilt ein Modifikator (`export`, `protected`, `unsafe_static`, `synchronized`, `volatile`) vor einer Deklaration mit mehreren Namen für jeden Namen? | A: ja; `export` schreibt Strang A in Spec 12.2 (Antwort auf N-2) |
| P3 | 5.15 | `nameof`: a) `this.b`, b) Klassenname vor Instanzmitglied, c) `values.length`, d) `nameof(x)` in einer Bedingung? | a) A: erlaubt, b) A: erlaubt, c) A: Fehler, d) A: wie String-Literal |
| L1 | 5.3 | Welche linken Operanden von `??` sind beim Übersetzen fest und geben die Info (Liste, Grundsatz mit Regeln, Wissen aus den Wegen)? | B: Grundsatz mit festen Regeln (zusätzlich `this`, `?:`, Cast, `??` mit festem Teil); Wissen aus der Prüfung der Wege zählt nicht |
| L2 | 5.15 | `nameof`: a) Typparameter, eingebaute Funktion, benannte Sperre, Label; b) Sichtbarkeit? | a) A: alle Fehler (Liste aus O22 abschließend), b) A: zählt nicht |
| L3 | 5.9 | Reihenfolge der Liste im ersten Teil des `for`-Kopfs (O14)? | A: von links nach rechts (FL3 erweitert) |
| L4 | 5.15 | `nameof(point.Point)` mit einem Modul als erstem Teil? | A: erlaubt, Ergebnis `"Point"` |
| M1 | 5.17 | Wie wird eine Info in Beispielen der Spec gekennzeichnet, falls PR #14 das nicht festlegt? | A: gleich wie Fehler und Warnung, mit `// info: …` (Spec 0.3) |
| M2 | 5.3 | Zählt die Adresse einer Funktion (`&square ?? h`) als `&x` aus P1 und L1? | A: ja, sie gibt eine Info |
| Q1 | 5.17 | Feste Formulierung für eine Info in Spec 0.1, falls PR #14 keine bringt? | A: N3 ergänzt *gives an info* |
| Q2 | 5.15 | `nameof(point.hidden)` mit einem in `point` nicht exportierten `hidden` (Spec 12.2)? | A: erlaubt, Ergebnis `"hidden"`; nur der Name zählt |

Offene Punkte von N3: keine. P1 bis P3 sind aus den Antworten auf O1 bis O26 entstanden, L1 bis L4 bei der Prüfung des
dritten Entwurfs, M1 und M2 bei der vierten Korrektur, Q1 und Q2 bei deren Prüfung; alle sind oben beantwortet. L5
betrifft nur den Ablauf (Kopf dieses Dokuments).

Bestehende offene Fragen, die N3 berührt und nicht beantwortet (nur Verweis): F89 und F92 (Typ von `a ?? b` bei
Klassen bzw. bei `null` neben einem Zeiger oder Funktionszeiger und bei `null ?? null`), F95 Teil 1 (O1), F97 (einmal
oder zweimal `x` in Verbundzuweisungen), F98 Teil 1 (Ausdrücke als Anweisung) und Teil 2 (Aufruf im `for`-Kopf), F117
Teil 2 (Regeln im Rumpf eines Lambdas), F125 Teil 1 (`null instanceof T`), F137 Teil 5 (`when`) und Teil 13 (Label vor
`switch`/`match`), F139 Teil 3 (Typ in for-each), F141 Teil 16 und 17, Spec 13.1 (Konstante nach `ref`), Spec 8
(ob `{}` erlaubt ist, 5.10) und der Übertrag *Wertabhängige Wege* nach M0.13 (CLAUDE.md 5.2; 5.3).

F141 Teil 6 ist kein offener Punkt von N3: Er wird mit der Festlegung FL6 beantwortet (5.18). Alle Festlegungen
(FL1 bis FL6) stehen in 5.19.
