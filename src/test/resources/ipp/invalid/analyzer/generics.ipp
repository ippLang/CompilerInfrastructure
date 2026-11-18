// Generics (spec 19.1, 19.2, 19.3, 19.4, 4.1, 8.1, 8.6): type arguments that a type parameter does not take, bindings without
// or with wrong type arguments, static members only through a binding, type arguments of a call only derived from
// the arguments, generic methods, and uses of values whose type is a type parameter that the constraint does not
// allow.
// stage: M8

class Shape {
  fn f64 area() { return 0.0; }
}

class Circle extends Shape { }

interface Drawable {
  fn draw();
}

class Box<T> {
  static i32 count = 0;
}

class Shelf<T extends Shape> { }

class Numbers<primitive_num D> { }

class Cell<T> {
  Cell(T v) { }
}

interface Comparable<T> {
  fn i32 compareTo(T other);
}

// expect-error
class NoCompare implements Comparable<Shape> {
  fn i32 compareTo(Circle other) { return 0; }
}

fn <T> T first(T[] a) { return a[0]; }
fn <T> T id(T x) { return x; }
fn <T> T pick(T a, T b) { return a; }
fn <primitive_num D> D twice(D x) { return x + x; }
fn takesI32(i32 x) { }

// expect-error
fn <T> T make() { return make(); }

// expect-error
fn <T extends Drawable> wrongKind(T x) { }

// expect-error
fn put(Box b) { }

fn bindings(i32[] numbers, Circle circle, Shape shape) {
// expect-error
  Shelf<Drawable> a = null;
// expect-error
  Numbers<bool> b = null;
// expect-error
  Box<i32, str> c = null;
// expect-error
  Box<i32> d = new Box<str>();
// expect-error
  Box e = 5;
// expect-error
  i32 f = Box.count;
// expect-error
  i32 g = first<i32>(numbers);
// expect-error
  i64 h = id(5);
// expect-error
  Shape k = pick(circle, shape);
// expect-error
  str m = twice("a");
// expect-error
  Box<i32[3]> n = null;
// expect-error
  Cell<str> p = new Cell(5);
}

abstract class WithAbstractGeneric {
// expect-error
  abstract fn <U> U map(U x);
}

interface WithGeneric {
// expect-error
  fn <U> U map(U x);
}

class Mapper {
  fn <U> U map(U x) { return x; }
}

class Renamed extends Mapper {
// expect-error
  fn <V> V map(V x) { return x; }
}

class Overriding extends Mapper {
// expect-error
  override fn <U> U map(U x) { return x; }
}

fn <T> unconstrained(T a, T b) {
// expect-error
  bool same = a == b;
// expect-error
  T sum = a + b;
// expect-error
  T none = null;
// expect-error
  delete a;
// expect-error
  f64 area = a.area();
// expect-error
  i32 n = cast<i32>(a);
// expect-error
  takesI32(a);
}

fn <primitive_num D> numbers(D a, D b) {
// expect-error
  D rest = a % b;
// expect-error
  D minus = -a;
// expect-error
  D bits = a & b;
// expect-error
  D shifted = a << b;
// expect-error
  D zero = 0;
// expect-error
  D next = a + 1;
// expect-error
  takesI32(a);
}

fn <primitive_type C> kinds(C a, C b) {
// expect-error
  bool less = a < b;
// expect-error
  C sum = a + b;
}

fn <U> U notNumeric(U x) {
// expect-error
  return twice(x);
}

class Counter<T> {
  static i32 made = 0;
  fn i32 raw() {
// expect-error
    return Counter.made;
  }
}

fn <T implements Drawable> paint(T d) { d.draw(); }
fn <primitive_type C> bool equal(C a, C b) { return a == b; }
fn <T> i32 twin(T x, i32 y) { return 1; }
fn <T> i32 twin(i32 x, T y) { return 2; }

// expect-error
fn <T implements Shape> wrongInterface(T x) { }

fn moreArguments(Shape shape) {
// expect-error
  paint(shape);
// expect-error
  bool e = equal("a", "b");
// expect-error
  i32 t = twin(1, 2);
}

fn <T extends Shape> notAMember(T t) {
// expect-error
  t.draw();
}

fn <T implements Drawable> onlyMethods(T t) {
// expect-error
  f64 a = t.area();
// expect-error
  bool n = t == null;
}
