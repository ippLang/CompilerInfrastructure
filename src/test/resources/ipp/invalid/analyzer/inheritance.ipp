// Inheritance rules (spec 10.3, 10.4, 10.5); final before a method without override is not tested (F123 part 3).
// stage: M6
abstract class Shape {
  abstract fn f64 area();

  fn str describe() {
    return "shape";
  }

  fn i32 id() {
    return 1;
  }
}

final class Sealed { }

interface Drawable {
  fn draw();
}

// expect-error
class MissingAbstractMethod extends Shape { }

class MissingOverrideKeyword extends Shape {
  override fn f64 area() { return 1.0; }
// expect-error
  fn str describe() { return "x"; }
}

class OverrideWithoutSuperMethod extends Shape {
  override fn f64 area() { return 1.0; }
// expect-error
  override fn f64 volume() { return 1.0; }
}

class OverrideId extends Shape {
  override fn f64 area() { return 1.0; }
  // overrides Shape.id with the same return type: no error
  override fn i32 id() { return 2; }
}

class ChangedReturnType extends Shape {
// expect-error
  override fn i32 area() { return 1; }
}

// expect-error
class ExtendsFinalClass extends Sealed { }

// expect-error
class AbstractMethodInConcreteClass {
  abstract fn draw();
}

class MethodWithoutBody {
// expect-error
  fn draw();
}

// expect-error
class MissingInterfaceMethod implements Drawable { }

// expect-error
class ExtendsInterface extends Drawable { }

// expect-error
class ImplementsClass implements Sealed { }

// expect-error
class CycleA extends CycleB { }
// expect-error
class CycleB extends CycleA { }

fn createAbstract() {
// expect-error
  Shape s = new Shape();
}

fn superOutsideClass() {
// expect-error
  super.describe();
}

class NoSuperclass {
  NoSuperclass() {
// expect-error
    super();
  }
}

class Circle extends Shape {
  override fn f64 area() { return 1.0; }
}

fn downcastIsNotImplicit() {
  Shape s = new Circle();
// expect-error
  Circle c = s;
}

interface Runner {
  fn run();
}

class RunnerWithoutOverride implements Runner {
// expect-error
  fn run() { }                           // implements Runner.run without override
}

abstract class WithBody {
// expect-error
  abstract fn f64 volume() { return 1.0; }
}

interface MethodWithBody {
// expect-error
  fn go() { }
}

class FinalOverride extends Shape {
  final override fn f64 area() { return 1.0; }
}

class AgainOverride extends FinalOverride {
// expect-error
  override fn f64 area() { return 2.0; }
}
