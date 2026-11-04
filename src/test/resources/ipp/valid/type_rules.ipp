// Feature: ranges of the integer types, casts, operands of the same type, types of
// literals, division and wrap-around (spec 3, 4.1, 4.2, 4.3)
// stage: M4

fn smallestAndLargestValues() {
  i8 a = -128;
  i8 b = 127;
  i16 c = -32_768;
  i16 d = 32_767;
  i32 e = -2_147_483_648;
  i32 f = 2_147_483_647;
  i64 g = -9_223_372_036_854_775_808;
  i64 h = 9_223_372_036_854_775_807;
  u8 k = 0;
  u8 m = 255;
  u16 n = 65_535;
  u32 p = 4_294_967_295;
  u64 q = 18_446_744_073_709_551_615;
}

fn casts(i32 small, i64 big, u32 natural, f32 single, f64 double) {
  i64 widened = cast<i64>(small);
  f64 asFloat = cast<f64>(small);
  f32 asSingle = cast<f32>(double);
  i32 fromFloat = cast<i32>(double);
  u64 fromSigned = cast<u64>(big);
  i64 mixed = cast<i64>(small) + cast<i64>(natural);   // the same type after the casts
  i64 sum = big + cast<i64>(small);
}

fn parenthesesAreNoCast(i32 a, i32 b) {
  i32 difference = (a) - b;            // ( and ) enclose an expression: a subtraction
  i32 product = (a) * (b);
}

fn i64 widen(i32 x) {
  return cast<i64>(x);
}

fn takesU8(u8 value) {
}

fn i64 returnsLiteral() {
  return 0;                            // 0 gets the return type i64
}

fn literalsGetTheTypeOfTheirPlace(i64 big, u16 mid) {
  u8 small = 200;                      // 200 gets the type u8
  i64 large = 5_000_000_000;
  i64 next = big + 1;                  // 1 gets the type i64 from the other operand
  i64 before = 1 + big;
  bool isZero = big == 0;
  bool isLarge = mid > 60_000;         // 60000 gets the type u16
  i8 negative = -128;                  // - and 128 count as one literal
  i8 spaced = - 128;                   // whitespace between - and the literal changes nothing
  i64 decreased = big + -1;            // -1 counts as one literal and gets the type i64
  takesU8(255);                        // the argument 255 gets the type u8
  u8 counter = 0;
  counter += 1;                        // 1 gets the type u8
  counter = 7;
}

fn arithmetic(i32 a, i32 b, f64 x, f64 y, f32 s, u32 n) {
  i32 quotient = a / b;
  i32 remainder = a % b;
  u32 unsignedRemainder = n % 3;
  f64 floatQuotient = x / y;
  f64 infinity = 1.0 / 0.0;            // a division by zero on f64 is no error
  f32 singleQuotient = s / 2.0f;
  i32 negated = -a;
  f64 negatedFloat = -x;
}

fn wrapAround() {
  u8 v = 255;
  v++;                                 // v wraps around to 0
  i8 w = 127;
  w = w + 1;                           // w wraps around to -128
  i16 m = -32_768;
  i16 n = -m;                          // unary - wraps around: n is -32768
  u32 z = 0;
  z--;                                 // z wraps around to 4294967295
}

fn conditions(i32 a, bool flag) {
  if (a > 0 && flag) {
  }
  while (!flag) {
    flag = true;
  }
  for (i32 i = 0; i < a; i++) {
  }
  bool either = flag || a == 0;
}
