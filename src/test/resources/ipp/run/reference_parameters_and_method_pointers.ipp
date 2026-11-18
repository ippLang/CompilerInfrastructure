// End-to-end test: swap(ref x, ref y) assigns to the variables of the caller (spec 13.1), and a call through the
// pointer &(Shape.area) calls the method of the class of the object, Square (spec 13.3, Methods; F9 A). x is 2, y is
// 1 and the area is 4.0, so main returns 2 * 100 + 1 * 10 + 4.
// stage: M9
// expect-exit: 214

fn swap(&i32 a, &i32 b) {
  i32 tmp = a;
  a = b;
  b = tmp;
}

class Shape {
  fn f64 area() { return 0.0; }
}

class Square extends Shape {
  f64 side = 2.0;
  override fn f64 area() { return side * side; }
}

fn i64 main() {
  i32 x = 1;
  i32 y = 2;
  swap(ref x, ref y);
  @fn f64 (Shape) areaOf = &(Shape.area);
  Shape s = new Square();
  return cast<i64>(x * 100 + y * 10) + cast<i64>(areaOf(s));
}
