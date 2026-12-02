/**
 * Frontend für die Sprache <b>i++</b> (Dateiendung {@code .ipp}).
 *
 * <p>Alle Klassen sind noch Gerüste und werfen {@link UnsupportedOperationException}. Reihenfolge der
 * Umsetzung:
 *
 * <ol>
 *   <li>Beispielprogramme schreiben (z.B. unter {@code src/test/resources/ipp/})
 *   <li>{@link org.example.compiler.frontend.ipp.IppTokenKind} und {@link
 *       org.example.compiler.frontend.ipp.IppLexer} – mit JUnit-Tests
 *   <li>AST-Knoten in {@link org.example.compiler.frontend.ipp.ast} und {@link
 *       org.example.compiler.frontend.ipp.IppParser} – mit JUnit-Tests
 *   <li>{@link org.example.compiler.frontend.ipp.IppAnalyzer} (Namen und Typen prüfen)
 *   <li>{@link org.example.compiler.frontend.ipp.IppIrGenerator} (erst, wenn die IR-Implementierung steht)
 * </ol>
 *
 * <p>Wie jeder Schritt funktioniert, steht in den Interfaces im Paket {@link org.example.compiler.frontend}.
 *
 * <h2>Beispielprogramm</h2>
 *
 * <pre>
 * // Globale Konstante: überall in der Datei sichtbar
 * const i32 MAX_ANZAHL = 10;
 *
 * // Funktion ohne Rückgabewert
 * fn functionName() {
 *   i32 varName = 1234;
 *   varName = varName + 1;
 * }
 *
 * // Funktion mit Parametern und Rückgabetyp
 * fn i64 fakultaet(i32 n) {
 *   i64 ergebnis = 1;
 *   for (i32 i = 2; i &lt;= n; i++) {
 *     ergebnis = ergebnis * cast&lt;i64&gt;(i);
 *   }
 *   return ergebnis;
 * }
 *
 * fn i64 main() {
 *   i32 summe = 0;
 *   i32 zaehler = 0;
 *   while (zaehler &lt; MAX_ANZAHL) {
 *     summe += zaehler;
 *     zaehler++;
 *   }
 *
 *   const f64 FAKTOR = 1.5;           // lokale Konstante
 *   chr buchstabe = 'A';
 *   u8 helligkeit = 255;
 *   f64 pi = 3.14159;
 *   bool fertig = summe &gt; 40 &amp;&amp; buchstabe == 'A';
 *
 *   if (fertig) {
 *     return 0;
 *   } else {
 *     return 1;
 *   }
 * }
 * </pre>
 *
 * <h2>Datentypen</h2>
 *
 * <pre>
 * i++-Typ   Bedeutung                              Wertebereich                     IR-Typ ({@link org.example.compiler.ir.IrType})
 * -------   ------------------------------------   ------------------------------   --------------
 * i8        ganze Zahl, 8 Bit, mit Vorzeichen      -128 .. 127                      IntegerType(8)
 * i16       ganze Zahl, 16 Bit, mit Vorzeichen     -32 768 .. 32 767                IntegerType(16)
 * i32       ganze Zahl, 32 Bit, mit Vorzeichen     ca. -2,1 Mrd. .. 2,1 Mrd.        IntegerType(32)
 * i64       ganze Zahl, 64 Bit, mit Vorzeichen     ca. -9,2 .. 9,2 Trillionen       IntegerType(64)
 * u8        ganze Zahl, 8 Bit, ohne Vorzeichen     0 .. 255                         IntegerType(8)
 * u16       ganze Zahl, 16 Bit, ohne Vorzeichen    0 .. 65 535                      IntegerType(16)
 * u32       ganze Zahl, 32 Bit, ohne Vorzeichen    0 .. ca. 4,3 Mrd.                IntegerType(32)
 * u64       ganze Zahl, 64 Bit, ohne Vorzeichen    0 .. ca. 18,4 Trillionen         IntegerType(64)
 * f32       Gleitkommazahl, 32 Bit (float)         ca. 7 Stellen genau              FloatType(32)
 * f64       Gleitkommazahl, 64 Bit (double)        ca. 15 Stellen genau             FloatType(64)
 * chr       eine UTF-16-Einheit, 2 Byte            0 .. 65 535                      IntegerType(16)
 * bool      true / false                                                            IntegerType(1)
 * </pre>
 *
 * <p><b>Signed und unsigned haben denselben IR-Typ</b> ({@code i32} und {@code u32} sind beide {@code
 * IntegerType(32)}), denn die IR kennt kein Vorzeichen. Der Unterschied steckt in den Befehlen, die der
 * {@link org.example.compiler.frontend.ipp.IppIrGenerator} je nach i++-Typ wählt:
 *
 * <pre>
 * Operation          signed (i8 .. i64)     unsigned (u8 .. u64)
 * ----------------   --------------------   --------------------
 * a / b              SDIV                   UDIV
 * a % b              SREM                   UREM
 * a &lt; b, a &lt;= b ...  ICMP SLT, SLE, ...     ICMP ULT, ULE, ...
 * Cast nach größer   SEXT                   ZEXT
 * Cast nach f32/f64  SITOFP                 UITOFP
 * Cast von f32/f64   FPTOSI                 FPTOUI
 * a + b, a - b, a * b, ==, !=   gleich für beide (ADD, SUB, MUL, ICMP EQ/NE)
 * </pre>
 *
 * <p>Deshalb muss der {@link org.example.compiler.frontend.ipp.IppAnalyzer} sich für jeden Ausdruck den i++-Typ merken
 * – der IR-Typ allein reicht nicht aus.
 *
 * <h2>Lexikalische Regeln (für den Lexer)</h2>
 *
 * <ul>
 *   <li><b>Schlüsselwörter:</b> {@code fn const return if else while for break continue true false cast} und alle
 *       Typnamen {@code i8 i16 i32 i64 u8 u16 u32 u64 f32 f64 chr bool} (Auszug; vollständige Liste: Spec 2.3).
 *       Achtung: {@code i32} sieht aus wie ein Bezeichner –
 *       der Lexer muss erst das ganze Wort lesen und dann in der Schlüsselwort-Tabelle nachschauen.
 *   <li><b>Bezeichner ({@code IDENT}):</b> beginnt mit Buchstabe oder {@code _}, danach Buchstaben, Ziffern,
 *       {@code _}.
 *   <li><b>Ganzzahl ({@code INT_LITERAL}):</b> {@code 0}, {@code 1234}.
 *   <li><b>Gleitkommazahl ({@code FLOAT_LITERAL}):</b> Dezimalzahl mit Punkt, Exponent ({@code e}) und/oder
 *       Suffix {@code f}, z.B. {@code 3.14}, {@code 3.}, {@code .5}, {@code 1e5}, {@code 1f}, {@code 3.14f}
 *       (Spec 2.5; mit {@code f} Typ {@code f32}, sonst {@code f64}).
 *   <li><b>Zeichen ({@code CHAR_LITERAL}):</b> eine UTF-16-Einheit ({@code U+0000} bis {@code U+FFFF}) oder eine
 *       Escape-Sequenz in einfachen Anführungszeichen, z.B. {@code 'A'}, mit {@code '\n'}, {@code '\r'},
 *       {@code '\t'}, {@code '\0'}, {@code '\\'}, {@code '\"'}, {@code '\''} und
 *       <code>'&#92;uXXXX'</code> (Spec 2.6, 2.8).
 *   <li><b>Operatoren:</b> {@code + - * / % = += -= *= /= ++ -- == != < <= > >= && || !}, dazu {@code ( ) {
 *       } , ;}. Längste Übereinstimmung zuerst: {@code ++} vor {@code +=} vor {@code +}.
 *   <li><b>Kommentare:</b> {@code //} bis zum Zeilenende, {@code /*} bis zum ersten {@code *}{@code /} (Spec 2.1).
 * </ul>
 *
 * <h2>Grammatik (für den Parser)</h2>
 *
 * <p>EBNF-Schreibweise wie in {@link org.example.compiler.frontend.Parser}: {@code *} = beliebig oft,
 * {@code ?} = optional, {@code |} = oder. Großgeschriebenes kommt direkt vom Lexer.
 *
 * <pre>
 * program      = ( function | constDecl ";" )* EOF ;
 * constDecl    = "const" type IDENT "=" expr ;
 * function     = "fn" type? IDENT "(" params? ")" block ;
 * params       = param ( "," param )* ;
 * param        = type IDENT ;
 * type         = "i8" | "i16" | "i32" | "i64"
 *              | "u8" | "u16" | "u32" | "u64"
 *              | "f32" | "f64" | "chr" | "bool" ;
 *
 * block        = "{" statement* "}" ;
 * statement    = varDecl ";"
 *              | constDecl ";"
 *              | simpleStmt ";"
 *              | ifStmt
 *              | "while" "(" expr ")" block
 *              | "for" "(" forInit? ";" expr? ";" simpleStmt? ")" block
 *              | "return" expr? ";"
 *              | "break" ";"
 *              | "continue" ";"
 *              | block ;
 * ifStmt       = "if" "(" expr ")" block ( "else" ( ifStmt | block ) )? ;
 * varDecl      = type IDENT ( "=" expr )? ;
 * forInit      = varDecl | simpleStmt ;
 * simpleStmt   = IDENT ( "=" | "+=" | "-=" | "*=" | "/=" ) expr
 *              | IDENT ( "++" | "--" )
 *              | call ;
 *
 * expr         = logicExpr ;
 * logicExpr    = comparison ( ( "&amp;&amp;" comparison )+ | ( "||" comparison )+ )? ;
 * comparison   = additive ( ( "&lt;" | "&lt;=" | "&gt;" | "&gt;=" | "==" | "!=" ) additive )? ;
 * additive     = term ( ( "+" | "-" ) term )* ;
 * term         = unary ( ( "*" | "/" | "%" ) unary )* ;
 * unary        = ( "-" | "!" ) unary
 *              | primary ;
 * primary      = INT_LITERAL | FLOAT_LITERAL | CHAR_LITERAL | "true" | "false"
 *              | "cast" "&lt;" type "&gt;" "(" expr ")"  // Cast, z.B. cast&lt;i64&gt;(x)
 *              | call
 *              | IDENT
 *              | "(" expr ")" ;
 * call         = IDENT "(" ( expr ( "," expr )* )? ")" ;
 * </pre>
 *
 * <p>Hinweise für den Parser:
 *
 * <ul>
 *   <li>Nach {@code fn} entscheidet das nächste Token: Ist es ein Typ-Schlüsselwort ({@code fn i64
 *       fakultaet()}), ist das der Rückgabetyp und danach kommt der Name. Ist es ein {@code IDENT} ({@code fn
 *       functionName()}), gibt die Funktion nichts zurück.
 *   <li>Auf oberster Ebene beginnt alles mit {@code fn} (Funktion) oder {@code const} (globale Konstante).
 *   <li>Ein Statement, das mit {@code const} beginnt, ist eine lokale Konstante.
 *   <li>Ein Statement, das mit einem Typ-Schlüsselwort beginnt, ist immer eine Variablendeklaration. Eines,
 *       das mit {@code IDENT} beginnt, ist Zuweisung, {@code ++}/{@code --} oder Aufruf – das entscheidet das
 *       <i>nächste</i> Token ({@code =}, {@code +=}, {@code ++}, {@code (}).
 *   <li>Ein Cast beginnt mit {@code cast<...>(...)} (Spec 4.1); {@code (} in einem Ausdruck beginnt immer
 *       einen geklammerten Ausdruck.
 *   <li>Vergleiche ({@code <}, {@code <=}, {@code >}, {@code >=}, {@code ==}, {@code !=}) dürfen nicht verkettet
 *       werden ({@code a < b < c} ist ein Fehler), und {@code &&} und {@code ||} dürfen nicht ohne Klammern gemischt
 *       werden (Spec 7.1, Stufen 5 und 6).
 *   <li>{@code i++}, {@code +=} und {@code =} sind bewusst nur als Statement erlaubt, nicht mitten in
 *       Ausdrücken ({@code a = b++ + c} gibt es nicht). Das erspart viele Sonderfälle und schwer lesbaren
 *       Code.
 * </ul>
 *
 * <h2>Typregeln (für den IppAnalyzer)</h2>
 *
 * <ul>
 *   <li><b>Keine automatischen Umwandlungen:</b> Beide Seiten von {@code +}, {@code ==}, {@code =} usw.
 *       müssen denselben Typ haben. {@code i64 x = n;} mit {@code n} vom Typ {@code i32} ist ein Fehler;
 *       richtig ist {@code i64 x = cast<i64>(n);}. Das ist am einfachsten zu prüfen und vermeidet Überraschungen.
 *   <li><b>Signed und unsigned nie mischen:</b> {@code i32 + u32} ist ein Fehler, ebenso {@code i32 < u32}.
 *       In C ergibt {@code -1 < 1u} überraschend {@code false}, weil -1 heimlich zu 4 294 967 295 wird –
 *       genau das verhindert diese Regel. Wer mischen will, castet: {@code cast<i64>(a) + cast<i64>(b)}.
 *   <li><b>Literale:</b> {@code 1234} darf für jeden Ganzzahltyp stehen, wenn der Wert
 *       hineinpasst ({@code u8 x = 300;} und {@code u32 x = -1;} sind Fehler). {@code 3.14} hat den Typ {@code f64},
 *       {@code 3.14f} den Typ {@code f32}. Ohne Kontext ist eine Ganzzahl {@code i32} (Ausnahmen offen, Spec 4.2).
 *   <li>Unäres Minus nur für signed Ganzzahlen und Gleitkommazahlen, nicht für {@code u8} ... {@code u64}.
 *   <li><b>Überlauf</b> zur Laufzeit "läuft herum": {@code u8} 255 + 1 ergibt 0, {@code i8} 127 + 1 ergibt
 *       -128. (Das liefert die IR automatisch; man muss nichts extra tun.)
 *   <li>Bedingungen von {@code if}, {@code while}, {@code for} müssen {@code bool} sein. {@code &&}, {@code
 *       ||}, {@code !} nehmen und liefern {@code bool}; Vergleiche liefern {@code bool}.
 *   <li>{@code %} nur für Ganzzahlen. Rechnen mit {@code chr} und {@code bool} ist verboten (erlaubt sind
 *       {@code ==} und {@code !=}; {@code <}, {@code <=}, {@code >}, {@code >=} und Casts mit {@code chr} oder
 *       {@code bool} sind in Spec 4.1/4.3 offen).
 *   <li>Variablen gelten vom Ort ihrer Deklaration bis zum Ende ihres Blocks; die Variable aus einem {@code
 *       for}-Kopf nur innerhalb der Schleife. Doppelte Deklaration im selben Block ist ein Fehler.
 *   <li>Funktionen mit Rückgabetyp brauchen auf jedem Weg ein {@code return} mit Wert; Funktionen ohne
 *       Rückgabetyp nur {@code return;} ohne Wert.
 *   <li>{@code break} und {@code continue} nur innerhalb von Schleifen.
 * </ul>
 *
 * <h2>Konstanten ({@code const})</h2>
 *
 * <ul>
 *   <li>Eine Konstante muss bei der Deklaration einen Wert bekommen ({@code const i32 X;} ist ein Fehler).
 *   <li>Danach darf sie nie mehr verändert werden: {@code X = 5;}, {@code X += 1;} und {@code X++;} meldet der
 *       {@link org.example.compiler.frontend.ipp.IppAnalyzer} als Fehler, z.B. "X ist eine Konstante und kann
 *       nicht verändert werden".
 *   <li><b>Lokale Konstanten</b> (in einer Funktion) dürfen mit jedem Ausdruck initialisiert werden, auch mit
 *       Parametern oder Funktionsaufrufen – wie {@code const} in C++. Sie gelten wie Variablen bis zum Ende
 *       ihres Blocks.
 *   <li><b>Globale Konstanten</b> (außerhalb von Funktionen) sind in allen Funktionen der Datei sichtbar,
 *       auch in Funktionen, die weiter oben stehen. Ihr Wert muss schon beim Übersetzen feststehen: erlaubt
 *       sind Literale, andere globale Konstanten, Rechenoperatoren und Casts ({@code const i32 B = A * 2;}),
 *       aber keine Funktionsaufrufe. Der Analyzer rechnet den Wert gleich aus.
 *   <li>Namenskonvention (kein Muss): Konstanten in Großbuchstaben, z.B. {@code MAX_ANZAHL}.
 * </ul>
 *
 * <p><b>In der IR:</b> Eine lokale Konstante wird wie eine Variable übersetzt ({@code alloca} + {@code
 * store}); dass sie sich nie ändert, hat schon der Analyzer sichergestellt. Den Wert einer globalen Konstante
 * setzt der {@link org.example.compiler.frontend.ipp.IppIrGenerator} an jeder Verwendung direkt als {@link
 * org.example.compiler.ir.Constant} ein – sie braucht dann gar keinen Speicherplatz.
 *
 * <h2>Offene Entscheidungen</h2>
 *
 * <ul>
 *   <li>Globale (veränderbare) Variablen, Arrays, Strings, Ausgabe auf der Konsole (z.B. eine eingebaute Funktion
 *       {@code print})?
 * </ul>
 */
package org.example.compiler.frontend.ipp;
