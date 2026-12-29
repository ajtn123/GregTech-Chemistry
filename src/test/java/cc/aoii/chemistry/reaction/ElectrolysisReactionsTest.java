// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.ELECTROLYZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTION_FURNACE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.ELECTROLYSIS;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static org.junit.jupiter.api.Assertions.*;

class ElectrolysisReactionsTest {
    private static Equation split(String path) {
        return CATALOG.find(ELECTROLYZER, path).equation();
    }

    @Test
    void nitrateSeriesUsesTheNumberOfNitrateGroupsAndKeepsThePowerGates() {
        record Case(String name, int groups, int ticks, int power) {}
        for (var test : List.of(new Case("caesium", 1, 170, 30), new Case("radium", 2, 160, 500),
                new Case("actinium", 3, 210, 500))) {
            var plan = CATALOG.find(ELECTROLYZER, test.name() + "_nitrate_dust");
            var equation = plan.equation();
            assertEquals(ELECTROLYSIS, plan.route().group());
            assertEquals(new OperatingWindow.Cost(test.ticks(), test.power()), plan.route().cost());
            assertEquals(1 + 4 * test.groups(), equation.inputs().values().iterator().next());
            var metal = equation.outputs().keySet().iterator().next();
            assertEquals("gtceu:" + test.name(), metal.id());
            assertEquals(Map.of(metal, 1, NITROGEN, 1000 * test.groups(), OXYGEN, 3000 * test.groups()),
                    equation.outputs());
        }
    }

    @Test
    void singleElementIsotopesCannotTurnIntoOneAnother() {
        var enriched = split("enriched_uranium_hexafluoride_separation");
        var depleted = split("depleted_uranium_hexafluoride_separation");
        assertEquals(List.of("gtceu:uranium_235", "gtceu:fluorine"),
                enriched.outputs().keySet().stream().map(Species::id).toList());
        assertEquals(List.of("gtceu:uranium_238", "gtceu:fluorine"),
                depleted.outputs().keySet().stream().map(Species::id).toList());
        assertThrows(IllegalArgumentException.class, () -> new Equation(enriched.inputs(), depleted.outputs()));
        assertThrows(IllegalArgumentException.class, () -> Equation.balance(
                List.copyOf(depleted.inputs().keySet()), List.copyOf(enriched.outputs().keySet())));
    }

    @Test
    void mineralLossesAndPartialDustRecoveryCannotBeExportedOrReversed() {
        var gold = split("xenoauric_fluoroantimonic_acid");
        var residue = dust("antimony_trifluoride", 4, "SbF3");
        assertEquals(1, gold.outputs().get(residue));
        assertEquals(Map.of(residue, 3), gold.losses());
        assertEquals(21, gold.times(7).losses().get(residue));
        assertThrows(IllegalArgumentException.class, gold::reverse);
        assertThrows(IllegalArgumentException.class, () ->
                new Equation(gold.inputs(), gold.outputs(), Map.of(residue, 2), ""));
        var platinum = split("raw_platinum_separation");
        assertEquals(800, platinum.outputs().get(CHLORINE));
        assertEquals(Map.of(CHLORINE, 1200), platinum.losses());
        assertEquals(Map.of(OXYGEN, 36000), split("bentonite_electrolysis").losses());
        assertEquals(Map.of(OXYGEN, 12000), split("apatite_electrolysis").losses());
        var amine = split("trimethylamine");
        assertEquals(12000, amine.losses().get(amine.inputs().keySet().iterator().next()));
        assertEquals(Map.of(CARBON, 3, HYDROGEN, 9000, NITROGEN, 1000), amine.outputs());
    }

    @Test
    void carbonGradesAndHydrocarbonRecoveryRemainDistinct() {
        assertEquals(Map.of(CARBON, 4), split("graphite_electrolysis").outputs());
        assertEquals(Map.of(CARBON, 64), split("diamond_electrolysis").outputs());
        var net = Equation.combine(split("butane_electrolysis"), split("butene_electrolysis"));
        assertEquals(Map.of(gas("butane", "C4H10"), 1000), net.inputs());
        assertEquals(Map.of(gas("butadiene", "C4H6"), 1000, HYDROGEN, 4000), net.outputs());
        assertEquals(Map.of(CARBON, 3, gas("propane", "C3H8"), 1000, WATER, 2000),
                split("acetone_electrolysis").outputs());
        for (var path : List.of("purified_xenoxene", "bauxite_electrolysis", "cerium_rich_mixture_powder18")) {
            var equation = split(path);
            assertFalse(equation.assayNote().isBlank());
            assertThrows(IllegalArgumentException.class, equation::reverse);
        }
    }

    @Test
    void literalItemsAndTraceRecoveryAreIndexedLikeOtherElectrolyzerFeeds() {
        for (var feed : List.of("bone_meal", "sand")) {
            var item = Species.item("minecraft:" + feed);
            var plan = CATALOG.find(ELECTROLYZER, feed + "_electrolysis");
            assertEquals(BASE, plan.route().group());
            assertTrue(CATALOG.candidates(item.id(), item.form()).contains(plan));
            assertEquals(Map.of(item, feed.equals("sand") ? 8 : 3), plan.batch().inputs());
            assertEquals(Map.of(feed.equals("sand") ? dust("silicon_dioxide", 3, "SiO2") : CALCIUM, 1),
                    plan.batch().outputs());
        }
        var zinc = CATALOG.find(ELECTROLYZER, "sphalerite_electrolysis");
        assertEquals(Map.of(Species.stream("gtceu:sphalerite", Species.Form.DUST), 2), zinc.batch().inputs());
        assertEquals(Map.of(dust("zinc", 1, "Zn"), 1, SULFUR, 1), zinc.batch().outputs());
        assertEquals(List.of(Recovery.roll(dust("gallium", 1, "Ga"), 1, 750)), zinc.batch().rolls());
    }

    @Test
    void packAddsTwoCheckedEquationsWithoutChangingTheCommonCatalog() {
        var ore = Species.of("example:concentrate", Species.Form.DUST, 14, "Ke3Ac3Se4At4");
        var raw = Species.item("example:raw_metal", "Al");
        var pack = PackFixture.withWorkpieces(ore.id(), raw.id());
        assertEquals(CATALOG.routes(ELECTROLYZER).size() + 2, pack.routes(ELECTROLYZER).size());
        assertEquals(CATALOG.plans(), pack.plans().subList(0, CATALOG.plans().size()));
        assertEquals(CATALOG.electrodes(), pack.electrodes());
        assertEquals(CATALOG.resins(), pack.resins());
        assertEquals(CATALOG.routes(ELECTROLYZER).stream().filter(p -> p.route().group() == BASE).toList(),
                pack.routes(ELECTROLYZER).stream().filter(p -> p.route().group() == BASE).toList());
        var trinium = pack.find(ELECTROLYZER, "trinium_compound_dust");
        assertNull(CATALOG.find(ELECTROLYZER, trinium.route().path()));
        var furnace = pack.find(REACTION_FURNACE, "trinium_compound_dust");
        assertEquals(List.of(trinium, furnace), pack.candidates(ore.id(), ore.form()));
        assertEquals(Map.of(ore, 14), trinium.equation().inputs());
        assertEquals(Map.of(dust("trinium", 1, "Ke"), 3, dust("actinium", 1, "Ac"), 3,
                dust("selenium", 1, "Se"), 4, dust("astatine", 1, "At"), 4), trinium.equation().outputs());
        var aluminum = pack.find(ELECTROLYZER, "sodium_hexafluoroaluminate");
        assertNull(CATALOG.find(ELECTROLYZER, aluminum.route().path()));
        assertEquals(Map.of(Species.of("gregtech_chemistry:alumina", Species.Form.DUST, 5, "Al2O3"), 10,
                Species.of("gregtech_chemistry:sodium_hexafluoroaluminate", Species.Form.LIQUID, 1000, "Na3AlF6"), 1000),
                aluminum.equation().inputs());
        assertEquals(Map.of(raw, 4, OXYGEN, 6000,
                Species.of("gregtech_chemistry:sodium_fluoride", Species.Form.DUST, 2, "NaF"), 6,
                Species.of("gregtech_chemistry:aluminium_trifluoride", Species.Form.DUST, 4, "AlF3"), 4),
                aluminum.equation().outputs());
        assertEquals(160, aluminum.route().cost().ticks());
        assertEquals(120, aluminum.route().cost().euPerTick());
        assertEquals(560, trinium.route().cost().ticks());
        assertEquals(31457280, trinium.route().cost().euPerTick());
        assertThrows(IllegalArgumentException.class, () -> PackFixture.withWorkpieces(CALCIUM.id(), raw.id()));
        assertThrows(IllegalArgumentException.class, () -> PackFixture.withWorkpieces(ore.id(), "minecraft:sand"));
        assertTrue(CATALOG.candidates(ore.id(), ore.form()).isEmpty());
    }
}
