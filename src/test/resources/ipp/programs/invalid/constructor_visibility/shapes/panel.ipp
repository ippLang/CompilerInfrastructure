// Module shapes.panel – package shapes (spec 10.2: visibility of constructors)
// stage: M7
export class Panel {
  export Panel() { }

  protected Panel(i32 w) { }                 // package shapes + the body of every subclass
}

export class Hidden {
  Hidden() { }                               // no modifier: visible only in this module
}
