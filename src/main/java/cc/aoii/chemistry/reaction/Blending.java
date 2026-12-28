// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.Species.Portion;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MIXING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Measured product grades and the corresponding bulk charges. */
final class Blending {
    private Blending() {}

    static void register(Builder catalog) {
        diesel(catalog);
        propellants(catalog);
        construction(catalog);
        solutions(catalog);
    }

    private static void diesel(Builder catalog) {
        var diesel = feed("diesel", LIQUID);
        var boosted = feed("cetane_boosted_diesel", LIQUID);
        catalog.formulate("blending/diesel", blend("Light and heavy cuts in a five-to-one ratio.",
                        diesel.amount(6000), LIGHT_FUEL.amount(5000), HEAVY_FUEL.amount(1000)),
                run(MIXER, "diesel", 16, 120), run(LARGE_REACTOR, "diesel_shortcut", 100, 480).circuit(24).times(4));
        for (var fuel : of(diesel, BIO_DIESEL)) {
            boolean bio = fuel.equals(BIO_DIESEL);
            String small = "cetane_diesel_from_" + (bio ? "biodiesel" : "diesel");
            String large = "cetane_diesel_from_" + fuel.path() + "_shortcut";
            catalog.formulate("blending/" + small, blend("The biological feed has a lower recovery into the boosted grade.",
                            boosted.amount(bio ? 750 : 1000), fuel.amount(1000), TETRANITROMETHANE.amount(bio ? 40 : 20)),
                    run(MIXER, small, 20, 480), run(LARGE_REACTOR, large, 120, 480).times(10).circuit(24));
        }
    }

    private static void propellants(Builder catalog) {
        catalog.formulate("blending/rocket_fuel", blend("The standard fuel grade uses gaseous oxygen.",
                        feed("rocket_fuel", LIQUID).amount(3000), OXYGEN.amount(1000), DIMETHYLHYDRAZINE.amount(1000)),
                run(MIXER, "rocket_fuel_from_oxygen", 60, 16));
        var mono = Species.of("gregtech_chemistry:monomethylhydrazine", LIQUID, 1000, "CH6N2");
        var hydrazine = Species.of("gregtech_chemistry:hydrazine", LIQUID, 1000, "N2H4");
        var liquidOxygen = OXYGEN.grade(OXYGEN.id(), LIQUID, 1000);
        premium(catalog, "rocket_fuel_h8n4c2o4", DIMETHYLHYDRAZINE, DINITROGEN_TETROXIDE, 480, 1920);
        premium(catalog, "rocket_fuel_cn3h7o3", mono, NITRIC_ACID, 200, 1920);
        premium(catalog, "rocket_fuel_rp_1", RP_1, liquidOxygen, 16, 1920);
        premium(catalog, "dense_hydrazine_fuel_mixture", hydrazine, METHANOL, 320, 240);
    }

    private static void premium(Builder catalog, String path, Species first, Species second, int ticks, int power) {
        var fuel = Species.stream("gregtech_chemistry:" + path, LIQUID);
        catalog.formulate("blending/" + path, blend("Equal feed volumes yield one batch at the industrial fuel grade.",
                        fuel.amount(1000), first.amount(1000), second.amount(1000)),
                MIXING.run(MIXER, path, ticks, power));
    }

    private static void construction(Builder catalog) {
        var stone = feed("stone", DUST);
        var concrete = feed("concrete", LIQUID);
        catalog.formulate("construction/clay", blend("Four aggregate dusts give four ingot volumes of concrete.",
                        concrete.amount(576), feed("clay", DUST).amount(1), stone.amount(3), WATER.amount(500)),
                run(MIXER, "concrete_from_clay", 20, 16));
        for (var carbonate : of(CALCITE, feed("marble", DUST))) {
            catalog.formulate("construction/" + carbonate.path(), blend("The gypsum blend gives eight ingot volumes.",
                            concrete.amount(1152), stone.amount(2), carbonate.amount(1), GYPSUM.amount(1), WATER.amount(1000)),
                    run(MIXER, "concrete_from_" + carbonate.path(), 40, 16));
        }
        catalog.formulate("construction/foam", blend("One charge expands to eight buckets of foam.",
                        feed("construction_foam", LIQUID).amount(8000), concrete.amount(576), feed("raw_rubber", DUST).amount(1)),
                run(MIXER, "construction_foam", 20, 16));
        for (var water : of(WATER, DISTILLED_WATER)) {
            String path = water == WATER ? "drilling_fluid" : "drilling_fluid_distilled";
            catalog.formulate("construction/" + path, blend("Fine stone is suspended in the lubricated water.",
                            feed("drilling_fluid", LIQUID).amount(5000), stone.amount(1), LUBRICANT.amount(20), water.amount(4980)),
                    run(MIXER, path, water == WATER ? 64 : 48, 16));
        }
    }

    private static void solutions(Builder catalog) {
        catalog.add("mixing/nitration", RULE, balance(of(NITRIC_ACID, SULFURIC_ACID), of(NITRATION_MIXTURE)),
                run(MIXER, "nitration_mixture", 500, 2),
                run(CENTRIFUGE, "nitration_mixture_separation", 192, 30).reversed());
        catalog.add("mixing/ender_pearl", RULE, balance(of(dust("beryllium", 1, "Be"),
                        dust("potassium", 1, "K"), NITROGEN), of(ENDER_PEARL)),
                run(MIXER, "ender_pearl_dust", 160, 480).circuit(1));
        for (var solvent : of(ACETONE, METHYL_ACETATE)) {
            String path = "glue_from_" + solvent.path();
            catalog.formulate("mixing/" + path, blend("Polyvinyl acetate and solvent make a fixed glue grade.",
                            feed("glue", LIQUID).amount(2500), PolymerReactions.PVAC.amount(1000), solvent.amount(1500)),
                    run(MIXER, path, 50, 7));
        }
        var coolant = Species.stream("gregtech_chemistry:coolant_liquid", LIQUID);
        catalog.formulate("mixing/coolant", blend("Two dusts of lazurite per bucket.",
                        coolant.amount(1000), feed("lazurite", DUST).amount(2), DISTILLED_WATER.amount(1000)),
                MIXING.run(MIXER, "coolant_liquid", 200, 30));
        catalog.formulate("mixing/pcb_coolant", blend("A three-to-one blend with prepared coolant.",
                        feed("pcb_coolant", LIQUID).amount(1000), PCB.amount(750), coolant.amount(250)),
                run(MIXER, "pcb_coolant", 200, 480));
        catalog.formulate("kelp/slurry", blend("Eight dried kelp per bucket of slurry.",
                        Species.stream("gregtech_chemistry:kelp_slurry", LIQUID).amount(1000),
                        Species.item("minecraft:dried_kelp").amount(8), WATER.amount(1000)),
                MIXING.run(MIXER, "kelp_slurry", 600, 30));
    }

    private static Formulation blend(String note, Portion product, Portion... feeds) {
        return new Formulation(note, amounts(feeds), amounts(product));
    }
}
