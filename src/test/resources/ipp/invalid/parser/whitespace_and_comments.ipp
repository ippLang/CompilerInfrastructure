// Whitespace separates tokens, so `+ =` is not the token `+=` (spec 2.1); there are no block comments, `/*` is the
// token `/` followed by the token `*` (spec 2.1). A correct statement follows each error, so that the parser reports
// errors again (it is silent after a syntax error until it has read a `;` or `}` that it did not skip).
// stage: M4
fn f() {
  i32 c = 1;
// expect-error
  c + = 2;
  c += 2;
// expect-error
  /* not a comment */
  c = 3;
}
