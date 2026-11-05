// Operators without a level between them need parentheses (spec 7.1): a comparison as an operand of a comparison,
// && and || mixed, and an operator without a level (&, |, ^, <<, >>, <<<, >>>) mixed with another binary operator.
// After each error follows a correct statement, because the parser reports no further error before it has read a
// `;` that it did not skip (design 4.1, row "Folgefehler des Parsers").
// stage: M4

fn f(i32 a, i32 b, i32 c, i32 d, bool p, bool q, u32 m, u32 n) {
// expect-error
  bool e1 = a < b < c;
  bool ok1 = (a < b) == (b < c);
// expect-error
  bool e2 = a == b == p;
  bool ok2 = (a == b) == p;
// expect-error
  bool e3 = a < b == c < d;
  bool ok3 = a < b;
// expect-error
  bool e4 = p && q || p;
  bool ok4 = (p && q) || p;
// expect-error
  bool e5 = p || q && p;
  bool ok5 = p || (q && p);
// expect-error
  u32 e6 = m + n << 2;
  u32 ok6 = (m + n) << 2;
// expect-error
  u32 e7 = m << n + 2;
  u32 ok7 = m << (n + 2);
// expect-error
  bool e8 = m & 0xFF == 0;
  bool ok8 = (m & 0xFF) == 0;
// expect-error
  u32 e9 = m & n | m;
  u32 ok9 = (m & n) | m;
// expect-error
  u32 e10 = m ^ n & m;
  u32 ok10 = m ^ (n & m);
// expect-error
  u32 e11 = m << 1 >> 1;
  u32 ok11 = (m << 1) >> 1;
// expect-error
  u32 e12 = m <<< 1 >>> 1;
  u32 ok12 = (m <<< 1) >>> 1;
// expect-error
  u32 e13 = m <<< 1 << 1;
  u32 ok13 = (m <<< 1) << 1;
// expect-error
  u32 e14 = m * n & m;
  u32 ok14 = (m * n) & m;
}
