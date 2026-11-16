// End-to-end test: a cycle in the initialization of static fields that goes through calls cannot be seen at compile
// time: B uses A outside the body of A while A is being initialized in the same thread, which stops the program with
// a runtime error, exit code 70 (spec 10.6, Cycles at runtime; spec 0.2, runtime error, case 1).
// stage: M6
// expect-exit: 70

class A {
  static i32 a = B.get();          // reaches B from outside: initializes B
  static fn i32 get() { return 1; }
}

class B {
  static i32 b = A.get();          // a use of A outside the body of A while A is being initialized
  static fn i32 get() { return 2; }
}

fn i64 main() {
  i32 x = A.a;                     // initializes A
  return 0;
}
