// Parser follow-on error suppression and recovery at non-skipped ; and } (spec 20.2).
// stage: M4

fn recoverAtSemicolon() {
// expect-error
  i32 bad1 = ;
  i32 suppressed = ;             // suppressed: no non-skipped ; or } since bad1
  i32 ok = 1;                    // non-skipped ; ends suppression
// expect-error
  i32 bad2 = ;
}

fn recoverAtClosingBrace(bool flag) {
  if (flag) {
// expect-error
    i32 bad3 = + }               // skips up to right before }; } is not skipped and closes the block
// expect-error
  i32 bad4 = ;                   // reported: non-skipped } above ended suppression
}
