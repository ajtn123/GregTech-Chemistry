// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine.structure;

import cc.aoii.chemistry.recipe.ChemicalProcess;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MultiblockMachineBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import java.util.function.BiFunction;
import java.util.function.Function;

/** The process owns its controller ID, ordered operating modes, structure, ports and upgrade limits. */
public enum IndustrialPlant {
    FUEL_CELL_GENERATOR("fuel_cell_generator",
            ElectrochemicalStructures::fuelCellGenerator,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.FUEL_CELL_ENERGY_ABSORPTION),
                    types.apply(ChemicalProcess.FUEL_CELL_ENERGY_RELEASE) }),
    LARGE_ARC_GENERATOR("large_arc_generator",
            ElectrochemicalStructures::largeArcGenerator,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.ARC_GENERATOR) }),
    EVAPORATION_PLANT("evaporation_plant",
            RefineryStructures::evaporationPlant,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.EVAPORATION) }),
    RARE_EARTH_CENTRIFUGAL("rare_earth_centrifugal",
            SeparationStructures::rareEarthCentrifugal,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.RARE_EARTH_CENTRIFUGAL) }),
    ADVANCED_RARE_EARTH_CENTRIFUGAL("comprehensive_tombarthite_processing_facility",
            SeparationStructures::advancedRareEarthCentrifugal,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.RARE_EARTH_CENTRIFUGAL) }),
    CHEMICAL_PLANT("chemical_plant",
            ReactorStructures::chemicalPlant,
            types -> new GTRecipeTypeEntry[] { GTRecipeTypes.LARGE_CHEMICAL_RECIPES }),
    CHEMICAL_COMPLEX("chemical_complex",
            ReactorStructures::chemicalComplex,
            types -> new GTRecipeTypeEntry[] { GTRecipeTypes.LARGE_CHEMICAL_RECIPES,
                    types.apply(ChemicalProcess.POLYMERIZATION_REACTOR) }),
    LARGE_CRACKER("large_cracker",
            RefineryStructures::largeCracker,
            types -> new GTRecipeTypeEntry[] { GTRecipeTypes.CRACKING_RECIPES }),
    PETROCHEMICAL_PLANT("petrochemical_plant",
            RefineryStructures::petrochemicalPlant,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.PETROCHEMICAL_PLANT) }),
    INDUSTRIAL_FLOTATION_CELL("industrial_flotation_cell",
            SeparationStructures::industrialFlotationCell,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.FLOTATING_BENEFICIATION) }),
    VACUUM_DRYING_FURNACE("vacuum_drying_furnace",
            SeparationStructures::vacuumDryingFurnace,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.VACUUM_DRYING),
                    types.apply(ChemicalProcess.DEHYDRATOR) }),
    DIGESTION_TANK("digestion_tank",
            SeparationStructures::digestionTank,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.DIGESTION_TREATMENT) }),
    WOOD_DISTILLATION("wood_distillation",
            RefineryStructures::woodDistillation,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.WOOD_DISTILLATION) }),
    DESULFURIZER("desulfurizer",
            RefineryStructures::desulfurizer,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.DESULFURIZER) }),
    LIQUEFACTION_FURNACE("liquefaction_furnace",
            RefineryStructures::liquefactionFurnace,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.LIQUEFACTION_FURNACE) }),
    REACTION_FURNACE("reaction_furnace",
            ReactorStructures::reactionFurnace,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.REACTION_FURNACE) }),
    FUEL_REFINING_COMPLEX("fuel_refining_complex",
            RefineryStructures::fuelRefiningComplex,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.FUEL_REFINING) }),
    MAGNETIC_ENERGY_REACTION_FURNACE("magnetic_energy_reaction_furnace",
            ReactorStructures::magneticEnergyReactionFurnace,
            types -> new GTRecipeTypeEntry[] { GTRecipeTypes.ARC_FURNACE_RECIPES }),
    MEGA_BATH_TANK("mega_bath_tank",
            SeparationStructures::megaBathTank,
            types -> new GTRecipeTypeEntry[] { GTRecipeTypes.CHEMICAL_BATH_RECIPES,
                    GTRecipeTypes.ORE_WASHER_RECIPES }),
    MEGA_VACUUM_DRYING_FURNACE("mega_vacuum_drying_furnace",
            SeparationStructures::megaVacuumDryingFurnace,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.VACUUM_DRYING) }),
    MOLECULAR_OSCILLATION_DEHYDRATOR("molecular_oscillation_dehydrator",
            SeparationStructures::molecularOscillationDehydrator,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.DEHYDRATOR) }),
    WATER_PURIFICATION_PLANT("water_purification_plant",
            WaterTreatmentStructures::waterPurificationPlant,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.WATER_PURIFICATION_PLANT) }),
    CLARIFIER_PURIFICATION_UNIT("clarifier_purification_unit",
            WaterTreatmentStructures::clarifierPurificationUnit,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.WATER_PURIFICATION_PLANT) }),
    OZONATION_PURIFICATION_UNIT("ozonation_purification_unit",
            WaterTreatmentStructures::ozonationPurificationUnit,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.WATER_PURIFICATION_PLANT) }),
    FLOCCULATION_PURIFICATION_UNIT("flocculation_purification_unit",
            WaterTreatmentStructures::flocculationPurificationUnit,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.WATER_PURIFICATION_PLANT) }),
    PH_NEUTRALIZATION_PURIFICATION_UNIT("ph_neutralization_purification_unit",
            WaterTreatmentStructures::phNeutralizationPurificationUnit,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.WATER_PURIFICATION_PLANT) }),
    EXTREME_TEMPERATURE_FLUCTUATION_PURIFICATION_UNIT("extreme_temperature_fluctuation_purification_unit",
            WaterTreatmentStructures::extremeTemperatureFluctuationPurificationUnit,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.WATER_PURIFICATION_PLANT) }),
    HIGH_ENERGY_LASER_PURIFICATION_UNIT("high_energy_laser_purification_unit",
            WaterTreatmentStructures::highEnergyLaserPurificationUnit,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.WATER_PURIFICATION_PLANT) }),
    RESIDUAL_DECONTAMINANT_DEGASSER_PURIFICATION_UNIT("residual_decontaminant_degasser_purification_unit",
            WaterTreatmentStructures::residualDecontaminantDegasserPurificationUnit,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.WATER_PURIFICATION_PLANT) }),
    ABSOLUTE_BARYONIC_PERFECTION_PURIFICATION_UNIT("absolute_baryonic_perfection_purification_unit",
            WaterTreatmentStructures::absoluteBaryonicPerfectionPurificationUnit,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.WATER_PURIFICATION_PLANT) }),
    PRIMITIVE_DISTILLATION_TOWER("primitive_distillation_tower",
            RefineryStructures::primitiveDistillationTower,
            types -> new GTRecipeTypeEntry[] { GTRecipeTypes.DISTILLATION_RECIPES }),
    STEAM_CRACKER("steam_cracker",
            RefineryStructures::steamCracker,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.STEAM_CRACKING) }),
    HIGH_TEMPERATURE_REACTION_HUB("high_temperature_reaction_hub",
            ReactorStructures::highTemperatureReactionHub,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.LIQUEFACTION_FURNACE),
                    types.apply(ChemicalProcess.REACTION_FURNACE) }),
    CRACKER_HUB("cracker_hub",
            RefineryStructures::crackerHub,
            types -> new GTRecipeTypeEntry[] { GTRecipeTypes.CRACKING_RECIPES,
                    GTRecipeTypes.PYROLYSE_RECIPES }),
    CHEMICAL_VAPOR_DEPOSITION("chemical_vapor_deposition",
            ElectrochemicalStructures::chemicalVaporDeposition,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.CHEMICAL_VAPOR_DEPOSITION) }),
    PHYSICAL_VAPOR_DEPOSITION("physical_vapor_deposition",
            ElectrochemicalStructures::physicalVaporDeposition,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.PHYSICAL_VAPOR_DEPOSITION) }),
    BIOCHEMICAL_REACTION("biochemical_reaction",
            ElectrochemicalStructures::biochemicalReaction,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.BIOCHEMICAL_REACTION) }),
    BIOCHEMICAL_EXTRACTION("biochemical_extraction",
            ElectrochemicalStructures::biochemicalExtraction,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.BIOCHEMICAL_EXTRACTION) }),
    HEAT_EXCHANGER("heat_exchanger",
            RefineryStructures::heatExchanger,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.HEAT_EXCHANGER) }),
    DISSOLVING_TANK("dissolving_tank",
            SeparationStructures::dissolvingTank,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.DISSOLUTION_TREATMENT) }),
    COMPOUND_DISTILLATION_FRACTIONATOR("compound_distillation_fractionator",
            RefineryStructures::compoundDistillationFractionator,
            types -> new GTRecipeTypeEntry[] { GTRecipeTypes.DISTILLATION_RECIPES,
                    types.apply(ChemicalProcess.EVAPORATION) }),
    CRYSTALLIZATION_CHAMBER("crystallization_chamber",
            SeparationStructures::crystallizationChamber,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.CRYSTALLIZATION) }),
    LARGE_CRYSTALLIZATION_CHAMBER("large_crystallization_chamber",
            SeparationStructures::largeCrystallizationChamber,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.CRYSTALLIZATION) }),
    POLYMERIZATION_REACTOR("polymerization_reactor",
            ReactorStructures::polymerizationReactor,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.POLYMERIZATION_REACTOR) }),
    GAS_COMPRESSOR("gas_compressor",
            RefineryStructures::gasCompressor,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.GAS_COMPRESSOR) }),
    INTEGRATED_VAPOR_DEPOSITION_SYSTEM("integrated_vapor_deposition_system",
            ElectrochemicalStructures::integratedVaporDepositionSystem,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.CHEMICAL_VAPOR_DEPOSITION),
                    types.apply(ChemicalProcess.PHYSICAL_VAPOR_DEPOSITION) }),
    GIANT_FLOTATION_TANK("giant_flotation_tank",
            SeparationStructures::giantFlotationTank,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.FLOTATING_BENEFICIATION) }),
    DISSOLUTION_CORE("dissolution_core",
            SeparationStructures::dissolutionCore,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.DISSOLUTION_TREATMENT),
                    types.apply(ChemicalProcess.DIGESTION_TREATMENT) }),
    ELECTROPLATING_BATH("electroplating_bath",
            ElectrochemicalStructures::electroplatingBath,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.ELECTROPLATING) }),
    GIANT_ELECTROCHEMICAL_WORKSTATION("giant_electrochemical_workstation",
            ElectrochemicalStructures::giantElectrochemicalWorkstation,
            types -> new GTRecipeTypeEntry[] { types.apply(ChemicalProcess.ELECTROPLATING),
                    GTRecipeTypes.ELECTROLYZER_RECIPES });

    public interface Platform extends PlantParts {
        GTRecipeTypeEntry type(ChemicalProcess process);
        IBlockPattern assemble(PlantLayout layout, MultiblockMachineDefinition definition);
    }

    private final String id;
    private final BiFunction<MultiblockMachineDefinition, PlantParts, PlantLayout> layout;
    private final Function<Function<ChemicalProcess, GTRecipeTypeEntry>, GTRecipeTypeEntry[]> modes;

    IndustrialPlant(String id, BiFunction<MultiblockMachineDefinition, PlantParts, PlantLayout> layout,
                    Function<Function<ChemicalProcess, GTRecipeTypeEntry>, GTRecipeTypeEntry[]> modes) {
        this.id = id;
        this.layout = layout;
        this.modes = modes;
    }

    public String id() {
        return id;
    }

    public <T extends MultiblockControllerMachine> MultiblockMachineBuilder<T> create(
            GTRegistrate owner, MachineInstanceFactory<T> controller, Platform platform) {
        var builder = owner.multiblock(id, controller);
        builder.recipeTypes(modes.apply(platform::type));
        builder.pattern(definition -> platform.assemble(layout.apply(definition, platform), definition));
        return builder;
    }
}
