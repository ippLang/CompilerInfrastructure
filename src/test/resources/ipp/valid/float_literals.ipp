// Feature: floating-point literals (spec 2.5): point, exponent, suffix `f`, a point directly followed by `e` or `f`
// (`3.e5`, `3.f`), and the separator `_` in groups of three digits (spec 2.4, decimal literals).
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
  f32 pointThenSuffix = 3.f;   // the f32 literal 3.0
  f64 pointThenExponent = 3.e5; // the same as 3.0e5
  f64 grouped = 1_000.5;
  f64 fractionGroup = 0.000_1; // 3 digits to the left of _, up to the point
  f64 bothParts = 1_000.000_1;
  f64 fractionSixDigits = 0.000000_1;
  f32 groupedSuffix = 1_000f;  // the suffix f is not a digit
  f64 exponentGroup = 1e0_100; // exponent: 3 digits to the right of _
  f64 negativeExponentGroup = 2e-0_010;
}
