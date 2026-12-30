// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Dedicated large charges. Losses balance the charge without occupying an output slot. */
final class LargeReactorFinishing {
    static final Species RHENIUM_COMPLEX =
            salt("rhenium_hassium_thallium_isophtaloylbisdiethylthiourea_hexaf", 125, "ReHsTlC60PN12H84S6O12F6");
    private static final Species ACETYLACETONATE = reagent("acetylacetonate", "C5H8O2");
    private static final Species ACETYLENE = reagent("acetylene", "C2H2");
    private static final Species ALUMINIUM_CHLORIDE = salt("aluminium_chloride", 4, "AlCl3");
    private static final Species BENZOYL_PEROXIDE = salt("benzoyl_peroxide", 28, "C14H10O4");
    private static final Species CESIUM_CARBORANE = salt("cesium_carborane", 25, "CsCB11H12");
    private static final Species CESIUM_CARBORANE_PRECURSOR =
            salt("cesium_carborane_precursor", 38, "CsB10H21C4NCl");
    private static final Species DECABORANE = salt("decaborane", 24, "B10H14");
    private static final Species DIBENZYLTETRAACETYLHEXAAZAISOWURTZITANE =
            salt("dibenzyltetraacetylhexaazaisowurtzitane", 70, "C28H32N6O4");
    private static final Species DIBROMOACROLEIN = reagent("dibromoacrolein", "C2H2Br2O2");
    private static final Species DIETOXYTHIOPHENE = reagent("dietoxythiophene", "C8H12O2S");
    private static final Species FULLERENE = salt("fullerene", 1, "C60");
    private static final Species HYDROBROMIC_ACID = reagent("hydrobromic_acid", "BrH");
    private static final Species ISOPHTHALOYLBIS = reagent("isophthaloylbis", "C18H26N4O2S2");
    private static final Species LIQUID_AMMONIA =
            Species.of("gregtech_chemistry:liquid_ammonia", LIQUID, 125, "H3N");
    private static final Species LITHIUM_BIS_TRIFLUOROMETHANESULFONYLIMIDE =
            salt("lithium_bis_trifluoromethanesulfonylimide", 16, "C2F6LiNO4S2");
    private static final Species PALLADIUM_FULLERENE_MATRIX = salt("palladium_fullerene_matrix", 91, "C73FeH15NPd");
    private static final Species PERBROMOTHIOPHENE = reagent("perbromothiophene", "C4Br4S");
    private static final Species PHOSGENE = reagent("phosgene", "CCl2O");
    private static final Species RHENIUM_PENTACARBONYL_CHLORIDE =
            salt("rhenium_pentacarbonyl_chloride", 12, "C5ClO5Re");
    private static final Species SODIUM_HYDRIDE = salt("sodium_hydride", 2, "HNa");
    private static final Species SODIUM_HYPOCHLORITE = salt("sodium_hypochlorite", 3, "ClNaO");
    private static final Species SODIUM_MOLYBDATE = salt("sodium_molybdate", 7, "Na2MoO4");
    private static final Species SODIUM_OXIDE = salt("sodium_oxide", 3, "Na2O");
    private static final Species TEREPHTHALOYL_CHLORIDE = salt("terephthaloyl_chloride", 16, "C8H4Cl2O2");
    private static final Species TERTBUTHYLCARBONYLAZIDE = reagent("tertbuthylcarbonylazide", "C5H9N3O2");
    private static final Species TETRAMETHYLPIPERIDINE = reagent("tetramethylpiperidine", "C9H19N");
    private static final Species THIONYL_CHLORIDE = reagent("thionyl_chloride", "Cl2OS");
    private static final Species TRIMETHYLCHLOROSILANE = reagent("trimethylchlorosilane", "C3ClH9Si");
    private static final Species BLACKLIGHT = Species.item("gtceu:blacklight");
    private static final Species BROMINE = liquid("bromine", "Br");
    private static final Species COPPER_SUPPORT = Species.stream("gtceu:copper", CATALYST);
    private static final Species FERROSILITE_SUPPORT = Species.stream("gtceu:ferrosilite", CATALYST);
    private static final Species IODINE = dust("iodine", 1, "I");
    private static final Species PALLADIUM_SUPPORT = Species.stream("gtceu:palladium", CATALYST);
    private static final Species PLATINUM = dust("platinum", 1, "Pt");
    private static final Species POTASSIUM = dust("potassium", 1, "K");

    private LargeReactorFinishing() {}

    static void register(ReactionCatalog.Builder catalog) {
        catalog.add("finishing/acac", RULE,
                new Equation(
                        amounts(SODIUM_HYDRIDE.amount(2), reagent("acetyl_chloride", "C2ClH3O").amount(1000),
                                ACETONE.amount(1000)),
                        amounts(SALT.amount(2), ACETYLACETONATE.amount(1000), HYDROGEN.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "acac", 100, 122));
        // Each isolated complex dust carries one aluminium atom and three ligands.
        catalog.add("finishing/aluminum_acetylacetonate_dust", RULE,
                new Equation(
                        amounts(ALUMINIUM_CHLORIDE.amount(8), ACETYLACETONATE.amount(6000)),
                        amounts(salt("aluminum_acetylacetonate", 1, "AlC15H21O6").amount(2),
                                HYDROCHLORIC_ACID.amount(6000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "aluminum_acetylacetonate_dust", 100, 122));
        catalog.add("finishing/aminated_fullerene", RULE,
                new Equation(
                        amounts(FULLERENE.amount(1), CARBON_MONOXIDE.amount(4000), WATER.amount(8000),
                                TERTBUTHYLCARBONYLAZIDE.amount(4000)),
                        amounts(reagent("aminated_fullerene", "C60H12N12").amount(1000),
                                CARBON_DIOXIDE.amount(8000), reagent("tert_butanol", "C4H10O").amount(4000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "aminated_fullerene", 120, 30720).inCleanroom());
        catalog.add("finishing/ammonia", RULE,
                new Equation(
                        amounts(LIQUID_AMMONIA.amount(750), TRIMETHYLCHLOROSILANE.amount(2000)),
                        amounts(AMMONIUM_CHLORIDE.amount(4), AMMONIA.amount(3000),
                                reagent("hexamethyldisilazane", "C6H19NSi2").amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "ammonia", 1200, 1200));
        // One of the 28 dusts meets the initiator specification. Return the acid, reject the rest.
        catalog.add("finishing/benzoyl_peroxide_dust", RULE,
                new Equation(
                        amounts(reagent("benzoic_anhydride", "C14H10O3").amount(2000),
                                HYDROGEN_PEROXIDE.amount(1000)),
                        amounts(BENZOYL_PEROXIDE.amount(1), reagent("benzoic_acid", "C7H6O2").amount(2000)),
                        amounts(BENZOYL_PEROXIDE.amount(27)), ""),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "benzoyl_peroxide_dust", 1400, 1403));
        catalog.add("finishing/bromodihydrothiine", RULE,
                new Equation(
                        amounts(salt("sodium_thiosulfate", 7, "Na2O3S2").amount(14), ETHANE.amount(1000),
                                CHLORINE.amount(2000), DIBROMOACROLEIN.amount(1000)),
                        amounts(SALT.amount(4), SODIUM_BISULFATE.amount(14),
                                reagent("bromodihydrothiine", "Br2C4H4S2").amount(1000), HYDROGEN.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "bromodihydrothiine", 400, 7680));
        catalog.supported("finishing/californium_trichloride_dust",
                new Equation(
                        amounts(dust("californium", 1, "Cf").amount(1), HYDROCHLORIC_ACID.amount(3000)),
                        amounts(salt("californium_trichloride", 4, "CfCl3").amount(4), HYDROGEN.amount(3000))),
                FERROSILITE_SUPPORT.amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "californium_trichloride_dust", 150, 7680));
        catalog.add("finishing/cesium_carborane_dust", RULE,
                new Equation(
                        amounts(CESIUM_CARBORANE_PRECURSOR.amount(38), SODIUM_HYDRIDE.amount(2),
                                reagent("borane_dimethyl_sulfide", "BC2H9S").amount(1000)),
                        amounts(CESIUM_CARBORANE.amount(25), SALT.amount(2),
                                reagent("trimethylamine", "C3H9N").amount(1000), HYDROGEN_SULFIDE.amount(1000),
                                METHANE.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "cesium_carborane_dust", 260, 480)
                        .using(reagent("tetrahydrofuran", "C4H8O").amount(1000)));
        catalog.add("finishing/cesium_carborane_precursor_dust", RULE,
                new Equation(
                        amounts(DECABORANE.amount(24), salt("caesium_hydroxide", 3, "CsHO").amount(3),
                                METHANOL.amount(3000), HYDROCHLORIC_ACID.amount(2000),
                                reagent("sodium_cyanide", "CNNa").amount(1000)),
                        amounts(CESIUM_CARBORANE_PRECURSOR.amount(38), SALT.amount(2), WATER.amount(4000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "cesium_carborane_precursor_dust", 240, 480)
                        .using(SULFURIC_ACID.amount(1000)));
        // Grade one part nitric and two parts hydrochloric per 3,000 mB of aqua regia.
        catalog.add("finishing/chloroplatinic_acid", RULE,
                new Equation(
                        amounts(PLATINUM.amount(1), AQUA_REGIA.amount(9000)),
                        amounts(reagent("chloroplatinic_acid", "Cl6H2Pt").amount(1000),
                                NITROGEN_DIOXIDE.amount(3000), WATER.amount(3000), HYDROGEN.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "chloroplatinic_acid", 512, 128));
        // One supported pair of copper sites yields a single dust charge.
        catalog.supported("finishing/copper_acetylide_dust",
                new Equation(
                        amounts(dust("copper", 1, "Cu").amount(2), ACETYLENE.amount(1000)),
                        amounts(salt("copper_acetylide", 1, "Cu2C2").amount(1), HYDROGEN.amount(2000))),
                Species.stream("gtceu:platinum", CATALYST).amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "copper_acetylide_dust", 512, 512));
        catalog.add("finishing/decaborane_dust", RULE,
                new Equation(
                        amounts(salt("sodium_borohydride", 6, "BH4Na").amount(54),
                                reagent("boron_trifluoride_acetate", "BC4F3H10O").amount(10000),
                                HYDROGEN_PEROXIDE.amount(2000), HYDROFLUORIC_ACID.amount(3000)),
                        amounts(DECABORANE.amount(24), salt("sodium_fluoride", 2, "FNa").amount(2),
                                salt("sodium_tetrafluoroborate", 6, "BF4Na").amount(48), WATER.amount(2000),
                                HYDROGEN.amount(25000), reagent("diethyl_ether", "C4H10O").amount(10000)),
                        amounts(dust("boron", 1, "B").amount(1), OXYGEN.amount(2000)), ""),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "decaborane_dust", 380, 1920));
        catalog.add("finishing/dibenzyltetraacetylhexaazaisowurtzitane_dust", RULE,
                new Equation(
                        amounts(salt("succinimidyl_acetate", 18, "C6H7NO4").amount(72),
                                salt("hexabenzylhexaazaisowurtzitane", 102, "C48H48N6").amount(102),
                                HYDROGEN.amount(8000)),
                        amounts(DIBENZYLTETRAACETYLHEXAAZAISOWURTZITANE.amount(70), TOLUENE.amount(6000),
                                CARBON_DIOXIDE.amount(2000), NITROGEN.amount(4000), WATER.amount(2000)),
                        amounts(OXYGEN.amount(6000)), ""),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dibenzyltetraacetylhexaazaisowurtzitane_dust", 120, 122880)
                        .inCleanroom()
                        .using(HYDROBROMIC_ACID.amount(10000)));
        // The feed contains no sodium. Return the process water without a caustic credit.
        catalog.add("finishing/dibromoacrolein", RULE,
                new Equation(
                        amounts(liquid("formic_acid", "CH2O2").amount(2000), WATER.amount(2000),
                                BROMINE.amount(2000)),
                        amounts(DIBROMOACROLEIN.amount(1000), HYDROGEN.amount(2000), WATER.amount(2000),
                                OXYGEN.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dibromoacrolein", 360, 7680));
        catalog.add("finishing/dichlorocyclooctadieneplatinium_dust", RULE,
                new Equation(
                        amounts(PLATINUM.amount(1), POTASSIUM.amount(2), NITRIC_ACID.amount(4000),
                                HYDROCHLORIC_ACID.amount(4000), reagent("cyclooctadiene", "C8H12").amount(1000)),
                        amounts(salt("dichlorocyclooctadieneplatinium", 23, "C8H12Cl2Pt").amount(23),
                                ROCK_SALT.amount(4), NITROGEN_DIOXIDE.amount(4000), WATER.amount(4000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dichlorocyclooctadieneplatinium_dust", 160, 491520)
                        .inCleanroom());
        catalog.add("finishing/dichlorodicyanobenzoquinone", RULE,
                new Equation(
                        amounts(gas("hydrogen_cyanide", "CHN").amount(2000), CHLORINE.amount(6000),
                                PHENOL.amount(1000), OXYGEN.amount(3000), WATER.amount(2000)),
                        amounts(DILUTED_HCL.amount(8000),
                                reagent("dichlorodicyanobenzoquinone", "C8Cl2N2O2").amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dichlorodicyanobenzoquinone", 250, 30720));
        catalog.supported("finishing/dichlorodiphenylsulfone",
                new Equation(
                        amounts(CHLOROBENZENE.amount(2000), THIONYL_CHLORIDE.amount(1000), OXYGEN.amount(1000)),
                        amounts(reagent("dichlorodiphenylsulfone", "C12H8Cl2O2S").amount(1000),
                                HYDROCHLORIC_ACID.amount(2000))),
                COPPER_SUPPORT.amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dichlorodiphenylsulfone", 1400, 1400));
        catalog.supported("finishing/dietoxythiophene",
                new Equation(
                        amounts(salt("sodium_ethylate", 9, "C2H5NaO").amount(18), PERBROMOTHIOPHENE.amount(1000),
                                ACETIC_ACID.amount(1000), WATER.amount(1000), OXYGEN.amount(1000)),
                        amounts(salt("sodium_bromide", 2, "NaBr").amount(4), DIETOXYTHIOPHENE.amount(1000),
                                HYDROBROMIC_ACID.amount(2000), CARBON_DIOXIDE.amount(2000), HYDROGEN.amount(2000))),
                Species.stream("gtceu:zinc", CATALYST).amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dietoxythiophene", 80, 480));
        catalog.supported("finishing/difluorodiphenylsulfone",
                new Equation(
                        amounts(reagent("fluoro_benzene", "C6FH5").amount(2000), THIONYL_CHLORIDE.amount(1000),
                                OXYGEN.amount(1000)),
                        amounts(reagent("difluorodiphenylsulfone", "C12H8F2O2S").amount(1000),
                                HYDROCHLORIC_ACID.amount(2000))),
                COPPER_SUPPORT.amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "difluorodiphenylsulfone", 1400, 1400));
        // GT8 binds a biphenyl unit to two dusts. The iodinated product has a separate 22-dust grade.
        catalog.add("finishing/diiodobiphenyl_dust", RULE,
                new Equation(
                        amounts(IODINE.amount(2), BIPHENYL.amount(2)),
                        amounts(salt("diiodobiphenyl", 22, "C12H8I2").amount(22), HYDROGEN.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "diiodobiphenyl_dust", 200, 122880)
                        .using(BLACKLIGHT.amount(1)));
        catalog.add("finishing/dinitrodipropanyloxybenzene", RULE,
                new Equation(
                        amounts(SODIUM_OXIDE.amount(3), ACETIC_ANHYDRIDE.amount(1000),
                                reagent("isochloropropane", "C3ClH7").amount(2000),
                                reagent("resorcinol", "C6H6O2").amount(1000), NITRIC_ACID.amount(2000)),
                        amounts(SALT.amount(4), reagent("dinitrodipropanyloxybenzene", "C12H16N2O6").amount(1000),
                                WATER.amount(2000), ACETIC_ACID.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dinitrodipropanyloxybenzene", 50, 7680));
        catalog.supported("finishing/disulfonate_dichlorodiphenylsulfone",
                new Equation(
                        amounts(reagent("benzenesulfonic_acid", "C6H6O3S").amount(2000), CHLORINE.amount(4000),
                                THIONYL_CHLORIDE.amount(1000)),
                        amounts(reagent("disulfonate_dichlorodiphenylsulfone", "C12H6Cl2O6S3").amount(1000),
                                HYDROCHLORIC_ACID.amount(4000), WATER.amount(1000))),
                COPPER_SUPPORT.amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "disulfonate_dichlorodiphenylsulfone", 1400, 1400));
        catalog.add("finishing/ethylenedioxythiophene", RULE,
                new Equation(
                        amounts(DIETOXYTHIOPHENE.amount(1000), ETHYLENE_GLYCOL.amount(1000)),
                        amounts(reagent("ethylenedioxythiophene", "C6H6O2S").amount(1000), ETHANOL.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "ethylenedioxythiophene", 140, 120)
                        .using(Species.item("gtceu:gelled_toluene").amount(1)));
        catalog.add("finishing/fluorocarborane_dust", RULE,
                new Equation(
                        amounts(CESIUM_CARBORANE.amount(50), salt("silver_nitrate", 5, "AgNO3").amount(10),
                                IODINE.amount(2), reagent("trimethylsilane", "C3H10Si").amount(1000),
                                HYDROCHLORIC_ACID.amount(1000), FLUORINE.amount(44000)),
                        amounts(salt("fluorocarborane", 25, "B11CF11H2").amount(50),
                                salt("caesium_nitrate", 5, "CsNO3").amount(10),
                                salt("silver_iodide", 2, "AgI").amount(4), HYDROFLUORIC_ACID.amount(22000),
                                TRIMETHYLCHLOROSILANE.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "fluorocarborane_dust", 320, 1920));
        catalog.add("finishing/hydrazine", RULE,
                new Equation(
                        amounts(HYDROGEN_PEROXIDE.amount(1000), AMMONIA.amount(2000)),
                        amounts(reagent("hydrazine", "H4N2").amount(1000), WATER.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "hydrazine", 320, 30));
        catalog.add("finishing/hydroxylamine_hydrochloride", RULE,
                new Equation(
                        amounts(salt("hydroxylammonium_sulfate", 17, "H8N2O6S").amount(17),
                                salt("barium_chloride", 3, "BaCl2").amount(3)),
                        amounts(dust("barite", 6, "BaO4S").amount(6),
                                reagent("hydroxylamine_hydrochloride", "ClH4NO").amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "hydroxylamine_hydrochloride", 100, 480));
        catalog.add("finishing/isophthaloylbis", RULE,
                new Equation(
                        amounts(reagent("phenylenedioxydiacetic_acid", "C10H10O6").amount(1000),
                                THIONYL_CHLORIDE.amount(2000), reagent("diethylthiourea", "C5H12N2S").amount(2000)),
                        amounts(ISOPHTHALOYLBIS.amount(1000), SULFUR_DIOXIDE.amount(2000),
                                HYDROCHLORIC_ACID.amount(4000), ACETIC_ACID.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "isophthaloylbis", 250, 122880));
        // Only one of the sixteen imide dusts is recovered as electrode salt.
        catalog.add("finishing/lithium_bis_trifluoromethanesulfonylimide_dust", RULE,
                new Equation(
                        amounts(reagent("trifluoromethanesulfonyl_chloride", "CF3SO2Cl").amount(2000),
                                LIQUID_AMMONIA.amount(125), reagent("butyl_lithium", "C4H9Li").amount(2000)),
                        amounts(LITHIUM_BIS_TRIFLUOROMETHANESULFONYLIMIDE.amount(1),
                                dust("lithium_chloride", 2, "ClLi").amount(2), BUTANE.amount(2000),
                                HYDROCHLORIC_ACID.amount(1000)),
                        amounts(LITHIUM_BIS_TRIFLUOROMETHANESULFONYLIMIDE.amount(15)), ""),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "lithium_bis_trifluoromethanesulfonylimide_dust", 120, 48000));
        catalog.supported("finishing/lithium_niobate_nanoparticles_dust",
                new Equation(
                        amounts(dust("lithium", 1, "Li").amount(2), dust("niobium", 1, "Nb").amount(1),
                                OXYGEN.amount(3000)),
                        amounts(salt("lithium_niobate_nanoparticles", 6, "Li2NbO3").amount(6))),
                Species.stream("gtceu:hafnium", CATALYST).amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "lithium_niobate_nanoparticles_dust", 1200, 1966080)
                        .inCleanroom());
        catalog.add("finishing/magnesium_chloride_dust0propylene_carbonate", RULE,
                new Equation(
                        amounts(MAGNESIUM.amount(2), PHOSGENE.amount(1000), ALLYL_CHLORIDE.amount(2000),
                                OXYGEN.amount(2000), HYDROGEN.amount(2000)),
                        amounts(MAGNESIUM_CHLORIDE.amount(6), reagent("propylene_carbonate", "C4H6O3").amount(1000),
                                PROPENE.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "magnesium_chloride_dust0propylene_carbonate", 120, 2400));
        catalog.add("finishing/magnesium_chloride_dustsodium_allylsulfonate", RULE,
                new Equation(
                        amounts(MAGNESIUM.amount(1), SODIUM_HYDROXIDE.amount(3), ALLYL_CHLORIDE.amount(1000),
                                reagent("chlorosulfonic_acid", "ClHO3S").amount(1000)),
                        amounts(MAGNESIUM_CHLORIDE.amount(3),
                                reagent("sodium_allylsulfonate", "C3H5NaO3S").amount(1000), WATER.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "magnesium_chloride_dustsodium_allylsulfonate", 1600, 1200));
        catalog.supported("finishing/methylbenzophenanthrene_dust",
                new Equation(
                        amounts(NAPHTHALENE.amount(1000), FORMALDEHYDE.amount(1000), OXYGEN.amount(1000),
                                ETHYLBENZENE.amount(1000)),
                        amounts(salt("methylbenzophenanthrene", 33, "C19H14").amount(33), WATER.amount(2000),
                                HYDROGEN.amount(2000))),
                Species.stream("gtceu:iodine", CATALYST).amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "methylbenzophenanthrene_dust", 600, 1920));
        catalog.add("finishing/n_methylphthalimide", RULE,
                new Equation(
                        amounts(salt("phthalic_anhydride", 15, "C8H4O3").amount(15), METHYLAMINE.amount(1000)),
                        amounts(reagent("n_methylphthalimide", "C9H7NO2").amount(1000), WATER.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "n_methylphthalimide", 180, 192));
        catalog.supported("finishing/p_phenylenediamine_dust",
                new Equation(
                        amounts(HYDROGEN.amount(6000), reagent("p_nitroaniline", "C6H6N2O2").amount(1000)),
                        amounts(salt("p_phenylenediamine", 16, "C6H8N2").amount(16), WATER.amount(2000))),
                PALLADIUM_SUPPORT.amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "p_phenylenediamine_dust", 60, 122880));
        // One of 91 matrix dusts meets the support grade. Residue and excess gases are discarded.
        catalog.add("finishing/palladium_fullerene_matrix_dust", RULE,
                new Equation(
                        amounts(salt("sarcosine", 13, "C3H7NO2").amount(13), FULLERENE.amount(1),
                                dust("palladium", 1, "Pd").amount(1), reagent("ferrocene", "C10H10Fe").amount(1000)),
                        amounts(PALLADIUM_FULLERENE_MATRIX.amount(1)),
                        amounts(PALLADIUM_FULLERENE_MATRIX.amount(90), HYDROGEN.amount(2000), OXYGEN.amount(2000)), ""),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "palladium_fullerene_matrix_dust", 100, 31457280).inCleanroom());
        catalog.add("finishing/perbromothiophene", RULE,
                new Equation(
                        amounts(salt("succinic_acid", 14, "C4H6O4").amount(14), HYDROGEN_SULFIDE.amount(1000),
                                BROMINE.amount(4000)),
                        amounts(PERBROMOTHIOPHENE.amount(1000), WATER.amount(4000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "perbromothiophene", 140, 1920));
        // Distilled water keeps an incomplete charge from starting the simpler acrylamide recipe.
        // Only the charged hydride can fund the lithium iodide and aluminium hydride returns.
        catalog.add("finishing/phenylpentanoic_acid", RULE,
                new Equation(
                        amounts(DISTILLED_WATER.amount(2000), reagent("hydroiodic_acid", "HI").amount(1000),
                                reagent("acrylonitrile", "C3H3N").amount(1000), STYRENE.amount(1000),
                                salt("lithium_aluminium_hydride", 6, "AlH4Li").amount(6)),
                        amounts(salt("aluminium_hydride", 4, "AlH3").amount(4),
                                salt("lithium_iodide", 2, "LiI").amount(2),
                                reagent("phenylpentanoic_acid", "C11H14O2").amount(1000), AMMONIA.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "phenylpentanoic_acid", 200, 8000000).inCleanroom()
                        .using(reagent("trimethyltin_chloride", "C3ClH9Sn").amount(1000)));
        catalog.add("finishing/pyrrole_dust", RULE,
                new Equation(
                        amounts(SODIUM_HYPOCHLORITE.amount(3), ACETYLENE.amount(2000),
                                liquid("formamide", "CH3NO").amount(1000)),
                        amounts(salt("pyrrole", 1, "C4H5N").amount(1), SALT.amount(2), CARBON_DIOXIDE.amount(1000),
                                HYDROGEN.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "pyrrole_dust", 200, 3000));
        // Reuse the acid from ligand production to supply the missing carbon in the complex.
        catalog.add("finishing/rhenium_hassium_thallium_isophtaloylbisdiethylthiourea_hexaf_dust", RULE,
                new Equation(
                        amounts(salt("thallium_chloride", 2, "ClTl").amount(2),
                                salt("hassium_chloride", 5, "Cl4Hs").amount(5),
                                salt("rhenium_chloride", 6, "Cl5Re").amount(6),
                                reagent("hexafluorophosphoric_acid", "F6HP").amount(1000),
                                ISOPHTHALOYLBIS.amount(3000), ACETIC_ACID.amount(3000)),
                        amounts(RHENIUM_COMPLEX.amount(125),
                                HYDROCHLORIC_ACID.amount(7000), CHLORINE.amount(3000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR,
                        "rhenium_hassium_thallium_isophtaloylbisdiethylthiourea_hexaf_dust", 200, 31457280)
                        .inCleanroom());
        // The seven-dust saleable cut leaves five dusts in the unrecovered fraction.
        catalog.add("finishing/rhenium_pentacarbonyl_chloride_dust", RULE,
                new Equation(
                        amounts(dust("rhenium", 1, "Re").amount(1), CARBON_MONOXIDE.amount(5000),
                                CHLORINE.amount(1000)),
                        amounts(RHENIUM_PENTACARBONYL_CHLORIDE.amount(7)),
                        amounts(RHENIUM_PENTACARBONYL_CHLORIDE.amount(5)), ""),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "rhenium_pentacarbonyl_chloride_dust", 1750, 640).circuit(2));
        catalog.add("finishing/salt_dust_ditert_butyl_1_methoxy_methoxyethoxy_benzene", RULE,
                new Equation(
                        amounts(salt("sodium_aluminium_hydride", 6, "AlH4Na").amount(6),
                                reagent("para_benzoquinone", "C6H4O2").amount(1000), CHLOROMETHANE.amount(1000),
                                reagent("chloroethoxyethane", "C4H9ClO").amount(1000),
                                reagent("tert_butyl_chloride", "C4H9Cl").amount(2000)),
                        amounts(SALT.amount(2), ALUMINIUM_CHLORIDE.amount(4),
                                reagent("ditert_butyl_1_methoxy_methoxyethoxy_benzene", "C15H24O3").amount(1000),
                                BUTENE.amount(1000), HYDROGEN.amount(6000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR,
                        "salt_dust_ditert_butyl_1_methoxy_methoxyethoxy_benzene", 1920, 1048576));
        catalog.add("finishing/silver_perchlorate_dust", RULE,
                new Equation(
                        amounts(salt("silver_oxide", 3, "Ag2O").amount(3),
                                salt("sodium_perchlorate", 6, "ClNaO4").amount(12), HYDROCHLORIC_ACID.amount(1000),
                                WATER.amount(1000)),
                        amounts(salt("silver_perchlorate", 6, "AgClO4").amount(12), SODIUM_OXIDE.amount(3),
                                DILUTED_HCL.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "silver_perchlorate_dust", 350, 480));
        // Keep the three-dust molybdate cut. Four dusts stay in the mother liquor.
        catalog.add("finishing/sodium_molybdate", RULE,
                new Equation(
                        amounts(dust("molybdenum", 1, "Mo").amount(1),
                                reagent("sodium_hydroxide_solution", "H3NaO2").amount(2000)),
                        amounts(SODIUM_MOLYBDATE.amount(3), HYDROGEN.amount(6000)),
                        amounts(SODIUM_MOLYBDATE.amount(4)), ""),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "sodium_molybdate", 200, 120));
        catalog.add("finishing/sodium_seaborgate_dust", RULE,
                new Equation(
                        amounts(dust("seaborgium", 1, "Sg").amount(1), SODIUM_HYDROXIDE.amount(6),
                                FLUORINE.amount(6000), WATER.amount(2000)),
                        amounts(salt("sodium_seaborgate", 7, "Na2SgO4").amount(7), HYDROFLUORIC_ACID.amount(6000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "sodium_seaborgate_dust", 200, 1966080).inCleanroom());
        catalog.add("finishing/tempo", RULE,
                new Equation(
                        amounts(SODIUM_HYPOCHLORITE.amount(6), TETRAMETHYLPIPERIDINE.amount(1000),
                                HYDROGEN.amount(1000)),
                        amounts(SALT.amount(4), reagent("tempo", "C9H18NO").amount(1000), WATER.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "tempo", 200, 480)
                        .using(BLACKLIGHT.amount(1)));
        catalog.add("finishing/terephthalaldehyde_dust", RULE,
                new Equation(
                        amounts(SULFURIC_ACID.amount(1000), reagent("dibromomethylbenzene", "Br2C7H6").amount(1000),
                                FORMALDEHYDE.amount(1000)),
                        amounts(salt("terephthalaldehyde", 16, "C8H6O2").amount(16), BROMINE.amount(2000),
                                HYDROGEN_SULFIDE.amount(1000), WATER.amount(1000), OXYGEN.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "terephthalaldehyde_dust", 50, 7680));
        // Seven whole 16-dust units occupy two solid slots. Hydrolyse the excess chlorinating agent.
        catalog.add("finishing/terephthaloyl_chloride_dust", RULE,
                new Equation(
                        amounts(THIONYL_CHLORIDE.amount(20000),
                                reagent("dimethylterephthalate", "C10H10O4").amount(7000), WATER.amount(18000)),
                        amounts(TEREPHTHALOYL_CHLORIDE.amount(112), DILUTED_HCL.amount(24000),
                                SULFUR_DIOXIDE.amount(20000), CHLOROMETHANE.amount(14000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "terephthaloyl_chloride_dust", 240, 1920).stackOutputs(64));
        catalog.add("finishing/tertbuthylcarbonylazide", RULE,
                new Equation(
                        amounts(salt("ditertbutyl_dicarbonate", 33, "C10H18O5").amount(33),
                                salt("sodium_azide", 4, "NaN3").amount(8), POTASSIUM.amount(4), OXYGEN.amount(1000)),
                        amounts(SODIUM.amount(2), dust("potash", 3, "K2O").amount(6),
                                TERTBUTHYLCARBONYLAZIDE.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "tertbuthylcarbonylazide", 110, 480));
        catalog.add("finishing/tetraacetyldinitrosohexaazaisowurtzitane_dust", RULE,
                new Equation(
                        amounts(DIBENZYLTETRAACETYLHEXAAZAISOWURTZITANE.amount(70),
                                salt("nitrosonium_tetrafluoroborate", 7, "NOBF4").amount(42), WATER.amount(20000)),
                        amounts(salt("tetraacetyldinitrosohexaazaisowurtzitane", 46, "C14H18N8O6").amount(46),
                                HYDROFLUORIC_ACID.amount(24000), reagent("boric_acide", "BH3O3").amount(6000),
                                NITRIC_OXIDE.amount(4000), reagent("benzaldehyde", "C7H6O").amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "tetraacetyldinitrosohexaazaisowurtzitane_dust", 140, 7680));
        catalog.add("finishing/tetramethylpiperidine", RULE,
                new Equation(
                        amounts(ACETONE.amount(3000), AMMONIA.amount(1000), HYDROGEN.amount(4000)),
                        amounts(TETRAMETHYLPIPERIDINE.amount(1000), WATER.amount(3000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "tetramethylpiperidine", 200, 480)
                        .using(salt("alumina", 5, "Al2O3").amount(1)));
        catalog.add("finishing/toluene_diisocyanate", RULE,
                new Equation(
                        amounts(NITRIC_ACID.amount(2000), PHOSGENE.amount(2000), TOLUENE.amount(1000),
                                HYDROGEN.amount(12000)),
                        amounts(reagent("toluene_diisocyanate", "C9H6N2O2").amount(1000),
                                HYDROCHLORIC_ACID.amount(4000), WATER.amount(6000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "toluene_diisocyanate", 130, 480));
        catalog.supported("finishing/trichloroflerane",
                new Equation(
                        amounts(dust("flerovium", 1, "Fl").amount(1), HYDROCHLORIC_ACID.amount(3000)),
                        amounts(reagent("trichloroflerane", "Cl3Fl").amount(1000), HYDROGEN.amount(3000))),
                FERROSILITE_SUPPORT.amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "trichloroflerane", 150, 7680));
        // The electrode line binds a full bipyridine charge to 2,000 mB.
        catalog.supported("finishing/vinyl_2_bipyridine",
                new Equation(
                        amounts(Species.of("gregtech_chemistry:bipyridine", LIQUID, 2000, "C10H8N2").amount(2000),
                                VINYL_CHLORIDE.amount(1000)),
                        amounts(reagent("vinyl_2_bipyridine", "C12H10N2").amount(1000),
                                HYDROCHLORIC_ACID.amount(1000))),
                PALLADIUM_SUPPORT.amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "vinyl_2_bipyridine", 250, 6400));
        catalog.add("finishing/vitamina", RULE,
                new Equation(
                        amounts(reagent("propargyl_chloride", "C3ClH3").amount(5000),
                                reagent("beta_ionone", "C13H20O").amount(25000)),
                        amounts(reagent("vitamin_a", "C20H30O").amount(17000), OXYGEN.amount(8000),
                                HYDROCHLORIC_ACID.amount(5000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "vitamina", 150, 480));
    }
}
