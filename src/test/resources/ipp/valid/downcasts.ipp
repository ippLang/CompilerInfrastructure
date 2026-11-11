// Feature: instanceof, the three allowed downcasts cast<T>(x) and unsafe_cast (spec 10.7, 4.1)
// stage: M6

abstract class Shape {
  abstract fn f64 area();
}

class Circle extends Shape {
  f64 radius = 1.0;
  override fn f64 area() { return 3.14159 * radius * radius; }
}

class Square extends Shape {
  f64 side = 1.0;
  override fn f64 area() { return side * side; }
}

fn afterInstanceof(Shape s) {
  if (s instanceof Circle) {
    Circle c = cast<Circle>(s);              // case 1: inside the block of if (s instanceof Circle)
    f64 r = c.radius;
  } else if (s instanceof Square) {
    f64 side = cast<Square>(s).side;         // case 1 for the inner if
  }
}

fn inTheSameCondition(Shape s) {
  if (s instanceof Circle && cast<Circle>(s).radius > 1.0) {   // case 2: the right operand of &&
    f64 a = s.area();
  }
}

fn knownFromCreation() {
  Shape s = new Circle();
  Circle c = cast<Circle>(s);                // case 3: s got new Circle() as its starting value
}

fn assignedParameter(Shape s) {
  s = new Square();
  Square q = cast<Square>(s);                // case 3 with a parameter that got new Square() by an assignment
}

fn unsafeWhenTheProgrammerKnowsBetter(Shape s) {
  Circle c = unsafe_cast<Circle>(s);         // no check: undefined behaviour when s is not a Circle
}

fn instanceofAsValue(Shape s) {
  bool isCircle = s instanceof Circle;
  bool isShape = s instanceof Shape;         // the same class: allowed
}
