// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.ChemicalFlags.*;
import static cc.aoii.chemistry.material.ChemicalMaterials.OWNER;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class WaterTreatment {
    private WaterTreatment() {}
    static void register() {}

    public static final MaterialRegistryEntry FilteredSater = OWNER.material("filtered_water", b -> b
            .fluid()
            .components(Hydrogen, 2, Oxygen, 1)
            .color(0x0058cd)
            .iconSet(FLUID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry OzoneWater = OWNER.material("ozone_water", b -> b
            .fluid()
            .components(Hydrogen, 2, Oxygen, 1)
            .color(0x0058cd)
            .iconSet(FLUID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry FlocculentWater = OWNER.material("flocculent_water", b -> b
            .fluid()
            .components(Hydrogen, 2, Oxygen, 1)
            .color(0x0058cd)
            .iconSet(FLUID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PHNeutralWater = OWNER.material("ph_neutral_water", b -> b
            .fluid()
            .components(Hydrogen, 2, Oxygen, 1)
            .color(0x0058cd)
            .iconSet(FLUID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ExtremeTemperatureWater = OWNER.material("extreme_temperature_water", b -> b
            .fluid()
            .components(Hydrogen, 2, Oxygen, 1)
            .color(0x0058cd)
            .iconSet(FLUID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ElectricEquilibriumWater = OWNER.material("electric_equilibrium_water", b -> b
            .fluid()
            .components(Hydrogen, 2, Oxygen, 1)
            .color(0x0058cd)
            .iconSet(FLUID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry DegassedWater = OWNER.material("degassed_water", b -> b
            .fluid()
            .components(Hydrogen, 2, Oxygen, 1)
            .color(0x0058cd)
            .iconSet(FLUID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry BaryonicPerfectionWater = OWNER.material("baryonic_perfection_water", b -> b
            .fluid()
            .components(Hydrogen, 2, Oxygen, 1)
            .color(0x0058cd)
            .iconSet(FLUID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PolyAluminiumChloride = OWNER.material("poly_aluminium_chloride", b -> b
            .fluid()
            .color(0xf3ffe5)
            .iconSet(DULL));

    public static final MaterialRegistryEntry FlocculationWasteSolution = OWNER.material("flocculation_waste_solution", b -> b
            .fluid()
            .color(0xc7cac1)
            .iconSet(DULL));
}
