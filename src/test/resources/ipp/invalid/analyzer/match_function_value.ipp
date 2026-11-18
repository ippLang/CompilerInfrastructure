// A match does not call a function pointer: a match condition of type @fn bool () is an error; one writes a call
// (spec 6.5; F138 part 1 A).
// stage: M9

fn stop() { }
fn bool ready() { return true; }

fn check() {
  @fn bool () f = &ready;
  match {
// expect-error
    case f -> stop();                             // a function pointer, not a value of type bool
    case f() -> stop();
  }
}
