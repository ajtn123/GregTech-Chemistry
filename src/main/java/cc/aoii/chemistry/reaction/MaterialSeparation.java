// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b, OreRecipeHandler. See NOTICE.md for attribution.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Recovery.fraction;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static cc.aoii.chemistry.reaction.Species.stream;

/** One-way mineral treatments. Each grade and each independent byproduct has a physical slot. */
public final class MaterialSeparation {
    private static final Species STONE = stream("gtceu:stone", DUST);

    private MaterialSeparation() {}

    private static void add(Builder catalog, Recovery batch, Route route) {
        String machine = route.equipment().name().toLowerCase(Locale.ROOT);
        catalog.recover("material/" + machine + "/" + route.path(), batch, route);
    }

    private static void requireDust(Species material) {
        if (material.form() != DUST) throw new IllegalArgumentException("Expected a dust for " + material.id());
    }

    public static void thermal(Builder catalog, Species feed, Species concentrate, Species byproduct, int multiplier) {
        boolean crushed = feed.form() == CRUSHED_ORE;
        if ((!crushed && feed.form() != PURIFIED_ORE) || !feed.id().equals(concentrate.id())
                || concentrate.form() != REFINED_ORE && !(crushed && concentrate.form() == DUST)) {
            throw new IllegalArgumentException("Invalid thermal ore grades for " + feed.id());
        }
        requireDust(byproduct);
        // Raw ore still contains stone. Preserve the byproduct slot between the two guaranteed solids.
        var products = crushed ? amounts(concentrate.amount(1), STONE.amount(1)) : Map.of(concentrate, 1);
        var batch = new Recovery(Map.of(feed, 1), products, List.of(fraction(byproduct, crushed ? multiplier : 1, 1, 3)),
                "The primary concentrate is guaranteed. Only the untreated grade retains gangue.", Map.of(), crushed ? 1 : 0);
        String grade = crushed ? "_crushed" : "_purified";
        add(catalog, batch, run(THERMAL_CENTRIFUGE, "centrifuge_" + feed.path() + grade + "_ore_to_refined_ore", 400, 30));
    }

    public static void bathe(Builder catalog, Species product, Species.Portion reagent, Species byproduct, int multiplier) {
        if (product.form() != PURIFIED_ORE && product.form() != DUST || reagent.species().form().solid()) {
            throw new IllegalArgumentException("Invalid ore bath for " + product.id());
        }
        requireDust(byproduct);
        var feed = stream(product.id(), CRUSHED_ORE);
        var batch = new Recovery(amounts(feed.amount(1), reagent), Map.of(product, 1),
                List.of(roll(byproduct, multiplier, 7000), roll(STONE, 1, 4000)),
                "The bath spends its entire reagent charge. Stone and the ore byproduct roll separately.",
                Map.of(reagent.species(), reagent.amount()));
        add(catalog, batch, run(CHEMICAL_BATH, "bathe_" + feed.path() + "_crushed_ore_to_purified_ore", 200, 30));
    }

    public static void sift(Builder catalog, String materialId, boolean rich, boolean flawed, boolean chipped) {
        var feed = stream(materialId, PURIFIED_ORE);
        var yields = new ArrayList<Recovery.Roll>();
        yields.add(roll(stream(materialId, EXQUISITE_GEM), 1, rich ? 500 : 300));
        yields.add(roll(stream(materialId, FLAWLESS_GEM), 1, rich ? 1500 : 1000));
        yields.add(roll(stream(materialId, GEM), 1, rich ? 5000 : 3500));
        yields.add(roll(stream(materialId, PURE_DUST), 1, rich ? 2500 : 5000));
        if (flawed) yields.add(roll(stream(materialId, FLAWED_GEM), 1, rich ? 2000 : 2500));
        if (chipped) yields.add(roll(stream(materialId, CHIPPED_GEM), 1, rich ? 3000 : 3500));
        var batch = new Recovery(Map.of(feed, 1), Map.of(), yields,
                "Each available gem grade and the fine dust roll independently.", Map.of());
        add(catalog, batch, run(SIFTER, "sift_" + feed.path() + "_purified_ore_to_gems", 400, 16));
    }

    public static void spin(Builder catalog, Species feed, Species residue) {
        boolean dirty = feed.form() == IMPURE_DUST;
        if (!dirty && feed.form() != PURE_DUST) throw new IllegalArgumentException("Unsupported dust grade " + feed);
        var powder = stream(feed.id(), DUST);
        Recovery batch;
        if (dirty && !residue.form().solid()) {
            batch = Recovery.of("A fluid inclusion yields one ninth of a 144 mB unit.",
                    Map.of(feed, 1), amounts(powder.amount(1), residue.amount(16)));
        } else {
            requireDust(residue);
            batch = Recovery.of("The inclusion can yield an extra dust, even when it matches the main product.",
                    Map.of(feed, 1), Map.of(powder, 1), fraction(residue, 1, 1, 9));
        }
        String grade = dirty ? "_dirty" : "_pure";
        add(catalog, batch, run(CENTRIFUGE, "centrifuge_" + feed.path() + grade + "_dust_to_dust",
                dirty ? 200 : 100, dirty ? 4 : 5));
    }

    public static void magnetic(Builder catalog, String materialId, Species first, Species last) {
        requireDust(first);
        boolean nuggets = last.form() == NUGGET;
        if (!nuggets) requireDust(last);
        var feed = stream(materialId, PURE_DUST);
        var batch = Recovery.of("The two magnetic fractions are collected independently, including like products.",
                Map.of(feed, 1), Map.of(stream(materialId, DUST), 1), roll(first, 1, 1000),
                roll(last, nuggets ? 2 : 1, nuggets ? 2000 : 500));
        add(catalog, batch, run(ELECTROMAGNETIC_SEPARATOR, "separate_" + feed.path() + "_pure_dust_to_dust", 200, 24));
    }
}
