// Visibility and arguments in a with block (spec 11, 11.1, 11.2): names of the surrounding code are visible only when
// passed, a returned value is not a variable, this is the context object, the context object has a class type.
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

  fn changeReturnValue() {
    with n(getStart(5) as start) {
// expect-error
      start++;
// expect-error
      start += 1;
    }
  }

  fn contextObjectWithoutClassType() {
    i32 v = 5;
// expect-error
    with v { }
  }
}
