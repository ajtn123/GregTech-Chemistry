// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.Recovery.Roll;
import cc.aoii.chemistry.reaction.Species.Portion;

import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.FERMENTATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Feed preparation, biomass and coal fractions, regional air and specialist stills. */
final class Fractionation {
    private static final Species CREOSOTE = feed("creosote", LIQUID);
    private static final Species WOOD_TAR = feed("wood_tar", LIQUID);
    private static final Species VINEGAR = feed("wood_vinegar", LIQUID);
    private static final Species WOOD_GAS = feed("wood_gas", GAS);
    private static final Species COAL_TAR = feed("coal_tar", LIQUID);
    private static final Species COAL_GAS = feed("coal_gas", GAS);
    private static final Species COKE = feed("coke", DUST);
    private static final Species BIOMASS = feed("biomass", LIQUID);
    private static final Species FERMENTED = feed("fermented_biomass", LIQUID);
    private final ReactionCatalog.Builder catalog;

    Fractionation(ReactionCatalog.Builder catalog) {
        this.catalog = catalog;
    }

    void register() {
        biomass();
        byproducts();
        air();
        stills();
    }

    void pack(PackReagent.Keys keys) {
        var concentrated = Species.stream("gregtech_chemistry:cloud_seed_concentrated", LIQUID);
        catalog.formulate("fermentation/cloud_seed_concentrated", Blending.blend(
                        "Spend one Essence per bucket of cloud seed.", concentrated.amount(1000),
                        keys.item(PackReagent.ESSENCE).amount(1), PhaseChanges.CLOUD_SEED.amount(1000)),
                FERMENTATION.run(FERMENTER, "cloud_seed_concentrated", 400, 480));
        catalog.formulate("fermentation/hootch", Blending.blend(
                        "Four Red Algae ferment a bucket of raw biomass.", PhaseChanges.HOOTCH.amount(1000),
                        keys.item(PackReagent.RED_ALGAE).amount(4), BIOMASS.amount(1000)),
                FERMENTATION.run(FERMENTER, "hootch", 400, 120));
    }

    private void biomass() {
        catalog.formulate("fermentation/biomass", new Formulation("One equal volume of conditioned biomass.",
                        amounts(BIOMASS.amount(100)), amounts(FERMENTED.amount(100))),
                FERMENTATION.run(FERMENTER, "fermented_biomass", 150, 2).circuit(1));
        var nutrient = Species.stream("gregtech_chemistry:nutrient_distillation", LIQUID);
        catalog.formulate("fermentation/nutrients", new Formulation("Dough enriches the fermented liquid.",
                        amounts(Species.item("gtceu:dough").amount(1), FERMENTED.amount(1000)), amounts(nutrient.amount(1000))),
                FERMENTATION.run(FERMENTER, "nutrient_distillation", 400, 30));
        spoil("poisonous_potato", Species.item("minecraft:potato"));
        spoil("rotten_flesh", feed("meat", DUST));

        tower(BIOMASS.amount(1000), 32, 400, amounts(ETHANOL.amount(600), WATER.amount(300)),
                roll(feed("wood", DUST), 1, 5000));
        tower(FERMENTED.amount(1000), 75, 180, amounts(Species.item("gtceu:fertilizer").amount(1),
                ACETIC_ACID.amount(25), WATER.amount(375), ETHANOL.amount(150), METHANOL.amount(150),
                AMMONIA.amount(100), CARBON_DIOXIDE.amount(400), METHANE.amount(600)));
    }

    private void spoil(String product, Species feed) {
        catalog.formulate("fermentation/" + product, new Formulation("One spoiled item per charge.",
                        amounts(feed.amount(1)), amounts(Species.item("minecraft:" + product).amount(1))),
                FERMENTATION.run(FERMENTER, product, 400, 30));
    }

    private void byproducts() {
        for (var oil : of(CREOSOTE, feed("seed_oil", LIQUID), feed("fish_oil", LIQUID))) {
            boolean fish = oil.path().equals("fish_oil");
            tower(oil.amount(fish ? 1200 : 24), 16, 96, amounts(LUBRICANT.amount(fish ? 500 : 12)));
        }
        tower(feed("charcoal_byproducts", LIQUID).amount(1000), 40, 256,
                amounts(WOOD_TAR.amount(250), VINEGAR.amount(400), WOOD_GAS.amount(250), DIMETHYLBENZENE.amount(100)),
                roll(feed("charcoal", DUST), 1, 2500));
        tower(WOOD_TAR.amount(1000), 40, 256, amounts(CREOSOTE.amount(300), PHENOL.amount(75),
                BENZENE.amount(350), TOLUENE.amount(75), DIMETHYLBENZENE.amount(200)));
        tower(VINEGAR.amount(1000), 40, 256, amounts(ACETIC_ACID.amount(100), WATER.amount(500),
                ETHANOL.amount(10), METHANOL.amount(300), ACETONE.amount(50), METHYL_ACETATE.amount(10)));
        tower(WOOD_GAS.amount(1000), 40, 256, amounts(CARBON_DIOXIDE.amount(490), ETHYLENE.amount(20),
                METHANE.amount(130), CARBON_MONOXIDE.amount(340), HYDROGEN.amount(20)));
        var charResidue = roll(COKE, 1, 2500);
        tower(COAL_GAS.amount(1000), 80, 120, amounts(COAL_TAR.amount(200), AMMONIA.amount(300),
                ETHYLBENZENE.amount(250), CARBON_DIOXIDE.amount(250)), charResidue);
        tower(COAL_TAR.amount(1000), 80, 120, amounts(NAPHTHALENE.amount(400), HYDROGEN_SULFIDE.amount(300),
                CREOSOTE.amount(200), PHENOL.amount(100)), charResidue);
    }

    private void tower(Portion feed, int ticks, int power, Map<Species, Integer> products, Roll... rolls) {
        String name = feed.species().path();
        catalog.recover("fractionation/" + name, Recovery.of("Measured cuts of a variable feed in tower order.",
                        amounts(feed), products, rolls), run(DISTILLATION, "distill_" + name, ticks, power));
    }

    private void air() {
        air("air", 480, roll(dust("ice", 1, "H2O"), 1, 9000),
                NITROGEN.amount(35000), OXYGEN.amount(11000), CARBON_DIOXIDE.amount(2500),
                HELIUM.amount(1000), gas("argon", "Ar").amount(500));
        air("nether_air", 1920, roll(feed("ash", DUST), 1, 2250),
                CARBON_MONOXIDE.amount(72000), COAL_GAS.amount(10000), HYDROGEN_SULFIDE.amount(7500),
                SULFUR_DIOXIDE.amount(7500), isotope("helium_3", "He-3").amount(2500), gas("neon", "Ne").amount(500));
        air("ender_air", 7680, roll(ENDER_PEARL, 1, 1000), NITROGEN_DIOXIDE.amount(122000),
                isotope("deuterium", "H-2").amount(50000), HELIUM.amount(15000), isotope("tritium", "H-3").amount(10000),
                gas("krypton", "Kr").amount(1000), gas("xenon", "Xe").amount(1000), gas("radon", "Rn").amount(1000));
    }

    static Species isotope(String path, String symbol) {
        return new Species("gtceu:" + path, GAS, 1000, Map.of(symbol, 1), 0);
    }

    private void air(String atmosphere, int power, Roll trace, Portion... gases) {
        var liquid = feed("liquid_" + atmosphere, LIQUID);
        int volume = 0;
        for (var gas : gases) volume = Math.addExact(volume, gas.amount());
        catalog.recover("air/" + atmosphere, Recovery.of("Each region has its own gas fractions and trace solids.",
                        amounts(liquid.amount(volume)), amounts(gases), trace),
                run(DISTILLATION, "distill_" + liquid.path(), 2000, power).towerOnly());
    }

    private void stills() {
        var group = ReactionCatalog.Group.DISTILLATION;
        var kerosene = Species.of("gregtech_chemistry:kerosene", LIQUID, 1000, "C12H24");
        catalog.recover("distillery/kerosene", Recovery.of("The coke charge leaves dark ash in the still.",
                        amounts(COKE.amount(1), COAL_TAR.amount(200)),
                        amounts(dust("dark_ash", 1, "C").amount(1), kerosene.amount(100))),
                group.run(DISTILLERY, "kerosene", 30, 120));
        catalog.recover("distillery/rp_1", Recovery.of("Half the inlet reaches the refined fuel grade.",
                        amounts(kerosene.amount(50)), amounts(RP_1.amount(25))),
                group.run(DISTILLERY, "rp_1", 16, 120).circuit(1));
        var cyclic = Species.of("gregtech_chemistry:cyclopentadiene", LIQUID, 1000, "C5H6");
        catalog.recover("distillery/cyclopentadiene", Recovery.of("An extra still cut beyond the eleven tower products.",
                        amounts(feed("severely_steam_cracked_naphtha", LIQUID).amount(1000)), amounts(cyclic.amount(150))),
                group.run(DISTILLERY, "cyclopentadiene", 240, 30).circuit(12));
        var salt = Species.of("gregtech_chemistry:benzenediazonium_tetrafluoroborate", LIQUID, 1000, "C6H5N2BF4");
        var product = Species.of("gregtech_chemistry:fluoro_benzene", LIQUID, 1000, "C6H5F");
        var fluoride = Species.of("gregtech_chemistry:boron_fluoride", LIQUID, 1000, "BF3");
        catalog.add("distillery/fluorobenzene", RULE, balance(of(salt), of(product, fluoride, NITROGEN))
                        .discard(fluoride, 1000).discard(NITROGEN, 2000),
                group.run(DISTILLERY, "fluoro_benzene", 100, 122880));
        var waste = Species.stream("gregtech_chemistry:flocculation_waste_solution", LIQUID);
        var coagulant = Species.stream("gregtech_chemistry:poly_aluminium_chloride", LIQUID);
        catalog.recover("distillery/coagulant", Recovery.of("Reclaim spent coagulant with a small solid residue.",
                        amounts(waste.amount(1000)),
                        amounts(Species.of("gtceu:dark_ash", TINY_DUST, 9, "C").amount(1), coagulant.amount(990))),
                group.run(DISTILLERY, "poly_aluminium_chloride", 400, 120));
    }
}
