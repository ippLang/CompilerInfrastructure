// Feature: levels and grouping of operators (spec 7.1): levels 1 to 6, comparisons and && / || with parentheses,
// operators without a level (&, |, ^, <<, >>, <<<, >>>) repeated or in parentheses, prefix operators before them,
// and the conditional operator: lowest level, grouping from right to left (spec 7.1, 4.4)
// stage: M4

fn i32 levels(i32 a, i32 b, i32 c, i32 d) {
  i32 r1 = a + b * c;              // a + (b * c)
  i32 r2 = -a * b;                 // (-a) * b
  i32 r3 = a - b - c;              // (a - b) - c
  i32 r4 = a * b / c % d;          // ((a * b) / c) % d
  i32 r5 = (a + b) * c;
  return r1 + r2 + r3 + r4 + r5;
}

fn comparisonsAndLogic(i32 a, i32 b, i32 c, bool p, bool q) {
  bool r1 = a < b + 1;             // a < (b + 1)
  bool r2 = a < b && b < c;        // (a < b) && (b < c)
  bool r3 = (a < b) == (b < c);    // two comparisons need parentheses
  bool r4 = p && q && p;           // (p && q) && p
  bool r5 = p || q || p;           // (p || q) || p
  bool r6 = (p && q) || p;
  bool r7 = p && (q || p);
  bool r8 = !p && q;               // (!p) && q
  bool r9 = !!p;                   // !(!p)
}

fn u32 withoutLevel(u32 m, u32 n, i32 x) {
  u32 r1 = m & n & m;              // (m & n) & m
  u32 r2 = m | n | m;
  u32 r3 = m ^ n ^ m;
  u32 r4 = m << 2 << 1;            // (m << 2) << 1
  u32 r5 = m >> 1 >> 1;
  u32 r6 = m <<< 1 <<< 2;
  u32 r7 = m >>> 1 >>> 2;
  u32 r8 = ~m & n;                 // (~m) & n
  u32 r9 = (m & n) | m;
  u32 r10 = (m + n) << 2;
  bool r11 = (m & 0xFF) == 0;
  i32 r12 = -x << 2;               // (-x) << 2
  u32 r13 = cast<u32>(x) & m;      // the cast (level 1) binds more strongly than &
  return r1 + r2 + r3 + r4 + r5 + r6 + r7 + r8 + r9 + r10 + r13;
}

fn i32 conditional(i32 x, i32 y, i32 a, i32 b, i32 c, bool p, bool q) {
  i32 r1 = x > 0 && y > 0 ? a : b; // (x > 0 && y > 0) ? a : b
  i32 r2 = p ? a : q ? b : c;      // p ? a : (q ? b : c)
  i32 r3 = p ? q ? a : b : c;      // p ? (q ? a : b) : c
  i32 r4 = (p ? q : p) ? a : b;    // as a condition, a conditional operator needs parentheses
  i32 r5 = p ? a + b : c * 2;      // branches with operators of the levels 3 and 4
  return p ? r1 : r2 + r3 + r4 + r5;
}
