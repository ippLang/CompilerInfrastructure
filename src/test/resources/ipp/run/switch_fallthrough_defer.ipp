// End-to-end test: in the old form of a switch, each case clause is a block of its own. When the program falls
// through from case 1 into case 2, the block of case 1 ends and its deferred statement runs before the first
// statement of case 2; break leaves the block of case 2 and runs its deferred statement (spec 6.3, Falling through;
// spec 6.4; F137 part 2 B). trace becomes 2, then 21 (defer of case 1), 214, then 2143 (defer of case 2).
// stage: M5
// expect-exit: 2143

fn i64 main() {
  i64 trace = 0;
  i32 k = 1;
  switch (k) {
    case 1:
      defer trace = trace * 10 + 1;
      trace = trace * 10 + 2;
    case 2:
      defer trace = trace * 10 + 3;
      trace = trace * 10 + 4;
      break;
    default:
      trace = 9;
  }
  return trace;
}
