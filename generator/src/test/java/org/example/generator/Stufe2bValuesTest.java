package org.example.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.example.generator.GenModel.Decl;
import org.example.generator.GenModel.Project;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests für einzelne Werte aus der Tabelle in Entwurf Stufe 2b, 6.2, so wie sie ein Muster sieht.
 */
class Stufe2bValuesTest {
  private static final String MUSTER = "muster konstruktor\nende\n";

  @TempDir Path dir;

  /** Liest {@code a.gen} (mit {@code paket} in Zeile 1) und gibt die Werte der Deklaration {@code name} zurück. */
  private Map<String, Object> werte(String name, String... zeilen) throws IOException, GenException {
    String text = MUSTER + "paket org.example.t\n" + String.join("\n", zeilen) + "\n";
    Files.writeString(dir.resolve("a.gen"), text, StandardCharsets.UTF_8);
    Project p = GenReader.read(dir);
    Values v = new Values(p, new ArrayList<>(), (muster, stack) -> "");
    for(Decl d : p.decls()) {
      if(d.name().equals(name)) {
        return v.datei(d);
      }
    }
    throw new AssertionError("keine Deklaration " + name);
  }

  @Test
  void constructorParametersAreEmptyTextWithoutFields() throws IOException, GenException {
    Map<String, Object> m = werte("Leer", "objekt Leer : konstruktor");
    assertEquals("", m.get("konstruktorParameter"));
    assertEquals(List.of(), m.get("konstruktorFelder"));
  }

  @Test
  void constructorParametersJoinTheFieldsTheConstructorSets() throws IOException, GenException {
    Map<String, Object> m = werte("A", "objekt A : konstruktor", "  x:int fest", "  y:String fest");
    assertEquals("int x, String y", m.get("konstruktorParameter"));
  }

  @Test
  void hasConstantsIsTrueOnlyForConstantLinesOfAnInterface() throws IOException, GenException {
    assertEquals(true, werte("S", "schnittstelle S", "  konstante N:int = 1").get("hatKonstanten"));
    assertEquals(false, werte("S", "schnittstelle S").get("hatKonstanten"));
    assertEquals(false, werte("E", "enum E", "  A", "  B").get("hatKonstanten"));
    assertEquals(false, werte("E", "enum E", "  x:String", "  A(\"a\")").get("hatKonstanten"));
  }

  @Test
  void fullyQualifiedTypeGivesNoImport() throws IOException, GenException {
    // Entwurf Stufe 2, 5.5 (Besitzer 27.11.2026): kein Import, auch wenn ein Kurzname wie das erste Glied heißt
    Map<String, Object> m = werte("A", "typ java org.example.u.java", "typ Ding org.example.u.Ding", "objekt A",
        "  m:java.util.Map<String, Ding>");
    assertEquals(List.of("org.example.u.Ding"), m.get("importe"));
  }
}
