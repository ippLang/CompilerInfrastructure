package org.example.t;

/** Feste Grenzen. */
public interface Grenzen {
  /** Untergrenze. */
  int MIN = 0;

  int max();

  default int spanne() {
    return max() - MIN;
  }
}
