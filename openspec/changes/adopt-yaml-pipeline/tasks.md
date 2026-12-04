## Tasks for judo-meta-expression-asm

Part of feature: **adopt-yaml-pipeline**

# Module tasks — judo-meta-expression-asm (feature adopt-yaml-pipeline, branch feature/JNG-6460_AdoptYamlPipeline)

Source: master design D11 (spike `.orchestra/features/adopt-yaml-pipeline/spike-threadsafety-design.md`, patched copy `/tmp/jng6461-spike/overlay-a/src/AsmMeasureProvider.java`), spec expression-measure-adapter-concurrency, test-plan TP-35. Jira JNG-6461.

## 1. judo-meta-expression-asm (rank 6)

- [ ] 1.1 Test first: write TP-35 in `adapter-asm-test/.../AsmMeasureProviderTest` (reuse its setUp fixture); (1) fails today with 2 adapters.
- [ ] 1.2 `adapter-asm/.../AsmMeasureProvider.java`: replace the anonymous per-call `EContentAdapter` (`:126-174`) with a nested `MeasureChangeDispatcher extends EContentAdapter` and a static `of(ResourceSet)` that looks up or attaches it under `synchronized (resourceSet)` (same monitor as `ExpressionResourceIndex.of`). Handlers in a `CopyOnWriteArrayList`; dispatch keeps today's switch logic per handler; a `null` handler is NOT registered (no NPE on dispatch). No API change.
- [ ] 1.3 Existing suites (adapter-asm-test, builder-jql-asm-test) unchanged and green.
- [ ] 1.4 Update the directory `AGENTS.md` row for `AsmMeasureProvider`.

## F. Folded test tasks (test-plan.md, automated rows)

- [ ] Add unit test: CONC single measure dispatcher — in adapter-asm-test/src/test/java/hu/blackbelt/judo/meta/expression/adapters/asm/AsmMeasureProviderTest.java; copy harness glue from
      models/judo-meta-expression-asm/adapter-asm-test/src/test/java/hu/blackbelt/judo/meta/expression/adapters/asm/AsmMeasureProviderTest.java (its setUp measure fixture); Triple: (1)(2) the AsmMeasureProviderTest fixture, (3) Northwind measure model from a new XMI test resource / two AsmModelAdapters + a null registration; add a BaseMeasure; 4 threads x 200 freshly loaded ResourceSets at a barrier / exactly one measure-change adapter (today 2), null adds no handler; both handlers notified once, no NPE; no exception and dump equals the single-threaded reference
      (test-plan #TP-35)

