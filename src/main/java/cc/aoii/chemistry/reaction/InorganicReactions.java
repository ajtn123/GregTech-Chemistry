// SPDX-License-Identifier: LGPL-3.0-only
// Route costs and GT quantities adapted from GregTech CEu (GregTech-Modern f013911b).
// Industrial processes adapted from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.*;
import static java.util.List.of;

/** Explicitly approved relationships. No automatic expansion across unrelated minerals or purity grades. */
final class InorganicReactions {
    private InorganicReactions() {}

    static void register(Builder catalog) {
        var lime = carbonate(catalog, CALCITE, QUICKLIME, 200, 1, 1050);
        carbonate(catalog, MAGNESITE, MAGNESIA, 240, 0, 1255,
                heated(REACTION_FURNACE, "carbon_dioxide", 240, 30, 1255));
        solvay(catalog, lime);
        salts(catalog);
        formates(catalog);
        acids(catalog);
        compression(catalog);
    }

    private static Equation carbonate(Builder catalog, Species carbonate, Species oxide, int ticks, int circuit,
                                      int minKelvin, Route... extra) {
        var equation = balance(of(carbonate), of(oxide, CARBON_DIOXIDE));
        String mineral = name(carbonate);
        String decompose = name(oxide) + "_from_" + mineral;
        String carbonateAgain = mineral + "_from_" + name(oxide);
        // Keep the ordinary reactor as the slower entry route. A retort spends its own heat and pressure budget.
        var routes = new ArrayList<Route>();
        var hot = new OperatingWindow(minKelvin, 1600, 100, 200, false);
        var cold = new OperatingWindow(350, 650, 200, 600, true);
        routes.add(run(REACTOR, decompose, ticks, 30).circuit(circuit).inChamber(hot).inSteel());
        routes.add(run(REACTOR, carbonateAgain, 80, 30).circuit(circuit).reversed().inChamber(cold).inSteel());
        routes.add(retort(decompose, ticks / 2, 30, hot));
        routes.add(retort(carbonateAgain, 50, 30, cold).reversed());
        routes.addAll(of(extra));
        catalog.add("carbonate/" + mineral, RULE, equation, routes.toArray(Route[]::new));
        return equation;
    }

    private static void solvay(Builder catalog, Equation lime) {
        var bicarbonate = balance(of(SALT, CARBON_DIOXIDE, AMMONIA, WATER), of(AMMONIUM_CHLORIDE, SODIUM_BICARBONATE));
        var soda = balance(of(SODIUM_BICARBONATE), of(SODA_ASH, CARBON_DIOXIDE, WATER));
        var recovery = balance(of(AMMONIUM_CHLORIDE, QUICKLIME), of(CALCIUM_CHLORIDE, AMMONIA, WATER));
        catalog.add("solvay/bicarbonate", RULE, bicarbonate,
                run(REACTOR, "sodium_bicarbonate_from_salt", 400, 120)
                        .inChamber(new OperatingWindow(293, 350, 200, 600, true)).inSteel());
        catalog.add("solvay/soda_ash", RULE, soda,
                run(ELECTROLYZER, "soda_ash_from_bicarbonate", 200, 120),
                retort("soda_ash_from_bicarbonate", 120, 120, new OperatingWindow(400, 700, 100, 200, false)));
        catalog.add("solvay/ammonia_recovery", RULE, recovery,
                run(REACTOR, "calcium_chloride_from_quicklime", 200, 120)
                        .inChamber(new OperatingWindow(373, 480, 100, 200, false)).inSteel());
        // Only the blast furnace can skip handling the intermediate streams.
        catalog.add("solvay/integrated", PARAMETERIZED, Equation.combine(lime, bicarbonate.times(2), soda, recovery),
                heated(BLAST_FURNACE, "soda_ash_from_calcite", 120, 120, 1500));
        catalog.add("carbonate/soda_ash", RULE, balance(of(SODIUM_HYDROXIDE, CARBON_DIOXIDE), of(SODA_ASH, WATER)),
                run(REACTOR, "soda_ash_from_carbon_dioxide", 80, 480).circuit(2));
        catalog.add("carbonate/elemental_calcite", RULE, balance(of(CALCIUM, CARBON, OXYGEN), of(CALCITE)),
                run(REACTOR, "calcite_from_calcium", 500, 30).inSteel());
        catalog.add("hydration/quicklime", RULE, balance(of(QUICKLIME, WATER), of(CALCIUM_HYDROXIDE)),
                run(REACTOR, "calcium_hydroxide", 100, 60).circuit(1).inSteel());

        // Preserve the authored mineral yield and order. Even explicit recipes must pass the balance check.
        var tronaProducts = new LinkedHashMap<Species, Integer>();
        tronaProducts.put(SODA_ASH, 6);
        tronaProducts.put(SODIUM_BICARBONATE, 6);
        tronaProducts.put(WATER, 2000);
        catalog.add("carbonate/trona", HANDWRITTEN, new Equation(Map.of(TRONA, 16), tronaProducts),
                run(ELECTROLYZER, "trona_electrolysis", 784, 60));
    }

    private static void formates(Builder catalog) {
        for (var gas : of(CARBON_MONOXIDE, CARBON_DIOXIDE)) {
            int oxygen = gas.atoms().get("O");
            catalog.add("carbon/" + name(gas), PARAMETERIZED, balance(of(CARBON, OXYGEN), of(gas)),
                    run(REACTOR, name(gas) + "_from_carbon", 40, 7).circuit(oxygen).inSteel());
        }

        var formate = Species.of("gregtech_chemistry:sodium_formate", Species.Form.LIQUID, 1000, "NaCHO2");
        var sulfate = Species.of("gregtech_chemistry:sodium_sulfate", Species.Form.DUST, 7, "Na2SO4");
        var acid = liquid("formic_acid", "CH2O2");
        var group = ReactionCatalog.Group.CHEMICAL_REACTIONS;
        catalog.add("formate/sodium", RULE, balance(of(SODIUM_HYDROXIDE, CARBON_MONOXIDE), of(formate)),
                group.run(REACTOR, "sodium_formate", 115, 30));
        // A CO2 and water shortcut could start in a Solvay line as soon as another feed ran dry.
        catalog.add("formate/acid", RULE, balance(of(formate, SULFURIC_ACID), of(acid, sulfate)),
                group.run(REACTOR, "formic_acid", 15, 30).circuit(1));
    }

    private static void salts(Builder catalog) {
        catalog.add("brine/salt_water", RULE, balance(of(SALT, WATER), of(SALT_WATER)),
                run(MIXER, "salt_water", 40, 7), run(CENTRIFUGE, "salt_water_separation", 51, 30).reversed());
        catalog.add("brine/chlor_alkali", RULE, balance(of(SALT_WATER), of(SODIUM_HYDROXIDE, CHLORINE, HYDROGEN)),
                run(ELECTROLYZER, "salt_water_electrolysis", 720, 30));
        for (var water : of(WATER, DISTILLED_WATER)) {
            catalog.add("electrolysis/" + name(water), RULE, balance(of(water), of(HYDROGEN, OXYGEN)),
                    run(ELECTROLYZER, name(water) + "_electrolysis", 1500, 30));
        }
        catalog.add("electrolysis/sodium_hydroxide", RULE, balance(of(SODIUM_HYDROXIDE), of(SODIUM, OXYGEN, HYDROGEN)),
                run(ELECTROLYZER, "sodium_hydroxide_electrolysis", 150, 60));
        catalog.add("chloride/sodium", RULE, balance(of(SODIUM, CHLORINE), of(SALT)), run(REACTOR, "salt", 200, 7));
        catalog.add("chloride/magnesium", RULE, balance(of(MAGNESIUM_CHLORIDE, SODIUM), of(MAGNESIUM, SALT)),
                run(REACTOR, "salt_from_magnesium_chloride", 200, 480));
        catalog.add("chloride/potassium", RULE, balance(of(ROCK_SALT, WATER), of(POTASSIUM_HYDROXIDE, HYDROCHLORIC_ACID)),
                run(REACTOR, "potassium_hydroxide", 100, 120),
                run(REACTOR, "neutralize_potassium_hydroxide", 80, 30).circuit(3).reversed());
        catalog.add("chloride/neutralization", RULE, balance(of(SODIUM_HYDROXIDE, HYDROCHLORIC_ACID), of(SALT, WATER)),
                run(REACTOR, "neutralize_sodium_hydroxide", 80, 30).circuit(3));
        catalog.add("bisulfate/salt", RULE, balance(of(SALT, SULFURIC_ACID), of(SODIUM_BISULFATE, HYDROCHLORIC_ACID)),
                run(REACTOR, "sodium_bisulfate_from_salt", 60, 30).circuit(1));
        catalog.add("bisulfate/hydroxide", RULE, balance(of(SODIUM_HYDROXIDE, SULFURIC_ACID), of(SODIUM_BISULFATE, WATER)),
                run(REACTOR, "sodium_bisulfate_from_hydroxide", 60, 30));
    }

    private static void acids(Builder catalog) {
        catalog.add("acid/hydrochloric", RULE, balance(of(CHLORINE, HYDROGEN), of(HYDROCHLORIC_ACID)),
                run(REACTOR, "hydrochloric_acid", 60, 7));
        dilution(catalog, HYDROCHLORIC_ACID, DILUTED_HCL, "hcl", 64);
        dilution(catalog, SULFURIC_ACID, DILUTED_SULFURIC, "sulfuric", 120);
        catalog.add("sulfur/combustion", RULE, balance(of(SULFUR, OXYGEN), of(SULFUR_DIOXIDE)),
                run(REACTOR, "sulfur_dioxide_from_sulfur", 60, 7).circuit(2));
        catalog.add("sulfur/sulfide", RULE, balance(of(OXYGEN, HYDROGEN_SULFIDE), of(WATER, SULFUR_DIOXIDE)),
                run(REACTOR, "sulfur_dioxide_from_sulfide", 120, 30).circuit(1));
        catalog.add("sulfur/oxidation", RULE, balance(of(SULFUR_DIOXIDE, OXYGEN), of(SULFUR_TRIOXIDE)),
                run(REACTOR, "sulfur_trioxide", 200, 7));
        catalog.add("sulfur/hydration", RULE, balance(of(SULFUR_TRIOXIDE, WATER), of(SULFURIC_ACID)),
                run(REACTOR, "sulfuric_acid_from_trioxide", 160, 7));
        catalog.add("sulfur/acid_from_sulfide", RULE, balance(of(HYDROGEN_SULFIDE, OXYGEN), of(SULFURIC_ACID)),
                run(REACTOR, "sulfuric_acid_from_sulfide", 320, 30).circuit(2));

        var ammonia = balance(of(HYDROGEN, NITROGEN), of(AMMONIA));
        catalog.add("nitrogen/ammonia", RULE, ammonia, run(REACTOR, "ammonia_from_elements", 320, 384).circuit(1));
        catalog.add("nitrogen/ammonia_oxidation", RULE, balance(of(OXYGEN, AMMONIA), of(NITRIC_OXIDE, WATER)),
                run(REACTOR, "nitric_oxide_from_ammonia", 160, 30).circuit(1));
        catalog.add("nitrogen/oxidation", RULE, balance(of(OXYGEN, NITRIC_OXIDE), of(NITROGEN_DIOXIDE)),
                run(REACTOR, "nitrogen_dioxide_from_oxide", 160, 30).circuit(1));
        catalog.add("nitrogen/dioxide", RULE, balance(of(NITROGEN, OXYGEN), of(NITROGEN_DIOXIDE)),
                run(LARGE_REACTOR, "nitrogen_dioxide_from_elements", 160, 30).circuit(3));
        catalog.add("nitrogen/absorption", RULE, balance(of(NITROGEN_DIOXIDE, WATER), of(NITRIC_ACID, NITRIC_OXIDE)),
                run(REACTOR, "nitric_acid_from_dioxide_1", 240, 30).circuit(1));
        catalog.add("nitrogen/oxidative_absorption", RULE, balance(of(WATER, OXYGEN, NITROGEN_DIOXIDE), of(NITRIC_ACID)),
                run(REACTOR, "nitric_acid_from_dioxide_2", 240, 30).circuit(3));
        var acid = balance(of(OXYGEN, AMMONIA), of(NITRIC_ACID, WATER));
        catalog.add("nitrogen/acid", RULE, acid, run(LARGE_REACTOR, "nitric_acid_from_ammonia", 320, 30).circuit(24));
        catalog.add("nitrogen/integrated", PARAMETERIZED, Equation.combine(ammonia, acid)
                        .inputOrder(NITROGEN, HYDROGEN, OXYGEN),
                run(LARGE_REACTOR, "nitric_acid_from_elements", 320, 480).circuit(24));
    }

    private static void dilution(Builder catalog, Species acid, Species dilute, String suffix, int power) {
        catalog.add("dilution/" + suffix, PARAMETERIZED, balance(of(acid, WATER), of(dilute)),
                run(MIXER, "dilute_" + suffix, 80, 30).circuit(7),
                run(DISTILLATION, "distill_dilute_" + suffix, 600, power).reversed());
    }

    private static void compression(Builder catalog) {
        compress(catalog, NITROGEN, 600, 30, 1000, 1);
        compress(catalog, HYDROGEN, 400, 480, 1000, 1);
        for (var gas : of(HELIUM, gas("neon", "Ne"), gas("argon", "Ar"), gas("krypton", "Kr"))) {
            compress(catalog, gas, 600, 222, 1000, 1);
        }
        compress(catalog, OXYGEN, 400, 120, 1000, 1);
        compress(catalog, STEAM, 1000, 120, 250, 120);
    }

    private static void compress(Builder catalog, Species gas, int ticks, int power, int volume, int batches) {
        String path = "high_pressure_" + name(gas);
        var compressed = pressureGrade(gas, volume);
        var equation = balance(of(gas), of(compressed)).times(batches);
        var plant = ReactionCatalog.Group.GAS_COMPRESSION.run(GAS_COMPRESSOR, path, ticks, power);
        if (gas.equals(STEAM)) {
            // The plant handles bulk steam at a different volume ratio.
            catalog.add("compression/steam", PARAMETERIZED, equation, plant);
        } else {
            catalog.add("compression/" + name(gas), PARAMETERIZED, equation, plant,
                    run(COMPACT_GAS_COMPRESSOR, path, ticks / 2, power).portion(4));
        }
    }

    static Species pressureGrade(Species gas, int volume) {
        return gas.grade("gregtech_chemistry:high_pressure_" + name(gas), Species.Form.GAS, volume);
    }

    private static String name(Species species) {
        return species.id().substring(species.id().indexOf(':') + 1);
    }
}
