// End-to-end test: default methods (spec 10.5). Plain has the default method size of Box (1); Small declares size
// itself, which goes before the default method (40); Parcel declares size and calls both default methods with
// super<I>.size(): 1 * 100 + 2 * 200 = 500. main returns the sum, 541.
// stage: M6
// expect-exit: 541

interface Box   { default fn i64 size() { return 1; } }
interface Crate { default fn i64 size() { return 2; } }

class Plain implements Box { }

class Small implements Box {
  override fn i64 size() { return 40; }
}

class Parcel implements Box, Crate {
  override fn i64 size() { return super<Box>.size() * 100 + super<Crate>.size() * 200; }
}

fn i64 main() {
  Box a = new Plain();
  Box b = new Small();
  Box c = new Parcel();
  return a.size() + b.size() + c.size();
}
