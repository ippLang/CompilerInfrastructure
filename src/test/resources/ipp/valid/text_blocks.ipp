// Feature: text blocks (spec 2.7)
// stage: M5

fn textBlocks() {
  str poem = """
      Roses are "red",
      violets are ""blue"".
      """;

  str withEscapes = """
      Tab:\there
      Escaped quotes: \"""
      Line continuation: one \
      line
      """;

  str empty = """
      """;

  str spacesAfterOpening = """
      only whitespace may follow the opening quotes
      """;

  u8[] bytes = u8"""
      UTF-8 text block with ä and €
      """;
}
