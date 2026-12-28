// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Direction.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class SolventReactionsTest {
    @Test void reversibleEstersCloseWithoutConsumingEitherPromoter() {
        ester("ethyl_acrylate", "recover_acrylic_acid", ETHANOL, 1000);
        ester("dimethylterephthalate", "recover_terephthalic_acid", METHANOL, 2000);
    }

    private static void ester(String forward, String reverse, Species alcohol, int amount) {
        var make = CATALOG.find(REACTOR, forward);
        var split = CATALOG.find(REACTOR, reverse);
        assertEquals(make.reaction(), split.reaction());
        assertEquals(FORWARD, make.route().direction());
        assertEquals(REVERSE, split.route().direction());
        assertEquals(0, make.route().circuit());
        assertEquals(2, split.route().circuit());
        assertEquals(make.equation().reverse(), split.equation());
        assertEquals(amount, split.equation().inputs().get(WATER));
        assertEquals(amount, split.equation().outputs().get(alcohol));
        assertEquals(List.of(SULFURIC_ACID.amount(amount)), make.catalysts());
        assertEquals(List.of(SODIUM_HYDROXIDE.amount(1)), split.catalysts());
        assertTrue(split.route().conditions().chamber().favorPressure());
        assertFalse(make.route().conditions().chamber().favorPressure());
    }

    @Test void methanolCircuitsAddOneGroupAtATime() {
        int groups = 0;
        for (var path : List.of("methylamine", "dimethylamine", "trimethylamine_from_methanol")) {
            var plan = CATALOG.find(REACTOR, path);
            int charge = ++groups * 1000;
            assertEquals(groups, plan.route().circuit());
            assertEquals(Map.of(AMMONIA, 1000, METHANOL, charge), plan.equation().inputs());
            assertEquals(charge, plan.equation().outputs().get(WATER));
        }
        var low = CATALOG.find(REACTOR, "trimethylamine");
        assertEquals(18, low.equation().inputs().get(SODA_ASH));
        assertEquals(Map.of(SALT, 6, SODIUM_BICARBONATE, 18, organic("trimethylamine", "C3H9N"), 1000),
                low.equation().outputs());
    }

    @Test void ethyleneOxideFeedsBothBranchesAndReturnsFourUnitsOfAcid() {
        var oxide = CATALOG.find(REACTOR, "ethylene_oxide").equation().outputs().keySet().iterator().next();
        var glycol = CATALOG.find(REACTOR, "ethyleneglycol");
        var amine = CATALOG.find(REACTOR, "ethanolamine");
        assertEquals(Map.of(oxide, 1000, WATER, 1000), glycol.batch().inputs());
        assertEquals(Map.of(oxide, 1000, AMMONIA, 1000), amine.batch().inputs());
        assertEquals(Map.of(ETHYLENE_GLYCOL, 2000), CATALOG.find(REACTOR, "diethyleneglycol").batch().inputs());
        var chelator = CATALOG.find(REACTOR, "edta_dust");
        assertEquals(4000, chelator.equation().inputs().get(WATER));
        assertEquals(8000, chelator.equation().outputs().get(DILUTED_HCL));
        assertEquals(5, chelator.equation().outputs().get(compoundDust("edta", 5, "C10H16N2O8")));
    }

    @Test void spentSupportAndRetainedSolventsHaveSeparateCharges() {
        var nitrile = CATALOG.find(REACTOR, "acrylonitrile");
        assertEquals(2000, nitrile.batch().inputs().get(PROPENE));
        assertEquals(1, nitrile.batch().inputs().get(Species.stream("gtceu:platinum", CATALYST)));
        assertEquals(6000, nitrile.batch().outputs().get(WATER));
        var nhs = CATALOG.find(REACTOR, "n_hydroxysuccinimide_dust");
        assertTrue(nhs.route().conditions().cleanroom());
        assertEquals(List.of(METHANOL.amount(6000), TOLUENE.amount(1000)), nhs.catalysts());
        assertEquals(11, nhs.equation().inputs().get(compoundDust("succinic_anhydride", 11, "C4H4O3")));
        assertEquals(2, nhs.equation().outputs().get(SALT));
        var next = CATALOG.find(REACTOR, "succinimidyl_acetate_dust");
        var intermediate = compoundDust("n_hydroxysuccinimide", 13, "C4H5NO3");
        assertEquals(13, nhs.equation().outputs().get(intermediate));
        assertEquals(13, next.equation().inputs().get(intermediate));
    }

    @Test void byproductsMatchTheRevisedMolecularGrades() {
        assertEquals(2000, CATALOG.find(LARGE_REACTOR, "benzoic_anhydride").batch().outputs().get(WATER));
        assertEquals(1000, CATALOG.find(LARGE_REACTOR, "dimethylacetamide").batch().outputs().get(HYDROCHLORIC_ACID));
        assertEquals(4, CATALOG.find(REACTOR, "oxydianiline").batch().outputs().get(CARBON));
        assertEquals(3000, CATALOG.find(REACTOR, "pyridine").batch().losses().get(WATER));
        var hydride = compoundDust("lithium_aluminium_hydride", 6, "LiAlH4");
        assertEquals(6, CATALOG.find(REACTOR, "lithium_aluminium_hydride_dust").equation().outputs().get(hydride));
        assertEquals(6, CATALOG.find(LARGE_REACTOR, "succinaldehyde").equation().inputs().get(hydride));
    }
}
