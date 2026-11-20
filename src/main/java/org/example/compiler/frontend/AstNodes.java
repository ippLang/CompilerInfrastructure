package org.example.compiler.frontend;

import java.util.ArrayList;
import java.util.List;

/**
 * Hilfe für {@link AstNode#children()}: sammelt die Kindknoten eines AST-Records aus dessen Feldern.
 *
 * <p>Ein Knoten hat Kinder in drei Formen: einen einzelnen Knoten (linker Operand), eine Liste von Knoten
 * (Argumente eines Aufrufs) oder gar keinen Knoten ({@code null}, z.B. ein fehlender {@code else}-Zweig).
 * {@link #children} nimmt alle Felder in Feldreihenfolge entgegen und macht daraus eine flache Liste. Die
 * erzeugten AST-Records rufen sie in {@code children()} auf, damit keine Logik in erzeugten Dateien steht.
 *
 * <h2>Umsetzung</h2>
 *
 * <p>Ein Parameter vom Typ {@code Object...} nimmt jedes Feld ohne Umwandlung an. Wer ein anderes Objekt als
 * Knoten, Liste oder {@code null} übergibt, bekommt eine {@link IllegalArgumentException}; so fällt ein Feld
 * mit falschem Typ sofort auf und nicht erst bei einem späteren Durchlauf des Baums.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://docs.oracle.com/en/java/javase/21/language/records.html">Oracle – Record Classes</a>
 *   <li>Suchbegriffe: "Java varargs Object...", "AST children generic traversal"
 * </ul>
 */
public final class AstNodes {
  private AstNodes() {}

  /**
   * Sammelt Kindknoten.
   *
   * @param parts Knoten, Listen von Knoten oder {@code null}; Listen werden ausgerollt, {@code null} und
   *     {@code null}-Einträge in Listen werden übersprungen
   * @return die Knoten in der Reihenfolge, in der sie übergeben wurden
   * @throws IllegalArgumentException wenn ein Teil kein Knoten, keine Liste und nicht {@code null} ist
   */
  public static List<AstNode> children(Object... parts) {
    List<AstNode> result = new ArrayList<>();
    for(Object part : parts) {
      if(part instanceof List<?> list) {
        for(Object item : list) {
          add(result, item);
        }
      }
      else {
        add(result, part);
      }
    }
    return result;
  }

  private static void add(List<AstNode> result, Object part) {
    if(part == null) {
      return;
    }
    if(part instanceof AstNode node) {
      result.add(node);
    }
    else {
      throw new IllegalArgumentException("[AstNodes] : kein AstNode: " + part.getClass().getName());
    }
  }
}
