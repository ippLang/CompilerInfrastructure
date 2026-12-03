// Module shapes.ring – same package as shapes.shape (spec 12.1, 12.2, 12.3, 10.3)
// stage: M7
import "shapes/shape.ipp";

export class Ring extends shape.Outline {   // protected class: allowed in the same package
  Ring() {
    width = 1.0;
  }
}
