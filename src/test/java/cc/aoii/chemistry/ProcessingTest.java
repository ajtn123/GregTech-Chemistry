// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry;

import cc.aoii.chemistry.electrochemistry.ReactionBalance;
import cc.aoii.chemistry.machine.CrackingCurve;
import cc.aoii.chemistry.machine.MembraneWear;
import cc.aoii.chemistry.machine.ProcessLimits;
import cc.aoii.chemistry.machine.water.Purification;
import cc.aoii.chemistry.machine.water.Purification.GasCheck;
import cc.aoii.chemistry.machine.water.Purification.Laser;
import cc.aoii.chemistry.machine.water.Purification.ThermalCycle;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ProcessingTest {
    @Test
    void dissolutionRatioIsExactEvenForVeryLargeInputBanks() {
        assertTrue(ProcessLimits.balanced(60_000, 5_000, 30_000, 2_500));
        assertFalse(ProcessLimits.balanced(60_000, 5_001, 30_000, 2_500));
        assertFalse(ProcessLimits.balanced(0, 0, 30_000, 2_500));
        assertFalse(ProcessLimits.balanced(5, 5, 0, 0));
        assertTrue(ProcessLimits.balanced(Long.MAX_VALUE, Long.MAX_VALUE, 120_000, 120_000));
        assertFalse(ProcessLimits.balanced(Long.MAX_VALUE - 1, Long.MAX_VALUE, 120_000, 120_000));
    }

    @Test
    void exchangerChoosesOnePressureGradeAndFitsIntegerTanks() {
        assertFalse(ProcessLimits.highPressure(0));
        assertFalse(ProcessLimits.highPressure(600));
        assertTrue(ProcessLimits.highPressure(800));
        assertTrue(ProcessLimits.highPressure(Long.MAX_VALUE));
        assertTrue(25_600L * ProcessLimits.MAX_EXCHANGE_BATCHES <= Integer.MAX_VALUE);
        assertTrue(25_600L * (ProcessLimits.MAX_EXCHANGE_BATCHES + 1) > Integer.MAX_VALUE);
    }

    @Test
    void flowCellIsBoundedByOutputPowerAndMembrane() {
        assertEquals(0, ProcessLimits.discharge(100, 101, 90, 80));
        assertEquals(0, ProcessLimits.discharge(Long.MAX_VALUE, 0, 90, 80));
        assertEquals(3, ProcessLimits.discharge(399, 100, 90, 80));
        assertEquals(80, ProcessLimits.discharge(Long.MAX_VALUE, 1, 90, 80));
        assertEquals(25, ProcessLimits.discharge(Long.MAX_VALUE, 1, 25, 80));
    }

    @Test
    void electrodeRatiosAndChargeRounding() {
        assertEquals(new ReactionBalance(2, 1), ReactionBalance.cross(2, -4));
        assertNull(ReactionBalance.cross(2, 3));
        assertNull(ReactionBalance.cross(0, 1));
        assertNull(ReactionBalance.cross(Long.MIN_VALUE, 1));
        var charge = ReactionBalance.fuel(-1, 1, false, 5, 12, 100);
        assertEquals(1, charge.millibuckets());
        assertEquals(3, charge.balance().secondMultiplier());
        assertEquals(1, ReactionBalance.fuel(1, -1, true, Long.MAX_VALUE, Long.MAX_VALUE, 100).millibuckets());
        assertNull(ReactionBalance.fuel(1, -1, true, 1, Long.MAX_VALUE, 100));
        assertNull(ReactionBalance.fuel(1, -1, true, 0, 8, 100));
    }

    @Test
    void wearIsTheInverseOfTheParallelCap() {
        for (MembraneWear policy : MembraneWear.values()) {
            for (int life : new int[] {1, 2, 3, 5, 9, 100, 215, 216, 46_340, 46_341, 10_240_000}) {
                int limit = policy.limit(life);
                assertTrue(policy.cost(limit) <= life);
                if (limit != Integer.MAX_VALUE) assertEquals(life + 1, policy.cost(limit + 1));
            }
            assertEquals(0, policy.limit(-1));
        }
        assertEquals(16, MembraneWear.ADVANCED.limit(2));
        assertEquals(3, MembraneWear.ADVANCED.cost(17));
    }

    @Test
    void crackingConservesTheWarmYield() {
        var curve = new CrackingCurve(300, 900, 300, 20, 105);
        assertNull(curve.split(400, 299, 0));
        assertEquals(new CrackingCurve.Fractions(0, 400), curve.split(400, 300, 0));
        assertEquals(new CrackingCurve.Fractions(525, 525), curve.split(400, 600, 20));
        assertEquals(new CrackingCurve.Fractions(1050, 0), curve.split(400, 9999, 500));
        assertEquals(16, curve.parallelLimit(1000));
        assertNull(curve.split(Long.MAX_VALUE, 300, 1));
    }

    @Test
    void gradesOneAndTwoChooseStrongestAvailableBooster() {
        assertEquals(70, Purification.clarification(160, (grade, amount) -> false));
        assertEquals(100, Purification.clarification(160, (grade, amount) -> grade == 4 && amount == 10));
        assertEquals(90, Purification.clarification(160, (grade, amount) -> amount >= 80));
        assertEquals(0, Purification.ozoneChance(0));
        assertEquals(80, Purification.ozoneChance(1_020_000));
        assertEquals(100, Purification.ozonation(160, 1_020_000, (grade, amount) -> amount == 40));
        assertEquals(10_000, Purification.sediment(Integer.MAX_VALUE, limit -> 0));
        assertEquals(0, Purification.sediment(5_000, limit -> 3));
        assertEquals(new Purification.Backwash(1_010_000, 299_000, 5),
                Purification.Backwash.forClog(101, n -> n - 1));
    }

    @Test
    void dosingAndNeutralization() {
        assertEquals(100, Purification.flocculation(1_000_000));
        assertEquals(10.0 / 32, Purification.flocculation(150_000));
        assertTrue(Purification.neutral(Purification.addReagents(6, 100, 0)));
        assertFalse(Purification.neutral(Purification.addReagents(7, 0, 70)));
        assertEquals(0.01f, Purification.addReagents(7, 0, 10_000));
        assertEquals(14f, Purification.addReagents(7, 1_000, 0));
    }

    @Test
    void heatingNeedsAColdReturnAndCanOverheat() {
        var hot = new ThermalCycle(10_000, 1, false).heat(1, 0).finishTick();
        assertTrue(hot.heated());
        assertEquals(1, hot.chance());
        var cold = new ThermalCycle(100, 1, true).cool(100, 0).finishTick();
        assertEquals(new ThermalCycle(4, 34, false), cold);
        assertEquals(cold, cold.finishTick());
        var steam = new ThermalCycle(12_500, 34, true).heat(1, 0);
        assertTrue(steam.overheated());
        assertEquals(new ThermalCycle(298, 0, false), steam.finishTick());
    }

    @Test
    void laserAndDegassing() {
        var beam = new Laser(0, 0, 0).tick(true, false);
        assertEquals(79, beam.window());
        beam = beam.tick(false, true);
        for (int i = 0; i < 79; ++i) beam = beam.tick(false, true);
        assertEquals(0, beam.chance());
        assertEquals(10, beam.tick(false, true).chance());
        assertEquals(GasCheck.CLEAN, Purification.degas(0, 0, 0));
        assertEquals(GasCheck.CONTAMINATED, Purification.degas(0, 0, 1));
        assertEquals(GasCheck.WAITING, Purification.degas(5, 0, 0));
        assertEquals(GasCheck.CLEAN, Purification.degas(5, 6, 1));
        assertEquals(GasCheck.CONTAMINATED, Purification.degas(5, 4, 1));
        assertEquals(GasCheck.CONTAMINATED, Purification.degas(5, 5, 2));
    }

    @Test
    void quarkPairsAndRedstoneAreOneToOne() {
        Set<Integer> signals = new HashSet<>();
        for (int a = 0; a < 6; a++) {
            for (int b = a + 1; b < 6; b++) {
                int signal = Purification.pairSignal(a, b);
                assertTrue(signal >= 1 && signal <= 15);
                assertTrue(signals.add(signal));
                assertEquals(signal, Purification.pairSignal(b, a));
                assertTrue(Purification.paired(a, b, b, a));
                assertFalse(Purification.paired(a, b, b, b));
            }
        }
        assertEquals(15, signals.size());
    }

    @Test
    void eachStageFitsItsPowerBudgetEvenAtHugeVoltage() {
        for (var stage : Purification.Stage.values()) {
            for (long budget : new long[] {0, 1, 499, 1_000, 100_000, Long.MAX_VALUE}) {
                long factor = stage.powerFactor();
                long input = Purification.throughput(budget, factor, 4);
                assertTrue(input >= 0 && input <= 4_000);
                assertTrue(Purification.power(input, factor) <= budget);
            }
        }
        assertEquals(900, Purification.output(1_000));
    }
}
