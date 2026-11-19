// End-to-end test: the order of the iterations of a for-each loop and the time of the copy (spec 6.6, item Order).
// The iterations take the elements from index 0 upwards, and the copy form copies each element at the beginning of
// its iteration; the body writes values[2] = 9 before the third iteration, so x is 1, 2, 9 and sum becomes 129.
// stage: M5
// expect-exit: 129

fn i64 main() {
  i64[] values = {1, 2, 3};
  i64 sum = 0;
  for (i64 x : values) {
    sum = sum * 10 + x;
    values[2] = 9;
  }
  return sum;
}
