// Errors of the for-each loop (spec 6.6): the & form over a constant owned array, an expression that is neither an
// array nor a str, a copy form whose type the element type does not become without a cast, and a & form whose type
// is not exactly the element type.
// stage: M5

const i32[] PRIMES = {2, 3, 5, 7};

fn wrongLoops(i32 n, i32[] values) {
// expect-error
  for (&i32 p : PRIMES) { }                       // the elements of a constant owned array must not be written
// expect-error
  for (i32 x : n) { }                             // n is neither an array nor a str
// expect-error
  for (str t : values) { }                        // a value of type i32 does not become a str without a cast
// expect-error
  for (&i64 v : values) { }                       // the & form needs exactly the element type i32
}
