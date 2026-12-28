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
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Follow the chlorine and wash water through both entry points to the silicone chain. */
final class Chlorosilanes {
    private Chlorosilanes() {}

    static final Species SILOXANE = dust("polydimethylsiloxane", 3, "C2H6OSi");

    static void register(Builder catalog) {
        var methane = balance(of(CHLORINE, METHANE), of(HYDROCHLORIC_ACID, CHLOROMETHANE));
        var alcohol = balance(of(HYDROCHLORIC_ACID, METHANOL), of(WATER, CHLOROMETHANE));
        catalog.add("chloromethane/methane", RULE, methane,
                run(REACTOR, "chloromethane_from_methane", 80, 30).circuit(3));
        catalog.add("chloromethane/methanol", RULE, alcohol,
                run(REACTOR, "chloromethane_from_methanol", 160, 30).circuit(1));
        var dichloromethane = Species.of("gregtech_chemistry:dichloromethane", LIQUID, 1000, "CH2Cl2");
        catalog.add("chloromethane/dichloro", RULE,
                balance(of(CHLOROMETHANE, CHLORINE), of(dichloromethane, HYDROCHLORIC_ACID)),
                CHEMICAL_REACTIONS.run(REACTOR, "dichloromethane", 80, 30));

        var silane = balance(of(SILICON, CHLOROMETHANE), of(DIMETHYLDICHLOROSILANE));
        catalog.add("silicone/chlorosilane", RULE, silane,
                run(REACTOR, "dimethylchlorosilane_from_chloromethane", 240, 96).circuit(1));
        var wash = balance(of(DIMETHYLDICHLOROSILANE, WATER), of(SILOXANE, DILUTED_HCL));
        catalog.add("silicone/hydrolysis", RULE, wash,
                run(REACTOR, "polydimethylsiloxane_from_dimethyldichlorosilane", 240, 96));
        var makeAndWash = Equation.combine(silane, wash);
        catalog.add("silicone/methanol", PARAMETERIZED, Equation.combine(alcohol.times(2), makeAndWash)
                        .inputOrder(SILICON, HYDROCHLORIC_ACID, METHANOL, WATER),
                run(REACTOR, "polydimethylsiloxane_from_silicon", 480, 96).circuit(2));
        catalog.add("silicone/methane", PARAMETERIZED, Equation.combine(methane.times(2), makeAndWash)
                        .inputOrder(SILICON, WATER, CHLORINE, METHANE)
                        .outputOrder(SILOXANE, HYDROCHLORIC_ACID, DILUTED_HCL),
                run(REACTOR, "polydimethylsiloxane_from_elements", 480, 96).circuit(2));
        ResinReactions.vulcanize(catalog, SILOXANE, "silicone_rubber", 30);

        var trimethyl = Species.of("gregtech_chemistry:trimethylchlorosilane", LIQUID, 1000, "C3H9SiCl");
        catalog.add("silicone/trimethyl", RULE,
                balance(of(METHANE, DIMETHYLDICHLOROSILANE), of(trimethyl, HYDROCHLORIC_ACID)),
                CHEMICAL_REACTIONS.run(REACTOR, "trimethylchlorosilane", 110, 1920));
        var ethyleneOxide = Species.of("gregtech_chemistry:ethylene_oxide", LIQUID, 1000, "C2H4O");
        var oil = Species.stream("gregtech_chemistry:siliconoil", LIQUID);
        catalog.formulate("silicone/oil", new Formulation("The silicone fluid grade has a fixed volume after washing.",
                        amounts(ethyleneOxide.amount(1000), DIMETHYLDICHLOROSILANE.amount(4000), DISTILLED_WATER.amount(5000)),
                        amounts(oil.amount(5000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "siliconoil", 1000, 480));
    }
}
