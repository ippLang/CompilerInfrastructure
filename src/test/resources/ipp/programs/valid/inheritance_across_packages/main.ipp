// Module main – another package than shapes (spec 12.1, 12.2, 12.3, 10.3)
// stage: M7
import "shapes/shape.ipp";

class Square extends shape.Shape {           // exported class: allowed everywhere
  f64 side = 0.0;

  Square(f64 s) {
    super("square");
    side = s;
    refresh();                               // protected method of the superclass
  }

  export override fn f64 computeArea() {
    return side * side;
  }

  fn f64 doubled() {
    return area * 2.0;                       // protected field: visible in the subclass
  }
}

fn i64 main() {
  shape.Shape s = new Square(2.0);
  str n = s.name;                            // export field
  f64 a = s.computeArea();
  return 0;
}
