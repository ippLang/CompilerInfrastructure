// A #switch-start without #switch-end: the error is on the line that opens it (spec 16).
// expect-error
#switch-start Target
#case(unix)
fn f() { }
