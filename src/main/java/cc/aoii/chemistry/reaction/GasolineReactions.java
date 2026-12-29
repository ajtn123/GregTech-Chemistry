// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.LARGE_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static java.util.List.of;

/** Both large charges use circuit 24. The final fuel has the same grade as the refinery product. */
final class GasolineReactions {
    private GasolineReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        var raw = feed("raw_gasoline", LIQUID);
        var gasoline = feed("gasoline", LIQUID);
        var nitrous = gas("nitrous_oxide", "N2O");
        var ether = liquid("ethyl_tertbutyl_ether", "C6H14O");
        catalog.formulate("gasoline/raw", blend("One large batch supplies two ordinary reactor charges.",
                        raw.amount(20000), NAPHTHA.amount(16000), REFINERY_GAS.amount(2000),
                        METHANOL.amount(1000), ACETONE.amount(1000)),
                run(LARGE_REACTOR, "raw_gasoline", 100, 480).circuit(24));
        catalog.formulate("gasoline/standard", blend("Toluene contributes one bucket to each ten of raw fuel.",
                        gasoline.amount(11000), raw.amount(10000), TOLUENE.amount(1000)),
                run(REACTOR, "gasoline", 10, 480));
        catalog.add("gasoline/nitrous_oxide", RULE, balance(of(NITROGEN, OXYGEN), of(nitrous)),
                run(REACTOR, "nitrous_oxide", 100, 30).circuit(4));
        catalog.add("gasoline/ether", RULE, balance(of(BUTENE, ETHANOL), of(ether)),
                run(REACTOR, "ethyl_tert_butyl_ether", 400, 480));
        catalog.formulate("gasoline/high_octane", blend("GT yields 32 buckets from the five-component charge.",
                        feed("high_octane_gasoline", LIQUID).amount(32000), gasoline.amount(20000), OCTANE.amount(2000),
                        nitrous.amount(2000), TOLUENE.amount(1000), ether.amount(1000)),
                run(LARGE_REACTOR, "high_octane_gasoline", 50, 1920).circuit(24));
    }
}
