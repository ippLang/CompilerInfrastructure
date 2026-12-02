// Module main – uses the package geometry from outside (spec 12.1, 12.2, 12.3)
// stage: M7
import "geometry/point.ipp";
import "geometry/line.ipp" as ln;

export const i32 VERSION = 1;

fn i64 main(i64 argc, @u8[] argv) {
  point.Point a = new point.Point(0.0, 0.0);
  point.Point b = new point.Point(3.0, 4.0);
  f64 d = a.distanceTo(b);              // 5.0
  ln.Line l = a.lineTo(b);
  f64 squared = l.lengthSquared();      // 25.0
  return 0;
}
