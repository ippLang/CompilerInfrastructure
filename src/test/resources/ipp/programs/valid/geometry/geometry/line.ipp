// Module geometry.line – package geometry (spec 12.1, 12.2, 12.3, 10.1, 10.2)
// stage: M7
import "geometry/point.ipp";

export class Line {
  point.Point start;
  point.Point end;

  export Line(point.Point a, point.Point b) {
    start = a;
    end = b;
  }

  export fn f64 lengthSquared() {
    f64 dx = end.x - start.x;
    f64 dy = end.y - start.y;
    return point.square(dx) + point.square(dy);   // protected: same package
  }
}
