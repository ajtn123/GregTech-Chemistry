// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.SolutionReactions.CAUSTIC;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class ResidueSeparationTest {
    private final PackReagent.Keys keys = new PackReagent.Keys(PackFixture::id);

    @Test
    void packKeysResolveOnceAndCannotLeakIntoStandaloneOrAliasAnotherWorkpiece() {
        var seen = new HashSet<PackReagent>();
        var pack = Reactions.withPackMaterials(key -> {
            assertTrue(seen.add(key));
            return PackFixture.id(key);
        });
        assertEquals(PackReagent.values().length, seen.size());
        for (var plan : Reactions.standalone().plans()) {
            assertFalse(plan.requirements().stream().anyMatch(s -> s.id().startsWith("example:")));
            assertFalse(plan.batch().outputs().keySet().stream().anyMatch(s -> s.id().startsWith("example:")));
            assertFalse(plan.batch().rolls().stream().anyMatch(r -> r.product().id().startsWith("example:")));
        }
        assertThrows(IllegalArgumentException.class, () -> Reactions.withPackMaterials(key -> "example:same"));
        assertTrue(pack.plans().containsAll(Reactions.CATALOG.plans()));
        assertNotNull(pack.find(CHEMICAL_BATH, "metal_residue_dust"));
        assertNull(Reactions.standalone().find(CHEMICAL_BATH, "metal_residue_dust"));
        assertNotNull(Reactions.standalone().find(CENTRIFUGE, "heavily_fluorinated_trinium_solution"));
    }

    @Test
    void packFeedsStartWithRealRockAndRingFragmentsWithoutASeedIngot() {
        var tuff = CATALOG.find(MACERATOR, "tuff_dust").batch();
        assertEquals(Map.of(Species.item("minecraft:tuff"), 1), tuff.inputs());
        assertEquals(Map.of(Species.stream("gtceu:tuff", DUST), 1), tuff.outputs());
        var concentrate = CATALOG.find(CENTRIFUGE, "uelibrium_dust");
        assertEquals(Map.of(keys.dust(ASTEROID_FRAGMENT), 16, keys.liquid(COSMIC_DUST_DISPERSANT), 1000),
                concentrate.batch().inputs());
        assertEquals(Map.of(keys.dust(UELIBRIUM), 1, Species.stream("gtceu:stone", DUST), 15),
                concentrate.batch().outputs());
        assertEquals(122880, concentrate.route().cost().euPerTick());
        assertNull(Reactions.standalone().find(MACERATOR, "tuff_dust"));
        assertNull(Reactions.standalone().find(CENTRIFUGE, "uelibrium_dust"));
    }

    @Test
    void fourAmprosiumIngotsSeedTheBouleAndOneTinyDustActivatesUranium() {
        var id = PackFixture.id(AMPROSIUM);
        assertEquals(4, CATALOG.find(CRYSTALLIZER, "neutronium_boule").batch().inputs()
                .get(Species.of(id, INGOT, 1, "Ap")));
        assertEquals(1, CATALOG.find(REACTION_FURNACE, "fissioned_uranium_235_dust").batch().inputs()
                .get(Species.of(id, TINY_DUST, 9, "Ap")));
    }

    @Test
    void alkalineWashAndBedrockBathSupplyTheTwoOxideGrades() {
        var wash = CATALOG.find(REACTOR, "uncommon_residues_output").batch();
        assertEquals(24, wash.inputs().get(MineralProcessing.residue("stone_dust_residue")));
        assertEquals(1000, wash.inputs().get(CAUSTIC));
        assertEquals(925, wash.outputs().get(CAUSTIC));
        assertEquals(75, wash.outputs().get(MineralProcessing.RED_MUD));
        assertEquals(1, wash.outputs().get(keys.dust(UNCOMMON_RESIDUES)));
        var oxidizer = CATALOG.find(REACTOR, "dioxygen_difluoride_output");
        assertEquals(List.of(keys.item(MICROFOCUS_X_RAY_TUBE).amount(1)), oxidizer.catalysts());
        var oxidize = CATALOG.find(REACTOR, "partially_oxidized_residues_output").batch();
        assertEquals(1, oxidize.inputs().get(keys.dust(UNCOMMON_RESIDUES)));
        assertTrue(oxidize.inputs().entrySet().containsAll(oxidizer.batch().outputs().entrySet()));
        var bath = CATALOG.find(CHEMICAL_BATH, "metal_residue_dust").batch();
        assertTrue(bath.inputs().entrySet().containsAll(oxidize.outputs().entrySet()));
        assertEquals(100, bath.inputs().get(Species.stream(keys.id(BEDROCK_GAS), GAS)));
        var inert = CATALOG.find(CENTRIFUGE, "inert_residues_dust");
        assertEquals(List.of(keys.item(SEPARATION_ELECTROMAGNET).amount(1)), inert.catalysts());
        assertEquals(10, inert.batch().inputs().get(bath.outputs().keySet().iterator().next()));
        var dry = CATALOG.find(DEHYDRATOR, "oxidized_residues_output").batch();
        assertEquals(10000, inert.batch().outputs().get(dry.inputs().keySet().iterator().next()));
        assertEquals(Map.of(keys.dust(OXIDIZED_RESIDUES), 1, keys.dust(HEAVY_OXIDIZED_RESIDUES), 1), dry.outputs());
    }

    @Test
    void eachWeightHasThreeDistinctMagneticFractionsAndTheMagnetIsReusable() {
        int[] chances = {6, 6, 3, 5, 6, 1};
        int index = 0;
        for (var prefix : List.of("", "heavy_")) {
            var reduce = CATALOG.find(REACTION_FURNACE, prefix + "metallic_residues_output");
            assertEquals(3500, reduce.route().coil().kelvin());
            assertEquals(60000, reduce.batch().inputs().get(HYDROGEN));
            assertEquals(40000, reduce.batch().outputs().get(DILUTE_HF));
            var split = CATALOG.find(CENTRIFUGE, prefix + "metallic_residues_input");
            var metal = keys.dust(prefix.isEmpty() ? METALLIC_RESIDUES : HEAVY_METALLIC_RESIDUES);
            assertEquals(1, reduce.batch().outputs().get(metal));
            assertEquals(Map.of(metal, 10), split.batch().inputs());
            assertEquals(List.of(keys.item(SEPARATION_ELECTROMAGNET).amount(1)), split.catalysts());
            var rest = keys.dust(prefix.isEmpty() ? UNCOMMON_RESIDUES : EXOTIC_HEAVY_RESIDUES);
            assertEquals(1, split.batch().outputs().get(rest));
            assertEquals(10, split.batch().outputs().values().stream().mapToInt(Integer::intValue).sum());
            for (var family : List.of("diamagnetic", "paramagnetic", "ferromagnetic")) {
                var step = CATALOG.find(CENTRIFUGE, prefix + family + "_residues_input").batch();
                var ore = step.inputs().keySet().iterator().next();
                assertEquals(3, split.batch().outputs().get(ore));
                assertEquals(Map.of(ore, 6), step.inputs());
                assertEquals(chances[index], step.rolls().size());
                assertTrue(step.rolls().stream().allMatch(r -> r.count() == 1 && r.chance() == 2500));
                if (index == 3) assertEquals(Map.of(liquid("mercury", "Hg"), 36), step.outputs());
                else assertTrue(step.outputs().isEmpty());
                index++;
            }
        }
    }

    @Test
    void loadedMatrixAndZirconRoutesRetainTheirDistinctProducts() {
        var load = CATALOG.find(MIXER, "exotic_heavy_residues_input").batch();
        var strip = CATALOG.find(LARGE_REACTOR, "saturated_fullerene_sieving_matrix").batch();
        var matrix = keys.item(SATURATED_FULLERENE_SIEVING_MATRIX);
        assertEquals(Map.of(matrix, 1, CAUSTIC, 1000), load.outputs());
        assertEquals(1, strip.inputs().get(matrix));
        assertEquals(8000, strip.outputs().get(MineralProcessing.TRINIUM_SOLUTION));
        var separate = CATALOG.find(CENTRIFUGE, "heavily_fluorinated_trinium_solution").batch();
        assertEquals(Map.of(MineralProcessing.TRINIUM_SOLUTION, 8000), separate.inputs());
        assertEquals(60, separate.outputs().get(IndustrialSalts.salt("trinium_tetrafluoride", 5, "KeF4")));
        var zircon = Species.of(keys.id(ZIRCON), DUST, 6, "ZrSiO4");
        var crush = CATALOG.find(CENTRIFUGE, "red_zircon_powder4").batch();
        assertEquals(3, crush.outputs().get(zircon));
        var ceramic = CATALOG.find(REACTION_FURNACE, "zirconia_ceramic_dust").equation();
        assertEquals(Map.of(zircon, 6), ceramic.inputs());
        assertEquals(1, ceramic.outputs().get(Species.of(keys.id(ZIRCONIA_CERAMIC), DUST, 1, "ZrO2")));
        var wet = CATALOG.find(REACTOR, "zirconium_hafnium_chloride").batch();
        assertEquals(6, wet.inputs().get(zircon));
        var fluorite = Species.of(keys.id(FLUORITE), DUST, 3, "CaF2");
        assertEquals(Map.of(fluorite, 3), CATALOG.find(REACTOR, "fluorite_dust").equation().outputs());
        assertEquals(12, CATALOG.find(REACTION_FURNACE, "samarium_terbium_mixture_powder63").batch().outputs().get(fluorite));
    }
}
