CompilerInfrastructure
======================

A compiler project in Java, built with Gradle.


REQUIREMENTS
------------

- Git
- JDK 21
- No Gradle installation is needed. Use the Gradle wrapper:
  ./gradlew on Linux and macOS, .\gradlew on Windows.


SETUP
-----

1. Clone

    git clone https://github.com/RikaCPP/CompilerInfrastructure.git
    cd CompilerInfrastructure

2. Git hooks (once per clone)

    ./gradlew setupGitHooks --console=plain

   The task asks before each step. To answer every question with "y":

    ./gradlew setupGitHooks -Pyes

3. Build and test

    ./gradlew test

Planned std Library.
--------------------
Development not started. Waiting for first compiled application with dll/lib.so import before starting std writing.
https://github.com/RikaCPP/ipp-std/tree/main

ipp-ide
--------
Planned IDE for i++. Development not started. Development starts, when compiler is finished mostly
https://github.com/RikaCPP/ipp-ide
