// Module main – another package than shapes (spec 10.2, 10.3: visibility of constructors)
// stage: M7
import "shapes/panel.ipp";

class Wide extends panel.Panel {
  Wide() {
    super(80);                               // protected constructor: in the body of a subclass
  }

  fn panel.Panel another() {
    return new panel.Panel(40);              // protected constructor: in the body of a subclass
  }
}

fn i64 main() {
  panel.Panel a = new panel.Panel();         // export constructor
  panel.Plain b = new panel.Plain();         // empty constructor of an exported class
  Wide w = new Wide();
  return 0;
}
