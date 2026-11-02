// Character literals must contain exactly one UTF-16 code unit.
// stage: M12
fn f() {
// expect-error
  chr empty = '';
// expect-error
  chr two = 'ab';
// expect-error
  chr emoji = '😀';
// expect-error
  chr unterminated = 'a;
  i32 next = 1;
}
