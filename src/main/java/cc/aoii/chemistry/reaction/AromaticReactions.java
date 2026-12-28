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

/** Benzene derivatives and the three industrial phenol routes. */
final class AromaticReactions {
    private AromaticReactions() {}

    static void register(Builder catalog) {
        phenol(catalog);
        biphenyl(catalog);
        var quinone = Species.of("gregtech_chemistry:para_benzoquinone", LIQUID, 1000, "C6H4O2");
        catalog.add("aromatics/quinone", RULE, balance(of(PHENOL, OXYGEN), of(quinone, HYDROGEN)).discard(HYDROGEN, 2000),
                CHEMICAL_REACTIONS.run(REACTOR, "para_benzoquinone", 120, 198).circuit(4));
        var hydroquinone = Species.of("gregtech_chemistry:hydroquinone", LIQUID, 1000, "C6H6O2");
        var resorcinol = hydroquinone.grade("gregtech_chemistry:resorcinol", LIQUID, 1000);
        catalog.add("aromatics/isomers", HANDWRITTEN,
                new Equation(amounts(BENZENE.amount(2000), OXYGEN.amount(5000), PROPENE.amount(1000)),
                        amounts(hydroquinone.amount(1000), resorcinol.amount(1000), ACETONE.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "hydroquinone", 200, 1920).circuit(2));
    }

    private static void phenol(Builder catalog) {
        catalog.add("aromatics/dichlorobenzene", RULE,
                balance(of(CHLORINE, BENZENE), of(HYDROCHLORIC_ACID, DICHLOROBENZENE)),
                run(REACTOR, "dichlorobenzene", 120, 30).circuit(2));
        catalog.add("phenol/dichlorobenzene", RULE,
                balance(of(SODIUM_HYDROXIDE, DICHLOROBENZENE), of(SALT, PHENOL, OXYGEN)),
                run(REACTOR, "phenol_from_dichlorobenzene", 120, 30));

        // All three direct batches close with their own solvent and gas charges.
        var chlorinate = balance(of(CHLORINE, BENZENE), of(CHLOROBENZENE, HYDROCHLORIC_ACID));
        var wash = balance(of(CHLOROBENZENE, WATER), of(PHENOL, DILUTED_HCL));
        catalog.add("phenol/water", PARAMETERIZED, Equation.combine(chlorinate, wash)
                        .inputOrder(BENZENE, CHLORINE, WATER).outputOrder(PHENOL, HYDROCHLORIC_ACID, DILUTED_HCL),
                run(LARGE_REACTOR, "phenol_hcl_shortcut", 560, 30).circuit(24));
        var caustic = balance(of(CHLOROBENZENE, SODIUM_HYDROXIDE), of(SALT, PHENOL));
        catalog.add("phenol/alkali", PARAMETERIZED, Equation.combine(chlorinate, caustic).times(2)
                        .inputOrder(SODIUM_HYDROXIDE, BENZENE, CHLORINE).outputOrder(SALT, PHENOL, HYDROCHLORIC_ACID),
                run(LARGE_REACTOR, "phenol_salt_shortcut", 1120, 30).circuit(24));

        var alkylate = balance(of(BENZENE, PROPENE), of(CUMENE));
        var cleavage = balance(of(OXYGEN, CUMENE), of(PHENOL, ACETONE));
        catalog.add("epoxy/cumene", RULE, cleavage, run(REACTOR, "phenol_from_cumene", 160, 30));
        var staged = alkylate.times(8).consumeAid(PHOSPHORIC_ACID.amount(1000));
        catalog.add("phenol/cumene", PARAMETERIZED,
                staged.inputOrder(PHOSPHORIC_ACID, BENZENE, PROPENE),
                run(REACTOR, "cumene_from_benzene", 1920, 30).circuit(1));
        var direct = Equation.combine(alkylate, cleavage).consumeAid(PHOSPHORIC_ACID.amount(125));
        catalog.add("phenol/acetone", PARAMETERIZED,
                direct.inputOrder(PROPENE, BENZENE, OXYGEN, PHOSPHORIC_ACID),
                run(LARGE_REACTOR, "phenol_acetone_shortcut", 480, 30).circuit(24));
    }

    private static void biphenyl(Builder catalog) {
        var pcb = liquid("polychlorinated_biphenyl", "C12H8Cl2");
        catalog.add("biphenyl/toluene", HANDWRITTEN,
                new Equation(amounts(BENZENE.amount(1000), TOLUENE.amount(1000)),
                        amounts(BIPHENYL.amount(2), METHANE.amount(1000))),
                run(REACTOR, "biphenyl_from_toluene", 200, 256));
        catalog.add("biphenyl/oxidation", RULE, balance(of(BENZENE, OXYGEN), of(BIPHENYL, WATER)),
                run(REACTOR, "biphenyl_from_oxygen", 400, 480).circuit(1));
        catalog.add("biphenyl/hydrogenation", RULE, balance(of(BIPHENYL, HYDROGEN), of(BENZENE)),
                run(REACTOR, "benzene_from_biphenyl", 400, 1920).circuit(1));
        catalog.add("biphenyl/chlorination", RULE, balance(of(BIPHENYL, CHLORINE), of(pcb, HYDROCHLORIC_ACID)),
                run(REACTOR, "polychlorinated_biphenyl", 200, 256).circuit(2));
    }
}
