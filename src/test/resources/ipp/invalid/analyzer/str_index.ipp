// s[i] of a str has no address: it is never the left side of an assignment and never the operand of & (spec 8.5).
// stage: M12

fn noAddress(str s) {
// expect-error
  s[0] = s[1];
// expect-error
  @chr p = &(s[0]);
}
