package org.example.generator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Die Mustache-Teilmenge für Muster (Entwurf Stufe 2, 6.1): {@code {{x}}}, {@code {{#x}}…{{/x}}},
 * {@code {{^x}}…{{/x}}}, {@code {{.}}}, {@code {{> name}}} und {@code {{=<a> <b>=}}}. Die Klasse kennt weder Java noch
 * {@code .gen}; {@code körper} und {@code methoden} sind für sie gewöhnliche Teilmuster.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>{@link #render} zerlegt das Muster in einem Durchlauf in Text und Tags (mit den jeweils gültigen Begrenzern,
 * die {@code {{=…=}}} ändern darf) und erkennt dabei eigenständige Zeilen: Steht vor einem Tag der Arten
 * {@code #}, {@code ^}, {@code /}, {@code >} oder {@code =} auf seiner Zeile nur Leerzeichen und Tabulatoren und
 * dahinter nur solche bis zum Zeilenende, verschwindet die ganze Zeile samt Zeilenende; bei {@code >} merkt sich das
 * Tag die Einrückung. Aus den Tags entsteht ein Baum aus Abschnitten, der mit einem Kontextstapel ausgewertet wird.
 * Das Teilmuster wird vor dem Zerlegen zeilenweise um die Einrückung des Tags eingerückt (leere Zeilen bleiben
 * leer); so addiert sich die Einrückung verschachtelter Teilmuster von selbst.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://mustache.github.io/mustache.5.html">mustache(5) – Handbuch</a>
 *   <li><a href="https://github.com/mustache/spec">Mustache-Spezifikation</a> (Abschnitte, eigenständige Zeilen,
 *       Einrückung von Teilmustern, Begrenzer ändern)
 *   <li>Suchbegriffe: "mustache standalone tags", "mustache partial indentation"
 * </ul>
 */
final class Mustache {
  private static final int MAX_DEPTH = 100;

  private Mustache() {
  }

  /**
   * Setzt ein Muster aus.
   *
   * @param template das Muster
   * @param contextStack die Kontexte, der innerste zuletzt; Werte sind {@code Map<String, Object>}, {@code List},
   *     {@code Boolean}, {@code String}, {@code Integer} oder {@code null}
   * @param partials liefert zu einem Namen den Text des Teilmusters, {@code null} wenn es keines gibt
   * @return der erzeugte Text
   * @throws MustacheException bei unbekannter Schreibweise, fehlendem Namen oder fehlendem Teilmuster
   */
  static String render(String template, List<Object> contextStack, Function<String, String> partials) {
    return renderWith(template, contextStack, (name, stack) -> partials.apply(name));
  }

  /**
   * Liefert den Text eines Teilmusters, wenn es von dem Kontext abhängt, in dem das Tag steht.
   */
  @FunctionalInterface
  interface Partials {
    /**
     * Liefert das Teilmuster.
     *
     * @param name Name im Tag
     * @param stack die Kontexte an der Stelle des Tags, der innerste zuletzt; nur zum sofortigen Lesen
     * @return der Text des Teilmusters oder {@code null}, wenn es keines gibt
     */
    String text(String name, List<Object> stack);
  }

  /**
   * Wie {@link #render(String, List, Function)}, aber das Teilmuster kennt den Kontextstapel an der Stelle seines
   * Tags (nötig, wenn derselbe Name in verschachtelten Kontexten Verschiedenes bedeutet).
   *
   * @param template das Muster
   * @param contextStack die Kontexte, der innerste zuletzt
   * @param partials liefert zu Name und Kontextstapel den Text des Teilmusters
   * @return der erzeugte Text
   * @throws MustacheException bei unbekannter Schreibweise, fehlendem Namen oder fehlendem Teilmuster
   */
  static String renderWith(String template, List<Object> contextStack, Partials partials) {
    return render(template, new ArrayList<>(contextStack), partials, 0);
  }

  private static String render(String template, List<Object> stack, Partials partials, int depth) {
    List<Node> nodes = parse(template);
    StringBuilder out = new StringBuilder();
    renderNodes(nodes, stack, partials, depth, out);
    return out.toString();
  }

  private enum Kind { TEXT, VAR, SECTION, INVERTED, PARTIAL }

  private static final class Node {
    final Kind kind;
    final String text;
    final int line;
    final int indent;
    final List<Node> children = new ArrayList<>();

    Node(Kind kind, String text, int line, int indent) {
      this.kind = kind;
      this.text = text;
      this.line = line;
      this.indent = indent;
    }
  }

  private static int lineAt(String s, int offset) {
    int line = 1;
    for(int i = 0; i < offset; i++) {
      if(s.charAt(i) == '\n') {
        line++;
      }
    }
    return line;
  }

  private static boolean blank(String s, int from, int to) {
    for(int i = from; i < to; i++) {
      char c = s.charAt(i);
      if(c != ' ' && c != '\t') {
        return false;
      }
    }
    return true;
  }

  /** Zerlegt in Text und Tags und baut den Baum der Abschnitte. */
  private static List<Node> parse(String t) {
    String open = "{{";
    String close = "}}";
    List<Node> root = new ArrayList<>();
    List<Node> stack = new ArrayList<>();
    List<List<Node>> targets = new ArrayList<>();
    targets.add(root);
    int pos = 0;
    int textStart = 0;
    while(true) {
      int idx = t.indexOf(open, pos);
      if(idx < 0) {
        addText(targets, t.substring(textStart));
        break;
      }
      int line = lineAt(t, idx);
      int end = t.indexOf(close, idx + open.length());
      if(end < 0) {
        throw new MustacheException("Tag " + open + " ist nicht geschlossen", line);
      }
      String content = t.substring(idx + open.length(), end);
      int after = end + close.length();
      char first = content.isEmpty() ? ' ' : content.charAt(0);
      if(first == '!' || first == '{' || first == '&') {
        throw new MustacheException("Schreibweise " + open + first + " gibt es nicht", line);
      }
      boolean tag = first == '#' || first == '^' || first == '/' || first == '>' || first == '=';
      int lineStart = t.lastIndexOf('\n', idx - 1) + 1;
      int lineEnd = t.indexOf('\n', after);
      int stop = lineEnd < 0 ? t.length() : lineEnd;
      boolean standalone = tag && blank(t, lineStart, idx) && blank(t, after, stop);
      if(standalone) {
        addText(targets, t.substring(textStart, lineStart));
        pos = lineEnd < 0 ? t.length() : lineEnd + 1;
      }
      else {
        addText(targets, t.substring(textStart, idx));
        pos = after;
      }
      textStart = pos;
      int indent = standalone ? idx - lineStart : 0;
      String name = tag ? content.substring(1).trim() : content.trim();
      if(first == '=') {
        if(content.length() < 3 || !content.endsWith("=")) {
          throw new MustacheException("Begrenzer ändern: erwartet =<auf> <zu>=", line);
        }
        String[] parts = content.substring(1, content.length() - 1).trim().split("\\s+");
        if(parts.length != 2 || parts[0].isEmpty() || parts[0].contains("=") || parts[1].contains("=")) {
          throw new MustacheException("Begrenzer ändern: erwartet =<auf> <zu>=", line);
        }
        open = parts[0];
        close = parts[1];
      }
      else if(first == '/') {
        checkName(name, line);
        if(stack.isEmpty() || !stack.get(stack.size() - 1).text.equals(name)) {
          throw new MustacheException("Abschluss /" + name + " schließt keinen offenen Abschnitt", line);
        }
        stack.remove(stack.size() - 1);
        targets.remove(targets.size() - 1);
      }
      else if(first == '#' || first == '^') {
        checkName(name, line);
        Node node = new Node(first == '#' ? Kind.SECTION : Kind.INVERTED, name, line, 0);
        targets.get(targets.size() - 1).add(node);
        stack.add(node);
        targets.add(node.children);
      }
      else if(first == '>') {
        if(name.isEmpty()) {
          throw new MustacheException("Teilmuster ohne Namen", line);
        }
        targets.get(targets.size() - 1).add(new Node(Kind.PARTIAL, name, line, indent));
      }
      else {
        checkName(name, line);
        targets.get(targets.size() - 1).add(new Node(Kind.VAR, name, line, 0));
      }
    }
    if(!stack.isEmpty()) {
      Node unclosed = stack.get(stack.size() - 1);
      throw new MustacheException("Abschnitt " + unclosed.text + " ist nicht geschlossen", unclosed.line);
    }
    return root;
  }

  private static void addText(List<List<Node>> targets, String text) {
    if(!text.isEmpty()) {
      targets.get(targets.size() - 1).add(new Node(Kind.TEXT, text, 0, 0));
    }
  }

  private static void checkName(String name, int line) {
    if(name.isEmpty()) {
      throw new MustacheException("Tag ohne Namen", line);
    }
    if(name.contains(".") && !name.equals(".")) {
      throw new MustacheException("Punktierte Namen wie " + name + " gibt es nicht", line);
    }
  }

  private static void renderNodes(List<Node> nodes, List<Object> stack, Partials partials, int depth,
      StringBuilder out) {
    for(Node node : nodes) {
      switch(node.kind) {
        case TEXT -> out.append(node.text);
        case VAR -> out.append(text(lookup(node, stack), node));
        case SECTION -> {
          Object value = lookup(node, stack);
          if(value instanceof List<?> list) {
            for(Object element : list) {
              section(node, element, stack, partials, depth, out);
            }
          }
          else if(truthy(value)) {
            if(value instanceof Boolean) {
              renderNodes(node.children, stack, partials, depth, out);
            }
            else {
              section(node, value, stack, partials, depth, out);
            }
          }
        }
        case INVERTED -> {
          if(!truthy(lookup(node, stack))) {
            renderNodes(node.children, stack, partials, depth, out);
          }
        }
        case PARTIAL -> partial(node, stack, partials, depth, out);
      }
    }
  }

  private static void section(Node node, Object element, List<Object> stack, Partials partials,
      int depth, StringBuilder out) {
    stack.add(element);
    try {
      renderNodes(node.children, stack, partials, depth, out);
    }
    finally {
      stack.remove(stack.size() - 1);
    }
  }

  private static void partial(Node node, List<Object> stack, Partials partials, int depth,
      StringBuilder out) {
    String template = partials.text(node.text, Collections.unmodifiableList(stack));
    if(template == null) {
      throw new MustacheException("Teilmuster " + node.text + " gibt es nicht", node.line);
    }
    if(depth >= MAX_DEPTH) {
      throw new MustacheException("Teilmuster " + node.text + " ist zu tief verschachtelt (Kreis?)", node.line);
    }
    String indented = node.indent == 0 ? template : indent(template, " ".repeat(node.indent));
    try {
      out.append(render(indented, stack, partials, depth + 1));
    }
    catch(MustacheException e) {
      throw new MustacheException("im Teilmuster " + node.text + ": " + e.getMessage(), e.line());
    }
  }

  private static String indent(String template, String prefix) {
    StringBuilder result = new StringBuilder();
    int pos = 0;
    while(pos < template.length()) {
      int nl = template.indexOf('\n', pos);
      int next = nl < 0 ? template.length() : nl + 1;
      if(next - pos > (nl < 0 ? 0 : 1)) {
        result.append(prefix);
      }
      result.append(template, pos, next);
      pos = next;
    }
    return result.toString();
  }

  private static Object lookup(Node node, List<Object> stack) {
    String name = node.text;
    if(name.equals(".")) {
      if(stack.isEmpty()) {
        throw new MustacheException("{{.}} ohne aktuelles Element", node.line);
      }
      return stack.get(stack.size() - 1);
    }
    for(int i = stack.size() - 1; i >= 0; i--) {
      if(stack.get(i) instanceof Map<?, ?> map && map.containsKey(name)) {
        return map.get(name);
      }
    }
    throw new MustacheException("Name " + name + " gibt es in keinem Kontext", node.line);
  }

  private static boolean truthy(Object value) {
    if(value == null) {
      return false;
    }
    if(value instanceof Boolean b) {
      return b;
    }
    if(value instanceof List<?> list) {
      return !list.isEmpty();
    }
    return true;
  }

  private static String text(Object value, Node node) {
    if(value == null) {
      return "";
    }
    if(value instanceof String || value instanceof Integer || value instanceof Boolean) {
      return value.toString();
    }
    throw new MustacheException("Wert von " + node.text + " ist weder Text, Zahl noch Wahrheitswert", node.line);
  }
}
