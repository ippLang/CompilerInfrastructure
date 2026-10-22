package org.example.compiler.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


public record FileSource(Path path, String content) implements SourceFile {
  public static FileSource read(Path path) throws IOException {
    return new FileSource(path, Files.readString(path));
  }
}

