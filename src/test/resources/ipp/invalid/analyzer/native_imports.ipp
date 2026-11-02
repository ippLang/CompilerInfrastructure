// Rules for DLL_PATH and import_from (spec 15).
// stage: M10
DLL_PATH kernel32 = "kernel32.dll";
// expect-error
DLL_PATH kernel32 = "other.dll";                          // the name is taken

class Native {
// expect-error
  import_from user32.MessageBoxW as i32 box();            // user32 is not declared with DLL_PATH
  import_from kernel32.Sleep as sleep(u32 milliseconds);
// expect-error
  import_from kernel32.Beep as sleep(u32 milliseconds);   // a method with this signature exists already
}

fn f() {
  Native n = new Native();
// expect-error
  n.sleep(10);                                            // imported functions are static: Native.sleep(10)
}
