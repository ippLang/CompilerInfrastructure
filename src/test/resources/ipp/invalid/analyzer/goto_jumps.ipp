// Where goto must not jump (spec 6.x).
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

class M {
  N n;

  fn intoWithBlock() {
// expect-error
    goto inside;
    with n {
    inside:
      k();
    }
  }
}
