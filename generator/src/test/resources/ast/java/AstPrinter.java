// ERZEUGT aus ast/ast.gen – nicht von Hand ändern.
package org.example.t.ast;

import java.util.List;
import org.example.compiler.frontend.AstNode;

/**
 * Schreibt AST-Knoten in Klammerform ohne die gemeinsamen Felder, z.B. {@code (Binary ADD (Name "a") (Name "b"))}.
 * Listen stehen in eckigen Klammern, {@code null} als {@code -}, Texte als Java-Zeichenkettenliteral.
 */
public final class AstPrinter {
  private AstPrinter() {}

  /** Der Knoten in Klammerform. */
  public static String print(AstNode node) {
    StringBuilder sb = new StringBuilder();
    wert(sb, node);
    return sb.toString();
  }

  private static void schreibe(StringBuilder sb, AstNode node) {
    switch(node) {
      case Binary n -> knoten(sb, "Binary", n.operator(), n.left(), n.right());
      case Unary n -> knoten(sb, "Unary", n.negated(), n.operand());
      case Call n -> knoten(sb, "Call", n.callee(), n.arguments());
      case If n -> knoten(sb, "If", n.condition(), n.thenBranch(), n.elseBranch());
      case Name n -> knoten(sb, "Name", n.text());
      case IntLiteral n -> knoten(sb, "IntLiteral", n.value());
      default -> throw new IllegalArgumentException("unbekannter Knoten: " + node.getClass().getName());
    }
  }

  private static void knoten(StringBuilder sb, String name, Object... felder) {
    sb.append('(').append(name);
    for(Object feld : felder) {
      sb.append(' ');
      wert(sb, feld);
    }
    sb.append(')');
  }

  private static void wert(StringBuilder sb, Object wert) {
    if(wert == null) {
      sb.append('-');
    }
    else if(wert instanceof AstNode kind) {
      schreibe(sb, kind);
    }
    else if(wert instanceof List<?> liste) {
      sb.append('[');
      for(int i = 0; i < liste.size(); i++) {
        if(i > 0) {
          sb.append(' ');
        }
        wert(sb, liste.get(i));
      }
      sb.append(']');
    }
    else if(wert instanceof String text) {
      text(sb, text);
    }
    else {
      sb.append(wert);
    }
  }

  private static void text(StringBuilder sb, String text) {
    sb.append('"');
    for(int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      switch(c) {
        case '"' -> sb.append("\\\"");
        case '\\' -> sb.append("\\\\");
        case '\n' -> sb.append("\\n");
        case '\r' -> sb.append("\\r");
        case '\t' -> sb.append("\\t");
        default -> {
          if(c < ' ') {
            sb.append(String.format("\\u%04x", (int) c));
          }
          else {
            sb.append(c);
          }
        }
      }
    }
    sb.append('"');
  }
}
