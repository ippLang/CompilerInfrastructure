// Feature: the switch statement and the switch expression with values (spec 6, 6.4, 7.6, 4.5): the new form with
// -> and the old form with :, several case values separated by `,`, global constants and expressions fixed at
// compile time as case values, a switch statement without default, falling through in the old form until break,
// each case clause of the old form as a block of its own (the same name declared in two case clauses), break ends
// the switch, continue in a switch inside a loop refers to the loop, yield in both forms of a switch expression,
// a nested switch expression, break of a loop inside a switch expression, selectors of several integer types.
// stage: M4

const i32 LIMIT = 10;
const i64 BIG = 5_000_000_000;

fn retry() { }
fn stop() { }
fn fail() { }
fn log(i32 n) { }
fn i32 compute() { return 3; }

fn newForm(i32 k) {
  switch (k) {
    case 1, 2 -> retry();
    case 3 -> { log(k); stop(); }
    case LIMIT, LIMIT + 1 -> stop();
    default -> fail();
  }
}

fn withoutDefault(i32 k) {
  switch (k) {
    case 1 -> stop();
  }
}

fn oldForm(i32 k, i32 count) {
  switch (k) {
    case 1:
      i32 n = 5;
      log(n);
    case 2:
      count++;
      break;
    case 3, 4:
      i32 n = 7;
      log(n);
      break;
    default:
      fail();
  }
}

fn continueInSwitch(i32 limit) {
  for (i32 i = 0; i < limit; i++) {
    switch (i) {
      case 0 -> { continue; }
      default -> log(i);
    }
  }
}

fn breakEndsSwitchOnly(i32 limit) {
  for (i32 i = 0; i < limit; i++) {
    switch (i) {
      case 5:
        break;
      default:
        log(i);
    }
  }
}

fn i32 expressions(i32 k, i32 small, i32 large) {
  i32 size = switch (k) {
    case 1 -> small;
    case 2 -> { i32 t = compute(); yield t * 2; }
    default -> large;
  };
  i32 old = switch (k) {
    case 1:
      i32 t = compute();
      yield t;
    case 2:
      log(k);
    default:
      yield large;
  };
  i32 nested = switch (k) {
    case 1 -> switch (small) {
      case 0 -> small;
      default -> large;
    };
    default -> { yield large; }
  };
  return size + old + nested;
}

fn i32 loopInside(i32 k, i32 a) {
  i32 v = switch (k) {
    case 1 -> {
      i32 t = a;
      for (i32 i = 0; i < 10; i++) {
        if (i > a) {
          break;
        }
        t += i;
      }
      yield t;
    }
    default -> a;
  };
  return v;
}

fn selectorTypes(u8 a, i64 b, u64 c) {
  switch (a) {
    case 200 -> stop();
    default -> fail();
  }
  switch (b) {
    case BIG -> stop();
    default -> fail();
  }
  switch (c) {
    case 0 -> stop();
    default -> fail();
  }
}
