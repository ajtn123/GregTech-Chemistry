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
        final ChamberSchedule bank = new ChamberSchedule();
        final Demand[] offers = new Demand[SIZE];
        final Demand[] paid = new Demand[SIZE];
        final State[] blocked = new State[SIZE];
        final int[] duration = {40, 40, 40, 40};
        final int[] remaining = new int[SIZE];
        final int[] paidSerial = new int[SIZE];
        final int[] deliveries = new int[SIZE];
        final int[] lastDelivery = new int[SIZE];
        int feed = 100;
        int charges;
        int requests;
        int failCommit = -1;
        int fullOutputs;
        int stopped;
        int waits;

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
        public Demand prepare(int slot, int parallels, long power) {
            assertNull(paid[slot]);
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
    void invalidCostsAndOverflowCannotReserveExtraResources() {
        assertThrows(IllegalArgumentException.class, () -> new Demand(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Demand(1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Capacity(5, 0, 0));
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
}
