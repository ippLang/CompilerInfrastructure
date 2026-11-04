// The only form of a cast is cast<T>(x); the form (T) x does not exist (spec 4.1).
// After each error a correct statement follows, so that the parser reports
// every marked error.
// stage: M4

fn casts(i32 a, i32 b) {
// expect-error
  i64 c = (i64) a;
  i64 ok1 = cast<i64>(a);
// expect-error
  i64 d = cast<i64> a;
  i64 ok2 = cast<i64>(a);
// expect-error
  i64 e = cast(i64)(a);
  i64 ok3 = cast<i64>(a);
// expect-error
  i64 f = cast<>(a);
  i64 ok4 = cast<i64>(a);
// expect-error
  i64 g = cast<i64>();
  i64 ok5 = cast<i64>(a);
// expect-error
  i64 h = cast<i64>(a, b);
  i64 ok6 = cast<i64>(a);
}
