// A constant must get its value right away.
// stage: M4
// expect-error
const i32 MISSING;

fn f() {
// expect-error
  const i32 LOCAL;
}
