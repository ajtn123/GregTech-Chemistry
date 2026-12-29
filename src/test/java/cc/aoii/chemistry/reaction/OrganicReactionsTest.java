// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Direction.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static org.junit.jupiter.api.Assertions.*;

class OrganicReactionsTest {
    private static void pair(Equipment machine, String forward, String reverse, int selector, int returning) {
        var first = CATALOG.find(machine, forward);
        var second = CATALOG.find(machine, reverse);
        assertEquals(first.reaction(), second.reaction());
        assertEquals(FORWARD, first.route().direction());
        assertEquals(REVERSE, second.route().direction());
        assertEquals(selector, first.route().circuit());
        assertEquals(returning, second.route().circuit());
        assertEquals(first.equation().reverse(), second.equation());
        assertEquals(List.copyOf(first.batch().inputs().keySet()), List.copyOf(second.batch().outputs().keySet()));
        assertEquals(List.copyOf(first.batch().outputs().keySet()), List.copyOf(second.batch().inputs().keySet()));
        assertTrue(first.catalysts().isEmpty());
        assertNotEquals(first.route().conditions().chamber(), second.route().conditions().chamber());
    }

    @Test void closedPairsHaveSeparateProgramsAndOnlyHydrolysisNeedsAlkali() {
        pair(REACTOR, "methyl_acetate", "acetic_acid_from_methyl_acetate", 1, 2);
        pair(REACTOR, "dinitrogen_tetroxide_from_dioxide", "nitrogen_dioxide_from_tetroxide", 2, 22);
        pair(LARGE_REACTOR, "methane_shortcut", "steam_reforming", 24, 23);
        var hydrolysis = CATALOG.find(REACTOR, "acetic_acid_from_methyl_acetate");
        assertEquals(List.of(SODIUM_HYDROXIDE.amount(1)), hydrolysis.catalysts());
        assertEquals(amounts(METHYL_ACETATE.amount(1000), WATER.amount(1000)), hydrolysis.batch().inputs());
        assertFalse(hydrolysis.batch().outputs().containsKey(SODIUM_HYDROXIDE));
        assertEquals(amounts(HYDROGEN.amount(6000), CARBON_MONOXIDE.amount(1000)),
                CATALOG.find(LARGE_REACTOR, "steam_reforming").batch().outputs());
        assertEquals(amounts(NITROGEN_DIOXIDE.amount(2000)),
                CATALOG.find(REACTOR, "nitrogen_dioxide_from_tetroxide").batch().outputs());
    }

    @Test void carbonylationCannotTakeOverAStarvedOxalicAcidLine() {
        var acid = CATALOG.find(REACTOR, "acetic_acid_from_methanol");
        var oxalic = CATALOG.find(LARGE_REACTOR, "oxalic_acid22");
        assertTrue(oxalic.requirements().containsAll(acid.requirements()));
        assertEquals(3, acid.route().circuit());
        assertEquals(0, oxalic.route().circuit());
        var alcohol = CATALOG.find(REACTOR, "methanol_from_monoxide");
        assertEquals(new OperatingWindow.Cost(360, 30), alcohol.route().cost());
        assertEquals(1, alcohol.route().circuit());
        assertEquals(Equation.combine(alcohol.equation(), acid.equation()),
                CATALOG.find(REACTOR, "acetic_acid_from_monoxide").equation());
    }

    @Test void bothInstallationsCanPrimeThePeroxideBathFromCoke() {
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            var bath = catalog.find(REACTOR, "hydrogen_peroxide").catalysts().getFirst();
            var source = catalog.find(ARC_FURNACE, "anthracene");
            assertEquals(ReactionCatalog.Group.CHEMICAL_REACTIONS.run(ARC_FURNACE, "anthracene", 400, 120), source.route());
            assertEquals(amounts(Species.stream("gtceu:coke", GEM).amount(1), OXYGEN.amount(400)), source.batch().inputs());
            assertEquals(amounts(bath), assertInstanceOf(Formulation.class, source.batch()).times(10).outputs());
        }
    }

    @Test void twoPeroxideStepsReturnTheCarrierAndKeepTheBath() {
        var reduce = CATALOG.find(REACTOR, "ethylanthrahydroquinone");
        var oxidize = CATALOG.find(REACTOR, "hydrogen_peroxide");
        var cycle = Equation.combine(reduce.equation(), oxidize.equation());
        assertEquals(amounts(HYDROGEN.amount(2000), OXYGEN.amount(2000)), cycle.inputs());
        assertEquals(amounts(HYDROGEN_PEROXIDE.amount(1000)), cycle.outputs());
        var bath = oxidize.catalysts().getFirst();
        assertEquals("gregtech_chemistry:anthracene", bath.species().id());
        assertEquals(LIQUID, bath.species().form());
        assertEquals(1000, bath.amount());
        assertFalse(oxidize.batch().inputs().containsKey(bath.species()));
        assertTrue(CATALOG.candidates(bath.species().id(), LIQUID).contains(oxidize));
        assertFalse(CATALOG.candidates(bath.species().id(), GAS).contains(oxidize));
        assertEquals(3, oxidize.requirements().size());
    }

    @Test void isomerizationKeepsTwoPowdersAndAnAcidBathInOrder() {
        var plan = CATALOG.find(REACTOR, "terephthalicacid");
        assertEquals(List.of(dust("cadmium", 1, "Cd").amount(1), SODIUM_BISULFATE.amount(1), SULFURIC_ACID.amount(1000)),
                plan.catalysts());
        assertEquals(4, plan.requirements().size());
        assertEquals(Map.of(PHTHALIC_ACID, 1000), plan.batch().inputs());
        assertEquals(PHTHALIC_ACID.atoms(), plan.batch().outputs().keySet().iterator().next().atoms());
        assertThrows(UnsupportedOperationException.class, () -> plan.catalysts().clear());
        var gate = plan.route();
        assertThrows(IllegalArgumentException.class, () -> gate.using(CARBON.amount(1)));
        assertThrows(IllegalArgumentException.class, () ->
                new Builder().add("test", RULE, plan.equation(), gate.circuit(1)));
    }

    @Test void rejectOverfilledOrAmbiguousTanksAndMisplacedPlantConditions() {
        var eq = CATALOG.find(REACTOR, "methanol_from_monoxide").equation();
        var route = run(REACTOR, "test", 100, 120);
        assertThrows(IllegalArgumentException.class, () -> new Builder().add("test", RULE, eq,
                route.using(WATER.amount(10), NITROGEN.amount(20))));
        assertThrows(IllegalArgumentException.class, () -> new Builder().add("test", RULE, eq,
                run(LARGE_REACTOR, "test", 100, 120).using(WATER.amount(10), WATER.amount(20))));
        assertThrows(IllegalArgumentException.class, () -> new Builder().add("test", RULE, eq,
                route.using(METHANOL.amount(1))));
        var range = new OperatingWindow(300, 400, 100, 300, true);
        assertThrows(IllegalArgumentException.class, () -> run(MIXER, "test", 100, 120).inChamber(range));
        assertThrows(IllegalArgumentException.class, () -> ReactionCatalog.Group.CHEMICAL_REACTIONS
                .run(REACTOR, "test", 100, 120).contact(600).inChamber(range));
    }

    @Test void formaldehydeAndPeekAccountForEveryUncollectedProduct() {
        var catalyst = CATALOG.find(REACTOR, "formaldehyde");
        var dust = CATALOG.find(REACTOR, "formaldehyde_a");
        assertEquals(1000, catalyst.batch().outputs().get(FORMALDEHYDE));
        assertEquals(1, catalyst.batch().losses().entrySet().stream().filter(e -> e.getKey().form() == CATALYST)
                .mapToInt(Map.Entry::getValue).sum());
        assertEquals(500, dust.batch().outputs().get(FORMALDEHYDE));
        assertEquals(500, dust.batch().losses().get(FORMALDEHYDE));
        assertEquals(DUST, dust.catalysts().getFirst().species().form());
        var peek = CATALOG.find(POLYMERIZER, "polyetheretherketone");
        assertEquals(Map.of(WATER, 1000), peek.equation().losses());
        var polymer = peek.batch().outputs().keySet().stream().filter(s -> s.id().endsWith(":polyetheretherketone"))
                .findFirst().orElseThrow();
        assertEquals(19, polymer.atoms().get("C"));
        assertEquals(2592, peek.batch().outputs().get(polymer));
        assertTrue(peek.route().conditions().cleanroom());
    }
}
