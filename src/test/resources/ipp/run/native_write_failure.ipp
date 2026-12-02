// End-to-end test: calling a write function bound with import_from outside the standard library does not
// stop the program with a runtime error when the write fails; the program receives its return value
// (spec 0.2, runtime error, third clarification; spec 15).
// stage: M10
// expect-exit: 0

DLL_PATH kernel32 = "kernel32.dll";

import_from kernel32.WriteFile as i32 writeFile(@u8 file, @u8 buffer, u32 bytesToWrite, @u32 bytesWritten, @u8 overlapped);

fn i64 main() {
  u32 written = 0;
  u8[1] buf = {65};
  i32 ok = writeFile(null, &(buf[0]), 1, &written, null);
  if (ok == 0) {
    return 0;
  }
  return 1;
}
