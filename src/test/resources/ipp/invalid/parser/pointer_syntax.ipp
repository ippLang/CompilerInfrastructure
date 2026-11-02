// @ and & are prefix operators only, never between two values.
// stage: M6
fn f() {
  i32 x = 1;
// expect-error
  i32 y = x @ 2;
// expect-error
  i32 z = x & 2;
}

class Counter {
  i32 value = 0;
}

fn arrowWithoutMemberName() {
  Counter c = new Counter();
  @Counter p = &c;
// expect-error
  i32 v = p->;
}
