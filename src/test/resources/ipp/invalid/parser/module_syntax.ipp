// Syntax of import, export and protected (spec 12).
// stage: M7
import std.text;
import geometry.point as gp;

// expect-error
import ;

// expect-error
import std.;

// expect-error
import std.text as ;

export fn i32 fine() {
  return 1;
}

// expect-error
import late.module;

// expect-error
export export fn twice() { }

// expect-error
export protected fn both() { }

fn insideFunction() {
// expect-error
  import std.text;
// expect-error
  export i32 local = 1;
}
