package hu.blackbelt.judo.meta.expression.adapters.asm;

/*-
 * #%L
 * JUDO :: Expression :: ASM Adapter Parent
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.StreamSupport;

import org.eclipse.emf.common.notify.Adapter;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EContentAdapter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.common.collect.ImmutableMap;

import hu.blackbelt.judo.meta.expression.ExecutionContextOnAsmTest;
import hu.blackbelt.judo.meta.expression.adapters.measure.MeasureChangedHandler;
import hu.blackbelt.judo.meta.expression.adapters.measure.MeasureProvider;
import hu.blackbelt.judo.meta.measure.BaseMeasure;
import hu.blackbelt.judo.meta.measure.Measure;
import hu.blackbelt.judo.meta.measure.Unit;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.measure.util.builder.MeasureBuilders;

public class AsmMeasureProviderTest extends ExecutionContextOnAsmTest {

    private MeasureProvider<Measure, Unit> measureProvider;

    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();
        measureProvider = new AsmMeasureProvider(measureModel.getResourceSet());
    }

    @AfterEach
    public void tearDown() {
        measureModel = null;
        measureProvider = null;
    }

    @Test
    public void testGetMeasureNamespace() {
        final Optional<Measure> length = getMeasureByName("Length");

        assertTrue(length.isPresent());
        assertThat(measureProvider.getMeasureNamespace(length.get()), is("demo::measures"));
    }

    @Test
    public void testGetMeasureName() {
        final Optional<Measure> length = measureProvider.getMeasures()
                .filter(m -> m.getUnits().stream().anyMatch(u -> "metre".equals(u.getName())))
                .findAny();

        assertTrue(length.isPresent());
        assertThat(measureProvider.getMeasureName(length.get()), is("Length"));
    }

    @Test
    public void testGetMeasure() {
        final Optional<Measure> length = measureProvider.getMeasure("demo::measures", "Length");

        final Optional<Measure> invalidName = measureProvider.getMeasure("demo::measures", "Price");
        final Optional<Measure> invalidNamespace = measureProvider.getMeasure("invalid::measures", "Length");
        final Optional<Measure> invalidNameAndNamespace = measureProvider.getMeasure("demo::measures", "Price");

        final Optional<Measure> expectedLength = getMeasureByName("Length");

        assertTrue(length.isPresent());
        assertThat(length, is(expectedLength));
        assertFalse(invalidName.isPresent());
        assertFalse(invalidNamespace.isPresent());
        assertFalse(invalidNameAndNamespace.isPresent());
    }

    @Test
    public void testBaseMeasuresOfBaseMeasure() {
        final Measure length = getMeasureByName("Length").get();

        assertThat(measureProvider.getBaseMeasures(length).map(), is(Collections.singletonMap(length, 1)));
    }

    @Test
    public void testBaseMeasuresOfDerivedMeasure() {
        final Measure length = getMeasureByName("Length").get();
        final Measure area = getMeasureByName("Area").get();
        final Measure mass = getMeasureByName("Mass").get();
        final Measure time = getMeasureByName("Time").get();
        final Measure force = getMeasureByName("Force").get();

        assertThat(measureProvider.getBaseMeasures(area).map(), is(Collections.singletonMap(length, 2)));
        assertThat(measureProvider.getBaseMeasures(force).map(), is(ImmutableMap.of(
                mass, 1,
                length, 1,
                time, -2
        )));
    }

    @Test
    public void testGetUnits() {
        final Measure length = getMeasureByName("Length").get();

        assertThat(new HashSet<>(measureProvider.getUnits(length)), is(new HashSet<>(length.getUnits())));
    }

    @Test
    public void testIsDurationSupportingAddition() {
        final Unit second = getUnitByName("millisecond").get();
        final Unit metre = getUnitByName("metre").get();
        final Unit microsecond = getUnitByName("microsecond").get();
        final Unit month = getUnitByName("month").get();

        assertTrue(measureProvider.isDurationSupportingAddition(second));
        assertFalse(measureProvider.isDurationSupportingAddition(metre));
        assertFalse(measureProvider.isDurationSupportingAddition(microsecond));
        assertFalse(measureProvider.isDurationSupportingAddition(month));
    }

    @Test
    public void testGetUnitByNameOrSymbol() {
        final Optional<Measure> length = getMeasureByName("Length");
        final Optional<Unit> metre = getUnitByName("metre");
        final Optional<Measure> time = getMeasureByName("Time");
        final Optional<Unit> halfDay = getUnitByName("halfDay");

        assertThat(measureProvider.getUnitByNameOrSymbol(length, "metre"), is(metre));
        assertThat(measureProvider.getUnitByNameOrSymbol(Optional.empty(), "metre"), is(metre));
        assertThat(measureProvider.getUnitByNameOrSymbol(length, "m"), is(metre));
        assertThat(measureProvider.getUnitByNameOrSymbol(Optional.empty(), "m"), is(metre));
        assertThat(measureProvider.getUnitByNameOrSymbol(time, "halfDay"), is(halfDay));
        assertFalse(measureProvider.getUnitByNameOrSymbol(time, null).isPresent()); // units are not compared by symbol if is it not defined
        assertThat(measureProvider.getUnitByNameOrSymbol(Optional.empty(), "halfDay"), is(halfDay));
        assertFalse(measureProvider.getUnitByNameOrSymbol(Optional.empty(), null).isPresent()); // nothing is defined
    }

    @Test
    public void testGetMeasures() {
        assertThat(measureProvider.getMeasures().count(), is(7L));
    }

    // TP-35 [CONC single measure dispatcher] (JNG-6461, design D11)

    @Test
    public void testSingleMeasureChangeAdapterPerResourceSet() {
        final ResourceSet measureResourceSet = measureModel.getResourceSet();

        new AsmModelAdapter(asmModel.getResourceSet(), measureResourceSet);
        new AsmModelAdapter(asmModel.getResourceSet(), measureResourceSet);
        new AsmMeasureProvider(measureResourceSet).setMeasureChangeHandler(null);

        assertEquals(1, contentAdapters(measureResourceSet), "content adapters on the measure ResourceSet");
        for (final EObject o : allEObjects(measureResourceSet)) {
            assertEquals(1, contentAdapters(o), "content adapters on " + o);
        }
    }

    @Test
    public void testEveryHandlerNotifiedOnceAndNullHandlerIgnored() {
        final ResourceSet measureResourceSet = measureModel.getResourceSet();
        new AsmModelAdapter(asmModel.getResourceSet(), measureResourceSet);
        new AsmModelAdapter(asmModel.getResourceSet(), measureResourceSet);
        final CountingHandler first = new CountingHandler();
        final CountingHandler second = new CountingHandler();
        new AsmMeasureProvider(measureResourceSet).setMeasureChangeHandler(first);
        new AsmMeasureProvider(measureResourceSet).setMeasureChangeHandler(null);
        new AsmMeasureProvider(measureResourceSet).setMeasureChangeHandler(second);

        final BaseMeasure temperature = MeasureBuilders.newBaseMeasureBuilder()
                .withName("Temperature").withNamespace("demo::measures")
                .withUnits(MeasureBuilders.newUnitBuilder().withName("kelvin").withSymbol("K").build())
                .build();
        measureResourceSet.getResources().get(0).getContents().add(temperature);

        assertEquals(1, first.added.get());
        assertEquals(1, second.added.get());
        assertEquals(0, first.changed.get() + first.removed.get());
        assertEquals(0, second.changed.get() + second.removed.get());
    }

    @Test
    public void testConcurrentAdapterConstructionDoesNotCorruptMeasureModel() throws Exception {
        final int threads = 4;
        final int iterations = 200;
        final File northwindMeasure = new File(AsmMeasureProviderTest.class.getResource("/northwind-measure.model").toURI());
        final String reference = dump(loadMeasure(northwindMeasure));
        final ResourceSet asmResourceSet = asmModel.getResourceSet();

        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            for (int i = 0; i < iterations; i++) {
                final ResourceSet measureResourceSet = loadMeasure(northwindMeasure);
                final CyclicBarrier barrier = new CyclicBarrier(threads);
                final List<Future<?>> futures = new ArrayList<>();
                for (int t = 0; t < threads; t++) {
                    futures.add(executor.submit(() -> {
                        barrier.await();
                        new AsmModelAdapter(asmResourceSet, measureResourceSet);
                        return null;
                    }));
                }
                for (final Future<?> future : futures) {
                    future.get(60, TimeUnit.SECONDS); // rethrows any construction failure
                }
                assertEquals(1, contentAdapters(measureResourceSet), "iteration " + i + ": content adapters");
                assertEquals(reference, dump(measureResourceSet), "iteration " + i + ": measure model dump");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private static ResourceSet loadMeasure(final File file) throws Exception {
        return MeasureModel.loadMeasureModel(MeasureModel.LoadArguments.measureLoadArgumentsBuilder()
                .file(file).name("northwind").validateModel(false)).getResourceSet();
    }

    private static List<EObject> allEObjects(final ResourceSet resourceSet) {
        final List<EObject> result = new ArrayList<>();
        for (final Resource resource : new ArrayList<>(resourceSet.getResources())) {
            resource.getAllContents().forEachRemaining(result::add);
        }
        return result;
    }

    private static int contentAdapters(final Notifier notifier) {
        int count = 0;
        for (final Adapter adapter : notifier.eAdapters()) {
            if (adapter instanceof EContentAdapter) {
                count++;
            }
        }
        return count;
    }

    /** Canonical text dump: class, URI fragment and every non-derived, non-transient feature value. */
    private static String dump(final ResourceSet resourceSet) {
        final StringBuilder sb = new StringBuilder();
        for (final EObject o : allEObjects(resourceSet)) {
            sb.append(o.eClass().getName()).append(' ').append(fragment(o)).append('{');
            for (final EStructuralFeature feature : o.eClass().getEAllStructuralFeatures()) {
                if (feature.isDerived() || feature.isTransient()) {
                    continue;
                }
                final Object value = o.eGet(feature, false);
                sb.append(feature.getName()).append('=');
                if (value instanceof Collection) {
                    sb.append('[');
                    for (final Object element : (Collection<?>) value) {
                        sb.append(element instanceof EObject ? fragment((EObject) element) : String.valueOf(element)).append(',');
                    }
                    sb.append(']');
                } else {
                    sb.append(value instanceof EObject ? fragment((EObject) value) : String.valueOf(value));
                }
                sb.append(';');
            }
            sb.append("}\n");
        }
        return sb.toString();
    }

    private static String fragment(final EObject o) {
        return o.eResource() == null ? "<detached>" : o.eResource().getURIFragment(o);
    }

    private static final class CountingHandler implements MeasureChangedHandler<Measure> {
        private final AtomicInteger added = new AtomicInteger();
        private final AtomicInteger changed = new AtomicInteger();
        private final AtomicInteger removed = new AtomicInteger();

        @Override
        public void measureAdded(final Measure measure) {
            added.incrementAndGet();
        }

        @Override
        public void measureChanged(final Measure measure) {
            changed.incrementAndGet();
        }

        @Override
        public void measureRemoved(final Measure measure) {
            removed.incrementAndGet();
        }
    }

    private Optional<Measure> getMeasureByName(final String measureName) {
        final Iterable<Notifier> measureContents = measureModel.getResourceSet()::getAllContents;
        return StreamSupport.stream(measureContents.spliterator(), true)
                .filter(e -> Measure.class.isAssignableFrom(e.getClass())).map(e -> (Measure) e)
                .filter(m -> measureName.equals(m.getName()))
                .findAny();
    }

    private Optional<Unit> getUnitByName(final String unitName) {
        final Iterable<Notifier> measureContents = measureModel.getResourceSet()::getAllContents;
        return StreamSupport.stream(measureContents.spliterator(), true)
                .filter(e -> Measure.class.isAssignableFrom(e.getClass())).map(e -> (Measure) e)
                .map(m -> m.getUnits().stream().filter(u -> unitName.equals(u.getName())).findAny())
                .filter(u -> u.isPresent()).map(u -> u.get())
                .findAny();
    }
}
