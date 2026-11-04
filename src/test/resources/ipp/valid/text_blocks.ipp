// Feature: text blocks (spec 2.7): `"` and `""` inside, escape sequences, `\"""` does not end the block, the
// closing `"""` on its own line or directly after the last character
// stage: M5

fn textBlocks() {
  str poem = """
      Roses are "red",
      violets are ""blue"".
      """;

  str withEscapes = """
      Tab:\there
      Escaped quotes: \"""
      """;

  str sameLine = """
      first
      second""";

  str empty = """
      """;

  str spacesAfterOpening = """
      only whitespace may follow the opening quotes
      """;

  u8[] bytes = u8"""
      UTF-8 text block with ä and €
      """;
}
