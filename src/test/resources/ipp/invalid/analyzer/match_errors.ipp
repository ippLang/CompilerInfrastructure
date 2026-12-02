// Errors of the match statement and the match expression (spec 6.5, 7.6): a match condition that does not have the
// type bool, a match expression without default, and a continue that leads out of a match expression.
// stage: M4

fn stop() { }

fn conditions(i32 count) {
  match {
// expect-error
    case count -> stop();                         // the type i32, not bool
    default -> stop();
  }
}

fn i32 noDefault(bool a, i32 x) {
// expect-error
  i32 v = match { case a -> x; };                 // a match expression without default
  return v;
}

fn i32 leaving(bool a, i32 x) {
  for (i32 i = 0; i < 3; i++) {
    i32 v = match {
      case a -> {
        if (x > 0) {
// expect-error
          continue;                               // leads out of the match expression
        }
        yield x;
      }
      default -> x;
    };
  }
  return x;
}
