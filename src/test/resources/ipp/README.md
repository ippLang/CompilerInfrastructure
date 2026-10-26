# i++ test programs

Every `.ipp` file in this folder is run by `IppSourceFileTest`.

| Folder                  | Meaning                                                                 |
|-------------------------|-------------------------------------------------------------------------|
| `valid/`                | Correct programs. No phase may report an error. Warnings are allowed.   |
| `invalid/lexer/`        | The lexer must report the marked errors.                                |
| `invalid/preprocessor/` | The lexer must succeed; the preprocessor must report the marked errors. |
| `invalid/parser/`       | Lexer and preprocessor must succeed; the parser must report the marked errors. |
| `invalid/analyzer/`     | All earlier phases must succeed; the analyzer must report the marked errors. |

The phases run in this order: lexer → preprocessor → parser → analyzer. Every test compiles for the target
`x86_64-unknown-linux-gnu`, so `#switch-start Target` picks the same branch on every machine.

## Markers

A comment line marks the **next** line:

```
// expect-error
  str s = "abc
```

- `// expect-error` – at least one error on the next line.
- `// expect-warning` – at least one warning on the next line.

The test compares the set of lines: every marked line needs a diagnostic, and no
other line may have one. Several errors on the same line count as one. Warnings are
only compared in files that contain an `// expect-warning` marker.

Where an error is reported:

- unterminated strings, text blocks and character literals: on the line of the opening quote
- a `goto` that breaks a rule: on the line of the `goto`
- a missing `return`: on the line of the function's `fn`
- a duplicate declaration: on the line of the second declaration
- a class that does not implement an abstract or interface method, or that declares an
  abstract method without being abstract: on the line of the class (like `javac`)
- an inheritance cycle: on the line of every class in the cycle
- a cycle between static fields (direct references or `unsafe_static(…)` lists): on the line
  of every field in the cycle
- a static field that reads a later, not constant static field of its own class: on the line
  of the field that reads
- an `#ifdef`, `#ifndef` or `#switch-start` that is never closed: on the line that opens it
- a macro defined twice: on the line of the second `#define`
- a missing `return` in a lambda: on the line of `lambda`

## Programs made of several modules

`programs/valid/<name>/` and `programs/invalid/<name>/` each hold one program: the folder is
the source root, every `.ipp` file inside is one module (`geometry/point.ipp` is the module
`geometry.point`). The markers work the same way, in any of the program's files.

These programs are **not run yet**: `IppSourceFileTest` checks single files, and the frontend
works on one `SourceFile` at a time. They will be added to the test once the frontend can load
and analyze several modules together.

## Phases that do not exist yet

As long as a phase still throws `UnsupportedOperationException("TODO: …")`, its tests
are reported as skipped instead of failed. They run automatically once the phase is
implemented.

While the preprocessor is a stub, files **without** any directive skip it and go straight to the
parser, so the parser can be tested first. Files with directives are skipped in the parser and
analyzer phases until the preprocessor exists.
