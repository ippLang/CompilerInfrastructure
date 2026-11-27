package org.example.generator;

import java.util.List;

/**
 * Vergleich eines Originals mit der erzeugten Datei für {@code ippgen beschreibe}, in zwei Stufen (Entwurf
 * Beschreibe, 6 und 7): streng, sonst nach Token ({@link JavaTokens}).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Beide Texte kommen mit {@code \n} an. Von der erzeugten Datei fällt die erste Zeile weg, vom Original nur eine
 * erste Zeile mit {@code // ERZEUGT aus }; die Zeilennummer zählt diese mit. Bei {@code NUR FORMAT} ist die Zeile die
 * erste streng verschiedene, bei {@code ABWEICHUNG} die des ersten verschiedenen Tokens im Original.
 */
final class Vergleich {
  private static final String KOPF = "// ERZEUGT aus ";
  private static final String ENDE = "(Dateiende)";
  private static final int KURZ = 100;

  private Vergleich() {
  }

  /** Ergebnis eines Vergleichs. */
  enum Art {
    GLEICH,
    NUR_FORMAT,
    ABWEICHUNG
  }

  /**
   * Ergebnis.
   *
   * @param art die Art
   * @param zeile Zeile der Eingabedatei (0 bei {@code GLEICH})
   * @param minus Auszug des Originals ({@code |…|} oder {@code (Dateiende)}), {@code null} bei {@code GLEICH}
   * @param plus Auszug der erzeugten Datei, ebenso
   */
  record Ergebnis(Art art, int zeile, String minus, String plus) {}

  /**
   * Vergleicht.
   *
   * @param original der Text der Eingabedatei, mit {@code \n}
   * @param erzeugt der Text der erzeugten Datei samt Kopfzeile, mit {@code \n}
   */
  static Ergebnis vergleiche(String original, String erzeugt) {
    int versatz = 0;
    String o = original;
    if(o.startsWith(KOPF)) {
      int lf = o.indexOf('\n');
      o = lf < 0 ? "" : o.substring(lf + 1);
      versatz = 1;
    }
    int lf = erzeugt.indexOf('\n');
    String g = lf < 0 ? "" : erzeugt.substring(lf + 1);
    if(o.equals(g)) {
      return new Ergebnis(Art.GLEICH, 0, null, null);
    }
    List<String> oz = List.of(o.split("\n", -1));
    List<String> gz = List.of(g.split("\n", -1));
    List<JavaTokens.Token> ot = JavaTokens.of(o);
    List<JavaTokens.Token> gt = JavaTokens.of(g);
    int k = 0;
    while(k < ot.size() && k < gt.size() && ot.get(k).gleich(gt.get(k))) {
      k++;
    }
    if(k == ot.size() && k == gt.size()) {
      int i = 0;
      while(i < oz.size() && i < gz.size() && oz.get(i).equals(gz.get(i))) {
        i++;
      }
      return new Ergebnis(Art.NUR_FORMAT, i + 1 + versatz, auszug(oz, i), auszug(gz, i));
    }
    int zeile;
    String minus;
    if(k < ot.size()) {
      zeile = zeile(o, ot.get(k).pos());
      minus = auszug(oz, zeile - 1);
    }
    else {
      zeile = ot.isEmpty() ? 1 : zeile(o, ot.get(ot.size() - 1).pos()) + 1;
      minus = ENDE;
    }
    String plus = k < gt.size() ? auszug(gz, zeile(g, gt.get(k).pos()) - 1) : ENDE;
    return new Ergebnis(Art.ABWEICHUNG, zeile + versatz, minus, plus);
  }

  /** Zeile (ab 1) der Stelle {@code pos}. */
  private static int zeile(String text, int pos) {
    int n = 1;
    for(int i = 0; i < pos; i++) {
      if(text.charAt(i) == '\n') {
        n++;
      }
    }
    return n;
  }

  /** {@code |<Zeile i>|} mit {@code \t} und Kürzung, oder {@code (Dateiende)}. */
  private static String auszug(List<String> zeilen, int i) {
    if(i >= zeilen.size()) {
      return ENDE;
    }
    String t = zeilen.get(i).replace("\t", "\\t");
    if(t.codePointCount(0, t.length()) >= KURZ) {
      t = t.substring(0, t.offsetByCodePoints(0, KURZ - 1)) + "…";
    }
    return "|" + t + "|";
  }
}
