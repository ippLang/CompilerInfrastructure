// The tokens > and >= form >>, >>=, >>> or >>>= only when they stand directly one after the other, without
// whitespace or a comment between them, and come from the same source: not one from a macro and one from the text
// after its use (spec 7.5). After each error follows a correct statement, because the parser reports no further
// error before it has read a `;` that it did not skip (design 4.1, row "Folgefehler des Parsers").
// stage: M4
#define G >

fn f(u32 t) {
// expect-error
  bool e1 = t > > 2;
  u32 ok1 = t >> 2;
// expect-error
  bool e2 = t >/**/> 2;
  u32 ok2 = t >>> 2;
// expect-error
  bool e3 = t G> 2;
  bool ok3 = t G 2;
// expect-error
  t > >= 1;
  t >>= 1;
// expect-error
  t >> >= 1;
  t >>>= 1;
}
