// Errors in #ifdef, #ifndef, #else and #endif (spec 16).
// stage: M2
#define A

// expect-error
#endif

// expect-error
#else

#ifdef A
#else
// expect-error
#else
#endif

#ifdef A
// expect-error
#error "A must not be defined"
#endif

#ifdef UNDEFINED
#error "not reached: this branch is inactive"
#endif

// expect-error
#ifdef
#endif

// expect-error
#ifndef A B
#endif
