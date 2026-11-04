// `u8 "…"` with a space is the keyword `u8` followed by a `str` literal (spec 2.7); a `"` inside a regular string
// literal must be written `\"`, a `"` without `\` ends the literal (spec 2.7). A correct declaration follows each
// error, so that the parser reports errors again (it is silent after a syntax error until it has read a `;` or `}`
// that it did not skip).
// stage: M5
fn f() {
// expect-error
  u8[] spaced = u8 "abc";
  u8[] ok1 = u8"abc";
// expect-error
  str quoted = "She said "hi".";
  str ok2 = "She said \"hi\".";
}
