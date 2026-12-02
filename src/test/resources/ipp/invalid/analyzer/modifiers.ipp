// Modifiers before declarations that give them no meaning, and combinations of modifiers that are errors (spec 10.8,
// F123 part 2 A; constructors: spec 10.2, F119 part 5 A). Every marked line has exactly one error. Another order of
// the modifiers, final before a method without override and the place of unsynced are not fixed yet (spec 10.4, 10.8;
// F123 parts 1, 3 and 4): this file writes the modifiers in the order of spec 10.8 and unsynced only alone. Two
// visibilities and export written twice: invalid/parser/modifiers.ipp; static together with unsafe_static:
// invalid/analyzer/static_initialization.ipp; synchronized and volatile: invalid/analyzer/synchronized_volatile.ipp.
// stage: M6

// expect-error
abstract final class AbstractAndFinal { }        // abstract together with final

// expect-error
static class StaticClass { }                     // static before a class

// expect-error
unsynced fn unsyncedFunction() { }               // unsynced before a function

// expect-error
unsynced unsynced class UnsyncedTwice { }        // unsynced written twice

class Fields {
// expect-error
  final i32 finalField = 0;                      // final before a field
// expect-error
  abstract i32 abstractField = 0;                // abstract before a field
// expect-error
  unsynced i32 unsyncedField = 0;                // unsynced before a field
}

class Built {
// expect-error
  static Built() { }                             // only protected or export may stand before a constructor
// expect-error
  abstract Built(i32 a) { }
// expect-error
  final Built(i64 a) { }
// expect-error
  const Built(f64 a) { }
// expect-error
  override Built(bool a) { }
// expect-error
  unsafe_static Built(u8 a) { }
// expect-error
  unsynced Built(u16 a) { }
}

class Base {
  fn g() { }
}

class Sub extends Base {
// expect-error
  static override fn g() { }                     // static together with override
}
