// End-to-end test: while the static fields of a class are being computed, a read through a pointer of a static field
// before its line, before a value is written to it, gives its zero value, both for a field with a constant starting
// value and for a field whose starting value is computed at runtime (spec 10.6, Reading before the line, Zero value;
// F124 part 9 B and part 11 A). y and z are 0 and e is 5 afterwards, so main returns 0 * 100 + 0 * 10 + 5.
// stage: M6
// expect-exit: 5

fn i32 peek(@i32 p) {
  return @p;
}

class K {
  static i32 y = peek(addrE());    // reads e through a pointer before the line of e: 0
  static i32 z = peek(addrB());    // reads b through a pointer before the line of b: 0
  static i32 e = 5;
  static i32 b = compute();

  static fn @i32 addrE() { return &e; }
  static fn @i32 addrB() { return &b; }
  static fn i32 compute() { return 7; }
}

fn i64 main() {
  return cast<i64>(K.y * 100 + K.z * 10 + K.e);
}
