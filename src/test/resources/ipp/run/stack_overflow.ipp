// End-to-end test: a function that calls itself without end runs out of stack, which is a runtime error (spec 0.2,
// runtime error, case 5; F73 A): a message on the standard error output (not compared) and exit code 70. The result
// of each call is used, so that the backend cannot remove the call with -O1.
// stage: M4
// expect-exit: 70

fn i64 depth(i64 n) {
  return depth(n + 1) + 1;
}

fn i64 main() {
  return depth(0);
}
