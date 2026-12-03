// Constructors that are not visible at the place of the call (spec 10.2, 10.3).
// stage: M7
import "shapes/panel.ipp";

class Covered extends panel.Hidden {
  Covered() {
// expect-error
    super();                                 // no modifier: visible only in the module shapes.panel
  }
}

fn i64 main() {
// expect-error
  panel.Hidden h = new panel.Hidden();       // no modifier: visible only in the module shapes.panel
// expect-error
  panel.Panel p = new panel.Panel(3);        // protected: called neither in the package shapes nor in a subclass
  panel.Panel q = new panel.Panel();         // export: visible everywhere
  return 0;
}
