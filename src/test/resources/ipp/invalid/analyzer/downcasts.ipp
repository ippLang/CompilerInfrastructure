// A downcast needs proof – otherwise a compile-time error (spec 10.z).
// stage: M6
abstract class Shape {
  abstract fn f64 area();
}

class Circle extends Shape {
  override fn f64 area() { return 1.0; }
}

class Square extends Shape {
  override fn f64 area() { return 1.0; }
}

class Holder {
  Shape shape;
}

fn withoutCheck(Shape s) {
// expect-error
  Circle c = (Circle) s;
}

fn afterTheCheckedBlock(Shape s) {
  if (s instanceof Circle) {
    print("circle");
  }
// expect-error
  Circle c = (Circle) s;
}

fn reassignedAfterCheck(Shape s) {
  if (s instanceof Circle) {
    s = new Square();
// expect-error
    Circle c = (Circle) s;
  }
}

fn checkedForOtherType(Shape s) {
  if (s instanceof Square) {
// expect-error
    Circle c = (Circle) s;
  }
}

fn fieldsCanChange(Holder h) {
  if (h.shape instanceof Circle) {
// expect-error
    Circle c = (Circle) h.shape;        // only local variables and parameters are tracked
  }
}

fn unrelatedTypes() {
  Square q = new Square();
// expect-error
  Circle c = (Circle) q;                // a Square is never a Circle
// expect-error
  Circle d = unsafe_cast<Circle>(q);    // not even unsafe_cast allows unrelated classes
// expect-error
  bool b = q instanceof Circle;         // can never be true
}

fn instanceofOnNonObject(i32 x) {
// expect-error
  bool b = x instanceof Circle;
}
