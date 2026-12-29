// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.LARGE_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.HANDWRITTEN;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.Species.Form.CATALYST;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Condensations that return water, acid or salt alongside the organic product. */
final class OrganicCondensations {
    private OrganicCondensations() {}

    static void register(ReactionCatalog.Builder catalog) {
        var sulfonate = organic("sodium_toluenesulfonate", "C7H7SO3Na");
        catalog.add("condensation/dicarbonate", RULE,
                balance(of(organic("tert_butanol", "C4H10O"), CARBON_DIOXIDE),
                        of(compoundDust("ditertbutyl_dicarbonate", 33, "C10H18O5"), WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "ditertbutyl_dicarbonate_dust", 260, 480).using(sulfonate.amount(1000)));
        catalog.supported("condensation/pyrrole",
                balance(of(organic("succinaldehyde", "C4H6O2"), organic("difluoroaniline", "C6H5F2N")),
                        of(organic("n_difluorophenylpyrrole", "C10H7F2N"), WATER)),
                Species.stream("gtceu:phosphorus_pentoxide", CATALYST).amount(1),
                CHEMICAL_REACTIONS.run(REACTOR, "n_difluorophenylpyrrole", 180, 480));
        catalog.supported("condensation/benzophenone",
                balance(of(organic("fluorotoluene", "C7H7F"), CHLORINE, WATER, organic("fluoro_benzene", "C6H5F")),
                        of(compoundDust("difluorobenzophenone", 24, "C13H8F2O"), HYDROCHLORIC_ACID)),
                Species.stream("gregtech_chemistry:znfealcl", CATALYST).amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "difluorobenzophenone_dust", 100, 1920));
        catalog.add("condensation/thiourea", RULE,
                balance(of(HYDROCHLORIC_ACID, organic("ethylamine", "C2H7N"), organic("sodium_thiocyanate", "NaSCN")),
                        of(SALT, organic("diethylthiourea", "C5H12N2S"), AMMONIA)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "diethylthiourea", 210, 30720));
        catalog.add("condensation/biphenyl", RULE, balance(of(organic("benzoic_acid", "C7H6O2"), OXYGEN),
                        of(compoundDust("dicarboxy_biphenyl", 1, "C14H10O4"), WATER)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dicarboxy_biphenyl_dust", 200, 30000));

        // The source fixes both the peroxide fraction and the phenol to ethenone ratio.
        catalog.add("condensation/diacetic_acid", HANDWRITTEN, new Equation(
                        amounts(WATER.amount(1000), HYDROGEN_PEROXIDE.amount(1000), PHENOL.amount(1000),
                                ETHENONE.amount(2000), CHLORINE.amount(4000)),
                        amounts(organic("phenylenedioxydiacetic_acid", "C10H10O6").amount(1000),
                                HYDROCHLORIC_ACID.amount(4000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "phenylenedioxydiacetic_acid", 320, 122880));
    }
}
