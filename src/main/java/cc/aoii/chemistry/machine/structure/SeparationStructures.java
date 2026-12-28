// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine.structure;

import cc.aoii.chemistry.machine.ChemicalEquipment;
import cc.aoii.chemistry.machine.DryingChamber;
import cc.aoii.chemistry.machine.FlotationLine;
import cc.aoii.chemistry.machine.RareEarthCascade;
import cc.aoii.chemistry.machine.structure.PlantParts.Ability;
import cc.aoii.chemistry.machine.structure.PlantParts.Alloy;
import cc.aoii.chemistry.machine.structure.PlantParts.Casing;
import cc.aoii.chemistry.machine.structure.PlantParts.Hatch;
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
                        .setMinGlobalLimited(80 - RareEarthCascade.WINDOWS)
                        .or(parts.glass().setMaxGlobalLimited(RareEarthCascade.WINDOWS, 0))
                        .or(machines(parts.hatch(Hatch.RARE_EARTH_CASCADE)).setMaxGlobalLimited(1, 0))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1, 0))
                        .or(abilities(INPUT_ENERGY).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(INPUT_LASER).setMaxGlobalLimited(2, 0))
                        .or(parts.autoIOAbilities(definition))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('c', blocks(GTBlocks.CASING_TUNGSTENSTEEL_GEARBOX.get())
                        .or(blocks(parts.casing(Casing.AMPROSIUM_GEARBOX))
                                .setMaxGlobalLimited(RareEarthCascade.BANK_SIZE * RareEarthCascade.MAX_BANKS, 0)))
                .where('d', blocks(parts.casing(Casing.AMPROSIUM_PIPE_CASING)));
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
                .where('E', blocks(parts.casing(Casing.HASTELLOY_N_75_CASING))
                        .or(blocks(ChemicalEquipment.Casing.FLOTATION_CELL.entry.get())
                                .setMaxGlobalLimited(FlotationLine.MAX_CELLS, 0))
                        .or(machines(parts.hatch(Hatch.FLOTATION_AERATOR)).setMaxGlobalLimited(1, 0)))
                .where('#', air())
                .extend(PlantLayout.Module.FLOTATION, '~', template("flotation_extension"));
    }

    static PlantLayout vacuumDryingFurnace(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("vacuum_drying_furnace"))
                .where('~', controller(definition))
                .where('C', abilities(MUFFLER).setExactLimit(1))
                .where('A', blocks(parts.casing(Casing.RED_STEEL_CASING)).setMinGlobalLimited(2)
                        .or(machines(parts.hatch(Hatch.DRYING_TRAYS)).setMaxGlobalLimited(DryingChamber.MAX_TRAYS, 0))
                        .or(machines(parts.hatch(Hatch.VIBRATION_UNIT)).setMaxGlobalLimited(1, 0))
                        .or(machines(parts.hatch(Hatch.VACUUM_INTERFACE)).setMaxGlobalLimited(1, 0))
                        .or(abilities(parts.ability(Ability.THREAD_HATCH)).setMaxGlobalLimited(1, 0))
                        .or(abilities(INPUT_LASER).setMaxGlobalLimited(2, 0))
                        .or(abilities(parts.ability(Ability.OVERCLOCK_HATCH)).setMaxGlobalLimited(1, 0))
                        .or(abilities(INPUT_ENERGY).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1))
                        .or(abilities(IMPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(IMPORT_ITEMS).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(EXPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(EXPORT_ITEMS).setMaxGlobalLimited(1).setPreviewCount(1)))
                .where('B', heatingCoils())
                .where(' ', air());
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

    static PlantLayout dissolvingTank(MultiblockMachineDefinition definition, PlantParts parts) {
        // The plain tank can be fitted in place. A complete ring of matching coils heats the lined vessel.
        return new PlantLayout(start(LEFT, UP, FRONT)
                    .aisle("X###X", "OOOOO", "VGGGV", "XTTTX", "#XXX#")
                    .aisle("#####", "OJJJO", "GrrrG", "GrrrG", "XXXXX")
                    .aisle("#####", "OJKJO", "GrrrG", "GrrrG", "XXLXX")
                    .aisle("#####", "OJJJO", "GrrrG", "GrrrG", "XXXXX")
                    .aisle("X###X", "OOSOO", "VGGGV", "XGMGX", "#XXX#"))
                .where('S', controller(definition))
                .where('X', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('K', blocks(GTBlocks.CASING_INVAR_HEATPROOF.get()))
                .where('J', blocks(GTBlocks.CASING_INVAR_HEATPROOF.get()).or(heatingCoils()))
                .where('V', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get())
                        .or(blocks(GTBlocks.CASING_TUNGSTENSTEEL_ROBUST.get())))
                .where('L', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()).or(machines(parts.hatch(Hatch.DIGESTION_LID))))
                .where('M', blocks(GTBlocks.CASING_TEMPERED_GLASS.get()).or(machines(parts.hatch(Hatch.LEACHING_MANIFOLD))))
                .where('T', blocks(GTBlocks.CASING_TEMPERED_GLASS.get())
                        .or(abilities(parts.ability(Ability.THREAD_HATCH)).setMaxGlobalLimited(1, 0))
                        .or(abilities(INPUT_LASER).setMaxGlobalLimited(2, 0))
                        .or(abilities(parts.ability(Ability.OVERCLOCK_HATCH)).setMaxGlobalLimited(1, 0)))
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
}
