// The pattern variable of a type test (spec 10.7, 8.8): visible in the block of the if, right of &&, after
// if (!(...)) { return; }, after a loop whose condition is the negated test, right of || and after the if when the
// left operand is the negated test; not visible elsewhere, so the same name may be declared again; a new value.
// In functions (paths of spec 8.8 in methods: F117 part 2, F140 part 4).
// stage: M6

class Shape { }
class Circle extends Shape { f64 radius = 1.0; }
class Square extends Shape { f64 side = 1.0; }

fn use(f64 x) { }

fn inBlock(Shape s) {
  if (s instanceof Circle c) {
    use(c.radius);
  }
  if (s instanceof Circle c && c.radius > 1.0) {  // a second c: the first one is not visible here
    use(c.radius);
  }
}

fn afterReturn(Shape s) {
  if (!(s instanceof Square q)) {
    return;
  }
  use(q.side);
}

fn afterLoop(Shape s, Shape t) {
  while (!(s instanceof Circle c)) {
    s = t;
  }
  use(c.radius);
}

fn orElse(Shape s) {
  if (!(s instanceof Circle c) || c.radius < 1.0) {
    return;
  }
  use(c.radius);
}

fn newValue(Shape s, Circle other) {
  if (s instanceof Circle c) {
    c = other;
    use(c.radius);
  }
  i32 c = 5;                                      // here the pattern variable c is not visible
}
