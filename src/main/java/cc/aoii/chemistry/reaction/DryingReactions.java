// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.MineralProcessing.RED_MUD;
import static cc.aoii.chemistry.reaction.OrganicSpecies.ETHANOL;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Recovered fractions are measured per froth charge. Only the pack supplies the flotation train. */
final class DryingReactions {
    private static final Species RESIDUAL = solution("residual_triniite_solution");
    private static final Species ENRICHED = isotope(NaquadahReactions.Grade.ENRICHED);
    private static final Species NAQUADRIA = isotope(NaquadahReactions.Grade.NAQUADRIA);

    private DryingReactions() {}

    private static Species isotope(NaquadahReactions.Grade grade) {
        return grade.hot.grade(grade.hot.id(), DUST, 1);
    }

    static void register(Builder catalog) {
        catalog.add("drying/methylhydrazine", RULE, balance(of(CARBON, reagent("hydrazine", "N2H4"), HYDROGEN),
                        of(reagent("monomethylhydrazine", "CH6N2"))),
                DEHYDRATION.run(DEHYDRATOR, "monomethylhydrazine", 240, 240));
        catalog.add("drying/polyimide", RULE,
                new Equation(amounts(reagent("paa", "C22H14N2O7").amount(144)),
                        amounts(reagent("polyimide", "C22H12N2O6").amount(144), WATER.amount(144))),
                DEHYDRATION.run(DEHYDRATOR, "polyimide", 270, 30));
        catalog.add("drying/ether", RULE, balance(of(ETHANOL), of(reagent("diethyl_ether", "C4H10O"), WATER)),
                DEHYDRATION.run(DEHYDRATOR, "diethyl_ether", 120, 750).circuit(1).using(SULFURIC_ACID.amount(1000)));
        catalog.recover("drying/stearic_acid", Recovery.of("Recover the fatty acid fraction from deglycerated soap.",
                        amounts(solution("deglycerated_soap").amount(1000)),
                        amounts(SALT.amount(1), reagent("stearic_acid", "C18H36O2").amount(800))),
                DEHYDRATION.run(DEHYDRATOR, "stearic_acid", 160, 2000));
        catalog.recover("drying/triniite", Recovery.of("Dry the residual liquor and check both trace yields independently.",
                        amounts(RESIDUAL.amount(2000)), amounts(SALT.amount(1), salt("sodium_nitrate", 5, "NaNO3").amount(20)),
                        roll(NAQUADRIA, 2, 4800), roll(ENRICHED, 1, 5200)),
                DEHYDRATION.run(DEHYDRATOR, RESIDUAL.path(), 190, 7680));
    }

    static void pack(Builder catalog, Keys keys) {
        var tool = Species.stream("gtceu:yttrium_barium_cuprate", LONG_ROD);
        var brine = reagent("glucose_iron_solution", "C6H12O6FeCl3");
        catalog.formulate("drying/graphene_iron", new Formulation("Dry one composite plate on a reusable cuprate rod.",
                        amounts(SODIUM.amount(3), brine.amount(1000)),
                        amounts(keys.item(GRAPHENE_IRON_PLATE).amount(1), SALT.grade(SALT.id(), GEM, 2).amount(6))),
                DEHYDRATION.run(DEHYDRATOR, "graphene_iron_plate", 40, 120).using(tool.amount(1)));
        froths(catalog);
        residues(catalog, keys);
    }

    private static void froths(Builder catalog) {
        var aluminium = dust("aluminium", 1, "Al");
        var cobalt = dust("cobalt", 1, "Co");
        var iron = dust("iron", 1, "Fe");
        var manganese = dust("manganese", 1, "Mn");
        var nickel = dust("nickel", 1, "Ni");
        var palladium = dust("palladium", 1, "Pd");
        var yttrium = dust("yttrium", 1, "Y");
        var ytterbium = dust("ytterbium", 1, "Yb");
        var indium = dust("indium", 1, "In");
        froth(catalog, "grossular", 5500, 30720, CALCIUM.amount(128), aluminium.amount(128),
                dust("tungsten", 1, "W").amount(64), dust("thallium", 1, "Tl").amount(16));
        froth(catalog, "sphalerite", 5500, 30720, dust("zinc", 1, "Zn").amount(128), iron.amount(96),
                indium.amount(64), dust("gallium", 1, "Ga").amount(64));
        froth(catalog, "chalcopyrite", 4500, 7680, dust("copper", 1, "Cu").amount(128), iron.amount(112),
                dust("cadmium", 1, "Cd").amount(48), indium.amount(32));
        froth(catalog, "nickel", 4500, 7680, nickel.amount(128), cobalt.amount(128), iron.amount(32),
                dust("rhodium", 1, "Rh").amount(32));
        froth(catalog, "pyrope", 3500, 1920, MAGNESIUM.amount(128), aluminium.amount(64), manganese.amount(64),
                dust("boron", 1, "B").amount(64), SILICON.amount(48));
        froth(catalog, "platinum", 5500, 30720, dust("platinum", 1, "Pt").amount(64), nickel.amount(48),
                dust("iridium", 1, "Ir").amount(32), dust("osmium", 1, "Os").amount(32),
                palladium.amount(32), cobalt.amount(32));
        froth(catalog, "redstone", 4500, 7680, Species.stream("gtceu:redstone", DUST).amount(128),
                manganese.amount(128), yttrium.amount(32), ytterbium.amount(16));
        froth(catalog, "almandine", 5500, 7680, aluminium.amount(128), manganese.amount(88),
                yttrium.amount(24), ytterbium.amount(16));
        froth(catalog, "monazite", 5500, 122880, dust("erbium", 1, "Er").amount(64),
                dust("neodymium", 1, "Nd").amount(64), dust("thorium", 1, "Th").amount(48),
                dust("lanthanum", 1, "La").amount(32), dust("lutetium", 1, "Lu").amount(16),
                dust("europium", 1, "Eu").amount(8));
        froth(catalog, "spessartine", 5500, 30720, manganese.amount(128), aluminium.amount(96),
                palladium.amount(32), dust("strontium", 1, "Sr").amount(16));
        froth(catalog, "pentlandite", 5500, 30720, iron.amount(128), nickel.amount(128),
                dust("bismuth", 1, "Bi").amount(64), dust("ruthenium", 1, "Ru").amount(48));
        froth(catalog, "enriched_naquadah", 9500, 491520, ENRICHED.amount(128), dust("naquadah", 1, "Nq").amount(96),
                NAQUADRIA.amount(64), dust("trinium", 1, "Ke").amount(32));
    }

    private static void residues(Builder catalog, Keys keys) {
        process(catalog, "rarest_metal_mixture_dust", 4500, 7680, FlotationFeed.froth("metal_compound_particle").amount(4000),
                RED_MUD, keys.dust(PARAMAGNETIC_RESIDUES).amount(48), keys.dust(FERROMAGNETIC_RESIDUES).amount(128),
                keys.dust(HEAVY_DIAMAGNETIC_RESIDUES).amount(48), keys.dust(HEAVY_FERROMAGNETIC_RESIDUES).amount(48),
                keys.dust(HEAVY_PARAMAGNETIC_RESIDUES).amount(24), Species.stream("gtceu:rarest_metal_mixture", DUST).amount(24),
                Species.stream("gtceu:metal_mixture", DUST).amount(128), Species.of(keys.id(NANO_SCALE_TUNGSTEN), DUST, 1, "W").amount(32));
        process(catalog, "trinium_compound", 14900, 7864320, Species.stream(keys.id(TRINIUM_COMPOUND_FRONT), LIQUID).amount(1000),
                RESIDUAL, dust("thorium", 1, "Th").amount(64), dust("actinium", 1, "Ac").amount(64),
                dust("protactinium", 1, "Pa").amount(64), dust("francium", 1, "Fr").amount(64),
                dust("neptunium", 1, "Np").amount(64), dust("radium", 1, "Ra").amount(32));
    }

    private static Species solution(String name) {
        return Species.stream("gregtech_chemistry:" + name, LIQUID);
    }

    private static void froth(Builder catalog, String name, int kelvin, int power, Species.Portion... dusts) {
        var feed = FlotationFeed.froth(name);
        process(catalog, feed.path() + "_pro", kelvin, power, feed.amount(4000), RED_MUD, dusts);
    }

    private static void process(Builder catalog, String path, int kelvin, int power, Species.Portion feed,
                                Species residue, Species.Portion... dusts) {
        var products = amounts(dusts);
        products.put(residue, 200);
        products.put(WATER, 2000);
        catalog.recover("froth/" + path, Recovery.of("Recover dry fractions, process residue and condensed water.",
                        amounts(feed), products),
                VACUUM_DRYING.heated(VACUUM_DRYER, path, 2400, power, kelvin));
    }
}
