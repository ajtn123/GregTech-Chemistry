// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.ELECTROLYZER;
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
    void itemAndChanceExceptionsKeepTheirRouteAndCannotShadowAFormula() {
        assertEquals(5, CATALOG.specials().size());
        assertEquals(3, CATALOG.specials().stream().filter(p -> p.route().group() == BASE).count());
        assertEquals(2, CATALOG.specials().stream().filter(p -> p.route().group() == ELECTROLYSIS).count());
        for (var program : CATALOG.specials()) {
            assertEquals(ELECTROLYZER, program.route().equipment());
            assertFalse(program.reason().isBlank());
            assertNull(CATALOG.find(ELECTROLYZER, program.route().path()));
        }
        var conflict = new ReactionCatalog.Builder();
        conflict.special(SpecialProgram.SAND);
        conflict.add("test", ReactionCatalog.Method.RULE, split("water_electrolysis"), SpecialProgram.SAND.route());
        assertThrows(IllegalArgumentException.class, conflict::build);
        var duplicate = new ReactionCatalog.Builder();
        duplicate.special(SpecialProgram.BONE_MEAL);
        duplicate.special(SpecialProgram.BONE_MEAL);
        assertThrows(IllegalArgumentException.class, duplicate::build);
    }
}
