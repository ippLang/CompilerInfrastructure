// Feature: arrays (spec 8): owned arrays with a starting-value literal (spec 8.1), reading and writing elements and
// the length as i64 (spec 8.4), an array passed to a parameter of type T[] (spec 8.1); u8 string literals as byte
// arrays (spec 2.7, 8.1); s[i] of a str is a chr, s.length is an i64 (spec 8.5)
// stage: M12

fn arrays() {
  i32[] primes = { 2, 3, 5, 7, 11 };
  bool[] flags = { true, false, true };
  str[] names = { "Ada", "Grace", "Linus" };
  chr[] letters = { 'a', 'b' };
  f64[] values = { 1.5, 2.5 };
  i32[] single = { 42 };

  i32 first = primes[0];
  primes[1] = 13;
  i64 count = primes.length;

  for (i64 i = 0; i < primes.length; i++) {
    primes[i] = primes[i] * 2;
  }
}

fn i32 sum(i32[] numbers) {
  i32 total = 0;
  for (i64 i = 0; i < numbers.length; i++) {
    total += numbers[i];
  }
  return total;
}

fn utf8Bytes() {
  u8[] bytes = u8"äb";
  i64 size = bytes.length;          // 3 – bytes, not characters
  u8 firstByte = bytes[0];          // 0xC3
}

fn strIndex(str s) {
  chr first = s[0];
  i64 units = s.length;
}
