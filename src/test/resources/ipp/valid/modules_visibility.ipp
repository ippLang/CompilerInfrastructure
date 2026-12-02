// Top-level visibility modifiers for functions, classes, interfaces and constants (spec 12.2).
// stage: M7
export const i32 PUB_CONST = 1;
protected const i32 PKG_CONST = 2;
const i32 PRIV_CONST = 3;

export fn i32 pubFn() {
  return PUB_CONST;
}

protected fn i32 pkgFn() {
  return PKG_CONST;
}

fn i32 privFn() {
  return PRIV_CONST;
}

export class PubClass {
  export i32 v = 1;
}

protected class PkgClass {
  export i32 v = 2;
}

class PrivClass {
  export i32 v = 3;
}

export interface PubIface {
  fn i32 run();
}

protected interface PkgIface {
  fn i32 run();
}

interface PrivIface {
  fn i32 run();
}
