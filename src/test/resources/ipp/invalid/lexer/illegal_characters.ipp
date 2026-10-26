// Characters that are not part of i++.
fn f() {
// expect-error
  i32 a = 1 $ 2;
// expect-error
  i32 b = 1 # 2;
// expect-error
  i32 d = 1 ? 2 : 3;
// expect-error
  i32 e = 1 ^ 2;
// expect-error
  i32 h = 1 | 2;
// expect-error
  i32 i = ~1;
// expect-error
  i32 j = `1`;
}
