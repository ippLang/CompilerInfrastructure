// Feature: owned arrays (spec 8, 8.1): declared with T[N] or with a starting-value literal, filled up with zero
// values, as local variables and global constants (spec 5.1), the types T[] and T[N] (spec 3); the value of an owned
// array is an object reference of type T[] (spec 8.1); patterns as starting values (spec 8.3); index of any integer
// type, writing elements and the length as i64 (spec 8.4)
// stage: M5

const i32 SIZE = 4;
const i32 LAST = 3;
const i32[] PRIMES = {2, 3, 5, 7};
const u8[] GREETING = u8"hi";
const bool[] FLAGS = {true, false};
const str EMPTY = null;
const @i32 NO_INT = null;
const str[] NULL_STRS = {null, "ok"};

fn i64 sum(i32[] values) {
  i64 total = 0;
  for (i64 i = 0; i < values.length; i++) {
    total += cast<i64>(values[i]);
  }
  return total;
}

fn i32[] keep(i32[] values) {
  return values;
}

fn owned(u8 small, i16 medium) {
  i32[] s = {1, 2, 3};
  u8[] t = u8"äb";
  u8[256] buffer;
  i32[5] padded = {1, 2};
  i32[SIZE] sized;
  f64[2] reals;
  bool[3] flags;
  str[2] names = {"Ada"};
  i32[3] exact = {7, 8, 9};
  i64 n = s.length;
  i64 bytes = t.length;
  s[0] = 10;
  s[1] += 1;
  s[2]++;
  s[small] = 4;
  s[medium] = 5;
  buffer[255] = 1;
  i32[] r = s;
  r[0] = 20;
  i64 total = sum(s);
  i32[] same = keep(padded);
  i32 first = PRIMES[0];
  i64 count = PRIMES.length;
  u8 h = GREETING[0];
}

fn patterns() {
  i32[40] up = {$0 - $39 = $};
  i32[40] down = {$0 - $39 = 39 - $};
  i32[10] firstOne = {$0 = 1, $1 - $9 = 0};
  i32[10] some = {$2 - $4 = 7};
  f64[4] halves = {$0 - $3 = $ * 0.5};
  i64[SIZE] doubled = {$0 - $LAST = $ * 2};
  bool[4] marks = {$1 = true};
}
