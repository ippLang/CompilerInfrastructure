// End-to-end test: a value that a method of the class writes, in the same thread, to a static field with a constant
// starting value while the static fields are being computed and before the line of that field is replaced by the
// starting value when the computation reaches that line (spec 10.6, Writing before the line; F124 part 6 B).
// e and g are both 5, so main returns 5 * 10 + 5.
// stage: M6
// expect-exit: 55

class K {
  static i32 x = setE();           // writes 9 to e before the line of e
  static i32 e = 5;                // the computation sets e to 5 here
  static i32 g = readE();          // reads e above g: 5

  static fn i32 setE() { e = 9; return 0; }
  static fn i32 readE() { return e; }
}

fn i64 main() {
  return cast<i64>(K.e * 10 + K.g);
}
