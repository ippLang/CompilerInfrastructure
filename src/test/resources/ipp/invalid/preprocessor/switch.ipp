// Errors in #switch-start … #switch-end (spec 16). The tests compile for x86_64-unknown-linux-gnu.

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

// expect-error
#case(win)

// expect-error
#default

// expect-error
#switch-end

#switch-start Target
#case(win)
#error "not reached: win is not the target"
#default
// expect-error
#error "reached: no case matches linux"
#switch-end
