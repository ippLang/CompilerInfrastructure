// End-to-end test: the starting value of the unsafe_static field s uses its own class K (new of the subclass Sub), so
// s is computed like a static field when K is initialized, at its line, not before main (spec 10.6, unsafe_static,
// Use of its own class; F124 part 4, answer of 17.11.2026). main writes 2 first, K.e initializes K (mark writes 1),
// then s creates the Sub object and initializes Sub (note writes 3): main returns 213.
// stage: M6
// expect-exit: 213

class Log {
  static i32 order = 0;
}

class K {
  static i32 e = mark();
  unsafe_static Sub s = new Sub();         // warning: uses K; computed when K is initialized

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
