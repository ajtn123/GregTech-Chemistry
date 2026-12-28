// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import com.gregtechceu.gtceu.api.fluids.FluidBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.ChemicalFlags.*;
import static cc.aoii.chemistry.material.ChemicalMaterials.OWNER;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class IndustrialGases {
    private IndustrialGases() {}
    static void register() {}

    public static final MaterialRegistryEntry Acetylene = OWNER.material("acetylene", b -> b
            .fluid()
            .components(Carbon, 2, Hydrogen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x7f8552)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SupercriticalCarbonDioxide = OWNER.material("supercritical_carbon_dioxide", b -> b
            .fluid()
            .color(0x9ac8f3)
            .components(Carbon, 1, Oxygen, 2)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry RhodiumSulfateGas = OWNER.material("rhodium_sulfate_gas", b -> b
            .gas()
            .color(0xbd8743).iconSet(ROUGH));

    public static final MaterialRegistryEntry SupercriticalSteam = OWNER.material("supercritical_steam", b -> b
            .gas(new FluidBuilder().temperature(1000))
            .color(0xc4c4c4)
            .components(Water, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HeliumIIIHydride = OWNER.material("helium_iii_hydride", b -> b
            .fluid()
            .color(0x9f9f02).iconSet(LIMPID)
            .formula("He_3H"));

    public static final MaterialRegistryEntry TritiumHydride = OWNER.material("tritium_hydride", b -> b
            .fluid()
            .components(Hydrogen, 1, Tritium, 1)
            .color(0xba0202).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Ozone = OWNER.material("ozone", b -> b
            .fluid()
            .components(Oxygen, 3)
            .color(0x0176c4).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Trichlorosilane = OWNER.material("trichlorosilane", b -> b
            .fluid()
            .color(0xb7b7b7)
            .components(Hydrogen, 1, Silicon, 1, Chlorine, 3)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Tetrachlorosilane = OWNER.material("tetrachlorosilane", b -> b
            .fluid()
            .color(0x9e9e9e)
            .components(Silicon, 1, Chlorine, 4)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Silane = OWNER.material("silane", b -> b
            .gas()
            .color(0xb5b5b5)
            .components(Hydrogen, 4, Silicon, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PureTrichlorosilane = OWNER.material("pure_trichlorosilane", b -> b
            .fluid()
            .color(0xb7b7b7)
            .components(Hydrogen, 1, Silicon, 1, Chlorine, 3)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PureSilane = OWNER.material("pure_silane", b -> b
            .gas()
            .color(0xb5b5b5)
            .components(Silicon, 1, Hydrogen, 4)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TetrafluorosilaneSolution = OWNER.material("tetrafluorosilane_solution", b -> b
            .fluid()
            .color(0xf6f7fb)
            .components(Silicon, 1, Fluorine, 4)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION)
            .formula("SiF4·(HF)n"));

    public static final MaterialRegistryEntry Tetrafluorosilane = OWNER.material("tetrafluorosilane", b -> b
            .gas()
            .color(0xf6f7fb)
            .components(Silicon, 1, Fluorine, 4)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION)
            .formula("SiF4"));

    public static final MaterialRegistryEntry CarbonTetrafluoride = OWNER.material("carbon_tetrafluoride", b -> b
            .gas()
            .color(0xffffff)
            .components(Carbon, 1, Fluorine, 4)
            .iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LiquidHydrogen = OWNER.material("liquid_hydrogen", b -> b
            .liquid(new FluidBuilder().temperature(20))
            .color(0x4fc4a2)
            .components(Hydrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry HighPressureHydrogen = OWNER.material("high_pressure_hydrogen", b -> b
            .gas()
            .color(0x00009D)
            .iconSet(DULL)
            .components(Hydrogen, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HighPressureOxygen = OWNER.material("high_pressure_oxygen", b -> b
            .gas()
            .color(0x3FA2D4)
            .iconSet(DULL)
            .components(Oxygen, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LiquidNitrogen = OWNER.material("liquid_nitrogen", b -> b
            .liquid(new FluidBuilder().temperature(77))
            .color(0x057A99)
            .iconSet(FLUID)
            .components(Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HighPressureNitrogen = OWNER.material("high_pressure_nitrogen", b -> b
            .gas()
            .color(0x139099)
            .iconSet(DULL)
            .components(Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HighPressureSteam = OWNER.material("high_pressure_steam", b -> b
            .gas()
            .color(0xEEF2E9)
            .iconSet(DULL)
            .components(Hydrogen, 2, Oxygen, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HighPressureHelium = OWNER.material("high_pressure_helium", b -> b
            .gas()
            .color(0xFEF3D2)
            .iconSet(DULL)
            .components(Helium, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HighPressureNeon = OWNER.material("high_pressure_neon", b -> b
            .gas()
            .color(0xFF6E40)
            .iconSet(DULL)
            .components(Neon, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HighPressureArgon = OWNER.material("high_pressure_argon", b -> b
            .gas()
            .color(0xB3D9BD)
            .iconSet(DULL)
            .components(Argon, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HighPressureKrypton = OWNER.material("high_pressure_krypton", b -> b
            .gas()
            .color(0x3ACA32)
            .iconSet(DULL)
            .components(Krypton, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LiquidAmmonia = OWNER.material("liquid_ammonia", b -> b
            .liquid(new FluidBuilder().temperature(240))
            .color(0x4fc4a2)
            .components(Ammonia, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));
}
