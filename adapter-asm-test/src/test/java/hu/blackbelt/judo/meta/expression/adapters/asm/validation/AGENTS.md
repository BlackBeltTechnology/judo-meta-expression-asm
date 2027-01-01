# AGENTS.md — `adapter-asm-test/src/test/java/hu/blackbelt/judo/meta/expression/adapters/asm/validation`

Base class, engine selector and timing test for the ASM expression validators, which run either EVL or the Java (Zeta) validator.

| File | Purpose |
| --- | --- |
| `AbstractExpressionAsmValidationTest.java` | Base class: `setModelAdapter`, `runValidation()`, `runValidation(expectedErrors, expectedWarnings)`. Java path is reflective and skipped when `ExpressionZetaValidator` is missing. A `ClassCastException` from Zeta becomes a skip. Javadoc example calls `initModels()`, which is not defined. |
| `ExpressionAsmValidationPerformanceTest.java` | Times EVL and Java validation: `compareValidatorPerformance`, `evlValidationBenchmark`, `javaValidationBenchmark`. Runs only when env `PERFORMANCE_TESTS` is `true`. Log calls use `{:.2f}`, which SLF4J does not format, so the placeholders print literally and the timings are not logged. `compareValidatorPerformance` asserts nothing about the timings. |
| `ValidatorType.java` | Enum `ValidatorType` with constants `EVL` and `JAVA`, selecting the validation engine. Javadoc says it is used with JUnit 5 parameterized tests. |
