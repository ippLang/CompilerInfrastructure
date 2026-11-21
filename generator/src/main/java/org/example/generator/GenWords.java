package org.example.generator;

import java.util.ArrayList;
import java.util.List;

/**
 * Zerlegt eine Zeile einer Beschreibung in Wörter (Entwurf Stufe 2, 5.1): getrennt durch Leerzeichen; ein Wort in
 * {@code "…"} darf Leerzeichen enthalten ({@code \"} für {@code "}, {@code \\} für {@code \}). Ein Wort ohne
 * Anführungszeichen darf Leerzeichen innerhalb von {@code <…>} enthalten, damit {@code Map<String, Foo>} ein Wort
 * bleibt.
 */
final class GenWords {
  private GenWords() {}

  /**
   * Ein Wort der Zeile.
   *
   * @param raw das Wort, wie geschrieben (bei {@code "…"} mit Anführungszeichen und Maskierungen)
   * @param value bei {@code "…"} der entschlüsselte Inhalt, sonst wie {@code raw}
   * @param quoted das Wort stand in {@code "…"}
   * @param start Stelle des Worts in der zerlegten Zeile
   */
  record Word(String raw, String value, boolean quoted, int start) {}

  /** Fehler in einer Zeile; die Meldung ist der Grund ohne Ort. */
  static final class Syntax extends RuntimeException {
    private static final long serialVersionUID = 1L;

    Syntax(String grund) {
      super(grund, null, false, false);
    }
  }

  /**
   * Zerlegt eine Zeile.
   *
   * @param s die Zeile ohne Einrückung
   * @return die Wörter
   * @throws Syntax bei nicht geschlossenem {@code "} oder Text direkt hinter dem schließenden {@code "}
   */
  static List<Word> of(String s) {
    return woerter(s, false);
  }

  /**
   * Zerlegt eine Zeile von links, aber nur bis einschließlich des ersten Worts {@code =} ohne Anführungszeichen
   * (Entwurf Stufe 2b, 3, *Zerlegen einer Zeile im Rumpf*). Den Text dahinter liest der Aufrufer selbst.
   *
   * @param s die Zeile ohne Einrückung
   * @return die Wörter; ist das letzte das Wort {@code =}, beginnt der Rest der Zeile hinter seiner Stelle
   * @throws Syntax wie {@link #of}, aber nur für Wörter bis zum ersten {@code =}
   */
  static List<Word> bisGleich(String s) {
    return woerter(s, true);
  }

  private static List<Word> woerter(String s, boolean stoppBeiGleich) {
    List<Word> out = new ArrayList<>();
    int n = s.length();
    int i = 0;
    while(i < n) {
      if(stoppBeiGleich && !out.isEmpty() && !out.get(out.size() - 1).quoted()
          && out.get(out.size() - 1).raw().equals("=")) {
        break;
      }
      char c = s.charAt(i);
      if(c == ' ' || c == '\t') {
        i++;
      }
      else if(c == '"') {
        StringBuilder v = new StringBuilder();
        int j = i + 1;
        boolean closed = false;
        while(j < n) {
          char d = s.charAt(j);
          if(d == '\\' && j + 1 < n && (s.charAt(j + 1) == '"' || s.charAt(j + 1) == '\\')) {
            v.append(s.charAt(j + 1));
            j += 2;
          }
          else if(d == '"') {
            closed = true;
            j++;
            break;
          }
          else {
            v.append(d);
            j++;
          }
        }
        if(!closed) {
          throw new Syntax("Anführungszeichen nicht geschlossen");
        }
        if(j < n && s.charAt(j) != ' ' && s.charAt(j) != '\t') {
          throw new Syntax("Text direkt hinter dem schließenden Anführungszeichen");
        }
        out.add(new Word(s.substring(i, j), v.toString(), true, i));
        i = j;
      }
      else {
        int j = i;
        int depth = 0;
        while(j < n) {
          char d = s.charAt(j);
          if(d == '<') {
            depth++;
          }
          else if(d == '>') {
            if(depth > 0) {
              depth--;
            }
          }
          else if((d == ' ' || d == '\t') && depth == 0) {
            break;
          }
          j++;
        }
        String raw = s.substring(i, j);
        out.add(new Word(raw, raw, false, i));
        i = j;
      }
    }
    return out;
  }
}
