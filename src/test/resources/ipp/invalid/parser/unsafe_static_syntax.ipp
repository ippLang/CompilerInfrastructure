// Syntax of the dependency list of unsafe_static: (, one or more class names separated by ,, and ) (spec 10.6).
// stage: M6
class Config {
  unsafe_static i32 port = read();
  static fn i32 read() { return 1; }
}

class Bad {
// expect-error
  unsafe_static() i32 a = Config.port;
// expect-error
  unsafe_static(Config,) i32 b = Config.port;
// expect-error
  unsafe_static(Config i32 c = Config.port;
// expect-error
  unsafe_static(1) i32 d = Config.port;
}
