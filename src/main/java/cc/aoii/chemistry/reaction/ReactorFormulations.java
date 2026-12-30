// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Measured yields for solutions, workpieces and other products with no fixed molecular composition. */
final class ReactorFormulations {
    private static final Species ETHYL_ACRYLATE = reagent("ethyl_acrylate", "C5H8O2");
    private static final Species N_HYDROXYSUCCINIMIDE_LIPOIC_ESTER =
            Species.stream("gregtech_chemistry:n_hydroxysuccinimide_lipoic_ester", DUST);
    private static final Species PROPYLENE_CARBONATE = reagent("propylene_carbonate", "C4H6O3");
    private static final Species SILVER_TETRAFLUOROBORATE = reagent("silver_tetrafluoroborate", "AgBF4");
    private static final Species SUPERCONDUCTING_ION =
            Species.stream("gregtech_chemistry:superconducting_ion", DISCHARGED);
    private static final Species ULTRA_LOW_VISCOSITY_IONIC_CARRIER =
            Species.stream("gregtech_chemistry:ultra_low_viscosity_ionic_carrier", LIQUID);

    private ReactorFormulations() {}

    static void pack(ReactionCatalog.Builder catalog, PackReagent.Keys keys) {
        catalog.formulate("workpiece/attuned_tengam_ingot",
                new Formulation(
                        "One attuned ingot consumes the samarium powder and both plasma charges.",
                        amounts(keys.dust(PackReagent.ATTUNED_TENGAM).amount(1),
                                Species.stream("gtceu:magnetic_samarium", DUST).amount(1),
                                Species.stream(keys.id(PackReagent.INFUSCOLIUM), PLASMA).amount(144),
                                Species.of("gtceu:nitrogen", PLASMA, 1000, "N").amount(1000)),
                        amounts(Species.stream(keys.id(PackReagent.ATTUNED_TENGAM), INGOT).amount(1))),
                CHEMICAL_REACTIONS.run(REACTOR, "attuned_tengam_ingot", 1600, 7864320));
        catalog.formulate("workpiece/highly_reflective_mirror",
                new Formulation(
                        "Coat one germanium plate with the entire zinc charge. Keep the mirror as a workpiece.",
                        amounts(Species.stream("gtceu:germanium", PLATE).amount(1), HYDROGEN_SULFIDE.amount(1000),
                                Species.stream("gtceu:zinc", LIQUID).amount(144)),
                        amounts(keys.item(PackReagent.HIGHLY_REFLECTIVE_MIRROR).amount(1))),
                CHEMICAL_REACTIONS.run(REACTOR, "highly_reflective_mirror", 240, 710000).inCleanroom());
        catalog.formulate("workpiece/b27supplement",
                new Formulation(
                        "Combine five equal liquid feeds into one sterile supplement lot.",
                        amounts(Species.stream("gregtech_chemistry:catalase", LIQUID).amount(1000),
                                Species.stream("gregtech_chemistry:linoleic_acid", LIQUID).amount(1000),
                                Species.stream("gregtech_chemistry:biotin", LIQUID).amount(1000),
                                reagent("ethanolamine", "C2H7NO").amount(1000),
                                reagent("vitamin_a", "C20H30O").amount(1000)),
                        amounts(keys.liquid(PackReagent.B27_SUPPLEMENT).amount(5000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "b27supplement", 150, 7680).inRoom(Room.STERILE));
        catalog.formulate("workpiece/cosmic_computing_mixture",
                new Formulation(
                        "Combine three particle streams over retained nanites. Collect the full gas volume.",
                        amounts(Species.stream(keys.id(PackReagent.GLUONS), GAS).amount(1000),
                                Species.stream(keys.id(PackReagent.HEAVY_QUARKS), GAS).amount(1000),
                                Species.stream(keys.id(PackReagent.HEAVY_LEPTON_MIXTURE), GAS).amount(1000)),
                        amounts(Species.stream(keys.id(PackReagent.COSMIC_COMPUTING_MIXTURE), GAS).amount(3000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "cosmic_computing_mixture", 100, 24000000).inCleanroom()
                        .using(Species.stream(keys.id(PackReagent.VIBRANIUM), NANITES).amount(1)));
        catalog.formulate("workpiece/cosmic_superconductor",
                new Formulation(
                        "The law cleanroom binds one powder charge into the superconducting fluid. The carrier is spent.",
                        amounts(LargeReactorFinishing.RHENIUM_COMPLEX.amount(125),
                                Species.stream("gregtech_chemistry:actinium_superhydride", DUST).amount(39),
                                keys.dust(PackReagent.CHARGED_CAESIUM_CERIUM_COBALT_INDIUM).amount(14),
                                Species.stream(keys.id(PackReagent.LIGHT_QUARKS), GAS).amount(10000),
                                Species.stream(keys.id(PackReagent.FREE_ALPHA_GAS), GAS).amount(1000)),
                        amounts(keys.liquid(PackReagent.COSMIC_SUPERCONDUCTOR).amount(10000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "cosmic_superconductor", 600, 125829120).inRoom(Room.LAW));
        catalog.formulate("workpiece/interface_supramolecular_self_assembly_mfpc_dust",
                new Formulation(
                        "One illuminated workpiece takes the resin coat. Collect the dilute acid wash separately.",
                        amounts(keys.dust(PackReagent.SOL_GEL_QD_INTERFACE_MODIFIED_MFPC).amount(1),
                                Species.stream("gregtech_chemistry:polyurethaneresin", LIQUID).amount(1000),
                                SULFURIC_ACID.amount(1000), WATER.amount(500)),
                        amounts(keys.dust(PackReagent.INTERFACE_SUPRAMOLECULAR_SELF_ASSEMBLY_MFPC).amount(1),
                                DILUTED_SULFURIC.amount(1500))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "interface_supramolecular_self_assembly_mfpc_dust", 1222, 1638)
                        .using(Species.item("gtceu:blacklight").amount(1)));
        catalog.formulate("workpiece/nano_gold_deposited_carbon_nanotube_modified_nhs_lipoic_ester_q_dot_dust",
                new Formulation(
                        "Apply one ester charge to each coated nanotube. Retain both liquid baths.",
                        amounts(keys.dust(PackReagent.NANO_GOLD_DEPOSITED_CARBON_NANOTUBE).amount(1),
                                N_HYDROXYSUCCINIMIDE_LIPOIC_ESTER.amount(1)),
                        amounts(keys.dust(PackReagent.NANO_GOLD_MODIFIED_QDOT).amount(1))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR,
                        "nano_gold_deposited_carbon_nanotube_modified_nhs_lipoic_ester_q_dot_dust", 1222, 1638)
                        .using(CYCLOHEXANE.amount(3000), reagent("pyridine", "C5H5N").amount(1000)));
        catalog.formulate("workpiece/optical_wafer",
                new Formulation(
                        "One wafer takes the nanites and both nanotube coatings. The carrier salt is spent.",
                        amounts(salt("francium_caesium_cadmium_bromide", 10, "Br6Cd2CsFr").amount(2),
                                keys.item(PackReagent.PHOTON_CARRYING_WAFER).amount(1),
                                Species.stream("gtceu:glowstone", NANITES).amount(1),
                                Species.stream("gregtech_chemistry:seaborgium_doped_nanotubes", LIQUID).amount(144),
                                Species.stream("gregtech_chemistry:carbon_nanotubes", LIQUID).amount(144)),
                        amounts(keys.item(PackReagent.OPTICAL_WAFER).amount(1))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "optical_wafer", 400, 1966080).inCleanroom());
        catalog.formulate("workpiece/organic_molecule_energy_storage_cathode",
                new Formulation(
                        "Form the discharged organic electrolyte over reusable copper nanites. Consume the salt and " +
                        "surfactant.",
                        amounts(salt("lithium_bis_trifluoromethanesulfonylimide", 16, "C2F6LiNO4S2").amount(1),
                                salt("ctab", 1, "BrC19H42N").amount(1),
                                reagent("ditert_butyl_1_methoxy_methoxyethoxy_benzene", "C15H24O3").amount(2000),
                                reagent("dimethoxyethane", "C4H10O2").amount(4000)),
                        amounts(Species.stream("gregtech_chemistry:organic_molecule", DISCHARGED).amount(16000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "organic_molecule_energy_storage_cathode", 120, 2400)
                        .using(Species.stream("gtceu:copper", NANITES).amount(1)));
        catalog.formulate("workpiece/preformed_boron_oxygen_framework_dust",
                new Formulation(
                        "One ceramic support grain captures the framework precursor. The peroxide wash leaves as water.",
                        amounts(salt("decaborane", 24, "B10H14").amount(1),
                                Species.stream(keys.id(PackReagent.ALUMINUM_OXYNITRIDE_GLASS_CERAMIC), TINY_DUST)
                                        .amount(1),
                                HYDROGEN_PEROXIDE.amount(1000)),
                        amounts(Species.stream("gregtech_chemistry:preformed_boron_oxygen_framework", DUST).amount(1),
                                WATER.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "preformed_boron_oxygen_framework_dust", 200, 30000));
        catalog.formulate("workpiece/superconducting_ion_energy_release_anode",
                new Formulation(
                        "Use the quantanium and sunnarium bath to make one discharged electrolyte lot.",
                        amounts(keys.liquid(PackReagent.PHANTOMIC_ELECTROLYTE_BUFFER).amount(10000),
                                ULTRA_LOW_VISCOSITY_IONIC_CARRIER.amount(10000), PROPYLENE_CARBONATE.amount(2000),
                                keys.liquid(PackReagent.QUANTANIUM).amount(800),
                                keys.liquid(PackReagent.SUNNARIUM).amount(10)),
                        amounts(SUPERCONDUCTING_ION.amount(32000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "superconducting_ion_energy_release_anode", 120, 2400));
        catalog.formulate("workpiece/superconducting_ion_energy_release_cathode",
                new Formulation(
                        "The etrium route consumes the aerographene support to make the same discharged grade.",
                        amounts(keys.item(PackReagent.AEROGRAPHENE).amount(1),
                                keys.liquid(PackReagent.PHANTOMIC_ELECTROLYTE_BUFFER).amount(10000),
                                ULTRA_LOW_VISCOSITY_IONIC_CARRIER.amount(10000), PROPYLENE_CARBONATE.amount(2000),
                                keys.liquid(PackReagent.ETRIUM).amount(800)),
                        amounts(SUPERCONDUCTING_ION.amount(32000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "superconducting_ion_energy_release_cathode", 120, 2400));
    }

    static void register(ReactionCatalog.Builder catalog) {
        large(catalog);
        catalog.formulate("workpiece/chromic_acid_waste_recycle",
                new Formulation(
                        "Treat spent plating liquor with both acids. Only two small chromium dusts are recoverable.",
                        amounts(dust("zinc", 1, "Zn").amount(4), dust("iron", 1, "Fe").amount(4),
                                Species.stream("gregtech_chemistry:chromic_acid_waste", LIQUID).amount(2500),
                                HYDROCHLORIC_ACID.amount(9000), SULFURIC_ACID.amount(500)),
                        amounts(salt("zinc_sulfate", 6, "O4SZn").amount(3),
                                Species.stream("gtceu:chromium", SMALL_DUST).amount(2), IRON_CHLORIDE.amount(3000))),
                CHEMICAL_REACTIONS.run(REACTOR, "chromic_acid_waste_recycle", 400, 480));
        catalog.formulate("workpiece/ferrocene",
                new Formulation(
                        "One bed of sieving pellets leaves wet. The liquid cut contains the isolated ferrocene.",
                        amounts(Species.stream("gregtech_chemistry:zeolite_sieving_pellets", DUST).amount(1),
                                liquid("iron_ii_chloride", "Cl2Fe").amount(1000),
                                reagent("cyclopentadiene", "C5H6").amount(2000), WATER.amount(2000)),
                        amounts(Species.stream("gregtech_chemistry:wet_zeolite_sieving_pellets", DUST).amount(1),
                                DILUTED_HCL.amount(4000), reagent("ferrocene", "C10H10Fe").amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "ferrocene", 200, 30720));
        catalog.formulate("workpiece/hexanitrohexaaxaisowurtzitane_dust",
                new Formulation(
                        "The silica bed and wash liquor are spent during purification of the crude powder.",
                        amounts(salt("crude_hexanitrohexaaxaisowurtzitane", 36, "C6H6N12O12").amount(36),
                                Species.stream("gregtech_chemistry:silica_gel", DUST).amount(3),
                                reagent("ethylenediamine", "C2H8N2").amount(1000)),
                        amounts(salt("hexanitrohexaaxaisowurtzitane", 36, "C6H6N12O12").amount(36))),
                CHEMICAL_REACTIONS.run(REACTOR, "hexanitrohexaaxaisowurtzitane_dust", 100, 1920).inCleanroom());
        catalog.formulate("workpiece/hmxexplosive_dust",
                new Formulation(
                        "Use the fixed explosive grade per charge. The anhydride bath stays in the reactor.",
                        amounts(salt("hexamethylenetetramine", 22, "C6H12N4").amount(22),
                                reagent("fuming_nitric_acid", "HNO3").amount(2000)),
                        amounts(Species.stream("gregtech_chemistry:hmxexplosive", DUST).amount(1))),
                CHEMICAL_REACTIONS.run(REACTOR, "hmxexplosive_dust", 20, 1024)
                        .using(ACETIC_ANHYDRIDE.amount(1000)));
        catalog.formulate("workpiece/quantum_dots",
                new Formulation(
                        "Disperse one selenium and one cadmium charge in the ligand bath. Discard excess carrier.",
                        amounts(dust("selenium", 1, "Se").amount(1), dust("cadmium", 1, "Cd").amount(1),
                                reagent("stearic_acid", "C18H36O2").amount(1000),
                                reagent("tricotylphosphine", "C24H51P").amount(1000)),
                        amounts(Species.stream("gregtech_chemistry:quantum_dots", LIQUID).amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "quantum_dots", 160, 5000000).inCleanroom());
        catalog.formulate("workpiece/rare_earth_chlorides",
                new Formulation(
                        "Each bucket of suspension carries three hydroxide dusts from the ten-bucket leaching charge.",
                        amounts(Species.stream("gregtech_chemistry:rare_earth_hydroxides", LIQUID).amount(1000),
                                HYDROCHLORIC_ACID.amount(1000)),
                        amounts(SODIUM_HYDROXIDE.amount(3),
                                Species.stream("gregtech_chemistry:rare_earth_chlorides", LIQUID).amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "rare_earth_chlorides", 120, 30));
        catalog.formulate("workpiece/tris_hydrochloride",
                new Formulation(
                        "Use the measured concentration of buffer per acid dose. Separate the displaced water.",
                        amounts(reagent("tris", "C4H11NO3").amount(5000), HYDROCHLORIC_ACID.amount(500)),
                        amounts(Species.stream("gregtech_chemistry:tris_hydrochloride_solution", LIQUID).amount(5000),
                                WATER.amount(500))),
                CHEMICAL_REACTIONS.run(REACTOR, "tris_hydrochloride", 60, 120));
        catalog.formulate("workpiece/uranium_sulfate_waste_solution",
                new Formulation(
                        "One impure dust yields one cleaned dust. The soluble impurities leave with the acid.",
                        amounts(Species.stream("gtceu:uraninite", IMPURE_DUST).amount(1),
                                SULFURIC_ACID.amount(1000)),
                        amounts(Species.stream("gtceu:uraninite", DUST).amount(1),
                                Species.stream("gregtech_chemistry:uranium_sulfate_waste_solution", LIQUID)
                                        .amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "uranium_sulfate_waste_solution", 200, 120));
    }

    private static void large(ReactionCatalog.Builder catalog) {
        catalog.formulate("workpiece/bis_cyclopentadienyl_hafnium_oxide_dust",
                new Formulation(
                        "Isolate seven dusts of supported oxide. The mother liquor retains the lithium.",
                        amounts(dust("hafnium", 1, "Hf").amount(2),
                                reagent("lithium_cyclopentadienide", "LiC5H5").amount(4000), OXYGEN.amount(2000)),
                        amounts(Species.stream("gregtech_chemistry:bis_cyclopentadienyl_hafnium_oxide", DUST).amount(7))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "bis_cyclopentadienyl_hafnium_oxide_dust", 250, 640));
        catalog.formulate("workpiece/co_ac_ab_dust",
                new Formulation(
                        "Deposit carbon and cobalt on the polymer plate. Collect only the measured gas cuts.",
                        amounts(Species.stream("gtceu:charcoal", DUST).amount(2), dust("cobalt", 1, "Co").amount(1),
                                Species.stream("gtceu:polybenzimidazole", PLATE).amount(1),
                                gas("steam", "H2O").amount(1000), reagent("acetylene", "C2H2").amount(1000)),
                        amounts(Species.stream("gregtech_chemistry:co_ac_ab", DUST).amount(1),
                                HYDROGEN.amount(4000), CARBON_MONOXIDE.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "co_ac_ab_dust", 20, 1966080).inCleanroom());
        catalog.formulate("workpiece/cycloparaphenylene",
                new Formulation(
                        "Separate the metal residues and volatile cuts from the measured ring fraction.",
                        amounts(salt("dichlorocyclooctadieneplatinium", 23, "C8H12Cl2Pt").amount(23),
                                CARBON.amount(8), salt("diiodobiphenyl", 22, "C12H8I2").amount(4),
                                reagent("trimethyltin_chloride", "C3ClH9Sn").amount(4000),
                                SILVER_TETRAFLUOROBORATE.amount(6000)),
                        amounts(dust("platinum_raw", 3, "Cl2Pt").amount(3), dust("silver", 1, "Ag").amount(6),
                                Species.stream("gregtech_chemistry:cycloparaphenylene", LIQUID).amount(10000),
                                reagent("boron_fluoride", "BF3").amount(2000),
                                Species.stream("gregtech_chemistry:1_octene", LIQUID).amount(3000),
                                HYDROFLUORIC_ACID.amount(6000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "cycloparaphenylene", 200, 1966080).inCleanroom());
        catalog.formulate("workpiece/emulsified_dye_carrier_resin",
                new Formulation(
                        "The three monomers define the emulsion by volume. No free monomer is recovered.",
                        amounts(STYRENE.amount(5000), reagent("acrylic_acid", "C3H4O2").amount(2000),
                                ETHYL_ACRYLATE.amount(3000)),
                        amounts(Species.stream("gregtech_chemistry:emulsified_dye_carrier_resin", LIQUID).amount(10000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "emulsified_dye_carrier_resin", 300, 8100));
        catalog.formulate("workpiece/liquidcrystalkevlar",
                new Formulation(
                        "The calcium salt and solvent condition the spinning dope. The polymer is metered by volume.",
                        amounts(CALCIUM_CHLORIDE.amount(1),
                                salt("terephthaloyl_chloride", 16, "C8H4Cl2O2").amount(9),
                                salt("p_phenylenediamine", 16, "C6H8N2").amount(9),
                                reagent("nmethylpyrolidone", "C5H9NO").amount(1000)),
                        amounts(Species.stream("gregtech_chemistry:liquidcrystalkevlar", LIQUID).amount(9000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "liquidcrystalkevlar", 160, 524288));
        catalog.formulate("workpiece/n_hydroxysuccinimide_lipoic_ester_dust",
                new Formulation(
                        "One full powder charge functionalizes a batch of lipoic acid. Isolate one ester workpiece.",
                        amounts(salt("n_hydroxysuccinimide", 13, "C4H5NO3").amount(13),
                                Species.stream("gregtech_chemistry:lipoic_acid", LIQUID).amount(1000)),
                        amounts(N_HYDROXYSUCCINIMIDE_LIPOIC_ESTER.amount(1), WATER.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "n_hydroxysuccinimide_lipoic_ester_dust", 1666, 1666));
        catalog.formulate("workpiece/pcbs",
                new Formulation(
                        "Spend the supported catalyst on this fullerene blend. Collect all three volatile fractions.",
                        amounts(salt("fullerene", 1, "C60").amount(8),
                                Species.stream("gregtech_chemistry:dmap", CATALYST).amount(1),
                                reagent("phenylpentanoic_acid", "C11H14O2").amount(8000),
                                reagent("dichloromethane", "CCl2H2").amount(8000), STYRENE.amount(7000),
                                CHLOROBENZENE.amount(8000), reagent("dimethyl_sulfide", "C2H6S").amount(8000)),
                        amounts(TOLUENE.amount(8000), HYDROGEN_SULFIDE.amount(8000),
                                HYDROCHLORIC_ACID.amount(24000),
                                Species.stream("gregtech_chemistry:pcbs", LIQUID).amount(8000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "pcbs", 80, 31457280).inCleanroom());
        catalog.formulate("workpiece/pedot",
                new Formulation(
                        "Oxidize over retained persulfate. The iron support and styrene carrier are spent.",
                        amounts(Species.stream("gregtech_chemistry:iron_sulfate", CATALYST).amount(1),
                                reagent("ethylenedioxythiophene", "C6H6O2S").amount(1000),
                                SULFURIC_ACID.amount(1000), STYRENE.amount(1000), WATER.amount(500)),
                        amounts(Species.stream("gregtech_chemistry:pedot", DUST).amount(1),
                                DILUTED_SULFURIC.amount(1500))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "pedot", 320, 1920)
                        .using(liquid("sodium_persulfate", "Na2O8S2").amount(1000)));
        catalog.formulate("workpiece/photopolymer",
                new Formulation(
                        "Keep the measured photopolymer lot separate from the precipitated salts and brine.",
                        amounts(salt("cyclopentadienyl_titanium_trichloride", 23, "C10Cl2H10Ti").amount(69),
                                dust("ice", 1, "H2O").amount(42),
                                salt("silver_perchlorate", 6, "AgClO4").amount(12),
                                reagent("phenylsodium", "C6H5Na").amount(8000),
                                SILVER_TETRAFLUOROBORATE.amount(2000), HYDROCHLORIC_ACID.amount(2000),
                                reagent("n_difluorophenylpyrrole", "C10F2H7N").amount(6000),
                                reagent("tetraethylammonium_bromide", "BrC8H20N").amount(2000)),
                        amounts(salt("silver_chloride", 2, "AgCl").amount(8),
                                salt("sodium_bromide", 2, "NaBr").amount(4), SALT_WATER.amount(6000),
                                Species.stream("gregtech_chemistry:photopolymer", LIQUID).amount(8000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "photopolymer", 340, 30720).inCleanroom());
        catalog.formulate("workpiece/photoresist",
                new Formulation(
                        "Two monomer feeds and a titanium additive give one isolated resist fraction.",
                        amounts(ETHYL_ACRYLATE.amount(1000), STYRENE.amount(1000),
                                TITANIUM_TETRACHLORIDE.amount(100)),
                        amounts(Species.stream("gregtech_chemistry:photoresist", LIQUID).amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "photoresist", 800, 1920).inCleanroom());
        catalog.formulate("workpiece/salt_duserrt",
                new Formulation(
                        "Precipitate the salt and copper. The isolated vinyl mixture has no single molecular grade.",
                        amounts(salt("copper_acetylide", 1, "Cu2C2").amount(2),
                                salt("sodium_borohydride", 6, "BH4Na").amount(6), DICHLOROBENZENE.amount(1000),
                                HYDROCHLORIC_ACID.amount(2000)),
                        amounts(SALT.amount(2), dust("copper", 1, "Cu").amount(4),
                                Species.stream("gregtech_chemistry:divinylbenzene_mixture", LIQUID).amount(1000),
                                Species.of("gregtech_chemistry:boron_trichloride", GAS, 1000, "BCl3").amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "salt_duserrt", 512, 512));
        catalog.formulate("workpiece/sulfonated_poly_arylene_ether_sulfone_random_copolymer_dust",
                new Formulation(
                        "Collect the sulfonated polymer as a measured powder. Solvent and initiator are spent.",
                        amounts(dust("potassium_carbonate", 6, "CK2O3").amount(1),
                                salt("benzoyl_peroxide", 28, "C14H10O4").amount(1),
                                reagent("dichlorodiphenylsulfone", "C12H8Cl2O2S").amount(6000),
                                reagent("difluorodiphenylsulfone", "C12H8F2O2S").amount(4000),
                                reagent("disulfonate_dichlorodiphenylsulfone", "C12H6Cl2O6S3").amount(4000),
                                reagent("dimethylacetamide", "C4H9NO").amount(8000), TOLUENE.amount(2000)),
                        amounts(Species.stream("gregtech_chemistry:sulfonated_poly_arylene_ether_sulfone_random_copolymer",
                                        DUST).amount(26),
                                WATER.amount(10000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR,
                        "sulfonated_poly_arylene_ether_sulfone_random_copolymer_dust", 1400, 140300));
        catalog.formulate("workpiece/unfolded_fullerene_dust",
                new Formulation(
                        "Unfold the carbon feed on a spent chloride support. Only one precursor passes inspection.",
                        amounts(Species.stream("gregtech_chemistry:ti_al_chloride", CATALYST).amount(1),
                                salt("benzophenanthrenylacetonitrile", 34, "C20H13N").amount(102)),
                        amounts(Species.stream("gregtech_chemistry:unfolded_fullerene", DUST).amount(1))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "unfolded_fullerene_dust", 250, 7680).inCleanroom());
    }
}
