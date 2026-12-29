// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.GrowthMediumReactions.*;
import static cc.aoii.chemistry.reaction.IndustrialSalts.PHOSPHORUS;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.feed;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.STERILE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.DUST;
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static org.junit.jupiter.api.Assertions.*;

class GrowthMediumReactionsTest {
    private static final Species COLLAGEN = feed("collagen", DUST);
    private static final Species AGAR = feed("agar", DUST);

    @Test
    void allTenMachineChargesKeepTheirSterileRequirement() {
        var routes = List.of(run(REACTOR, "bacterial_sludge", 600, 1920),
                run(DISTILLERY, "mutagen", 100, 7680).circuit(1),
                run(REACTOR, "collagen_from_bone_meal", 800, 480),
                run(REACTOR, "collagen_from_bone", 1600, 480),
                run(MIXER, "gelatin_mixture", 1600, 480),
                run(CENTRIFUGE, "gelatin", 2400, 480),
                run(AUTOCLAVE, "agar", 600, 480),
                run(MIXER, "raw_growth_medium", 1200, 7680),
                run(FLUID_HEATER, "sterile_growth_medium", 20, 7680).circuit(1),
                run(REACTOR, "stem_cells", 300, 30720));
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            for (var route : routes) {
                var plan = catalog.find(route.equipment(), route.path());
                assertEquals(route.inRoom(STERILE), plan.route());
                assertEquals(CATALOG.find(route.equipment(), route.path()), plan);
                if (route.equipment() == REACTOR) assertNull(catalog.find(LARGE_REACTOR, route.path()));
            }
        }
    }

    @Test
    void oneBoneAndTwoBoneMealRunsMatchExceptForTheItem() {
        var meal = CATALOG.find(REACTOR, "collagen_from_bone_meal").batch();
        var bone = CATALOG.find(REACTOR, "collagen_from_bone").batch();
        var meat = feed("meat", DUST);
        assertEquals(Map.of(meat, 1, Species.item("minecraft:bone_meal"), 1, SULFURIC_ACID, 500), meal.inputs());
        assertEquals(Map.of(meat, 2, Species.item("minecraft:bone"), 1, SULFURIC_ACID, 1000), bone.inputs());
        assertEquals(Map.of(COLLAGEN, 1, DILUTED_SULFURIC, 500), meal.outputs());
        assertEquals(Map.of(COLLAGEN, 2, DILUTED_SULFURIC, 1000), bone.outputs());
    }

    @Test
    void threeMixerRunsFeedTwoCentrifugeRunsAndEightAutoclaveCharges() {
        var mix = CATALOG.find(MIXER, "gelatin_mixture").batch();
        var separate = CATALOG.find(CENTRIFUGE, "gelatin").batch();
        var autoclave = CATALOG.find(AUTOCLAVE, "agar").batch();
        var liquid = feed("gelatin_mixture", LIQUID);
        var gelatin = feed("gelatin", DUST);
        assertEquals(Map.of(COLLAGEN, 4, PHOSPHORIC_ACID, 1000, WATER, 3000), mix.inputs());
        assertEquals(Map.of(liquid, 4000), mix.outputs());
        assertEquals(3 * mix.outputs().get(liquid), 2 * separate.inputs().get(liquid));
        assertEquals(List.of(PHOSPHORUS, gelatin), List.copyOf(separate.outputs().keySet()));
        assertEquals(Map.of(PHOSPHORUS, 1, gelatin, 4), separate.outputs());
        assertEquals(Map.of(gelatin, 1, DISTILLED_WATER, 1000), autoclave.inputs());
        assertEquals(Map.of(AGAR, 1), autoclave.outputs());
    }

    @Test
    void fortyHeaterRunsSupplyEightFinalChargesWithTheMixerPowderGrade() {
        var mutagen = feed("mutagen", LIQUID);
        var raw = feed("raw_growth_medium", LIQUID);
        var sterile = feed("sterilized_growth_medium", LIQUID);
        var sludge = CATALOG.find(REACTOR, "bacterial_sludge").batch();
        assertEquals(Map.of(feed("biomass", LIQUID), 1000, BACTERIA, 1000), sludge.inputs());
        assertEquals(Map.of(SLUDGE, 1000), sludge.outputs());
        var cut = CATALOG.find(DISTILLERY, "mutagen").batch();
        assertEquals(Map.of(ENRICHED, 1000), cut.inputs());
        assertEquals(Map.of(mutagen, 100), cut.outputs());
        var mixer = CATALOG.find(MIXER, "raw_growth_medium").batch();
        assertEquals(Map.of(feed("meat", DUST), 4, SALT, 4, CALCIUM, 4, AGAR, 4, mutagen, 4000), mixer.inputs());
        assertEquals(Map.of(raw, 4000), mixer.outputs());
        var heater = CATALOG.find(FLUID_HEATER, "sterile_growth_medium").batch();
        assertEquals(Map.of(raw, 100), heater.inputs());
        assertEquals(Map.of(sterile, 100), heater.outputs());
        var cells = CATALOG.find(REACTOR, "stem_cells").batch();
        assertEquals(Map.of(PowderBlends.basePowder("osmiridium"), 1, BACTERIA, 500, sterile, 500), cells.inputs());
        assertEquals(40 * heater.outputs().get(sterile), 8 * cells.inputs().get(sterile));
        assertEquals(Map.of(Species.item("gtceu:stem_cells"), 32, SLUDGE, 500), cells.outputs());
    }
}
