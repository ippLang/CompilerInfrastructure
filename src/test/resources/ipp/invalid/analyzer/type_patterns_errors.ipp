// Errors of type patterns in a switch (spec 10.7, 6.4): a case clause that is never chosen because an earlier type
// pattern without when has the same or a more general type, a switch with a type pattern without default, a when
// condition that is not bool, a type pattern with a selector of type i32, falling through into a case clause with a
// type pattern, the pattern variable outside its case clause. In functions (F117 part 2).
// stage: M6

class Shape { }
class Circle extends Shape { f64 radius = 1.0; }
class Big extends Circle { }
class Square extends Shape { f64 side = 1.0; }

fn other() { }
fn small(Circle c) { }

fn neverChosen(Shape s) {
  switch (s) {
    case Shape x -> other();
// expect-error
    case Circle c -> small(c);                    // Shape without when comes first
    default -> other();
  }
  switch (s) {
    case Circle c -> small(c);
// expect-error
    case Circle e -> small(e);                    // the same type without when comes first
    default -> other();
  }
  switch (s) {
    case Circle c -> small(c);
// expect-error
    case Big b -> small(b);                       // Circle is a superclass of Big
    default -> other();
  }
}

fn noDefault(Shape s) {
// expect-error
  switch (s) {                                    // a type pattern, but no default clause
    case Circle c -> small(c);
  }
}

fn whenNotBool(Shape s, i32 k) {
  switch (s) {
// expect-error
    case Circle c when k -> small(c);             // the when condition has the type i32
    default -> other();
  }
}

fn patternOnNumber(i32 k) {
  switch (k) {
// expect-error
    case Circle c -> small(c);                    // a type pattern needs a selector of a class or interface type
    default -> other();
  }
}

fn fallThrough(Shape s) {
  switch (s) {
    case null:
      other();
// expect-error
    case Circle c:                                // falls through from case null into a type pattern
      small(c);
      break;
    default:
      other();
  }
}

fn outside(Shape s) {
  switch (s) {
    case Circle c -> small(c);
    default -> other();
  }
// expect-error
  small(c);                                       // c is visible only in its case clause
}
