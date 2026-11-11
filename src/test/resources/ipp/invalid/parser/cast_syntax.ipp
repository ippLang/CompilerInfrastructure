// Syntax of unsafe_cast and instanceof, and the form (T) x of a downcast, which does not exist (spec 10.7, 4.1).
// After each error a correct statement follows, so that the parser reports every marked error.
// stage: M6
class Shape { }
class Circle extends Shape { }

fn f(Shape s) {
// expect-error
  Circle a = unsafe_cast(Circle) s;
  Circle ok1 = unsafe_cast<Circle>(s);
// expect-error
  Circle b = unsafe_cast<Circle> s;
  Circle ok2 = unsafe_cast<Circle>(s);
// expect-error
  Circle c = unsafe_cast<>(s);
  Circle ok3 = unsafe_cast<Circle>(s);
// expect-error
  bool d = s instanceof;
  bool ok4 = s instanceof Circle;
// expect-error
  Circle e = (Circle) s;
  Circle ok5 = unsafe_cast<Circle>(s);
}
