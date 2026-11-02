// break and continue only inside loops (spec 6).
// stage: M4
fn outsideLoop() {
// expect-error
  break;
// expect-error
  continue;
}

fn insideIfButNotLoop(bool flag) {
  if (flag) {
// expect-error
    break;
  }
}
