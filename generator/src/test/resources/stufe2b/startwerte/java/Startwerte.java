// ERZEUGT aus startwerte.gen – nicht von Hand ändern.
package org.example.t;

import java.util.List;

/** Startwerte. */
public class Startwerte {
  private final List<String> namen = List.of("a", "b");
  private int maske = 1 << 4;
  private final String zeilenende = "\n";
  /** Doc. */
  private String x = "a";
  private String trenner = ", ";
  private String y = "a".repeat(3);
  private String z = "a";

  public List<String> getNamen() {
    return namen;
  }

  public int getMaske() {
    return maske;
  }

  public String getZeilenende() {
    return zeilenende;
  }

  public String getY() {
    return y;
  }
}
