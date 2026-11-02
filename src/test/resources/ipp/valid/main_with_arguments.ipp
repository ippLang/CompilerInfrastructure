// Feature: program entry point with command-line arguments (spec 5.3)
// As in C: every argument is a null-terminated sequence of bytes (u8, like C's char).
// argv[0] is the program name, argv[argc] is null.
// stage: M5

fn i64 length(@u8 text) {
  i64 n = 0;
  while (text[n] != 0) {           // the arguments end with a 0 byte
    n++;
  }
  return n;
}

fn i64 main(i64 argc, @u8[] argv) {
  i64 entries = argv.length;       // argc + 1, because of the closing null
  @u8 program = argv[0];
  for (i64 i = 1; i < argc; i++) {
    @u8 argument = argv[i];
    u8 firstByte = argument[0];
    i64 bytes = length(argument);
  }
  if (argv[argc] == null) {
    print("argv ends with null");
  }
  return 0;                        // exit code
}
