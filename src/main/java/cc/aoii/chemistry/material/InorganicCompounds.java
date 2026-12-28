// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.ChemicalFlags.*;
import static cc.aoii.chemistry.material.ChemicalMaterials.OWNER;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class InorganicCompounds {
    private InorganicCompounds() {}
    static void register() {}

    public static final MaterialRegistryEntry BismuthTellurite = OWNER.material("bismuth_tellurite", b -> b
            .dust()
            .components(Bismuth, 2, Tellurium, 3)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x004222)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LeadZirconateTitanateCeramic = OWNER.material("lead_zirconate_titanate_ceramic", b -> b
            .dust()
            .components(Lead, 1, Zirconium, 1, Titanium, 1, Oxygen, 3)
            .color(0xffa500)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LeadNiobateMagnesiumNiobateCeramic = OWNER.material("lead_niobate_magnesium_niobate_ceramic", b -> b
            .dust()
            .components(Lead, 1, Niobium, 1, Magnesium, 1, Oxygen, 3)
            .color(0xff4500)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PhosphoricAcidMagnesiumPhosphateCement = OWNER.material("phosphoric_acid_magnesium_phosphate_cement", b -> b
            .fluid()
            .components(Phosphorus, 1, Magnesium, 1, Oxygen, 4)
            .color(0xffe135)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PhosphoricAcidChromiumPhosphateCement = OWNER.material("phosphoric_acid_chromium_phosphate_cement", b -> b
            .fluid()
            .components(Phosphorus, 1, Chromium, 1, Oxygen, 4)
            .color(0x8a9a5b)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SodiumMolybdate = OWNER.material("sodium_molybdate", b -> b
            .dust()
            .components(Sodium, 2, Molybdenum, 1, Oxygen, 4)
            .color(0xbcdef0)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LeadOxide = OWNER.material("lead_oxide", b -> b
            .dust()
            .components(Lead, 1, Oxygen, 1)
            .color(0xffd700)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry NiobiumOxide = OWNER.material("niobium_oxide", b -> b
            .dust()
            .components(Niobium, 2, Oxygen, 5)
            .color(0xc0c4c0)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SodiumOxide = OWNER.material("sodium_oxide", b -> b
            .dust()
            .color(0x036dee)
            .components(Sodium, 2, Oxygen, 1)
            .iconSet(DULL));

    public static final MaterialRegistryEntry GermaniumDioxide = OWNER.material("germanium_dioxide", b -> b
            .dust()
            .color(0xffffff)
            .components(Germanium, 1, Oxygen, 2)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry CalciumCarbide = OWNER.material("calcium_carbide", b -> b
            .dust()
            .components(Calcium, 1, Carbon, 2)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x47443e)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SodiumFluoride = OWNER.material("sodium_fluoride", b -> b
            .dust()
            .components(Sodium, 1, Fluorine, 1)
            .color(0x460011)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SodiumSeaborgate = OWNER.material("sodium_seaborgate", b -> b
            .dust()
            .components(Sodium, 2, Seaborgium, 1, Oxygen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x55bbd4)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BoronTrioxide = OWNER.material("boron_trioxide", b -> b
            .dust()
            .components(Boron, 2, Oxygen, 3)
            .color(0x8fa6b5)
            .iconSet(DULL));

    public static final MaterialRegistryEntry LithiumNiobateNanoparticles = OWNER.material("lithium_niobate_nanoparticles", b -> b
            .dust()
            .color(0xc1c12d)
            .components(Lithium, 2, Niobium, 1, Oxygen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SilicaGel = OWNER.material("silica_gel", b -> b
            .dust()
            .color(0x57c3e4)
            .iconSet(DULL));

    public static final MaterialRegistryEntry NitroniumTetrafluoroborate = OWNER.material("nitronium_tetrafluoroborate", b -> b
            .dust()
            .color(0x3c3f40)
            .components(Nitrogen, 1, Oxygen, 2, Boron, 1, Fluorine, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry NitrosoniumTetrafluoroborate = OWNER.material("nitrosonium_tetrafluoroborate", b -> b
            .dust()
            .color(0x485054)
            .components(Nitrogen, 1, Oxygen, 1, Boron, 1, Fluorine, 4)
            .iconSet(DULL));

    public static final MaterialRegistryEntry ChloroauricAcid = OWNER.material("chloroauric_acid", b -> b
            .liquid()
            .color(0xffd700)
            .components(Gold, 1, Hydrogen, 1, Chlorine, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry KelpSlurry = OWNER.material("kelp_slurry", b -> b
            .fluid()
            .color(0x336600)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BoricAcid = OWNER.material("boric_acide", b -> b
            .liquid()
            .components(Hydrogen, 3, Boron, 1, Oxygen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x8fbc8f)
            .iconSet(DULL));

    public static final MaterialRegistryEntry FluoroboricAcid = OWNER.material("fluoroboric_acide", b -> b
            .liquid()
            .components(Hydrogen, 1, Boron, 1, Fluorine, 4)
            .color(0x8fbc8f)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SodiumNitrate = OWNER.material("sodium_nitrate", b -> b
            .dust()
            .color(0x4e2a40).iconSet(SAND)
            .components(Sodium, 1, Nitrogen, 1, Oxygen, 3));

    public static final MaterialRegistryEntry SodiumCyanide = OWNER.material("sodium_cyanide", b -> b
            .fluid()
            .components(Sodium, 1, Carbon, 1, Nitrogen, 1)
            .color(0x4f6774)
            .iconSet(DULL));

    public static final MaterialRegistryEntry GoldCyanide = OWNER.material("gold_cyanide", b -> b
            .fluid()
            .components(Gold, 1, Carbon, 1, Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x736f50)
            .iconSet(DULL));

    public static final MaterialRegistryEntry AmmoniumPerrhenate = OWNER.material("ammonium_perrhenate", b -> b
            .fluid()
            .color(0x161637)
            .components(Nitrogen, 1, Hydrogen, 4, Rhenium, 1, Oxygen, 4)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SilverTetrafluoroborate = OWNER.material("silver_tetrafluoroborate", b -> b
            .fluid()
            .color(0x76750f)
            .components(Silver, 1, Boron, 1, Fluorine, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BoronFluoride = OWNER.material("boron_fluoride", b -> b
            .fluid()
            .components(Boron, 1, Fluorine, 3)
            .color(0xcecad0)
            .iconSet(DULL));

    public static final MaterialRegistryEntry HydroxylamineHydrochloride = OWNER.material("hydroxylamine_hydrochloride", b -> b
            .fluid()
            .color(0x433217)
            .components(Hydrogen, 4, Nitrogen, 1, Oxygen, 1, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RareEarthHydroxides = OWNER.material("rare_earth_hydroxides", b -> b
            .fluid()
            .color(0x808000)
            .components(Concrete, 1, Oxygen, 1, Hydrogen, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TitaniumTetrafluoride = OWNER.material("titanium_tetrafluoride", b -> b
            .fluid()
            .color(0xd68fed)
            .components(Titanium, 1, Fluorine, 4)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry FluorineCrackedAquadah = OWNER.material("fluorine_cracked_aquadah", b -> b
            .fluid()
            .color(0x424d4b)
            .iconSet(DULL));

    public static final MaterialRegistryEntry AluminiumChloride = OWNER.material("aluminium_chloride", b -> b
            .dust()
            .color(0xa4c4c6)
            .components(Aluminium, 1, Chlorine, 3)
            .iconSet(DULL));

    public static final MaterialRegistryEntry HydrobromicAcid = OWNER.material("hydrobromic_acid", b -> b
            .liquid()
            .components(Hydrogen, 1, Bromine, 1)
            .color(0xa2573f)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PotassiumBromide = OWNER.material("potassium_bromide", b -> b
            .dust()
            .components(Potassium, 1, Bromine, 1)
            .color(0xa34a76)
            .iconSet(GEM_HORIZONTAL));

    public static final MaterialRegistryEntry FranciumCaesiumCadmiumBromide = OWNER.material("francium_caesium_cadmium_bromide", b -> b
            .dust()
            .components(Francium, 1, Caesium, 1, Cadmium, 2, Bromine, 6)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xa34d1a)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry StrontiumEuropiumAluminate = OWNER.material("strontium_europium_aluminate", b -> b
            .dust()
            .components(Strontium, 1, Europium, 1, Aluminium, 2, Oxygen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xb62d78)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry DibismuthHydroborate = OWNER.material("dibismuthhydroborat", b -> b
            .dust()
            .components(Bismuth, 2, Hydrogen, 1, Boron, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x007d32)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry CaesiumIodide = OWNER.material("caesium_iodide", b -> b
            .dust()
            .components(Caesium, 1, Iodine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xeeeee2)
            .iconSet(DULL));

    public static final MaterialRegistryEntry ThalliumThuliumDopedCaesiumIodide = OWNER.material("thallium_thulium_doped_caesium_iodide", b -> b
            .dust()
            .color(0xe8b97f)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry Trichloroflerane = OWNER.material("trichloroflerane", b -> b
            .fluid()
            .color(0x42145d)
            .components(Flerovium, 1, Chlorine, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry LithiumThiinediselenide = OWNER.material("lithium_thiinediselenide", b -> b
            .dust()
            .color(0x72cb00)
            .components(Carbon, 4, Hydrogen, 4, Sulfur, 2, Lithium, 2, Selenium, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SodiumThiosulfate = OWNER.material("sodium_thiosulfate", b -> b
            .dust()
            .color(0x145a9d)
            .components(Sodium, 2, Sulfur, 2, Oxygen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry LithiumFluoride = OWNER.material("lithium_fluoride", b -> b
            .dust()
            .color(0x6d6d6d)
            .components(Lithium, 1, Fluorine, 1)
            .iconSet(DULL));

    public static final MaterialRegistryEntry HighPurityCalciumCarbonate = OWNER.material("high_purity_calcium_carbonate", b -> b
            .dust()
            .color(0xeeeee0)
            .components(Calcium, 1, Carbon, 1, Oxygen, 3)
            .iconSet(DULL));

    public static final MaterialRegistryEntry MixedAstatideSalts = OWNER.material("mixed_astatide_salts", b -> b
            .dust()
            .color(0x67e83c)
            .components(Holmium, 1, Thulium, 1, Copernicium, 1, Flerovium, 1, Astatine, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BoronFranciumCarbide = OWNER.material("boron_francium_carbide", b -> b
            .dust()
            .color(0x797979)
            .components(Francium, 4, Boron, 4, Carbon, 7)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Borocarbide = OWNER.material("borocarbide", b -> b
            .dust()
            .color(0x7e7e22)
            .components(InorganicCompounds.MixedAstatideSalts, 1, InorganicCompounds.BoronFranciumCarbide, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry FranciumCarbide = OWNER.material("francium_carbide", b -> b
            .dust()
            .color(0xa1a1a1)
            .components(Francium, 2, Carbon, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BoronCarbide = OWNER.material("boron_carbide", b -> b
            .dust()
            .color(0x1e1e1e)
            .components(Boron, 4, Carbon, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry CaliforniumTrichloride = OWNER.material("californium_trichloride", b -> b
            .dust()
            .color(0x286224)
            .components(Californium, 1, Chlorine, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SilverPerchlorate = OWNER.material("silver_perchlorate", b -> b
            .dust()
            .color(0xededed)
            .components(Silver, 1, Chlorine, 1, Oxygen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SilverChloride = OWNER.material("silver_chloride", b -> b
            .dust()
            .color(0x8d8d8d)
            .components(Silver, 1, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SodiumBromide = OWNER.material("sodium_bromide", b -> b
            .dust()
            .color(0xc588c4)
            .components(Sodium, 1, Bromine, 1)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SilverOxide = OWNER.material("silver_oxide", b -> b
            .dust()
            .color(0x2b2b2b)
            .components(Silver, 2, Oxygen, 1)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SodiumHypochlorite = OWNER.material("sodium_hypochlorite", b -> b
            .dust()
            .color(0x66f14c)
            .components(Sodium, 1, Chlorine, 1, Oxygen, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry IodineMonochloride = OWNER.material("iodine_monochloride", b -> b
            .fluid()
            .color(0x004141)
            .components(Iodine, 1, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry MagnesiumChlorideBromide = OWNER.material("magnesium_chloride_bromide", b -> b
            .dust()
            .color(0x99234d)
            .components(Magnesium, 1, Chlorine, 1, Bromine, 1)
            .iconSet(DULL));

    public static final MaterialRegistryEntry ThalliumChloride = OWNER.material("thallium_chloride", b -> b
            .dust()
            .color(0xcc5350)
            .components(Thallium, 1, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry HassiumChloride = OWNER.material("hassium_chloride", b -> b
            .dust()
            .color(0x5828b2)
            .components(Hassium, 1, Chlorine, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RheniumChloride = OWNER.material("rhenium_chloride", b -> b
            .dust()
            .color(0x392857)
            .components(Rhenium, 1, Chlorine, 5)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry HexafluorophosphoricAcid = OWNER.material("hexafluorophosphoric_acid", b -> b
            .liquid()
            .color(0xd5d54b)
            .components(Hydrogen, 1, Phosphorus, 1, Fluorine, 6)
            .iconSet(DULL));

    public static final MaterialRegistryEntry ThionylChloride = OWNER.material("thionyl_chloride", b -> b
            .fluid()
            .color(0xf8f5e0)
            .components(Sulfur, 1, Oxygen, 1, Chlorine, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SodiumThiocyanate = OWNER.material("sodium_thiocyanate", b -> b
            .fluid()
            .color(0x7c4456)
            .components(Sodium, 1, Sulfur, 1, Carbon, 1, Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PhosphorusTrichloride = OWNER.material("phosphorus_trichloride", b -> b
            .fluid()
            .color(0xd5d54b)
            .components(Phosphorus, 1, Chlorine, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry AntimonyPentafluoride = OWNER.material("antimony_pentafluoride", b -> b
            .fluid()
            .color(0xd5d5bd)
            .components(Antimony, 1, Fluorine, 5)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry AntimonyTrichloride = OWNER.material("antimony_trichloride", b -> b
            .dust()
            .color(0xbcbcbc)
            .components(Antimony, 1, Chlorine, 3)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ActiniumSuperhydride = OWNER.material("actinium_superhydride", b -> b
            .plasma()
            .dust()
            .color(0x52b051)
            .components(Actinium, 1, Hydrogen, 12)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PotassiumBisulfite = OWNER.material("potassium_bisulfite", b -> b
            .dust()
            .color(0x807d72)
            .components(Potassium, 1, Sulfur, 1, Hydrogen, 1, Oxygen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PotassiumHydroxylaminedisulfonate = OWNER.material("potassium_hydroxylaminedisulfonate", b -> b
            .dust()
            .color(0x4c6226)
            .components(Potassium, 2, Nitrogen, 1, Hydrogen, 1, Sulfur, 2, Oxygen, 7)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry HydroxylammoniumSulfate = OWNER.material("hydroxylammonium_sulfate", b -> b
            .dust()
            .color(0x848075)
            .components(Nitrogen, 2, Hydrogen, 8, Sulfur, 1, Oxygen, 6)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BariumChloride = OWNER.material("barium_chloride", b -> b
            .dust()
            .color(0xe9705f)
            .flags(GENERATE_TINY_DUST)
            .components(Barium, 1, Chlorine, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry NitrousAcid = OWNER.material("nitrous_acid", b -> b
            .fluid()
            .color(0xa0c8fd)
            .components(Hydrogen, 1, Nitrogen, 1, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry ActiniumHydride = OWNER.material("actinium_hydride", b -> b
            .dust()
            .color(0xb8c6f1)
            .components(Actinium, 1, Hydrogen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry ZirconChlorinatingResidue = OWNER.material("zircon_chlorinating_residue", b -> b
            .fluid()
            .color(0x33ca33)
            .components(Silicon, 1, Chlorine, 4)
            .iconSet(DULL));

    public static final MaterialRegistryEntry HafniumOxide = OWNER.material("hafnium_oxide", b -> b
            .dust()
            .color(0x3c3c3c)
            .components(Hafnium, 1, Oxygen, 2)
            .iconSet(GLASS)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ZirconiumOxide = OWNER.material("zirconium_oxide", b -> b
            .dust()
            .color(0x3c3c3c)
            .components(Zirconium, 1, Oxygen, 2)
            .iconSet(DULL));

    public static final MaterialRegistryEntry HafniumChloride = OWNER.material("hafnium_chloride", b -> b
            .dust()
            .color(0x5c5c69)
            .components(Hafnium, 1, Chlorine, 4)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TelluriumOxide = OWNER.material("tellurium_oxide", b -> b
            .dust()
            .color(0xd0d0d0)
            .components(Tellurium, 1, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(GLASS));

    public static final MaterialRegistryEntry CadmiumSulfide = OWNER.material("cadmium_sulfide", b -> b
            .dust()
            .components(Cadmium, 1, Sulfur, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xd4ba19)
            .iconSet(DULL));

    public static final MaterialRegistryEntry CadmiumTungstate = OWNER.material("cadmium_tungstate", b -> b
            .dust()
            .components(Cadmium, 1, Tungsten, 1, Oxygen, 4)
            .color(0x757770)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BismuthGermanate = OWNER.material("bismuth_germanate", b -> b
            .dust()
            .components(Bismuth, 12, Germanium, 1, Oxygen, 20)
            .color(0x4ea839)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry CarbonDisulfide = OWNER.material("carbon_disulfide", b -> b
            .fluid()
            .components(Carbon, 1, Sulfur, 2)
            .color(0x104e8b)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry HydroiodicAcid = OWNER.material("hydroiodic_acid", b -> b
            .fluid()
            .components(Hydrogen, 1, Iodine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x0382e2)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry LithiumIodide = OWNER.material("lithium_iodide", b -> b
            .dust()
            .components(Lithium, 1, Iodine, 1)
            .color(0xc10014)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SilicaAluminaGel = OWNER.material("silica_alumina_gel", b -> b
            .dust()
            .color(0x0c849f)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SodiumAzide = OWNER.material("sodium_azide", b -> b
            .dust()
            .components(Sodium, 1, Nitrogen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x1018f0)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SodiumAzanide = OWNER.material("sodium_azanide", b -> b
            .dust()
            .components(Sodium, 1, Nitrogen, 1, Hydrogen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x2381b3)
            .iconSet(DULL));

    public static final MaterialRegistryEntry NitrogenPentoxide = OWNER.material("nitrogen_pentoxide", b -> b
            .fluid()
            .components(Nitrogen, 2, Oxygen, 5)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x162bb3)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry PotassiumPyrosulfate = OWNER.material("potassium_pyrosulfate", b -> b
            .dust()
            .components(Potassium, 2, Sulfur, 2, Oxygen, 7)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xff9900).iconSet(METALLIC));

    public static final MaterialRegistryEntry ZincSulfate = OWNER.material("zinc_sulfate", b -> b
            .dust()
            .components(Zinc, 1, Sulfur, 1, Oxygen, 4)
            .color(0x533c1b).iconSet(SAND));

    public static final MaterialRegistryEntry RhodiumNitrate = OWNER.material("rhodium_nitrate", b -> b
            .dust()
            .color(0x8c5a0c).iconSet(SAND)
            .flags(DISABLE_DECOMPOSITION)
            .components(Rhodium, 1, Nitrogen, 1, Oxygen, 3, Concrete, 1));

    public static final MaterialRegistryEntry RhodiumSalt = OWNER.material("rhodium_salt", b -> b
            .dust()
            .color(0x61200a).iconSet(SAND)
            .formula("NaRhCl?", false));

    public static final MaterialRegistryEntry SodiumRutheniate = OWNER.material("sodium_rutheniate", b -> b
            .dust()
            .color(0x282c8c).iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION)
            .components(Sodium, 2, Oxygen, 4, Ruthenium, 1));

    public static final MaterialRegistryEntry IridiumDioxide = OWNER.material("iridium_dioxide", b -> b
            .dust()
            .color(0xa2bfff).iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION)
            .components(Iridium, 1, Oxygen, 2));

    public static final MaterialRegistryEntry RutheniumTetroxideLQ = OWNER.material("ruthenium_tetroxide_lq", b -> b
            .fluid()
            .color(0xa8a8a8).iconSet(ROUGH));

    public static final MaterialRegistryEntry RutheniumTetroxideHot = OWNER.material("ruthenium_tetroxide_hot", b -> b
            .gas()
            .color(0x9b9b9b).iconSet(ROUGH));

    public static final MaterialRegistryEntry SodiumSulfate = OWNER.material("sodium_sulfate", b -> b
            .dust()
            .components(Sodium, 2, Sulfur, 1, Oxygen, 4)
            .color(0xf9f6cf).iconSet(SAND));

    public static final MaterialRegistryEntry GoldTrifluoride = OWNER.material("gold_trifluoride", b -> b
            .dust()
            .color(0xe8c478)
            .iconSet(BRIGHT)
            .components(Gold, 1, Fluorine, 3)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry XenoauricFluoroantimonicAcid = OWNER.material("xenoauric_fluoroantimonic_acid", b -> b
            .fluid()
            .color(0xe0bd74)
            .components(Xenon, 1, Gold, 1, Antimony, 1, Fluorine, 6)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry GoldChloride = OWNER.material("gold_chloride", b -> b
            .fluid()
            .color(0xcccc66)
            .components(Gold, 2, Chlorine, 6)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry BromineTrifluoride = OWNER.material("bromine_trifluoride", b -> b
            .fluid()
            .color(0xa88e57)
            .components(Bromine, 1, Fluorine, 3)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry RadonDifluoride = OWNER.material("radon_difluoride", b -> b
            .fluid()
            .color(0x8b7eff)
            .components(Radon, 1, Fluorine, 2)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry RadonNaquadriaOctafluoride = OWNER.material("radon_naquadria_octafluoride", b -> b
            .fluid()
            .color(0x85f378)
            .components(Radon, 1, Naquadria, 1, Fluorine, 8)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry CaesiumFluoride = OWNER.material("caesium_fluoride", b -> b
            .fluid()
            .color(0xff7a5f)
            .components(Caesium, 1, Fluorine, 1));

    public static final MaterialRegistryEntry XenonTrioxide = OWNER.material("xenon_trioxide", b -> b
            .fluid()
            .color(0x359fc3)
            .components(Xenon, 1, Oxygen, 3));

    public static final MaterialRegistryEntry CaesiumXenontrioxideFluoride = OWNER.material("caesium_xenontrioxide_fluoride", b -> b
            .fluid()
            .color(0x5067d7)
            .components(Caesium, 1, Xenon, 1, Oxygen, 3, Fluorine, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry NaquadriaCaesiumXenonnonfluoride = OWNER.material("naquadria_caesium_xenonnonfluoride", b -> b
            .fluid()
            .color(0x54c248)
            .components(Naquadria, 1, Caesium, 1, Xenon, 1, Fluorine, 9)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry RadonTrioxide = OWNER.material("radon_trioxide", b -> b
            .fluid()
            .color(0x9a6dd7)
            .components(Radon, 1, Oxygen, 3));

    public static final MaterialRegistryEntry NaquadriaCaesiumfluoride = OWNER.material("naquadria_caesiumfluoride", b -> b
            .fluid()
            .color(0xaaeb69)
            .components(Naquadria, 1, Fluorine, 3, Caesium, 1)
            .flags(DISABLE_DECOMPOSITION)
            .formula("*Nq*F2CsF"));

    public static final MaterialRegistryEntry NitrosoniumOctafluoroxenate = OWNER.material("nitrosonium_octafluoroxenate", b -> b
            .fluid()
            .color(0x953d9f)
            .components(NitrogenDioxide, 2, Xenon, 1, Fluorine, 8)
            .formula("(NO2)2XeF8"));

    public static final MaterialRegistryEntry NitrylFluoride = OWNER.material("nitryl_fluoride", b -> b
            .fluid()
            .color(0x8b7eff)
            .components(Nitrogen, 1, Oxygen, 2, Fluorine, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AcidicNaquadriaCaesiumfluoride = OWNER.material("acidic_naquadria_caesiumfluoride", b -> b
            .fluid()
            .color(0x75eb00)
            .components(Naquadria, 1, Fluorine, 3, Caesium, 1, Sulfur, 2, Oxygen, 8)
            .flags(DISABLE_DECOMPOSITION)
            .formula("*Nq*F2CsF(SO4)2"));

    public static final MaterialRegistryEntry TungstenTrioxide = OWNER.material("tungsten_trioxide", b -> b
            .dust()
            .components(Tungsten, 1, Oxygen, 3)
            .color(0x86ff75).iconSet(ROUGH)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry CrystallineNitricAcid = OWNER.material("crystalline_nitric_acid", b -> b
            .dust()
            .components(Hydrogen, 1, Nitrogen, 1, Oxygen, 3)
            .color(0xcdbd14)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SodiumChlorate = OWNER.material("sodium_chlorate", b -> b
            .dust()
            .components(Sodium, 1, Chlorine, 1, Oxygen, 3)
            .color(0xa5a5a5));

    public static final MaterialRegistryEntry SodiumPerchlorate = OWNER.material("sodium_perchlorate", b -> b
            .dust()
            .components(Sodium, 1, Chlorine, 1, Oxygen, 4)
            .color(0xf0f0f0)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ActiniumTriniumHydroxides = OWNER.material("actinium_trinium_hydroxides", b -> b
            .dust()
            .color(0xad47cf).iconSet(ROUGH)
            .formula("Ke3Ac2(OH)12"));

    public static final MaterialRegistryEntry SeleniumOxide = OWNER.material("selenium_oxide", b -> b
            .dust()
            .components(Selenium, 1, Oxygen, 2)
            .color(0xfff71c).iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TriniumTetrafluoride = OWNER.material("trinium_tetrafluoride", b -> b
            .dust()
            .color(0x529e57)
            .components(Trinium, 1, Fluorine, 4)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Fluorocarborane = OWNER.material("fluorocarborane", b -> b
            .dust()
            .components(Hydrogen, 1, Carbon, 1, Hydrogen, 1, Boron, 11, Fluorine, 11)
            .color(0x00ec80).iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry CaesiumNitrate = OWNER.material("caesium_nitrate", b -> b
            .dust()
            .components(Caesium, 1, Nitrogen, 1, Oxygen, 3)
            .color(0x821ec7).iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry CesiumCarborane = OWNER.material("cesium_carborane", b -> b
            .dust()
            .components(Caesium, 1, Carbon, 1, Boron, 11, Hydrogen, 12)
            .color(0xae6eda).iconSet(SAND)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SilverIodide = OWNER.material("silver_iodide", b -> b
            .dust()
            .components(Silver, 1, Iodine, 1)
            .color(0xaca56a).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SilverNitrate = OWNER.material("silver_nitrate", b -> b
            .dust()
            .components(Silver, 1, Nitrogen, 1, Oxygen, 3)
            .color(0xfffce0).iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry RadiumNitrate = OWNER.material("radium_nitrate", b -> b
            .dust()
            .color(0xcd40da).iconSet(SAND)
            .formula("Ra(NO3)2"));

    public static final MaterialRegistryEntry ActiniumNitrate = OWNER.material("actinium_nitrate", b -> b
            .dust()
            .color(0xdae0ee).iconSet(DULL)
            .formula("Ac(NO3)3"));

    public static final MaterialRegistryEntry PotassiumFluoride = OWNER.material("potassium_fluoride", b -> b
            .dust()
            .components(Potassium, 1, Fluorine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xb9b9b9).iconSet(BRIGHT));

    public static final MaterialRegistryEntry SodiumHydride = OWNER.material("sodium_hydride", b -> b
            .dust()
            .components(Sodium, 1, Hydrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x757475).iconSet(DULL));

    public static final MaterialRegistryEntry LithiumAluminiumHydride = OWNER.material("lithium_aluminium_hydride", b -> b
            .dust()
            .components(Lithium, 1, Aluminium, 1, Hydrogen, 1)
            .color(0xabd7df).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LithiumAluminiumFluoride = OWNER.material("lithium_aluminium_fluoride", b -> b
            .dust()
            .components(Aluminium, 1, Fluorine, 4, Lithium, 1)
            .color(0xad1f58).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AluminiumTrifluoride = OWNER.material("aluminium_trifluoride", b -> b
            .dust()
            .components(Aluminium, 1, Fluorine, 3)
            .color(0xb8601a).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SodiumAluminiumHydride = OWNER.material("sodium_aluminium_hydride", b -> b
            .dust()
            .components(Sodium, 1, Aluminium, 1, Hydrogen, 4)
            .color(0x87bfbf).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AluminiumHydride = OWNER.material("aluminium_hydride", b -> b
            .dust()
            .components(Aluminium, 1, Hydrogen, 3)
            .color(0x315c6e).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Alumina = OWNER.material("alumina", b -> b
            .dust()
            .components(Aluminium, 2, Oxygen, 3)
            .color(0x1d4759).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION, GENERATE_FIBER, HAS_NANOSCALE_FORM));

    public static final MaterialRegistryEntry CaesiumHydroxide = OWNER.material("caesium_hydroxide", b -> b
            .dust()
            .components(Caesium, 1, Oxygen, 1, Hydrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xd7d7d7).iconSet(DULL));

    public static final MaterialRegistryEntry Decaborane = OWNER.material("decaborane", b -> b
            .dust()
            .components(Boron, 10, Hydrogen, 14)
            .color(0x95b78f).iconSet(SAND)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SodiumTetrafluoroborate = OWNER.material("sodium_tetrafluoroborate", b -> b
            .dust()
            .components(Sodium, 1, Boron, 1, Fluorine, 4)
            .color(0xa6640f).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SodiumBorohydride = OWNER.material("sodium_borohydride", b -> b
            .dust()
            .components(Sodium, 1, Boron, 1, Hydrogen, 4)
            .color(0x9ab0b2).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PhosphorusPentasulfide = OWNER.material("phosphorus_pentasulfide", b -> b
            .dust()
            .components(Phosphorus, 4, Sulfur, 10)
            .color(0xe7a123).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AmmoniumBifluoride = OWNER.material("ammonium_bifluoride", b -> b
            .dust()
            .components(Nitrogen, 1, Hydrogen, 4, Hydrogen, 1, Fluorine, 2)
            .color(0x26c6bb).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry FumingNitricAcid = OWNER.material("fuming_nitric_acid", b -> b
            .fluid()
            .components(Hydrogen, 1, Nitrogen, 1, Oxygen, 3)
            .color(0xb46800).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Perfluorobenzene = OWNER.material("perfluorobenzene", b -> b
            .fluid()
            .components(Carbon, 6, Fluorine, 6)
            .color(0x15752B).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry KryptonDifluoride = OWNER.material("krypton_difluoride", b -> b
            .fluid()
            .components(Krypton, 1, Fluorine, 2)
            .color(0x3ff12b).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Diborane = OWNER.material("diborane", b -> b
            .fluid()
            .color(0xbeebcd).iconSet(LIMPID)
            .formula("(BH3)2"));

    public static final MaterialRegistryEntry SodiumHexafluoroaluminate = OWNER.material("sodium_hexafluoroaluminate", b -> b
            .fluid()
            .components(Sodium, 3, Aluminium, 1, Fluorine, 6)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xa47732).iconSet(LIMPID));

    public static final MaterialRegistryEntry FluorosilicicAcid = OWNER.material("fluorosilicic_acid", b -> b
            .fluid()
            .components(Hydrogen, 2, Silicon, 1, Fluorine, 6)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x49BF61).iconSet(LIMPID));

    public static final MaterialRegistryEntry AmmoniumFluoride = OWNER.material("ammonium_fluoride", b -> b
            .fluid()
            .components(Nitrogen, 1, Hydrogen, 4, Fluorine, 1)
            .color(0xB80926).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ChromiumSulfate = OWNER.material("chromium_sulfate", b -> b
            .fluid()
            .color(0x1f1f1f).iconSet(LIMPID)
            .formula("Cr2(SO4)3"));

    public static final MaterialRegistryEntry AmmoniumBromide = OWNER.material("ammonium_bromide", b -> b
            .dust()
            .components(Nitrogen, 1, Hydrogen, 4, Bromine, 1)
            .color(0xff7700).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ChlorosulfonicAcid = OWNER.material("chlorosulfonic_acid", b -> b
            .fluid()
            .components(Hydrogen, 1, Sulfur, 1, Oxygen, 3, Chlorine, 1)
            .color(0x682f0d).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TrifluoromethanesulfonicAcid = OWNER.material("trifluoromethanesulfonic_acid", b -> b
            .fluid()
            .components(Hydrogen, 1, Carbon, 1, Sulfur, 1, Oxygen, 3, Fluorine, 3)
            .color(0x68680d).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PhosphorusPentachloride = OWNER.material("phosphorus_pentachloride", b -> b
            .fluid()
            .components(Phosphorus, 1, Chlorine, 5)
            .color(0xbe3f0d).iconSet(FLUID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AluminumNitride = OWNER.material("aluminum_nitride", b -> b
            .dust()
            .components(Aluminium, 1, Nitrogen, 1)
            .color(0x4f3c8d).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry DioxygenDifluoride = OWNER.material("dioxygen_difluoride", b -> b
            .fluid()
            .components(Fluorine, 1, Oxygen, 1, Oxygen, 1, Fluorine, 1)
            .color(0x18bfb9).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry XenicAcid = OWNER.material("xenic_acid", b -> b
            .fluid()
            .components(Hydrogen, 2, Xenon, 1, Oxygen, 4)
            .color(0x443a76).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry DiluteHydrofluoricAcid = OWNER.material("dilute_hydrofluoric_acid", b -> b
            .fluid()
            .color(0x049821).iconSet(LIMPID)
            .formula("(H2O)(HF)"));

    public static final MaterialRegistryEntry ChromicAcid = OWNER.material("chromic_acid", b -> b
            .fluid()
            .components(Chromium, 2, Hydrogen, 2, Oxygen, 7)
            .color(0x9a0b0b).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ActiniumOxalate = OWNER.material("actinium_oxalate", b -> b
            .dust()
            .color(0xcfcfcf)
            .iconSet(GLASS)
            .formula("Ac(CO₂)₄", false));

    public static final MaterialRegistryEntry OsmiumOxideMetal = OWNER.material("osmium_oxide_metal", b -> b
            .dust()
            .color(0x4E748F)
            .iconSet(LIGNITE)
            .formula("OsO4?"));

    public static final MaterialRegistryEntry SodiumAluminate = OWNER.material("sodium_aluminate", b -> b
            .dust()
            .color(0xdee8ea)
            .iconSet(DULL)
            .formula("NaAlO2"));

    public static final MaterialRegistryEntry AluminiumHydroxide = OWNER.material("aluminium_hydroxide", b -> b
            .dust()
            .color(0xebeef0)
            .iconSet(DULL)
            .formula("Al(OH)3"));

    public static final MaterialRegistryEntry BariumHydroxide = OWNER.material("barium_hydroxide", b -> b
            .dust()
            .color(0xf6feff)
            .iconSet(DULL)
            .formula("Ba(OH)2"));

    public static final MaterialRegistryEntry TitaniumDioxide = OWNER.material("titanium_dioxide", b -> b
            .dust()
            .color(0xfcf6fc)
            .iconSet(DULL)
            .formula("TiO2"));

    public static final MaterialRegistryEntry UndriedHydroxyapatite = OWNER.material("undried_hydroxyapatite", b -> b
            .dust()
            .color(0xf7f7f7)
            .iconSet(DULL)
            .formula("Ca10(PO4)6(OH)2"));

    public static final MaterialRegistryEntry StrontiumSulfate = OWNER.material("strontium_sulfate", b -> b
            .dust()
            .color(0x6a67f1)
            .iconSet(DULL)
            .formula("SrSO4"));

    public static final MaterialRegistryEntry ZincChloride = OWNER.material("zinc_chloride", b -> b
            .dust()
            .color(0x6d9cee)
            .components(Zinc, 1, Chlorine, 2)
            .iconSet(METALLIC));

    public static final MaterialRegistryEntry CopperNitrate = OWNER.material("copper_nitrate", b -> b
            .dust()
            .color(0x8EFAF4)
            .iconSet(DULL)
            .formula("Cu(NO3)2"));

    public static final MaterialRegistryEntry BariumNitrate = OWNER.material("barium_nitrate", b -> b
            .dust()
            .color(0xE464D6)
            .iconSet(DULL)
            .formula("Ba(NO3)2"));

    public static final MaterialRegistryEntry YttriumNitrate = OWNER.material("yttrium_nitrate", b -> b
            .dust()
            .color(0xAAC6E4)
            .iconSet(DULL)
            .formula("Y(NO3)3"));

    public static final MaterialRegistryEntry ChloroplatinicAcid = OWNER.material("chloroplatinic_acid", b -> b
            .liquid()
            .color(0xccdde9)
            .iconSet(DULL)
            .formula("H2PtCl6"));

    public static final MaterialRegistryEntry CopperAcetylide = OWNER.material("copper_acetylide", b -> b
            .dust()
            .color(0xE4A6A6)
            .iconSet(DULL)
            .formula("Cu2C2"));

    public static final MaterialRegistryEntry BoronTrichloride = OWNER.material("boron_trichloride", b -> b
            .gas()
            .color(0xE4A6A6)
            .iconSet(DULL)
            .flags(DECOMPOSITION_BY_ELECTROLYZING)
            .components(Boron, 1, Chlorine, 3));

    public static final MaterialRegistryEntry Phosphine = OWNER.material("phosphine", b -> b
            .gas()
            .color(0x8ff4e8)
            .iconSet(DULL)
            .formula("PH3"));

    public static final MaterialRegistryEntry SilicicAcid = OWNER.material("silicic_acid", b -> b
            .fluid()
            .color(0xd3d2d5)
            .iconSet(DULL)
            .formula("Si(OH)₄", false));

    public static final MaterialRegistryEntry SodiumHypophosphite = OWNER.material("sodium_hypophosphite",
            b -> b.dust().color(0xd88cac).formula("NaH2PO2"));
}
