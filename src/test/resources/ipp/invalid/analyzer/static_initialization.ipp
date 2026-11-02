// Rules for initializing static fields (spec 10.y).
// stage: M6

// --- static: cycles and order ---

class A {
// expect-error
  static i32 x = B.y + 1;                // direct cycle: A.x needs B.y ...
}

class B {
// expect-error
  static i32 y = A.x + 1;                // ... and B.y needs A.x
}

class Order {
// expect-error
  static i32 first = second + 1;         // second is computed later – not set yet
  static i32 second = compute();
// expect-error
  static i32 itself = itself + 1;
  static i32 fine = LIMIT + 1;           // a constant expression may be used anywhere
  static i32 LIMIT = 10;

  static fn i32 compute() { return 2; }
}

// --- unsafe_static ---

class Log {
  i32 lines;
  unsafe_static Log out = new Log();
}

class Lists {
// expect-error
  unsafe_static(Missing) i32 a = Log.out.lines;      // unknown class
// expect-error
  unsafe_static(Log.out) i32 b = Log.out.lines;      // the list names classes, not fields
// expect-error
  unsafe_static(Lists) i32 c = Log.out.lines;        // a class cannot depend on itself
}

class P {
// expect-error
  unsafe_static(Q) i32 p = Log.out.lines;            // cycle in the lists: P needs Q ...
}

class Q {
// expect-error
  unsafe_static(P) i32 q = Log.out.lines;            // ... and Q needs P
}

class R {
// expect-error
  unsafe_static i32 r = S.s;                         // cycle through direct references
}

class S {
// expect-error
  unsafe_static i32 s = R.r;
}

class Misuse {
// expect-error
  unsafe_static fn f() { }                           // only fields can be unsafe_static
// expect-error
  static unsafe_static i32 both = Log.out.lines;     // one of the two, not both
// expect-warning
  unsafe_static i32 limit = 10;                      // constant – a plain static is enough

  fn g() {
// expect-error
    unsafe_static i32 local = 1;                     // not inside a function
  }
}
