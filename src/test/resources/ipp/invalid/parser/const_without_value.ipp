// A constant must get its value right away.
// expect-error
const i32 MISSING;

fn f() {
// expect-error
  const i32 LOCAL;
}
