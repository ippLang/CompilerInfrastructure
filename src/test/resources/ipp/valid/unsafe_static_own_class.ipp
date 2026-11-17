// Feature: an unsafe_static field whose starting value uses its own class only through a method of that class, at
// any depth, is computed like a static field when its class is initialized; the compiler gives a warning (spec 10.6,
// unsafe_static, Use of its own class; F124 part 4, answer of 17.11.2026). On which line that warning is reported is
// not fixed yet (F124 part 21), so this file only checks that the program is correct.
// stage: M6

class K {
  static i32 e = 5;
  unsafe_static i32 deep = outer();              // outer calls readE, which reads e: a use of K, found by the search

  static fn i32 outer() { return readE(); }
  static fn i32 readE() { return e; }
}

fn use() {
  i32 d = K.deep;
}
