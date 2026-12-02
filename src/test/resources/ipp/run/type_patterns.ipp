// End-to-end test: type patterns in a switch (spec 10.7). kind tries the case clauses from the top: a Circle with
// radius 2.0 matches the case clause with when (2), a Circle with radius 0.5 the next one (3), a Square gives 4, a
// Shape the default clause (5), null case null (1). main returns 2 * 10000 + 3 * 1000 + 4 * 100 + 5 * 10 + 1 = 23451.
// stage: M6
// expect-exit: 23451

class Shape { }

class Circle extends Shape {
  f64 radius = 1.0;
  Circle(f64 r) {
    radius = r;
  }
}

class Square extends Shape { }

fn i64 kind(Shape s) {
  i64 r = 0;
  switch (s) {
    case null -> { r = 1; }
    case Circle c when c.radius > 1.0 -> { r = 2; }
    case Circle c -> { r = 3; }
    case Square q -> { r = 4; }
    default -> { r = 5; }
  }
  return r;
}

fn i64 main() {
  Shape none = null;
  return kind(new Circle(2.0)) * 10000 + kind(new Circle(0.5)) * 1000 + kind(new Square()) * 100
      + kind(new Shape()) * 10 + kind(none);
}
