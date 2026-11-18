// End-to-end test: the switch statement in both forms, the switch expression and the match statement in both forms
// (spec 6.4, 6.5, 7.6). classify(1) falls through from case 1 into case 2 and stops at break (11); classify(3) falls
// through from case 3 into default (1100); arrow(2) runs only the case clause of 2 (20); pick(5) chooses the first
// match condition that is true (2), although k < 100 is true as well; fallThrough(5) chooses k > 0 and falls through
// into the next case clause without evaluating k > 100 (11); choose(1, 3, 4) gives 3. main returns the sum, 1147.
// stage: M4
// expect-exit: 1147

fn i64 classify(i64 k) {
  i64 r = 0;
  switch (k) {
    case 1:
      r = r + 1;
    case 2:
      r = r + 10;
      break;
    case 3:
      r = r + 100;
    default:
      r = r + 1000;
  }
  return r;
}

fn i64 arrow(i64 k) {
  i64 r = 0;
  switch (k) {
    case 1 -> { r = 1; }
    case 2 -> { r = 20; }
    default -> { r = 300; }
  }
  return r;
}

fn i64 pick(i64 k) {
  i64 r = 0;
  match {
    case k < 0 -> { r = 1; }
    case k < 10 -> { r = 2; }
    case k < 100 -> { r = 3; }
    default -> { r = 4; }
  }
  return r;
}

fn i64 fallThrough(i64 k) {
  i64 r = 0;
  match {
    case k > 0:
      r = r + 1;
    case k > 100:
      r = r + 10;
      break;
    default:
      r = r + 100;
  }
  return r;
}

fn i64 choose(i64 k, i64 one, i64 other) {
  i64 e = switch (k) {
    case 1 -> one;
    default -> other;
  };
  return e;
}

fn i64 main() {
  return classify(1) + classify(3) + arrow(2) + pick(5) + fallThrough(5) + choose(1, 3, 4);
}
