// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine.structure;

import cc.aoii.chemistry.machine.ChemicalEquipment;
import cc.aoii.chemistry.machine.ChemicalHatches;
import cc.aoii.chemistry.machine.structure.PlantParts.Ability;
import cc.aoii.chemistry.machine.structure.PlantParts.Alloy;
import cc.aoii.chemistry.machine.structure.PlantParts.Casing;
import cc.aoii.chemistry.machine.structure.PlantParts.Hatch;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.machine.structure.PlantLayout.*;
import static com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.*;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;

final class ElectrochemicalStructures {
    private ElectrochemicalStructures() {}

    static PlantLayout fuelCellGenerator(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("fuel_cell_generator"))
                .where('A', blocks(parts.casing(Casing.IRIDIUM_CASING))
                        .or(abilities(OUTPUT_ENERGY).or(abilities(INPUT_ENERGY).or(abilities(OUTPUT_LASER))))
                        .or(machines(parts.hatch(Hatch.ENERGY_DATA_HOLDER)).setMaxGlobalLimited(1)))
                .where('S', blocks(parts.casing(Casing.IRIDIUM_CASING))
                        .or(abilities(IMPORT_ITEMS))
                        .or(abilities(IMPORT_FLUIDS)))
                .where('T', blocks(parts.casing(Casing.IRIDIUM_CASING))
                        .or(abilities(EXPORT_ITEMS))
                        .or(abilities(EXPORT_FLUIDS))
                        .or(machines(ChemicalHatches.SEMIPERMEABLE_MEMBRANE_HATCH.get(), ChemicalHatches.ADVANCED_SEMIPERMEABLE_MEMBRANE_HATCH.get()).setMaxGlobalLimited(1)))
                .where('B', blocks(GCYMBlocks.ELECTROLYTIC_CELL.get()))
                .where('C', controller(definition))
                .where('D', blocks(ChemicalEquipment.Casing.FLOCCULATION_CASING.entry.get()))
                .where('E', blocks(parts.casing(Casing.IRIDIUM_CASING)))
                .where('F', blocks(GCYMBlocks.MOLYBDENUM_DISILICIDE_COIL_BLOCK.get()))
                .where('G', blocks(parts.casing(Casing.PRESSURE_CONTAINMENT_CASING)))
                .where('H', parts.frame(GTMaterials.HSSG))
                .where('I', blocks(parts.casing(Casing.IRIDIUM_PIPE_CASING)))
                .where('J', blocks(ChemicalEquipment.Casing.CALCIUM_OXIDE_CERAMIC_ANTI_METAL_CORROSION_MECHANICAL_BLOCK.entry.get()))
                .where('K', blocks(GTBlocks.FILTER_CASING.get()))
                .where('L', blocks(GTBlocks.CASING_PALLADIUM_SUBSTATION.get()))
                .where('M', blocks(ChemicalEquipment.Casing.CHEMICAL_CORROSION_RESISTANT_PIPE_CASING.entry.get()))
                .where('N', blocks(parts.casing(Casing.COBALT_OXIDE_CERAMIC_STRONG_THERMALLY_CONDUCTIVE_MECHANICAL_BLOCK)))
                .where('O', blocks(parts.casing(Casing.OXIDATION_RESISTANT_HASTELLOY_N_MECHANICAL_CASING)))
                .where('P', blocks(GTBlocks.CASING_PTFE_INERT.get()))
                .where('Q', blocks(GTBlocks.BATTERY_EMPTY_TIER_II.get()))
                .where('R', blocks(GTBlocks.FUSION_GLASS.get()));
    }

    static PlantLayout largeArcGenerator(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(start(FRONT, UP, RIGHT)
                    .aisle("AaaaaaA", "AaaaaaA", "ABCCCBA", "A A A A", "       ", "       ", "       ", "       ", "       ", "       ", "       ", "       ", "       ", "       ")
                    .aisle("aBBBBBa", "aD E Da", "BD C DB", "ADDDDDA", " DADAD ", "       ", "  DDD  ", "       ", "  DDD  ", "       ", "  DDD  ", "       ", "  DDD  ", "       ")
                    .aisle("aBBBBBa", "a  E  a", "B  C  B", "ADDDDDA", " DADAD ", "  A A  ", " DA AD ", "  A A  ", " DA AD ", "  A A  ", " DA AD ", "  A A  ", " DA AD ", "  A A  ")
                    .aisle("aBBBBBa", "BEEbEEF", "BCCCCCB", "ADDDDDA", " DADAD ", "       ", " D   D ", "       ", " D   D ", "       ", " D   D ", "       ", " D   D ", "       ")
                    .aisle("aBBBBBa", "a  E  a", "B  C  B", "ADDDDDA", " DADAD ", "  A A  ", " DA AD ", "  A A  ", " DA AD ", "  A A  ", " DA AD ", "  A A  ", " DA AD ", "  A A  ")
                    .aisle("aBBBBBa", "aD E Da", "BD C DB", "ADDDDDA", " DADAD ", "       ", "  DDD  ", "       ", "  DDD  ", "       ", "  DDD  ", "       ", "  DDD  ", "       ")
                    .aisle("AaaaaaA", "AaaaaaA", "ABCCCBA", "A A A A", "       ", "       ", "       ", "       ", "       ", "       ", "       ", "       ", "       ", "       "))
                .where('A', parts.frame(GTMaterials.StainlessSteel))
                .where('B', blocks(GCYMBlocks.CASING_NONCONDUCTING.get()))
                .where('C', blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                .where('D', blocks(GTBlocks.CASING_PALLADIUM_SUBSTATION.get()))
                .where('E', blocks(GCYMBlocks.ELECTROLYTIC_CELL.get()))
                .where('F', controller(definition))
                .where('a', blocks(GCYMBlocks.CASING_NONCONDUCTING.get())
                        .or(parts.autoGCYMAbilities(definition))
                        .or(abilities(ChemicalHatches.CATALYST).setMaxGlobalLimited(1))
                        .or(autoAbilities(true, false, true)))
                .where('b', parts.integralFramework());
    }

    static PlantLayout chemicalVaporDeposition(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("chemical_vapor_deposition"))
                .where('A', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('B', blocks(GTBlocks.CASING_PTFE_INERT.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('C', heatingCoils())
                .where('D', blocks(GTBlocks.FILTER_CASING.get()))
                .where('E', blocks(GTBlocks.CASING_PTFE_INERT.get()))
                .where('F', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('G', parts.glass())
                .where('H', controller(definition));
    }

    static PlantLayout physicalVaporDeposition(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("physical_vapor_deposition"))
                .where('A', blocks(GTBlocks.CASING_TUNGSTENSTEEL_ROBUST.get()))
                .where('C', blocks(GTBlocks.PLASTCRETE.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('D', controller(definition))
                .where('E', blocks(GTBlocks.CASING_TUNGSTENSTEEL_PIPE.get()))
                .where('F', blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                .where('J', parts.glass())
                .where('G', blocks(GTBlocks.PLASTCRETE.get()))
                .where('H', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('I', blocks(GTBlocks.FILTER_CASING.get()));
    }

    static PlantLayout biochemicalReaction(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("biochemical_reaction"))
                .where('A', parts.frame(parts.alloy(Alloy.HastelloyN)))
                .where('B', blocks(ChemicalEquipment.Glass.CHEMICAL_GRADE_GLASS.entry.get()))
                .where('C', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('D', blocks(GTBlocks.FILTER_CASING.get()))
                .where('E', blocks(GTBlocks.HIGH_POWER_CASING.get()))
                .where('F', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('G', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1))
                        .or(abilities(parts.ability(Ability.RADIATION_HATCH)).setMaxGlobalLimited(2)))
                .where('H', blocks(parts.casing(Casing.IRIDIUM_CASING)))
                .where('I', blocks(GTBlocks.CLEANROOM_GLASS.get()))
                .where('J', blocks(parts.casing(Casing.BIOLOGICAL_MECHANICAL_CASING)))
                .where('K', blocks(GTBlocks.FILTER_CASING_STERILE.get()))
                .where('L', controller(definition));
    }

    static PlantLayout biochemicalExtraction(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("biochemical_extraction"))
                .where('~', controller(definition))
                .where('A', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('B', blocks(parts.casing(Casing.BIOLOGICAL_MECHANICAL_CASING)))
                .where('C', blocks(GTBlocks.CLEANROOM_GLASS.get()))
                .where('D', blocks(GTBlocks.FILTER_CASING_STERILE.get()))
                .where('E', blocks(GTBlocks.FILTER_CASING.get()))
                .where('F', parts.frame(parts.alloy(Alloy.HastelloyN)))
                .where('G', blocks(GTBlocks.CASING_GRATE.get()))
                .where('H', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('a', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(abilities(parts.ability(Ability.THREAD_HATCH)).setMaxGlobalLimited(1))
                        .or(abilities(parts.ability(Ability.OVERCLOCK_HATCH)).setMaxGlobalLimited(1))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(abilities(IMPORT_FLUIDS).setExactLimit(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1)));
    }

    static PlantLayout integratedVaporDepositionSystem(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("integrated_vapor_deposition_system"))
                .where('A', blocks(parts.casing(Casing.ANTIFREEZE_HEATPROOF_MACHINE_CASING)))
                .where('B', parts.frame(parts.alloy(Alloy.BabbittAlloy)))
                .where('C', blocks(parts.casing(Casing.SPS_CASING)))
                .where('D', parts.glass())
                .where('E', parts.frame(GTMaterials.NaquadahAlloy))
                .where('F', blocks(ChemicalEquipment.Casing.STABILIZED_NAQUADAH_WATER_PLANT_CASING.entry.get()))
                .where('G', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('H', blocks(parts.casing(Casing.LAFIUM_MECHANICAL_CASING)))
                .where('I', blocks(parts.casing(Casing.HOLLOW_CASING)))
                .where('J', blocks(parts.casing(Casing.HERMETIC_CASING_UEV)))
                .where('K', blocks(GCYMBlocks.CASING_ATOMIC.get()))
                .where('L', blocks(parts.casing(Casing.IRIDIUM_CASING)))
                .where('M', parts.frame(parts.alloy(Alloy.Laurenium)))
                .where('N', blocks(parts.casing(Casing.AMPROSIUM_ACTIVE_CASING)))
                .where('O', blocks(parts.casing(Casing.IRIDIUM_CASING))
                        .or(parts.autoThreadLaserAbilities(definition))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('P', controller(definition))
                .where('Q', blocks(GTBlocks.CASING_PALLADIUM_SUBSTATION.get()))
                .where('R', blocks(parts.casing(Casing.PRESSURE_CONTAINMENT_CASING)))
                .where('S', blocks(parts.casing(Casing.STRONTIUM_CARBONATE_CERAMIC_RAY_ABSORBING_MECHANICAL_CUBE)))
                .where('T', blocks(parts.casing(Casing.NEUTRONIUM_STABLE_CASING)))
                .where('U', blocks(parts.casing(Casing.AMPROSIUM_PIPE_CASING)))
                .where('V', parts.frame(GTMaterials.Polytetrafluoroethylene))
                .where('W', blocks(parts.casing(Casing.ADVANCED_ASSEMBLY_LINE_UNIT)))
                .where('X', blocks(GCYMBlocks.CASING_CORROSION_PROOF.get()))
                .where('Y', blocks(parts.casing(Casing.CONTAINMENT_FIELD_GENERATOR)))
                .where('Z', blocks(ChemicalEquipment.Casing.NAQUADAH_REINFORCED_PLANT_CASING.entry.get()))
                .where('[', blocks(parts.casing(Casing.QUANTUM_GLASS)));
    }

    static PlantLayout electroplatingBath(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("electroplating_bath"))
                .where('A', blocks(GTBlocks.CASING_PTFE_INERT.get())
                        .or(abilities(INPUT_ENERGY))
                        .or(abilities(MAINTENANCE).setExactLimit(1))
                        .or(abilities(PARALLEL_HATCH)))
                .where('I', blocks(GTBlocks.CASING_PTFE_INERT.get())
                        .or(abilities(IMPORT_ITEMS))
                        .or(abilities(IMPORT_FLUIDS)))
                .where('J', blocks(GTBlocks.CASING_PTFE_INERT.get())
                        .or(abilities(EXPORT_ITEMS))
                        .or(abilities(EXPORT_FLUIDS))
                        .or(machines(ChemicalHatches.SEMIPERMEABLE_MEMBRANE_HATCH.get(), ChemicalHatches.ADVANCED_SEMIPERMEABLE_MEMBRANE_HATCH.get()).setExactLimit(1)))
                .where('B', blocks(GCYMBlocks.CASING_NONCONDUCTING.get()))
                .where('C', parts.frame(GTMaterials.Polytetrafluoroethylene))
                .where('D', blocks(GTBlocks.CASING_PTFE_INERT.get()))
                .where('E', blocks(ChemicalEquipment.Glass.CHEMICAL_GRADE_GLASS.entry.get()))
                .where('F', blocks(GCYMBlocks.ELECTROLYTIC_CELL.get()))
                .where('G', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('H', controller(definition));
    }

    static PlantLayout giantElectrochemicalWorkstation(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("giant_electrochemical_workstation"))
                .where('A', blocks(parts.casing(Casing.HYPER_MECHANICAL_CASING)))
                .where('B', blocks(parts.casing(Casing.SPACE_ELEVATOR_MECHANICAL_CASING))
                        .or(parts.autoThreadLaserAbilities(definition))
                        .or(machines(ChemicalHatches.SEMIPERMEABLE_MEMBRANE_HATCH.get(), ChemicalHatches.ADVANCED_SEMIPERMEABLE_MEMBRANE_HATCH.get()).setMaxGlobalLimited(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('C', blocks(ChemicalEquipment.Casing.CHEMICAL_CORROSION_RESISTANT_PIPE_CASING.entry.get()))
                .where('D', blocks(GCYMBlocks.CASING_NONCONDUCTING.get()))
                .where('E', parts.frame(parts.alloy(Alloy.HastelloyN)))
                .where('F', blocks(GCYMBlocks.ELECTROLYTIC_CELL.get()))
                .where('G', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('H', heatingCoils())
                .where('I', parts.frame(GTMaterials.Polytetrafluoroethylene))
                .where('J', blocks(ChemicalEquipment.Casing.CALCIUM_OXIDE_CERAMIC_ANTI_METAL_CORROSION_MECHANICAL_BLOCK.entry.get()))
                .where('K', blocks(parts.casing(Casing.NEUTRONIUM_STABLE_CASING)))
                .where('L', blocks(GTBlocks.HERMETIC_CASING_UHV.get()))
                .where('M', blocks(GTBlocks.FUSION_GLASS.get()))
                .where('N', blocks(parts.casing(Casing.IRIDIUM_PIPE_CASING)))
                .where('O', controller(definition));
    }
}
