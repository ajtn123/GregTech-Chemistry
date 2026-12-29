// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.HYDROCHLORIC_ACID;
import static cc.aoii.chemistry.reaction.InorganicSpecies.TITANIUM_TETRACHLORIDE;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.LARGE_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.HANDWRITTEN;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.Species.Form.CATALYST;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Diene feeds for the titanium and platinum compounds. */
final class DieneReactions {
    private DieneReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        var propadiene = organic("propadiene", "C3H4");
        // Atom balance alone does not select the one-to-one hydrogen transfer.
        catalog.add("diene/propadiene", HANDWRITTEN, new Equation(
                        amounts(BUTENE.amount(1000), PROPENE.amount(1000)),
                        amounts(BUTANE.amount(1000), propadiene.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "propadiene", 240, 480));
        catalog.supported("diene/cyclooctadiene", balance(of(BUTADIENE), of(organic("cyclooctadiene", "C8H12"))),
                Species.stream("gtceu:nickel", CATALYST).amount(1),
                CHEMICAL_REACTIONS.run(REACTOR, "cyclooctadiene", 200, 30720));

        // The registered material has two chlorine atoms despite its legacy name.
        var promoter = compoundDust("cyclopentadienyl_titanium_trichloride", 23, "C10H10Cl2Ti");
        catalog.add("diene/titanium", RULE,
                balance(of(TITANIUM_TETRACHLORIDE, propadiene, organic("acetylene", "C2H2")),
                        of(promoter, HYDROCHLORIC_ACID)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "cyclopentadienyl_titanium_trichloride_dust", 780, 7680));
    }
}
