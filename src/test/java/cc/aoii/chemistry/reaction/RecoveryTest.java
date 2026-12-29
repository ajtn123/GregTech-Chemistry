// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.DUST;
import static org.junit.jupiter.api.Assertions.*;

class RecoveryTest {
    private static final Species ORE = Species.stream("test:ore", DUST);
    private static final Map<Species, Integer> FEED = Map.of(ORE, 1);

    @Test
    void requiresAnActualMixtureAnAssayNoteAndSomeYield() {
        assertThrows(IllegalArgumentException.class, () -> Recovery.of("", FEED, Map.of(CARBON, 1)));
        assertThrows(IllegalArgumentException.class, () -> Recovery.of("ore", FEED, Map.of()));
        assertThrows(IllegalArgumentException.class, () -> Recovery.of("ore", Map.of(), Map.of(ORE, 1)));
        assertThrows(IllegalArgumentException.class, () -> Recovery.of("ore", FEED, Map.of(CARBON, -1)));
        assertThrows(IllegalArgumentException.class,
                () -> Recovery.of("bypass", Map.of(CARBON, 1), Map.of(WATER, 1000)));
        assertThrows(IllegalArgumentException.class,
                () -> Recovery.of("bypass", Map.of(CARBON, 1), Map.of(), roll(CALCIUM, 1, 9999)));
    }

    @Test
    void rollsAreOrderedIndependentAndRequireAValidSolidYield() {
        assertThrows(IllegalArgumentException.class, () -> roll(WATER, 1000, 5000));
        assertThrows(IllegalArgumentException.class, () -> roll(CARBON, 0, 5000));
        assertThrows(IllegalArgumentException.class, () -> roll(CARBON, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> roll(CARBON, 1, 10_000));
        var one = roll(CARBON, 1, 5000);
        var two = roll(CARBON, 2, 1);
        var batch = Recovery.of("ore", FEED, Map.of(CARBON, 1), one, two, one);
        assertEquals(List.of(one, two, one), batch.rolls());
        assertEquals(1, batch.outputs().get(CARBON));
        assertThrows(UnsupportedOperationException.class, () -> batch.rolls().clear());
        assertThrows(UnsupportedOperationException.class, () -> batch.inputs().clear());
        assertThrows(UnsupportedOperationException.class, () -> batch.outputs().clear());
    }

    @Test
    void magneticSeparationCountsEachRollAgainstThreeSlotsAndHasNoFluidTanks() {
        var builder = new ReactionCatalog.Builder();
        var route = BASE.run(ELECTROMAGNETIC_SEPARATOR, "slag", 50, 120);
        var trace = roll(CARBON, 1, 1000);
        var full = Recovery.of("slag", FEED, Map.of(SALT, 1), trace, trace);
        assertThrows(IllegalArgumentException.class, () -> builder.recover("slag", full, route.circuit(1)));
        assertThrows(IllegalArgumentException.class, () -> builder.recover("slag",
                Recovery.of("slag", FEED, Map.of(SALT, 1), trace, trace, trace), route));
        assertThrows(IllegalArgumentException.class, () -> builder.recover("slag",
                Recovery.of("slag", Map.of(ORE, 1, WATER, 250), Map.of(SALT, 1)), route));
        assertThrows(IllegalArgumentException.class, () -> builder.recover("slag",
                Recovery.of("slag", FEED, Map.of(WATER, 250)), route));
        builder.recover("slag", full, route);
    }

    @Test
    void recoveriesRejectInversionScalingAndConflictingRollBindings() {
        var batch = Recovery.of("ore", FEED, Map.of(CARBON, 2));
        var route = BASE.run(CENTRIFUGE, "ore", 20, 30);
        var builder = new ReactionCatalog.Builder();
        assertThrows(IllegalArgumentException.class, () -> builder.recover("ore", batch, route.reversed()));
        assertThrows(IllegalArgumentException.class, () -> builder.recover("ore", batch, route.portion(2)));
        builder.recover("ore", batch, route);
        var other = Species.of(CARBON.id(), DUST, 1, "Ca");
        builder.recover("invalid", Recovery.of("ore", FEED, Map.of(), roll(other, 1, 5000)),
                BASE.run(CENTRIFUGE, "another", 20, 30));
        assertThrows(IllegalArgumentException.class, builder::build);
    }
}
