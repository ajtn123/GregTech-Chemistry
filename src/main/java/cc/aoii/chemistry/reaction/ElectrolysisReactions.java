// SPDX-License-Identifier: LGPL-3.0-only
// Process quantities adapted from GregTech CEu f013911b and GTOCore 4c4e354d. See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.ELECTROLYZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Ordinary electrolyzer programs do not require a second electrode or a membrane. */
final class ElectrolysisReactions {
    private static final Species XENON = gas("xenon", "Xe");

    private ElectrolysisReactions() {}

    static void register(Builder catalog) {
        salts(catalog);
        hydrocarbons(catalog);
        minerals(catalog);
        recoveries(catalog);
        metallurgy(catalog);
        rareEarths(catalog);
    }

    private static Route split(Group group, String path, int ticks, int power) {
        return group.run(ELECTROLYZER, path, ticks, power);
    }

    private static void salts(Builder catalog) {
        nitrate(catalog, "radium", "Ra", 2, 160, 500);
        nitrate(catalog, "actinium", "Ac", 3, 210, 500);
        nitrate(catalog, "caesium", "Cs", 1, 170, 30);
        var persulfate = liquid("sodium_persulfate", "Na2S2O8");
        catalog.add("electrolysis/bisulfate", PARAMETERIZED, new Equation(amounts(SODIUM_BISULFATE.amount(7)),
                        amounts(persulfate.amount(500), HYDROGEN.amount(1000))),
                split(BASE, "sodium_bisulfate_electrolysis", 150, 30));
        var hypochlorite = compound("sodium_hypochlorite", 3, "NaClO");
        var chlorate = compound("sodium_chlorate", 5, "NaClO3");
        catalog.add("electrolysis/chlorate", RULE, balance(of(hypochlorite), of(chlorate, SALT)),
                split(ELECTROLYSIS, "sodium_chlorate_dust", 210, 120));
        var complex = compound("lithium_aluminium_fluoride", 6, "LiAlF4");
        var aluminium = compound("aluminium_trifluoride", 4, "AlF3");
        var lithium = compound("lithium_fluoride", 2, "LiF");
        catalog.add("electrolysis/lithium_fluoride", RULE, balance(of(complex), of(aluminium, lithium)),
                split(ELECTROLYSIS, "lithium_aluminium_fluoride_dust", 250, 120));
        // The Mixer combines one calcium dust with 432 mB of fluorite (one CaF2 unit).
        var molten = Species.of("gregtech_chemistry:molten_calcium_salts", LIQUID, 1000, "Ca2F2");
        var tetrafluoride = compound("trinium_tetrafluoride", 5, "KeF4");
        catalog.add("electrolysis/trinium", PARAMETERIZED, new Equation(
                        amounts(tetrafluoride.amount(5), molten.amount(1000)),
                        amounts(dust("trinium", 1, "Ke").amount(1), CALCIUM.amount(2), FLUORINE.amount(6000))),
                split(ELECTROLYSIS, "trinium_tetrafluoride_dust", 200, 1920));
    }

    private static Species compound(String id, int count, String formula) {
        return Species.of("gregtech_chemistry:" + id, DUST, count, formula);
    }

    private static void nitrate(Builder catalog, String name, String atom, int groups, int ticks, int power) {
        var feed = compound(name + "_nitrate", 1 + 4 * groups, atom + "N" + groups + "O" + (3 * groups));
        catalog.add("electrolysis/" + name + "_nitrate", PARAMETERIZED,
                balance(of(feed), of(dust(name, 1, atom), NITROGEN, OXYGEN)),
                split(ELECTROLYSIS, name + "_nitrate_dust", ticks, power));
    }

    private static void hydrocarbons(Builder catalog) {
        var ethane = gas("ethane", "C2H6");
        var propane = gas("propane", "C3H8");
        var butene = gas("butene", "C4H8");
        catalog.add("electrolysis/acetic_acid", RULE,
                balance(of(liquid("acetic_acid", "C2H4O2")), of(ethane, CARBON_DIOXIDE, HYDROGEN)),
                split(BASE, "acetic_acid_electrolysis", 512, 60));
        catalog.add("electrolysis/chloromethane", RULE,
                balance(of(gas("chloromethane", "CH3Cl")), of(ethane, CHLORINE)),
                split(BASE, "chloromethane_electrolysis", 400, 60));
        catalog.add("electrolysis/acetone", RULE,
                balance(of(liquid("acetone", "C3H6O")), of(CARBON, propane, WATER)),
                split(BASE, "acetone_electrolysis", 480, 60));
        dehydrogenate(catalog, "butane", gas("butane", "C4H10"), butene, 240);
        dehydrogenate(catalog, "butene", butene, gas("butadiene", "C4H6"), 240);
        dehydrogenate(catalog, "propane", propane, gas("propene", "C3H6"), 640);

        // One of thirteen feed buckets is recovered as products in the inherited process.
        var amine = Species.of("gregtech_chemistry:trimethylamine", LIQUID, 1000, "C3H9N");
        var recovered = balance(of(amine), of(CARBON, HYDROGEN, NITROGEN));
        catalog.add("electrolysis/trimethylamine", PARAMETERIZED, new Equation(amounts(amine.amount(13000)),
                        recovered.outputs(), amounts(amine.amount(12000)), ""),
                split(ELECTROLYSIS, "trimethylamine", 140, 125));
        var crystal = Species.stream("gregtech_chemistry:xenoxene_crystal", DUST);
        var oil = Species.stream("gtceu:oil", LIQUID);
        var purified = Species.stream("gregtech_chemistry:purified_xenoxene", LIQUID);
        catalog.add("electrolysis/xenoxene", HANDWRITTEN, Equation.declared("Xenoxene and crude oil have no fixed assay.",
                        amounts(crystal.amount(4), oil.amount(1000)), amounts(purified.amount(1000), WATER.amount(1000))),
                split(ELECTROLYSIS, "purified_xenoxene", 900, 30720));
    }

    private static void dehydrogenate(Builder catalog, String name, Species feed, Species product, int ticks) {
        catalog.add("electrolysis/" + name, PARAMETERIZED, balance(of(feed), of(product, HYDROGEN)),
                split(BASE, name + "_electrolysis", ticks, 120));
    }

    private static void minerals(Builder catalog) {
        // GT's compressed carbon grades store four or 64 carbon dust per item respectively.
        carbonGrade(catalog, "graphite", 4, 100, 60);
        carbonGrade(catalog, "diamond", 64, 768, 30);
        var acid = dust("tungstic_acid", 7, "H2WO4");
        catalog.add("electrolysis/tungstic_acid", RULE,
                balance(of(acid), of(dust("tungsten", 1, "W"), HYDROGEN, OXYGEN)),
                split(BASE, "tungstic_acid_electrolysis", 210, 960));
        catalog.add("electrolysis/sugar", RULE, balance(of(dust("sugar", 3, "CH2O")), of(CARBON, WATER)),
                split(BASE, "sugar_electrolysis", 64, 30));

        var bauxite = Species.stream("gtceu:bauxite", DUST);
        catalog.add("electrolysis/bauxite", HANDWRITTEN, Equation.declared(
                        "The ore contains a variable rutile fraction in addition to alumina.", amounts(bauxite.amount(15)),
                        amounts(dust("aluminium", 1, "Al").amount(6), RUTILE.amount(1), OXYGEN.amount(9000))),
                split(BASE, "bauxite_electrolysis", 270, 60));
        var clay = dust("bentonite", 30, "NaMg6Si12H16O41");
        var silicon = dust("silicon", 1, "Si");
        catalog.add("electrolysis/bentonite", PARAMETERIZED, new Equation(amounts(clay.amount(30)),
                        amounts(SODIUM.amount(1), MAGNESIUM.amount(6), silicon.amount(12),
                                WATER.amount(5000), HYDROGEN.amount(6000)), amounts(OXYGEN.amount(36000)), ""),
                split(BASE, "bentonite_electrolysis", 480, 120));
        var apatite = dust("apatite", 9, "Ca5P3O12Cl");
        var phosphorus = dust("phosphorus", 1, "P");
        catalog.add("electrolysis/apatite", PARAMETERIZED,
                balance(of(apatite), of(CALCIUM, phosphorus, CHLORINE, OXYGEN)).discard(OXYGEN, 12000),
                split(BASE, "apatite_electrolysis", 288, 60));
    }

    private static void carbonGrade(Builder catalog, String name, int carbon, int ticks, int power) {
        var packed = new Species("gtceu:" + name, DUST, 1, Map.of("C", carbon), 0);
        catalog.add("electrolysis/" + name, PARAMETERIZED, balance(of(packed), of(CARBON)),
                split(BASE, name + "_electrolysis", ticks, power));
    }

    private static void recoveries(Builder catalog) {
        catalog.recover("electrolysis/sphalerite", Recovery.of("Gallium occurs as a trace in the zinc ore.",
                        amounts(Species.stream("gtceu:sphalerite", DUST).amount(2)),
                        amounts(dust("zinc", 1, "Zn").amount(1), SULFUR.amount(1)),
                        Recovery.roll(dust("gallium", 1, "Ga"), 1, 750)),
                split(BASE, "sphalerite_electrolysis", 200, 30));
        catalog.recover("electrolysis/bone_meal", Recovery.of("Recover calcium from bone meal.",
                        amounts(Species.item("minecraft:bone_meal").amount(3)), amounts(CALCIUM.amount(1))),
                split(BASE, "bone_meal_electrolysis", 96, 26));
        catalog.recover("electrolysis/sand", Recovery.of("Recover the silica fraction of ordinary sand.",
                        amounts(Species.item("minecraft:sand").amount(8)), amounts(dust("silicon_dioxide", 3, "SiO2").amount(1))),
                split(BASE, "sand_electrolysis", 500, 25));
    }

    static void workpieces(Builder catalog, String triniumCompoundId, String rawAluminumId) {
        var ore = Species.of(triniumCompoundId, DUST, 14, "Ke3Ac3Se4At4");
        catalog.add("electrolysis/trinium_compound", RULE,
                balance(of(ore), of(dust("trinium", 1, "Ke"), dust("actinium", 1, "Ac"),
                        dust("selenium", 1, "Se"), dust("astatine", 1, "At"))),
                split(ELECTROLYSIS, "trinium_compound_dust", 560, 31457280));

        // Two alumina units per bath. The fluorides retain the bath's aluminum.
        var bath = Species.of("gregtech_chemistry:sodium_hexafluoroaluminate", LIQUID, 1000, "Na3AlF6");
        var raw = Species.item(rawAluminumId, "Al");
        catalog.add("electrolysis/alumina", PARAMETERIZED, new Equation(
                        amounts(compound("alumina", 5, "Al2O3").amount(10), bath.amount(1000)),
                        amounts(raw.amount(4), compound("sodium_fluoride", 2, "NaF").amount(6),
                                compound("aluminium_trifluoride", 4, "AlF3").amount(4), OXYGEN.amount(6000))),
                split(ELECTROLYSIS, "sodium_hexafluoroaluminate", 160, 120));
    }

    private static void metallurgy(Builder catalog) {
        isotope(catalog, "enriched", 235);
        isotope(catalog, "depleted", 238);
        catalog.add("electrolysis/platinum", PARAMETERIZED,
                balance(of(PlatinumReactions.RAW_PLATINUM), of(PlatinumReactions.PLATINUM, CHLORINE))
                        .discard(CHLORINE, 1200),
                split(BASE, "raw_platinum_separation", 100, 120));
        catalog.add("electrolysis/rhodium", RULE,
                balance(of(PlatinumReactions.RHODIUM_SULFATE), of(PlatinumReactions.RHODIUM, SULFUR_TRIOXIDE, OXYGEN)),
                split(BASE, "rhodium_sulfate_separation", 100, 120));

        var gold = dust("gold", 1, "Au");
        var chloride = Species.of("gregtech_chemistry:gold_chloride", LIQUID, 1000, "Au2Cl6");
        catalog.add("electrolysis/gold_chloride", RULE, balance(of(gold, CHLORINE), of(chloride)),
                split(NAQUADAH, "gold_chloride", 180, 120));
        var xenoauric = Species.of("gregtech_chemistry:xenoauric_fluoroantimonic_acid", LIQUID, 1000, "XeAuSbF6");
        var antimony = dust("antimony_trifluoride", 4, "SbF3");
        catalog.add("electrolysis/xenoauric", PARAMETERIZED,
                balance(of(xenoauric), of(gold, antimony, XENON, FLUORINE)).discard(antimony, 3),
                split(NAQUADAH, "xenoauric_fluoroantimonic_acid", 800, 120));
        var xenic = Species.of("gregtech_chemistry:xenic_acid", LIQUID, 1000, "H2XeO4");
        var ozone = Species.of("gregtech_chemistry:ozone", LIQUID, 1000, "O3");
        var peroxide = liquid("hydrogen_peroxide", "H2O2");
        catalog.add("electrolysis/ozone", HANDWRITTEN, new Equation(amounts(xenic.amount(2000)),
                        amounts(XENON.amount(2000), WATER.amount(1000), ozone.amount(1000),
                                peroxide.amount(1000), OXYGEN.amount(2000))),
                split(MINERAL_SEPARATION, "ozone_output_1", 120, 480));
    }

    private static void isotope(Builder catalog, String grade, int mass) {
        String atom = "U-" + mass;
        String name = grade + "_uranium_hexafluoride";
        var feed = new Species("gtceu:" + name, GAS, 1000, Map.of(atom, 1, "F", 6), 0);
        var metal = new Species("gtceu:uranium_" + mass, DUST, 1, Map.of(atom, 1), 0);
        catalog.add("electrolysis/" + name, PARAMETERIZED, balance(of(feed), of(metal, FLUORINE)),
                split(BASE, name + "_separation", 160, 120));
    }

    private static void rareEarths(Builder catalog) {
        var mineral = RareEarthLeaching.BASTNASITE;
        var concentrate = RareEarthLeaching.CERIUM_MIX;
        catalog.add("electrolysis/cerium", HANDWRITTEN, Equation.declared("The cerium concentrate has no fixed grade.",
                        amounts(mineral.amount(6)), amounts(concentrate.amount(1), CARBON.amount(1),
                                OXYGEN.amount(3000), FLUORINE.amount(1000))),
                split(RARE_EARTH, "cerium_rich_mixture_powder18", 120, 90));
        var mixture = RareEarthLeaching.DOUBLE_CHLORIDE;
        catalog.add("electrolysis/samarium", RULE,
                balance(of(mixture), of(dust("samarium", 1, "Sm"), SODIUM, CHLORINE)),
                split(RARE_EARTH, "samarium43", 20, 7680));
    }
}
