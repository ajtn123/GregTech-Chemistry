// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static java.util.List.of;
import static org.junit.jupiter.api.Assertions.*;

class EquationTest {
    @Test
    void fractionalSolidAidMustBeFullySpentAndDistinctFromTheReaction() {
        var split = balance(of(WATER), of(HYDROGEN, OXYGEN));
        var tiny = SALT.grade(SALT.id(), TINY_DUST, 18);
        var dosed = split.consumeAid(tiny.amount(1));
        assertEquals(1, dosed.inputs().get(tiny));
        assertEquals(Map.of(tiny, 1), dosed.losses());
        assertEquals(split.outputs(), dosed.outputs());
        assertThrows(IllegalArgumentException.class, dosed::reverse);
        assertThrows(IllegalArgumentException.class, () -> Equation.combine(dosed, split.reverse()));
        assertThrows(IllegalArgumentException.class, () -> dosed.consumeAid(tiny.amount(1)));
        assertThrows(IllegalArgumentException.class, () -> split.consumeAid(tiny.amount(0)));
        assertThrows(IllegalArgumentException.class, () -> split.consumeAid(OXYGEN.amount(1)));
        assertThrows(IllegalArgumentException.class, () -> split.consumeAid(Species.stream("test:blend", DUST).amount(1)));
        assertThrows(IllegalArgumentException.class, () -> new Equation(dosed.inputs(), dosed.outputs()));
        assertThrows(IllegalArgumentException.class, () -> new Equation(dosed.inputs(), dosed.outputs(), Map.of(tiny, 2), ""));
    }

    @Test
    void usesExactSmallestPositiveRatioThenConvertsEachBindingToGameUnits() {
        var pyrite = Species.of("test:pyrite", DUST, 3, "FeS2");
        var oxygen = Species.of("test:molecular_oxygen", GAS, 1000, "O2");
        var oxide = Species.of("test:oxide", DUST, 5, "Fe2O3");
        var equation = balance(of(pyrite, oxygen), of(oxide, SULFUR_DIOXIDE));
        assertEquals(Map.of(pyrite, 12, oxygen, 11000), equation.inputs());
        assertEquals(Map.of(oxide, 10, SULFUR_DIOXIDE, 8000), equation.outputs());
        assertEquals(equation.reverse(), balance(of(oxide, SULFUR_DIOXIDE), of(pyrite, oxygen)));
        assertEquals(equation, equation.reverse().reverse());
        assertEquals(Map.of("C", 2, "H", 4, "O", 2), Species.of("test:acid", LIQUID, 1000, "CH3COOH").atoms());
    }

    @Test
    void smallerMachineBatchesCannotRoundSeparateStreamsOrBreakDustUnits() {
        var split = balance(of(WATER), of(HYDROGEN, OXYGEN));
        var partial = split.discard(HYDROGEN, 1000);
        assertEquals(partial, partial.portion(4).times(4));
        assertEquals(Map.of(HYDROGEN, 250), partial.portion(4).losses());
        assertThrows(IllegalArgumentException.class, () -> split.portion(0));
        assertThrows(IllegalArgumentException.class, () -> split.portion(3));
        assertThrows(IllegalArgumentException.class, () -> split.discard(HYDROGEN, 1).portion(2));
        var dissolve = balance(of(WATER, SALT), of(SALT_WATER));
        assertThrows(IllegalArgumentException.class, () -> dissolve.portion(2));
        assertThrows(IllegalArgumentException.class, () -> dissolve.reverse().portion(2));
    }

    @Test
    void chargeIsConservedIndependentlyFromAtoms() {
        var sodiumIon = SODIUM.grade("test:sodium_ion", LIQUID, 1000).ion(1);
        var chloride = CHLORINE.grade("test:chloride", LIQUID, 1000).ion(-1);
        var eq = balance(of(sodiumIon, chloride), of(SALT));
        assertEquals(2, eq.outputs().get(SALT));
        assertThrows(IllegalArgumentException.class, () -> balance(of(sodiumIon, CHLORINE), of(SALT)));
        assertThrows(IllegalArgumentException.class, () ->
                new Equation(Map.of(sodiumIon, 1000, CHLORINE, 1000), Map.of(SALT, 2)));
    }

    @Test
    void rejectsMissingImpossibleAmbiguousOrWrongSideParticipants() {
        var monoxide = gas("carbon_monoxide", "CO");
        assertThrows(IllegalArgumentException.class, () -> new Species("test:empty", DUST, 1, Map.of(), 0));
        assertThrows(IllegalArgumentException.class, () -> balance(of(), of(WATER)));
        assertThrows(IllegalArgumentException.class, () -> balance(of(WATER), of(HYDROGEN)));
        assertThrows(IllegalArgumentException.class, () -> balance(of(WATER, WATER), of(STEAM)));
        assertThrows(IllegalArgumentException.class, () -> balance(of(CARBON, OXYGEN), of(monoxide, CARBON_DIOXIDE)));
        assertThrows(IllegalArgumentException.class, () -> balance(of(CARBON_DIOXIDE, OXYGEN), of(monoxide)));
        assertThrows(IllegalArgumentException.class, () -> balance(of(WATER, OXYGEN), of(STEAM)));
        assertThrows(IllegalArgumentException.class, () -> new Equation(Map.of(SALT, 1), Map.of(SALT, 1)));
        assertThrows(IllegalArgumentException.class, () -> new Equation(Map.of(CALCITE, 5), Map.of(QUICKLIME, 2)));
        for (String bad : of("", "0", "H0", "H-1", "Ca(OH)2", "H2 O", "NaCl!")) {
            assertThrows(IllegalArgumentException.class, () -> Species.of("test:bad", DUST, 1, bad));
        }
    }

    @Test
    void combiningOnlyCancelsIdenticalGrades() {
        var purify = balance(of(WATER), of(DISTILLED_WATER));
        var split = balance(of(DISTILLED_WATER), of(HYDROGEN, OXYGEN));
        assertEquals(balance(of(WATER), of(HYDROGEN, OXYGEN)), Equation.combine(purify, split));
        var evaporate = balance(of(WATER), of(STEAM));
        assertEquals(Map.of(WATER, 2000), Equation.combine(purify, evaporate).inputs());
        assertEquals(Map.of(DISTILLED_WATER, 1000, STEAM, 1000), Equation.combine(purify, evaporate).outputs());
        assertThrows(IllegalArgumentException.class, () -> Equation.combine(purify, purify.reverse()));
    }

    @Test
    void fractionalBucketsAreExactButDustNeedsWholeFormulaUnits() {
        var small = new Equation(Map.of(WATER, 5), Map.of(DISTILLED_WATER, 5));
        assertEquals(balance(of(WATER), of(DISTILLED_WATER)), small.times(200));
        assertThrows(IllegalArgumentException.class, () -> new Equation(Map.of(WATER, 5), Map.of(DISTILLED_WATER, 6)));
        assertThrows(IllegalArgumentException.class, () -> new Equation(
                Map.of(SALT, 1, WATER, 500), Map.of(SALT_WATER, 500)));
        var dense = WATER.grade("test:condensed", LIQUID, 125);
        var vapor = WATER.grade("test:vapor", GAS, 2000);
        var cooling = new Equation(Map.of(vapor, 16), Map.of(dense, 1));
        assertEquals(balance(of(vapor), of(dense)), cooling.times(125));
        assertThrows(IllegalArgumentException.class, () -> new Equation(Map.of(vapor, 15), Map.of(dense, 1)));
    }

    @Test
    void lossesAreBalancedAndCanNeverBeReversedOrRecoveredByCancellation() {
        var fresh = balance(of(WATER), of(DISTILLED_WATER));
        var partial = fresh.discard(DISTILLED_WATER, 10).discard(DISTILLED_WATER, 15);
        assertEquals(Map.of(DISTILLED_WATER, 975), partial.outputs());
        assertEquals(Map.of(DISTILLED_WATER, 50), partial.times(2).losses());
        assertThrows(UnsupportedOperationException.class, partial.losses()::clear);
        assertThrows(IllegalArgumentException.class, partial::reverse);
        assertThrows(IllegalArgumentException.class, () -> Equation.combine(partial, fresh));
        assertThrows(IllegalArgumentException.class, () -> partial.discard(DISTILLED_WATER, 976));
        assertThrows(IllegalArgumentException.class, () -> partial.discard(WATER, 1));
        assertThrows(IllegalArgumentException.class, () -> partial.discard(DISTILLED_WATER, 0));
        assertThrows(IllegalArgumentException.class, () -> new Equation(
                fresh.inputs(), partial.outputs(), Map.of(DISTILLED_WATER, 26), ""));
        assertThrows(IllegalArgumentException.class, () -> Species.amounts(WATER.amount(1), WATER.amount(2)));
    }

    @Test
    void unassayedStreamsRequireAnExplicitOneWayHandwrittenSplit() {
        var feed = Species.stream("test:brine", LIQUID);
        var input = Map.of(feed, 2000);
        var product = Map.of(SALT, 2, WATER, 1000);
        var split = Equation.declared("variable salt content", input, product);
        assertEquals(input, split.inputs());
        assertEquals("variable salt content", split.times(2).assayNote());
        assertThrows(IllegalArgumentException.class, () -> new Equation(input, product));
        assertThrows(IllegalArgumentException.class, () -> Equation.declared(" ", input, product));
        assertThrows(IllegalArgumentException.class, () -> Equation.declared("skip", Map.of(WATER, 1000), product));
        assertThrows(IllegalArgumentException.class, () -> new Equation(Map.of(WATER, 5), Map.of(DISTILLED_WATER, 5),
                Map.of(), " "));
        assertThrows(IllegalArgumentException.class, () -> new Equation(
                Map.of(WATER, 1000), Map.of(DISTILLED_WATER, 900), Map.of(feed, 100), ""));
        assertThrows(IllegalArgumentException.class, () -> balance(of(feed), of(WATER)));
        assertThrows(IllegalArgumentException.class, () -> Species.solution("test:unknown", 1000, feed, WATER));
        assertThrows(IllegalArgumentException.class, () -> feed.grade("test:pure", LIQUID, 1000));
        assertThrows(IllegalArgumentException.class, () -> split.discard(WATER, 100));
        assertThrows(IllegalArgumentException.class, split::reverse);
        assertThrows(IllegalArgumentException.class, () -> Equation.combine(split));
        var catalog = new ReactionCatalog.Builder();
        var route = ReactionCatalog.Route.run(ReactionCatalog.Equipment.CENTRIFUGE, "brine", 40, 16);
        assertThrows(IllegalArgumentException.class,
                () -> catalog.add("brine", ReactionCatalog.Method.RULE, split, route));
        assertThrows(IllegalArgumentException.class,
                () -> catalog.add("brine", ReactionCatalog.Method.PARAMETERIZED, split, route));
        assertThrows(IllegalArgumentException.class,
                () -> catalog.add("brine", ReactionCatalog.Method.HANDWRITTEN, split, route.reversed()));
        catalog.add("brine", ReactionCatalog.Method.HANDWRITTEN, split, route);
        assertEquals(split, catalog.build().plans().getFirst().equation());
    }

    @Test
    void explicitEquationsAreImmutableAndCannotOverflowOrLoseHatches() {
        var materials = new LinkedHashMap<Species, Integer>();
        materials.put(SALT, 2);
        materials.put(WATER, 1000);
        var brine = new Equation(materials, Map.of(SALT_WATER, 1000));
        materials.clear();
        assertEquals(2, brine.inputs().size());
        assertEquals(of(WATER, SALT), List.copyOf(brine.inputOrder(WATER, SALT).inputs().keySet()));
        assertThrows(UnsupportedOperationException.class, () -> brine.inputs().remove(SALT));
        assertThrows(IllegalArgumentException.class, () -> brine.inputOrder(SALT));
        assertThrows(IllegalArgumentException.class, () -> brine.inputOrder(WATER, WATER));
        assertThrows(IllegalArgumentException.class, () -> brine.times(0));
        assertThrows(ArithmeticException.class, () -> brine.times(Integer.MAX_VALUE));
        assertThrows(ArithmeticException.class, () -> Equation.combine(brine.times(2_000_000), brine.times(2_000_000)));
    }
}
