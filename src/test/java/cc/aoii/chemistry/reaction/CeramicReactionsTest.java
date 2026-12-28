// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Room;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.ETHANOL;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class CeramicReactionsTest {
    private final Keys keys = new Keys(PackFixture::id);

    @Test void onePotashBatchSuppliesTwoCollectorsAndOneApatiteBatch() {
        var potassium = CATALOG.find(LARGE_REACTOR, "potassium_ethylate_dust");
        assertEquals(2, potassium.route().circuit());
        assertEquals(2000, potassium.batch().inputs().get(ETHANOL));
        assertEquals(2, potassium.batch().inputs().get(QUICKLIME));
        var carbonate = salt("high_purity_calcium_carbonate", 5, "CaCO3");
        var ethylate = salt("potassium_ethylate", 9, "KC2H5O");
        assertEquals(Map.of(ethylate, 18, carbonate, 5, WATER, 1000), potassium.batch().outputs());
        var collector = CATALOG.find(REACTOR, "potassium_ethylxanthate_dust");
        assertEquals(9, collector.batch().inputs().get(ethylate));
        var sodium = CATALOG.find(REACTOR, "sodium_ethylxanthate_dust");
        assertFalse(sodium.batch().inputs().containsKey(ETHANOL));
        assertEquals(12, sodium.batch().outputs().get(salt("sodium_ethylxanthate", 12, "C3H5NaOS2")));
        var borohydride = CATALOG.find(REACTOR, "sodium_borohydride_dust");
        assertEquals(List.of(SULFURIC_ACID.amount(1000)), borohydride.catalysts());
        assertEquals(27, borohydride.batch().outputs().get(salt("sodium_ethylate", 9, "C2H5ONa")));

        var wet = CATALOG.find(LARGE_REACTOR, "undried_hydroxyapatite_dust");
        assertEquals(5, wet.route().circuit());
        assertEquals(Map.of(dust("apatite", 9, "Ca5P3O12Cl"), 18, carbonate, 5, STEAM, 3000), wet.batch().inputs());
        assertEquals(Map.of(CeramicFeedstocks.WET_APATITE, 2, CALCIUM_CHLORIDE, 3, CARBON_DIOXIDE, 1000),
                wet.batch().outputs());
        var dry = CATALOG.find(DEHYDRATOR, "hydroxyapatite_ceramic_dust");
        var both = Equation.combine(wet.equation(), dry.equation().times(2));
        assertEquals(2000, both.outputs().get(WATER));
        assertFalse(both.outputs().containsKey(CeramicFeedstocks.WET_APATITE));
        assertEquals(2, both.outputs().get(Species.of(keys.id(HYDROXYAPATITE_CERAMIC), DUST, 1, "Ca5P3O13H")));
    }

    @Test void opticalCrystalNeedsTwelveBismuthAndThreeGasOrWaterOutlets() {
        var germania = CATALOG.find(DEHYDRATOR, "germanium_dioxide_dust");
        assertEquals(2000, germania.batch().inputs().get(WATER));
        assertEquals(4000, germania.batch().outputs().get(HYDROCHLORIC_ACID));
        var nitrate = CATALOG.find(LARGE_REACTOR, "bismuth_nitrate_solution");
        var crystal = CATALOG.find(REACTION_FURNACE, "bismuth_germanate_dust");
        assertEquals(7600, crystal.route().coil().kelvin());
        assertEquals(5_000_000, crystal.route().cost().euPerTick());
        assertEquals(Map.of(GERMANIA, 3, reagent("bismuth_nitrate_solution", "BiN3O10H2"), 12000), crystal.batch().inputs());
        assertEquals(Map.of(salt("bismuth_germanate", 33, "Bi12GeO20"), 33,
                NITROGEN_DIOXIDE, 36000, WATER, 12000, OXYGEN, 18000), crystal.batch().outputs());
        var all = Equation.combine(germania.equation(), nitrate.equation().times(12), crystal.equation());
        assertEquals(12, all.inputs().get(dust("bismuth", 1, "Bi")));
        assertFalse(all.inputs().containsKey(GERMANIA));
    }

    @Test void firedBatchesRespectCoilsAndFormulaUnits() {
        var lithium = CATALOG.find(REACTION_FURNACE, "lithium_oxide_ceramics_dust");
        assertEquals(2500, lithium.route().coil().kelvin());
        assertEquals(5, lithium.route().circuit());
        assertEquals(Map.of(dust("lithium", 1, "Li"), 4, OXYGEN, 2000), lithium.batch().inputs());
        assertEquals(2, lithium.batch().outputs().get(Species.of(keys.id(LITHIUM_OXIDE_CERAMICS), DUST, 1, "Li2O")));
        var nitride = CATALOG.find(REACTION_FURNACE, "titanium_nitride_ceramic_dust");
        assertEquals(3400, nitride.route().coil().kelvin());
        assertEquals(Map.of(TITANIUM, 2, NITROGEN, 2000), nitride.batch().inputs());
        var boride = CATALOG.find(REACTION_FURNACE, "thulium_hexaboride_ceramics_dust");
        assertEquals(Map.of(gas("argon", "Ar"), 1000), boride.batch().losses());
        assertEquals(6, boride.batch().inputs().get(dust("boron", 1, "B")));
        var mixer = CATALOG.find(MIXER, "tungsten_boron_mixture_dust");
        var furnace = CATALOG.find(REACTION_FURNACE, "tungsten_tetraboride_ceramics_dust");
        assertEquals(mixer.batch().outputs(), furnace.batch().inputs());
        assertEquals(3475, furnace.route().coil().kelvin());
        assertEquals(1000, CATALOG.find(DEHYDRATOR, "tungsten_trioxide_dust").batch().outputs().get(WATER));
    }

    @Test void spentSupportsCannotBeReusedOrProduceMoreCeramic() {
        var strontium = CATALOG.find(REACTOR, "strontium_carbonate_ceramic_dust");
        assertTrue(strontium.catalysts().isEmpty());
        assertEquals(2, strontium.batch().inputs().get(Species.stream("gtceu:hafnium", CATALYST)));
        assertEquals(3000, strontium.batch().outputs().get(DILUTED_SULFURIC));
        assertEquals(520, strontium.route().cost().ticks());
        var oxide = CATALOG.find(REACTOR, "silica_ceramic_dust");
        var seed = new Species("gtceu:enriched_naquadah", TINY_DUST, 9, Map.of("Nq-1", 1), 0);
        assertEquals(1, oxide.batch().inputs().get(seed));
        assertEquals(Map.of(seed, 1), oxide.batch().losses());
        assertEquals(Map.of(Species.of(keys.id(SILICA_CERAMIC), DUST, 1, "NqO"), 1, WATER, 2000, OXYGEN, 1000),
                oxide.batch().outputs());
        assertThrows(IllegalArgumentException.class, () -> oxide.equation().reverse());
    }

    @Test void boardEtchantsShareTheSameWorkpieceCostAndRoom() {
        record Tier(String path, PackReagent grade, int flakes, int foil, int acid, Room room, int ticks, int power) {}
        for (var tier : List.of(
                new Tier("advanced", BARIUM_TITANATE_CERAMIC, 3, 8, 500, Room.NONE, 900, 30),
                new Tier("extreme", TUNGSTEN_TETRABORIDE_CERAMICS, 4, 12, 1000, Room.CLEAN, 1200, 30),
                new Tier("elite", SILICA_CERAMIC, 4, 8, 2000, Room.CLEAN, 1500, 120),
                new Tier("wetware", HYDROXYAPATITE_CERAMIC, 4, 32, 5000, Room.CLEAN, 1800, 480),
                new Tier("bioware", TELLURATE_CERAMICS, 4, 32, 10000, Room.STERILE, 2100, 1920))) {
            boolean bio = tier.grade == TELLURATE_CERAMICS;
            var path = tier.path + (bio ? "_printed_circuit_board" : "_circuit_board");
            var iron = CATALOG.find(LARGE_REACTOR, path + (bio ? "" : "_iron3"));
            var sodium = CATALOG.find(LARGE_REACTOR, path + (bio ? "1" : "_persulfate"));
            assertEquals(tier.acid, iron.batch().inputs().get(IRON_CHLORIDE));
            assertEquals(2 * tier.acid, sodium.batch().inputs().get(liquid("sodium_persulfate", "Na2S2O8")));
            assertEquals(iron.batch().outputs(), sodium.batch().outputs());
            assertEquals(iron.batch().inputs().entrySet().stream().filter(e -> e.getKey().form().solid()).toList(),
                    sodium.batch().inputs().entrySet().stream().filter(e -> e.getKey().form().solid()).toList());
            for (var plan : List.of(iron, sodium)) {
                assertEquals(tier.room, plan.route().conditions().room());
                assertEquals(tier.ticks, plan.route().cost().ticks());
                assertEquals(tier.power, plan.route().cost().euPerTick());
                assertEquals(tier.flakes, plan.batch().inputs().get(Species.stream(keys.id(tier.grade), FLAKE)));
                assertEquals(tier.foil, plan.batch().inputs().entrySet().stream()
                        .filter(e -> e.getKey().form() == FOIL).findFirst().orElseThrow().getValue());
                assertNull(Reactions.standalone().find(LARGE_REACTOR, plan.route().path()));
                if (bio) {
                    assertThrows(IllegalArgumentException.class, () -> plan.route().inCleanroom());
                    assertEquals(Room.STERILE, plan.route().contact(400).conditions().room());
                }
            }
        }
    }

    @Test void standaloneKeepsBoardBlanksAndRegeneratesTheSameSieve() {
        var shared = Reactions.standalone();
        assertNull(shared.find(REACTION_FURNACE, "tungsten_tetraboride_ceramics_dust"));
        assertEquals(List.of(SODIUM_HYDROXIDE.amount(1)), shared.find(REACTOR, "phenolic_resin").catalysts());
        assertEquals(144, shared.find(REACTOR, "phenolic_board").batch().inputs()
                .get(Species.stream("gregtech_chemistry:phenolic_resin", LIQUID)));
        var firing = shared.find(REACTION_FURNACE, "zeolite_sieving_pellets_dust");
        var drying = shared.find(DEHYDRATOR, "zeolite_sieving_pellets_dust");
        var alcohol = shared.find(REACTOR, "tert_butanol").batch();
        assertEquals(firing.batch().outputs(), drying.batch().outputs());
        assertTrue(alcohol.inputs().entrySet().containsAll(firing.batch().outputs().entrySet()));
        assertTrue(alcohol.outputs().entrySet().containsAll(drying.batch().inputs().entrySet()));
    }
}
