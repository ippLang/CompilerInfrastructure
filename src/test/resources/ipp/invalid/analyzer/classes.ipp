// Class rules (spec 9).
// stage: M6
class Counter {
  i32 value;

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
