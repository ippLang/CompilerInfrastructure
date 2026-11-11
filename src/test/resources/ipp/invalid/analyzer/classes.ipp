// Class rules (spec 10.1): this only where an object exists, unknown classes and members, constructor arguments,
// field types, two fields with the same name, a field and a method with the same name (also inherited, F8 part b),
// new on an interface, and spec 5.2 in a method (missing return, type of the returned value).
// stage: M6
class Counter {
  i32 value = 0;

  Counter() {
    value = 0;
  }

  fn increment() {
    value++;
  }
}

fn thisOutsideClass() {
// expect-error
  this.value = 1;
}

fn unknownClass() {
// expect-error
  Unknown u = new Unknown();
}

fn unknownMembers() {
  Counter c = new Counter();
// expect-error
  c.missing = 1;
// expect-error
  c.nothing();
}

fn wrongConstructorArguments() {
// expect-error
  Counter c = new Counter(5);
}

fn wrongFieldType() {
  Counter c = new Counter();
// expect-error
  c.value = "five";
}

class TwoFields {
  i32 size = 0;
// expect-error
  f64 size = 0.0;
}

class FieldAndMethod {
  i32 count = 0;
// expect-error
  fn count() { }
}

class Base {
  i32 total = 0;
}

class Derived extends Base {
// expect-error
  fn total() { }                   // the inherited field total is visible here
}

class StaticWithThis {
// expect-error
  static StaticWithThis self = this;
}

interface Shape {
  fn f64 area();
}

fn newInterface() {
// expect-error
  Shape s = new Shape();
}

class Returns {
// expect-error
  fn i32 missing(bool c) {         // a method with a return type follows spec 5.2
    if (c) {
      return 1;
    }
  }

  fn i32 wrongType() {
// expect-error
    return "x";
  }
}
