// Module shapes.calc – package shapes (spec 5.4, 12.2: a protected function is a candidate only in its package)
// stage: M7
export fn i64 g(i64 n) { return 7; }         // visible in every module
protected fn i64 g(i32 n) { return 8; }      // protected: visible only in the modules of the package shapes
