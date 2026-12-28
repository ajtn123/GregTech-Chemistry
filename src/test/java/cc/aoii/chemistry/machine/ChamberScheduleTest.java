// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.machine.ChamberSchedule.Capacity;
import cc.aoii.chemistry.machine.ChamberSchedule.Demand;
import cc.aoii.chemistry.machine.ChamberSchedule.State;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static cc.aoii.chemistry.machine.ChamberSchedule.*;
import static cc.aoii.chemistry.machine.ChamberSchedule.State.*;
import static org.junit.jupiter.api.Assertions.*;

class ChamberScheduleTest {
    private static final Capacity FULL = new Capacity(4, 16, 2048);

    /** One feed token per order. Each token and rolled product gets a unique number. */
    private static final class Plant implements Jobs {
        final ChamberSchedule bank;
        final Demand[] offers;
        final Demand[] paid;
        final State[] blocked;
        final int[] duration;
        final int[] remaining;
        final int[] paidSerial;
        final int[] deliveries;
        final int[] lastDelivery;
        final int[] availableNitrogen;
        final int[] availableVacuum;
        int feed = 100;
        int charges;
        int requests;
        int failCommit = -1;
        int fullOutputs;
        int stopped;
        int waits;

        Plant() { this(ChamberLayout.PLANT); }

        Plant(ChamberLayout layout) {
            bank = new ChamberSchedule(layout);
            offers = new Demand[layout.size];
            paid = new Demand[layout.size];
            blocked = new State[layout.size];
            duration = new int[layout.size];
            remaining = new int[layout.size];
            paidSerial = new int[layout.size];
            deliveries = new int[layout.size];
            lastDelivery = new int[layout.size];
            availableNitrogen = new int[layout.size];
            availableVacuum = new int[layout.size];
            Arrays.fill(duration, 40);
        }

        void pass(Capacity capacity, boolean run, boolean search) {
            bank.visit(this, capacity, ~stopped, run, search);
        }

        @Override public Demand current(int slot) { return paid[slot]; }
        @Override public boolean finished(int slot) { return remaining[slot] == 0; }

        @Override
        public State advance(int slot) {
            assertNotNull(paid[slot]);
            if ((waits & (1 << slot)) != 0) return CONDITIONS;
            assertTrue(remaining[slot] > 0);
            remaining[slot]--;
            return RUNNING;
        }

        @Override
        public boolean export(int slot) {
            assertTrue(finished(slot));
            if ((fullOutputs & (1 << slot)) != 0) return false;
            assertTrue(paidSerial[slot] > lastDelivery[slot]);
            lastDelivery[slot] = paidSerial[slot];
            deliveries[slot]++;
            paid[slot] = null;
            return true;
        }

        @Override
        public Demand prepare(int slot, int parallels, long power, int nitrogen, int vacuum) {
            assertNull(paid[slot]);
            availableNitrogen[slot] = nitrogen;
            availableVacuum[slot] = vacuum;
            requests++;
            return feed <= 0 || blocked[slot] != null ? null : offers[slot];
        }

        @Override
        public State obstruction(int slot) {
            return blocked[slot] == null ? IDLE : blocked[slot];
        }

        @Override
        public boolean commit(int slot) {
            if (failCommit == slot) return false;
            assertTrue(feed > 0);
            feed--;
            paid[slot] = offers[slot];
            paidSerial[slot] = ++charges;
            remaining[slot] = duration[slot];
            return true;
        }
    }

    @Test
    void independentSettingsAndTheFourChamberPowerExample() {
        var plant = new Plant();
        plant.offers[0] = new Demand(4, 480);
        plant.offers[1] = new Demand(1, 120);
        plant.offers[2] = new Demand(1, 7);
        plant.offers[3] = new Demand(1, 30);
        plant.blocked[2] = IDLE;
        plant.blocked[3] = OUTPUT;
        plant.pass(FULL, false, true);
        assertEquals(0, plant.bank.drawn());
        plant.pass(FULL, true, false);
        assertEquals(600, plant.bank.drawn());
        assertEquals(OUTPUT, plant.bank.state(3));
        plant.blocked[2] = null;
        plant.pass(FULL, false, true);
        plant.pass(FULL, true, false);
        assertEquals(607, plant.bank.drawn());
        plant.blocked[3] = null;
        plant.pass(FULL, false, true);
        plant.pass(FULL, true, false);
        assertEquals(637, plant.bank.drawn());
        plant.stopped = 1 << 1;
        plant.pass(FULL, true, false);
        assertEquals(517, plant.bank.drawn());
        assertArrayEquals(new int[] {36, 37, 37, 38}, plant.remaining);
        assertEquals(PAUSED, plant.bank.state(1));
        assertEquals(4, plant.charges);
    }

    @Test
    void aPaidProductSurvivesABlockedOutletAndIsNeverRolledOrChargedTwice() {
        var plant = new Plant();
        plant.offers[0] = plant.offers[1] = new Demand(1, 120);
        plant.duration[0] = plant.duration[1] = 1;
        plant.pass(FULL, false, true);
        plant.fullOutputs = 1;
        plant.pass(FULL, true, false);
        assertEquals(240, plant.bank.drawn());
        for (int i = 0; i < 10; i++) {
            plant.pass(FULL, true, false);
            assertEquals(120, plant.bank.drawn());
            assertEquals(OUTPUT, plant.bank.state(0));
        }
        assertEquals(0, plant.deliveries[0]);
        assertEquals(11, plant.deliveries[1]);
        plant.fullOutputs = 0;
        plant.feed = 0;
        plant.pass(FULL, false, true);
        assertEquals(0, plant.deliveries[0]);
        plant.pass(FULL, true, false);
        assertEquals(1, plant.lastDelivery[0]);
        assertEquals(1, plant.deliveries[0]);
        assertEquals(13, plant.charges);
        assertEquals(120, plant.bank.drawn());
        plant.pass(FULL, true, true);
        assertEquals(0, plant.bank.drawn());
        assertEquals(1, plant.deliveries[0]);
    }

    @Test
    void contentionRotatesAcrossRestartsAndARejectedStartReleasesItsBudget() {
        var plant = new Plant();
        var cap = new Capacity(4, 2, 60);
        Arrays.fill(plant.offers, new Demand(2, 60));
        Arrays.fill(plant.duration, 1);
        plant.failCommit = 0;
        plant.feed = 1;
        plant.pass(cap, false, true);
        assertEquals(1, plant.charges);
        assertNotNull(plant.paid[1]);
        assertEquals(2, plant.bank.firstWaiting());
        plant.failCommit = -1;
        for (int i = 0; i < 40; i++) {
            plant.bank.restore(plant.bank.firstWaiting(), plant.bank.firstPaid());
            plant.feed = 1;
            plant.pass(cap, true, true);
            assertEquals(60, plant.bank.drawn());
            assertEquals(0, plant.feed);
            assertEquals(i + 2, plant.charges);
            assertNotNull(plant.paid[(i + 2) % 4]);
        }
        assertArrayEquals(new int[] {10, 10, 10, 10}, plant.deliveries);
    }

    @Test
    void removingPipesOrLosingStructureNeverPromotesOrReassignsPaidWork() {
        var plant = new Plant();
        Arrays.fill(plant.offers, new Demand(1, 30));
        plant.pass(FULL, false, true);
        int[] ids = plant.paidSerial.clone();
        plant.pass(new Capacity(BASE, 16, 2048), true, true);
        assertEquals(60, plant.bank.drawn());
        assertEquals(MISSING, plant.bank.state(2));
        assertEquals(MISSING, plant.bank.state(3));
        plant.pass(new Capacity(0, 0, 0), true, true);
        assertEquals(0, plant.bank.drawn());
        plant.pass(new Capacity(3, 16, 2048), true, true);
        assertEquals(90, plant.bank.drawn());
        plant.waits = 1;
        plant.pass(FULL, true, true);
        assertEquals(CONDITIONS, plant.bank.state(0));
        assertEquals(90, plant.bank.drawn());
        assertArrayEquals(ids, plant.paidSerial);
        assertArrayEquals(new int[] {38, 37, 38, 39}, plant.remaining);
    }

    @Test
    void weakerPowerSupplyRotatesExistingWorkWithoutStarvingTheSecondJob() {
        var plant = new Plant();
        plant.offers[0] = plant.offers[1] = new Demand(2, 60);
        plant.pass(FULL, false, true);
        for (int i = 0; i < 20; i++) {
            plant.bank.restore(plant.bank.firstWaiting(), plant.bank.firstPaid());
            plant.pass(new Capacity(2, 4, 90), true, false);
            assertEquals(60, plant.bank.drawn());
        }
        assertArrayEquals(new int[] {30, 30, 0, 0}, plant.remaining);
        assertEquals(4, plant.requests);
        assertEquals(2, plant.charges);
    }

    @Test
    void anObstructedJobDoesNotHoldPowerOrLanesNeededByOtherChambers() {
        var plant = new Plant();
        plant.offers[0] = plant.offers[1] = plant.offers[2] = new Demand(1, 60);
        plant.duration[1] = 1;
        plant.pass(new Capacity(3, 2, 120), false, true);
        assertEquals(2, plant.charges);
        plant.waits = 1;
        plant.fullOutputs = 2;
        plant.pass(new Capacity(3, 1, 60), true, false);
        assertEquals(CONDITIONS, plant.bank.state(0));
        assertEquals(OUTPUT, plant.bank.state(1));
        assertEquals(60, plant.bank.drawn());
        assertNotNull(plant.paid[2]);
        assertEquals(3, plant.charges);
        plant.pass(new Capacity(3, 1, 60), true, false);
        assertArrayEquals(new int[] {40, 0, 39, 0}, plant.remaining);
        assertEquals(60, plant.bank.drawn());
    }

    @Test
    void explicitLookupsCannotAdvanceOrReplacePaidJobs() {
        var plant = new Plant();
        Arrays.fill(plant.offers, new Demand(1, 50));
        plant.pass(FULL, false, true);
        int[] ids = plant.paidSerial.clone();
        for (int i = 0; i < 100; i++) plant.pass(FULL, false, true);
        assertEquals(4, plant.charges);
        assertEquals(4, plant.requests);
        assertEquals(0, plant.bank.drawn());
        assertArrayEquals(ids, plant.paidSerial);
        assertArrayEquals(plant.duration, plant.remaining);
    }

    @Test
    void pressureUsesTheRequestedPointAndOnlyAdditionalSimultaneousBatches() {
        for (int count : new int[] {1, 16, 256, 65536}) {
            assertEquals(0, ChamberPressure.required(0, count));
            assertEquals(0, ChamberPressure.required(100, count));
            for (int kpa : new int[] {101, 200, 345, 600}) {
                int needed = ChamberPressure.required(kpa, count);
                assertEquals(2 * (kpa - 100) * (count - 1), needed);
                assertEquals(count, ChamberPressure.limit(kpa, needed));
                if (needed > 0) assertEquals(count - 1, ChamberPressure.limit(kpa, needed - 1));
            }
        }
        assertEquals(Integer.MAX_VALUE, ChamberPressure.limit(100, 0));
        assertEquals(1, ChamberPressure.limit(600, 999));
        assertEquals(4, ChamberPressure.limit(600, 3000));
        assertEquals(16, ChamberPressure.limit(200, 3000));
        assertThrows(IllegalArgumentException.class, () -> ChamberPressure.limit(600, -1));
        assertThrows(IllegalArgumentException.class, () -> ChamberPressure.required(601, 1));
        assertThrows(IllegalArgumentException.class, () -> ChamberPressure.required(19, 2));
        assertThrows(IllegalArgumentException.class, () -> ChamberPressure.required(300, 0));
        assertThrows(ArithmeticException.class, () -> ChamberPressure.required(600, Integer.MAX_VALUE));
    }

    @Test
    void oneReservoirCannotBePromisedTwiceAndARejectedStartReleasesItsShare() {
        var plant = new Plant();
        var capacity = new Capacity(4, 16, 2048, 1000);
        plant.offers[0] = plant.offers[1] = plant.offers[2] = Demand.atPressure(2, 60, 600);
        plant.offers[3] = Demand.atPressure(4, 120, 100);
        plant.failCommit = 0;
        plant.pass(capacity, false, true);
        assertArrayEquals(new int[] {1000, 1000, 0, 0}, plant.availableNitrogen);
        assertEquals(2, plant.charges);
        assertNull(plant.paid[0]);
        assertNotNull(plant.paid[1]);
        assertNull(plant.paid[2]);
        assertEquals(NITROGEN, plant.bank.state(2));
        assertNotNull(plant.paid[3]);
        assertEquals(1000, plant.bank.reservedNitrogen());

        plant.failCommit = -1;
        plant.stopped = 1 << 1;
        plant.pass(capacity, true, true);
        assertEquals(3, plant.charges);
        assertEquals(PAUSED, plant.bank.state(1));
        assertEquals(120, plant.bank.drawn());
        assertEquals(1000, plant.bank.reservedNitrogen());
    }

    @Test
    void losingOneMillibucketPausesThePaidChargeAndBlockedOutputFreesTheGas() {
        var plant = new Plant();
        var full = new Capacity(2, 8, 120, 2000);
        plant.offers[0] = Demand.atPressure(3, 60, 600);
        plant.duration[0] = 2;
        plant.pass(full, false, true);
        plant.pass(full, true, false);
        assertEquals(1, plant.remaining[0]);
        plant.bank.restore(plant.bank.firstWaiting(), plant.bank.firstPaid());
        plant.offers[0] = null;
        plant.offers[1] = Demand.atPressure(1, 30, 600);
        var low = new Capacity(2, 8, 120, 1999);
        plant.pass(low, true, true);
        assertEquals(0, plant.bank.drawn());
        for (int i = 0; i < 10; i++) {
            plant.pass(low, true, true);
            assertEquals(NITROGEN, plant.bank.state(0));
            assertEquals(1, plant.remaining[0]);
            assertEquals(30, plant.bank.drawn());
            assertEquals(0, plant.bank.reservedNitrogen());
            assertEquals(2, plant.charges);
        }
        plant.fullOutputs = 1;
        plant.pass(full, true, true);
        assertEquals(90, plant.bank.drawn());
        assertEquals(OUTPUT, plant.bank.state(0));
        assertEquals(0, plant.bank.reservedNitrogen());
        plant.fullOutputs = 0;
        plant.pass(new Capacity(2, 8, 120), true, true);
        assertEquals(1, plant.lastDelivery[0]);
        assertEquals(1, plant.deliveries[0]);
        assertEquals(30, plant.bank.drawn());
        assertEquals(2, plant.charges);
    }

    @Test
    void aReducedSupplyRotatesBetweenPaidJobsWhileTheLowPressureChamberKeepsRunning() {
        var plant = new Plant();
        plant.offers[0] = Demand.atPressure(2, 80, 600);
        plant.offers[1] = Demand.atPressure(3, 80, 350);
        plant.offers[2] = Demand.atPressure(8, 60, 100);
        plant.pass(new Capacity(3, 16, 240, 2000), false, true);
        for (int i = 0; i < 20; i++) {
            plant.pass(new Capacity(3, 16, 240, 1000), true, false);
            assertEquals(140, plant.bank.drawn());
            assertEquals(1000, plant.bank.reservedNitrogen());
        }
        assertArrayEquals(new int[] {30, 30, 20, 0}, plant.remaining);
        assertEquals(3, plant.charges);
    }

    @Test
    void anOversizedJobCannotPinThePowerOrParallelRotation() {
        for (var capacity : new Capacity[] {new Capacity(4, 16, 90), new Capacity(4, 3, 2048)}) {
            var plant = new Plant();
            plant.offers[0] = new Demand(5, 120);
            plant.offers[1] = plant.offers[2] = new Demand(2, 60);
            plant.offers[3] = new Demand(1, 30);
            plant.pass(FULL, false, true);
            for (int i = 0; i < 20; i++) {
                plant.pass(capacity, true, false);
                int deferred = plant.bank.firstPaid();
                plant.pass(capacity, false, true);
                assertEquals(deferred, plant.bank.firstPaid());
                plant.bank.restore(plant.bank.firstWaiting(), deferred);
            }
            assertArrayEquals(new int[] {40, 30, 30, 20}, plant.remaining);
            assertEquals(4, plant.charges);
        }
    }

    @Test
    void completedWorkCanPassItsEntireReservoirToAWaitingChamberInTheSameVisit() {
        var plant = new Plant();
        plant.offers[0] = Demand.atPressure(3, 60, 350);
        plant.offers[1] = Demand.atPressure(2, 60, 600);
        var cap = new Capacity(2, 5, 120, 1000);
        plant.duration[0] = 1;
        plant.pass(cap, false, true);
        assertEquals(NITROGEN, plant.bank.state(1));
        plant.fullOutputs = 1;
        plant.pass(cap, true, false);
        assertEquals(OUTPUT, plant.bank.state(0));
        assertEquals(1000, plant.availableNitrogen[1]);
        assertEquals(1000, plant.bank.reservedNitrogen());
        assertEquals(RUNNING, plant.bank.state(1));
        assertEquals(60, plant.bank.drawn());
        assertEquals(2, plant.charges);
        plant.waits = 2;
        plant.pass(cap, true, false);
        assertEquals(CONDITIONS, plant.bank.state(1));
        assertEquals(0, plant.bank.drawn());
        assertEquals(0, plant.bank.reservedNitrogen());
    }

    @Test
    void everyEvacuatedParallelNeedsPumpCapacityAndNoNitrogen() {
        assertEquals(0, ChamberPressure.vacuumRequired(0, 4));
        assertEquals(0, ChamberPressure.vacuumRequired(100, 4));
        assertEquals(Integer.MAX_VALUE, ChamberPressure.vacuumLimit(600, 0));
        assertEquals(0, ChamberPressure.vacuumLimit(80, 19));
        assertEquals(2, ChamberPressure.vacuumLimit(80, ChamberPressure.vacuumCapacity(2)));
        assertEquals(4, ChamberPressure.vacuumLimit(90, ChamberPressure.vacuumCapacity(2)));
        for (int kpa = 20; kpa < 100; kpa++) {
            for (int count : new int[]{1, 3, 65536}) {
                int drop = ChamberPressure.vacuumRequired(kpa, count);
                assertEquals((100 - kpa) * count, drop);
                assertEquals(count, ChamberPressure.vacuumLimit(kpa, drop));
                assertEquals(count - 1, ChamberPressure.vacuumLimit(kpa, drop - 1));
                assertEquals(0, ChamberPressure.required(kpa, count));
            }
        }
        assertThrows(IllegalArgumentException.class, () -> ChamberPressure.vacuumRequired(19, 1));
        assertThrows(IllegalArgumentException.class, () -> ChamberPressure.vacuumCapacity(-1));
        assertThrows(IllegalArgumentException.class, () -> ChamberPressure.vacuumLimit(20, -1));
        assertThrows(ArithmeticException.class, () -> ChamberPressure.vacuumRequired(20, Integer.MAX_VALUE));
    }

    @Test
    void pumpAndReservoirAreIndependentAcrossPauseRestoreAndOutputBacklog() {
        var plant = new Plant();
        var full = new Capacity(4, 16, 240, 1000, 40);
        plant.offers[0] = Demand.atPressure(2, 60, 80);
        plant.offers[1] = Demand.atPressure(1, 30, 60);
        plant.offers[2] = Demand.atPressure(2, 60, 600);
        plant.duration[0] = 2;
        plant.pass(full, false, true);
        assertArrayEquals(new int[]{40, 0, 0, 0}, plant.availableVacuum);
        assertEquals(VACUUM, plant.bank.state(1));
        assertEquals(40, plant.bank.reservedVacuum());
        assertEquals(1000, plant.bank.reservedNitrogen());
        assertEquals(2, plant.charges);
        plant.offers[0] = null;
        plant.stopped = 1;
        plant.pass(full, true, true);
        assertEquals(PAUSED, plant.bank.state(0));
        assertEquals(3, plant.charges);
        plant.stopped = 0;
        plant.bank.restore(plant.bank.firstWaiting(), plant.bank.firstPaid());
        var low = new Capacity(4, 16, 240, 1000, 39);
        plant.pass(low, true, true);
        assertEquals(VACUUM, plant.bank.state(0));
        assertEquals(VACUUM, plant.bank.state(1));
        assertEquals(2, plant.remaining[0]);
        assertEquals(60, plant.bank.drawn());
        assertEquals(0, plant.bank.reservedVacuum());
        plant.fullOutputs = 1;
        for (int i = 0; i < 5; i++) plant.pass(full, true, true);
        assertEquals(OUTPUT, plant.bank.state(0));
        assertTrue(plant.remaining[1] < 40);
        assertEquals(40, plant.bank.reservedVacuum());
        plant.fullOutputs = 0;
        plant.pass(low, true, false);
        assertEquals(1, plant.lastDelivery[0]);
        assertEquals(1, plant.deliveries[0]);
        assertEquals(3, plant.charges);
        assertEquals(60, plant.bank.drawn());
    }

    @Test
    void failedPaymentAndFailedTicksReleaseVacuumInTheSamePass() {
        var plant = new Plant();
        var capacity = new Capacity(3, 8, 90, 0, 20);
        plant.failCommit = 0;
        Arrays.fill(plant.offers, Demand.atPressure(1, 30, 80));
        plant.pass(capacity, false, true);
        assertEquals(20, plant.availableVacuum[1]);
        assertEquals(RUNNING, plant.bank.state(1));
        assertEquals(VACUUM, plant.bank.state(2));
        plant.waits = 1 << 1;
        plant.pass(capacity, true, true);
        assertEquals(CONDITIONS, plant.bank.state(1));
        assertEquals(RUNNING, plant.bank.state(2));
        assertEquals(2, plant.charges);
        assertEquals(20, plant.bank.reservedVacuum());
    }

    @Test
    void invalidCostsAndOverflowCannotReserveExtraResources() {
        assertThrows(IllegalArgumentException.class, () -> new Demand(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Demand(1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Capacity(17, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Plant().pass(new Capacity(5, 5, 50), true, true));
        assertThrows(IllegalArgumentException.class, () -> new Capacity(4, 1, 30, -1));
        assertThrows(IllegalArgumentException.class, () -> new Capacity(4, 1, 30, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> new Demand(1, 30, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Demand(1, 30, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> new Demand(1, 30, 10, 10));
        var plant = new Plant();
        plant.offers[0] = new Demand(Integer.MAX_VALUE, 10);
        plant.offers[1] = new Demand(1, Long.MAX_VALUE - 1);
        plant.offers[2] = new Demand(1, 3);
        plant.offers[3] = new Demand(1, 1);
        var capacity = new Capacity(4, 2, Long.MAX_VALUE);
        plant.pass(capacity, false, true);
        assertEquals(PARALLELS, plant.bank.state(0));
        assertEquals(POWER, plant.bank.state(2));
        assertEquals(2, plant.charges);
        plant.pass(capacity, true, false);
        assertEquals(Long.MAX_VALUE, plant.bank.drawn());
    }

    @Test void complexExpandsByThreadCountAndUsesDifferentPortsOnTheTwoHalves() {
        var layout = ChamberLayout.COMPLEX;
        assertEquals(8, layout.installed(0));
        assertEquals(12, layout.installed(4));
        assertEquals(16, layout.installed(8));
        assertEquals(16, layout.installed(Integer.MAX_VALUE));
        assertEquals(16, layout.parallels(16, 2));
        assertEquals(1024, layout.parallels(16, 1024));
        assertEquals(Integer.MAX_VALUE, layout.parallels(16, Long.MAX_VALUE));
        for (int i = 0; i < layout.size; i++) {
            int color = layout.colorIndex(i);
            assertEquals(i, layout.address(color, layout.rear(i) ? 6 : 5));
            assertEquals(i, layout.address(color, layout.rear(i) ? 12 : 0));
            assertFalse(layout.acceptsSource(i, i + 1));
            assertTrue(layout.acceptsSource(i, 0));
            assertTrue(layout.acceptsSource(i, i == 15 ? 1 : 16));
            assertFalse(layout.acceptsSource(i, 17));
        }
        assertEquals(-1, layout.address(8, 0));
        assertEquals(-1, ChamberLayout.PLANT.address(4, 1));
        assertFalse(ChamberLayout.PLANT.acceptsSource(1, 1));
    }

    @Test void paidComplexJobsSurviveTwoDowngradesAndRotateOnOneAvailableAmp() {
        var bank = new Plant(ChamberLayout.COMPLEX);
        var full = new Capacity(16, 16, 16 * 120);
        Arrays.fill(bank.offers, new Demand(1, 120));
        bank.feed = 16;
        bank.pass(full, false, true);
        assertEquals(16, bank.charges);
        int[] ids = bank.paidSerial.clone();
        for (int i = 0; i < 16; i++) {
            bank.pass(new Capacity(16, 16, 120), true, false);
            assertEquals(120, bank.bank.drawn());
        }
        for (int left : bank.remaining) assertEquals(39, left);
        bank.pass(new Capacity(12, 12, 1440), true, false);
        bank.bank.restore(bank.bank.firstWaiting(), bank.bank.firstPaid());
        bank.pass(new Capacity(8, 8, 960), true, false);
        for (int slot = 0; slot < 16; slot++) {
            assertEquals(slot < 8 ? 37 : slot < 12 ? 38 : 39, bank.remaining[slot]);
            assertEquals(slot < 8 ? RUNNING : MISSING, bank.bank.state(slot));
        }
        assertArrayEquals(ids, bank.paidSerial);
        bank.fullOutputs = 1 << 15;
        for (int i = 0; i < 39; i++) bank.pass(full, true, true);
        assertEquals(OUTPUT, bank.bank.state(15));
        assertEquals(15, Arrays.stream(bank.deliveries).sum());
        bank.fullOutputs = 0;
        bank.pass(full, true, true);
        assertEquals(0, bank.bank.drawn());
        assertEquals(16, bank.charges);
        for (int n : bank.deliveries) assertEquals(1, n);
    }
}
