// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.CHEMICAL_BATH;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.PARAMETERIZED;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Native baths with a fixed workpiece. The plank treatment accepts an entire item tag. */
final class BathReactions {
    static final Species TUNGSTATE = dust("tungstate", 7, "Li2WO4");

    private BathReactions() {}

    static void register(Builder catalog) {
        paper(catalog, "wood_dust", Species.stream("gtceu:wood", DUST), 200, 4);
        paper(catalog, "paper_dust", Species.stream("gtceu:paper", DUST), 100, 4);
        paper(catalog, "sugar_cane", Species.item("minecraft:sugar_cane"), 100, 7);
        soak(catalog, run(CHEMICAL_BATH, "light_to_dark_concrete", 100, 7),
                Species.item("gtceu:light_concrete"), WATER, Species.item("gtceu:dark_concrete"),
                "One light concrete block darkens in ordinary water.");

        acidify(catalog, dust("scheelite", 6, "CaWO4"), CALCIUM_CHLORIDE);
        acidify(catalog, TUNGSTATE, dust("lithium_chloride", 2, "LiCl"));

        quench(catalog, SILICON.grade(SILICON.id(), HOT_INGOT, 1), 400, 250);
        for (var alloy : of("kanthal", "red_steel", "blue_steel")) {
            quench(catalog, Species.stream("gtceu:" + alloy, HOT_INGOT), 400, 250);
        }
        quench(catalog, Species.stream("gtceu:black_steel", HOT_INGOT), 200, 125);
    }

    private static void acidify(Builder catalog, Species mineral, Species chloride) {
        String path = "tungstic_acid_from_" + mineral.path();
        var acid = dust("tungstic_acid", 7, "H2WO4");
        catalog.add("bath/" + path, PARAMETERIZED, balance(of(mineral, HYDROCHLORIC_ACID), of(acid, chloride)),
                run(CHEMICAL_BATH, path, 210, 960));
    }

    private static void paper(Builder catalog, String source, Species feed, int ticks, int power) {
        for (var water : of(WATER, DISTILLED_WATER)) {
            String path = "paper_from_" + source + (water == WATER ? "" : "_distilled");
            soak(catalog, run(CHEMICAL_BATH, path, ticks, power), feed, water, Species.item("minecraft:paper"),
                    "Each fibrous feed yields one sheet in either water grade.");
        }
    }

    private static void quench(Builder catalog, Species hot, int ordinaryTicks, int distilledTicks) {
        for (var water : of(WATER, DISTILLED_WATER)) {
            String path = hot.path() + "_cool_down" + (water == WATER ? "" : "_distilled_water");
            var route = run(CHEMICAL_BATH, path, water == WATER ? ordinaryTicks : distilledTicks, 120);
            if (hot.unassayed()) {
                soak(catalog, route, hot, water, Species.stream(hot.id(), INGOT),
                        "A single ingot carries a fraction of the alloy charge. Quenching preserves its grade.");
            } else {
                var cold = hot.grade(hot.id(), INGOT, 1);
                var quench = balance(of(hot), of(cold)).consumeAid(water.amount(100));
                catalog.add("bath/" + path, PARAMETERIZED, quench, route);
            }
        }
    }

    private static void soak(Builder catalog, Route route, Species feed, Species water, Species product, String note) {
        var bath = water.amount(100);
        catalog.recover("bath/" + route.path(), new Recovery(amounts(feed.amount(1), bath), amounts(product.amount(1)),
                of(), note, amounts(bath)), route);
    }
}
