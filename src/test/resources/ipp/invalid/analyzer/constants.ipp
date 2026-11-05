// Constants must not change, global constants must be known at compile time (spec 5.1).
// stage: M4
const i32 GLOBAL = 1;
// expect-error
const i32 FROM_CALL = compute();

fn i32 compute() {
  return 1;
}

fn reassignLocal() {
  const i32 MAX = 1;
// expect-error
  MAX = 2;
// expect-error
  MAX++;
// expect-error
  MAX += 1;
// expect-error
  MAX--;
}

fn reassignGlobal() {
// expect-error
  GLOBAL = 5;
}
