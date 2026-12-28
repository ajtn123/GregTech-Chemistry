// SPDX-License-Identifier: LGPL-3.0-only
// Route costs and GT quantities adapted from GregTech CEu (GregTech-Modern f013911b).
// Industrial routes adapted from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.BLAST_FURNACE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MINERAL_SEPARATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.HANDWRITTEN;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Separate ore grades, finished metals and hot furnace products throughout the material balance. */
final class MetallurgyReactions {
    private MetallurgyReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        // One FeTiO3 yields one TiO2 (three dusts). Only one oxygen atom remains for the off-gas.
        catalog.add("titanium/ilmenite", RULE,
                balance(of(ILMENITE, CARBON), of(WROUGHT_IRON, RUTILE, CARBON_MONOXIDE)),
                heated(BLAST_FURNACE, "rutile_from_ilmenite", 1600, 480, 1700));
        catalog.add("titanium/chlorination", RULE,
                balance(of(CARBON, RUTILE, CHLORINE), of(CARBON_MONOXIDE, TITANIUM_TETRACHLORIDE)),
                run(REACTOR, "titanium_tetrachloride", 400, 480));
        catalog.add("titanium/kroll", RULE,
                balance(of(MAGNESIUM, TITANIUM_TETRACHLORIDE), of(HOT_TITANIUM, MAGNESIUM_CHLORIDE)),
                blast("titanium_from_tetrachloride", 800, 480, HOT_TITANIUM, 200));

        var slurry = Species.stream("gregtech_chemistry:red_slurry", Species.Form.LIQUID);
        catalog.add("titanium/red_slurry", HANDWRITTEN, Equation.declared(
                        "Red slurry contains an unspecified titanium dioxide fraction.",
                        amounts(SULFURIC_ACID.amount(1000), slurry.amount(2000)),
                        amounts(TITANYL_SULFATE.amount(1000), WATER.amount(2000))),
                MINERAL_SEPARATION.run(REACTOR, "titanyl_sulfate_output", 160, 120));
        // The existing two outlets recover tetrachloride and sulfuric acid. Water leaves with the waste.
        catalog.add("titanium/sulfate_exchange", RULE,
                balance(of(HYDROCHLORIC_ACID, TITANYL_SULFATE), of(TITANIUM_TETRACHLORIDE, SULFURIC_ACID, WATER))
                        .discard(WATER, 1000),
                MINERAL_SEPARATION.run(REACTOR, "titanyl_sulfate", 160, 960));
        catalog.add("titanium/acid", RULE,
                balance(of(TITANIUM, HYDROCHLORIC_ACID), of(HYDROGEN, TITANIUM_TETRACHLORIDE)),
                CHEMICAL_REACTIONS.run(REACTOR, "titanium_tetrachloride_1", 400, 480));
        catalog.add("titanium/fluorination", RULE,
                balance(of(TITANIUM_TETRACHLORIDE, FLUORINE), of(CHLORINE, TITANIUM_TETRAFLUORIDE)),
                CHEMICAL_REACTIONS.run(REACTOR, "titanium_tetrafluoride", 800, 1920));
    }
}
