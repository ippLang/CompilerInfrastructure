// Feature: line continuation in preprocessor directives with \ directly before line break (spec 16.1).
// stage: M2
#define A \
  1
#define SUM(x, \
  y) ((x) + (y))

#ifdef \
  A
#undef \
  A
#endif

#ifndef \
  A
#define B \
  2
#endif

#switch-start \
  Target
#case( \
  win \
)
#undef \
  B
#case( \
  unix \
)
UnknownLinuxType x = 1;
#switch-end
