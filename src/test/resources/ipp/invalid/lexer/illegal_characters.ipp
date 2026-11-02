// A character outside comments and literals that is neither whitespace nor part of a token is an error
// (spec 2). Also: U+2028 is not a line break (spec 1), U+00A0 is not whitespace (spec 2.1), `€` is not a letter
// (spec 2.2), and `…` (U+2026) is not a token (spec 2.9).
// stage: M4
fn f() {
// expect-error
  i32 d = 1 ? 2 : 3;
// expect-error
  i32 j = `1`;
// expect-error
  i32 k = 1 \ 2;
// expect-error
  i32 price€ = 4;
// expect-error
  i32 m = 1 … 2;
// The next marked line contains a no-break space (U+00A0) between 1 and +.
// expect-error
  i32 n = 1 + 2;
// The next marked line contains a line separator (U+2028) between 1 and +.
// expect-error
  i32 p = 1 + 2;
  i32 fine = 1 + 2;
}
