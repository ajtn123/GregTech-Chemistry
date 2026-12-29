// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.PackFixture.id;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.COOLING;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static org.junit.jupiter.api.Assertions.*;

class PhaseChangesTest {
    private static Batch charge(String path, int ticks, int eu, Map<Species, Integer> feeds,
                                Map<Species, Integer> products) {
        var plan = CATALOG.find(VACUUM_FREEZER, path);
        assertNull(Reactions.standalone().find(VACUUM_FREEZER, path));
        assertEquals(COOLING.run(VACUUM_FREEZER, path, ticks, eu), plan.route());
        var batch = plan.batch();
        assertEquals(List.copyOf(feeds.entrySet()), List.copyOf(batch.inputs().entrySet()));
        assertEquals(List.copyOf(products.entrySet()), List.copyOf(batch.outputs().entrySet()));
        assertTrue(batch.inputChances().isEmpty() && batch.rolls().isEmpty());
        return batch;
    }

    @Test
    void castsUseOneIngotOfLiquidAtTheOriginalSpeeds() {
        var stainless = Species.of("gtceu:stainless_steel", LIQUID, 1296, "Fe6CrMnNi");
        var phosphide = Species.of("gtceu:manganese_phosphide", LIQUID, 288, "MnP");
        charge("stainless_steel_ingot", 120, 120, Map.of(stainless, 144),
                Map.of(Species.stream(stainless.id(), INGOT), 1));
        charge("manganese_phosphide_ingot", 80, 120, Map.of(phosphide, 144),
                Map.of(Species.stream(phosphide.id(), INGOT), 1));
    }

    @Test
    void onlyFumingAcidSuppliesTheCrystalsForTrinium() {
        var crystals = IndustrialSalts.salt("crystalline_nitric_acid", 5, "HNO3");
        var batch = charge("fuming_nitric_acid", 180, 120,
                Map.of(IndustrialSalts.reagent("fuming_nitric_acid", "HNO3"), 1000), Map.of(crystals, 5));
        var roast = CATALOG.find(REACTION_FURNACE, "trinium_compound_dust").batch();
        var frozen = assertInstanceOf(Equation.class, batch).times(8);
        assertEquals(roast.inputs().get(crystals), frozen.outputs().get(crystals));
    }

    @Test
    void draconiumConsumesLiquidHeliumAndReturnsOnlyHalfAsGas() {
        var hot = Species.of(id(DRACONIUM), HOT_INGOT, 1, "Dc");
        var liquid = HELIUM.grade(HELIUM.id(), LIQUID, 1000);
        assertEquals(Map.of(liquid, 1000), CATALOG.find(VACUUM_FREEZER, "liquid_helium").batch().outputs());
        var batch = charge("draconium_ingot", 100, 125829120, amounts(hot.amount(1), liquid.amount(1000)),
                amounts(hot.grade(hot.id(), INGOT, 1).amount(1), HELIUM.amount(500)));
        assertEquals(Map.of(HELIUM, 500), batch.losses());
        assertThrows(IllegalArgumentException.class, assertInstanceOf(Equation.class, batch)::reverse);
    }

    @Test
    void bothOganessonProductsAreGuaranteedAndFillTheOnlyTwoOutlets() {
        var hot = Species.of(id(HOT_OGANESSON), LIQUID, 1000, "Og");
        var cryotheum = Species.stream("gregtech_chemistry:gelid_cryotheum", LIQUID);
        var fines = Species.stream(id(ENDERIUM), SMALL_DUST);
        var product = Species.of(id(METASTABLE_OGANESSON), LIQUID, 144, "Og");
        var batch = charge("metastable_oganesson", 280, 491520, amounts(hot.amount(1000), cryotheum.amount(144)),
                amounts(fines.amount(2), product.amount(144)));
        var route = COOLING.run(VACUUM_FREEZER, "overflow", 280, 491520);
        var extra = new Formulation("Surplus outlet", batch.inputs(),
                amounts(fines.amount(2), product.amount(144), WATER.amount(100)));
        var builder = new ReactionCatalog.Builder();
        assertThrows(IllegalArgumentException.class, () -> builder.formulate("extra_cut", extra, route));
        assertThrows(IllegalArgumentException.class, () -> builder.formulate(
                "extra_feed", (Formulation) batch, route.using(WATER.amount(100))));
    }

    @Test
    void workpiecesKeepTheirExactFormsAndCoolantGrades() {
        charge("frozen_pearl", 600, 120, Map.of(ENDER_PEARL.grade(ENDER_PEARL.id(), GEM, 10), 1),
                Map.of(Species.item(id(FROZEN_PEARL)), 1));
        charge("fullerene_polymer_matrix_fine_tubing", 240, 500,
                Map.of(Species.item("gregtech_chemistry:fullerene_polymer_matrix_soft_tubing"), 1),
                Map.of(Species.item("gregtech_chemistry:fullerene_polymer_matrix_fine_tubing"), 1));
        charge("cold_ice_casing", 200, 1920, amounts(Species.item("gtceu:frostproof_machine_casing").amount(1),
                        WATER.grade("gtceu:ice", LIQUID, 1000).amount(10000),
                        Species.of("gtceu:vanadium_gallium", LIQUID, 576, "V3Ga").amount(576)),
                Map.of(Species.item(id(COLD_ICE_CASING)), 1));
        var coolant = Species.stream("gregtech_chemistry:coolant_liquid", LIQUID);
        assertEquals(Map.of(coolant, 1000), CATALOG.find(MIXER, "coolant_liquid").batch().outputs());
        charge("space_coolant_cell_10k", 400, 7680, amounts(Species.item("gtceu:tungsten_steel_fluid_cell").amount(1),
                coolant.amount(1000)), Map.of(Species.item(id(SPACE_COOLANT_CELL_10K)), 1));
    }
}
