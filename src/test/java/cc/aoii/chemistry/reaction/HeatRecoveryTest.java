// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.Species.Form.GAS;
import static org.junit.jupiter.api.Assertions.*;

class HeatRecoveryTest {
    @Test
    void bothInstallationsUseTheSameTwoLoops() {
        var cycles = Reactions.CATALOG.exchanges();
        assertEquals(cycles, PackFixture.CATALOG.exchanges());
        assertEquals(cycles, Reactions.standalone().exchanges());
        assertEquals(List.of("hot_sodium_potassium", "supercritical_sodium_potassium"),
                cycles.stream().map(HeatRecovery::path).toList());
        var hot = cycles.getFirst();
        var critical = cycles.getLast();
        assertEquals(WATER, hot.water());
        assertEquals(DISTILLED_WATER, critical.water());
        assertEquals(STEAM, hot.startup());
        assertEquals("gregtech_chemistry:high_pressure_steam", hot.continuous().id());
        assertEquals(hot.continuous(), critical.startup());
        assertEquals("gregtech_chemistry:supercritical_steam", critical.continuous().id());
        assertEquals(List.of(1, 25_600, 6400), List.copyOf(hot.preview().values()));
        assertEquals(List.of(1, 6400, 1600), List.copyOf(critical.preview().values()));
    }

    @Test
    void warmupRequiresFortyContinuousSecondsAndSelectsExactlyOneSteamGrade() {
        assertEquals(200, HeatRecovery.CYCLE_TICKS);
        for (var cycle : Reactions.CATALOG.exchanges()) {
            assertEquals(List.of(cycle.hot(), cycle.water()), List.copyOf(cycle.inputs().keySet()));
            assertEquals(List.of(1, 160), List.copyOf(cycle.inputs().values()));
            assertEquals("gtceu:sodium_potassium", cycle.coolant().id());
            for (long previous : new long[] {0, 200, 400, 600, 601, 799, 800, 1000, Long.MAX_VALUE, 0}) {
                var grade = previous >= 800 ? cycle.continuous() : cycle.startup();
                var outputs = cycle.outputs(previous);
                assertEquals(List.of(cycle.coolant(), grade), List.copyOf(outputs.keySet()));
                assertEquals(1, outputs.get(cycle.coolant()));
                assertEquals(cycle.preview().get(grade), outputs.get(grade));
                assertEquals(25_600L * grade.units(), (long) outputs.get(grade) * grade.atoms().get("O") * 1000);
            }
        }
    }

    @Test
    void rejectsChangedCoolantInvalidSteamAndDuplicatePrograms() {
        var loop = Reactions.CATALOG.exchanges().getFirst();
        var cold = loop.coolant();
        assertThrows(IllegalArgumentException.class,
                () -> new HeatRecovery(loop.hot(), WATER, WATER, STEAM, loop.continuous()));
        for (var bad : List.of(STEAM, WATER, HYDROGEN, Species.of("test:wet", GAS, 249, "H2O"))) {
            assertThrows(IllegalArgumentException.class, () -> new HeatRecovery(loop.hot(), cold, WATER, STEAM, bad));
        }
        var catalog = new ReactionCatalog.Builder();
        catalog.exchange(loop);
        assertThrows(IllegalArgumentException.class, () -> catalog.exchange(loop));
    }
}
