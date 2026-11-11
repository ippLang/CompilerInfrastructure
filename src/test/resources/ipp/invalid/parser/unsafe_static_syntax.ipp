// Syntax of the dependency list of unsafe_static: (, one or more class names separated by ,, and ) (spec 10.6).
// After each error a correct field follows, so that the parser reports every marked error.
// stage: M6
class Config {
  unsafe_static i32 port = read();
  static fn i32 read() { return 1; }
}

class Bad {
// expect-error
  unsafe_static() i32 a = Config.port;
  static i32 ok1 = 1;
// expect-error
  unsafe_static(Config,) i32 b = Config.port;
  static i32 ok2 = 2;
// expect-error
  unsafe_static(Config i32 c = Config.port;
  static i32 ok3 = 3;
// expect-error
  unsafe_static(1) i32 d = Config.port;
  static i32 ok4 = 4;
}
