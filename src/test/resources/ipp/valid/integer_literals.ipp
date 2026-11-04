// Feature: integer literals (spec 2.4): the four forms, hexadecimal digits in both cases, a leading 0, and the
// separator `_` (anywhere between two digits in hexadecimal, binary and octal literals; at group boundaries of
// three digits in decimal literals); `_1000` is an identifier (spec 2.2).
// stage: M4

fn integers() {
  i32 decimal = 1234;
  i32 zero = 0;
  i32 hex = 0xFF;
  i32 hexMixedCase = 0xaBcD;
  i32 binary = 0b1010;
  i32 octal = 0o17;
  i32 million = 1_000_000;
  i32 hexGrouped = 0xFF_FF;
  i32 binaryGrouped = 0b1111_0000;
  i32 leadingZero = 017;            // 17 – a leading 0 is not octal
  i64 big = 9_000_000_000;          // literal adapts to i64
  u8 maxByte = 255;
  i32 notEveryBoundary = 1000_000;  // not every group boundary needs a _
  i32 sixDigitsRight = 1_000000;    // 6 digits to the right of _
  i32 hexAnyPosition = 0xF_FFF;     // hexadecimal: _ between any two digits
  i32 binaryAnyPosition = 0b1_0_1;
  i32 octalAnyPosition = 0o7_77;
  i32 hexLowerCase = 0xff;
  i32 hexLastDigitF = 0x1f;         // 31 – here f is a hexadecimal digit, not the suffix f
  i32 _1000 = 1;                    // _1000 begins with _, so it is an identifier (spec 2.2), not a literal
}
