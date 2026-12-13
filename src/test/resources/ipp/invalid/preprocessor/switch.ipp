// Errors in #switch-start … #switch-end (spec 16.2, 16.3, 16.4). The tests compile for Target = win, Arch = x86_64.
// stage: M2

// expect-error
#switch-start Colour
#default
#switch-end

#switch-start Target
// expect-error
#case(windoze)
#case(unix)
#switch-end

#switch-start Target
#case(unix)
// expect-error
#case(unix)
#switch-end

#switch-start Target
#default
// expect-error
#default
#switch-end

// expect-error
#case(win)

// expect-error
#default

// expect-error
#switch-end

#switch-start Target
#case(linux)
#error "not reached: linux is not the target"
#default
// expect-error
#error "reached: no case matches win"
#switch-end
