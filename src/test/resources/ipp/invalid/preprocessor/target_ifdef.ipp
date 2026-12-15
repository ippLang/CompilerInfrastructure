// #ifdef and #ifndef on Target and Arch are errors (spec 16.2).
// stage: M2

// expect-error
#ifdef Target
#endif

// expect-error
#ifdef Arch
#endif

// expect-error
#ifndef Target
#endif

// expect-error
#ifndef Arch
#endif
