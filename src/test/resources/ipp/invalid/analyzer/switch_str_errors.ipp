// A switch whose selector has the type str: two case values with the same spelling are the same value, which is
// an error (spec 6.4).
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
