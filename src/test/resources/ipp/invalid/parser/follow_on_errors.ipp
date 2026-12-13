// Parser follow-on error suppression and recovery at non-skipped ; and } (spec 20.2).
// stage: M4

fn recoverAtSemicolon() {
// expect-error
  i32 bad1 = ;
  i32 suppressed = ;             // this error is not reported while suppression is active
  i32 ok = 1;                    // the parser reads this ; without skipping it, ending suppression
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
