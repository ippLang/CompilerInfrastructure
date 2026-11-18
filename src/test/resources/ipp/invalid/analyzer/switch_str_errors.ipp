// Errors of a switch with str and null (spec 6.4): two str case values with the same spelling are the same value,
// and case null with a selector of type i32 is an error (null needs stage M5).
// stage: M5

fn stop() { }

fn texts(str s) {
  switch (s) {
    case "ab" -> stop();
// expect-error
    case "ab" -> stop();                          // the same spelling as an earlier case value
    default -> stop();
  }
}

fn nullWithInteger(i32 k) {
  switch (k) {
// expect-error
    case null -> stop();                          // case null with a selector of type i32
    default -> stop();
  }
}
