# Statische Initialisierung in i++ – Entwurf

Stand: 16.11.2026 · Branch: `ipp-m0-a` · Aufgabe M0.8 (Spec 10.6)

> **Art dieses Dokuments:** Arbeitsdokument. Es legt **kein Sprachverhalten** fest; das tut allein
> `src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md` (im Folgenden *die Spec*). Es fasst das
> Gespräch mit dem Besitzer vom 16.11.2026 zusammen und ist der Auftrag, nach dem Spec 10.6 und die Fragen F36, F118
> und F124 in `2026-10-28-open-questions.md` überarbeitet werden. Mit der Freigabe durch den Besitzer gelten die
> Punkte in Abschnitt 4 als seine Antworten. Bis dahin sind sie Vorschläge.
>
> **Freigabe:** erteilt am 16.11.2026 ("Ja, freigeben"). Damit gelten alle Punkte in Abschnitt 4, auch die als
> "Vorschlag" markierten, als Antworten des Besitzers vom 16.11.2026. Vor der Freigabe wurde ihm zu F127 A dieses
> Beispiel gezeigt: `static fn i32 viaLambda() { @fn i32 () r = lambda i32 () { return e; }; return r(); }` in
> `class K`, und `return e;` ist dort gültig.

## 1. Warum

In den Korrekturrunden 4 bis 8 von M0.8 hat jede Nachprüfung neue Sonderfälle gefunden. i++ bietet viele Wege, an
ein `static`-Feld zu kommen, bevor seine Zeile erreicht ist: Methoden, Zeiger, Lambdas, Funktionen außerhalb der
Klasse und andere Threads. Jeder Weg brauchte eine eigene Antwort. Am 16.11.2026 hat der Besitzer gesagt, dass das
`static`-Verhalten neu angegangen werden muss, weil es Missverständnisse und Lücken gibt. Dieses Dokument legt das
Grundmodell fest, aus dem die Einzelfälle folgen.

## 2. Zweck von `static`

Der Besitzer, wörtlich: "Für globale Konstanten und Zustände, den alle Instanzen teilen."

- **Ziel:** Ein `static`-Feld hat zu jedem Zeitpunkt einen vorhersagbaren Wert. Der Besitzer, wörtlich: "ok, dann
  mach doch g zu 0 damit es garantiert bleibt."
- **Ziel:** Geteilter Zustand mit `new` und Aufrufen im Startwert ist möglich, auch das Singleton-Muster aus 4.6.
- **Nicht-Ziel:** Neue Sprachmittel außer `unsynced` (4.7). Eine Thread-Übersicht in der Standardbibliothek (eine
  Idee wie `jstack`, vom Besitzer angefragt) gehört nicht hierher. Sie ist als Idee für Aufgabe M0.11 notiert.

## 3. Wege (Approaches)

Die Frage an den Besitzer war: Was darf im Startwert eines `static`-Felds stehen?

- **A:** Nur Werte, die beim Übersetzen feststehen. Geteilter Zustand mit `new` wird von einer selbst aufgerufenen
  Methode wie `K.init()` gefüllt. Damit läuft vor `main` kein Code, und fast alle Sonderfälle entfallen. Der Nachteil:
  Man kann `init` vergessen.
- **B:** Beliebige Ausdrücke, aber alle Klassen werden vor `main` in fester Reihenfolge initialisiert. Das war die
  Empfehlung.
- **C:** Beliebige Ausdrücke, und eine Klasse wird erst bei ihrer ersten Benutzung initialisiert, wie in Java.

**Gewählt hat der Besitzer C.** Daraus folgen die Regeln in Abschnitt 4.

## 4. Regeln

Jeder Punkt nennt in Klammern die Frage, die er beantwortet, und woher die Antwort kommt.
- **"Besitzer"** heißt: Der Besitzer hat die Frage im Chat beantwortet, mit dem Datum.
- **"Vorschlag"** heißt: Der Besitzer hat im Chat nicht widersprochen. Der Punkt wird erst mit der Freigabe dieses
  Dokuments seine Antwort.

### 4.1 Wann eine Klasse initialisiert wird

- Eine Klasse `K` wird initialisiert, wenn `K` oder eines ihrer Mitglieder zum ersten Mal benutzt wird. Benutzungen
  sind:
  - `K.e` lesen oder schreiben;
  - eine statische Methode `K.m()` aufrufen;
  - `new K()` oder `new` einer Unterklasse;
  - `&(K.e)` und `&(K.m)`.

  (F124 Teil 4 = A; Besitzer, 16.11.2026.)
- Deshalb kann niemand ein `static`-Feld lesen oder schreiben, bevor die Initialisierung seiner Klasse begonnen hat.
  F124 Teil 7 (Schreiben vor dem Beginn) und Teil 14 (Lesen vor dem Beginn) entfallen.
- Die Initialisierung einer Klasse läuft genau einmal. Sobald sie beginnt, gilt `K` als "in Arbeit". Ein weiterer
  Anstoß im selben Thread aus dem Rumpf von `K` startet sie nicht erneut.
- Benutzt derselbe Thread `K` von außerhalb des Rumpfs von `K`, während `K` initialisiert wird, hält das Programm mit
  Exit-Code 70 an. Das ist Fall 1 der Spec, Zyklus zur Laufzeit; der Besitzer wurde darauf hingewiesen und hat nicht
  widersprochen.

### 4.2 Reihenfolge und Startwert

- Die `static`-Felder von `K` werden von oben nach unten berechnet.
- Erreicht die Berechnung die Zeile eines Felds, bekommt es seinen Startwert. Das gilt auch, wenn vorher im selben
  Thread etwas hineingeschrieben wurde. (F124 Teil 6 = B; Besitzer, 13.11.2026.)
- Ein Feld vom Typ einer Ganzzahl, eines Gleitkommatyps, `chr`, `bool` oder eines Funktionszeigertyps muss einen
  Startwert haben. `i32 n;` ist ein Fehler. Das gilt für `static`-Felder und für Instanzfelder. (F118 Teil 1 = C;
  Besitzer, 16.11.2026.)

### 4.3 Lesen vor der Zeile

Mit "vor der Zeile" ist gemeint: im selben Thread, bevor die Berechnung die Zeile des Felds erreicht hat, und bevor
ihm etwas zugewiesen wurde.

- **Direkt mit Namen im Startwert eines Felds darüber**, zum Beispiel `static i32 a = b + 1;` vor
  `static i32 b = 5;`: Das ist ein Compilerfehler auf der Zeile von `a`, wie "illegal forward reference" in Java.
  (F124 Teil 2 = B; Besitzer, 16.11.2026.)
- **Auf jedem anderen Weg** ergibt das Lesen den Nullwert des Typs. Andere Wege sind:
  - über Methoden von `K`;
  - über einen Zeiger;
  - in einem Lambda;
  - in einer Funktion außerhalb von `K`;
  - über eine Methode, die über einen Funktionszeiger aufgerufen wird.

  Das gilt für einen konstanten und für einen zur Laufzeit berechneten Startwert. (F36 = A, bestätigt am
  16.11.2026; F124 Teil 9 = B und Teil 11 = A; Besitzer, 16.11.2026.)
- **Ein Lambda ist ein Umweg und kein direktes Lesen**, auch wenn es im Startwert steht. Beispiel:
  `static @fn i32 () getB = lambda i32 () { return K.b; };` vor `b` ist gültig. Läuft das Lambda sofort, wie in
  `static i32 y = run(lambda i32 () { return K.b; });`, ergibt es 0, mit Warnung. Für die Zyklus-Erkennung beim
  Übersetzen zählen Namen in Lambdas nicht; ein Zyklus, der zur Laufzeit wirklich durchlaufen wird, hält das Programm
  mit Exit-Code 70 an. (F124 Teil 10 = B; Besitzer, 16.11.2026.)
- **Ein Feld liest sich über eine Methode selbst**, während sein eigener Startwert berechnet wird. Beispiel:
  `static i32 a = getA();`, wobei `getA()` `a` zurückgibt. Das ergibt 0, mit Warnung. (F124 Teil 13 = A; Vorschlag.)
- **Ein Lambda innerhalb von `K` darf ein `static`-Feld mit Namen allein nennen**, also `e` statt `K.e`. (F127 = A;
  Vorschlag.)

### 4.4 Warnungen

- Der Compiler warnt auf der Zeile eines Startwerts, wenn er innerhalb von `K` einen Weg findet, auf dem dieser
  Startwert ein `static`-Feld darunter liest. Er folgt dabei allen Aufrufen von Methoden von `K`, in jeder Tiefe, und
  Lambdas zählen mit.
- Über Zeiger und über Funktionen außerhalb von `K` warnt er nicht.

(F124 Teil 12 = C; Besitzer, 16.11.2026. Die Warnung für ein Lambda im Startwert kam mit Teil 10 B.)

### 4.5 Andere Threads

- Benutzt ein anderer Thread `K`, während `K` initialisiert wird, wartet er, bis `K` fertig ist. Danach sieht er die
  fertigen Werte. (F124 Teil 3 = A; Besitzer, 16.11.2026.)
- Warten Threads im Kreis aufeinander, hängt das Programm. Beispiel: Die Initialisierung wartet mit `join()` auf einen
  Thread, und dieser wartet auf `K`. Es gibt keinen Abbruch. (Besitzer, 16.11.2026, Antwort "1 A"; gezeigt war "A: Das
  Programm hängt für immer, wie in Java" gegen "B: Exit-Code 70 wie Entwurf 6.4".)
- Ein anderer Thread kann über einen Zeiger in ein Feld schreiben, ohne `K` zu nennen. Den Zeiger hat er zum Beispiel
  im Startwert bekommen. Er wartet dann nicht.
  - Ist sein Schreiben durch `join()` vor der Zeile des Felds geordnet, zählt es wie ein Schreiben im selben Thread:
    Die Zeile setzt den Startwert.
  - Sonst gelten die Thread-Regeln: ein Data Race nach F20 C.

  (F124 Teil 8 = A; Vorschlag.)

### 4.6 Objekt der eigenen Klasse

- Wird ein Objekt von `K` erzeugt, während `K` im selben Thread initialisiert wird, ist das erlaubt. Beispiel:
  `class S { static S inst = make(); static fn S make() { return new S(); } }`. Die Initialisierung von `S` startet
  dabei nicht neu (siehe 4.1), und `S.inst` zeigt danach auf das neue Objekt.
- Felder von `S`, deren Zeile noch nicht erreicht ist, haben dabei den Nullwert (4.3). (F124 Teil 5 = B; Besitzer,
  16.11.2026.)

### 4.7 `unsynced`: Initialisierung ohne Sperre

- Ohne Zusatz wird jede Klasse threadsicher initialisiert, wie in 4.5. Der Besitzer, wörtlich: "standardmäßig kann es
  sicher bleiben".
- Das neue Schlüsselwort `unsynced` vor `class` schaltet das für diese Klasse aus. Der Besitzer, wörtlich: "Dann
  braucht es ein neus schlüsselwort um das auf wunsch auszuschalten. "unsynced"". Beispiel:
  `unsynced class Config { static i32 port = readPort(); }`. `unsynced` steht an der Klasse, nicht am Feld
  (Besitzer, 16.11.2026, "A").
- Die Klasse wird weiterhin bei ihrer ersten Benutzung initialisiert (4.1), aber ohne Sperre. Ein anderer Thread
  wartet nicht.
- Benutzt ein anderer Thread die Klasse, während sie initialisiert wird, ist das ein Data Race, also undefiniertes
  Verhalten nach F20 C. Dazu zählt auch, dass zwei Threads gleichzeitig mit der Initialisierung beginnen.
- Grund: Ohne Sperre ist die Prüfung "ist `K` schon fertig?" billiger. Der Programmierer sorgt selbst dafür, dass die
  Klasse zuerst nur von einem Thread benutzt wird.
- `unsafe_static` bleibt daneben unverändert. Es kennt gar keine Initialisierung der Klasse, seine Felder werden vor
  `main` berechnet.
- **Unterklassen.** Eine Klasse, die von einer `unsynced`-Klasse erbt (`extends`), muss selbst mit `unsynced`
  deklariert sein. Fehlt das Schlüsselwort, ist das ein Compilerfehler. Der Besitzer, wörtlich: "eine klasse die
  unsynced erbt muss selbst auch unsynced sein. Sonst fehlt Transparenz."
- **Interfaces.** Eine Klasse, die ein `unsynced interface` implementiert (`implements`), muss ebenfalls mit
  `unsynced` deklariert sein; sonst ist das ein Compilerfehler. Beispiel: Zu `unsynced interface Plugin { … }` muss
  es `unsynced class Audio implements Plugin { … }` heißen. (Besitzer, 16.11.2026: "A"; vorgelegt war "A: Ja, wie
  bei `extends`" gegen "B: Nein".)
- **Kombinationen.** `unsynced` darf zusammen mit `abstract` und `final` stehen, und auch vor `interface` (Besitzer,
  16.11.2026: "Ja").
- **Ohne `static`-Felder.** An einer Klasse ohne `static`-Felder ist `unsynced` erlaubt und hat keine Wirkung. Es gibt
  dafür keinen Fehler und keine Warnung. Der Besitzer, wörtlich: "Dann dürfte es eigentlich keine Auswirkung haben?"
  Das ist als Frage formuliert und gilt deshalb erst mit der Freigabe dieses Dokuments.
- **Vorschlag:** Eine `unsynced`-Klasse darf von einer Klasse ohne `unsynced` erben. Wird eine Unterklasse
  initialisiert, wird jede Klasse nach ihrer eigenen Art initialisiert: eine Klasse ohne `unsynced` mit Sperre, eine
  `unsynced`-Klasse ohne Sperre.

## 5. Was offen bleibt

Diese Punkte waren nicht Teil des Gesprächs. Sie bleiben offene Fragen mit "not fixed yet" in der Spec:

- **F124 Teil 1:** Welche Startwerte zählen als konstant, zum Beispiel `true`, `null`, Casts und `static const`?
  Bei der Überarbeitung ist zu prüfen, ob der Unterschied zwischen konstant und zur Laufzeit berechnet nach
  Abschnitt 4 überhaupt noch ein Verhalten ändert. Ändert er keines mehr, wird das als Befund an den Besitzer
  gemeldet. Gestrichen wird dabei nichts.
- ~~**F124 Teil 4, Rest:** Stößt der Startwert eines `unsafe_static`-Felds von `K`, der kein `static`-Feld von `K`
  liest, die Initialisierung von `K` an?~~ Beantwortet am 17.11.2026 (Fragen-Dokument, F124 Teil 4, Antwort zum
  offenen Rest mit den Nachfragen); kein offener Punkt mehr.
- **F118 Teil 2:** Welchen Wert hat ein Feld vom Typ eines Typparameters ohne Startwert (`T item;`)? Das gehört zu
  den Generics, Aufgabe M0.9.

## 6. Was der Bauende tut

- Spec 10.6 (*Initialization* bis *Cycles at runtime*) und 10.1 werden nach Abschnitt 4 neu geschrieben, kürzer als
  heute: zuerst die Regeln von Abschnitt 4, dann die offenen Punkte von Abschnitt 5.
- Im Fragen-Dokument bekommen F36, F118 Teil 1 und F124 Teil 2, 3, 4, 5, 8, 10, 12 und 13 sowie F127 je eine
  Antwortzeile.
  - Antworten vom 16.11.2026 erhalten den Wortlaut der vorgelegten Frage aus `progress.md`.
  - Vorschläge erhalten den Vermerk "mit Freigabe des Entwurfs vom 16.11.2026".
  - Teil 7 und 14 bekommen den Vermerk "entfällt nach Teil 4 A".
  - Die Teile 6, 9 und 11 sind schon beantwortet.
- `unsynced` kommt in die Liste der Schlüsselwörter (Spec 2.3, Zeile *classes and objects*). In Spec 10 kommt ein
  eigener Punkt zu `unsynced` dazu. In Spec 14 kommt ein Verweis dazu; Spec 14 gehört zu Strang A.
- Plan 2.1 und 2.4 werden angepasst.
- Tests in `valid/`, `invalid/` und `run/` werden passend ergänzt, zum Beispiel:
  - Fehler bei `a = b + 1` vor `b`;
  - Fehler bei `i32 n;`;
  - das Singleton aus 4.6;
  - Lesen über einen Zeiger ergibt 0.
- CLAUDE.md 5.1 und 5.3 werden angepasst.
- Der Bauende entscheidet nichts. Findet er eine Lücke, kommt sie als neuer Fragenteil an den Besitzer.
