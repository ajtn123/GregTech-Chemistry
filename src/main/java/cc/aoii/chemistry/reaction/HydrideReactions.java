// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.ALUMINIUM;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.METHANOL;
import static cc.aoii.chemistry.reaction.OrganicSpecies.organic;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static java.util.List.of;

/** Aluminium hydride enters the alanate line. Its fluoride coproduct feeds the electrolyzer. */
final class HydrideReactions {
    private HydrideReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        var diborane = reagent("diborane", "B2H6");
        var sulfide = organic("dimethyl_sulfide", "C2H6S");
        catalog.add("hydride/aluminium", RULE, balance(of(ALUMINIUM, HYDROGEN), of(salt("aluminium_hydride", 4, "AlH3"))),
                CHEMICAL_REACTIONS.run(REACTOR, "aluminium_hydride_dust", 80, 30));
        catalog.add("hydride/diborane", RULE,
                balance(of(salt("lithium_aluminium_hydride", 6, "LiAlH4"), reagent("boron_fluoride", "BF3")),
                        of(salt("lithium_aluminium_fluoride", 6, "LiAlF4"), diborane)),
                CHEMICAL_REACTIONS.run(REACTOR, "diborane", 80, 30));
        catalog.add("hydride/dimethyl_sulfide", RULE, balance(of(METHANOL, HYDROGEN_SULFIDE), of(sulfide, WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "dimethyl_sulfide", 100, 1920));
        catalog.add("hydride/borane_complex", RULE, balance(of(diborane, sulfide),
                        of(organic("borane_dimethyl_sulfide", "C2H9BS"))),
                CHEMICAL_REACTIONS.run(REACTOR, "borane_dimethyl_sulfide", 165, 125));
    }
}
