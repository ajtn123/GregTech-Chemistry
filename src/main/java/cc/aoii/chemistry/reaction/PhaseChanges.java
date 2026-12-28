// SPDX-License-Identifier: LGPL-3.0-only
// Cooling and heating parameters adapted from GregTech CEu f013911b and GTOCore 4c4e354d.
// See NOTICE.md for the GregTech CEu and GregTech Odyssey contributors.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Group;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicReactions.pressureGrade;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** A change of phase is always opt-in. In particular, only specific gases require compression. */
final class PhaseChanges {
    private PhaseChanges() {}

    static void register(Builder catalog) {
        var ice = WATER.grade("gtceu:ice", LIQUID, 1000);
        catalog.add("freezing/ice", RULE, balance(of(WATER), of(ice)), run(VACUUM_FREEZER, "ice", 50, 30));
        for (var gas : of(HYDROGEN, NITROGEN, OXYGEN)) {
            String path = "liquid_" + gas.id().split(":")[1];
            String material = gas == OXYGEN ? gas.id() : "gregtech_chemistry:" + path;
            var condensed = gas.grade(material, LIQUID, 1000);
            catalog.add("cooling/" + path, PARAMETERIZED, balance(of(pressureGrade(gas, 1000)), of(condensed)),
                    Group.COOLING.run(VACUUM_FREEZER, path, gas == NITROGEN ? 320 : 240, gas == HYDROGEN ? 7680 : 1920));
        }
        var helium = HELIUM.grade(HELIUM.id(), LIQUID, 1000);
        catalog.add("cooling/liquid_helium", RULE, balance(of(HELIUM), of(helium)),
                run(VACUUM_FREEZER, "liquid_helium", 240, 1920));
        var ammonia = AMMONIA.grade("gregtech_chemistry:liquid_ammonia", LIQUID, 125);
        catalog.add("cooling/liquid_ammonia", PARAMETERIZED, balance(of(AMMONIA), of(ammonia)).times(8),
                Group.COOLING.run(VACUUM_FREEZER, "liquid_ammonia", 200, 480));

        atmosphere(catalog, "air", 480, false);
        atmosphere(catalog, "nether_air", 1920, false);
        atmosphere(catalog, "ender_air", 7680, false);
        atmosphere(catalog, "glacial_air", 1920, true);
        atmosphere(catalog, "jupiter_air", 120, true);

        var supercritical = CARBON_DIOXIDE.grade("gregtech_chemistry:supercritical_carbon_dioxide", LIQUID, 1000);
        catalog.add("heating/supercritical_co2", RULE, balance(of(CARBON_DIOXIDE), of(supercritical)),
                Group.HEATING.run(FLUID_HEATER, "supercritical_carbon_dioxide", 40000, 480));
        var solution = Species.of("gregtech_chemistry:germanium_tetrachloride_solution", LIQUID, 1000, "GeCl4");
        var vapor = solution.grade(solution.id(), GAS, 1000);
        catalog.add("heating/germanium_tetrachloride", RULE, balance(of(solution), of(vapor)),
                Group.HEATING.run(FLUID_HEATER, "heater_germanium_tetrachloride_solution", 20, 30));
    }

    private static void atmosphere(Builder catalog, String name, int power, boolean planetary) {
        String path = "liquid_" + name;
        var gas = Species.stream((planetary ? "gregtech_chemistry:" : "gtceu:") + name, GAS);
        var liquid = Species.stream(planetary ? gas.id() : "gtceu:" + path, LIQUID);
        var cooling = Equation.declared("Regional air composition and trace yields belong to the fractionation recipe.",
                amounts(gas.amount(4000)), amounts(liquid.amount(4000)));
        var group = planetary ? Group.COOLING : Group.BASE;
        catalog.add("cooling/" + path, HANDWRITTEN, cooling,
                group.run(VACUUM_FREEZER, path, planetary ? 160 : 80, power));
    }
}
