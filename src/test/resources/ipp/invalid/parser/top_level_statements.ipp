// Only functions, classes and global constants may stand at the top level.
// stage: M5
// expect-error
i32 counter = 0;

// expect-error
print("hello");

fn fine() {
}
