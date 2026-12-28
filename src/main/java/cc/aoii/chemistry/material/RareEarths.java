// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.ChemicalFlags.*;
import static cc.aoii.chemistry.material.ChemicalMaterials.OWNER;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class RareEarths {
    private RareEarths() {}
    static void register() {}

    public static final MaterialRegistryEntry LaNdOxidesSolution = OWNER.material("la_nd_oxides_solution", b -> b
            .fluid()
            .color(0x9ce3db)
            .iconSet(DULL)
            .formula("(La2O3)(Pr2O3)(Nd2O3)(Ce2O3)"));

    public static final MaterialRegistryEntry SmGdOxidesSolution = OWNER.material("sm_gd_oxides_solution", b -> b
            .fluid()
            .color(0xffff99)
            .iconSet(DULL)
            .formula("(Sc2O3)(Eu2O3)(Gd2O3)(Sm2O3)"));

    public static final MaterialRegistryEntry TbHoOxidesSolution = OWNER.material("tb_ho_oxides_solution", b -> b
            .fluid()
            .color(0x99ff99)
            .iconSet(DULL)
            .formula("(Y2O3)(Tb2O3)(Dy2O3)(Ho2O3)"));

    public static final MaterialRegistryEntry ErLuOxidesSolution = OWNER.material("er_lu_oxides_solution", b -> b
            .fluid()
            .color(0xffb3ff)
            .iconSet(DULL)
            .formula("(Er2O3)(Tm2O3)(Yb2O3)(Lu2O3)"));

    public static final MaterialRegistryEntry LanthanumOxide = OWNER.material("lanthanum_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Lanthanum, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PraseodymiumOxide = OWNER.material("praseodymium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Praseodymium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry NeodymiumOxide = OWNER.material("neodymium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Neodymium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry CeriumOxide = OWNER.material("cerium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Cerium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry EuropiumOxide = OWNER.material("europium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Europium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry GadoliniumOxide = OWNER.material("gadolinium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Gadolinium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SamariumOxide = OWNER.material("samarium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Samarium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TerbiumOxide = OWNER.material("terbium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Terbium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry DysprosiumOxide = OWNER.material("dysprosium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Dysprosium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HolmiumOxide = OWNER.material("holmium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Holmium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ErbiumOxide = OWNER.material("erbium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Erbium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ThuliumOxide = OWNER.material("thulium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Thulium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry YtterbiumOxide = OWNER.material("ytterbium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Ytterbium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LutetiumOxide = OWNER.material("lutetium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Lutetium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ScandiumOxide = OWNER.material("scandium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Scandium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry YttriumOxide = OWNER.material("yttrium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Yttrium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION, HAS_NANOSCALE_FORM));

    public static final MaterialRegistryEntry RareEarthChlorides = OWNER.material("rare_earth_chlorides", b -> b
            .fluid()
            .components(Concrete, 1, Chlorine, 1)
            .color(0xbdb76b).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SamariumRefinedPowder = OWNER.material("samarium_refined", b -> b
            .dust()
            .color(0x8a6d7d)
            .iconSet(BRIGHT)
            .formula("??Sm??", false));

    public static final MaterialRegistryEntry SamariumRrareEearthTurbidLiquid = OWNER.material("samarium_rare_earth_turbid_liquid", b -> b
            .fluid()
            .color(0xcfc883)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry MonaziteRareEarthTurbidLiquid = OWNER.material("monazite_rare_earth_turbid_liquid", b -> b
            .fluid()
            .color(0x81624c)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry ThoritePowder = OWNER.material("thorite", b -> b
            .dust()
            .components(Thorium, 1, Silicon, 1, Oxygen, 4)
            .color(0x7d7d7d)
            .iconSet(SAND));

    public static final MaterialRegistryEntry DilutedMonaziteSlurry = OWNER.material("diluted_monazite_slurry", b -> b
            .fluid()
            .color(0xbdbdbd)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry RedZirconPowder = OWNER.material("red_zircon", b -> b
            .dust()
            .components(Zirconium, 1, Silicon, 1, Oxygen, 4)
            .color(0xff4500)
            .iconSet(SAND)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AcidicMonazitePowder = OWNER.material("acidic_monazite", b -> b
            .dust()
            .color(0x9acd32)
            .iconSet(SAND));

    public static final MaterialRegistryEntry ThoriumPhosphateRefinedPowder = OWNER.material("thorium_phosphate_refined", b -> b
            .dust()
            .color(0x545454)
            .iconSet(SAND)
            .formula("??ThP??", false));

    public static final MaterialRegistryEntry UraniumFilterResiduePowder = OWNER.material("uranium_filter_residue", b -> b
            .dust()
            .color(0x545454)
            .iconSet(SAND));

    public static final MaterialRegistryEntry ConcentratedMonaziteRareEarthHydroxidePowder = OWNER.material("concentrated_monazite_rare_earth_hydroxide", b -> b
            .dust()
            .color(0xc0c0c0)
            .iconSet(SAND));

    public static final MaterialRegistryEntry CeriumRichMixturePowder = OWNER.material("cerium_rich_mixture", b -> b
            .dust()
            .color(0x808080)
            .iconSet(SAND)
            .formula("??Ce??", false));

    public static final MaterialRegistryEntry CeriumChloridePowder = OWNER.material("cerium_chloride", b -> b
            .dust()
            .components(Cerium, 1, Chlorine, 3)
            .color(0x808080)
            .iconSet(SAND)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry OxalicAcid = OWNER.material("oxalic_acid", b -> b
            .liquid()
            .components(Carbon, 2, Hydrogen, 2, Oxygen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xa0ffa0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry VanadiumPentoxidePowder = OWNER.material("vanadium_pentoxide", b -> b
            .dust()
            .components(Vanadium, 2, Oxygen, 5)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x8b0000)
            .iconSet(SAND));

    public static final MaterialRegistryEntry CeriumOxalatePowder = OWNER.material("cerium_oxalate", b -> b
            .dust()
            .components(Cerium, 1, Carbon, 2, Hydrogen, 2, Oxygen, 4)
            .color(0x969696)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(SAND));

    public static final MaterialRegistryEntry ConcentratedCeriumChlorideSolution = OWNER.material("concentrated_cerium_chloride_solution", b -> b
            .fluid()
            .components(Cerium, 1, Chlorine, 3)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x00ffff)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry NitricLeachateFromMonazite = OWNER.material("nitric_leachate_from_monazite", b -> b
            .fluid()
            .color(0xadd8e6)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry MonaziteRareEarthPrecipitatePowder = OWNER.material("monazite_rare_earth_precipitate", b -> b
            .dust()
            .color(0x808080)
            .iconSet(SAND));

    public static final MaterialRegistryEntry SaturatedMonaziteRareEarthPowder = OWNER.material("saturated_monazite_rare_earth", b -> b
            .dust()
            .color(0xffffff)
            .iconSet(SAND));

    public static final MaterialRegistryEntry SamariumPrecipitatePowder = OWNER.material("samarium_precipitate", b -> b
            .dust()
            .components(Samarium, 2, Gadolinium, 1)
            .color(0x969696)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(SAND));

    public static final MaterialRegistryEntry ConcentratedRareEarthChlorideSolution = OWNER.material("concentrated_rare_earth_chloride_solution", b -> b
            .fluid()
            .color(0x00bfff)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry EnrichedRareEarthChlorideSolution = OWNER.material("enriched_rare_earth_chloride_solution", b -> b
            .fluid()
            .color(0x87cefa)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry DilutedRareEarthChlorideSolution = OWNER.material("diluted_rare_earth_chloride_solution", b -> b
            .fluid()
            .color(0xadd8e6)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry SamariumRareEarthSlurry = OWNER.material("samarium_rare_earth_slurry", b -> b
            .fluid()
            .color(0x808080)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry NeodymiumRareEarthConcentratePowder = OWNER.material("neodymium_rare_earth_concentrate", b -> b
            .dust()
            .color(0x969696)
            .iconSet(SAND));

    public static final MaterialRegistryEntry SamariumRareEarthDilutedSolution = OWNER.material("samarium_rare_earth_diluted_solution", b -> b
            .fluid()
            .components(Samarium, 1, Chlorine, 1, Water, 2)
            .color(0xa9a9a9)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry SamariumOxalateWithImpurities = OWNER.material("samarium_oxalate_with_impurities", b -> b
            .dust()
            .components(Samarium, 1, Carbon, 2, Oxygen, 6)
            .color(0x808080)
            .iconSet(SAND));

    public static final MaterialRegistryEntry SamariumChlorideWithImpurities = OWNER.material("samarium_chloride_with_impurities", b -> b
            .dust()
            .fluid()
            .components(Samarium, 1, Chlorine, 3)
            .color(0xb0b0b0)
            .iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SamariumChlorideSodiumChlorideMixturePowder = OWNER.material("samarium_chloride_sodium_chloride_mixture", b -> b
            .dust()
            .components(Samarium, 1, Chlorine, 3, Sodium, 1, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xc0c0c0)
            .iconSet(SAND));

    public static final MaterialRegistryEntry PhosphorusFreeSamariumConcentratePowder = OWNER.material("phosphorus_free_samarium_concentrate", b -> b
            .dust()
            .components(Samarium, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xd3d3d3)
            .iconSet(SAND));

    public static final MaterialRegistryEntry SamariumChlorideConcentrateSolution = OWNER.material("samarium_chloride_concentrate_solution", b -> b
            .fluid()
            .components(Samarium, 1, Chlorine, 3, Water, 5)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xb0c4de)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry LanthanumChloride = OWNER.material("lanthanum_chloride", b -> b
            .dust()
            .components(Lanthanum, 1, Chlorine, 3)
            .color(0xffffff)
            .iconSet(SAND));

    public static final MaterialRegistryEntry LanthanumChlorideWithImpurities = OWNER.material("lanthanum_chloride_with_impurities", b -> b
            .dust()
            .color(0xe0e0e0)
            .iconSet(SAND));

    public static final MaterialRegistryEntry FluoroCarbonLanthanideCeriumSolution = OWNER.material("fluoro_carbon_lanthanide_cerium_solution", b -> b
            .fluid()
            .color(0x3888d2)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry SteamCrackedFluoroCarbonLanthanideSlurry = OWNER.material("steam_cracked_fluoro_carbon_lanthanide_slurry", b -> b
            .fluid()
            .color(0x7f7fff)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry ModulatedFluoroCarbonLanthanideSlurry = OWNER.material("modulated_fluoro_carbon_lanthanide_slurry", b -> b
            .fluid()
            .color(0x5a5aff)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry DilutedFluoroCarbonLanthanideSlurry = OWNER.material("diluted_fluoro_carbon_lanthanide_slurry", b -> b
            .fluid()
            .color(0x9696ff)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry FluoroCarbonLanthanideCeriumOxidePowder = OWNER.material("fluoro_carbon_lanthanide_cerium_oxide", b -> b
            .dust()
            .color(0x7f7f7f)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry FluoroCarbonLanthanideCeriumRareEarthSuspension = OWNER.material("fluoro_carbon_lanthanide_cerium_rare_earth_suspension", b -> b
            .fluid()
            .color(0xbebebe)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry SamariumRareEarthConcentratePowder = OWNER.material("samarium_rare_earth_concentrate", b -> b
            .dust()
            .color(0x808080)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry FluorinatedSamariumConcentratePowder = OWNER.material("fluorinated_samarium_concentrate", b -> b
            .dust()
            .color(0x969696)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry SamariumTerbiumMixturePowder = OWNER.material("samarium_terbium_mixture", b -> b
            .dust()
            .color(0x969696)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry NitridedSamariumTerbiumMixturePowder = OWNER.material("nitrided_samarium_terbium_mixture", b -> b
            .dust()
            .color(0x7f7f7f)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry TerbiumNitratePowder = OWNER.material("terbium_nitrate", b -> b
            .dust()
            .color(0x0080ff)
            .components(Terbium, 1, Nitrogen, 1, Oxygen, 3)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry PromethiumOxide = OWNER.material("promethium_oxide", b -> b
            .dust()
            .color(0xcfcfcf)
            .flags(GENERATE_SMALL_DUST)
            .components(Promethium, 2, Oxygen, 3)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LanthanumExtractionNanoResin = OWNER.material("lanthanum_extraction_nano_resin", b -> b
            .fluid()
            .color(0x808080)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry CeriumExtractionNanoResin = OWNER.material("cerium_extraction_nano_resin", b -> b
            .fluid()
            .color(0x969696)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry PraseodymiumExtractionNanoResin = OWNER.material("praseodymium_extraction_nano_resin", b -> b
            .fluid()
            .color(0xA0A0A0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry NeodymiumExtractionNanoResin = OWNER.material("neodymium_extraction_nano_resin", b -> b
            .fluid()
            .color(0xB0B0B0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry PromethiumExtractionNanoResin = OWNER.material("promethium_extraction_nano_resin", b -> b
            .fluid()
            .color(0xC0C0C0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry SamariumExtractionNanoResin = OWNER.material("samarium_extraction_nano_resin", b -> b
            .fluid()
            .color(0xD0D0D0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry EuropiumExtractionNanoResin = OWNER.material("europium_extraction_nano_resin", b -> b
            .fluid()
            .color(0xE0E0E0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry GadoliniumExtractionNanoResin = OWNER.material("gadolinium_extraction_nano_resin", b -> b
            .fluid()
            .color(0xF0F0F0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry TerbiumExtractionNanoResin = OWNER.material("terbium_extraction_nano_resin", b -> b
            .fluid()
            .color(0x0080FF)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry DysprosiumExtractionNanoResin = OWNER.material("dysprosium_extraction_nano_resin", b -> b
            .fluid()
            .color(0x00FFFF)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry HolmiumExtractionNanoResin = OWNER.material("holmium_extraction_nano_resin", b -> b
            .fluid()
            .color(0x00FF00)
            .iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ErbiumExtractionNanoResin = OWNER.material("erbium_extraction_nano_resin", b -> b
            .fluid()
            .color(0xFF00FF)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry ThuliumExtractionNanoResin = OWNER.material("thulium_extraction_nano_resin", b -> b
            .fluid()
            .color(0xFF0000)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry YtterbiumExtractionNanoResin = OWNER.material("ytterbium_extraction_nano_resin", b -> b
            .fluid()
            .color(0xFFFF00)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry LutetiumExtractionNanoResin = OWNER.material("lutetium_extraction_nano_resin", b -> b
            .fluid()
            .color(0x800080)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry ScandiumExtractionNanoResin = OWNER.material("scandium_extraction_nano_resin", b -> b
            .fluid()
            .color(0x808000)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry YttriumExtractionNanoResin = OWNER.material("yttrium_extraction_nano_resin", b -> b
            .fluid()
            .color(0x008000)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry LanthanumExtractedNanoResin = OWNER.material("lanthanum_extracted_nano_resin", b -> b
            .fluid()
            .color(0x808080)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry CeriumExtractedNanoResin = OWNER.material("cerium_extracted_nano_resin", b -> b
            .fluid()
            .color(0x969696)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry PraseodymiumExtractedNanoResin = OWNER.material("praseodymium_extracted_nano_resin", b -> b
            .fluid()
            .color(0xA0A0A0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry NeodymiumExtractedNanoResin = OWNER.material("neodymium_extracted_nano_resin", b -> b
            .fluid()
            .color(0xB0B0B0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry PromethiumExtractedNanoResin = OWNER.material("promethium_extracted_nano_resin", b -> b
            .fluid()
            .color(0xC0C0C0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry SamariumExtractedNanoResin = OWNER.material("samarium_extracted_nano_resin", b -> b
            .fluid()
            .color(0xD0D0D0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry EuropiumExtractedNanoResin = OWNER.material("europium_extracted_nano_resin", b -> b
            .fluid()
            .color(0xE0E0E0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry GadoliniumExtractedNanoResin = OWNER.material("gadolinium_extracted_nano_resin", b -> b
            .fluid()
            .color(0xF0F0F0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry TerbiumExtractedNanoResin = OWNER.material("terbium_extracted_nano_resin", b -> b
            .fluid()
            .color(0x0080FF)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry DysprosiumExtractedNanoResin = OWNER.material("dysprosium_extracted_nano_resin", b -> b
            .fluid()
            .color(0x00FFFF)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry HolmiumExtractedNanoResin = OWNER.material("holmium_extracted_nano_resin", b -> b
            .fluid()
            .color(0x00FF00)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry ErbiumExtractedNanoResin = OWNER.material("erbium_extracted_nano_resin", b -> b
            .fluid()
            .color(0xFF00FF)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry ThuliumExtractedNanoResin = OWNER.material("thulium_extracted_nano_resin", b -> b
            .fluid()
            .color(0xFF0000)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry YtterbiumExtractedNanoResin = OWNER.material("ytterbium_extracted_nano_resin", b -> b
            .fluid()
            .color(0xFFFF00)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry LutetiumExtractedNanoResin = OWNER.material("lutetium_extracted_nano_resin", b -> b
            .fluid()
            .color(0x800080)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry ScandiumExtractedNanoResin = OWNER.material("scandium_extracted_nano_resin", b -> b
            .fluid()
            .color(0x808000)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry YttriumExtractedNanoResin = OWNER.material("yttrium_extracted_nano_resin", b -> b
            .fluid()
            .color(0x008000)
            .iconSet(LIMPID));
}
