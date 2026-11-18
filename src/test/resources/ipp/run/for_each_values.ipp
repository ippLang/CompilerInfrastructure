// End-to-end test: the for-each loop (spec 6.6). The copy form does not change the elements; the & form doubles
// them (values becomes {2, 4, 6}); the last loop takes the elements in the order of their positions, so sum becomes
// 2, 24, 246.
// stage: M5
// expect-exit: 246

fn i64 main() {
  i64[] values = {1, 2, 3};
  i64 sum = 0;
  for (i64 x : values) {
    x = 10;
  }
  for (&i64 x : values) {
    x = x * 2;
  }
  for (i64 x : values) {
    sum = sum * 10 + x;
  }
  return sum;
}
