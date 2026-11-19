// End-to-end test: a switch whose selector has the value null and that has no case null stops the program with a
// runtime error (spec 0.2, case 6; spec 6.4, item null), also when it has a default clause: exit code 70.
// stage: M6
// expect-exit: 70

class Shape { }
class Circle extends Shape { }

fn i64 pick(Shape s) {
  i64 r = 1;
  switch (s) {
    case Circle c -> { r = 2; }
    default -> { r = 3; }
  }
  return r;
}

fn i64 main() {
  Shape s = null;
  return pick(s);
}
