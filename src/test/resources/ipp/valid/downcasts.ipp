// Feature: instanceof, checked downcasts and unsafe_cast (spec 10.z)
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
    Circle c = (Circle) s;              // allowed: inside this block s is surely a Circle
    f64 r = c.radius;
  } else if (s instanceof Square) {
    f64 side = ((Square) s).side;
  }
}

fn inTheSameCondition(Shape s) {
  if (s instanceof Circle && ((Circle) s).radius > 1.0) {   // right of && the check holds
    print("big circle");
  }
}

fn knownFromCreation() {
  Shape s = new Circle();
  Circle c = (Circle) s;                // allowed: s was just created as a Circle
}

fn unsafeWhenTheProgrammerKnowsBetter(Shape s) {
  Circle c = unsafe_cast<Circle>(s);    // not checked – undefined behaviour if s is no Circle
}

fn instanceofAsValue(Shape s) {
  bool isCircle = s instanceof Circle;
  bool isShape = s instanceof Shape;    // always true – allowed
}
