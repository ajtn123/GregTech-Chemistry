// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.ArrayList;
import java.util.List;

import static cc.aoii.chemistry.reaction.IndustrialSalts.ALUMINIUM;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Both crushed grades feed the same slurry. Trace products depend on the mineral. */
final class GemSlurries {
    private GemSlurries() {}

    static void register(ReactionCatalog.Builder catalog) {
        for (var mineral : List.of("ruby", "sapphire", "green_sapphire")) {
            var path = mineral + "_slurry";
            var slurry = Species.stream("gtceu:" + path, LIQUID);
            for (var form : List.of(CRUSHED_ORE, PURIFIED_ORE)) {
                var ore = Species.stream("gtceu:" + mineral, form);
                var grade = form == CRUSHED_ORE ? "crushed" : "washed";
                catalog.recover("slurry/" + mineral + "/" + grade,
                        Recovery.of("Both crushed grades yield one charge of the same mineral slurry.",
                                amounts(ore.amount(2), AQUA_REGIA.amount(3000)), amounts(slurry.amount(3000))),
                        run(MIXER, path + "_from_" + grade + "_" + mineral, 280, 1920));
            }
            var trace = new ArrayList<Recovery.Roll>();
            if (mineral.equals("green_sapphire")) trace.add(roll(dust("beryllium", 1, "Be"), 1, 200));
            trace.add(roll(TITANIUM, 1, 200));
            trace.add(roll(dust("iron", 1, "Fe"), 1, 200));
            trace.add(roll(dust("vanadium", 1, "V"), 1, 200));
            var products = mineral.equals("ruby")
                    ? amounts(ALUMINIUM.amount(2), dust("chromium", 1, "Cr").amount(1), DILUTED_HCL.amount(2000))
                    : amounts(ALUMINIUM.amount(2), DILUTED_HCL.amount(2000));
            catalog.recover("slurry/" + mineral + "/separate",
                    Recovery.of("Recover aluminium and dilute acid with independent trace metal yields.",
                            amounts(slurry.amount(3000)), products, trace.toArray(Recovery.Roll[]::new)),
                    run(CENTRIFUGE, path + "_centrifuging", 320, 480));
        }
    }
}
