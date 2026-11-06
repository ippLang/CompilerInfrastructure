// What delete takes (spec 8.6): a variable, parameter, field or array element whose type is a class, an interface,
// T[] or str; never a literal, another expression, a constant, a value of another type or a pointer.
// stage: M5

const str NAME = "n";

fn i32[] make() {
  return new i32[1];
}

fn literal() {
// expect-error
  delete "x";
}

fn otherExpression() {
// expect-error
  delete make();
}

fn wrongType(i32 n) {
// expect-error
  delete n;
}

fn constant() {
// expect-error
  delete NAME;
}

fn pointer() {
  i32 x = 1;
  @i32 p = &x;
// expect-error
  delete p;
}
