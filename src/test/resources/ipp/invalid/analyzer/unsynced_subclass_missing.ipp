// A class that extends an unsynced class must itself be declared with unsynced; otherwise it is an error on the line
// of that class (spec 10.6, unsynced).
// stage: M6

unsynced class A {
  static i32 count = 0;
}

// expect-error
class B extends A { }

unsynced class C extends A { }           // declared with unsynced: no error

// expect-error
class D extends C { }                    // C is unsynced too
