// End-to-end test: the starting value of the unsafe_static field limit does not use its own class K, so limit stays
// an unsafe_static field computed before main, and its computation does not initialize K (spec 10.6, unsafe_static;
// F124 part 4, answer of 17.11.2026 to case r1). main writes 2 first, K.e initializes K (mark writes 1), then Sub.u
// initializes Sub (note writes 3): main returns 213. If computing limit initialized K, main would return 123.
// stage: M6
// expect-exit: 213

class Log {
  static i32 order = 0;
}

class K {
  static i32 e = mark();
  unsafe_static i32 limit = 10;            // does not use K; warning: constant starting value

  static fn i32 mark() { Log.order = Log.order * 10 + 1; return 7; }
}

class Sub extends K {
  static i32 u = note();

  static fn i32 note() { Log.order = Log.order * 10 + 3; return 0; }
}

fn i64 main() {
  Log.order = Log.order * 10 + 2;
  i32 v = K.e;
  i32 w = Sub.u;
  return cast<i64>(Log.order);
}
