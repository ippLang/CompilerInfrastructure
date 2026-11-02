// Feature: reference parameters, lambdas and function pointers (spec 13)
// stage: M9

fn swap(&i32 a, &i32 b) {                // & in a parameter: a reference to the caller's variable, no copy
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
  swap(x, y);                            // x is now 2, y is 1 – no & at the call

  @fn i32 (i32) f = &square;             // address of a named function
  @fn i32 (i32) g = lambda i32 (i32 v) { return v + 1; };   // a lambda: a function without a name
  i32 a = f(3);                          // 9
  i32 b = g(3);                          // 4
  f = g;                                 // both have the same type
  i32 c = applyTwice(&square, 2);        // 16
  i32 d = applyTwice(lambda i32 (i32 v) { return v * 10; }, 2);   // 200

  @fn (&i8, i8) add = lambda (&i8 total, i8 step) { total += step; };
  i8 sum = 0;
  add(sum, 5);                           // sum is now 5

  @fn i32 (i32) nothing = null;
  if (nothing != null) {
    i32 e = nothing(1);
  }
}
