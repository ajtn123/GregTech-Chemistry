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

public final class Atmospheres {
    private Atmospheres() {}
    static void register() {}

    public static final MaterialRegistryEntry BarnardaAir = OWNER.material("barnarda_air", b -> b
            .gas()
            .color(0x563a24)
            .iconSet(DULL));

    public static final MaterialRegistryEntry JupiterAir = OWNER.material("jupiter_air", b -> b
            .gas().liquid(new FluidBuilder().temperature(155).translation("gtceu.fluid.liquid_generic"))
            .color(0x9e7e5a)
            .iconSet(DULL)
            .components(Methane, 34, Ammonia, 16, Hydrogen, 50, Helium, 1, Water, 1, CarbonDioxide, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry GlacioAir = OWNER.material("glacial_air", b -> b
            .gas().liquid(new FluidBuilder().temperature(12).translation("gtceu.fluid.liquid_generic"))
            .color(0x7fdff4)
            .iconSet(DULL)
            .components(Nitrogen, 70, Oxygen, 20, CarbonDioxide, 5, Argon, 4, Ice, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry NobleGasMix = OWNER.material("noble_gas_mix", b -> b
            .fluid()
            .color(0xed8dea)
            .components(Helium, 1, Neon, 1, Argon, 1, Krypton, 1, Xenon, 1, Radon, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry EasyToEscapeMixedGas = OWNER.material("easy_to_escape_mixed_gas", b -> b
            .gas()
            .color(0xefecda)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureHelium = OWNER.material("pure_helium", b -> b
            .gas()
            .color(0xeeeecc)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry MixedNeon = OWNER.material("mixed_neon", b -> b
            .gas()
            .color(0xa35ce3)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureNeon = OWNER.material("pure_neon", b -> b
            .gas()
            .color(0xcf9df3)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry MixedArgon = OWNER.material("mixed_argon", b -> b
            .gas()
            .color(0x5ced38)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureArgon = OWNER.material("pure_argon", b -> b
            .gas()
            .color(0x9df3a3)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry MixedKrypton = OWNER.material("mixed_krypton", b -> b
            .gas()
            .color(0x5c9de3)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureKrypton = OWNER.material("pure_krypton", b -> b
            .gas()
            .color(0x9dcff3)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry MixedXenon = OWNER.material("mixed_xenon", b -> b
            .gas()
            .color(0x6c38e3)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureXenon = OWNER.material("pure_xenon", b -> b
            .gas()
            .color(0xad9cf3)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry HighRadiationGas = OWNER.material("high_radiation_gas", b -> b
            .gas()
            .color(0xaf88e3)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureRadon = OWNER.material("pure_radon", b -> b
            .gas()
            .color(0xd1b9f3)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry BleachingGas = OWNER.material("bleaching_gas", b -> b
            .gas()
            .color(0x88e3eb)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureChlorine = OWNER.material("pure_chlorine", b -> b
            .gas()
            .color(0x9cf3fb)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry FlashExplosionGas = OWNER.material("flash_explosion_gas", b -> b
            .gas()
            .color(0x1111e8)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureHydrogen = OWNER.material("pure_hydrogen", b -> b
            .gas()
            .color(0x3333ff)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry MixedFluorine = OWNER.material("mixed_fluorine", b -> b
            .gas()
            .color(0x88e3eb)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureFluorine = OWNER.material("pure_fluorine", b -> b
            .gas()
            .color(0x9cf3fb)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry HeavyFlashExplosionGas = OWNER.material("heavy_flash_explosion_gas", b -> b
            .gas()
            .color(0x1111e8)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureDeuterium = OWNER.material("pure_deuterium", b -> b
            .gas()
            .color(0x3333ff)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry HydrogenDeuterium = OWNER.material("hydrogen_deuterium", b -> b
            .gas()
            .color(0x3333ff)
            .iconSet(DULL)
            .formula("HD"));

    public static final MaterialRegistryEntry EasyToEscapeMixedIsotopeGas = OWNER.material("easy_to_escape_mixed_isotope_gas", b -> b
            .gas()
            .color(0xaf88e3)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureHelium3 = OWNER.material("pure_helium3", b -> b
            .gas()
            .color(0xeeeecc)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));
}
