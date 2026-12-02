// Module shapes.panel – package shapes (spec 10.2: visibility of constructors)
// stage: M7
export class Panel {
  export Panel() { }                         // visible everywhere

  protected Panel(i32 w) { }                 // package shapes + the body of every subclass, also in other packages
}

export class Plain { }                       // no constructor: its empty constructor is export, as Plain is

protected class Inner { }                    // no constructor: its empty constructor is protected, as Inner is
