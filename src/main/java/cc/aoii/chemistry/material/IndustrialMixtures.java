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

public final class IndustrialMixtures {
    private IndustrialMixtures() {}
    static void register() {}

    public static final MaterialRegistryEntry LanthanoidsMix1 = OWNER.material("lanthanoids_mix_1", b -> b
            .dust()
            .color(0xef1133)
            .components(Lanthanum, 1, Cerium, 1, Praseodymium, 1, Neodymium, 1, Promethium, 1,
                        Samarium, 1, Europium, 1, Gadolinium, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LanthanoidsMix2 = OWNER.material("lanthanoids_mix_2", b -> b
            .dust()
            .color(0xef1133)
            .components(Terbium, 1, Dysprosium, 1, Holmium, 1, Erbium, 1, Thulium, 1,
                        Ytterbium, 1, Lutetium, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ActinoidsMix1 = OWNER.material("actinoids_mix_1", b -> b
            .dust()
            .color(0x80eb33)
            .components(Actinium, 1, Thorium, 1, Protactinium, 1, Uranium238, 1, Neptunium, 1,
                        Plutonium239, 1, Americium, 1, Curium, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ActinoidsMix2 = OWNER.material("actinoids_mix_2", b -> b
            .dust()
            .color(0x80eb33)
            .components(Berkelium, 1, Californium, 1, Einsteinium, 1, Fermium, 1, Mendelevium, 1,
                        Nobelium, 1, Lawrencium, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ActinoidsMix = OWNER.material("actinoids_mix", b -> b
            .dust()
            .color(0x72d22e)
            .components(IndustrialMixtures.ActinoidsMix1, 1, IndustrialMixtures.ActinoidsMix2, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AlkalineMix = OWNER.material("alkaline_mix", b -> b
            .dust()
            .color(0xdd186b)
            .components(Lithium, 1, Sodium, 1, Potassium, 1, Rubidium, 1, Caesium, 1,
                        Francium, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AlkalineEarthMix = OWNER.material("alkaline_earth_mix", b -> b
            .dust()
            .color(0xc1155e)
            .components(Beryllium, 1, Magnesium, 1, Calcium, 1, Strontium, 1, Barium, 1,
                        Radium, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TransitionMix1 = OWNER.material("transition_mix_1", b -> b
            .dust()
            .color(0xa19e9d)
            .components(Titanium, 1, Vanadium, 1, Chromium, 1, Manganese, 1, Iron, 1, Cobalt, 1,
                        Nickel, 1, Copper, 1, Zinc, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TransitionMix2 = OWNER.material("transition_mix_2", b -> b
            .dust()
            .color(0x908d8c)
            .components(Zirconium, 1, Niobium, 1, Molybdenum, 1, Technetium, 1, Ruthenium, 1,
                        Rhodium, 1, Palladium, 1, Silver, 1, Cadmium, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TransitionMix3 = OWNER.material("transition_mix_3", b -> b
            .dust()
            .color(0x838180)
            .components(Hafnium, 1, Tantalum, 1, Tungsten, 1, Rhenium, 1, Osmium, 1, Iridium, 1,
                        Platinum, 1, Gold, 1, Mercury, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PoorMix = OWNER.material("poor_mix", b -> b
            .dust()
            .color(0x916d12)
            .components(Aluminium, 1, Gallium, 1, Indium, 1, Tin, 1, Thallium, 1, Lead, 1,
                        Bismuth, 1, Polonium, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry MetalloidMix = OWNER.material("metalloid_mix", b -> b
            .dust()
            .color(0x916d12)
            .components(Boron, 1, Silicon, 1, Germanium, 1, Arsenic, 1, Antimony, 1,
                        Tellurium, 1, Astatine, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry NotFoundMix = OWNER.material("not_found_mix", b -> b
            .fluid()
            .color(0x1e0ebe)
            .components(Hydrogen, 1, Carbon, 1, Nitrogen, 1, Oxygen, 1, Fluorine, 1,
                        Phosphorus, 1, Sulfur, 1, Chlorine, 1, Selenium, 1, Bromine, 1,
                        Iodine, 1)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry GermaniumContainingPrecipitate = OWNER.material("germanium_containing_precipitate", b -> b
            .dust()
            .color(0x666699)
            .components(Germanium, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry GermaniumAsh = OWNER.material("germanium_ash", b -> b
            .dust()
            .color(0x706699)
            .components(Germanium, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry GoldDepletedMolybdenite = OWNER.material("gold_depleted_molybdenite", b -> b
            .dust()
            .color(0x757587)
            .components(Molybdenum, 1, Sulfur, 2)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry MolybdenumConcentrate = OWNER.material("molybdenum_concentrate", b -> b
            .dust()
            .color(0x47443e)
            .components(Molybdenum, 1, Sulfur, 2, Concrete, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry RareEarthOxide = OWNER.material("rare_earth_oxide", b -> b
            .dust()
            .color(0x808000)
            .components(Concrete, 1, Oxygen, 1)
            .iconSet(BRIGHT)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry NaquadahContainRareEarth = OWNER.material("naquadah_contain_rare_earth", b -> b
            .dust()
            .color(0xffd700)
            .iconSet(DULL)
            .formula("?", false));

    public static final MaterialRegistryEntry NaquadahContainRareEarthFluoride = OWNER.material("naquadah_contain_rare_earth_fluoride", b -> b
            .dust()
            .color(0xb3b300)
            .components(Concrete, 1, Fluorine, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry MetalResidue = OWNER.material("metal_residue", b -> b
            .dust()
            .color(0x652118)
            .iconSet(DULL)
            .formula("?", false));

    public static final MaterialRegistryEntry MolybdenumFlue = OWNER.material("molybdenum_flue", b -> b
            .gas()
            .color(0x4b626f)
            .components(Sulfur, 2, Concrete, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry TitaniumNanotubePrecursor = OWNER.material("titanium_nanotube_precursor", b -> b
            .dust()
            .color(0x808080)
            .components(Titanium, 1, Hydrogen, 4, Oxygen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry QuantumDots = OWNER.material("quantum_dots", b -> b
            .fluid()
            .color(0xda0000)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RadonCrackedEnrichedAquadah = OWNER.material("radon_cracked_enriched_aquadah", b -> b
            .fluid()
            .color(0x424d4b)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Xenoxene = OWNER.material("xenoxene", b -> b
            .fluid()
            .color(0x5c5a58)
            .iconSet(BRIGHT)
            .formula("?", false));

    public static final MaterialRegistryEntry XenoxeneCrystal = OWNER.material("xenoxene_crystal", b -> b
            .dust()
            .color(0x5c5a58)
            .iconSet(BRIGHT)
            .formula("?", false));

    public static final MaterialRegistryEntry XenoxeneMixture = OWNER.material("xenoxene_mixture", b -> b
            .fluid()
            .color(0x5c7a58)
            .iconSet(BRIGHT)
            .formula("?", false));

    public static final MaterialRegistryEntry EnrichedXenoxene = OWNER.material("enriched_xenoxene", b -> b
            .fluid()
            .color(0x5c5a58)
            .iconSet(DULL)
            .formula("?", false));

    public static final MaterialRegistryEntry PurifiedXenoxene = OWNER.material("purified_xenoxene", b -> b
            .fluid()
            .color(0x5c7a58)
            .iconSet(DULL)
            .formula("?", false));

    public static final MaterialRegistryEntry DilutedXenoxene = OWNER.material("dilutedxenoxene", b -> b
            .fluid()
            .color(0x8b8784)
            .iconSet(BRIGHT)
            .formula("?", false));

    public static final MaterialRegistryEntry BiomediumRaw = OWNER.material("biomediumraw", b -> b
            .fluid()
            .color(0x42641f)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BiohmediumSterilized = OWNER.material("biohmediumsterilized", b -> b
            .fluid()
            .color(0x72b125)
            .iconSet(DULL));

    public static final MaterialRegistryEntry UnknownNutrientAgar = OWNER.material("unknownnutrientagar", b -> b
            .fluid()
            .color(0x916e00)
            .iconSet(DULL)
            .formula("?", false));

    public static final MaterialRegistryEntry SeaweedBroth = OWNER.material("seaweedbroth", b -> b
            .fluid()
            .color(0x2c9400)
            .iconSet(DULL)
            .formula("?", false));

    public static final MaterialRegistryEntry DiphenylmethanediisocyanateMixture = OWNER.material("diphenylmethanediisocyanatemixture", b -> b
            .fluid()
            .color(0x94851d)
            .iconSet(DULL));

    public static final MaterialRegistryEntry DiaminodiphenylmethanMixture = OWNER.material("diaminodiphenylmethanmixture", b -> b
            .fluid()
            .color(0x94851d)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PCBs = OWNER.material("pcbs", b -> b
            .fluid()
            .color(0x758a61)
            .components(Carbon, 80, Hydrogen, 21, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Photoresist = OWNER.material("photoresist", b -> b
            .fluid()
            .color(0x2f4f4f)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry EuvPhotoresist = OWNER.material("euv_photoresist", b -> b
            .fluid()
            .color(0x4b0082)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry GammaRaysPhotoresist = OWNER.material("gamma_rays_photoresist", b -> b
            .fluid()
            .color(0x556b2f)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry PolycyclicAromaticMixture = OWNER.material("polycyclic_aromatic_mixture", b -> b
            .dust()
            .color(0x8f7718)
            .components(Carbon, 18, Hydrogen, 12)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry HotSodiumPotassium = OWNER.material("hot_sodium_potassium", b -> b
            .fluid()
            .color(0x64fcb4)
            .components(Sodium, 1, Potassium, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(SAND));

    public static final MaterialRegistryEntry SupercriticalSodiumPotassium = OWNER.material("supercritical_sodium_potassium", b -> b
            .fluid()
            .color(0x64fcb4)
            .components(Sodium, 1, Potassium, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(LAPIS));

    public static final MaterialRegistryEntry SilicaGelBase = OWNER.material("silica_gel_base", b -> b
            .fluid()
            .color(0x39967a)
            .iconSet(DULL));

    public static final MaterialRegistryEntry AlmandineFront = OWNER.material("almandine_front", b -> b
            .fluid()
            .components(Almandine, 1)
            .color(0xb22222)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry ChalcopyriteFront = OWNER.material("chalcopyrite_front", b -> b
            .fluid()
            .components(Chalcopyrite, 1)
            .color(0xcdaa7d)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry GrossularFront = OWNER.material("grossular_front", b -> b
            .fluid()
            .components(Grossular, 1)
            .color(0xd2691e)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry MonaziteFront = OWNER.material("monazite_front", b -> b
            .fluid()
            .components(Monazite, 1)
            .color(0x838b83)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry NickelFront = OWNER.material("nickel_front", b -> b
            .fluid()
            .components(Nickel, 1)
            .color(0xc1cdcd)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry PlatinumFront = OWNER.material("platinum_front", b -> b
            .fluid()
            .components(Platinum, 1)
            .color(0xcdc9a5)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry PyropeFront = OWNER.material("pyrope_front", b -> b
            .fluid()
            .components(Pyrope, 1)
            .color(0x8b0000)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry RedstoneFront = OWNER.material("redstone_front", b -> b
            .fluid()
            .components(Redstone, 1)
            .color(0xee0000)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry SpessartineFront = OWNER.material("spessartine_front", b -> b
            .fluid()
            .components(Spessartine, 1)
            .color(0xee5c42)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry SphaleriteFront = OWNER.material("sphalerite_front", b -> b
            .fluid()
            .components(Sphalerite, 1)
            .color(0xeee9e9)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry PentlanditeFront = OWNER.material("pentlandite_front", b -> b
            .fluid()
            .components(Pentlandite, 1)
            .color(0xcdaa7d)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry EnrichedNaquadahFront = OWNER.material("enriched_naquadah_front", b -> b
            .fluid()
            .components(NaquadahEnriched, 1)
            .color(0x58d00f)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry MetalCompoundParticleFront = OWNER.material("metal_compound_particle_front", b -> b
            .fluid()
            .color(0xc6d6e6)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(FLUID));

    public static final MaterialRegistryEntry ZeoliteSievingPellets = OWNER.material("zeolite_sieving_pellets", b -> b
            .dust()
            .color(0x4d3e9f)
            .iconSet(DULL));

    public static final MaterialRegistryEntry WetZeoliteSievingPellets = OWNER.material("wet_zeolite_sieving_pellets", b -> b
            .dust()
            .color(0x1d173c)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PlatinumSlag = OWNER.material("platinum_slag", b -> b
            .dust()
            .color(0x343318).iconSet(DULL)
            .formula("IrOsRhRu??", false));

    public static final MaterialRegistryEntry LeachResidue = OWNER.material("leach_residue", b -> b
            .dust()
            .color(0x644629).iconSet(DULL)
            .formula("IrOsRhRu?", false));

    public static final MaterialRegistryEntry RoughlyRhodiumMetal = OWNER.material("roughly_rhodium_metal", b -> b
            .dust()
            .color(0x594c1a).iconSet(SAND)
            .formula("?Rh?", false));

    public static final MaterialRegistryEntry ReprecipitatedRhodium = OWNER.material("reprecipitated_rhodium", b -> b
            .dust()
            .color(0xd40849).iconSet(SAND)
            .flags(DISABLE_DECOMPOSITION)
            .components(Rhodium, 1, Nitrogen, 1, Hydrogen, 4));

    public static final MaterialRegistryEntry RhodiumFilterCake = OWNER.material("rhodium_filter_cake", b -> b
            .dust()
            .color(0x87350c).iconSet(ROUGH)
            .formula("?Rh?", false));

    public static final MaterialRegistryEntry WaterAgarMix = OWNER.material("water_agar_mix", b -> b
            .fluid()
            .color(0x88ffc0));

    public static final MaterialRegistryEntry CesiumCarboranePrecursor = OWNER.material("cesium_carborane_precursor", b -> b
            .dust()
            .color(0xba5c69).iconSet(DULL)
            .formula("CsB10H12CN(CH3)3Cl"));

    public static final MaterialRegistryEntry StoneDustResidue = OWNER.material("stone_dust_residue", b -> b
            .dust()
            .color(0x585858).iconSet(DULL));

    public static final MaterialRegistryEntry MoltenCalciumSalts = OWNER.material("molten_calcium_salts", b -> b
            .fluid()
            .color(0x7f478b)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RedMud = OWNER.material("red_mud", b -> b
            .fluid()
            .color(0x972903).iconSet(LIMPID)
            .formula("HCl?", false));

    public static final MaterialRegistryEntry NeutralisedRedMud = OWNER.material("neutralised_red_mud", b -> b
            .fluid()
            .color(0x972903).iconSet(LIMPID)
            .formula("Fe??", false));

    public static final MaterialRegistryEntry UltraLowViscosityIonicCarrier = OWNER.material("ultra_low_viscosity_ionic_carrier", b -> b
            .liquid(new FluidBuilder().temperature(7000))
            .color(0x3c8d4f).iconSet(LIMPID));

    public static final MaterialRegistryEntry RedSlurry = OWNER.material("red_slurry", b -> b
            .fluid()
            .color(0x982902).iconSet(LIMPID)
            .formula("TiO2?"));

    public static final MaterialRegistryEntry OxidizedResidualSolution = OWNER.material("oxidized_residual_solution", b -> b
            .fluid()
            .color(0x2cd3cb).iconSet(LIMPID));

    public static final MaterialRegistryEntry UltraacidicResidueSolution = OWNER.material("ultraacidic_residue_solution", b -> b
            .fluid()
            .color(0x848c9a).iconSet(LIMPID));

    public static final MaterialRegistryEntry DustyLiquidHeliumIII = OWNER.material("dusty_liquid_helium_iii", b -> b
            .fluid()
            .components(Concrete, 1, Helium3, 1)
            .color(0x774060).iconSet(LIMPID)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry CoolantLiquid = OWNER.material("coolant_liquid", b -> b
            .fluid()
            .color(0x4B59FF)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry CoalSlurry = OWNER.material("coal_slurry", b -> b
            .fluid()
            .color(0x3E3C3A)
            .iconSet(DULL));

    public static final MaterialRegistryEntry WaterGas = OWNER.material("water_gas", b -> b
            .gas()
            .color(0x5D5B57)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PickledElectronicGradeSilicon = OWNER.material("pickled_electronic_grade_silicon", b -> b
            .dust()
            .color(0x414151)
            .components(Silicon, 1)
            .iconSet(SAND)
            .flags(DISABLE_DECOMPOSITION)
            .formula("Si(N6)"));

    public static final MaterialRegistryEntry HighPuritySilica = OWNER.material("high_purity_silica", b -> b
            .dust()
            .color(0xffffff)
            .iconSet(METALLIC)
            .components(Silicon, 1, Oxygen, 2)
            .iconSet(METALLIC)
            .flags(DISABLE_DECOMPOSITION)
            .formula("SiO2"));

    public static final MaterialRegistryEntry AlgaeExtract = OWNER.material("algae_extract", b -> b
            .dust()
            .color(0xA3CA00)
            .iconSet(DULL));

    public static final MaterialRegistryEntry WellMixedYbcOxides = OWNER.material("well_mixed_ybc_oxides", b -> b
            .dust()
            .color(0x283301)
            .iconSet(DULL)
            .formula("YBa2Cu3O6"));

    public static final MaterialRegistryEntry AsphaltOilSlag = OWNER.material("asphalt_oil_slag", b -> b
            .dust()
            .color(0x1f211d)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry BleachingStone = OWNER.material("bleaching_stone", b -> b
            .dust()
            .color(0x88e3eb)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry CalciumSulfateStone = OWNER.material("calcium_sulfate_stone", b -> b
            .dust()
            .color(0xEba88d)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry AcidicOxidizedMudSlag = OWNER.material("acidic_oxidized_mud_slag", b -> b
            .dust()
            .color(0xc8d467)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry FluorideContainingSlagMud = OWNER.material("fluoride_containing_slag_mud", b -> b
            .dust()
            .color(0x88e3eb)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry RadioactiveWasteMud = OWNER.material("radioactive_waste_mud", b -> b
            .dust()
            .color(0xaf88e3)
            .iconSet(DULL)
            .flags(FLUID_TIER_EXCLUSIVE));

    public static final MaterialRegistryEntry NickelTetracarbonyl = OWNER.material("nickel_tetracarbonyl", b -> b
            .liquid()
            .color(0xa4E6A6)
            .iconSet(DULL)
            .formula("Ni(CO)4"));

    public static final MaterialRegistryEntry HydrogenSaturatedNickelTetracarbonyl = OWNER.material("hydrogen_saturated_nickel_tetracarbonyl", b -> b
            .liquid().dust()
            .color(0x8ad6c6)
            .iconSet(DULL)
            .formula("H2Ni(CO)4"));

    public static final MaterialRegistryEntry PhototuningAgent = OWNER.material("phototuning_agent", b -> b
            .fluid()
            .color(0xefe8ef)
            .secondaryColor(0x2d3c2e)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SuperP = OWNER.material("super_p",
            b -> b.dust().color(0x262932).formula("C"));

    public static final MaterialRegistryEntry AcetyleneBlack = OWNER.material("acetylene_black",
            b -> b.dust().color(0x181925).formula("C"));

    public static final MaterialRegistryEntry SOGraphite = OWNER.material("so_graphite",
            b -> b.dust().color(0x707886).formula("C"));

    public static final MaterialRegistryEntry CrudeDiisobutylphosphine = OWNER.material("crude_diisobutylphosphine",
            b -> b.liquid().color(0x727948));

    public static final MaterialRegistryEntry GTOExclusiveColaLacticAcid =
            OWNER.material("gto_exclusive_cola_lactic_acid",
            b -> b.liquid().color(0xefe8d2).formula("C3H6O3"));

    public static final MaterialRegistryEntry GoldenAppleFlavoring = OWNER.material("golden_apple_flavoring",
            b -> b.liquid().color(0xffcc79));
}
