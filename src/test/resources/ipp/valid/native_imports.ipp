// Feature: functions from native libraries (spec 15)
// stage: M10

DLL_PATH kernel32 = "kernel32.dll";      // only a reference for the linker
DLL_PATH imaging = "native/imaging.dll"; // relative to the source folder

export class KernelServices {
  import_from kernel32.GetCurrentThreadId as export u32 currentThreadId();
  import_from kernel32.Sleep as protected sleep(u32 milliseconds);
  import_from kernel32.GetTickCount64 as export u64 GetTickCount64();   // keeps the original name
}

class Imaging {
  import_from imaging.blur as i32 blur(@u8 pixels, i32 width, i32 height);
}

fn useNative() {
  u32 id = KernelServices.currentThreadId();    // imported functions are static
  KernelServices.sleep(10);
  u64 ticks = KernelServices.GetTickCount64();
}
