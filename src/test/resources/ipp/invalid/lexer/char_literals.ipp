// Character literals must contain exactly one UTF-16 code unit, must not contain a line break, and write `'` as
// `\'` (spec 2.6).
// stage: M12
fn f() {
// expect-error
  chr empty = '';
// expect-error
  chr two = 'ab';
// expect-error
  chr emoji = '😀';
// expect-error
  chr unescapedQuote = ''';
// expect-error
  chr unterminated = 'a;
  i32 next = 1;
}
