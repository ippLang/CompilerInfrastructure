// The operand of ++ and -- has an integer type or a pointer type; the type bool is an error (spec 6).
// stage: M4

fn f(bool flag, i32 count) {
  i32 n = count;
  n++;
  n--;
  bool copy = flag;
// expect-error
  copy++;
// expect-error
  copy--;
}
