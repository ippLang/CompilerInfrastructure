// protected is visible inside the package (folder), not outside of it.
// stage: M7
import shapes.circle;

fn i64 main() {
  f64 a = circle.area(2.0);
// expect-error
  f64 p = circle.pi();
  return 0;
}
