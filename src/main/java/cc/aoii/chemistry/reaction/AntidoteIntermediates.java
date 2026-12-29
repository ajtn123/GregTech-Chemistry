// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PlatinumReactions.PLATINUM;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.FLUID_HEATER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static java.util.List.of;

/** GT8 medicinal ingredients, cyanide salts and chelating agent feeds. */
final class AntidoteIntermediates {
    private static final Species CYANIDE = gas("hydrogen_cyanide", "HCN");

    private AntidoteIntermediates() {}

    static void register(ReactionCatalog.Builder catalog) {
        // GT8's pack_paracetamol canner turns sixteen dusts into sixteen pills.
        catalog.add("antidote/paracetamol", RULE, balance(of(ACETIC_ANHYDRIDE, liquid("aminophenol", "C6H7NO")),
                        of(dust("paracetamol", 1, "C8H9NO2"), ACETIC_ACID)),
                run(REACTOR, "paracetamol", 100, 30));
        potassium(catalog);
        nitriles(catalog);
    }

    private static void potassium(ReactionCatalog.Builder catalog) {
        var formate = gas("ammonium_formate", "CH5NO2");
        var formamide = liquid("formamide", "CH3NO");
        catalog.add("antidote/formate", RULE, balance(of(AMMONIA, liquid("formic_acid", "CH2O2")), of(formate)),
                run(REACTOR, "ammonium_formate", 100, 120));
        // The heater has no water outlet. Only one of the two water units in the next step is collected.
        catalog.add("antidote/formamide", RULE, balance(of(formate), of(formamide, WATER)).discard(WATER, 1000),
                run(FLUID_HEATER, "formamide", 16, 30).portion(10));
        catalog.add("antidote/potassium_cyanide", RULE,
                balance(of(POTASSIUM_HYDROXIDE, formamide), of(dust("potassium_cyanide", 3, "KCN"), WATER))
                        .discard(WATER, 1000),
                run(REACTOR, "potassium_cyanide", 100, 60));
        catalog.add("antidote/potassium_carbonate", RULE,
                balance(of(POTASSIUM_HYDROXIDE, CARBON_DIOXIDE), of(dust("potassium_carbonate", 6, "K2CO3"), WATER)),
                run(REACTOR, "potassium_carbonate", 100, 60));
    }

    private static void nitriles(ReactionCatalog.Builder catalog) {
        var dichloroethane = liquid("dichloroethane", "C2H4Cl2");
        var amine = liquid("diethylenetriamine", "C4H13N3");
        var nitrile = liquid("glycolonitrile", "C2H3NO");
        catalog.add("antidote/hydrogen_cyanide", RULE, balance(of(METHANE, AMMONIA, OXYGEN), of(CYANIDE, WATER)),
                run(REACTOR, "hydrogen_cyanide", 100, 480).using(PLATINUM.amount(1)));
        catalog.add("antidote/dichloroethane", RULE, balance(of(ETHYLENE, CHLORINE), of(dichloroethane)),
                run(REACTOR, "dichloroethane", 100, 120).circuit(2).using(IRON_CHLORIDE.amount(100)));
        catalog.add("antidote/diethylenetriamine", RULE,
                balance(of(dichloroethane, AMMONIA), of(amine, HYDROCHLORIC_ACID)),
                run(REACTOR, "diethylenetriamine", 100, 120));
        catalog.add("antidote/glycolonitrile", RULE, balance(of(FORMALDEHYDE, CYANIDE), of(nitrile)),
                run(REACTOR, "glycolonitrile", 100, 120));
        catalog.add("antidote/pentaacetonitrile", RULE, balance(of(amine, nitrile),
                        of(liquid("diethylenetriamine_pentaacetonitrile", "C14H18N8"), WATER)),
                run(REACTOR, "diethylenetriamine_pentaacetonitrile", 100, 480));
    }
}
