// Feature: overloading with classes (spec 5.4): step 4 selects the function with the exact class; overloaded
// methods, also together with inherited methods; an overriding method is not a second method with the same
// parameter types; overloaded constructors
// stage: M6

class Shape { }
class Circle extends Shape { }

fn i32 draw(Shape s) { return 1; }
fn i32 draw(Circle c) { return 2; }

class Printer {
  i32 last = 0;

  Printer() { }

  Printer(i32 start) {
    last = start;
  }

  fn put(i32 x) {
    last = x;
  }

  fn put(i32 x, i32 y) {
    last = x + y;
  }
}

class LongPrinter extends Printer {
  fn put(i64 x) {                  // an overload of the inherited put
    last = 0;
  }

  override fn put(i32 x) {         // overrides the inherited put(i32 x)
    last = x * 2;
  }
}

fn calls(Circle circle, Shape shape, i32 a, i64 b) {
  i32 r1 = draw(circle);           // draw(Circle c), step 4: no upcast needed
  i32 r2 = draw(shape);            // draw(Shape s), the only candidate
  Printer p = new Printer();
  Printer q = new Printer(a);
  p.put(a);
  p.put(a, a);
  LongPrinter l = new LongPrinter();
  l.put(a);                        // put(i32 x), the only candidate: a does not fit i64
  l.put(b);                        // put(i64 x), the only candidate
}
