// Rules for static members (spec 10.y).
// stage: M6
class Counter {
  static i32 created = 0;
  i32 value = 0;

  static fn i32 usesThis() {
// expect-error
    return this.value;
  }

  static fn i32 usesInstanceField() {
// expect-error
    return value;
  }

  static fn callsInstanceMethod() {
// expect-error
    increment();
  }

  fn increment() {
    value++;
  }
}

abstract class Base {
  static fn hello() { }
// expect-error
  abstract static fn nope();
}

class Derived extends Base {
// expect-error
  override static fn hello() { }
}

fn staticThroughObject() {
  Counter c = new Counter();
// expect-error
  i32 n = c.created;
}

fn instanceThroughClass() {
// expect-error
  i32 v = Counter.value;
}
