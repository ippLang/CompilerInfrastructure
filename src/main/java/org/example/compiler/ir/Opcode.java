package org.example.compiler.ir;

/**
 * Alle Befehlsarten der IR. Jeder Eintrag erklärt, was der Befehl tut, wie er in Textform aussieht und wann
 * das Frontend ihn erzeugt.
 *
 * <p>Schreibweise der Beispiele: {@code %name} ist ein lokaler Wert, {@code @name} ein globaler, {@code
 * i32} eine 32-Bit-Ganzzahl, {@code i1} ein Wahrheitswert. Die Namen sind von LLVM übernommen – zu jedem
 * Opcode gibt es in der <a href="https://llvm.org/docs/LangRef.html">LLVM Language Reference</a> einen
 * Abschnitt "'xyz' Instruction" mit allen Details (der Link steht jeweils dabei).
 *
 * <p>Für eine erste Mini-Sprache mit nur ganzen Zahlen reichen: {@link #RET}, {@link #BR}, {@link
 * #COND_BR}, {@link #ADD}, {@link #SUB}, {@link #MUL}, {@link #SDIV}, {@link #SREM}, {@link #ICMP}, {@link
 * #ALLOCA}, {@link #LOAD}, {@link #STORE}, {@link #CALL} und {@link #ZEXT}.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://llvm.org/docs/LangRef.html#instruction-reference">LangRef – Instruction
 *       Reference</a>
 *   <li>Am schnellsten lernt man die Befehle, indem man kleine C-Funktionen im <a
 *       href="https://godbolt.org">Compiler Explorer</a> mit {@code -O0 -emit-llvm} übersetzt
 * </ul>
 */
public enum Opcode {

  // ===================================================================================================
  // Terminatoren – beenden einen Basic Block und bestimmen, wo es weitergeht.
  // Jeder Block endet mit genau einem davon.
  // ===================================================================================================

  /**
   * Verlässt die Funktion und gibt optional einen Wert an den Aufrufer zurück.
   *
   * <pre>
   * ret i32 %x        ; C: return x;
   * ret void          ; C: return;   (bzw. Ende einer void-Funktion)
   * </pre>
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#ret-instruction">LangRef: ret</a>
   */
  RET(true),

  /**
   * Unbedingter Sprung zu einem anderen Block.
   *
   * <pre>
   * br label %loop.cond     ; z.B. am Ende eines Schleifenrumpfs zurück zur Bedingung
   * </pre>
   *
   * <p>Erzeugt am Ende von then/else-Zweigen (Sprung hinter das if), am Ende von Schleifenrümpfen und für
   * {@code break}/{@code continue}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#br-instruction">LangRef: br</a>
   */
  BR(true),

  /**
   * Bedingter Sprung: abhängig von einem {@code i1}-Wert zu einem von zwei Blöcken.
   *
   * <pre>
   * br i1 %cond, label %then, label %else    ; wenn %cond == 1 → then, sonst → else
   * </pre>
   *
   * <p>Erzeugt für {@code if}, Schleifenbedingungen und {@code &&}/{@code ||}. In LLVM ist das dieselbe
   * {@code br}-Instruktion, nur mit drei Operanden; hier zur Klarheit ein eigener Opcode.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#br-instruction">LangRef: br</a>
   */
  COND_BR(true),

  /**
   * Mehrfachverzweigung anhand einer Ganzzahl – wie {@code switch} in C.
   *
   * <pre>
   * switch i32 %x, label %default [ i32 0, label %case0
   *                                 i32 1, label %case1 ]
   * </pre>
   *
   * <p>Optional: Ein Frontend kann {@code switch} auch als Kette von {@link #COND_BR} übersetzen. Das
   * Backend macht daraus je nach Fällen eine Vergleichskette oder eine Sprungtabelle.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#switch-instruction">LangRef: switch</a>
   */
  SWITCH(true),

  /**
   * Markiert eine Stelle, die nie erreicht werden kann. Wird sie doch erreicht, ist das Verhalten undefiniert.
   *
   * <p>Nützlich z.B. nach dem Aufruf einer Funktion, die nie zurückkehrt ({@code exit()}), oder am Ende einer
   * Funktion mit Rückgabewert, deren Quelltext auf allen Wegen schon {@code return} enthält – jeder Block
   * braucht ja einen Terminator.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#unreachable-instruction">LangRef: unreachable</a>
   */
  UNREACHABLE(true),

  // ===================================================================================================
  // Ganzzahl-Arithmetik – beide Operanden und das Ergebnis haben denselben Ganzzahltyp.
  // Überläufe "laufen herum" (Rechnung modulo 2^Bitbreite), z.B. für i8: 127 + 1 = -128.
  // ===================================================================================================

  /**
   * Addition. {@code %c = add i32 %a, %b} – C: {@code c = a + b}.
   *
   * <p>Gilt für signed und unsigned, weil das Ergebnis im Zweierkomplement bitgleich ist.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#add-instruction">LangRef: add</a>
   */
  ADD,

  /**
   * Subtraktion. {@code %c = sub i32 %a, %b} – C: {@code c = a - b}. Das unäre Minus {@code -x} wird zu
   * {@code sub i32 0, %x}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#sub-instruction">LangRef: sub</a>
   */
  SUB,

  /**
   * Multiplikation. {@code %c = mul i32 %a, %b} – C: {@code c = a * b}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#mul-instruction">LangRef: mul</a>
   */
  MUL,

  /**
   * Division mit Vorzeichen ("signed"). Rundet Richtung 0: {@code -7 / 2 = -3}. C: {@code a / b} bei
   * {@code int}. Division durch 0 ist undefiniert (auf x86 stürzt das Programm ab).
   *
   * <p>Ob {@code SDIV} oder {@link #UDIV} – entscheidet das Frontend anhand des Quelltyps ({@code int} oder
   * {@code unsigned}), denn die IR-Typen selbst haben kein Vorzeichen.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#sdiv-instruction">LangRef: sdiv</a>
   */
  SDIV,

  /**
   * Division ohne Vorzeichen ("unsigned"): die Bits werden als nicht-negative Zahl gelesen. C: {@code a / b}
   * bei {@code unsigned}. Beispiel mit i8: Bits {@code 11111110} sind signed −2, unsigned 254; {@code sdiv}
   * durch 2 ergibt −1, {@code udiv} durch 2 ergibt 127.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#udiv-instruction">LangRef: udiv</a>
   */
  UDIV,

  /**
   * Divisionsrest mit Vorzeichen; das Ergebnis hat das Vorzeichen des Dividenden: {@code -7 % 2 = -1}. C:
   * {@code a % b} bei {@code int}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#srem-instruction">LangRef: srem</a>
   */
  SREM,

  /**
   * Divisionsrest ohne Vorzeichen. C: {@code a % b} bei {@code unsigned}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#urem-instruction">LangRef: urem</a>
   */
  UREM,

  // ===================================================================================================
  // Gleitkomma-Arithmetik – für float/double (IrType.FloatType), Regeln nach IEEE 754.
  // ===================================================================================================

  /**
   * Gleitkomma-Addition. {@code %c = fadd double %a, %b}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#fadd-instruction">LangRef: fadd</a>
   */
  FADD,

  /**
   * Gleitkomma-Subtraktion. {@code %c = fsub double %a, %b}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#fsub-instruction">LangRef: fsub</a>
   */
  FSUB,

  /**
   * Gleitkomma-Multiplikation. {@code %c = fmul double %a, %b}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#fmul-instruction">LangRef: fmul</a>
   */
  FMUL,

  /**
   * Gleitkomma-Division. {@code %c = fdiv double %a, %b}. Division durch 0 ergibt Unendlich bzw. NaN, kein
   * Absturz.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#fdiv-instruction">LangRef: fdiv</a>
   */
  FDIV,

  /**
   * Gleitkomma-Rest, wie die C-Funktion {@code fmod(a, b)}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#frem-instruction">LangRef: frem</a>
   */
  FREM,

  /**
   * Vorzeichenwechsel einer Gleitkommazahl: {@code %y = fneg double %x} – C: {@code y = -x}. (Nicht {@code
   * fsub 0.0, x}, denn das liefert für {@code x = 0.0} das falsche Vorzeichen: {@code +0.0} statt {@code
   * -0.0}.)
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#fneg-instruction">LangRef: fneg</a>
   */
  FNEG,

  // ===================================================================================================
  // Bitoperationen – arbeiten auf den einzelnen Bits von Ganzzahlen.
  // ===================================================================================================

  /**
   * Bitweises UND. {@code %c = and i32 %a, %b} – C: {@code c = a & b}.
   *
   * <p><b>Achtung:</b> Das logische {@code &&} aus C ist <i>nicht</i> {@code AND}! Bei {@code a && f()} darf
   * {@code f()} nur aufgerufen werden, wenn {@code a} wahr ist. Das übersetzt man mit {@link #COND_BR}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#and-instruction">LangRef: and</a>
   */
  AND,

  /**
   * Bitweises ODER. {@code %c = or i32 %a, %b} – C: {@code c = a | b}. (Auch hier: {@code ||} wird mit
   * Sprüngen übersetzt, nicht mit {@code OR}.)
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#or-instruction">LangRef: or</a>
   */
  OR,

  /**
   * Bitweises exklusives ODER. {@code %c = xor i32 %a, %b} – C: {@code c = a ^ b}.
   *
   * <p>Die IR hat kein bitweises NICHT; {@code ~x} wird zu {@code xor i32 %x, -1} (−1 = alle Bits gesetzt).
   * Logisches {@code !b} für einen {@code i1}-Wert wird zu {@code xor i1 %b, true}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#xor-instruction">LangRef: xor</a>
   */
  XOR,

  /**
   * Verschiebung nach links, rechts wird mit Nullen aufgefüllt: {@code %c = shl i32 %a, 3} – C: {@code
   * a << 3} (entspricht {@code a * 8}). Verschiebung um mindestens die Bitbreite ist undefiniert.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#shl-instruction">LangRef: shl</a>
   */
  SHL,

  /**
   * Logische Verschiebung nach rechts, links wird mit <b>Nullen</b> aufgefüllt. C: {@code a >> n} bei
   * {@code unsigned}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#lshr-instruction">LangRef: lshr</a>
   */
  LSHR,

  /**
   * Arithmetische Verschiebung nach rechts, links wird mit dem <b>Vorzeichenbit</b> aufgefüllt – negative
   * Zahlen bleiben negativ: {@code -8 >> 1 = -4}. C: {@code a >> n} bei {@code int}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#ashr-instruction">LangRef: ashr</a>
   */
  ASHR,

  // ===================================================================================================
  // Speicherzugriffe – alles, was mit Adressen und dem Hauptspeicher zu tun hat.
  // ===================================================================================================

  /**
   * Reserviert Speicher im Stack-Frame der aktuellen Funktion und liefert dessen Adresse ({@code ptr}). Der
   * Speicher wird beim Verlassen der Funktion automatisch frei.
   *
   * <pre>
   * %x = alloca i32          ; C: int x;      (lokale Variable)
   * %buf = alloca [16 x i8]  ; C: char buf[16];
   * </pre>
   *
   * <p>Alle {@code alloca}s gehören an den Anfang des Entry-Blocks, auch für Variablen, die erst später im
   * Quelltext deklariert werden. Nur dann kann {@code mem2reg} sie in Register umwandeln, und das Backend
   * kann eine feste Frame-Größe berechnen.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#alloca-instruction">LangRef: alloca</a>
   */
  ALLOCA,

  /**
   * Liest einen Wert aus dem Speicher.
   *
   * <pre>
   * %v = load i32, ptr %x    ; C: lesender Zugriff auf x, bzw. *p
   * </pre>
   *
   * <p>Der erste Typ sagt, wie viele Bytes gelesen und wie sie interpretiert werden.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#load-instruction">LangRef: load</a>
   */
  LOAD,

  /**
   * Schreibt einen Wert in den Speicher. Liefert kein Ergebnis (Typ {@code void}).
   *
   * <pre>
   * store i32 5, ptr %x      ; C: x = 5;   bzw.  *p = 5;
   * </pre>
   *
   * <p>Reihenfolge der Operanden: erst der Wert, dann die Adresse.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#store-instruction">LangRef: store</a>
   */
  STORE,

  /**
   * "Get Element Pointer" (GEP): berechnet die Adresse eines Array-Elements oder Struct-Felds aus einer
   * Basisadresse. <b>Greift selbst nicht auf den Speicher zu</b> – es ist reine Adressrechnung.
   *
   * <pre>
   * ; C: &amp;arr[i]        (arr ist int[10])
   * %p = getelementptr [10 x i32], ptr %arr, i64 0, i64 %i
   *
   * ; C: &amp;pt-&gt;y       (struct Point { int x; int y; }; pt ist ein Zeiger)
   * %q = getelementptr %Point, ptr %pt, i32 0, i32 1
   * </pre>
   *
   * <p>Der erste Index "geht über den Zeiger" (meist 0), jeder weitere geht eine Ebene tiefer in Array oder
   * Struct. Das Backend macht daraus {@code basis + index * elementgröße + feldoffset}. GEP gilt als der am
   * häufigsten missverstandene LLVM-Befehl – unbedingt die eigene Seite dazu lesen.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#getelementptr-instruction">LangRef: getelementptr</a>
   * @see <a href="https://llvm.org/docs/GetElementPtr.html">The Often Misunderstood GEP Instruction</a>
   */
  GET_ELEMENT_PTR,

  // ===================================================================================================
  // Konvertierungen ("Casts") – wandeln einen Wert in einen anderen Typ um.
  // Das Frontend erzeugt sie für explizite Casts und für implizite Umwandlungen der Quellsprache.
  // ===================================================================================================

  /**
   * Kürzt eine Ganzzahl auf weniger Bits, die oberen Bits fallen weg: {@code %s = trunc i64 %l to i32} – C:
   * {@code (int) someLong}. Aus 300 als i8 wird 44 (300 − 256).
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#trunc-to-instruction">LangRef: trunc</a>
   */
  TRUNC,

  /**
   * Verbreitert eine Ganzzahl und füllt oben mit <b>Nullen</b> auf ("zero extend"): {@code %l = zext i32 %u
   * to i64} – für {@code unsigned}-Werte. Sehr häufig auch: Vergleichsergebnis {@code i1} in {@code int}
   * umwandeln ({@code zext i1 %c to i32} ergibt 0 oder 1).
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#zext-to-instruction">LangRef: zext</a>
   */
  ZEXT,

  /**
   * Verbreitert eine Ganzzahl und füllt oben mit dem <b>Vorzeichenbit</b> auf ("sign extend"), damit
   * negative Zahlen negativ bleiben: {@code %l = sext i32 %i to i64} – C: {@code (long) someInt}. Aus i8 −1
   * ({@code 11111111}) wird i32 −1, nicht 255.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#sext-to-instruction">LangRef: sext</a>
   */
  SEXT,

  /**
   * Gleitkomma verkleinern: {@code double} → {@code float}, mit Genauigkeitsverlust. C: {@code (float) d}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#fptrunc-to-instruction">LangRef: fptrunc</a>
   */
  FPTRUNC,

  /**
   * Gleitkomma vergrößern: {@code float} → {@code double}, verlustfrei. C: {@code (double) f}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#fpext-to-instruction">LangRef: fpext</a>
   */
  FPEXT,

  /**
   * Gleitkomma → Ganzzahl mit Vorzeichen, Nachkommastellen werden abgeschnitten: {@code (int) -3.7 == -3}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#fptosi-to-instruction">LangRef: fptosi</a>
   */
  FPTOSI,

  /**
   * Gleitkomma → Ganzzahl ohne Vorzeichen. C: {@code (unsigned) d}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#fptoui-to-instruction">LangRef: fptoui</a>
   */
  FPTOUI,

  /**
   * Ganzzahl mit Vorzeichen → Gleitkomma. C: {@code (double) i}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#sitofp-to-instruction">LangRef: sitofp</a>
   */
  SITOFP,

  /**
   * Ganzzahl ohne Vorzeichen → Gleitkomma. C: {@code (double) u}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#uitofp-to-instruction">LangRef: uitofp</a>
   */
  UITOFP,

  /**
   * Adresse → Ganzzahl. C: {@code (intptr_t) p}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#ptrtoint-to-instruction">LangRef: ptrtoint</a>
   */
  PTRTOINT,

  /**
   * Ganzzahl → Adresse. C: {@code (int*) 0x1000}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#inttoptr-to-instruction">LangRef: inttoptr</a>
   */
  INTTOPTR,

  /**
   * Interpretiert dieselben Bits als anderen Typ gleicher Größe, ohne etwas umzurechnen. Z.B. die Bits eines
   * {@code float} als {@code i32} ansehen ({@code bitcast float %f to i32}). Mit untypisierten Zeigern
   * selten nötig.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#bitcast-to-instruction">LangRef: bitcast</a>
   */
  BITCAST,

  // ===================================================================================================
  // Sonstiges
  // ===================================================================================================

  /**
   * Vergleicht zwei Ganzzahlen oder Zeiger und liefert {@code i1} (1 = wahr, 0 = falsch). Welcher Vergleich,
   * steht im {@link CompareInstruction.Predicate Prädikat}.
   *
   * <pre>
   * %c = icmp slt i32 %a, %b    ; C: a &lt; b   (s = signed, lt = less than)
   * %e = icmp eq  i32 %a, 0     ; C: a == 0
   * </pre>
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#icmp-instruction">LangRef: icmp</a>
   */
  ICMP,

  /**
   * Vergleicht zwei Gleitkommazahlen und liefert {@code i1}. {@code %c = fcmp olt double %a, %b} – C:
   * {@code a < b}. Besonderheit: der Sonderwert NaN ("not a number"), siehe {@link
   * CompareInstruction.Predicate}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#fcmp-instruction">LangRef: fcmp</a>
   */
  FCMP,

  /**
   * Der Phi-Knoten der SSA-Form: wählt einen Wert abhängig davon, aus welchem Vorgängerblock man gekommen
   * ist.
   *
   * <pre>
   * %x = phi i32 [ 1, %then ], [ 2, %else ]   ; kam ich aus then → 1, aus else → 2
   * </pre>
   *
   * <p>Muss am Anfang eines Blocks stehen. Das Frontend braucht Phi-Knoten anfangs nicht zu erzeugen (siehe
   * {@link #ALLOCA}); der {@code mem2reg}-Pass fügt sie ein. Ausführlich erklärt bei {@link PhiInstruction}.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#phi-instruction">LangRef: phi</a>
   */
  PHI,

  /**
   * Wählt ohne Sprung einen von zwei Werten: {@code %m = select i1 %c, i32 %a, i32 %b} – C: {@code m = c ?
   * a : b}. Nur geeignet, wenn beide Seiten schon berechnet sind und keine Nebenwirkungen haben;
   * Optimierungen erzeugen {@code select} gern aus kleinen if/else-Konstrukten.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#select-instruction">LangRef: select</a>
   */
  SELECT,

  /**
   * Ruft eine Funktion auf und liefert ihren Rückgabewert (bzw. {@code void}).
   *
   * <pre>
   * %r = call i32 &#64;add(i32 1, i32 2)       ; C: r = add(1, 2);
   * call void &#64;print(i32 %x)               ; C: print(x);
   * %s = call i32 %fp(i32 3)                  ; Aufruf über Funktionszeiger
   * </pre>
   *
   * <p>Wie die Argumente in Register oder auf den Stack kommen, regelt erst das Backend.
   *
   * @see <a href="https://llvm.org/docs/LangRef.html#call-instruction">LangRef: call</a>
   */
  CALL;

  private final boolean terminator;

  Opcode() {
    this(false);
  }

  Opcode(boolean terminator) {
    this.terminator = terminator;
  }

  /** {@code true} für Befehle, die einen Basic Block beenden ({@link #RET}, {@link #BR}, ...). */
  public boolean isTerminator() {
    return terminator;
  }
}
