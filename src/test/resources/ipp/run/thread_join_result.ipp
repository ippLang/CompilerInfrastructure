// End-to-end test: a thread writes its result to the variable of the caller through a reference parameter; after
// join() the caller reads it (spec 14.1, Results; spec 13.1). The variable has no starting value and is read only
// after join(), so the test does not depend on F135 or F93. This file has no import of Thread yet; the import is added
// in stage M5 (work plan, task M0.11).
// stage: M11
// expect-exit: 10

fn twice(&i32 result, i32 n) {
  result = n * 2;
}

fn i64 main() {
  i32 result;
  Thread t = new Thread(&twice, ref result, 5);
  t.join();
  return cast<i64>(result);
}
