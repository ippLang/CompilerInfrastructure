// Feature: inheritance, interfaces, abstract, final, override, super (spec 10.2, 10.3, 10.4, 10.5)
// stage: M7

interface Drawable {
  fn draw();
}

interface Sized {
  fn f64 size();
}

abstract class Shape implements Drawable {
  protected str name;                      // visible in subclasses (and in the package)

  Shape(str n) {
    name = n;
  }

  abstract fn f64 area();                  // no body: every concrete subclass must override it

  fn str describe() {
    return name;
  }

  override fn draw() {                     // implements Drawable.draw
    print(name);
  }
}

class Circle extends Shape implements Sized {
  f64 radius = 0.0;

  Circle(f64 r) {
    super("circle");                       // calls the constructor of Shape
    radius = r;
  }

  override fn f64 area() {
    return 3.14159 * radius * radius;
  }

  override fn f64 size() {                 // implements Sized.size
    return radius * 2.0;
  }

  override fn str describe() {
    return super.describe();               // the version of Shape
  }
}

final class Square extends Shape {         // no class may extend Square
  f64 side = 0.0;

  Square(f64 s) {
    super("square");
    side = s;
  }

  final override fn f64 area() {           // overrides Shape.area, cannot be overridden again
    return side * side;
  }

  fn grow() {
    name = "big square";                   // protected field of the superclass
    side = side * 2.0;
  }
}

fn polymorphism() {
  Shape s = new Circle(1.0);               // a Circle is a Shape: no cast needed
  f64 a = s.area();                        // calls Circle.area
  Drawable d = new Square(2.0);            // a Square is a Drawable through Shape
  d.draw();
  Sized z = new Circle(3.0);
  f64 width = z.size();
}
