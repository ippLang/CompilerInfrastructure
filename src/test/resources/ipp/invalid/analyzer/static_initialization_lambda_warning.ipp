// A starting value gives a warning when a lambda in it, or a lambda in the body of a method of the class that it
// calls, reads a static field below (spec 10.6, Warnings; F124 part 10 B and part 12 C). A read in the body of a
// lambda is not a direct read, so there is no error. An unsafe_static field whose starting value uses its own class in
// a lambda gives a warning too (spec 10.6, unsafe_static, Use of its own class; F124 part 4, answer of 17.11.2026).
// stage: M9

class Lambdas {
// expect-warning
  static i32 y = run(lambda i32 () { return Lambdas.b; });
// expect-warning
  static i32 v = viaLambda();
  static i32 b = 5;

  static fn i32 run(@fn i32 () f) { return f(); }

  static fn i32 viaLambda() {
    @fn i32 () r = lambda i32 () { return Lambdas.b; };
    return r();
  }
}

fn i32 call(@fn i32 () g) { return g(); }

class Own {
  static i32 e = compute();
// expect-warning
  unsafe_static i32 viaLambda = call(lambda i32 () { return Own.e; });   // the lambda uses Own

  static fn i32 compute() { return 5; }
}
