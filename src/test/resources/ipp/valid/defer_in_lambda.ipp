// Feature: a defer statement in the body of a lambda runs when that body is left; a return in the body of a lambda
// inside a deferred block ends only the lambda (spec 6.3, 13.2)
// stage: M9

fn lambdas() {
  @fn () g = lambda () {
    defer print("end of the lambda");
    print("lambda");
  };
  g();
  defer {
    @fn i32 (i32) h = lambda i32 (i32 x) { return x + 1; };
    i32 y = h(1);
  }
}
