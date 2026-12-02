// Module shapes.frame – same package as shapes.panel (spec 10.2: visibility of constructors)
// stage: M7
import "shapes/panel.ipp";

export fn build() {
  panel.Panel p = new panel.Panel(3);        // protected constructor: same package
  panel.Inner i = new panel.Inner();         // empty constructor of a protected class: same package
}
