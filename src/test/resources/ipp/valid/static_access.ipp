// Feature: static members by their name alone inside the class and inside a subclass, through the name of the class
// and of a subclass outside, instance members through an object in a static method; constant starting values and
// starting values computed at runtime (spec 10.6)
// stage: M6

const i32 BASE = 10;

class Counter {
  static i32 created = 0;                  // constant starting value
  static i32 limit = BASE * 2 + 1;         // constant: a global constant and operators
  static i32 start = initial();            // computed at runtime
  i32 value = 0;

  Counter() {
    created++;                             // the name alone in the body of the class
  }

  static fn i32 initial() {
    return 3;
  }

  static fn Counter startingAt(i32 v) {
    Counter c = new Counter();
    c.value = v;                           // an instance field through an object
    return c;
  }
}

class Special extends Counter {
  fn i32 count() {
    return created;                        // the inherited static field by its name alone
  }
}

fn use() {
  i32 a = Counter.created;                 // initializes Counter: start is computed first
  i32 b = Special.created;                 // through a subclass that inherits it
  Counter c = Counter.startingAt(5);
  Special s = new Special();               // initializes Counter, then Special
}
