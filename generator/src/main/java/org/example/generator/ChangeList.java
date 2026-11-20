package org.example.generator;

import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Liest eine Änderungsliste (Entwurf 4.1, 4.4 und die Syntax aus 4.10) in eine Folge von {@link Block}s.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Die Bytes werden streng als UTF-8 dekodiert (ungültige Folgen sind ein Fehler, kein Ersatzzeichen), ein BOM
 * am Anfang fällt weg. Dann wird der Text an {@code \n} in Zeilen zerlegt; ein {@code \r} direkt vor dem
 * {@code \n} gehört nicht zur Zeile, jedes andere {@code \r} merkt sich die Zeile als Syntaxfehler. Ein
 * Zustandsautomat läuft danach von oben nach unten über die Zeilen: außerhalb eines Blocks bestimmt jede Zeile
 * ihre Art (Leerzeile, Kommentar, Adresszeile, Umbruchzeile, Blockbeginn, Aktionszeile); ein Blockbeginn liest
 * bis {@code >>>>>>> REPLACE}, eine Aktion mit Text bis {@code >>>>>>> TEXT}. Gemeldet wird der Syntaxfehler mit
 * der kleinsten Zeilennummer, bei gleicher Zeile der weiter oben in der Tabelle aus 4.1
 * ({@link SyntaxException}); geprüft wird dann kein Block. Weil {@code Block nicht abgeschlossen} an der ersten
 * Zeile des Blocks steht, merkt sich der Automat einen Fehler innerhalb eines Blocks und liest den Block bis zu
 * seinem Ende weiter; jeder andere Fehler bricht sofort ab.
 *
 * <p>Jeder Block bekommt die zuletzt gelesene Adresse und die zuletzt gelesene Umbruch-Einstellung mit, damit die
 * Ausführung die Liste nicht noch einmal ansehen muss.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://aider.chat/docs/more/edit-formats.html">Aider – Edit formats</a> (die verbreitete
 *       SEARCH/REPLACE-Form, nach der sich die Blöcke richten)
 *   <li><a href="https://git-scm.com/docs/git-merge#_how_conflicts_are_presented">git merge – How conflicts are
 *       presented</a> (Herkunft der Markierungszeilen {@code <<<<<<<}, {@code =======}, {@code >>>>>>>})
 *   <li><a href="https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/charset/CharsetDecoder.html">
 *       CharsetDecoder</a> ({@code CodingErrorAction.REPORT} für strenges UTF-8)
 *   <li>Suchbegriffe: "line-oriented state machine parser", "strict UTF-8 decoding Java"
 * </ul>
 */
final class ChangeList {
  static final String SEARCH = "<<<<<<< SEARCH";
  static final String DIVIDER = "=======";
  static final String REPLACE = ">>>>>>> REPLACE";
  static final String TEXT_BEGIN = "<<<<<<< TEXT";
  static final String TEXT_END = ">>>>>>> TEXT";

  private static final Pattern WRAP = Pattern.compile("umbruch ([0-9]+)");
  private static final String[] VERBS = {"kopiere ", "verschiebe "};
  private static final String[] PLACES = {"davor ", "danach ", "ans ende "};

  private ChangeList() {
  }

  /** Arten von Aktionen (Entwurf 4.10); {@code DAVOR}, {@code DANACH}, {@code ANS_ENDE} auch als Lage. */
  enum Kind {
    ERSETZE, DAVOR, DANACH, ANS_ENDE, LOESCHE, KOPIERE, VERSCHIEBE;

    boolean needsText() {
      return this == ERSETZE || this == DAVOR || this == DANACH || this == ANS_ENDE;
    }
  }

  /** Was ein Block tut: ein SEARCH/REPLACE-Block oder eine Aktion. */
  sealed interface Body permits Replace, Action {
  }

  /** Ein SEARCH/REPLACE-Block (Entwurf 4.4); beide Texte mit {@code \n} verbunden, ohne {@code \n} am Ende. */
  record Replace(String search, String replacement) implements Body {
  }

  /**
   * Eine Aktion (Entwurf 4.10). {@code placement}, {@code targetText} und {@code target} gibt es nur bei
   * {@code KOPIERE} und {@code VERSCHIEBE}; {@code text} sind die Zeilen des Texts (leer ohne Text).
   */
  record Action(Kind kind, Kind placement, String targetText, Address target, List<String> text) implements Body {
  }

  /**
   * Ein Block der Liste.
   *
   * @param number Nummer des Blocks in der Liste, ab 1 ({@code <i>} in Entwurf 4.8)
   * @param line Zeile der Liste, in der der Block beginnt
   * @param addressText Text der geltenden Adresszeile ohne {@code @ }
   * @param address die geltende Adresse
   * @param wrap die geltende Umbruch-Einstellung: {@code <n>}, oder 0 für {@code umbruch aus}
   * @param body was der Block tut
   */
  record Block(int number, int line, String addressText, Address address, int wrap, Body body) {
  }

  /** Der erste Syntaxfehler einer Liste (Entwurf 4.1): Zeile der Liste und Grund. */
  static final class SyntaxException extends Exception {
    private final int line;
    private final String reason;

    SyntaxException(int line, String reason) {
      super("Z. " + line + "  " + reason, null, false, false);
      this.line = line;
      this.reason = reason;
    }

    int line() {
      return line;
    }

    String reason() {
      return reason;
    }
  }

  /** Liest eine Liste aus ihren Bytes. */
  static List<Block> parse(byte[] bytes) throws SyntaxException {
    String text;
    try {
      text = utf8(bytes, 0);
    }
    catch(CharacterCodingException e) {
      throw new SyntaxException(1, "kein UTF-8");
    }
    if(text.startsWith("\uFEFF")) {
      text = text.substring(1);
    }
    return new Reader(text).blocks();
  }

  /** Dekodiert {@code bytes} ab {@code offset} streng als UTF-8; ungültige Folgen sind ein Fehler. */
  static String utf8(byte[] bytes, int offset) throws CharacterCodingException {
    return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes, offset, bytes.length - offset))
        .toString();
  }

  /** Der Zustandsautomat über die Zeilen einer Liste. */
  private static final class Reader {
    private final List<String> lines = new ArrayList<>();
    private final List<Boolean> loneCr = new ArrayList<>();
    private final List<Block> blocks = new ArrayList<>();
    private Address address;
    private String addressText;
    private int wrap;

    Reader(String text) {
      int start = 0;
      while(start < text.length()) {
        int end = text.indexOf('\n', start);
        String line = end < 0 ? text.substring(start) : text.substring(start, end);
        if(end >= 0 && line.endsWith("\r")) {
          line = line.substring(0, line.length() - 1);
        }
        lines.add(line);
        loneCr.add(line.indexOf('\r') >= 0);
        start = end < 0 ? text.length() : end + 1;
      }
    }

    /** Die Zeile mit dem Index {@code index} (ab 0), nachdem ein einzelnes {@code \r} darin geprüft ist. */
    private String line(int index) throws SyntaxException {
      if(loneCr.get(index)) {
        throw new SyntaxException(index + 1, "einzelnes \\r");
      }
      return lines.get(index);
    }

    List<Block> blocks() throws SyntaxException {
      int i = 0;
      while(i < lines.size()) {
        String line = line(i);
        i = next(line, i);
      }
      return blocks;
    }

    /** Verarbeitet die Zeile außerhalb eines Blocks mit dem Index {@code i}; gibt den Index danach zurück. */
    private int next(String line, int i) throws SyntaxException {
      int number = i + 1;
      if(line.isBlank() && line.chars().allMatch(c -> c == ' ' || c == '\t')) {
        return i + 1;
      }
      String trimmed = line.replaceFirst("^[ \t]+", "");
      if(trimmed.startsWith("#")) {
        return i + 1;
      }
      if(line.startsWith("@ ")) {
        Address parsed = Address.parse(line.substring(2));
        if(parsed == null) {
          throw new SyntaxException(number, "ungültige Adresszeile");
        }
        address = parsed;
        addressText = line.substring(2);
        return i + 1;
      }
      if(line.equals("umbruch aus")) {
        wrap = 0;
        return i + 1;
      }
      Matcher wrapLine = WRAP.matcher(line);
      if(wrapLine.matches()) {
        BigInteger value = new BigInteger(wrapLine.group(1));
        if(value.signum() > 0) {
          wrap = value.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
          return i + 1;
        }
        throw new SyntaxException(number, "unbekannte Zeile");
      }
      if(line.equals(SEARCH)) {
        requireAddress(number);
        return replaceBlock(i);
      }
      if(line.equals(TEXT_BEGIN)) {
        throw new SyntaxException(number, "Text ohne Aktion");
      }
      Action action = action(line, number);
      if(action == null) {
        throw new SyntaxException(number, "unbekannte Zeile");
      }
      if(!action.kind().needsText()) {
        blocks.add(new Block(blocks.size() + 1, number, addressText, address, wrap, action));
        if(i + 1 < lines.size() && lines.get(i + 1).equals(TEXT_BEGIN)) {
          throw new SyntaxException(number + 1, "Text ohne Aktion");
        }
        return i + 1;
      }
      if(i + 1 >= lines.size() || !lines.get(i + 1).equals(TEXT_BEGIN)) {
        throw new SyntaxException(number, "Text fehlt");
      }
      List<String> text = new ArrayList<>();
      SyntaxException first = null;
      int k = i + 2;
      while(true) {
        if(k >= lines.size()) {
          throw new SyntaxException(i + 2, "Block nicht abgeschlossen");
        }
        String textLine = lines.get(k);
        SyntaxException error = null;
        if(loneCr.get(k)) {
          error = new SyntaxException(k + 1, "einzelnes \\r");
        }
        else if(textLine.equals(TEXT_END)) {
          if(first == null && text.isEmpty()) {
            first = new SyntaxException(k + 1, "leerer Text");
          }
          break;
        }
        else if(isMarker(textLine)) {
          error = new SyntaxException(k + 1, "Markierung an falscher Stelle");
        }
        else {
          text.add(textLine);
        }
        first = first == null ? error : first;
        k++;
      }
      if(first != null) {
        throw first;
      }
      Action withText = new Action(action.kind(), null, null, null, List.copyOf(text));
      blocks.add(new Block(blocks.size() + 1, number, addressText, address, wrap, withText));
      return k + 1;
    }

    private void requireAddress(int number) throws SyntaxException {
      if(address == null) {
        throw new SyntaxException(number, "Block vor der ersten Adresszeile");
      }
    }

    /** Erkennt eine Aktionszeile; {@code null}, wenn die Zeile keine ist. */
    private Action action(String line, int number) throws SyntaxException {
      Kind kind = switch(line) {
        case "ersetze" -> Kind.ERSETZE;
        case "davor" -> Kind.DAVOR;
        case "danach" -> Kind.DANACH;
        case "ans ende" -> Kind.ANS_ENDE;
        case "lösche" -> Kind.LOESCHE;
        default -> null;
      };
      if(kind != null) {
        requireAddress(number);
        return new Action(kind, null, null, null, List.of());
      }
      for(String verb : VERBS) {
        if(!line.startsWith(verb)) {
          continue;
        }
        String rest = line.substring(verb.length());
        for(String place : PLACES) {
          if(!rest.startsWith(place)) {
            continue;
          }
          requireAddress(number);
          String targetText = rest.substring(place.length());
          Address target = Address.parse(targetText);
          if(target == null) {
            throw new SyntaxException(number, "ungültiges Ziel");
          }
          Kind placement = switch(place) {
            case "davor " -> Kind.DAVOR;
            case "danach " -> Kind.DANACH;
            default -> Kind.ANS_ENDE;
          };
          Kind verbKind = verb.equals("kopiere ") ? Kind.KOPIERE : Kind.VERSCHIEBE;
          return new Action(verbKind, placement, targetText, target, List.of());
        }
      }
      return null;
    }

    /**
     * Liest einen SEARCH/REPLACE-Block, dessen erste Zeile den Index {@code start} hat. Ein Fehler im Block wird
     * gemerkt und erst gemeldet, wenn der Block abgeschlossen ist; endet die Liste vorher, gilt
     * {@code Block nicht abgeschlossen} an der früheren Zeile {@code <<<<<<< SEARCH}.
     */
    private int replaceBlock(int start) throws SyntaxException {
      List<String> search = new ArrayList<>();
      List<String> replacement = new ArrayList<>();
      boolean divided = false;
      SyntaxException first = null;
      int k = start + 1;
      while(true) {
        if(k >= lines.size()) {
          throw new SyntaxException(start + 1, "Block nicht abgeschlossen");
        }
        String line = lines.get(k);
        SyntaxException error = null;
        if(loneCr.get(k)) {
          error = new SyntaxException(k + 1, "einzelnes \\r");
        }
        else if(line.equals(DIVIDER)) {
          if(divided) {
            error = new SyntaxException(k + 1, "Markierung an falscher Stelle");
          }
          else if(search.isEmpty() || search.size() == 1 && search.get(0).isEmpty()) {
            error = new SyntaxException(k + 1, "leerer Suchtext");
          }
          divided = true;
        }
        else if(line.equals(REPLACE) && divided) {
          break;
        }
        else if(isMarker(line)) {
          error = new SyntaxException(k + 1, "Markierung an falscher Stelle");
        }
        else {
          (divided ? replacement : search).add(line);
        }
        first = first == null ? error : first;
        k++;
      }
      if(first != null) {
        throw first;
      }
      Replace body = new Replace(String.join("\n", search), String.join("\n", replacement));
      blocks.add(new Block(blocks.size() + 1, start + 1, addressText, address, wrap, body));
      return k + 1;
    }

    private static boolean isMarker(String line) {
      return line.equals(SEARCH) || line.equals(DIVIDER) || line.equals(REPLACE) || line.equals(TEXT_BEGIN)
          || line.equals(TEXT_END);
    }
  }
}
