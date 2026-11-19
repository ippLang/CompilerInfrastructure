// End-to-end test: a switch over str whose selector has the value null and that has no case null stops the program
// with a runtime error (spec 0.2, case 6; spec 6.4, item null), also when it has a default clause: exit code 70.
// stage: M5
// expect-exit: 70

fn i64 pick(str s) {
  i64 r = 1;
  switch (s) {
    case "a" -> { r = 2; }
    default -> { r = 3; }
  }
  return r;
}

fn i64 main() {
  str s = null;
  return pick(s);
}
