// End-to-end test: the for-each loop (spec 6.6). The copy form does not change the elements; the & form doubles
// them (values becomes {2, 4, 6}); the last loop adds the elements, so sum becomes 12. The result does not depend on
// the order of the iterations, which is not fixed yet (spec 6.6, item Order).
// stage: M5
// expect-exit: 12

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
    sum = sum + x;
  }
  return sum;
}
