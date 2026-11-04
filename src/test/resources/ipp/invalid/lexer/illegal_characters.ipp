// A character outside comments and literals that is neither whitespace nor part of a token is an error
// (spec 2). Also: U+2028 is not a line break (spec 1), U+00A0 is not whitespace (spec 2.1), `€` is not a letter
// (spec 2.2), and `…` (U+2026) is not a token (spec 2.9); U+FEFF in the middle of a file (spec 1); combining
// characters and digits other than `0` to `9` in identifiers (spec 2.2).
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
// The next marked line contains U+FEFF (byte order mark, not at the start of the file) between 1 and +.
// expect-error
  i32 q = 1﻿+ 2;
// The next marked line contains grösse in decomposed form: gro, U+0308 (combining diaeresis, not a letter), sse.
// expect-error
  i32 grösse = 1;
// The next marked line contains x followed by U+0663 (Arabic-Indic digit three, not a digit in an identifier).
// expect-error
  i32 x٣ = 1;
  i32 fine = 1 + 2;
}
