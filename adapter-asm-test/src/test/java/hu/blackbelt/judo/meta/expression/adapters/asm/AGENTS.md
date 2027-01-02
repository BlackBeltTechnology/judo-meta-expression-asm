# AGENTS.md — `adapter-asm-test/src/test/java/hu/blackbelt/judo/meta/expression/adapters/asm`

JUnit tests for the ASM adapters of the expression module: `AsmModelAdapter` and `AsmMeasureProvider` against the Northwind-style ASM and measure models from the parent test class (except `AsmModelAdapterDimensionTest`, which uses a mock).

| File | Purpose |
| --- | --- |
| `AsmMeasureProviderTest.java` | Tests `AsmMeasureProvider`: `getMeasure`, `getBaseMeasures`, `getUnitByNameOrSymbol`, `isDurationSupportingAddition`, 7 measures, change adapter and handlers. One concurrency test builds `AsmModelAdapter` on `/northwind-measure.model`: 200 iterations, 4 threads. |
| `AsmMeasureSupportTest.java` | Tests `getUnit` for measured attributes. `discount` is on OrderDetail and `url` is not defined on Product, so those asserts pass on missing attributes. The `unitPrice` comment says an annotation without `unit` is added, but no test adds one. |
| `AsmModelAdapterDimensionTest.java` | Tests `MeasureAdapter.getDimension` with a Mockito-mocked `ModelAdapter` whose `getUnit` is stubbed. Adds and removes base and derived measures in `resource` and checks the resulting dimension maps. Static import `is` is declared twice. |
| `AsmModelAdapterTest.java` | Tests `AsmModelAdapter` lookups: `buildTypeName`, `get`, `getTarget`, `getAttribute`, `getAttributeType`, `getSuperTypes`, `contains`, `getUnit`. `testGetUnit` has placeholder `TODO` unit and measure names as negative cases. |
