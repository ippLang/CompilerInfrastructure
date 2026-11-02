// Module shapes.shape – package shapes
// stage: M7
export abstract class Shape {
  protected f64 area;                // package shapes + every subclass, also in other packages
  f64 cache;                         // only this module
  export str name;                   // everywhere

  Shape(str n) {
    name = n;
  }

  export abstract fn f64 computeArea();

  protected fn refresh() {
    area = computeArea();
  }
}

// can only be extended inside the package shapes
protected class Outline {
  f64 width;
}
