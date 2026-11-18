// Rules for reference parameters, lambdas and function pointers (spec 13.1, 13.2, 13.3; F6 A, F8 part a A, F9 A).
// stage: M9
fn i32 square(i32 x) { return x * x; }
fn inc(&i32 v) { v++; }

fn f() {
  i32 local = 1;
// expect-error
  @fn i32 (i32) a = square;                       // a named function needs & for its address
// expect-error
  @fn i32 (i64) b = &square;                      // wrong parameter type
// expect-error
  @fn (i32) c = &square;                          // wrong return type
// expect-error
  @fn (&i32) d = &square;                         // reference parameter and copy are different types
// expect-error
  @fn i32 (i32) e = lambda i32 (i32 v) { return v + local; };   // a lambda sees no local variables
  @fn i32 (i32) g = &square;
// expect-error
  i32 r = g(1, 2);                                // wrong number of arguments
// expect-error
  @fn i32 (i32) h = g + 1;                        // no arithmetic on function pointers
// expect-error
  inc(ref 5);                                     // a literal after ref
// expect-error
  inc(ref square(1));                             // a call after ref
  i64 wide = 1;
// expect-error
  inc(ref wide);                                  // the argument needs exactly the type i32
// expect-error
  @fn i32 (i32) k = lambda i32 (i32 v) { };       // a lambda with a return type needs a return
// expect-error
  inc(local);                                     // an argument for a reference parameter needs ref
// expect-error
  i32 s = square(ref local);                      // ref for a parameter that is not a reference parameter
  @fn (&i32) p = &inc;
// expect-error
  p(local);                                       // ref also in a call through a function pointer
}

fn outer(i32 param) {
// expect-error
  @fn i32 () q = lambda i32 () { return param; };   // a lambda sees no parameters of the code around it
}

class Shape {
  fn f64 area() { return 0.0; }
}

fn pointers(Shape s) {
// expect-error
  @fn f64 () bound = &(s.area);                   // no pointer bound to an object
  @fn f64 (Shape) area = &(Shape.area);
// expect-error
  f64 v = (@area)(s);                             // @ needs a pointer type; a function pointer is not a pointer
}
