// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.ALUMINIUM;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.METHANOL;
import static cc.aoii.chemistry.reaction.OrganicSpecies.organic;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static org.junit.jupiter.api.Assertions.*;

class HydrideReactionsTest {
    @Test
    void originalCostsIncludeThe125EuBoraneComplex() {
        var routes = List.of(CHEMICAL_REACTIONS.run(REACTOR, "aluminium_hydride_dust", 80, 30),
                CHEMICAL_REACTIONS.run(REACTOR, "diborane", 80, 30),
                CHEMICAL_REACTIONS.run(REACTOR, "dimethyl_sulfide", 100, 1920),
                CHEMICAL_REACTIONS.run(REACTOR, "borane_dimethyl_sulfide", 165, 125));
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            for (var route : routes) {
                var plan = catalog.find(REACTOR, route.path());
                assertEquals(route, plan.route());
                assertEquals(CATALOG.find(REACTOR, route.path()), plan);
                assertNull(catalog.find(LARGE_REACTOR, route.path()));
            }
        }
    }

    @Test
    void threeAlanateChargesFeedDiboraneAndThreeFluorideSplits() {
        var alanate = Equation.combine(CATALOG.find(REACTOR, "sodium_hydride_dust").equation(),
                CATALOG.find(REACTOR, "aluminium_hydride_dust").equation(),
                CATALOG.find(MIXER, "sodium_aluminium_hydride_dust").equation(),
                CATALOG.find(REACTOR, "lithium_aluminium_hydride_dust").equation());
        var diborane = CATALOG.find(REACTOR, "diborane").equation();
        assertEquals(List.of(salt("lithium_aluminium_fluoride", 6, "LiAlF4"), reagent("diborane", "B2H6")),
                List.copyOf(diborane.outputs().keySet()));
        var split = CATALOG.find(ELECTROLYZER, "lithium_aluminium_fluoride_dust").equation();
        var net = Equation.combine(alanate.times(3), diborane, split.times(3));
        assertEquals(Map.of(SODIUM, 3, ALUMINIUM, 3, HYDROGEN, 12000, dust("lithium_chloride", 2, "LiCl"), 6,
                WATER, 3000, reagent("boron_fluoride", "BF3"), 4000), net.inputs());
        assertEquals(Map.of(SALT_WATER, 3000, reagent("diborane", "B2H6"), 2000,
                salt("aluminium_trifluoride", 4, "AlF3"), 12, salt("lithium_fluoride", 2, "LiF"), 6), net.outputs());
    }

    @Test
    void oneDiboraneBatchBindsFourSulfideCharges() {
        var net = Equation.combine(CATALOG.find(REACTOR, "diborane").equation(),
                CATALOG.find(REACTOR, "dimethyl_sulfide").equation().times(4),
                CATALOG.find(REACTOR, "borane_dimethyl_sulfide").equation().times(2));
        assertEquals(Map.of(salt("lithium_aluminium_hydride", 6, "LiAlH4"), 18, reagent("boron_fluoride", "BF3"), 4000,
                METHANOL, 8000, HYDROGEN_SULFIDE, 4000), net.inputs());
        assertEquals(Map.of(salt("lithium_aluminium_fluoride", 6, "LiAlF4"), 18, WATER, 8000,
                organic("borane_dimethyl_sulfide", "C2H9BS"), 4000), net.outputs());
    }
}
