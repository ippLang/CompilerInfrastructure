// UTF-8 cannot encode a single half of a surrogate pair (spec 2.8).
// The value of a string is computed by the parser, so this is a parser error.
// stage: M5
fn f() {
// expect-error
  u8[] lone = u8"\uD83D";
  u8[] pair = u8"\uD83D\uDE00";
  str fineInUtf16 = "\uD83D";
}
