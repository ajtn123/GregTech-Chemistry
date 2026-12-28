// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.ChemicalFlags.*;
import static cc.aoii.chemistry.material.ChemicalMaterials.OWNER;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class Refining {
    private Refining() {}
    static void register() {}

    public static final MaterialRegistryEntry Cetane = OWNER.material("cetane", b -> b
            .polymer()
            .fluid()
            .color(0xfff68f)
            .components(Carbon, 16, Hydrogen, 34)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Isochloropropane = OWNER.material("isochloropropane", b -> b
            .fluid()
            .color(0xcdd681)
            .components(Carbon, 3, Hydrogen, 7, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dinitrodipropanyloxybenzene = OWNER.material("dinitrodipropanyloxybenzene", b -> b
            .fluid()
            .color(0x6a784d)
            .components(Carbon, 12, Hydrogen, 16, Nitrogen, 2, Oxygen, 6)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RadoxGas = OWNER.material("radox_gas", b -> b
            .gas()
            .components(Carbon, 14, Osmium, 11, Silver, 3, Concrete, 1, Water, 1)
            .color(0xab57ab)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry CrackedRadox = OWNER.material("crackedradox", b -> b
            .fluid()
            .components(Carbon, 14, Osmium, 11, Silver, 3, Concrete, 1, Water, 1)
            .color(0xab57ab)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SuperLightRadox = OWNER.material("superlightradox", b -> b
            .fluid()
            .components(Carbon, 14, Osmium, 11, Silver, 2, Concrete, 1, Water, 1)
            .color(0x6c006c)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LightRadox = OWNER.material("lightradox", b -> b
            .fluid()
            .components(Carbon, 14, Osmium, 11, Silver, 1, Concrete, 1, Water, 1)
            .color(0x6c006c)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SuperHeavyRadox = OWNER.material("superheavyradox", b -> b
            .fluid()
            .components(Carbon, 14, Osmium, 11, Concrete, 1, Water, 1)
            .color(0x6c006c)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HeavyRadox = OWNER.material("heavyradox", b -> b
            .fluid()
            .components(Carbon, 14, Osmium, 11, Concrete, 1, Water, 1)
            .color(0x6c006c)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry RawRadox = OWNER.material("rawradox", b -> b
            .fluid()
            .color(0x391539)
            .iconSet(BRIGHT)
            .formula("?", false));

    public static final MaterialRegistryEntry Kerosene = OWNER.material("kerosene", b -> b
            .fluid()
            .components(Carbon, 12, Hydrogen, 24)
            .color(0xce57ce)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Rp1 = OWNER.material("rp_1", b -> b
            .fluid()
            .color(0xff523e)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RocketFuelRp1 = OWNER.material("rocket_fuel_rp_1", b -> b
            .fluid()
            .color(0xff321b)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Hydrazine = OWNER.material("hydrazine", b -> b
            .fluid()
            .color(0xffffff)
            .components(Nitrogen, 2, Hydrogen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry DenseHydrazineFuelMixture = OWNER.material("dense_hydrazine_fuel_mixture", b -> b
            .fluid()
            .color(0x4a223b)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Monomethylhydrazine = OWNER.material("monomethylhydrazine", b -> b
            .fluid()
            .color(0xffffff)
            .components(Carbon, 1, Hydrogen, 6, Nitrogen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RocketFuelCn3h7o3 = OWNER.material("rocket_fuel_cn3h7o3", b -> b
            .fluid()
            .color(0xa636ac)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RocketFuelH8n4c2o4 = OWNER.material("rocket_fuel_h8n4c2o4", b -> b
            .fluid()
            .color(0x4aa11b)
            .iconSet(DULL));

    public static final MaterialRegistryEntry ExplosiveHydrazine = OWNER.material("explosivehydrazine", b -> b
            .fluid()
            .color(0x3b0c5c)
            .iconSet(DULL));

    public static final MaterialRegistryEntry HmxExplosive = OWNER.material("hmxexplosive", b -> b
            .dust()
            .flags(GENERATE_TINY_DUST)
            .color(0xf3ffdb)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry Turpentine = OWNER.material("turpentine", b -> b
            .fluid()
            .components(Carbon, 10, Hydrogen, 16)
            .color(0x9acd32)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry SteamCrackedTurpentine = OWNER.material("steam_cracked_turpentine", b -> b
            .fluid()
            .color(0x8b6914)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry LeachedTurpentine = OWNER.material("leached_turpentine", b -> b
            .fluid()
            .components(Carbon, 10, Hydrogen, 16, Concrete, 1)
            .color(0xcd9b1d)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry HexafluorideEnrichedNaquadahSolution = OWNER.material("hexafluoride_enriched_naquadah_solution", b -> b
            .fluid()
            .color(0x868d7f)
            .components(NaquadahEnriched, 1, Fluorine, 6)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry XenonHexafluoroEnrichedNaquadate = OWNER.material("xenon_hexafluoro_enriched_naquadate", b -> b
            .fluid()
            .color(0x255a55)
            .components(Xenon, 1, NaquadahEnriched, 1, Fluorine, 6)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HexafluorideNaquadriaSolution = OWNER.material("hexafluoride_naquadria_solution", b -> b
            .fluid()
            .color(0x25c213)
            .components(Naquadria, 1, Fluorine, 6)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LowPurityNaquadahEmulsion = OWNER.material("low_purity_naquadah_emulsion", b -> b
            .fluid()
            .color(0x363635)
            .iconSet(DULL));

    public static final MaterialRegistryEntry LowPurityNaquadahSolution = OWNER.material("low_purity_naquadah_solution", b -> b
            .fluid()
            .color(0x374939)
            .iconSet(DULL));

    public static final MaterialRegistryEntry ShaleOil = OWNER.material("shale_oil", b -> b
            .fluid()
            .color(0x3E3C3A)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry RetortedShaleOil = OWNER.material("retorted_shale_oil", b -> b
            .fluid()
            .color(0x4a4b45)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry HeavyOilWithSand = OWNER.material("heavy_oil_with_sand", b -> b
            .fluid()
            .color(0x4E4C4A)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry LightOilWithSand = OWNER.material("light_oil_with_sand", b -> b
            .fluid()
            .color(0x8E8C8A)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry HeavyOilSuspension = OWNER.material("heavy_oil_suspension", b -> b
            .fluid()
            .color(0x4E4C4A)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry LightOilSuspension = OWNER.material("light_oil_suspension", b -> b
            .fluid()
            .color(0x8E8C8A)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry ShaleGas = OWNER.material("shale_gas", b -> b
            .gas()
            .color(0xaDaBa7)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry TightOilCrudeOil = OWNER.material("tight_oil_crude_oil", b -> b
            .fluid()
            .color(0x3E3C3A)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry ProcessedTightOilCrudeOil = OWNER.material("processed_tight_oil_crude_oil", b -> b
            .fluid()
            .color(0x4a4b45)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry AromaticHydrocarbonMixture = OWNER.material("aromatic_hydrocarbon_mixture", b -> b
            .fluid()
            .color(0x5f4c3d)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry LowPressureAromaticHydrocarbonMixture = OWNER.material("low_pressure_aromatic_hydrocarbon_mixture", b -> b
            .fluid()
            .color(0x9f7c6a)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry LightGas = OWNER.material("light_gas", b -> b
            .gas()
            .color(0xeeeecc)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry LowPressureLightGas = OWNER.material("low_pressure_light_gas", b -> b
            .gas()
            .color(0xcccc99)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry ResidualOilMixture = OWNER.material("residual_oil_mixture", b -> b
            .fluid()
            .color(0x10130f)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry SulfurContainingAsphaltResidualOil = OWNER.material("sulfur_containing_asphalt_residual_oil", b -> b
            .fluid()
            .color(0x1a1c18)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry AsphaltResidualOil = OWNER.material("asphalt_residual_oil", b -> b
            .fluid()
            .color(0x1f211d)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry CrackedAsphaltResidualOil = OWNER.material("cracked_asphalt_residual_oil", b -> b
            .fluid()
            .color(0x2a2c28)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PlatinumMetal = OWNER.material("platinum_metal",
            b -> b.dust().iconSet(LIGNITE).color(0xfff4ba).secondaryColor(0x8d8d71)
            .components(Platinum, 1).flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PalladiumMetal = OWNER.material("palladium_metal",
            b -> b.dust().iconSet(LIGNITE).color(0xbd92b5).secondaryColor(0x535b14)
            .components(Palladium, 1).flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry NaquadahOxideMixture = OWNER.material("naquadah_oxide_mixture",
            b -> b.dust().iconSet(LIGNITE).color(0x000a1b));
}
