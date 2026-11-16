// A class that names an unsynced interface after implements must itself be declared with unsynced; otherwise it is an
// error on the line of that class (spec 10.6, unsynced).
// stage: M6

unsynced interface P {
  fn run();
}

// expect-error
class C implements P {
  override fn run() { }
}

unsynced class Ok implements P {         // declared with unsynced: no error
  override fn run() { }
}
