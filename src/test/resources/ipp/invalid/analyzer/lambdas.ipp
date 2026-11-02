// Rules for reference parameters, lambdas and function pointers (spec 13).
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
  @fn (&i32) d = &square;                         // reference and copy are different types
// expect-error
  @fn i32 (i32) e = lambda i32 (i32 v) { return v + local; };   // a lambda sees no local variables
  @fn i32 (i32) g = &square;
// expect-error
  i32 r = g(1, 2);                                // wrong number of arguments
// expect-error
  @fn i32 (i32) h = g + 1;                        // no arithmetic on function pointers
// expect-error
  inc(5);                                         // a reference needs a variable
// expect-error
  inc(local + 1);
  i64 wide = 1;
// expect-error
  inc(wide);                                      // a reference needs exactly the same type
// expect-error
  @fn i32 (i32) k = lambda i32 (i32 v) { };       // a lambda with a return type needs a return
}
