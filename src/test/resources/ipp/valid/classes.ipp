// Feature: classes (spec 9)
// stage: M6

class Counter {
  i32 value;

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
  i32 first;
  i32 second;

  Pair(i32 a, i32 b) {
    first = a;
    second = b;
  }

  fn i32 sum() {
    return first + second;
  }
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
}
