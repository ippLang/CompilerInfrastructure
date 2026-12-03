// Re-exporting a protected declaration with export import is an error (spec 12.3).
// stage: M7
// expect-error
export import pkgHelper from "geometry/3D.ipp";
