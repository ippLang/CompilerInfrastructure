// Where goto must not jump (spec 6.1, 11.4). The jump into a with block stands in a function, not in a method,
// because F117 part 2 leaves open whether spec 6.1 holds in methods.
// stage: M6
fn overDeclaration() {
// expect-error
  goto skip;
  i32 x = 1;
skip:
  x++;
}

fn overConstantDeclaration() {
// expect-error
  goto skip;
  const i32 LIMIT = 1;
skip:
  print("skipped");
}

fn intoForBody() {
// expect-error
  goto inside;
  for (i32 i = 0; i < 3; i++) {
  inside:
    print("in loop");
  }
}

class N {
  fn k() { print("n"); }
}

fn intoWithBlock(N n) {
// expect-error
  goto inside;
  with n {
  inside:
    k();
  }
}
