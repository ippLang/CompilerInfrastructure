// There is no operator + for str (spec 8.5, 4.3).
// stage: M5

fn join(str a, str b) {
// expect-error
  str c = a + b;
}
