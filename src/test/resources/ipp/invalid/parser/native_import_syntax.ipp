// Syntax of DLL_PATH and import_from (spec 2.7, spec 15, spec 20.2).
// stage: M10
// expect-error
DLL_PATH missingValue;
DLL_PATH ok1 = "user32.dll";
// expect-error
DLL_PATH notAString = 5;
const i32 OK = 1;
// expect-error
DLL_PATH u8Lib = u8"user32.dll";                           // DLL_PATH requires a regular string literal of type str

DLL_PATH kernel32 = "kernel32.dll";

import_from kernel32.Sleep as sleep(u32 milliseconds);     // valid at top level

interface BadInterface {
// expect-error
  import_from kernel32.Sleep as ifaceSleep(u32 ms);        // import_from is not allowed in an interface
}

fn badFunction() {
// expect-error
  import_from kernel32.Sleep as fnSleep(u32 ms);           // import_from is not allowed in a function
}

class Native {
// expect-error
  import_from kernel32.GetTickCount64;                     // the signature after as is required
  import_from kernel32.GetCurrentThreadId as u32 okId1();
// expect-error
  import_from kernel32 as u64 ticks();                     // the symbol is missing
  import_from kernel32.GetCurrentProcessId as u32 okId2();
// expect-error
  import_from kernel32.Sleep as sleepMissingName(u32);     // parameters need names
}

class NativeBody {
// expect-error
  import_from kernel32.Sleep as sleepBody(u32 ms) { }      // recovery skips { and uses } to close NativeBody
