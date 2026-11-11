// Rules for static members (spec 10.6): no this and no instance member without an object in a static method, not
// abstract, not overridden, reached only through the name of the class.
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

class Base2 {
  static fn hello() { }
}

class Derived2 extends Base2 {
// expect-error
  static fn hello() { }                  // a static method cannot be overridden, also without override
}

class WithSuper extends Base2 {
  static fn call() {
// expect-error
    super.hello();                       // a static method has no super
  }
}
