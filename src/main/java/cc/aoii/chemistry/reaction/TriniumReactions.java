// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTION_FURNACE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.ROASTING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** The pack supplies the mineral. Both installations can process the named intermediates. */
final class TriniumReactions {
    private static final Species OXALATE = salt("actinium_oxalate", 13, "AcC4O8");
    // Inventory of the entire four-bucket charge, including the soluble process salts.
    private static final Species NITRATED = Species.of("gregtech_chemistry:nitrated_triniite_compound_solution",
            LIQUID, 4000, "Ke6Ac6H8N8O28NaClS8");
    static final Species HYDROXIDES = salt("actinium_trinium_hydroxides", 29, "Ke3Ac2O12H12");
    static final Species RESIDUAL = Species.stream("gregtech_chemistry:residual_triniite_solution", LIQUID);

    private TriniumReactions() {}

    static Species compound(String id) {
        return Species.of(id, DUST, 14, "Ke3Ac3Se4At4");
    }

    static void pack(ReactionCatalog.Builder catalog, PackReagent.Keys keys) {
        var ore = compound(keys.id(PackReagent.TRINIUM_COMPOUND));
        catalog.add("roast/trinium_compound", RULE,
                balance(of(salt("crystalline_nitric_acid", 5, "HNO3"), ore,
                                salt("sodium_perchlorate", 6, "NaClO4"), SULFUR_DIOXIDE),
                        of(dust("astatine", 1, "At"), salt("selenium_oxide", 3, "SeO2"), NITRATED)),
                ROASTING.heated(REACTION_FURNACE, "trinium_compound_dust", 265, 122880, 9400));
    }

    static void register(ReactionCatalog.Builder catalog) {
        catalog.recover("precipitation/trinium", Recovery.of("The residual liquor carries actinium and trace salts.",
                        amounts(SODIUM_HYDROXIDE.amount(36), NITRATED.amount(2000)),
                        amounts(HYDROXIDES.amount(29), SODIUM_SULFIDE.amount(12), RESIDUAL.amount(2000))),
                CHEMICAL_REACTIONS.run(REACTOR, NITRATED.path(), 190, 480));
        catalog.add("precipitation/actinium_oxalate", RULE,
                balance(of(dust("actinium", 1, "Ac"), reagent("oxalic_acid", "H2C2O4")), of(OXALATE, HYDROGEN)),
                CHEMICAL_REACTIONS.run(REACTOR, "actinium_oxalate_dust", 200, 1920));
        // The chloride dose fixes the otherwise independent salt and carbon dioxide yields.
        catalog.add("roast/actinium_hydride", HANDWRITTEN,
                new Equation(amounts(OXALATE.amount(13), salt("sodium_hydride", 2, "NaH").amount(6),
                                SODIUM.amount(1), reagent("carbon_tetrachloride", "CCl4").amount(1000), OXYGEN.amount(2000)),
                        amounts(salt("actinium_hydride", 4, "AcH3").amount(4), SALT.amount(8), CARBON_DIOXIDE.amount(5000))),
                ROASTING.heated(REACTION_FURNACE, "actinium_hydride_dust", 400, 122880, 10700));
    }
}
