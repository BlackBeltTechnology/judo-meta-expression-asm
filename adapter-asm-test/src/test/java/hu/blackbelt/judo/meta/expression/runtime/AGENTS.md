# AGENTS.md — `adapter-asm-test/src/test/java/hu/blackbelt/judo/meta/expression/runtime`

Runtime validation tests: expression models built in code over the ASM fixture, checked by EVL and Java (Zeta) validators.

| File | Purpose |
| --- | --- |
| `ExpressionModelForTest.java` | Static `createExpressionModel()` builds the shared expression model on `expression:test` over `demo::entities` types. Covers collection filters, sort, aggregates, temporal and switch expressions. In `decimalAggrExpr2` the `discount` attribute uses `odOrderDetailsIterator2`, but the aggregate iterates with `odOrderDetailsIterator3`. |
| `FullAsmTest.java` | Runs `test` for EVL and JAVA (`@EnumSource(ValidatorType.class)`) over `createExpressionModel()`. Expects no errors: `runValidation()` passes empty expected lists. `setUp` asserts `isValid()` on the model. |
| `IllegalAsmTest.java` | Runs `test` for EVL and JAVA and expects `ExpressionValidationException`. A run without it throws `AssertionError`. `setUp` navigates reference `shippers`, which the parent test does not define (it is `shipper`), so the failure may come from that, not the intended cause. |
| `MeasuredTest.java` | Builds model `expr` from four decimal arithmetic expressions. `testAdditionOfMeasuredConstants` expects error `MeasureOfAdditionIsValid`; the EVL text names `1[kg] + 10`. The other three get no explicit assertion; the whole model is validated against that one expected error. |
| `MinimalAsmTest.java` | Runs `test` for EVL and JAVA over `MinimalExpressionFactory.createMinimalExpression()` on model `expr:test`. Expects no errors: `runValidation()` passes empty expected lists. |
| `MinimalExpressionFactory.java` | Package-private abstract class with only static `createMinimalExpression()`. Returns 7 objects: integer, decimal `3.14`, string, boolean, literal `RED`, `Mass` measure name, and a `kilogram` measured decimal. |
