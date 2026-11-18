// Feature: reference parameters, lambdas and function pointers (spec 13.1, 13.2, 13.3; F6 A, F8 part a A, F9 A)
// stage: M9

fn swap(&i32 a, &i32 b) {                // a reference parameter stands for the variable of the caller, no copy
  i32 tmp = a;
  a = b;
  b = tmp;
}

fn i32 square(i32 x) {
  return x * x;
}

fn i32 applyTwice(@fn i32 (i32) f, i32 value) {
  return f(f(value));
}

fn useFunctions() {
  i32 x = 1;
  i32 y = 2;
  swap(ref x, ref y);                    // x is now 2, y is 1 – ref before each argument

  @fn i32 (i32) f = &square;             // address of a named function
  @fn i32 (i32) g = lambda i32 (i32 v) { return v + 1; };   // a lambda: a function without a name
  i32 a = f(3);                          // 9
  i32 b = g(3);                          // 4
  f = g;                                 // both have the same type
  i32 c = applyTwice(&square, 2);        // 16
  i32 d = applyTwice(lambda i32 (i32 v) { return v * 10; }, 2);   // 200

  @fn (&i8, i8) add = lambda (&i8 total, i8 step) { total += step; };
  i8 sum = 0;
  add(ref sum, 5);                       // ref also through a function pointer; sum is now 5

  @fn i32 (i32) nothing = null;
  if (nothing != null) {
    i32 e = nothing(1);
  }
}

fn inc(&i32 v) {
  v++;
}

fn @fn i32 (i32) pick() {
  return &square;
}

class Holder {
  i32 count = 0;
  static i32 shared = 0;
  @fn i32 (i32) cb = &square;            // a field of a function pointer type
}

class Shape {
  fn f64 area() { return 0.0; }
  static fn i32 sides() { return 0; }
}

class Square extends Shape {
  f64 side = 2.0;
  override fn f64 area() { return side * side; }
}

class Limits {
  static i32 max = 10;

  static fn i32 clamp(i32 v) {
    @fn i32 (i32) c = lambda i32 (i32 x) { return x > max ? max : x; };   // max by its name alone (F127 A)
    return c(v);
  }
}

fn moreForms(Holder h, i32[] values) {
  inc(ref h.count);                      // a field after ref, without parentheses
  inc(ref Holder.shared);                // a static field through the name of its class
  inc(ref values[0]);                    // an array element after ref

  i32 e = pick()(3);                     // a call of the result of a call: 9
  i32 k = h.cb(3);                       // a call through a field of a function pointer type: 9

  @fn f64 (Shape) areaOf = &(Shape.area);   // a pointer to an instance method: the object is the first parameter
  @fn i32 () sidesOf = &(Shape.sides);      // a pointer to a static method: no parameter for an object
  Shape s = new Square();
  f64 measured = areaOf(s);              // 4.0: the method of the class of the object, Square
  i32 m = Limits.clamp(42);              // 10
}
