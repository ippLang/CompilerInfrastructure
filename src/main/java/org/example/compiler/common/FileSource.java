// ERZEUGT aus common/common.gen – nicht von Hand ändern.
package org.example.compiler.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public record FileSource(Path path, String content) implements SourceFile {

  public static FileSource read(Path path) throws IOException {
    return new FileSource(path, normalizeFileEndings(Files.readString(path)));
  }

  private static String normalizeFileEndings(String s){
    return s.replace("\r\n","\n").replace('\r', '\n');
  }
}
