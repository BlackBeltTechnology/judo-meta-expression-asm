# AGENTS.md — `adapter-asm-test/src/test/java/hu/blackbelt/judo/meta/expression`

Test fixtures for the expression-to-ASM adapter: one Northwind-style ASM and measure model, built in code. Sub-packages hold the tests.

| File | Purpose |
| --- | --- |
| `ExecutionContextOnAsmTest.java` | Builds `asmModel` in `setUp()` via `populateAsmModel()` and `measureModel` via `populateMeasureModel()`. Has no `@Test` method, and `setUp()` has no JUnit annotation, so JUnit never runs it; the runtime subpackage tests call `setUp()` themselves. `squareMillimetre` and `squareDecimetre` units pass `withRateDivisor(3.6)`, which looks wrong for area units. |
