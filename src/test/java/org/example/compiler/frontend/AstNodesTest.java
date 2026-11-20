package org.example.compiler.frontend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.example.compiler.common.SourceSpan;
import org.junit.jupiter.api.Test;

/** Prüft {@link AstNodes#children}: einzelne Knoten, ausgerollte Listen, übersprungenes {@code null}. */
class AstNodesTest {
  /** Ein Knoten ohne Kinder, nur für den Test. */
  private record Leaf(String name) implements AstNode {
    @Override
    public SourceSpan span() {
      return null;
    }

    @Override
    public List<? extends AstNode> children() {
      return List.of();
    }
  }

  private final Leaf a = new Leaf("a");
  private final Leaf b = new Leaf("b");
  private final Leaf c = new Leaf("c");

  @Test
  void singleNodesKeepTheirOrder() {
    assertEquals(List.of(a, b), AstNodes.children(a, b));
  }

  @Test
  void listsAreFlattenedInPlace() {
    assertEquals(List.of(a, b, c), AstNodes.children(a, List.of(b, c)));
    assertEquals(List.of(b, c, a), AstNodes.children(List.of(b, c), a));
  }

  @Test
  void nullIsSkippedAlsoInsideLists() {
    List<Leaf> withNull = new ArrayList<>();
    withNull.add(null);
    withNull.add(b);
    assertEquals(List.of(a, b), AstNodes.children(a, null, withNull));
  }

  @Test
  void noPartsGiveAnEmptyList() {
    assertEquals(List.of(), AstNodes.children());
  }

  @Test
  void anythingElseIsRejected() {
    assertThrows(IllegalArgumentException.class, () -> AstNodes.children(a, "x"));
    assertThrows(IllegalArgumentException.class, () -> AstNodes.children(List.of(1)));
  }
}
