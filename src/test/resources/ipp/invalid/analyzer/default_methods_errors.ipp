// Errors of default methods (spec 10.5): two interfaces with the same default method and no method of the class
// (on the line of the class), super<I>.m() with an interface that the class does not name after its own implements,
// and with an interface that has no default method m.
// stage: M6

interface Box   { default fn i32 size() { return 1; } }
interface Crate { default fn i32 size() { return 2; } }
interface Sized { fn i32 size(); }

// expect-error
class BothDefaults implements Box, Crate { }

class WrongSuper implements Crate {
// expect-error
  override fn i32 size() { return super<Box>.size(); }    // Box does not stand after implements of WrongSuper
}

class NoDefault implements Sized {
// expect-error
  override fn i32 size() { return super<Sized>.size(); }  // Sized has no default method size
}
