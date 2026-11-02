// Module geometry.point – package geometry
// Imports geometry.line, which imports this module again: cycles are allowed.
// stage: M7
import geometry.line;

export class Point {
  f64 x;
  f64 y;

  Point(f64 px, f64 py) {
    x = px;
    y = py;
  }

  fn f64 distanceTo(Point other) {
    return root(square(other.x - x) + square(other.y - y));
  }

  fn line.Line lineTo(Point other) {
    return new line.Line(this, other);
  }
}

// protected: visible in all modules of the package geometry
protected fn f64 square(f64 v) {
  return v * v;
}

// no modifier: visible only in this module
fn f64 root(f64 v) {
  f64 guess = v / 2.0;
  for (i32 i = 0; i < 20; i++) {
    guess = (guess + v / guess) / 2.0;
  }
  return guess;
}
