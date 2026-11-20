package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/** Tests für den Neuumbruch (Entwurf 4.7). */
class RewrapTest {
  private static Rewrap.Result wrap(String state, int width, Integer... changed) {
    return Rewrap.apply(state, new TreeSet<>(List.of(changed)), -1, width);
  }

  private static void same(String state, int width, Integer... changed) {
    Rewrap.Result result = wrap(state, width, changed);
    assertEquals(state, result.state());
    assertEquals(List.of(), result.unwrapped());
  }

  @Test
  void wrapsRunningText() {
    assertEquals("aaa bbb\nccc ddd\n", wrap("aaa bbb ccc\nddd\n", 7, 1).state());
    assertEquals("x y z\n\naaa\nbbb\nccc\n", wrap("x y z\n\naaa bbb ccc\n", 3, 3).state());
    assertEquals("aa bb cc\ndd\n", wrap("aa\n  bb\n  cc\ndd\n", 80, 1).state());
    assertEquals("a b c d e\n", wrap("a  b\nc d\ne\n", 80, 2).state());
    assertEquals("aaa\nbbb", wrap("aaa bbb", 5, 1).state());
  }

  @Test
  void wrapsBullets() {
    assertEquals("- aa bb\n    cc\n    dd\n", wrap("- aa bb cc\n    dd\n", 8, 1).state());
    assertEquals("- aa bb\n  cc\n", wrap("- aa bb cc\n", 7, 1).state());
    assertEquals("  * aa\n    bb\n", wrap("  * aa bb\n", 6, 1).state());
    assertEquals("10. aa\n    bb\n", wrap("10. aa bb\n", 6, 1).state());
    assertEquals("x\n- aa bb\n", wrap("x\n- aa\nbb\n", 80, 2).state());
    assertEquals("\taa\n\tbb\n", wrap("\taa bb\n", 4, 1).state());
  }

  @Test
  void followIndentationKeepsTabsOfTheSecondLine() {
    assertEquals("aa bb\n\tcc dd\n", wrap("aa bb cc\n\tdd\n", 6, 1).state());
    assertEquals("aa bb\n \tcc\n \tdd\n", wrap("aa bb cc\n \tdd\n", 6, 1).state());
  }

  @Test
  void onlySpacesAndTabsSeparateWords() {
    assertEquals("aa bb\ncc\n", wrap("aa bb cc\n", 5, 1).state());
  }

  @Test
  void indentedHashLineIsNoHeading() {
    assertEquals("  # aaa\n  bbb\n  ccc\n", wrap("  # aaa bbb ccc\n", 7, 1).state());
  }

  @Test
  void leavesExcludedLinesAndOtherParagraphsAlone() {
    same("| a | b | c |\n", 3, 1);
    same("```\naaa bbb ccc\n```\n", 3, 2);
    same("> aaa bbb ccc\n", 3, 1);
    same("  | a | b |\n", 3, 1);
    same("# aaa bbb ccc\n", 3, 1);
    same("aaa bbb\n \nccc ddd\n", 3, 2);
    same("aaa bbb ccc\n\nx\n", 3, 3);
  }

  @Test
  void neverWrapsAHardBreak() {
    same("aaa bbb ccc  \nddd\n", 7, 2);
  }

  @Test
  void keepsLongWords() {
    assertEquals("aaaaaaaaaa\nb\n", wrap("aaaaaaaaaa b\n", 5, 1).state());
  }

  @Test
  void protectsMarkdownStructure() {
    assertEquals("aaa\nbbb -\nccc\n", wrap("aaa bbb - ccc\n", 8, 1).state());
    assertEquals("a\nb #x\n", wrap("a b #x\n", 3, 1).state());
    assertEquals("aaa\nbbb - -\nccc\n", wrap("aaa bbb - - ccc\n", 9, 1).state());
    Rewrap.Result failed = wrap("x\n\naaa - ccc\n", 4, 3);
    assertEquals("x\n\naaa - ccc\n", failed.state());
    assertEquals(List.of(3), failed.unwrapped());
    for(String word : List.of("-", "*", "+", ">", "#a", "|a", "```x", "12.", "**F1", "**F9x")) {
      assertTrue(Rewrap.isProtected(word), word);
    }
    for(String word : List.of("--", "a#", "1.2", "1", "**F", "**Fx", ".")) {
      assertFalse(Rewrap.isProtected(word), word);
    }
  }

  @Test
  void mapsChangedLinesAndTheMark() {
    Rewrap.Result result = Rewrap.apply("aa bb\ncc\n\nzz\n", new TreeSet<>(List.of(1, 4)), 6, 80);
    assertEquals("aa bb cc\n\nzz\n", result.state());
    assertEquals(List.of(1, 3), List.copyOf(result.changed()));
    assertEquals(6, result.mark());
    Rewrap.Result moved = Rewrap.apply("x y\naaa bbb ccc\n\nq\n", new TreeSet<>(List.of(2)), 12, 7);
    assertEquals("x y aaa\nbbb ccc\n\nq\n", moved.state());
    assertEquals(12, moved.mark());
    assertEquals(List.of(1, 2), List.copyOf(moved.changed()));
    Rewrap.Result space = Rewrap.apply("aaa  bbb\nq\n\nz\n", new TreeSet<>(List.of(1)), 3, 80);
    assertEquals("aaa bbb q\n\nz\n", space.state());
    assertEquals(4, space.mark());
    assertEquals(11, Rewrap.apply("aaa  bbb\nq\n\nz\n", new TreeSet<>(List.of(1)), 12, 80).mark());
  }

  @Test
  void removedSpaceWithoutAWordAfterItMapsToTheEndOfTheParagraph() {
    Rewrap.Result result = Rewrap.apply("aaa bbb ccc \n\nz\n", new TreeSet<>(List.of(1, 3)), 11, 7);
    assertEquals("aaa bbb\nccc\n\nz\n", result.state());
    assertEquals(11, result.mark());
  }

  @Test
  void removedLineBreakAsFirstReplacedCharMapsToTheNextWord() {
    Rewrap.Result result = Rewrap.apply("aa bb\ncc\n", new TreeSet<>(List.of(1, 2)), 5, 80);
    assertEquals("aa bb cc\n", result.state());
    assertEquals(6, result.mark());
  }
}
