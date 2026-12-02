// Feature: a switch whose selector has the type str (spec 6.4): case null, case null together with default as the
// last case clause, string literals as case values (compared by their contents), the old form with case null.
// stage: M5

fn none() { }
fn start() { }
fn other() { }

fn texts(str s) {
  switch (s) {
    case null -> none();
    case "start", "go" -> start();
    default -> other();
  }
  switch (s) {
    case "stop" -> none();
    case null, default -> other();
  }
  switch (s) {
    case "a":
      start();
    case "b":
      other();
      break;
    case null:
      none();
  }
}
