// Visibility and arguments in a with block (spec 10).
// stage: M6
class N {
  i32 size = 0;

  fn k() { print("n"); }
}

class M {
  N n;
  i32 counter = 0;

  fn i32 getStart(i32 offset) { return offset * 2; }

  fn fieldNotPassed() {
    with n {
// expect-error
      counter = 1;
    }
  }

  fn localNotPassed() {
    i32 x = 1;
    with n {
// expect-error
      x = 2;
    }
  }

  fn methodNotPassed() {
    with n {
// expect-error
      i32 s = getStart(1);
    }
  }

  fn assignToReturnValue() {
    with n(getStart(5) as start) {
// expect-error
      start = 3;
    }
  }

  fn thisIsTheContextObject() {
    with n {
// expect-error
      this.counter = 1;
    }
  }

  fn passUnknownName() {
// expect-error
    with n(doesNotExist) { }
  }
}
