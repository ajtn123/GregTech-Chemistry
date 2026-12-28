// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Reactor feedstocks, industrial acids and the direct routes between their precursors. */
final class ReactorFeeds {
    private ReactorFeeds() {}

    static void register(Builder catalog) {
        carbon(catalog);
        acids(catalog);
        chlorides(catalog);
        salts(catalog);
    }

    private static void carbon(Builder catalog) {
        var ash = feed("ash", DUST);
        for (String fuel : of("charcoal", "coal")) {
            for (var form : of(GEM, DUST)) {
                var material = feed(fuel, form);
                for (var gas : of(CARBON_MONOXIDE, CARBON_DIOXIDE)) {
                    int oxygen = gas.atoms().get("O");
                    String path = gas.path() + "_from_" + fuel + (form == GEM ? "_gem" : "_dust");
                    var batch = Recovery.of("Coal and charcoal leave a separate one-in-nine ash roll.",
                            amounts(material.amount(1), OXYGEN.amount(1000 * oxygen)), amounts(gas.amount(1000)),
                            Recovery.fraction(ash, 1, 1, 9));
                    catalog.recover("carbon/" + path, batch, run(REACTOR, path, 80, 7).circuit(oxygen));
                }
            }
        }
    }

    private static void acids(Builder catalog) {
        catalog.add("sulfur/aqueous", RULE,
                balance(of(SULFUR, WATER), of(SULFURIC_ACID, HYDROGEN)).discard(HYDROGEN, 6000),
                run(LARGE_REACTOR, "sulfuric_acid_from_sulfur", 320, 480).circuit(24));
        catalog.add("sulfur/hydrogen_sulfide", RULE, balance(of(SULFUR, HYDROGEN), of(HYDROGEN_SULFIDE)),
                run(REACTOR, "hydrogen_sulfide", 60, 7));
        catalog.add("fluoride/hydrogen", RULE, balance(of(HYDROGEN, FLUORINE), of(HYDROFLUORIC_ACID)),
                run(REACTOR, "hydrofluoric_acid_from_elements", 60, 7));

        var phosphorus = dust("phosphorus", 1, "P");
        var pentoxide = dust("phosphorus_pentoxide", 14, "P4O10");
        var apatite = dust("apatite", 9, "Ca5P3O12Cl");
        var gypsum = dust("gypsum", 8, "CaSO6H4");
        var oxidize = balance(of(phosphorus, OXYGEN), of(pentoxide));
        var hydrate = balance(of(pentoxide, WATER), of(PHOSPHORIC_ACID));
        catalog.add("phosphate/oxidation", RULE, oxidize,
                run(REACTOR, "phosphorus_pentoxide_from_elements", 40, 30).circuit(1));
        catalog.add("phosphate/hydration", RULE, hydrate, run(REACTOR, "phosphoric_acid_from_pentoxide", 40, 30));
        catalog.add("phosphate/apatite", RULE,
                balance(of(apatite, SULFURIC_ACID, WATER), of(gypsum, HYDROCHLORIC_ACID, PHOSPHORIC_ACID)),
                run(REACTOR, "phosphoric_acid_from_apatite", 320, 30));
        catalog.add("phosphate/elements", PARAMETERIZED, Equation.combine(oxidize, hydrate)
                        .inputOrder(phosphorus, WATER, OXYGEN),
                run(LARGE_REACTOR, "phosphoric_acid_from_elements", 320, 30).circuit(24).portion(2));
    }

    private static void chlorides(Builder catalog) {
        var iron = dust("iron", 1, "Fe");
        var ferrous = liquid("iron_ii_chloride", "FeCl2");
        catalog.add("chloride/iron_iii", RULE, balance(of(iron, HYDROCHLORIC_ACID), of(IRON_CHLORIDE, HYDROGEN)),
                run(REACTOR, "iron_3_chloride", 400, 30).circuit(1));
        catalog.add("chloride/iron_ii", RULE, balance(of(IRON_CHLORIDE, CHLOROBENZENE),
                        of(ferrous, HYDROCHLORIC_ACID, DICHLOROBENZENE)),
                run(LARGE_REACTOR, "iron_2_chloride", 400, 120).circuit(1));
        var sodiumHypochlorite = Species.of("gregtech_chemistry:sodium_hypochlorite", DUST, 3, "NaClO");
        catalog.add("chloride/bleach", RULE, balance(of(SODIUM_HYDROXIDE, CHLORINE), of(sodiumHypochlorite, SALT, WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_hypochlorite_dust", 80, 120).circuit(1));
        catalog.add("chloride/hypochlorous", RULE,
                balance(of(WATER, CHLORINE), of(DILUTED_HCL, HYPOCHLOROUS_ACID)),
                run(REACTOR, "hypochlorous_acid", 120, 30).circuit(11));
        var mercury = liquid("mercury", "Hg");
        var assisted = balance(of(WATER, CHLORINE), of(HYPOCHLOROUS_ACID, HYDROGEN)).times(10)
                .discard(HYDROGEN, 10000).consumeAid(mercury.amount(1000));
        catalog.add("chloride/mercury", PARAMETERIZED, assisted.inputOrder(mercury, WATER, CHLORINE),
                run(REACTOR, "hypochlorous_acid_mercury", 600, 7).circuit(10));
    }

    private static void salts(Builder catalog) {
        var potassium = dust("potassium", 1, "K");
        var saltpeter = dust("saltpeter", 5, "KNO3");
        var niobium = dust("niobium", 1, "Nb");
        var nitride = dust("niobium_nitride", 2, "NbN");
        catalog.add("salt/sulfide", RULE, balance(of(SODIUM, SULFUR), of(SODIUM_SULFIDE)),
                run(REACTOR, "sodium_sulfide", 60, 30));
        catalog.add("salt/nitrate", RULE, balance(of(potassium, OXYGEN, NITROGEN), of(saltpeter)),
                run(REACTOR, "saltpeter", 180, 30));
        catalog.add("nitride/niobium", RULE, balance(of(niobium, NITROGEN), of(nitride)),
                run(REACTOR, "niobium_nitride", 200, 480));
        catalog.add("alloy/sodium_potassium", RULE, balance(of(SODIUM, potassium), of(liquid("sodium_potassium", "NaK"))),
                run(REACTOR, "sodium_potassium", 300, 30));
    }
}
