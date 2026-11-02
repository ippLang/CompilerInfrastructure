// Feature: how static fields get their values (spec 10.y)
// stage: M6

const i32 KB = 1024;

class Config {
  static i32 bufferSize = 4 * KB;        // constant expression: fixed when compiling, no check at runtime
  static bool verbose = false;
  static str name = "ipp";
  static i32 port = readPort();          // not constant: computed when Config is used for the first time
  static i32 backlog = port / 100;       // uses port, so not constant either: computed right after port

  static fn i32 readPort() {
    return 8080;
  }
}

class Cache {
  static i32 capacity = Config.port * 2; // first use of Config – Config is initialized right here
}

class Log {
  i32 lines;
  unsafe_static Log out = new Log();     // created before main, no check on any access

  fn write(str text) {
    lines++;
    print(text);
  }
}

class Registry {
  i32 count;
  unsafe_static(Log) Registry instance = create();   // all unsafe_statics of Log come first

  static fn Registry create() {
    Log.out.write("registry ready");     // hidden dependency inside a call – hence (Log)
    return new Registry();
  }
}

class Plugins {
  unsafe_static i32 first = Registry.instance.count; // direct reference: found without a list
  unsafe_static i32 size = Cache.capacity;           // reading a normal static: initialized on demand
}

fn useStatics() {
  i32 p = Config.port;
  i32 c = Cache.capacity;
  Log.out.write("hello");
  i32 n = Registry.instance.count;
}
