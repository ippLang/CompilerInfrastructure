// protected is visible inside the package (folder), not outside of it (spec 12.1, 12.2).
// stage: M7
import "shapes/circle.ipp";

fn i64 main() {
  f64 a = circle.area(2.0);
// expect-error
  f64 p = circle.pi();
  return 0;
}
