package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests für Werte, Rahmen und Muster von {@code klasse} und {@code enum} (Entwurf Stufe 2, Abschnitte 5 bis 7).
 * Sie benutzen die echten Dateien {@code common/muster.gen} und {@code common/typen.gen}. Jeder Fall unter
 * {@code src/test/resources/stufe2/<fall>} hat {@code gen/} (Beschreibungen, relativ zu {@code generatorFiles}) und
 * {@code java/} (erwartete Dateien, je Typ eine; Pfad und Paket stimmen überein).
 */
class JavaGeneratorTest {
  @TempDir Path dir;

  private Path resource(String name) throws URISyntaxException {
    return Path.of(getClass().getResource(name).toURI());
  }

  /** Legt {@code generatorFiles} an: die echten {@code common}-Dateien. */
  private Path root() throws IOException {
    Path root = dir.resolve("generatorFiles");
    Files.createDirectories(root.resolve("common"));
    for(String name : List.of("muster.gen", "typen.gen")) {
      try(InputStream in = getClass().getResourceAsStream("/generatorFiles/common/" + name)) {
        Files.copy(in, root.resolve("common").resolve(name));
      }
    }
    return root;
  }

  private static void gen(Path root, String rel, String text) throws IOException {
    Path p = root.resolve(rel);
    Files.createDirectories(p.getParent());
    Files.writeString(p, text, StandardCharsets.UTF_8);
  }

  private static JavaGenerator.Result generate(Path root) throws Exception {
    return JavaGenerator.generate(GenReader.read(root));
  }

  private JavaGenerator.Result fall(String fall) throws Exception {
    Path root = root();
    Path gen = resource("/stufe2/" + fall + "/gen");
    try(Stream<Path> s = Files.walk(gen)) {
      for(Path p : s.filter(Files::isRegularFile).toList()) {
        Path ziel = root.resolve(gen.relativize(p).toString());
        Files.createDirectories(ziel.getParent());
        Files.writeString(ziel, norm(Files.readString(p, StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
      }
    }
    return generate(root);
  }

  private static String norm(String s) {
    return s.replace("\r\n", "\n");
  }

  /** Pfad {@code src/main/java/<Paket>/<Typ>.java} aus der {@code package}-Zeile und dem Dateinamen. */
  private static Path pfad(String text, String dateiname) {
    String paket = null;
    for(String z : text.split("\n")) {
      if(z.startsWith("package ")) {
        paket = z.substring("package ".length(), z.length() - 1);
        break;
      }
    }
    return Path.of("src/main/java").resolve(paket.replace('.', '/')).resolve(dateiname);
  }

  /** Vergleicht jede erwartete Datei von {@code stufe2/<fall>/java} zeichengenau und ohne weitere Dateien. */
  private void vergleiche(String fall, JavaGenerator.Result r) throws Exception {
    Path java = resource("/stufe2/" + fall + "/java");
    Map<Path, String> erwartet = new TreeMap<>();
    try(Stream<Path> s = Files.list(java)) {
      for(Path p : s.toList()) {
        String text = norm(Files.readString(p, StandardCharsets.UTF_8));
        erwartet.put(pfad(text, p.getFileName().toString()), text);
      }
    }
    assertEquals(erwartet.keySet(), new TreeMap<>(r.dateien()).keySet(), "erzeugte Dateien");
    for(Map.Entry<Path, String> e : erwartet.entrySet()) {
      assertEquals(e.getValue(), r.dateien().get(e.getKey()), e.getKey().toString());
    }
    assertEquals(List.of(), r.warnungen());
  }

  private void pruefe(String fall) throws Exception {
    vergleiche(fall, fall(fall));
  }

  @Test
  void shortFormWithOneLineJavadoc() throws Exception {
    pruefe("kurz");
  }

  @Test
  void shortFormWithResearchAndParam() throws Exception {
    pruefe("recherche");
  }

  @Test
  void escapingOnlyForQuotedText() throws Exception {
    pruefe("maske");
  }

  @Test
  void recordHeadForms() throws Exception {
    pruefe("formen");
  }

  @Test
  void literalDocBlocks() throws Exception {
    pruefe("doc");
  }

  @Test
  void methodBlocksKeepTheirBlankLines() throws Exception {
    pruefe("methode");
  }

  @Test
  void nestedTypesAreIndented() throws Exception {
    pruefe("verschachtelt");
  }

  @Test
  void topLevelEnum() throws Exception {
    pruefe("enum");
  }

  @Test
  void importsAreSortedWithoutJavaLangAndOwnPackage() throws Exception {
    pruefe("importe");
  }

  @Test
  void valueRecordWithWithersAndBuilder() throws Exception {
    pruefe("wert");
  }

  // ---- Originale (Entwurf 8.1): Kopfzeile + Original, ohne leere Zeilen verglichen ----

  private void originalGleich(String fall, String datei, String dateiname) throws Exception {
    JavaGenerator.Result r = fall(fall);
    Path java = resource("/stufe2/" + fall + "/java/" + dateiname);
    String original = norm(Files.readString(java, StandardCharsets.UTF_8));
    Path p = pfad(original, dateiname);
    String erzeugt = r.dateien().get(p);
    assertTrue(erzeugt != null, "nicht erzeugt: " + p + " in " + r.dateien().keySet());
    String kopf = "// ERZEUGT aus " + datei + " – nicht von Hand ändern.\n";
    assertEquals(ohneLeere(kopf + original), ohneLeere(erzeugt), dateiname);
  }

  private static List<String> ohneLeere(String text) {
    List<String> r = new ArrayList<>();
    for(String z : text.split("\n")) {
      if(!z.isBlank()) {
        r.add(z);
      }
    }
    return r;
  }

  @Test
  void originalDiagnosticWithNestedEnum() throws Exception {
    originalGleich("original", "common/common.gen", "Diagnostic.java");
  }

  @Test
  void originalMachineModuleLineBreakForm() throws Exception {
    originalGleich("original", "backend/backend.gen", "MachineModule.java");
  }

  @Test
  void originalCompilerInvocationOneComponentPerLine() throws Exception {
    originalGleich("original", "driver/driver.gen", "CompilerInvocation.java");
  }

  @Test
  void originalLinkageEnumWithDocBlocks() throws Exception {
    originalGleich("original", "ir/ir.gen", "Linkage.java");
  }

  // ---- Warnungen und Fehler ----

  private static String langerText(int n) {
    return "x".repeat(n);
  }

  @Test
  void warnsForJavadocLineOver120() throws Exception {
    Path root = root();
    gen(
        root,
        "warn.gen",
        "use common/muster.gen\npaket org.example.t\n\nklasse Gut \"" + langerText(113) + "\"\n  a:int\nklasse Lang \""
            + langerText(114) + "\"\n  a:int\nklasse Feld \"Kurz.\"\n  a:int \"" + langerText(109) + "\"\n"
            + "klasse Feld2 \"Kurz.\"\n  a:int \"" + langerText(108) + "\"\n");
    JavaGenerator.Result r = generate(root);
    assertEquals(4, r.dateien().size());
    assertEquals(
        List.of(
            "WARN  warn.gen:6  Javadoc-Zeile hat 121 Zeichen (über 120), Anfang: " + langerText(40) + "…",
            "WARN  warn.gen:8  Javadoc-Zeile hat 121 Zeichen (über 120), Anfang: @param a " + langerText(31) + "…"),
        r.warnungen());
  }

  @Test
  void nestedJavadocCountsItsIndentation() throws Exception {
    Path root = root();
    gen(
        root,
        "warn.gen",
        "use common/muster.gen\npaket org.example.t\n\nklasse A \"Kurz.\"\n  a:Art\n  enum Art\n    X \"" + langerText(110)
            + "\"\n");
    JavaGenerator.Result r = generate(root);
    assertEquals(1, r.warnungen().size());
    assertTrue(
        r.warnungen().get(0).startsWith("WARN  warn.gen:7  Javadoc-Zeile hat 121 Zeichen"),
        r.warnungen().toString());
  }

  @Test
  void pluralFieldNameRequiredForBuilder() throws Exception {
    Path root = root();
    gen(
        root,
        "fehl.gen",
        "use common/muster.gen\npaket org.example.t\n\nklasse X : builder\n  pfad:Path*\n");
    GenException e = assertThrows(GenException.class, () -> generate(root));
    assertEquals(1, e.fehler().size());
    assertTrue(e.fehler().get(0).startsWith("FEHL  fehl.gen:4  "), e.fehler().get(0));
    assertTrue(e.fehler().get(0).contains("einzeln"), e.fehler().get(0));
  }

  @Test
  void filePathFollowsPackageAndType() throws Exception {
    Path root = root();
    gen(root, "x.gen", "use common/muster.gen\npaket org.example.t\n\nklasse Ok \"Ok.\"\n  a:int\n");
    JavaGenerator.Result r = generate(root);
    assertEquals(List.of(Path.of("src/main/java/org/example/t/Ok.java")), new ArrayList<>(r.dateien().keySet()));
  }
}
