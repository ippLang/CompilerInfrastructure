// Syntax of extends and implements: exactly one class after extends, implements after extends, an interface has no
// constructor (spec 10.3, 10.5).
// stage: M6
class A { }
class B { }
interface I { fn run(); }
interface J { fn stop(); }

// expect-error
class TwoSuperclasses extends A, B { }

// expect-error
class WrongOrder implements I extends A { }

// expect-error
class MissingName extends { }

// expect-error
class MissingInterface implements { }

// expect-error
interface WithConstructor { WithConstructor() { } }
