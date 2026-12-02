// Modifiers that the parser reports (spec 10.8; F123 part 2 A): a modifier written twice, two visibilities, as for
// the same forms in invalid/parser/module_syntax.ipp, and const before a constructor or a parameter, as for the form
// of a constant in invalid/parser/const_without_value.ipp. Each wrong declaration stands on one line, so that every
// error that follows from it is on the marked line, and a correct declaration follows it. synchronized and volatile
// written twice: invalid/parser/modifiers_threads.ipp.
// stage: M7

// expect-error
export export fn twiceExported() { }

export fn i32 fine() {
  return 1;
}

// expect-error
protected export fn twoVisibilities() { }

export fn i32 fine2() {
  return 2;
}

// expect-error
unsynced unsynced class UnsyncedTwice { }

class Fine3 { }

// expect-error
class ConstBuilt { const ConstBuilt(f64 a) { } }

class Fine4 { }

// expect-error
fn take(const i32 n) { }

fn fine5() { }
