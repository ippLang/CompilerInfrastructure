# i++ – Language Specification, Version 1 (Draft)

> **Purpose:** This file is the language specification of i++. It defines which source texts are i++ programs,
> which of them the compiler accepts, and what a program does when it runs.
>
> **Binding force:** binding. This file is the only binding text about the language i++. Every other text about
> i++ is either descriptive (the language guide in the folder `guide/` next to this file, the READMEs) or a
> working document (the design, the work plan and the list of open questions in the folder `docs/superpowers/` of
> the repository). Where another text, a test or the compiler contradicts this specification, this specification
> applies.
>
> **Clarification:** In tables, `\|` stands for the single character `|` (vertical bar). The backslash is not part
> of it; Markdown needs it only because a plain `|` would end the table cell. `\|\|` in a table is therefore the
> operator `||`.

## 0. Terms

This section explains the fixed formulations in which the rules of this specification are written (0.1),
defines technical terms and names the sections that define the others (0.2), explains the notation of this
specification (0.3) and says how its sections are numbered (0.4). Every technical term has exactly one meaning
in this specification.

### 0.1 Fixed Formulations

Rules are written only with the following formulations or as descriptive sentences in the present tense (see
below the list):

- *must* / *must not*: a requirement on the program. A sentence with *must* or *must not* names, in the same
  sentence, the consequence of a violation: "…; otherwise it is an error" or "…; otherwise the behaviour is
  undefined".
- *may*: allowed, but not required.
- *is an error*: the compiler rejects the program.
- *gives a warning*: the compiler reports a warning and translates the program.
- *gives an info*: the compiler reports an info and translates the program.
- *stops the program with a runtime error*: the running program writes a message to the standard error output
  and ends with exit code 70. When writing this message fails, the program ends with exit code 70 without a
  message. The cases in which this happens are listed under *runtime error* (0.2).
- *is undefined behaviour*: from the moment this happens, this specification fixes nothing more about the
  program. Output that the program has written before stays written. "The behaviour is undefined" means the
  same.
- *is unspecified*: the behaviour is one of several permitted possibilities, and this specification does not fix
  which one. A program cannot rely on any one of them.
- *is not fixed yet*: an open question of this specification. This specification does not yet say what holds in
  the case named, not even which possibilities are permitted, so a program cannot rely on any behaviour in that
  case. Such a sentence is replaced by a rule once the question is decided. It is not the same as *is
  unspecified*.

Descriptive sentences in the present tense, such as "Overflow wraps around", also fix behaviour. The words
*usually*, *normally* and *should* are not used in rules.

**Clarification:** In rules, the noun *error* without a qualifier always means an error in the sense of *is an
error*: the compiler finds it while it translates the program. A runtime error (0.2) is not an error in this
sense. Fixed names that contain the word, such as *standard error output*, *runtime error* and the directive
`#error`, are not meant.

**Clarification:** Neither a warning nor an info alone makes the compiler reject a program. A program that has
warnings or infos, or both, but no error is translated. An info may stand alone without a preceding error or warning.

### 0.2 Terms

**Programs and modules**

- **compile time**: the time during which the compiler translates a program.
- **runtime**: the time during which the translated program runs.
- **program**: the modules that the compiler translates together into one executable file. At runtime, *the
  program* is this executable file while it runs.
- **module**: a single `.ipp` file. Section 12 says how a module is named and how modules use each other's
  declarations.
- **package**: a folder of modules. A package contains only the modules directly in its folder, not the modules
  in its subfolders (section 12.1).
- **source folder**: the folder that the compiler is given when it translates a program. The names of the
  modules in it are formed relative to it (section 12.1). How the compiler is given the source folder is not
  part of this specification.
- **standard library**: the modules in the standard library folder and its subfolders. By default this is the
  folder that is installed together with the compiler; the compiler can instead be given another folder. How
  the compiler is given this folder is not part of this specification.
- **top level**: the part of a module that is outside every function, class and interface. Section 5.1 says what
  may stand there. A `const` declared at the top level is a **global constant**.

**Values and types**

- **object**: an instance of a class. `new` creates objects (section 10.1). Arrays and `str` values are not
  objects.
- **object reference**: a value that points to an object, to an array or to a `str`, or that is `null`. A
  variable, constant, field, parameter, array element or return value holds an object reference when its type is
  a class, an interface or `str`, or when its type is an array type written without a length (`T[]`, where `T`
  is a placeholder for the element type) and there is no array whose memory belongs to it.
- **owned array**: an array whose memory belongs to a variable, constant or field (for an instance field: one
  such array per object), as opposed to an array that `new` creates. Examples: `u8[256] b;`,
  `i32[] s = {1, 2, 3};` and `u8[] t = u8"…";` each declare an owned array. Section 8 says which declarations
  declare an owned array and how long its memory exists.
- **reference parameter**: a parameter whose type begins with `&`, such as `a` in `fn swap(&i32 a, &i32 b)`.
  Section 13.1 says what it stands for and which arguments it takes.
- **starting value**: the expression after `=` in the declaration of a variable, a constant or a field: `5` in
  `i32 x = 5;`.

**Clarification:** An object reference is not a reference parameter, and a reference parameter is not an object
reference. The word *reference* is used in this specification only as part of these two terms. A pointer (type `@T`,
where `T` is a placeholder for a type) and a function pointer (type `@fn …`) are not object references, although
they can be `null` as well.

**Clarification:** A variable, constant or field for which there is an array whose memory belongs to it (for
an instance field: one such array per object) does not hold an object reference. An object reference can point
to an owned array (section 8).

**Generics**

- **type parameter list**: the list in angle brackets that declares type parameters: `<T>` in `class Box<T>` and
  in `fn <T> T first(T[] a)`. Each name that it declares is a **type parameter**.
- **type argument list**: the list in angle brackets that gives types at a use: `<i32>` in the type `Box<i32>`,
  and `<Circle>` in `unsafe_cast<Circle>(s)`. Each type in it is a **type argument**.
- **variable type list**: a type parameter whose name is followed by `...`, such as `A...` in `<T, A...>` (`A`
  is a placeholder for the name). It stands for a list of types. A parameter or field declared as `A... args`
  (`args` is an example name) has **the type of a variable type list**.

**Running a program**

- **exit code**: the number that the program hands to the operating system when it ends. Section 5.3 says how
  `main` sets it.
- **runtime error**: exactly the following cases are runtime errors. Each of them stops the program with a
  runtime error (0.1): the program writes a message to the standard error output and ends with exit code 70.
  When writing this message fails, the program ends with exit code 70 without a message.
  1. The initialization of `static` fields runs into a cycle at runtime (section 10.6).
  2. There is not enough memory for `new`.
  3. A thread cannot be started.
  4. A write that a built-in function (section 17) or a function of the standard library performs fails. This
     holds for every output: the standard output, the standard error output and, if the standard library writes
     files, files.
  5. The stack of a thread is not large enough, for example because a function calls itself without end.
  6. The value of the selector of a `switch` is `null`, and the `switch` has no `case null` (section 6.4), also
     when it has a `default` clause.

  **Clarification:** The whole program ends, not only the thread in which the runtime error happens. A runtime
  error is not an error in the sense of *is an error* (0.1): the compiler translates the program, and the
  runtime error happens only when the running program reaches such a case.

  **Clarification:** Section 10.6 (*Cycles at runtime*) says which cases are case 1. When a `static` field is
  read before it gets its value (section 10.6, *Reading before the line*) and the read is not a use of its class
  outside the body of that class (section 10.6, *Terms*), that is not a cycle in the sense of case 1 and not a
  runtime error. Threads that wait for each other in a circle while classes are being initialized (section 10.6,
  *Other threads*) are not a runtime error either: the program does not end by itself.

  **Clarification:** Case 4 covers only writes that a built-in function or a function of the standard library
  performs, however that function performs them, also when it calls a function bound with `import_from` for the
  write. A function bound with `import_from` (section 15) is not a function of the standard library in the sense
  of case 4, also when a module of the standard library binds it and passes it on with `export`. When a module
  outside the standard library calls a function bound with `import_from` and the write that this function
  performs fails, that is not a runtime error: the program gets the return value of that function.

**Terms defined in other sections.** The following terms are defined in the section named next to them:

| Term                                               | Section |
|----------------------------------------------------|---------|
| line break                                         | 1       |
| token, literal                                     | 2       |
| whitespace, comment, line comment, block comment   | 2.1     |
| identifier, letter                                 | 2.2     |
| keyword                                            | 2.3     |
| decimal literal, digit part                        | 2.4     |
| character literal                                  | 2.6     |
| string literal, regular string literal, text block | 2.7     |
| escape sequence                                    | 2.8     |
| directive name                                     | 2.10    |
| integer type, signed integer type, unsigned integer type, floating-point type | 3 |
| implicit conversion, cast                          | 4.1     |
| branch (of the conditional operator)               | 4.4     |
| local variable, local constant, scope              | 5.1     |
| overloaded, candidate                              | 5.4     |
| block, compound assignment                         | 6       |
| label                                              | 6.1     |
| `defer` statement, deferred statement, pending     | 6.3     |
| `switch` statement, selector, case clause, case value, `default` clause, new form, old form, fall through | 6.4 |
| `match` statement, match condition                 | 6.5     |
| for-each loop, copy form, `&` form                 | 6.6     |
| level (of an operator), outermost operator         | 7.1     |
| postfix part                                       | 7.2     |
| width (of a shift or rotation)                     | 7.5     |
| `switch` expression, `match` expression, result (of a `switch` or `match` expression), `yield` statement | 7.6 |
| array, element, element type, length, heap array, array literal, starting-value literal, zero value | 8 |
| pattern                                            | 8.3     |
| known (length), fixed at compile time              | 8.4     |
| access, null on every path, null on a path         | 8.7     |
| path, condition, condition with a fixed value, condition that may restrict paths, exposed | 8.8 |
| pointer                                            | 9       |
| class, member, field, static field, instance field, method, static method, instance method, constructor, destructor | 10.1 |
| visible (member)                                   | 10.2    |
| superclass, subclass, inheritance cycle, inherited, override, upcast | 10.3 |
| abstract class, abstract method                    | 10.4    |
| interface, interfaces of a class, implement, default method | 10.5 |
| constant starting value, computed at runtime, initialized (class), use (of a class), being initialized, unsynced class, unsynced interface | 10.6 |
| type test, downcast, pattern variable, type pattern | 10.7   |
| `with` block, context object                       | 11      |
| lambda                                             | 13.2    |
| function pointer, target type                      | 13.3    |
| read, write (in section 14)                        | 14.2    |
| data race                                          | 14.4    |
| method lock, named lock, lock list                 | 14.5    |
| system library, folder library, usable (`import_from` symbol) | 15 |
| multi-token delimiters (`#<`, `>#`)                 | 2.10    |
| directive, line directive, inline directive         | 16.1    |
| target information                                 | 16.2    |
| multi-token replacement                            | 16.3    |
| generic class, generic interface, generic function, generic method, generic declaration, constraint, binding | 19 |
| diagnostic                                         | 20      |
| syntax error                                       | 20.2    |

### 0.3 Notation

- "Section 13.1" means section 13.1 of this specification.
- `…` (**one** character, U+2026) stands for any fitting content, in examples and in the text: `u8"…"` is any
  regular string literal with the prefix `u8` (2.7), and in `fn f() { … }` the `…` is any function body. Three
  dots `...` are always i++ code, never a placeholder.
- In i++ code, `<` and `>` are always code. A name in angle brackets, such as `<path>`, is a placeholder only
  in prose.
- When a name in an example is a placeholder, the text says so directly after the example, for example:
  "`class K`, where `K` is a placeholder for a class name".
- Comments in examples mark what an example shows:
  - `// error: …` marks the line because of which the example is an error: the compiler rejects a program that
    contains the example.
  - `// warning: …` marks a line for which the compiler gives a warning.
  - `// info: …` marks a line for which the compiler gives an info.
  - `// output: …` shows what the running program writes as output at this line.
  - `// undefined behaviour` marks a line whose execution is undefined behaviour.

  The text after `error:`, `warning:` and `info:` explains the reason. It is not the message of the compiler.
- A paragraph that begins with **Clarification:** follows a passage that could be misunderstood and says what
  that passage does not mean. It is as binding as the rest of this specification.
- A comparison with another language, such as "as in C", only helps understanding. The rule is always written
  out in full next to it; where the comparison and the written rule differ, the written rule applies.

### 0.4 Section Numbers

- The sections are numbered from 0. A section keeps its number.
- A section that is added to this specification gets the next free number at the end of its parent section:
  one more than the highest number that a section at the same level of that parent has ever had. A new
  top-level section gets one more than the highest top-level number that was ever given. Section 0 is the only
  exception: it stands before section 1.
- A heading without a number inside a section, such as *Initialization* and *unsafe_static* in section 10.6, is
  a part of that section and not a section of its own. It gets no number.
- A number is never given to another section, also not when its section is removed. A section number named in
  a text therefore keeps naming the same section.

Example: if the last subsection of section 9 is 9.4, a new subsection of section 9 gets the number 9.5 and
stands after 9.4, even if its topic would fit better before it.

## 1. Source Files

- Each module (0.2) is one file with the extension `.ipp`. The file must be valid UTF-8; otherwise it is an error.
- If the file begins with the bytes EF BB BF (the byte order mark, the character U+FEFF in UTF-8), these three
  bytes are skipped: they do not belong to the text of the module. Anywhere else, U+FEFF outside a comment and a
  literal is an error (section 2).
- A **line break** in a source file is one of these three character sequences:
  - U+000A (line feed),
  - U+000D directly followed by U+000A (carriage return and line feed); this pair is one line break, not two,
  - U+000D that is not directly followed by U+000A.

  The three forms have the same meaning. No other character is a line break: U+2028 (line separator), U+2029
  (paragraph separator), U+0085 (next line) and U+000C (form feed), for example, are not line breaks.
- Where a line break belongs to the value of a text block (section 2.7), it is the single character U+000A,
  whichever of the three forms the file uses.

Example: the value of `s` contains U+000A between `first` and `second`, also in a file whose line breaks are
U+000D U+000A:

```
str s = """
    first
    second
    """;
```

Counterexamples: a file that contains the byte FF (never valid in UTF-8) is an error. A U+2028 (line separator)
between two declarations is not a line break and not whitespace (2.1); outside a comment and a literal it is an
error (section 2). The same holds for a U+FEFF that is not at the start of the file.

## 2. Lexical Structure

The text of a module is a sequence of tokens, whitespace and comments (2.1). A **token** is one of the following:

- an identifier (2.2) or a keyword (2.3),
- a **literal**: an integer literal (2.4), a floating-point literal (2.5), a character literal (2.6) or a string
  literal (2.7),
- an operator or punctuation token (2.9),
- a directive name, such as `#define`, or one of the delimiter tokens `#<` and `>#` (2.10).

**Longest match.** The text is read from its start to its end. Where `//` or `/*` stands outside a literal and
outside a comment, a comment begins (2.1). At every other position that is not whitespace, the longest token that
begins at this position is formed (except the case that section 2.10 lists as not fixed yet); the next token begins
directly after it. This holds for every kind of token:
`classic` is one identifier and not the keyword `class` followed by `ic`, and `1000` is one integer literal.

```
a+++b                           // the tokens a, ++, +, b
&&&b                            // the tokens &&, &, b
x-->0                           // the tokens x, --, >, 0
....                            // the tokens ... and .
a>>=b                           // the tokens a, >, >=, b: there is no token >> or >>= (2.9)

i32 c = a+++b;                  // error: this is a, ++, +, b, not a, +, ++, b; ++ cannot stand in an expression (section 6)
```

A character that stands outside every comment and every literal and that is neither whitespace nor part of a token
is an error. For example, `` ` `` and `€` are not part of any token. `\` is not part of any token either; outside
a comment and a literal it is an error, except a `\` that continues a line directive (section 16.1) and except the case
inside an inline directive that section 16.1 lists as not fixed yet.

```
i32 a = 1 + 2;                  // the tokens i32, a, =, 1, +, 2 and ;
str s = "` and €";              // inside a literal, ` and € belong to the value

i32 b = 1 ` 2;                  // error: ` is not part of any token
```

### 2.1 Whitespace and Comments

- **Whitespace** is exactly these characters: space (U+0020), tab (U+0009) and line break (section 1). Other space
  characters, such as the no-break space (U+00A0), are not whitespace.
- Any number of whitespace characters and comments may stand between two tokens, before the first token and after
  the last token. Outside literals they have no meaning, except:
  - They separate tokens: `+ =` is the token `+` followed by the token `=`, not the token `+=`. A comment
    separates tokens in the same way: `+/* c */=` is the token `+` followed by the token `=`.
  - A line break ends a line comment. Section 16.1 says where a directive ends.
- A **comment** is a line comment or a block comment:
  - A **line comment** begins with `//` and ends at the end of its line. The line break that ends it does not
    belong to the comment.
  - A **block comment** begins with `/*` and ends with the first `*/` after this `/*`; the `*/` belongs to the
    comment. A block comment may contain line breaks. A block comment that is not closed by `*/` before the end
    of the file is an error.
- Every character of a comment is ignored, also a character that is an error outside a comment; only a line
  break inside a block comment keeps its meaning (the last item of this list). `/*` inside a line comment and `//`
  and `/*` inside a block comment therefore have no meaning.
- `//` and `/*` inside a character literal, a string literal or a text block do not begin a comment.
- A line break inside a block comment is a line break (section 1) like every other line break. Where section
  16.1 says that a line directive ends at the end of its line, a line break inside a block comment is such an end of
  line.

**Clarification:** Block comments do not nest. `/* a /* b */ c */` is the block comment `/* a /* b */`, followed
by the tokens `c`, `*` and `/`. In `/*/`, the `*` belongs to the `/*` and not to a `*/`, so `/*/` does not close
the block comment it begins; `/**/` is a complete block comment.

**Clarification:** A block comment that begins in a line directive and contains a line break does not continue the
directive on the next line. In `#define X 1 /* a`, followed by a line break and ` b */ + 2`, the line directive ends at
the line break inside the comment: `X` is defined as `1`, and `+ 2` is ordinary code on the next line. When a
block comment ends before the name of a line directive on the line of that directive, the directive name is still the
first token on its line (section 16.1), so the line is a directive, also when the comment begins on an earlier
line: `/* c */ #define Y 2` is a directive, and so is `#define Z 3` in `/* a`, followed by a line break and
`b */ #define Z 3`.

```
// a line comment on a line of its own
/* a block comment
   over several lines */
i32   a   =   1 ;              // extra whitespace between tokens changes nothing
i32 b =
    2;                         // a declaration may span several lines
i32 /* between tokens */ c = 3;
i32 d = 4;                     /* € and ` are ignored in a comment, and so are // and /* */
str s = "// no comment";       // inside a string literal, // does not begin a comment
str t = "/* no comment */";    // inside a string literal, /* does not begin a comment
#define ONE 1 /* the line break in this comment ends the directive,
                 so ONE is defined as 1 */ i32 e = ONE + 2;

c + = 2;                       // error: + and = are two tokens, so this is not the statement c += 2;
i32 f = 1 /* a /* b */ + 2 */; // error: the comment ends at the first */, so the tokens + 2 * / follow
#define TWO 2 /* the line break in this comment ends the directive
   */ + 2                      // error: + 2 does not belong to the definition of TWO and is not a statement
```

Counterexample: a file whose last line is `i32 g = 5; /* not closed` is an error, because the block comment is not
closed by `*/` before the end of the file.

### 2.2 Identifiers

- An **identifier** begins with a letter or `_`. Any number of letters, digits and `_` may follow.
- A **letter** is a character of the Unicode general category L (Lu, Ll, Lt, Lm or Lo), for example `a`, `Z`,
  `ä`, `ß` or `é`. Combining characters (Unicode general category M), such as U+0308, are not letters.
- The digits in an identifier are exactly the characters `0` to `9` (both included). Other Unicode digits, such as
  U+0663 (Arabic-Indic digit three), are not digits.
- Two identifiers are the same identifier exactly when they consist of the same characters in the same order. The
  compiler does not apply a Unicode normalization: `größe` written with `ö` (U+00F6) and `größe` written with `o`
  followed by U+0308 are different texts, and the second one is an error, because U+0308 is not a letter.
- A keyword (2.3) is never an identifier: where the program needs an identifier, a keyword is an error. A word
  that contains a keyword only as a part, such as `classic`, `deleted` or `unsafe_casting`, is an identifier
  (longest match, section 2).

```
i32 counter = 0;
i32 _tmp2 = 1;                 // begins with _, digits may follow
i32 größe = 2;                 // ö and ß are letters
i32 _ = 3;                     // _ alone is an identifier
i32 _1000 = 4;                 // begins with _, so it is an identifier and not an integer literal
i32 classic = 5;               // contains the keyword class only as a part

i32 price€ = 6;                // error: € is not a letter
i32 delete = 7;                // error: delete is a keyword
```

### 2.3 Keywords

A **keyword** is one of the following words; whether `when` is a keyword as well is not fixed yet (below). Each
keyword is one token. The groups only help reading; they do not restrict where a keyword may stand.

| Group                 | Keywords                                                                                               |
|-----------------------|--------------------------------------------------------------------------------------------------------|
| declarations          | `fn`, `const`                                                                                          |
| statements            | `return`, `if`, `else`, `while`, `for`, `break`, `continue`, `goto`, `defer`, `switch`, `case`, `default`, `yield`, `match` |
| values                | `true`, `false`, `null`                                                                                |
| classes and objects   | `class`, `new`, `delete`, `this`, `with`, `as`, `extends`, `implements`, `interface`, `abstract`, `final`, `override`, `super`, `static`, `unsafe_static`, `unsynced` |
| casts and type tests  | `cast`, `unsafe_cast`, `instanceof`                                                                    |
| modules               | `import`, `export`, `protected`, `from`                                                        |
| functions and threads | `ref`, `lambda`, `synchronized`, `volatile`, `threadlocker`                                            |
| generics              | `primitive_type`, `primitive_num`                                                                      |
| native libraries      | `DLL_PATH`, `import_from`                                                                              |
| types                 | `i8`, `i16`, `i32`, `i64`, `u8`, `u16`, `u32`, `u64`, `f32`, `f64`, `chr`, `bool`, `str`              |

- Keywords are case-sensitive: `DLL_PATH` and `delete` are keywords, `dll_path` and `Delete` are identifiers.
- A keyword is never an identifier (2.2).
- `when` does not stand in the table above. It has a fixed place after a type pattern in a `switch` (section 10.7).
  Whether `when` is a keyword, and with it whether `i32 when = 1;` is allowed, is not fixed yet.

```
fn i32 add(i32 a, i32 b) { return a + b; }   // fn, i32 and return are keywords
i32 Delete = 1;                // Delete is an identifier: keywords are case-sensitive
i32 deleted = 2;               // contains delete only as a part, so it is an identifier
i32 matched = 6;               // contains match only as a part, so it is an identifier

i32 ref = 3;                   // error: ref is a keyword
i32 primitive_num = 4;         // error: primitive_num is a keyword
i32 defer = 5;                 // error: defer is a keyword
i32 yield = 7;                 // error: yield is a keyword
```

### 2.4 Integer Literals

| Form        | Prefix | Digits                                                  | Example  | Value |
|-------------|--------|---------------------------------------------------------|----------|-------|
| decimal     | none   | `0` to `9`                                              | `1234`   | 1234  |
| hexadecimal | `0x`   | `0` to `9`, `a` to `f` and `A` to `F` for the values 10 to 15 (`a` and `A` are 10, `f` and `F` are 15) | `0xFF`   | 255   |
| binary      | `0b`   | `0`, `1`                                                | `0b1010` | 10    |
| octal       | `0o`   | `0` to `7`                                              | `0o17`   | 15    |

The ranges of digits in this table include both ends.

- The prefixes are written in lower case only. `0XFF`, `0B1` and `0O7` are errors.
- A prefix must be followed by at least one digit of its form; otherwise it is an error: `0x` and `0b` alone are
  errors.
- A leading `0` has no special meaning: `017` is the decimal literal 17.
- There are no negative literals: in `-128` the `-` is an operator (section 4.2).

**End of a number literal.** An integer literal or floating-point literal (2.5) ends before the first character
that cannot belong to it. If this character is a letter (2.2), a digit or `.`, that is an error. Examples of this
error: `2fast`, `0b12` (`2` is not a binary digit), `0o78`, `0xFFg`, `3.x`, `1.5.3`, `1fx`, `0b1f` (the suffix `f`
belongs only to decimal literals, 2.5) and `1E5` (the exponent is written with a lower case `e`, 2.5).

**Clarification:** `0x1f` is the hexadecimal literal 31: there, `f` is a hexadecimal digit, not the suffix `f`.

**The separator `_`.** `_` may stand in an integer literal as a separator. It does not change the value: `1_000`
is 1000.

- In every integer literal, `_` stands only directly between two digits; otherwise it is an error. Therefore `_`
  cannot stand directly after the prefix (`0x_FF`), at the end (`100_`) or next to another `_` (`1__000`,
  `0xF__F`).
- In a hexadecimal, binary or octal literal, this is the only rule for `_`: `0xF_FFF` and `0b1_0_1` are allowed.
- In a decimal integer literal, the rule for decimal literals below applies as well.

**Clarification:** `_1000` begins with `_` and is therefore an identifier (2.2), not an integer literal.

**Decimal literals.** A **decimal literal** is an integer literal without a prefix, or a floating-point literal
(2.5). Its digits form up to three **digit parts**:

- the digits before the point (there are none in a literal that begins with the point); in a literal without a
  point, the digits before the exponent or before the suffix `f`, or all digits if there is neither,
- the digits after the point,
- the digits of the exponent (2.5), without the sign before them.

In a decimal literal, `_` stands only directly between two digits of the same digit part, and only at a group
boundary:

- in the part before the point and in the exponent: the number of digits to the right of the `_`, up to the end
  of the digit part, is 3, 6, 9 or a larger multiple of 3;
- in the part after the point: the number of digits to the left of the `_`, up to the point, is 3, 6, 9 or a
  larger multiple of 3.

`_` does not count as a digit. A `_` that breaks this rule is an error. Not every group boundary needs a `_`:
`1000_000` is allowed.

```
i32 x1 = 1_000;                // 3 digits to the right of _
i32 x2 = 1_000_000;
i32 x3 = 1000_000;             // not every group boundary needs a _
i32 x4 = 1_000000;             // 6 digits to the right of _
i32 x5 = 0xF_FFF;              // hexadecimal: _ between any two digits
i32 x6 = 0xff;                 // hexadecimal digits in lower case
f64 x7 = 0.000_1;              // 3 digits to the left of _, up to the point
f64 x8 = 1_000.000_1;
f32 x9 = 1_000f;               // the suffix f is not a digit
f64 x10 = 1e0_100;             // exponent: 3 digits to the right of _

i32 y1 = 10_0;                 // error: 1 digit to the right of _
i32 y2 = 1_0000;               // error: 4 digits to the right of _
i32 y3 = 100_;                 // error: _ at the end
i32 y4 = 0x_FF;                // error: _ directly after the prefix
i32 y5 = 1__000;               // error: _ next to another _
f64 y6 = 0._1;                 // error: _ directly after the point
f64 y7 = 1_000_.5;             // error: _ directly before the point
f64 y8 = 0.00_01;              // error: 2 digits to the left of _, up to the point
f64 y9 = 1e1_00;               // error: 2 digits to the right of _ in the exponent
i32 y10 = 0XFF;                // error: the prefix is written in lower case
i32 y11 = 2fast;               // error: a letter directly after an integer literal
```

### 2.5 Floating-Point Literals

A floating-point literal has one of these two forms:

- **Form 1:** digits (the part before the point), then optionally the point `.` followed by zero or more digits
  (the part after the point), then optionally an exponent, then optionally the suffix `f`. It has at least one of
  the point, the exponent and the suffix `f`; digits alone are an integer literal (2.4).
- **Form 2:** the point `.` followed by one or more digits (the part after the point), then optionally an
  exponent, then optionally the suffix `f`.

The **exponent** is the letter `e`, optionally followed by `+` or `-`, followed by one or more digits. An `e`
without digits after it (and after its sign) is an error: `1e` and `1e+` are errors. A floating-point literal is
always written in decimal: there are no hexadecimal, binary or octal floating-point literals. The letters `e` and
`f` are written in lower case only: `1E5` and `1F` are errors (2.4, *End of a number literal*).

| Form            | Examples                                  | Type  |
|-----------------|-------------------------------------------|-------|
| with point      | `3.14`, `3.`, `.5`                        | `f64` |
| with exponent   | `1.5e10`, `2e-3`, `1e+5`, `3.e5`, `.5e3`  | `f64` |
| with suffix `f` | `3.14f`, `1f`, `3.f`, `1.5e3f`, `.5f`     | `f32` |

- With the suffix `f` the type is `f32`, without it `f64`.
- The exact value of the literal is the decimal number that the part before the point and the part after the point
  form, multiplied by 10 to the power of the exponent. A missing part counts as 0: `3.` is 3.0 and `.5` is 0.5.
  `1e+5` is the same as `1e5`.
- The value of the literal is the exact value rounded to its type (`f64` or `f32`) by the rounding
  roundTiesToEven of IEEE 754: to the nearest value of the type; if two values of the type are equally near, to the
  one whose lowest bit of the significand is 0. As in IEEE 754, an exact value whose magnitude is at least the
  largest finite value of the type plus half a unit in the last place of that largest value rounds to infinity.
- A literal whose value rounds to infinity is an error: `1e999` and `1e39f` are errors.
- A literal that is too small for its type is not an error. It is rounded in the same way to the nearest value of
  the type; that can be a subnormal value or 0: `5e-324` is the smallest positive subnormal `f64` value, and
  `1e-999` is 0.0.
- The point may be directly followed by `e` or by `f`: `3.e5` is the same as `3.0e5`, and `3.f` is the `f32`
  literal 3.0.
- `_` follows the rules for decimal literals (2.4).

**Clarification:** A literal of form 2 begins with the point only when a digit follows the point directly. `.`
followed by anything else is the token `.` (2.9): in `a.b` the `.` is the token `.`, and `....` is the tokens `...`
and `.`.

```
f64 a = 3.14;
f64 b = 3.;                    // 3.0
f64 c = .5;                    // 0.5
f64 d = 1.5e10;                // 1.5 times 10 to the power of 10
f64 g = 2e-3;                  // 0.002
f64 h = 1e+5;                  // the same as 1e5
f64 k = 3.e5;                  // the same as 3.0e5
f32 m = 3.f;                   // the f32 literal 3.0
f32 n = 1f;                    // the f32 literal 1.0
f64 p = 1e-999;                // too small for f64: rounded to 0.0, not an error

f64 q = 3._;                   // error: _ directly after the point
f64 r = 1e999;                 // error: infinite after rounding
f64 s = 1E5;                   // error: the exponent is written with a lower case e
```

### 2.6 Character Literals

- A **character literal** is one character or one escape sequence (2.8) between two single quotes `'`. Its type is
  `chr`. Its value is one UTF-16 code unit.
- The character must be a single UTF-16 code unit, that is, a character from U+0000 to U+FFFF (both included);
  otherwise it is an error. Most emoji, for example, lie above U+FFFF.
- An empty character literal `''`, two or more characters or escape sequences between the quotes, and a character
  literal without its closing `'` are errors.
- A character literal must not contain a line break; otherwise it is an error.
- A `'` inside a character literal is written as the escape sequence `\'`. A `"` may stand without `\`.

```
chr a = 'A';
chr b = 'ä';
chr c = '\n';                  // an escape sequence
chr d = '\u20AC';              // €, written as an escape sequence
chr e = '"';
chr f = '\'';

chr g = '';                    // error: no character
chr h = 'ab';                  // error: two characters
chr i = '😀';                  // error: above U+FFFF, it needs two UTF-16 code units
chr j = ''';                   // error: ' must be written as \'
```

### 2.7 String Literals

| Form            | Type   | Value                                                       |
|-----------------|--------|-------------------------------------------------------------|
| `"…"`           | `str`  | the characters as UTF-16 code units                         |
| `u8"…"`         | `u8[]` | the characters as UTF-8 bytes, 1 to 4 bytes per character   |
| `"""` … `"""`   | `str`  | text block, the characters as UTF-16 code units             |
| `u8"""` … `"""` | `u8[]` | text block, the characters as UTF-8 bytes                   |

The first two forms are **regular string literals**, the last two are **text blocks**. All four are string
literals. In all four forms, each escape sequence (2.8) stands for the character it describes.

- `u8` and the `"` after it stand directly next to each other. `u8 "…"`, with whitespace in between, is the
  keyword `u8` followed by a regular string literal of type `str`.
- A `"` inside a regular string literal is written as the escape sequence `\"`. A `"` without `\` ends the
  literal.

**Regular string literals.**

- A regular string literal must not contain a line break, except directly after a `\` (line continuation, 2.8);
  otherwise it is an error. A regular string literal that is not closed by `"` before the end of its line is
  therefore an error, also at the end of the file.
- In a line continuation, the `\`, the line break and all spaces and tabs at the start of the next line do not
  belong to the value.

```
str a = "Hello";
str b = "Hello \
         World";               // the value is "Hello World"
u8[] c = u8"äb";               // the 3 bytes C3 A4 62
str q = "She said \"hi\".";    // She said "hi".

str d = "Hello
World";                        // error: a line break without \ in a regular string literal
str e = "She said "hi".";      // error: the second " ends the literal; then hi and "." follow
```

**Text blocks.**

- A text block begins with `"""` or `u8"""`. Between this opening `"""` and the end of its line there must be
  nothing but spaces and tabs; otherwise it is an error.
- The text block ends at the next `"""` that does not belong to an escape sequence. A single `"` and two `""` in a
  row belong to the value. `\"""` is the escape sequence `\"` followed by `""` and does not end the text block. A
  text block that is not closed before the end of the file is an error.
- A text block must not contain a line continuation (`\` directly followed by a line break); otherwise it is an
  error.
- The value of a text block is formed in these steps, in this order:
  1. The **content** consists of the characters after the line break that ends the line of the opening `"""`, up
     to the closing `"""` (the closing `"""` does not belong to it). The content is divided into **lines** at its
     line breaks. The last line is the text between the last line break and the closing `"""`; it can be empty.
  2. The common indentation is the smallest number of spaces and tabs at the start of the following lines: every
     line that contains a character other than space and tab, and also the last line if it consists only of
     spaces and tabs. A space and a tab count as one character each.
  3. From every line, as many characters as the common indentation are removed at its start. A line that consists
     only of spaces and tabs becomes empty.
  4. Spaces and tabs at the end of every line are removed.
  5. The lines are joined: one U+000A stands between two neighbouring lines, and no U+000A is added before the
     first line or after the last line. If the closing `"""` stands on a line of its own (only spaces and tabs
     before it), the last line is empty after step 4. With two or more lines the value then ends with U+000A;
     with only this one line the value is empty. Otherwise the value ends with the last character of the last
     line.
  6. Only now each escape sequence (2.8) is replaced by the character it stands for. For a text block that begins
     with `u8"""`, the result is then encoded as UTF-8 bytes.

```
str poem = """
    Roses are "red",
      violets are ""blue"".
    """;
// the value of poem is: Roses are "red",U+000A  violets are ""blue"".U+000A

str nothing = """
    """;                       // one line, empty after step 4: the value is empty

str joined = """
    first
    second""";                 // the value is: firstU+000Asecond, without a line break at the end

str bad = """text""";          // error: text after the opening """ on the same line
str worse = """
    one \
    two
    """;                       // error: the line continuation after one is inside a text block
```

In the comments of this example, U+000A stands for the single character line feed.

### 2.8 Escape Sequences

Escape sequences may stand in character literals, regular string literals and text blocks.

| Escape sequence                   | Stands for                                                                  |
|-----------------------------------|-----------------------------------------------------------------------------|
| `\n`, `\t`, `\r`                  | line feed (U+000A), tab (U+0009), carriage return (U+000D)                  |
| `\0`                              | the null character (U+0000)                                                 |
| `\\`, `\"`, `\'`                  | `\`, `"`, `'`                                                               |
| `\uXXXX`                          | the UTF-16 code unit with the hexadecimal number `XXXX`                     |
| `\` directly followed by a line break | line continuation (2.7), only in a regular string literal               |

In `\uXXXX`, `XXXX` is a placeholder for exactly 4 hexadecimal digits (2.4); upper and lower case are both allowed:
`\u00E4` and `\u00e4` are the same.

- A `\` in a literal must be followed by one of the forms in the table; otherwise it is an error. `\q`, `\x41`,
  `\u12` and `\uZZZZ` are errors.
- A line continuation in a character literal or in a text block is an error.
- In a `u8` string literal (a regular string literal `u8"…"` or a text block that begins with `u8"""`), each
  character becomes its UTF-8 bytes, also a character written as an escape sequence: `u8"\u00E4"` is the 2 bytes
  C3 A4. A `\uXXXX` with a high surrogate (`\uD800` to `\uDBFF`, both included) directly followed by a `\uXXXX`
  with a low surrogate (`\uDC00` to `\uDFFF`, both included) stands for one character above U+FFFF and becomes 4
  bytes. A `\uXXXX` with a surrogate (`\uD800` to `\uDFFF`) that is not part of such a pair is an error in a `u8`
  string literal, because UTF-8 cannot encode it.
- In a `str` string literal and in a character literal, a surrogate that is not part of a pair is allowed:
  `"\uD83D"` is a `str` with one UTF-16 code unit.

```
str a = "She said \"hi\".";    // She said "hi".
str b = "C:\\temp";            // C:\temp
str c = "\uD83D\uDE00";        // 😀, written as a surrogate pair
str d = "\uD83D";              // a single surrogate is allowed in a str
u8[] e = u8"\uD83D\uDE00";     // the 4 bytes F0 9F 98 80

str f = "a\qb";                // error: \q is not an escape sequence
u8[] g = u8"\uD83D";           // error: a single surrogate in a u8 string literal
```

### 2.9 Operators and Punctuation

The following character sequences are tokens. Each pair of backticks holds one token: `<<` and `<<=`, for example,
are two different tokens.

| Group                       | Tokens                                                                 |
|-----------------------------|------------------------------------------------------------------------|
| arithmetic                  | `+`, `-`, `*`, `/`, `%`, `++`, `--`                                    |
| comparison                  | `==`, `!=`, `<`, `<=`, `>`, `>=`                                       |
| logic                       | `&&`, `\|\|`, `!`                                                      |
| bit operations              | `&`, `\|`, `^`, `~`, `<<`, `<<<`                                       |
| assignment                  | `=`, `+=`, `-=`, `*=`, `/=`, `&=`, `\|=`, `^=`, `<<=`, `<<<=`          |
| pointers                    | `@`, `&`, `->`                                                         |
| punctuation                 | `(`, `)`, `{`, `}`, `[`, `]`, `,`, `;`, `.`, `:`                       |
| conditional operator        | `?`                                                                    |
| variable type lists (0.2)   | `...`                                                                  |
| index in an array pattern   | `$`                                                                    |

- `&` stands in two rows: it is one token with several uses: the bitwise and of two operands, the address of a
  single operand, and, in a type, the mark of a reference parameter (`&i32`, section 13.1).
- `~` also stands before the name of a destructor: `~Counter()`.
- `?` is the token of the conditional operator `c ? a : b`, where `c`, `a` and `b` are placeholders for
  expressions; the `:` in it is the punctuation token `:`. Section 7.1 says how the conditional operator groups,
  section 7.3 how it is evaluated, and section 4.4 which type it has.
- The groups only help reading; what each token does is described in the section about its use.

**Clarification:** `>>`, `>>=`, `>>>` and `>>>=` are not tokens. `>>` is the two tokens `>`, `>`. `>>=` is the
two tokens `>`, `>=`. `>>>` is the three tokens `>`, `>`, `>`. `>>>=` is the three tokens `>`, `>`, `>=`. Section 7.5
says when these tokens together form the operators `>>`, `>>=`, `>>>` and `>>>=`.

**Clarification:** `...` is one token made of three full stops (U+002E). The single character `…` (U+2026) is
not a token; this specification uses it only as a placeholder (0.3). Outside a comment and a literal, `…` is an
error.

```
u32 c = a | b;                 // the token |
c <<<= 1;                      // the single token <<<=
c >>= 1;                       // the tokens >, >= and the operator >>= (section 7.5)
i32[4] counted = {$0 - $3 = $};   // the tokens {, $, 0, -, $, 3, =, $ and }
u32 d = ok ? a : b;            // the tokens ? and : of the conditional operator (section 7.1)

i32 e = c ` 1;                 // error: ` is not a token
```

In this example, `a` and `b` are placeholders for variables of type `u32`, and `ok` for a variable of type
`bool`.

### 2.10 Preprocessor Directives

Each directive (section 16) begins with a **directive name**: `#` directly followed by the name of the directive.
A directive name is one token. These are the directive names:

| Group       | Directive names                                       |
|-------------|-------------------------------------------------------|
| definitions | `#define`, `#undef`                                   |
| conditions  | `#ifdef`, `#ifndef`, `#else`, `#endif`                |
| switch      | `#switch-start`, `#case`, `#default`, `#switch-end`   |
| inline      | `#target`, `#arch`                                    |
| error       | `#error`                                              |

- The name of the directive is the sequence of letters (2.2) and `-` directly after the `#`. Names are
  case-sensitive.
- The two-character tokens `#<` and `>#` are the **multi-token delimiters** for a multi-token replacement inside a
  branch of `#target(…)` or `#arch(…)` (section 16.3).
- Outside a comment and a literal, a `#` together with the name directly after it must be one of the directive
  names in the table or part of the delimiter tokens `#<` or `>#`; otherwise it is an error.
- Outside a branch replacement of `#target(…)` or `#arch(…)` (section 16.3), `#<` and `>#` are errors (whether such
  an error is reported in the preprocessor as `#<`/`>#` or in the lexer as `#` follows the open question below).
- Not fixed yet is whether `>` immediately before `#target` or `#arch` without whitespace between them (such as
  `x>#arch(x86_64: 1, aarch64: 2)`) forms the token `>#` under longest match (section 2) or counts as `>` followed by
  the directive, and whether `#<` and `>#` are recognized as two-character tokens only inside `#target(…)` and
  `#arch(…)`.
- What the directives do is described in section 16.

```
#define LOGGING
const i32 SYS = #arch(x86_64: 0, aarch64: 1) + #target(win: 0, unix: 2);
const i32 PAIR = #arch(x86_64: #<1 + 2>#, aarch64: 1);

# define A                      // error: whitespace between # and the name
#foo                            // error: foo is not the name of a directive
#Define B                       // error: names are case-sensitive
#definex C                      // error: the name is definex, not define
#if X                           // error: there is no directive #if
const i32 BAD = #<1 + 2>#;      // error: #< and ># outside #target(…) or #arch(…)
```

## 3. Data Types

| Type                      | Meaning                                                                             | Size             |
|---------------------------|-------------------------------------------------------------------------------------|------------------|
| `i8`, `i16`, `i32`, `i64` | signed integer types                                                                | 1, 2, 4, 8 bytes |
| `u8`, `u16`, `u32`, `u64` | unsigned integer types                                                              | 1, 2, 4, 8 bytes |
| `f32`, `f64`              | floating-point types (IEEE 754)                                                     | 4, 8 bytes       |
| `chr`                     | one UTF-16 code unit                                                                | 2 bytes          |
| `bool`                    | `true` or `false`                                                                   | 1 byte           |
| `str`                     | UTF-16 text, immutable; its values are object references (section 8.5)              | –                |
| `T[]`                     | array of elements of type `T`; the length is fixed when the array is created. Its values are object references, except in the declaration of an owned array (section 8.1) | – |
| `T[N]`                    | owned array of `N` elements of type `T`, in the declaration of an owned array; section 8.1 says where else it may stand | – |
| `@T`                      | pointer to `T` (section 9)                                                          | –                |
| `@fn R (P…)`              | function pointer (section 13)                                                       | –                |
| class name                | object reference to an object of the class or of one of its subclasses (section 10.3) | – |
| interface name            | object reference to an object whose class implements the interface (section 10.5) | – |

In the table, `T` is a placeholder for a type, `N` for the length of an owned array, `R` for the return type and
`P…` for the parameter types of a function pointer. A row with two or four types gives their sizes in the order of
the types.

- **Integer types.** `i8`, `i16`, `i32` and `i64` are the **signed integer types**; `u8`, `u16`, `u32` and `u64`
  are the **unsigned integer types**. Together they are the **integer types**. An integer type holds exactly the
  whole numbers of its range:

  | Type  | Range (both ends included)                         |
  |-------|----------------------------------------------------|
  | `i8`  | −128 to 127                                        |
  | `i16` | −32768 to 32767                                    |
  | `i32` | −2147483648 to 2147483647                          |
  | `i64` | −9223372036854775808 to 9223372036854775807        |
  | `u8`  | 0 to 255                                           |
  | `u16` | 0 to 65535                                         |
  | `u32` | 0 to 4294967295                                    |
  | `u64` | 0 to 18446744073709551615                          |

  With N as the number of bits of the type (8 times its size in bytes), a signed integer type holds −2^(N−1) to
  2^(N−1) − 1 and an unsigned integer type 0 to 2^N − 1, both ends included.
- **Floating-point types.** `f32` and `f64` are the **floating-point types**. `f32` is the format binary32 and
  `f64` the format binary64 of IEEE 754.
- `chr` is neither an integer type nor a floating-point type. The value of a `chr` is the number of its UTF-16
  code unit, from 0 to 65535 (both included).
- `bool` has exactly the two values `true` and `false`. It is neither an integer type nor a floating-point type.

```
i8 a = -128;                          // the smallest value of i8
u64 b = 18_446_744_073_709_551_615;   // the largest value of u64
f32 c = 1.5f;
chr d = 'A';                          // the code unit with the number 65
bool e = true;

u8 f = 256;                           // error: 256 lies outside the range of u8 (section 4.2)
i16 g = 32_768;                       // error: 32768 lies outside the range of i16 (section 4.2)
```

## 4. Type Rules

### 4.1 Conversions

i++ has no **implicit conversions**: a value never gets another type by itself. Only a cast converts a value
into a value of another type. Where this section requires the same type, the exceptions listed under
*Exceptions* below are the only cases in which a value may stand whose type differs.

**Casts.** A **cast** is written `cast<T>(x)`, where `T` is a placeholder for a type and `x` for an expression.

- After the keyword `cast` (section 2.3) follow `<`, exactly one type, `>`, `(`, exactly one expression and `)`.
  Any other form after `cast` is an error.
- The result of `cast<T>(x)` has the type `T`.
- A cast is allowed when `x` has an integer type or a floating-point type and `T` is another integer type or
  floating-point type. When `T` can hold the value of `x` exactly, the result is that value.
- A cast whose `x` has the type of a class or of an interface and whose `T` is the type of a subclass of that
  class or of a class that has that interface among its interfaces (section 10.5) is a **downcast**; section 10.7 says when it is allowed.
- A cast whose `T` is a function pointer type and whose `x` is `&f`, where `f` is a placeholder for the name of a
  function, gives `&f` the target type `T`; section 13.3 says how this selects one of several functions with the
  name `f` (`cast<@fn i32 (i32)>(&square)`, where `square` is a placeholder for the name of a function).
- The form `(T) x` does not exist. In an expression, a `(` that begins an operand always begins a parenthesized
  expression: `(a) - b` is the subtraction of `b` from `a`, where `a` and `b` are placeholders for names of
  variables. `(i64) a` is an error, because `i64` is a keyword and not an expression.

A cast between two classes of which neither is the same as or a subclass of the other is an error (section 10.7).
Which further casts are allowed (for example a cast into the type that `x` already has, a cast from or into
`chr` or `bool`, a cast from a class into one of its superclasses, or a cast of any expression other than `&f`
into a function pointer type), and which value the result of a cast
between integer types and floating-point types has when `T` cannot hold the value of `x` exactly (for example a
cast from `i32` to `u8` of the value 300, or from `f64` to `i32` of the value 2.5), is not fixed yet.

**Places with an expected type.** In each place of this table, the value must have the expected type; otherwise
it is an error, except in the cases under *Exceptions*. `x` and `y` are placeholders for expressions.

| Place                                                                           | Value              | Expected type                    |
|---------------------------------------------------------------------------------|--------------------|----------------------------------|
| declaration of a variable, constant or field with a starting value              | the starting value | the declared type                |
| element of `{…}` (section 8), or the expression of an entry of a pattern (section 8.3) | the element or the expression | the element type of the array |
| `x = y`                                                                         | `y`                | the type of `x`                  |
| `x += y`, `x -= y`, `x *= y`, `x /= y`, `x &= y`, `x \|= y`, `x ^= y`           | `y`                | the type of `x`                  |
| argument of a call for a parameter that is not a reference parameter (13.1)     | the argument       | the type of the parameter; for a generic function or method, and for a constructor in `new K(…)` without a type argument list (section 19.2), with the derived type arguments in place of the type parameters (section 19.3) |
| `return y;`                                                                     | `y`                | the return type of the function  |

An argument `args...` (section 19.5) is not one value: it gives one argument for each element of a variable type
list, and section 19.5 says which parameters these arguments go to.

**Operands of the same type.** The two operands `x` and `y` of each operator in this table must have the same
type; otherwise it is an error, except in the cases under *Exceptions*.

| Operators                                                       |
|-----------------------------------------------------------------|
| `x + y`, `x - y`, `x * y`, `x / y`, `x % y`                     |
| `x == y`, `x != y`, `x < y`, `x <= y`, `x > y`, `x >= y`        |
| `x && y`, `x \|\| y`                                            |
| `x & y`, `x \| y`, `x ^ y`                                      |

**Exceptions.** A value whose type differs from the expected type, or an operand whose type differs from the type
of the other operand, is allowed only in these cases:

1. **Literals:** an integer literal or a character literal gets the type of its place as section 4.2 says.
2. **`null`:** `null` may stand in a place of the first table whose expected type is a pointer type, a function
   pointer type or a type whose values are object references (section 0.2: a class, an interface, `str` or an
   array type written without a length). `null` may also be one operand of `==` or `!=` when the other operand
   has such a type.
3. **Upcast** (section 10.3): in a place of the first table, a value whose type is a class may stand where the
   expected type is one of its superclasses or one of its interfaces.
4. **Pointer arithmetic** (section 9.2): `p + n`, `p - n`, `p += n` and `p -= n` with a pointer `p` and an
   operand `n` of any integer type, where `p` and `n` are placeholders for expressions.
5. **Type parameters with `extends`** (section 19.4): in the body of a generic declaration, where `T` is a
   placeholder for a type parameter with the constraint `extends K` and `K` for a class, an argument of type `T` may
   stand for a parameter whose type is `K`, a superclass of `K` or an interface of `K`; `null` may stand in a place of
   the first table whose expected type is `T`, and may be one operand of `==` or `!=` whose other operand has the type
   `T`.

Whether the two operands of `==` and `!=` may have two different class types or interface types, for example
the type of a class and the type of its superclass, is not fixed yet.

**Clarification:** Signed and unsigned integer types are never mixed: `i32 + u32` is an error, because `i32` and
`u32` are two different types. The same holds for `i64` and `u8`, although every value of `u8` lies in the range
of `i64`. A cast makes the types the same: `cast<i64>(x) + cast<i64>(y)`, where `x` and `y` are placeholders for
an expression of type `i32` and one of type `u32`.

```
i32 a = 5;
i64 b = cast<i64>(a);          // the value 5 as an i64
f64 c = cast<f64>(a);          // the value 5.0
i32 d = (a) - 1;               // ( and ) enclose the expression a: a subtraction
i64 e = b + cast<i64>(a);      // both operands have the type i64
@i32 p = null;                 // null where a pointer type is expected
Shape s = new Circle();        // upcast: a Circle where a Shape is expected (section 10.3)
u32 u = 7;

i64 f = a;                     // error: the starting value has the type i32, not i64
f64 g = a;                     // error: i32 is not f64
i64 h = b + a;                 // error: i64 and i32 are different types
bool k = a < u;                // error: i32 and u32 are different types
i64 m = (i64) a;               // error: the form (T) x does not exist
i64 n = cast<i64> a;           // error: the expression of a cast stands between ( and )
```

In this example, `Shape` and `Circle` are placeholders for a class and a subclass of it.

### 4.2 Literals

- An integer literal (2.4) or a character literal (2.6) gets the integer type `T` of its place when it stands
  - as the value in a place of the first table of section 4.1 whose expected type `T` is an integer type
    (`u8 b = 200;`, `return 0;` in a function with the return type `i64`), or
  - as one operand of an operator of the second table of section 4.1 whose other operand is not a literal and has
    the integer type `T` (`x + 1`, where `x` is a placeholder for an expression of type `i64`), or
  - as a case value (section 6.4) of a `switch` whose selector has the integer type `T`, when the value of the
    literal lies in the range of `T` (`case 200` with a selector of type `u8`).

  Its value must lie in the range of `T` (section 3); otherwise it is an error.
- When unary `-` stands directly before an integer literal, the two count together as one integer literal with
  the negative value, for the rules of this section. Whitespace and comments between `-` and the literal change
  nothing (section 2.1). `i8 a = -128;` is allowed; `i8 c = -129;` and `u32 d = -1;` are errors.
- An integer literal that gets no type by the first item, and that is not in one of the cases listed as not
  fixed yet below, has the type `i32`; its value must lie in the range of `i32`; otherwise it is an error. A
  character literal that gets no type by the first item, and that is not in one of these cases, has the type
  `chr`.
- An integer literal never has a floating-point type or the type `chr`. A floating-point literal always has the
  type that section 2.5 gives it (`f64`, or `f32` with the suffix `f`).

**Clarification:** There are still no negative literals (section 2.4). In `-128`, `-` is the unary operator and
`128` the literal; the second item only says that `-` and the literal are treated as one literal with the value
−128 for the rules of this section, that is, for its type and for its range check.

Not fixed yet is which type an integer literal or a character literal has, and how its range is checked, in
these cases:

- it is an operand of an operator of the second table of section 4.1 whose other operand is also a literal
  (`i64 x = 1 + 2;`, `u8 y = 200 + 100;`);
- it stands between `(` and `)` (`i8 z = -(128);`);
- it is the expression `x` of a cast `cast<T>(x)` (4.1);
- it is the left operand of `<<`, `>>`, `<<<` or `>>>`, or the operand of `~` (`i64 m = 1 << n;` and
  `u8 k = ~0;`, where `n` is a placeholder for a variable of type `i32`);
- it is the width of a shift or rotation or an index, and its value lies outside the range of `i32`;
- it is a case value of a `switch` whose selector has an integer type, and its value lies outside the range of
  that type (section 6.4);
- it is a result of a `switch` expression or of a `match` expression (sections 4.5 and 7.6);
- it is a branch of the conditional operator in a case that section 4.4 lists as not fixed yet.

```
u8 a = 200;                    // the literal 200 gets the type u8
u8 b = 'a';                    // the character literal 'a' (value 97) gets the type u8
i8 c = -128;                   // - and 128 count as one literal with the value -128
i64 d = 5_000_000_000;
i64 e = d + 1;                 // 1 gets the type i64 from the other operand
f32 f = 2.5f;

u8 g = 300;                    // error: 300 lies outside the range of u8
i8 h = -129;                   // error: -129 lies outside the range of i8
u32 k = -1;                    // error: -1 lies outside the range of u32
i32 m = 2_147_483_648;         // error: 2147483648 lies outside the range of i32
chr n = 65;                    // error: an integer literal never has the type chr
f64 p = 1;                     // error: an integer literal never has a floating-point type
f32 q = 2.5;                   // error: 2.5 has the type f64 (section 2.5)
```

### 4.3 Other Rules

- **Arithmetic.** The operands of `+`, `-`, `*`, `/` and of unary `-` must have an integer type or a
  floating-point type; otherwise it is an error. The only exception is the pointer arithmetic of section 9.2. The
  operands of `%` must have an integer type; otherwise it is an error. `chr`, `bool` and `str` therefore cannot be
  used in arithmetic.
- **Unary `-`.** Its operand must have a signed integer type or a floating-point type; otherwise it is an error:
  `-y` with `y` of type `u32` is an error.
- **Overflow of integer types.** The following operations on an integer type wrap around:
  - the binary operators `+`, `-` and `*`, also in `+=`, `-=` and `*=`,
  - unary `-`,
  - `++` and `--`.

  When the mathematical result of such an operation lies outside the range of the type, the result is the value
  in the range of the type that differs from the mathematical result by a multiple of 2^N, where N is the number
  of bits of the type (section 3). Examples: `u8` 255 + 1 is 0; `i8` 127 + 1 is −128; unary `-` on the `i8` value
  −128 is −128.
- **Division of integer types.** For `/` and `%` on an integer type:
  - `/` and `%` with the divisor 0 are undefined behaviour;
  - on a signed integer type, `x / y` and `x % y` are undefined behaviour when the value of `x` is the smallest
    value of the type and the value of `y` is −1, where `x` and `y` are placeholders for expressions; for `i32`
    the smallest value is −2147483648.

  Which result `/` and `%` give when the division does not come out even (for example for the `i32` values 7 and
  2, −7 and 2, or 7 and −2) is not fixed yet.
- **Floating-point types.** On `f32` and on `f64`, the operations follow IEEE 754 in the format of the type
  (section 3):
  - `+`, `-`, `*` and `/` give the result of the operation of IEEE 754, rounded with roundTiesToEven;
  - unary `-` reverses the sign;
  - the comparisons compare as IEEE 754 defines: NaN is not equal to any value, also not to itself.

  A division by zero on these types is neither an error nor undefined behaviour nor a runtime error; its result
  is the one IEEE 754 defines, for example `1.0 / 0.0` is +∞ and `0.0 / 0.0` is NaN. Each of the operations
  `+`, `-`, `*` and `/` gives +∞ or −∞ when its result is too large for the type; it does not wrap around. Casts
  are described in section 4.1.

  Whether the compiler may compute several operations with a single rounding or with more precision than the
  type (for example `a * b + c`, where `a`, `b` and `c` are placeholders for expressions of type `f64`, with one
  rounding instead of two) is not fixed yet.
- **`bool`.** The condition of `if` and `while` and the condition of a `for` head (when it is not empty) must have
  the type `bool`; otherwise it is an error. The operands of `&&`, `||` and `!` must have the type `bool`;
  otherwise it is an error. The result of `&&`, `||` and `!` has the type `bool`.
- **Comparisons.** The result of each comparison operator (the operators in the second row of the second table
  of section 4.1) has the type `bool`. Two values of type
  `chr` and two values of type `bool` may be compared with `==` and `!=`. The operands of `<`, `<=`, `>` and `>=`
  must have an integer type, a floating-point type, a pointer type (section 9.2), the type `chr` or the type
  `bool`; otherwise it is an error. Whether `<`, `<=`, `>` and `>=` may compare two values of type `chr` or two
  values of type `bool` is not fixed yet.

```
u8 v = 255;
v++;                           // v is now 0
i8 w = 127;
w++;                           // w is now -128
f64 inf = 1.0 / 0.0;           // +∞, no error
chr letter = 'a';
bool same = letter == 'b';     // false: chr values may be compared with ==
i32 zero = 0;
i32 q = 7 / zero;              // undefined behaviour
i32 min = -2_147_483_648;
i32 r = min / -1;              // undefined behaviour

u32 y = 1;
u32 z = -y;                    // error: unary - on an unsigned integer type
f64 s = 5.0 % 2.0;             // error: % only for integer types
chr c = 'a';
chr d = c + c;                 // error: chr cannot be used in arithmetic
bool t = true + false;         // error: bool cannot be used in arithmetic
bool u = zero && true;         // error: && needs operands of type bool
if (zero) { }                  // error: the condition has the type i32, not bool
```

### 4.4 Types of the Conditional Operator

In `c ? a : b`, `c`, `a` and `b` are placeholders for expressions; `a` and `b` are the two **branches**. Section 7.3
describes how the conditional operator is evaluated.

- `c` must have the type `bool`; otherwise it is an error.
- When `a` and `b` have the same type, `c ? a : b` has this type.
- When one branch is `null` and the other branch has a type whose values are object references (section 0.2: a
  class, an interface, `str` or an array type written without a length), `c ? a : b` has the type of the other
  branch.
- In the following cases, the type of `c ? a : b`, and whether it is an error, is not fixed yet:
  - one branch has the type of a class, and the other branch the type of one of its superclasses or of one of
    its interfaces;
  - the two branches have two other different types, each of which is the type of a class or of an interface
    (for example two classes of which neither is a superclass of the other);
  - one branch is an integer literal or a character literal, and the other branch is such a literal as well or
    has an integer type (for example `c ? 1 : x`, where `x` is a placeholder for an expression of type `i64`);
  - one branch is `null`, and the other branch has a pointer type or a function pointer type;
  - both branches are `null`.
- In every other case in which `a` and `b` have different types, it is an error. Examples: one branch of type
  `i32` and one of type `i64`; `null` and a branch of type `i32`.

Like every other value, `c ? a : b` must have the expected type of its place (section 4.1); otherwise it is an
error, except in the cases under *Exceptions* in section 4.1. With `a` and `b` of type `i32`, `i64 x = c ? a : b;`
is an error, because `c ? a : b` has the type `i32`.

```
fn pick(bool ok, i32 a, i32 b, i64 big, u32 u, str s) {
  i32 m = ok ? a : b;          // both branches have the type i32
  str t = ok ? s : null;       // null and a str: the type is str
  i64 n = ok ? big : big;

  i32 p = a ? a : b;           // error: the condition has the type i32, not bool
  i64 q = ok ? a : big;        // error: i32 and i64 are different types
  i32 r = ok ? a : u;          // error: i32 and u32 are different types
  i32 v = ok ? a : null;       // error: null and i32
  i64 w = ok ? a : b;          // error: the expression has the type i32, not i64
}
```

### 4.5 Types of switch and match Expressions

Section 7.6 says what the results of a `switch` expression and of a `match` expression are.

- When all results of such an expression have the same type, and none of them is an integer literal, a character
  literal or `null`, the expression has this type.
- In every other case, the type of the expression, and whether it is an error, is not fixed yet. This includes
  results of different types (for example one of type `i32` and one of type `i64`, or one of the type of a class and
  one of the type of its superclass) and results that are integer literals, character literals or `null`.

Like every other value, a `switch` expression and a `match` expression must have the expected type of its place
(section 4.1); otherwise it is an error, except in the cases under *Exceptions* in section 4.1.

```
fn sizes(i32 k, i32 small, i32 large) {
  i32 a = switch (k) {             // both results have the type i32: the expression has the type i32
    case 1 -> small;
    default -> large;
  };
  i64 b = switch (k) {             // error: the expression has the type i32, not i64
    case 1 -> small;
    default -> large;
  };
}
```

## 5. Declarations

### 5.1 Variables and Constants

A **local variable** is a variable that is declared in the body of a function, a method, a constructor, a destructor
or a lambda, or in the first part of a `for` head (section 6). A **local constant** is a constant that is declared there. A
constant that is declared at the top level is a global constant (section 0.2).

- The declaration of a variable consists of its type, its name, optionally `=` followed by its starting value, and
  `;`: `i32 counter = 0;` and `f64 value;`.
- The declaration of a constant begins with `const`. It must have a starting value; otherwise it is an error.
- A constant must not be the left side of an assignment or of a compound assignment, and it must not be the operand
  of `++` or `--` (section 6); otherwise it is an error.
- **Without a starting value.** A local variable that is declared without a starting value and whose type is a
  pointer type (section 9.3) or a type whose values are object references (section 0.2: a class, an interface, `str`
  or an array type written without a length) has the value `null` until a value is assigned to it. Which value a
  local variable that is declared without a starting value has before a value is assigned to it is not fixed yet
  when its type is an integer type, a floating-point type, `chr`, `bool` or a function pointer type. A declaration
  of an owned array (section 8) is not meant here. Section 19.4 says what is not fixed yet for a local variable whose
  type is a type parameter.
- **Scope.** The **scope** of a local variable or local constant reaches from its declaration to the end of the
  block in which it is declared (section 6). The scope of a local variable that is declared in the first part of a
  `for` head is the rest of the head and the body of the loop. Outside its scope, a name does not refer to the local
  variable or local constant; a name that refers to no declaration at that place is an error. Whether the name may
  be used in its own starting value, as in `i32 x = x + 1;`, is not fixed yet.
- Two local variables or local constants with the same name that are declared directly in the same block are an
  error. Not fixed yet is
  - whether a local variable or local constant may have the name of a local variable or local constant whose scope
    contains its declaration and that is not declared directly in the same block (for example a name declared in an
    outer block), or the name of a parameter of its function;
  - whether a local variable, a local constant or a parameter may have the name of a global constant or of a
    function of its module.
- **Global constants.** The starting value of a global constant must consist only of literals, `true`, `false`, `null`
  (keywords, section 2.3), global constants, casts, parentheses and operators that are applied to these; otherwise it
  is an error. A global constant may be an owned array (section 8.1); its starting value is then an array literal whose
  elements each consist only of these, or a string literal with the prefix `u8`. Whether it may be a pattern (section
  8.3) is not fixed yet. Its value is computed at compile time. A call, `new` and a lambda are therefore errors in it.
  A global constant is valid in the whole module, also above its declaration. Whether global constants whose starting
  values use each other in a cycle, as `const i32 A = B + 1;` and `const i32 B = A;`, are an error, and on which line
  the error is reported, is not fixed yet.
- **Local constants.** The starting value of a local constant may be any expression of its type, also one that uses
  parameters or calls. A local constant only guarantees that its value does not change after its declaration.
- At the top level of a file only imports, functions, classes, interfaces, global constants, `DLL_PATH` declarations
  and `import_from` declarations (section 15) may stand.
- Local variables and fields can be `synchronized` and/or `volatile` (section 14).

```
const i32 MAX = 100;
const i32 DOUBLE_MAX = MAX * 2;    // computed at compile time from another global constant
const i32 EARLY = LATER + 1;       // LATER is valid above its declaration
const i32 LATER = 5;
const bool FLAG = true;            // keyword true is allowed
const bool[] FLAGS = {true, false};
const str EMPTY = null;            // keyword null is allowed
const @i32 NO_INT = null;

fn variables(i32 param) {
  i32 counter = 0;
  f64 value;                       // a local variable without a starting value
  value = 1.5;
  str name;                        // null until a value is assigned to it
  const i32 LOCAL = param * 2;     // a local constant may use a parameter
  if (counter < LOCAL) {
    i32 inner = 1;                 // inner is valid up to the end of this block
    counter = counter + inner;
  }
  for (i32 i = 0; i < 3; i++) {
    counter = counter + i;
  }
  for (i32 i = 0; i < 3; i++) {    // the i of the first loop is no longer valid here
    counter = counter - i;
  }
}

const i32 START = compute();       // error: a call in the starting value of a global constant
const bool[] BAD_FLAGS = {compute() > 0}; // error: a call in an element of a global constant's array literal

fn mistakes() {
  const i32 NONE;                  // error: a constant needs a starting value
  const i32 LIMIT = 1;
  LIMIT = 2;                       // error: a value cannot be assigned to a constant
  LIMIT++;                         // error: a constant cannot be the operand of ++
  i32 a = 1;
  i32 a = 2;                       // error: a second a directly in the same block
  if (a > 0) {
    i32 inner = 1;
  }
  inner = 2;                       // error: inner is valid only in its block
}
```

In this example, `compute` is a placeholder for a function with the return type `i32`.

### 5.2 Functions

```
fn functionName() { … }                 // no return type: the function returns no value
fn i64 factorial(i32 n) { … }           // the return type stands between fn and the name
```

- A function is declared with `fn`, followed optionally by its return type, then by its name, by its parameters
  between `(` and `)` and by its body, which is a block (section 6). Each parameter consists of its type and its
  name. Two parameters are separated by `,`.
- **Functions with a return type.** Each `return` in such a function must have a value (`return y;`, where `y` is a
  placeholder for an expression; section 4.1 gives its type); otherwise it is an error. The end of the body must
  not be reachable: every path through the body must end with a `return`; otherwise it is an error. The only
  exception is `main` (5.3). Which paths count when the condition of a loop can never have the value `false`, for
  example in `while (true) { … }` without `break`, is not fixed yet.
- **Functions without a return type.** `return;` ends such a function early. Reaching the end of its body ends it
  as well. A `return` with a value is an error in it.
- A call of a function without a return type gives no value. Such a call is an error in every place in which a
  value is needed, for example as a starting value, as an operand, as an argument or as a branch of the
  conditional operator.
- **Parameters.** A parameter that is not a reference parameter gets a copy of the value of its argument when the
  function is called. Assigning a new value to such a parameter changes only the copy, not the argument. A
  reference parameter (`&T`, where `T` is a placeholder for a type) stands for a variable of the caller; section 13.1
  says which arguments it takes.
- Several functions may have the same name when their parameters differ (section 5.4).

**Clarification:** When the value of an argument is an object reference (section 0.2), the parameter gets a copy of
the object reference, not a copy of the object, array or `str` to which it points. The argument and the parameter
then point to the same object, array or `str`.

```
fn i32 sign(i32 x) {
  if (x > 0) {
    return 1;
  }
  return 0;
}

fn report(bool quiet) {
  if (quiet) {
    return;                        // ends the function early
  }
  print("report");
}

fn increase(i32 n) {
  n = n + 1;                       // changes only the copy in n, not the argument
}

fn i32 positive(i32 x) {           // error: when x is 0 or less, the end of the body is reached
  if (x > 0) {
    return 1;
  }
}

fn nothing() {
  return 1;                        // error: a function without a return type returns no value
}

fn useNothing() {
  i32 v = nothing();               // error: a call of nothing gives no value
}
```

### 5.3 The main Function

Every program starts in the function `main`. Exactly two forms of `main` are allowed:

```
fn i64 main() { … }
fn i64 main(i64 argc, @u8[] argv) { … }
```

- A program must have exactly one function `main`; otherwise it is an error. A module without `main` is allowed.
- A function `main` in any other form, for example with another return type, without a return type or with other
  parameters, is an error.
- The value that `main` returns is the exit code of the program (section 0.2). On Windows the caller of the program
  receives the lowest 32 bits of this value, on Linux and macOS the lowest 8 bits.
- Reaching the end of the body of `main` is the same as `return 0;`. `main` is the only function with a return type
  whose end may be reachable (5.2).
- **Arguments.** `argc` is the number of arguments, including the name of the program. `argv[0]` is the name of the
  program; it may be empty. `argv[1]` to `argv[argc - 1]` (both included) each point to the first byte of one
  argument, a sequence of bytes that ends with a byte of the value 0. `argv[argc]` is `null`, so `argv.length` is
  `argc + 1`.
- On Linux and macOS, the program receives the bytes of the arguments unchanged, as the operating system delivers
  them.
- On Windows, the program receives its command line as one text in UTF-16. Before `main` starts, the program splits
  this text into arguments by the following rules and converts each argument to UTF-8:
  1. Outside a quoted part, spaces and tabs separate arguments. Several of them in a row separate like one, and they
     belong to no argument.
  2. A `"` begins or ends a quoted part; it does not belong to the argument. Inside a quoted part, spaces and tabs
     belong to the argument, and `""` gives one `"` in the argument, after which the quoted part continues.
  3. 2n backslashes directly before a `"` give n backslashes in the argument, where n is a placeholder for a number
     from 1 upwards. The `"` then begins or ends a quoted part as rule 2 says.
  4. 2n + 1 backslashes directly before a `"` give n backslashes and one `"` in the argument, where n is a
     placeholder for a number from 0 upwards. This `"` neither begins nor ends a quoted part: `\"` gives one `"`.
  5. Backslashes that are not directly followed by a `"` stay unchanged.
  6. `argv[0]` reaches from the start of the command line to the first space or tab outside a quoted part. Rules 2
     to 5 do not apply to it. Instead, each `"` in it begins or ends a quoted part and is removed, and backslashes
     always stay unchanged in it.
  7. A single surrogate (a UTF-16 code unit from D800 to DFFF, both included, that is not part of a surrogate pair)
     becomes the character U+FFFD in the UTF-8 of the argument.

  These are the rules by which the Microsoft C runtime splits a command line.

```
fn i64 main() {
  return 3;                        // the exit code of the program is 3
}
```

On Windows, the command line `prog.exe one "two three" four\"five "six""seven" \\"eight nine"` gives `argc` = 6 and
these arguments:

| Argument  | Bytes (as text)  | Rule  |
|-----------|------------------|-------|
| `argv[0]` | `prog.exe`       | 6     |
| `argv[1]` | `one`            | 1     |
| `argv[2]` | `two three`      | 2     |
| `argv[3]` | `four"five`      | 4     |
| `argv[4]` | `six"seven`      | 2     |
| `argv[5]` | `\eight nine`    | 3     |

Counterexamples: each of the following lines is the `main` of a separate program, and each is an error.

```
fn main() { }                                       // error: main has no return type
fn i32 main() { return 0; }                         // error: the return type is i32, not i64
fn i64 main(i32 argc, @u8[] argv) { return 0; }     // error: argc has the type i32, not i64
```

### 5.4 Overloading

Several functions of a module may have the same name when their parameters differ. Such functions are
**overloaded**. The same holds for the methods of a class, together with the methods that it inherits, and for the
constructors of a class (section 10). A call of a method or of a constructor selects one of them by the same rules
as a call of a function; in this section, the word *function* therefore also means a method or a constructor.

- The parameters of two functions differ when the functions have a different number of parameters, or when at one
  position at least the two parameters have different types. A reference parameter `&T` and a parameter of the type
  `T` have different types (`T` is a placeholder for a type).
- Two functions with the same name and the same parameter types at every position are an error, also when their
  return types differ. A method that overrides an inherited method (section 10.3) does not count as such a second
  function. Section 19.3 says what holds for generic functions and what is not fixed yet about them.

In this section, an integer literal with a unary `-` directly before it counts with it as one integer literal, as
section 4.2 says; this holds for every step below and for the warning.

**Selecting the function of a call.** Only the functions that are visible at the place of a call count for the
call: a function by section 12.2, a method or a constructor by section 10.2. A function that is not visible at the
place of the call is, for this call, not one of the functions that have the name of the call, and it is never a
candidate (step 1), also when the steps below would select it if it were visible. When none of the functions with
the name of a call is visible at the place of the call, the call is an error. When only one function has the name
of a call, the call calls it; each argument must then have the type of its parameter, with the exceptions of
section 4.1; otherwise it is an error. When several functions have the name of a call, the call selects one of them
in these steps:

1. The **candidates** are the functions that are visible at the place of the call, with as many parameters as the
   call has arguments, to whose parameters every argument fits. An argument fits a parameter that is not a
   reference parameter when
   - its type is the type of the parameter,
   - it may stand there by an upcast (section 4.1, exception 3), or
   - it is an integer literal or a character literal and the type of the parameter is an integer type whose range
     contains the value of the literal.

   An argument fits a reference parameter as section 13.1 says. Whether `null` fits a parameter whose type is a
   pointer type, a function pointer type or a type whose values are object references is not fixed yet.
2. When there is no candidate, the call is an error. When there is exactly one candidate, it is selected.
3. When a generic function is a candidate and its parameter types, after its type arguments are inserted, are the
   same as the parameter types of a candidate that is not generic, the generic function is no longer a candidate.
   Section 19.3 says how the type arguments are derived from the arguments.
   Whether a generic candidate also loses against a candidate that is not generic in other cases in which both fit
   equally well, for example when each of them needs an upcast for one argument, is not fixed yet.
4. A candidate that fits every argument without an upcast, while each integer literal among the arguments has the
   type `i32` and each character literal the type `chr` (section 4.2), is selected.
5. When step 4 selects no candidate, a candidate is selected when, compared with every other candidate, each of its
   parameter types is the same as the parameter type of the other candidate at the same position, or is a subclass
   of the class that this other parameter type names (section 10.3). Whether a class that implements an interface
   counts here like a subclass of that interface is not fixed yet.
6. When steps 4 and 5 select no candidate, the call is an error.

**Warning.** When a call has more than one candidate (step 1) and the selected function does not match every
argument exactly, the call gives a warning. An argument matches exactly when it is not a literal and its type is the
type of its parameter.

```
fn show(i32 x) { … }
fn show(i64 x) { … }
fn show(i32 x, i32 y) { … }
fn draw(Shape s) { … }
fn draw(Circle c) { … }
fn place(Shape s, i64 n) { … }
fn place(Circle c, i64 n) { … }

fn calls(i32 a, i64 b, Circle circle) {
  show(a);                         // show(i32 x), the only candidate: a does not fit i64
  show(b);                         // show(i64 x), the only candidate
  show(a, a);                      // show(i32 x, i32 y), the only candidate with two parameters
  draw(circle);                    // draw(Circle c), by step 4; no warning
  show(5);                         // warning: show(i32 x), by step 4, but 5 is a literal
  place(circle, 5);                // warning: place(Circle c, i64 n), by step 5
}

fn pick(i8 x) { … }
fn pick(i16 x) { … }
fn i32 twice(i32 x) { … }
fn i64 twice(i32 x) { … }          // error: the same parameter types as the twice before
fn put(Shape s, Circle c) { … }
fn put(Circle c, Shape s) { … }

fn wrongCalls(u64 big, Circle circle) {
  pick(5);                         // error: 5 fits i8 and i16, and neither step 4 nor step 5 selects one
  show(big);                       // error: no candidate; u64 is neither i32 nor i64
  put(circle, circle);             // error: step 5 selects neither put
}
```

In this example, `Shape` and `Circle` are placeholders for a class and a subclass of it. Section 13.3 says how
`&f` selects one of several functions with the name `f` (`f` is a placeholder for a function name).

Functions that are not visible at the place of a call:

```
// module util
export fn i64 f(i64 n) { return n; }   // visible in every module (section 12.2)
fn i32 f(i32 n) { return n; }          // no modifier: visible only in the module util

fn i32 inside() {
  return f(5);                         // warning: f(i32 n), by step 4; both f are visible here, and 5 is a literal
}

// module main
fn i64 outside(i32 x) {
  i64 a = util.f(5);                   // f(i64 n), the only f visible here; no warning
  i64 b = util.f(x);                   // error: f(i32 n) is not visible here, and x has the type i32, not i64
  return a;
}
```

In this example, the two modules are separate files; `util` is the imported module `util` (section 12.3). The call
`f(5)` in the module `util` calls `f(i32 n)`; the call `util.f(5)` in the module `main` calls `f(i64 n)`. A
`protected` function is visible in every module of its package (section 12.2): it counts for a call in a module of
its package and does not count for a call in a module of another package.

## 6. Statements

A **block** is `{`, any number of statements and `}`. The body of a function, of a method, of a constructor, of a
destructor and of a lambda is a block, and so is each body of `if`, `else`, `while` and `for` (also of a for-each
loop, section 6.6). In the old form of a `switch` and of a `match`, the statements of each case clause form a block
as well, although they do not stand between `{` and `}` (section 6.4). The statements are:

- the declaration of a local variable or local constant (section 5.1);
- an assignment `x = y;` and a **compound assignment** such as `x += y;` (below), where `x` and `y` are placeholders for
  expressions;
- `x++;` and `x--;` (below);
- a call followed by `;`, such as `f(1);` or `o.m();`, where `f` is a placeholder for the name of a function, `o`
  for an object and `m` for one of its methods;
- `if`, `while` and `for` (below);
- `return` (section 5.2), `break` and `continue` (below and section 6.2), `goto` and the label (section 6.1);
- the `with` block (section 11) and the `synchronized` block (section 14.3);
- the `defer` statement (section 6.3);
- the `switch` statement (section 6.4), the `match` statement (section 6.5) and the for-each loop (section 6.6);
- the `yield` statement, in a `switch` expression or a `match` expression (section 7.6);
- the `delete` statement `delete x;` (section 8.6), where `x` is a placeholder.

Whether an expression other than a call may stand as a statement, for example `a + b;` or `new Counter();` (`a`,
`b` and `Counter` are placeholders), and whether a block or a single `;` may stand as a statement of its own, is not
fixed yet.

**Assignments.** `x = y;` gives `x` the value of `y`; section 4.1 says which type `y` must have. A compound
assignment gives `x` the value of an operation on `x` and `y`:

| Statement     | Gives `x` the value of | Statement      | Gives `x` the value of |
|---------------|------------------------|----------------|------------------------|
| `x += y;`     | `x + y`                | `x \|= y;`     | `x \| y`               |
| `x -= y;`     | `x - y`                | `x ^= y;`      | `x ^ y`                |
| `x *= y;`     | `x * y`                | `x <<= y;`     | `x << y`               |
| `x /= y;`     | `x / y`                | `x >>= y;`     | `x >> y`               |
| `x &= y;`     | `x & y`                | `x <<<= y;`    | `x <<< y`              |
|               |                        | `x >>>= y;`    | `x >>> y`              |

Section 4.1 gives the type of `y` for the compound assignments in its first table, section 7.5 for the shift and
rotation forms, and section 9.2 for pointer arithmetic.

**Left side.** Which expressions may stand as `x` on the left side of an assignment or of a compound assignment and
as the operand of `x++` and `x--` is not fixed yet, apart from these rules:

- A constant must not stand there (section 5.1).
- A local variable, a parameter, also a reference parameter (section 13.1), and a field may stand there, a field also
  when it is reached with `.` or `->`; inside a `with` block, so may a variable that is passed to the block, under its
  name or under its `as` name (section 11.2). This does not hold for a constant (section 5.1; a field declared with
  `const` is a constant, section 8.1) and an owned array (section 8.1): they must not stand there.
- `@p` may stand there (section 9.1), and so may `p[i]` (section 9.2), where `p` is a placeholder for an expression
  of a pointer type and `i` for an expression of an integer type.
- An element `a[i]` of an array may stand there (section 8.4), where `a` is a placeholder for an expression of an
  array type, except an element of a constant owned array (section 8.1).
- An owned array (section 8.1), `a.length` (section 8.4) and `s[i]` of a `str` (section 8.5) must not stand there.
- Inside a `with` block, the name under which a method call passes its returned value (section 11.2) must not stand
  there.

Whether one of the expressions that may stand there may also stand there in parentheses, for example `(x) = 1;` or
`(@p) = 1;`, is not fixed yet.

**Increment and decrement.** `x++;` adds 1 to `x`, and `x--;` subtracts 1 from `x`. `x` may have an integer type
(on which `++` and `--` wrap around, section 4.3) or a pointer type (section 9.2). Whether `x` may have a
floating-point type is not fixed yet. Any other type of `x` is an error.

**Statements, not expressions.** An assignment, a compound assignment, `x++` and `x--` are statements. An expression
must not contain one of them; otherwise it is an error.

**if.** `if (c) { … }` executes its block when the condition `c` has the value `true` (section 4.3 says that `c` has
the type `bool`). An `else { … }` directly after the block of an `if` is executed when `c` has the value `false`.
`else if (d) { … }` is the same as `else { if (d) { … } }` and may itself be followed by `else`. In this paragraph,
`c` and `d` are placeholders for expressions.

**while.** `while (c) { … }` evaluates the condition `c` before each iteration. When its value is `true`, the block
is executed and the next iteration follows; when it is `false`, the loop ends.

**for.** In `for (s; c; t) { … }`, `s`, `c` and `t` are placeholders for the three parts of the head:

1. `s` is executed once, before the first iteration.
2. Before each iteration, the condition `c` is evaluated. When its value is `false`, the loop ends; otherwise the
   block is executed. An empty condition counts as `true`.
3. After each iteration, also after a `continue` (below), `t` is executed; then step 2 follows.

Each of the three parts may be empty. The first part may be the declaration of a local variable, an assignment, a
compound assignment, `x++` or `x--`, in each case without its `;`. The third part may be an assignment, a compound
assignment, `x++` or `x--`, without its `;`. Whether a call may stand in the first or in the third part, and whether
a part may hold several of these, is not fixed yet.

**Parentheses and braces.** The condition of `if` and of `while` and the head of `for` must stand between `(` and
`)`, and the body of `if`, `else`, `while` and `for` must be a block; otherwise it is an error. The only exception is
`else if` (above). The head and the body of a for-each loop (section 6.6) follow this rule as well.

**break and continue.** `break;` ends the innermost `while` loop, `for` loop (also a for-each loop, section 6.6),
`switch` statement (section 6.4) or `match` statement (section 6.5) that encloses it. `continue;` ends the current
iteration of the innermost loop that encloses it; the loop goes on as if the end of its block had been reached. A
`switch` statement or `match` statement between `continue;` and that loop changes nothing: in a `switch` statement
inside a loop, `continue;` refers to the loop. A `break;` that no loop, no `switch` statement and no `match`
statement encloses is an error, and so is a `continue;` that no loop encloses. A `switch` expression and a `match`
expression (section 7.6) are never ended by `break;`; section 7.6 says which `break`, `continue` and `return` are
errors in them. With a label, `break` and `continue` refer to another loop (section 6.2).

```
fn statements(i32 limit) {
  i32 x = 0;
  x = 5;
  x += 2;                          // x is now 7
  x <<= 1;                         // x is now 14
  x++;                             // x is now 15
  if (x > limit) {
    x = limit;
  } else if (x < 0) {
    x = 0;
  } else {
    x--;
  }
  while (x > 0) {
    x = x / 2;
  }
  for (i32 i = 0; i < 10; i++) {
    if (i % 2 == 0) {
      continue;                    // goes on with i++
    }
    if (i > 7) {
      break;                       // ends the loop
    }
  }
  for (;;) {                       // the empty condition counts as true
    break;
  }
}

fn mistakes(i32 a, i32 b, i32 c, bool flag) {
  a = b++ + c;                     // error: ++ inside an expression
  if (a = 5) { }                   // error: an assignment is not an expression
  i32 y = (a += 1);                // error: a compound assignment is not an expression
  if (a > 0) a = 0;                // error: the body of if must be a block
  while a > 0 { }                  // error: the condition must stand between ( and )
  flag++;                          // error: ++ on the type bool
  break;                           // error: no loop, no switch and no match encloses this break
}
```

### 6.1 Labels and goto

- A **label** is a name followed by `:`. It stands in front of a statement or at the end of a block, directly before
  its `}`.
- A label is valid in the whole function in which it stands, before and after its position. Two labels with the
  same name in one function are an error. Labels have names of their own: a label may have the name of a variable
  or constant without a conflict.
- A label that no `goto`, `break` or `continue` names gives a warning.
- `goto name;`, where `name` is a placeholder for the name of a label, continues the program at that label: with the
  statement after the label, or at the end of the block when the label stands at its end. A `goto` to a name for
  which there is no label in its own function is an error. A `goto` therefore cannot leave its function.
- When a label lies in the scope (section 5.1) of a local variable or local constant and the `goto` that names it
  does not, the `goto` is an error: a `goto` must not skip a declaration and land where the declared name is valid.
  A `goto` therefore cannot jump into the body of a `for` loop whose head declares a variable.
- A `goto` may jump out of a `with` block (section 11) and out of a `synchronized` block (section 14.3). A `goto`
  that jumps into a `with` block or into a `synchronized` block is an error.
- Whether a `goto` may jump into a case clause of a `switch` or of a `match` (sections 6.4 and 6.5), from one case
  clause into another case clause of the same `switch` or `match`, and out of a `switch` expression or a `match`
  expression (section 7.6) is not fixed yet.

```
fn retry(bool ok) {
  i32 attempts = 0;
again:
  attempts++;
  if (attempts < 3) {
    goto again;                    // backwards
  }
  if (ok) {
    goto done;                     // forwards, out of the block of the if
  }
  attempts = 0;
done:
}

fn wrongJumps() {
  goto skip;                       // error: it skips the declaration of x and lands where x is valid
  i32 x = 1;
skip:
  x++;
  goto nowhere;                    // error: there is no label nowhere in this function
}
```

### 6.2 Labeled break and continue

- `break name;` and `continue name;`, where `name` is a placeholder for the name of a label, refer to the loop that
  stands directly after the label `name:`. `break name;` ends that loop, together with every loop inside it.
  `continue name;` ends the current iteration of that loop, together with every loop inside it; that loop goes on as
  if the end of its block had been reached.
- The label must stand directly in front of a `while` or `for` loop (also a for-each loop, section 6.6), and that
  loop must enclose the `break` or the `continue`; otherwise it is an error, except in the case that is not fixed
  yet: whether `break name;` may name a label that stands directly in front of a `switch` statement or a `match`
  statement (sections 6.4 and 6.5) that encloses the `break`, and then end that statement.

```
fn search(i32 target) {
outer:
  for (i32 i = 0; i < 10; i++) {
    for (i32 j = 0; j < 10; j++) {
      if (j > i) {
        continue outer;            // the next iteration of the outer loop
      }
      if (i * j == target) {
        break outer;               // ends both loops
      }
    }
  }
}

fn wrongLabels(bool flag) {
check:
  if (flag) {
    break check;                   // error: check does not stand in front of a loop
  }
first:
  for (i32 i = 0; i < 3; i++) { }
  for (i32 j = 0; j < 3; j++) {
    continue first;                // error: the loop after first does not enclose this continue
  }
}
```

### 6.3 defer

A **`defer` statement** is the keyword `defer` followed by exactly one statement or by a block. That statement or
block is the **deferred statement** of the `defer` statement. Examples: `defer delete p;`, `defer close(f);` and
`defer { … }`, where `p` and `f` are placeholders for variables and `close` for a function.

- **Pending.** Executing a `defer` statement does not execute its deferred statement. It makes the deferred statement
  **pending** in the block in which the `defer` statement stands directly, that is, not in a block inside it and not
  in a block around it.
- **When a deferred statement runs.** When a block is left, the deferred statements that are pending in it run, in
  the reverse order in which they became pending: the one that became pending last runs first. A deferred statement
  that has run is no longer pending. A block is left
  - when its end is reached,
  - by a `return` inside it (section 5.2),
  - by a `break` or `continue` inside it that continues the program outside the block (sections 6 and 6.2).
    `continue` leaves the body of its loop, because it ends the current iteration (section 6).

  The body of a loop is a block (section 6). A deferred statement that becomes pending in it therefore runs at the
  end of each iteration: before the third part of a `for` head is executed and before the condition is evaluated
  again.
- **Several blocks.** When a `return`, `break` or `continue` leaves several blocks at once, the blocks are left one
  after the other, from the innermost to the outermost. The pending deferred statements of each block run when that
  block is left.
- **Falling through.** In the old form of a `switch` and of a `match`, each case clause is a block (section 6.4).
  When the program falls through from one case clause into the next, the end of the block of the first case clause
  is reached: its pending deferred statements run before the first statement of the next case clause runs.
- **Values.** A deferred statement reads the values that it uses when it runs, not when its `defer` statement is
  executed: `defer delete p;` frees what `p` points to when the block is left (section 8.6). While the pending
  deferred statements of a block run, the local variables declared in that block, and the owned arrays among them
  (section 8.1), still exist.
- **Names.** A name in a deferred statement refers to the declaration that is valid at the place of the `defer`
  statement (section 5.1; inside a `with` block section 11.1). A local variable or local constant that is declared
  in the same block only after the `defer` statement is not valid in its deferred statement; a name that refers to
  no declaration at that place is an error (section 5.1).
- **Leaving a deferred statement.** A `return`, `break` or `continue` in a deferred statement must not continue the
  program outside the deferred statement; otherwise it is an error. `defer { return 1; }` and `defer break;` are
  therefore errors.
- **`defer` inside a deferred statement.** A `defer` statement may stand in a deferred statement that is a block. Its deferred statement
  becomes pending in the block in which it stands directly, by the rule *Pending*, and runs when that block is left.
- **Runtime errors.** When a runtime error (section 0.2) stops the program, the pending deferred statements do not
  run.

**Clarification:** A `defer` statement that is never executed makes nothing pending. When a block is left before
its `defer` statement is reached, for example by a `return` above it, its deferred statement does not run.

**Clarification:** A `break` or `continue` that refers to a loop inside the deferred statement does not continue
the program outside the deferred statement, and neither does a `return` in the body of a lambda (section 13.2)
inside the deferred statement, because that `return` ends only the lambda. All three are allowed.

**Clarification:** Every body of a function, a method, a constructor, a destructor and a lambda is a block (section 6), and so is
every body of `if`, `else`, `while`, `for`, every `with` block (section 11) and every `synchronized` block (section
14.3). A `defer` statement directly in the body of a lambda becomes pending in that body and runs when that body is
left, at each call of the lambda. A `defer` statement directly in a `with` block runs when the `with` block is left.

**Clarification on places.** A `defer` statement is a statement and stands only where a statement may stand:

- At the top level of a module it is an error, because only the declarations listed in section 5.1 may stand there.
- A starting value, also that of a `static` field (section 10.6), is an expression (section 0.2). A `defer`
  statement can stand in it only inside the body of a lambda, and there this section applies as in every body.
- `if (c) defer f();` is an error, because the body of `if` must be a block (section 6); `c` and `f` are
  placeholders. In `if (c) { defer f(); }`, `f()` runs when the block of `if` is left.
- A directive `#case` (section 16.3) is not the keyword `case` of a `switch` (section 6.4). It only selects source
  text; a `defer` statement in a selected branch is an ordinary statement of the block in which it stands.

The following is not fixed yet:

- whether `return y;` (`y` is a placeholder for an expression) computes the value of `y` before or after the pending
  deferred statements of the blocks that it leaves run, and with it whether a deferred statement can change the
  value that a function returns or the exit code that `main` returns;
- what holds for `goto` (section 6.1): a `goto` in a deferred statement to a label outside it, a `goto` from outside
  to a label inside a deferred statement, whether the pending deferred statements of a block run when a `goto`
  leaves the block, and a `goto` that jumps over a `defer` statement or back to a place before it;
- whether a declaration of a local variable or local constant, a statement with a label in front of it (section
  6.1) or another `defer` statement may stand directly after `defer`, without a block around it;
- whether a `yield` statement (section 7.6) that leaves blocks makes their pending deferred statements run, as a
  `return` does, and whether a `yield` statement in a deferred statement is an error;
- whether the pending deferred statements of a `synchronized` block run before or after its locks are released
  (section 14.3), and whether the pending deferred statements of the body of a `synchronized` method run before or
  after the locks that a call of the method takes are released (section 14.5);
- what happens to pending deferred statements when the program ends in another way than by a runtime error or by
  leaving the body of `main`, for example when a function bound with `import_from` (section 15) ends the process,
  and when `main` is left while another thread still has pending deferred statements.

```
fn order() {
  defer print("1");
  defer print("2");
  print("3");                      // output: 3
}                                  // output: 21 (the deferred statements, the last one first)

fn eachIteration() {
  for (i32 i = 0; i < 3; i++) {
    defer print("b");
    print("a");                    // output: a (in each iteration)
  }                                // output: b (at the end of each iteration, before i++)
}                                  // the whole output is ababab

fn nested(bool early) {
  defer print("c");
  if (early) {
    defer print("b");
    print("a");
    return;                        // leaves the block of if, then the body: output bc
  }
  print("d");
}                                  // nested(true) writes abc, nested(false) writes dc

fn notReached(bool early) {
  if (early) {
    return;                        // the defer below is not executed: nothing is pending
  }
  defer print("x");
}

fn innerDefer() {
  defer {
    defer print("y");
    print("x");
  }                                // when the body is left: x, then y (the inner block is left)
  print("w");
}                                  // the whole output is wxy

fn allowedInside() {
  defer {
    for (i32 i = 0; i < 3; i++) {
      if (i == 1) {
        break;                     // ends the loop inside the deferred statement
      }
    }
    @fn i32 () g = lambda i32 () { return 1; };   // return ends only the lambda
  }
}

fn i32 mistakes(bool flag) {
  for (i32 i = 0; i < 3; i++) {
    defer break;                   // error: break continues the program outside the deferred statement
    defer { continue; }            // error: continue continues the program outside the deferred statement
  }
  defer { return 1; }              // error: return leaves the deferred statement
  defer print(later);              // error: later is declared only after the defer statement
  str later = "x";
  if (flag) defer print("x");      // error: the body of if must be a block
  return 0;
}

defer print("top");                // error: a defer statement at the top level
```

### 6.4 switch

A **`switch` statement** has the form `switch (v) { … }`, where `v` is a placeholder for an expression. `v` is the
**selector**. Between `{` and `}` stand the **case clauses** of the `switch`. A `switch` can also stand as an
expression (section 7.6); this section holds for it as well, except where section 7.6 says otherwise. In this
section, *a `switch`* means a `switch` statement or a `switch` expression.

```
fn choose(i32 k, i32 count) {
  switch (k) {                     // the new form
    case 1, 2 -> retry();
    case 3 -> { log(k); stop(); }
    default -> fail();
  }
  switch (k) {                     // the old form
    case 1:
      i32 n = 5;
      defer log(n);
    case 2:                        // falls through from case 1: the block of case 1 ends, log(n) runs
      count++;
      break;                       // ends the switch
    default:
      fail();
  }
}
```

In this example and in the examples below, `retry`, `log`, `stop` and `fail` are placeholders for functions.

- **Case clauses.** A case clause begins with `case`, followed by one or more **case values** separated by `,`, or it
  begins with `default`. A case clause that begins with `default` is the **`default` clause**, and so is the case
  clause `case null, default` (below).
- **New form.** In the **new form**, `->` follows the case values or `default`. In a `switch` statement, a block or a
  call followed by `;` stands after `->` (in a `switch` expression: section 7.6). When the case clause is chosen, its
  block or its call runs, and then the `switch` ends. Whether another statement than a block or a call may stand
  directly after `->`, for example `case 1 -> x = 0;` or `case 1 -> return;` (`x` is a placeholder), is not fixed
  yet.
- **Old form.** In the **old form**, `:` follows the case values or `default`. After `:` stand any number of
  statements, up to the next `case`, the next `default` or the `}` of the `switch`. These statements form a block of
  their own (section 6), although they do not stand between `{` and `}`: a local variable or local constant that is
  declared in a case clause is valid only up to the end of that case clause (section 5.1). When the case clause is
  chosen, its statements run. When the end of its statements is reached, the program **falls through**: it goes on
  with the first statement of the next case clause, without comparing the case values of that case clause, and so
  on, until a `break;` ends the `switch` or the end of the last case clause is reached. Falling through ends the
  block of the case clause that is left; section 6.3 says that its pending deferred statements run then.
- **One form.** All case clauses of a `switch` use the same form. A `switch` with case clauses of both forms is an
  error.
- **Selector.** The selector must have an integer type, the type `chr`, the type `str`, or the type of a class or of
  an interface; otherwise it is an error. A selector of the type `bool`, `f32` or `f64` is therefore an error. The
  selector is evaluated once, before a case clause is chosen. Section 10.7 says which case clauses a `switch` has
  whose selector has the type of a class or of an interface.
- **Case values.** When the selector has an integer type, the type `chr` or the type `str`, each case value other
  than `null` (item *null*) must be fixed at compile time: a literal (section 2), a global constant, or an expression
  that is fixed at compile time in the sense of section 8.4; otherwise it is an error. Section 8.4 says that it is not
  fixed yet whether an expression with a cast is fixed at compile time.
- **Type of a case value.** A case value whose type is the type of the selector fits the selector. An integer
  literal or a character literal as a case value gets the type of the selector when the selector has an integer
  type and the value of the literal lies in the range of that type (section 4.2). Whether a case value that does not
  fit the selector is an error or a case value that never matches is not fixed yet. Examples: `case 300` with a
  selector of type `u8`, `case "a"` with a selector of type `i32`, and a global constant of type `i64` with a
  selector of type `i32`.
- **null.** When the selector has the type `str` or the type of a class or of an interface, its value can be `null`
  (section 0.2). `case null` is allowed there: it matches the value `null`. `case null, default` is allowed as well:
  it is the `default` clause and also matches `null`. When the value of the selector is `null` and the `switch` has
  no `case null` (also not as `case null, default`), the program stops with a runtime error (section 0.2), also when
  the `switch` has a `default` clause: the `default` clause alone never matches `null`. `case null` with a selector
  of another type is an error. Whether `null` may stand together with case values in one case clause, as in
  `case null, "a"`, is not fixed yet; section 10.7 says what holds for `null` together with a type pattern.
- **Choosing a case clause.** The case clause is chosen one of whose case values matches the value of the selector.
  A case value of an integer type or of the type `chr` matches when it has the same value as the selector. A case
  value of type `str` matches when it has the same contents as the value of the selector: a `switch` compares the
  contents of two `str` values, not their addresses as `==` does (section 8.5). What exactly *the same contents*
  means, for example the same length and the same UTF-16 code units, is not fixed yet. When no case value matches
  and the value of the selector is not `null`, the `default` clause is chosen; when there is no `default` clause
  either, no case clause is chosen, and the `switch` statement ends. For the value `null`, item *null* says what
  holds.
- **The same value twice.** The same value as two case values of one `switch`, in one case clause or in two case
  clauses, is an error: `case 1, 1 ->` is an error, and so is `case LIMIT ->` after `case 10 ->`, where `LIMIT` is a
  global constant with the value 10. Two `str` case values with the same spelling are the same value. Which other
  `str` case values are the same value depends on what *the same contents* means (above) and is not fixed yet.
- **Never chosen.** A case clause that can never be chosen is an error only in these cases: one of its case values
  has a value that already stands in an earlier case clause (previous item), and the case of a type pattern that
  section 10.7 names. For no other reason is a case clause an error because it can never be chosen, except where
  this section says *is not fixed yet* (a case value that does not fit the selector). A case clause of a `match`
  (section 6.5) and a case clause after a case clause with `when` (section 10.7) are therefore never such an error.
- **default.** A `switch` statement may have no `default` clause. A `switch` expression (section 7.6) and a `switch`
  with a type pattern (section 10.7) must have one; otherwise it is an error. Whether the `default` clause may stand
  at every place or only as the last case clause, and whether a `switch` may have more than one `default` clause,
  is not fixed yet.
- **break and continue.** In both forms, `break;` ends the innermost `switch` statement that encloses it, unless a
  loop or a `match` statement inside the `switch` statement encloses it (section 6). `continue;` in a `switch`
  statement refers to the loop that encloses the `switch` statement; without such a loop it is an error (section 6).

Not fixed yet is:
- whether a `switch` may have no case clause at all, as in `switch (k) { }` (`k` is a placeholder);
- how a case clause is read whose case value contains the operator `->` (section 9.1) or a conditional operator
  (section 7.1), and whether it is an error, for example `case p->ok -> f();` and `case c ? a : b:`, where `p`,
  `ok`, `f`, `c`, `a` and `b` are placeholders;
- what holds for a `goto` and the case clauses of a `switch` (section 6.1);
- whether `break name;` may end a `switch` statement (section 6.2).

```
const i32 LIMIT = 10;

fn texts(str s) {
  switch (s) {
    case null -> stop();
    case "start", "go" -> retry(); // compares the contents of s with "start" and with "go"
    default -> fail();
  }
  switch (s) {
    case "x" -> stop();            // when s is null: a runtime error, because there is no case null
  }
}

fn wrongSwitches(i32 k, bool flag, f64 x, i32 limit) {
  switch (flag) {                  // error: the selector has the type bool
    default -> stop();
  }
  switch (x) {                     // error: the selector has the type f64
    default -> stop();
  }
  switch (k) {
    case 1 -> stop();
    case 2: stop();                // error: the old form after the new form
  }
  switch (k) {
    case 10, 11 -> stop();
    case LIMIT -> fail();          // error: the value 10 already stands in an earlier case clause
  }
  switch (k) {
    case limit -> stop();          // error: limit is a parameter, not fixed at compile time
  }
  switch (k) {
    case null -> stop();           // error: case null with a selector of type i32
  }
  switch (k) {
    case 1:
      i32 n = 5;
    case 2:
      n++;                         // error: n is valid only in the case clause of case 1
  }
}
```

### 6.5 match

A **`match` statement** has the form `match { … }`: `{` follows `match` directly, without a selector. Between `{`
and `}` stand case clauses, in the new form or in the old form of section 6.4. After `case` stands one expression,
the **match condition** of the case clause; after `default` stands none. A `match` can also stand as an expression
(section 7.6); this section holds for it as well, except where section 7.6 says otherwise. In this section, *a
`match`* means a `match` statement or a `match` expression.

```
fn decide(i32 size, i32 count, i32 item) {
  match {
    case isEmpty(size) -> wait();
    case count > LIMIT -> flush();
    default -> push(item);
  }
}
```

In this example and in the example below, `isEmpty`, `wait`, `flush`, `push` and `stop` are placeholders for
functions and `LIMIT` for a global constant.

- **Match condition.** Each match condition must have the type `bool`; otherwise it is an error. A match condition
  may be any expression of this type, also a call. A `match` never calls a function pointer (section 13.3) itself:
  with a variable `check` of type `@fn bool ()`, `case check ->` is an error, and `case check() ->` is allowed.
- **Order.** The match conditions are evaluated from the top to the bottom. The case clause of the first match
  condition whose value is `true` is chosen; no further match condition is evaluated after it. When no match
  condition has the value `true`, the `default` clause is chosen. When there is no `default` clause either, no case
  clause is chosen, and the `match` statement ends.
- **Forms.** The new form and the old form of section 6.4 hold for a `match` as for a `switch`. In the new form,
  the program does not fall through. In the old form, each case clause is a block, and the program falls through
  into the following case clauses until a `break;` ends the `match`, without evaluating their match conditions. A
  `match` with case clauses of both forms is an error. After `->` in a `match` statement stands what section 6.4
  says for a `switch` statement.
- **default.** A `match` statement may have no `default` clause. A `match` expression must have one (section 7.6).
- **break and continue.** `break;` ends the innermost `match` statement that encloses it, unless a loop or a
  `switch` statement inside the `match` statement encloses it (section 6). `continue;` follows section 6 as in a
  `switch` statement.
- **No selector, no type pattern.** A `match` has no selector, no type pattern and no `when` (section 10.7):
  `match (x) { … }` and `match x { … }` are errors (`x` is a placeholder).
- **Never chosen.** A match condition never makes its case clause or a later one an error because it can never be
  chosen, also when the value of the match condition does not depend on the running program: in
  `match { case true -> f(); case x > 0 -> g(); }` (`f`, `g` and `x` are placeholders), the second case clause is
  allowed.

Not fixed yet is:
- whether a case clause of a `match` may have more than one match condition, separated by `,`;
- whether a match condition whose value does not depend on the running program, such as `true`, gives a warning;
- for a `match` as well, what section 6.4 lists as not fixed yet for a `switch`: the statements directly after `->`,
  the place and the number of `default` clauses, a `match` without case clauses, the operators `->` and `?` with `:`
  in a match condition, `goto`, and `break name;`.

```
fn wrongMatches(i32 count, bool ready, @fn bool () check) {
  match {
    case count -> stop();          // error: count has the type i32, not bool
  }
  match {
    case check -> stop();          // error: a match does not call the function pointer; one writes check()
  }
  match (ready) {                  // error: a match has no selector
    case ready -> stop();
  }
  match {
    case ready -> stop();
    case !ready: stop();           // error: the old form after the new form
  }
}
```

### 6.6 for-each

A **for-each loop** runs its body once for each element of an array (section 8) or once for each UTF-16 code unit
of a `str` (section 8.5). It has one of two forms, where `T` is a placeholder for a type, `x` for a name and `a`
for an expression:

- the **copy form** `for (T x : a) { … }`;
- the **`&` form** `for (&T x : a) { … }`.

```
fn values() {
  i32[] values = {1, 2, 3};
  for (i32 x : values) {
    x = 0;                         // x is a copy: values stays {1, 2, 3}
  }
  for (&i32 x : values) {
    x = 0;                         // x stands for the element: values becomes {0, 0, 0}
  }
}
```

- **The expression.** `a` must have an array type or the type `str`; otherwise it is an error. For a `str`, the
  loop runs once for each UTF-16 code unit `a[i]` (section 8.5); in this section such a code unit counts as an
  element, and its element type is `chr`.
- **Evaluation.** `a` is evaluated once, before the first iteration. The loop runs over the array or the `str` that
  this value gives, also when a variable in `a` gets another value in the body. The number of iterations is the
  value of `a.length` (sections 8.4 and 8.5); it is taken at runtime, so a for-each loop also runs over an array of
  type `T[]` whose length is not known (section 8.4). When the value of `a` is `null`, what holds is what section
  8.7 says for `a.length` with the value `null`.
- **Order.** The iterations take the elements in the order of their indices: the first iteration takes the element at
  index 0, each further iteration the element at the next index, the last one the element at index `a.length - 1`.
  In the copy form, the copy of an element is made at the beginning of the iteration that takes it, and not earlier.
  When the body writes an element that a later iteration takes, that iteration therefore gets a copy of the written
  value. For example, in the following function `x` is 1, then 2, then 9, and `show()` gives 129 (`show` is a
  placeholder for a function):

  ```
  fn i32 show() {
    i32[] values = {1, 2, 3};
    i32 sum = 0;
    for (i32 x : values) {
      sum = sum * 10 + x;
      values[2] = 9;               // the third iteration takes the element 9
    }
    return sum;                    // 129
  }
  ```
- **Copy form.** `x` is a new local variable of type `T`. Its scope is the body of the loop (section 5.1). At the
  beginning of each iteration, the copy of the element of that iteration is made, and `x` has this copy (item
  *Order*);
  a value assigned to `x` does not change the element. When a value of the element type may not be assigned to a
  variable of type `T` without a cast (section 4.1), it is an error. Whether `T` must be exactly the element type, or
  may also be another type to which a value of the element type may be assigned without a cast, is not fixed yet.
- **`&` form.** `x` stands for the element of each iteration, as a reference parameter stands for the variable of
  the caller (section 13.1): reading `x` reads the element, and a value assigned to `x` is assigned to the element.
  The scope of `x` is the body of the loop. `T` must be exactly the element type; otherwise it is an error (section
  13.1, *Type*). The `&` form is an error when `a` is a constant owned array (section 8.1) and when `a` has the type
  `str`, because their elements must not be written (sections 8.1 and 8.5). When `a` is an object reference that
  points to a constant owned array, a value assigned to `x` is a write through that object reference; section 8.1
  says that it is not fixed yet what holds for such a write.
- **break, continue and labels.** `break;` ends the loop, and `continue;` ends the current iteration; the next
  iteration follows (section 6). A label may stand directly in front of a for-each loop, and
  `break name;` and `continue name;` refer to it as to a `for` loop (section 6.2).
- The head stands between `(` and `)`, and the body must be a block; otherwise it is an error (section 6). A
  deferred statement that becomes pending in the body runs at the end of each iteration (section 6.3).

```
const i32[] PRIMES = {2, 3, 5, 7};

fn wrongLoops(i32 n, i32[] values, str s) {
  for (&i32 p : PRIMES) { }        // error: the & form over a constant owned array
  for (&chr c : s) { }             // error: the & form over a str
  for (i32 x : n) { }              // error: n is neither an array nor a str
  for (str t : values) { }         // error: a value of type i32 is not assigned to a str without a cast
  for (&i64 v : values) { }        // error: the & form needs exactly the element type i32
  for (i32 x : values) stop();     // error: the body must be a block
}
```

In this example, `stop` is a placeholder for a function.

## 7. Expressions

This section says how operators group with their operands (7.1), what may stand as the operand of the prefix
operators `&` and `@` (7.2), how operands are evaluated (7.3), and what the bit operators (7.4) and the shift and
rotation operators (7.5) compute. Section 4 gives the types of the operands of the other operators.

### 7.1 Precedence and Parentheses

Each operator in the following table has a **level**. An operator with a smaller level binds more strongly than an
operator with a greater level: it gets its operands first.

| Level | Operators                                                                                                    | Several in a row                         |
|-------|--------------------------------------------------------------------------------------------------------------|------------------------------------------|
| 1     | call `f(…)`, index `a[i]`, member `x.y`, member through a pointer `p->y`, `new`, `cast<T>(x)`, `unsafe_cast<T>(x)`, `lambda` | from left to right                       |
| 2     | the prefix operators unary `-`, `!`, `~`, `@` (dereference) and `&` (address)                                | from right to left                       |
| 3     | `*`, `/`, `%`                                                                                                | from left to right                       |
| 4     | `+`, `-`                                                                                                     | from left to right                       |
| 5     | `<`, `<=`, `>`, `>=`, `==`, `!=`, `instanceof`                                                               | not allowed                              |
| 6     | `&&`, `\|\|`                                                                                                 | only the same operator, left to right    |
| 7     | the conditional operator `c ? a : b`                                                                         | from right to left                       |

In the table, `f`, `a`, `i`, `x`, `y`, `p`, `T`, `c` and `b` are placeholders. The **outermost operator** of an
expression is the operator that is applied last, without counting operators inside parentheses: in `a + b * c` it is
`+`, in `(a + b) * c` it is `*`, and `(a + b)` has none.

- **Levels.** `a + b * c` is `a + (b * c)`; `-a * b` is `(-a) * b`; `a < b + 1` is `a < (b + 1)`;
  `a < b && c < d` is `(a < b) && (c < d)`; `!a && b` is `(!a) && b`; `-a[i]` is `-(a[i])`.
- **Several in a row.** Several operators of the level 1, 3 or 4 in a row group from left to right: `a.b[i]` is
  `(a.b)[i]`, `a - b - c` is `(a - b) - c`, and `a * b / c % d` is `((a * b) / c) % d`. A prefix operator applies to
  the expression after it, together with the postfix parts of that expression (level 1): `!!a` is `!(!a)`, and
  `-a.b` is `-(a.b)`.
- **Level 5.** An operand of an operator of level 5 must not have an operator of level 5 as its outermost operator;
  otherwise it is an error. `a < b < c`, `a == b == c` and `a < b == c < d` are errors;
  `(a < b) == (c < d)` is allowed.
- **Level 6.** `a && b && c` is `(a && b) && c`, and `a || b || c` is `(a || b) || c`. An operand of `&&` must not
  have `||` as its outermost operator, and an operand of `||` must not have `&&` as its outermost operator; otherwise
  it is an error. `a && b || c` is an error; `(a && b) || c` and `a && (b || c)` are allowed.
- **Level 7.** The conditional operator has the greatest level. Its condition may therefore be an expression with
  operators of the levels 1 to 6 without parentheses: `x > 0 && y > 0 ? a : b` is `(x > 0 && y > 0) ? a : b`. It
  groups from right to left: `p ? a : q ? b : d` is `p ? a : (q ? b : d)`. Between `?` and `:` stands an expression
  with operators of the levels 1 to 7, which may itself be a conditional operator: `p ? q ? a : b : d` is
  `p ? (q ? a : b) : d`. A conditional operator is the condition of another one only when it stands in parentheses:
  `(p ? q : r) ? a : b`, whereas `p ? q : r ? a : b` is `p ? q : (r ? a : b)`. For an operator without a level in
  the condition or in a branch, see the last item of this list. Section 7.3 says which branch is evaluated.
- **Operators without a level.** These binary operators have no level:
  - `&` (bitwise and, section 7.4),
  - `|` (section 7.4),
  - `^` (section 7.4),
  - `<<` (section 7.5),
  - `>>` (section 7.5),
  - `<<<` (section 7.5),
  - `>>>` (section 7.5).

  The operators of the levels 1 and 2 bind more strongly than they do: `-x << 2` is `(-x) << 2`, `~a & b`
  is `(~a) & b`, and `cast<u8>(x) & m` is `(cast<u8>(x)) & m`. Beyond that:
  - When an operand of an operator without a level has a binary operator as its outermost operator, that operator
    must be the same operator and the operand must be the left one; otherwise it is an error. The same operator in
    a row therefore groups from left to right: `a & b & c` is `(a & b) & c`, `a << b << c` is `(a << b) << c`, and
    `a <<< b <<< c` is `(a <<< b) <<< c`.
  - An operand of a binary operator of the levels 3 to 6 must not have an operator without a level as its outermost
    operator; otherwise it is an error.

  `a + b << 2`, `a << b + 2`, `x & 0xFF == 0`, `a & b | c`, `a << b >> c`, `a <<< b >>> c` and `a <<< b << c` are
  errors. `(a + b) << 2`, `(x & 0xFF) == 0` and `(a & b) | c` are allowed.
- Whether an operator without a level may stand without parentheses as the condition or as a branch of a
  conditional operator, for example in `a & b ? c : d` or in `p ? a | b : d`, is not fixed yet.

**Clarification:** `(` and `)` around an expression only group it; they never form a cast (section 4.1). Parentheses
around a whole expression or around an operand are always allowed, also where they are not needed: `(a * b) + c` is
the same as `a * b + c`.

```
fn groups(i32 a, i32 b, i32 c, u32 m, u32 n, bool p, bool q, i32 x, i32 y) {
  i32 r1 = a + b * c;              // a + (b * c)
  i32 r2 = a - b - c;              // (a - b) - c
  bool r3 = a < b && b < c;        // (a < b) && (b < c)
  bool r4 = (a < b) == (b < c);    // two comparisons need parentheses
  bool r5 = (p && q) || p;         // && and || need parentheses when mixed
  u32 r6 = (m & n) | m;            // & and | need parentheses when mixed
  u32 r7 = m << 2 << 1;            // (m << 2) << 1
  u32 r8 = ~m & n;                 // (~m) & n
  i32 r9 = a > 0 && b > 0 ? x : y; // (a > 0 && b > 0) ? x : y
  i32 r10 = p ? x : q ? y : a;     // p ? x : (q ? y : a)

  bool e1 = a < b < c;             // error: a comparison as an operand of a comparison
  bool e2 = p && q || p;           // error: && and || mixed without parentheses
  u32 e3 = m & n | m;              // error: & and | mixed without parentheses
  u32 e4 = m + n << 2;             // error: + and << mixed without parentheses
  bool e5 = m & n == m;            // error: & and == mixed without parentheses
}
```

### 7.2 Operands of the Prefix Operators & and @

By the levels of section 7.1, a postfix part directly after the operand of a prefix operator belongs to the operand.
A **postfix part** is `.` with a name, `->` with a name, an index `[…]` or the argument list `(…)` of a call. In
`@p.x`, for example, the operand of `@` is `p.x`.

- The operand of the prefix operator `&` (address, section 9.1) and of the prefix operator `@` (dereference,
  section 9.1) must be either a single name without a qualification, such as `x`, or an expression in parentheses
  `( … )`; otherwise it is an error. A name or an expression in parentheses with a postfix part after it is neither:
  `@p.x`, `@p->x`, `@a[i]`, `@f()`, `@(p).x`, `&a[i]`, `&(a)[i]` and `&o.f` are errors.
- A qualified name is not a single name: `&m.f` and `&K.s`, where `m` is a placeholder for an imported module, `f`
  for a function of it, `K` for a class and `s` for one of its `static` fields, are errors. One writes `&(m.f)` and
  `&(K.s)`.
- **Exception:** several `@` may stand directly one after the other, as in `@@pp`. The rule then holds for the
  operand of the last `@`: `@@pp` is allowed, `@@pp.x` is an error. A chain that mixes `&` and `@` is an error:
  `&@p` and `@&x` are errors.

**Clarification:** This rule does not apply to the binary operator `&` (bitwise and, section 7.4): `x & 0xFF` is
allowed. It does not apply in types either: `@@i32`, `@i32[]`, `@fn i32 (i32)` and `&i32` are types (sections 9.1,
13.1 and 13.3).

**Clarification:** `@p++;` is `(@p)++;`, because `++` stands only in a statement of its own (section 6).

```
i32 a = (@p).x;                    // the field x of the object to which p points
i32 b = @(o.ptr);                  // the value to which the field ptr points
i32 c = (@q)[1];                   // q points to an array; element 1 of that array
i32 d = @(r[1]);                   // the value to which element 1 of r points
@i32 e = &(numbers[2]);            // the address of an element
@i32 g = &(o.count);               // the address of a field
@@pp = 9;                          // several @ in a row
@p2++;                             // (@p2)++

i32 h = @p.x;                      // error: the operand of @ is p.x
i32 k = @r[1];                     // error: the operand of @ is r[1]
i32 m = @(p).x;                    // error: .x follows the parentheses
@i32 n = &numbers[2];              // error: the operand of & is numbers[2]
@i32 s = &o.count;                 // error: the operand of & is o.count
@i32 t = &@p2;                     // error: & and @ mixed in one chain
```

In this example, `p` is a placeholder for a pointer to an object with the field `i32 x`, `o` for an object with the
fields `@i32 ptr` and `i32 count`, `q` for a pointer to an array of `i32`, `r` for an array of pointers to `i32`,
`numbers` for an array of `i32`, `pp` for a pointer to a pointer to `i32`, and `p2` for a pointer to `i32`.

### 7.3 Evaluation

- `x && y`, where `x` and `y` are placeholders for expressions: `x` is evaluated first. When its value is `false`,
  the result is `false` and `y` is not evaluated; otherwise the result is the value of `y`.
- `x || y`: `x` is evaluated first. When its value is `true`, the result is `true` and `y` is not evaluated;
  otherwise the result is the value of `y`.
- `c ? a : b`, where `c`, `a` and `b` are placeholders for expressions: `c` is evaluated first. When its value is
  `true`, `a` is evaluated and its value is the result; otherwise `b` is evaluated and its value is the result. The
  other branch is not evaluated. Section 4.4 gives the type of the result.
- Not fixed yet is in which order the operands of the other operators and the arguments of a call are evaluated,
  in which order the left side and the right side of an assignment are evaluated, and whether the left side `x` of
  a compound assignment such as `x += y` is evaluated once or twice (for example `a[next()] += 1`, where `a` is a
  placeholder for an array and `next` for a function).

```
fn bool says(str text, bool value) {
  print(text);
  return value;
}

fn evaluation() {
  bool r = says("a", false) && says("b", true);                  // output: a
  bool s = says("c", true) || says("d", true);                   // output: c
  bool t = says("e", true) ? says("f", true) : says("g", true);  // output: e, then f
}
```

### 7.4 Bit Operators

- The operands of the binary operators `&`, `|` and `^` and the operand of the prefix operator `~` must have an
  integer type; otherwise it is an error. The two operands of `&`, `|` and `^` have the same type (section 4.1).
  The result has the type of the operands.
- The bit operators work on the bit pattern of their operands. The bit pattern of a value of an integer type has N
  bits, where N is the number of bits of the type (section 3). For an unsigned integer type it is the binary
  representation of the value. For a signed integer type it is the binary representation of the value when the
  value is 0 or greater, and the binary representation of the value plus 2^N when the value is negative (two's
  complement).
- `x & y` has a 1 at each position at which both bit patterns have a 1. `x | y` has a 1 at each position at which
  at least one of them has a 1. `x ^ y` has a 1 at each position at which exactly one of them has a 1. `~x` has a 1
  at each position at which `x` has a 0. All other positions are 0. The result is the value of the type whose bit
  pattern this is. In this item, `x` and `y` are placeholders for expressions.

```
u8 a = 0b1100;
u8 b = 0b1010;
u8 c = a & b;                      // 0b1000, the value 8
u8 d = a | b;                      // 0b1110, the value 14
u8 e = a ^ b;                      // 0b0110, the value 6
u8 f = ~a;                         // 0b1111_0011, the value 243
i8 g = -1;
i8 h = ~g;                         // the bit pattern of -1 is 0b1111_1111, so h is 0
i32 v = 5;
i32 w = v & cast<i32>(a);          // both operands have the type i32

f64 x = 1.0;
f64 y = x & x;                     // error: & needs operands of an integer type
bool t = true;
bool u = t | t;                    // error: | needs operands of an integer type, also for bool
i32 z = v & a;                     // error: i32 and u8 are different types (section 4.1)
```

### 7.5 Shift and Rotation Operators

`x << n` and `x >> n` shift, `x <<< n` and `x >>> n` rotate. In this section, `x` is a placeholder for the left
operand, `n` for the right operand, the **width**, and N for the number of bits of the type of `x` (section 3).

- `x` must have an integer type, and `n` must have an integer type; otherwise it is an error. The two types may
  differ: `n` may have any integer type, whatever the type of `x` is. The result has the type of `x`.
- The operators work on the bit pattern of `x` (section 7.4). The width of `<<` and `>>` is never reduced modulo N
  or masked.
- **`x << n`** moves every bit of `x` by `n` positions to the left. Bits that pass the leftmost position are lost,
  and the positions on the right are filled with 0. When `n` is N or greater, the result is 0.
- **`x >> n`** moves every bit of `x` by `n` positions to the right. Bits that pass the rightmost position are lost.
  On an unsigned integer type, the positions on the left are filled with 0. On a signed integer type, they are
  filled with the leftmost bit of `x` (the sign bit). When `n` is N or greater, the result is 0 on an unsigned
  integer type; on a signed integer type every bit of the result is the sign bit, so the result is 0 when `x` is 0
  or greater and −1 when `x` is negative.
- **Negative width.** When `n` is negative, `x << n` is the same as `x >> m`, and `x >> n` is the same as `x << m`,
  where m is the mathematical absolute value of `n`, without overflow (for the `i8` value −128, m is 128). When m is
  N or greater, the two items above hold for the new direction.
- **`x <<< n`** rotates the bits of `x` to the left: a bit that passes the leftmost position comes back at the
  rightmost position. **`x >>> n`** rotates to the right. Both work on every integer type, also on a signed one.
  The width is taken modulo N first: the number of positions is the value from 0 to N − 1 (both included) that
  differs from `n` by a multiple of N, also when `n` is negative.
- The compound assignments `x <<= n;`, `x >>= n;`, `x <<<= n;` and `x >>>= n;` (section 6) follow the same rules.

**Clarification:** `>>>` is a rotation. It is not, as in Java, a shift to the right that fills with 0.

**Forming `>>`, `>>=`, `>>>` and `>>>=`.** There are no tokens `>>`, `>>=`, `>>>` and `>>>=` (section 2.9). These
operators are formed from the tokens `>` and `>=`:

- `>>` from the tokens `>`, `>`; `>>=` from `>`, `>=`; `>>>` from `>`, `>`, `>`; and `>>>=` from `>`, `>`, `>=`.
- The tokens form the operator only when both of these hold:
  1. They stand directly one after the other, with no character between them (no whitespace and no comment), and
     all of them in the same place: either all of them in the text of the module, or all of them in the `#define`
     line of one macro (section 16.4), from the same replacement of that macro. A token in an argument of a macro
     with parameters stands where it is written, not at the parameter in the `#define` line of that macro: a token
     written in the text of the module stands there, a token written in the `#define` line of another macro stands
     in that line, and a token that comes from the replacement of another macro stands in the `#define` line of that
     other macro. In `ID(t >> 2)`, where `ID` is a placeholder for a macro with one parameter, the two `>` stand in
     the text of the module and form `>>`. In `ID(t SHR 2)`, where `SHR` is a placeholder for a macro defined as
     `>>`, the two `>` come from the same replacement of `SHR` and form `>>` as well.
  2. At their position, after a complete operand, a binary operator or an assignment operator is expected.
- Inside a type parameter list or a type argument list that was opened with `<`, the tokens never form an operator,
  also when the list stands in an expression. Each `>` there closes a list.
- When three tokens fulfil the conditions for `>>>` or `>>>=`, they form `>>>` or `>>>=`, never `>>` followed by `>`
  or `>=`.

**Clarification:** `x >>= 2;` is a statement, and its tokens `>`, `>=` still form the operator `>>=`. `a > > b`, with
a space between the two `>`, is not a shift but an error.

```
u8 a = 1;
u8 b = a << 3;                     // 8
u8 c = a << 9;                     // 0: the width 9 is at least 8, the number of bits of u8
i8 d = -4;
i8 e = d >> 1;                     // -2: the sign bit fills the left position
i8 f = d >> 9;                     // -1: every bit is the sign bit
i64 w = -2;
u8 g = b << w;                     // the same as b >> 2: 2
u8 h = 0b1000_0001;
u8 k = h <<< 1;                    // 0b0000_0011, the value 3
u8 m = h <<< 9;                    // the same as h <<< 1, because 9 - 8 = 1
u8 n = h >>> -1;                   // the same as h >>> 7 and as h <<< 1
i8 q = -128;
i8 r = q <<< 1;                    // the bit pattern 0b1000_0000 becomes 0b0000_0001: 1
u32 s = 1;
s <<= w;                           // the width may have another integer type than s
u32 t = s >> 2;                    // the tokens >, > form the operator >>
t >>= 1;                           // the tokens >, >= form the operator >>=
t >>>= 3;                          // the tokens >, >, >= form the operator >>>=

f64 x = 1.0;
f64 y = x << 1;                    // error: the left operand must have an integer type
u8 z = a << 1.5;                   // error: the width must have an integer type
i64 big = a << 1;                  // error: the result has the type u8 of a, not i64
bool v = t > > 2;                  // error: a space between the two >
bool u = t >/**/> 2;               // error: a comment between the two >
```

Macros (section 16.4): when both tokens `>` come from the same replacement of a macro and stand together in its
`#define` line, they form `>>`. When one `>` comes from a macro and the other from the text after its use, they do
not.

```
#define SHR >>
#define G >

u32 a = b SHR 2;                   // the shift b >> 2
bool c = b G> 2;                   // error: one > comes from G, the other one does not
```

In this example, `b` is a placeholder for a variable of type `u32`.

### 7.6 switch and match Expressions

A `switch` (section 6.4) and a `match` (section 6.5) can stand as an expression: a **`switch` expression** or a
**`match` expression**. Its value is the result of the case clause that is chosen (below).

```
fn i32 sizes(i32 k, i32 small, i32 large) {
  i32 size = switch (k) {          // the new form
    case 1 -> small;
    case 2 -> { i32 t = compute(); yield t * 2; }
    default -> large;
  };
  i32 old = switch (k) {           // the old form
    case 1:
      log(k);                      // falls through into case 2
    case 2:
      yield small;
    default:
      yield large;
  };
  i32 level = match {
    case k > LIMIT -> large;
    default -> small;
  };
  return size + old + level;
}
```

In this example and in the example below, `compute` and `log` are placeholders for functions and `LIMIT` for a
global constant.

- Sections 6.4 and 6.5 hold for a `switch` expression and a `match` expression, together with the rules of this
  section.
- **default.** A `switch` expression and a `match` expression must have a `default` clause; otherwise it is an
  error.
- **Results.** In the new form, after `->` stands either an expression followed by `;` or a block. Such an
  expression is a **result** of the `switch` expression or `match` expression. The expression of each `yield`
  statement that ends the `switch` expression or `match` expression (below) is a result as well. Section 4.5 gives
  the type of the `switch` expression or `match` expression.
- **yield.** A **`yield` statement** is `yield y;`, where `y` is a placeholder for an expression. It ends the
  innermost `switch` expression or `match` expression that encloses it, and the value of `y` is the value of that
  expression. A `yield` statement that no `switch` expression and no `match` expression encloses is an error, also
  when a `switch` statement or a `match` statement encloses it.
- **Every path ends with yield.** In the new form, every path (section 8.8) through a block after `->` must end with
  a `yield` statement; otherwise it is an error. In the old form, the program may fall through from a case clause
  into the following ones; every path from the beginning of a case clause must reach a `yield` statement before the
  end of the last case clause; otherwise it is an error. Where section 8.8 says that it is not fixed yet which paths
  count, this rule is not fixed yet either.
- **Leaving the expression.** A `break`, `continue` or `return` that would continue the program outside the
  `switch` expression or `match` expression is an error. Allowed are a `break` that ends a loop, a `switch`
  statement or a `match` statement inside the expression, a `continue` that refers to a loop inside the expression,
  and a `return` in the body of a lambda (section 13.2) inside the expression, because that `return` ends only the
  lambda.
- **Place.** A `switch` expression and a `match` expression may stand where an expression may stand. Whether one may
  stand without parentheses as an operand of an operator (section 7.1) or with a postfix part directly after it
  (section 7.2), for example `1 + switch (k) { … }` or `switch (k) { … }.length`, is not fixed yet.

Not fixed yet is:
- whether a `yield` statement in the body of a lambda (section 13.2) that stands in a `switch` expression or a
  `match` expression refers to that expression or is an error;
- what section 6.3 lists as not fixed yet for a `yield` statement and deferred statements.

```
fn i32 wrongExpressions(i32 k, i32 a) {
  i32 v = switch (k) {             // error: a switch expression without a default clause
    case 1 -> a;
  };
  for (i32 i = 0; i < 3; i++) {
    i32 w = switch (k) {
      case 1 -> {
        if (a > 0) {
          break;                   // error: break would continue the program outside the switch expression
        }
        yield a;
      }
      default -> a;
    };
  }
  i32 u = switch (k) {
    case 1 -> {
      if (a > 0) {
        yield a;
      }
    }                              // error: a path through the block does not end with yield
    default -> a;
  };
  yield a;                         // error: no switch expression and no match expression encloses this yield
  return a;
}
```

## 8. Arrays, Text and Memory

This section says what arrays are (this introduction), which arrays own their memory (8.1), how `new` creates
arrays (8.2), how a pattern fills an array (8.3), how elements and the length are reached (8.4), what a `str` is
(8.5), how `delete` frees memory (8.6), what holds for an access through `null` (8.7) and what a path is in sections
8.4, 8.6, 8.7 and 9.4 (8.8). The program manages its
memory itself: memory that `new` takes is freed only by `delete`.

- **array**: a sequence of values of one type. The values are the **elements** of the array, their type is its
  **element type**. An array type is written `T[]`, where `T` is a placeholder for the element type; the declaration
  of an owned array may also write `T[N]` (section 8.1).
- **length**: the number of elements of an array. It is fixed when the array is created and never changes.
- **heap array**: an array that `new` creates (section 8.2). An owned array (section 0.2) is not a heap array.
- **array literal**: `{`, the elements, `}`. Two elements are separated by `,`: `{1, 2, 3}`. Each element must have
  the element type of the array; otherwise it is an error (section 4.1, first table).
- **starting-value literal**: an array literal, a string literal with the prefix `u8` (section 2.7) or a pattern
  (section 8.3) that stands directly after `=` in the declaration of a variable, a constant or a field. An
  expression that begins with `new` is never a starting-value literal.
- **zero value** of a type: `0` for an integer type, `0.0` (positive zero) for a floating-point type, `false` for
  `bool`, the code unit with the number 0 (U+0000) for `chr`, and `null` for a pointer type, a function pointer type
  and a type whose values are object references.

An array literal and a string literal with the prefix `u8` must not stand anywhere else than as a starting-value
literal or after `new` (section 8.2); otherwise it is an error. `sum({1, 2})`, `r = {1, 2};` and `return u8"abc";`
are errors (`sum` is a placeholder for a function, `r` for a variable). An array literal inside an array literal does
not stand directly after `=` either: `i32[][] m = {{1, 2}, {3}};` is an error.

Whether an array literal without elements (`{}`) and a string literal with the prefix `u8` whose value is empty
(`u8""`, and a text block with the prefix `u8` whose value is empty) are allowed is not fixed yet, both as a
starting-value literal and after `new` (`new T[] {}`, `new u8""` and `new` before such a text block; section 8.2).

### 8.1 Owned Arrays

A declaration of a variable, a constant or a field declares an owned array (section 0.2) in exactly these two cases:

1. Its type is written with a length, `T[N]`, where `N` is a placeholder for the length: `u8[256] b;` has the length
   256, `i32[5] c = {1, 2};` the length 5.
2. Its type is `T[]` and its starting value is a starting-value literal. The length is the number of elements of the
   literal: `i32[] s = {1, 2, 3};` has the length 3, `u8[] t = u8"äb";` has the length 3 (the bytes C3 A4 62). A
   literal without elements is covered by the sentence on empty literals in the introduction of section 8.

Every other declaration whose type is an array type declares a variable, constant or field that holds an object
reference, for example `i32[] r;`, `i32[] r2 = s;` and `u8[] h = new u8"abc";`. A field of this kind that is
declared without a starting value is `null` until a value is assigned to it; section 5.1 says the same for a local
variable.

- **Where.** An owned array may be a local variable, an instance field (one array per object), a `static` field or a
  global constant. Whether a local constant may be an owned array (`const i32[] L = {1, 2};` in the body of a
  function) is not fixed yet.
- **The length `N`.** The length is fixed at compile time. `N` may be an integer literal or a global constant; a
  local variable, a local constant, a parameter, a field or a call as `N` or inside `N` is an error. The value of `N`
  must be at least 1; otherwise it is an error. Whether `N` may also be an expression of integer literals and global
  constants, for example `MAX + 1` with a global constant `MAX`, whether such an expression may contain a cast
  (`cast<i64>(MAX)`), and which integer types `N` may have, is not fixed yet.
- **Starting value.** A starting-value literal with more elements than `N` is an error. When it has fewer elements
  than `N`, each remaining element has the zero value of the element type. Without a starting value, each of the
  `N` elements has the zero value. Whether a declaration with `T[N]` may have a starting value that is not a
  starting-value literal (`i32[3] d = r;`, where `r` is a variable of type `i32[]`) is not fixed yet.
- **Memory.** The memory of an owned array that is a local variable exists from its declaration until the block in
  which it is declared is left (section 6.3). The memory of an owned array that is an instance field is part of the
  object and exists as long as the object. The memory of an owned array that is a `static` field or a global
  constant exists for the whole runtime of the program.
- **As a value.** The name of an owned array used as a value, also `o.f` or `this.f` for a field `f` that is an owned
  array (`o` and `f` are placeholders), is an object reference of type `T[]` that points to the owned array. An
  object reference may therefore point to an owned array: `i32[] r = s;` and the argument `s` for a parameter of type
  `i32[]` each give an object reference to `s`. Such an object reference may be assigned to a field and returned.
- **After its memory ends.** Every access (section 8.7) through an object reference that points to an owned array
  after the memory of that array no longer exists is undefined behaviour. Whether any other use of such an object
  reference is undefined behaviour as well, for example copying it (`i32[] y = r;`, also as an argument or with
  `return`) or comparing it (`r == null`), where `r` is a placeholder for such an object reference, is not fixed yet.
- **Constants.** When an owned array is a constant (a global constant or a field declared with `const`), its
  elements are constant too: an element must not be the left side of an assignment or of a compound assignment, and
  it must not be the operand of `++` or `--`; otherwise it is an error. Whether a write through an object reference
  that points to a constant owned array (`i32[] r = PRIMES;` and then `r[0] = 1;`), through a pointer to one of its
  elements (`@i32 p = &(PRIMES[0]);` and then `@p = 1;`) or through a reference parameter whose argument is one of
  its elements (`PRIMES[0]` as the argument for a parameter `&i32 v` that assigns `v = 1;`) is an error, undefined
  behaviour or allowed is not fixed yet.
- **No assignment.** An owned array must not be the left side of an assignment or of a compound assignment; otherwise
  it is an error: `s = t;` is an error when `s` is an owned array.
- **No `delete`.** `delete` must not be applied to an owned array; otherwise it is an error (section 8.6).
- **No `return`.** `return y;` whose `y` is an owned array, also in parentheses and also a field (`return this.buf;`,
  where `buf` is a placeholder for a field that is an owned array), is an error.
- **Warning.** When a function returns, with `return r;`, an object reference that it copied before from a local
  variable that is an owned array (`i32[] r = s;` and later `return r;`, where `r` and `s` are placeholders), the
  compiler gives a warning on the line of the `return`. Whether the warning is also given when `r` gets another value
  between the copy and the `return`, on some path or on every path, is not fixed yet.
- **Where `T[N]` stands.** `T[N]` as the type of a parameter, as a return type or as a type argument is an error.
  Whether `T[N]` may stand in other places than the declaration of an owned array, for example as an element type
  (`i32[3][2]`), in a pointer type (`@(i32[3])`) or in a cast, is not fixed yet.

Whether `&s` (section 9.1) and the argument `s` for a reference parameter of type `&T[]` (section 13.1) are allowed
when `s` is an owned array, and what they then point to or stand for, is not fixed yet.

```
const i32 SIZE = 4;
const i32[] PRIMES = {2, 3, 5, 7};    // a global constant that is an owned array

fn owned() {
  i32[] s = {1, 2, 3};                // owned, length 3
  u8[] t = u8"abc";                   // owned, length 3
  u8[256] b;                          // owned, 256 elements with the value 0
  i32[5] c = {1, 2};                  // the elements 1, 2, 0, 0, 0
  i32[SIZE] d;                        // the length is the global constant SIZE
  i32[] r = s;                        // r holds an object reference to s
  r[0] = 10;                          // s[0] is now 10
}

fn i32[] wrong() {
  i32[] s = {1, 2, 3};
  i32[] t = {4, 5, 6};
  i32[2] e = {1, 2, 3};               // error: 3 elements, but the length is 2
  i32[0] f;                           // error: the length must be at least 1
  s = t;                              // error: an owned array is never the left side of =
  PRIMES[0] = 1;                      // error: the elements of a constant owned array are constant
  delete s;                           // error: delete on an owned array
  i32[] r = s;
  return r;                           // warning: r was copied from the local owned array s
}

fn i32[] alsoWrong() {
  i32[] s = {1, 2, 3};
  return s;                           // error: return of an owned array
}

fn takesLength(i32[3] a) { }          // error: T[N] as the type of a parameter
```

### 8.2 new

- `new T[n]`, where `T` is a placeholder for the element type and `n` for an expression of any integer type, creates
  a heap array with `n` elements. Each element has the zero value of `T`. When `n` is 0, the array is empty (length
  0). A negative `n` is undefined behaviour.
- `new T[] {…}` creates a heap array with the elements of the array literal; its length is the number of elements.
  `new u8"…"` creates a heap array with the bytes of the string literal (section 2.7). Whether `new T[] {}` without
  elements, `new u8""` and `new` before a text block with the prefix `u8` whose value is empty are allowed is not
  fixed yet (introduction of section 8).
- `new T[n] {…}` with a length and an array literal at the same time is an error. The only exception is a pattern
  (section 8.3): `new i32[40] {$0 - $39 = $}` names both.
- The type of `new T[n]` and of `new T[] {…}` is `T[]`, the type of `new u8"…"` is `u8[]`. Its value is an object
  reference to the new heap array.
- When there is not enough memory for the heap array, the program stops with a runtime error (section 0.2, case 2).
- A heap array exists until `delete` frees it (section 8.6). Its memory is never freed automatically.

```
fn heap(i64 n, u8 small) {
  i32[] a = new i32[n];               // n elements with the value 0
  i32[] b = new i32[small];           // the length may have any integer type
  i32[] c = new i32[] {1, 2, 3};      // a heap array, not an owned array
  u8[] d = new u8"abc";               // a heap array with the bytes 61 62 63
  i32[] e = new i32[0];               // an empty array
  i32[] f = new i32[3] {1};           // error: a length and an array literal at the same time
  delete a;                           // frees the array; a is null afterwards
}
```

### 8.3 Patterns

A **pattern** fills the elements of an array by their indices. It stands only after `new T[N]` (section 8.2) and as
the starting-value literal of an owned array declared with `T[N]` (section 8.1).

- **Form.** A pattern is `{`, one or more entries, `}`. Two entries are separated by `,`. An entry is `$a = e` or
  `$a - $b = e`, where `a` and `b` are placeholders for integer literals or global constants and `e` for an
  expression. `$a` stands for the index `a`; `$a - $b` stands for the indices from `a` to `b`, both included.
- **Length.** A pattern needs a length: `N` must be an integer literal or a global constant; otherwise it is an
  error. `i32[] a = {$0 - $39 = $};`, `new i32[] {$0 = 1}` and `new i32[n] {$0 = 1}` with a variable `n` are errors.
- **Indices.** A range `$a - $b` with `a` greater than `b` is an error. An index that two entries cover, and an index
  outside 0 to `N - 1` (both included), are errors. An element whose index no entry covers has the zero value of the
  element type.
- **The value `$`.** In `e`, `$` stands for the index of the element that is filled. When the element type `T` is an
  integer type or a floating-point type, `$` has the type `T` and the value of `cast<T>(i)`, where `i` is the index
  (section 4.1); when `T` cannot hold the index exactly, this value is not fixed yet (section 4.1). For every other
  element type, `$` has the type `i64` and the value of the index.
- **Type of `e`.** The value of `e` must have the element type; otherwise it is an error (section 4.1, first table).
  When `e` itself is an integer literal or a character literal, it gets its type as in a place of the first table of
  section 4.1 whose expected type is the element type (section 4.2).
- **Evaluation.** The expressions of the entries are evaluated in ascending order of the index, once for each
  element that they cover: `{$0 - $39 = f($)}` calls `f` first for the index 0, then for 1, and so on up to 39
  (`f` is a placeholder for a function).

Whether a pattern may be the starting value of a global constant is not fixed yet.

```
i32[] a = new i32[40] {$0 = 1, $1 - $39 = 0};    // the first element is 1, all others 0
i32[] b = new i32[40] {$0 - $39 = $};            // 0, 1, 2, … 39
i32[] c = new i32[40] {$0 - $39 = 39 - $};       // 39, 38, … 0
i32[] d = new i32[40] {$0 - $39 = $ * $ + 4};    // 4, 5, 8, 13, …
f64[] h = new f64[4] {$0 - $3 = $ * 0.5};        // 0.0, 0.5, 1.0, 1.5
i32[10] g = {$2 - $4 = 7};                       // an owned array: 0, 0, 7, 7, 7, 0, 0, 0, 0, 0

i32[] w = new i32[40] {$0 - $5 = 1, $5 = 2};     // error: the index 5 is covered twice
i32[] x = new i32[40] {$40 = 1};                 // error: the index 40 lies outside 0 to 39
i32[] y = new i32[40] {$5 - $3 = 1};             // error: 5 is greater than 3
i32[] z = {$0 - $39 = $};                        // error: a pattern needs a length
```

### 8.4 Index and Length

- **Index.** `a[i]`, where `a` is a placeholder for an expression of an array type and `i` for an expression, is the
  element of `a` with the index `i`. The elements are numbered from 0 to the length minus 1, both included. `i` must
  have an integer type, any of them; otherwise it is an error.
- **Outside the array.** Reading or writing `a[i]` when the value of `i` lies outside 0 to the length of `a` minus 1
  (both included) is undefined behaviour. The program does not check the index at runtime.
- **Writing an element.** An element `a[i]` may be the left side of an assignment and of a compound assignment and
  the operand of `++` and `--`, except an element of a constant owned array (section 8.1) and `s[i]` of a `str`
  (section 8.5).
- **Length.** `a.length` is the length of `a`. It has the type `i64`. `a.length` must not be the left side of an
  assignment or of a compound assignment, and it must not be the operand of `++` or `--`, because the length never
  changes; otherwise it is an error.
- **Known length.** The length of an array is **known** at a place in two cases:
  1. `a` is an owned array (section 8.1) that is a local variable or a global constant. An object reference that
     points to an owned array, such as `r` after `i32[] r = s;`, does not count. Whether the length is also known for
     an owned array that is a field (`this.buf[5]`, where `buf` is a placeholder for an instance field that is an
     owned array) is not fixed yet.
  2. `a` is a local variable (not a field and not a parameter) that got `new T[N]` as its starting value or by an
     assignment, where the value of `N` is fixed at compile time, and the variable gets no other value on any path
     from there to the place. The length is known in this case when every path from the declaration of the variable
     to the place passes through that same starting value or assignment. When not every path passes through it –
     because different paths pass through different assignments of `new T[N]` (`i32[] r = new i32[10];` and then
     `if (c) { r = new i32[3]; }` before `r[5]`) or because some paths pass through no such assignment (`i32[] r;` and
     then `if (c) { r = new i32[3]; }` before `r[5]`), where `c` is a placeholder – whether the length is known is not
     fixed yet. The paths in this case are those of section 8.8. In the cases that section 8.8 names for section 8.4
     – the variable is exposed, a condition that may restrict paths lies on a path from the declaration of the
     variable to the place, or no path from the declaration reaches the place – the sentences of this case before
     this one do not apply, and whether the length is known is not fixed yet.

  A value is **fixed at compile time** when it is an integer literal, a global constant, or an expression that
  consists only of integer literals and global constants, combined with operators and parentheses. Whether an
  expression that also contains a cast (`cast<i64>(3)`) is fixed at compile time is not fixed yet.
- **Error.** When the length of `a` is known and the value of `i` is fixed at compile time and lies outside 0 to the
  length minus 1 (both included), `a[i]` is an error.
- **Warning.** When the length of `a` is known and `i` is the variable of a `for` loop of the form
  `for (T i = A; i < B; i++)` that encloses `a[i]`, the compiler gives a warning when at least one value of `i` with
  which the body runs lies outside 0 to the length minus 1 (both included). `T` is a placeholder for an integer type,
  `A` and `B` for values that are fixed at compile time. Instead of `<` the loop may use `<=`, `>` or `>=`, and
  instead of `i++` it may use `i--`. The body must not assign a value to `i`; otherwise this paragraph does not
  apply.
- In every other case, for example when `i` is a parameter or `a` is a parameter, an index outside the array is
  neither an error nor a warning.

```
const i32 N = 3;

fn indices(i64 k, u8 m) {
  i32[] a = {10, 20, 30};
  i32 x = a[0];                       // 10
  a[k] = 1;                           // undefined behaviour when k is not 0, 1 or 2
  a[m] += 2;                          // the index may have any integer type
  i64 n = a.length;                   // 3, as an i64
  i32[] r = new i32[N];
  r[2] = 5;                           // inside: N is 3

  i32 y = a[3];                       // error: the length 3 is known and 3 lies outside 0 to 2
  r[N] = 1;                           // error: the length N is known and N lies outside 0 to 2
  a[true] = 1;                        // error: the index must have an integer type
  a.length = 5;                       // error: the length never changes
  for (i32 i = 0; i <= 3; i++) {
    a[i] = 0;                         // warning: i takes the value 3, which lies outside 0 to 2
  }
}
```

### 8.5 str

A `str` is a text in UTF-16 that never changes (section 3). Its values are object references (section 0.2), so a
`str` may be `null`.

- **Length.** `s.length`, where `s` is a placeholder for an expression of type `str`, is the number of UTF-16 code
  units of `s`, not the number of characters. It has the type `i64`: `"😀".length` is 2.
- **Index.** `s[i]`, where `i` is a placeholder for an expression, is the UTF-16 code unit at the position `i`, as a
  value of type `chr`. The positions are numbered from 0 to `s.length - 1`, both included. Reading `s[i]` with `i`
  outside this range is undefined behaviour; the program does not check it at runtime. Which types `i` may have is
  not fixed yet.
- **No address.** `s[i]` must not be the left side of an assignment or of a compound assignment, the operand of
  `++` or `--`, the operand of `&` or the argument for a reference parameter (section 13.1); otherwise it is an error.
  `s[i] = 'a';` and `&(s[i])` are errors.
- **No `+`.** There is no operator `+` for `str`: `a + b` with two operands of type `str` is an error (section 4.3).
  The standard library has a module `std.text` with functions that join `str` values and compare their contents.
- **Comparison.** `==` and `!=` with two operands of type `str` compare the object references, that is, the
  addresses of the texts, not their contents.
- **Literals.** A `str` literal (section 2.7) lies in the program itself. Two `str` literals with the same spelling
  have the same address in the whole program, also in different modules: `"ab" == "ab"` is `true`. Whether two `str`
  literals that are spelled differently but have the same value (`"ab"`, `"a\u0062"` and a text block with the
  value `ab`) have the same address is not fixed yet.
- **Freeing.** A `str` that is created while the program runs is freed with `delete` (section 8.6). `delete` does
  not free a `str` literal.

```
fn texts(str a) {
  str s = "abc";
  i64 n = s.length;                   // 3
  chr c = s[1];                       // 'b'
  bool same = s == "abc";             // true: the two literals have the same spelling
  bool other = s == a;                // compares the addresses, not the contents

  s[0] = 'x';                         // error: s[0] has no address
  str t = s + a;                      // error: there is no + for str
}
```

### 8.6 delete

`delete x;`, where `x` is a placeholder, frees the memory of an object (section 10), of a heap array or of a `str`
that was created while the program runs.

- **Operand.** `x` must be a variable, a parameter, a field or an array element whose type is a class, an interface,
  an array type written without a length (`T[]`), `str` or a type parameter with `extends` (section 19.4); otherwise it
  is an error. The following are errors as
  well: any other expression (`delete make();`, where `make` is a placeholder for a function), a constant, an
  argument of a `with` block that cannot be assigned (a return value, section 11.2), an owned array, an expression of
  a pointer type (`@T`) or of a function pointer type (`@fn …`), and an expression whose type is a type parameter
  without `extends` (`T` in `class Box<T>`, where `Box` and `T` are placeholders).
- **Effect.** When `x` is `null`, `delete x;` does nothing. Otherwise it frees what `x` points to and then sets `x`
  to `null`. Before the memory of an object is freed, its destructors run: first the destructor of its actual class,
  written `~K()` (`K` is a placeholder for the class name), then those of its superclasses, from the subclass to the
  superclass. A class without a destructor has an empty one.
- **Heap arrays.** `delete` on a heap array frees only the array, not the objects, arrays or `str` values to which
  its elements point.
- **`str` literals.** When `x` points to a `str` literal, `delete x;` does not free anything, but it still sets `x` to
  `null`; other object references to the same literal stay valid. `delete "x";` directly on a literal is an error.
- **Owned arrays.** When `x` points to an owned array (section 8.1), `delete x;` is undefined behaviour.
- **Other references.** After `delete x;`, reaching a field or a method, reaching an element with an index, or
  applying `delete`, through another object reference, through a pointer or through a reference parameter to the
  freed object, heap array or `str`, is undefined behaviour. Comparing or copying such an object reference is
  allowed.
- **Warning.** In this paragraph, `y` is a placeholder for a local variable or a parameter, and `x` for the operand of
  a `delete x;`. A *copy* is the declaration of `y` with the starting value `x` or the statement `y = x;`. A *use* of
  `y` is reaching a field, a method or an element through `y`, or applying `delete` to `y`. *Path*, *condition*,
  *condition with a fixed value*, *condition that may restrict paths*, *the way that a value gives* and *exposed* have
  the meaning of section 8.8. A *warning path* to a use of `y` is a path from the start of the function to this use on
  which, in this order, a copy, a `delete x;` and this use lie, such that on this path
  - no statement `y = …;` stands between the copy and the use, and
  - no statement `x = …;` stands between the copy and the `delete x;`.

  The following three rules hold for every use of `y` except those named at the end of this paragraph (exposed
  variables, fields, array elements and `with` blocks):
  - The compiler gives a warning at the use when there is a warning path to it on which
    - every condition that may restrict paths and lies on the warning path has a fixed value that this specification
      fixes, and the warning path goes the way that this value gives;
    - no `delete y;` stands between the copy and the use; and
    - no declaration of `y` lies between the copy and the use, and no declaration of `x` between the copy and the
      `delete x;` (a declaration lies there only when it runs again, for example in a loop).
  - The compiler gives no warning at the use when there is no warning path to it.
  - In every other case, whether the compiler gives a warning at the use is not fixed yet.

  One warning path that meets the conditions of the first rule is enough; other paths to the use change nothing.
  Examples, where `q` and `r` are placeholders for variables of type `i32[]` and `c` for a parameter of type `bool`:
  `i32[] y = q; delete q; i32 v = y[0];` and `i32[] y = q; if (c) { delete q; } i32 v = y[0];` give the warning;
  `i32[] y = q; y = r; delete q; i32 v = y[0];`, `i32[] y; if (c) { y = q; } else { delete q; } i32 v = y[0];` and
  `i32[] y = q; q = new i32[2]; delete q; i32 v = y[0];` give none.

  Not fixed yet is:
  - whether other uses of `y` also give this warning, for example comparing it (`y == null`), copying it or reading
    `y.length`;
  - which paths count when a warning path goes a way that a condition that may restrict paths does not give
    (section 8.8), for example whether `i32[] y = q; if (false) { delete q; } i32 v = y[0];`,
    `i32[] y = q; delete q; while (true) { } i32 v = y[0];` and `i32[] y = q; delete q; bool b = false && y[0] > 0;`
    give the warning (section 5.2 leaves a similar question open for the end of a function body);
  - whether `delete y;` between the copy and the use, a declaration of `y` between the copy and the use, or a
    declaration of `x` between the copy and the `delete x;` counts like a statement `y = …;` or `x = …;`;
  - whether and when the compiler gives the warning at a use of `y` when `y` is exposed, or when a variable is exposed
    whose value `y` gets, as its starting value or with a statement `y = …;`, on a path from the start of the function
    to the use: whether a value that such a variable gets as the argument for a reference parameter, through a
    pointer, through a called function or through another thread counts like a statement `y = …;` or `x = …;`, and
    whether a `delete`, a copy or a use in a called function or in another thread counts as a `delete x;`, a copy or a
    use. Examples: `i32[] y = q; delete q; g(y); i32 v = y[0];`, where `g` is a placeholder for a function whose
    parameter is a reference parameter of type `&i32[]`, and `i32[] y = q; delete q; set(&y); i32 v = y[0];`, where
    `set` is a placeholder for a function that assigns a value through its parameter of type `@(i32[])`;
  - whether and when the compiler gives the warning at a use of `y` when, on a path from the start of the function to
    the use, `y` gets the value of a field or of an array element as its starting value or with a statement `y = …;`,
    and when two such expressions count as the same `x`: for example `a[i]` before and after `i = j;`, or `buf` and
    `this.buf` for a field `buf` (`a`, `i`, `j` and `buf` are placeholders);
  - the same at a use of `y` when, on a path from the start of the function to the use, a `with` block lies to which
    `y` is passed, or a variable whose value `y` gets on that path (section 11.2), with or without `as`: for example
    `i32[] y = q; with n(q as w) { delete w; } i32 v = y[0];`, where `n` is a placeholder for an object.
- **`defer`.** `defer delete p;` (section 6.3), where `p` is a placeholder, frees what `p` points to when the block is
  left, not what it points to when the `defer` statement is executed, and then sets `p` to `null`.

```
fn memory() {
  i32[] p = new i32[4];
  defer delete p;                     // runs when the body is left
  p = new i32[8];                     // the array of 4 elements is not freed by this defer
  str s = "lit";
  delete s;                           // frees nothing (s points to a literal); s is null afterwards
  i32[] q = new i32[2];
  i32[] y = q;
  delete q;                           // frees the array; q is null afterwards
  i32 v = y[0];                       // warning: y was copied from q before delete q
                                      // undefined behaviour: y points to the freed array
}                                     // the deferred delete p frees the array of 8 elements

fn wrongDeletes(i32 n) {
  delete "x";                         // error: delete directly on a literal
  delete n;                           // error: i32 is not a type that delete frees
  i32[] a = {1, 2};
  delete a;                           // error: a is an owned array
}
```

### 8.7 Access Through null

An **access** through an expression is one of the following: a field or a method reached with `.` or `->`, an index
`[ ]`, a dereference with `@`, and a call through a function pointer. Through a `null` value:

- An access through an object reference that is `null` is undefined behaviour. The compiler gives no warning for it.
- An access through a local variable is an error when the variable is **null on every path** from its declaration
  to the access. A local variable is *null on a path* when, on that path, it is declared without a starting value,
  declared with the starting value `null`, assigned `null` or the operand of `delete` (section 8.6), and no other
  value is assigned to it on that path afterwards. This holds for local variables whose values are object references
  and for local variables of a pointer type or a function pointer type. An owned array is not such a variable: it is
  never `null`.
- When a local variable is null on some paths but not on every path, an access through it is neither an error nor a
  warning when its values are object references; for a pointer and a function pointer, section 9.4 gives a warning.

**Clarification:** For a local variable of a function pointer type, *declared without a starting value* counts for
this rule, although section 5.1 does not yet fix the value of such a variable before the first assignment.

The paths in this section are those of section 8.8. In the cases that section 8.8 names for this section – the
variable is exposed, a condition that may restrict paths lies on a path from the declaration of the variable to the
access, or no path from the declaration reaches the access – the two rules above about a local variable do not apply,
and whether the access is an error is not fixed yet.

Whether this error also applies to an access that stands inside the block of an `if` whose condition checks the
variable against `null`, for example `@i32 p = null;` and then `if (p != null) { @p = 1; }`, where the block is never
executed, is not fixed yet.

Not fixed yet is whether `a.length` (sections 8.4 and 8.5, `a` is a placeholder for an expression) is an access in
the sense of this section, and with it whether `a.length` is undefined behaviour when `a` is `null` and an error when
`a` is a local variable that is null on every path; and whether reading `a.length` through another object reference
after `delete` (section 8.6) is undefined behaviour.

```
fn nulls(bool c) {
  i32[] q;
  q[0] = 1;                           // error: q is null on every path
  i32[] r = new i32[2];
  delete r;
  r[0] = 1;                           // error: r is null after delete on every path
  i32[] s;
  if (c) {
    s = new i32[2];
  }
  s[0] = 1;                           // neither an error nor a warning: s is null only on some paths
}
```

### 8.8 Paths

Sections 8.4, 8.6, 8.7 and 9.4 count paths through the body of a function. This section says what a path is in those
sections and which questions about paths are not fixed yet.

- **Path.** A *path* is an order in which the statements of the body run, from one place of the body to another,
  counted as follows. At each `if`, `while` and `for`, a path may go each way that the statement offers, whatever
  value the condition has. At each `switch` and `match` (sections 6.4 and 6.5, also as an expression, section
  7.6), a path may go into each of its case clauses and, when it has no `default` clause, past it, whatever values
  the selector and the match conditions have. At a `match`, the path goes through the match condition of the case
  clause that it goes into and through every match condition above it, and to the `default` clause through every
  match condition. In the old form, a path that reaches the end of a case clause goes on into the next case clause
  (section 6.4). `goto`, `break`, `continue`, `return` and `yield` lead where sections 5.2, 6, 6.1, 6.2 and 7.6
  say. A deferred statement (section 6.3) lies on a path at the place where it runs, when its block is left. A
  statement
  lies on a path with its whole expression, also with the right operand of `&&` and of `||` and with both branches of
  the conditional operator. Only the statements of the function itself lie on a path: a call, `new` and `delete` are
  parts of the statement that contains them, and the path goes on after them with the rest of that statement.
- **Condition.** Here a *condition* is the condition of an `if`, a `while` or a `for`, the empty condition of a `for`
  (it counts as `true`, section 6), the left operand of `&&` and of `||`, and the condition of the conditional
  operator. *The way that a value gives* is: at `if`, `while` and `for`, the way that the statement takes with this
  value; at `&&`, the way through the right operand for `true` and the way past it for `false`; at `||`, the way past
  the right operand for `true` and the way through it for `false`; at the conditional operator, the way through the
  first branch for `true` and through the second branch for `false`.
- **Condition with a fixed value.** A condition has a *fixed value* when it is the empty condition of a `for`, or when
  it consists only of integer literals, floating-point literals, character literals, `true`, `false`, global
  constants whose type is an integer type, a floating-point type, `chr` or `bool`, casts `cast<T>(…)` (`T` is a
  placeholder for a type), parentheses, and the operators unary `-`, `!`, `~`, `*`, `/`, `%`, `+`, `-`, `<<`, `>>`,
  `<<<`, `>>>`, `&`, `|`, `^`, `<`, `<=`, `>`, `>=`, `==`, `!=`, `&&`, `||` and the conditional operator, applied to
  these. A condition that contains anything else, for example a call, an index, `.`, `->`, `new`, `lambda`, `@`, the
  prefix `&`, `instanceof`, a string literal or `null`, has no fixed value. The *value* of a condition with a fixed
  value is the value that sections 3, 4 and 7 give it. When this specification does not fix that value, or when
  computing it is undefined behaviour, the condition has no value that this specification fixes: for example
  `7 / 2 == 3` (the result of `/` when the division does not come out even is not fixed yet, section 4.3),
  `1 / 0 == 0` (undefined behaviour, section 4.3), and a condition with a global constant whose starting value is
  part of a cycle (section 5.1).
- **Condition that may restrict paths.** A condition *may restrict paths* when it has a fixed value, and also when no
  call, no `new` and no `lambda` stands in it and, apart from the operand of the prefix `&`, no local variable other
  than a local constant, no parameter and no field other than a field declared with `const` stands in it. Examples
  of the second kind: `D` after `const bool D = true;` in the body, `PRIMES[0] == 2` and `PRIMES.length == 4` with a
  global constant `PRIMES` that is an owned array, `null == null` and `"ab" == "ab"`.
- **Exposed variable.** A local variable or a parameter `v` (`v` is a placeholder) is *exposed* in a function when `v`
  is a reference parameter (section 13.1), when the prefix `&` is applied to `v` anywhere in the function, when `v` is
  the argument for a reference parameter anywhere in the function, or when `v` is passed to a `with` block anywhere in
  the function (section 11.2).

**Clarification:** A variable that is not exposed gets a value only through the statements of the function itself: a
called function, a constructor, a destructor and another thread have no name, no pointer and no reference parameter
through which they reach it, and a lambda cannot see it (section 13.2).

Not fixed yet is:
- which paths count when a path goes a way that a condition that may restrict paths does not give: for a condition
  with a fixed value whose value this specification fixes, the way that this value does not give; for every other
  condition that may restrict paths, either way. This includes whether a path counts that goes through the right
  operand of `&&` or `||`, or through a branch of the conditional operator, although the value of the left operand or
  of the condition does not lead there.
  Examples: `i32[] q = new i32[2]; if (true) { q = null; } q[0] = 1;` and `@i32 p = null; if (false) { p = &x; } @p = 1;`
  (`x` is a placeholder for a variable of type `i32`);
- whether a value that an exposed variable gets through a reference parameter, through a pointer, through a called
  function, a constructor or a destructor, or through another thread, counts on a path, and with it what the rules of
  sections 8.4, 8.6, 8.7 and 9.4 give for an exposed variable: for example whether `i32[] q; init(q); q[0] = 1;` is
  an error, where `init` is a placeholder for a function whose parameter is a reference parameter of type `&i32[]`
  and which assigns a new array to it;
- whether the selector of a `switch` (section 6.4), a match condition (section 6.5) and a `when` (section 10.7)
  are conditions in the sense of this section, and with it whether they can have a fixed value or may restrict
  paths;
- what the rules of sections 8.4 and 8.7 give at a place that no path from the declaration of the variable reaches,
  for example after `return;`.

In sections 8.4, 8.7 and 9.4, the result for a local variable at a place is not fixed yet in each of these cases: the
variable is exposed; a condition that may restrict paths lies on a path from the declaration of the variable to the
place; no path from the declaration of the variable reaches the place. Section 8.6 says for its warning which results
are fixed.

Whether this section and the rules of sections 6.1, 8.1, 8.4, 8.6, 8.7 and 9.4 that name a function or the body of a
function also hold for the body of a method, of a constructor, of a destructor and of a lambda is not fixed yet
(section 10.1).

## 9. Pointers

### 9.1 Types and Operators
| Code       | Meaning                                                 | C           |
|------------|---------------------------------------------------------|-------------|
| `@i32`     | pointer to `i32`                                        | `int *`     |
| `@@i32`    | pointer to pointer to `i32`                             | `int **`    |
| `@i32[]`   | array of pointers to `i32` (`[]` binds stronger than `@`) | `int *a[]` |
| `@(i32[])` | pointer to an array of `i32`                            | `int (*a)[]`|
| `&x`       | address of `x`                                          | `&x`        |
| `@p`       | the value `p` points to, readable and assignable        | `*p`        |
| `p->x`     | the same as `(@p).x`                                    | `p->x`      |

- The operand of `&` may be a variable, a parameter, a field, an array element or the name of a function. Whether
  it may also be a constant or a dereference such as `@p` (in `&(@p)`) is not fixed yet. Any other operand is an
  error: `&5` and `&(a + b)` are errors. `&f` with the name of a function gives a function pointer (section 13.3).
- The operand of `@` must have a pointer type; otherwise it is an error.
- Section 7.2 says which operands `&` and `@` take without parentheses: `(@p).x` and `&(a[i])`, not `@p.x` and
  `&a[i]`.
- `@` is only a prefix operator: `x @ 2` is an error. `&` is a prefix operator (the address) and also a binary
  operator, the bitwise and (section 7.4): `x & 2` is the bitwise and of `x` and `2`.
- Pointer types follow the type rules: a `@i64` is not a `@i32`.
- `.` on a pointer and `->` on an object are errors.

```
i32 x = 5;
@i32 p = &x;                       // p points to x
@p = 7;                            // x is now 7
@@i32 pp = &p;
@@pp = 9;                          // x is now 9
i32 y = x & 2;                     // the bitwise and, not an address

@i32 q = &5;                       // error: 5 has no address
i32 z = @x;                        // error: x is not a pointer
i32 w = x @ 2;                     // error: @ is only a prefix operator
```

### 9.2 Arithmetic

In this section, `p` and `q` are placeholders for expressions of a pointer type `@T` (`T` is a placeholder for a
type), `n` and `i` for expressions of an integer type. An element here is a value of the type `T`.

- `p + n` is a pointer of type `@T` to the place `n` elements after the place to which `p` points; `p - n` to the
  place `n` elements before it. `n` may have any integer type (section 4.1, exception 4).
- `p++;` and `p--;` give `p` the value of `p + 1` and `p - 1`; `p += n;` and `p -= n;` give `p` the value of `p + n`
  and `p - n` (section 6).
- `p[i]` is the same as `@(p + i)`: the element to which `p + i` points, readable and assignable. `i` may have any
  integer type.
- `p - q`, with `p` and `q` of the same pointer type, is the number of elements from the place of `q` to the place of
  `p`, as a value of type `i64`: when `p` points to the element with the index 5 of an array and `q` to the element
  with the index 2 of the same array, `p - q` is 3.
- `p == q`, with `p` and `q` of the same pointer type, is `true` when both point to the same place or both are
  `null`, and `false` otherwise; `p != q` is `true` exactly when `p == q` is `false`. `<`, `<=`, `>` and `>=` with two
  pointers of the same type into the same array compare the indices of the elements to which they point.
- Pointers of different types must not be operands of the same `-`, `==`, `!=`, `<`, `<=`, `>` or `>=`; otherwise it
  is an error (section 4.1). `p + q`, `p * 2` and `p + 1.5` are errors.

(For comparison: this is pointer arithmetic as in C.)

What a pointer that `p + n` or `p - n` moves outside its array or outside the variable to which it points means, and
what `p - q`, `<`, `<=`, `>` and `>=` give for two pointers that do not point into the same array, is not fixed yet.

```
i32[] numbers = {10, 20, 30, 40};
@i32 p = &(numbers[0]);
@i32 third = p + 2;                // points to numbers[2]
i32 v = p[3];                      // 40, the same as @(p + 3)
p++;                               // p points to numbers[1]
i64 distance = third - p;          // 1
bool before = p < third;           // true

@i32 r = p + third;                // error: two pointers cannot be added
@i32 s = p + 1.5;                  // error: the offset must have an integer type
```

### 9.3 null

- `null` may stand where a pointer type or a function pointer type is expected (section 4.1, exception 2). A local
  variable of a pointer type that is declared without a starting value is `null` until a value is assigned to it
  (section 5.1). The same holds for a field of a pointer type that is declared without a starting value.
- Reading or writing through a pointer that is `null` (`@p`, `p[i]`, `p->x`) is undefined behaviour. Section 8.7
  says when an access through a local variable that is null on every path is an error instead.

```
i32 x = 0;
@i32 p = null;
if (c) {                           // c is a placeholder for an expression of type bool
  p = &x;
}
if (p != null) {
  @p = 1;                          // only reached when p is not null
}
@i32 q = f();                      // f is a placeholder for a function with the return type @i32
i32 v = @q;                        // undefined behaviour when f returns null
```

### 9.4 Warnings

The compiler gives a warning in each of these cases:

1. **Without a starting value.** A local variable or a field of a pointer type or of a function pointer type (section
   13.3) is declared without a starting value.
2. **Possibly `null`.** There is an access (section 8.7) through a local variable of a pointer type or of a function
   pointer type that is null on some paths from its declaration to the access but not on every path (section 8.7),
   and no comparison of that variable with `null` stands before the access in the function, neither in the source
   text nor on a path from the declaration to the access, and the access is not one of the cases that section 8.8
   names for this section (the variable is exposed, a condition that may restrict paths lies on a path from the
   declaration to the access, or no path from the declaration reaches the access). The paths are those of section
   8.8. Inside the block of an `if` whose condition is `p != null`,
   where `p` is a placeholder for the name of that variable, there is no warning. When the variable is null on every
   path, the access is an error instead (section 8.7). Not fixed yet is:
   - whether the compiler gives this warning, or the error of section 8.7, in the cases that section 8.8 names for
     this section;
   - whether the compiler gives this warning for an access through a local pointer variable that is null on some
     paths but not on every path, when a comparison of that variable with `null` stands before the access, in the
     source text or on a path from the declaration to the access, and the access is not inside the block of an `if`
     whose condition is `p != null`: for example inside the block of `if (p != null && c)` or after an
     `if (p == null) { return; }` (`c` is a placeholder);
   - which other uses of a local pointer variable that is null on some or on every path give this warning, for
     example copying it (`@i32 q = p;`) or passing it as an argument;
   - whether the warning also holds for parameters and fields;
   - whether a value other than those named in section 8.7 makes a variable null on a path (for example the result
     of a call).
3. **A single variable.** A pointer to a variable that is not an array element is moved or indexed with an offset
   other than 0: `p + 1` or `p[1]` after `@i32 p = &x;`, where `x` is a placeholder for a variable of type `i32`.
4. **Outside an array.** A pointer to an element of an array whose length is known (section 8.4) is moved or
   indexed with an offset that leads outside the array. The place directly behind the last element counts as
   inside the array for this warning: with `p = &(a[0])` and three elements in `a`, `p + 3` gives no warning, `p + 4`
   and `p[5]` do. This exception holds only for pointers, not for an index of an array (section 8.4).
5. **Address of a local variable.** A function returns the address of one of its local variables or parameters:
   `return &local;`, where `local` is a placeholder.

For cases 3 to 5 it is not fixed yet when the compiler counts a pointer as pointing to a single variable or to a
certain element of an array (for example after an assignment of `&x` in another function, or after the pointer was
copied into another variable), and whether case 5 also covers a pointer that holds the address and is returned later
(`@i32 p = &local; return p;`).

```
fn @i32 warnings(bool c) {
  @i32 p;                          // warning: a pointer without a starting value
  i32 x = 1;
  @i32 q = null;
  if (c) {
    q = &x;
  }
  @q = 2;                          // warning: q is null on some paths
  if (q != null) {
    @q = 3;                        // no warning: inside if (q != null)
  }
  @i32 s = &x;
  i32 y = s[1];                    // warning: s points to a single variable
  i32[] a = {1, 2, 3};
  @i32 e = &(a[0]);
  @i32 end = e + 3;                // no warning: directly behind the last element
  @i32 out = e + 4;                // warning: outside the array
  i32 local = 5;
  return &local;                   // warning: the address of a local variable
}
```

## 10. Classes

This section says how classes and their members are declared (10.1), where members are visible (10.2), how a class
extends another class (10.3), what `abstract` and `final` mean (10.4), what an interface and a default method are
(10.5), what holds for `static` members and how `static` fields get their values (10.6), how type tests, type patterns
and downcasts work (10.7), and which modifiers stand before which declarations and in which order (10.8).

### 10.1 Basics

**Terms.**

- A **class** is declared with the keyword `class`, its name, optionally `extends` with one class (section 10.3),
  optionally `implements` with interfaces (section 10.5), and its body: `{`, any number of member declarations, `}`.
  Modifiers may stand before `class` (sections 10.4, 10.6 (*unsynced*) and 12.2).
- A **member** of a class is a field, a method, a constructor or the destructor that is declared directly in the body
  of the class. Section 15 says what `import_from` declares in a class.
- A **field** is a variable that is declared directly in the body of a class: its type, its name, optionally `=`
  followed by its starting value, and `;`, as in `Counter owner;` and `f64 x = 0.0;`. A field declared with `static` or
  `unsafe_static` is a **static field** (section 10.6). Every other field is an **instance field**: each object of the
  class has its own instance field.
- A field declared with `const` is a constant (section 5.1). It must have a starting value; otherwise it is an error.
- A **method** is declared directly in the body of a class or of an interface, in the form of a function (section
  5.2): `fn`, optionally the return type, the name, the parameters between `(` and `)`, and the body. An abstract
  method (section 10.4) and a method of an interface (section 10.5) have `;` instead of a body. A method declared with
  `static` is a **static method** (section 10.6). Every other method is an **instance method**.
- A **constructor** is declared directly in the body of a class: the name of the class, the parameters between `(`
  and `)`, and a body. It has no `fn` and no return type: `Counter() { … }`. Section 10.2 says which modifiers may
  stand before it and where it is visible.
- The **destructor** of a class `K` (`K` is a placeholder for the name of the class) is declared directly in the body
  of `K` as `~K()` followed by a body: `~Counter() { … }`.

**Objects.**

- `new K(…)`, where `K` is a placeholder for the name of a class, creates an object of the class `K` and then calls a
  constructor of `K` with the arguments between `(` and `)`. The expression has the type `K`; its value is an object
  reference to the new object. Section 5.4 says which constructor the call selects and when it is an error.
- When `K` is an abstract class (section 10.4) or an interface (section 10.5), `new K(…)` is an error.
- When there is not enough memory for the object, the program stops with a runtime error (section 0.2, case 2). The
  object exists until `delete` frees it (section 8.6).
- A class that declares no constructor has exactly one constructor: one without parameters and with an empty body.
  Section 10.2 says where it is visible.
- There is no class from which every class descends: a class without `extends` has no superclass (section 10.3).

**Reaching members.**

- `o.f` and `o.m(…)`, where `o` is a placeholder for an expression whose type is a class or an interface, `f` for a
  field and `m` for a method, are the field `f` of the object to which `o` points and a call of the method `m` for
  that object. Both are accesses in the sense of section 8.7; through `null` they are undefined behaviour. Section 9.1
  says the same for `p->f` and `p->m(…)` with a pointer `p`.
- Section 10.3 (*Calls*) says which method a call of an instance method for an object runs, and names the case in
  which this is not fixed yet.
- `this` in the body of an instance method, of a constructor or of the destructor is an object reference to the
  object for which the method, constructor or destructor runs. Section 11.1 says what `this` is in a `with` block.
  `this` in the body of a function (section 5.2), of a static method (section 10.6) or of a lambda (section 13.2), and
  in the starting value of a static field, is an error. What may stand in the starting value of an instance field is
  not fixed yet (see *Instance fields* below).
- In the body of an instance method, of a constructor or of the destructor, the name of a field or of a method of the
  class, also of an inherited one (section 10.3), without an expression and `.` in front of it stands for that member
  of `this`: `value = 0;` there is the same as `this.value = 0;`.
- A parameter with the name of a field of the class hides the field in the body of its method or constructor: there
  the name stands for the parameter, and the field is reached as `this.f`. Whether a local variable or a local
  constant may have the name of a field or of a method of its class, and what the name then stands for, is not fixed
  yet.

**Names of members.**

- Two fields with the same name in one class are an error, reported on the line of the second field.
- A field and a method with the same name in one class are an error, also when one of them is inherited (section
  10.3). An inherited field or method does not count when it is not visible in the class (section 10.2). The error is
  reported on the line of the declaration in the class, or of the later one when both are declared in the class.
- Several methods of a class, together with the methods that it inherits, and several constructors of a class may
  have the same name when their parameters differ (section 5.4 says this and how a call selects one of them).
- Not fixed yet is whether a class may declare a field with the name of a field that it inherits, and whether a field
  or a method may have the name of a global constant, of a function, of a class or of an interface of its module.

**Fields without a starting value.**

- An instance field or a static field (also an `unsafe_static` field) whose type is an integer type, a
  floating-point type, `chr`, `bool` or a function pointer type must have a starting value; a declaration without a
  starting value, as in `i32 n;`, is an error, reported on the line of the field. Section 5.1 says what holds for a
  local variable.
- An instance field or a static field that is declared without a starting value and whose type is a pointer type or
  a type whose values are object references (section 0.2: a class, an interface, `str` or an array type written
  without a length) is `null` until a value is assigned to it (sections 8.1 and 9.3 say the same for a field of a
  pointer type and for a field of an array type).
- Each element of a field that is an owned array has the zero value of its element type when the field has no
  starting value (section 8.1).
- Which value a field has that is declared without a starting value and whose type is a type parameter or the type
  of a variable type list (section 0.2) is not fixed yet, and so is whether such a declaration is an error.

**Clarification:** A static field without a starting value gets no value from the initialization of its class
(section 10.6, *Order and starting value* computes only starting values); for a pointer type or a type whose values
are object references, it stays `null` until a value is assigned to it, as the second item says.

**Instance fields.** Not fixed yet is
- when the starting values of the instance fields of an object are computed: before or after the constructor of the
  superclass runs (section 10.3, `super(…)`), and before the body of the constructor;
- what may stand in the starting value of an instance field, for example `this`, a call of a method of the class or
  another field.

**Rules of functions.** A method follows section 5.2 as a function does: the rules for a return type, for `return`,
for the end of the body, for parameters and for calls without a value hold for it, with the method in place of the
function; and in the first table of section 4.1, the expected type of `y` in `return y;` is the return type of the
method. A constructor and the destructor have no return type. Not fixed yet is
- whether `return;` may stand in the body of a constructor or of the destructor;
- whether the rules of sections 6.1, 8.1, 8.4, 8.6, 8.7, 8.8 and 9.4 that name a function or the body of a function
  also hold for the body of a method, of a constructor, of the destructor and of a lambda (section 8.8 says the same).

**Comparison.** What `x == y` and `x != y` give when `x` and `y` (placeholders for expressions) have the same class
type or interface type, or when one of them is `null` and the other one has such a type, is not fixed yet.

**Destructor.**

- A destructor has no `fn`, no parameters, no return type and no modifiers; otherwise it is an error. The name after
  `~` must be the name of its class; otherwise it is an error. A class has at most one destructor; a second destructor
  is an error.
- A destructor is never called directly: `o.~K()` is an error. Only `delete` (section 8.6) runs it: `delete x;` on an
  object first runs the destructor of the actual class of the object, then the destructors of its superclasses, from
  the subclass to the topmost superclass (section 10.3), also when `x` has the type of a superclass or of an
  interface. A class without a destructor has an empty one.
- An interface has no destructor (section 10.5).

**Clarification:** `delete x;` frees the object, but not the objects, heap arrays and `str` values to which its
fields point (section 8: memory that `new` takes is freed only by `delete`). A destructor may free them with
`delete`. The memory of a field that is an owned array is part of the object (section 8.1).

```
class Counter {
  i32 value = 0;                // an instance field
  static i32 created = 0;       // a static field (section 10.6)
  @i32 marker = null;

  Counter() {                   // constructor: the name of the class, no fn, no return type
    value = 0;                  // the same as this.value = 0;
    created++;
  }

  Counter(i32 value) {          // the parameter value hides the field value
    this.value = value;
  }

  fn increment() {              // an instance method
    value++;
  }

  fn i32 get() {
    return value;
  }

  ~Counter() {                  // the destructor
    created--;
  }
}

class Point {                   // no constructor: Point has one without parameters and with an empty body
  f64 x = 0.0;
  Counter owner;                // null until a value is assigned to it
}

fn use() {
  Counter c = new Counter();
  c.increment();
  i32 n = c.get();              // 1
  Point p = new Point();
  delete c;                     // runs ~Counter(), frees the object, c is null afterwards
}
```

Counterexamples:

```
interface Shape {
  fn f64 area();
}

class Wrong {
  i32 size = 0;
  f64 size = 0.0;               // error: a second field size in the same class
  fn size() { }                 // error: a field and a method with the same name
  const i32 LIMIT;              // error: a field declared with const needs a starting value
  i32 count;                    // error: a field of type i32 needs a starting value
  static bool ready;            // error: a static field of type bool needs a starting value
  ~Wrong(i32 x) { }             // error: a destructor has no parameters
  ~Other() { }                  // error: the name after ~ is not the name of the class
}

fn misuse(Counter c) {
  Shape s = new Shape();        // error: new on an interface
  c.~Counter();                 // error: a destructor is never called directly
  this.value = 1;               // error: this in the body of a function
}
```

In these examples, `Counter` is the class of the first example.

### 10.2 Visibility of Members

A member is **visible** at a place when it may be named there. Naming a field, a method or a constructor at a place
where it is not visible is an error. Where a field, a method or a constructor is visible depends on its modifier:

| Written as                   | Visible in                                                                        |
|------------------------------|-----------------------------------------------------------------------------------|
| `f64 cache = 0.0;`           | the module of the class                                                           |
| `protected f64 area = 0.0;`  | every module of the package of the class (section 12.1), and the body of every subclass (section 10.3), also of a subclass in another package |
| `export f64 x = 0.0;`        | every module                                                                      |

The same holds for methods: `fn f64 cache()`, `protected fn f64 area()` and `export fn f64 x()`. There is no
modifier that makes a member visible only in its class.

**Constructors.** The table holds for constructors too. In a class `P` (a placeholder for the name of the class),
`P() { … }` is visible in the module of the class, `protected P() { … }` in every module of the package of the class
and in the body of every subclass, also of a subclass in another package, and `export P() { … }` in every module.
No other modifier may stand before a constructor (section 10.8).

- The constructor of a class that declares none (section 10.1) has the visibility of the class: no modifier,
  `protected` or `export`, as it stands before `class` (section 12.2). The other modifiers of the class, for example
  `abstract`, `final` and `unsynced`, do not pass to this constructor.
- `new K(…)` (section 10.1) and `super(…)` (section 10.3) name a constructor. Naming it at a place where it is not
  visible is an error, as for a field and a method.
- A constructor or a method that is not visible at the place of a call does not count for the call when section 5.4
  selects the constructor or the method of the call: it is never a candidate, also when the steps of section 5.4
  would select it if it were visible (section 5.4, *Selecting the function of a call*). In the example below,
  `new panel.Gauge(5)` in the module `main` calls `Gauge(i64 n)`, while `new Gauge(5)` in the module `shapes.panel`
  calls `Gauge(i32 n)` (section 5.4, step 4); in the same way, `e.size(5)` in the module `main` calls the method
  `size(i64 n)`.

Section 10.1 says that the destructor has no modifiers; section 10.5 says what is not fixed yet for the methods of an
interface.

```
// module shapes.shape (package shapes)
export class Shape {
  f64 cache = 0.0;              // visible only in the module shapes.shape
  protected f64 area = 0.0;     // visible in the package shapes and in every subclass
  export str name;              // visible everywhere
}

// module main (another package)
class Square extends shape.Shape {
  fn f64 doubled() {
    return area * 2.0;          // protected: visible in the body of a subclass
  }
  fn f64 cached() {
    return cache;               // error: cache is visible only in the module shapes.shape
  }
}

fn read(shape.Shape s) {
  str n = s.name;               // export: visible everywhere
  f64 a = s.area;               // error: protected, and read neither in the package nor in a subclass
}
```

In this example, the two modules are separate files; `shape` is the imported module `shapes.shape` (section 12.3).

Constructors:

```
// module shapes.panel (package shapes)
export class Panel {
  export Panel() { }              // visible everywhere
  protected Panel(i32 w) { }      // visible in the package shapes and in the body of every subclass
  Panel(bool hidden, i32 w) { }   // visible only in the module shapes.panel
}

export class Plain { }            // no constructor: its empty constructor is visible everywhere, as Plain is

export class Gauge {
  export Gauge(i64 n) { }         // visible everywhere
  Gauge(i32 n) { }                // visible only in the module shapes.panel
  export fn i64 size(i64 n) { return n; }   // visible everywhere
  fn i32 size(i32 n) { return n; }          // visible only in the module shapes.panel
}

fn Gauge local() {
  return new Gauge(5);            // warning: Gauge(i32 n), by step 4 of section 5.4; both are visible here
}

// module main (another package)
class Wide extends panel.Panel {
  Wide() {
    super(80);                    // protected: visible in the body of a subclass
  }
}

fn build() {
  panel.Panel a = new panel.Panel();          // export: visible everywhere
  panel.Plain b = new panel.Plain();          // the empty constructor of an exported class
  panel.Panel c = new panel.Panel(80);        // error: protected, and called neither in the package nor in a subclass
  panel.Panel d = new panel.Panel(true, 80);  // error: visible only in the module shapes.panel
  panel.Gauge e = new panel.Gauge(5);         // Gauge(i64 n): Gauge(i32 n) is not visible here; no warning
  i32 small = 5;
  panel.Gauge g = new panel.Gauge(small);     // error: Gauge(i32 n) is not visible here, and small has the type i32
  i64 w = e.size(5);                          // size(i64 n): size(i32 n) is not visible here; no warning
  i64 v = e.size(small);                      // error: size(i32 n) is not visible here, and small has the type i32
}
```

In this example, `panel` is the imported module `shapes.panel` (section 12.3).

### 10.3 Inheritance

**Terms.** In `class C extends B { … }`, where `C` and `B` are placeholders for class names, `B` is the
**superclass** of `C`. The **superclasses** of a class are its superclass and the superclasses of its superclass. A
class `C` is a **subclass** of each of its superclasses.

- After `extends` stands exactly one class; `extends A, B` is an error. `extends` with an interface is an error
  (section 10.5).
- A class must not be one of its own superclasses (an **inheritance cycle**); otherwise it is an error, reported on
  the line of every class of the cycle.
- **Inheriting.** An object of a subclass has every field and every method of its superclasses. The fields and
  methods of the superclass that are visible in the subclass (section 10.2) are **inherited**: they can be named in
  the body of the subclass and through an object of the subclass like the members that the subclass declares.
  Constructors and destructors are not inherited.
- **Upcast.** A value whose type is a class may stand where one of its superclasses is expected, without a cast
  (section 4.1, exception 3).
- **Calls.** In this item, `m` is a placeholder for the instance method that a call names, and `C` for the actual
  class of the object. Which method runs when `C` or a class between `C` and the class of `m` declares a method with
  the name and the parameter types of `m` while `m` is not visible in that class is not fixed yet (see the item after
  *Overriding*). In every other case, except for `super.m(…)` (below), the call runs the method that `C` has for `m`:
  among `m` and the methods that override `m`, also through other overriding methods, the one that `C` declares, or,
  when `C` declares none of them, the one that the nearest superclass of `C` that declares one of them declares. This
  holds also when the call is made through an expression whose type is a superclass of `C`. Section 10.5 says what
  holds for a call through an expression of an interface type.
- **Overriding.** A method of a class **overrides** an inherited instance method when it has the same name and the
  same parameter types (section 5.4). Such a method must be marked `override`; otherwise it is an error. `override`
  before a method that overrides no inherited method and implements no method of an interface (section 10.5) is an
  error. The overriding method must have the same return type as the method that it overrides; otherwise it is an
  error.
- Not fixed yet is what holds for a method of a subclass that has the name and the parameter types of a method of a
  superclass that is not visible in the subclass (section 10.2): whether it overrides that method, whether it must or
  must not be marked `override`, whether it is an error, and which method a call of the method of the superclass runs
  for an object of the subclass.
- Whether the overriding method may have another modifier of section 10.2 than the method that it overrides is not
  fixed yet.
- Section 10.4 says which methods cannot be overridden (`final`), section 10.6 says the same for static methods.
  A generic method (section 19.3) never overrides a method and is never overridden; section 19.3 says when a method
  of a subclass with the name of an inherited generic method is an error.
- **`super(…)`** calls a constructor of the superclass with the arguments between `(` and `)`, selected by section
  5.4. It may stand only in the body of a constructor of a class that has a superclass; otherwise it is an error.
  Calling a constructor of the superclass that is not visible there is an error (section 10.2). Not
  fixed yet is where in the body of the constructor `super(…)` may stand and how often, and what happens when a
  constructor of a class with a superclass contains no `super(…)`, also for the constructor of a class that declares
  none (section 10.1).
- **`super.m(…)`**, where `m` is a placeholder for the name of a method, in the body of an instance method, of a
  constructor or of the destructor of a class that has a superclass, calls the method `m` that the superclass
  declares or inherits, not the method that overrides it. Anywhere else, `super.m(…)` is an error. Not fixed yet is
  whether `super.m(…)` is allowed when this method `m` is abstract (section 10.4), and whether `super.f` with the name
  of a field `f` is allowed.

```
class Shape {
  fn str describe() { return "shape"; }
  fn f64 area() { return 0.0; }
}

class Circle extends Shape {
  f64 radius = 0.0;

  Circle(f64 r) {
    radius = r;
  }

  override fn f64 area() {                 // overrides Shape.area
    return 3.14159 * radius * radius;
  }

  override fn str describe() {
    return super.describe();               // calls Shape.describe
  }
}

fn use() {
  Shape s = new Circle(1.0);               // upcast without a cast
  f64 a = s.area();                        // runs Circle.area, the method of the actual class
}
```

Counterexamples, each a separate class:

```
class TwoSuperclasses extends Shape, Circle { }   // error: exactly one class after extends

class NoOverride extends Shape {
  fn f64 area() { return 1.0; }            // error: overrides Shape.area without override
}

class NothingToOverride extends Shape {
  override fn f64 volume() { return 1.0; } // error: no inherited method volume
}

class OtherReturnType extends Shape {
  override fn i32 area() { return 1; }     // error: Shape.area has the return type f64
}

class A extends B { }                      // error: A and B form an inheritance cycle
class B extends A { }                      // error: A and B form an inheritance cycle

class Alone {
  Alone() {
    super();                               // error: Alone has no superclass
  }
}
```

### 10.4 abstract and final

| Written as                     | Meaning                                                                         |
|--------------------------------|---------------------------------------------------------------------------------|
| `abstract class Shape`         | an **abstract class**: `new Shape(…)` is an error; it may be extended           |
| `abstract fn f64 area();`      | an **abstract method**: it has `;` instead of a body                            |
| `final class Square`           | a class that cannot be extended                                                 |
| `final override fn f64 area()` | an overriding method that cannot be overridden again                            |

- An abstract method must stand in an abstract class; otherwise it is an error, reported on the line of the class.
  An abstract method with a body is an error.
- A method that is not abstract and does not belong to an interface must have a body; otherwise it is an error.
  Section 15 says what holds for `import_from`.
- A class that is not abstract must override every abstract method that it inherits; otherwise it is an error,
  reported on the line of the class.
- An abstract class may declare constructors. Section 10.3 says how a constructor of a superclass is called and what
  is not fixed yet about it.
- `extends K` with a class `K` declared with `final` is an error.
- A method declared with `final override` cannot be overridden again: a method that would override it (section 10.3)
  is an error. Whether `final` may stand before a method without `override`, and what it means there, is not fixed
  yet.
- Section 10.6 says that a static method cannot be abstract. Section 10.8 says before which declarations `abstract`
  and `final` may stand and which combinations of modifiers are errors, for example `abstract final class K` and
  `final i32 x = 0;`, where `K` and `x` are placeholders.

```
abstract class Shape {
  abstract fn f64 area();
}

final class Square extends Shape {
  f64 side = 1.0;
  final override fn f64 area() { return side * side; }
}
```

Counterexamples, each a separate declaration:

```
class Plain {                              // error: Plain is not abstract but declares an abstract method
  abstract fn draw();
}

class Missing extends Shape { }            // error: Missing does not override the abstract method area

class Bigger extends Square { }            // error: Square is final

class Base {
  fn f64 size() { return 1.0; }
}

class Middle extends Base {
  final override fn f64 size() { return 2.0; }
}

class Last extends Middle {
  override fn f64 size() { return 3.0; }   // error: Middle.size is final override
}

class NoBody {
  fn draw();                               // error: a method that is not abstract needs a body
}

fn make() {
  Shape s = new Shape();                   // error: Shape is abstract
}
```

### 10.5 Interfaces

```
interface Drawable {
  fn draw();
}

interface Sized {
  fn f64 size();
}

class Circle extends Shape implements Drawable, Sized { … }
```

- An **interface** is declared with `interface`, its name and its body. The body contains only methods with `;`
  instead of a body and default methods (*Default methods* below). A field, a constructor, a destructor and a method
  with a body that is not a default method in an interface are errors.
- In the declaration of a class, `implements` stands after `extends` (when there is one), followed by one or more
  interfaces, separated by `,`. Another order is an error.
- `extends` takes only a class, and `implements` takes only interfaces; otherwise it is an error.
- The **interfaces of a class** are the interfaces after its `implements` and the interfaces of its superclasses. A
  value whose type is a class may stand where one of its interfaces is expected (section 4.1, exception 3). A value of
  an interface type is an object reference to an object whose class has this interface among its interfaces, or
  `null`.
- A method of a class **implements** a method of one of its interfaces when it has the same name and the same
  parameter types. A method that the class itself declares and that implements a method of one of its interfaces
  must have the same return type and be marked `override`; otherwise it is an error.
- A class that is not abstract must declare or inherit a method that implements each method of its interfaces that
  is not a default method; otherwise it is an error, reported on the line of the class. An abstract class need not.
  *Default methods* (below) says what holds for a default method.
- A call of a method `m` of an interface through an expression of an interface type, where `m` is a placeholder,
  runs, among the methods that implement `m`, the one that the actual class `C` of the object declares, or, when `C`
  declares none, the one that the nearest superclass of `C` that declares such a method declares. When neither `C`
  nor a superclass of `C` declares such a method, the call runs the default method that `C` has (*Default methods*
  below). The cases that section 10.3 (*Calls*) and the lists below leave open stay open for such a call.

Not fixed yet is
- whether an interface may extend other interfaces (`interface A extends B`, where `A` and `B` are placeholders), and
  with it what holds for default methods over several levels of such interfaces;
- whether modifiers may stand before a method of an interface, also before a default method, where such a method is
  visible, and which modifier of section 10.2 the method that implements it may or must have;
- what holds when two interfaces of a class have a method with the same name and the same parameter types, with the
  same or with different return types, when not both of them are default methods (for two default methods: *Default
  methods* below): two methods without a body, and a default method together with a method without a body;
- what holds when the method that implements a method of an interface is inherited from a superclass that does not
  have this interface among its interfaces, so that it is not marked `override` for it (for example `class Base { fn
  draw() { } }` and `class Sub extends Base implements Drawable { }`, where `Base` and `Sub` are placeholders), and
  with it which method a class has and a call runs when such a superclass declares a method with the name and the
  parameter types of a default method of the interface.

```
abstract class Shape implements Drawable {
  override fn draw() { … }                 // implements Drawable.draw
}

class Square extends Shape {               // Drawable is one of the interfaces of Square, through Shape
}

fn use() {
  Drawable d = new Square();               // a Square where a Drawable is expected
  d.draw();                                // runs the draw of the actual class: the one Square inherits from Shape
}
```

Counterexamples, each a separate declaration:

```
interface WithField { i32 x = 0; }                      // error: a field in an interface
class Lazy implements Drawable { }                      // error: Lazy does not implement draw
class NoOverride implements Drawable { fn draw() { } }  // error: draw implements Drawable.draw without override
class ExtendsInterface extends Drawable { }             // error: extends takes only a class
class ImplementsClass implements Square { }             // error: implements takes only interfaces
```

In these examples, `Drawable` is the interface of the first example, and `Shape` and `Square` are the classes of
the second example.

**Default methods.** A **default method** is a method of an interface that is declared with `default` directly before
`fn` and that has a body instead of `;`, as `greeting` in the example below.

- A method of an interface with `default` and with `;` instead of a body is an error, and so is `default` before a
  method of a class.
- **The class has it.** A class need not declare a method that implements a default method of one of its interfaces.
  When neither the class nor one of its superclasses declares a method with the name and the parameter types of the
  default method, the class **has** the default method: it can be named in the body of the class and through an
  object of the class like a method that the class inherits (section 10.3), a call of it for an object of the class
  runs the body of the default method, also through an expression whose type is the class, and a method of a subclass
  with its name and its parameter types overrides it (section 10.3).
- **The own method first.** When the class declares a method that implements the default method, the rules above
  hold for that method (the same return type, `override`), and a call runs it instead of the default method. The same
  holds in a subclass for such a method of a superclass that has the interface among its interfaces.
- **this.** In the body of a default method, `this` is an object reference to the object for which the method runs,
  and its type is the interface. Through `this`, the body may call the methods of the interface, as `this.name()` in
  the example below. An interface has no fields (see above).
- **Two default methods.** When two interfaces of a class each have a default method with the same name and the same
  parameter types, and neither the class nor one of its superclasses declares a method with this name and these
  parameter types, the class must declare such a method itself; otherwise it is an error, reported on the line of the
  class. This holds also when one of the two interfaces is an interface of the class only through a superclass.
- **`super<I>.m(…)`.** In the body of a method that a class declares and that implements a default method `m` of an
  interface `I`, where `m` and `I` are placeholders, `super<I>.m(…)` calls this default method for `this`, with the
  arguments between `(` and `)`. `I` must be an interface that the class names after its own `implements`, and `I`
  must have a default method `m`; otherwise it is an error.

Not fixed yet is
- where else `super<I>.m(…)` may stand, for example in another method of the class, in a constructor or in the
  destructor, also when the class does not declare a method that implements `m`;
- whether, in the body of a default method, the name of a method of the interface alone, as `name()` instead of
  `this.name()`, stands for that method of `this` (section 10.1 says this only for the bodies of a class).

```
interface Named {
  fn str name();
  default fn str greeting() { return this.name(); }   // calls another method of the interface through this
}

interface Box   { default fn i32 size() { return 1; } }
interface Crate { default fn i32 size() { return 2; } }

class Robot implements Named {
  override fn str name() { return "R2"; }             // Robot has the default method greeting
}

class Small implements Box {
  override fn i32 size() { return 0; }                // goes before the default method of Box
}

class Parcel implements Box, Crate {
  override fn i32 size() {                            // required: Box and Crate both have a default method size
    return super<Box>.size() + super<Crate>.size();   // 1 + 2
  }
}

fn useDefaults() {
  Named n = new Robot();
  str g = n.greeting();                               // runs the default method of Named: "R2"
  Robot r = new Robot();
  str h = r.greeting();                               // the same through the type of the class
  Box b = new Small();
  i32 s = b.size();                                   // 0: the method of Small
}
```

Counterexamples, each a separate declaration:

```
interface NoBody { default fn i32 count(); }              // error: a default method has a body
interface Plain { fn i32 count() { return 1; } }          // error: a body without default
class InClass { default fn i32 count() { return 1; } }    // error: default before a method of a class
class BothDefaults implements Box, Crate { }              // error: two default methods size, no own size
class WrongSuper implements Crate {
  override fn i32 size() { return super<Box>.size(); }    // error: WrongSuper does not name Box after implements
}
```

In these examples, `Box` and `Crate` are the interfaces of the example above.

### 10.6 Static Members

- A static field exists once for its class, not once for each object. A static method is called without an object.
- **Reaching.** Outside the body of its class, a static member is reached only through the name of the class, as in
  `Counter.created` and `Counter.howMany()`, or through the name of a subclass that inherits it (section 10.3). In
  the body of its class, and in the body of a subclass that inherits it, its name may also stand alone. This holds
  also in the body of a lambda that stands in the body of its class or of such a subclass (section 13.2): for example
  `return e;` in `lambda i32 () { return e; }` in the body of a class `K` with a static field `e`, where `K` and `e`
  are placeholders.
- Section 19.2 says how the static members of a generic class are reached: through a binding, as `Box<i32>.count`.
- Reaching a static member through an object is an error: `c.created` and `this.created` are errors when `created` is
  a static field. Reaching an instance member through the name of a class is an error: `Counter.value` is an error
  when `value` is an instance field. The only exception is the operand of `&` in `&(K.m)`, where `K` is a placeholder
  for the name of a class or of an interface and `m` for an instance method (section 13.3).
- **No object.** A static method has no `this`: `this` and `super` in its body are errors, and so is a name of an
  instance field or of an instance method without an expression and `.` in front of it. Through an object, as in
  `c.value`, a static method may reach instance members.
- A static method cannot be abstract: `abstract` before a static method is an error.
- A static method cannot be overridden: a method of a subclass with the name and the parameter types of an inherited
  static method is an error, with or without `override`.

```
class Counter {
  static i32 created = 0;
  i32 value = 0;

  Counter() {
    created++;                             // the name alone in the body of its class
  }

  static fn i32 howMany() {
    return created;
  }

  static fn Counter startingAt(i32 v) {
    Counter c = new Counter();
    c.value = v;                           // an instance field through an object
    return c;
  }
}

class Special extends Counter { }

fn use() {
  i32 n = Counter.howMany();
  i32 m = Special.created;                 // through a subclass that inherits it
}
```

Counterexamples:

```
class Wrong {
  static i32 count = 0;
  i32 size = 0;

  static fn i32 bad() {
    return size;                           // error: an instance field without an object in a static method
  }

  static fn i32 alsoBad() {
    return this.size;                      // error: a static method has no this
  }
}

fn reach(Wrong w) {
  i32 a = w.count;                         // error: a static field through an object
  i32 b = Wrong.size;                      // error: an instance field through the name of the class
}
```

#### Initialization

The rules of this part hold for static fields declared with `static`, and for the `unsafe_static` fields that
*unsafe_static* below (*Use of its own class*) counts as such fields; *unsafe_static* says what holds for the other
`unsafe_static` fields. In this part, `K` is a placeholder for the name of a class.

- **Terms.**
  - A value is **written** to a field when the field is the left side of an assignment or of a compound assignment or
    the operand of `++` or `--` (section 6), in any way: by its name, through a pointer or through a reference
    parameter, in a method of `K`, in a lambda, in a function outside `K` or in a mix of these.
  - A **use** of `K` is one of the following, wherever it stands, also in the body of `K`:
    1. a read of a static field that `K` declares with `static`, or a value written to it, where the field is named
       through the name of `K` (as in `K.e`, where `e` is a placeholder for the name of the field), through the name
       of a subclass of `K` that inherits it, or by its name alone (*Reaching* above);
    2. a call of a static method that `K` declares, where the method is named in one of the three ways of item 1;
    3. the creation of an object of `K` or of a subclass of `K` with `new` (section 10.1);
    4. `&` applied to a static field that `K` declares with `static` or to a static method that `K` declares, where
       the field or the method is named in one of the three ways of item 1, as in `&(K.e)` and `&(K.s)` (sections 7.2
       and 13.3; `s` is a placeholder for the name of a static method).

    Apart from the case left open at the end of this paragraph, nothing else is a use of `K`. In particular, a read or
    a write through a pointer or through a reference parameter and a call through a function pointer are not uses:
    they do not name `K` or the member. Whether `&(K.m)` with an instance method `m` of `K` (section 13.3) is a use of
    `K` is not fixed yet.
  - The thread in which the initialization of `K` runs is **the same thread**; every other thread is **another
    thread**. `K` is **being initialized** from the moment its initialization begins until the moment it ends.
- **Initialization of a class.** `K` is **initialized** at its first use (*Terms*): its initialization begins
  directly before that use, and the use takes effect after the initialization has ended. Creating an object
  initializes first the topmost superclass of the class of the object whose initialization has not begun, then the
  classes below it, down to the class of the object.
  - The initialization of `K` begins at most once.
  - A use of `K` in the same thread while `K` is being initialized does not begin the initialization again. When the
    use stands in the body of `K`, it takes effect at once. When it stands outside the body of `K`, *Cycles at
    runtime* says what holds. The body of a subclass of `K` is outside the body of `K`.
  - *Other threads* says what holds for a use of `K` in another thread while `K` is being initialized, and *unsynced*
    what holds for a class declared with `unsynced`.
  - A use of `K` after its initialization has ended takes effect at once.
  - *unsafe_static* (*Use of its own class*) says what holds when the starting value of an `unsafe_static` field of
    `K` uses `K`.
- **Order and starting value.** The initialization of `K` computes the starting values of the static fields that `K`
  declares with `static`, one after the other, in the order in which they stand in the body of `K`, from the top down;
  after the last one it ends. The computation **reaches the line** of a field when it begins to compute the starting
  value of that field.
  - A field with a starting value **gets its value** when the computation of its starting value ends: from that
    moment the field has this value, also when a value was written to it before in the same thread (*Other threads*
    says what holds for a write in another thread). It keeps this value until a value is written to it.
  - **Before the line** of a field `f` with a starting value means: in the same thread, while `K` is being
    initialized, before `f` gets its value. This includes the time in which the starting value of `f` itself is being
    computed.
  - Section 10.1 says which fields must have a starting value and what holds for a field without a starting value.
- **Reading before the line.** In this item, `f` is a placeholder for a static field that `K` declares with `static`.
  - **Direct read.** A read of `f` that stands in the starting value of a static field that `K` declares with
    `static`, outside the body of every lambda, and names `f` by its name alone, through the name of `K` or through
    the name of a subclass of `K`, is a **direct read**. A starting value must not directly read its own field, nor a
    field `f` that stands below its own field in the body of `K`; otherwise it is an error, reported on the line of the
    field whose starting value reads. This holds whatever starting value `f` has, also when `f` has none and also when
    a value has been written to `f` before. A read in the body of a lambda that stands in a starting value is not a
    direct read, also when the lambda runs while `K` is being initialized.
  - **Zero value.** When `f` has a starting value, every other read of `f` in the same thread before the line of `f`,
    before a value is written to `f`, gives the zero value of the type of `f` (section 8). This holds whatever way the
    read takes, for example only through calls of methods of `K`, through a pointer or a reference parameter, in the
    body of a lambda (also of a lambda that stands in a starting value), in a function outside `K`, or in a method of
    `K` that is called through a function pointer. It holds for a constant starting value and for a starting value
    computed at runtime (both defined under *unsafe_static* below), and also while the starting value of `f` itself is
    being computed. It is not a runtime error (section 0.2).
  - **After a write.** After a value has been written to `f` in the same thread before the line of `f`, a read of `f`
    in the same thread before the line of `f` gives the value that was written last (section 6).
  - When the read is a use of `K` outside the body of `K`, for example `K.f` in a function outside `K`, the program
    stops instead (*Cycles at runtime*).
  - Section 10.1 says which value a field without a starting value has. *Other threads* says what holds for a write
    to `f` and a read of `f` in another thread.
- **Warnings.** In this item, `g` is a placeholder for a static field that `K` declares with `static`. The compiler
  searches the starting value of `g` for reads, in this way:
  - It searches the starting value, including the bodies of the lambdas that stand in it.
  - At each call that it finds and that names a method that `K` declares (a static method named as in item 2 of the
    list under *Terms*, or an instance method), it also searches the body of that method, including the bodies of the
    lambdas that stand in it, and so on, at any depth.
  - It finds a read of a static field `f` that `K` declares with `static` at each name of `f` (alone, through the name
    of `K` or through the name of a subclass of `K`) that it finds and that is neither the operand of `&` nor the left
    side of `=`.
  - It does not search the body of a function, of a method that `K` does not declare, or of a method that is called
    only through a function pointer. A read or a write through a pointer or a reference parameter is not found.

  The compiler gives these warnings:
  - **Below.** Except in the case left open at the end of this sub-item, when the search finds a read of a field that
    stands below `g` in the body of `K`, the compiler gives a warning on the line of `g`. This holds also when the read
    stands in the body of a lambda that is called through a function pointer (`y` in the example below). Not fixed
    yet is whether it holds when the read stands only in the body of a lambda that is the whole starting value of `g`
    (`getB` in the example below).
  - **The field itself.** When the starting value of `g` calls a method of `K` directly and the body of that method
    itself reads `g`, outside the body of every lambda, the compiler gives a warning on the line of `g`. Whether it
    gives a warning when the search finds a read of `g` in another place (in the body of a further method or in the
    body of a lambda) is not fixed yet.
- **Other threads.** In this item, `f` is a placeholder for a static field that `K` declares with `static`.
  - **Waiting.** When another thread uses `K` (*Terms*) while `K` is being initialized, it waits until the
    initialization of `K` has ended; then its use takes effect, and every value that a static field of `K` has when
    the initialization ends is visible to it. This holds also when the use stands in the body of `K`. It does not hold
    for an unsynced class (*unsynced* below).
  - **Waiting in a circle.** When threads wait for each other in a circle and at least one of them waits for the
    initialization of a class (*Waiting*), none of them goes on and the program does not end by itself; this is not a
    runtime error (section 0.2). Example: the starting value of a static field of `K`
    starts a thread whose function uses `K`, and then waits for that thread with `join()` (section 14.1). The thread
    waits for the initialization of `K`, and the initialization of `K` waits for the thread.
  - **Writing without a use.** This sub-item holds when another thread writes a value to `f` without a use of `K`,
    for example through a pointer that it got from a starting value, while `K` is being initialized and before `f`
    gets its value. The other thread does not wait then.
    - When the same thread waits for the other thread with `join()` (section 14.1) after the write and before `f` gets
      its value, the write counts as a value written to `f` in the same thread: *Reading before the line* holds for
      it, and `f` gets its value when the computation of its starting value ends.
    - Not fixed yet is what holds when the same thread does not wait in this way, but a rule of section 14 makes the
      write visible to the same thread before `f` gets its value, for example section 14.2 when the other thread
      writes to a `volatile` variable after the write and the same thread reads the value written there before `f`
      gets its value.
    - When neither of the two items above applies, the moment at which `f` gets its value counts as a write of the
      same thread. When `f` is not declared `synchronized`, the write of the other thread and this write are a data
      race, which is undefined behaviour.

    A write of another thread to `f` after `f` has got its value is not covered by this sub-item; section 14 holds
    for it.
  - **Reading without a use.** Which value a read of `f` gives that another thread performs without a use of `K`, for
    example through a pointer, while `K` is being initialized and before `f` gets its value, is not fixed yet.
- **Objects of the class during initialization.** When the same thread creates an object of `K` or of a subclass of
  `K` with `new` while `K` is being initialized, and this `new` stands in the body of `K`, this is allowed: the
  initialization of `K` does not begin again (*Initialization of a class*), the object is created, and the
  computation of the starting values goes on afterwards. A read of a static field of `K` before its line then gives
  what *Reading before the line* says. Example, where `S`, `inst` and `make` are placeholders: in
  `class S { static S inst = make(); static fn S make() { return new S(); } }`, `S.inst` points to the new object
  after the initialization of `S`. Not fixed yet is whether the same holds when this `new` stands outside the body of
  `K`, or whether the program then stops as *Cycles at runtime* says.
- **unsynced.**
  - `unsynced` stands before `class` or `interface` in the declaration of a class or of an interface. A class declared
    with `unsynced` is an **unsynced class**, an interface declared with `unsynced` an **unsynced interface**.
    `unsynced` may stand together with `abstract` and together with `final`. `unsynced` before any other declaration,
    as in `unsynced fn f()` or `unsynced static i32 x = 0;`, and `unsynced` written twice are errors (section 10.8;
    `f` and `x` are placeholders). Section 10.8 says what is not fixed yet about its place among the modifiers.
  - An unsynced class is initialized as every other class (all items of this part), with one exception: *Waiting*
    under *Other threads* does not hold for it, and another thread does not wait for it. When another thread uses an
    unsynced class `K` while `K` is being initialized, the behaviour is undefined (a data race); this includes the case
    that two threads begin the initialization of `K` at the same time.
  - A class that extends an unsynced class (`extends`, section 10.3) must itself be declared with `unsynced`;
    otherwise it is an error, reported on the line of that class. A class that names an unsynced interface after
    `implements` (section 10.5) must itself be declared with `unsynced`; otherwise it is an error, reported on the line
    of that class.
  - An unsynced class may extend a class that is not declared with `unsynced`. When several classes are initialized
    one after the other, for example when an object is created (*Initialization of a class*), each class is initialized
    in its own way: a class without `unsynced` as *Other threads* says, an unsynced class without waiting.
  - `unsynced` before a class that declares no static field with `static` is allowed and changes nothing in the
    initialization of that class; there is no error and no warning for it. The rules about `extends` and `implements`
    above hold for such a class too.
  - `unsynced` changes nothing for `unsafe_static` fields that are computed before `main` (*unsafe_static* below).

  **Clarification:** `unsynced` is meant for a class that the program uses in only one thread until its
  initialization has ended. It saves the waiting of *Other threads*; the program itself must make sure that no other
  thread uses the class earlier.
- **Cycles at compile time.** When static fields declared with `static` form a cycle in which the starting value of
  each field names the next field of the cycle directly (as `B.y` in `static i32 x = B.y + 1;`, where `B` and `y` are
  placeholders for a class and one of its static fields), it is an error, reported on the line of every field of the
  cycle. A name in the body of a lambda that stands in a starting value does not name a field directly. Example, where
  `P`, `Q`, `f`, `y` and `call` are placeholders and `call` is the function `fn i32 call(@fn i32 () g) { return g(); }`:
  `Q.y` in `static @fn i32 () f = lambda i32 () { return Q.y; };` in a class `P`, together with
  `static i32 y = call(P.f);` in a class `Q`, is not an error; when `Q` is initialized, the program stops as *Cycles at
  runtime* says.
- **Cycles at runtime.** When, while `K` is being initialized, the same thread uses `K` outside the body of `K`
  (*Terms*), the program stops with a runtime error (section 0.2, case 1). This holds also for a use in the body of a
  lambda that stands outside the body of `K`. Not fixed yet is whether it holds when the use creates an object of `K`
  or of a subclass of `K` with `new` (*Objects of the class during initialization*). A call of a method of `K` through
  a function pointer is not a use (*Terms*) and does not stop the program.

```
const i32 KB = 1024;

class Config {
  static i32 bufferSize = 4 * KB;          // gets its value when the computation reaches this line
  static str name = "ipp";
  static i32 port = readPort();            // computed when Config is initialized
  static i32 backlog = port / 100;         // port stands above backlog and has its value already

  static fn i32 readPort() {
    return 8080;
  }
}

class Cache {
  static i32 capacity = Config.port * 2;   // a use of Config: initializes Config first, if that has not begun
}

class Early {
  static i32 a = readB();                  // warning: readB reads b, which stands below; a is 0
  static i32 c = readBLater();             // warning: b is read through a further method; c is 0
  static i32 b = compute();
  static i32 d = readE();                  // warning: readE reads e, which stands below; d is 0
  static i32 e = 5;                        // a constant starting value, but read before its line it is 0

  static fn i32 readB() { return b; }
  static fn i32 readBLater() { return readB(); }
  static fn i32 readE() { return e; }
  static fn i32 compute() { return 7; }
}

class Lambdas {
  static @fn i32 () getB = lambda i32 () { return Lambdas.b; };   // a call after the initialization gives 5
  static i32 y = run(lambda i32 () { return b; });                // warning; the lambda runs before b's line: 0
  static i32 b = 5;

  static fn i32 run(@fn i32 () f) { return f(); }
}

class Late {
  static i32 x = setH();                   // writes 9 to h before the line of h
  static i32 h = 5;                        // h gets its starting value 5 here
  static i32 k = readH();                  // 5

  static fn i32 setH() { h = 9; return 0; }
  static fn i32 readH() { return h; }
}

class S {
  static S inst = make();                  // allowed: S.inst points to the new object afterwards
  static i32 count = 1;                    // 0 while make() runs, 1 afterwards

  static fn S make() { return new S(); }
}

class Base { }

unsynced class Fast extends Base {         // Base is initialized with waiting, Fast without
  static i32 port = Config.port + 1;
}
```

The runtime cycle in the following program cannot be seen at compile time, because it goes through calls:

```
class A {
  static i32 a = B.get();                  // a use of B outside the body of B: initializes B
  static fn i32 get() { return 1; }
}

class B {
  static i32 b = A.get();                  // a use of A outside the body of A while A is being initialized
  static fn i32 get() { return 2; }
}

fn i64 main() {
  i32 x = A.a;                             // initializes A: the program stops with a runtime error, exit code 70
  return 0;
}
```

Counterexamples:

```
class P {
  static i32 x = Q.y + 1;                  // error: P.x and Q.y name each other
}

class Q {
  static i32 y = P.x + 1;                  // error: P.x and Q.y name each other
}

class Order {
  static i32 first = second + 1;           // error: a direct read of second, which stands below
  static i32 early = LIMIT * 2;            // error: a direct read of LIMIT, which stands below
  static i32 second = compute();
  static i32 itself = itself + 1;          // error: a direct read of the field itself
  static i32 LIMIT = 10;

  static fn i32 compute() { return 2; }
}

unsynced class Quick { }
class Slow extends Quick { }               // error: Quick is unsynced, so Slow must be declared with unsynced

unsynced interface Plugin {
  fn run();
}

class Audio implements Plugin {            // error: Plugin is unsynced, so Audio must be declared with unsynced
  override fn run() { }
}
```

#### unsafe_static

```
class Registries {
  unsafe_static(Log, Config) Registry instance = Registry.create();
}
```

- `unsafe_static` stands before a field in place of `static`; the field is a static field. Except in the case of
  *Use of its own class* below, its starting value is computed before `main` starts, and reading or assigning an
  `unsafe_static` field never initializes its class and never checks whether the field is already computed.
- **Use of its own class.** In this item, `K` is a placeholder for the class that declares an `unsafe_static` field
  `u`. The compiler searches the starting value of `u` for uses of `K` (*Initialization*, *Terms*) in the way in which
  *Warnings* searches a starting value for reads: in the starting value itself, in the bodies of the lambdas that
  stand in it, and in the body of each method that `K` declares and that a call found by the search names, with the
  lambdas in it, at any depth. A read of a static field that `K` declares with `static` (item 1 under *Terms*) in the
  starting value itself, as in `unsafe_static i32 x = K.e + 1;`, is such a use too. When the search finds a use of
  `K`:
  - the compiler gives a warning. When at least one found use stands on the line of `u`, the warning is reported on
    that line. On which line it is reported when every found use stands on another line, for example in the body of a
    method of `K`, is not fixed yet.
  - `u` counts as a static field declared with `static` in every rule of section 10.6: it is not computed before
    `main`, but while `K` is being initialized, when the computation reaches its line (*Order and starting value*),
    and the rules of *Initialization* hold for it. The warning for a constant starting value below does not hold for
    it. What holds for a list `(L1, L2)` after `unsafe_static` in the declaration of such a field is not fixed yet.

  A use of `K` that the search does not find, for example in a function outside `K` or in a method of `K` that is
  called through a function pointer, does not change `u`; when it is executed during the computation of the starting
  value, it initializes `K` as *Initialization of a class* says. When the computation of the starting value of `u`
  executes no use of `K`, as in `unsafe_static i32 limit = 10;`, it does not initialize `K`.
- **Order.** The `unsafe_static` fields of a module that are computed before `main` are computed in the order in
  which they stand in the module, with two exceptions: a field whose starting value names another such field directly
  is computed after that field (a name in the body of a lambda that stands in the starting value does not name a
  field directly); and a field written `unsafe_static(L1, L2) …`, where `L1` and `L2` are placeholders for class
  names, is computed after all such fields of the classes in the list. The list is `(`, one or more class names
  separated by `,`, and `)`; a class of another module is written as in a type (section 12.3). An entry that is not
  the name of a class is an error.
- When these rules form a cycle, also when a list names the class of its own field, it is an error, reported on the
  line of every field of the cycle.
- Any order that these rules do not fix, especially between fields of different modules, is unspecified. Reading an
  `unsafe_static` field before it is computed is undefined behaviour.
- A use of another class `L` in the starting value of an `unsafe_static` field that is computed before `main`, for
  example a read of a static field of `L` that is declared with `static`, initializes `L` as *Initialization of a
  class* says, directly before that use when the initialization of `L` has not begun. The starting value therefore
  reads the computed value. A read through a pointer or a reference parameter is not a use (*Initialization*,
  *Terms*).
- `unsafe_static` stands only before a field: before a method or a local variable, and together with `static`, it is
  an error.
- **Constant starting values.** A starting value is a **constant starting value** when it consists only of integer
  literals, floating-point literals, character literals, string literals (section 2), global constants, parentheses
  and the operators unary `-`, `!`, `~`, `*`, `/`, `%`, `+`, `-`, `<<`, `>>`, `<<<`, `>>>`, `&`, `|`, `^`, `<`, `<=`,
  `>`, `>=`, `==`, `!=`, `&&`, `||` and the conditional operator, applied to these. Not fixed yet is whether a
  starting value is also a constant starting value when it contains `true`, `false`, `null`, a cast, or a static field
  (with or without `const`) whose own starting value is a constant starting value. A starting value that is not a
  constant starting value is **computed at runtime**. A starting value with a call, `new` or a lambda, or with a static
  field (with or without `const`) whose starting value is computed at runtime, is never a constant starting value.
- An `unsafe_static` field with a constant starting value gives a warning. In the cases that *Constant starting
  values* leaves open, whether this warning is given is not fixed yet either.

**Clarification:** Apart from this warning, nothing in section 10.6 depends on whether a starting value is a constant
starting value or computed at runtime: a static field declared with `static` gets its value as *Order and starting
value* says in both cases.

```
class Entry {
  i32 lines = 0;
}

class Log {
  unsafe_static Entry out = new Entry();           // computed before main: the starting value does not use Log
}

class Registry {
  i32 count = 0;

  static fn Registry create() {
    Log.out.lines++;                               // a dependency hidden in a call
    return new Registry();
  }
}

class Registries {
  unsafe_static(Log) Registry instance = Registry.create();   // after all unsafe_static fields of Log: hence (Log)
}

class Plugins {
  unsafe_static i32 first = Registries.instance.count;   // names Registries.instance directly: computed after it
}

class Counter {
  static i32 start = 3;
  unsafe_static Counter one = new Counter();       // warning: uses Counter; computed when Counter is initialized
}
```

Counterexamples:

```
class Lists {
  unsafe_static(Missing) i32 a = 1 + Log.out.lines;  // error: Missing is not a class
  unsafe_static(Lists) i32 b = 1 + Log.out.lines;    // error: the list names the class of its own field
  static unsafe_static i32 c = Log.out.lines;        // error: static and unsafe_static together
  unsafe_static i32 limit = 10;                      // warning: a constant starting value
  unsafe_static fn f() { }                           // error: unsafe_static before a method
}
```

### 10.7 Type Tests and Downcasts

**Type test.** `x instanceof T`, where `x` is a placeholder for an expression and `T` for the name of a class or of
an interface, has the type `bool`.

- When `x` points to an object, the value is `true` when the actual class of the object is `T`, a subclass of `T`
  or has `T` among its interfaces (section 10.5), and `false` otherwise. Whether `x instanceof T` with `x` equal to
  `null` is `false` is not fixed yet.
- `x` must have the type of a class or of an interface, and `T` must be the name of a class or of an interface;
  otherwise it is an error.
- When `T` and the type of `x` are both classes, and neither is the same as or a subclass of the other, the test can
  never be `true`, and it is an error. When one of them is an interface, whether the test is an error is not fixed
  yet.

**Downcast.** A downcast is a cast `cast<T>(x)` whose `x` has the type of a class or of an interface and whose `T` is
a subclass of that class or a class that has that interface among its interfaces (section 4.1). There is no check at
runtime, and a downcast cannot fail while the program runs. A downcast is allowed in exactly these cases; any other
downcast is an error:

1. `x` is the name of a local variable or of a parameter, the downcast stands in the block directly after the
   condition of `if (x instanceof T)` (not in its `else`), and on no path (section 8.8) from the condition to the
   downcast is `x` the left side of an assignment, of a compound assignment or the operand of `delete`.
2. `x` is the name of a local variable or of a parameter, and the downcast stands in the right operand of an `&&`
   whose left operand is `x instanceof T`.
3. `x` is the name of a local variable or of a parameter that got `new T(…)` as its starting value or by an
   assignment, every path from the start of the body to the downcast passes through that same starting value or
   assignment, and on no path from there to the downcast is `x` the left side of an assignment, of a compound
   assignment or the operand of `delete`.

In each case, `T` is the same type as in the condition or after `new`, and `x` is the same name. A field is never
`x` in these cases, also not `this.f` or `o.f`.

Not fixed yet is whether a downcast is allowed when `x` is exposed (section 8.8), and, in the cases 1 and 3, when a
condition that may restrict paths (section 8.8) lies on a path from the condition or from the starting value or
assignment to the downcast, or, in case 3, when not every path to the downcast passes through the same starting
value or assignment `new T(…)` (for example different assignments `x = new T(…)` in the two blocks of an `if`). Not
fixed yet either is whether case 2 also covers a downcast in a later operand of a chain such as
`x instanceof T && c && cast<T>(x).f > 0`, where `c` is a placeholder.

**unsafe_cast.** `unsafe_cast<T>(x)`, with `x` and `T` as in a downcast, gives `x` the type `T` without any check.
When `x` points to an object that is not a `T`, the behaviour is undefined. What `unsafe_cast<T>(x)` gives when `x`
is `null` is not fixed yet.

**Casts between classes.** `cast<T>(x)` and `unsafe_cast<T>(x)` where `T` and the type of `x` are two classes of which
neither is the same as or a subclass of the other are errors. Not fixed yet is which other forms of `unsafe_cast<T>(x)`
are allowed (for example into a superclass, into the same type, between number types), and which casts with an
interface are allowed when they are neither a downcast nor a cast into an interface of the class (section 4.1).

```
abstract class Shape {
  abstract fn f64 area();
}

class Circle extends Shape {
  f64 radius = 1.0;
  override fn f64 area() { return 3.14159 * radius * radius; }
}

class Square extends Shape {
  f64 side = 1.0;
  override fn f64 area() { return side * side; }
}

fn tests(Shape s) {
  if (s instanceof Circle) {
    Circle c = cast<Circle>(s);            // case 1
  }
  bool big = s instanceof Circle && cast<Circle>(s).radius > 1.0;   // case 2
  Shape t = new Circle();
  Circle d = cast<Circle>(t);              // case 3
  Circle e = unsafe_cast<Circle>(s);       // no check: undefined behaviour when s is a Square
}
```

Counterexamples:

```
class Holder {
  Shape shape;
}

fn wrong(Shape s, Holder h, Square q, i32 n) {
  Circle a = cast<Circle>(s);              // error: no case applies
  if (s instanceof Circle) {
    s = new Square();
    Circle b = cast<Circle>(s);            // error: s is assigned between the test and the downcast
  } else {
    Circle c = cast<Circle>(s);            // error: the else block is not covered
  }
  if (h.shape instanceof Circle) {
    Circle d = cast<Circle>(h.shape);      // error: a field is never covered
  }
  Circle e = cast<Circle>(q);              // error: Square and Circle are unrelated classes
  Circle f = unsafe_cast<Circle>(q);       // error: also for unsafe_cast
  bool g = q instanceof Circle;            // error: can never be true
  bool k = n instanceof Circle;            // error: n is not of a class or interface type
}
```

**Pattern variable of a type test.** After `T`, a type test may name a new variable: `x instanceof T c`, where `c` is a
placeholder for a name. `c` is a **pattern variable**: a new local variable of the type `T`. The type test with `c`
has the type `bool` and the value of `x instanceof T`, and the rules for `x instanceof T` above hold for it. When it
has the value `true`, `c` gets the value of `x`: an object reference to the same object, with the type `T`, without
the proof that a downcast needs.

- **Where `c` is visible.** `c` is visible at a place exactly when every path (section 8.8) from the start of the body
  to that place passes through the type test and, after it passed through the type test for the last time, went the
  *way of `true`* of the type test (next item) at a condition. At every other place, `c` is not visible: naming it
  there is an error, and another variable with the name `c` may be declared there, also by a second type test with
  the pattern variable `c`. For the rules of section 5.1 about names, a pattern variable counts only at the places at
  which it is visible; the scope of section 5.1 does not apply to it.
- **Way of `true`.** A condition (section 8.8) in which the type test stands gives the *way of `true`* of the type
  test when, from the condition down to the type test, only parentheses and the operators `!`, `&&` and `||` stand
  around the type test, and the condition has a value that, by the rules of these operators (section 7), it can have
  only when the type test has been evaluated and had the value `true`. The way of `true` is then the way that this
  value of the condition gives (section 8.8, *Condition*). Examples: `x instanceof T c` and `x instanceof T c && b`
  (`b` is a placeholder for an expression of type `bool`) for the value `true`; `!(x instanceof T c)` and
  `!(x instanceof T c) || b` for the value `false`. A type test in a branch of the conditional operator or as an
  operand of another operator, for example of `==`, gives no way of `true`.
- **Name.** When a local variable, a local constant, a parameter or a pattern variable with the name `c` is valid
  (section 5.1) or visible at the type test, it is an error. Whether `c` may have the name of a field or of a method of
  the class (section 10.1), or of a global constant or of a function (section 5.1), is not fixed yet, as for every
  local variable.
- **New value.** `c` may get a new value like any local variable. It keeps its value when `x` gets another value.
- **null.** Whether the type test has the value `false` when `x` is `null` is not fixed yet (above), and so is what
  holds for `c` then.

```
fn bindings(Shape s, Shape t) {
  if (s instanceof Circle c) {
    f64 r = c.radius;                      // the test was true on every path to here
  }
  if (s instanceof Circle c && c.radius > 1.0) {   // allowed: the first c is not visible here
    f64 big = c.radius;
  }
  if (!(t instanceof Square q)) {
    return;
  }
  f64 side = q.side;                       // every path to here went the way of true of the test
}
```

Counterexamples:

```
fn wrongBindings(Shape s, bool k) {
  Circle d = new Circle();
  if (s instanceof Circle d) { }           // error: a local variable d is valid here
  if (s instanceof Circle c || k) {
    f64 r = c.radius;                      // error: c is not visible: the block is also reached through k
  }
  if (s instanceof Circle e) {
  } else {
    f64 r = e.radius;                      // error: e is not visible in the else block
  }
}
```

**Type patterns.** In a `switch` (section 6.4) whose selector has the type of a class or of an interface, a case clause
may have a **type pattern**: `case T v` or `case T`, where `T` is a placeholder for the name of a class or of an
interface and `v` for a name. A type pattern in a `switch` whose selector has another type is an error.

- **Case clauses.** In such a `switch`, a case clause with a type pattern has after `case` exactly one type pattern and
  nothing else, apart from a `when` condition that may follow the type pattern (item *when* below). Besides such case
  clauses, `case null`, `case null, default` and the `default` clause may stand there. What holds for another case
  value, for example a string literal, is not fixed yet (section 6.4, *Type of a case value*). Several type patterns
  in one case clause, as in `case Circle c, Square q` and `case Circle, Square`, and a type pattern together with
  `null`, as in `case null, Circle c`, are errors.
- **Matching.** A type pattern with `T` matches the value of the selector when that value is not `null` and a type test
  `x instanceof T` with that value as `x` has the value `true` (first item of *Type test* above). A type pattern never
  matches the value `null`; section 6.4 (item *null*) says what holds for it.
- **Pattern variable.** In `case T v`, `v` is a pattern variable: a new local variable of the type `T`. When the case
  clause is chosen, `v` gets the value of the selector: an object reference to the same object. `v` is visible only in
  its case clause: in its `when` condition (next item) and in what follows `->` or `:`. It may get a new value like any
  local variable. `case T` without a name has no pattern variable.
- **when.** After a type pattern, `when` and an expression of type `bool` may follow: `case T v when b`, where `b` is a
  placeholder. A `when` condition of another type is an error, and so is `when` after something that is not a type
  pattern (a case value, `null` or `default`).
- **Choosing a case clause.** The case clauses with a type pattern are tried from the top to the bottom. The first one
  is chosen whose type pattern matches and that has no `when` condition or whose `when` condition has the value
  `true`; a `when` condition is evaluated only when its type pattern matches, and no case clause after the chosen one
  is tried. When no case clause is chosen this way and the value is not `null`, the `default` clause is chosen.
- **Never chosen.** A case clause with a type pattern is an error when an earlier case clause has a type pattern
  without `when` with the same type or a more general one. A type is more general than a type `T` when it is a
  superclass of `T` or, when `T` is a class, one of the interfaces of `T` (section 10.5). A `when` never makes a later
  case clause such an error (section 6.4, item *Never chosen*).
- **default.** A `switch` with a type pattern must have a `default` clause (section 6.4).
- **Forms.** A type pattern may stand in the new form and in the old form. In the old form, falling through into a case
  clause with a type pattern is an error, also when it has no pattern variable: it is an error when a path (section
  8.8) reaches the end of the statements of the case clause before it.

```
fn shapes(Shape s) {
  switch (s) {
    case null -> none();
    case Circle c when c.radius > 1.0 -> big(c);
    case Circle c -> small(c);             // a Circle whose radius is not greater than 1.0
    case Square q -> square(q.side);
    default -> other();
  }
  switch (s) {
    case Circle:                           // the old form; a type pattern without a pattern variable
      round();
      break;
    case null, default:
      other();
  }
}
```

In this example and in the examples below, `none`, `big`, `small`, `square`, `round` and `other` are placeholders for
functions, and `Shape`, `Circle` and `Square` are the classes of the first example of this section.

Counterexamples:

```
fn wrongPatterns(Shape s, i32 k) {
  switch (s) {
    case Shape x -> other();
    case Circle c -> small(c);             // error: never chosen, Shape without when comes first
    default -> other();
  }
  switch (s) {                             // error: a type pattern, but no default clause
    case Circle c -> small(c);
  }
  switch (s) {
    case Circle c, Square q -> other();    // error: two type patterns in one case clause
    default -> other();
  }
  switch (s) {
    case null, Circle c -> other();        // error: null together with a type pattern
    default -> other();
  }
  switch (s) {
    case Circle c when k -> small(c);      // error: the when condition has the type i32
    default -> other();
  }
  switch (k) {
    case Circle c -> small(c);             // error: a type pattern with a selector of type i32
    case 1 when k > 0 -> other();          // error: when after a case value
    default -> other();
  }
  switch (s) {
    case null:
      other();
    case Circle c:                         // error: falls through from case null into a type pattern
      small(c);
      break;
    default:
      other();
  }
}
```

Not fixed yet is
- whether a type pattern is an error when `T` and the type of the selector are two classes of which neither is the
  same as or a subclass of the other, as in `case Circle c` with a selector of type `Square`; when one of them is an
  interface, as for the type test above;
- whether a `when` condition whose value does not depend on the running program, such as `true`, gives a warning;
- whether the pattern variable of a type pattern may have the name of a local variable, a local constant or a
  parameter that is valid at the case clause, and whether a local variable may be declared with the name of a pattern
  variable at a place at which that pattern variable is visible, as `i32 c = 1;` after
  `if (!(x instanceof T c)) { return; }`;
- where section 8.8 leaves open which paths count, where a pattern variable of a type test is visible and whether a
  case clause falls through into a case clause with a type pattern; this includes the bodies of methods,
  constructors, destructors and lambdas, for which it is not fixed yet whether section 8.8 holds (section 8.8, last
  paragraph).

### 10.8 Modifier Order

The modifiers of a declaration stand in this order:

1. the visibility: `protected` or `export` (sections 10.2 and 12.2);
2. `static` or `unsafe_static` (section 10.6);
3. `synchronized` (section 14);
4. `volatile` (section 14);
5. `abstract`, `final` or `const` (sections 10.4 and 5.1);
6. `override` (section 10.3).

Examples: `export final override fn f64 area()`, `export static const i32 MAX = 100;`,
`protected static synchronized volatile i64 count = 0;`.

**Where modifiers stand.** A modifier may stand only before the declarations for which the following **list of
places** gives it a meaning:

- `protected` and `export` (the visibility): before a field, a method and a constructor of a class (section 10.2),
  and at every place where section 12 (modules) or section 15 (native libraries) gives them a meaning; the list
  of places does not repeat these places;
- `static`: before a field and a method of a class (section 10.6), and before `threadlocker` (section 14.5);
- `unsafe_static`: before a field (section 10.6);
- `synchronized`: before a local variable, a field, and a method that is declared with a body in a class (sections
  14.2 and 14.5);
- `volatile`: before a local variable and a field (section 14.2);
- `abstract`: before a class and a method of a class (section 10.4);
- `final`: before a class, and before a method of a class together with `override` (section 10.4);
- `const`: in the declaration of a constant, that is a field declared with `const`, a local constant or a global
  constant (sections 5.1 and 10.1);
- `override`: before a method of a class (sections 10.3 and 10.5);
- `unsynced`: before a class and an interface (section 10.6).

A modifier before any other declaration is an error: for example `static` before a class, `final` or `abstract`
before a field, `unsynced` before a field or a function, `const` before a parameter, and every modifier other than
`protected` and `export` before a constructor. Section 10.1 says that the destructor has no modifiers. The list of
places does not change section 14.2 for `synchronized` and `volatile` after `&` in the type of a reference parameter.

The list of places does not decide the cases that other sections leave open, also those that section 12 or 15 leaves
open for a visibility; they stay not fixed yet. Among them are: modifiers before a method of an interface, also before a
default method (section 10.5); `final` before a method without `override` (section 10.4); `synchronized` before a
method without a body and before a default method, a lock list before a declaration other than a method, and a modifier
of section 10.2 before `threadlocker` (section 14.5).

**Combinations.** Among the modifiers of one declaration,
- each modifier stands at most once: `export export fn f()` and `unsynced unsynced class K` are errors;
- at most one visibility stands: `protected export fn f()` is an error;
- at most one of `abstract`, `final` and `const` stands: `abstract final class K` is an error;
- `static` stands neither together with `override` nor together with `unsafe_static` (section 10.6):
  `static override fn g()` and `static unsafe_static i32 x = 0;` are errors.

Other sections name further combinations that are errors: `abstract` before a static method (section 10.6), and
`synchronized` or `volatile` before a constant (section 14.2). Every other combination of modifiers that may each
stand before the declaration is allowed; the list *Not fixed yet* below names what is not fixed yet about their order.

In the examples in the text of this section, `f`, `g`, `x` and `K` are placeholders for names.

```
export abstract class Shape {
  export Shape() { }                        // a visibility before a constructor
  export abstract fn f64 area();
}

export final class Square extends Shape {
  protected static const i32 SIDES = 4;     // a visibility, static and const before a field
  f64 side = 1.0;

  protected Square(f64 s) {
    super();
    side = s;
  }

  export final override fn f64 area() { return side * side; }
}

unsynced class Settings { }
```

Counterexamples, each a separate declaration:

```
export export fn f() { }                    // error: export written twice
protected export fn g() { }                 // error: two visibilities
abstract final class K { }                  // error: abstract together with final
static class L { }                          // error: static before a class
unsynced fn h() { }                         // error: unsynced before a function
unsynced unsynced class M { }               // error: unsynced written twice
fn take(const i32 n) { }                    // error: const before a parameter

class Fields {
  final i32 x = 0;                          // error: final before a field
  abstract i32 y = 0;                       // error: abstract before a field
  unsynced i32 z = 0;                       // error: unsynced before a field
  static Fields() { }                       // error: static before a constructor
  synchronized Fields(i32 n) { }            // error: only protected or export may stand before a constructor
}

class Base {
  fn g() { }
}

class Sub extends Base {
  static override fn g() { }                // error: static together with override
}
```

Not fixed yet is
- whether modifiers in another order, as in `static export i32 x = 0;`, are an error;
- where `unsynced` (section 10.6) stands in this order, for example `export unsynced abstract class K` or
  `export abstract unsynced class K`;
- where `synchronized` with a lock list (section 14.5) stands in this order, for example whether
  `protected synchronized<money> override fn work()` or `protected override synchronized<money> fn work()` is the
  right order (`money` and `work` are placeholders).

## 11. `with` Block

A **`with` block** is the keyword `with`, the **context object**, optionally the arguments between `(` and `)`, and a
block:

```
with contextObject(argument1, argument2 as newName) {
  …
}

with contextObject {            // without arguments, the parentheses are left out
  …
}
```

In this example, `contextObject`, `argument1`, `argument2` and `newName` are placeholders.

- The context object must have the type of a class or of an interface; otherwise it is an error. It may be the name of
  a local variable, of a parameter or of a field. Which other expressions may be the context object (for example
  `this.n`, `a[i]`, a call in parentheses, or `with n() { … }` with empty parentheses), and whether the context object
  is evaluated once before the block or at every use of one of its members, is not fixed yet.
- The `with` block is a statement (section 6). It runs its block exactly once, at the place where it stands, when the
  program reaches it. It is not a function: it has no name and cannot be called, stored or passed on.
- Inside the block, the names of the fields and methods of the context object stand for these members of the context
  object, in the order of section 11.1. Reaching a member of the context object is an access through it (section
  8.7); when the context object is `null`, it is undefined behaviour.

### 11.1 Name Resolution Inside the Block

An unqualified name inside the block is looked up in this order; the first that has the name applies:

1. local variables and local constants declared inside the block itself;
2. the names passed in the parentheses (section 11.2), under their `as` name when one is given;
3. the fields and methods of the context object, also inherited ones (section 10.3);
4. the global constants and the functions of the module.

- The local variables, local constants and parameters of the surrounding code, and the fields and methods of the
  surrounding class, are not visible inside the block unless they are passed in (section 11.2). Naming them there is
  an error.
- `this` inside the block is an object reference to the context object.
- Not fixed yet is whether item 3 also covers members of the context object that are not visible at the place of the
  `with` block by section 10.2 (for example a field without a modifier of a class in another module), and static
  members of its class; whether further names of the module are visible inside the block, for example the names of
  classes, of interfaces and of imported modules (section 12.3); what holds for a local variable inside the block
  that has the name of a passed name or of a member of the context object; and what holds in a `with` block inside
  another `with` block for the members of the outer context object.

### 11.2 Arguments

Each argument in the parentheses is one of the following:

- **a variable**: the name of a local variable, of a parameter or of a field of the surrounding code, optionally
  followed by `as` and a new name;
- **a method**: the name of a method of the surrounding class, optionally followed by `as` and a new name. A call of
  this name inside the block calls this method for the same object as outside the block (its `this` stays);
- **a method call** with any arguments, followed by `as` and a new name: `with n(getSomeVar(5) as someVar) { … }`.
  A method call without `as` is an error.

Any other expression, for example `a + 1` or a literal, is an error, also with `as`.

- A passed variable is not a copy: inside the block, its name stands for the same variable. An assignment to it
  inside the block changes the variable outside.
- A method call is evaluated once, before the block starts. Its name stands for the returned value, which is not a
  variable: the name must not be the left side of an assignment or of a compound assignment, nor the operand of `++`,
  `--` or `delete`; otherwise it is an error (section 6, section 8.6). When the returned value is an object reference,
  the object, array or `str` to which it points is the same as outside, and the fields and elements of an object or
  array may be changed through it.

Not fixed yet is which calls count as a method call here (for example a call of a function of the module, of a
static method through the name of its class or of a method through another object, `o.m(…)`), whether `this.x`,
`o.f`, a static field or a global constant may be passed, whether a name may stand twice among the arguments
(`with n(x, x)` or two equal `as` names), and what the name of a passed method stands for when several methods of the
surrounding class have this name (section 5.4).

```
fn change(N n) {
  i32 x = 1;
  with n(x) {
    x = 5;                      // changes x outside the block
  }                             // here x is 5
}
```

In this example, `N` is a placeholder for a class.

### 11.3 Shadowing and Renaming

- When a passed name is the name of a member of the context object, the passed name hides the member inside the
  block (item 2 comes before item 3 in section 11.1). The member stays reachable as `this.m`, where `m` is a
  placeholder for its name.
- `name as newName` passes the argument under the new name; the member of the context object with the name `name`
  is then not hidden.

### 11.4 `return`, `break`, `continue`, `goto`

The `with` block is a block (section 6); these statements behave in it as in any other block:

- `return` has the same effect as outside the `with` block: it leaves the body that contains the `with` block
  (section 5.2; section 10.1 says what is not fixed yet for the body of a constructor and of the destructor).
- `break` and `continue` refer to a loop around the `with` block, or to a loop inside it.
- A `goto` may jump out of the `with` block, but not into it (section 6.1).
- A `defer` statement directly in the block runs when the block is left (section 6.3).

### 11.5 Example

```
class N {
  fn k() { print("n"); }
}

class M {
  N n;
  i32 counter = 0;

  fn k() { print("m"); }

  fn i32 getStart(i32 offset) { return offset * 2; }

  M() {
    n = new N();

    with n(k) {                  // k of M passed in: hides N.k
      k();                       // output: m (the passed k, for the object of M)
      this.k();                  // output: n (the member of the context object)
    }

    with n(k as outerK, counter, getStart(5) as start) {
      k();                       // output: n (the member of the context object)
      outerK();                  // output: m (the passed k under a new name)
      counter += start;          // changes M.counter; start is 10
    }
  }
}
```

Counterexamples:

```
class M2 {
  N n;
  i32 counter = 0;

  fn i32 getStart(i32 offset) { return offset * 2; }

  fn wrong() {
    with n {
      counter = 1;               // error: counter is not passed in
    }
    with n(getStart(5) as start) {
      start = 3;                 // error: start is a returned value, not a variable
    }
    with n(getStart(5)) { }      // error: a method call needs as
    with n(counter + 1 as c) { } // error: an expression that is neither a variable, a method nor a method call
    i32 v = 5;
    with v { }                   // error: the context object must have a class type or an interface type
  }
}
```

In these examples, `N` is the class of the first example.

## 12. Modules

### 12.1 Files, Modules and Packages
- Every `.ipp` file is a **module** (section 0.2). Its module name is its path below its root folder (the source
  folder, the standard library folder, or a search folder passed via `--path`), without the `.ipp` extension and with
  `/` replaced by `.`: `geometry/point.ipp` below the source folder is the module `geometry.point`, and `std/m.ipp`
  below the standard library folder (`m` is a placeholder for a module name) is the module `std.m`. The file does not
  repeat its name. (Using the path below a `--path` folder as the module name is an inference; see F204.)
- A **program** consists of every `.ipp` file in the source folder and all of its subfolders (even if no other module
  imports it), together with every module from the standard library and from any `--path` folder that is imported by a
  module of the program, including transitive imports (F74 A). Every module belonging to the program is checked and
  compiled in full.
- A folder is a **package** (section 0.2). A package contains only the modules directly in its folder, not the modules
  in its subfolders: `geometry/point.ipp` and `geometry/line.ipp` belong to the package `geometry`, whereas
  `geometry/shapes/circle.ipp` belongs to the separate package `geometry.shapes`.
- A module and a package with the same name may exist next to each other, also in user programs: for example,
  `util.ipp` (module `util`) and `util/helper.ipp` (in package `util`) may both exist in the source folder.
- **Reserved `std`.** The identifier `std` is not a keyword (section 2.3); it may be used as a declaration name (for
  example as the name of a variable, field, parameter, function, class, interface, or global constant). However, a
  folder named `std` or a file named `std.ipp` directly inside the source folder or directly inside a `--path` folder
  is an error, even when another standard library folder is given to the compiler.

  **Clarification:** This restriction applies only to the source folder of the program and to `--path` folders, not to
  the standard library folder itself, which contains `std.ipp` and the `std/` folder (section 12.3).

- Not fixed yet is whether two folders with the same relative path in the source folder and in a `--path` folder
  (or in two `--path` folders) form the same package, and whether the same relative path may exist in both the source
  folder and a `--path` folder.

```
// valid source folder layout:
//   main.ipp
//   util.ipp                  // module util (may coexist with folder util/)
//   util/helper.ipp           // module util.helper (package util)
//   geometry/point.ipp        // module geometry.point (package geometry)
//   geometry/shapes/sub.ipp   // module geometry.shapes.sub (separate package geometry.shapes)
const i32 std = 1;             // valid: std is not a keyword

// invalid source folder or --path folder entries:
//   std.ipp                   // error: std.ipp is reserved directly inside source or --path folder
//   std/helper.ipp            // error: std/ is reserved directly inside source or --path folder
```

### 12.2 Visibility
A top-level declaration (function, class, interface, or global constant; section 5.1) is **visible** at a place when it
may be named there through an import (section 12.3) or, in its own module, directly. Naming a declaration at a place
where it is not visible is an error. Only declarations visible at the call are candidates for overload resolution
(section 5.4). Likewise, only functions visible at `&f` count when taking the address of `f` (section 13.3),
where `f` is a placeholder for a function name. Where a top-level declaration is visible depends on its modifier:

| Written as                  | Visible in                      |
|-----------------------------|---------------------------------|
| `fn i32 helper()`           | only this module                |
| `protected fn i32 helper()` | all modules of the same package |
| `export fn i32 helper()`    | every module                    |

The same table holds for classes (`class`, `protected class`, `export class`), interfaces (`interface`,
`protected interface`, `export interface`), and global constants (`const`, `protected const`, `export const`).

For visibility of class members and constructors, see section 10.2. For visibility in single-declaration imports and
`export import`, see section 12.3.

**Clarification:** A module in a subfolder (such as `geometry/shapes/sub.ipp`) belongs to a different package
(`geometry.shapes`) than `geometry/point.ipp` (`geometry`), so `protected` declarations of one are not visible in the
other.

```
// file geometry/box.ipp (package geometry)
export class Box {
  export i32 size = 0;
  export Box() { }
}
protected fn i32 packageHelper() { return 1; }
fn i32 moduleOnly() { return 2; }

// file geometry/box_user.ipp (same package geometry)
import "geometry/box.ipp";
fn i32 useSamePackage() {
  return box.packageHelper();          // ok: protected is visible in the same package
}
fn i32 usePrivate() {
  return box.moduleOnly();             // error: moduleOnly has no modifier and is not visible here
}

// file outside.ipp (outside package geometry)
import "geometry/box.ipp";
fn i32 useOutside() {
  box.Box b = new box.Box();           // ok: Box and Box() are exported
  return box.packageHelper();          // error: packageHelper is protected and not in package geometry
}
```

### 12.3 Imports
**Position.** Every `import` (including `export import`) must stand at the top level of the module before everything
else that section 5.1 allows at the top level, including `DLL_PATH` declarations; otherwise it is an error. An
`import` inside a function, class, or interface is an error.

**Forms.** Every `import` has one of the following forms, where `"path"` is a regular string literal `"…"` of type
`str` (section 2.7; whether other string literal forms of section 2.7 are allowed is not fixed yet, below), `<path>`
is `<` followed by the module path and `>` (how `<path>` is read lexically and syntactically is not fixed yet, below;
in both forms, `path` is a placeholder for a module path), `name` is a placeholder for an identifier (section 2.2), and
`X` is a placeholder for the name of a top-level declaration:

- whole-module import with implicit short name: `import "path";` or `import <path>;`
- whole-module import with explicit short name: `import "path" as name;` or `import <path> as name;`
- single-declaration import: `import X from "path";` or `import X from <path>;`
- re-export: `export` may stand before any of the forms above (`export import "path";`, `export import "path" as name;`,
  `export import X from "path";`, and the same forms with `<path>`).

Not fixed yet is:
- whether `"path"` in an import may also be a `u8` string literal or a text block (section 2.7), or only a regular
  string literal `"…"` of type `str`;
- how `<path>` is read into tokens and parsed (for example, whether `<` and `>` delimit a dedicated path token or
  normal tokens of section 2, whether whitespace or comments of section 2.1 may stand inside `<…>`, and how path
  parts such as `3D` in `<geometry/3D.ipp>` are handled under section 2.4);
- whether `as` may stand after `import X from …;` and whether `protected` may stand before `import`.

**Short names and qualification.**
- For a whole-module import without `as`, its **short name** is the file name of the imported file without `.ipp` (for
  example, `point` for `"geometry/point.ipp"`). If that file name without `.ipp` is not a valid identifier (section
  2.2), the import without `as` is an error (`import "geometry/3D.ipp";` is an error; `import "geometry/3D.ipp"
  as geo3d;` is valid). If the resulting short name is `std` without `<std.ipp>` (for example `import "lib/std.ipp";`),
  it is an error just like `as std` (F30).
- For a whole-module import with `as name`, its **short name** is `name`. `name` must not be `std`; otherwise it is an
  error (`import "util.ipp" as std;` and `import <std.ipp> as std;` are errors).
- Declarations of a module imported as a whole module are named using its short name followed by `.` and the
  declaration's name, both in expressions and in types (for example `point.Point` or `ln.square(2.0)`).
- A declaration imported via a single-declaration import (`import X from …;`) is named directly by `X`, without a
  module prefix.
- Two imports in the same module must not have the same short name; otherwise it is an error, reported on the line of
  the second import. Likewise, a whole-module import and a single-declaration import with the same name (for example
  `import "geometry/point.ipp";` and `import point from "util.ipp";`) are an error on the line of the second import
  (F200, part 4).

**Import paths and module lookup.**
- In both `"…"` and `<…>`, folder separators must be `/` (not `\`), and the path must end with `.ipp`; otherwise it is
  an error.
- Paths in `"…"` and `<…>` must not contain `..` as a path segment and must not be absolute paths (such as
  `"C:/libs/x.ipp"` or paths starting with `/`, like `"/libs/x.ipp"`); otherwise it is an error.
- Not fixed yet is whether `.` as a path segment (such as `"./point.ipp"`), empty path segments (such as
  `"geometry//point.ipp"`), or case differences on Windows are allowed or errors.
- A path in `"…"` is resolved relative to a root folder:
  - In a module of the program (under the source folder), `"…"` is resolved relative to the source folder, not relative
    to the folder of the importing file.
  - In a module of the standard library or of a `--path` folder (whether imported via `<…>` or transitively via
    `"…"` from another module in that same root folder), `"…"` is resolved relative to that root folder (the standard
    library folder or that `--path` folder), not relative to the folder of the file itself.
- A path in `<…>` is looked up in search folders:
  - `<std.ipp>` and any path starting with `std/` (`<std/…>`) are always looked up in the standard library folder.
  - Any other path in `<…>` is looked up in the search folders given to the compiler (via `--path`, in the order in
    which they appear on the command line); the first match is used. How the standard library folder and `--path`
    folders are passed to the compiler is not part of this specification.
- Importing a module that does not exist at the resolved location is an error. In particular, `import "std/…";` in a
  module of the program searches the source folder, where a `std` folder is forbidden (section 12.1), and is therefore
  an error.

**Cycles and inheritance.**
- Modules may import each other in a cycle (for example `geometry/point.ipp` imports `"geometry/line.ipp"` while
  `geometry/line.ipp` imports `"geometry/point.ipp"`).
- Not fixed yet is whether a module may import itself (`import "self.ipp";`), whether the same module may be
  imported twice with different short names or together with a single-declaration import, whether two single-declaration
  imports in the same module may have the same name `X`, and whether the short name of a whole-module import conflicts
  with declarations in the importing module.
- A class may extend an `export` class of another module or a `protected` class of a module in the same package
  (`class Square extends shape.Shape { … }`, section 10.3), and a class may implement an `export` interface of another
  module or a `protected` interface of a module in the same package (section 10.5).

**Single-declaration imports (`import X from …;`):**
- A declaration `X` may be imported with `import X from …;` (including with `export` before `import`) only if `X` exists
  in the target module and is visible in the importing module according to section 12.2 (`export` in every module,
  `protected` only in a module of the same package); otherwise it is an error on the line of the `import`.
- If a module declares a top-level declaration (function, class, interface, or global constant; section 5.1) with the
  name of a declaration that it imports singly (`import X from …;`), that is an error on the line of the module's own
  declaration, even when the parameters differ (there is no overloading between a singly imported function and a
  top-level function of the importing module).
- A method, field, parameter, or local variable with the same name as a singly imported declaration is not an error; it
  hides the imported name within its scope.

  **Clarification:** Importing a whole module (`import "util.ipp";` or `import <…>;`) brings its declarations in only
  with its short name as prefix (`util.helper()`). A top-level declaration named `helper` in the importing module is
  therefore not a conflict with `util.helper`.

- Not fixed yet is what holds when `import f from …;` or `export import f from …;` (`f` is a placeholder) names an
  overloaded function in the target module, including when those overloads have mixed visibility (for example some
  `export` and some `protected` or without modifier).

**Re-export (`export import`) and `import <std.ipp>;`:**
- **Own use and conflicts:** `export import` imports the module or declaration into the re-exporting module itself with
  the same short name or declaration name and the same name-conflict rules (`facade.ipp` may use `point.Point` or
  `helper` directly without another `import`; F203, part 1 A).
- **Whole module:** A module passed on with `export import "…";` (or with `as`, or with `<…>`) is reachable through the
  re-exporting module: if `facade.ipp` contains `export import "geometry/point.ipp";`, a module with
  `import "facade.ipp";` writes `facade.point.Point` (or `facade.ln.Line` if `facade.ipp` wrote
  `export import "geometry/line.ipp" as ln;`).
- **Single declaration:** A module may pass on a single declaration `X` with `export import X from …;` only if `X`
  carries `export` in its declaring module (passing on a `protected` declaration is an error on the line of
  `export import`). A declaration passed on with `export import X from …;` counts in the re-exporting module like an
  own top-level declaration with `export`: an importer of `facade.ipp` reaches it as `facade.X` and may also import it
  singly via `import X from "facade.ipp";`.
- **Standard library root (`import <std.ipp>;`):** The standard library contains a module `std` (file `std.ipp` next to
  the `std/` folder) that passes on every module of the standard library with `export import`. Therefore,
  `import <std.ipp>;` makes every module of the standard library reachable with the prefix `std.`, for example
  `std.m.f();`, where `m` and `f` are placeholders for a module name and a function name of the standard library.

  **Clarification:** Although `import … as std;` is an error, `import <std.ipp>;` gives the prefix `std.` because the
  file name of `<std.ipp>` without `.ipp` is `std`.

- Not fixed yet is whether a re-exported whole module may be imported via `import m from "facade.ipp";` (`m` is a
  placeholder), what holds for multi-step `export import` chains and `export import` cycles, and what visibility applies
  to `protected` declarations of a re-exported whole module.

```
// file util.ipp
export fn i32 helper() { return 1; }
export fn i32 extra() { return 2; }

// file facade.ipp
export import "geometry/point.ipp";
export import helper from "util.ipp";

fn point.Point facadeOrigin() {
  i32 x = helper();
  return new point.Point(0.0, 0.0);    // ok: export import also imports for facade.ipp itself
}

// file main.ipp
import "geometry/point.ipp";
import "geometry/line.ipp" as ln;
import "geometry/3D.ipp" as geo3d;
import "facade.ipp";
import <std.ipp>;

fn i32 extra() { return 3; }           // ok: extra is not imported singly
fn i32 use() {
  point.Point a = new point.Point(0.0, 0.0);
  ln.Line l = a.lineTo(new point.Point(3.0, 4.0));
  facade.point.Point b = new facade.point.Point(1.0, 2.0);
  i32 v = facade.helper();
  std.m.f();                           // m and f are placeholders for a standard library module and function
  return v + geo3d.volume();
}

// file user_single.ipp
import helper from "facade.ipp";       // ok: helper was re-exported with export import

fn i32 useParam(i32 helper) {          // ok: parameter helper hides the singly imported helper
  return helper;
}

fn i32 helper(i32 x) { return x; }     // error: top-level declaration with the name of single-import helper
```

In these examples, `Point`, `Line`, `lineTo` and `volume` are placeholders for exported declarations of the existing
modules `geometry/point.ipp` (with `export Point(f64 px, f64 py)`), `geometry/line.ipp` (with
`export Line(point.Point a, point.Point b)`) and `geometry/3D.ipp`, and `m` and `f` are placeholders for a module name
and a function name of the standard library.

```
// counterexamples (each in its own module at top level; multiple lines in one file only where shown together)
import "first/text.ipp";
import "second/text.ipp";              // error: same short name text

import "geometry/point.ipp";
import point from "util.ipp";          // error: same name point as whole-module import

import "geometry/3D.ipp";              // error: 3D is not a valid identifier; needs as
import "lib/std.ipp";                  // error: implicit short name std is reserved without as
import "util.ipp" as std;              // error: std is reserved after as
import <std.ipp> as std;               // error: std is reserved after as
import "../other.ipp";                 // error: .. is not allowed in import paths
import "C:/libs/x.ipp";                // error: absolute path is not allowed
import "/libs/x.ipp";                  // error: leading / is an absolute path
import "geometry\\point.ipp";          // error: folder separator must be /
import "geometry/point";               // error: missing .ipp extension
import "std/m.ipp";                    // error: searches source folder; std/ is forbidden there
import "does/not/exist.ipp";           // error: module does not exist
import secret from "util.ipp";         // error: secret is not visible here

// file geometry/reexport_bad.ipp (package geometry)
export import pkgOnly from "geometry/shapes.ipp"; // error: protected declaration cannot be re-exported

const i32 late = 1;
import "other.ipp";                    // error: import after another top-level declaration

fn inside() {
  import "other.ipp";                  // error: import inside a function
}
```

In these counterexamples, `first/text.ipp`, `second/text.ipp`, `lib/std.ipp` (outside the source folder or in a
non-program path), `geometry/shapes.ipp` and `other.ipp` are placeholders for existing modules, `m` is a placeholder
for a module name, `secret` is a placeholder for a declaration of `util.ipp` that has no `export` or `protected`
modifier (or is `protected` and imported from another package), and `pkgOnly` is a placeholder for a `protected`
declaration of `geometry/shapes.ipp`.

## 13. Lambdas and Function Pointers

### 13.1 Reference Parameters
```
fn swap(&i32 a, &i32 b) {
  i32 tmp = a;
  a = b;
  b = tmp;
}

fn use() {
  i32 x = 1;
  i32 y = 2;
  swap(ref x, ref y);             // x is now 2, y is 1
}
```
- A parameter written `&T`, where `T` is a placeholder for a type, is a reference parameter (section 0.2). It stands
  for the variable of the caller that is its argument, that is, for the local variable, parameter, field or array
  element written after `ref` (below). Its name is used directly, without `@`: a read of the parameter reads that
  variable, and a value assigned to the parameter is assigned to that variable. Parameters without `&` get a copy of
  their argument (section 5.2).
- **`ref`.** In a call, the argument for a reference parameter is written with the keyword `ref` before it, as in
  `swap(ref x, ref y)`. This holds for every call: of a function, of a method, of a constructor in `new` or with
  `super(…)` (section 10.3) and through a function pointer (section 13.3). An argument for a reference parameter without
  `ref` is an error. `ref` before an argument whose parameter is neither a reference parameter nor a parameter of the
  type of a variable type list (section 19.5) is an error. The only place where an argument for a reference parameter
  has no `ref` is `args...`, which passes an element `&T` of a variable type list on (section 19.5).
- **After `ref`.** After `ref` stands, without parentheses around it:
  - the name of a local variable or of a parameter, also of a reference parameter: `ref x`;
  - a field: by its name alone, reached with `.` or `->`, or a static field through the name of its class: `ref o.f`,
    `ref p->f`, `ref K.s`;
  - an element of an array: `ref a[i]`.

  In these examples, `x`, `o`, `f`, `p`, `K`, `s`, `a` and `i` are placeholders. Any other expression after `ref` is
  an error, for example a literal (`ref 5`), a call (`ref f()`) or an operator (`ref -x`). `s[i]` of a `str` after
  `ref` is an error as well (section 8.5). Not fixed yet is whether after `ref` may also stand a constant (a local
  constant, a global constant or a field declared with `const`), a dereference `@p` or `p[i]`, where `p` is a
  placeholder for an expression of a pointer type, and one of the allowed forms in parentheses, as in `ref (x)`.
  Section 8.1 says what is not fixed yet for owned arrays and for the elements of a constant owned array.
- **Type.** The type of the argument after `ref` must be exactly `T`; otherwise it is an error. Neither the implicit
  conversions nor the upcasts of section 4.1 apply: an `i64` variable for `&i32` and a `Circle` variable for
  `&Shape`, where `Circle` is a placeholder for a subclass of `Shape`, are errors.
- **`synchronized` and `volatile`.** The type of a reference parameter may contain `synchronized`, `volatile` or both,
  directly after `&` and in the order of section 14.2: `&synchronized i32`, `&volatile i32`,
  `&synchronized volatile i32`. They belong to the type. The argument must be declared with exactly the same of these
  modifiers; otherwise it is an error. This holds in both directions: a `synchronized i32` variable for `&i32` and an
  `i32` variable for `&synchronized i32` are errors. Reads and writes through such a parameter follow section 14.2 as
  reads and writes of the variable of the caller do, with the lock of that variable (section 14.3). A parameter
  without `&` must not be declared `synchronized` or `volatile`; otherwise it is an error.

```
fn add(&synchronized i32 total, i32 step) {
  total += step;                  // one step under the lock of the caller's variable
}

fn reset(&i64 v) {
  v = 0;
}

fn inc(&i32 v) {
  v++;
}

class Account {
  i64 balance = 5;
}

fn useAll(Account a, i32[] values) {
  synchronized i32 sum = 0;
  add(ref sum, 5);                // sum is now 5
  reset(ref a.balance);           // a field after ref, without parentheses
  inc(ref values[0]);             // an array element after ref
}
```

Counterexamples:

```
fn inc(&i32 v) { v++; }
fn show(i32 v) { … }

fn wrong() {
  i32 x = 1;
  i64 w = 2;
  synchronized i32 s = 3;
  inc(x);                         // error: the argument for a reference parameter needs ref
  show(ref x);                    // error: show has no reference parameter
  inc(ref 5);                     // error: a literal after ref
  inc(ref w);                     // error: i64 is not exactly i32
  inc(ref s);                     // error: s is synchronized, the parameter type &i32 is not
}

fn copyOnly(volatile i32 n) { }   // error: a parameter without & cannot be volatile
```

### 13.2 Lambdas
```
lambda i32 (i32 x) { return x * x; }
lambda (&i8 total, i8 step) { total += step; }
```
- A lambda is a function without a name, written where a value is expected. Its return type stands between `lambda`
  and `(`; without it, the lambda returns nothing.
- Every parameter of a lambda has a name, and a lambda with a return type needs a `return` with a value on every
  path; otherwise it is an error. Whether the rules of sections 6.1, 8.1, 8.4, 8.6, 8.7, 8.8 and 9.4 that name a
  function or the body of a function also hold for the body of a lambda is not fixed yet (section 8.8 says the same).
- A lambda gets values only through its parameters. It cannot see the local variables, the local constants, the
  parameters or `this` of the code around it, only global declarations and, when it stands in the body of a class `K`
  or of a subclass of `K` that inherits a static member of `K`, that static member of `K` by its name alone (section
  10.6, *Reaching*; `K` is a placeholder for the name of a class).
- The value of a lambda is a function pointer (13.3).

```
class Limits {
  static i32 max = 10;
  static fn i32 clamp(i32 v) {
    @fn i32 (i32) c = lambda i32 (i32 x) { return x > max ? max : x; };   // max by its name alone
    return c(v);
  }
}

fn outside() {
  i32 local = 1;
  @fn i32 (i32) e = lambda i32 (i32 v) { return v + local; };   // error: the lambda cannot see local
}
```

### 13.3 Function Pointers
```
fn i32 square(i32 x) { return x * x; }

@fn i32 (i32) f = &square;                               // a named function
@fn i32 (i32) g = lambda i32 (i32 x) { return x + 1; };  // a lambda
@fn (&i8, i8) add = lambda (&i8 total, i8 step) { total += step; };

i32 a = f(3);                   // 9
f = g;                          // same type
```
- The type is `@fn`, the return type (if any) and the parameter types without names, with
  `&` before the type of each reference parameter. Section 19.5 says when the parameter types may end with a variable
  type list (`@fn (A...)`). The modifiers `synchronized` and `volatile` of a reference parameter belong to its type
  here as well: `@fn (&synchronized i32)` (section 13.1). A parameter type without `&` in a function pointer type must
  not contain `synchronized` or `volatile`; otherwise it is an error.
- A function pointer is created with `&name` from a named function, with `&(K.m)` from a method (*Methods* below), or
  by a lambda. A function name without `&` is not a value.
- The return type, the number and the types of the parameters, and for each parameter whether it is a
  reference parameter, must be the same in the type of a function pointer and in the function or lambda to which it
  points; otherwise it is an error. For a reference parameter, its modifiers `synchronized` and `volatile` are part of
  its type and must be the same as well.
- **Overloaded functions.** When several functions have the name `f` (section 5.4, `f` is a placeholder for a
  function name), `&f` needs a **target type**: a function pointer type that selects one of them. `&f` then
  selects the function whose return type, whose number and types of parameters and, for each parameter, whether it
  is a reference parameter are those of the target type. When no function with the name `f` has these, it is an
  error. `&f` has a target type only in these places:
  - as the starting value in the declaration of a variable, a constant or a field: the declared type;
  - as the right side `y` of an assignment `x = y;`: the type of `x` (`x` and `y` are placeholders);
  - in `return y;`: the return type of the function;
  - as an argument of a call of a function that is not overloaded, for a parameter whose type contains no type
    parameter (section 0.2): the type of that parameter;
  - as the expression of a cast `cast<T>(&f)` whose `T` is a function pointer type (section 4.1): the type `T`;
  - as an operand of `==` or `!=` whose other operand has a type of its own, that is, the other operand is neither
    `null` nor `&g` where several functions have the name `g` (`g` is a placeholder for a function name): the type
    of the other operand.

  In every other place, `&f` with several functions named `f` is an error. When only one function has the name
  `f`, `&f` has the type of that function. Whether the fourth item also holds for an argument of a method or of a
  constructor that is not overloaded, and for an argument of a call through a function pointer, is not fixed yet.

  Only the functions that are visible at the place of `&f` (section 12.2; a `protected` function in every module of
  its package) count as functions with the name `f` in this section; the same holds for `&g` in the last item. A
  function that is not visible at the place of `&f` is not one of several functions with the name `f`, and `&f`
  never selects it. For the fourth item, the called function is overloaded only when several functions with its
  name are visible at the place of the call; a function with that name that is not visible there does not count
  (section 5.4, *Selecting the function of a call*). The second example below shows both.

```
fn i32 twice(i32 x) { return x * 2; }
fn i64 twice(i64 x) { return x * 2; }
fn i32 apply(@fn i32 (i32) g, i32 v) { return g(v); }
fn run(@fn i32 (i32) g) { … }
fn run(@fn i64 (i64) g) { … }

@fn i32 (i32) a = &twice;                          // the declared type selects twice(i32 x)
@fn i64 (i64) b = cast<@fn i64 (i64)>(&twice);     // the cast selects twice(i64 x)
i32 c = apply(&twice, 3);                          // apply is not overloaded: twice(i32 x)
bool d = a == &twice;                              // the type of a selects twice(i32 x)

@fn f64 (f64) e = &twice;                          // error: no twice has the type @fn f64 (f64)
run(&twice);                                       // error: run is overloaded, so &twice has no target type
bool h = &twice == &twice;                         // error: neither operand has a type of its own
```

Functions that are not visible at the place of `&f` or of a call:

```
// module util
export fn i64 f(i64 n) { return n; }                    // visible in every module (section 12.2)
fn i32 f(i32 n) { return n; }                           // no modifier: visible only in the module util
export fn i64 apply(@fn i64 (i64) g) { return g(1); }   // visible in every module
fn i64 apply(@fn i32 (i32) g) { return 2; }             // no modifier: visible only in the module util

fn i64 inside() {
  @fn i32 (i32) p = &f;                 // both f count here: the declared type selects f(i32 n)
  i64 a = apply(&f);                    // error: both apply count here, so &f has no target type
  return 0;
}

// module main
fn i64 twice(i64 x) { return x * 2; }
fn i32 twice(i32 x) { return x * 2; }
fn i64 use(@fn i64 (i64) g) { return g(1); }
fn i64 use(i32 x) { return 0; }         // use is overloaded here

fn i64 outside() {
  i64 s = use(&(util.f));               // f(i64 n), the only f visible here: use(@fn i64 (i64) g)
  i64 r = util.apply(&twice);           // apply is not overloaded here: twice(i64 x)
  @fn i32 (i32) q = &(util.f);          // error: f(i32 n) is not visible here; &(util.f) is @fn i64 (i64)
  return s + r;
}
```

In this example, the two modules are separate files; `util` is the imported module `util` (section 12.3). In the
module `main`, only `f(i64 n)` and `apply(@fn i64 (i64) g)` of the module `util` are visible. `&(util.f)` therefore
has the type `@fn i64 (i64)` of `f(i64 n)`, and the call `use(&(util.f))` selects `use(@fn i64 (i64) g)`
(section 5.4, step 1). `util.apply` is not overloaded in the module `main`, so `&twice` gets the target type
`@fn i64 (i64)` and selects `twice(i64 x)`. In the module `util`, both `f` and both `apply` count.

- **Calls.** Every expression of a function pointer type may be called, with the arguments for the parameters of its
  type in parentheses after it: `f(3)`, `handlers[i](3)`, `make()(3)` and `o.cb(3)`, where `handlers` is a placeholder
  for an array of function pointers, `make` for a function that returns a function pointer and `cb` for a field of a
  function pointer type of the object `o`. The arguments follow the same rules as for a call of a function: an
  argument for a reference parameter is written with `ref` (section 13.1). `(@f)(3)` is an error: the operand of `@`
  must have a pointer type (section 9.1), and a function pointer is not a pointer (section 0.2). Because a field and
  a method with the same name in one class are an error (section 10.1), `o.cb(3)` names either a field or a method.
- `null` fits every function pointer type; the null warnings of 9.4 apply. What a call through a function pointer
  that is `null` does is not fixed yet. There is no arithmetic on function pointers.
- **Methods.** `&(K.m)`, where `K` is a placeholder for the name of a class or of an interface and `m` for the name of
  a method of `K`, gives a pointer to the method `m`:
  - For an instance method `m`, the first parameter of the pointer has the type `K`, and the parameters of `m` follow
    it: with `fn i32 m(i32 x)`, the pointer has the type `@fn i32 (K, i32)`. A call through it takes the object as its
    first argument and runs the method that a call of `m` through an expression of type `K` runs for that object
    (section 10.3, *Calls*, and section 10.5); what these sections leave open stays open for such a call.
  - For a static method `m`, the pointer has no parameter for an object: with `static fn i32 m(i32 x)`, the pointer
    has the type `@fn i32 (i32)`.
  - `&(o.m)`, where `o` is a placeholder for an expression whose value is an object, is an error: there is no
    function pointer that is bound to an object.
  - `&(K.m)` with an instance method `m` is the only place where an instance member is reached through the name of a
    class or of an interface (section 10.6). The operand of `&` stands in parentheses (section 7.2): `&K.m` is an
    error.
  - When `K` is a generic class or a generic interface, `K` is written as a binding (section 19.2), as in
    `&(Box<i32>.get)`, where `Box` and `get` are placeholders.

  Not fixed yet is what `&(K.m)` gives when `K` has several methods with the name `m` (whether `&(K.m)` then needs a
  target type, as `&f` above does, or is an error), what `&f` and `&(K.m)` give when `f` is a generic function or `m`
  a generic method (section 19.3), and what a call through a pointer to an instance method does when its first
  argument is `null`. Section 10.6 (*Terms*) says what is not fixed yet about `&(K.m)` and the initialization of `K`.

```
class Shape {
  fn f64 area() { return 0.0; }
  static fn Shape unit() { return new Shape(); }
}

class Square extends Shape {
  f64 side = 2.0;
  override fn f64 area() { return side * side; }
}

fn f64 measure() {
  @fn f64 (Shape) a = &(Shape.area);      // the object is the first parameter
  @fn Shape () u = &(Shape.unit);         // a static method: no parameter for an object
  Shape s = new Square();
  return a(s);                            // 4.0: the method area of the class Square
}

fn wrongPointers(Shape s) {
  @fn f64 () b = &(s.area);               // error: no pointer bound to an object
  @fn f64 (Shape) c = &Shape.area;        // error: the operand of & needs parentheses
  @fn f64 (Shape) d = &(Shape.area);
  f64 e = (@d)(s);                        // error: d is a function pointer, not a pointer
}
```

## 14. Threads and Synchronization

### 14.1 Starting Threads
Threads are started through the standard library, with a function pointer and the arguments for its parameters,
written as in a call through the function pointer: an argument for a reference parameter is written with `ref`
(section 13.1). The thread runs the function to which the pointer points, with these arguments. `new Thread(…)` is
possible through generics (section 19): the arguments give the type arguments, so `Thread t = new Thread(…);` needs no
type argument list (section 19.2).
```
fn twice(&i32 result, i32 n) {
  result = n * 2;
}

fn i32 compute() {
  i32 result;                     // no starting value: the thread writes it first
  Thread t = new Thread(&twice, ref result, 5);
  t.join();                       // waits until the thread has ended
  return result;                  // 10: the result comes back through the reference parameter
}

fn i32 withLambda() {
  i32 total;
  Thread u = new Thread(lambda (&i32 counter, i32 step) { counter = step; }, ref total, 5);
  u.join();
  return total;                   // 5
}
```
- **Results.** A thread gives its results back through reference parameters: it writes them to the variables of the
  caller (section 13.1). `t.join()`, where `t` is a placeholder for a `Thread`, waits until the thread `t` has ended.
  After `t.join()` has returned, the writes that `t` performed to a variable that it got as the argument for a
  reference parameter are ordered before every read and write of that variable that the thread which called
  `t.join()` performs afterwards (section 14.4): such a read gives the value that `t` wrote last, unless another thread
  has written to the variable in between.
- Whether `new Thread(…)` and `t.join()` also order other reads and writes is not fixed yet (section 14.4), apart from
  the case of section 10.6 (*Writing without a use*).
- What holds when a thread reads or writes, through a reference parameter, a variable that no longer exists, for
  example a local variable of a function that has returned without waiting for the thread with `join()`, is not fixed
  yet.
- When a thread cannot be started, the program stops with a runtime error (section 0.2, case 3).

The exact API of the standard library is not specified yet (section 18).

When a thread uses a class while another thread initializes it, it waits until the initialization has ended, unless
the class is declared with `unsynced`; section 10.6 (*Other threads* and *unsynced*) says the details, also what holds
for threads that wait for each other in a circle.

### 14.2 synchronized and volatile Variables
| Declaration                   | Reading                      | Writing, `++`, `+=`           |
|-------------------------------|------------------------------|-------------------------------|
| `i32 x`                       | unprotected                  | unprotected                   |
| `volatile i32 x`              | visible, without a lock      | visible, without a lock       |
| `synchronized i32 x`          | under the lock               | under the lock                |
| `synchronized volatile i32 x` | visible, without a lock      | under the lock                |

- **Read and write.** In section 14, a variable is **written** when it is the left side of an assignment or of a
  compound assignment or the operand of `++` or `--` (section 6), in any form in which it may stand there, for example
  by its name, as a field reached with `.` or `->`, through a pointer or through a reference parameter. The left side
  of a compound assignment and the operand of `++` and `--` are also read, before they are written. Every other use of
  its value is a **read**. Whether the computation of the starting value of a declaration counts as a write is not
  fixed yet (section 14.4), apart from the case that section 10.6 (*Writing without a use*, third item) fixes.
- `synchronized` and `volatile` may stand before the declaration of a local variable and of a field (an instance field
  or a static field), and after `&` in the type of a reference parameter (section 13.1). `synchronized` may also stand
  before a method that is declared with a body in a class (section 14.5); section 14.5 also says what is not fixed
  yet about a method without a body and about a default method. `volatile` before a method, and each of them before a
  function, a constant and a parameter without `&`, are errors. When both are used, the order is
  `synchronized volatile`. Each of them written twice, as in `synchronized synchronized i32 x = 0;`, is an error
  (section 10.8; `x` is a placeholder); whether another order is an error is not fixed yet (section 10.8). Before a
  declaration that this item does not name, for example before a constructor, each of them is an error (section
  10.8), apart from the cases that section 14.5 leaves open.
- Every variable has its own lock: a local variable one, a field one per object, a static field one per class. A
  reference parameter has no lock of its own: it uses the lock of the variable of the caller (section 14.3).
- **synchronized:** every single read and every single write takes the lock of the variable. `x++`, `x += 1` and the
  other compound assignments are one step that no other thread can interrupt.
- **volatile:** every read sees the latest value written by any thread. Everything a thread wrote before writing a
  `volatile` variable is visible to another thread once it has read that value. `++`, `--` and the compound
  assignments are allowed, but they are not one step: they read the variable and then write it, and another thread
  can write in between. Two writes of two threads to the same `volatile` variable without a fixed order, also by `++`,
  are a data race (section 14.4) when the variable is not also declared `synchronized`.
- **synchronized volatile:** reads see the latest value without taking the lock; writes,
  `++` and `+=` take the lock.

```
class Status {
  volatile bool done = false;
  volatile i32 hits = 0;
  synchronized i32 count = 0;
}

fn worker(Status s) {
  s.done = true;                  // a read of done by another thread without a fixed order: no data race
  s.count++;                      // one step under the lock
  s.hits++;                       // undefined behaviour when another thread runs worker without a fixed order
}
```

When another thread runs `worker` with the same object without a fixed order, `s.done = true;` is a data race as
well: two writes of a `volatile` variable (section 14.4).

A method may be declared with `synchronized` (section 14.5):

```
class Meter {
  i32 value = 0;
  synchronized fn add(i32 n) { value += n; }   // a synchronized method
}
```

Counterexamples:

```
synchronized fn f() { }           // error: synchronized before a function
fn g(volatile i32 n) { }          // error: volatile before a parameter without &
fn h() {
  volatile const i32 LIMIT = 10;  // error: volatile before a constant
}
class Gauge {
  i32 value = 0;
  volatile fn i32 read() { return value; }   // error: volatile before a method
  synchronized synchronized i32 total = 0;   // error: synchronized written twice
}
```

### 14.3 synchronized Blocks
```
synchronized (from.balance, to.balance) {
  if (from.balance >= amount) {
    from.balance -= amount;
    to.balance += amount;
  }
}
```
- A block locks one or more variables: local variables, parameters, fields or static fields of any type, whether they
  are declared `synchronized` or not. A field may be named by its name alone, reached with `.` or `->`, or, for a
  static field, through the name of its class. A block may also lock a named lock of its class (section 14.5) by its
  name alone, as in `synchronized (money) { … }` (`money` is a placeholder). Apart from these and the forms of a named
  lock that section 14.5 leaves open, anything in the parentheses is an error, for example an expression such as
  `x + 1`, a literal, the name of a function, an array element `a[i]` or a dereference `@p`, where `x`, `a`, `i` and
  `p` are placeholders. Whether a constant (a local constant, a global constant or a field declared with `const`) may
  stand there is not fixed yet.
- A lock is held by at most one thread at a time. A thread that wants a lock that another thread holds waits until
  that thread has released it.
- A `synchronized` block uses the same lock as the automatic locking of a `synchronized` variable (section 14.2).
- When `a` is a reference parameter, `synchronized (a)` locks the variable of the caller for which `a` stands: it takes
  the same lock as `synchronized (x)` in the caller, where `a` and `x` are placeholders and `x` is that variable.
- All locks that one block or one call of a method takes (the locks of variables, and the named locks and method locks
  of section 14.5) are always taken in one fixed order that is the same for the whole program, whatever order they are
  written in. Two blocks or calls that take the same locks can therefore never wait for each other in a circle.
- A thread may take a lock again that it already holds (reentrant): the lock of a variable, a named lock or a method
  lock (section 14.5).
- The locks are released on every way out of the block: its end, `return`, `break`, `continue` and `goto`. A `goto`
  cannot jump into a `synchronized` block (section 6.1). Section 6.3 says what is not fixed yet about `defer` in a
  `synchronized` block.

```
fn lockCallers(&i32 a) {
  synchronized (a) {              // locks the variable of the caller
    a++;
  }
}

fn leave(i32 n) {
  i32 plain = 0;
  synchronized (plain) {
    if (n > 0) {
      goto done;                  // allowed: out of the block, the lock is released
    }
    plain++;
  }
done:
}
```

Counterexamples:

```
fn wrongLocks(i32 x, i32[] a) {
  synchronized (x + 1) { }        // error: an expression cannot be locked
  synchronized (a[0]) { }         // error: an array element cannot be locked
  goto inside;                    // error: a goto into a synchronized block
  synchronized (x) {
inside:
    x++;
  }
}
```

### 14.4 Data Races
A **data race** happens when two threads read or write the same variable without a fixed order, at least one of the
two writes it (section 14.2, *Read and write*), the variable is not declared `synchronized`, not both of them stand
in `synchronized` blocks that lock this variable (section 14.3; section 14.5 says when the body of a method counts as
such a block), and not both of them happen while their threads hold the same method lock or the same named lock
(section 14.5). For a variable that is declared `volatile` and not `synchronized`, it is a data race only when both of
them write it. A data race is undefined behaviour.

- The order of a read or write of one thread and a read or write of another thread is fixed in these cases:
  - section 14.1 (*Results*): the writes of a thread `t` to a variable that it got as the argument for a reference
    parameter come before the reads and writes of that variable after `t.join()`;
  - section 10.6 (*Other threads*): what *Waiting* says about the values of the static fields of a class when its
    initialization ends, and what *Writing without a use* says about a write of another thread that the same thread
    waits for with `join()`.
- Not fixed yet is whether the order is fixed in other cases as well, apart from the cases of section 10.6:
  - everything that a thread does before `new Thread(…)` and everything that the new thread does;
  - everything that a thread `t` does and everything that the thread which called `t.join()` does after `t.join()`
    has returned, for variables other than those of its reference parameters;
  - a write of a thread before it writes a `volatile` variable and a read of another thread after it has read that
    value (section 14.2);
  - a write of a thread before it releases the lock of a variable (section 14.3) or before it writes a `synchronized`
    variable, and a read or write of another thread after it has taken the same lock;
  - a write of a thread before it releases a method lock or a named lock (section 14.5), and a read or write of another
    thread after it has taken the same lock.
- Not fixed yet is also whether the computation of the starting value of a declaration counts as a write (apart from
  the case of section 10.6, *Writing without a use*), and whether two reads or writes of the same element of an array
  count as reads or writes of the same variable.

```
fn addTo(&i32 total, i32 n) {
  total += n;
}

fn addLocked(&synchronized i32 total, i32 n) {
  total += n;
}

fn races() {
  i32 plain = 0;
  Thread a = new Thread(&addTo, ref plain, 1);
  Thread b = new Thread(&addTo, ref plain, 1);  // undefined behaviour: a and b both write plain without a fixed order
  synchronized i32 safe = 0;
  Thread c = new Thread(&addLocked, ref safe, 1);
  Thread d = new Thread(&addLocked, ref safe, 1);  // no data race: safe is synchronized
  a.join();
  b.join();
  c.join();
  d.join();
}
```

### 14.5 synchronized Methods and Named Locks
```
class Account {
  threadlocker money;                                   // a named lock, not a value
  i64 balance = 0;
  i64 limit = 100;

  synchronized fn deposit(i64 n) { balance += n; }      // the method lock of deposit
  synchronized<money> fn withdraw(i64 n) { balance -= n; }
  synchronized<balance, limit> fn reset() { balance = 0; limit = 100; }
  synchronized<this> fn audit() { … }                   // locks balance and limit
  synchronized<this+> fn auditAll() { … }
}
```

In this example, `…` stands for any statements. The methods of this example take different locks, so they do not all
wait for each other (see the clarification below).

- **Method lock.** A method that is declared with `synchronized` without a lock list has a **method lock** of its
  own: an instance method one per object, a static method one for its class. Before its body runs, each call takes
  the method lock of the method for the object for which it runs (for a static method: for its class). Two calls of
  the same method for the same object therefore wait for each other; `a.deposit(5)` and `b.deposit(7)` for two
  objects `a` and `b` (placeholders) do not. Two different methods never share a method lock.
- **Named locks.** `threadlocker L1, L2;`, where `L1` and `L2` are placeholders for names, declares one or more
  **named locks**. A named lock declared without `static` exists once per object, one declared with `static` once for
  its class. `threadlocker` may stand only directly in the body of a class; at the top level, in an interface and in a
  body it is an error. A named lock is not a value: its name may stand only in a lock list (next item) and in the
  parentheses of a `synchronized` block (section 14.3); anywhere else it is an error, for example `i64 x = money;`.
  Its name alone stands for the named lock of the object for which the method runs, or, for a named lock declared
  with `static`, for that of its class. A named lock declared without `static` in a static method is an error, as an
  instance field is (section 10.6).
- **Lock list.** After `synchronized` before a method, a **lock list** may stand: `<`, one or more entries separated
  by `,`, and `>`. An entry is the name of a named lock that the class declares, the name of a field that the class
  declares or inherits (section 10.3), `this` or `this+`, and one list may mix them; the list *Not fixed yet* below
  names further forms that are not fixed yet. A name that is neither the name of a named lock nor the name of a field
  of the class nor the name of a parameter of the method is an error. Before its body runs, each call of a method with
  a lock list takes exactly the locks that the list names, and no method lock:
  - for a named lock, that named lock (previous item);
  - for a field, the lock of that field (section 14.2) of the object for which the method runs, or, for a static
    field, of its class: the method behaves as if `synchronized (f)` (section 14.3) stood around its body, where `f`
    is a placeholder for the field;
  - for `this`, the locks of all instance fields of that object that the class of the method declares, except the
    fields declared with `const`; static fields and named locks do not belong to them. The method behaves as if
    `synchronized (f1, f2, …)` with all these fields stood around its body;
  - for `this+`, the locks that `this` takes and the locks of the fields that the class inherits from its
    superclasses (section 10.3), with the limits that the list *Not fixed yet* below names.

  `this` and `this+` in a static method are errors, and so is an instance field in the lock list of a static method.
- **Taking and releasing.** All locks that one call takes are taken in the fixed order of section 14.3. They are
  released on every way out of the method: the end of its body and `return`. A thread may take a lock again that it
  already holds (section 14.3), also a method lock: a `synchronized` method that calls itself does not wait for
  itself. The list *Not fixed yet* below names what is not fixed yet about the pending deferred statements of the body
  (section 6.3).
- **Data races.** Section 14.4 says that two reads or writes that both happen while their threads hold the same
  method lock or the same named lock are no data race.

**Clarification:** Every `synchronized` method has its own method lock. In the class below, `a.deposit(5)` and
`a.withdraw(7)` for the same object `a` do not wait for each other, and both write `balance`: when two threads make
these calls without a fixed order, that is a data race (section 14.4), and the behaviour is undefined. A lock list
`<balance>` before both methods, or a named lock that both lock lists name, avoids it. Two calls `a.deposit(5)` and
`a.deposit(7)` wait for each other.

```
class Account {
  i64 balance = 0;
  synchronized fn deposit(i64 n) { balance += n; }
  synchronized fn withdraw(i64 n) { balance -= n; }
}
```

Not fixed yet is
- whether two calls of a method wait for each other when its lock list takes no lock, for example
  `synchronized<this>` in a class whose instance fields are all declared with `const`;
- whether a method that overrides a `synchronized` method (section 10.3) takes locks when it is not declared with
  `synchronized` itself, and which ones;
- whether a call through a function pointer `&(K.m)` (section 13.3) to a `synchronized` method takes its locks;
- where `synchronized` with a lock list stands among the modifiers (section 10.8);
- whether `this+` also takes the locks of the fields of the superclasses that are declared with `const`, of their
  static fields and of their named locks, and whether it takes the locks of the fields of a superclass that are not
  visible in the class (section 10.2) and therefore not inherited in the sense of section 10.3;
- what else may stand in a lock list, and, for a named lock, in the parentheses of a `synchronized` block: for example
  `this.balance`, a field or a named lock of another object such as `other.money` (`other` is a placeholder for a
  parameter), a parameter, or a static field or a named lock of another class; and what a name in a lock list stands
  for when a parameter of the method has the same name;
- whether a named lock may have a modifier of section 10.2, whether a subclass inherits it and may name it, and
  whether a named lock may have the name of a field, of a method or of another named lock of its class, also of an
  inherited one;
- whether `synchronized`, with or without a lock list, may stand before a method without a body (an abstract method,
  section 10.4, or a method of an interface, section 10.5) and before a default method (section 10.5);
- whether a lock list may stand after `synchronized` before a declaration other than a method, for example before a
  field;
- whether the pending deferred statements of the body (section 6.3) run before or after the locks that the call takes
  are released, for example in the class `Account` at the beginning of this section with a further field
  `i64 calls = 0;` and the methods `synchronized fn close() { defer calls += 1; balance = 0; }`,
  `synchronized<money> fn pay(i64 n) { defer calls += 1; balance -= n; }` and
  `synchronized<calls> fn count() { defer calls += 1; }`.

Counterexamples:

```
threadlocker outside;                                    // error: only in the body of a class

class Wrong {
  threadlocker money;
  i64 balance = 0;
  static i64 count = 0;

  static synchronized<this> fn total() { count++; }      // error: this in a static method
  synchronized<nothing> fn f() { }                       // error: nothing is neither a field nor a named lock
  synchronized<> fn g() { }                              // error: an empty lock list
  fn h() {
    i64 x = money;                                       // error: a named lock is not a value
  }
}
```

## 15. Native Libraries

i++ programs can call functions from native dynamic libraries (`.dll`, `.so`, `.dylib`). A `DLL_PATH` declaration
names a library for the linker, and an `import_from` declaration binds one symbol of that library as a module function
or a `static` method of a class.

- **`DLL_PATH` declarations.** A `DLL_PATH` declaration has the form `DLL_PATH name = "path";`, where `name` is a
  placeholder for an identifier (section 2.2) and `path` is a placeholder for a library path. After preprocessing
  (section 16), `"path"` must be a regular string literal of type `str` of the form `"…"` (not `u8"…"` and not a text
  block, section 2.7); otherwise it is an error. In particular, the preprocessor directives `#target(…)` and `#arch(…)`
  (section 16.3) may produce `"path"` when their selected branch yields a single regular string literal `"…"` of type
  `str`.
  - `name` must always stand before `=`; omitting `name` (such as `DLL_PATH = #target(…);`) is an error.
  - **Clarification:** When `#target(…)` or `#arch(…)` is used after `=`, any non-selected branch is dropped during
    preprocessing and its tokens are not checked by this section, as long as they are valid tokens (section 16.3);
    otherwise it is an error.
  - A `DLL_PATH` declaration must stand at the top level of a module (section 5.1) after all `import` declarations
    (section 12.3); otherwise it is an error.
  - A visibility modifier (`protected`, `export`) or any other modifier must not stand before `DLL_PATH` (section
    10.8); otherwise it is an error.
  - `name` only names the library for `import_from` and the linker; it is not a value and must not be used in
    expressions or types; otherwise it is an error.
  - Each `name` must be declared at most once per module; a second `DLL_PATH` with the same `name` in the same module
    is an error on the line of the second `DLL_PATH`.
  - **Clarification:** Here, the *name* of a `DLL_PATH` declaration means only the identifier before `=`, such as
    `kernel32` in `DLL_PATH kernel32 = "kernel32.dll";`, not the string `"path"`.
- **System libraries vs. folder libraries.** The path is the value of the regular string literal `"path"` of type
  `str` (`"…"`, not `u8"…"` and not a text block, section 2.7). Both `/` and `\` may separate folders in that value.
  - **Clarification:** In the source text, `\` begins an escape sequence (section 2.8). Write `\\` for a single
    `\` in the value, as in `"native\\imaging.dll"`.
  - If the path contains no `/` and no `\`, it names a **system library** (for example `"kernel32.dll"`). At compile
    time, the compiler neither checks that the file exists nor checks its export table, and does not copy it next to
    the executable file; the operating system searches for it when the program starts.
  - If the path contains `/` or `\`, it names a **folder library**:
    - An absolute path is used as written; a relative path is resolved relative to the source folder (sections 0.2 and
      12.1), not relative to the folder of the module that declares it.
    - The file at that path must exist at compile time, even when no executable file is produced; otherwise it is an
      error on the line of the `DLL_PATH` declaration.
    - When the translated program can use at least one `import_from` symbol of that library (*Usable symbols and
      libraries* in this section), the library file is copied next to the executable file, and the executable's
      import table contains only its file name (without its folder).
  - If the paths in two `DLL_PATH` declarations resolve to the same file, they name one folder library, even in
    different modules. For example, `"native/imaging.dll"` and `"native\\imaging.dll"` name the same file. When the
    compiler copies that file, it copies it only once.
  - Whether "resolve to the same file" is determined by normalized path text or by file-system identity
    (for example, in the presence of case differences on a case-sensitive host or symbolic links)
    *is not fixed yet*.
  - Two folder libraries are different files after path resolution. If they have the same file name (compared
    without case), it is an error on the line of the second `DLL_PATH` declaration.
  - A folder library with the same file name (compared without case) as any system library declared in the program
    or imported by the runtime (for example `"kernel32.dll"`) is an error on the line of the folder library's
    `DLL_PATH` declaration.
  - Not fixed yet is whether a `DLL_PATH` declaration may stand below an `import_from` declaration that names it, and
    which of two declarations in different modules counts as the second when two folder libraries have the same file
    name.
- **`import_from` declarations.** An `import_from` declaration has the form `import_from library.Symbol as …;`, where
  `library` and `Symbol` are placeholders for identifiers.
  - `library` must be a `DLL_PATH` name declared in the same module (subject to the open question in *System
    libraries vs. folder libraries* in this section when `DLL_PATH` stands below `import_from`); otherwise it is an
    error on the line of `import_from`.
  - `Symbol` is the exact name of the exported function in the native library.
  - Whether `import_from` may bind the same `Symbol` of the same library (or of two `DLL_PATH` declarations
    naming the same system library) more than once—under the same or different names or signatures, or in the
    same or different modules—*is not fixed yet*.
    (The error of section 5.4 for two functions with the same name and the same parameter types, and the
    corresponding rule of section 10.1 for methods of a class, hold regardless.)
  - After `as` follows a complete signature without a body: optional visibility (`protected` or `export`), optional
    return type, the i++ name, named parameters in `(…)`, and `;`. To keep the original name, write `Symbol` again
    after `as`.
  - At the **top level** of a module (section 5.1), `import_from` declares a function of that module. `protected` or
    `export` after `as` sets its visibility under section 12.2. It participates in overloading (section 5.4) and, when
    visible, may be imported singly (`import X from …;`) or re-exported (`export import X from …;`), where `X`
    is a placeholder for the function's name, under section 12.3 (what section 12.3 leaves open for overloaded
    functions in single-declaration imports holds here as well).
  - Inside a **class**, `import_from` declares a `static` method of that class (section 10.6). `protected` or `export`
    after `as` sets its visibility under section 10.2. It is reached as section 10.6 says for a static method;
    calling it through an object is an error (section 10.6).
  - `import_from` inside a function, constructor, destructor, lambda, or `interface` (section 10.5) is an error.
  - **Clarification:** An `import_from` declaration is not a method declaration for the modifier list in section
    10.8. A visibility modifier (`protected` or `export`) may stand only after `as`. Any modifier before
    `import_from` or any other modifier after `as` is an error.
- **Export-table check.** For a folder library, `Symbol` must exist in the library's export table at compile time;
  otherwise it is an error on the line of the `import_from` declaration. For a system library, the compiler never checks
  the export table at compile time.
- **Usable symbols and libraries.** An `import_from` symbol counts as **usable** when it is called or its address is
  taken with `&` (section 13.3) anywhere in the translated program, even at a place that is never reached at runtime.
  - The executable's import table contains only the usable `import_from` symbols and their libraries. A library without
    any usable symbol is neither imported nor copied next to the executable file.
  - **Clarification:** The existence check for folder libraries and both file-name checks (folder against folder,
    folder against every system library declared in the program or imported by the runtime) apply regardless of
    whether either library has a usable symbol.
  - If an imported library or symbol is missing when the program starts, what happens is unspecified.
- **Signatures and writes.**
  - Calls of a function bound with `import_from` on Windows x64 use the Windows x64 calling convention.
    The compiler cannot check that the signature after `as` matches the function in the library. A wrong return
    type, parameter type, parameter count, or calling convention is undefined behaviour.
  - When a module outside the standard library calls a function bound with `import_from` and a write that this function
    performs fails, that is not a runtime error (section 0.2, *runtime error*, third clarification): the program gets
    the return value of that function.

```
DLL_PATH kernel32 = "kernel32.dll";                        // system library: not copied, export table not checked
DLL_PATH imaging = "native/imaging.dll";                   // folder library: relative to source folder

import_from kernel32.GetCurrentProcessId as export u32 currentPid();
import_from kernel32.GetLastError as u32 lastError();      // module-only function

export class KernelServices {
  import_from kernel32.Sleep as protected sleep(u32 milliseconds);
  import_from kernel32.GetTickCount64 as export u64 GetTickCount64();  // keeps the original name
  import_from imaging.blur as i32 blur(@u8 pixels, i32 width, i32 height);
}

fn useNative() {
  u32 pid = currentPid();
  @fn u32 () pidFn = &currentPid;                          // taking & counts as usable
  @fn u64 () ticksFn = &(KernelServices.GetTickCount64);   // static method pointer (section 13.3)
  KernelServices.sleep(10);
  u64 ticks = KernelServices.GetTickCount64();
  i32 result = badBeep(440, 10);                           // undefined behaviour: wrong first parameter type
}

import_from kernel32.Beep as i32 badBeep(i64 wrongType, u32 duration);
```

Note: `native/imaging.dll` and `native/kernel32.dll` exist in the source folder. `native/imaging.dll` exports `blur`.

Counterexamples:

```
// separate module
DLL_PATH kernel32 = "kernel32.dll";
DLL_PATH duplicate = "first.dll";
DLL_PATH duplicate = "other.dll";                          // error: duplicate DLL_PATH name in the same module
DLL_PATH missing = "native/missing.dll";                   // error: folder library does not exist at compile time
DLL_PATH shadow = "native/kernel32.dll";                   // error: conflicts with system library kernel32.dll

export DLL_PATH user32 = "user32.dll";                     // error: visibility modifier before DLL_PATH
const i32 OK = 1;
export import_from kernel32.Beep as i32 beep(u32 f, u32 d); // error: modifier before import_from
const i32 NEXT = 2;
DLL_PATH bytes = u8"user32.dll";                           // error: the literal has type u8[]
const i32 LAST = 3;
import_from missingLib.Foo as fnFoo();                     // error: missingLib is not declared with DLL_PATH

DLL_PATH = #target(win: "a.dll", unix: "b.so");          // error: missing library name before =
const i32 SEP = 4;
DLL_PATH u8Sel = #target(win: u8"a.dll", unix: "b.so");    // error: selected branch yields u8"…" for Target = win

interface BadNative {
  import_from kernel32.GetLastError as u32 lastError();    // error: import_from is not allowed in an interface
}

class KernelServices {
  import_from kernel32.SetLastError as setErr(u32 code);
}

fn inside(KernelServices ks) {
  DLL_PATH local = "user32.dll";                           // error: DLL_PATH must stand at the top level
  i32 ok = 1;
  import_from kernel32.GetTickCount as u32 localTicks();   // error: import_from must not stand in a function
  ks.setErr(10);                                           // error: setErr is static, call KernelServices.setErr(10)
  i64 x = kernel32;                                        // error: a DLL_PATH name is not a value
}
```

## 16. Preprocessor

### 16.1 Directives

A **directive** begins with a directive name (section 2.10), such as `#define`, `#switch-start`, `#target`, or `#arch`.
There are two kinds of directives: **inline directives** (`#target` and `#arch`) and **line directives** (every other
directive in the table of section 2.10).

- A **line directive** must be the first token on its line; otherwise it is an error.
  - Spaces (U+0020) and comments (section 2.1) may stand before a line directive on its line, including a block
    comment that begins on an earlier line and ends before the directive name on that line (section 2.1, second
    clarification).
  - Not fixed yet is whether tabs (U+0009) may stand before a line directive on its line.
  - A line directive ends at the end of its line, including a line break inside a block comment that began on that line
    (section 2.1, second clarification), unless it is continued with `\`:
    - If `\` stands as the last character of a line directive directly before a line break (with no space, tab, or
      comment after `\`), the next line continues that directive, and the line break counts as whitespace between
      tokens. This holds for every line directive.
    - If any character other than a line break (such as whitespace, a comment, or another token) follows `\` on a
      directive line, that `\` does not continue the directive and is an error (section 2). Outside comments, character
      literals, regular string literals, text blocks, the line-continuation position at the end of a line of a line
      directive, and the case inside an inline directive that is not fixed yet below, `\` is an error (section 2).
    - **Clarification:** Every character of a comment is ignored (section 2.1), so a `\` inside a line comment or a
      block comment never continues a directive.
- An **inline directive** (`#target` or `#arch`, section 16.3) may stand at any token position in source code outside a
  line directive (at the start of a line or after other tokens) and ends at its closing `)`. It may appear multiple
  times on the same line.
  - Whether an inline directive may stand inside a line directive (such as `#ifdef`, `#case`, `#switch-start`,
    `#define`, or `#error`), whether an inline directive may span multiple lines (with `\` or without `\`), and what
    happens if a block comment inside an inline directive contains a line break *is not fixed yet*.
- The preprocessor operates on tokens (section 2), not on raw text: nothing is replaced inside character literals,
  string literals, text blocks, comments, or inside longer identifiers.

```
/* comment before directive */ #define A 1
#define SUM (1 + \
  2)                                   // continued across lines: SUM becomes (1 + 2)
#define /* comment inside */ B 2
const i32 MODE = #arch(x86_64: 0, aarch64: 1) + #target(win: 0, unix: 2);

#define ONE 1 /* line break in comment
  */ const i32 TWO = ONE + 1;          // directive ends at the line break inside the comment
```

Counterexamples:

```
fn wrongDirectives() {
  i32 c = 1; #define LATE 2            // error: a line directive must be the first token on its line
  i32 k = 1 \ 2;                       // error: \ outside a line directive continuation, comment, or literal
}

#define BAD_SPACE 1 \ 2                      // error: space and 2 after \ on directive line
#define BAD_COMMENT 1 \ // note            // error: space and comment after \ on directive line
```

### 16.2 Target Information

The compiler provides **target information** (`Target` and `Arch`) for the target it compiles for. `Target` and `Arch`
are the only preprocessor names shared across the whole program.

| Name     | Values                                                     |
|----------|------------------------------------------------------------|
| `Target` | `win`, `linux`, `macos`; `unix` matches `linux` and `macos` |
| `Arch`   | `x86_64`, `aarch64`                                        |

- `Target` and `Arch` must not be defined with `#define` or undefined with `#undef`; otherwise it is an error.
- `#ifdef Target`, `#ifdef Arch`, `#ifndef Target`, and `#ifndef Arch` are errors. Target information is queried only
  with `#switch-start`, `#target`, or `#arch` (section 16.3).

Counterexamples:

```
#define Target 1                       // error: Target cannot be defined
#undef Arch                            // error: Arch cannot be undefined
#ifdef Target                          // error: use #switch-start Target, #target, or #arch instead
#endif
#ifndef Arch                           // error: use #switch-start Arch, #target, or #arch instead
#endif
```

### 16.3 `#switch`, `#target`, and `#arch`

**Block switch (`#switch-start`).**

```
#switch-start Target
#case(win)
DLL_PATH system = "kernel32.dll";
#case(unix)
DLL_PATH system = "libc.so.6";
#default
#error "unsupported target"
#switch-end
```

- `#switch-start NAME`, where `NAME` is a placeholder, opens a target switch. `NAME` must be `Target` or `Arch`;
  otherwise it is an error.
- Each `#case(VALUE)`, where `VALUE` is a placeholder, must name a value from the table in section 16.2 that
  belongs to that target information, and must not repeat a value already used in the same `#switch-start`;
  otherwise it is an error.
- `#default` is optional and must appear at most once per `#switch-start`; otherwise it is an error.
- Whether a `#case` or `#default` branch may contain another `#switch-start` *is not fixed yet*.
- Whether any tokens may stand between the opening `#switch-start` directive and the first `#case` or `#default`
  *is not fixed yet*. Whitespace and comments do not count as tokens (section 2.1).
- Whether an `#ifdef` or `#ifndef` block may cross a `#case`, `#default` or `#switch-end` boundary
  *is not fixed yet*.
- `#case`, `#default`, and `#switch-end` must belong to an open `#switch-start`, and every `#switch-start` must be
  closed by `#switch-end` before the end of the file (section 20.1); otherwise it is an error.
- The first `#case` whose value matches is kept; `#default` is kept when no `#case` matches. All other branches are
  dropped.
- Dropped branches must consist only of valid tokens (section 2); otherwise it is an error. Names and types in dropped
  branches are not checked.

Counterexamples:

```
#switch-start Colour                   // error: unknown target information name
#switch-end

#switch-start Target
#case(windoze)                         // error: unknown value for Target
#case(unix)
#case(unix)                            // error: duplicate #case(unix)
#default
#default                               // error: second #default in the same #switch-start
#switch-end

#case(win)                             // error: #case without an open #switch-start
```

**Inline selectors (`#target` and `#arch`).**

```
DLL_PATH system = #target(win: "kernel32.dll", unix: "libc.so.6");
const i32 SYS = #arch(x86_64: 0, aarch64: 1) + #target(win: 0, unix: 2);

fn i32 scaled(i32 a) {
  return #arch(x86_64: #<a * 2 + 1>#, aarch64: 1);
}
```

- `#target(…)` selects tokens by `Target` (section 16.2), and `#arch(…)` selects tokens by `Arch` (section 16.2).
  Both are inline directives (section 16.1).
- Between `(` and `)` stands a comma-separated sequence of branches.
  - Each branch has the form `KEY: REPLACEMENT` or `default: REPLACEMENT`, where `KEY` and `REPLACEMENT` are
    placeholders.
  - For `#target(…)`, each `KEY` must be a `Target` value from section 16.2 (`win`, `linux`, `macos`, or `unix`); for
    `#arch(…)`, each `KEY` must be an `Arch` value from section 16.2 (`x86_64` or `aarch64`); otherwise it is an
    error.
  - Each `KEY` must appear at most once in the same `#target(…)` or `#arch(…)`, and `default:` must appear at most
    once in the same `#target(…)` or `#arch(…)`; otherwise it is an error (on the line of the directive when it stands
    on one line; section 20.1).
  - Different keys that both match the current target (such as `unix:` and `linux:` when compiling for `linux`) are
    allowed in the same `#target(…)`.
  - `REPLACEMENT` is either a single token or a **multi-token replacement** enclosed in the multi-token delimiters `#<`
    and `>#` (section 2.10). A replacement that consists of two or more tokens without `#<` and `>#` is an error.
- **Selection and replacement.** In a non-empty `#target(…)` or `#arch(…)`, the first branch whose `KEY` matches the
  target information of section 16.2 is selected; if no `KEY` branch matches and `default:` is present, the `default:`
  branch is selected; if no `KEY` branch matches and there is no `default:`, it is an error (on the line of the
  directive when it stands on one line; section 20.1).
  - The entire inline directive from its `#target` or `#arch` token through its closing `)` is replaced by the tokens
    of the selected `REPLACEMENT` (without `#<` and `>#`).
  - Tokens in non-selected branches are dropped. Dropped branches must consist only of valid tokens (section 2);
    otherwise it is an error. Names, types, and surrounding syntactic requirements (such as regular `str` literal form
    for `DLL_PATH` in section 15) are not checked on dropped branches.
- **Not fixed yet:**
  - whether an inline directive `#target(…)` or `#arch(…)` may appear with zero branches (`#target()`, `#arch()`), and
    whether `#target` or `#arch` without `(` is an error;
  - whether `#target(…)` or `#arch(…)` may span multiple lines (section 16.1) or follow `>` without whitespace
    (section 2.10);
  - whether `#<` and `>#` must enclose at least one or two tokens (so `#< >#` with zero tokens is allowed or an error),
    whether `,`, `)`, `#<`, or `>#` is allowed as a single-token replacement or inside a multi-token replacement (such
    as `#<f(a, b)>#` or a trailing `,` directly before `>#`), and whether `#<` / `>#` may nest inside `#< … >#`;
  - whether `#target(…)`, `#arch(…)`, or `#< … >#` may be nested inside a branch, whether an inline directive may
    stand inside a line directive (section 16.1), and whether previously defined `#define` macros expand inside
    branches;
  - whether a trailing `,` after the last branch (such as `#target(win: 1, unix: 2,)`) is allowed.

```
DLL_PATH fallback = #target(linux: "libc.so.6", default: "kernel32.dll");
const i32 ORDER = #target(win: 1, unix: 2, linux: 3);
```

Counterexamples:

```
const i32 BAD1 = #target(windoze: 1, default: 2);        // error: unknown Target key windoze
const i32 BAD2 = #arch(arm32: 1, default: 2);            // error: unknown Arch key arm32
const i32 BAD3 = #target(win: 1, win: 2);                // error: duplicate key win
const i32 BAD4 = #target(linux: 1, default: 2, default: 3);  // error: second default:
const i32 BAD5 = #target(linux: 1, macos: 2);            // error: no match for Target = win and no default:
const i32 BAD6 = #arch(x86_64: 1 + 2, aarch64: 1);       // error: multiple tokens without #< and >#
```

### 16.4 #define, #undef, Conditions, and #error

```
#define LOGGING                        // a switch for #ifdef
#define MAX_USERS 100                  // a name replaced by tokens
#define SQUARE(x) ((x) * (x))          // a macro with parameters

#ifdef LOGGING
const i32 MODE = 1;
#else
const i32 MODE = 0;
#endif
```

- There is no `#if` directive (section 2.10). Conditions use only `#ifdef`, `#ifndef`, `#else`, `#endif`, or
  `#switch-start` (section 16.3).
- A `#define` is valid from its line to the end of the file. It is never visible in other modules, also not through
  `import`.
- Defining a name that is already defined in the same file is an error on the line of the second `#define` (section
  20.1); `#undef NAME` (`NAME` is a placeholder) removes a definition first so that the name may be defined again
  afterwards.
- A macro with parameters must be called with as many arguments as it has parameters; otherwise it is an error. Each
  argument replaces every occurrence of its parameter in the replacement tokens and is evaluated as many times as that
  parameter appears.
- A macro is not replaced again inside its own replacement.
- `#ifdef NAME`, `#ifndef NAME` (`NAME` is a placeholder), `#else`, and `#endif` may be nested, also inside `#case` or
  `#default`. Each `#ifdef` and `#ifndef` must have at most one `#else` and must be closed by `#endif` before the end
  of the file (section 20.1), and `#else` and `#endif` must belong to an open `#ifdef` or `#ifndef`; otherwise it is an
  error.
- Dropped branches must consist only of valid tokens (section 2); otherwise it is an error. Names and types in dropped
  branches are not checked.
- `#error "…"` in a branch that is kept stops compilation with an error with that message; in a dropped branch it
  has no effect.
  For example, `#error "unsupported target"` stops compilation with the message `unsupported target`.
- A diagnostic inside replaced macro tokens points to where the macro is used and also names where the macro is defined
  (section 20.1).

Counterexamples:

```
#define MAX 100
#define MAX 200                        // error: MAX is already defined

#define ADD(a, b) ((a) + (b))
fn wrongMacros() {
  i32 x = ADD(1);                      // error: two arguments expected
}

#if MAX > 10                           // error: #if does not exist
#endif                                 // error: #endif without an open #ifdef or #ifndef
#else                                  // error: #else without an open #ifdef or #ifndef
```

## 17. Built-in Functions (Draft)

- `print(str text)` – writes to the console.

A standard library will follow later.

## 18. Open Questions

This list is incomplete. Individual sections mark other open questions with *is not fixed yet*.

1. Threads: the remaining API of `Thread` in the standard library beyond `join()` and returning results through
   reference parameters (section 14.1).
2. Standard library: details of the standard library beyond module imports (sections 12.1 and 12.3).

## 19. Generics

This section says which declarations have type parameters and how type parameters and their constraints are written
(19.1), what a binding is and how a generic class or a generic interface is used with type arguments (19.2), how
generic functions and generic methods are declared and called (19.3), what the body of a generic declaration may do
with values whose type is a type parameter (19.4), and what holds for variable type lists (19.5). Section 0.2 defines
the terms *type parameter list*, *type parameter*, *type argument list*, *type argument*, *variable type list* and
*the type of a variable type list*.

### 19.1 Type Parameters and Constraints

**Generic declarations.**

- A **generic class** is a class whose name is followed by a type parameter list: `class Box<T> { … }`. A **generic
  interface** is an interface whose name is followed by a type parameter list: `interface Comparable<T> { … }`. A
  generic class may be abstract (section 10.4).
- A **generic function** is a function whose `fn` is directly followed by a type parameter list:
  `fn <T> T first(T[] a) { … }` and `fn <A...> work(A... values) { … }`. A **generic method** is a method that has a
  type parameter list of its own, written in the same place: `fn <U> U map(U x) { … }`. Modifiers stand before `fn`
  as for every method: `static fn <U> U keep(U x) { … }`.
- A method of a generic class or of a generic interface that has no type parameter list of its own is not a generic
  method, also when the types of its parameters or its return type contain the type parameters of its class or
  interface.
- A **generic declaration** is a generic class, a generic interface, a generic function or a generic method. No other
  declaration has a type parameter list: a type parameter list on a constructor, on a destructor or on a lambda
  (section 13.2) is an error.

**Forms of a type parameter.** A type parameter list is `<`, one or more type parameters separated by `,`, and `>`.
Each type parameter has one of the forms of the following table. In the table, `T` is a placeholder for the name of
the type parameter, `A` for the name of a variable type list, `K` for a class, and `I` and `J` for interfaces. Where
`(I, J)` stands, any number of interfaces from two upwards may stand between `(` and `)`, separated by `,`.

| Form                                                   | Type arguments that the type parameter takes (see below the table for what is not fixed yet) |
|--------------------------------------------------------|------------------------------------------------------------------------------------------------|
| `T`                                                    | every type, except the types named under *Type arguments* below                                |
| `T extends K`                                          | every subclass of `K` (section 10.3)                                                           |
| `T implements I` or `T implements (I)`                 | every class that has `I` among its interfaces (section 10.5)                                   |
| `T implements (I, J)`                                  | every class that has each interface between `(` and `)` among its interfaces                    |
| `T extends K implements I`, `T extends K implements (I)` or `T extends K implements (I, J)` | every subclass of `K` that has each interface after `implements` among its interfaces |
| `primitive_type T`                                     | the integer types, the floating-point types, `chr` and `bool` (section 3)                       |
| `primitive_num T`                                      | the integer types and the floating-point types (section 3)                                      |
| `A...`                                                 | a list of types (section 19.5)                                                                 |

- What follows the name of a type parameter (`extends …`, `implements …`) and the keyword `primitive_type` or
  `primitive_num` before it are its **constraint**. A type parameter of the form `T` has no constraint.
- Every other form of a type parameter is an error, for example `T implements I extends K` and
  `primitive_num T extends K`. The forms with a variable type list named in the list *Not fixed yet* below are the
  only exception.
- After `extends` stands exactly one class: `T extends (K, L)` is an error, where `L` is a placeholder for a class.
  `extends` with an interface and `implements` with a class are errors, as for a class (section 10.5).
- `T implements I` and `T implements (I)` mean the same. Without `(` and `)`, a `,` after the first interface ends the
  type parameter: `<T implements I, J>` declares the type parameter `T` with the constraint `implements I` and a
  second type parameter `J` without a constraint.
- `primitive_type` and `primitive_num` are keywords (section 2.3). They stand before the name of the type parameter.
- A variable type list stands at most once in a type parameter list and only as its last type parameter: `<A...>` and
  `<T, A...>` are allowed, `<A..., T>` and `<A..., B...>` are errors, where `B` is a placeholder for a name.

**Clarification:** In `implements (I, J)` of a type parameter, `(` and `)` are needed because a `,` there would
otherwise begin the next type parameter. A class declaration writes its interfaces without `(` and `)`:
`class Circle extends Shape implements Drawable, Sized` (section 10.5).

**Type arguments.**

- A type parameter without a constraint takes every type, among them the integer types, the floating-point types,
  `chr`, `bool`, `str`, array types written without a length (`i32[]`), pointer types (`@i32`), function pointer types
  (`@fn i32 (i32)`), classes, interfaces and bindings (section 19.2) such as `Box<i32>`. It does not take a type of a
  reference parameter (`&i32`; section 19.5 says where such a type may be an element of a variable type list) and does
  not take `T[N]` (section 8.1).
- A type argument that its type parameter does not take is an error. This holds for a written type argument, as in
  `Box<&i32>`, and for a type argument that is derived from arguments (sections 19.2 and 19.3).
- In the body of a generic declaration, one of its type parameters, here called `U` (a placeholder), may itself be a
  type argument, written or derived. A type parameter `T` takes `U` when it takes every type argument that `U` takes;
  otherwise it is an error. A type parameter `primitive_num U` may therefore be the type argument of a type parameter
  `primitive_type T`; a type parameter `U` without a constraint may not be the type argument of a type parameter
  `primitive_num T`.

Not fixed yet is
- whether `T extends K` also takes `K` itself (and so whether the forms with `extends K implements …` take `K` when
  `K` has the interfaces after `implements` among its interfaces);
- whether `T implements I` and `T implements (I)` also take the interface `I` itself as a type argument;
- whether a constraint may name a type parameter of the same type parameter list, for example
  `<T implements Comparable<T>>` or `<T, U extends Box<T>>`;
- whether `extends`, `implements`, `primitive_type` or `primitive_num` may stand with a variable type list, as in
  `<A... extends K>` or `<primitive_num A...>`, and what they mean there;
- whether two type parameters of one type parameter list may have the same name, and whether a type parameter may have
  the name of a type parameter of the class or interface around it, of a class, of an interface or of another
  declaration of its module.

**Where a type parameter is valid.** A type parameter of a generic class or a generic interface may be named as a
type in the body of the class or interface. A type parameter of a generic function or a generic method may be named as
a type in its return type, in its parameters and in its body. Section 19.2 says what is not fixed yet about type
parameters after `extends` and `implements` of a generic class.

```
class Box<T> {
  fn T keep(T x) { return x; }
}

interface Comparable<T> {
  fn i32 compareTo(T other);
}

fn <T> T first(T[] a) { return a[0]; }
fn <T extends Shape implements (Drawable, Sized)> show(T s) { … }
fn <T implements Drawable> paint(T d) { … }
fn <primitive_num D> D twice(D x) { return x + x; }
fn <T, A...> callWith(T first, A... rest) { … }
```

Counterexamples, each a separate declaration:

```
fn <A..., T> late(T x, A... rest) { … }        // error: a variable type list stands only last
fn <A..., B...> two(A... a) { … }             // error: two variable type lists
fn <T extends (Shape, Circle)> both(T x) { … } // error: exactly one class after extends
fn <T implements Drawable extends Shape> order(T x) { … }   // error: implements stands after extends
fn <T extends Drawable> wrongKind(T x) { … }   // error: extends takes only a class

fn use() {
  Box<&i32> b = null;                          // error: Box takes no type of a reference parameter
  i32 n = twice("a");                          // error: primitive_num takes no str
}
```

In these examples, `Shape` and `Circle` are placeholders for a class and a subclass of it, and `Drawable` and `Sized`
for interfaces.

### 19.2 Bindings

- A **binding** of a generic declaration is this declaration together with one type argument for each of its type
  parameters; for a variable type list, its type argument is a list of types. `Box<i32>` and `Box<str>` are two
  bindings of the generic class `Box`.
- **Copies.** For each binding that the program uses, the program contains its own copy of the generic declaration, in
  which the type arguments of the binding stand in place of the type parameters. Two different bindings of a generic
  class or of a generic interface are two different types: `Box<i32>` and `Box<str>` are different types, and
  `Box<Circle>` is neither the type `Box<Shape>` nor a subclass of it.
- **Writing a binding.** A binding of a generic class or interface is written as its name followed by a type argument
  list with one type argument for each type parameter, in the order of the type parameter list. For a variable type
  list, the types of the list stand at its place, separated by `,`: with `class Call<R, A...>`, `Call<i32, @i32, f64>`
  is the binding with `R` = `i32` and the list `@i32`, `f64`. A type argument list that does not give each type
  parameter that is not a variable type list a type argument is an error, and so is a type argument list with more
  type arguments than type parameters when there is no variable type list: `Box<i32, str>` is an error.
- **Type arguments are needed.** Where the name of a generic class or of a generic interface stands as a type, a type
  argument list must follow it; otherwise it is an error: `fn put(Box b) { … }` is an error. The only exceptions are
  the next item and `new K(…)` without a type argument list (item *`new`* below).
- **Variable with a starting value.** The type in the declaration of a local variable or of a field that has a
  starting value may be the name of a generic class or interface without a type argument list. When the starting
  value has the type of a binding of this class or interface, the variable has the type of this binding:
  `Box b = new Box<i32>();` gives `b` the type `Box<i32>`. When the starting value has a type that is neither such a
  binding nor a subclass of such a binding nor a class that has such a binding among its interfaces, and it is not
  `null`, the declaration is an error. Not fixed yet is
  - whether the same holds for the declaration of a constant (section 5.1 and section 10.1);
  - what holds when the starting value is `null`;
  - what holds when the starting value has the type of a class that is a subclass of a binding of this class or that
    has a binding of this interface among its interfaces.
- **`new`.** `new K<…>(…)` with a type argument list creates an object of this binding, where `K` is a placeholder
  for a generic class: `new Box<i32>()`. Without a type argument list, the type arguments are derived from the
  arguments of the constructor, as section 19.3 says for a call of a generic function: with a constructor
  `Box(T v)`, `new Box(5)` creates a `Box<i32>`. What holds when the arguments do not give every type parameter of
  `K` a type, for example `new Box()` when `Box` has only a constructor without parameters, is not fixed yet.
- **Generic interfaces.** A class may name a binding of a generic interface after `implements`:
  `class Money implements Comparable<Money>`. The methods of a binding are the methods of the generic interface with
  the type arguments of the binding in place of the type parameters, and section 10.5 holds for them: `Money`
  implements `fn i32 compareTo(Money other)`.
- **Generic classes after `extends`.** Whether a class may name a binding of a generic class after `extends`
  (`class IntBox extends Box<i32>`), and whether the type arguments of a binding after `extends` or after `implements`
  of a generic class may contain its own type parameters (`class Sub<T> extends Box<T>`,
  `class Pair<T> implements Comparable<Pair<T>>`), is not fixed yet. A generic class may extend a class that is not
  generic and may implement interfaces that are not generic (sections 10.3 and 10.5).
- **Static members.** Each binding of a generic class has its own static fields and its own static methods (section
  10.6). Outside the body of the class, they are reached only through a binding, with all its type arguments:
  `Box<i32>.count` and `Box<i32>.make()`. `Box.count` and `Box.make()` are errors, also in the body of the class
  `Box`. In the body of the generic class, the name of a static member alone (section 10.6, *Reaching*) names the
  static member of the binding to which the copy belongs. Section 10.6 holds for each binding as for a class of its
  own: each binding is initialized at its own first use.

```
class Box<T> {
  static i32 count = 0;
  Box() { count++; }
  static fn Box<T> make() { return new Box<T>(); }
}

class Money implements Comparable<Money> {
  i64 cents = 0;
  override fn i32 compareTo(Money other) {
    return cast<i32>(cents - other.cents);
  }
}

fn use() {
  Box<i32> a = new Box<i32>();
  Box b = new Box<str>();          // b has the type Box<str>
  i32 n = Box<i32>.count;          // 1: the static field of Box<i32>
  i32 m = Box<str>.count;          // 1: the static field of Box<str>, another field
  Box<i32> c = Box<i32>.make();
}
```

Counterexamples:

```
fn misuse(Box b) { … }             // error: Box without a type argument list as the type of a parameter

fn wrong() {
  Box<i32, str> a = null;          // error: Box has one type parameter
  i32 n = Box.count;               // error: a static member only through a binding
  Box<i32> b = new Box<str>();     // error: Box<str> is not Box<i32>
  Box c = 5;                       // error: 5 has no binding of Box as its type
}
```

In these examples, `Box` is the class of the first example and `Comparable` the interface of the example in section
19.1.

### 19.3 Generic Functions and Methods

**Declaration.** Each type parameter of a generic function or of a generic method must occur in the type of at least
one of its parameters; otherwise it is an error: `fn <T> T make() { … }` is an error. A variable type list occurs in
the type of a parameter when the parameter has the type of this variable type list or when its type contains `A...`,
as in `@fn (A...)` (section 19.5).

**Type arguments of a call.**

- A call of a generic function or of a generic method has no type argument list: `first<i32>(a)` is an error. The type
  arguments are derived from the arguments.
- For a parameter whose type contains a type parameter `T` and that does not have the type of a variable type list,
  `T` gets the type that, in place of `T` in the type of the parameter, gives the type of the argument: with
  `fn <T> T first(T[] a)`, the argument `a` of type `i32[]` gives `T` the type `i32`. For a reference parameter `&T`,
  the argument after `ref` gives `T` its type (section 13.1). Section 19.5 says how a variable type list gets its
  list of types.
- For this, an integer literal, also with a unary `-` directly before it (section 4.2), has the type `i32`, a
  character literal the type `chr`, and a floating-point literal the type that section 2.5 gives it. With
  `fn <T> T id(T x)`, `id(5)` gives `T` the type `i32`, so `i64 y = id(5);` is an error.
- When two arguments give the same type parameter two different types, the call is an error, also when one of the
  types is a subclass of the other: with `fn <T> T pick(T a, T b)`, `pick(circle, shape)` is an error, where `circle`
  and `shape` are placeholders for values of the types `Circle` and `Shape`.
- The call is a call of the binding with these type arguments: each argument must then fit its parameter with the
  type arguments in place of the type parameters (section 4.1, first table, and section 5.4), and a type argument
  that its type parameter does not take is an error (section 19.1).
- Not fixed yet is
  - what holds when `null` is the argument for a parameter whose type contains a type parameter of the called
    function or method;
  - what holds when the type of an argument does not have the form of the type of its parameter but would fit it by
    an upcast, for example the argument `money` of type `Money` for the parameter of `fn <T> rank(Comparable<T> c)`,
    where `Money` implements `Comparable<Money>` (section 19.2) and `money` and `rank` are placeholders.

**Overloading.** Section 5.4 holds for generic functions and generic methods with the following additions.

- A generic function that is visible at the place of the call (section 5.4) is a candidate (section 5.4, step 1) when
  its type arguments can be derived from the arguments of the call and every argument fits its parameter with these
  type arguments in place of the type parameters. Step 3 of section 5.4 compares the types of its parameters with
  these type arguments in place.
- When two generic candidates have the same parameter types after their type arguments are inserted, and no other
  candidate is selected, the call is ambiguous: no step of section 5.4 selects one of the two, and the call is an
  error (section 5.4, step 6). With `fn <T> i32 f(T x, i32 y)` and `fn <T> i32 f(i32 x, T y)`, the call `f(1, 2)` is
  an error, because both have the parameter types `i32`, `i32`.
- Not fixed yet is
  - what holds when several functions have the name of a call and the type arguments of a generic one among them
    cannot be derived from the arguments, for example because two arguments give its type parameter two different
    types: whether this function is no candidate or whether the call is an error;
  - whether two generic functions with the same name whose parameter types are the same after their type parameters
    are renamed, such as `fn <T> f(T x)` and `fn <U> f(U x)`, are an error (section 5.4), also when their constraints
    differ, and which renamings count when a function has two or more type parameters;
  - what holds when two methods or two constructors of a generic class have the same parameter types in a binding,
    for example `fn put(T x)` and `fn put(i32 x)` in `class Box<T>` with the binding `Box<i32>`.

**Generic methods.**

- A generic method must not be abstract, it must not be marked `override`, and it must not stand in an interface;
  otherwise it is an error.
- A method of a generic class that is not a generic method follows sections 10.3 to 10.5 as every other method: it may
  be abstract, it may be marked `override` and it may implement a method of an interface. Each binding of the class
  has its own such methods.
- A generic method never overrides a method and is never overridden: when a subclass declares a method with the name
  of an inherited generic method, with as many type parameters and as many parameters, and the types of the parameters
  of the two methods are the same after the type parameters of one method are renamed to those of the other, it is an
  error. The return types and the constraints do not count for this. Which renamings count when the methods have two
  or more type parameters is not fixed yet (see *Overloading* above). A method of the subclass with the same name and
  other parameters is an overload (section 5.4).

```
fn <T> T id(T x) { return x; }
fn <T> T pick(T a, T b) { return a; }

class Mapper {
  fn <U> U map(U x) { return x; }
}

class Special extends Mapper {
  fn i32 map(i32 x) { return x + 1; }   // an overload of the inherited generic map
}

fn calls(i32[] numbers, Circle circle, Circle other) {
  i32 a = first(numbers);              // T = i32
  i32 b = id(5);                       // T = i32: the literal has the type i32
  Circle c = pick(circle, other);      // T = Circle
  f64 d = twice(1.5);                  // D = f64 (section 19.1)
}
```

Counterexamples:

```
fn <T> T make() { … }                  // error: T occurs in no parameter

abstract class Wrong {
  abstract fn <U> U map(U x);          // error: a generic method cannot be abstract
}

interface WithGeneric {
  fn <U> U map(U x);                   // error: a generic method does not stand in an interface
}

class Renamed extends Mapper {
  fn <V> V map(V x) { return x; }      // error: the inherited map after renaming U to V
}

class Overriding extends Mapper {
  override fn <U> U map(U x) { return x; }   // error: a generic method is never marked override
}

fn wrongCalls(i32[] numbers, Circle circle, Shape shape) {
  i32 a = first<i32>(numbers);         // error: a call has no type argument list
  i64 b = id(5);                       // error: id(5) has the type i32
  Shape c = pick(circle, shape);       // error: the arguments give T the types Circle and Shape
}
```

In these examples, `first` and `twice` are the functions of the example in section 19.1, and `Circle` and `Shape` are
placeholders for a class and a superclass of it.

### 19.4 Bodies of Generic Declarations

**Checked once.** The compiler checks the body of a generic declaration once, against the constraints of its type
parameters, and not once for each binding. An error in the body is an error also when no binding of the declaration
is used, and a binding never causes an error or a warning in the body. With a type parameter `T` without a constraint,
`a + b` for two values `a` and `b` of type `T` is an error, also when the program uses only the binding with `i32`.

**Values whose type is a type parameter.** In this item, `T` is a placeholder for a type parameter, and a *value of
type `T`* is a value whose type is `T` itself (not `T[]` or `@T`, see below).

- For every type parameter, a declaration may give a local variable, a field, a parameter or a return value the type
  `T`; a value of type `T` may be the starting value of such a variable or field, may be assigned to it, may be the
  argument for a parameter of type `T` or for a parameter whose type contains a type parameter of a called generic
  function or method, and may be returned with `return` from a function whose return type is `T`.
- Depending on the constraint of `T`, the following is allowed as well:

  | Constraint of `T`  | Also allowed                                                                                      |
  |--------------------|---------------------------------------------------------------------------------------------------|
  | none               | nothing                                                                                           |
  | `extends K`        | the members of `K` (`t.f`, `t.m(…)`, with section 10.2), `==` and `!=` between two values of type `T` and between a value of type `T` and `null`, `null` where a value of type `T` is expected, and `delete` (section 8.6) |
  | `implements …`     | the methods of the interfaces after `implements` (`t.m(…)`)                                        |
  | `primitive_type`   | `==` and `!=` between two values of type `T`, and casts as described below                         |
  | `primitive_num`    | the operators and casts described below                                                            |

  In the table, `t` is a placeholder for a value of type `T`, `f` for a field and `m` for a method. A constraint with
  both `extends` and `implements` allows what both rows allow.
- Every other use of a value of type `T` is an error, except the cases that this section names as not fixed yet. For
  `T` without a constraint, `==`, `!=`, `null`, `delete`, every operator of section 7 except the prefix operator `&`
  (see the next sentence), a member (`t.f`, `t.m(…)`), a cast and `instanceof` are therefore errors. Whether the
  prefix operator `&` may take a variable of type `T` (`&t`, where `t` is a placeholder for such a variable) is not
  fixed yet, for every constraint.
- With `extends K`, whether `==` and `!=` may compare a value of type `T` with a value of type `K` (see *Calls in the
  body* below), of the type of a subclass or a superclass of `K`, of an interface type, or of another type parameter
  with `extends` (as in `t == u` with `u` of type `U` and `U extends K`, where `u` and `U` are placeholders) is not
  fixed yet.
- What `==` and `!=` give for two values of type `T` with `extends K` is what they give for two values of type `K`
  (section 10.1, *Comparison*).
- **`primitive_num`.** With `primitive_num T`, exactly the operations that this specification allows for each of the
  ten integer types and floating-point types are allowed for values of type `T`:
  - the binary operators `+`, `-`, `*`, `/` and the compound assignments `+=`, `-=`, `*=`, `/=`, with two values of
    type `T`;
  - the comparisons `==`, `!=`, `<`, `<=`, `>`, `>=`, with two values of type `T`;
  - `cast<X>(t)` and `cast<T>(x)`, where `X` is a placeholder for an integer type or a floating-point type and `x` for
    an expression of such a type. When `T` and `X` are the same type in a binding, the result is the value of `t` or
    of `x`.

  `%`, the unary `-`, the operators `&`, `|`, `^`, `~`, `<<`, `>>`, `<<<`, `>>>` and the compound assignments
  `&=`, `|=`, `^=`, `<<=`, `>>=`, `<<<=`, `>>>=` are errors with values of type `T`. Whether `t++` and `t--` are
  allowed is not fixed yet, because section 6 does not fix it for the floating-point types either.
- **`primitive_type`.** With `primitive_type T`, `cast<X>(t)` and `cast<T>(x)` are allowed when this specification
  allows the cast between `X` and each of the types that `T` takes (section 19.1), where `X` and `x` are placeholders
  for a type and for an expression of the type `X`. Every other cast, `<`, `<=`, `>`, `>=` and every arithmetic
  operator are errors with values of type `T`. Because section 4.1 does not yet fix whether a cast from or into `chr`
  or `bool` is allowed, it is not fixed yet which casts this allows.
- **Literals.** A type parameter is neither an integer type nor a floating-point type, also not with `primitive_num`.
  An integer literal or a character literal therefore never gets the type of a type parameter (section 4.2): with
  `primitive_num D`, `D x = 0;` and `x + 1` are errors, because `0` and `1` have the type `i32`; the literal is
  written with a cast, as `D x = cast<D>(0);`.

**Calls in the body.** A call in the body is resolved once (sections 5.4 and 13.3), with the constraints as types:

- A value of type `T` with `extends K` counts as a value of type `K`. It fits a parameter of type `K` without an
  upcast (section 5.4, step 4), and a parameter whose type is a superclass of `K` or an interface of `K` by an upcast
  (section 4.1, exception 5). Every copy of the body calls the function that this resolution selects: with the
  overloads `fn f(Shape s)` and `fn f(Circle c)`, a call `f(t)` with `t` of type `T` and `T extends Shape` calls
  `f(Shape s)` in every binding, also in the binding with `Circle`.
- A value of type `T` without a constraint, with `primitive_type` or with `primitive_num` has the type `T` and no
  other type: it fits only a parameter of type `T` and a parameter whose type contains a type parameter of the called
  generic function or method.
- Not fixed yet is how a value of type `T` with `implements (I, …)` fits a parameter whose type is one of these
  interfaces, and how it counts in section 5.4.
- Not fixed yet is whether a value of type `T` with `extends K` may stand where `K`, a superclass of `K` or an
  interface of `K` is expected in the other places of the first table of section 4.1 (for example `K k = t;` or
  `return t;` in a function whose return type is `K`), and whether it may be an operand of `==` or `!=` whose other
  operand has the type `K`.

**Warnings.** The compiler gives a warning in the body of a generic declaration once for the body, from the
resolution above, and not once for each binding.

**Types that contain a type parameter.** A type that contains a type parameter but is not the type parameter itself,
such as `T[]`, `@T`, `@fn T (T)` or `Box<T>`, is a type like every other type in the body; the rules of this section
for values of type `T` do not hold for values of such a type. With `T[] a`, `a[0]` is a value of type `T`.

**Not fixed yet** is
- which value a local variable has that is declared without a starting value and whose type is a type parameter
  (`T x;`), and whether such a declaration is an error (section 5.1); section 10.1 says the same for a field;
- whether a lambda (section 13.2) in the body of a generic declaration may name the type parameters of this
  declaration in its types, for example `lambda T (T x) { return x; }`.

```
class Shelf<T extends Shape> {
  T item = null;                       // null: T has extends Shape
  fn f64 area() { return item.area(); }   // a method of Shape
  fn bool same(T other) { return item == other; }
  fn clear() { delete item; }
}

fn <T> T keep(T x) {
  T y = x;                             // a variable of type T
  return y;
}

fn <primitive_num D> D sum(D[] values) {
  D total = cast<D>(0);
  for (i64 i = 0; i < values.length; i++) {
    total += values[i];
  }
  return total;
}

fn <primitive_type C> bool equal(C a, C b) { return a == b; }

fn describe(Shape s) { … }
fn describe(Circle c) { … }

fn <T extends Shape> label(T t) {
  describe(t);                         // describe(Shape s) in every binding, also with Circle
}
```

Counterexamples:

```
fn <T> bool same(T a, T b) {
  return a == b;                       // error: == with T without a constraint
}

fn <T> T plus(T a, T b) {
  return a + b;                        // error: + with T without a constraint
}

fn <T> T none(T x) {
  return null;                         // error: null with T without a constraint
}

fn <primitive_num D> D rest(D a, D b) {
  return a % b;                        // error: % is not allowed for every number type
}

fn <primitive_num D> D minus(D a) {
  return -a;                           // error: unary - is not allowed for every number type
}

fn <primitive_num D> D start(D a) {
  D x = 0;                             // error: 0 has the type i32, not D
  return x;
}

fn <primitive_type C> bool less(C a, C b) {
  return a < b;                        // error: < with primitive_type
}
```

In these examples, `Shape` is a placeholder for a class with a method `fn f64 area()` and `Circle` for a subclass of
it.

### 19.5 Variable Type Lists

- **Parameters.** A generic function or generic method with a variable type list `A`, and a constructor or method of a
  generic class with a variable type list `A`, may have a parameter of the type of `A`: `A... args`, where `args` is a
  placeholder for its name. Whether such a parameter may stand anywhere else than as the last parameter, and whether a
  parameter list may contain two of them, is not fixed yet.
- **Arguments.** In a call, the parameter `A... args` takes the arguments at its place and after it. Each of them gives
  one element of the list of `A`, in order, with the type of the argument; for a literal, section 19.3 says its type.
  An argument with `ref` (section 13.1) gives the element `&T`, where `T` is the type of the variable after `ref`: with
  `i32 total`, `forward(ref total, 5)` gives `A` the list `&i32`, `i32`. Every argument that may stand after `ref` may
  be passed in this way, also in a module outside the standard library. Whether the list of `A` may be empty, that is,
  whether a call may have no argument at this place, is not fixed yet.
- **A parameter whose type contains `A...`.** A variable type list also gets its list from an argument for a parameter
  whose type contains `A...`, in the same way as section 19.3 says for a type parameter: the argument `&add` of type
  `@fn (&i32, i32)` for the parameter `@fn (A...) f` gives `A` the list `&i32`, `i32`. When two arguments give `A` two
  different lists, the call is an error (section 19.3).
- **Passing on.** In the body, a parameter `args` of the type of a variable type list is passed on only as a whole:
  in a call, it stands only as `args...`, and only as the last argument of a call of
  - a function or a method whose last parameter has the type of a variable type list,
  - a constructor (`new K(…)`, where `K` is a placeholder for a generic class) whose last parameter has the type of a
    variable type list, or
  - a function pointer whose type ends with `A...`, where `A` is the variable type list of `args`.

  `args...` passes the list as a whole: its elements, in order, are arguments for the last parameter of the called
  function, method or constructor. `work(args)`, `work(args..., 1)`, `args...` for a function whose last parameter does
  not have the type of a variable type list, and `i32 n = args;` are errors. Whether a parameter of the type of a
  variable type list may be assigned as a whole to a field of the same type (`args = a;`, where `a` is a placeholder
  for such a parameter) is not fixed yet (see *Fields* below).
- Other arguments may stand before `args...`. An argument before `args...` that stands at the place of the last
  parameter of the called function, method or constructor gives an element of the variable type list of this
  parameter, before the elements of the list of `A`: with `fn <B...> work(B... b)`, where `B` is a placeholder,
  `work(1, args...)` gives `B` the list `i32` followed by the list of `A`. An argument before the place of the last
  parameter fits its own parameter: with `fn <C, B...> workAfter(C c, B... b)`, where `C` is a placeholder,
  `workAfter(1, args...)` gives `C` the type `i32` and `B` the list of `A`. For a call through a function pointer, the
  arguments before `args...` fit the parameter types before `A...` in its type.
- **Elements `&T`.** An element `&T` stays the type of a reference parameter when `args...` passes it on: it becomes
  an element `&T` of the variable type list of the called function, method or constructor, or, in a call through a
  function pointer, the argument for a reference parameter `&T` of the function to which the pointer points (section
  13.1). An element `&T` therefore only fits a reference parameter of the type `&T`; otherwise it is an error. Because
  a variable type list gets its list from all arguments that give it one, the error shows where the list is derived:
  with `fn add(&i32 t, i32 s)`, `fn show(i32 t, i32 s)` and `fn <A...> run(@fn (A...) f, A... args) { f(args...); }`,
  `run(&add, ref total, 5)` is allowed, and `run(&show, ref total, 5)` is an error, because `&show` and the other
  arguments give `A` the two different lists `i32`, `i32` and `&i32`, `i32`.
- **Function pointer types.** The parameter types of a function pointer type may end with `A...`, where `A` is a
  variable type list of a generic declaration around it: `@fn (A...)`, `@fn i32 (A...)` and `@fn (i32, A...)`. In a
  binding, `A...` stands for the types of the list: with the list `&i32`, `i32`, the type `@fn (A...)` is
  `@fn (&i32, i32)`. Whether `A...` may stand anywhere else among the parameter types of a function pointer type is
  not fixed yet.
- **Fields.** Every generic class with a variable type list `A` may declare a field of the type of `A`: `A... args;`,
  where `args` is a placeholder for its name. In a call in the body of the class, such a field is passed on only as
  a whole, as `args...`, under the same rules as a parameter of the type of a variable type list (*Passing on* above).
  Not fixed yet is
  - how such a field gets a value, for example whether `args = a;` is allowed with a parameter `A... a` or with
    another field of the same type, and whether the field may stand in the form `this.args...` or `o.args...`, where
    `o` is a placeholder for an object;
  - which value such a field has as long as no value is assigned to it, and whether such a declaration without a
    starting value is an error (section 10.1);
  - what holds when an element `&T` of such a field is used after the variable to which it refers no longer exists.
- **Type argument lists.** Whether a variable type list may stand in a type argument list, as in `Call<i32, A...>` in
  the body of a generic declaration with the variable type list `A`, and how a binding with an empty variable type list
  is written (for example `Call<i32>` or `Holder<>`), is not fixed yet.

```
fn <A...> work(A... values) { … }

fn <A...> forward(A... args) {
  work(args...);                       // passes the list on as a whole
  work(1, args...);                    // the list of work: i32, then the list of A
}

fn <A...> run(@fn (A...) f, A... args) {
  f(args...);                          // a call through a function pointer of the type @fn (A...)
}

fn add(&i32 t, i32 s) { t += s; }

fn use() {
  i32 total = 0;
  forward(1, 2);                       // A is the list i32, i32
  run(&add, ref total, 5);             // A is the list &i32, i32; total is 5 afterwards
}
```

Counterexamples:

```
fn <A...> misuse(A... args) {
  work(args);                          // error: args only as args...
  work(args..., 1);                    // error: args... only as the last argument
  plain(args...);                      // error: plain has no parameter of the type of a variable type list
}

fn plain(i32 x) { … }
fn show(i32 t, i32 s) { … }

fn wrong() {
  i32 total = 0;
  run(&show, ref total, 5);            // error: &show gives A the list i32, i32; the arguments give &i32, i32
}
```

In these examples, `work`, `run` and `add` are the functions of the first example.

## 20. Diagnostics

A **diagnostic** is an error, a warning or an info reported by the compiler (section 0.1).

- An **info** does not stop compilation and may be reported on its own, without a preceding error or warning. A program
  that has infos (and warnings) but no error is translated.
- In `.ipp` test files, `// expect-info` marks the next line for an expected info, just as `// expect-error` marks an
  expected error and `// expect-warning` marks an expected warning.
- **Dead-code infos.** By default, the compiler gives an info for:
  - a module of the program that no other module imports, except the module that contains `main` (sections 5.3 and
    12.1);
  - every function, class, interface, and global constant (section 5.1) that is never named anywhere in the program.
- With an optional compiler flag, the compiler additionally gives an info for every field, method, parameter, and local
  variable that is never used. The name of that compiler flag *is not fixed yet*.
- For dead-code infos, the following details *are not fixed yet*:
  - whether `main` itself (section 5.3) is exempt from the dead-code info for unreferenced functions or receives an
    info when nothing in the program names it;
  - what counts as "named" or "used" in edge cases (a function that only calls itself, overloaded declarations where
    only one overload is selected by a call, references inside discarded preprocessor branches, a single-declaration
    `import X from …;` that is never named afterwards, and write-only accesses or taking `&` on fields, parameters,
    and local variables);
  - whether dead-code infos apply also to unreferenced declarations in imported modules of the standard library and
    `--path` folders (section 12.1) or only to modules in the source folder.

```
fn used() { }
fn unused() { }                        // info: unused top-level function is never named
const i32 UNUSED_LIMIT = 10;           // info: unused global constant is never named

fn inspect(i32 unusedParam) {          // info: unused parameter (when the optional dead-code flag is enabled)
  i32 unusedLocal = 1;                 // info: unused local variable (when the optional dead-code flag is enabled)
  used();
}

fn i64 main() {
  inspect(1);
  return 0;
}
```

### 20.1 Where Diagnostics Are Reported

When a diagnostic applies to a construct or spans several lines, it is reported on the line fixed by these rules:

- an unterminated regular string literal, text block, or character literal (sections 2.6 and 2.7): on the line of the
  opening quote (`"`, `'`, `u8"`, `"""`, or `u8"""`);
- an unterminated block comment (a `/*` without a `*/` before the end of the file, section 2.1): on the line of the
  `/*`;
- a `goto` that breaks a rule (section 6.1): on the line of the `goto`;
- a missing `return` in a function or method (sections 5.2 and 10.1): on the line of the `fn` of the function or method;
- a missing `return` in a lambda (section 13.2): on the line of `lambda`;
- a duplicate declaration (including a duplicate `DLL_PATH` name, section 15): on the line of the second declaration;
- a class that does not implement an abstract or interface method, or that declares an abstract method without being
  `abstract` (sections 10.4 and 10.5): on the line of the class;
- an inheritance cycle (section 10.3): on the line of every class in the cycle;
- a cycle between `static` fields (fields named directly or `unsafe_static(…)` lists, section 10.6): on the line of
  every field in the cycle;
- a `static` field whose starting value directly reads the field itself or a `static` field of its own class that is
  declared with `static` and stands below it (section 10.6, *Reading before the line*): on the line of the field that
  reads;
- a field without a starting value whose type needs one (section 10.1): on the line of the field;
- a class that is not declared `unsynced` but extends an `unsynced` class or names an `unsynced` interface after
  `implements` (section 10.6, *unsynced*): on the line of that class;
- an `#ifdef`, `#ifndef`, or `#switch-start` that is never closed (section 16): on the line that opens it;
- a macro defined twice (section 16.4): on the line of the second `#define`.

In addition, these line rules from earlier sections apply:

- **Macros (section 16.4):** A diagnostic (error, warning, or info) inside tokens produced by replacing a macro is
  reported on the line where the macro is used and also names the line where the macro is defined.
- **Modules and native libraries (sections 12.3 and 15):**
  - Duplicate short name of an `import`, or conflict between a whole-module import and a single-declaration import of
    the same name: on the line of the second `import`.
  - Top-level declaration with the same name as a singly imported declaration: on the line of the module's own
    declaration.
  - Invisible single-declaration `import` or `export import` of a `protected` declaration: on the line of that `import`
    or `export import`.
  - Missing folder library, duplicate file name of two folder libraries, or folder library with the same file name as
    any system library declared in the program or imported by the runtime: on the line of `DLL_PATH` (for two folder
    libraries, the second `DLL_PATH`, where which counts as the second across modules is not fixed yet, section 15;
    for a system library conflict, the folder library's `DLL_PATH`).
  - Missing symbol in a folder library's export table: on the line of `import_from`.

Not fixed yet is

- on which line a dead-code `info` (section 20) is reported for an unimported module and for declarations that span
  several lines;

- on which line a diagnostic for an error inside a closed text block (`"""…"""` or `u8"""…"""`, sections 2.7 and 2.8)
  is reported — such as an invalid escape sequence, a `\` directly followed by a line break, or a single surrogate in a
  `u8"""…"""` text block — whether on the line of the opening quotes or on the inner line where the construct stands;
- whether, after a `\` directly followed by a line break inside a character literal (sections 2.6 and 2.8), the closing
  `'` on the next line starts a second character literal and causes a follow-on error on that next line, or whether only
  one error is reported on the line of the opening `'`;
- on which line a diagnostic for `#target(…)`, `#arch(…)`, `#<`, or `>#` (sections 2.10, 16.1, and 16.3) is reported
  if inline directives may span multiple lines.

Examples:

```
#define BAD_INIT "wrong"               // diagnostic inside expanded tokens names this definition line

fn i32 demo(bool flag) {               // error: missing return is reported on this line of fn
  if (flag) {
    return 1;
  }
}

fn useMacro() {
  i32 v = BAD_INIT;                    // error: macro error is reported on this usage line (and names #define)
}
```

Counterexamples (reporting on the first declaration or at the end of a file instead of the opening line is wrong):

```
fn duplicate() {
  i32 x = 1;                           // not reported on this first line
  i32 x = 2;                           // error: duplicate declaration is reported on this second line
}

#ifdef OPEN                            // error: unclosed #ifdef is reported on this opening line, not at end of file
const i32 K = 1;
```

### 20.2 Follow-On Errors of the Parser

A **syntax error** is an error reported by the parser in one of the following grammatical cases:

- missing or unexpected tokens, or disallowed operator mixing (section 7.1);
- `import` outside the top level or after another top-level declaration (section 12.3);
- `import_from` inside a function, constructor, destructor, lambda, or `interface`, or missing `.Symbol`, `as`, a
  complete signature, or parameter names, or carrying a body (section 15);
- `DLL_PATH` missing `=`, a regular string literal `"…"` of type `str` (for example `u8"…"` instead of `"…"`), or `;`
  (section 15).

Errors checked only after parsing (such as unknown names, type mismatches, visibility errors, duplicate declaration
names, or missing files) are not syntax errors in the sense of this rule. Whether `DLL_PATH` outside the top level or
before an `import` declaration (section 15) and disallowed modifiers before `DLL_PATH` or `import_from` (sections 10.8
and 15) count as syntax errors in the sense of this rule or as errors checked after parsing *is not fixed yet*.

- After reporting a syntax error at a token, the parser skips tokens starting from that token up to and including the
  next `;`, or up to right before the next `}`, whichever comes first. If the syntax error is detected at `;`, that
  `;` is skipped; if it is detected at `}`, that `}` is not skipped. When `}` comes first inside a block (section 6),
  that `}` is not skipped and closes the enclosing block. The parser then continues with the next statement or
  declaration. What happens when recovery stops before `}` inside a `class` or `interface` body or at the top level
  *is not fixed yet*.
- After that syntax error, the parser does not report another syntax error until it has read a `;` or `}` that it did
  not skip.

**Clarification:** The `;` that the parser skipped when recovering from the syntax error does not end this suppression
of syntax errors; only a subsequent `;` or `}` that the parser reads without skipping it allows another syntax error to
be reported. Errors that are not syntax errors are not suppressed by this rule and do not trigger token skipping.

Examples (a non-skipped `;` and a non-skipped `}` end the suppression, so the later syntax error is reported):

```
fn recoverSemicolon() {
  i32 bad1 = ;                         // error: syntax error 1 (skips starting at ; and skips this ;)
  i32 ok = 1;                          // not skipped: this ; ends the suppression
  i32 bad2 = ;                         // error: syntax error 2 is reported
}

fn recoverBrace(bool flag) {
  if (flag) {
    i32 bad3 = + }                     // error: syntax error 3 (skips up to right before }; } closes the block)
  i32 bad4 = ;                         // error: syntax error 4 is reported
}
```

Counterexample (no non-skipped `;` or `}` stands between two syntax errors, so the second one is suppressed):

```
DLL_PATH missingValue;                 // error: syntax error 1 (its ; is skipped during recovery)
DLL_PATH notAString = 5;               // suppressed: no non-skipped ; or } was read after syntax error 1
```
