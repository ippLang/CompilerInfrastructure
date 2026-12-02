// Default methods of interfaces (spec 10.5): a class that leaves a default method out has it; a method that the
// class declares with override goes before it; two interfaces with the same default method and a method of the
// class that calls both with super<I>.m(); this in a default method; calls through the interface and the class.
// stage: M6

interface Named {
  fn str name();
  default fn str greeting() { return this.name(); }
}

interface Box   { default fn i32 size() { return 1; } }
interface Crate { default fn i32 size() { return 2; } }

class Robot implements Named {
  override fn str name() { return "R2"; }
}

class Plain implements Box { }

class Small implements Box {
  override fn i32 size() { return 0; }
}

class Parcel implements Box, Crate {
  override fn i32 size() { return super<Box>.size() + super<Crate>.size(); }
}

fn i32 use() {
  Named n = new Robot();
  str g = n.greeting();                           // the default method of Named
  Robot r = new Robot();
  str h = r.greeting();                           // also through the type of the class
  Plain p = new Plain();
  Box b = new Small();
  Box q = new Parcel();
  return p.size() + b.size() + q.size();
}
