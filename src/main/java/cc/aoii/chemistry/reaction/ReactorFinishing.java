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

/** Closed industrial charges. The inputs and outputs use each installed material grade. */
final class ReactorFinishing {
    private static final Species ACETONITRILE = salt("acetonitrile", 6, "C2H3N");
    private static final Species ACETYLACETONATE = reagent("acetylacetonate", "C5H8O2");
    private static final Species DIMETHOXYETHANE = reagent("dimethoxyethane", "C4H10O2");
    private static final Species ETHYLENE_OXIDE = reagent("ethylene_oxide", "C2H4O");
    private static final Species ETHYLENE_SULFIDE = reagent("ethylene_sulfide", "C6H6SO");
    private static final Species LITHIUM_CYCLOPENTADIENIDE = reagent("lithium_cyclopentadienide", "LiC5H5");
    private static final Species NITROSONIUM_TETRAFLUOROBORATE = salt("nitrosonium_tetrafluoroborate", 7, "NOBF4");
    private static final Species SODIUM_AZANIDE = salt("sodium_azanide", 4, "H2NNa");
    private static final Species TRIFLUOROACETIC_PHOSPHATE_ESTER =
            salt("trifluoroacetic_phosphate_ester", 19, "C8F3H5O2S");
    private static final Species TRIPHENYLPHOSPHINE = reagent("triphenylphosphine", "C18H15P");
    private static final Species RHENIUM = Species.of("gtceu:rhenium", NANO, 16, "Re");

    private ReactorFinishing() {}

    static void register(ReactionCatalog.Builder catalog) {
        LargeReactorFinishing.register(catalog);
        catalog.add("finishing/acetylene", RULE,
                new Equation(
                        amounts(salt("calcium_carbide", 3, "C2Ca").amount(3), WATER.amount(2000)),
                        amounts(CALCIUM_HYDROXIDE.amount(3), reagent("acetylene", "C2H2").amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "acetylene", 60, 7));
        catalog.add("finishing/californium_cyclopentadienide", RULE,
                new Equation(
                        amounts(salt("californium_trichloride", 4, "CfCl3").amount(4),
                                LITHIUM_CYCLOPENTADIENIDE.amount(3000)),
                        amounts(reagent("californium_cyclopentadienide", "C15H15Cf").amount(1000),
                                dust("lithium_chloride", 2, "ClLi").amount(6))),
                CHEMICAL_REACTIONS.run(REACTOR, "californium_cyclopentadienide", 160, 2000000).inCleanroom());
        // The gold takes four chloride equivalents. Only the oxide gas has a second outlet.
        catalog.add("finishing/chloroauric_acid", RULE,
                new Equation(
                        amounts(Species.of("gtceu:gold", INGOT, 1, "Au").amount(1), AQUA_REGIA.amount(6000)),
                        amounts(Species.of("gregtech_chemistry:chloroauric_acid", LIQUID, 4000, "AuCl4H").amount(4000),
                                NITROGEN_DIOXIDE.amount(2000)),
                        amounts(WATER.amount(2000), HYDROGEN.amount(1000)), ""),
                CHEMICAL_REACTIONS.run(REACTOR, "chloroauric_acid", 200, 120));
        catalog.add("finishing/chloroethoxyethane", RULE,
                new Equation(
                        amounts(ETHANOL.amount(1000), ETHYLENE_OXIDE.amount(1000), HYDROCHLORIC_ACID.amount(2000)),
                        amounts(reagent("chloroethoxyethane", "C4H9ClO").amount(1000), DILUTED_HCL.amount(2000))),
                CHEMICAL_REACTIONS.run(REACTOR, "chloroethoxyethane", 1200, 1980).circuit(4));
        catalog.add("finishing/crude_hexanitrohexaaxaisowurtzitane_dust", RULE,
                new Equation(
                        amounts(salt("tetraacetyldinitrosohexaazaisowurtzitane", 46, "C14H18N8O6").amount(46),
                                salt("nitronium_tetrafluoroborate", 8, "BF4NO2").amount(48), WATER.amount(4000)),
                        amounts(salt("crude_hexanitrohexaaxaisowurtzitane", 36, "C6H6N12O12").amount(36),
                                NITROSONIUM_TETRAFLUOROBORATE.amount(14),
                                reagent("fluoroboric_acide", "BF4H").amount(4000), ACETIC_ACID.amount(4000))),
                CHEMICAL_REACTIONS.run(REACTOR, "crude_hexanitrohexaaxaisowurtzitane_dust", 200, 491520).inCleanroom());
        catalog.add("finishing/difluoroaniline", RULE,
                new Equation(
                        amounts(salt("sodium_fluoride", 2, "FNa").amount(8), HYDROGEN.amount(2000),
                                DICHLOROBENZENE.amount(2000), NITROGEN.amount(2000)),
                        amounts(SALT.amount(8), reagent("difluoroaniline", "C6F2H5N").amount(2000))),
                CHEMICAL_REACTIONS.run(REACTOR, "difluoroaniline", 200, 7680));
        // One DMAP powder charge loads one catalyst, regardless of its atom count.
        catalog.add("finishing/dmap_dust", RULE,
                new Equation(
                        amounts(reagent("pyridine", "C5H5N").amount(1000), DIMETHYLAMINE.amount(1000)),
                        amounts(salt("dmap", 1, "C7H10N2").amount(1), HYDROGEN.amount(2000))),
                CHEMICAL_REACTIONS.run(REACTOR, "dmap_dust", 200, 7680));
        // Pair two runs to keep both phosphorus solids whole. The duration scales with the yield.
        catalog.add("finishing/ethylene_sulfide", RULE,
                new Equation(
                        amounts(salt("phosphorus_pentasulfide", 14, "P4S10").amount(14),
                                reagent("acetyl_chloride", "C2ClH3O").amount(10000),
                                reagent("succinaldehyde", "C4H6O2").amount(10000)),
                        amounts(dust("phosphorus_pentoxide", 14, "O10P4").amount(14),
                                ETHYLENE_SULFIDE.amount(10000), DILUTED_HCL.amount(20000))),
                CHEMICAL_REACTIONS.run(REACTOR, "ethylene_sulfide", 420, 480));
        // Collect the excess fluoride as acid. No oxygen enters this charge.
        catalog.add("finishing/fluorotoluene", RULE,
                new Equation(
                        amounts(liquid("fluoroantimonic_acid", "F7H2Sb").amount(1000), METHANE.amount(1000),
                                reagent("fluoro_benzene", "C6FH5").amount(1000)),
                        amounts(dust("antimony_trifluoride", 4, "F3Sb").amount(4),
                                reagent("fluorotoluene", "C7FH7").amount(1000), HYDROFLUORIC_ACID.amount(4000))),
                CHEMICAL_REACTIONS.run(REACTOR, "fluorotoluene", 150, 480)
                        .using(Species.item("gtceu:blacklight").amount(1)));
        // The catalog binds the acid to HNO3. The oxide used in concentration leaves in the off-gas.
        catalog.add("finishing/fuming_nitric_acid", RULE,
                new Equation(
                        amounts(NITROGEN_DIOXIDE.amount(1000), NITRIC_ACID.amount(1000)),
                        amounts(reagent("fuming_nitric_acid", "HNO3").amount(1000)),
                        amounts(NITROGEN_DIOXIDE.amount(1000)), ""),
                CHEMICAL_REACTIONS.run(REACTOR, "fuming_nitric_acid", 200, 120));
        // The nitrile is spent as process solvent.
        catalog.add("finishing/hexabenzylhexaazaisowurtzitane_dust", RULE,
                new Equation(
                        amounts(ACETONITRILE.amount(6), reagent("benzylamine", "C7H9N").amount(6000),
                                reagent("glyoxal", "C2H2O2").amount(3000)),
                        amounts(salt("hexabenzylhexaazaisowurtzitane", 102, "C48H48N6").amount(102),
                                WATER.amount(6000)),
                        amounts(ACETONITRILE.amount(6)), ""),
                CHEMICAL_REACTIONS.run(REACTOR, "hexabenzylhexaazaisowurtzitane_dust", 100, 7680));
        catalog.add("finishing/hexamethylenetetramine_dust", RULE,
                new Equation(
                        amounts(FORMALDEHYDE.amount(6000), AMMONIA.amount(4000)),
                        amounts(salt("hexamethylenetetramine", 22, "C6H12N4").amount(22), WATER.amount(6000))),
                CHEMICAL_REACTIONS.run(REACTOR, "hexamethylenetetramine_dust", 160, 30).circuit(1));
        catalog.add("finishing/hydrogenchromatesolution", RULE,
                new Equation(
                        amounts(dust("chromium", 1, "Cr").amount(2), SULFURIC_ACID.amount(3000)),
                        amounts(HYDROGEN.amount(6000), reagent("chromium_sulfate", "Cr2O12S3").amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "hydrogenchromatesolution", 200, 30));
        // Carbon residue and excess gas are vented. Both fluid outlets are occupied.
        catalog.add("finishing/hydroiodic_acid", RULE,
                new Equation(
                        amounts(dust("iodine", 1, "I").amount(4),
                                reagent("monomethylhydrazine", "CH6N2").amount(1000)),
                        amounts(NITROGEN.amount(2000), reagent("hydroiodic_acid", "HI").amount(4000)),
                        amounts(CARBON.amount(1), HYDROGEN.amount(2000)), ""),
                CHEMICAL_REACTIONS.run(REACTOR, "hydroiodic_acid", 210, 500));
        catalog.add("finishing/lithium_cyclopentadienide", RULE,
                new Equation(
                        amounts(reagent("butyl_lithium", "C4H9Li").amount(1000), DIMETHOXYETHANE.amount(500),
                                reagent("cyclopentadiene", "C5H6").amount(1000)),
                        amounts(LITHIUM_CYCLOPENTADIENIDE.amount(1000), BUTANE.amount(1000)),
                        amounts(DIMETHOXYETHANE.amount(500)), ""),
                CHEMICAL_REACTIONS.run(REACTOR, "lithium_cyclopentadienide", 460, 10000));
        catalog.add("finishing/mecury_acetate", RULE,
                new Equation(
                        amounts(liquid("mercury", "Hg").amount(1000), OXYGEN.amount(1000), ACETIC_ACID.amount(2000)),
                        amounts(reagent("mercury_acetate", "C4H6HgO4").amount(1000), WATER.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "mecury_acetate", 200, 120));
        catalog.add("finishing/nitrosonium_tetrafluoroborate_dust", RULE,
                new Equation(
                        amounts(reagent("boron_fluoride", "BF3").amount(1000), HYDROFLUORIC_ACID.amount(1000),
                                DINITROGEN_TETROXIDE.amount(1000)),
                        amounts(NITROSONIUM_TETRAFLUOROBORATE.amount(7), NITRIC_ACID.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "nitrosonium_tetrafluoroborate_dust", 120, 120));
        catalog.add("finishing/p_nitroaniline", RULE,
                new Equation(
                        amounts(ANILINE.amount(1000), NITRATION_MIXTURE.amount(2000)),
                        amounts(reagent("p_nitroaniline", "C6H6N2O2").amount(1000), DILUTED_SULFURIC.amount(1500)),
                        amounts(WATER.amount(500)), ""),
                CHEMICAL_REACTIONS.run(REACTOR, "p_nitroaniline", 150, 1920)
                        .using(ACETIC_ANHYDRIDE.amount(1000)));
        // One rhodium site and its three ligands form one catalyst charge.
        catalog.add("finishing/rhodium_triphenylphosphine_chloride", RULE,
                new Equation(
                        amounts(dust("rhodium", 1, "Rh").amount(1), TRIPHENYLPHOSPHINE.amount(3000),
                                HYDROCHLORIC_ACID.amount(1000)),
                        amounts(salt("rhodium_triphenylphosphine_chloride", 1, "RhClC54H45P3").amount(1),
                                HYDROGEN.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "rhodium_triphenylphosphine_chloride", 300, 1920).inCleanroom());
        // The liquid ammonia binding contains one NH3 unit per 125 mB.
        catalog.add("finishing/sodium_azanide_dust", RULE,
                new Equation(
                        amounts(SODIUM.amount(1),
                                Species.of("gregtech_chemistry:liquid_ammonia", LIQUID, 125, "H3N").amount(125)),
                        amounts(SODIUM_AZANIDE.amount(4), HYDROGEN.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_azanide_dust", 110, 120).circuit(1));
        catalog.add("finishing/sodium_azide_dust", RULE,
                new Equation(
                        amounts(SODIUM_AZANIDE.amount(8), gas("nitrous_oxide", "N2O").amount(1000)),
                        amounts(salt("sodium_azide", 4, "NaN3").amount(4), SODIUM_HYDROXIDE.amount(3),
                                AMMONIA.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_azide_dust", 170, 480));
        catalog.add("finishing/tert_butyl_chloride", RULE,
                new Equation(
                        amounts(reagent("tert_butanol", "C4H10O").amount(1000), HYDROCHLORIC_ACID.amount(2000)),
                        amounts(reagent("tert_butyl_chloride", "C4H9Cl").amount(1000), DILUTED_HCL.amount(2000))),
                CHEMICAL_REACTIONS.run(REACTOR, "tert_butyl_chloride", 1200, 198).circuit(4));
        catalog.add("finishing/tricotylphosphine", RULE,
                new Equation(
                        amounts(dust("phosphorus", 1, "P").amount(1), OCTANE.amount(3000)),
                        amounts(reagent("tricotylphosphine", "C24H51P").amount(1000), HYDROGEN.amount(3000))),
                CHEMICAL_REACTIONS.run(REACTOR, "tricotylphosphine", 160, 2000));
        // Four dusts pass the ester cut. The balance leaves with the filter cake.
        catalog.add("finishing/trifluoroacetic_phosphate_ester_dust", RULE,
                new Equation(
                        amounts(salt("sodium_ethylate", 9, "C2H5NaO").amount(9), HYDROCHLORIC_ACID.amount(1000),
                                ETHYLENE_SULFIDE.amount(1000),
                                reagent("ethyl_trifluoroacetate", "C4F3H5O2").amount(1000)),
                        amounts(SALT.amount(2), TRIFLUOROACETIC_PHOSPHATE_ESTER.amount(4), ETHANOL.amount(2000)),
                        amounts(TRIFLUOROACETIC_PHOSPHATE_ESTER.amount(15)), ""),
                CHEMICAL_REACTIONS.run(REACTOR, "trifluoroacetic_phosphate_ester_dust", 220, 1920));
        catalog.add("finishing/trifluoromethanesulfonyl_chloride", RULE,
                new Equation(
                        amounts(reagent("trifluoromethanesulfonic_acid", "CF3HO3S").amount(5000),
                                reagent("phosphorus_pentachloride", "Cl5P").amount(1000)),
                        amounts(reagent("trifluoromethanesulfonyl_chloride", "CF3SO2Cl").amount(5000),
                                PHOSPHORIC_ACID.amount(1000)),
                        amounts(WATER.amount(1000)), ""),
                CHEMICAL_REACTIONS.run(REACTOR, "trifluoromethanesulfonyl_chloride", 300, 480));
        catalog.add("finishing/triphenylphosphine", RULE,
                new Equation(
                        amounts(dust("zinc", 1, "Zn").amount(1), BENZENE.amount(3000),
                                reagent("phosphorus_trichloride", "Cl3P").amount(1000)),
                        amounts(salt("zinc_chloride", 3, "ZnCl2").amount(3), TRIPHENYLPHOSPHINE.amount(1000),
                                HYDROCHLORIC_ACID.amount(1000)),
                        amounts(HYDROGEN.amount(2000)), ""),
                CHEMICAL_REACTIONS.run(REACTOR, "triphenylphosphine", 400, 480));
        catalog.add("finishing/tris", RULE,
                new Equation(
                        amounts(AMMONIA.amount(1000), ETHYLENE_OXIDE.amount(2000), WATER.amount(1000)),
                        amounts(reagent("tris", "C4H11NO3").amount(1000), HYDROGEN.amount(2000))),
                CHEMICAL_REACTIONS.run(REACTOR, "tris", 200, 480).circuit(3));
    }

    static void pack(ReactionCatalog.Builder catalog, PackReagent.Keys keys) {
        // Only one of the sixteen dusts meets the optical grade.
        catalog.add("finishing/prasiolite_dust", RULE,
                new Equation(
                        amounts(SILICON.amount(5), dust("iron", 1, "Fe").amount(1), OXYGEN.amount(10000)),
                        amounts(Species.of(keys.id(PackReagent.PRASIOLITE), DUST, 16, "FeO10Si5").amount(1)),
                        amounts(Species.of(keys.id(PackReagent.PRASIOLITE), DUST, 16, "FeO10Si5").amount(15)), ""),
                CHEMICAL_REACTIONS.run(REACTOR, "prasiolite_dust", 270, 480));
        // Four aluminium atoms fund four bulk dusts. Only two ligand charges are recovered.
        catalog.add("finishing/nano_scale_aluminum_dust", RULE,
                new Equation(
                        amounts(salt("lithium_aluminium_hydride", 6, "AlH4Li").amount(12),
                                salt("aluminum_acetylacetonate", 1, "AlC15H21O6").amount(2)),
                        amounts(Species.of(keys.id(PackReagent.NANO_SCALE_ALUMINUM), DUST, 1, "Al").amount(4),
                                ACETYLACETONATE.amount(2000)),
                        amounts(dust("lithium", 1, "Li").amount(2), HYDROGEN.amount(2000),
                                ACETYLACETONATE.amount(4000)), ""),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "nano_scale_aluminum_dust", 100, 122));
        // The pack nano prefix is one sixteenth of a dust. Six parts remain in the spent water.
        catalog.add("finishing/rhenium_nanoparticle_radiation_reduction", RULE,
                new Equation(
                        amounts(reagent("ammonium_perrhenate", "H4NO4Re").amount(1000), WATER.amount(1000)),
                        amounts(RHENIUM.amount(10), AMMONIA.amount(1000)),
                        amounts(RHENIUM.amount(6), WATER.amount(1000), HYDROGEN.amount(1000), OXYGEN.amount(4000)), ""),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "rhenium_nanoparticle_radiation_reduction", 400, 1920)
                        .using(Species.stream(keys.id(PackReagent.NICKEL_64), PARTICLE_SOURCE).amount(1)));
    }
}
