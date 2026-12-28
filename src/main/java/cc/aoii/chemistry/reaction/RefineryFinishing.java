// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;


import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.NaquadahReactions.Grade.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.CRACKER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.MIXER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Ordered tower fractions and the cracking steps that supply them. Keep named streams at their measured yields. */
final class RefineryFinishing {
    private static final Species ORDINARY = stream("naquadah_solution");
    private static final Species FLUORINATED = stream("fluorine_cracked_aquadah");
    private static final Species RADON_TREATED = stream("radon_cracked_enriched_aquadah");
    private static final Species RADON = gas("radon", "Rn");
    private static final Species PLASMA_SILVER = Species.stream("gtceu:silver", PLASMA);
    private static final Species ASH = feed("ash", DUST);
    private static final Species HEAVY = stream("heavyradox");
    private static final Species LIGHT = stream("lightradox");
    private static final Species SUPER_LIGHT = stream("superlightradox");
    private static final Species CRACKED = stream("crackedradox");
    private static final Species RADOX_GAS = Species.stream("gregtech_chemistry:radox_gas", GAS);
    private static final Species DILUTED = stream("dilutedxenoxene");
    private static final Species XENOXENE = stream("xenoxene");

    private RefineryFinishing() {}

    static void register(Builder catalog) {
        var steamCracked = stream("steam_cracked_turpentine");
        catalog.formulate("turpentine/steam", new Formulation("Steam treats one full charge of leached oil.",
                        amounts(stream("leached_turpentine").amount(1000), STEAM.amount(1000)),
                        Map.of(steamCracked, 1000)),
                CRACKING.run(CRACKER, "steam_cracked_turpentine", 200, 480).circuit(1));
        catalog.recover("turpentine/distill", Recovery.of("Collect turpentine below the naphtha cut.",
                        Map.of(steamCracked, 1000), amounts(Species.of("gregtech_chemistry:turpentine",
                                LIQUID, 1000, "C10H16").amount(1000), NAPHTHA.amount(900))),
                DISTILLATION.run(ReactionCatalog.Equipment.DISTILLATION, "turpentine", 400, 1920));
        naquadah(catalog);
        radox(catalog);
    }

    private static void naquadah(Builder catalog) {
        var nitrate = Species.of("gregtech_chemistry:ammonium_nitrate_solution", LIQUID, 1000, "N2H4O3");
        catalog.formulate("naquadah/fuel_feed", new Formulation("Two dusts in one bucket of nitrate liquor.",
                        amounts(dust("naquadah", 1, "Nq").amount(2), nitrate.amount(1000)), Map.of(ORDINARY, 1000)),
                MIXING.run(MIXER, "naquadah_solution", 400, 30720));
        catalog.formulate("naquadah/fluorine_cracking", new Formulation("The fluorinated charge feeds the fuel tower.",
                        amounts(ORDINARY.amount(1000), FLUORINE.amount(1000)), Map.of(FLUORINATED, 1000)),
                CRACKING.run(CRACKER, FLUORINATED.path(), 120, 491520).circuit(1));
        catalog.formulate("naquadah/radon_cracking", new Formulation("Only enriched solution takes the radon charge.",
                        amounts(ENRICHED.solution.amount(1000), RADON.amount(1000)), Map.of(RADON_TREATED, 1000)),
                CRACKING.run(CRACKER, RADON_TREATED.path(), 160, 1966080).circuit(1));
    }

    private static void radox(Builder catalog) {
        catalog.recover("radox/fractions", Recovery.of("Five ash and eleven cuts, in tower outlet order.",
                        Map.of(stream("rawradox"), 5000), amounts(ASH.amount(5), HEAVY_OIL.amount(600), OIL.amount(300),
                                feed("creosote", LIQUID).amount(1000), WATER.amount(1400),
                                feed("bacteria", LIQUID).amount(50), feed("fermented_biomass", LIQUID).amount(50),
                                stream("superheavyradox").amount(100), HEAVY.amount(100), DILUTED.amount(100),
                                LIGHT.amount(100), SUPER_LIGHT.amount(100))),
                DISTILLATION.run(ReactionCatalog.Equipment.DISTILLATION, "rawradox", 800, 491520));
        catalog.recover("radox/xenoxene", Recovery.of("The upper fraction returns to the light cracking stage.",
                        Map.of(DILUTED, 1000), amounts(ASH.amount(1), XENOXENE.amount(250), LIGHT.amount(300))),
                DISTILLATION.run(ReactionCatalog.Equipment.DISTILLATION, DILUTED.path(), 200, 491520));
        plasma(catalog, HEAVY, LIGHT, 20, 200);
        plasma(catalog, LIGHT, SUPER_LIGHT, 50, 300);
        plasma(catalog, SUPER_LIGHT, CRACKED, 100, 300);
        catalog.recover("radox/gas", Recovery.of("Gas is the lower cut. Return the lighter oil to the cracker.",
                        Map.of(CRACKED, 1000), amounts(ASH.amount(1), RADOX_GAS.amount(100), LIGHT.amount(200))),
                DISTILLATION.run(ReactionCatalog.Equipment.DISTILLATION, RADOX_GAS.path(), 600, 491520));
        catalog.formulate("radox/xenon_mix", new Formulation("One tiny Radox dust seeds the cleanroom charge.",
                        amounts(Species.stream("gregtech_chemistry:radox", TINY_DUST).amount(1),
                                dust("antimony", 1, "Sb").amount(1), dust("osmium", 1, "Os").amount(1),
                                feed("ender_eye", DUST).amount(1), XENOXENE.amount(1000), gas("xenon", "Xe").amount(9000)),
                        Map.of(stream("xenoxene_mixture"), 10000)),
                MIXING.run(MIXER, "xenoxene_mixture", 800, 1966080).inCleanroom());
    }

    private static void plasma(Builder catalog, Species oil, Species fraction, int yield, int ticks) {
        catalog.recover("radox/cracking/" + fraction.path(),
                Recovery.of("Each cracking stage consumes silver plasma, including the final full-volume pass.",
                        amounts(oil.amount(100), PLASMA_SILVER.amount(10)), Map.of(fraction, yield)),
                CRACKING.run(CRACKER, fraction.path(), ticks, 491520).circuit(1));
    }

    static void pack(Builder catalog, PackReagent.Keys keys) {
        var fuel = Species.stream(keys.id(PackReagent.NAQUADAH_FUEL), LIQUID);
        var enriched = Species.stream(keys.id(PackReagent.ENRICHED_NAQUADAH_FUEL), LIQUID);
        catalog.recover("naquadah/fuel", Recovery.of("The third cut supplies enriched waste processing.",
                        Map.of(FLUORINATED, 1000), amounts(fuel.amount(800), NITRIC_ACID.amount(200),
                                ENRICHED.waste.amount(100), AMMONIA.amount(200), FLUORINE.amount(200))),
                DISTILLATION.run(ReactionCatalog.Equipment.DISTILLATION, "naquadah_fuel", 600, 122880));
        catalog.recover("naquadah/enriched_fuel", Recovery.of("Enriched fuel leaves a separate naquadria waste cut.",
                        Map.of(RADON_TREATED, 1000), amounts(enriched.amount(800), NAQUADRIA.waste.amount(100),
                                RADON.amount(200), FLUORINE.amount(200))),
                DISTILLATION.run(ReactionCatalog.Equipment.DISTILLATION, "enriched_naquadah_fuel", 600, 30720));
        catalog.formulate("radox/enrich", new Formulation("Taranium and Radox gas remain in the enriched grade.",
                        amounts(keys.dust(PackReagent.TARANIUM).amount(1), stream("purified_xenoxene").amount(10000),
                                RADOX_GAS.amount(100)), Map.of(stream("enriched_xenoxene"), 10000)),
                MIXING.run(MIXER, "enriched_xenoxene", 600, 491520));
    }

    private static Species stream(String key) {
        return Species.stream("gregtech_chemistry:" + key, LIQUID);
    }
}
