// Module geometry.3D – non-identifier file name requiring "as" on whole-module import (spec 12.2, 12.3)
// stage: M7
export interface Marker {
}

export class Box {
  export i32 size = 1;
}

export fn Box makeBox() {
  return new Box();
}

export fn i32 volume() {
  return 8;
}

protected fn i32 pkgHelper() {
  return 3;
}
