// Rules for the destructor (spec 10.1; F23 A): its name is the name of its class, at most one per class, no
// modifiers.
// stage: M6

class WrongName {
// expect-error
  ~Other() { }
}

class Twice {
  ~Twice() { }
// expect-error
  ~Twice() { }
}

class Exported {
// expect-error
  export ~Exported() { }
}

class Base {
  ~Base() { }
}

class Derived extends Base {
// expect-error
  override ~Derived() { }
}
