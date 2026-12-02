// Module shapes.shape – package shapes
// stage: M7
export abstract class Shape {
  protected f64 area = 0.0;          // package shapes + every subclass, also in other packages
  f64 cache = 0.0;                   // only this module
  export str name;                   // everywhere

  protected Shape(str n) {           // package shapes + the body of every subclass, also in other packages
    name = n;
  }

  export abstract fn f64 computeArea();

  protected fn refresh() {
    area = computeArea();
  }
}

// can only be extended inside the package shapes
protected class Outline {
  protected f64 width = 0.0;
}
