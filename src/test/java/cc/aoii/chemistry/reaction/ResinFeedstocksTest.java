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

class ResinFeedstocksTest {
    @Test void catalystsAndReusableChargesUseDifferentSlots() {
        var oxide = CATALOG.find(LARGE_REACTOR, "propylene_oxide");
        var glycol = CATALOG.find(REACTOR, "propylene_glycol");
        var polyol = CATALOG.find(POLYMERIZER, "polypropylene_glycol_425");
        assertEquals(1, oxide.batch().inputs().get(Species.stream("gregtech_chemistry:titanium_silicalite_1", CATALYST)));
        assertEquals(List.of(METHANOL.amount(1000)), oxide.catalysts());
        assertEquals(oxide.batch().outputs(), glycol.batch().inputs());
        assertEquals(List.of(POTASSIUM_HYDROXIDE.amount(1)), polyol.catalysts());
        assertEquals(Map.of(Species.of("gregtech_chemistry:polypropylene_glycol_425", LIQUID, 7200, "C21H44O8"), 7200),
                polyol.equation().outputs());
        assertEquals(6000, polyol.equation().inputs().get(Species.of("gregtech_chemistry:propylene_oxide",
                LIQUID, 1000, "C3H6O")));
        var split = CATALOG.find(REACTION_FURNACE, "isobutylene");
        assertTrue(split.catalysts().isEmpty());
        assertEquals(2, split.batch().inputs().keySet().stream().filter(s -> s.form() == CATALYST).count());
        assertEquals(4500, split.route().coil().kelvin());
        assertEquals(5600, CATALOG.find(REACTION_FURNACE, "titanium_silicalite_1_dust").route().coil().kelvin());
    }

    @Test void measuredSupportChargesAndSolventRecoveryAreExplicit() {
        assertTrue(CATALOG.find(MIXER, "silica_gel_base").route().conditions().cleanroom());
        assertTrue(CATALOG.find(MIXER, "oleflex_catalyst_dust").route().conditions().cleanroom());
        assertTrue(CATALOG.find(DEHYDRATOR, "silica_gel_dust").route().conditions().cleanroom());
        var feed = CATALOG.find(LARGE_REACTOR, "phosphine");
        assertEquals(List.of(ETHANOL.amount(1000)), feed.catalysts());
        assertEquals(18, feed.equation().outputs().get(Species.of("gregtech_chemistry:sodium_hypophosphite",
                DUST, 6, "NaH2PO2")));
        var collector = CATALOG.find(LARGE_REACTOR, "sodium_diisobutyl_dithiophosphinate_solution");
        assertEquals(12000, collector.equation().inputs().get(WATER));
        assertEquals(18000, collector.equation().outputs().values().iterator().next());
    }

    @Test void carriedAcidReachesTheFinalTowerOnce() {
        var first = CATALOG.find(LARGE_REACTOR, "diaminodiphenylmethanmixture");
        var second = CATALOG.find(LARGE_REACTOR, "diphenylmethanediisocyanatemixture");
        var tower = CATALOG.find(DISTILLATION, "diphenylmethane_diisocyanate_dust");
        assertTrue(first.route().conditions().cleanroom());
        assertEquals(Map.of(WATER, 1000), first.equation().losses());
        assertEquals(1000, first.equation().inputs().get(HYDROCHLORIC_ACID));
        assertTrue(second.equation().inputs().entrySet().containsAll(first.equation().outputs().entrySet()));
        assertEquals(second.equation().outputs(), tower.equation().inputs());
        assertEquals(5000, tower.equation().outputs().get(HYDROCHLORIC_ACID));
        assertEquals(29, tower.equation().outputs().get(Species.of("gregtech_chemistry:diphenylmethane_diisocyanate",
                DUST, 29, "C15H10N2O2")));
    }
}
