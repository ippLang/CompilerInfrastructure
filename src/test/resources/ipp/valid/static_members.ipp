// Feature: static fields and methods, reached through the name of the class; a static constant (spec 10.6, 10.8)
// stage: M7

class Counter {
  static i32 created = 0;               // one value for the whole class, not one per object
  i32 value = 0;

  Counter() {
    value = 0;
    created++;                          // static field, used inside the class
  }

  static fn i32 howMany() {             // no object needed – and no "this" inside
    return created;
  }

  static fn Counter startingAt(i32 v) {
    Counter c = new Counter();
    c.value = v;
    return c;
  }
}

class Limits {
  export static const i32 MAX = 100;    // static constant
}

fn useStatics() {
  Counter a = new Counter();
  Counter b = Counter.startingAt(5);
  i32 n = Counter.howMany();            // 2 – reached through the class name
  Counter.created = 0;
  i32 m = Limits.MAX;
}
