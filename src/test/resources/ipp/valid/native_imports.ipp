// Native functions at top level and in classes, system libraries and function pointers (spec 13.3, spec 15).
// stage: M10

DLL_PATH kernel32 = "kernel32.dll";      // system library: not copied, export table not checked
DLL_PATH user32 = "user32.dll";

import_from kernel32.GetCurrentProcessId as export u32 currentProcessId();
import_from kernel32.GetLastError as protected u32 packageLastError();
import_from user32.MessageBoxW as i32 showBox(@u8 hwnd, @u16 text, @u16 caption, u32 boxType);

export class KernelServices {
  import_from kernel32.GetCurrentThreadId as export u32 currentThreadId();
  import_from kernel32.Sleep as protected sleep(u32 milliseconds);
  import_from kernel32.GetTickCount64 as export u64 GetTickCount64();   // keeps the original name
}

fn useNative() {
  u32 pid = currentProcessId();
  u32 code = packageLastError();
  @fn u32 () pidFn = &currentProcessId;          // taking & counts as usable (spec 15, spec 13.3)
  @fn u64 () ticksFn = &(KernelServices.GetTickCount64);
  u32 id = KernelServices.currentThreadId();     // imported functions in a class are static
  KernelServices.sleep(10);
  u64 ticks = KernelServices.GetTickCount64();
}
