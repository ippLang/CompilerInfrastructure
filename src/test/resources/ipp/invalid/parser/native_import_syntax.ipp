// Syntax of DLL_PATH and import_from (spec 15).
// stage: M10
// expect-error
DLL_PATH missingValue;
// expect-error
DLL_PATH notAString = 5;

DLL_PATH kernel32 = "kernel32.dll";

// expect-error
import_from kernel32.Sleep as sleep(u32 milliseconds);   // only inside a class

class Native {
// expect-error
  import_from kernel32.GetTickCount64;                    // the signature after as is required
// expect-error
  import_from kernel32 as u64 ticks();                    // the symbol is missing
// expect-error
  import_from kernel32.Sleep as sleep(u32 ms) { }         // no body: the code is in the library
// expect-error
  import_from kernel32.Sleep as sleep(u32);               // parameters need names
}
