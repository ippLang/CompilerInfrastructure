/**
 * Ein Compiler nach dem Vorbild von LLVM/Clang – Architekturübersicht für Einsteiger.
 *
 * <p><b>Hier anfangen.</b> Diese Datei erklärt das große Ganze, die Fachbegriffe und in welcher Reihenfolge
 * man die Interfaces am besten implementiert. Jedes Interface im Projekt hat zusätzlich eine eigene
 * Erklärung und einen Abschnitt "Recherche" mit Links und Suchbegriffen zum Weiterlesen.
 *
 * <h2>Was macht ein Compiler?</h2>
 *
 * <p>Ein Compiler übersetzt ein Programm aus einer für Menschen gedachten Sprache (z.B. C) in Maschinencode,
 * also die Bytes, die eine CPU direkt ausführt. Das passiert nicht in einem Schritt, sondern in einer Kette
 * von Phasen. Jede Phase hat eine klar definierte Eingabe und Ausgabe – genau diese Übergabepunkte sind die
 * Interfaces in diesem Projekt.
 *
 * <pre>
 *  Quelltext            int add(int a, int b) { return a + b; }
 *      │
 *      ▼  frontend      versteht EINE Quellsprache (Syntax, Typen, Regeln)
 *  IR (Zwischencode)    define i32 @add(i32 %a, i32 %b) { %r = add i32 %a, %b   ret i32 %r }
 *      │
 *      ▼  middleend     optimiert die IR – unabhängig von Sprache und CPU
 *  IR (optimiert)
 *      │
 *      ▼  backend       kennt EINE CPU-Architektur (Befehle, Register, Aufrufkonvention)
 *  Objektdatei (.o)     Maschinencode, aber Adressen aus anderen Dateien sind noch Lücken
 *      │
 *      ▼  linker        fügt alle Objektdateien und Bibliotheken zusammen, füllt die Lücken
 *  Programm (.exe/ELF)  kann vom Betriebssystem gestartet werden
 * </pre>
 *
 * <p><b>Warum diese Aufteilung?</b> Wer N Sprachen auf M CPUs unterstützen will, müsste ohne gemeinsame IR
 * N×M Compiler schreiben. Mit IR sind es N Frontends + M Backends, und alle profitieren von denselben
 * Optimierungen im Middle End. Genau so funktioniert LLVM: Clang (C/C++), rustc (Rust) und swiftc (Swift)
 * erzeugen alle LLVM-IR und teilen sich Optimierer und Backends.
 *
 * <h2>Die Pakete</h2>
 *
 * <ul>
 *   <li>{@link org.example.compiler.common} – Dinge, die alle Phasen brauchen (Quelldatei, Fehlermeldungen,
 *       Optionen, Zielsystem)
 *   <li>{@link org.example.compiler.frontend} – Quelltext → IR, eine Implementierung pro Sprache
 *   <li>{@link org.example.compiler.ir} – das Datenmodell der Zwischendarstellung
 *   <li>{@link org.example.compiler.middleend} – Optimierungen auf der IR
 *   <li>{@link org.example.compiler.backend} – IR → Maschinencode, eine Implementierung pro CPU
 *   <li>{@link org.example.compiler.object} – Modell einer Objektdatei (Übergabe Backend → Linker)
 *   <li>{@link org.example.compiler.linker} – Objektdateien → ausführbares Programm
 *   <li>{@link org.example.compiler.driver} – verbindet alles zu einem Compiler-Aufruf
 * </ul>
 *
 * <h2>Glossar</h2>
 *
 * <dl>
 *   <dt>Token
 *   <dd>Ein "Wort" des Quelltexts: Schlüsselwort, Name, Zahl, Operator. {@code x = 42;} sind vier Tokens.
 *   <dt>AST (Abstract Syntax Tree)
 *   <dd>Der Quelltext als Baum. {@code 1 + 2 * 3} wird zu {@code Plus(1, Mal(2, 3))}.
 *   <dt>IR (Intermediate Representation)
 *   <dd>Zwischencode: einfacher als die Quellsprache, aber noch nicht an eine CPU gebunden.
 *   <dt>SSA (Static Single Assignment)
 *   <dd>Regel der IR: jeder Wert wird genau einmal zugewiesen. Statt {@code x = 1; x = x + 1;} heißt es
 *       {@code x1 = 1; x2 = x1 + 1}. Das macht Optimierungen viel einfacher.
 *   <dt>Basic Block
 *   <dd>Folge von Befehlen ohne Sprünge dazwischen; nur der letzte Befehl darf springen.
 *   <dt>CFG (Control Flow Graph)
 *   <dd>Der Graph aller Basic Blocks einer Funktion, verbunden durch die möglichen Sprünge.
 *   <dt>Pass
 *   <dd>Ein Durchlauf über die IR, der sie analysiert oder verbessert (z.B. "entferne toten Code").
 *   <dt>Register
 *   <dd>Sehr schneller Speicherplatz direkt in der CPU; x86-64 hat 16 Allzweckregister (rax, rbx, ...).
 *   <dt>ABI / Aufrufkonvention
 *   <dd>Vereinbarung, wie Funktionen Argumente und Rückgabewerte übergeben – damit Code verschiedener
 *       Compiler zusammenpasst.
 *   <dt>Objektdatei
 *   <dd>Maschinencode einer einzelnen Quelldatei, noch nicht lauffähig ({@code .o} / {@code .obj}).
 *   <dt>Symbol
 *   <dd>Name einer Funktion oder globalen Variable in einer Objektdatei, z.B. {@code main}.
 *   <dt>Relocation
 *   <dd>Eine "Lücke" im Maschinencode, in die der Linker später eine Adresse einträgt.
 *   <dt>Target Triple
 *   <dd>Beschreibung des Zielsystems, z.B. {@code x86_64-pc-windows-msvc}.
 * </dl>
 *
 * <h2>Empfohlene Reihenfolge der Umsetzung</h2>
 *
 * <p>Ziel ist, möglichst früh ein lauffähiges Programm zu erzeugen und dann Stück für Stück zu verbessern.
 *
 * <ol>
 *   <li><b>Mini-Sprache festlegen.</b> Nur ganze Zahlen ({@code int}), Funktionen, lokale Variablen,
 *       {@code if}, {@code while}, {@code return}, Rechenoperatoren. Keine Strings, Arrays oder Structs am
 *       Anfang. Ein paar Beispielprogramme aufschreiben (z.B. Fakultät, Fibonacci).
 *   <li><b>common</b> implementieren: einfache Records/Klassen für {@code SourceFile},
 *       {@code DiagnosticReporter} (eine Liste), {@code CompilerOptions}.
 *   <li><b>Frontend:</b> {@code Lexer} → {@code Parser} → {@code SemanticAnalyzer}. Mit JUnit testen, ob
 *       Beispielprogramme richtig zerlegt werden.
 *   <li><b>IR:</b> Datenstrukturen, {@code IrBuilder} und vor allem {@code IrPrinter} – damit man sieht, was
 *       man erzeugt. Dann {@code IrVerifier}.
 *   <li><b>IrGenerator:</b> AST → IR. Lokale Variablen zunächst als {@code alloca} + {@code load}/{@code
 *       store}, ganz ohne Phi-Knoten. So macht es Clang mit {@code -O0} auch.
 *   <li><b>Einfachstes Backend für x86-64:</b> jede IR-Instruktion wird stur in feste Maschinenbefehle
 *       übersetzt, jeder Wert liegt auf dem Stack (keine echte Registerzuteilung), Ausgabe als
 *       Assembler-Text über den {@code AsmPrinter}.
 *   <li><b>Erstes lauffähiges Programm:</b> den Assembler-Text mit vorhandenen Werkzeugen assemblieren und
 *       linken, z.B. {@code clang programm.s -o programm.exe}. Ab hier läuft der Compiler Ende-zu-Ende!
 *   <li><b>Middle End:</b> erste Passes – Konstantenfaltung, Entfernen von totem Code, {@code mem2reg}.
 *   <li><b>Echte Registerzuteilung</b> (Linear Scan) und einfache Peephole-Optimierungen im Backend.
 *   <li><b>Eigener ObjectWriter und Linker</b> zuletzt – das ist viel Detailarbeit mit Binärformaten.
 *       Tipp: Ein statisch gelinktes Linux-ELF-Programm (z.B. unter WSL) ist deutlich einfacher als ein
 *       Windows-PE-Programm, weil man unter Linux ohne Bibliotheken direkt das Betriebssystem aufrufen kann.
 * </ol>
 *
 * <p><b>Wichtigster Trick:</b> Bei jedem Schritt mit einem echten Compiler vergleichen. Im <a
 * href="https://godbolt.org">Compiler Explorer</a> C-Code eingeben und Clang wählen: ohne Optionen sieht man
 * den Assembler-Code, mit {@code -O0 -emit-llvm} die LLVM-IR, mit {@code -O2 -emit-llvm} die optimierte IR.
 * Lokal geht das mit {@code clang -S -emit-llvm -O0 datei.c} (erzeugt {@code datei.ll}).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li>Überblick über alle Phasen, sehr einsteigerfreundlich: <a
 *       href="https://craftinginterpreters.com/a-map-of-the-territory.html">Crafting Interpreters – A Map of
 *       the Territory</a> (das ganze Buch ist kostenlos online)
 *   <li>Ein Compiler mit LLVM Schritt für Schritt: <a
 *       href="https://llvm.org/docs/tutorial/MyFirstLanguageFrontend/index.html">LLVM Kaleidoscope
 *       Tutorial</a>
 *   <li>Eigener C-Compiler bis zum x86-64-Assembler, Schritt für Schritt: Nora Sandler, "Writing a C
 *       Compiler" (No Starch Press, 2024) und ihre <a
 *       href="https://norasandler.com/2017/11/29/Write-a-Compiler.html">Blogserie</a>
 *   <li>Kompletter Compiler in Java inklusive Backend und Registerzuteilung: Andrew Appel, "Modern Compiler
 *       Implementation in Java"
 *   <li>Standardwerk für Middle End und Backend: Cooper/Torczon, "Engineering a Compiler"
 *   <li>Klassiker ("Drachenbuch"): Aho/Lam/Sethi/Ullman, "Compilers: Principles, Techniques, and Tools"
 *   <li>Kleiner, gut lesbarer C-Compiler mit Commit-für-Commit-Historie: <a
 *       href="https://github.com/rui314/chibicc">chibicc</a>
 *   <li>Kleines, gut lesbares Backend mit eigener SSA-IR (Alternative zu LLVM zum Abschauen): <a
 *       href="https://c9x.me/compile/">QBE</a>
 *   <li>Suchbegriffe: "compiler pipeline", "three-phase compiler design", "LLVM architecture"
 * </ul>
 */
package org.example.compiler;
