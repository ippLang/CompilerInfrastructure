package org.example.generator;

import com.sun.tools.javac.parser.Scanner;
import com.sun.tools.javac.parser.ScannerFactory;
import com.sun.tools.javac.parser.Tokens;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Log;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import javax.tools.DiagnosticListener;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;

/**
 * Zerlegt Java-Text in Token für den Vergleich nach Token von {@code ippgen beschreibe} (Entwurf Beschreibe, 6
 * und 9).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Die Code-Token liefert der Scanner von {@code javac} ({@link ScannerFactory}); seine Pakete sind nicht
 * exportiert, deshalb braucht diese Klasse {@code --add-exports} für {@code com.sun.tools.javac.parser} und
 * {@code com.sun.tools.javac.util} (in {@code generator/build.gradle}). Meldungen des Scanners (z.B. ein nicht
 * geschlossenes Literal) gehen an einen leeren Empfänger. Kommentare überspringt der Scanner; sie stehen im Text
 * zwischen zwei Token, wo es nur Leerraum und Kommentare gibt, und werden dort gelesen: Öffner ({@code //},
 * {@code /*}, {@code /**}), die durch Leerraum getrennten Wörter und bei Blockkommentaren der Schließer
 * {@code *}{@code /}. In Blockkommentaren fallen in jeder Zeile außer der ersten der Leerraum am Anfang und ein
 * {@code *} direkt dahinter weg.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://github.com/openjdk/jdk21u/tree/master/src/jdk.compiler/share/classes">OpenJDK 21 –
 *       Quelltext von jdk.compiler</a> ({@code com/sun/tools/javac/parser/Scanner.java})
 *   <li><a href="https://docs.oracle.com/javase/specs/jls/se21/html/jls-3.html">JLS 21, Kapitel 3 (Lexical
 *       Structure)</a>
 * </ul>
 */
final class JavaTokens {
  private JavaTokens() {
  }

  /**
   * Ein Token.
   *
   * @param kommentar {@code true} für Teile eines Kommentars, {@code false} für Code
   * @param text der Text des Tokens
   * @param pos Stelle seines ersten Zeichens im Text
   */
  record Token(boolean kommentar, String text, int pos) {
    /** Gleich im Sinn des Vergleichs: Art und Text. */
    boolean gleich(Token t) {
      return kommentar == t.kommentar && text.equals(t.text);
    }
  }

  /** Die Token des Texts in ihrer Reihenfolge. */
  static List<Token> of(String text) {
    Context context = new Context();
    DiagnosticListener<JavaFileObject> still = d -> { };
    context.put(DiagnosticListener.class, still);
    URI uri = URI.create("string:///Vergleich.java");
    JavaFileObject quelle = new SimpleJavaFileObject(uri, JavaFileObject.Kind.SOURCE) {
      @Override
      public CharSequence getCharContent(boolean ignoreEncodingErrors) {
        return text;
      }
    };
    Log.instance(context).useSource(quelle);
    Scanner scanner = ScannerFactory.instance(context).newScanner(text, false);
    List<Token> out = new ArrayList<>();
    int ende = 0;
    scanner.nextToken();
    while(scanner.token().kind != Tokens.TokenKind.EOF) {
      Tokens.Token t = scanner.token();
      int von = Math.max(t.pos, ende);
      int bis = Math.max(t.endPos, von);
      luecke(text, ende, von, out);
      out.add(new Token(false, text.substring(von, bis), von));
      ende = bis;
      scanner.nextToken();
    }
    luecke(text, ende, text.length(), out);
    return out;
  }

  /** Kommentare und andere Zeichen im Text zwischen zwei Code-Token. */
  private static void luecke(String text, int von, int bis, List<Token> out) {
    int i = von;
    while(i < bis) {
      char c = text.charAt(i);
      if(Character.isWhitespace(c)) {
        i++;
      }
      else if(text.startsWith("//", i)) {
        int e = text.indexOf('\n', i);
        e = e < 0 || e > bis ? bis : e;
        out.add(new Token(true, "//", i));
        woerter(text, i + 2, e, false, out);
        i = e;
      }
      else if(text.startsWith("/*", i)) {
        boolean doc = text.startsWith("/**", i) && !text.startsWith("/**/", i);
        int innen = i + (doc ? 3 : 2);
        int e = text.indexOf("*/", innen);
        e = e < 0 || e + 2 > bis ? -1 : e;
        out.add(new Token(true, doc ? "/**" : "/*", i));
        woerter(text, innen, e < 0 ? bis : e, true, out);
        if(e < 0) {
          i = bis;
        }
        else {
          out.add(new Token(true, "*/", e));
          i = e + 2;
        }
      }
      else {
        out.add(new Token(false, String.valueOf(c), i));
        i++;
      }
    }
  }

  /** Die Wörter eines Kommentartexts; bei {@code block} ohne führendes {@code *} ab der zweiten Zeile. */
  private static void woerter(String text, int von, int bis, boolean block, List<Token> out) {
    int i = von;
    boolean zeilenAnfang = false;
    while(i < bis) {
      char c = text.charAt(i);
      if(c == '\n') {
        zeilenAnfang = block;
        i++;
      }
      else if(Character.isWhitespace(c)) {
        i++;
      }
      else if(zeilenAnfang && c == '*') {
        zeilenAnfang = false;
        i++;
      }
      else {
        zeilenAnfang = false;
        int s = i;
        while(i < bis && !Character.isWhitespace(text.charAt(i))) {
          i++;
        }
        out.add(new Token(true, text.substring(s, i), s));
      }
    }
  }
}
