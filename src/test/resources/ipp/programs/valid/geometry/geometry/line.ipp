// Module geometry.line – package geometry
// stage: M7
import geometry.point;

export class Line {
  point.Point start;
  point.Point end;

  Line(point.Point a, point.Point b) {
    start = a;
    end = b;
  }

  fn f64 lengthSquared() {
    f64 dx = end.x - start.x;
    f64 dy = end.y - start.y;
    return point.square(dx) + point.square(dy);   // protected: same package
  }
}
