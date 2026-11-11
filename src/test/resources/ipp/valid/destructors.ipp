// Feature: the destructor ~K() of a class; delete runs the destructor of the actual class and then those of its
// superclasses, also through a superclass type or an interface type; a class without a destructor (spec 10.1, 8.6)
// stage: M6

interface Closable {
  fn close();
}

class Resource implements Closable {
  i32[] buffer;

  Resource() {
    buffer = new i32[16];
  }

  override fn close() { }

  ~Resource() {
    delete buffer;                   // delete does not free what the fields point to; the destructor does
  }
}

class File extends Resource {
  i32 handle = 0;

  ~File() {                          // runs before ~Resource()
    handle = -1;
  }
}

class Plain {                        // no destructor: an empty one
  i32 x = 0;
}

fn release() {
  File f = new File();
  delete f;                          // ~File(), then ~Resource()
  Resource r = new File();
  delete r;                          // the actual class is File: ~File(), then ~Resource()
  Closable c = new Resource();
  delete c;                          // through an interface type: ~Resource()
  Plain p = new Plain();
  delete p;
}
