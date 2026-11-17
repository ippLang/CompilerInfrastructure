// Generic classes, interfaces, functions and methods (spec 19.1, 19.2, 19.3, 19.4, 4.1 exception 5, 8.6, 10.3):
// constraints, bindings, static fields per binding, type arguments derived from arguments, generic methods and
// what a body may do with values whose type is a type parameter.
// stage: M8

abstract class Shape {
  abstract fn f64 area();
}

interface Drawable {
  fn draw();
}

interface Sized {
  fn f64 size();
}

class Circle extends Shape implements Drawable, Sized {
  override fn f64 area() { return 3.0; }
  override fn draw() { }
  override fn f64 size() { return 1.0; }
}

interface Comparable<T> {
  fn i32 compareTo(T other);
}

class Money implements Comparable<Money> {
  i64 cents = 0;
  override fn i32 compareTo(Money other) {
    return cast<i32>(cents - other.cents);
  }
}

class Box<T> {
  static i32 count = 0;
  Box() { count++; }
  fn T keep(T x) { return x; }
  static fn Box<T> make() { return new Box<T>(); }
}

class Cell<T> {
  Cell(T v) { }
}

class Labeled<T> implements Drawable {
  fn T keep(T x) { return x; }
  override fn draw() { }           // a method of a generic class may implement a method of an interface
}

abstract class Source<T> {
  abstract fn T next();            // a method of a generic class may be abstract
}

class Shelf<T extends Shape> {
  T item = null;
  Shelf(T start) { item = start; }
  fn f64 area() { return item.area(); }
  fn bool same(T other) { return item == other; }
  fn clear() { delete item; }
}

class Mapper {
  fn <U> U map(U x) { return x; }
}

class Special extends Mapper {
  fn i32 map(i32 x) { return x + 1; }
}

fn <T> T first(T[] a) { return a[0]; }
fn <T> T id(T x) { return x; }
fn <T> T pick(T a, T b) { return a; }
fn <T extends Shape implements (Drawable, Sized)> f64 show(T s) { s.draw(); return s.area() + s.size(); }
fn <T implements Drawable> paint(T d) { d.draw(); }
fn <T implements (Drawable)> paintAgain(T d) { d.draw(); }
fn <T extends Shape> f64 measure(T s) { return s.area(); }
fn <T implements Drawable, J> pair(T d, J other) { d.draw(); }   // J is a second type parameter without a constraint

class Call<R, A...> { }

fn <primitive_num D> D twice(D x) { return x + x; }

fn <primitive_num D> D sum(D[] values) {
  D total = cast<D>(0);
  for (i64 i = 0; i < values.length; i++) {
    total += values[i];
  }
  return total;
}

fn <primitive_num D> bool ordered(D a, D b) { return a < b && a != b; }
fn <primitive_num D> f64 widen(D a) { return cast<f64>(a); }
fn <primitive_type C> bool equal(C a, C b) { return a == b; }
fn <primitive_num D> bool sameNumber(D a, D b) { return equal(a, b); }   // primitive_num D is taken by primitive_type C

fn <T> T keep(T x) {
  T y = x;
  return id(y);
}

fn describe(Shape s) { }
fn describe(Circle c) { }

fn <T extends Shape> label(T t) {
  describe(t);                     // describe(Shape s) in every binding (spec 19.4, calls in the body)
}

fn <T extends Shape> bool none(T t) { return t == null; }

fn use(i32[] numbers, f64[] reals, Circle circle, Circle other, Money money, i32 v) {
  i32 a = first(numbers);          // T = i32
  i32 b = id(5);                   // T = i32: the literal has the type i32
  Circle c = pick(circle, other);  // T = Circle
  f64 d = twice(1.5);              // D = f64
  f64 e = sum(reals);
  bool f = equal('a', 'b');        // C = chr
  bool g = equal(true, false);     // C = bool
  bool h = sameNumber(1, 2);
  f64 k = show(circle);
  paint(circle);
  paintAgain(circle);
  f64 m = measure(circle);
  pair(circle, 5);
  Call<i32, @i32, f64> call = null;   // R = i32, the list of A is @i32, f64
  label(circle);
  i32 n = money.compareTo(money);

  Box<i32> box = new Box<i32>();
  Box text = new Box<str>();       // text has the type Box<str>
  i32 o = Box<i32>.count;          // the static field of Box<i32>
  i32 p = Box<str>.count;          // the static field of Box<str>, another field
  Box<i32> q = Box<i32>.make();
  i32 r = box.keep(v);
  Cell<i32> cell = new Cell(5);    // T = i32, derived from the argument of the constructor

  Shelf<Circle> shelf = new Shelf<Circle>(circle);
  f64 s = shelf.area();
  bool t = shelf.same(other);
  shelf.clear();
  bool u = none(circle);

  Special special = new Special();
  i32 w = special.map(v);          // the overload map(i32 x) of Special
  str x = special.map("a");        // the inherited generic map with U = str
}
