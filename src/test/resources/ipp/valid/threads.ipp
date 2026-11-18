// Feature: starting threads (spec 14.1): new Thread(…) takes a function pointer and the arguments for its parameters,
// with ref for a reference parameter; join() waits until the thread has ended, and the result comes back through the
// reference parameter. The type arguments come from the arguments (spec 19.2, F14 A and D). This file has no import of
// Thread yet; the import is added in stage M5 (work plan, task M0.11). The variables for the results have no starting
// value and are read only after join() (spec 14.4 leaves open what orders other reads and writes, F135).
// stage: M11

fn twice(&i32 result, i32 n) {
  result = n * 2;
}

fn i32 compute() {
  i32 result;
  Thread t = new Thread(&twice, ref result, 5);
  t.join();
  return result;                         // 10
}

fn i32 withLambda() {
  i32 total;
  Thread u = new Thread(lambda (&i32 counter, i32 step) { counter = step; }, ref total, 5);
  u.join();
  return total;                          // 5
}
