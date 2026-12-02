// A DLL_PATH with a folder must exist at compile time (spec 15).
// stage: M10

// expect-error
DLL_PATH relSlash = "native/missing.dll";
// expect-error
DLL_PATH relBackslash = "native\\missing_win.dll";
// expect-error
DLL_PATH absSlash = "C:/nonexistent_ipp_dir/missing_abs.dll";
// expect-error
DLL_PATH absBackslash = "C:\\nonexistent_ipp_dir\\missing_abs_win.dll";
