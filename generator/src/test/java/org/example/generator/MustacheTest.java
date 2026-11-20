package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests für die Mustache-Teilmenge (Entwurf Stufe 2, 6.1). */
class MustacheTest {
  private static String render(String template, Object... contexts) {
    return Mustache.render(template, List.of(contexts), name -> null);
  }

  private static Map<String, Object> map(Object... keyValues) {
    Map<String, Object> result = new HashMap<>();
    for(int i = 0; i < keyValues.length; i += 2) {
      result.put((String) keyValues[i], keyValues[i + 1]);
    }
    return result;
  }

  @Test
  void variableIsNotEscaped() {
    assertEquals("a<b&", render("{{x}}", map("x", "a<b&")));
    assertEquals("n=3", render("n={{n}}", map("n", 3)));
  }

  @Test
  void listRepeatsPerElement() {
    assertEquals("a,b,", render("{{#l}}{{.}},{{/l}}", map("l", List.of("a", "b"))));
    assertEquals("1-2-", render("{{#l}}{{n}}-{{/l}}", map("l", List.of(map("n", 1), map("n", 2)))));
  }

  @Test
  void booleanSelectsPart() {
    assertEquals("[ja]", render("[{{#b}}ja{{/b}}]", map("b", true)));
    assertEquals("[]", render("[{{#b}}ja{{/b}}]", map("b", false)));
  }

  @Test
  void nullIsNothing() {
    assertEquals("[]", render("[{{x}}]", map("x", null)));
    assertEquals("[]", render("[{{#x}}ja{{/x}}]", map("x", null)));
  }

  @Test
  void objectBecomesContext() {
    assertEquals("[1:2]", render("[{{#o}}{{a}}:{{b}}{{/o}}]", map("o", map("a", 1, "b", 2))));
    assertEquals("[1:2]", render("[{{#o}}{{a}}:{{b}}{{/o}}]", map("o", map("a", 1), "b", 2)));
  }

  @Test
  void innermostContextWins() {
    assertEquals("inner", render("{{x}}", map("x", "outer"), map("x", "inner")));
  }

  @Test
  void invertedSectionRunsWhenSectionWouldBeEmpty() {
    assertEquals("[leer]", render("[{{^l}}leer{{/l}}]", map("l", List.of())));
    assertEquals("[leer]", render("[{{^l}}leer{{/l}}]", map("l", null)));
    assertEquals("[]", render("[{{^l}}leer{{/l}}]", map("l", List.of("a"))));
    assertEquals("[leer]", render("[{{^b}}leer{{/b}}]", map("b", false)));
    assertEquals("[]", render("[{{^b}}leer{{/b}}]", map("b", true)));
  }

  @Test
  void dotIsCurrentElement() {
    assertEquals("x", render("{{.}}", "x"));
    assertEquals("7", render("{{.}}", 7));
  }

  @Test
  void missingNameIsErrorWithLine() {
    MustacheException e = assertThrows(MustacheException.class, () -> render("a\nb\n{{y}}\n", map("x", "1")));
    assertEquals(3, e.line());
  }

  @Test
  void presentNullValueIsNoError() {
    assertEquals("", render("{{y}}", map("y", null)));
  }

  @Test
  void standaloneTagLinesVanish() {
    assertEquals("a\nb\n", render("a\n  {{#x}}  \nb\n{{/x}}\n", map("x", true)));
    assertEquals("a\n", render("a\n{{^x}}\nb\n{{/x}}\n", map("x", true)));
    assertEquals("a\n  b\n", render("a\n  {{#x}}\n  b\n  {{/x}}\n", map("x", true)));
  }

  @Test
  void tagWithOtherTextOnLineIsNotStandalone() {
    assertEquals("a \nb\nc \n", render("a {{#x}}\nb\nc{{/x}} \n", map("x", true)));
  }

  @Test
  void partialIsIndentedOnStandaloneLine() {
    String result = Mustache.render("a\n    {{> p}}\nb\n", List.of(map("v", "w")),
        name -> name.equals("p") ? "l1 {{v}}\nl2\n" : null);
    assertEquals("a\n    l1 w\n    l2\nb\n", result);
  }

  @Test
  void partialInlineIsNotIndented() {
    assertEquals("a l1\nl2\n", Mustache.render("a {{> p}}", List.of(), name -> "l1\nl2\n"));
  }

  @Test
  void nestedPartialIndentsAdd() {
    String result = Mustache.render("  {{> a}}\n", List.of(), name -> name.equals("a") ? "x\n  {{> b}}\n" : "y\n");
    assertEquals("  x\n    y\n", result);
  }

  @Test
  void missingPartialIsError() {
    MustacheException e = assertThrows(MustacheException.class, () -> render("a\n{{> p}}\n"));
    assertEquals(2, e.line());
  }

  @Test
  void delimiterChange() {
    assertEquals("{{x}}=5", render("{{=<% %>=}}{{x}}=<%x%>", map("x", 5)));
    assertEquals("{{x}}=5\n", render("{{=<% %>=}}\n{{x}}=<%x%>\n", map("x", 5)));
  }

  @Test
  void unsupportedFormsAreErrors() {
    assertThrows(MustacheException.class, () -> render("{{! c}}", map()));
    assertThrows(MustacheException.class, () -> render("{{a.b}}", map("a", map("b", 1))));
    assertThrows(MustacheException.class, () -> render("{{{x}}}", map("x", 1)));
    assertThrows(MustacheException.class, () -> render("{{&x}}", map("x", 1)));
  }

  @Test
  void brokenStructureIsError() {
    assertEquals(1, assertThrows(MustacheException.class, () -> render("{{#x}}a", map("x", true))).line());
    assertEquals(2, assertThrows(MustacheException.class, () -> render("a\n{{/x}}", map("x", true))).line());
    assertEquals(1, assertThrows(MustacheException.class, () -> render("{{#x}}{{/y}}", map("x", true))).line());
    assertEquals(2, assertThrows(MustacheException.class, () -> render("a\n{{x", map("x", true))).line());
  }

  @Test
  void partialSeesContextStackAtItsTag() {
    Map<String, Object> inner = map("name", "innen");
    String text =
        Mustache.renderWith(
            "{{#l}}\n  {{> p}}\n{{/l}}\n",
            List.of(map("name", "aussen", "l", List.of(inner))),
            (name, stack) -> "[" + ((Map<?, ?>) stack.get(stack.size() - 1)).get("name") + "]\n");
    assertEquals("  [innen]\n", text);
  }
}
