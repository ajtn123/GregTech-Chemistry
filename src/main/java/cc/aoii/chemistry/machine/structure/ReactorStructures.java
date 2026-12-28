// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine.structure;

import cc.aoii.chemistry.machine.ChemicalEquipment;
import cc.aoii.chemistry.machine.ChemicalHatches;
import cc.aoii.chemistry.machine.structure.PlantParts.Ability;
import cc.aoii.chemistry.machine.structure.PlantParts.Alloy;
import cc.aoii.chemistry.machine.structure.PlantParts.Casing;
import cc.aoii.chemistry.machine.structure.PlantParts.Hatch;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.machine.structure.PlantLayout.*;
import static com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.*;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;

final class ReactorStructures {
    private ReactorStructures() {}

    static PlantLayout chemicalPlant(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("chemical_plant"))
                .where('a', controller(definition))
                .where('b', blocks(GTBlocks.CASING_PTFE_INERT.get())
                        .setMinGlobalLimited(60)
                        .or(abilities(ChemicalHatches.CATALYST).setMaxGlobalLimited(1)
                                .or(machines(parts.hatch(Hatch.CATALYSIS_DATA_HOLDER)).setMaxGlobalLimited(1, 0)))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(parts.autoAccelerateAbilities(definition))
                        .or(machines(parts.hatch(Hatch.MACHINE_ACCESS_LINK)).setMaxGlobalLimited(1, 0))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('c', heatingCoils())
                .where('d', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get())
                        .or(blocks(ChemicalEquipment.Casing.HIGH_PRESSURE_PIPE_CASING.entry.get())
                                .setMaxGlobalLimited(2, 0)));
    }

    static PlantLayout chemicalComplex(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("chemical_complex"))
                .where('A', blocks(ChemicalEquipment.Casing.NAQUADAH_REINFORCED_PLANT_CASING.entry.get()))
                .where('B', blocks(GTBlocks.CASING_PTFE_INERT.get())
                        .or(abilities(ChemicalHatches.CATALYST).setMaxGlobalLimited(2)
                                .or(machines(parts.hatch(Hatch.CATALYSIS_DATA_HOLDER)).setMaxGlobalLimited(1, 0)))
                        .or(parts.autoThreadLaserAbilities(definition))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('C', blocks(parts.casing(Casing.PRESSURE_CONTAINMENT_CASING)))
                .where('D', parts.frame(parts.alloy(Alloy.BabbittAlloy)))
                .where('E', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('F', parts.frame(GTMaterials.Polytetrafluoroethylene))
                .where('G', blocks(parts.casing(Casing.STRENGTHEN_THE_BASE_BLOCK)))
                .where('H', blocks(GTBlocks.CASING_PTFE_INERT.get()))
                .where('I', heatingCoils())
                .where('J', parts.frame(GTMaterials.StainlessSteel))
                .where('K', blocks(ChemicalEquipment.Glass.CHEMICAL_GRADE_GLASS.entry.get()))
                .where('L', controller(definition));
    }

    static PlantLayout reactionFurnace(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(start(BACK, UP, LEFT)
                    .aisle("A   A", "ABBBA", "BBCBB", "BBBBB", " BBB ")
                    .aisle("     ", "BBBBB", "BDCDB", "BDCDB", "BAAAB")
                    .aisle("     ", "~BBBB", "CCCCC", "BCCCB", "BAFAB")
                    .aisle("     ", "BBBBB", "BDCDB", "BDCDB", "BAAAB")
                    .aisle("A   A", "ABBBA", "BBCBB", "BBBBB", " BBB "))
                .where('~', controller(definition))
                .where('A', parts.frame(GTMaterials.Steel))
                .where('C', heatingCoils())
                .where('D', blocks(GTBlocks.CASING_STEEL_PIPE.get()))
                .where('B', blocks(GTBlocks.CASING_STEEL_SOLID.get())
                        .setMinGlobalLimited(20)
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(machines(parts.hatch(Hatch.MACHINE_ACCESS_LINK)).setMaxGlobalLimited(1, 0))
                        .or(abilities(ChemicalHatches.CATALYST).setMaxGlobalLimited(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('F', abilities(MUFFLER))
                .where('a', blocks(GTBlocks.CASING_STEEL_SOLID.get())
                        .or(parts.autoIOAbilities(definition))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(abilities(parts.ability(Ability.ACCELERATE_HATCH)).setMaxGlobalLimited(1)))
                .where('b', blocks(GTBlocks.CASING_PTFE_INERT.get()))
                .where('c', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('d', blocks(GTBlocks.CASING_STEEL_SOLID.get()))
                .where('e', parts.frame(GTMaterials.Steel))
                .where('f', blocks(GTBlocks.STEEL_HULL.get()))
                .where('@', any())
                .extend(PlantLayout.Module.REACTION_FURNACE, '~', start(LEFT, UP, FRONT)
                        .aisle(" eee  aaa ", "       a  ", "          ", "          ", "          ")
                        .aisle("efffedbbba", "      bbb ", "      bbb ", "      bbb ", "       b  ")
                        .aisle("efffedbbba", "     dbcba", "      bcb ", "      bcb ", "     cccb ")
                        .aisle("efffedbbba", "  @   bbb ", "      bbb ", "      bbb ", "       b  ")
                        .aisle(" eee  aaa ", "       a  ", "          ", "          ", "          "));
    }

    static PlantLayout magneticEnergyReactionFurnace(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("magnetic_energy_reaction_furnace"))
                .where('~', controller(definition))
                .where('A', blocks(GTBlocks.CASING_TUNGSTENSTEEL_TURBINE.get()))
                .where('B', heatingCoils())
                .where('C', blocks(parts.casing(Casing.HIGH_STRENGTH_CONCRETE)))
                .where('D', blocks(parts.casing(Casing.LAFIUM_MECHANICAL_CASING)))
                .where('E', blocks(GCYMBlocks.ELECTROLYTIC_CELL.get()))
                .where('F', blocks(parts.casing(Casing.MAGTECH_CASING)))
                .where('G', blocks(parts.casing(Casing.TRANSCENDENTALLY_AMPLIFIED_MAGNETIC_CONFINEMENT_CASING)))
                .where('H', blocks(ChemicalHelper.getBlock(TagPrefix.block, GTMaterials.NeodymiumMagnetic)))
                .where('I', blocks(GTBlocks.CASING_PALLADIUM_SUBSTATION.get()))
                .where('J', blocks(parts.casing(Casing.AMPROSIUM_PIPE_CASING)))
                .where('K', blocks(GTBlocks.BATTERY_EMPTY_TIER_III.get()))
                .where('L', parts.frame(GTMaterials.Neutronium))
                .where('M', blocks(GCYMBlocks.CASING_NONCONDUCTING.get()))
                .where('N', blocks(parts.casing(Casing.RESTRAINT_DEVICE)))
                .where('O', blocks(GTBlocks.FUSION_GLASS.get()))
                .where('a', blocks(GCYMBlocks.CASING_NONCONDUCTING.get())
                        .or(parts.autoThreadLaserAbilities(definition))
                        .or(abilities(MAINTENANCE).setExactLimit(1)));
    }

    static PlantLayout highTemperatureReactionHub(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("high_temperature_reaction_hub"))
                .where('~', controller(definition))
                .where('A', blocks(GTBlocks.STEEL_HULL.get()))
                .where('B', blocks(GCYMBlocks.CASING_HIGH_TEMPERATURE_SMELTING.get()))
                .where('b', blocks(GCYMBlocks.CASING_HIGH_TEMPERATURE_SMELTING.get())
                        .or(parts.autoThreadLaserAbilities(definition))
                        .or(abilities(ChemicalHatches.CATALYST).setMaxGlobalLimited(1))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(abilities(MAINTENANCE)))
                .where('C', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('D', blocks(GCYMBlocks.HEAT_VENT.get()))
                .where('E', blocks(parts.casing(Casing.OXIDATION_RESISTANT_HASTELLOY_N_MECHANICAL_CASING)))
                .where('F', blocks(GTBlocks.CASING_GRATE.get()))
                .where('G', blocks(GTBlocks.CASING_TUNGSTENSTEEL_PIPE.get()))
                .where('H', parts.frame(GTMaterials.Naquadah))
                .where('I', blocks(ChemicalEquipment.Casing.HIGH_PRESSURE_PIPE_CASING.entry.get()))
                .where('J', blocks(parts.casing(Casing.NAQUADAH_ALLOY_CASING)))
                .where('K', parts.frame(parts.alloy(Alloy.HastelloyN)))
                .where('L', blocks(parts.casing(Casing.AMPROSIUM_PIPE_CASING)))
                .where('M', heatingCoils())
                .where('N', abilities(MUFFLER))
                .where('O', blocks(GTBlocks.CASING_INVAR_HEATPROOF.get()))
                .where('P', blocks(GCYMBlocks.ELECTROLYTIC_CELL.get()))
                .where('Q', blocks(GTBlocks.CASING_EXTREME_ENGINE_INTAKE.get()))
                .where('S', blocks(ChemicalEquipment.Casing.OIL_GAS_TRANSPORTATION_PIPE_CASING.entry.get()))
                .where('T', parts.frame(GTMaterials.TungstenSteel))
                .where('U', blocks(GTBlocks.HERMETIC_CASING_ZPM.get()));
    }

    static PlantLayout polymerizationReactor(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("polymerization_reactor"))
                .where('~', controller(definition))
                .where('A', parts.frame(GTMaterials.StainlessSteel))
                .where('B', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                .where('C', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(machines(parts.hatch(Hatch.MACHINE_ACCESS_LINK)).setMaxGlobalLimited(1, 0))
                        .or(abilities(PARALLEL_HATCH).setMaxGlobalLimited(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('D', blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                .where('E', heatingCoils());
    }
}
