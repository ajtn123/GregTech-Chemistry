// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine.structure;

import cc.aoii.chemistry.machine.ChemicalEquipment;
import cc.aoii.chemistry.machine.structure.PlantParts.Casing;
import cc.aoii.chemistry.machine.structure.PlantParts.Hatch;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.machine.structure.PlantLayout.*;
import static com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.*;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;

final class WaterTreatmentStructures {
    private WaterTreatmentStructures() {}

    static PlantLayout waterPurificationPlant(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("water_purification_plant"))
                .where('~', controller(definition))
                .where('B', parts.frame(GTMaterials.Tungsten))
                .where('C', blocks(ChemicalEquipment.Casing.STERILE_WATER_PLANT_CASING.entry.get()))
                .where('a', blocks(ChemicalEquipment.Casing.STERILE_WATER_PLANT_CASING.entry.get())
                        .or(abilities(INPUT_LASER).setMaxGlobalLimited(1))
                        .or(abilities(INPUT_ENERGY).setMaxGlobalLimited(2)))
                .where('F', blocks(ChemicalEquipment.Glass.CHEMICAL_GRADE_GLASS.entry.get()))
                .where('G', air())
                .where('A', blocks(parts.casing(Casing.HIGH_STRENGTH_CONCRETE)))
                .where('E', blocks(ChemicalEquipment.Casing.REINFORCED_STERILE_WATER_PLANT_CASING.entry.get()));
    }

    static PlantLayout clarifierPurificationUnit(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("clarifier_purification_unit"))
                .where('A', blocks(ChemicalEquipment.Casing.REINFORCED_STERILE_WATER_PLANT_CASING.entry.get()))
                .where('B', blocks(ChemicalEquipment.Casing.REINFORCED_STERILE_WATER_PLANT_CASING.entry.get())
                        .or(abilities(IMPORT_FLUIDS).setMaxGlobalLimited(3))
                        .or(abilities(EXPORT_FLUIDS).setMaxGlobalLimited(2))
                        .or(abilities(EXPORT_ITEMS).setMaxGlobalLimited(1))
                        .or(abilities(MAINTENANCE).setExactLimit(1)))
                .where('C', controller(definition))
                .where('D', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('E', air())
                .where('r', parts.track(air()))
                .where('F', blocks(ChemicalEquipment.Casing.STERILE_WATER_PLANT_CASING.entry.get()))
                .where('G', parts.frame(GTMaterials.StainlessSteel))
                .where('H', blocks(GTBlocks.FILTER_CASING.get()));
    }

    static PlantLayout ozonationPurificationUnit(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("ozonation_purification_unit"))
                .where('~', controller(definition))
                .where('E', blocks(ChemicalEquipment.Casing.HIGH_PRESSURE_RESISTANT_CASING.entry.get()))
                .where('A', blocks(ChemicalEquipment.Casing.OZONE_CASING.entry.get())
                        .or(abilities(IMPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(EXPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1)))
                .where('C', parts.frame(GTMaterials.HSSE))
                .where('D', blocks(ChemicalEquipment.Glass.CHEMICAL_GRADE_GLASS.entry.get()))
                .where('F', blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()));
    }

    static PlantLayout flocculationPurificationUnit(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("flocculation_purification_unit"))
                .where('~', controller(definition))
                .where('A', blocks(ChemicalEquipment.Casing.FLOCCULATION_CASING.entry.get())
                        .or(abilities(IMPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(EXPORT_FLUIDS).setMaxGlobalLimited(3).setPreviewCount(1)))
                .where('H', blocks(ChemicalEquipment.Casing.REINFORCED_STERILE_WATER_PLANT_CASING.entry.get()))
                .where('F', blocks(ChemicalEquipment.Glass.CHEMICAL_GRADE_GLASS.entry.get()))
                .where('D', air())
                .where('E', blocks(GTBlocks.FILTER_CASING.get()))
                .where('G', frames(GTMaterials.StainlessSteel))
                .where('C', blocks(ChemicalEquipment.Casing.FLOCCULATION_CASING.entry.get()))
                .where('#', air());
    }

    static PlantLayout phNeutralizationPurificationUnit(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("ph_neutralization_purification_unit"))
                .where('~', controller(definition))
                .where('A', frames(GTMaterials.Naquadah))
                .where('F', abilities(IMPORT_ITEMS))
                .where('G', abilities(IMPORT_FLUIDS))
                .where('B', blocks(ChemicalEquipment.Casing.INERT_NEUTRALIZATION_WATER_PLANT_CASING.entry.get()))
                .where('C', blocks(ChemicalEquipment.Glass.CHEMICAL_GRADE_GLASS.entry.get()))
                .where('D', blocks(ChemicalEquipment.Casing.STABILIZED_NAQUADAH_WATER_PLANT_CASING.entry.get())
                        .or(machines(parts.hatch(Hatch.PH_SENSOR)).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(IMPORT_FLUIDS).setMaxGlobalLimited(1))
                        .or(abilities(EXPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1)));
    }

    static PlantLayout extremeTemperatureFluctuationPurificationUnit(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("extreme_temperature_fluctuation_purification_unit"))
                .where('~', controller(definition))
                .where('H', blocks(parts.casing(Casing.SPEEDING_PIPE)))
                .where('I', machines(parts.hatch(Hatch.HEAT_SENSOR)))
                .where('J', blocks(ChemicalEquipment.Casing.PLASMA_HEATER_CASING.entry.get()).or(machines(parts.hatch(Hatch.HEAT_SENSOR))))
                .where('B', blocks(ChemicalEquipment.Casing.PLASMA_HEATER_CASING.entry.get()).or(abilities(IMPORT_FLUIDS).setPreviewCount(2)))
                .where('E', blocks(ChemicalEquipment.Casing.PLASMA_HEATER_CASING.entry.get()).or(abilities(EXPORT_FLUIDS).setPreviewCount(2)))
                .where('F', blocks(parts.casing(Casing.IMPROVED_SUPERCONDUCTOR_COIL)))
                .where('G', blocks(ChemicalEquipment.Glass.CHEMICAL_GRADE_GLASS.entry.get()))
                .where('D', blocks(ChemicalEquipment.Casing.PLASMA_HEATER_CASING.entry.get()))
                .where('A', blocks(ChemicalEquipment.Casing.REINFORCED_STERILE_WATER_PLANT_CASING.entry.get()))
                .where('C', frames(GTMaterials.Naquadria));
    }

    static PlantLayout highEnergyLaserPurificationUnit(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("high_energy_laser_purification_unit"))
                .where('~', controller(definition))
                .where('E', blocks(ChemicalEquipment.Casing.HIGH_ENERGY_ULTRAVIOLET_EMITTER_CASING.entry.get()))
                .where('F', machines(parts.hatch(Hatch.LENS_HOUSING)))
                .where('D', blocks(parts.casing(Casing.ELECTRON_PERMEABLE_AMPROSIUM_COATED_GLASS)))
                .where('A', blocks(ChemicalEquipment.Casing.NAQUADAH_REINFORCED_PLANT_CASING.entry.get()))
                .where('B', blocks(ChemicalEquipment.Casing.NAQUADAH_REINFORCED_PLANT_CASING.entry.get())
                        .or(machines(parts.hatch(Hatch.LENS_INDICATOR_HATCH)).setExactLimit(1))
                        .or(abilities(IMPORT_FLUIDS).setMaxGlobalLimited(1).setPreviewCount(1))
                        .or(abilities(EXPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1)))
                .where('C', frames(GTMaterials.Neutronium));
    }

    static PlantLayout residualDecontaminantDegasserPurificationUnit(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("residual_decontaminant_degasser_purification_unit"))
                .where('~', controller(definition))
                .where('D', blocks(parts.casing(Casing.OMNI_PURPOSE_INFINITY_FUSED_GLASS)))
                .where('A', blocks(ChemicalEquipment.Casing.PLASMA_HEATER_CASING.entry.get()))
                .where('C', blocks(ChemicalEquipment.Casing.PLASMA_HEATER_CASING.entry.get())
                        .or(machines(parts.hatch(Hatch.DEGASSING_CONTROL_HATCH)).setExactLimit(1))
                        .or(abilities(IMPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(EXPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1)))
                .where('B', frames(GTMaterials.Naquadria));
    }

    static PlantLayout absoluteBaryonicPerfectionPurificationUnit(MultiblockMachineDefinition definition, PlantParts parts) {
        return new PlantLayout(template("absolute_baryonic_perfection_purification_unit"))
                .where('~', controller(definition))
                .where('C', frames(GTMaterials.NaquadahAlloy))
                .where('D', blocks(parts.casing(Casing.DIMENSION_INJECTION_CASING)))
                .where('E', blocks(parts.casing(Casing.NON_PHOTONIC_MATTER_EXCLUSION_GLASS)))
                .where('F', blocks(ChemicalEquipment.Casing.QUARK_PIPE.entry.get()))
                .where('A', blocks(parts.casing(Casing.QUARK_EXCLUSION_CASING)))
                .where('B', blocks(parts.casing(Casing.QUARK_EXCLUSION_CASING))
                        .or(abilities(IMPORT_ITEMS).setMaxGlobalLimited(1).setPreviewCount(1))
                        .or(abilities(EXPORT_ITEMS).setMaxGlobalLimited(1).setPreviewCount(1))
                        .or(abilities(IMPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(EXPORT_FLUIDS).setMaxGlobalLimited(3).setPreviewCount(1)));
    }
}
