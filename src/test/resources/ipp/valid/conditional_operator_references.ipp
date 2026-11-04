// Feature: the conditional operator with object references and null (spec 4.4)
// stage: M6

class Shape {
}

fn choose(bool ok, str s, Shape first, Shape second) {
  str t = ok ? s : null;               // null and a str: the type is str
  str u = ok ? null : s;
  Shape v = ok ? first : second;       // both branches have the type Shape
  Shape w = ok ? null : first;         // null and a Shape: the type is Shape
}
