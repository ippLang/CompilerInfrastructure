// End-to-end test: a starting value that reads, through a method of its class, a static field that is computed at
// runtime and not yet computed reads its zero value; this is not a runtime error (spec 10.6, Reading before the line,
// Zero value; spec 0.2, runtime error, second clarification; F36 A).
// stage: M6
// expect-exit: 0

class Early {
  static i32 a = readB();          // b is not yet computed: readB returns 0
  static i32 b = compute();

  static fn i32 readB() { return b; }
  static fn i32 compute() { return 7; }
}

fn i64 main() {
  return cast<i64>(Early.a);
}
