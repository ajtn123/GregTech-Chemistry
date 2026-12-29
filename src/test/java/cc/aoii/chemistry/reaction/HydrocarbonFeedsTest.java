// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.HighTemperatureReactions.DONOR;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.POLYMERIZATION;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.CATALYST;
import static org.junit.jupiter.api.Assertions.*;

class HydrocarbonFeedsTest {
    @Test
    void onlyTheTitaniumStepRequiresTheLargeReactor() {
        var routes = List.of(CHEMICAL_REACTIONS.run(REACTOR, "durene_dust", 150, 120),
                CHEMICAL_REACTIONS.run(REACTOR, "pyromellitic_dianhydride_dust", 150, 120),
                CHEMICAL_REACTIONS.run(REACTOR, "dimethylnaphthalene", 200, 120),
                CHEMICAL_REACTIONS.run(REACTOR, "propadiene", 240, 480),
                CHEMICAL_REACTIONS.run(REACTOR, "cyclooctadiene", 200, 30720),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "cyclopentadienyl_titanium_trichloride_dust", 780, 7680));
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            for (var route : routes) {
                var plan = catalog.find(route.equipment(), route.path());
                assertEquals(route, plan.route());
                assertEquals(CATALOG.find(route.equipment(), route.path()), plan);
                assertNull(catalog.find(route.equipment() == REACTOR ? LARGE_REACTOR : REACTOR, route.path()));
            }
        }
    }

    @Test
    void oneDureneBatchFeedsOneCleanroomPolymerization() {
        var methylate = CATALOG.find(REACTOR, "durene_dust").equation();
        var oxidize = CATALOG.find(REACTOR, "pyromellitic_dianhydride_dust").equation();
        var paa = CATALOG.find(POLYMERIZER, "paa");
        assertEquals(POLYMERIZATION.run(POLYMERIZER, "paa", 400, 122880).inCleanroom(), paa.route());
        assertEquals(24, methylate.outputs().get(compoundDust("durene", 24, "C10H14")));
        assertEquals(18, oxidize.outputs().get(compoundDust("pyromellitic_dianhydride", 18, "C10H2O6")));
        var net = Equation.combine(methylate, oxidize, paa.equation());
        assertEquals(Map.of(CHLOROMETHANE, 2000, DIMETHYLBENZENE, 1000, OXYGEN, 12000,
                organic("oxydianiline", "C12H12N2O"), 1000), net.inputs());
        assertEquals(Map.of(HYDROCHLORIC_ACID, 2000, WATER, 6000, organic("paa", "C22H14N2O7"), 1000), net.outputs());
        var naphthalene = CATALOG.find(REACTOR, "dimethylnaphthalene").equation();
        assertEquals(Map.of(METHANOL, 2000, NAPHTHALENE, 1000), naphthalene.inputs());
        assertEquals(Map.of(organic("dimethylnaphthalene", "C12H12"), 1000, WATER, 2000), naphthalene.outputs());
    }

    @Test
    void twoHydrogenTransfersMakeOneChargeOfPromoterForTheReactionFurnace() {
        var transfer = CATALOG.find(REACTOR, "propadiene").equation();
        assertEquals(List.of(BUTANE, organic("propadiene", "C3H4")), List.copyOf(transfer.outputs().keySet()));
        var titanium = CATALOG.find(LARGE_REACTOR, "cyclopentadienyl_titanium_trichloride_dust").equation();
        var promoter = compoundDust("cyclopentadienyl_titanium_trichloride", 23, "C10H10Cl2Ti");
        var net = Equation.combine(transfer.times(2), titanium);
        assertEquals(Map.of(BUTENE, 2000, PROPENE, 2000, TITANIUM_TETRACHLORIDE, 1000,
                organic("acetylene", "C2H2"), 2000), net.inputs());
        assertEquals(Map.of(BUTANE, 2000, promoter, 23, HYDROCHLORIC_ACID, 2000), net.outputs());
        var donor = CATALOG.find(REACTION_FURNACE, DONOR.path() + "_dust").batch();
        assertEquals(1, donor.inputs().get(promoter));
        assertEquals(Map.of(promoter, 1), donor.losses());
    }

    @Test
    void cyclooctadieneConsumesNickelSupport() {
        var plan = CATALOG.find(REACTOR, "cyclooctadiene");
        assertEquals(Map.of(Species.stream("gtceu:nickel", CATALYST), 1, BUTADIENE, 2000), plan.batch().inputs());
        assertTrue(plan.catalysts().isEmpty());
        assertEquals(Map.of(organic("cyclooctadiene", "C8H12"), 1000), plan.batch().outputs());
    }
}
