// Assignments, compound assignments, ++ and -- are statements, not expressions (spec 6). After each error follows
// a correct statement, because the parser reports no further error before it has read a `;` that it did not skip
// (design 4.1, row "Folgefehler des Parsers").
// stage: M4
fn f(i32 b, i32 c) {
  i32 a = 0;
  i32 x = 0;
// expect-error
  a = b++ + c;
  b++;
// expect-error
  if (x = 5) { }
  x = 5;
// expect-error
  i32 y = (x += 1);
  x += 1;
// expect-error
  i32 z = (x <<= 1);
  x <<= 1;
// expect-error
  while (x-- > 0) { }
  x--;
}
