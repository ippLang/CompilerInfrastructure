// Feature: unsynced before class and before interface, on a class without static fields, an unsynced class that
// extends a class without unsynced, and a subclass and an implementing class that are declared with unsynced
// (spec 2.3, 10.6 unsynced). unsynced together with abstract or final is allowed too, but the order of the modifiers
// is not fixed yet (spec 10.8; F123 parts 1 and 4), so this file does not use it.
// stage: M6

class Base {
  static i32 created = 0;                // initialized with waiting for other threads
}

unsynced class Config extends Base {     // an unsynced class may extend a class without unsynced
  static i32 port = readPort();          // computed when Config is initialized, without waiting for other threads

  static fn i32 readPort() {
    return 8080;
  }
}

unsynced class Special extends Config {  // a subclass of an unsynced class is declared with unsynced
  static i32 backlog = Config.port / 100;
}

unsynced interface Plugin {
  fn run();
}

unsynced class Audio implements Plugin { // a class that implements an unsynced interface is declared with unsynced
  override fn run() { }
}

unsynced class NoStatics {               // no static fields: unsynced changes nothing in the initialization
  i32 value = 0;
}

fn use() {
  i32 p = Config.port;
  i32 b = Special.backlog;
  Plugin a = new Audio();
  a.run();
  NoStatics n = new NoStatics();
}
