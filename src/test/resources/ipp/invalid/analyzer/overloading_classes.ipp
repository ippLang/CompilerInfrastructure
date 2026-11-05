// Overloading with classes (spec 5.4): step 5 selects the candidate whose parameter types are the same as or
// subclasses of those of every other candidate, with a warning; a call for which step 5 selects none is an error;
// a call with two candidates that step 4 selects without an upcast gives no warning; two methods of a class with the
// same parameter types are an error.
// stage: M6

class Shape { }
class Circle extends Shape { }

fn put(Shape s, Circle c) { }
fn put(Circle c, Shape s) { }
fn place(Shape s, i64 n) { }
fn place(Circle c, i64 n) { }
fn draw(Shape s, Shape t) { }
fn draw(Circle c, Shape t) { }
fn mark(Shape s) { }
fn mark(Circle c) { }

fn calls(Circle circle) {
// expect-error
  put(circle, circle);
// expect-warning
  place(circle, 5);
// expect-warning
  draw(circle, circle);
  mark(circle);                    // two candidates, step 4: circle matches mark(Circle c) exactly
}

class Twice {
  fn put(i32 x) { }
// expect-error
  fn put(i32 y) { }
}
