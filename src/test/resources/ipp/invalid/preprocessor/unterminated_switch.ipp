// A #switch-start without #switch-end: the error is on the line that opens it (spec 16).
// stage: M2
// expect-error
#switch-start Target
#case(unix)
fn f() { }
