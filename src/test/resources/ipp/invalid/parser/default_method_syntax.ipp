// Syntax errors of default methods (spec 10.5): a default method without a body, default before a method of a
// class.
// stage: M6

interface Counter {
// expect-error
  default fn i32 count();
}

class InClass {
// expect-error
  default fn i32 count() { return 1; }
}
