// Syntax of lambdas, function pointer types and reference parameters (spec 13).
// stage: M9
fn f() {
// expect-error
  @fn i32 (i32 x) a = null;                            // a type lists only types, no names
// expect-error
  @fn i32 (i32) b = lambda i32 (i32) { return 1; };    // a lambda names its parameters
// expect-error
  @fn (i32) c = lambda (i32 x);                        // a lambda needs a body
// expect-error
  @fn (i32) d = fn (i32 x) { };                        // without a name it is written lambda, not fn
// expect-error
  lambda i32 (i32) e = null;                           // the type is written @fn …, not lambda
}

// expect-error
fn g(i32 & x) { }                                      // & belongs in front of the type
