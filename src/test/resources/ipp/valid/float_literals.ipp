// Feature: floating-point literals (spec 2.5)
// stage: M4

fn floats() {
  f64 pi = 3.14159;
  f64 three = 3.;              // a point without following digits
  f64 big = 1.5e10;
  f64 small = 2e-3;
  f64 noFraction = 1e5;
  f32 single = 3.14f;
  f32 one = 1f;
  f32 exponentSingle = 1.5e3f;
}
