// A declared system library conflicts with a folder library even when neither is used (spec 15, spec 20.1).
// stage: M10

DLL_PATH u = "user32.dll";
// expect-error
DLL_PATH mine = "libs/user32.dll";
