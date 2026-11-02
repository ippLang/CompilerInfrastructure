// Visibility of classes and members across packages.
// stage: M7
import shapes.shape;

// expect-error
class Frame extends shape.Outline { }        // protected class from another package

class Square extends shape.Shape {
  fn f64 readCache() {
// expect-error
    return cache;                            // no modifier: only the module shapes.shape
  }
}

fn notASubclass() {
  shape.Shape s = new shape.Shape();
// expect-error
  f64 a = s.area;                            // protected: neither same package nor a subclass
}

fn i64 main() {
  return 0;
}
