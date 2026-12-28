// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class ReactorFeedsTest {
    private static Equation small(String path) {
        return CATALOG.find(REACTOR, path).equation();
    }

    private static Equation large(String path) {
        return CATALOG.find(LARGE_REACTOR, path).equation();
    }

    @Test void eitherFuelAndBothItemFormsPreserveAnExactOneInNineAshRoll() {
        for (var fuel : List.of("charcoal", "coal")) {
            for (var form : List.of(GEM, DUST)) {
                var material = feed(fuel, form);
                for (var gas : List.of(CARBON_MONOXIDE, CARBON_DIOXIDE)) {
                    var path = gas.path() + "_from_" + fuel + (form == GEM ? "_gem" : "_dust");
                    var plan = CATALOG.find(REACTOR, path);
                    int circuit = gas == CARBON_MONOXIDE ? 1 : 2;
                    assertEquals(circuit, plan.route().circuit());
                    assertEquals(Map.of(material, 1, OXYGEN, 1000 * circuit), plan.batch().inputs());
                    assertEquals(Map.of(gas, 1000), plan.batch().outputs());
                    assertEquals(List.of(new Recovery.Roll(feed("ash", DUST), 1, 1111, 9999)), plan.batch().rolls());
                    assertTrue(CATALOG.candidates(material.id(), form).contains(plan));
                    assertFalse(CATALOG.candidates(material.id(), form == GEM ? DUST : GEM).contains(plan));
                }
            }
        }
    }

    @Test void phosphateAndChloridePreparationsCloseTheirAcidBalances() {
        var oxide = small("phosphorus_pentoxide_from_elements");
        var hydration = small("phosphoric_acid_from_pentoxide");
        assertEquals(Equation.combine(oxide, hydration), large("phosphoric_acid_from_elements").times(2));
        var normal = CATALOG.find(REACTOR, "hypochlorous_acid");
        var assisted = CATALOG.find(REACTOR, "hypochlorous_acid_mercury");
        assertEquals(11, normal.route().circuit());
        assertEquals(10, assisted.route().circuit());
        assertEquals(Map.of(HYPOCHLOROUS_ACID, 1000, DILUTED_HCL, 2000), normal.batch().outputs());
        assertEquals(2000, normal.batch().inputs().get(WATER));
        var mercury = liquid("mercury", "Hg");
        assertEquals(1000, assisted.batch().inputs().get(mercury));
        assertEquals(1000, assisted.batch().losses().get(mercury));
        assertTrue(assisted.catalysts().isEmpty());
        assertThrows(IllegalArgumentException.class, assisted.equation()::reverse);
    }

    @Test void siliconeShortcutsUseTheExactWashesOfTheirIndividualStages() {
        var silane = small("dimethylchlorosilane_from_chloromethane");
        var wash = small("polydimethylsiloxane_from_dimethyldichlorosilane");
        var alcohol = small("polydimethylsiloxane_from_silicon");
        var methane = small("polydimethylsiloxane_from_elements");
        assertEquals(Equation.combine(small("chloromethane_from_methanol").times(2), silane, wash), alcohol);
        assertEquals(Equation.combine(small("chloromethane_from_methane").times(2), silane, wash), methane);
        assertEquals(1000, alcohol.inputs().get(WATER));
        assertEquals(3000, methane.inputs().get(WATER));
        for (var route : List.of(wash, alcohol, methane)) {
            assertEquals(4000, route.outputs().get(DILUTED_HCL));
            assertEquals(3, route.outputs().get(Chlorosilanes.SILOXANE));
        }
        assertEquals(1000, small("trimethylchlorosilane").outputs().get(HYDROCHLORIC_ACID));
        assertEquals(2, CATALOG.find(REACTOR, "polydimethylsiloxane_from_silicon").route().circuit());
    }

    @Test void phenolShortcutsPayForTheProcessAcidAndSolvent() {
        var direct = large("phenol_acetone_shortcut").times(8);
        var first = small("cumene_from_benzene");
        var second = small("phenol_from_cumene").times(8);
        assertEquals(Map.of(PHOSPHORIC_ACID, 1000), direct.losses());
        assertEquals(first.losses(), direct.losses());
        assertEquals(first.outputs().get(CUMENE), second.inputs().get(CUMENE));
        assertEquals(second.inputs().get(OXYGEN), direct.inputs().get(OXYGEN));
        assertEquals(4, direct.inputs().size());
        first.inputs().forEach((feed, count) -> assertEquals(count, direct.inputs().get(feed)));
        assertEquals(second.outputs(), direct.outputs());
        var wash = large("phenol_hcl_shortcut");
        assertEquals(2000, wash.inputs().get(WATER));
        assertEquals(2000, wash.outputs().get(DILUTED_HCL));
    }

    @Test void glycerolRecoveryRetainsBothThePowderAndTheGas() {
        var plan = CATALOG.find(LARGE_REACTOR, "glycerol_a");
        assertEquals(List.of(SODA_ASH.amount(1), CARBON_DIOXIDE.amount(10000)), plan.catalysts());
        assertEquals(Map.of(SODIUM_HYDROXIDE, 3, EPICHLOROHYDRIN, 1000, WATER, 2000), plan.batch().inputs());
        assertEquals(Map.of(GLYCEROL, 1000, SALT_WATER, 1000), plan.batch().outputs());
        assertEquals(5, plan.requirements().size());
        assertTrue(CATALOG.candidates(CARBON_DIOXIDE.id(), GAS).contains(plan));
    }

    @Test void nitrationMixtureAndWashWaterAreBothAccountedFor() {
        var route = small("glyceryl_trinitrate");
        assertEquals(6000, route.inputs().get(NITRATION_MIXTURE));
        assertEquals(4500, route.outputs().get(DILUTED_SULFURIC));
        assertEquals(Map.of(WATER, 1500), route.losses());
        assertThrows(IllegalArgumentException.class, route::reverse);
    }
}
