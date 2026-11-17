// An unsafe_static field whose starting value uses its own class gives a warning, and the field is then computed like
// a static field when its class is initialized (spec 10.6, unsafe_static, Use of its own class; F124 part 4, answer
// of 17.11.2026). Each use here stands on the line of the field, so the warning is reported on that line.
// stage: M6

class K {
  static i32 e = compute();
// expect-warning
  unsafe_static Sub s = new Sub();               // creates an object of a subclass of K
// expect-warning
  unsafe_static i32 twice = twiceOf(3);          // calls a static method of K
// expect-warning
  unsafe_static i32 x = K.e + 1;                 // reads a static field of K
// expect-warning
  unsafe_static i32 y = e * 2;                   // reads a static field of K by its name alone
  unsafe_static i32 other = Other.v;             // uses another class only: computed before main, no warning

  static fn i32 compute() { return 5; }
  static fn i32 twiceOf(i32 n) { return n * 2; }
}

class Sub extends K { }

class Other {
  static i32 v = make();

  static fn i32 make() { return 1; }
}
