# AGENTS.md — `builder-jql-asm-test/src/test/java/hu/blackbelt/judo/meta/expression/builder/jql/asm`

JUnit 5 tests of the JQL expression builder and extractor against an ASM fixture built in code. Test classes extend `ExecutionContextOnAsmTest`.

| File | Purpose |
| --- | --- |
| `AsmJqlExpressionBindingTest.java` | Checks binding type mismatches: `testAttributeBinding` and `testReferenceBinding` set getters with `createGetterExpression` and compare exact EVL messages from `validateExpressionOnAsm`. |
| `AsmJqlExpressionBuilderTest.java` | Builds many JQL expressions in `createExpression` and validates them in `tearDown`. Adds a `schools` package in `populateAsmModel`. `test002` and `test003` have no descriptive names; `test003` asserts nothing itself; only the not-null check in `createExpression` and the `tearDown` validation apply. Commented-out `testSequences` (TODO) remains. |
| `AsmJqlExtractorTest.java` | Tests `extractExpressions()` on the fixture: `testExtract` checks extracted getters. `testIteratorNamesDoNotDependOnExtractionOrder` first rewrites the `categories` getter on `Order`, then compares with a copy of the ASM whose classifier lists are reversed. |
| `ExecutionContextOnAsmTest.java` | Base class: `populateAsmModel` builds the `demo` package and `populateMeasureModel` the `Time`, `MonthBasedTime`, `Mass`, `Length`, `Velocity`, `Area` and `Force` measures. `setUp()` is unannotated; subclasses call it from `@BeforeEach`. |
