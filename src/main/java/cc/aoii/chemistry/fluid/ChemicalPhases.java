// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.fluid;

import cc.aoii.chemistry.Chemistry;
import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconType;
import com.gregtechceu.gtceu.api.fluids.FluidState;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.IndustrialGases.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

/** Secondary phases keep their material identity, even in a tank or an AE2 cell. */
public final class ChemicalPhases {
    public static final FluidStorageKey ENERGY_STORAGE = phase("energy_storage", FluidState.LIQUID);
    public static final FluidStorageKey ENERGY_RELEASE = phase("energy_release", FluidState.LIQUID);
    public static final FluidStorageKey HIGH_PRESSURE_GAS = phase("high_pressure_gas", FluidState.GAS);

    private ChemicalPhases() {}

    /** A shared phase is a second route to the same fluid, never a second fluid registration. */
    public static void attach(PostMaterialEvent event) {
        attach(Hydrogen, HIGH_PRESSURE_GAS, HighPressureHydrogen);
        attach(Oxygen, HIGH_PRESSURE_GAS, HighPressureOxygen);
        attach(Nitrogen, HIGH_PRESSURE_GAS, HighPressureNitrogen);
        attach(Steam, HIGH_PRESSURE_GAS, HighPressureSteam);
        attach(Helium, HIGH_PRESSURE_GAS, HighPressureHelium);
        attach(Neon, HIGH_PRESSURE_GAS, HighPressureNeon);
        attach(Argon, HIGH_PRESSURE_GAS, HighPressureArgon);
        attach(Krypton, HIGH_PRESSURE_GAS, HighPressureKrypton);
        attach(Hydrogen, FluidStorageKeys.LIQUID, LiquidHydrogen);
        attach(Nitrogen, FluidStorageKeys.LIQUID, LiquidNitrogen);
    }

    private static void attach(MaterialRegistryEntry material, FluidStorageKey phase, MaterialRegistryEntry source) {
        var property = material.getPropertyOrThrow(PropertyKey.FLUID);
        if (property.getQueuedBuilder(phase) == null && property.getStorage().getEntry(phase) == null) {
            property.store(phase, source::getFluid, null);
        }
    }

    private static FluidStorageKey phase(String name, FluidState state) {
        return new FluidStorageKey(Chemistry.id(name),
                state == FluidState.GAS ? MaterialIconType.gas : MaterialIconType.liquid,
                material -> material.getName() + "_" + name,
                material -> Chemistry.ID + ".fluid." + name, state, 0);
    }
}
