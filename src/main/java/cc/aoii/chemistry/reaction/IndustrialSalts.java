// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Only listed acid, base and salt pairs are admitted. Each machine consumes the balanced charge. */
final class IndustrialSalts {
    static final Species ALUMINIUM = dust("aluminium", 1, "Al");
    static final Species ALUMINIUM_CHLORIDE = salt("aluminium_chloride", 4, "AlCl3");
    static final Species GERMANIUM = dust("germanium", 1, "Ge");
    static final Species GERMANIA = salt("germanium_dioxide", 3, "GeO2");
    static final Species HAFNIA = salt("hafnium_oxide", 3, "HfO2");
    static final Species HAFNIUM_CHLORIDE = salt("hafnium_chloride", 5, "HfCl4");
    static final Species IODINE = dust("iodine", 1, "I");
    static final Species PHOSPHORUS = dust("phosphorus", 1, "P");
    static final Species POTASSIUM_SULFATE = dust("potassium_sulfate", 7, "K2SO4");
    static final Species RHENIUM = dust("rhenium", 1, "Re");
    static final Species SILVER_OXIDE = salt("silver_oxide", 3, "Ag2O");
    static final Species TUNGSTEN_OXIDE = salt("tungsten_trioxide", 4, "WO3");

    private static final Species BARIUM = dust("barium", 1, "Ba");
    private static final Species BARIUM_SULFIDE = dust("barium_sulfide", 2, "BaS");
    private static final Species BROMINE = liquid("bromine", "Br");
    private static final Species POTASSIUM = dust("potassium", 1, "K");
    private static final Species SILVER_CHLORIDE = salt("silver_chloride", 2, "AgCl");
    private static final Species SODIUM_NITRITE = dust("sodium_nitrite", 4, "NaNO2");

    private final ReactionCatalog.Builder catalog;

    IndustrialSalts(ReactionCatalog.Builder catalog) {
        this.catalog = catalog;
    }

    static Species salt(String path, int units, String formula) {
        return Species.of("gregtech_chemistry:" + path, DUST, units, formula);
    }

    static Species reagent(String path, String formula) {
        return Species.of("gregtech_chemistry:" + path, LIQUID, 1000, formula);
    }

    void register() {
        alkalis();
        halides();
        nitrates();
        sulfates();
        ammonium();
        borates();
        metals();
    }

    private void step(String path, int ticks, int power, Equation equation) {
        step(CHEMICAL_REACTIONS.run(REACTOR, path, ticks, power), equation);
    }

    private void step(ReactionCatalog.Route route, Equation equation) {
        catalog.add("salt/" + route.path(), RULE, equation, route);
    }

    private void combine(String path, int ticks, int power, int circuit, Species a, Species b, Species product) {
        var route = CHEMICAL_REACTIONS.run(REACTOR, path, ticks, power);
        step(circuit == 0 ? route : route.circuit(circuit), balance(of(a, b), of(product)));
    }

    private void alkalis() {
        alkali(SODIUM, SODIUM_HYDROXIDE, salt("sodium_oxide", 3, "Na2O"), 60);
        alkali(POTASSIUM, POTASSIUM_HYDROXIDE, dust("potash", 3, "K2O"), 120);
        step("barium_hydroxide_dust", 100, 120, balance(of(BARIUM, WATER),
                of(salt("barium_hydroxide", 5, "BaO2H2"), HYDROGEN)).discard(HYDROGEN, 1000));
        step("potassium_bisulfite_dust", 160, 480,
                balance(of(dust("potassium_carbonate", 6, "K2CO3"), SULFUR_DIOXIDE, WATER),
                        of(salt("potassium_bisulfite", 6, "KHSO3"), CARBON_DIOXIDE)));
    }

    private void alkali(Species metal, Species hydroxide, Species oxide, int ticks) {
        combine(oxide.path() + "_dust", ticks, 7, 1, metal, OXYGEN, oxide);
        // The direct wet-metal route recovers two dusts. The third stays in the wash.
        step(hydroxide.path() + "_dust", 60, 30,
                balance(of(metal, WATER), of(hydroxide, HYDROGEN)).discard(hydroxide, 1));
    }

    private void halides() {
        var sodiumFluoride = salt("sodium_fluoride", 2, "NaF");
        var aluminiumFluoride = salt("aluminium_trifluoride", 4, "AlF3");
        step(CHEMICAL_REACTIONS.run(REACTOR, "sodium_fluoride_dust", 60, 30).circuit(2),
                balance(of(SODIUM, HYDROFLUORIC_ACID), of(sodiumFluoride, HYDROGEN)));
        combine("aluminium_trifluoride", 400, 120, 6, ALUMINIUM, FLUORINE, aluminiumFluoride);
        combine("aluminium_trifluoride_dust_a", 120, 120, 0, sodiumFluoride, aluminiumFluoride,
                reagent("sodium_hexafluoroaluminate", "Na3AlF6"));
        combine("potassium_bromide_dust", 160, 120, 0, POTASSIUM, BROMINE, salt("potassium_bromide", 2, "KBr"));
        combine("potassium_fluoride_dust", 200, 30, 0, POTASSIUM, FLUORINE, salt("potassium_fluoride", 2, "KF"));
        combine("caesium_iodide_dust", 100, 30, 0, dust("caesium", 1, "Cs"), IODINE, salt("caesium_iodide", 2, "CsI"));
        combine("iodine_monochloride", 260, 120, 0, IODINE, CHLORINE, reagent("iodine_monochloride", "ICl"));
        combine("lithium_chloride_dust", 125, 120, 1, dust("lithium", 1, "Li"), CHLORINE,
                dust("lithium_chloride", 2, "LiCl"));
        combine("aluminium_chloride", 300, 120, 1, ALUMINIUM, CHLORINE, ALUMINIUM_CHLORIDE);
        combine("silver_chloride_dust", 80, 120, 0, dust("silver", 1, "Ag"), CHLORINE, SILVER_CHLORIDE);
        step("barium_chloride_dust", 60, 120,
                balance(of(BARIUM, HYDROCHLORIC_ACID), of(salt("barium_chloride", 3, "BaCl2"), HYDROGEN)));
        step("thallium_chloride_dust", 100, 120, balance(of(dust("thallium", 1, "Tl"), HYDROCHLORIC_ACID),
                of(salt("thallium_chloride", 2, "TlCl"), HYDROGEN)));
        step(CHEMICAL_REACTIONS.run(REACTOR, "magnesium_chloride_dust", 100, 480).circuit(5),
                balance(of(MAGNESIUM, HYDROCHLORIC_ACID), of(MAGNESIUM_CHLORIDE, HYDROGEN)));
        var trichloride = reagent("phosphorus_trichloride", "PCl3");
        combine("phosphorus_trichloride", 60, 30, 0, PHOSPHORUS, CHLORINE, trichloride);
        step(CHEMICAL_REACTIONS.run(LARGE_REACTOR, "phosphorus_pentachloride", 120, 480).circuit(2),
                balance(of(trichloride, CHLORINE), of(reagent("phosphorus_pentachloride", "PCl5"))));
        catalog.add("salt/thionyl_chloride", HANDWRITTEN, new Equation(
                        amounts(SULFUR.amount(1), SULFUR_TRIOXIDE.amount(1000), CHLORINE.amount(2000)),
                        amounts(reagent("thionyl_chloride", "SOCl2").amount(1000), SULFUR_DIOXIDE.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "thionyl_chloride", 100, 120));
    }

    private void nitrates() {
        var yttria = salt("yttrium_oxide", 5, "Y2O3");
        catalog.add("salt/yttrium_oxide", HANDWRITTEN, new Equation(
                        amounts(dust("yttrium", 1, "Y").amount(2), SULFURIC_ACID.amount(1000)),
                        amounts(yttria.amount(5), HYDROGEN_SULFIDE.amount(1000), OXYGEN.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "yttrium_oxide", 100, 480));
        nitrate("yttrium", yttria, 13, "YN3O9", WATER, 3000);
        nitrate("copper", dust("copper", 1, "Cu"), 9, "CuN2O6", HYDROGEN, 2000);
        nitrate("barium", BARIUM_SULFIDE, 9, "BaN2O6", HYDROGEN_SULFIDE, 1000);
        step("silver_nitrate_dust_chemical_compound", 150, 125,
                balance(of(SILVER_OXIDE, NITRIC_ACID), of(salt("silver_nitrate", 5, "AgNO3"), WATER)));
        step("nitrous_acid", 80, 30, balance(of(SODIUM_NITRITE, SULFURIC_ACID),
                of(SODIUM_BISULFATE, reagent("nitrous_acid", "HNO2"))));
        var solution = Species.solution("gregtech_chemistry:sodium_nitrate_solution", 1000,
                salt("sodium_nitrate", 5, "NaNO3"), WATER);
        // This catalyst has a composite backing. Preserve the original consumption of one complete item.
        catalog.formulate("salt/sodium_nitrite_dust", new Formulation("One supported CoAcAb catalyst is spent.",
                        amounts(Species.stream("gregtech_chemistry:co_ac_ab", CATALYST).amount(1), solution.amount(1000)),
                        amounts(SODIUM_NITRITE.amount(4), OXYGEN.amount(1000), WATER.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_nitrite_dust", 300, 30));
    }

    private void nitrate(String name, Species feed, int units, String formula, Species residue, int amount) {
        var path = name + "_nitrate";
        step(path, 240, 120, balance(of(feed, NITRIC_ACID), of(salt(path, units, formula), residue))
                .discard(residue, amount));
    }

    private void sulfates() {
        step(CHEMICAL_REACTIONS.run(REACTOR, "iron_sulfate", 250, 30).circuit(4),
                balance(of(dust("iron", 1, "Fe"), SULFURIC_ACID), of(salt("iron_sulfate", 6, "FeSO4"), HYDROGEN)));
        step("sodium_sulfate_dust", 120, 7, balance(of(SODIUM, SULFURIC_ACID),
                of(salt("sodium_sulfate", 7, "Na2SO4"), HYDROGEN)));
        step("strontium_sulfate_dust", 50, 1920, balance(of(dust("strontium", 1, "Sr"), SULFURIC_ACID),
                of(salt("strontium_sulfate", 6, "SrSO4"), HYDROGEN)).discard(HYDROGEN, 1000));
        step(CHEMICAL_REACTIONS.run(LARGE_REACTOR, "aluminium_sulfite_dust", 400, 30720).circuit(24),
                balance(of(ALUMINIUM, SULFURIC_ACID), of(dust("aluminium_sulfite", 14, "Al2S3O9"), WATER)));
        step(CHEMICAL_REACTIONS.run(LARGE_REACTOR, "barium_sulfide_dust", 200, 7680).circuit(24),
                balance(of(dust("barite", 6, "BaSO4"), HYDROGEN), of(BARIUM_SULFIDE, WATER)));
        step("selenium_oxide_dust", 260, 120, balance(of(salt("selenium_oxide", 3, "SeO2"), SULFUR_DIOXIDE),
                of(dust("selenium", 1, "Se"), SULFUR_TRIOXIDE)));
    }

    private void ammonium() {
        var hydrobromic = reagent("hydrobromic_acid", "HBr");
        combine("hydrobromic_acid", 300, 480, 0, BROMINE, HYDROGEN, hydrobromic);
        combine("ammonium_bromide_dust", 120, 60, 1, hydrobromic, AMMONIA, salt("ammonium_bromide", 6, "NH4Br"));
        combine("ammonium_nitrate_solution", 60, 120, 0, AMMONIA, NITRIC_ACID, reagent("ammonium_nitrate_solution", "N2H4O3"));
        // The GT grade is two dusts per NH4Cl throughout the Solvay and platinum lines.
        combine("ammonium_chloride_dust", 120, 30, 0, HYDROCHLORIC_ACID, AMMONIA, AMMONIUM_CHLORIDE);
        var hexamine = salt("hexamethylenetetramine", 22, "C6H12N4");
        catalog.add("salt/benzylamine", HANDWRITTEN,
                new Equation(amounts(hexamine.amount(22), WATER.amount(6000), HYDROCHLORIC_ACID.amount(2000),
                                reagent("benzyl_chloride", "C7H7Cl").amount(1000)),
                        amounts(AMMONIUM_CHLORIDE.amount(6), reagent("benzylamine", "C7H9N").amount(1000),
                                OrganicSpecies.FORMALDEHYDE.amount(6000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "benzylamine", 200, 7680));
        var promoter = Species.of("gtceu:potassium_dichromate", TINY_DUST, 99, "K2Cr2O7");
        var cyanide = gas("hydrogen_cyanide", "HCN");
        var citric = new Equation(amounts(HYPOCHLOROUS_ACID.amount(1000), HYDROCHLORIC_ACID.amount(2000),
                        OrganicSpecies.GLYCEROL.amount(1000), WATER.amount(3000), cyanide.amount(3000)),
                amounts(AMMONIUM_CHLORIDE.amount(6), reagent("citric_acid", "C6H8O7").amount(1000)));
        catalog.add("salt/citric_acid", HANDWRITTEN, citric.consumeAid(promoter.amount(1))
                        .inputOrder(promoter, HYPOCHLOROUS_ACID, HYDROCHLORIC_ACID, OrganicSpecies.GLYCEROL, WATER, cyanide),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "citric_acid", 240, 1920).circuit(4));
        var perrhenate = reagent("ammonium_perrhenate", "NH4ReO4");
        catalog.recover("salt/perrhenate", Recovery.of("Recover perrhenate from mixed sulfur-bearing liquor.",
                        amounts(Species.stream("gregtech_chemistry:rhenium_sulfuric_solution", LIQUID).amount(1000),
                                AMMONIA.amount(1000)), amounts(perrhenate.amount(1000), HYDROGEN_SULFIDE.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "ammonium_perrhenate", 150, 480));
        step("rhenium_dust", 80, 1920, balance(of(perrhenate, HYDROGEN), of(RHENIUM, AMMONIA, WATER)));
    }

    private void borates() {
        var borax = dust("borax", 23, "Na2B4H20O17");
        var boric = reagent("boric_acide", "H3BO3");
        step("boric_acide", 150, 120, balance(of(borax, HYDROCHLORIC_ACID), of(SALT, boric, WATER)));
        step("fluoroboric_acide", 150, 120,
                balance(of(boric, HYDROFLUORIC_ACID), of(reagent("fluoroboric_acide", "HBF4"), WATER)));
        step("boron_fluoride", 200, 480,
                balance(of(salt("boron_trioxide", 5, "B2O3"), HYDROFLUORIC_ACID), of(reagent("boron_fluoride", "BF3"), WATER))
                        .discard(WATER, 3000));
    }

    private void metals() {
        combine("germanium_dioxide_dust", 400, 120, 0, GERMANIUM, OXYGEN, GERMANIA);
        step(CHEMICAL_REACTIONS.run(LARGE_REACTOR, "osmium_tetroxide_dust", 120, 20).circuit(3),
                balance(of(dust("osmium", 1, "Os"), OXYGEN), of(dust("osmium_tetroxide", 5, "OsO4"))));
        step("tungsten_trioxide_dust", 200, 480,
                balance(of(dust("tungsten_carbide", 2, "WC"), OXYGEN), of(TUNGSTEN_OXIDE, CARBON_MONOXIDE)));
        step("tungsten_dust", 60, 120,
                balance(of(TUNGSTEN_OXIDE, HYDROGEN), of(dust("tungsten", 1, "W"), WATER)));
        // One bucket of HCl stays in the discarded liquor, one in the dilute product.
        catalog.add("salt/silver_oxide", PARAMETERIZED, new Equation(
                        amounts(SILVER_CHLORIDE.amount(4), WATER.amount(2000)),
                        amounts(SILVER_OXIDE.amount(3), DILUTED_HCL.amount(2000)),
                        amounts(HYDROCHLORIC_ACID.amount(1000)), ""),
                CHEMICAL_REACTIONS.run(REACTOR, "silver_oxide_dust", 100, 30).using(SODIUM_HYDROXIDE.amount(1)));
        step("hafnium_chloride_dust", 150, 120,
                balance(of(HAFNIA, CARBON, CHLORINE), of(HAFNIUM_CHLORIDE, CARBON_DIOXIDE)));
        var oxychloride = Species.stream("gregtech_chemistry:zirconiu_hafnium_oxychloride", LIQUID);
        var chloride = Species.stream("gregtech_chemistry:zirconium_hafnium_chloride", LIQUID);
        catalog.recover("salt/oxychloride", Recovery.of("A mixed zirconium and hafnium chloride wash.",
                        amounts(chloride.amount(1000), WATER.amount(1000)),
                        amounts(oxychloride.amount(1000), DILUTED_HCL.amount(2000))),
                CHEMICAL_REACTIONS.run(REACTOR, oxychloride.path(), 100, 480));
        catalog.recover("salt/zirconia", Recovery.of("Six ammonium equivalents. Hafnium varies with the mineral feed.",
                        amounts(AMMONIUM_CHLORIDE.amount(12), POTASSIUM_HYDROXIDE.amount(9),
                                dust("hematite", 5, "Fe2O3").amount(10), oxychloride.amount(3000),
                                SULFUR_TRIOXIDE.amount(3000), HYDROGEN_PEROXIDE.amount(6000)),
                        amounts(POTASSIUM_SULFATE.amount(21), salt("zirconium_oxide", 3, "ZrO2").amount(3),
                                AMMONIA.amount(6000), IRON_CHLORIDE.amount(4000)), roll(HAFNIA, 3, 8000)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "zirconium_oxide_dust", 100, 1920));
    }
}
