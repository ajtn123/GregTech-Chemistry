// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.RareEarthReagents.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.ResinColumn.*;
import static cc.aoii.chemistry.reaction.ResinColumn.Grade.*;
import static org.junit.jupiter.api.Assertions.*;

class RareEarthReactionsTest {
    @Test
    void allThreeOxalicAcidBatchesRequireOneReusableVanadiaDust() {
        var ethanol = CATALOG.find(LARGE_REACTOR, "oxalic_acid21");
        var methanol = CATALOG.find(LARGE_REACTOR, "oxalic_acid22");
        var sugar = CATALOG.find(LARGE_REACTOR, "oxalic_acid23");
        assertEquals(List.of(ethanol, methanol, sugar), CATALOG.candidates(VANADIA.id(), VANADIA.form()));
        for (var plan : List.of(ethanol, methanol, sugar)) {
            assertEquals(VANADIA.amount(1), plan.catalysts().getFirst());
            assertTrue(plan.requirements().contains(VANADIA));
            assertFalse(plan.batch().inputs().containsKey(VANADIA));
            assertFalse(plan.batch().outputs().containsKey(VANADIA));
            assertTrue(plan.batch().losses().isEmpty());
        }
        assertEquals(Map.of(OXYGEN, 45000, liquid("ethanol", "C2H6O"), 9000), ethanol.batch().inputs());
        assertEquals(Map.of(OXALIC_ACID, 9000, WATER, 18000), ethanol.batch().outputs());
        assertEquals(Map.of(OXALIC_ACID, 9000, WATER, 9000), methanol.batch().outputs());
        assertEquals(Map.of(dust("sugar", 3, "CH2O"), 18, NITRIC_ACID, 6000), sugar.batch().inputs());
        assertEquals(Map.of(OXALIC_ACID, 3000, NITRIC_OXIDE, 6000, WATER, 6000), sugar.batch().outputs());
    }

    @Test
    void reusableCatalystIsIndependentOfBatchSizeAndCannotDoubleAsAFeedOrProduct() {
        var builder = new ReactionCatalog.Builder();
        var eq = CATALOG.find(LARGE_REACTOR, "oxalic_acid23").equation();
        var route = RARE_EARTH.run(LARGE_REACTOR, "test", 100, 120).portion(3);
        var rule = ReactionCatalog.Method.RULE;
        for (var invalid : List.of(VANADIA.amount(0), WATER.amount(1), dust("sugar", 3, "CH2O").amount(1))) {
            assertThrows(IllegalArgumentException.class, () -> builder.add("test", rule, eq, route.using(invalid)));
        }
        assertThrows(IllegalArgumentException.class, () -> builder.add("test", rule, eq.reverse(),
                route.using(dust("sugar", 3, "CH2O").amount(1))));
        builder.add("test", rule, eq, route.using(VANADIA.amount(1)));
        var plan = builder.build().find(LARGE_REACTOR, "test");
        assertEquals(eq.portion(3), plan.equation());
        assertEquals(VANADIA.amount(1), plan.catalysts().getFirst());
    }

    @Test
    void ceriumOxalateCancelsAndAcidReturnEqualsTheChlorideWashDemand() {
        var wash = CATALOG.find(REACTOR, "cerium_chloride_powder19").batch();
        var precipitate = CATALOG.find(LARGE_REACTOR, "cerium_oxalate_powder20").equation();
        var calcine = CATALOG.find(REACTION_FURNACE, "cerium_oxalate_powder25").equation();
        assertEquals(20, precipitate.outputs().get(CERIUM_OXALATE));
        var net = Equation.combine(precipitate, calcine);
        assertEquals(Map.of(CERIUM_CHLORIDE, 8, OXALIC_ACID, 3000, CARBON, 3), net.inputs());
        assertEquals(Map.of(CERIUM.oxide(), 5, CARBON_MONOXIDE, 9000, HYDROCHLORIC_ACID, 6000), net.outputs());
        assertEquals(net.inputs().get(CERIUM_CHLORIDE), 8 * wash.outputs().get(CERIUM_CHLORIDE));
        assertEquals(net.outputs().get(HYDROCHLORIC_ACID), 8 * wash.inputs().get(HYDROCHLORIC_ACID));
        assertEquals(750, wash.inputs().get(liquid("hydrofluoric_acid", "HF")));
    }

    @Test
    void eachColumnNeedsFourPolymerizerPassesAndEightSpentCopperCharges() {
        var feed = CATALOG.find(LARGE_REACTOR, "make_p507_1");
        var synthesis = CATALOG.find(POLYMERIZER, "make_p507_2");
        assertTrue(feed.catalysts().isEmpty());
        assertEquals(1, feed.batch().inputs().get(Species.stream("gtceu:copper", Species.Form.CATALYST)));
        assertEquals(POLYMERIZATION, synthesis.route().group());
        assertEquals(new OperatingWindow.Cost(1200, 1920), synthesis.route().cost());
        assertEquals(2 * feed.batch().outputs().get(ETHYL_HEXANOL), synthesis.batch().inputs().get(ETHYL_HEXANOL));
        assertEquals(Map.of(EXTRACTANT, 1000), synthesis.batch().outputs());
        assertThrows(IllegalArgumentException.class, () -> synthesis.equation().reverse());
        for (var column : CATALOG.resins()) {
            assertEquals(4 * synthesis.batch().outputs().get(EXTRACTANT), column.engravingFeeds().get(EXTRACTANT));
        }
    }

    @Test
    void duplicateRollsAndWetSifterInputsSurviveOreProcessing() {
        var bath = CATALOG.find(CHEMICAL_BATH, "uranium_filter_residue_powder12").batch();
        assertEquals(List.of(4000, 3000, 2000, 1000), bath.rolls().stream().map(Recovery.Roll::chance).toList());
        assertTrue(bath.rolls().stream().allMatch(r -> r.product().id().equals("gtceu:uranium_235") && r.count() == 1));
        var dilution = CATALOG.find(DISSOLUTION, "samarium_rare_earth_slurry37").batch();
        assertEquals(List.of(9000, 6000), dilution.rolls().stream().map(Recovery.Roll::chance).toList());
        assertTrue(dilution.rolls().stream().allMatch(r -> r.product().path().equals("neodymium_rare_earth_concentrate")
                && r.count() == 10));
        for (var path : List.of("diluted_monazite_slurry3", "filtered_fluoro_carbon_lanthanide_slurry52")) {
            var batch = CATALOG.find(SIFTER, path).batch();
            assertEquals(5, batch.rolls().size());
            assertTrue(batch.outputs().isEmpty());
            assertEquals(List.of(1000), List.copyOf(batch.inputs().values()));
            assertEquals(Species.Form.LIQUID, batch.inputs().keySet().iterator().next().form());
        }
    }

    @Test
    void reductionUsesTenDustsOfEachOxideAndHonorsTheFurnaceGate() {
        for (var column : CATALOG.resins()) {
            var plan = CATALOG.find(REACTION_FURNACE, column.metal().path() + "_dust");
            assertEquals(ROASTING, plan.route().group());
            assertEquals(2500, plan.route().coil().kelvin());
            assertEquals(new OperatingWindow.Cost(200, 480), plan.route().cost());
            assertEquals(Map.of(column.oxide(), 10, CARBON, 3), plan.equation().inputs());
            assertEquals(Map.of(column.metal(), 4, CARBON_DIOXIDE, 3000), plan.equation().outputs());
        }
    }

    @Test
    void mixedFractionKeepsAllSeventeenSmallDustSlotsAndOneRemainingLiquid() {
        var first = CATALOG.find(RARE_EARTH_CENTRIFUGE, "samarium_chloride_concentrate_solution69");
        var second = CATALOG.find(RARE_EARTH_CENTRIFUGE, "samarium_chloride_concentrate_solution70");
        assertEquals(Map.of(ENRICHED.solution(), 1000), first.batch().inputs());
        assertEquals(1000, first.batch().outputs().get(DILUTED.solution()));
        assertEquals(Map.of(DILUTED.solution(), 1000), second.batch().inputs());
        assertEquals(1000, second.batch().outputs().get(RareEarthReactions.solution("red_mud")));
        var order = List.of(LANTHANUM, PRASEODYMIUM, NEODYMIUM, CERIUM, EUROPIUM, GADOLINIUM, SAMARIUM,
                TERBIUM, DYSPROSIUM, HOLMIUM, ERBIUM, THULIUM, YTTERBIUM, LUTETIUM, SCANDIUM, YTTRIUM, PROMETHIUM);
        for (var plan : List.of(first, second)) {
            assertEquals(RARE_EARTH, plan.route().group());
            assertEquals(new OperatingWindow.Cost(20, 491520), plan.route().cost());
            var output = plan.batch().outputs();
            assertEquals(18, output.size());
            var keys = List.copyOf(output.keySet());
            for (int i = 0; i < order.size(); i++) {
                var oxide = order.get(i).oxide();
                var dust = keys.get(i);
                assertEquals(oxide.grade(oxide.id(), Species.Form.SMALL_DUST, 20), dust);
                assertEquals(1, output.get(dust));
            }
        }
    }

    @Test
    void gtSludgeYieldsRemainIndependentWithNoGuaranteedMetal() {
        var mix = CATALOG.find(MIXER, "rare_earth_sludge_mixture_from_pure_rare_earth");
        var wash = CATALOG.find(CENTRIFUGE, "rare_earth_sludge_dust_washing_from_sludge_mixture");
        var light = CATALOG.find(ELECTROMAGNETIC_SEPARATOR, "sift_light_rare_earth_sludge");
        var heavy = CATALOG.find(ELECTROMAGNETIC_SEPARATOR, "sift_heavy_rare_earth_sludge");
        for (var plan : List.of(mix, wash, light, heavy)) assertEquals(BASE, plan.route().group());
        assertTrue(wash.batch().inputs().entrySet().containsAll(mix.batch().outputs().entrySet()));
        assertEquals(12, wash.batch().outputs().get(AMMONIUM_CHLORIDE));
        for (var plan : List.of(light, heavy)) {
            var sludge = plan.batch().inputs().keySet().iterator().next();
            assertEquals(2, wash.batch().outputs().get(sludge));
            assertEquals(Map.of(sludge, 1), plan.batch().inputs());
            assertTrue(plan.batch().outputs().isEmpty());
            assertEquals(new OperatingWindow.Cost(70, 1920), plan.route().cost());
        }
        assertEquals(List.of(roll(CERIUM.metal(), 1, 2800), roll(NEODYMIUM.metal(), 1, 3200),
                roll(LANTHANUM.metal(), 1, 1500)), light.batch().rolls());
        assertEquals(List.of(roll(dust("cadmium", 1, "Cd"), 1, 1800), roll(SAMARIUM.metal(), 1, 2700),
                roll(YTTRIUM.metal(), 1, 1800)), heavy.batch().rolls());
    }
}
