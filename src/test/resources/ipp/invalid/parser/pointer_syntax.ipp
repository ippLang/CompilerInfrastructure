// @ is a prefix operator only, never between two values; & between two values is the bitwise and (spec 9.1,
// 7.4), so only the @ is an error here.
// stage: M6
fn f() {
  i32 x = 1;
// expect-error
  i32 y = x @ 2;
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
