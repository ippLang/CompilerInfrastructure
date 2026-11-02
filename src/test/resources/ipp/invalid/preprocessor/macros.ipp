// Errors in #define, #undef and macro calls (spec 16).
// stage: M4
#define SQUARE(x) ((x) * (x))
#define MAX 100

fn f() {
// expect-error
  i32 a = SQUARE(1, 2);                  // one argument expected
// expect-error
  i32 b = SQUARE();
// expect-error
  i32 c = 1; #define LATE 2              // a directive must be the first thing on its line
}

// expect-error
#define MAX 200                          // already defined – #undef it first

#undef MAX
#define MAX 200                          // fine after #undef

// expect-error
#define

// expect-error
#define BROKEN(x 1                       // the parameter list is not closed

// expect-error
#define Target 1                         // the target information cannot be redefined
