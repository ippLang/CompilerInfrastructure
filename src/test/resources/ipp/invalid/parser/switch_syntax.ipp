// Syntax errors of switch and match (spec 6.4, 6.5): the old form and the new form mixed in one switch or match, and
// a match with a selector. Each function stands on one line, so that every diagnostic of a function, also one that
// follows from the first error, is reported on the marked line.
// stage: M4

fn stop() { }

// expect-error
fn mixedSwitch(i32 k) { switch (k) { case 1 -> stop(); case 2: stop(); } }
// expect-error
fn mixedMatch(bool a) { match { case a -> stop(); case !a: stop(); } }
// expect-error
fn matchWithSelector(bool a) { match (a) { case a -> stop(); } }
