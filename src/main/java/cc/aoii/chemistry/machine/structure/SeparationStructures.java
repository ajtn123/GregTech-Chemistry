// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine.structure;

import cc.aoii.chemistry.machine.ChemicalEquipment;
import cc.aoii.chemistry.machine.structure.PlantParts.Ability;
import cc.aoii.chemistry.machine.structure.PlantParts.Alloy;
import cc.aoii.chemistry.machine.structure.PlantParts.Casing;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.machine.structure.PlantLayout.*;
import static com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.*;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;

final class SeparationStructures {
    private SeparationStructures() {}

    static PlantLayout rareEarthCentrifugal(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("rare_earth_centrifugal"))
                .where('a', controller(definition))
                .where('b', blocks(GTBlocks.CASING_HSSE_STURDY.get())
                        .setMinGlobalLimited(80)
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('c', blocks(GTBlocks.CASING_TUNGSTENSTEEL_GEARBOX.get()))
                .where('d', blocks(parts.casing(Casing.AMPROSIUM_PIPE_CASING)));
    }

    static PlantLayout advancedRareEarthCentrifugal(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("comprehensive_tombarthite_processing_facility"))
                .where('A', blocks(GTBlocks.CASING_PTFE_INERT.get()))
                .where('B', blocks(parts.casing(Casing.SPS_CASING)))
                .where('C', blocks(GTBlocks.CASING_HSSE_STURDY.get()))
                .where('D', blocks(ChemicalEquipment.Glass.CHEMICAL_GRADE_GLASS.entry.get()))
                .where('E', blocks(parts.casing(Casing.HYPER_CORE)))
                .where('F', blocks(GTBlocks.FUSION_GLASS.get()))
                .where('G', parts.light())
                .where('H', parts.frame(GTMaterials.Duranium))
                .where('I', blocks(ChemicalEquipment.Casing.PPS_CORROSION_RESISTANT_MECHANICAL_HOUSING.entry.get()))
                .where('J', blocks(parts.casing(Casing.NEUTRONIUM_STABLE_CASING)))
                .where('K', parts.frame(parts.alloy(Alloy.Amprosium)))
                .where('L', blocks(parts.casing(Casing.HASTELLOY_N_75_CASING)))
                .where('M', blocks(ChemicalEquipment.Casing.CALCIUM_OXIDE_CERAMIC_ANTI_METAL_CORROSION_MECHANICAL_BLOCK.entry.get()))
                .where('N', blocks(ChemicalEquipment.Casing.STERILE_WATER_PLANT_CASING.entry.get()))
                .where('O', blocks(GCYMBlocks.ELECTROLYTIC_CELL.get()))
                .where('P', parts.frame(GTMaterials.Polytetrafluoroethylene))
                .where('Q', blocks(parts.casing(Casing.INDUSTRIAL_FRAMELESS_GLASS)))
                .where('R', blocks(ChemicalEquipment.Casing.CHEMICAL_CORROSION_RESISTANT_PIPE_CASING.entry.get()))
                .where('S', blocks(parts.casing(Casing.AMPROSIUM_PIPE_CASING)))
                .where('T', blocks(ChemicalEquipment.Casing.HIGH_PRESSURE_PIPE_CASING.entry.get()))
                .where('U', blocks(parts.casing(Casing.DEGENERATE_RHENIUM_CONSTRAINED_CASING)))
                .where('V', blocks(parts.casing(Casing.AMPROSIUM_ACTIVE_CASING)))
                .where('W', blocks(parts.casing(Casing.TITANIUM_NITRIDE_CERAMIC_IMPACT_RESISTANT_MECHANICAL_BLOCK)))
                .where('X', parts.glass())
                .where('Y', blocks(parts.casing(Casing.IRIDIUM_CASING)))
                .where('Z', blocks(GTBlocks.HERMETIC_CASING_UHV.get()))
                .where('[', blocks(parts.casing(Casing.PRESSURE_CONTAINMENT_CASING)))
                .where('\\', blocks(parts.casing(Casing.SPS_CASING))
                        .or(parts.autoLaserAbilities(definition))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where(']', blocks(parts.casing(Casing.AMPROSIUM_GEARBOX)))
                .where('^', controller(definition))
                .where('_', blocks(parts.casing(Casing.HIGH_STRENGTH_SUPPORT_SPINDLE)));
    }

    static PlantLayout industrialFlotationCell(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("industrial_flotation_cell"))
                .where('~', controller(definition))
                .where('D', blocks(parts.casing(Casing.HASTELLOY_N_75_GEARBOX)))
                .where('B', blocks(ChemicalEquipment.Casing.FLOTATION_CELL.entry.get()))
                .where('A', blocks(parts.casing(Casing.HASTELLOY_N_75_CASING))
                        .or(abilities(INPUT_ENERGY).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(parts.autoIOAbilities(definition))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('C', blocks(parts.casing(Casing.HASTELLOY_N_75_PIPE)))
                .where('E', blocks(parts.casing(Casing.HASTELLOY_N_75_CASING)))
                .where('#', air())
                .extend(PlantLayout.Module.FLOTATION, '~', template("flotation_extension"));
    }

    static PlantLayout vacuumDryingFurnace(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("vacuum_drying_furnace"))
                .where('~', controller(definition))
                .where('C', abilities(MUFFLER).setExactLimit(1))
                .where('A', blocks(parts.casing(Casing.RED_STEEL_CASING))
                        .or(abilities(INPUT_ENERGY).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1))
                        .or(abilities(IMPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(IMPORT_ITEMS).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(EXPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(EXPORT_ITEMS).setMaxGlobalLimited(1).setPreviewCount(1)))
                .where('B', heatingCoils())
                .where(' ', air());
    }

    static PlantLayout digestionTank(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("digestion_tank"))
                .where('S', controller(definition))
                .where('X', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('K', blocks(GTBlocks.CASING_INVAR_HEATPROOF.get()))
                .where('Y', blocks(GTBlocks.CASING_TUNGSTENSTEEL_ROBUST.get()))
                .where('M', heatingCoils())
                .where('O', blocks(GTBlocks.CASING_TUNGSTENSTEEL_ROBUST.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('A', parts.track(air()))
                .where('#', any());
    }

    static PlantLayout megaBathTank(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("mega_bath_tank"))
                .where('A', blocks(ChemicalEquipment.Casing.REINFORCED_STERILE_WATER_PLANT_CASING.entry.get()))
                .where('B', blocks(GCYMBlocks.CASING_WATERTIGHT.get()))
                .where('C', blocks(GTBlocks.CLEANROOM_GLASS.get()))
                .where('D', blocks(ChemicalEquipment.Casing.REINFORCED_STERILE_WATER_PLANT_CASING.entry.get())
                        .or(parts.autoThreadLaserAbilities(definition))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('E', parts.frame(GTMaterials.HSLASteel))
                .where('F', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('G', blocks(ChemicalEquipment.Casing.FLOCCULATION_CASING.entry.get()))
                .where('H', controller(definition))
                .where('I', blocks(GTBlocks.CASING_TUNGSTENSTEEL_GEARBOX.get()))
                .where('J', parts.frame(GTMaterials.Naquadria))
                .where('K', blocks(parts.casing(Casing.AMPROSIUM_PIPE_CASING)))
                .where('L', blocks(parts.casing(Casing.LASER_CASING)))
                .where('M', blocks(ChemicalEquipment.Glass.CHEMICAL_GRADE_GLASS.entry.get()))
                .where('N', blocks(GTBlocks.FILTER_CASING.get()));
    }

    static PlantLayout megaVacuumDryingFurnace(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("mega_vacuum_drying_furnace"))
                .where('~', controller(definition))
                .where('A', blocks(ChemicalEquipment.Casing.HIGH_PRESSURE_PIPE_CASING.entry.get()))
                .where('B', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('C', blocks(parts.casing(Casing.IRIDIUM_CASING)))
                .where('D', blocks(GTBlocks.CASING_GRATE.get()))
                .where('E', blocks(parts.casing(Casing.PRESSURE_CONTAINMENT_CASING)))
                .where('F', blocks(parts.casing(Casing.RED_STEEL_CASING)))
                .where('G', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('H', heatingCoils())
                .where('I', blocks(GTBlocks.CASING_TUNGSTENSTEEL_PIPE.get()))
                .where('J', parts.frame(GTMaterials.Tungsten))
                .where('K', blocks(GTBlocks.COMPUTER_CASING.get()))
                .where('L', blocks(GTBlocks.COMPUTER_HEAT_VENT.get()))
                .where('M', blocks(GTBlocks.HIGH_POWER_CASING.get()))
                .where('O', blocks(GTBlocks.HERMETIC_CASING_LuV.get()))
                .where('P', blocks(GTBlocks.CASING_TUNGSTENSTEEL_GEARBOX.get()))
                .where('Q', blocks(GTBlocks.FILTER_CASING.get()))
                .where('a', blocks(GTBlocks.HIGH_POWER_CASING.get())
                        .or(parts.autoThreadLaserAbilities(definition))
                        .or(abilities(MAINTENANCE).setExactLimit(1)));
    }

    static PlantLayout molecularOscillationDehydrator(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("molecular_oscillation_dehydrator"))
                .where('~', controller(definition))
                .where('A', blocks(parts.casing(Casing.MOLECULAR_CASING)))
                .where('B', blocks(parts.casing(Casing.CONTAINMENT_FIELD_GENERATOR)))
                .where('C', blocks(parts.casing(Casing.DEGENERATE_RHENIUM_CONSTRAINED_CASING)))
                .where('a', blocks(parts.casing(Casing.IRIDIUM_CASING))
                        .or(parts.autoThreadLaserAbilities(definition))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('D', blocks(parts.casing(Casing.IRIDIUM_CASING)))
                .where('E', blocks(parts.casing(Casing.RED_STEEL_CASING)))
                .where('F', blocks(parts.casing(Casing.AMPROSIUM_PIPE_CASING)))
                .where('G', heatingCoils())
                .where('H', blocks(parts.casing(Casing.PRESSURE_CONTAINMENT_CASING)))
                .where('I', blocks(parts.casing(Casing.AMPROSIUM_GEARBOX)))
                .where('J', blocks(GTBlocks.CASING_GRATE.get()))
                .where('K', parts.frame(parts.alloy(Alloy.HastelloyN)));
    }

    static PlantLayout dissolvingTank(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(start(LEFT, UP, FRONT)
                    .aisle("X###X", "OOOOO", "XGGGX", "XGGGX", "#XXX#")
                    .aisle("#####", "OKKKO", "GrrrG", "GrrrG", "XXXXX")
                    .aisle("#####", "OKKKO", "GrrrG", "GrrrG", "XXXXX")
                    .aisle("#####", "OKKKO", "GrrrG", "GrrrG", "XXXXX")
                    .aisle("X###X", "OOSOO", "XGGGX", "XGGGX", "#XXX#"))
                .where('S', controller(definition))
                .where('X', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('K', blocks(GTBlocks.CASING_INVAR_HEATPROOF.get()))
                .where('O', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, true)))
                .where('G', blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                .where('r', parts.track(any()))
                .where('#', any())
                .where('a', parts.frame(parts.alloy(Alloy.UltraLightweightCompositeSteel)))
                .where('b', blocks(parts.casing(Casing.STAINLESS_STEEL_CORROSION_RESISTANT_CASING)))
                .where('c', blocks(parts.casing(Casing.PRESSURE_RESISTANT_HOUSING_MECHANICAL_BLOCK)))
                .where('d', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get())
                        .or(abilities(INPUT_ENERGY).setMaxGlobalLimited(6))
                        .or(abilities(parts.ability(Ability.ACCELERATE_HATCH)).setMaxGlobalLimited(1)))
                .where('e', blocks(ChemicalEquipment.Casing.CHEMICAL_CORROSION_RESISTANT_PIPE_CASING.entry.get()))
                .where('f', blocks(parts.casing(Casing.IRIDIUM_PIPE_CASING)))
                .where('g', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('h', blocks(GTBlocks.HERMETIC_CASING_LuV.get()))
                .where('i', blocks(parts.casing(Casing.PRESSURE_CONTAINMENT_CASING)))
                .where('@', any())
                .extend(PlantLayout.Module.DISSOLVING_TANK, 'S', start(LEFT, UP, FRONT)
                        .aisle("bebeb", "bbbbb", "bhhhb", "bbbbb", "bbbbb")
                        .aisle("bebeb", "caiac", "ciiic", "caiac", "bcccb")
                        .aisle("bfbfb", "bfifb", "biiib", "bfifb", "bbbbb")
                        .aisle(" ggg ", "daiad", "diiid", "daiad", " ddd ")
                        .aisle(" ggg ", "daiad", "diiid", "daiad", " ddd ")
                        .aisle("bfbfb", "bfifb", "biiib", "bfifb", "bbbbb")
                        .aisle("bebeb", "caiac", "ciiic", "caiac", "bcccb")
                        .aisle("bebeb", "bbbbb", "bhhhb", "bbbbb", "bbbbb")
                        .aisle(" eae ", "     ", "     ", "     ", "     ")
                        .aisle("aeaea", "     ", "     ", "     ", "     ")
                        .aisle("aeaea", "     ", "     ", "     ", "     ")
                        .aisle("aeaea", "  @  ", "     ", "     ", "     ")
                        .aisle(" aaa ", "     ", "     ", "     ", "     "));
    }

    static PlantLayout crystallizationChamber(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(start(LEFT, UP, FRONT)
                    .aisle("aaaaa", "aBBBa", "aBBBa", "aaaaa", "     ")
                    .aisle("aCCCa", "B   B", "B   B", "aCCCa", " aaa ")
                    .aisle("aCDCa", "B E B", "B E B", "aCDCa", " aaa ")
                    .aisle("aCCCa", "B   B", "B   B", "aCCCa", " aaa ")
                    .aisle("aa~aa", "aBBBa", "aBBBa", "aaaaa", "     "))
                .where('~', controller(definition))
                .where('a', blocks(GTBlocks.CASING_STEEL_SOLID.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('B', blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                .where('C', heatingCoils())
                .where('D', blocks(GTBlocks.CASING_INVAR_HEATPROOF.get()))
                .where('E', parts.frame(GTMaterials.Steel))
                .where('f', blocks(GTBlocks.CASING_STEEL_SOLID.get())
                        .or(parts.autoIOAbilities(definition))
                        .or(abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2))
                        .or(abilities(parts.ability(Ability.ACCELERATE_HATCH)).setMaxGlobalLimited(1)))
                .where('b', blocks(parts.casing(Casing.PRESSURE_CONTAINMENT_CASING)))
                .where('c', blocks(GTBlocks.CASING_STEEL_SOLID.get()))
                .where('d', blocks(GTBlocks.FIREBOX_STEEL.get()))
                .where('e', blocks(GTBlocks.CASING_STEEL_PIPE.get()))
                .where('@', any())
                .extend(PlantLayout.Module.CRYSTALLIZATION_CHAMBER, '~', start(LEFT, UP, FRONT)
                        .aisle("fdddf", "bbbbb", "bbbbb", "bbbbb", "bbbbb", "     ")
                        .aisle("fcccf", "b b b", "b b b", "bebeb", "bebeb", " e e ")
                        .aisle("fcccf", "bbbbb", "bbbbb", "bbbbb", "bbbbb", " e e ")
                        .aisle("     ", "     ", "     ", "     ", " e e ", " e e ")
                        .aisle("     ", "     ", "     ", "     ", "     ", "     ")
                        .aisle("     ", "     ", "     ", "     ", "     ", "     ")
                        .aisle("  @  ", "     ", "     ", "     ", "     ", "     ")
                        .aisle("     ", "     ", "     ", "     ", "     ", "     "));
    }

    static PlantLayout largeCrystallizationChamber(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("large_crystallization_chamber"))
                .where('A', blocks(GCYMBlocks.CASING_HIGH_TEMPERATURE_SMELTING.get())
                        .or(parts.autoGCYMAbilities(definition))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('B', blocks(GCYMBlocks.CASING_HIGH_TEMPERATURE_SMELTING.get()))
                .where('C', blocks(ChemicalEquipment.Casing.HIGH_PRESSURE_RESISTANT_CASING.entry.get()))
                .where('D', blocks(parts.casing(Casing.IRIDIUM_CASING)))
                .where('E', blocks(GTBlocks.CASING_EXTREME_ENGINE_INTAKE.get()))
                .where('F', blocks(parts.casing(Casing.MAGNESIUM_OXIDE_CERAMIC_HIGH_TEMPERATURE_INSULATION_MECHANICAL_BLOCK)))
                .where('G', parts.frame(GTMaterials.NaquadahAlloy))
                .where('H', blocks(GTBlocks.CASING_GRATE.get()))
                .where('I', blocks(parts.casing(Casing.PRESSURE_CONTAINMENT_CASING)))
                .where('J', parts.frame(GTMaterials.Naquadah))
                .where('K', blocks(GTBlocks.FUSION_GLASS.get()))
                .where('L', heatingCoils())
                .where('M', blocks(ChemicalEquipment.Casing.PPS_CORROSION_RESISTANT_MECHANICAL_HOUSING.entry.get()))
                .where('N', blocks(parts.casing(Casing.BORON_CARBIDE_CERAMIC_RADIATION_RESISTANT_MECHANICAL_CUBE)))
                .where('O', blocks(GTBlocks.CASING_TUNGSTENSTEEL_PIPE.get()))
                .where('P', blocks(GCYMBlocks.CASING_CORROSION_PROOF.get()))
                .where('Q', parts.frame(GTMaterials.IncoloyMA956))
                .where('R', controller(definition));
    }

    static PlantLayout giantFlotationTank(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("giant_flotation_tank"))
                .where('A', blocks(parts.casing(Casing.HASTELLOY_N_75_CASING))
                        .or(parts.autoThreadLaserAbilities(definition))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('B', controller(definition))
                .where('C', blocks(GCYMBlocks.CASING_CORROSION_PROOF.get()))
                .where('D', blocks(parts.casing(Casing.ALUMINIUM_BRONZE_CASING)))
                .where('E', blocks(parts.casing(Casing.HASTELLOY_N_75_CASING)))
                .where('F', blocks(ChemicalEquipment.Casing.CALCIUM_OXIDE_CERAMIC_ANTI_METAL_CORROSION_MECHANICAL_BLOCK.entry.get()))
                .where('G', parts.frame(GTMaterials.WatertightSteel))
                .where('H', blocks(parts.casing(Casing.INCONEL_625_PIPE)))
                .where('I', blocks(ChemicalEquipment.Casing.STABILIZED_NAQUADAH_WATER_PLANT_CASING.entry.get()))
                .where('J', parts.frame(GTMaterials.MaragingSteel300))
                .where('K', parts.frame(GTMaterials.Duranium))
                .where('L', blocks(parts.casing(Casing.HASTELLOY_N_75_GEARBOX)))
                .where('M', blocks(parts.casing(Casing.HASTELLOY_N_75_PIPE)))
                .where('N', blocks(ChemicalEquipment.Casing.FLOTATION_CELL.entry.get()))
                .where('O', blocks(parts.casing(Casing.AMPROSIUM_PIPE_CASING)));
    }

    static PlantLayout dissolutionCore(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("dissolution_core"))
                .where('A', blocks(parts.casing(Casing.BORON_CARBIDE_CERAMIC_RADIATION_RESISTANT_MECHANICAL_CUBE)))
                .where('B', blocks(GCYMBlocks.ELECTROLYTIC_CELL.get()))
                .where('C', blocks(ChemicalEquipment.Casing.STABILIZED_NAQUADAH_WATER_PLANT_CASING.entry.get()))
                .where('D', blocks(parts.casing(Casing.AMPROSIUM_PIPE_CASING)))
                .where('E', blocks(parts.casing(Casing.NEUTRONIUM_STABLE_CASING)))
                .where('F', blocks(parts.casing(Casing.HYPER_MECHANICAL_CASING)))
                .where('G', parts.frame(GTMaterials.BlackSteel))
                .where('H', blocks(parts.casing(Casing.TITANIUM_NITRIDE_CERAMIC_IMPACT_RESISTANT_MECHANICAL_BLOCK)))
                .where('I', blocks(GTBlocks.CASING_PTFE_INERT.get()))
                .where('J', blocks(GTBlocks.FUSION_GLASS.get()))
                .where('K', blocks(ChemicalEquipment.Casing.NAQUADAH_REINFORCED_PLANT_CASING.entry.get()))
                .where('L', parts.frame(GTMaterials.Polytetrafluoroethylene))
                .where('M', blocks(ChemicalEquipment.Casing.PLASMA_HEATER_CASING.entry.get()))
                .where('N', blocks(parts.casing(Casing.HYPER_MECHANICAL_CASING))
                        .or(parts.autoThreadLaserAbilities(definition))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('O', blocks(ChemicalEquipment.Casing.PPS_CORROSION_RESISTANT_MECHANICAL_HOUSING.entry.get()))
                .where('P', blocks(ChemicalEquipment.Casing.CALCIUM_OXIDE_CERAMIC_ANTI_METAL_CORROSION_MECHANICAL_BLOCK.entry.get()))
                .where('Q', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('R', heatingCoils())
                .where('S', blocks(ChemicalEquipment.Casing.PI_HIGH_TEMPERATURE_INSULATION_MECHANICAL_HOUSING.entry.get()))
                .where('T', blocks(parts.casing(Casing.AMPROSIUM_ACTIVE_CASING)))
                .where('U', controller(definition));
    }
}
