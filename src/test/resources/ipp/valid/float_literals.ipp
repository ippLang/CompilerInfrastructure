// Feature: floating-point literals (spec 2.5): point, exponent with and without sign, suffix `f`, a point directly
// followed by `e` or `f` (`3.e5`, `3.f`), a literal that begins with the point (`.5`), rounding (the largest
// values, a value that becomes 0), and the separator `_` in groups of three digits (spec 2.4, decimal literals).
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
  f64 beginsWithPoint = .5;    // 0.5
  f32 beginsWithPointSingle = .5f;
  f64 beginsWithPointExponent = .5e3;
  f64 beginsWithPointGroup = .000_1;
  f64 plusExponent = 1e+5;     // the same as 1e5
  f32 plusExponentSingle = 2.5e+3f;
  f64 largestF64 = 1.7976931348623157e308;
  f32 largestF32 = 3.4028235e38f;
  f64 becomesZero = 1e-999;    // too small for f64: rounded to 0.0
}
