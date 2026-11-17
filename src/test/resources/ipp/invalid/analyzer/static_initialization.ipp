// Rules for initializing static fields (spec 10.6): cycles of directly named fields, direct reads, the warnings
// (F36 A, F60 part 2 A, F124 part 12 C), unsafe_static fields that do not use their own class (spec 10.6).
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
  static i32 first = second + 1;         // a direct read of second, which stands below
  static i32 second = compute();
// expect-error
  static i32 itself = itself + 1;
  static i32 fine = second + 1;          // second stands above fine: no error
  static i32 LIMIT = 10;

  static fn i32 compute() { return 2; }
}

// --- unsafe_static ---
class Entry { i32 lines = 0; }
class Log {
  // the starting value of out does not use Log, so out is computed before main
  unsafe_static Entry out = new Entry();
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

// --- reading through methods (F36 A, F60 part 2 A, F124 part 12 C) ---

class Early {
// expect-warning
  static i32 a = readB();                // readB itself reads b, which stands below and is computed at runtime
// expect-warning
  static i32 c = readBLater();           // b is read through a further method: the compiler follows it too
  static i32 b = compute();

  static fn i32 readB() { return b; }
  static fn i32 readBLater() { return readB(); }
  static fn i32 compute() { return 7; }
}

// --- a cycle of three classes ---

class C1 {
// expect-error
  static i32 x = C2.y + 1;
}

class C2 {
// expect-error
  static i32 y = C3.z + 1;
}

class C3 {
// expect-error
  static i32 z = C1.x + 1;
}

// --- reading through a method a field below with a constant starting value (F36 A) ---

class EarlyConstant {
// expect-warning
  static i32 d = readE();                // readE itself reads e, which stands below: d is 0
  static i32 e = 5;

  static fn i32 readE() { return e; }
}
