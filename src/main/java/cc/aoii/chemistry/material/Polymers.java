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

public final class Polymers {
    private Polymers() {}
    static void register() {}

    public static final MaterialRegistryEntry Pedot = OWNER.material("pedot", b -> b
            .polymer()
            .fluid()
            .components(Carbon, 6, Hydrogen, 6, Oxygen, 2, Sulfur, 1)
            .color(0x5cef20)
            .iconSet(DULL)
            .flags(GENERATE_FOIL, DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry Polyimide = OWNER.material("polyimide", b -> b
            .fluid()
            .polymer()
            .components(Carbon, 22, Hydrogen, 12, Nitrogen, 2, Oxygen, 6)
            .flags(GENERATE_PLATE, DISABLE_DECOMPOSITION, GENERATE_ION_MEMBRANE)
            .color(0xff6730)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Polyetheretherketone = OWNER.material("polyetheretherketone", b -> b
            .polymer()
            .fluid()
            .components(Carbon, 20, Hydrogen, 12, Oxygen, 3)
            .color(0x33334d)
            .iconSet(DULL)
            .flags(GENERATE_FINE_WIRE));

    public static final MaterialRegistryEntry CarbonNanotubes = OWNER.material("carbon_nanotubes", b -> b
            .polymer()
            .fluid()
            .color(0x000000)
            .iconSet(DULL)
            .flags(GENERATE_FOIL, GENERATE_FINE_WIRE));

    public static final MaterialRegistryEntry TitaniumDioxideNanotubes = OWNER.material("titanium_dioxide_nanotubes", b -> b
            .polymer()
            .fluid()
            .color(0x491506)
            .secondaryColor(0x130101)
            .components(Titanium, 1, Oxygen, 2)
            .iconSet(DULL)
            .flags(GENERATE_FOIL, GENERATE_FINE_WIRE, GENERATE_CATALYST));

    public static final MaterialRegistryEntry FullerenePolymerMatrixPulp = OWNER.material("fullerene_polymer_matrix_pulp", b -> b
            .polymer()
            .fluid()
            .fluidPipeProperties(5000, 5000, true, true, true, true)
            .color(0x23221e)
            .iconSet(DULL)
            .flags(GENERATE_FOIL));

    public static final MaterialRegistryEntry Zylon = OWNER.material("zylon", b -> b
            .polymer()
            .fluid()
            .components(Carbon, 14, Hydrogen, 6, Nitrogen, 2, Oxygen, 2)
            .color(0xd2b800)
            .iconSet(DULL)
            .flags(GENERATE_FOIL));

    public static final MaterialRegistryEntry Kevlar = OWNER.material("kevlar", b -> b
            .polymer()
            .fluid()
            .color(0x9f9f53)
            .iconSet(DULL)
            .flags(GENERATE_FOIL, GENERATE_FIBER));

    public static final MaterialRegistryEntry Radox = OWNER.material("radox", b -> b
            .polymer()
            .fluid()
            .components(Carbon, 14, Osmium, 11, Oxygen, 7, Silver, 3, Concrete, 1, Water, 1)
            .color(0x680064)
            .iconSet(DULL)
            .flags(GENERATE_FOIL, DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry PreZylon = OWNER.material("pre_zylon", b -> b
            .dust()
            .color(0x562050)
            .components(Carbon, 20, Hydrogen, 22, Nitrogen, 2, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PalladiumFullereneMatrix = OWNER.material("palladium_fullerene_matrix", b -> b
            .dust()
            .color(0x96b4b4)
            .components(Palladium, 1, Carbon, 73, Hydrogen, 15, Nitrogen, 1, Iron, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(BRIGHT));

    public static final MaterialRegistryEntry Fullerene = OWNER.material("fullerene", b -> b
            .dust()
            .color(0x86c2b8)
            .components(Carbon, 60)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry UnfoldedFullerene = OWNER.material("unfolded_fullerene", b -> b
            .dust()
            .color(0x587f83)
            .components(Carbon, 60, Hydrogen, 30)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SeaborgiumDopedNanotubes = OWNER.material("seaborgium_doped_nanotubes", b -> b
            .fluid()
            .color(0x242473)
            .iconSet(DULL));

    public static final MaterialRegistryEntry LiquidCrystalKevlar = OWNER.material("liquidcrystalkevlar", b -> b
            .fluid()
            .color(0x9f9f50)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PolyurethaneResin = OWNER.material("polyurethaneresin", b -> b
            .fluid()
            .color(0x9a9a51)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SiliconOil = OWNER.material("siliconoil", b -> b
            .fluid()
            .color(0xadadad)
            .iconSet(DULL));

    public static final MaterialRegistryEntry BromoSuccinamide = OWNER.material("bromo_succinimide", b -> b
            .dust()
            .components(Carbon, 4, Hydrogen, 4, Bromine, 1, Nitrogen, 1, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x546a21)
            .iconSet(DULL));

    public static final MaterialRegistryEntry LanthanumEmbeddedFullerene = OWNER.material("lanthanum_embedded_fullerene", b -> b
            .dust()
            .color(0x91c100)
            .components(Lanthanum, 1, Polymers.Fullerene, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry LanthanumFullereneMix = OWNER.material("lanthanum_fullerene_mix", b -> b
            .dust()
            .color(0xd3bfec)
            .components(Lanthanum, 1, Polymers.UnfoldedFullerene, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry FullereneDopedNanotubes = OWNER.material("fullerene_doped_nanotubes", b -> b
            .fluid()
            .color(0x562356)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Photopolymer = OWNER.material("photopolymer", b -> b
            .fluid()
            .color(0x73445b)
            .components(Carbon, 149, Hydrogen, 97, Nitrogen, 10, Oxygen, 2, Titanium, 1,
                        Boron, 1, Fluorine, 20)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Polyurethane = OWNER.material("polyurethane", b -> b
            .fluid()
            .color(0xacf4bf)
            .components(Carbon, 17, Hydrogen, 16, Nitrogen, 2, Oxygen, 4)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry ViscoelasticPolyurethane = OWNER.material("viscoelastic_polyurethane", b -> b
            .fluid()
            .color(0xecfbec)
            .components(Polymers.Polyurethane, 1, OrganicCompounds.EthyleneGlycol, 1, Calcite, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ViscoelasticPolyurethaneFoam = OWNER.material("viscoelastic_polyurethane_foam", b -> b
            .fluid()
            .color(0xecfbec)
            .components(Polymers.ViscoelasticPolyurethane, 1, Air, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry GrapheneOxide = OWNER.material("graphene_oxide", b -> b
            .dust()
            .color(0x535353)
            .components(Carbon, 1, Oxygen, 2)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry GrapheneGelSuspension = OWNER.material("graphene_gel_suspension", b -> b
            .dust()
            .color(0x535353)
            .components(Carbon, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry DryGrapheneGel = OWNER.material("dry_graphene_gel", b -> b
            .dust()
            .color(0x202079)
            .components(Carbon, 1)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Paa = OWNER.material("paa", b -> b
            .fluid()
            .components(Carbon, 22, Hydrogen, 14, Nitrogen, 2, Oxygen, 7)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xead05e)
            .iconSet(DULL));

    public static final MaterialRegistryEntry Abs = OWNER.material("abs", b -> b
            .polymer()
            .fluid()
            .components(OrganicCompounds.Acrylonitrile, 1, Butadiene, 1, Styrene, 2)
            .color(0xE8E7E5)
            .iconSet(DULL)
            .flags(GENERATE_PLATE, DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AminatedFullerene = OWNER.material("aminated_fullerene", b -> b
            .fluid()
            .components(Carbon, 60, Hydrogen, 12, Nitrogen, 12)
            .flags(DISABLE_DECOMPOSITION)
            .color(0x3842f0)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry Azafullerene = OWNER.material("azafullerene", b -> b
            .gas()
            .components(Carbon, 60, Hydrogen, 12, Nitrogen, 12)
            .flags(DISABLE_DECOMPOSITION)
            .color(0xb3a500)
            .iconSet(LIMPID));

    public static final MaterialRegistryEntry DyeCarrierResin = OWNER.material("dye_carrier_resin", b -> b
            .fluid()
            .color(0xb8b8b8).iconSet(DULL));

    public static final MaterialRegistryEntry Polyvinylpyrrolidone = OWNER.material("polyvinylpyrrolidone", b -> b
            .fluid()
            .color(0xe0f2cf).iconSet(LIMPID)
            .formula("(C6H9NO)n"));

    public static final MaterialRegistryEntry PolyDopamine = OWNER.material("poly_dopamine", b -> b
            .polymer()
            .fluid()
            .flags(GENERATE_FOIL, GENERATE_PLATE)
            .color(0x0d7f0d).iconSet(DULL)
            .formula("(C8H11NO2)n"));

    public static final MaterialRegistryEntry SulfonatedPolyAryleneEtherSulfoneRandomCopolymer = OWNER.material("sulfonated_poly_arylene_ether_sulfone_random_copolymer", b -> b
            .dust()
            .color(0x7f7f7f).iconSet(DULL)
            .formula("(C18H12O3S)n"));

    public static final MaterialRegistryEntry Polyacrylonitrile = OWNER.material("polyacrylonitrile", b -> b
            .polymer().fluid()
            .flags(GENERATE_FOIL, GENERATE_PLATE)
            .color(0x8f8d3c).iconSet(DULL)
            .formula("(C3H3N)n"));

    public static final MaterialRegistryEntry PolousPolyolefinSulfonate = OWNER.material("polous_polyolefin_sulfonate", b -> b
            .polymer()
            .flags(GENERATE_FOIL, GENERATE_PLATE)
            .flags(GENERATE_ION_MEMBRANE)
            .color(0xffff00).iconSet(DULL)
            .formula("C3H6SO3Na"));

    public static final MaterialRegistryEntry PerfluorosulfonicAcidPolytetrafluoroethyleneCopolymer = OWNER.material("perfluorosulfonic_acid_polytetrafluoroethylene_copolymer", b -> b
            .polymer()
            .flags(GENERATE_FOIL, GENERATE_PLATE)
            .flags(GENERATE_ION_MEMBRANE)
            .color(0xfd0ddf).iconSet(DULL)
            .formula("(C2F4)n(CF2SO3H)m"));

    public static final MaterialRegistryEntry CeOxPolyDopamineReinforcedPolytetrafluoroethylene = OWNER.material("ce_ox_poly_dopamine_reinforced_polytetrafluoroethylene", b -> b
            .polymer()
            .flags(GENERATE_FOIL, GENERATE_PLATE)
            .flags(GENERATE_ION_MEMBRANE)
            .color(0x0d7f7f).iconSet(DULL)
            .formula("(C2F4)n(C8H11NO2)mCeOx"));

    public static final MaterialRegistryEntry NanocrackRegulatedSelfHumidifyingCompositeMaterial = OWNER.material("nanocrack_regulated_self_humidifying_composite_material", b -> b
            .polymer()
            .flags(GENERATE_FOIL, GENERATE_PLATE)
            .flags(GENERATE_ION_MEMBRANE)
            .color(0x0d7f0d).iconSet(DULL)
            .formula("(C2F4)n(C8H11NO2)mCeOx?"));

    public static final MaterialRegistryEntry PhenolicResin = OWNER.material("phenolic_resin", b -> b
            .fluid()
            .color(0x7F4503)
            .iconSet(DULL));

    public static final MaterialRegistryEntry SDBHICResin = OWNER.material("sdbhic_resin", b -> b
            .dust().polymer()
            .color(0xC38CC1)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_LONG_ROD, GENERATE_FOIL, GENERATE_PLATE)
            .formula("(C8H8)m(C10H10)n"));

    public static final MaterialRegistryEntry PolyvinylAlcohol = OWNER.material("polyvinyl_alcohol", b -> b
            .dust().polymer()
            .color(0x9c7a34)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_LONG_ROD, GENERATE_FOIL, GENERATE_PLATE)
            .formula("(C2H3OH)n"));

    public static final MaterialRegistryEntry Polyacrylamide = OWNER.material("polyacrylamide", b -> b
            .dust().polymer()
            .color(0xa20c6e)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_LONG_ROD, GENERATE_FOIL, GENERATE_PLATE)
            .formula("(C3H5NO)n"));

    public static final MaterialRegistryEntry MetallochaperoneBiomaterial = OWNER.material("metallochaperone_biomaterial", b -> b
            .dust().polymer()
            .color(0xde4cc8)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_LONG_ROD, GENERATE_FOIL, GENERATE_PLATE));

    public static final MaterialRegistryEntry Polypyrrole = OWNER.material("polypyrrole", b -> b
            .dust().polymer().fluid()
            .color(0x2d1578)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_LONG_ROD, GENERATE_FOIL, GENERATE_PLATE)
            .formula("(C4H5N)n"));

    public static final MaterialRegistryEntry BPDCNiPPYHydrogel = OWNER.material("bpdc_ni_ppy_hydrogel", b -> b
            .dust().polymer()
            .color(0x42ef91)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_LONG_ROD, GENERATE_FOIL, GENERATE_PLATE));

    public static final MaterialRegistryEntry PreformedBoronOxygenFramework = OWNER.material("preformed_boron_oxygen_framework", b -> b
            .dust()
            .color(0x59c874)
            .iconSet(DULL)
            .formula("(B)m(O)n"));

    public static final MaterialRegistryEntry BoronOxygenFramework = OWNER.material("boron_oxygen_framework", b -> b
            .dust().polymer()
            .color(0x59c874)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_LONG_ROD, GENERATE_FOIL, GENERATE_PLATE)
            .formula("(B)m(O)n"));

    public static final MaterialRegistryEntry SulfonatedPolyetherEtherKetone = OWNER.material("sulfonated_polyether_ether_ketone", b -> b
            .dust().polymer().fluid()
            .color(0xbdea4b)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_LONG_ROD, GENERATE_FOIL, GENERATE_PLATE)
            .formula("(C19H12O5S)n"));

    public static final MaterialRegistryEntry Polysulfone = OWNER.material("polysulfone", b -> b
            .dust().polymer()
            .color(0x787041)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_FOIL, GENERATE_PLATE)
            .formula("(C6H4SO2)n"));

    public static final MaterialRegistryEntry PolyvinylideneFluoride = OWNER.material("polyvinylidene_fluoride", b -> b
            .dust().polymer()
            .color(0x100c00)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_FOIL, GENERATE_PLATE)
            .formula("(C2H2F2)n"));

    public static final MaterialRegistryEntry PolysulfonePolyvinylpyrrolidoneBlend = OWNER.material("polysulfone_polyvinylpyrrolidone_blend", b -> b
            .dust().polymer()
            .color(0xe78fb3)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_FOIL, GENERATE_PLATE)
            .formula("(C6H4SO2)n(C6H9NO)m"));

    public static final MaterialRegistryEntry PolyacrylicAcid = OWNER.material("polyacrylic_acid", b -> b
            .polymer().dust()
            .color(0x8f1952)
            .iconSet(DULL)
            .flags(GENERATE_ION_MEMBRANE, GENERATE_FOIL, GENERATE_PLATE)
            .formula("(C3H4O2)n"));

    public static final MaterialRegistryEntry Chitosan = OWNER.material("chitosan", b -> b
            .fluid()
            .color(0x96990E)
            .iconSet(DULL)
            .formula("?"));

    public static final MaterialRegistryEntry Chitin = OWNER.material("chitin", b -> b
            .fluid()
            .color(0x998422)
            .iconSet(DULL)
            .formula("?"));

    public static final MaterialRegistryEntry Polystyrene = OWNER.material("polystyrene", b -> b
            .polymer(1)
            .liquid(new FluidBuilder().temperature(240))
            .flags(GENERATE_FOIL)
            .color(0xc6c6c6)
            .formula("(C₈H₈)n", false));

    public static final MaterialRegistryEntry PrussianBlueCopperINanotubes = OWNER.material("prussian_blue_copper_i_nanotubes", b -> b
            .dust()
            .color(0x3a373b)
            .secondaryColor(0x59565a)
            .iconSet(DULL)
            .flags(GENERATE_SMALL_DUST, GENERATE_TINY_DUST, DISABLE_DECOMPOSITION)
            .components(Copper, 2, Oxygen, 1, PrussianBlue, 1));

    public static final MaterialRegistryEntry BisCyclopentadienylHafniumOxide = OWNER.material("bis_cyclopentadienyl_hafnium_oxide", b -> b
            .dust()
            .color(0x1f281f)
            .secondaryColor(0x2d3c2e)
            .iconSet(DULL)
            .flags(GENERATE_SMALL_DUST, GENERATE_TINY_DUST, DISABLE_DECOMPOSITION, GENERATE_CATALYST)
            .formula("(Cp2Hf)2O2"));

    public static final MaterialRegistryEntry PolyVinylBpyRheniumCarbonylHexafluorophosphate = OWNER.material("poly_vinyl_bpy_rhenium_carbonyl_hexafluorophosphate", b -> b
            .dust().polymer()
            .color(0x262631)
            .secondaryColor(0x3b3b46)
            .iconSet(DULL)
            .flags(GENERATE_FOIL)
            .formula("[(vbpy)Re(CO)3]PF6"));

    public static final MaterialRegistryEntry PolypropyleneGlycol425 = OWNER.material("polypropylene_glycol_425",
            b -> b.liquid().color(0xc8ba71).formula("HO(C3H6O)nH (n ≈ 7)"));
}
