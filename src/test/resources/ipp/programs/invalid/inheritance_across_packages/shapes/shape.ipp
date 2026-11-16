// Module shapes.shape – package shapes
// stage: M7
export class Shape {
  protected f64 area = 0.0;
  f64 cache = 0.0;

  Shape() {
    area = 0.0;
    cache = 0.0;
  }
}

protected class Outline {
  f64 width = 0.0;
}
