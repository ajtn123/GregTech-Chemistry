// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine.structure;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import net.minecraft.world.level.block.Block;

/** Pack components are resolved only while GT is building a machine pattern. */
public interface PlantParts {
    enum Casing {
        ADVANCED_ASSEMBLY_LINE_UNIT,
        ALUMINIUM_BRONZE_CASING,
        AMPROSIUM_ACTIVE_CASING,
        AMPROSIUM_GEARBOX,
        AMPROSIUM_PIPE_CASING,
        ANTIFREEZE_HEATPROOF_MACHINE_CASING,
        BIOLOGICAL_MECHANICAL_CASING,
        BORON_CARBIDE_CERAMIC_RADIATION_RESISTANT_MECHANICAL_CUBE,
        COBALT_OXIDE_CERAMIC_STRONG_THERMALLY_CONDUCTIVE_MECHANICAL_BLOCK,
        CONTAINMENT_FIELD_GENERATOR,
        COOLANT_PIPE_CASING,
        DEGENERATE_RHENIUM_CONSTRAINED_CASING,
        DIMENSION_INJECTION_CASING,
        ELECTRIC_POWER_TRANSMISSION_CASING,
        ELECTRON_PERMEABLE_AMPROSIUM_COATED_GLASS,
        ENERGY_CONTROL_CASING_MK2,
        HASTELLOY_N_75_CASING,
        HASTELLOY_N_75_GEARBOX,
        HASTELLOY_N_75_PIPE,
        HERMETIC_CASING_UEV,
        HIGH_STRENGTH_CONCRETE,
        HIGH_STRENGTH_SUPPORT_MECHANICAL_CASING,
        HIGH_STRENGTH_SUPPORT_SPINDLE,
        HOLLOW_CASING,
        HYPER_CORE,
        HYPER_MECHANICAL_CASING,
        IMPROVED_SUPERCONDUCTOR_COIL,
        INCONEL_625_PIPE,
        INDUSTRIAL_FRAMELESS_GLASS,
        INSULATION_TILE_MECHANICAL_BLOCK,
        IRIDIUM_CASING,
        IRIDIUM_PIPE_CASING,
        LAFIUM_MECHANICAL_CASING,
        LASER_CASING,
        LOAD_BEARING_STRUCTURAL_STEEL_MECHANICAL_BLOCK,
        LOW_TEMPERATURE_FUEL_PIPE_CASING,
        MACHINING_CONTROL_CASING_MK2,
        MACHINING_CONTROL_CASING_MK3,
        MAGNESIUM_OXIDE_CERAMIC_HIGH_TEMPERATURE_INSULATION_MECHANICAL_BLOCK,
        MAGTECH_CASING,
        MOLECULAR_CASING,
        NAQUADAH_ALLOY_CASING,
        NEUTRONIUM_STABLE_CASING,
        NON_PHOTONIC_MATTER_EXCLUSION_GLASS,
        OMNI_PURPOSE_INFINITY_FUSED_GLASS,
        OXIDATION_RESISTANT_HASTELLOY_N_MECHANICAL_CASING,
        PIKYONIUM_MACHINE_CASING,
        PRESSURE_CONTAINMENT_CASING,
        PRESSURE_RESISTANT_HOUSING_MECHANICAL_BLOCK,
        PROCESS_MACHINE_CASING,
        QUANTUM_GLASS,
        QUARK_EXCLUSION_CASING,
        RED_STEEL_CASING,
        RESTRAINT_DEVICE,
        SENSOR_PROTECTIVE_COVER_CASING,
        SMELTING_CONTROL_CASING,
        SPACE_ELEVATOR_MECHANICAL_CASING,
        SPEEDING_PIPE,
        SPS_CASING,
        STABLE_BASE_CASING,
        STAINLESS_STEEL_CORROSION_RESISTANT_CASING,
        STRENGTHEN_THE_BASE_BLOCK,
        STRONTIUM_CARBONATE_CERAMIC_RAY_ABSORBING_MECHANICAL_CUBE,
        SUPERCRITICAL_TURBINE_CASING,
        THREE_PROOF_COMPUTER_CASING,
        TITANIUM_ALLOY_FRAME_INTERNAL,
        TITANIUM_NITRIDE_CERAMIC_IMPACT_RESISTANT_MECHANICAL_BLOCK,
        TRANSCENDENTALLY_AMPLIFIED_MAGNETIC_CONFINEMENT_CASING,
        TUNGSTEN_ALLOY_IMPACT_RESISTANT_MECHANICAL_BLOCK
    }

    enum Alloy {
        Amprosium,
        BabbittAlloy,
        HastelloyN,
        Inconel242,
        Laurenium,
        StainlessSteelGC4,
        StainlessSteelJbk75,
        UltraLightweightCompositeSteel
    }

    enum Hatch {
        CATALYSIS_DATA_HOLDER,
        DEGASSING_CONTROL_HATCH,
        DIGESTION_LID,
        LEACHING_MANIFOLD,
        DRYING_TRAYS,
        VIBRATION_UNIT,
        VACUUM_INTERFACE,
        ENERGY_DATA_HOLDER,
        HEAT_HATCH,
        HEAT_SENSOR,
        LENS_HOUSING,
        LENS_INDICATOR_HATCH,
        MACHINE_ACCESS_LINK,
        PH_SENSOR
    }

    enum Ability {
        ACCELERATE_HATCH,
        HEAT_CONDUCTION,
        OVERCLOCK_HATCH,
        RADIATION_HATCH,
        STEAM_EXPORT_FLUIDS,
        STEAM_IMPORT_FLUIDS,
        THREAD_HATCH
    }

    Block casing(Casing casing);
    MachineDefinition hatch(Hatch hatch);
    MaterialRegistryEntry alloy(Alloy material);
    PartAbility ability(Ability ability);
    MultiPredicate frame(MaterialRegistryEntry material);
    MultiPredicate track(MultiPredicate predicate);
    MultiPredicate glass();
    MultiPredicate light();
    MultiPredicate absBlocks();
    MultiPredicate integralFramework();
    MultiPredicate autoIOAbilities(MultiblockMachineDefinition definition);
    MultiPredicate autoLaserAbilities(MultiblockMachineDefinition definition);
    MultiPredicate autoAccelerateAbilities(MultiblockMachineDefinition definition);
    MultiPredicate autoThreadLaserAbilities(MultiblockMachineDefinition definition);
    MultiPredicate autoGCYMAbilities(MultiblockMachineDefinition definition);
}
