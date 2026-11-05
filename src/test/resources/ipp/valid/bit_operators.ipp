// Feature: the bit operators &, |, ^ and ~ on integer types (spec 7.4); the shift and rotation operators <<, >>, <<<
// and >>> and their compound assignments (spec 6, 7.5): the width may have any integer type, the result has the type
// of the left operand, and widths that are negative or not smaller than the number of bits are allowed (they are
// never masked); a literal as the width has the type i32 (spec 4.2)
// stage: M4

fn bits(u8 a, u8 b, i8 g, i32 x, i32 y) {
  u8 c = a & b;
  u8 d = a | b;
  u8 e = a ^ b;
  u8 f = ~a;
  i8 h = ~g;                       // a signed type: the bit pattern is the two's complement
  i32 k = x & 0xFF;                // the literal gets the type i32 of x
  i32 m = (x | y) ^ x;
  i64 n = cast<i64>(x) & cast<i64>(y);
}

fn shifts(u8 a, i8 d, i64 w, u64 big, i16 s, u32 t) {
  u8 b = a << 3;
  u8 c = a << 9;                   // the width 9 is not smaller than 8: the result is 0
  i8 e = d >> 1;
  i8 f = d >> 9;                   // every bit is the sign bit
  u8 g = b << w;                   // the width has the type i64, the result the type u8 of b
  u8 h = a >> big;
  i16 k = s << a;
  i64 v = w << d;
  u8 m = a <<< 1;
  u8 n = a <<< 9;                  // the same as a <<< 1
  u8 p = a >>> -1;                 // a negative width
  u8 q = a << -2;                  // the same as a >> 2
  i8 r = d <<< 1;                  // a rotation on a signed type
  u32 u = t >>> w;
}

fn compound(u32 t, i64 w, u8 a) {
  u32 x = t;
  x &= t;
  x |= t;
  x ^= t;
  x <<= 1;
  x >>= 1;
  x <<<= w;
  x >>>= a;
  x <<= w;
  x >>= a;
}
