// SPDX-License-Identifier: LGPL-3.0-only
// Industrial solution quantities adapted from GTOCore 4c4e354d (GregTech Odyssey contributors).
// See NOTICE.md for the original sources.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static java.util.List.of;

/** Controlled crystallization and filtration keep a reusable liquid stream alongside the solids. */
final class SolutionReactions {
    private static final Species CAUSTIC = Species.solution("gregtech_chemistry:sodium_hydroxide_solution",
            1000, SODIUM_HYDROXIDE, WATER);
    private static final Species CARBONATE = CALCITE.grade("gtceu:calcium_carbonate", DUST, 5);

    private SolutionReactions() {}

    static void register(Builder catalog) {
        var nitrate = Species.of("gregtech_chemistry:sodium_nitrate", DUST, 5, "NaNO3");
        var solution = Species.solution("gregtech_chemistry:sodium_nitrate_solution", 1000, nitrate, WATER);
        var aluminate = Species.of("gregtech_chemistry:sodium_aluminate", DUST, 4, "NaAlO2");
        var hydroxide = Species.of("gregtech_chemistry:aluminium_hydroxide", DUST, 7, "AlO3H3");

        catalog.add("solution/caustic", RULE, balance(of(SODIUM_HYDROXIDE, WATER), of(CAUSTIC)),
                Group.MINERAL_SEPARATION.run(MIXER, "sodium_hydroxide_solution_output", 60, 30).circuit(2));
        catalog.add("solution/nitrate", RULE, balance(of(nitrate, WATER), of(solution)),
                Group.MIXING.run(MIXER, "sodium_nitrate_solution", 80, 120));
        catalog.add("solution/aluminium_hydroxide", RULE, balance(of(aluminate, WATER), of(hydroxide, CAUSTIC)),
                Group.MIXING.run(MIXER, "aluminium_hydroxide_dust", 120, 30));

        crystallize(catalog, "salt", SALT_WATER, SALT, 30, 365, 450);
        crystallize(catalog, "sodium_nitrate", solution, nitrate, 120, 360, 430);
        drying(catalog);
        precipitate(catalog, "calcium_carbonate", CALCIUM_CHLORIDE, SALT_WATER, 30);
        precipitate(catalog, "causticizing", CALCIUM_HYDROXIDE, CAUSTIC, 120);
        catalog.add("precipitation/lime", RULE, balance(of(CARBONATE), of(QUICKLIME, CARBON_DIOXIDE)),
                Route.retort("quicklime_from_calcium_carbonate", 100, 30,
                        new OperatingWindow(1050, 1600, 100, 200, false)));
    }

    /** Two batches concentrate to one slurry. Pressing it returns one unchanged batch of mother liquor. */
    private static void crystallize(Builder catalog, String name, Species solution, Species solid,
                                    int power, int low, int high) {
        var slurry = Species.solution("gregtech_chemistry:" + name + "_crystal_slurry", 1000, solid, solution);
        catalog.add("crystallization/" + name, PARAMETERIZED, balance(of(solution), of(slurry, DISTILLED_WATER)),
                evaporate(name + "_crystals", 140, power, low, high, 60, 140));
        catalog.add("filtration/" + name, PARAMETERIZED, balance(of(slurry), of(solid, solution)),
                run(FILTER_PRESS, name + "_crystals", 40, 16));
    }

    /** A dissolved sodium salt stays in the filtrate. The precipitate is ordinary industrial carbonate. */
    private static void precipitate(Builder catalog, String name, Species calcium, Species filtrate, int power) {
        var slurry = Species.solution("gregtech_chemistry:" + name + "_slurry", 2000, CARBONATE, filtrate, filtrate);
        catalog.add("precipitation/" + name, PARAMETERIZED, balance(of(calcium, SODA_ASH, WATER), of(slurry)),
                run(MIXER, name + "_slurry", 100, power).circuit(8));
        catalog.add("filtration/" + name, PARAMETERIZED, balance(of(slurry), of(CARBONATE, filtrate)),
                run(FILTER_PRESS, name, 60, 24));
    }

    private static void drying(Builder catalog) {
        var boric = Species.of("gregtech_chemistry:boric_acide", LIQUID, 1000, "H3BO3");
        var oxide = Species.of("gregtech_chemistry:boron_trioxide", DUST, 5, "B2O3");
        var phthalic = liquid("phthalic_acid", "C8H6O4");
        var anhydride = Species.of("gregtech_chemistry:phthalic_anhydride", DUST, 15, "C8H4O3");
        dry(catalog, SALT_WATER, SALT, "salt_dust", 160, 30, null);
        dry(catalog, CAUSTIC, SODIUM_HYDROXIDE, "sodiumhydroxidesolution", 140, 30,
                evaporate("caustic_soda", 180, 30, 385, 475, 60, 140));
        dry(catalog, boric, oxide, "boron_trioxide_dust", 400, 480,
                evaporate("boron_trioxide", 480, 480, 570, 730, 30, 100));
        dry(catalog, phthalic, anhydride, "phthalic_anhydride_dust", 400, 480,
                evaporate("phthalic_anhydride", 480, 480, 480, 650, 30, 100));
    }

    private static void dry(Builder catalog, Species feed, Species solid, String id, int ticks, int power, Route recovery) {
        var split = balance(of(feed), of(solid, DISTILLED_WATER));
        catalog.add("drying/" + id, PARAMETERIZED, split.discard(DISTILLED_WATER, split.outputs().get(DISTILLED_WATER)),
                Group.DEHYDRATION.run(DEHYDRATOR, id, ticks, power));
        if (recovery != null) catalog.add("condensation/" + recovery.path(), PARAMETERIZED, split, recovery);
    }

    static Route evaporate(String path, int ticks, int power, int low, int high, int minKpa, int maxKpa) {
        return Route.controlled(EVAPORATOR, path, ticks, power, new OperatingWindow(low, high, minKpa, maxKpa, false));
    }
}
