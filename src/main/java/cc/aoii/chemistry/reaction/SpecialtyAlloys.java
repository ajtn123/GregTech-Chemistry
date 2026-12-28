// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.MIXER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MIXING;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Workpieces whose grade depends on redstone, a crystal, a process gas or a particular installation. */
final class SpecialtyAlloys {
    private SpecialtyAlloys() {}

    static void register(ReactionCatalog.Builder catalog, Keys keys, Species copperAlloy) {
        var iron = dust("iron", 1, "Fe");
        var redstone = Species.stream("gtceu:redstone", DUST);
        var glass = dust("obsidian", 1, "MgFeSi2O4");
        var tellurite = salt("bismuth_tellurite", 5, "Bi2Te3");
        var magnetic = dust("magnetic_steel", 1, "Fe");

        catalog.formulate("mix/magneto_resonatic", new Formulation("Crystallize the magnetic blend in zero gravity.",
                        amounts(Species.of(keys.id(PRASIOLITE), DUST, 16, "Si5O10Fe").amount(3), tellurite.amount(6),
                                Species.of(keys.id(CUBIC_ZIRCONIA), DUST, 3, "ZrO2").amount(1), magnetic.amount(1)),
                        amounts(keys.dust(MAGNETO_RESONATIC).amount(9))),
                MIXING.run(MIXER, "magneto_resonatic_dust", 80, 30).inZeroGravity());
        catalog.formulate("mix/circuit_compound", new Formulation("Combine the three prepared circuit powders.",
                        amounts(salt("dibismuthhydroborat", 4, "Bi2HB").amount(3), tellurite.amount(2),
                                PowderBlends.basePowder("indium_gallium_phosphide").amount(1)),
                        amounts(keys.dust(CIRCUIT_COMPOUND).amount(6))),
                MIXING.run(MIXER, "circuit_compound_dust", 890, 15));
        catalog.formulate("mix/charged_cobalt_indium", new Formulation("Charge the intermetallic powder with computing gas.",
                        amounts(dust("indium", 1, "In").amount(10), dust("cobalt", 1, "Co").amount(2),
                                dust("cerium", 1, "Ce").amount(1), dust("caesium", 1, "Cs").amount(1),
                                Species.stream(keys.id(COSMIC_COMPUTING_MIXTURE), GAS).amount(1000)),
                        amounts(keys.dust(CHARGED_CAESIUM_CERIUM_COBALT_INDIUM).amount(14))),
                MIXING.run(MIXER, "charged_caesium_cerium_cobalt_indium_dust", 400, 31457280).inCleanroom());

        catalog.formulate("mix/redstone_alloy", new Formulation("Blend redstone with silicon.",
                        amounts(redstone.amount(1), SILICON.amount(1)), amounts(keys.dust(REDSTONE_ALLOY).amount(2))),
                MIXING.run(MIXER, "redstone_alloy_dust", 320, 30).circuit(2));
        catalog.formulate("mix/conductive_alloy", new Formulation("Use one dust from the copper-silicon charge.",
                        amounts(copperAlloy.amount(1), iron.amount(1), redstone.amount(1)),
                        amounts(keys.dust(CONDUCTIVE_ALLOY).amount(3))),
                MIXING.run(MIXER, "conductive_alloy_dust", 240, 30).circuit(3));
        catalog.formulate("mix/pulsating_alloy", new Formulation("One portion of ender dust per iron dust.",
                        amounts(iron.amount(1), ENDER_PEARL.amount(1)), amounts(keys.dust(PULSATING_ALLOY).amount(2))),
                MIXING.run(MIXER, "pulsating_alloy_dust", 160, 30).circuit(2));
        catalog.formulate("mix/vibrant_alloy", new Formulation("Add ender dust to energetic alloy.",
                        amounts(keys.dust(ENERGETIC_ALLOY).amount(1), ENDER_PEARL.amount(1)),
                        amounts(keys.dust(VIBRANT_ALLOY).amount(2))),
                MIXING.run(MIXER, "vibrant_alloy_dust", 400, 120).circuit(2));
        var darkSteel = keys.dust(DARK_STEEL);
        catalog.formulate("mix/dark_steel", new Formulation("Bind coal and obsidian with iron.",
                        amounts(iron.amount(1), Species.stream("gtceu:coal", DUST).amount(1), glass.amount(1)),
                        amounts(darkSteel.amount(3))),
                MIXING.run(MIXER, "dark_steel_dust", 300, 30).circuit(3));
        catalog.formulate("mix/end_steel", new Formulation("Use one unit of dark steel per endstone charge.",
                        amounts(Species.stream("gtceu:endstone", DUST).amount(1), darkSteel.amount(1), glass.amount(1)),
                        amounts(keys.dust(END_STEEL).amount(3))),
                MIXING.run(MIXER, "end_steel_dust", 360, 480).circuit(3));
        catalog.formulate("mix/fluix", new Formulation("Use separate Nether and Certus quartz grades.",
                        amounts(dust("nether_quartz", 1, "SiO2").amount(1), dust("certus_quartz", 1, "SiO2").amount(1),
                                redstone.amount(1)), amounts(keys.dust(FLUIX).amount(3))),
                MIXING.run(MIXER, "fluix_dust", 200, 16));
        catalog.formulate("mix/high_energy", new Formulation("Bind glowstone and redstone with aluminium.",
                        amounts(Species.stream("gtceu:glowstone", DUST).amount(4), redstone.amount(2), ALUMINIUM.amount(1)),
                        amounts(keys.dust(HIGH_ENERGY_MIXTURE).amount(4))),
                MIXING.run(MIXER, "high_energy_mixture_dust", 600, 480).circuit(3));
    }
}
