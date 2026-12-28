// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import cc.aoii.chemistry.fluid.ChemicalPhases;
import com.gregtechceu.gtceu.api.fluids.FluidState;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.ChemicalFlags.*;
import static cc.aoii.chemistry.material.ChemicalMaterials.OWNER;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class Electrolytes {
    private Electrolytes() {}
    static void register() {}

    public static final MaterialRegistryEntry IronChromiumRedoxFlowBatteryElectrolyte = OWNER.material("iron_chromium", b -> b
            .fluid(ChemicalPhases.ENERGY_STORAGE, FluidState.LIQUID)
            .fluid(ChemicalPhases.ENERGY_RELEASE, FluidState.LIQUID)
            .color(0xB7410E)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry VanadiumRedoxFlowBatteryElectrolyte = OWNER.material("all_vanadium", b -> b
            .fluid(ChemicalPhases.ENERGY_STORAGE, FluidState.LIQUID)
            .fluid(ChemicalPhases.ENERGY_RELEASE, FluidState.LIQUID)
            .color(0xFF4D00)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry ZincIodideFlowBatteryElectrolyte = OWNER.material("zinc_iodide", b -> b
            .fluid(ChemicalPhases.ENERGY_STORAGE, FluidState.LIQUID)
            .fluid(ChemicalPhases.ENERGY_RELEASE, FluidState.LIQUID)
            .color(0xFFFF00)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry OrganicMoleculeRedoxFlowBatteryElectrolyte = OWNER.material("organic_molecule", b -> b
            .fluid(ChemicalPhases.ENERGY_STORAGE, FluidState.LIQUID)
            .fluid(ChemicalPhases.ENERGY_RELEASE, FluidState.LIQUID)
            .color(0x00FF00)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry SuperconductingIonRedoxFlowBatteryElectrolyte = OWNER.material("superconducting_ion", b -> b
            .fluid(ChemicalPhases.ENERGY_STORAGE, FluidState.LIQUID)
            .fluid(ChemicalPhases.ENERGY_RELEASE, FluidState.LIQUID)
            .color(0x0000FF)
            .iconSet(FLUID));
}
