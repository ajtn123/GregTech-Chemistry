// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.ChemicalFlags.*;
import static cc.aoii.chemistry.material.ChemicalMaterials.OWNER;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class Solutions {
    private Solutions() {}
    static void register() {}

    public static final MaterialRegistryEntry GermaniumTetrachlorideSolution = OWNER.material("germanium_tetrachloride_solution", b -> b
            .fluid()
            .gas()
            .color(0x66ffcc)
            .components(Germanium, 1, Chlorine, 4)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SodiumNitrateSolution = OWNER.material("sodium_nitrate_solution", b -> b
            .fluid()
            .components(InorganicCompounds.SodiumNitrate, 1, Water, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x2b387e)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RheniumSulfuricSolution = OWNER.material("rhenium_sulfuric_solution", b -> b
            .fluid()
            .color(0xc0c0ea)
            .components(Rhenium, 1, Sulfur, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TrisHydrochlorideSolution = OWNER.material("tris_hydrochloride_solution", b -> b
            .fluid()
            .color(0x239791)
            .components(OrganicCompounds.Tris, 1, HydrochloricAcid, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry DNAExtractionBuffer = OWNER.material("dna_extraction_buffer", b -> b
            .fluid()
            .color(0x808000)
            .components(Salt, 4, OrganicCompounds.Tris, 4, OrganicCompounds.EDTA, 1, OrganicCompounds.CTAB, 1, Water, 12)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry IridiumTrichlorideSolution = OWNER.material("iridium_trichloride_solution", b -> b
            .fluid()
            .color(0x776715)
            .components(Iridium, 1, Chlorine, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry AmmoniumNitrateSolution = OWNER.material("ammonium_nitrate_solution", b -> b
            .fluid()
            .color(0xe1ffff)
            .components(Nitrogen, 2, Hydrogen, 4, Oxygen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry NaquadahSolution = OWNER.material("naquadah_solution", b -> b
            .fluid()
            .color(0x00ff00)
            .iconSet(DULL));

    public static final MaterialRegistryEntry UraniumSulfateWasteSolution = OWNER.material("uranium_sulfate_waste_solution", b -> b
            .fluid()
            .color(0xb1b113)
            .iconSet(DULL));

    public static final MaterialRegistryEntry AstatideSolution = OWNER.material("astatide_solution", b -> b
            .liquid()
            .color(0x4ff417)
            .components(Astatine, 1, SulfuricAcid, 1)
            .iconSet(DULL));

    public static final MaterialRegistryEntry GlucoseIronSolution = OWNER.material("glucose_iron_solution", b -> b
            .fluid()
            .color(0xc9c9c9)
            .components(OrganicCompounds.Glucose, 1, Iron3Chloride, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ZirconiumHafniumChloride = OWNER.material("zirconium_hafnium_chloride", b -> b
            .fluid()
            .color(0x33ca33)
            .iconSet(DULL)
            .formula("ZrHfCl₄", false));

    public static final MaterialRegistryEntry ZirconiumHafniumOxychloride = OWNER.material("zirconiu_hafnium_oxychloride", b -> b
            .fluid()
            .color(0x33ca33)
            .iconSet(DULL)
            .formula("Cl₂HfOZr", false));

    public static final MaterialRegistryEntry BismuthNitrateSolution = OWNER.material("bismuth_nitrate_solution", b -> b
            .fluid()
            .components(Water, 1, Bismuth, 1, Nitrogen, 3, Oxygen, 9)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xa4a7a8)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PiranhaSolution = OWNER.material("piranha_solution", b -> b
            .fluid()
            .color(0xac2fff)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry RhodiumSaltSolution = OWNER.material("rhodium_salt_solution", b -> b
            .fluid()
            .color(0x61200a).iconSet(SAND)
            .formula("Rh(NaCl)2Cl"));

    public static final MaterialRegistryEntry RhodiumFilterCakeSolution = OWNER.material("rhodium_filter_cake_solution", b -> b
            .fluid()
            .color(0x87350c).iconSet(ROUGH)
            .formula("?Rh?", false));

    public static final MaterialRegistryEntry AcidicIridium = OWNER.material("acidic_iridium", b -> b
            .gas()
            .color(0x634e3a).iconSet(ROUGH)
            .formula("???", false));

    public static final MaterialRegistryEntry SilverNitrateSolution = OWNER.material("silver_nitrate_solution", b -> b
            .fluid()
            .components(InorganicCompounds.SilverNitrate, 1, Water, 1)
            .color(0xfffce0).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry EmulsifiedDyeCarrierResin = OWNER.material("emulsified_dye_carrier_resin", b -> b
            .fluid()
            .color(0xa7a7a7).iconSet(DULL));

    public static final MaterialRegistryEntry NitratedTriniiteCompoundSolution = OWNER.material("nitrated_triniite_compound_solution", b -> b
            .fluid()
            .color(0x5e9699).iconSet(LIMPID));

    public static final MaterialRegistryEntry ResidualTriniiteSolution = OWNER.material("residual_triniite_solution", b -> b
            .fluid()
            .color(0x68b59).iconSet(LIMPID));

    public static final MaterialRegistryEntry ActiniumRadiumHydroxideSolution = OWNER.material("actinium_radium_hydroxide_solution", b -> b
            .fluid()
            .color(0xc3e0dc).iconSet(LIMPID));

    public static final MaterialRegistryEntry ActiniumRadiumNitrateSolution = OWNER.material("actinium_radium_nitrate_solution", b -> b
            .fluid()
            .color(0x89c0b3).iconSet(LIMPID));

    public static final MaterialRegistryEntry HeavilyFluorinatedTriniumSolution = OWNER.material("heavily_fluorinated_trinium_solution", b -> b
            .fluid()
            .color(0x169a33).iconSet(LIMPID));

    public static final MaterialRegistryEntry DirtyHexafluorosilicicAcid = OWNER.material("dirty_hexafluorosilicic_acid", b -> b
            .fluid()
            .color(0xda387d).iconSet(LIMPID)
            .formula("H2SiF6?"));

    public static final MaterialRegistryEntry DiluteHexafluorosilicicAcid = OWNER.material("dilute_hexafluorosilicic_acid", b -> b
            .fluid()
            .color(0x49df68).iconSet(LIMPID)
            .formula("(H2O)2(H2SiF6)"));

    public static final MaterialRegistryEntry AmmoniumBifluorideSolution = OWNER.material("ammonium_bifluoride_solution", b -> b
            .fluid()
            .color(0xCBC5B7).iconSet(LIMPID)
            .formula("(H2O)NH4FHF"));

    public static final MaterialRegistryEntry SodiumHydroxideSolution = OWNER.material("sodium_hydroxide_solution", b -> b
            .fluid()
            .color(0x000791).iconSet(LIMPID)
            .formula("(H2O)NaOH"));

    public static final MaterialRegistryEntry Cerium4Sulfate = OWNER.material("cerium_4_sulfate", b -> b
            .fluid()
            .color(0x0d7f7f).iconSet(LIMPID)
            .formula("Ce(SO4)2"));

    public static final MaterialRegistryEntry SilicaSol = OWNER.material("silica_sol", b -> b
            .fluid()
            .color(0x8d3c4f).iconSet(LIMPID)
            .formula("SiO2"));

    public static final MaterialRegistryEntry FerricReeChloride = OWNER.material("ferric_ree_chloride", b -> b
            .fluid()
            .color(0x68680d).iconSet(LIMPID)
            .formula("Fe?", false));

    public static final MaterialRegistryEntry TitanylSulfate = OWNER.material("titanyl_sulfate", b -> b
            .fluid()
            .color(0xf82296).iconSet(LIMPID)
            .formula("TiO(SO4)"));

    public static final MaterialRegistryEntry ChromicAcidWaste = OWNER.material("chromic_acid_waste", b -> b
            .fluid()
            .components(Chromium, 2, Hydrogen, 2, Oxygen, 7)
            .color(0xca4b4b).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry DivinylbenzeneMixture = OWNER.material("divinylbenzene_mixture", b -> b
            .liquid()
            .color(0xCe5ad9)
            .iconSet(DULL)
            .formula("C10H10"));

    public static final MaterialRegistryEntry ImpureSulfuricAcid = OWNER.material("impure_sulfuric_acid", b -> b
            .fluid()
            .color(0xcaaC3f)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureSulfuricAcid = OWNER.material("pure_sulfuric_acid", b -> b
            .fluid()
            .color(0xddbf99)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry ImpureNitricAcid = OWNER.material("impure_nitric_acid", b -> b
            .fluid()
            .color(0xeeee4c)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureNitricAcid = OWNER.material("pure_nitric_acid", b -> b
            .fluid()
            .color(0xefef9f)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry MixedHydrochloricAcid = OWNER.material("mixed_hydrochloric_acid", b -> b
            .fluid()
            .color(0x757586)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry PureHydrochloricAcid = OWNER.material("pure_hydrochloric_acid", b -> b
            .fluid()
            .color(0x9898b1)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry TetrachloroauricAcidSilverNitratePremixSolution = OWNER.material("tetrachloroauric_acid_silver_nitrate_premix_solution", b -> b
            .liquid()
            .color(0xf6f75b)
            // This composition covers 8,000 mB. Automatic electrolysis assumes a full unit in every bucket.
            .components(InorganicCompounds.ChloroauricAcid, 1, SilverNitrateSolution, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL)
            .formula("HAuCl4(AgNO3)4(aq)"));

    public static final MaterialRegistryEntry ClearAmmoniaSolution = OWNER.material("clear_ammonia_solution", b -> b
            .fluid()
            .color(0x48B7A5)
            .iconSet(DULL)
            .formula("NH₃(H₂O)", false));

    public static final MaterialRegistryEntry SodiumDiisobutylDithiophosphinateSolution =
            OWNER.material("sodium_diisobutyl_dithiophosphinate_solution",
            b -> b.liquid().color(0x598363).formula("(C4H9)2PS2Na(aq)"));
}
