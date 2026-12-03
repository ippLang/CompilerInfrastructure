// Only imports, functions, classes, interfaces, global constants, DLL_PATH and import_from may stand at top level
// (spec 5.1, spec 20.2).
// stage: M5
// expect-error
i32 counter = 0;

const i32 OK = 1;

// expect-error
print("hello");

fn fine() {
}
