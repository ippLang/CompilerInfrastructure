// Module main – uses re-exports, whole-module alias for 3D, single-declaration import and cross-module interface (spec 12.2, 12.3)
// stage: M7
import "facade.ipp";
import "geometry/3D.ipp" as direct3d;
import "geometry/user.ipp";
import "reexport_single_user.ipp";
import other from "util.ipp";

class Crate implements direct3d.Marker {
  export i32 id = 5;
}

fn i64 main() {
  facade.geo3d.Box b = facade.geo3d.makeBox();
  i32 v = b.size + facade.helper() + direct3d.volume() + user.fromPkg() + other() + reexport_single_user.run();
  Crate c = new Crate();
  i32 m = c.id;
  return 0;
}
