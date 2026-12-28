// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.ETHANOL;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Shared ceramic feedstocks, including the alkoxide coproduct used by both flotation lines. */
final class CeramicFeedstocks {
    static final Species TITANIA = salt("titanium_dioxide", 3, "TiO2");
    // One cake is one Ca5 half-cell and the water driven off by the dehydrator.
    static final Species WET_APATITE = salt("undried_hydroxyapatite", 1, "Ca5P3O14H3");
    private static final Species PURE_CARBONATE = salt("high_purity_calcium_carbonate", 5, "CaCO3");

    private CeramicFeedstocks() {}

    static void register(Builder catalog) {
        alkoxides(catalog);
        phosphates(catalog);
        opticalCrystals(catalog);
        sieves(catalog);
        catalog.add("ceramic/titania", RULE, balance(of(TITANIUM_TETRACHLORIDE, WATER), of(TITANIA, HYDROCHLORIC_ACID)),
                CHEMICAL_REACTIONS.run(REACTOR, "titanium_dioxide_dust", 100, 240).circuit(5));
        catalog.add("ceramic/tungsten_trioxide", RULE, balance(of(dust("tungstic_acid", 7, "H2WO4")), of(TUNGSTEN_OXIDE, WATER)),
                DEHYDRATION.run(DEHYDRATOR, "tungsten_trioxide_dust", 150, 120));
    }

    private static void alkoxides(Builder catalog) {
        var sodium = salt("sodium_ethylate", 9, "C2H5ONa");
        var potassium = salt("potassium_ethylate", 9, "C2H5OK");
        var hydride = salt("sodium_hydride", 2, "NaH");
        catalog.add("alkoxide/hydride", RULE, balance(of(SODIUM, HYDROGEN), of(hydride)),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_hydride_dust", 140, 30));
        catalog.add("alkoxide/sodium", RULE, balance(of(SODIUM, ETHANOL), of(sodium, HYDROGEN)),
                MIXING.run(MIXER, "sodium_ethylate_dust", 100, 120));
        catalog.add("alkoxide/borohydride", RULE,
                balance(of(hydride, ETHANOL, reagent("boric_acide", "H3BO3")),
                        of(salt("sodium_borohydride", 6, "NaBH4"), sodium, WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_borohydride_dust", 120, 480).using(SULFURIC_ACID.amount(1000)));

        // Run one carbonation per potash charge. The organic carbon must come from ethanol.
        var alcoholysis = balance(of(dust("potash", 3, "K2O"), ETHANOL), of(potassium, WATER));
        var carbonation = balance(of(QUICKLIME, CARBON_DIOXIDE), of(PURE_CARBONATE));
        catalog.add("alkoxide/potassium", RULE, Equation.combine(alcoholysis, carbonation),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "potassium_ethylate_dust", 100, 120).circuit(2));
        xanthate(catalog, sodium, "sodium", "Na");
        xanthate(catalog, potassium, "potassium", "K");
    }

    private static void xanthate(Builder catalog, Species ethylate, String metal, String atom) {
        var product = salt(metal + "_ethylxanthate", 12, "C3H5OS2" + atom);
        catalog.add("flotation/" + metal, PARAMETERIZED,
                balance(of(ethylate, reagent("carbon_disulfide", "CS2")), of(product)),
                CHEMICAL_REACTIONS.run(REACTOR, product.path() + "_dust", 40, 480));
    }

    private static void phosphates(Builder catalog) {
        var apatite = dust("apatite", 9, "Ca5P3O12Cl");
        catalog.add("ceramic/apatite", RULE,
                balance(of(apatite, PURE_CARBONATE, STEAM), of(WET_APATITE, CALCIUM_CHLORIDE, CARBON_DIOXIDE)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "undried_hydroxyapatite_dust", 200, 480).circuit(5));

        // Cement is metered by volume for casting. Keep its measured binder yield and exhaust.
        var chrome = Species.stream("gregtech_chemistry:phosphoric_acid_chromium_phosphate_cement", LIQUID);
        var magnesium = Species.stream("gregtech_chemistry:phosphoric_acid_magnesium_phosphate_cement", LIQUID);
        catalog.formulate("cement/chromium", new Formulation("Four casting portions of chromium phosphate binder.",
                        amounts(dust("chromium_trioxide", 4, "CrO3").amount(4), PHOSPHORIC_ACID.amount(864)),
                        amounts(chrome.amount(576), WATER.amount(720), OXYGEN.amount(432))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, chrome.path(), 100, 8100));
        catalog.formulate("cement/magnesium", new Formulation("One casting portion of magnesium phosphate binder.",
                        amounts(MAGNESIA.amount(1), PHOSPHORIC_ACID.amount(144)),
                        amounts(magnesium.amount(144), WATER.amount(144))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, magnesium.path(), 100, 8100));
    }

    private static void opticalCrystals(Builder catalog) {
        var ash = Species.stream("gregtech_chemistry:germanium_ash", DUST);
        var chloride = reagent("germanium_tetrachloride_solution", "GeCl4");
        catalog.recover("optics/ash", Recovery.of("One charge of volatile chloride per two dusts of germanium ash.",
                        amounts(ash.amount(2), HYDROCHLORIC_ACID.amount(4000)), amounts(chloride.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, chloride.path(), 200, 120));
        catalog.add("optics/germania", RULE, balance(of(chloride, WATER), of(GERMANIA, HYDROCHLORIC_ACID)),
                DEHYDRATION.run(DEHYDRATOR, "germanium_dioxide_dust", 800, 30));

        var nitrate = reagent("bismuth_nitrate_solution", "BiN3O9H2O");
        catalog.add("optics/bismuth_nitrate", RULE,
                balance(of(dust("bismuth", 1, "Bi"), NITRIC_ACID), of(nitrate, NITROGEN_DIOXIDE, WATER)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, nitrate.path(), 350, 30));
        catalog.add("optics/germanate", RULE, balance(of(GERMANIA, nitrate),
                        of(salt("bismuth_germanate", 33, "Bi12GeO20"), NITROGEN_DIOXIDE, WATER, OXYGEN)),
                ROASTING.heated(REACTION_FURNACE, "bismuth_germanate_dust", 80, 5_000_000, 7600));
        catalog.add("optics/aluminate", RULE,
                balance(of(ALUMINIUM, dust("europium", 1, "Eu"), dust("strontium", 1, "Sr"), OXYGEN),
                        of(salt("strontium_europium_aluminate", 8, "SrEuAl2O4"))),
                ROASTING.heated(REACTION_FURNACE, "strontium_europium_aluminate_dust", 340, 120, 1200));
    }

    private static void sieves(Builder catalog) {
        var pellets = Species.stream("gregtech_chemistry:zeolite_sieving_pellets", DUST);
        var wet = Species.stream("gregtech_chemistry:wet_zeolite_sieving_pellets", DUST);
        var gel = Species.stream("gregtech_chemistry:silica_alumina_gel", DUST);
        catalog.formulate("sieve/firing", new Formulation("Fire a pellet of gel-bound zeolite.",
                        amounts(gel.amount(1), Species.stream("gtceu:zeolite", DUST).amount(1)), amounts(pellets.amount(1))),
                ROASTING.heated(REACTION_FURNACE, "zeolite_sieving_pellets_dust", 400, 120, 4500));
        catalog.recover("sieve/regeneration", Recovery.of("Dry the spent sieve from the tert-butanol reactor.",
                        amounts(wet.amount(1)), amounts(pellets.amount(1))),
                DEHYDRATION.run(DEHYDRATOR, "zeolite_sieving_pellets_dust", 50, 120));
    }
}
