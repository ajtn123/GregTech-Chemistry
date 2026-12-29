// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static java.util.List.of;

/** Methylation of two aromatic feeds and oxidation of durene for the PAA polymerizer. */
final class AromaticFeedstocks {
    private AromaticFeedstocks() {}

    static void register(ReactionCatalog.Builder catalog) {
        var durene = compoundDust("durene", 24, "C10H14");
        var dianhydride = compoundDust("pyromellitic_dianhydride", 18, "C10H2O6");
        catalog.add("aromatics/durene", RULE, balance(of(CHLOROMETHANE, DIMETHYLBENZENE), of(durene, HYDROCHLORIC_ACID)),
                CHEMICAL_REACTIONS.run(REACTOR, "durene_dust", 150, 120));
        catalog.add("aromatics/dianhydride", RULE, balance(of(durene, OXYGEN), of(dianhydride, WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "pyromellitic_dianhydride_dust", 150, 120));
        catalog.add("aromatics/dimethylnaphthalene", RULE,
                balance(of(METHANOL, NAPHTHALENE), of(organic("dimethylnaphthalene", "C12H12"), WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "dimethylnaphthalene", 200, 120));
    }
}
