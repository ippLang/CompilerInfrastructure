// Errors of the switch statement and the switch expression with values (spec 6, 6.4, 7.6, 4.5): the type of the
// selector, the same value twice, a case value that is not fixed at compile time, case null with a selector of an
// integer type, a name of another case clause in the old form, continue in a switch without a loop, a switch
// expression without default, of the wrong type, with break, continue or return that lead out of it, yield outside
// a switch expression and a match expression, and paths without yield in both forms.
// stage: M4

fn stop() { }

fn selectors(bool flag, f64 x, f32 y) {
// expect-error
  switch (flag) { default -> stop(); }            // bool
// expect-error
  switch (x) { default -> stop(); }               // f64
// expect-error
  switch (y) { default -> stop(); }               // f32
}

fn twice(i32 k) {
  switch (k) {
// expect-error
    case 1, 1 -> stop();                          // the value 1 twice in one case clause
    default -> stop();
  }
  switch (k) {
    case 2 -> stop();
// expect-error
    case 2 -> stop();                             // the value 2 in an earlier case clause
  }
}

fn notFixed(i32 k, i32 limit) {
  switch (k) {
// expect-error
    case limit -> stop();                         // a parameter is not fixed at compile time
    default -> stop();
  }
  switch (k) {
// expect-error
    case null -> stop();                          // case null with a selector of type i32
    default -> stop();
  }
}

fn scopes(i32 k) {
  switch (k) {
    case 1:
      i32 n = 5;
    case 2:
// expect-error
      n++;                                        // n is valid only in the case clause of case 1
  }
}

fn continueWithoutLoop(i32 k) {
  switch (k) {
    case 1 -> {
// expect-error
      continue;                                   // a switch is not a loop
    }
    default -> stop();
  }
}

fn i32 noDefault(i32 k, i32 a) {
// expect-error
  i32 v = switch (k) { case 1 -> a; };            // a switch expression without default
  return v;
}

fn wrongType(i32 k, i32 a) {
// expect-error
  i64 w = switch (k) { case 1 -> a; default -> a; };   // the expression has the type i32, not i64
}

fn leaving(i32 k, i32 a) {
  for (i32 i = 0; i < 3; i++) {
    i32 v = switch (k) {
      case 1 -> {
        if (a > 0) {
// expect-error
          break;                                  // break leads out of the switch expression
        }
        yield a;
      }
      case 2 -> {
        if (a > 0) {
// expect-error
          continue;                               // continue leads out of the switch expression
        }
        yield a;
      }
      default -> a;
    };
  }
}

fn i32 returning(i32 k, i32 a) {
  i32 v = switch (k) {
    case 1 -> {
      if (a > 0) {
// expect-error
        return a;                                 // return leads out of the switch expression
      }
      yield a;
    }
    default -> a;
  };
  return v;
}

fn i32 yields(i32 k, i32 a) {
// expect-error
  yield a;                                        // no switch expression and no match expression
  switch (k) {
    case 1 -> {
// expect-error
      yield a;                                    // a switch statement, not a switch expression
    }
    default -> stop();
  }
  return a;
}

fn i32 withoutYield(i32 k, i32 a) {
// expect-error
  i32 v = switch (k) { case 1 -> { if (a > 0) { yield a; } } default -> a; };       // new form: a path without yield
// expect-error
  i32 w = switch (k) { case 1: yield a; default: if (a > 0) { yield a; } };        // old form: a path without yield
  return v + w;
}
