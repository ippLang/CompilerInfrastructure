// A starting value gives a warning when a lambda in it, or a lambda in the body of a method of the class that it
// calls, reads a static field below (spec 10.6, Warnings; F124 part 10 B and part 12 C). A read in the body of a
// lambda is not a direct read, so there is no error.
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
