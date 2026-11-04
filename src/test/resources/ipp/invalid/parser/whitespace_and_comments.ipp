// Whitespace separates tokens, so `+ =` is not the token `+=` (spec 2.1). Block comments do not nest, so the block
// comment in line 12 ends at the first `*/`, and `+ 2 */` is code (spec 2.1, first clarification). A correct
// statement follows each error, so that the parser reports errors again (it is silent after a syntax error until
// it has read a `;` or `}` that it did not skip).
// stage: M4
fn f() {
  i32 c = 1;
// expect-error
  c + = 2;
  c += 2;
// expect-error
  c = 1 /* a /* b */ + 2 */;
  c = 3;
}
