package org.example.generator;

import java.util.ArrayList;
import java.util.List;

/**
 * Die Zeilen eines Stands (Entwurf 4.3, *Zeilen* und *Code-Zeilen*): Anfang und Ende jeder Zeile im Text, die
 * Zeile zu einer Stelle und welche Zeilen Code-Zeilen sind.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Der Konstruktor merkt sich einmal die Anfangsstellen aller Zeilen. Zeilen werden ab 1 gezählt; endet der Text
 * mit {@code \n}, beginnt danach keine weitere Zeile, und ein leerer Text hat keine Zeile. {@link #lineOf(int)}
 * sucht die Zeile zu einer Stelle binär in den Anfangsstellen. Die Code-Zeilen (zwischen Paaren von Zaunzeilen,
 * die nach ihrer Einrückung mit drei Backticks beginnen) werden beim ersten Bedarf in einem Durchlauf bestimmt.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://spec.commonmark.org/0.31.2/#fenced-code-blocks">CommonMark – Fenced code blocks</a>
 *       (Vorbild; der Entwurf vereinfacht: jede Zaunzeile schließt die vorige, ohne Prüfung der Länge)
 *   <li><a href="https://en.wikipedia.org/wiki/Binary_search_algorithm">Wikipedia – Binary search</a> (Zeile zu
 *       einer Stelle)
 *   <li>Suchbegriffe: "line start offsets table", "offset to line number"
 * </ul>
 */
final class TextLines {
  private final String text;
  private final int[] starts;
  private boolean[] code;

  TextLines(String text) {
    this.text = text;
    List<Integer> found = new ArrayList<>();
    if(!text.isEmpty()) {
      found.add(0);
    }
    for(int i = 0; i < text.length() - 1; i++) {
      if(text.charAt(i) == '\n') {
        found.add(i + 1);
      }
    }
    starts = found.stream().mapToInt(Integer::intValue).toArray();
  }

  String text() {
    return text;
  }

  /** Zahl der Zeilen. */
  int count() {
    return starts.length;
  }

  /** Stelle des ersten Zeichens der Zeile {@code line}; für {@code count() + 1} das Textende. */
  int start(int line) {
    return line <= count() ? starts[line - 1] : text.length();
  }

  /** Stelle direkt nach dem Zeilenumbruch der Zeile {@code line}, oder das Textende ohne Umbruch. */
  int endWithBreak(int line) {
    return line < count() ? starts[line] : text.length();
  }

  /** Stelle direkt nach dem letzten Zeichen der Zeile {@code line}, ohne ihren Zeilenumbruch. */
  int end(int line) {
    int end = endWithBreak(line);
    return hasBreak(line) ? end - 1 : end;
  }

  /** Ob die Zeile {@code line} mit {@code \n} endet. */
  boolean hasBreak(int line) {
    int end = endWithBreak(line);
    return end > start(line) && text.charAt(end - 1) == '\n';
  }

  /** Text der Zeile {@code line} ohne Zeilenumbruch. */
  String line(int line) {
    return text.substring(start(line), end(line));
  }

  /** Die Zeile, auf der die Stelle {@code offset} steht ({@code 0 <= offset < text().length()}). */
  int lineOf(int offset) {
    int low = 0;
    int high = starts.length - 1;
    while(low < high) {
      int mid = (low + high + 1) >>> 1;
      if(starts[mid] <= offset) {
        low = mid;
      }
      else {
        high = mid - 1;
      }
    }
    return low + 1;
  }

  /**
   * Die Zeile des Zeichens an der Stelle {@code offset}; steht dort keines, die letzte Zeile; ist der Text leer,
   * 1 (Entwurf 4.8, Zeilennummer bei leerem Ersatztext).
   */
  int lineAfter(int offset) {
    if(count() == 0) {
      return 1;
    }
    return offset < text.length() ? lineOf(offset) : count();
  }

  /** Ob die Zeile {@code line} eine Code-Zeile ist. */
  boolean isCode(int line) {
    if(code == null) {
      code = new boolean[count() + 1];
      int open = 0;
      for(int i = 1; i <= count(); i++) {
        if(afterIndentation(line(i)).startsWith("```")) {
          if(open == 0) {
            open = i;
          }
          else {
            for(int k = open; k <= i; k++) {
              code[k] = true;
            }
            open = 0;
          }
        }
      }
      for(int k = open; open > 0 && k <= count(); k++) {
        code[k] = true;
      }
    }
    return code[line];
  }

  /** Einrückung einer Zeile: Zahl der Leerzeichen und Tabulatoren an ihrem Anfang. */
  static int indentation(String line) {
    int i = 0;
    while(i < line.length() && (line.charAt(i) == ' ' || line.charAt(i) == '\t')) {
      i++;
    }
    return i;
  }

  /** Ob eine Zeile leer ist: ohne Zeichen oder nur aus Leerzeichen und Tabulatoren (Entwurf, Kopf). */
  static boolean isEmpty(String line) {
    return indentation(line) == line.length();
  }

  /** Text einer Zeile nach ihrer Einrückung. */
  static String afterIndentation(String line) {
    return line.substring(indentation(line));
  }

  /** Zahl der Zeichen (Codepoints) eines Texts. */
  static int width(String text) {
    return text.codePointCount(0, text.length());
  }
}
