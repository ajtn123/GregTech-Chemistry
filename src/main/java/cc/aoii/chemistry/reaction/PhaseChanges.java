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
    static final Species CLOUD_SEED = fluid("cloud_seed");
    static final Species HOOTCH = fluid("hootch");
    static final Species FINE_TUBING = Species.item("gregtech_chemistry:fullerene_polymer_matrix_fine_tubing");
    private static final Species ICE = WATER.grade("gtceu:ice", LIQUID, 1000);
    private static final Species LIQUID_HELIUM = HELIUM.grade(HELIUM.id(), LIQUID, 1000);

    private PhaseChanges() {}

    static void register(Builder catalog) {
        catalog.add("freezing/ice", RULE, balance(of(WATER), of(ICE)), run(VACUUM_FREEZER, "ice", 50, 30));
        for (var gas : of(HYDROGEN, NITROGEN, OXYGEN)) {
            String path = "liquid_" + gas.id().split(":")[1];
            String material = gas == OXYGEN ? gas.id() : "gregtech_chemistry:" + path;
            var condensed = gas.grade(material, LIQUID, 1000);
            catalog.add("cooling/" + path, PARAMETERIZED, balance(of(pressureGrade(gas, 1000)), of(condensed)),
                    Group.COOLING.run(VACUUM_FREEZER, path, gas == NITROGEN ? 320 : 240, gas == HYDROGEN ? 7680 : 1920));
        }
        catalog.add("cooling/liquid_helium", RULE, balance(of(HELIUM), of(LIQUID_HELIUM)),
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
        var aminated = OrganicSpecies.organic("aminated_fullerene", "C60H12N12");
        var aza = aminated.grade("gregtech_chemistry:azafullerene", GAS, 1000);
        var rhenium = Species.of("gtceu:rhenium", TINY_DUST, 9, "Re");
        catalog.add("heating/azafullerene", RULE, new Equation(amounts(aminated.amount(100)), amounts(aza.amount(100))),
                Group.HEATING.run(FLUID_HEATER, "azafullerene", 120, 480).inCleanroom().using(rhenium.amount(36)));
        catalog.formulate("heating/biomedium", Blending.blend("Sterilization retains the full volume of growth medium.",
                        fluid("biohmediumsterilized").amount(100), fluid("biomediumraw").amount(100)),
                Group.HEATING.run(FLUID_HEATER, "biohmediumsterilized", 400, 480).inRoom(ReactionCatalog.Room.STERILE));
        catalog.formulate("heating/fire_water", Blending.blend("One tiny dust of Blaze treats one bucket of Hootch.",
                        fluid("fire_water").amount(1000), OrganicSpecies.feed("blaze", TINY_DUST).amount(1),
                        HOOTCH.amount(1000)), Group.HEATING.run(FLUID_HEATER, "fire_water", 40, 120));
    }

    static void pack(Builder catalog, PackReagent.Keys keys) {
        packCooling(catalog, keys);
        var gas = Species.stream(keys.id(PackReagent.BEDROCK_GAS), GAS);
        catalog.formulate("heating/bedrock_gas", Blending.blend("A bucket of purified bedrock solution flashes to gas.",
                        gas.amount(1000), keys.liquid(PackReagent.CLEAN_BEDROCK_SOLUTION).amount(1000)),
                Group.HEATING.run(FLUID_HEATER, "bedrock_gas", 200, 7864320));
        catalog.formulate("heating/cloud_seed", Blending.blend("Four Gold Algae are spent for each bucket of coolant.",
                        CLOUD_SEED.amount(1000), keys.item(PackReagent.GOLD_ALGAE).amount(4),
                        fluid("coolant_liquid").amount(1000)),
                Group.HEATING.run(FLUID_HEATER, "cloud_seed", 300, 30));
    }

    /** Keep the pack's castings and workpieces out of standalone progression. */
    private static void packCooling(Builder catalog, PackReagent.Keys keys) {
        cast(catalog, Species.of("gtceu:stainless_steel", LIQUID, 9 * 144, "Fe6CrMnNi"), 120);
        cast(catalog, Species.of("gtceu:manganese_phosphide", LIQUID, 2 * 144, "MnP"), 80);
        var fuming = NITRIC_ACID.grade("gregtech_chemistry:fuming_nitric_acid", LIQUID, 1000);
        var crystals = fuming.grade("gregtech_chemistry:crystalline_nitric_acid", DUST, 5);
        catalog.add("cooling/fuming_nitric_acid", RULE, balance(of(fuming), of(crystals)),
                Group.COOLING.run(VACUUM_FREEZER, "fuming_nitric_acid", 180, 120));

        var hot = Species.of(keys.id(PackReagent.DRACONIUM), HOT_INGOT, 1, "Dc");
        var ingot = hot.grade(hot.id(), INGOT, 1);
        catalog.add("cooling/draconium_ingot", HANDWRITTEN,
                new Equation(amounts(hot.amount(1), LIQUID_HELIUM.amount(1000)),
                        amounts(ingot.amount(1), HELIUM.amount(1000))).discard(HELIUM, 500),
                Group.COOLING.run(VACUUM_FREEZER, "draconium_ingot", 100, 125829120));

        var oganesson = Species.of(keys.id(PackReagent.HOT_OGANESSON), LIQUID, 1000, "Og");
        var metastable = oganesson.grade(keys.id(PackReagent.METASTABLE_OGANESSON), LIQUID, 144);
        var enderium = Species.stream(keys.id(PackReagent.ENDERIUM), SMALL_DUST);
        catalog.formulate("cooling/metastable_oganesson", new Formulation(
                        "The cryotheum charge leaves two small enderium dusts per unit of metastable oganesson.",
                        amounts(oganesson.amount(1000), fluid("gelid_cryotheum").amount(144)),
                        amounts(enderium.amount(2), metastable.amount(144))),
                Group.COOLING.run(VACUUM_FREEZER, "metastable_oganesson", 280, 491520));
        var pearl = ENDER_PEARL.grade(ENDER_PEARL.id(), GEM, 10);
        catalog.formulate("cooling/frozen_pearl", Blending.blend("Freeze one intact Ender Pearl.",
                        keys.item(PackReagent.FROZEN_PEARL).amount(1), pearl.amount(1)),
                Group.COOLING.run(VACUUM_FREEZER, "frozen_pearl", 600, 120));
        catalog.formulate("cooling/fullerene_polymer_matrix_fine_tubing", Blending.blend(
                        "One soft tube sets into one fine tube.",
                        FINE_TUBING.amount(1),
                        Species.item("gregtech_chemistry:fullerene_polymer_matrix_soft_tubing").amount(1)),
                Group.COOLING.run(VACUUM_FREEZER, "fullerene_polymer_matrix_fine_tubing", 240, 500));
        catalog.formulate("cooling/cold_ice_casing", Blending.blend(
                        "Reinforce a frostproof casing with four ingots of vanadium gallium and ten buckets of ice.",
                        keys.item(PackReagent.COLD_ICE_CASING).amount(1),
                        Species.item("gtceu:frostproof_machine_casing").amount(1), ICE.amount(10000),
                        Species.of("gtceu:vanadium_gallium", LIQUID, 576, "V3Ga").amount(576)),
                Group.COOLING.run(VACUUM_FREEZER, "cold_ice_casing", 200, 1920));
        catalog.formulate("cooling/space_coolant_cell_10k", Blending.blend(
                        "Charge one tungsten steel cell with a bucket of prepared coolant.",
                        keys.item(PackReagent.SPACE_COOLANT_CELL_10K).amount(1),
                        Species.item("gtceu:tungsten_steel_fluid_cell").amount(1), fluid("coolant_liquid").amount(1000)),
                Group.COOLING.run(VACUUM_FREEZER, "space_coolant_cell_10k", 400, 7680));
    }

    private static void cast(Builder catalog, Species alloy, int ticks) {
        String path = alloy.path() + "_ingot";
        catalog.formulate("cooling/" + path, Blending.blend(
                        "One ingot takes 144 mB of alloy, a fraction of its full formula charge.",
                        Species.stream(alloy.id(), INGOT).amount(1), alloy.amount(144)),
                Group.COOLING.run(VACUUM_FREEZER, path, ticks, 120));
    }

    private static Species fluid(String name) {
        return Species.stream("gregtech_chemistry:" + name, LIQUID);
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
