// Syntax of unsafe_cast and instanceof (spec 10.z).
// stage: M6
class Shape { }
class Circle extends Shape { }

fn f(Shape s) {
// expect-error
  Circle a = unsafe_cast(Circle) s;
// expect-error
  Circle b = unsafe_cast<Circle> s;
// expect-error
  Circle c = unsafe_cast<>(s);
// expect-error
  bool d = s instanceof;
}
