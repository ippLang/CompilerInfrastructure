package org.example.generator;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Eine Adresse aus einer Änderungsliste: welche Zieldatei ({@link #path()}) und welcher Bereich darin
 * ({@link #form()}). Sie steht hinter {@code @ } in einer Adresszeile oder als {@code <Ziel>} hinter
 * {@code kopiere}/{@code verschiebe} (Entwurf 4.2, 4.10).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>{@link #parse(String)} zerlegt den Text zuerst in Wörter ({@link #words(String)}): genau ein Leerzeichen
 * trennt zwei Wörter, ein Wort in {@code "…"} darf Leerzeichen enthalten. Danach entscheidet das erste Wort über
 * die Form: ein Kurzname ({@code spec}, {@code q}, {@code plan}, {@code design}), {@code java}, {@code gen} oder
 * ein Pfad.
 * Kurznamen werden hier schon in ihren Pfad relativ zu {@code --root} übersetzt. Ob die Datei existiert und ob
 * der Bereich etwas findet, prüft erst die Ausführung ({@link EditCommand}, {@link Regions}).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://pubs.opengroup.org/onlinepubs/9699919799/utilities/V3_chap02.html#tag_18_06_05">POSIX
 *       Shell – Field Splitting</a> (Vorbild für Wörter mit Anführungszeichen, hier stark vereinfacht)
 *   <li><a href="https://www.gnu.org/software/sed/manual/html_node/Addresses-overview.html">GNU sed –
 *       Addresses</a> (Zeilenbereiche als Adresse einer Änderung)
 *   <li>Suchbegriffe: "structural addressing", "quoted word tokenizer"
 * </ul>
 *
 * @param path Pfad der Zieldatei, wie geschrieben (relativ zu {@code --root} oder absolut)
 * @param form der Bereich in der Zieldatei
 */
record Address(String path, Form form) {
  /** Pfad des Kurznamens {@code spec}. */
  static final String SPEC = "src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md";
  /** Pfad des Kurznamens {@code q}. */
  static final String QUESTIONS = "docs/superpowers/specs/2026-10-28-open-questions.md";
  /** Pfad des Kurznamens {@code plan}. */
  static final String PLAN = "docs/superpowers/plans/2026-11-02-arbeitsplan.md";
  /** Pfad des Kurznamens {@code design}. */
  static final String DESIGN = "docs/superpowers/specs/2026-10-28-ipp-reference-compiler-design.md";

  /** Ordner der Beschreibungen, relativ zu {@code --root}; die Adresse {@code @ gen} gilt darin. */
  static final String GEN_DIR = "src/main/resources/generatorFiles";

  private static final Pattern RANGE = Pattern.compile("([0-9]+)-([0-9]+)");
  private static final Pattern NUMBER = Pattern.compile("[0-9]+(\\.[0-9]+)*");
  private static final Pattern QUESTION = Pattern.compile("F[0-9]+");
  private static final Pattern DIGITS = Pattern.compile("[0-9]+");
  private static final String IDENT = "[\\p{L}_$][\\p{L}\\p{N}_$]*";
  private static final String PARAM = IDENT + "(\\[\\])*(\\.\\.\\.)?";
  private static final Pattern JAVA = Pattern.compile(IDENT + "(\\." + IDENT + ")*(#(" + IDENT + "|<init>)"
      + "(\\((" + PARAM + "(," + PARAM + ")*)?\\))?)?");

  /** Der Bereich einer Adresse (Entwurf 4.2, Tabelle "Erlaubte Formen"). */
  sealed interface Form permits Whole, Lines, Section, Question, PlanText, Java, Gen {
  }

  /** Die ganze Zieldatei. */
  record Whole() implements Form {
  }

  /** {@code zeilen <from>-<to>}; die Zahlen bleiben Text, damit Meldungen sie so zeigen wie geschrieben. */
  record Lines(String from, String to) implements Form {
  }

  /** Abschnitt {@code <number>} und darin ggf. die Unterteile {@code names}, von außen nach innen. */
  record Section(String number, List<String> names) implements Form {
  }

  /** Frage {@code F<n>}; {@code part} ist {@code <k>} oder {@code null}, {@code head} steht für {@code head}. */
  record Question(String number, String part, boolean head) implements Form {
  }

  /** Jede Tabellenzeile des Arbeitsplans, die {@code text} enthält. */
  record PlanText(String text) implements Form {
  }

  /** Eine Java-Adresse ({@code <Typ>}, {@code <Typ>#<Mitglied>} …), wie geschrieben (Entwurf 4.11). */
  record Java(String member) implements Form {
  }

  /**
   * Eine Deklaration einer Beschreibung ({@code @ gen <Pfad> <Name>}, Stufe 2, 11.6): {@code name} ist der Name
   * oder {@code <Interface>.<Record>}.
   */
  record Gen(String name) implements Form {
  }

  /** Ein Wort einer Adresse; {@code quoted}, wenn es in {@code "…"} stand. */
  record Word(String text, boolean quoted) {
    boolean is(String keyword) {
      return !quoted && text.equals(keyword);
    }
  }

  /**
   * Liest eine Adresse (Text ohne {@code @ }).
   *
   * @return die Adresse, oder {@code null}, wenn der Text keiner Form aus Entwurf 4.2 entspricht
   */
  static Address parse(String text) {
    List<Word> words = words(text);
    if(words == null) {
      return null;
    }
    Word first = words.get(0);
    if(first.is("spec") || first.is("design")) {
      String path = first.is("spec") ? SPEC : DESIGN;
      if(words.size() == 1) {
        return new Address(path, new Whole());
      }
      if(words.get(1).is("zeilen")) {
        return lines(path, words);
      }
      if(!NUMBER.matcher(words.get(1).text()).matches()) {
        return null;
      }
      List<String> names = words.subList(2, words.size()).stream().map(Word::text).toList();
      return new Address(path, new Section(words.get(1).text(), names));
    }
    if(first.is("q")) {
      return question(words);
    }
    if(first.is("plan")) {
      if(words.size() == 1) {
        return new Address(PLAN, new Whole());
      }
      if(words.get(1).is("zeilen")) {
        return lines(PLAN, words);
      }
      return words.size() == 2 ? new Address(PLAN, new PlanText(words.get(1).text())) : null;
    }
    if(first.is("gen")) {
      return words.size() == 3 ? new Address(GEN_DIR + "/" + words.get(1).text(), new Gen(words.get(2).text()))
          : null;
    }
    if(first.is("java")) {
      if(words.size() != 3 || !JAVA.matcher(words.get(2).text()).matches()) {
        return null;
      }
      return new Address(words.get(1).text(), new Java(words.get(2).text()));
    }
    if(words.size() == 1) {
      return new Address(first.text(), new Whole());
    }
    return words.get(1).is("zeilen") ? lines(first.text(), words) : null;
  }

  private static Address question(List<Word> words) {
    if(words.size() == 1) {
      return new Address(QUESTIONS, new Whole());
    }
    if(words.get(1).is("zeilen")) {
      return lines(QUESTIONS, words);
    }
    String number = words.get(1).text();
    if(!QUESTION.matcher(number).matches() || words.size() > 3) {
      return null;
    }
    if(words.size() == 2) {
      return new Address(QUESTIONS, new Question(number, null, false));
    }
    Word third = words.get(2);
    if(third.is("head")) {
      return new Address(QUESTIONS, new Question(number, null, true));
    }
    return DIGITS.matcher(third.text()).matches() ? new Address(QUESTIONS, new Question(number, third.text(), false))
        : null;
  }

  /** Die Form {@code <Datei> zeilen <a>-<b>}; das zweite Wort ist schon als {@code zeilen} erkannt. */
  private static Address lines(String path, List<Word> words) {
    if(words.size() != 3) {
      return null;
    }
    var range = RANGE.matcher(words.get(2).text());
    return range.matches() ? new Address(path, new Lines(range.group(1), range.group(2))) : null;
  }

  /**
   * Zerlegt den Text einer Adresse in Wörter (Entwurf 4.2, *Wörter*).
   *
   * @return die Wörter, oder {@code null} bei einem Syntaxfehler (leerer Text, doppeltes oder abschließendes
   *     Leerzeichen, fehlendes schließendes {@code "}, Zeichen direkt nach dem schließenden {@code "},
   *     {@code "} mitten in einem Wort)
   */
  static List<Word> words(String text) {
    List<Word> words = new ArrayList<>();
    int i = 0;
    while(true) {
      if(i >= text.length()) {
        return null;
      }
      if(text.charAt(i) == '"') {
        int close = text.indexOf('"', i + 1);
        if(close < 0) {
          return null;
        }
        words.add(new Word(text.substring(i + 1, close), true));
        i = close + 1;
      }
      else {
        int end = text.indexOf(' ', i);
        end = end < 0 ? text.length() : end;
        String word = text.substring(i, end);
        if(word.isEmpty() || word.indexOf('"') >= 0) {
          return null;
        }
        words.add(new Word(word, false));
        i = end;
      }
      if(i == text.length()) {
        return words;
      }
      if(text.charAt(i) != ' ') {
        return null;
      }
      i++;
    }
  }
}
