// synchronized and volatile before a constructor (spec 10.2, 10.8, 14.2; F119 part 5 A, F123 part 2 A): only
// protected or export may stand before a constructor. A file of its own, so that these lines never cause the tests
// of invalid/analyzer/synchronized_volatile.ipp to be skipped.
// stage: M11
class Twice {
// expect-error
  synchronized Twice() { }                       // only protected or export may stand before a constructor
// expect-error
  volatile Twice(i32 n) { }
}
