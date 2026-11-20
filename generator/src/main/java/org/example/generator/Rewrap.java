package org.example.generator;

import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * Bricht die geänderten Absätze eines Markdown-Stands neu um (Entwurf 4.7).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>{@link #apply} teilt den Stand Zeile für Zeile in Absätze: Leere Zeilen, Code-Zeilen, Überschriften und Zeilen,
 * die nach der Einrückung mit {@code >} oder {@code |} beginnen, gehören zu keinem Absatz; eine Zeile, die einen
 * Punkt beginnt, öffnet einen neuen; jede andere Zeile hängt sich an, wenn der Absatz eine Zeile hat oder ihre
 * Einrückung der seiner zweiten Zeile gleicht. Jeder Absatz mit einer geänderten Zeile und ohne harten Umbruch wird
 * gierig neu gefüllt: Wörter der Reihe nach, solange die Zeile höchstens {@code <n>} Zeichen hat; ein geschütztes
 * Wort zieht das letzte Wort der vorigen Zeile mit. Würde dabei eine Zeile leer, bleibt der Absatz, wie er war.
 *
 * <p>Damit Zeilennummern der Rückmeldung zum neuen Stand passen, rechnet {@link #apply} eine Stelle
 * ({@code mark}) und die geänderten Zeilen mit um: außerhalb der neu umbrochenen Absätze um die Verschiebung davor,
 * innerhalb über das Wort, in dem die Stelle steht (in Leerraum: das nächste Wort).
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://en.wikipedia.org/wiki/Line_wrap_and_word_wrap">Wikipedia – Line wrap and word wrap</a>
 *       (gieriger Umbruch, Minimum number of lines)
 *   <li><a href="https://spec.commonmark.org/0.31.2/#paragraphs">CommonMark – Paragraphs</a> und
 *       <a href="https://spec.commonmark.org/0.31.2/#hard-line-breaks">Hard line breaks</a> (warum geschützte
 *       Wörter nicht am Zeilenanfang stehen dürfen und zwei Leerzeichen am Zeilenende zählen)
 *   <li>Suchbegriffe: "greedy word wrap", "markdown reflow paragraph preserve list marker"
 * </ul>
 */
final class Rewrap {
  private static final Pattern POINT = Pattern.compile("([-*+]|[0-9]+\\.) .*");
  private static final Pattern NUMBERED = Pattern.compile("[0-9]+\\.");

  private Rewrap() {
  }

  /**
   * Ergebnis eines Neuumbruchs.
   *
   * @param state der neue Stand
   * @param changed die geänderten und die neu umbrochenen Zeilen im neuen Stand
   * @param mark die umgerechnete Stelle, oder -1
   * @param unwrapped die ersten Zeilen der Absätze, die wegen geschützter Wörter unverändert blieben
   */
  record Result(String state, SortedSet<Integer> changed, int mark, List<Integer> unwrapped) {
  }

  /** Ein Absatz: Zeilen {@code first} bis {@code last}; {@code point}, wenn seine erste Zeile einen Punkt beginnt. */
  private record Paragraph(int first, int last, boolean point) {
  }

  /** Ein Wort und seine Stelle im alten Stand. */
  private record Word(String text, int at) {
  }

  /**
   * Bricht jeden Absatz mit einer Zeile aus {@code changed} auf höchstens {@code width} Zeichen je Zeile um.
   *
   * @param mark eine Stelle im Stand, die umgerechnet wird, oder -1
   */
  static Result apply(String state, SortedSet<Integer> changed, int mark, int width) {
    TextLines lines = new TextLines(state);
    StringBuilder text = new StringBuilder();
    List<Paragraph> done = new ArrayList<>();
    List<Integer> sizes = new ArrayList<>();
    List<Integer> firsts = new ArrayList<>();
    List<Integer> unwrapped = new ArrayList<>();
    int newMark = mark;
    int copied = 0;
    int lineShift = 0;
    for(Paragraph paragraph : paragraphs(lines)) {
      if(changed.subSet(paragraph.first(), paragraph.last() + 1).isEmpty() || hardBreak(lines, paragraph)) {
        continue;
      }
      List<String> wrapped = wrap(lines, paragraph, width);
      if(wrapped == null) {
        unwrapped.add(paragraph.first() + lineShift);
        continue;
      }
      int from = lines.start(paragraph.first());
      int to = lines.end(paragraph.last());
      text.append(state, copied, from);
      if(mark >= copied && mark < from) {
        newMark = mark + text.length() - from;
      }
      else if(mark >= from && mark < to) {
        newMark = text.length() + inside(lines, paragraph, wrapped, mark);
      }
      text.append(String.join("\n", wrapped));
      done.add(paragraph);
      sizes.add(wrapped.size());
      firsts.add(paragraph.first() + lineShift);
      lineShift += wrapped.size() - (paragraph.last() - paragraph.first() + 1);
      copied = to;
    }
    if(mark >= copied) {
      newMark = mark + text.length() - copied;
    }
    text.append(state, copied, state.length());
    SortedSet<Integer> newChanged = new TreeSet<>();
    for(int line : changed) {
      int shifted = shift(done, sizes, line);
      if(shifted > 0) {
        newChanged.add(shifted);
      }
    }
    for(int k = 0; k < done.size(); k++) {
      for(int line = firsts.get(k); line < firsts.get(k) + sizes.get(k); line++) {
        newChanged.add(line);
      }
    }
    return new Result(text.toString(), newChanged, mark < 0 ? -1 : newMark, unwrapped);
  }

  /**
   * Die Nummer der alten Zeile {@code line} im neuen Stand; 0, wenn sie in einem neu umbrochenen Absatz liegt.
   * {@code sizes} sind die Zahlen der neuen Zeilen der Absätze {@code done}.
   */
  private static int shift(List<Paragraph> done, List<Integer> sizes, int line) {
    int shifted = line;
    for(int k = 0; k < done.size(); k++) {
      Paragraph paragraph = done.get(k);
      if(line > paragraph.last()) {
        shifted += sizes.get(k) - (paragraph.last() - paragraph.first() + 1);
      }
      else if(line >= paragraph.first()) {
        return 0;
      }
    }
    return shifted;
  }

  /** Die Stelle von {@code mark} im neu umbrochenen Absatz, gezählt ab seinem Anfang. */
  private static int inside(TextLines lines, Paragraph paragraph, List<String> wrapped, int mark) {
    int from = lines.start(paragraph.first());
    int prefix = prefix(lines.line(paragraph.first()), paragraph.point()).length();
    if(mark < from + prefix) {
      return mark - from;
    }
    List<Word> words = words(lines, paragraph);
    List<Integer> starts = newStarts(wrapped, prefix);
    for(int k = 0; k < words.size(); k++) {
      Word word = words.get(k);
      if(mark < word.at()) {
        return starts.get(k);
      }
      if(mark < word.at() + word.text().length()) {
        return starts.get(k) + mark - word.at();
      }
    }
    return String.join("\n", wrapped).length();
  }

  /** Die Stellen der Wörter im neu umbrochenen Absatz, gezählt ab seinem Anfang. */
  private static List<Integer> newStarts(List<String> wrapped, int prefix) {
    List<Integer> starts = new ArrayList<>();
    int offset = 0;
    for(int k = 0; k < wrapped.size(); k++) {
      String line = wrapped.get(k);
      int at = k == 0 ? prefix : TextLines.indentation(line);
      while(at < line.length()) {
        starts.add(offset + at);
        int end = line.indexOf(' ', at);
        at = end < 0 ? line.length() : end + 1;
      }
      offset += line.length() + 1;
    }
    return starts;
  }

  private static boolean hardBreak(TextLines lines, Paragraph paragraph) {
    for(int line = paragraph.first(); line <= paragraph.last(); line++) {
      if(lines.line(line).endsWith("  ")) {
        return true;
      }
    }
    return false;
  }

  /** Ob eine Zeile zu keinem Absatz gehört (Entwurf 4.7, *ausgeschlossen*). */
  private static boolean excluded(TextLines lines, int line) {
    String text = lines.line(line);
    String body = TextLines.afterIndentation(text);
    return TextLines.isEmpty(text) || lines.isCode(line) || heading(text) || body.startsWith(">")
        || body.startsWith("|");
  }

  private static boolean heading(String text) {
    int level = 0;
    while(level < text.length() && text.charAt(level) == '#') {
      level++;
    }
    return level >= 1 && level <= 6 && level < text.length() && text.charAt(level) == ' ';
  }

  private static boolean startsPoint(String text) {
    return POINT.matcher(TextLines.afterIndentation(text)).matches();
  }

  private static List<Paragraph> paragraphs(TextLines lines) {
    List<Paragraph> paragraphs = new ArrayList<>();
    int first = 0;
    boolean point = false;
    for(int line = 1; line <= lines.count(); line++) {
      if(excluded(lines, line)) {
        if(first > 0) {
          paragraphs.add(new Paragraph(first, line - 1, point));
        }
        first = 0;
        continue;
      }
      String text = lines.line(line);
      boolean starts = startsPoint(text);
      boolean joins = first > 0 && !starts && (line - first == 1
          || TextLines.indentation(text) == TextLines.indentation(lines.line(first + 1)));
      if(!joins) {
        if(first > 0) {
          paragraphs.add(new Paragraph(first, line - 1, point));
        }
        first = line;
        point = starts;
      }
    }
    if(first > 0) {
      paragraphs.add(new Paragraph(first, lines.count(), point));
    }
    return paragraphs;
  }

  /** Der Zeilenanfang der ersten Zeile: Einrückung und ggf. Aufzählungszeichen samt folgendem Leerzeichen. */
  private static String prefix(String first, boolean point) {
    int end = TextLines.indentation(first);
    if(point) {
      end = first.indexOf(' ', end) + 1;
    }
    return first.substring(0, end);
  }

  private static List<Word> words(TextLines lines, Paragraph paragraph) {
    List<Word> words = new ArrayList<>();
    for(int line = paragraph.first(); line <= paragraph.last(); line++) {
      String text = lines.line(line);
      int at = line == paragraph.first() ? prefix(text, paragraph.point()).length() : TextLines.indentation(text);
      while(at < text.length()) {
        char c = text.charAt(at);
        if(c == ' ' || c == '\t') {
          at++;
          continue;
        }
        int end = at;
        while(end < text.length() && text.charAt(end) != ' ' && text.charAt(end) != '\t') {
          end++;
        }
        words.add(new Word(text.substring(at, end), lines.start(line) + at));
        at = end;
      }
    }
    return words;
  }

  /** Ob ein Wort nicht am Anfang einer neuen Zeile stehen darf (Entwurf 4.7, *Geschützt*). */
  static boolean isProtected(String word) {
    return word.equals("-") || word.equals("*") || word.equals("+") || word.equals(">") || word.startsWith("#")
        || word.startsWith("|") || word.startsWith("```") || NUMBERED.matcher(word).matches()
        || word.length() > 3 && word.startsWith("**F") && Character.isDigit(word.charAt(3));
  }

  /** Die neuen Zeilen des Absatzes, oder {@code null}, wenn dabei eine Zeile leer würde. */
  private static List<String> wrap(TextLines lines, Paragraph paragraph, int width) {
    String first = lines.line(paragraph.first());
    String prefix = prefix(first, paragraph.point());
    List<Word> words = words(lines, paragraph);
    if(words.isEmpty()) {
      return List.of(first);
    }
    String indent;
    if(paragraph.last() > paragraph.first()) {
      String second = lines.line(paragraph.first() + 1);
      indent = second.substring(0, TextLines.indentation(second));
    }
    else if(paragraph.point()) {
      indent = " ".repeat(TextLines.width(prefix));
    }
    else {
      indent = first.substring(0, TextLines.indentation(first));
    }
    List<List<String>> rows = new ArrayList<>();
    List<String> row = new ArrayList<>(List.of(words.get(0).text()));
    int used = TextLines.width(prefix) + TextLines.width(words.get(0).text());
    for(int k = 1; k < words.size(); k++) {
      String word = words.get(k).text();
      if(used + 1 + TextLines.width(word) <= width) {
        row.add(word);
        used += 1 + TextLines.width(word);
        continue;
      }
      List<String> next = new ArrayList<>(List.of(word));
      while(isProtected(next.get(0))) {
        if(row.size() == 1) {
          return null;
        }
        next.add(0, row.remove(row.size() - 1));
      }
      rows.add(row);
      row = next;
      used = TextLines.width(indent) + TextLines.width(String.join(" ", row));
    }
    rows.add(row);
    List<String> result = new ArrayList<>();
    for(int k = 0; k < rows.size(); k++) {
      result.add((k == 0 ? prefix : indent) + String.join(" ", rows.get(k)));
    }
    return result;
  }
}
