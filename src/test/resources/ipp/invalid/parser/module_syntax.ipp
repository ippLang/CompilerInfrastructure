// Syntax of import, export and protected (spec 12.2, 12.3).
// stage: M7
import "util.ipp";
import "geometry/point.ipp" as gp;
import helper from "util.ipp";
export import "facade.ipp";
export import "geometry/line.ipp" as ln;
export import Cube from "geometry/shapes.ipp";

// expect-error
import ;
import "ok1.ipp";

// expect-error
import "util.ipp" as ;
import "ok2.ipp";

// expect-error
import from "util.ipp";
import "ok3.ipp";

// expect-error
import "util.ipp" from;
import "ok4.ipp";

// expect-error
export import ;

export fn i32 fine() {
  return 1;
}

// expect-error
import "late/module.ipp";

export fn i32 fine2() {
  return 1;
}

// expect-error
export export const i32 TWICE = 1;

export fn i32 fine3() {
  return 1;
}

// expect-error
export protected const i32 BOTH = 1;

export fn i32 fine4() {
  return 1;
}

fn insideFunction() {
// expect-error
  import "util.ipp";
  i32 ok = 1;
// expect-error
  export i32 local = 1;
}

class BadImportClass {
// expect-error
  import "util.ipp";
}

interface BadImportInterface {
// expect-error
  import "util.ipp";
}
