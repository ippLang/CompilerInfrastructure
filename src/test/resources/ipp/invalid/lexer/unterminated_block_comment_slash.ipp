// In `/*/`, the `*` belongs to the `/*`, so `/*/` does not close the block comment it begins (spec 2.1, first
// clarification). The block comment below is therefore never closed, which is an error on the line of the `/*`
// (spec 2.1; README, section Where an error is reported).
// stage: M1
// expect-error
/*/ the star of the opening belongs to it, and no closing follows
