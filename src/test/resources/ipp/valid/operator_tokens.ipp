// Feature: the operator tokens `|`, `^`, `~`, `<<`, `<<<` and the assignment tokens `&=`, `|=`, `^=`, `<<=`,
// `<<<=` (spec 2.9); `>>`, `>>=`, `>>>` and `>>>=` consist of several tokens `>` and `>=` (spec 2.9, clarification)
// stage: M4

fn u32 bits(u32 a, u32 b) {
  u32 c = a | b;
  c = a ^ b;
  c = ~a;
  c = a << 3;
  c = a <<< 3;
  c = a >> 2;
  c = a >>> 2;
  c &= b;
  c |= b;
  c ^= b;
  c <<= 1;
  c <<<= 1;
  c >>= 1;
  c >>>= 1;
  return c;
}
