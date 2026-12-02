// Type patterns in a switch (spec 10.7, 6.4): case null and case null with default, a type pattern with and without
// a pattern variable, when after a type pattern (also before a case clause with a more special type pattern), both
// forms, a new value for the pattern variable, a switch expression with type patterns. In functions (F117 part 2).
// stage: M6

abstract class Shape {
  abstract fn f64 area();
}

class Circle extends Shape {
  f64 radius = 1.0;
  override fn f64 area() { return 3.0 * radius * radius; }
}

class Square extends Shape {
  f64 side = 1.0;
  override fn f64 area() { return side * side; }
}

fn none() { }
fn other() { }
fn big(Circle c) { }
fn small(Circle c) { }
fn square(f64 side) { }

fn newForm(Shape s) {
  switch (s) {
    case null -> none();
    case Circle c when c.radius > 1.0 -> big(c);
    case Circle c -> small(c);
    case Square q -> square(q.side);
    default -> other();
  }
}

fn withoutVariable(Shape s) {
  switch (s) {
    case Circle -> other();
    case null, default -> none();
  }
}

fn oldForm(Shape s) {
  switch (s) {
    case Circle c:
      small(c);
      break;
    case Square q:
      square(q.side);
      break;
    case null, default:
      none();
  }
}

fn newValue(Shape s, Circle d) {
  switch (s) {
    case Circle c -> { c = d; small(c); }
    default -> other();
  }
}

fn whenBeforeSpecial(Shape s) {
  switch (s) {
    case Shape x when x.area() > 2.0 -> other();
    case Circle c -> small(c);                    // allowed: the earlier type pattern has when
    default -> other();
  }
}

fn f64 expression(Shape s, f64 fallback) {
  f64 r = switch (s) {
    case Circle c -> c.radius;
    case null -> fallback;
    default -> s.area();
  };
  return r;
}
