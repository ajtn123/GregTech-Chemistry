// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PolymerReactions.AIR;
import static cc.aoii.chemistry.reaction.PolymerReactions.PVAC;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.POLYMERIZATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Shared charges for the conventional reactor, its larger counterpart and the polymerization line. */
final class ResinReactions {
    private ResinReactions() {}

    private static final Equation GLYCEROL_CYCLIZATION =
            balance(of(GLYCEROL, HYDROCHLORIC_ACID), of(WATER, EPICHLOROHYDRIN));

    static void register(Builder catalog) {
        for (String oil : of("seed_oil", "fish_oil")) {
            glycerol(catalog, oil, METHANOL);
            glycerol(catalog, oil, ETHANOL);
        }
        epoxy(catalog);
        rubber(catalog);
        sulfide(catalog, AIR, 16000, 1000, run(REACTOR, "polyphenylene_sulfide_from_air", 240, 360));
        String oxygen = "polyphenylene_sulfide_from_oxygen";
        sulfide(catalog, OXYGEN, 8000, 1500, run(REACTOR, oxygen, 240, 360),
                POLYMERIZATION.run(POLYMERIZER, oxygen, 240, 360));
        catalog.formulate("resin/butyral", new Formulation("GT measures the plasticized sheet resin in ingot volumes.",
                        amounts(liquid("butyraldehyde", "C4H8O").amount(250), PVAC.amount(144)),
                        amounts(feed("polyvinyl_butyral", LIQUID).amount(144))),
                run(REACTOR, "polyvinyl_butyral", 400, 480),
                POLYMERIZATION.run(POLYMERIZER, "polyvinyl_butyral", 400, 480));
    }

    private static void glycerol(Builder catalog, String oil, Species alcohol) {
        String feedstock = oil + "_" + alcohol.id().split(":")[1];
        for (int scale : of(1, 9)) {
            var alkali = scale == 1 ? SODIUM_HYDROXIDE.grade(SODIUM_HYDROXIDE.id(), TINY_DUST, 27) : SODIUM_HYDROXIDE;
            String suffix = scale == 1 ? "" : "_9";
            var batch = new Formulation("Fish and seed oils give a fixed biodiesel cut per tiny dust of alkali.",
                    amounts(alkali.amount(1), feed(oil, LIQUID).amount(6000 * scale), alcohol.amount(1000 * scale)),
                    amounts(GLYCEROL.amount(1000 * scale), feed("bio_diesel", LIQUID).amount(6000 * scale)));
            catalog.formulate("glycerol/" + feedstock + suffix, batch,
                    run(scale == 1 ? REACTOR : LARGE_REACTOR, "glycerol_from_" + feedstock + suffix, 600 * scale, 30));
        }
    }

    private static void epoxy(Builder catalog) {
        var allyl = balance(of(PROPENE, CHLORINE), of(HYDROCHLORIC_ACID, ALLYL_CHLORIDE));
        catalog.add("epoxy/allyl_chloride", RULE, allyl, run(REACTOR, "allyl_chloride", 160, 30).circuit(1));
        catalog.add("epoxy/glycerol", RULE, GLYCEROL_CYCLIZATION,
                run(REACTOR, "epichlorohydrin_from_glycerol", 480, 30));
        var neutralize = balance(of(HYDROCHLORIC_ACID, SODIUM_HYDROXIDE), of(SALT_WATER));
        catalog.add("epoxy/glycerol_recovery", PARAMETERIZED,
                Equation.combine(GLYCEROL_CYCLIZATION.reverse(), neutralize)
                        .inputOrder(SODIUM_HYDROXIDE, EPICHLOROHYDRIN, WATER),
                ReactionCatalog.Group.CHEMICAL_REACTIONS.run(LARGE_REACTOR, "glycerol_a", 150, 7680).circuit(1)
                        .using(SODA_ASH.amount(1), CARBON_DIOXIDE.amount(10000)));
        var cyclize = balance(of(SODIUM_HYDROXIDE, ALLYL_CHLORIDE, HYPOCHLOROUS_ACID), of(SALT_WATER, EPICHLOROHYDRIN));
        catalog.add("epoxy/cyclization", RULE, cyclize, run(REACTOR, "epichlorohydrin_from_allyl_chloride", 480, 30));

        var direct = Equation.combine(allyl, cyclize).outputOrder(EPICHLOROHYDRIN, HYDROCHLORIC_ACID, SALT_WATER);
        var oxidant = balance(of(CHLORINE, WATER), of(HYPOCHLOROUS_ACID, HYDROCHLORIC_ACID));
        var fromWater = Equation.combine(direct, oxidant).inputOrder(SODIUM_HYDROXIDE, CHLORINE, PROPENE, WATER);
        catalog.add("epoxy/water_shortcut", RULE, fromWater,
                run(LARGE_REACTOR, "epichlorohydrin_shortcut_water", 640, 30).circuit(23));
        catalog.add("epoxy/hypochlorous_shortcut", RULE,
                direct.inputOrder(SODIUM_HYDROXIDE, CHLORINE, PROPENE, HYPOCHLOROUS_ACID),
                run(LARGE_REACTOR, "epichlorohydrin_shortcut_hypochlorous", 640, 30).circuit(24));

        var bisphenol = balance(of(HYDROCHLORIC_ACID, ACETONE, PHENOL), of(BISPHENOL_A, DILUTED_HCL));
        catalog.add("epoxy/bisphenol", RULE, bisphenol, run(REACTOR, "bisphenol_a", 160, 30).circuit(1));
        var epoxy = feed("epoxy", LIQUID);
        var resin = new Formulation("The usable epoxy volume is measured after washing out the brine.",
                amounts(SODIUM_HYDROXIDE.amount(3), EPICHLOROHYDRIN.amount(1000), BISPHENOL_A.amount(1000)),
                amounts(epoxy.amount(1000), SALT_WATER.amount(1000)));
        String path = "epoxy_from_bisphenol_a";
        catalog.formulate("epoxy/resin", resin, run(REACTOR, path, 200, 30), POLYMERIZATION.run(POLYMERIZER, path, 200, 30));
        var shortcut = new Formulation("The direct epoxy route also recovers the acid wash from bisphenol synthesis.",
                amounts(SODIUM_HYDROXIDE.amount(3), EPICHLOROHYDRIN.amount(1000), PHENOL.amount(2000),
                        ACETONE.amount(1000), HYDROCHLORIC_ACID.amount(1000)),
                amounts(epoxy.amount(1000), SALT_WATER.amount(1000), DILUTED_HCL.amount(bisphenol.outputs().get(DILUTED_HCL))));
        catalog.formulate("epoxy/direct", shortcut, run(LARGE_REACTOR, "epoxy_shortcut", 480, 30).circuit(24));
    }

    private static void rubber(Builder catalog) {
        catalog.add("rubber/propene", RULE, balance(of(PROPENE), of(METHANE, ISOPRENE)),
                run(REACTOR, "isoprene_from_methane", 120, 30).circuit(3));
        catalog.add("rubber/ethylene", HANDWRITTEN,
                new Equation(amounts(ETHYLENE.amount(1000), PROPENE.amount(1000)),
                        amounts(HYDROGEN.amount(2000), ISOPRENE.amount(1000))),
                run(REACTOR, "isoprene_from_ethylene", 120, 30));

        var raw = feed("raw_rubber", DUST);
        var sbr = feed("raw_styrene_butadiene_rubber", DUST);
        for (var gas : of(AIR, OXYGEN)) {
            String suffix = gas == AIR ? "air" : "oxygen";
            catalog.formulate("rubber/" + suffix,
                    new Formulation("Oxygen improves recovery of usable raw rubber from isoprene.",
                            amounts(ISOPRENE.amount(144), gas.amount(2000)), amounts(raw.amount(gas == AIR ? 1 : 3))),
                    run(REACTOR, "raw_rubber_from_" + suffix, 160, 30).circuit(1));
            String path = "raw_sbr_from_" + suffix;
            var ordinary = run(REACTOR, path, 480, 240);
            var routes = gas == AIR ? new Route[] { ordinary } :
                    new Route[] { ordinary, POLYMERIZATION.run(POLYMERIZER, path, 480, 240).circuit(3) };
            catalog.formulate("rubber/styrene_" + suffix,
                    new Formulation("A 3:1 butadiene to styrene charge yields a gas-dependent mass of raw rubber.",
                            amounts(BUTADIENE.amount(3000), STYRENE.amount(1000), gas.amount(15000)),
                            amounts(sbr.amount(gas == AIR ? 27 : 41))), routes);
        }
        catalog.formulate("rubber/specialist",
                new Formulation("The specialist reactor improves the oxygen cure.",
                        amounts(OXYGEN.amount(4000), ISOPRENE.amount(288)), amounts(raw.amount(9))),
                POLYMERIZATION.run(POLYMERIZER, "raw_rubber_from_oxygen", 320, 30).circuit(1));
        catalog.formulate("rubber/bulk",
                new Formulation("Titanium tetrachloride is consumed in the bulk rubber charge.",
                        amounts(OXYGEN.amount(7500), ISOPRENE.amount(1080), TITANIUM_TETRACHLORIDE.amount(50)),
                        amounts(raw.amount(45))),
                POLYMERIZATION.run(POLYMERIZER, "raw_rubber_from_tetrachloride_oxygen", 480, 30).circuit(2));
        vulcanize(catalog, raw, "rubber", 16);
        vulcanize(catalog, sbr, "styrene_butadiene_rubber", 30);
    }

    static void vulcanize(Builder catalog, Species raw, String product, int power) {
        catalog.formulate("vulcanization/" + product,
                new Formulation("One sulfur dust cures nine dusts of the raw polymer.",
                        amounts(raw.amount(9), SULFUR.amount(1)), amounts(feed(product, LIQUID).amount(1296))),
                run(REACTOR, product, 600, power));
    }

    private static void sulfide(Builder catalog, Species gas, int volume, int yield, Route... routes) {
        var batch = new Formulation("Both atmospheres release the same salt while changing resin recovery.",
                amounts(SODIUM_SULFIDE.amount(3), DICHLOROBENZENE.amount(1000), gas.amount(volume)),
                amounts(SALT.amount(4), feed("polyphenylene_sulfide", LIQUID).amount(yield)));
        catalog.formulate("resin/sulfide_" + (gas == AIR ? "air" : "oxygen"), batch, routes);
    }
}
