// Module shapes.ring – same package as shapes.shape
// stage: M7
import shapes.shape;

export class Ring extends shape.Outline {   // protected class: allowed in the same package
  Ring() {
    width = 1.0;
  }
}
