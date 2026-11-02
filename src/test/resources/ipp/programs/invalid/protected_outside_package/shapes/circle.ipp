// Module shapes.circle – package shapes
// stage: M7
export fn f64 area(f64 r) {
  return pi() * r * r;
}

protected fn f64 pi() {          // visible in the package shapes only
  return 3.14159;
}
