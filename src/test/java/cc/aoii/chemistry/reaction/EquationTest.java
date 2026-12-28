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
