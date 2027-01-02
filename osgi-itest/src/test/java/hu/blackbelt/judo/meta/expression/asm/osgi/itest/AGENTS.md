# AGENTS.md — `osgi-itest/src/test/java/hu/blackbelt/judo/meta/expression/asm/osgi/itest`

Pax Exam OSGi integration tests for the ASM expression adapter, running on a Karaf container. Shared container setup lives in `KarafFeatureProvider`.

| File | Purpose |
| --- | --- |
| `ExpressionWithASMAdapterBundleITest.java` | Pax Exam test: `config()` installs the expression, ASM, measure and adapter bundles and provisions the `test` ASM, measure and `t002` expression models. `testBundleActive` checks five bundles are ACTIVE. `testModelValidation` expects one `MeasureOfAdditionIsValid` message for `(1[kg] + 10)`. The measure bundle's symbolic name ends in `-psm`. |
| `KarafFeatureProvider.java` | Shared Pax Exam helpers: `karafConfig(Class)` builds Karaf options, `getOsgiService`, `waitWebPage`, `sleepOrTimeout`, `assertBundleStarted`. `configureVmOptions()` passes a `systemProperty` name with a stray backtick before `unresolved.fail`, so the name is malformed. `getOsgiService` keeps its `ServiceTracker` open; the code comment calls this buggy. |
