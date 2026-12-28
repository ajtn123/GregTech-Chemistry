// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Direction.REVERSE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class MineralProcessingTest {
    private static final PackReagent.Keys KEYS = new PackReagent.Keys(PackFixture::id);

    @Test
    void crushedAndWashedGemsUseTheSameSlurryAndIndependentTraceRolls() {
        for (var name : List.of("ruby", "sapphire", "green_sapphire")) {
            var path = name + "_slurry";
            var feed = Species.stream("gtceu:" + path, LIQUID);
            var separation = CATALOG.find(CENTRIFUGE, path + "_centrifuging").batch();
            assertEquals(Map.of(feed, 3000), separation.inputs());
            for (var grade : List.of("crushed", "washed")) {
                var form = grade.equals("washed") ? PURIFIED_ORE : CRUSHED_ORE;
                var run = CATALOG.find(MIXER, path + "_from_" + grade + "_" + name);
                assertEquals(Map.of(Species.stream("gtceu:" + name, form), 2, AQUA_REGIA, 3000), run.batch().inputs());
                assertEquals(separation.inputs(), run.batch().outputs());
                assertEquals(1920, run.route().cost().euPerTick());
            }
            assertEquals(2, separation.outputs().get(IndustrialSalts.ALUMINIUM));
            assertEquals(2000, separation.outputs().get(DILUTED_HCL));
            assertEquals(name.equals("ruby"), separation.outputs().containsKey(dust("chromium", 1, "Cr")));
            assertEquals(name.equals("green_sapphire") ? 4 : 3, separation.rolls().size());
            assertEquals(name.equals("green_sapphire"), separation.rolls().getFirst().product().path().equals("beryllium"));
            assertTrue(separation.rolls().stream().allMatch(r -> r.chance() == 200 && r.count() == 1));
        }
    }

    @Test
    void fourFractionsDryToSixteenDifferentOxidesAndDoNotRequireCore() {
        var split = Reactions.standalone().find(CENTRIFUGE, "rare_earth_chlorides");
        assertEquals(List.of(Species.item("gtceu:hv_item_magnet").amount(1)), split.catalysts());
        var oxides = new HashSet<Species>();
        assertEquals(1000, split.batch().outputs().get(HYDROCHLORIC_ACID));
        for (var fraction : split.batch().outputs().keySet()) {
            if (fraction.equals(HYDROCHLORIC_ACID)) continue;
            var dry = CATALOG.find(DEHYDRATOR, fraction.path()).batch();
            assertEquals(250, split.batch().outputs().get(fraction));
            assertEquals(Map.of(fraction, 4000), dry.inputs());
            assertTrue(dry.outputs().isEmpty());
            assertEquals(4, dry.rolls().size());
            for (var roll : dry.rolls()) {
                assertTrue(oxides.add(roll.product()));
                assertEquals(4300, roll.chance());
                assertEquals(5, roll.count());
                assertEquals(roll.product().units(), roll.count());
            }
        }
        for (var metal : ResinColumn.values()) {
            assertEquals(metal != ResinColumn.PROMETHIUM, oxides.contains(metal.oxide()));
        }
    }

    @Test
    void digestionAndCentrifugingStayInDustGradesAndKeepTheSulfateBranches() {
        var first = CATALOG.find(DIGESTION, "rare_earth_oxide_dust");
        var second = CATALOG.find(DIGESTION, "rare_earth_metal_dust");
        var mixed = KEYS.dust(RARE_EARTH_METAL);
        var oxide = MineralProcessing.residue("rare_earth_oxide");
        assertEquals(1000, first.batch().inputs().get(RareEarthReactions.solution("rare_earth_chlorides")));
        assertEquals(1, first.batch().outputs().get(oxide));
        assertEquals(Map.of(oxide, 1, HYDROGEN, 1000), second.batch().inputs());
        assertEquals(Map.of(mixed, 1, WATER, 500), second.batch().outputs());
        var split = CATALOG.find(RARE_EARTH_CENTRIFUGE, "rare_earth_centrifugal");
        assertEquals(Map.of(mixed, 1), split.batch().inputs());
        assertEquals(17, split.batch().outputs().size());
        for (var metal : ResinColumn.values()) {
            var dust = metal.metal();
            assertEquals(1, split.batch().outputs().get(dust.grade(dust.id(), SMALL_DUST, 4)));
        }

        var digestion = CATALOG.find(DIGESTION, "naquadah_contain_rare_earth_dust");
        var grade = MineralProcessing.residue("naquadah_contain_rare_earth");
        assertEquals(1, digestion.batch().inputs().get(MineralProcessing.residue("naquadah_contain_rare_earth_fluoride")));
        assertEquals(1, digestion.batch().outputs().get(grade));
        assertEquals(6800, digestion.route().coil().kelvin());
        var product = CATALOG.find(RARE_EARTH_CENTRIFUGE, "adamantine_compounds_dust").batch();
        assertEquals(Map.of(grade, 1), product.inputs());
        assertEquals(List.of(new Recovery.Roll(KEYS.dust(ADAMANTINE_COMPOUNDS), 1, 5000)), product.rolls());
        for (var isotope : NaquadahReactions.Grade.values()) assertEquals(6, product.outputs().get(isotope.sulfate));
        assertNull(Reactions.standalone().find(DIGESTION, "rare_earth_metal_dust"));
        assertNull(Reactions.standalone().find(RARE_EARTH_CENTRIFUGE, "adamantine_compounds_dust"));
    }

    @Test
    void bothHydrideDirectionsPayForAnEntireResinAndTheTowerRetainsItsCarrier() {
        var forward = CATALOG.find(REACTOR, "tritium_hydride_output");
        var reverse = CATALOG.find(REACTION_FURNACE, "tritium_hydride_output_inverted");
        assertEquals(forward.reaction(), reverse.reaction());
        assertEquals(REVERSE, reverse.route().direction());
        assertEquals(2100, reverse.route().coil().kelvin());
        var catalyst = Species.stream("gregtech_chemistry:platinum_sdb_resin", CATALYST);
        for (var step : List.of(forward, reverse)) {
            assertTrue(step.catalysts().isEmpty());
            assertEquals(1, step.batch().inputs().get(catalyst));
            assertFalse(step.batch().outputs().containsKey(catalyst));
        }
        var tritium = Fractionation.isotope("tritium", "H-3");
        var hydride = Species.solution("gregtech_chemistry:tritium_hydride", 1000, HYDROGEN, tritium);
        assertEquals(Map.of(HYDROGEN, 1000, tritium, 1000, catalyst, 1), forward.batch().inputs());
        assertEquals(Map.of(hydride, 1000), forward.batch().outputs());
        assertEquals(Map.of(hydride, 1000, catalyst, 1), reverse.batch().inputs());
        assertEquals(Map.of(HYDROGEN, 1000, tritium, 1000), reverse.batch().outputs());
        var tower = CATALOG.find(DISTILLATION, "helium_iii_hydride_output");
        assertEquals(Map.of(hydride, 10000), tower.batch().inputs());
        assertEquals(Map.of(hydride, 9900, MineralProcessing.HELIUM_HYDRIDE, 100), tower.batch().outputs());
        var cuts = tower.distilleryCuts();
        assertEquals(2, cuts.size());
        assertEquals(Map.of(hydride, 9900), cuts.getFirst().batch().losses());
        assertEquals(Map.of(MineralProcessing.HELIUM_HYDRIDE, 100), cuts.getLast().batch().losses());
    }

    @Test
    void unsupportedOrUnaccountedAdditivesAndUnbalancedCarrierReturnsAreRejected() {
        var carrier = Species.stream("test:support", CATALYST);
        var acid = CATALOG.find(REACTOR, "ammonium_chloride_dust").equation();
        assertThrows(IllegalArgumentException.class, () -> Formulation.supported(acid, SODIUM.amount(1)));
        assertThrows(IllegalArgumentException.class, () -> Formulation.supported(acid, carrier.amount(0)));
        var lossy = CATALOG.find(REACTOR, "silver_oxide_dust").equation();
        assertThrows(IllegalArgumentException.class, () -> Formulation.supported(lossy, carrier.amount(1)));
        var trace = Species.stream("test:trace", LIQUID);
        var route = ReactionCatalog.Route.run(DISTILLATION, "invalid", 10, 30);
        for (int returned : List.of(0, 500, 899, 901, 1000)) {
            var mix = Recovery.of("trace", Map.of(WATER, 1000),
                    returned == 0 ? Map.of(trace, 100) : Map.of(WATER, returned, trace, 100));
            assertThrows(IllegalArgumentException.class, () -> new ReactionCatalog.Builder().recover("bad", mix, route));
        }
    }
}
