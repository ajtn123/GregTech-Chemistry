// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MIXING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class ProcessBlendsTest {
    private static ReactionCatalog.Plan mix(String path) {
        return PackFixture.CATALOG.find(MIXER, path);
    }

    @Test
    void oneChargeTreatsSixteenSeedsForTheIncubator() {
        var seeds = mix("essence_seed");
        assertEquals(Map.of(Species.item("minecraft:beetroot_seeds"), 16, Species.item(PackFixture.id(ESSENCE)), 1,
                DISTILLED_WATER, 1000, CARBON_DIOXIDE, 1000), seeds.batch().inputs());
        assertEquals(Map.of(Species.item(PackFixture.id(ESSENCE_SEED)), 16), seeds.batch().outputs());
        assertEquals(400, seeds.route().cost().ticks());
        assertEquals(120, seeds.route().cost().euPerTick());
    }

    @Test
    void twoBatchesOfAstatidesReturnOnlyTheSuppliedAcid() {
        var astatide = mix("astatide_solution").equation().times(6);
        var salt = mix("mixed_astatide_salts_dust").equation().times(2);
        var tower = Reactions.CATALOG.find(DISTILLATION, "distill_dilute_sulfuric").equation().times(3);
        assertEquals(6000, astatide.inputs().get(SULFURIC_ACID));
        assertEquals(9000, salt.outputs().get(DILUTED_SULFURIC));
        var net = Equation.combine(astatide, salt, tower);
        assertFalse(net.inputs().containsKey(SULFURIC_ACID));
        assertFalse(net.outputs().containsKey(SULFURIC_ACID));
        assertEquals(3000, net.inputs().get(DISTILLED_WATER));
        assertEquals(3000, net.outputs().get(WATER));
        assertEquals(14, net.outputs().get(HighTemperatureReactions.MIXED_ASTATIDES));
        var cerium = mix("cerium_4_sulfate").equation();
        assertEquals(2000, cerium.inputs().get(SULFURIC_ACID));
        assertEquals(2000, cerium.losses().get(WATER));
    }

    @Test
    void tb6FitsASingleMixerAndPreservesTheHundredDustAssayAndRate() {
        var tb6 = mix("titanium_tb6_dust");
        assertEquals(14, tb6.route().circuit());
        assertEquals(6500, 2 * tb6.route().cost().ticks());
        assertEquals(480, tb6.route().cost().euPerTick());
        assertEquals(5, tb6.batch().inputs().size());
        var powder = tb6.batch().outputs().keySet().iterator().next();
        assertEquals(100, powder.units());
        assertEquals(Map.of("Ti", 85, "V", 10, "Fe", 2, "Al", 3), powder.atoms());
        assertEquals(50, tb6.batch().outputs().get(powder));
        assertThrows(IllegalArgumentException.class, () ->
                new ReactionCatalog.Plan(tb6.reaction(), tb6.method(), tb6.equation().times(2), tb6.route()));
        var copper = mix("copper_alloy_ingot_dust").batch().outputs().keySet().iterator().next();
        assertEquals(1, mix("conductive_alloy_dust").batch().inputs().get(copper));
        assertEquals(6, mix("aluminium_bronze_dust").batch().inputs().get(PowderBlends.basePowder("bronze")));
    }

    @Test
    void requiredMossHasOneRollAndFieldGeneratorsAreKept() {
        var moss = Species.item("minecraft:moss_carpet");
        var rooted = mix("rooted_dirt");
        var batch = assertInstanceOf(Formulation.class, rooted.batch());
        assertTrue(rooted.requirements().contains(moss));
        assertEquals(Map.of(moss, 1000), batch.inputChances());
        assertTrue(mix("grass_block").batch().inputChances().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> batch.times(2));
        for (int chance : new int[] {-1, 0, 10000, 10001}) {
            assertThrows(IllegalArgumentException.class, () ->
                    new Formulation("invalid", batch.inputs(), batch.outputs(), Map.of(moss, chance)));
        }
        assertThrows(IllegalArgumentException.class, () ->
                new Formulation("invalid", batch.inputs(), batch.outputs(), Map.of(WATER, 50)));
        for (var entry : Map.of("sunnarium", "uiv", "antihydrogen", "uv", "explosivehydrazine", "luv").entrySet()) {
            var generator = ProcessBlends.generator(entry.getValue());
            assertEquals(List.of(generator), mix(entry.getKey()).catalysts());
            assertFalse(mix(entry.getKey()).batch().inputs().containsKey(generator.species()));
        }
    }

    @Test
    void retainGravityRoomAndPhaseRequirements() {
        var magnetic = mix("magneto_resonatic_dust").route();
        assertTrue(magnetic.conditions().zeroGravity());
        assertTrue(magnetic.inCleanroom().using(IRON_CHLORIDE.amount(1)).conditions().zeroGravity());
        assertThrows(IllegalArgumentException.class, () ->
                ReactionCatalog.Route.run(MIXER, "no_pack", 80, 30).inZeroGravity());
        assertNull(Reactions.standalone().find(MIXER, magnetic.path()));
        assertEquals(LAW, mix("turbid_dragon_blood").route().conditions().room());
        assertEquals(STERILE, mix("dna_extraction_solution").route().conditions().room());
        assertEquals(CLEAN, mix("gamma_rays_photoresist").route().conditions().room());
        var electrolyte = mix("iron_chromium_redox_flow_battery_electrolyte_energy_release_cathode").batch();
        assertEquals(Map.of(Species.stream("gregtech_chemistry:iron_chromium", DISCHARGED), 16000), electrolyte.outputs());
        assertEquals(1000, mix("sunnarium").batch().inputs().get(HELIUM.grade(HELIUM.id(), PLASMA, 1000)));
        assertEquals(4000, mix("dew_of_the_void").batch().outputs().get(Species.stream(PackFixture.id(DEW_OF_THE_VOID), LIQUID)));
    }

    @Test
    void furnaceOutputsTransferDirectlyToTheirMixers() {
        var catalog = PackFixture.CATALOG;
        for (var entry : Map.of("euv_photoresist", HighTemperatureReactions.PERRHENATE,
                "gamma_rays_photoresist", HighTemperatureReactions.BOROCARBIDE).entrySet()) {
            var material = entry.getValue();
            var roast = catalog.find(REACTION_FURNACE, material.path() + "_dust");
            assertEquals(roast.batch().outputs().get(material), mix(entry.getKey()).batch().inputs().get(material));
        }
        var separation = mix("actinium_trinium_hydroxides_dust").batch();
        var precipitation = catalog.find(REACTOR, "nitrated_triniite_compound_solution").batch();
        assertEquals(2 * precipitation.outputs().get(TriniumReactions.HYDROXIDES),
                separation.inputs().get(TriniumReactions.HYDROXIDES));
        var front = mix("trinium_compound_front").batch();
        assertEquals(2 * front.inputs().get(ProcessBlends.fluid("actinium_radium_hydroxide_solution")),
                separation.outputs().get(ProcessBlends.fluid("actinium_radium_hydroxide_solution")));
        assertEquals(precipitation.outputs().get(TriniumReactions.RESIDUAL), front.inputs().get(TriniumReactions.RESIDUAL));
        assertEquals(3, mix("fluix_dust").batch().outputs().get(Species.stream(PackFixture.id(FLUIX), DUST)));
    }
}
