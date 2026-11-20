package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.example.generator.Address.Java;
import org.example.generator.Address.Lines;
import org.example.generator.Address.PlanText;
import org.example.generator.Address.Question;
import org.example.generator.Address.Section;
import org.example.generator.Address.Whole;
import org.junit.jupiter.api.Test;

/** Tests für Adresszeilen und Ziele (Entwurf 4.2). */
class AddressTest {
  @Test
  void parsesPathForms() {
    assertEquals(new Address("a.md", new Whole()), Address.parse("a.md"));
    assertEquals(new Address("a b.md", new Whole()), Address.parse("\"a b.md\""));
    assertEquals(new Address("x/a.md", new Lines("3", "10")), Address.parse("x/a.md zeilen 3-10"));
    assertEquals(new Address("x y", new Lines("1", "1")), Address.parse("\"x y\" zeilen 1-1"));
  }

  @Test
  void quotedOrDottedShortNameIsAPath() {
    assertEquals(new Address("./spec", new Whole()), Address.parse("./spec"));
    assertEquals(new Address("spec", new Whole()), Address.parse("\"spec\""));
    assertEquals(new Address("java", new Whole()), Address.parse("\"java\""));
  }

  @Test
  void parsesShortNames() {
    assertEquals(new Address(Address.SPEC, new Whole()), Address.parse("spec"));
    assertEquals(new Address(Address.QUESTIONS, new Whole()), Address.parse("q"));
    assertEquals(new Address(Address.PLAN, new Whole()), Address.parse("plan"));
    assertEquals(new Address(Address.DESIGN, new Whole()), Address.parse("design"));
    assertEquals("src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md", Address.SPEC);
    assertEquals("docs/superpowers/specs/2026-10-28-open-questions.md", Address.QUESTIONS);
    assertEquals("docs/superpowers/plans/2026-11-02-arbeitsplan.md", Address.PLAN);
    assertEquals("docs/superpowers/specs/2026-10-28-ipp-reference-compiler-design.md", Address.DESIGN);
  }

  @Test
  void parsesSectionsAndNames() {
    assertEquals(new Address(Address.SPEC, new Section("10.6", List.of("Use of its own class", "x"))),
        Address.parse("spec 10.6 \"Use of its own class\" x"));
    assertEquals(new Address(Address.DESIGN, new Section("3", List.of())), Address.parse("design 3"));
    assertEquals(new Address(Address.SPEC, new Section("1", List.of("zeilen"))), Address.parse("spec 1 \"zeilen\""));
    assertEquals(new Address(Address.SPEC, new Lines("1", "2")), Address.parse("spec zeilen 1-2"));
    assertEquals(new Address(Address.DESIGN, new Lines("4", "9")), Address.parse("design zeilen 4-9"));
  }

  @Test
  void parsesQuestions() {
    assertEquals(new Address(Address.QUESTIONS, new Question("F124", null, false)), Address.parse("q F124"));
    assertEquals(new Address(Address.QUESTIONS, new Question("F124", "20", false)), Address.parse("q F124 20"));
    assertEquals(new Address(Address.QUESTIONS, new Question("F124", null, true)), Address.parse("q F124 head"));
    assertEquals(new Address(Address.QUESTIONS, new Lines("1", "1")), Address.parse("q zeilen 1-1"));
  }

  @Test
  void parsesPlanText() {
    assertEquals(new Address(Address.PLAN, new PlanText("M0 Lexer")), Address.parse("plan \"M0 Lexer\""));
    assertEquals(new Address(Address.PLAN, new PlanText("M0")), Address.parse("plan M0"));
    assertEquals(new Address(Address.PLAN, new Lines("4", "5")), Address.parse("plan zeilen 4-5"));
  }

  @Test
  void parsesJavaAddresses() {
    assertEquals(new Address("src/A.java", new Java("A")), Address.parse("java src/A.java A"));
    for(String member : List.of("Außen.Innen#feld", "A#<init>", "A#<init>()", "A#f(List,String...)", "A#f()",
        "A#f(int[],char[][])", "A#f(String[])")) {
      assertEquals(new Address("A.java", new Java(member)), Address.parse("java A.java " + member), member);
    }
  }

  @Test
  void rejectsInvalidForms() {
    for(String s : List.of("", "a.md  zeilen 1-2", "a.md ", " a.md", "\"a.md", "\"a\"b", "a\"b", "a.md zeilen",
        "a.md zeilen 1", "a.md zeilen 1-", "a.md zeilen -2", "a.md \"zeilen\" 1-2", "a.md x", "spec x", "spec 10.",
        "spec .1", "spec zeilen 1-2 x", "q 12", "q F", "q F1 2 3", "q F1 \"head\"", "q F1 x", "plan a b",
        "java a.java", "java a.java A#", "java a.java A B", "java a.java A#f(int, int)", "java a.java A#f(int")) {
      assertNull(Address.parse(s), s);
    }
  }

  @Test
  void parsesGenAddresses() {
    String dir = "src/main/resources/generatorFiles/";
    assertEquals(new Address(dir + "common/a.gen", new Address.Gen("Punkt")), Address.parse("gen common/a.gen Punkt"));
    assertEquals(new Address(dir + "a.gen", new Address.Gen("Expr.Binary")), Address.parse("gen a.gen Expr.Binary"));
    assertNull(Address.parse("gen a.gen"));
    assertNull(Address.parse("gen a.gen X Y"));
    assertEquals(new Address("gen", new Whole()), Address.parse("\"gen\""));
  }
}
