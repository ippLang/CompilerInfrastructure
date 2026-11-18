// The body of a for-each loop must be a block (spec 6, 6.6). The function stands on one line, so that every
// diagnostic, also one that follows from the first error, is reported on the marked line.
// stage: M5

fn stop() { }

// expect-error
fn bodyWithoutBlock(i32[] values) { for (i32 x : values) stop(); }
