// End-to-end test: a lambda in a starting value that runs while the static fields of K are being computed and reads
// a static field below, before its line, gets the zero value 0. A read in the body of a lambda is not a direct read
// and not an error (spec 10.6, Reading before the line; F124 part 10 B). In the body of K, a lambda may name the
// static field by its name alone (spec 10.6, Reaching; spec 13.2; F127 A). y and z are 0 and b is 5 afterwards, so
// main returns 0 * 100 + 0 * 10 + 5.
// stage: M9
// expect-exit: 5

class K {
  static i32 y = run(lambda i32 () { return K.b; });   // the lambda runs before the line of b: 0
  static i32 z = run(lambda i32 () { return b; });     // b by its name alone in a lambda in the body of K: 0
  static i32 b = 5;

  static fn i32 run(@fn i32 () f) { return f(); }
}

fn i64 main() {
  return cast<i64>(K.y * 100 + K.z * 10 + K.b);
}
