// Syntax errors of type patterns (spec 10.7): two type patterns in one case clause, null together with a type
// pattern, when after a case value.
// stage: M6

class Shape { }
class Circle extends Shape { }
class Square extends Shape { }

fn other() { }

fn forms(Shape s, i32 k) {
  switch (s) {
// expect-error
    case Circle c, Square q -> other();
    default -> other();
  }
  switch (s) {
// expect-error
    case null, Circle c -> other();
    default -> other();
  }
  switch (k) {
// expect-error
    case 1 when k > 0 -> other();
    default -> other();
  }
}
