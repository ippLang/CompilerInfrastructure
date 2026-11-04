// A line break inside a block comment ends a directive (spec 2.1, second clarification; spec 16.1): `X` is defined
// as `1`, and `+ 2;` after the comment is ordinary code, which is not a declaration. The marker stands inside the
// block comment (README, section Markers).
// stage: M4
#define X 1 /* the line break in this comment ends the directive
// expect-error
   */ + 2;

fn i32 f() {
  return X;
}
