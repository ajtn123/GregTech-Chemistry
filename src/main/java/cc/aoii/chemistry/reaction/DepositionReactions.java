// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ProcessBlends.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.CHEMICAL_VAPOR_DEPOSITION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.VAPOR_DEPOSITION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Coating, wafer upgrades and membrane foils. The recipe book supplies the deposition machine. */
final class DepositionReactions {
    private DepositionReactions() {}

    static void register(Builder catalog) {
        // GT foils contain one quarter of a dust. The two carbon units give eight graphene foils.
        var graphene = Species.of("gtceu:graphene", FOIL, 4, "C");
        catalog.add("deposition/graphene", RULE,
                balance(of(salt("graphene_oxide", 3, "CO2"), METHANE), of(graphene, WATER)),
                VAPOR_DEPOSITION.run(CHEMICAL_VAPOR_DEPOSITION, "graphene", 120, 7680)
                        .using(Species.of("gtceu:nickel", PLATE, 1, "Ni").amount(1)));
        wafers(catalog);
        composite(catalog);
    }

    private static void wafers(Builder catalog) {
        var nano = Species.item("gtceu:nano_cpu_wafer");
        var qubit = Species.item("gtceu:qbit_cpu_wafer");
        catalog.formulate("deposition/nano_wafer", blend("Coat a CPU wafer with sixteen carbon fibers.",
                        nano.amount(1), Species.item("gtceu:cpu_wafer").amount(1),
                        Species.item("gtceu:carbon_fibers").amount(16), feed("glowstone", LIQUID).amount(576)),
                VAPOR_DEPOSITION.run(CHEMICAL_VAPOR_DEPOSITION, "nano_cpu_wafer", 1200, 1920).inCleanroom());
        catalog.formulate("deposition/quantum_eyes", blend("The faster upgrade spends two quantum eyes.",
                        qubit.amount(1), nano.amount(1), Species.item("gtceu:quantum_eye").amount(2),
                        Species.of("gtceu:gallium_arsenide", LIQUID, 288, "GaAs").amount(288)),
                VAPOR_DEPOSITION.run(CHEMICAL_VAPOR_DEPOSITION, "qbit_cpu_wafer_quantum_eye", 900, 1920).inCleanroom());
        var phosphide = Equation.powder("gtceu:indium_gallium_phosphide", 3,
                amounts(dust("indium", 1, "In").amount(1), dust("gallium", 1, "Ga").amount(1), PHOSPHORUS.amount(1)));
        catalog.formulate("deposition/radon", blend("The radon upgrade spends one dust of the mixer alloy.",
                        qubit.amount(1), nano.amount(1), phosphide.amount(1), gas("radon", "Rn").amount(50)),
                VAPOR_DEPOSITION.run(CHEMICAL_VAPOR_DEPOSITION, "qbit_cpu_wafer_radon", 1200, 1920).inCleanroom());
    }

    static void reinforcedFoil(Builder catalog, Species plate) {
        var foil = Species.stream("gregtech_chemistry:perfluorosulfonic_acid_polytetrafluoroethylene_copolymer", FOIL);
        var coated = Species.stream("gregtech_chemistry:ce_ox_poly_dopamine_reinforced_polytetrafluoroethylene", FOIL);
        catalog.formulate("deposition/reinforced_foil", new Formulation(
                        "One reinforced membrane takes sixteen foils. The support plate stays in the machine.",
                        amounts(foil.amount(16), fluid("poly_dopamine").amount(1000),
                                reagent("cerium_4_sulfate", "CeS2O8").amount(1000), HYDROGEN.amount(10000)),
                        amounts(coated.amount(16), SULFUR_DIOXIDE.amount(1000))),
                VAPOR_DEPOSITION.run(CHEMICAL_VAPOR_DEPOSITION, coated.path() + "_foil", 1200, 320000)
                        .using(plate.amount(1)));
    }

    private static void composite(Builder catalog) {
        var foil = Species.stream("gregtech_chemistry:perfluorosulfonic_acid_polytetrafluoroethylene_copolymer", FOIL);
        var composite = Species.stream("gregtech_chemistry:nanocrack_regulated_self_humidifying_composite_material", FOIL);
        catalog.formulate("deposition/composite_foil", new Formulation(
                        "The composite uses stage-five water and discharges one bucket of steam.",
                        amounts(powder("sulfonated_poly_arylene_ether_sulfone_random_copolymer").amount(1),
                                foil.amount(16), organic("nmethylpyrolidone", "C5H9NO").amount(3000),
                                TITANIUM.grade(TITANIUM.id(), PLASMA, 1000).amount(1000),
                                WATER.grade("gregtech_chemistry:extreme_temperature_water", LIQUID, 1000).amount(1000)),
                        amounts(composite.amount(16), STEAM.amount(1000))),
                VAPOR_DEPOSITION.run(CHEMICAL_VAPOR_DEPOSITION, composite.path() + "_foil", 1200, 320000));
    }

    static void pack(Builder catalog, Keys keys) {
        reinforcedFoil(catalog, keys.amprosium(PLATE));
        catalog.formulate("deposition/sol_gel", blend("The two powder grades bind into one modified composite dust.",
                        keys.dust(SOL_GEL_QD_INTERFACE_MODIFIED_MFPC).amount(1),
                        keys.dust(NANO_GOLD_MODIFIED_QDOT).amount(1), keys.dust(HIGH_PRESSURE_STATIC_ADSORPTION_MFPC).amount(1),
                        fluid("silica_gel_base").amount(1000)),
                VAPOR_DEPOSITION.run(CHEMICAL_VAPOR_DEPOSITION, "sol_gel_qd_interface_modified_mfpc_dust", 1200, 1200)
                        .inCleanroom());
        catalog.formulate("deposition/stabilized", blend("The assembled interface takes a 100 mB silver plasma dose.",
                        keys.dust(EXTREME_TEMPERATURE_INTERFACE_STABILIZED_MFPC).amount(1),
                        keys.dust(INTERFACE_SUPRAMOLECULAR_SELF_ASSEMBLY_MFPC).amount(1),
                        organic("hexamethyldisilazane", "C6H19NSi2").amount(1000),
                        feed("silver", PLASMA).amount(100), METHANE.amount(4000)),
                VAPOR_DEPOSITION.run(CHEMICAL_VAPOR_DEPOSITION,
                        "extreme_temperature_interface_stabilized_mfpc_dust", 1200, 2400));
    }
}
