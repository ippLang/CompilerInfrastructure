// Module geometry.user – single-declaration import of a protected declaration in the same package (spec 12.2, 12.3)
// stage: M7
import pkgHelper from "geometry/3D.ipp";

export fn i32 fromPkg() {
  return pkgHelper();
}
