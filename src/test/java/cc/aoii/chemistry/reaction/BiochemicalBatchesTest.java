// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.PackFixture.id;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ProcessBlends.fluid;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BIOCHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.STERILE;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class BiochemicalBatchesTest {
    private static final Species SUGAR = dust("sugar", 3, "CH2O");
    private static final Species GLUTAMINE = compoundDust("glutamine", 20, "C5H10N2O3");

    private static Route run(String path, int ticks, int eu) {
        return BIOCHEMICAL_REACTIONS.run(BIOCHEMICAL_REACTOR, path, ticks, eu);
    }

    private static Batch pack(Route route) {
        var plan = CATALOG.find(BIOCHEMICAL_REACTOR, route.path());
        assertEquals(route, plan.route());
        assertNull(Reactions.standalone().find(BIOCHEMICAL_REACTOR, route.path()));
        return plan.batch();
    }

    private static Species packDust(PackReagent key) {
        return Species.stream(id(key), DUST);
    }

    private static Species packFluid(PackReagent key) {
        return Species.stream(id(key), LIQUID);
    }

    @Test
    void twoLegacyIdsSupplyTheSameTankAtVeryDifferentPowerAndVolume() {
        var bulk = Reactions.standalone().find(BIOCHEMICAL_REACTOR, "rawgrowthmedium");
        assertEquals(run("rawgrowthmedium", 20, 8388608), bulk.route());
        assertEquals(bulk, CATALOG.find(BIOCHEMICAL_REACTOR, "rawgrowthmedium"));
        var small = pack(run("raw_growth_medium", 500, 480));
        var medium = feed("raw_growth_medium", LIQUID);
        assertEquals(Map.of(medium, 100000), bulk.batch().outputs());
        assertEquals(Map.of(medium, 4000), small.outputs());
        assertEquals(Map.of(GLUTAMINE, 20, fluid("biomediumraw"), 1000,
                feed("mutagen", LIQUID), 1000, feed("biomass", LIQUID), 100000), bulk.batch().inputs());
        assertEquals(List.of(GLUTAMINE, packFluid(BASIC_FIBROBLAST_GROWTH_FACTOR),
                IndustrialSalts.reagent("ammonium_nitrate_solution", "N2H4O3"), packFluid(B27_SUPPLEMENT),
                packFluid(EPIDERMAL_GROWTH_FACTOR)), List.copyOf(small.inputs().keySet()));
        assertEquals(List.of(20, 1000, 1000, 1000, 1000), List.copyOf(small.inputs().values()));
        var mixer = CATALOG.find(MIXER, "clear_ammonia_solution").batch();
        var powder = pack(run("clear_ammonia_solution", 500, 7680));
        assertEquals(1000, powder.inputs().get(mixer.outputs().keySet().iterator().next()));
        assertEquals(Map.of(GLUTAMINE, 40), powder.outputs());
    }

    @Test
    void theDryRouteConsumesBothDustTypesAndLeavesTheOverlappingWetRecipeExplicit() {
        var item = packDust(ESCHERICIA_COLI);
        var spent = pack(run("succinic_acid_dust", 200, 480));
        // With a water tank the membrane builder keeps this item. Both accept the same pair of dust types.
        assertNull(CATALOG.find(BIOCHEMICAL_REACTOR, "malic_acid"));
        assertEquals(Map.of(SUGAR, 24, item, 1), spent.inputs());
        assertEquals(CATALOG.find(REACTOR, "succinic_acid_dust").batch().outputs(), spent.outputs());
        var alternate = pack(run("succinic_anhydride", 50, 7680));
        assertEquals(Map.of(compoundDust("succinimide", 12, "C4H5NO2"), 12,
                packDust(BREVIBACTERIUM_FLAVIUM), 1), alternate.inputs());
        assertEquals(Map.of(compoundDust("succinic_anhydride", 11, "C4H4O3"), 11, AMMONIA, 1000), alternate.outputs());
    }

    @Test
    void packOnlyFluidsKeepTheirOwnItemStacksAndSterileRoomRequirement() {
        var linoleic = pack(run("linoleic_acid", 200, 480));
        var chitosan = pack(run("chitosan", 100, 1920));
        var biotin = pack(run("biotin", 40, 7680));
        var lipoic = pack(run("alpha_lipoic_acid", 200, 1920).inRoom(STERILE));
        var agar = pack(run("unknownnutrientagar", 400, 1920));
        assertEquals(Map.of(packDust(YEAST), 6, feed("biomass", LIQUID), 1000), linoleic.inputs());
        assertEquals(Map.of(fluid("linoleic_acid"), 1000), linoleic.outputs());
        assertEquals(Map.of(packDust(BIFIDOBACTERIUM_BREVE), 8, fluid("chitin"), 1000), chitosan.inputs());
        assertEquals(Map.of(fluid("chitosan"), 1000), chitosan.outputs());
        assertEquals(Map.of(packDust(CUPRIAVIDUS_NECATOR), 2, SUGAR, 2, HYDROGEN, 1000, NITROGEN, 1000), biotin.inputs());
        assertEquals(Map.of(fluid("biotin"), 1000), biotin.outputs());
        assertEquals(Map.of(packDust(BREVIBACTERIUM_FLAVIUM), 8, SULFUR, 4, feed("biomass", LIQUID), 1000), lipoic.inputs());
        assertEquals(Map.of(fluid("lipoic_acid"), 1000), lipoic.outputs());
        assertEquals(Map.of(SALT, 16, feed("meat", DUST), 16, feed("agar", DUST), 16,
                packFluid(UNKNOWN_WATER), 4000, PHTHALIC_ACID, 4000), agar.inputs());
        assertEquals(Map.of(fluid("unknownnutrientagar"), 8000), agar.outputs());
    }

    @Test
    void membraneWorkpiecesSpendOnlyTheirShareOfTheIntermediateStacks() {
        var atp = pack(run("adenosine_triphosphate_disodium_salt", 600, 7680).inRoom(STERILE));
        var metal = pack(run("metallochaperone_protein", 600, 7680).inRoom(STERILE));
        var pump = pack(run("osmotic_pump_protein", 600, 7680).inRoom(STERILE));
        var catalyst = pack(run("proton_pump_atp_synthase", 800, 30720).inRoom(STERILE));
        var mixer = CATALOG.find(MIXER, "metallochaperone_biomaterial").batch();
        var salt = ProcessBlends.powder("adenosine_triphosphate_disodium_salt");
        assertEquals(Map.of(salt, 12, WATER, 1000), atp.outputs());
        assertEquals(1000, atp.inputs().get(packFluid(BACTERIAL_GROWTH_MEDIUM)));
        assertEquals(1000, metal.inputs().get(packFluid(ANIMAL_CELLS)));
        assertEquals(1, pump.inputs().get(salt));
        assertEquals(1, catalyst.inputs().get(salt));
        var first = packDust(METALLOCHAPERONE_PROTEIN);
        var second = packDust(OSMOTIC_PUMP_PROTEIN);
        assertEquals(1, metal.outputs().get(first) - mixer.inputs().get(first));
        assertEquals(0, pump.outputs().get(second) - mixer.inputs().get(second) - catalyst.inputs().get(second));
        assertEquals(Map.of(packDust(PROTON_PUMP_ATP_SYNTHASE), 3), catalyst.outputs());
    }
}
