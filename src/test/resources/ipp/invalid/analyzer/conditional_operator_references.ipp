// Violations of the types of the conditional operator with object references and null (spec 4.4)
// stage: M6

class Shape {
}

fn choose(bool ok, str s, Shape first) {
// expect-error
  i32 n = ok ? s : null;               // the expression has the type str, not i32
// expect-error
  Shape v = ok ? null : s;             // the expression has the type str, not Shape
// expect-error
  str w = ok ? s : first;              // str and Shape
}
