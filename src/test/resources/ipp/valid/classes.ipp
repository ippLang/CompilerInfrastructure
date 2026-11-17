// Feature: classes, fields, methods, constructors, this, a parameter that hides a field, a field of a class type
// without a starting value, a class without a constructor (spec 10.1)
// stage: M6

class Counter {
  i32 value = 0;

  Counter() {
    value = 0;
  }

  fn increment() {
    value++;
  }

  fn i32 get() {
    return value;
  }
}

class Point {
  f64 x = 0.0;
  f64 y = 0.0;

  Point() {
  }

  fn scale(f64 factor) {
    this.x = this.x * factor;      // explicit this
    y = y * factor;                // implicit this
  }
}

class Pair {
  i32 first = 0;
  i32 second = 0;

  Pair(i32 a, i32 b) {
    first = a;
    second = b;
  }

  fn i32 sum() {
    return first + second;
  }
}

class Named {
  i32 size = 0;
  Counter owner;                   // a field of a class type without a starting value: null

  Named(i32 size) {
    this.size = size;              // the parameter size hides the field size
  }
}

class Empty {                      // no constructor: Empty has one without parameters
  i32 marker = 1;
}

fn useClasses() {
  Counter c = new Counter();
  c.increment();
  c.increment();
  i32 n = c.get();

  Point p = new Point();
  p.scale(2.0);
  f64 px = p.x;

  Pair pair = new Pair(1, 2);
  i32 three = pair.sum();

  Named named = new Named(4);
  Empty e = new Empty();
}
