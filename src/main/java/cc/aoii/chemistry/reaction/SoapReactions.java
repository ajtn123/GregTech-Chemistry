// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.GLYCEROL;
import static cc.aoii.chemistry.reaction.OrganicSpecies.feed;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Both oils yield the same soap. Five splits supply four whole stearic acid charges. */
final class SoapReactions {
    private static final Species SOAP = Species.stream("gregtech_chemistry:soap", LIQUID);

    private SoapReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        catalog.formulate("soap/seed_oil", saponify("seed_oil"), CHEMICAL_REACTIONS.run(REACTOR, "soap_2", 160, 2000));
        catalog.formulate("soap/fish_oil", saponify("fish_oil"), CHEMICAL_REACTIONS.run(REACTOR, "soap_1", 160, 2000));
        var residue = Species.stream("gregtech_chemistry:deglycerated_soap", LIQUID);
        catalog.recover("soap/glycerol", Recovery.of("Salting out leaves four fifths of the charge for dehydration.",
                        amounts(SALT.amount(1), SOAP.amount(1000)), amounts(residue.amount(800), GLYCEROL.amount(200))),
                CHEMICAL_REACTIONS.run(REACTOR, "deglycerated_soap", 160, 2000));
    }

    private static Formulation saponify(String oil) {
        return blend("The steam and alkali charge treats 100 mB of oil.", SOAP.amount(1000),
                SODIUM_HYDROXIDE.amount(3), STEAM.amount(2000), feed(oil, LIQUID).amount(100));
    }
}
