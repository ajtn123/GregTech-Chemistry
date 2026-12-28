// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.ChemicalFlags.*;
import static cc.aoii.chemistry.material.ChemicalMaterials.OWNER;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class OrganicCompounds {
    private OrganicCompounds() {}
    static void register() {}

    public static final MaterialRegistryEntry AluminumAcetylacetonate = OWNER.material("aluminum_acetylacetonate", b -> b
            .dust()
            .components(Aluminium, 1, Carbon, 15, Hydrogen, 21, Oxygen, 6)
            .color(0xffd700)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Acetylacetonate = OWNER.material("acetylacetonate", b -> b
            .fluid()
            .components(Carbon, 5, Hydrogen, 8, Oxygen, 2)
            .color(0xffffF0)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Mestitylene = OWNER.material("mestitylene", b -> b
            .fluid()
            .components(Carbon, 9, Hydrogen, 12)
            .color(0xfff8dc)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Terephthalaldehyde = OWNER.material("terephthalaldehyde", b -> b
            .dust()
            .color(0x4a7454)
            .components(Carbon, 8, Hydrogen, 6, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Durene = OWNER.material("durene", b -> b
            .dust()
            .components(Carbon, 10, Hydrogen, 14)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x708090)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PyromelliticDianhydride = OWNER.material("pyromellitic_dianhydride", b -> b
            .dust()
            .components(Carbon, 10, Hydrogen, 2, Oxygen, 6)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x708090)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Difluorobenzophenone = OWNER.material("difluorobenzophenone", b -> b
            .dust()
            .components(Fluorine, 2, Carbon, 13, Hydrogen, 8, Oxygen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xcf51ae)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dichlorocyclooctadieneplatinum = OWNER.material("dichlorocyclooctadieneplatinium", b -> b
            .dust()
            .color(0xd4e982)
            .components(Carbon, 8, Hydrogen, 12, Chlorine, 2, Platinum, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Diiodobiphenyl = OWNER.material("diiodobiphenyl", b -> b
            .dust()
            .color(0x000a42)
            .components(Carbon, 12, Hydrogen, 8, Iodine, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Hexanitrohexaaxaisowurtzitane = OWNER.material("hexanitrohexaaxaisowurtzitane", b -> b
            .dust()
            .flags(GENERATE_TINY_DUST, GENERATE_SMALL_DUST)
            .components(Carbon, 6, Hydrogen, 6, Nitrogen, 12, Oxygen, 12)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x3d464b)
            .iconSet(DULL));

    public static final MaterialRegistryEntry CrudeHexanitrohexaaxaisowurtzitane = OWNER.material("crude_hexanitrohexaaxaisowurtzitane", b -> b
            .dust()
            .color(0x19586d)
            .components(Carbon, 6, Hydrogen, 6, Nitrogen, 12, Oxygen, 12)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Tetraacetyldinitrosohexaazaisowurtzitane = OWNER.material("tetraacetyldinitrosohexaazaisowurtzitane", b -> b
            .dust()
            .color(0x500449)
            .components(Carbon, 14, Hydrogen, 18, Nitrogen, 8, Oxygen, 6)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dibenzyltetraacetylhexaazaisowurtzitane = OWNER.material("dibenzyltetraacetylhexaazaisowurtzitane", b -> b
            .dust()
            .color(0x64704d)
            .components(Carbon, 28, Hydrogen, 32, Nitrogen, 6, Oxygen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SuccinamidylAcetate = OWNER.material("succinimidyl_acetate", b -> b
            .dust()
            .color(0x64704d)
            .components(Carbon, 6, Hydrogen, 7, Nitrogen, 1, Oxygen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Hexabenzylhexaazaisowurtzitane = OWNER.material("hexabenzylhexaazaisowurtzitane", b -> b
            .dust()
            .color(0x64704d)
            .components(Carbon, 48, Hydrogen, 48, Nitrogen, 6)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry NHydroxysuccinimide = OWNER.material("n_hydroxysuccinimide", b -> b
            .dust()
            .color(0x7b717f)
            .components(Carbon, 4, Hydrogen, 5, Nitrogen, 1, Oxygen, 3)
            .iconSet(DULL));

    public static final MaterialRegistryEntry LipoicAcid = OWNER.material("lipoic_acid", b -> b
            .liquid()
            .color(0x7b717f)
            .components(Carbon, 8, Hydrogen, 14, Oxygen, 2, Sulfur, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry NHydroxysuccinimideLipoicEster = OWNER.material("n_hydroxysuccinimide_lipoic_ester", b -> b
            .dust()
            .color(0x7b717f)
            .components(Carbon, 12, Hydrogen, 17, Nitrogen, 1, Oxygen, 5, Sulfur, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SuccinicAnhydride = OWNER.material("succinic_anhydride", b -> b
            .dust()
            .color(0x401116)
            .components(Carbon, 4, Hydrogen, 4, Oxygen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SuccinicAcid = OWNER.material("succinic_acid", b -> b
            .dust()
            .color(0x104e5c)
            .components(Carbon, 4, Hydrogen, 6, Oxygen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Acetonitrile = OWNER.material("acetonitrile", b -> b
            .dust()
            .color(0x5a6161)
            .components(Carbon, 2, Hydrogen, 3, Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Hexamethylenetetramine = OWNER.material("hexamethylenetetramine", b -> b
            .dust()
            .color(0x5a6261)
            .components(Carbon, 6, Hydrogen, 12, Nitrogen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Methylbenzophenanthrene = OWNER.material("methylbenzophenanthrene", b -> b
            .dust()
            .color(0x79260c)
            .components(Carbon, 19, Hydrogen, 14)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Sarcosine = OWNER.material("sarcosine", b -> b
            .dust()
            .color(0x809324)
            .components(Carbon, 3, Hydrogen, 7, Nitrogen, 1, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry DiphenylmethaneDiisocyanate = OWNER.material("diphenylmethane_diisocyanate", b -> b
            .dust()
            .color(0x8e801c)
            .components(Carbon, 15, Hydrogen, 10, Nitrogen, 2, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Pentaerythritol = OWNER.material("pentaerythritol", b -> b
            .dust()
            .color(0xacacac)
            .components(Carbon, 5, Hydrogen, 12, Oxygen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Tannic = OWNER.material("tannic", b -> b
            .liquid()
            .components(Carbon, 76, Hydrogen, 52, Oxygen, 46)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xffff66)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Aniline = OWNER.material("aniline", b -> b
            .fluid()
            .components(Carbon, 6, Hydrogen, 7, Nitrogen, 1)
            .color(0x3d7517)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Oxydianiline = OWNER.material("oxydianiline", b -> b
            .fluid()
            .components(Carbon, 12, Hydrogen, 12, Nitrogen, 2, Oxygen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xffd700)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BenzenediazoniumTetrafluoroborate = OWNER.material("benzenediazonium_tetrafluoroborate", b -> b
            .fluid()
            .components(Carbon, 6, Hydrogen, 5, Boron, 1, Fluorine, 4, Nitrogen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x8fbc8f)
            .iconSet(DULL));

    public static final MaterialRegistryEntry FluoroBenzene = OWNER.material("fluoro_benzene", b -> b
            .fluid()
            .components(Carbon, 6, Hydrogen, 5, Fluorine, 1)
            .color(0x8fbc8f)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Fluorotoluene = OWNER.material("fluorotoluene", b -> b
            .fluid()
            .components(Carbon, 7, Hydrogen, 7, Fluorine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xdad386)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Hydroquinone = OWNER.material("hydroquinone", b -> b
            .fluid()
            .components(Carbon, 6, Hydrogen, 6, Oxygen, 2)
            .color(0x8e2518)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Resorcinol = OWNER.material("resorcinol", b -> b
            .fluid()
            .components(Carbon, 6, Hydrogen, 6, Oxygen, 2)
            .color(0x8e2518)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Cycloparaphenylene = OWNER.material("cycloparaphenylene", b -> b
            .fluid()
            .color(0x000000)
            .iconSet(DULL));

    public static final MaterialRegistryEntry TrimethylTinChloride = OWNER.material("trimethyltin_chloride", b -> b
            .fluid()
            .color(0x72685f)
            .components(Tin, 1, Carbon, 3, Hydrogen, 9, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry OneOctene = OWNER.material("1_octene", b -> b
            .fluid()
            .components(Carbon, 8, Hydrogen, 16)
            .color(0x666d61)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Pyridine = OWNER.material("pyridine", b -> b
            .fluid()
            .color(0x555642)
            .components(Carbon, 5, Hydrogen, 5, Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Acetaldehyde = OWNER.material("acetaldehyde", b -> b
            .fluid()
            .components(Carbon, 2, Hydrogen, 4, Oxygen, 1)
            .color(0x666d61)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Cyclooctadiene = OWNER.material("cyclooctadiene", b -> b
            .fluid()
            .color(0xd4e982)
            .components(Carbon, 8, Hydrogen, 12)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Ethylenediamine = OWNER.material("ethylenediamine", b -> b
            .fluid()
            .color(0x1b5d74)
            .components(Carbon, 2, Hydrogen, 8, Nitrogen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Triphenylphosphine = OWNER.material("triphenylphosphine", b -> b
            .fluid()
            .color(0xe7d510)
            .components(Carbon, 18, Hydrogen, 15, Phosphorus, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Ethanolamine = OWNER.material("ethanolamine", b -> b
            .fluid()
            .color(0x1b5d74)
            .components(Carbon, 2, Hydrogen, 7, Nitrogen, 1, Oxygen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry EthyleneOxide = OWNER.material("ethylene_oxide", b -> b
            .fluid()
            .color(0x8eb7d8)
            .components(Carbon, 2, Hydrogen, 4, Oxygen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Benzaldehyde = OWNER.material("benzaldehyde", b -> b
            .fluid()
            .color(0x905a1b)
            .components(Carbon, 7, Hydrogen, 6, Oxygen, 1)
            .iconSet(DULL));

    public static final MaterialRegistryEntry MaleicAnhydride = OWNER.material("maleic_anhydride", b -> b
            .fluid()
            .color(0x321b90)
            .components(Carbon, 4, Hydrogen, 2, Oxygen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Benzylamine = OWNER.material("benzylamine", b -> b
            .fluid()
            .color(0x5b6363)
            .components(Carbon, 7, Hydrogen, 9, Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Glyoxal = OWNER.material("glyoxal", b -> b
            .fluid()
            .color(0xf0ed4d)
            .components(Carbon, 2, Hydrogen, 2, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BenzylChloride = OWNER.material("benzyl_chloride", b -> b
            .fluid()
            .color(0x9ff6fb)
            .components(Carbon, 7, Hydrogen, 7, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Tris = OWNER.material("tris", b -> b
            .fluid()
            .color(0x239791)
            .components(Carbon, 4, Hydrogen, 11, Nitrogen, 1, Oxygen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry EDTA = OWNER.material("edta", b -> b
            .dust()
            .color(0x239791)
            .components(Carbon, 10, Hydrogen, 16, Nitrogen, 2, Oxygen, 8)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry CTAB = OWNER.material("ctab", b -> b
            .dust()
            .color(0x239791)
            .components(Carbon, 19, Hydrogen, 42, Nitrogen, 1, Bromine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry HexadecylBromide = OWNER.material("hexadecyl_bromide", b -> b
            .dust()
            .color(0xfff68f)
            .components(Carbon, 16, Hydrogen, 33, Bromine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry ChloroaceticAcid = OWNER.material("chloroacetic_acid", b -> b
            .liquid()
            .color(0x239791)
            .components(Carbon, 2, Hydrogen, 3, Chlorine, 1, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry StearicAcid = OWNER.material("stearic_acid", b -> b
            .liquid()
            .color(0x239791)
            .components(Carbon, 18, Hydrogen, 36, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Soap = OWNER.material("soap", b -> b
            .fluid()
            .color(0xff9d1b)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Tricotylphosphine = OWNER.material("tricotylphosphine", b -> b
            .fluid()
            .color(0xe7d510)
            .components(Carbon, 24, Hydrogen, 51, Phosphorus, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Ferrocene = OWNER.material("ferrocene", b -> b
            .fluid()
            .color(0x7373c9)
            .components(Carbon, 10, Hydrogen, 10, Iron, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dibromomethylbenzene = OWNER.material("dibromomethylbenzene", b -> b
            .fluid()
            .components(Carbon, 7, Hydrogen, 6, Bromine, 2)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x6b584)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Phosgene = OWNER.material("phosgene", b -> b
            .fluid()
            .components(Carbon, 1, Oxygen, 1, Chlorine, 2)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x0e6c11)
            .iconSet(DULL));

    public static final MaterialRegistryEntry EthyleneGlycol = OWNER.material("ethyleneglycol", b -> b
            .fluid()
            .color(0xadadad)
            .components(Carbon, 2, Hydrogen, 6, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry DiethyleneGlycol = OWNER.material("diethyleneglycol", b -> b
            .fluid()
            .color(0xadadad)
            .components(Carbon, 4, Hydrogen, 10, Oxygen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PhenylPentanoicAcid = OWNER.material("phenylpentanoic_acid", b -> b
            .liquid()
            .color(0x4d3833)
            .components(Carbon, 11, Hydrogen, 14, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dichloromethane = OWNER.material("dichloromethane", b -> b
            .fluid()
            .color(0x832663)
            .components(Carbon, 1, Hydrogen, 2, Chlorine, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry DimethylSulfide = OWNER.material("dimethyl_sulfide", b -> b
            .fluid()
            .color(0xa02e06)
            .components(Carbon, 2, Hydrogen, 6, Sulfur, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BenzophenanthrenylAcetonitrile = OWNER.material("benzophenanthrenylacetonitrile", b -> b
            .dust()
            .components(Carbon, 20, Hydrogen, 13, Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x9222c7)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Succinimide = OWNER.material("succinimide", b -> b
            .dust()
            .components(Carbon, 4, Hydrogen, 5, Nitrogen, 1, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x21a7c5)
            .iconSet(DULL));

    public static final MaterialRegistryEntry AcrylicAcid = OWNER.material("acrylic_acid", b -> b
            .liquid()
            .color(0xb41558)
            .components(Carbon, 3, Hydrogen, 4, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry EthylAcrylate = OWNER.material("ethyl_acrylate", b -> b
            .fluid()
            .color(0x947d15)
            .components(Carbon, 5, Hydrogen, 8, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BisethylenedithiotetraselenafulvalenePerrhenate = OWNER.material("bisethylenedithiotetraselenafulvalene_perrhenate", b -> b
            .dust()
            .color(0x72cb00)
            .components(Rhenium, 1, Carbon, 10, Hydrogen, 8, Sulfur, 4, Selenium, 4, Oxygen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry Bisethylenedithiotetraselenafulvalene = OWNER.material("bisethylenedithiotetraselenafulvalene", b -> b
            .dust()
            .color(0x72cb00)
            .components(Carbon, 10, Hydrogen, 8, Sulfur, 4, Selenium, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry CyclopentadienylTitaniumTrichloride = OWNER.material("cyclopentadienyl_titanium_trichloride", b -> b
            .dust()
            .color(0xb22db2)
            .components(Carbon, 10, Hydrogen, 10, Chlorine, 2, Titanium, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry ButylLithium = OWNER.material("butyl_lithium", b -> b
            .fluid()
            .color(0x9f6af6)
            .components(Carbon, 4, Hydrogen, 9, Lithium, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Bromodihydrothiine = OWNER.material("bromodihydrothiine", b -> b
            .fluid()
            .color(0x50c44d)
            .components(Carbon, 4, Hydrogen, 4, Sulfur, 2, Bromine, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dibromoacrolein = OWNER.material("dibromoacrolein", b -> b
            .fluid()
            .color(0x3e3e3e)
            .components(Carbon, 2, Hydrogen, 2, Bromine, 2, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Bromobutane = OWNER.material("bromobutane", b -> b
            .fluid()
            .color(0xff0c0c)
            .components(Carbon, 4, Hydrogen, 9, Bromine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Propadiene = OWNER.material("propadiene", b -> b
            .fluid()
            .color(0x323b0a)
            .components(Carbon, 3, Hydrogen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry CaliforniumCyclopentadienide = OWNER.material("californium_cyclopentadienide", b -> b
            .fluid()
            .color(0x78374a)
            .components(Carbon, 15, Hydrogen, 15, Californium, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Cyclopentadiene = OWNER.material("cyclopentadiene", b -> b
            .fluid()
            .color(0x2aa62a)
            .components(Carbon, 5, Hydrogen, 6)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry LithiumCyclopentadienide = OWNER.material("lithium_cyclopentadienide", b -> b
            .fluid()
            .color(0x7b4657)
            .components(Lithium, 1, Carbon, 5, Hydrogen, 5)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dimethylether = OWNER.material("dimethylether", b -> b
            .fluid()
            .color(0xbda90e)
            .components(Carbon, 2, Hydrogen, 6, Oxygen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dimethoxyethane = OWNER.material("dimethoxyethane", b -> b
            .fluid()
            .color(0x23a996)
            .components(Carbon, 4, Hydrogen, 10, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PhthalicAnhydride = OWNER.material("phthalic_anhydride", b -> b
            .dust()
            .color(0x8c8c8c)
            .components(Carbon, 8, Hydrogen, 4, Oxygen, 3)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Ethylanthraquinone = OWNER.material("ethylanthraquinone", b -> b
            .fluid()
            .color(0xffff24)
            .components(Carbon, 16, Hydrogen, 12, Oxygen, 2)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Ethylanthrahydroquinone = OWNER.material("ethylanthrahydroquinone", b -> b
            .fluid()
            .color(0xcece00)
            .components(OrganicCompounds.Ethylanthraquinone, 1, Hydrogen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Anthracene = OWNER.material("anthracene", b -> b
            .fluid()
            .color(0x929e92)
            .components(Carbon, 14, Hydrogen, 10)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Phenylsodium = OWNER.material("phenylsodium", b -> b
            .fluid()
            .color(0x2626ab)
            .components(Carbon, 6, Hydrogen, 5, Sodium, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry NDifluorophenylpyrrole = OWNER.material("n_difluorophenylpyrrole", b -> b
            .fluid()
            .color(0x2f7e8a)
            .components(Carbon, 10, Hydrogen, 7, Fluorine, 2, Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Difluoroaniline = OWNER.material("difluoroaniline", b -> b
            .fluid()
            .color(0x348f3e)
            .components(Carbon, 6, Hydrogen, 5, Fluorine, 2, Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Succinaldehyde = OWNER.material("succinaldehyde", b -> b
            .fluid()
            .color(0x63577d)
            .components(Carbon, 4, Hydrogen, 6, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry TetraethylammoniumBromide = OWNER.material("tetraethylammonium_bromide", b -> b
            .fluid()
            .color(0xc20cff)
            .components(Carbon, 8, Hydrogen, 20, Nitrogen, 1, Bromine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dimethylnaphthalene = OWNER.material("dimethylnaphthalene", b -> b
            .fluid()
            .color(0xde2da1)
            .components(Carbon, 12, Hydrogen, 12)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dihydroiodotetracene = OWNER.material("dihydroiodotetracene", b -> b
            .fluid()
            .color(0xde2da1)
            .components(Carbon, 18, Hydrogen, 13, Iodine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry AcetylatingReagent = OWNER.material("acetylating_reagent", b -> b
            .fluid()
            .color(0x724c50)
            .components(Carbon, 9, Hydrogen, 12, Silicon, 1, Magnesium, 2, Bromine, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry IsopropylAlcohol = OWNER.material("isopropyl_alcohol", b -> b
            .fluid()
            .color(0x51b31f)
            .components(Carbon, 3, Hydrogen, 8, Oxygen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dichlorodicyanobenzoquinone = OWNER.material("dichlorodicyanobenzoquinone", b -> b
            .fluid()
            .color(0x302399)
            .components(Carbon, 8, Chlorine, 2, Nitrogen, 2, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Dichlorodicyanohydroquinone = OWNER.material("dichlorodicyanohydroquinone", b -> b
            .fluid()
            .color(0x302399)
            .components(Carbon, 8, Chlorine, 2, Nitrogen, 2, Oxygen, 2, Hydrogen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Tetracene = OWNER.material("tetracene", b -> b
            .dust()
            .color(0x8f7718)
            .components(Carbon, 18, Hydrogen, 12)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RheniumHassiumThalliumIsophtaloylbisdiethylthioureaHexaf = OWNER.material("rhenium_hassium_thallium_isophtaloylbisdiethylthiourea_hexaf", b -> b
            .dust()
            .color(0x8f7718)
            .components(Rhenium, 1, Hassium, 1, Thallium, 1, Carbon, 60, Phosphorus, 1,
                        Nitrogen, 12, Hydrogen, 84, Sulfur, 6, Oxygen, 12, Fluorine, 6)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry IsophthaloylBis = OWNER.material("isophthaloylbis", b -> b
            .fluid()
            .color(0x76677e)
            .components(Carbon, 18, Hydrogen, 26, Nitrogen, 4, Oxygen, 2, Sulfur, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Diethylthiourea = OWNER.material("diethylthiourea", b -> b
            .fluid()
            .color(0x23a687)
            .components(Carbon, 5, Hydrogen, 12, Nitrogen, 2, Sulfur, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PhenylenedioxydiaceticAcid = OWNER.material("phenylenedioxydiacetic_acid", b -> b
            .liquid()
            .color(0x7c4456)
            .components(Carbon, 10, Hydrogen, 10, Oxygen, 6)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Ethylamine = OWNER.material("ethylamine", b -> b
            .fluid()
            .color(0x5a656d)
            .components(Carbon, 2, Hydrogen, 5, Nitrogen, 1, Hydrogen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry TolueneDiisocyanate = OWNER.material("toluene_diisocyanate", b -> b
            .fluid()
            .color(0xacf4bf)
            .components(Carbon, 9, Hydrogen, 6, Nitrogen, 2, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Glucose = OWNER.material("glucose", b -> b
            .dust()
            .color(0xcacace)
            .components(Carbon, 6, Hydrogen, 12, Oxygen, 6)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SodiumEthylate = OWNER.material("sodium_ethylate", b -> b
            .dust()
            .color(0x9bcd9b)
            .components(Carbon, 2, Hydrogen, 5, Oxygen, 1, Sodium, 1)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SodiumEthylxanthate = OWNER.material("sodium_ethylxanthate", b -> b
            .dust()
            .color(0xcdad00)
            .components(Carbon, 3, Hydrogen, 5, Sodium, 1, Oxygen, 1, Sulfur, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PotassiumEthylxanthate = OWNER.material("potassium_ethylxanthate", b -> b
            .dust()
            .color(0xcdc8b1)
            .components(Carbon, 3, Hydrogen, 5, Potassium, 1, Oxygen, 1, Sulfur, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PotassiumEthylate = OWNER.material("potassium_ethylate", b -> b
            .dust()
            .color(0xcd661d)
            .components(Carbon, 2, Hydrogen, 5, Oxygen, 1, Potassium, 1)
            .iconSet(DULL));

    public static final MaterialRegistryEntry NMPyrolidone = OWNER.material("nmethylpyrolidone", b -> b
            .fluid()
            .color(0xd0d0d0)
            .components(Carbon, 5, Hydrogen, 9, Nitrogen, 1, Oxygen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry GammaButyrolactone = OWNER.material("gammabutyrolactone", b -> b
            .fluid()
            .color(0xcccca1)
            .components(Carbon, 4, Hydrogen, 6, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Butane14Diol = OWNER.material("butane_1_4_diol", b -> b
            .fluid()
            .color(0xc4534c)
            .components(Carbon, 4, Hydrogen, 10, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Methylamine = OWNER.material("methylamine", b -> b
            .fluid()
            .color(0x45486f)
            .components(Carbon, 1, Hydrogen, 5, Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PPhenylenediamine = OWNER.material("p_phenylenediamine", b -> b
            .dust()
            .color(0xdccf52)
            .components(Carbon, 6, Hydrogen, 8, Nitrogen, 2)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PNitroaniline = OWNER.material("p_nitroaniline", b -> b
            .fluid()
            .color(0xcc9037)
            .components(Carbon, 6, Hydrogen, 8, Nitrogen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry TerephthalicAcid = OWNER.material("terephthalicacid", b -> b
            .fluid()
            .color(0xd6d6d6)
            .components(Carbon, 8, Hydrogen, 6, Hydrogen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry DimethylTerephthalate = OWNER.material("dimethylterephthalate", b -> b
            .fluid()
            .color(0xd1d1d1)
            .components(Carbon, 10, Hydrogen, 10, Hydrogen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry TerephthaloylChloride = OWNER.material("terephthaloyl_chloride", b -> b
            .dust()
            .color(0x00e60b)
            .components(Carbon, 8, Hydrogen, 4, Chlorine, 2, Nitrogen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry DeglyceratedSoap = OWNER.material("deglycerated_soap", b -> b
            .fluid()
            .color(0xffb000)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Acrylonitrile = OWNER.material("acrylonitrile", b -> b
            .fluid()
            .components(Carbon, 3, Hydrogen, 3, Nitrogen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xa4a4e1)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry TertButanol = OWNER.material("tert_butanol", b -> b
            .fluid()
            .components(Carbon, 4, Hydrogen, 10, Oxygen, 1)
            .color(0xacb500)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry DitertbutylDicarbonate = OWNER.material("ditertbutyl_dicarbonate", b -> b
            .dust()
            .components(Carbon, 10, Hydrogen, 18, Oxygen, 5)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x7e96b5)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Tertbuthylcarbonylazide = OWNER.material("tertbuthylcarbonylazide", b -> b
            .fluid()
            .components(Carbon, 5, Hydrogen, 9, Nitrogen, 3, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xacb500)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry SodiumToluenesulfonate = OWNER.material("sodium_toluenesulfonate", b -> b
            .fluid()
            .components(Carbon, 7, Hydrogen, 7, Sulfur, 3, Oxygen, 3, Sodium, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xb5b41d)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry AbsoluteEthanol = OWNER.material("absolute_ethanol", b -> b
            .fluid()
            .color(0xff4500)
            .components(Carbon, 2, Hydrogen, 6, Oxygen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry SodiumFormate = OWNER.material("sodium_formate", b -> b
            .fluid()
            .color(0xf1939c).iconSet(ROUGH)
            .components(Sodium, 1, Carbon, 1, Oxygen, 2, Hydrogen, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TrifluoroaceticPhosphateEster = OWNER.material("trifluoroacetic_phosphate_ester", b -> b
            .dust()
            .components(Carbon, 8, Hydrogen, 5, Fluorine, 3, Oxygen, 2, Sulfur, 1)
            .color(0xa99f45).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Trimethylsilane = OWNER.material("trimethylsilane", b -> b
            .fluid()
            .components(Carbon, 3, Hydrogen, 10, Silicon, 1)
            .color(0x7d2fc3).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Trimethylchlorosilane = OWNER.material("trimethylchlorosilane", b -> b
            .fluid()
            .color(0x591399).iconSet(LIMPID)
            .formula("(CH3)3SiCl"));

    public static final MaterialRegistryEntry EthyleneSulfide = OWNER.material("ethylene_sulfide", b -> b
            .fluid()
            .components(Carbon, 6, Hydrogen, 6, Sulfur, 1, Oxygen, 1)
            .color(0x868544).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry EthylTrifluoroacetate = OWNER.material("ethyl_trifluoroacetate", b -> b
            .fluid()
            .components(Carbon, 4, Hydrogen, 5, Fluorine, 3, Oxygen, 2)
            .color(0x93a658).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AcetylChloride = OWNER.material("acetyl_chloride", b -> b
            .fluid()
            .components(Carbon, 2, Hydrogen, 3, Oxygen, 1, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xd1b117)
            .iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Trimethylamine = OWNER.material("trimethylamine", b -> b
            .fluid()
            .color(0xcea67d).iconSet(LIMPID)
            .formula("(CH3)3N"));

    public static final MaterialRegistryEntry BoraneDimethylSulfide = OWNER.material("borane_dimethyl_sulfide", b -> b
            .fluid()
            .color(0xcea67d).iconSet(LIMPID)
            .formula("(BH3)(CH3)2S"));

    public static final MaterialRegistryEntry Tetrahydrofuran = OWNER.material("tetrahydrofuran", b -> b
            .fluid()
            .color(0x86e4ce).iconSet(LIMPID)
            .formula("(CH2)4O"));

    public static final MaterialRegistryEntry DiethylEther = OWNER.material("diethyl_ether", b -> b
            .fluid()
            .color(0x9ab0b2).iconSet(LIMPID)
            .formula("(C2H5)2O"));

    public static final MaterialRegistryEntry BoronTrifluorideAcetate = OWNER.material("boron_trifluoride_acetate", b -> b
            .fluid()
            .color(0x991062).iconSet(LIMPID)
            .formula("(BF3)(C2H5)2O"));

    public static final MaterialRegistryEntry Tempo = OWNER.material("tempo", b -> b
            .fluid()
            .color(0xff0000).iconSet(LIMPID)
            .formula("C9H18NO"));

    public static final MaterialRegistryEntry MercuryAcetate = OWNER.material("mercury_acetate", b -> b
            .fluid()
            .color(0xdddd00).iconSet(LIMPID)
            .formula("Hg(CH3COO)2"));

    public static final MaterialRegistryEntry Tetramethylpiperidine = OWNER.material("tetramethylpiperidine", b -> b
            .fluid()
            .color(0xff00ff).iconSet(LIMPID)
            .formula("C9H19N"));

    public static final MaterialRegistryEntry DitertButyl1MethoxyMethoxyethoxyBenzene = OWNER.material("ditert_butyl_1_methoxy_methoxyethoxy_benzene", b -> b
            .fluid()
            .color(0xdeac34).iconSet(LIMPID)
            .formula("C15H24O3"));

    public static final MaterialRegistryEntry TertButylChloride = OWNER.material("tert_butyl_chloride", b -> b
            .fluid()
            .color(0xf3ecc0).iconSet(LIMPID)
            .formula("C4H9Cl"));

    public static final MaterialRegistryEntry ParaBenzoquinone = OWNER.material("para_benzoquinone", b -> b
            .fluid()
            .color(0xcf7ca0).iconSet(LIMPID)
            .formula("C6H4O2"));

    public static final MaterialRegistryEntry Chloroethoxyethane = OWNER.material("chloroethoxyethane", b -> b
            .fluid()
            .color(0xfdaac0).iconSet(LIMPID)
            .formula("C4H9ClO"));

    public static final MaterialRegistryEntry NMethylphthalimide = OWNER.material("n_methylphthalimide", b -> b
            .fluid()
            .color(0xff7cc0).iconSet(LIMPID)
            .formula("C9H7NO2"));

    public static final MaterialRegistryEntry LithiumBisTrifluoromethanesulfonylimide = OWNER.material("lithium_bis_trifluoromethanesulfonylimide", b -> b
            .dust()
            .components(Lithium, 1, Nitrogen, 1, Sulfur, 2, Carbon, 2, Fluorine, 6, Oxygen, 4)
            .color(0x0ccfff).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TetraethylammoniumTetrafluoroborate = OWNER.material("tetraethylammonium_tetrafluoroborate", b -> b
            .dust()
            .components(Nitrogen, 1, Carbon, 8, Hydrogen, 20, Boron, 1, Fluorine, 4)
            .color(0x0cdddf).iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry SodiumAllylsulfonate = OWNER.material("sodium_allylsulfonate", b -> b
            .fluid()
            .color(0x3f7f0d).iconSet(LIMPID)
            .formula("C3H5SO3Na"));

    public static final MaterialRegistryEntry PerfluorooctanesulfonicAcid = OWNER.material("perfluorooctanesulfonic_acid", b -> b
            .fluid()
            .color(0x0d7f7f).iconSet(LIMPID)
            .formula("C8F17SO3H"));

    public static final MaterialRegistryEntry Dopamine = OWNER.material("dopamine", b -> b
            .fluid()
            .color(0x0d7f0d).iconSet(LIMPID)
            .formula("C8H11NO2"));

    public static final MaterialRegistryEntry Dichlorodiphenylsulfone = OWNER.material("dichlorodiphenylsulfone", b -> b
            .fluid()
            .color(0x7acf7f).iconSet(LIMPID)
            .formula("C12H8Cl2O2S"));

    public static final MaterialRegistryEntry Difluorodiphenylsulfone = OWNER.material("difluorodiphenylsulfone", b -> b
            .fluid()
            .color(0xcf04df).iconSet(LIMPID)
            .formula("C12H8F2O2S"));

    public static final MaterialRegistryEntry Dihydroxybiphenyl = OWNER.material("dihydroxybiphenyl", b -> b
            .fluid()
            .color(0x7f04df).iconSet(LIMPID)
            .formula("C12H10O2"));

    public static final MaterialRegistryEntry TetramethylBisphenolA = OWNER.material("tetramethyl_bisphenol_a", b -> b
            .fluid()
            .color(0x7f04af).iconSet(LIMPID)
            .formula("C17H20O2"));

    public static final MaterialRegistryEntry DisulfonateDichlorodiphenylsulfone = OWNER.material("disulfonate_dichlorodiphenylsulfone", b -> b
            .fluid()
            .color(0x7f7f4f).iconSet(LIMPID)
            .formula("C12H6Cl2O6S3"));

    public static final MaterialRegistryEntry Dimethylacetamide = OWNER.material("dimethylacetamide", b -> b
            .fluid()
            .color(0x7f7f0f).iconSet(LIMPID)
            .formula("C4H9NO"));

    public static final MaterialRegistryEntry Tetrachloroethane = OWNER.material("tetrachloroethane", b -> b
            .fluid()
            .color(0x3f7f0f).iconSet(LIMPID)
            .formula("C2H2Cl4"));

    public static final MaterialRegistryEntry BenzoylPeroxide = OWNER.material("benzoyl_peroxide", b -> b
            .dust()
            .color(0x3f7f7f).iconSet(DULL)
            .formula("C14H10O4"));

    public static final MaterialRegistryEntry BenzoicAnhydride = OWNER.material("benzoic_anhydride", b -> b
            .fluid()
            .color(0x3f4f7f).iconSet(LIMPID)
            .formula("C14H10O3"));

    public static final MaterialRegistryEntry BenzoicAcid = OWNER.material("benzoic_acid", b -> b
            .fluid()
            .color(0x3f0f7f).iconSet(LIMPID)
            .formula("C7H6O2"));

    public static final MaterialRegistryEntry BenzenesulfonicAcid = OWNER.material("benzenesulfonic_acid", b -> b
            .fluid()
            .color(0x7f0f7f).iconSet(LIMPID)
            .formula("C6H5SO3H"));

    public static final MaterialRegistryEntry PropyleneCarbonate = OWNER.material("propylene_carbonate", b -> b
            .fluid()
            .color(0xbf0f7f).iconSet(LIMPID)
            .formula("C4H6O3"));

    public static final MaterialRegistryEntry MethylAcrylate = OWNER.material("methyl_acrylate", b -> b
            .fluid()
            .color(0x3c8d4f).iconSet(LIMPID)
            .formula("C4H6O2"));

    public static final MaterialRegistryEntry TrifluoromethanesulfonylChloride = OWNER.material("trifluoromethanesulfonyl_chloride", b -> b
            .fluid()
            .color(0x68680d).iconSet(LIMPID)
            .formula("CF3SO2Cl"));

    public static final MaterialRegistryEntry CarbonTetrachloride = OWNER.material("carbon_tetrachloride", b -> b
            .fluid()
            .color(0x0e9000)
            .components(Carbon, 1, Chlorine, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry EthylHexanol = OWNER.material("ethyl_hexanol", b -> b
            .fluid()
            .components(Carbon, 8, Hydrogen, 18, Oxygen, 1)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xffffcc)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry P507 = OWNER.material("p507", b -> b
            .fluid()
            .components(Carbon, 18, Hydrogen, 36, Phosphorus, 1, Oxygen, 3)
            .color(0xffff00)
            .iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry CitricAcid = OWNER.material("citric_acid", b -> b
            .liquid()
            .color(0xFADD0C)
            .iconSet(DULL)
            .formula("C6H8O7"));

    public static final MaterialRegistryEntry Dimethylformamide = OWNER.material("dimethylformamide", b -> b
            .fluid()
            .color(0xf010C0)
            .iconSet(DULL)
            .formula("C3H7NO"));

    public static final MaterialRegistryEntry Dioxane14 = OWNER.material("dioxane_14", b -> b
            .fluid()
            .color(0xbcC6Cd)
            .iconSet(DULL)
            .formula("C4H8O2"));

    public static final MaterialRegistryEntry TetraethylammoniumHexafluorophosphate = OWNER.material("tetraethylammonium_hexafluorophosphate", b -> b
            .dust().fluid()
            .color(0x4f2ab9)
            .iconSet(DULL)
            .formula("(CH3)4NPF6"));

    public static final MaterialRegistryEntry Acrylamide = OWNER.material("acrylamide", b -> b
            .dust()
            .color(0xb11c77)
            .iconSet(DULL)
            .formula("C3H5NO"));

    public static final MaterialRegistryEntry Pyrrole = OWNER.material("pyrrole", b -> b
            .dust()
            .color(0x2d1578)
            .iconSet(DULL)
            .formula("C4H5N"));

    public static final MaterialRegistryEntry DicarboxyBiphenyl = OWNER.material("dicarboxy_biphenyl", b -> b
            .dust()
            .color(0x42ef91)
            .iconSet(DULL)
            .formula("C14H10O4"));

    public static final MaterialRegistryEntry SodiumCitrate = OWNER.material("sodium_citrate", b -> b
            .dust()
            .color(0xEaEaba)
            .iconSet(DULL)
            .formula("Na3C6H5O7"));

    public static final MaterialRegistryEntry MalicAcid = OWNER.material("malic_acid", b -> b
            .dust()
            .color(0x419cad)
            .iconSet(DULL)
            .formula("C4H6O5"));

    public static final MaterialRegistryEntry HexadecylPhosphate = OWNER.material("hexadecyl_phosphate", b -> b
            .dust()
            .color(0x6f6873)
            .iconSet(DULL)
            .formula("C16H33O4P"));

    public static final MaterialRegistryEntry AdenosineTriphosphateDisodiumSalt = OWNER.material("adenosine_triphosphate_disodium_salt", b -> b
            .dust()
            .color(0x5c1e34)
            .iconSet(DULL)
            .formula("C10H12N5Na2O13P3"));

    public static final MaterialRegistryEntry SulfonatedHydroquinone = OWNER.material("sulfonated_hydroquinone", b -> b
            .fluid()
            .color(0x816b0f)
            .iconSet(DULL)
            .formula("C6H4O2S"));

    public static final MaterialRegistryEntry HydroquinoneDiacetate = OWNER.material("hydroquinone_diacetate", b -> b
            .dust()
            .color(0x4b760e)
            .iconSet(DULL)
            .formula("C12H14O4"));

    public static final MaterialRegistryEntry ZDifluoroethylene = OWNER.material("z_difluoroethylene", b -> b
            .gas()
            .color(0x4e143a)
            .iconSet(DULL)
            .formula("C2H2F2"));

    public static final MaterialRegistryEntry AcrylamideMonomer = OWNER.material("acrylamide_monomer", b -> b
            .liquid()
            .color(0xc16324)
            .iconSet(DULL)
            .formula("C3H5NO"));

    public static final MaterialRegistryEntry PeroxyaceticAcid = OWNER.material("peroxyacetic_acid", b -> b
            .liquid()
            .color(0x6d6430)
            .iconSet(DULL)
            .formula("C2H4O3"));

    public static final MaterialRegistryEntry HexadecyltriethylammoniumHexafluorophosphate = OWNER.material("hexadecyltriethylammonium_hexafluorophosphate", b -> b
            .dust().fluid()
            .color(0x4f2ab9)
            .iconSet(DULL)
            .formula("C22H48NPF6"));

    public static final MaterialRegistryEntry TrimethylBoron = OWNER.material("trimethyl_boron", b -> b
            .dust()
            .color(0x68e8db)
            .iconSet(DULL)
            .formula("B(CH3)3"));

    public static final MaterialRegistryEntry Ethylenedioxythiophene = OWNER.material("ethylenedioxythiophene", b -> b
            .fluid()
            .color(0x57acad)
            .iconSet(LIMPID)
            .formula("C₂H₄O₂C₄H₂S(C₆H₆O₂S)", false));

    public static final MaterialRegistryEntry Dietoxythiophene = OWNER.material("dietoxythiophene", b -> b
            .fluid()
            .color(0x67ff6a)
            .iconSet(LIMPID)
            .formula("C₄H₂(OC₂H₅)₂S", false));

    public static final MaterialRegistryEntry Perbromothiophene = OWNER.material("perbromothiophene", b -> b
            .fluid()
            .color(0x87B657)
            .iconSet(LIMPID)
            .formula("C₄Br₄S", false));

    public static final MaterialRegistryEntry BetaPinene = OWNER.material("beta_pinene", b -> b
            .dust()
            .color(0x059600)
            .iconSet(DULL)
            .formula("C10H16"));

    public static final MaterialRegistryEntry Glutamine = OWNER.material("glutamine", b -> b
            .dust()
            .color(0x948635)
            .iconSet(DULL)
            .formula("C5H10N2O3"));

    public static final MaterialRegistryEntry Catalase = OWNER.material("catalase", b -> b
            .fluid()
            .color(0xBD577E)
            .iconSet(DULL)
            .formula("?"));

    public static final MaterialRegistryEntry PropargylChloride = OWNER.material("propargyl_chloride", b -> b
            .fluid()
            .color(0x776B00)
            .iconSet(DULL)
            .formula("HC2CH2Cl"));

    public static final MaterialRegistryEntry BetaIonone = OWNER.material("beta_ionone", b -> b
            .fluid()
            .color(0xD60B7F)
            .iconSet(DULL)
            .formula("C₁₃H₂₀O", false));

    public static final MaterialRegistryEntry PropargylAlcohol = OWNER.material("propargyl_alcohol", b -> b
            .fluid()
            .color(0xBCB600)
            .iconSet(DULL)
            .formula("CHCCH₂OH", false));

    public static final MaterialRegistryEntry VitaminA = OWNER.material("vitamin_a", b -> b
            .fluid()
            .color(0x9D60AB)
            .iconSet(DULL)
            .formula("C₂₀H₃₀O", false));

    public static final MaterialRegistryEntry Citral = OWNER.material("citral", b -> b
            .fluid()
            .color(0xC3DA00)
            .iconSet(DULL)
            .formula("C₁₀H₁₆O", false));

    public static final MaterialRegistryEntry LinoleicAcid = OWNER.material("linoleic_acid", b -> b
            .fluid()
            .color(0x979744)
            .iconSet(DULL)
            .formula("C₁₈H₃₂O₂", false));

    public static final MaterialRegistryEntry Biotin = OWNER.material("biotin", b -> b
            .fluid()
            .color(0x3E9743)
            .iconSet(DULL)
            .formula("C₁₀H₁₆N₂O₃S", false));

    public static final MaterialRegistryEntry EthylSilicate = OWNER.material("ethyl_silicate", b -> b
            .fluid()
            .color(0xfcffc1)
            .iconSet(FLUID)
            .formula("(C₂H₅O)₄Si", false));

    public static final MaterialRegistryEntry Trimethylsilanol = OWNER.material("trimethylsilanol", b -> b
            .fluid()
            .iconSet(DULL)
            .color(0x622998)
            .formula("(CH₃)₃SiOH", false));

    public static final MaterialRegistryEntry Hexamethyldisiloxane = OWNER.material("hexamethyldisiloxane", b -> b
            .fluid()
            .iconSet(DULL)
            .color(0xffffff)
            .formula("(CH₃)₆OSi₂", false));

    public static final MaterialRegistryEntry Hexamethyldisilazane = OWNER.material("hexamethyldisilazane", b -> b
            .fluid()
            .iconSet(DULL)
            .color(0xe0e0e0)
            .formula("(CH₃)₆NHSi₂", false));

    public static final MaterialRegistryEntry Triethoxysilane = OWNER.material("triethoxysilane", b -> b
            .fluid()
            .iconSet(DULL)
            .color(0xbcbec4)
            .formula("(CH₅O)₃SiH", false));

    public static final MaterialRegistryEntry Chloropropyltriethoxysilane = OWNER.material("chloropropyltriethoxysilane", b -> b
            .fluid()
            .iconSet(DULL)
            .color(0xb8bb90)
            .formula("(CH₅O)₃(C₃H₆Cl)Si", false));

    public static final MaterialRegistryEntry KH550SilaneCouplingAgent = OWNER.material("kh550_silane_coupling_agent", b -> b
            .fluid()
            .iconSet(DULL)
            .color(0xf5f5f5)
            .formula("(CH₅O)₃(C₃H₆NH₂)Si", false));

    public static final MaterialRegistryEntry Vinyl2Bipyridine = OWNER.material("vinyl_2_bipyridine", b -> b
            .fluid()
            .color(0x1fc81f)
            .secondaryColor(0x2d3c2e)
            .iconSet(DULL)
            .formula("C12H10N2"));

    public static final MaterialRegistryEntry RheniumPentacarbonylChloride = OWNER.material("rhenium_pentacarbonyl_chloride", b -> b
            .dust()
            .color(0x3a373b)
            .secondaryColor(0x59565a)
            .iconSet(DULL)
            .formula("Re(CO)5Cl"));

    public static final MaterialRegistryEntry Bipyridine = OWNER.material("bipyridine", b -> b
            .fluid()
            .color(0x3fa5bf)
            .secondaryColor(0x2d3c2e)
            .iconSet(DULL)
            .formula("C10H8N2"));

    public static final MaterialRegistryEntry Isobutylene = OWNER.material("isobutylene",
            b -> b.gas().color(0xc1a87e).components(Carbon, 4, Hydrogen, 8));

    public static final MaterialRegistryEntry Diisobutylphosphine = OWNER.material("diisobutylphosphine",
            b -> b.liquid().color(0x78af4d).formula("(C4H9)2PH"));

    public static final MaterialRegistryEntry PropyleneOxide = OWNER.material("propylene_oxide",
            b -> b.liquid().color(0xd87470).formula("C3H6O"));

    public static final MaterialRegistryEntry PropyleneGlycol = OWNER.material("propylene_glycol",
            b -> b.liquid().color(0xc385a4).formula("C3H8O2"));

    public static final MaterialRegistryEntry LacticAcid = OWNER.material("lactic_acid",
            b -> b.liquid().color(0xfffadd).formula("C3H6O3"));
}
