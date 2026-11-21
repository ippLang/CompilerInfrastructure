// ERZEUGT aus benannt.gen – nicht von Hand ändern.
package org.example.t;

import java.util.List;

/** Hat einen Namen. */
public interface Benannt extends Comparable<Benannt> {
  String TRENNER = ", ";
  /** Bekannte Namen. */
  List<String> NAMEN = List.of("a", "b");

  /** Der Name. */
  String name();

  @Override
  default int compareTo(Benannt o) {
    return name().compareTo(o.name());
  }
}
