package org.example.generator;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests für {@code ippgen cases} (Entwurf Stufe 2, 9.2); alle in temporären Ordnern. */
class CasesCommandTest {
  private static final String GEN = "src/main/resources/generatorFiles/";
  private static final String HAND = "src/main/java/org/example/t/Hand.java";
  private static final String AST = String.join("\n",
      "use common/muster.gen",
      "paket org.example.t",
      "",
      "sealed Expr",
      "  Name id:String",
      "  Binary left:Expr right:Expr",
      "  Unary operand:Expr",
      "",
      "sealed Stmt",
      "  Print value:Expr",
      "  Skip") + "\n";

  @TempDir
  Path root;
  private int code;
  private String out;

  @BeforeEach
  void setUp() throws IOException {
    Files.createDirectories(root.resolve(GEN + "common"));
    for(String name : List.of("muster.gen", "typen.gen")) {
      try(InputStream in = getClass().getResourceAsStream("/generatorFiles/common/" + name)) {
        Files.copy(in, root.resolve(GEN + "common/" + name));
      }
    }
    put(GEN + "ast.gen", AST);
  }

  private void put(String rel, String text) throws IOException {
    Path p = root.resolve(rel);
    Files.createDirectories(p.getParent());
    Files.write(p, text.getBytes(UTF_8));
  }

  private String get(String rel) throws IOException {
    return Files.readString(root.resolve(rel), UTF_8);
  }

  private void run(String... args) {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    code = Main.run(args, root, new ByteArrayInputStream(new byte[0]), new PrintStream(bytes, true, UTF_8));
    out = bytes.toString(UTF_8);
  }

  private void cases() {
    run("cases", "--root", root.toString(), HAND);
  }

  private static String hand(String... lines) {
    return String.join("\n", lines) + "\n";
  }

  @Test
  void insertsMissingCasesInDescriptionOrderWithIndentation() throws IOException {
    put(HAND, hand(
        "class Hand {",
        "  Object f(Expr e) {",
        "    return switch(e) {",
        "      // ippgen:cases Expr",
        "    };",
        "  }",
        "}"));
    cases();
    assertEquals("ok  " + HAND + "  3 Fälle ergänzt\n", out);
    assertEquals(0, code);
    assertEquals(hand(
        "class Hand {",
        "  Object f(Expr e) {",
        "    return switch(e) {",
        "      // ippgen:cases Expr",
        "      case Name x -> throw new UnsupportedOperationException(\"TODO Name\");",
        "      case Binary x -> throw new UnsupportedOperationException(\"TODO Binary\");",
        "      case Unary x -> throw new UnsupportedOperationException(\"TODO Unary\");",
        "    };",
        "  }",
        "}"), get(HAND));
  }

  @Test
  void recognizesExistingCasesWithVariableAndWithRecordPattern() throws IOException {
    String text = hand(
        "class Hand {",
        "  Object f(Expr e) {",
        "    return switch(e) {",
        "      case Name n -> 1;",
        "      case Binary(var a, var b) -> 2;",
        "      // ippgen:cases Expr",
        "    };",
        "  }",
        "}");
    put(HAND, text);
    cases();
    assertEquals("ok  " + HAND + "  1 Fälle ergänzt\n", out);
    assertEquals(text.replace("      // ippgen:cases Expr\n", "      // ippgen:cases Expr\n"
        + "      case Unary x -> throw new UnsupportedOperationException(\"TODO Unary\");\n"), get(HAND));
    cases();
    assertEquals("ok  " + HAND + "  0 Fälle ergänzt\n", out);
  }

  @Test
  void handlesTwoMarkersInOneFileAndIgnoresCasesOfOtherSwitches() throws IOException {
    put(HAND, hand(
        "class Hand {",
        "  void f(Expr e, Stmt s) {",
        "    switch(e) {",
        "      // ippgen:cases Expr",
        "      default -> { }",
        "    }",
        "    switch(s) {",
        "      case Print p -> {",
        "        switch(p.value()) {",
        "          case Name n -> { }",
        "          default -> { }",
        "        }",
        "      }",
        "      // ippgen:cases Stmt",
        "    }",
        "  }",
        "}"));
    cases();
    assertEquals("ok  " + HAND + "  4 Fälle ergänzt\n", out);
    assertEquals(hand(
        "class Hand {",
        "  void f(Expr e, Stmt s) {",
        "    switch(e) {",
        "      // ippgen:cases Expr",
        "      case Name x -> throw new UnsupportedOperationException(\"TODO Name\");",
        "      case Binary x -> throw new UnsupportedOperationException(\"TODO Binary\");",
        "      case Unary x -> throw new UnsupportedOperationException(\"TODO Unary\");",
        "      default -> { }",
        "    }",
        "    switch(s) {",
        "      case Print p -> {",
        "        switch(p.value()) {",
        "          case Name n -> { }",
        "          default -> { }",
        "        }",
        "      }",
        "      // ippgen:cases Stmt",
        "      case Skip x -> throw new UnsupportedOperationException(\"TODO Skip\");",
        "    }",
        "  }",
        "}"), get(HAND));
  }

  @Test
  void keepsCrlfAndMissingFinalNewline() throws IOException {
    put(HAND, "switch(e) {\r\n  // ippgen:cases Stmt\r\n}\r\n");
    cases();
    assertEquals("switch(e) {\r\n  // ippgen:cases Stmt\r\n"
        + "  case Print x -> throw new UnsupportedOperationException(\"TODO Print\");\r\n"
        + "  case Skip x -> throw new UnsupportedOperationException(\"TODO Skip\");\r\n}\r\n", get(HAND));
    put(HAND, "// ippgen:cases Stmt");
    cases();
    assertEquals("// ippgen:cases Stmt\n"
        + "case Print x -> throw new UnsupportedOperationException(\"TODO Print\");\n"
        + "case Skip x -> throw new UnsupportedOperationException(\"TODO Skip\");", get(HAND));
  }

  @Test
  void unknownInterfaceWritesNothing() throws IOException {
    String text = hand(
        "switch(e) {",
        "  // ippgen:cases Stmt",
        "  // ippgen:cases Nix",
        "}");
    put(HAND, text);
    cases();
    assertEquals("FEHL  " + HAND + ":3  unbekanntes Interface: Nix\nnichts geschrieben: 1 Fehler\n", out);
    assertEquals(1, code);
    assertEquals(text, get(HAND));
  }

  @Test
  void argumentErrorsExitWithTwo() throws IOException {
    put(HAND, "x\n");
    run("cases");
    assertEquals("ARGUMENTE  Java-Datei fehlt\n", out);
    assertEquals(2, code);
    run("cases", "--root");
    assertEquals("ARGUMENTE  --root ohne Ordner\n", out);
    run("cases", "--x", HAND);
    assertEquals("ARGUMENTE  unbekannte Option: --x\n", out);
    run("cases", HAND, "b");
    assertEquals("ARGUMENTE  Argument nach der Datei: b\n", out);
    run("cases", "--root", "nix", HAND);
    assertEquals("ARGUMENTE  kein Ordner: nix\n", out);
    run("cases", "--root", ".", "--root", ".", HAND);
    assertEquals("ARGUMENTE  --root mehrfach\n", out);
    run("cases", "Nix.java");
    assertEquals("ARGUMENTE  Java-Datei nicht lesbar: Nix.java\n", out);
    assertEquals(2, code);
  }
}
