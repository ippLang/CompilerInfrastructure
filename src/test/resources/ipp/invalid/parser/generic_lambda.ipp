// A lambda has no type parameter list (spec 19.1).
// stage: M9

fn use() {
// expect-error
  @fn i32 (i32) f = lambda <T> T (T x) { return x; };
}
