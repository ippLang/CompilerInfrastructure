// Errors of the pattern variable of a type test (spec 10.7): a local variable or a parameter with the same name that
// is valid at the test, the pattern variable where the test was not surely true (else block, right of || in the
// block, after the if, after the loop), a type test that can never be true. In functions (F117 part 2).
// stage: M6

class Shape { }
class Circle extends Shape { f64 radius = 1.0; }
class Square extends Shape { f64 side = 1.0; }

fn use(f64 x) { }

fn sameName(Shape s, Circle p) {
  Circle c = new Circle();
// expect-error
  if (s instanceof Circle c) { }                  // a local variable c is valid here
// expect-error
  if (s instanceof Circle p) { }                  // the parameter p is valid here
}

fn notSurelyTrue(Shape s, bool k) {
  if (s instanceof Circle c) {
  } else {
// expect-error
    use(c.radius);                                // in the else block the test was false
  }
  if (s instanceof Circle d || k) {
// expect-error
    use(d.radius);                                // the block is also reached through k
  }
// expect-error
  use(d.radius);                                  // after the if, not every path went the way of true
}

fn afterLoop(Shape s, Shape t) {
  while (s instanceof Circle c) {
    use(c.radius);
    s = t;
  }
// expect-error
  use(c.radius);                                  // the loop ends when the test is false
}

fn neverTrue(Square q) {
// expect-error
  if (q instanceof Circle c) { }                  // Square and Circle are unrelated: the test is never true
}
