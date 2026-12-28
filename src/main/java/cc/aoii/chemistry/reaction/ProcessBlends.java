// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.MIXER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MIXING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.STERILE;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Named industrial mixtures, treated solids, and two soil recipes with different input costs. */
final class ProcessBlends {
    private ProcessBlends() {}

    static Species fluid(String path) {
        return Species.stream("gregtech_chemistry:" + path, LIQUID);
    }

    static Species powder(String path) {
        return Species.stream("gregtech_chemistry:" + path, DUST);
    }

    static Species.Portion generator(String tier) {
        return Species.item("gtceu:" + tier + "_field_generator").amount(1);
    }

    static void register(ReactionCatalog.Builder catalog) {
        catalog.formulate("mix/absolute_ethanol", new Formulation("One sieve charge becomes wet during dehydration.",
                        amounts(OrganicSpecies.ETHANOL.amount(1000), powder("zeolite_sieving_pellets").amount(1)),
                        amounts(reagent("absolute_ethanol", "C2H6O").amount(1000), powder("wet_zeolite_sieving_pellets").amount(1))),
                MIXING.run(MIXER, "absolute_ethanol", 100, 120).inCleanroom());
        catalog.recover("mix/germanium", Recovery.of("Recover the precipitate from the ash liquor.",
                        amounts(fluid("ash_leaching_solution").amount(1000), reagent("tannic", "C76H52O46").amount(1000)),
                        amounts(salt("germanium_containing_precipitate", 1, "Ge").amount(1))),
                MIXING.run(MIXER, "germanium_containing_precipitate_dust", 200, 120));
        var euv = fluid("euv_photoresist");
        catalog.formulate("mix/euv_photoresist", new Formulation("Disperse one perrhenate charge in the resist.",
                        amounts(HighTemperatureReactions.PERRHENATE.amount(31), fluid("photoresist").amount(1000),
                                fluid("polyurethaneresin").amount(1000)), amounts(euv.amount(1000))),
                MIXING.run(MIXER, euv.path(), 400, 524288).inCleanroom());
        catalog.formulate("mix/gamma_photoresist", new Formulation("One full borocarbide charge upgrades the resist.",
                        amounts(HighTemperatureReactions.BOROCARBIDE.amount(29), powder("lanthanum_embedded_fullerene").amount(4),
                                euv.amount(1000), reagent("trichloroflerane", "FlCl3").amount(1000)),
                        amounts(fluid("gamma_rays_photoresist").amount(1000))),
                MIXING.run(MIXER, "gamma_rays_photoresist", 800, 1966080).inCleanroom());
        catalog.formulate("mix/graphene_gel", new Formulation("Recover one gel charge after binding graphene oxide.",
                        amounts(salt("graphene_oxide", 3, "CO2").amount(3), reagent("resorcinol", "C6H6O2").amount(1000),
                                OrganicSpecies.FORMALDEHYDE.amount(1000)), amounts(powder("graphene_gel_suspension").amount(1))),
                MIXING.run(MIXER, "graphene_gel_suspension_dust", 100, 120));
        catalog.formulate("mix/polycyclic_aromatics", new Formulation("Wet two portions of tetracene with naphthalene.",
                        amounts(salt("tetracene", 30, "C18H12").amount(2), OrganicSpecies.NAPHTHALENE.amount(1000)),
                        amounts(powder("polycyclic_aromatic_mixture").amount(3))),
                MIXING.run(MIXER, "polycyclic_aromatic_mixture_dust", 240, 7680).inCleanroom());
        catalog.formulate("mix/explosive_hydrazine", new Formulation("Keep the field generator in the mixer.",
                        amounts(Species.item("gtceu:gelled_toluene").amount(16), Species.item("minecraft:fire_charge").amount(8),
                                liquid("glyceryl_trinitrate", "C3H5N3O9").amount(1000),
                                fluid("dense_hydrazine_fuel_mixture").amount(3000)), amounts(fluid("explosivehydrazine").amount(4000))),
                MIXING.run(MIXER, "explosivehydrazine", 480, 1920).using(generator("luv")).inCleanroom());
        catalog.formulate("mix/mixed_chloride", new Formulation("Prepare one mixed catalyst precursor.",
                        amounts(ALUMINIUM_CHLORIDE.amount(4), liquid("titanium_tetrachloride", "TiCl4").amount(1000)),
                        amounts(powder("ti_al_chloride").amount(1))),
                MIXING.run(MIXER, "ti_al_chloride", 400, 120));
        catalog.formulate("mix/extraction_buffer", new Formulation("Use individual doses of CTAB and EDTA.",
                        amounts(salt("ctab", 1, "C19H42NBr").amount(1), salt("edta", 5, "C10H16N2O8").amount(1),
                                DISTILLED_WATER.amount(12000), SODIUM_HYDROXIDE.amount(4),
                                fluid("tris_hydrochloride_solution").amount(4000)),
                        amounts(fluid("dna_extraction_buffer").amount(16000))),
                MIXING.run(MIXER, "dna_extraction_solution", 200, 7680).inRoom(STERILE));
        catalog.formulate("mix/iron_chromium", new Formulation("Prepare the discharged catholyte for the flow cell.",
                        amounts(salt("iron_sulfate", 6, "FeSO4").amount(4), salt("sodium_sulfate", 7, "Na2SO4").amount(1),
                                SULFURIC_ACID.amount(4000), OXYGEN.amount(1000)),
                        amounts(Species.stream("gregtech_chemistry:iron_chromium", DISCHARGED).amount(16000))),
                MIXING.run(MIXER, "iron_chromium_redox_flow_battery_electrolyte_energy_release_cathode", 220, 1920));

        var dirt = Species.item("minecraft:dirt");
        var moss = Species.item("minecraft:moss_carpet");
        catalog.formulate("mix/grass", new Formulation("Plant short grass on a dirt block.",
                        amounts(dirt.amount(1), Species.item("minecraft:short_grass").amount(1)),
                        amounts(Species.item("minecraft:grass_block").amount(1))),
                MIXING.run(MIXER, "grass_block", 200, 16));
        catalog.formulate("mix/rooted_dirt", new Formulation("Moss is required and has a 10% chance of being consumed.",
                        amounts(moss.amount(1), dirt.amount(1)), amounts(Species.item("minecraft:rooted_dirt").amount(1)),
                        Map.of(moss, 1000)),
                MIXING.run(MIXER, "rooted_dirt", 200, 16));
    }
}
