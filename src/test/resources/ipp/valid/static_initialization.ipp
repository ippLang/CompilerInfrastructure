// Feature: how static fields get their values when their class is initialized (constant starting values and
// starting values computed at runtime alike), unsafe_static fields and their order (spec 10.6)
// stage: M6

const i32 KB = 1024;

class Config {
  static i32 bufferSize = 4 * KB;        // constant starting value: set when the computation reaches this line
  static bool verbose = false;
  static str name = "ipp";
  static i32 port = readPort();          // computed at runtime, when Config is initialized
  static i32 backlog = port / 100;       // computed at runtime, after port, which stands above it

  static fn i32 readPort() {
    return 8080;
  }
}

class Cache {
  static i32 capacity = Config.port * 2; // reaches Config from outside: Config is initialized first
}

class Log {
  i32 lines = 0;
  unsafe_static Log out = new Log();     // computed before main; reading it never initializes Log

  fn write(str text) {
    lines++;
    print(text);
  }
}

class Registry {
  i32 count = 0;
  unsafe_static(Log) Registry instance = create();   // all unsafe_statics of Log come first

  static fn Registry create() {
    Log.out.write("registry ready");     // hidden dependency inside a call – hence (Log)
    return new Registry();
  }
}

class Plugins {
  unsafe_static i32 first = Registry.instance.count; // direct reference: found without a list
  unsafe_static i32 size = Cache.capacity;           // reading a static field: Cache is initialized first
}

fn useStatics() {
  i32 p = Config.port;
  i32 c = Cache.capacity;
  Log.out.write("hello");
  i32 n = Registry.instance.count;
}
