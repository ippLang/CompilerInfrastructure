// A floating-point literal whose value would be infinite after rounding to its type is an error (spec 2.5).
// The value of a literal is computed by the parser, so this is a parser error.
// stage: M4
fn f() {
// expect-error
  f64 tooBig = 1e999;
  f64 ok1 = 1e308;
// expect-error
  f32 tooBigSingle = 1e39f;
  f32 ok2 = 1e38f;
  f64 tiny = 1e-999;
}
