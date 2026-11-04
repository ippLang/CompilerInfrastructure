// Malformed number literals (spec 2.4, 2.5): `_` only directly between two digits (all integer literals), groups
// of three digits in decimal literals (before the point, after the point and in the exponent), literals without
// digits, a letter, digit or `.` directly after a number literal, and upper case prefixes, `E` and `F`.
// stage: M4
fn f() {
// expect-error
  i32 trailingSeparator = 100_;
// expect-error
  i32 separatorAfterPrefix = 0x_FF;
// expect-error
  i32 emptyHex = 0x;
// expect-error
  i32 emptyBinary = 0b;
// expect-error
  i32 binaryDigitTooBig = 0b2;
// expect-error
  i32 octalDigitTooBig = 0o8;
// expect-error
  f64 emptyExponent = 1e;
// expect-error
  i32 doubleSeparator = 1__000;
// expect-error
  i32 hexTrailingSeparator = 0xFF_;
// expect-error
  i32 hexDoubleSeparator = 0xF__F;
// expect-error
  i32 groupOfOne = 10_0;
// expect-error
  i32 groupOfFour = 1_0000;
// expect-error
  f64 separatorAfterPoint = 0._1;
// expect-error
  f64 pointThenSeparator = 3._;
// expect-error
  f64 separatorBeforePoint = 1_000_.5;
// expect-error
  f64 fractionGroupOfTwo = 0.00_01;
// expect-error
  f64 fractionGroupOfFour = 0.0000_1;
// expect-error
  f64 exponentGroupOfTwo = 1e1_00;
// expect-error
  f64 separatorBeforeE = 1_e5;
// expect-error
  f32 separatorBeforeSuffix = 1_000_f;
// expect-error
  i32 letterAfterInteger = 2fast;
// expect-error
  f64 letterAfterPoint = 3.x;
// expect-error
  i32 digitOutsideBinary = 0b12;
// expect-error
  i32 digitOutsideOctal = 0o78;
// expect-error
  i32 letterAfterHex = 0xFFg;
// expect-error
  f64 secondPoint = 1.5.3;
// expect-error
  f32 letterAfterSuffix = 1fx;
// expect-error
  f32 suffixAfterBinary = 0b1f;
// expect-error
  i32 upperHexPrefix = 0XFF;
// expect-error
  i32 upperBinaryPrefix = 0B1;
// expect-error
  i32 upperOctalPrefix = 0O7;
// expect-error
  f64 upperExponent = 1E5;
// expect-error
  f32 upperSuffix = 1F;
// expect-error
  f64 exponentSignWithoutDigits = 1e+;
  i32 fine = 1_000;
  f64 alsoFine = 1_000.000_1;
}
