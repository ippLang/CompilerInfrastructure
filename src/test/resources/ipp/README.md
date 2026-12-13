# i++ test programs

**Purpose:** This file describes the `.ipp` test programs in this folder and how `IppSourceFileTest` runs them.
**Binding force:** descriptive. The language i++ is defined only by the spec
(`src/main/java/org/example/compiler/frontend/ipp/ipp-Specification.md`, *the spec*). The order of the work and
the rules of the test framework come from the design
(`docs/superpowers/specs/2026-10-28-ipp-reference-compiler-design.md`, *the design*). If this file contradicts
the spec or the design, the spec or the design is right.

**Clarification:** The rules for which line a diagnostic is reported on and how the parser handles follow-on errors
stand in spec 20 (*Diagnostics*). If this file contradicts the spec, the spec applies.

Every `.ipp` file in this folder is run by `IppSourceFileTest`, except the files under `programs/` (see the
section *Programs made of several modules*) and under `run/` (see the section *End-to-end programs*).

| Folder                  | Meaning                                                                        |
|-------------------------|--------------------------------------------------------------------------------|
| `valid/`                | Correct programs. No phase may report an error. Warnings and infos are allowed. |
| `invalid/lexer/`        | The lexer must report the marked errors.                                       |
| `invalid/preprocessor/` | The lexer must succeed; the preprocessor must report the marked errors.        |
| `invalid/parser/`       | Lexer and preprocessor must succeed; the parser must report the marked errors. |
| `invalid/analyzer/`     | All earlier phases must succeed; the analyzer must report the marked errors.   |
| `programs/`             | Programs made of several modules (not run yet, see below).                     |
| `run/`                  | End-to-end programs that are translated and run (not run yet, see below).      |

The phases run in this order: lexer, preprocessor, parser, analyzer. Every phase test compiles for the target
`Target` = `win`, `Arch` = `x86_64` (spec 16.2; the target triple is `x86_64-pc-windows-msvc`), so that
`#switch-start Target` picks the same branch on every machine.

**Clarification:** The test files are written for this target. In a `#switch-start Target` block, the branch
`#case(win)` matches; the branches `#case(unix)` and `#case(linux)` do not match.

## Stages

The design (section 5) builds the compiler in stages. A *stage* is the letter `M` followed by a number from 0 to
12 (both included) without leading zeros: `M0`, `M1`, up to `M12`.

**Clarification:** `M13`, `m1` and `M01` are not stages. A stage with a space before or after it is not a stage
either, except in `current-stage.txt` (see below).

### The current stage

The file `src/test/resources/ipp/current-stage.txt` holds the *current stage*: one stage on its own line, for
example:

```
M0
```

Whitespace around the stage in this file (everything that Java's `String.strip()` removes, for example spaces
and line breaks) is ignored. A test that needs the current stage fails if the file is missing or does not hold a
stage.

### The stage of a `.ipp` file

Every `.ipp` file names its stage in its header comment with the line `// stage: M<n>`, where `M<n>` is a
stage. The stage of a file is the latest stage of all language features the file uses, according to the table
in the design (section 5).

- The *header comment* is every line from the start of the file up to, but not including, the first line that
  is neither empty nor (after removing the whitespace at its start and end, as Java's `String.strip()` does) a
  line starting with `//`.
- The header comment contains exactly one line that starts with `// stage: ` (after removing the whitespace at its
  start and end, as Java's `String.strip()` does). Exactly one space follows the colon. The rest of that line is the stage.
- If the line is missing, appears twice, or its rest is not a stage, the test of the file fails. It is not
  skipped.

Valid header:

```
// Feature: casts (spec 4.1)
// stage: M4

fn f() { }
```

Invalid headers:

```
// Feature: casts (spec 4.1)      // error: no stage line

fn f() { }
```

```
fn f() { }
// stage: M4                      // error: below the first line of code, so not in the header comment
```

```
// stage: M4
// stage: M5                      // error: two stage lines
```

Only the code that remains after the preprocessor for the target `Target` = `win`, `Arch` = `x86_64` counts.
A language feature that is written only in a branch the preprocessor drops (for example `#case(unix)`) does not
count for the stage of the file. If the preprocessing ends with an error, the code that the preprocessor has kept
up to that point counts.

Example: the file below has the stage `M4`. The function `f` counts (functions are stage `M4`); the function in
the branch `#case(unix)` is dropped for the target `win`, so the `@fn` in it (stage `M9`) does not count.

```
// stage: M4
#switch-start Target
#case(win)
fn f() { }
#case(unix)
fn g(@fn (i32) h) { }
#switch-end
```

Counterexample: the same file with `// stage: M9` is wrong, because the `@fn` is in a dropped branch.

```
// stage: M9                      // error: the latest stage of the remaining code is M4
#switch-start Target
#case(win)
fn f() { }
#case(unix)
fn g(@fn (i32) h) { }
#switch-end
```

**Clarification:** The line `// stage: M<n>` is a normal comment for every phase of the compiler. It is not a
marker in the sense of the section *Markers*.

### Files under `programs/`

Every file of a program carries its own `// stage:` line. The stage of such a file is at least `M7`, because a
program made of several modules needs modules (design, section 5, row `M7`). For the program as a whole, the
latest stage of its files counts.

Example: `programs/valid/geometry/main.ipp` and `programs/valid/geometry/geometry/point.ipp` both carry
`// stage: M7`. The program has the stage `M7`.

Counterexample: a file under `programs/` with a stage earlier than `M7`.

```
// Module util
// stage: M4                      // error: a file under programs/ has at least the stage M7
export fn i32 visible() {
  return 1;
}
```

### Stages of Java tests

A Java test class or test method may carry the annotation `@Stage("M<n>")` (from
`org.example.compiler.testing.Stage`). The test is disabled when the stage of its class or the stage of its
method is later than the current stage. The reason shown is `stage M<n> is later than current stage M<c>`,
where `M<c>` is the current stage. A test without `@Stage` always runs.

Example: with the current stage `M0`, the class `IppLexerTest` (annotated `@Stage("M1")`) is disabled. With the
current stage `M1` it runs.

Counterexample: a test that must wait for stage `M3` but has no annotation. It runs in every stage, so it fails
as soon as the feature is missing.

```
@Test
void parsesMain() { … }           // error: no @Stage("M3"), so it runs (and fails) in stages M0 to M2
```

### Which phase tests run

`IppSourceFileTest` reads the stage of the file before every phase. This way a missing stage line fails the test
also in a phase that is skipped.

- The lexer phase runs for every file when the current stage is `M1` or later. The preprocessor phase runs for
  every file when the current stage is `M2` or later.
- In every other case, and always in the parser and analyzer phases, the test of a file is skipped when the
  stage of the file is later than the current stage. The reason is
  `stage M<d> is later than current stage M<c>`, where `M<d>` is the stage of the file and `M<c>` is the current
  stage.

Example: the current stage is `M1` and the file `valid/arrays.ipp` has the stage `M12`. The test of its lexer
phase runs. The tests of its preprocessor, parser and analyzer phases are skipped with the reason
`stage M12 is later than current stage M1`.

Counterexample: the current stage is `M2` and the file has the stage `M12`. The preprocessor test runs as well,
so skipping it is wrong.

**Clarification:** With the current stage `M1`, the lexer test of a file with the stage `M12` runs. Only the
parser and analyzer tests of that file wait for the stage `M12`.

**Clarification:** With the current stage `M0`, every phase test of every file is skipped, because every file
has the stage `M1` or later.

### Reasons for skipping a test

A test is skipped only for one of these reasons (design, section 5, *Was "grün" heißt*):

1. The stage of the file or of the Java test is later than the current stage.
2. A phase before the tested phase reports errors in an `invalid/` file: the failure belongs to that earlier
   phase and shows up in its own tests.
3. The tested phase still throws `UnsupportedOperationException("TODO: …")` (see the section *Phases that do
   not exist yet*).

Example: the current stage is `M3`, the file has the stage `M5`; its parser test is skipped because of reason 1.

Counterexample: the current stage is `M5` and the file has the stage `M5`; its parser test is not skipped for
reason 1, because the stage of the file is not later than the current stage. Reasons 2 and 3 can still skip it.

## Markers

A comment line marks the **next** line:

```
// expect-error
  str s = "abc
```

- `// expect-error`: at least one error is reported on the next line.
- `// expect-warning`: at least one warning is reported on the next line.
- `// expect-info`: at least one info is reported on the next line.

A line is a marker when, after removing the whitespace at its start and end (as Java's `String.strip()` does),
it starts with `// expect-error`, `// expect-warning` or `// expect-info`. The test reads the lines as text. A marker
line therefore also counts when it stands inside a block comment (spec 2.1). This is the only way to mark the line
on which a block comment ends, because the line before it belongs to the comment:

```
#define X 1 /* the line break in this comment ends the directive
// expect-error
   */ + 2
```

The test compares the set of lines: every marked line needs a diagnostic, and no other line may have one.
Several diagnostics of the same kind on the same line count as one. Warnings are only compared in files that contain an
`// expect-warning` marker. Checking `// expect-info` in `IppSourceFileTest` is not implemented yet in stage `M0`;
once implemented, infos are only compared in files that contain an `// expect-info` marker, and an info may stand alone
without a preceding error or warning (spec 20).

Example that passes: the error is on the marked line.

```
// expect-error
  i32 e = 1 € 2;
```

Example that fails: the error is on a line without a marker.

```
  i32 e = 1 € 2;     // error: the lexer reports an error here, but the line has no marker
```

## Where an error is reported

Spec 20.1 (*Where Diagnostics Are Reported*) defines the line on which multi-line and cross-construct diagnostics are
reported (for example: on the opening quote of an unterminated string, text block, or character literal; on `/*` for an
unterminated block comment; on `goto`; on `fn` for a missing `return`; on `lambda`; on the second declaration of a
duplicate name; on the opening line of an unclosed `#ifdef`/`#ifndef`/`#switch-start`; on the second `#define`; on the
line where the macro is used for diagnostics (errors, warnings, and infos) in expanded macro tokens, which also names
the definition line; on `DLL_PATH` or `import_from` for native library errors; and on `import` or the module's own
declaration for module import errors).

For single-file phase tests (`valid/` and `invalid/`), `IppSourceFileTest` runs one `.ipp` file at a time, and any
relative `DLL_PATH` folder path (spec 15) is resolved relative to the folder that contains that test file.

Example: the duplicate declaration is reported on the line of the second `x`.

```
fn f() {
  i32 x = 1;
// expect-error
  i32 x = 2;
}
```

Counterexample: the marker is on the line of the first `x`, so the test fails.

```
fn f() {
// expect-error
  i32 x = 1;     // error: the diagnostic is not reported on this line
  i32 x = 2;
}
```

### Follow-on errors of the parser

As spec 20.2 (*Follow-On Errors of the Parser*) defines: after reporting a syntax error at a token, the parser skips
tokens starting from that token up to and including the next `;`, or up to right before the next `}`, whichever comes
first (inside a block, `}` is not skipped and closes that block; outside blocks this is not fixed yet, spec 20.2).
The parser does not report another syntax error until it reads a `;` or `}` that it did **not** skip (the `;` skipped
during recovery does not end this suppression).

Therefore, `invalid/parser/` files mark only the syntax errors that are actually reported, and separate consecutive
syntax errors with a valid `;`-terminated declaration or statement (or a closing `}`).

## Programs made of several modules

`programs/valid/<name>/` and `programs/invalid/<name>/` each hold one program: the folder is the source root,
and every `.ipp` file inside is one module (`geometry/point.ipp` is the module `geometry.point`). The markers
work the same way, in any of the files of the program.

These programs are **not run yet**: `IppSourceFileTest` checks single files, and the frontend works on one
`SourceFile` at a time. The design (section 7) lets `IppSourceFileTest` take them in from stage `M7` on, once the
frontend can load and analyze several modules together.

## End-to-end programs

The design (section 7) defines the folder `run/`: a file `run/<name>.ipp` is a program of one module, a folder
`run/<name>/` a program of several modules. Such a program is translated into an executable file and run; its exit
code and its standard output are compared with the markers `// expect-exit: <n>` and `// expect-output: <text>`, as
section 7 of the design says (`<n>` and `<text>` are placeholders). The markers `// expect-error`,
`// expect-warning` and `// expect-info` do not appear there, and warnings and infos are not compared. Every file
carries its `// stage:` line like every other `.ipp` file.

These programs are **not run yet**: no test reads the folder `run/` until the end-to-end test framework exists
(design, section 7: every end-to-end test runs from stage `M3` on).

## Phases that do not exist yet

As long as a phase still throws `UnsupportedOperationException("TODO: …")`, its tests are reported as skipped
instead of failed. They run automatically once the phase is implemented.

While the preprocessor is a stub, files **without** any directive skip it and go straight to the parser, so the
parser can be tested first. Files **with** directives are skipped in the parser and analyzer phases until the
preprocessor exists.
