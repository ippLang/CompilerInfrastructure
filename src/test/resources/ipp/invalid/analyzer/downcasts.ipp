// A downcast cast<T>(x) is allowed only in the three cases of spec 10.7; any other downcast is an error. Casts and
// type tests between unrelated classes are errors (spec 10.7, 4.1).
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
  Circle c = cast<Circle>(s);
}

fn afterTheCheckedBlock(Shape s) {
  if (s instanceof Circle) {
    f64 a = s.area();
  }
// expect-error
  Circle c = cast<Circle>(s);
}

fn reassignedAfterCheck(Shape s) {
  if (s instanceof Circle) {
    s = new Square();
// expect-error
    Circle c = cast<Circle>(s);
  }
}

fn deletedAfterCheck(Shape s) {
  if (s instanceof Circle) {
    delete s;
// expect-error
    Circle c = cast<Circle>(s);
  }
}

fn inTheElseBlock(Shape s) {
  if (s instanceof Circle) {
    f64 a = s.area();
  } else {
// expect-error
    Circle c = cast<Circle>(s);
  }
}

fn checkedForOtherType(Shape s) {
  if (s instanceof Square) {
// expect-error
    Circle c = cast<Circle>(s);
  }
}

fn conditionWithMore(Shape s, bool c) {
  if (s instanceof Circle && c) {
// expect-error
    Circle k = cast<Circle>(s);              // the condition is not exactly s instanceof Circle
  }
}

fn reassignedAfterCreation(Shape s) {
  Shape t = new Circle();
  t = s;
// expect-error
  Circle c = cast<Circle>(t);
}

fn fieldsAreNeverCovered(Holder h) {
  if (h.shape instanceof Circle) {
// expect-error
    Circle c = cast<Circle>(h.shape);
  }
}

fn unrelatedTypes() {
  Square q = new Square();
// expect-error
  Circle c = cast<Circle>(q);                // a Square is never a Circle
// expect-error
  Circle d = unsafe_cast<Circle>(q);         // not even unsafe_cast allows unrelated classes
// expect-error
  bool b = q instanceof Circle;              // can never be true
}

fn instanceofOnNonObject(i32 x) {
// expect-error
  bool b = x instanceof Circle;
}
