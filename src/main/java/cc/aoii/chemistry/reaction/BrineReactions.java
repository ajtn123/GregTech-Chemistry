// SPDX-License-Identifier: LGPL-3.0-only
// Industrial brine and kelp yields adapted from GTOCore 4c4e354d (GregTech Odyssey contributors).
// See NOTICE.md for the original sources.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import cc.aoii.chemistry.reaction.ReactionCatalog.Group;

import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Keep the two halogen supply chains explicit. A brine carries trace species absent from pure salt. */
final class BrineReactions {
    private static final String ASSAY = "The pack fixes the trace halogen and residual brine yields.";
    private static final Species IODINE = dust("iodine", 1, "I");

    private BrineReactions() {}

    static void register(Builder catalog) {
        var raw = solution("raw_brine");
        var hot = solution("hot_brine");
        var chlorinated = solution("hot_chlorinated_brominated_brine");
        var alkaline = solution("hot_alkaline_debrominated_brine");
        var neutral = solution("hot_debrominated_brine");
        var depleted = solution("debrominated_brine");
        var vapor = Species.stream("gregtech_chemistry:brominated_chlorine_vapor", GAS);
        var exhaust = Species.stream("gregtech_chemistry:acidic_bromine_exhaust", GAS);
        var acidic = solution("acidic_bromine_solution");
        var concentrate = Species.of("gregtech_chemistry:concentrated_bromine_solution", LIQUID, 2000, "Br2Cl");
        var hydrogenIodide = Species.of("gregtech_chemistry:hydrogen_iodide", GAS, 1000, "HI");
        var potassium = dust("potassium", 1, "K");
        var bromine = liquid("bromine", "Br");

        brine(catalog, EVAPORATION_PLANT, "brine_evaporation", 1000, 480,
                amounts(SALT_WATER.amount(20000)), amounts(raw.amount(1000)));
        brine(catalog, FLUID_HEATER, "brine_heating", 12000, 480, amounts(raw.amount(1000)), amounts(hot.amount(1000)));
        brine(catalog, REACTOR, "brine_chlorination", 100, 480,
                amounts(hot.amount(1000), CHLORINE.amount(1000)), amounts(chlorinated.amount(2000)));
        brine(catalog, REACTOR, "brine_filtration", 300, 480,
                amounts(chlorinated.amount(1000), CHLORINE.amount(1000), STEAM.amount(1000)),
                amounts(alkaline.amount(1000), vapor.amount(2000)));
        brine(catalog, REACTOR, "brominated_chlorine_vapor_condensation", 200, 480,
                amounts(vapor.amount(1000), WATER.amount(1000)), amounts(acidic.amount(1000), WATER.amount(1000)));
        brine(catalog, REACTOR, "bromine_vapor_concentration", 100, 480,
                amounts(acidic.amount(1000), STEAM.amount(1000)), amounts(concentrate.amount(1000), exhaust.amount(1000)));
        catalog.add("brine/bromine_distillation", PARAMETERIZED,
                new Equation(amounts(concentrate.amount(1000)), amounts(CHLORINE.amount(500), bromine.amount(1000))),
                Group.BRINE.run(DISTILLATION, "bromine_distillation", 500, 480));

        brine(catalog, REACTOR, "brine_neutralization", 100, 480,
                amounts(alkaline.amount(3000), potassium.amount(1)), amounts(neutral.amount(2000), ROCK_SALT.amount(2)));
        brine(catalog, REACTOR, "debrominated_brine_raw_brine_mixing", 200, 480,
                amounts(raw.amount(1000), neutral.amount(1000)), amounts(hot.amount(1000), depleted.amount(1000)));
        brine(catalog, REACTOR, "acidic_bromine_exhaust_heating", 100, 480,
                amounts(exhaust.amount(1000), hot.amount(1000)), amounts(chlorinated.amount(1000), STEAM.amount(3000)));
        brine(catalog, CENTRIFUGE, "debrominated_brine_decomposition", 60, 120,
                amounts(depleted.amount(2000)), amounts(SALT_WATER.amount(1000)));
        brine(catalog, REACTOR, "brine_acidification", 100, 240,
                amounts(hot.amount(2000), HYDROCHLORIC_ACID.amount(1000)),
                amounts(alkaline.amount(2000), hydrogenIodide.amount(1000)));
        // The original line recovers one iodine dust for two HI. Account for the unrecovered half.
        var oxidation = balance(of(hydrogenIodide, OXYGEN), of(IODINE, WATER)).discard(IODINE, 1);
        catalog.add("brine/iodine", PARAMETERIZED, oxidation, Group.BRINE.run(REACTOR, "iodine", 1000, 240));
        kelp(catalog);
    }

    private static Species solution(String path) {
        return Species.stream("gregtech_chemistry:" + path, LIQUID);
    }

    private static void brine(Builder catalog, Equipment machine, String path, int ticks, int power,
                              Map<Species, Integer> feeds, Map<Species, Integer> products) {
        catalog.add("brine/" + path, HANDWRITTEN, Equation.declared(ASSAY, feeds, products),
                Group.BRINE.run(machine, path, ticks, power));
    }

    private static void kelp(Builder catalog) {
        var kelp = solution("kelp_slurry");
        var iodide = Species.of("gregtech_chemistry:enriched_potassium_iodide_slurry", LIQUID, 1000, "KI");
        var slurry = Species.solution("gregtech_chemistry:iodine_containing_slurry", 1000, IODINE, ROCK_SALT);
        catalog.add("kelp/iodide", HANDWRITTEN, Equation.declared("Only the iodide fraction is collected from kelp.",
                        amounts(kelp.amount(1000)), amounts(iodide.amount(100))),
                Group.DISTILLATION.run(DISTILLERY, "enriched_potassium_iodide_slurry", 200, 30));
        catalog.add("kelp/oxidation", RULE, balance(of(CHLORINE, iodide), of(slurry)),
                Group.CHEMICAL_REACTIONS.run(REACTOR, "iodine_containing_slurry", 100, 120));
        catalog.add("kelp/iodine", RULE, balance(of(slurry), of(IODINE, ROCK_SALT)),
                Group.CENTRIFUGATION.run(CENTRIFUGE, "iodine_dust", 200, 120));
    }
}
