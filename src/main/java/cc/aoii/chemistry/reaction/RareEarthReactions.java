// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.PARAMETERIZED;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.ResinColumn.*;
import static cc.aoii.chemistry.reaction.ResinColumn.Grade.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Shared ore, oxide and chloride processing for the seventeen target metals. */
final class RareEarthReactions {
    static final Species RARE_DUST = Species.stream("gtceu:rare_earth", DUST);
    static final Species CERIUM_SOLUTION = solution("concentrated_cerium_chloride_solution");
    static final Species SAMARIUM_SOLUTION = solution("samarium_chloride_concentrate_solution");

    // Preserve the historical output bus order. This differs from the order of the engraving IDs.
    private static final List<ResinColumn> OXIDES = of(LANTHANUM, PRASEODYMIUM, NEODYMIUM, CERIUM,
            EUROPIUM, GADOLINIUM, SAMARIUM, TERBIUM, DYSPROSIUM, HOLMIUM, ERBIUM, THULIUM, YTTERBIUM,
            LUTETIUM, SCANDIUM, YTTRIUM, PROMETHIUM);

    private RareEarthReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        sludge(catalog);
        RareEarthReagents.register(catalog);
        RareEarthLeaching.register(catalog);
        chlorides(catalog);
        for (var column : ResinColumn.values()) {
            catalog.resin(column);
            var name = column.metal().path();
            catalog.add("rare_earth/oxide/" + name, PARAMETERIZED,
                    Equation.balance(of(column.oxide(), CARBON), of(column.metal(), CARBON_DIOXIDE)),
                    ROASTING.heated(REACTION_FURNACE, name + "_dust", 200, 480, 2500));
        }
    }

    private static void sludge(ReactionCatalog.Builder catalog) {
        var slurry = Species.stream("gtceu:rare_earth_sludge_mixture", LIQUID);
        var light = Species.stream("gtceu:light_rare_earth_sludge", DUST);
        var heavy = Species.stream("gtceu:heavy_rare_earth_sludge", DUST);
        catalog.recover("rare_earth/dissolve", Recovery.of("The mined rare earth blend has no fixed metal ratio.",
                        amounts(RARE_DUST.amount(4), HYDROCHLORIC_ACID.amount(6000), WATER.amount(3000)),
                        amounts(slurry.amount(1000))),
                BASE.run(MIXER, "rare_earth_sludge_mixture_from_pure_rare_earth", 480, 480));
        catalog.recover("rare_earth/wash", Recovery.of("Separate the blend into light and heavy fractions.",
                        amounts(slurry.amount(1000), AMMONIA.amount(6000)),
                        amounts(AMMONIUM_CHLORIDE.amount(12), light.amount(2), heavy.amount(2))),
                BASE.run(CENTRIFUGE, "rare_earth_sludge_dust_washing_from_sludge_mixture", 360, 480));
        catalog.recover("rare_earth/light", Recovery.of("Independent recoveries from the light sludge.",
                        amounts(light.amount(1)), Map.of(), roll(CERIUM.metal(), 1, 2800),
                        roll(NEODYMIUM.metal(), 1, 3200), roll(LANTHANUM.metal(), 1, 1500)),
                BASE.run(ELECTROMAGNETIC_SEPARATOR, "sift_light_rare_earth_sludge", 70, 1920));
        catalog.recover("rare_earth/heavy", Recovery.of("Independent recoveries from the heavy sludge.",
                        amounts(heavy.amount(1)), Map.of(), roll(dust("cadmium", 1, "Cd"), 1, 1800),
                        roll(SAMARIUM.metal(), 1, 2700), roll(YTTRIUM.metal(), 1, 1800)),
                BASE.run(ELECTROMAGNETIC_SEPARATOR, "sift_heavy_rare_earth_sludge", 70, 1920));
    }

    private static void chlorides(ReactionCatalog.Builder catalog) {
        concentrate(catalog, "concentrated_cerium_chloride_solution66", CERIUM_SOLUTION, CERIUM);
        concentrate(catalog, "samarium_chloride_concentrate_solution67", SAMARIUM_SOLUTION, SAMARIUM);
        fractionate(catalog, "samarium_chloride_concentrate_solution69", ENRICHED.solution(), DILUTED.solution());
        fractionate(catalog, "samarium_chloride_concentrate_solution70", DILUTED.solution(), solution("red_mud"));
    }

    private static void concentrate(ReactionCatalog.Builder catalog, String path, Species solution, ResinColumn target) {
        catalog.recover("rare_earth/concentrate/" + solution.path(),
                Recovery.of("The chloride solution retains a mixed rare earth fraction after oxide removal.",
                        amounts(solution.amount(1000)), amounts(target.oxide().amount(4), CONCENTRATED.solution().amount(1000))),
                RARE_EARTH.run(RARE_EARTH_CENTRIFUGE, path, 20, 491520));
    }

    private static void fractionate(ReactionCatalog.Builder catalog, String path, Species solution, Species remainder) {
        var products = new LinkedHashMap<Species, Integer>();
        for (var column : OXIDES) {
            var oxide = column.oxide();
            products.put(oxide.grade(oxide.id(), SMALL_DUST, 4 * oxide.units()), 1);
        }
        products.put(remainder, 1000);
        catalog.recover("rare_earth/fractionate/" + solution.path(),
                Recovery.of("A centrifuge collects a small dust of each oxide instead of loading a selective resin.",
                        amounts(solution.amount(1000)), products),
                RARE_EARTH.run(RARE_EARTH_CENTRIFUGE, path, 20, 491520));
    }

    static Species solution(String path) {
        return Species.stream("gregtech_chemistry:" + path, LIQUID);
    }
}
