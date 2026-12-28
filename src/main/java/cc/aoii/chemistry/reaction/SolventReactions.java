// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Oxide branches and the alcohol, ester and amine grades used by downstream polymer and plating lines. */
final class SolventReactions {
    private static final Species OXIDE = organic("ethylene_oxide", "C2H4O");
    private static final Species ETHANOLAMINE = organic("ethanolamine", "C2H7NO");
    private static final Species DIAMINE = organic("ethylenediamine", "C2H8N2");
    private static final Species ACRYLIC = organic("acrylic_acid", "C3H4O2");
    private static final OperatingWindow HYDRATION = new OperatingWindow(340, 480, 200, 500, true);

    private SolventReactions() {}

    static void register(Builder catalog) {
        oxides(catalog);
        esters(catalog);
        amines(catalog);
        solvents(catalog);
    }

    private static Route reactor(String path, int ticks, int power) {
        return CHEMICAL_REACTIONS.run(REACTOR, path, ticks, power);
    }

    private static void oxides(Builder catalog) {
        catalog.add("ethylene/oxide", RULE, balance(of(OXYGEN, ETHYLENE), of(OXIDE)),
                reactor("ethylene_oxide", 80, 480).circuit(6).inChamber(new OperatingWindow(440, 570, 200, 500, true)));
        catalog.add("ethylene/glycol", RULE, balance(of(OXIDE, WATER), of(ETHYLENE_GLYCOL)),
                reactor("ethyleneglycol", 300, 480).circuit(1).inChamber(HYDRATION));
        var diglycol = organic("diethyleneglycol", "C4H10O3");
        catalog.add("ethylene/diglycol", RULE, balance(of(ETHYLENE_GLYCOL), of(diglycol, WATER)),
                reactor(diglycol.path(), 300, 480).circuit(2).inChamber(new OperatingWindow(420, 560, 100, 300, false)));
        catalog.add("ethylene/ether", RULE, balance(of(organic("dimethylether", "C2H6O"), OXIDE),
                        of(organic("dimethoxyethane", "C4H10O2"))),
                reactor("dimethoxyethane", 160, 2000));
        catalog.add("ethylene/ethanolamine", RULE, balance(of(AMMONIA, OXIDE), of(ETHANOLAMINE)),
                reactor("ethanolamine", 60, 7680).circuit(2).inChamber(new OperatingWindow(350, 510, 300, 600, true)));
        catalog.supported("ethylene/diamine", balance(of(AMMONIA, ETHANOLAMINE), of(DIAMINE, WATER)),
                Species.stream("gtceu:palladium", CATALYST).amount(1), reactor("ethylenediamine", 180, 120));
        var chloroacetate = organic("chloroacetic_acid", "C2H3ClO2");
        catalog.add("acetate/chlorination", RULE, balance(of(ACETIC_ACID, CHLORINE),
                        of(chloroacetate, HYDROCHLORIC_ACID)), reactor("chloroaceticacid", 200, 480).circuit(6));
        // The pack dispenses this non-decomposable chelator in five doses per formula unit.
        var chelator = compoundDust("edta", 5, "C10H16N2O8");
        catalog.add("ethylene/chelator", RULE, balance(of(DIAMINE, chloroacetate, WATER), of(chelator, DILUTED_HCL)),
                reactor("edta_dust", 400, 480));
    }

    private static void esters(Builder catalog) {
        catalog.add("acrylate/acid", RULE, balance(of(SODIUM_HYDROXIDE, ALLYL_CHLORIDE, OXYGEN),
                        of(SALT, ACRYLIC, WATER)), reactor("acrylic_acid", 200, 120));
        ester(catalog, "acrylate/ethyl", ACRYLIC, ETHANOL, organic("ethyl_acrylate", "C5H8O2"),
                reactor("ethyl_acrylate", 600, 120), reactor("recover_acrylic_acid", 480, 120));
        ester(catalog, "terephthalate/dimethyl", TEREPHTHALIC_ACID, METHANOL,
                organic("dimethylterephthalate", "C10H10O4"),
                reactor("dimethylterephthalate", 210, 480), reactor("recover_terephthalic_acid", 300, 480));
    }

    /** One water per ester group. Neither direction consumes its promoter or changes an active order. */
    private static void ester(Builder catalog, String id, Species acid, Species alcohol, Species product,
                              Route synthesis, Route hydrolysis) {
        var equation = balance(of(acid, alcohol), of(product, WATER));
        int water = equation.outputs().get(WATER);
        catalog.add(id, PARAMETERIZED, equation,
                synthesis.using(SULFURIC_ACID.amount(water)).inChamber(new OperatingWindow(360, 520, 100, 350, false)),
                hydrolysis.reversed().circuit(2).using(SODIUM_HYDROXIDE.amount(1))
                        .inChamber(new OperatingWindow(320, 420, 200, 500, true)));
    }

    private static void amines(Builder catalog) {
        var ethylamine = organic("ethylamine", "C2H7N");
        catalog.add("amine/ethyl", RULE, balance(of(AMMONIA, ETHYLENE), of(ethylamine)),
                reactor("ethylamine", 130, 480).using(compoundDust("sodium_azanide", 4, "NaNH2").amount(1)));
        var trimethyl = organic("trimethylamine", "C3H9N");
        catalog.add("amine/chloromethane", RULE, balance(of(SODA_ASH, AMMONIA, CHLOROMETHANE),
                        of(SALT, SODIUM_BICARBONATE, trimethyl)),
                reactor("trimethylamine", 111, 30));
        catalog.add("amine/trimethyl", RULE, balance(of(AMMONIA, METHANOL), of(trimethyl, WATER)),
                reactor("trimethylamine_from_methanol", 320, 1920).circuit(3));
        var bromide = organic("tetraethylammonium_bromide", "C8H20NBr");
        catalog.add("amine/ethyl_bromide", RULE, balance(of(ETHYLENE, AMMONIA, organic("hydrobromic_acid", "HBr")),
                        of(bromide)), reactor(bromide.path(), 200, 1920));
        var acetyl = organic("acetyl_chloride", "C2H3OCl");
        catalog.add("acetate/chloride", RULE, balance(of(ETHENONE, HYDROCHLORIC_ACID), of(acetyl)),
                reactor(acetyl.path(), 160, 120));
        catalog.add("acetate/amide", RULE, balance(of(acetyl, DIMETHYLAMINE),
                        of(organic("dimethylacetamide", "C4H9NO"), HYDROCHLORIC_ACID)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dimethylacetamide", 1400, 140));
        catalog.add("acetate/sarcosine", HANDWRITTEN, new Equation(
                        amounts(ACETIC_ACID.amount(1000), CHLORINE.amount(2000), METHANOL.amount(1000),
                                AMMONIA.amount(1000), WATER.amount(1000)),
                        amounts(compoundDust("sarcosine", 13, "C3H7NO2").amount(13), DILUTED_HCL.amount(4000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "sarcosine_dust", 200, 7680));
        catalog.add("nitrile/acetonitrile", RULE, balance(of(AMMONIA, CARBON_MONOXIDE, HYDROGEN),
                        of(compoundDust("acetonitrile", 6, "C2H3N"), WATER)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "acetonitrile_dust", 200, 1966080).inCleanroom());
        catalog.supported("nitrile/propene", balance(of(OXYGEN, AMMONIA, PROPENE),
                        of(organic("acrylonitrile", "C3H3N"), WATER)).times(2),
                Species.stream("gtceu:platinum", CATALYST).amount(1), reactor("acrylonitrile", 100, 120));
    }

    private static void solvents(Builder catalog) {
        var isopropyl = organic("isopropyl_alcohol", "C3H8O");
        catalog.add("alcohol/isopropyl", RULE, balance(of(PROPENE, WATER), of(isopropyl)),
                reactor(isopropyl.path(), 400, 480).using(organic("mercury_acetate", "HgC4H6O4").amount(75))
                        .inChamber(HYDRATION));
        catalog.formulate("alcohol/tertiary", new Formulation("Exchange one dry zeolite pellet for one wet pellet.",
                        amounts(Species.stream("gregtech_chemistry:zeolite_sieving_pellets", DUST).amount(1),
                                METHANE.amount(1000), ACETONE.amount(1000)),
                        amounts(Species.stream("gregtech_chemistry:wet_zeolite_sieving_pellets", DUST).amount(1),
                                organic("tert_butanol", "C4H10O").amount(1000))),
                reactor("tert_butanol", 126, 120).using(MAGNESIUM_CHLORIDE.amount(1)));
        var diol = organic("butane_1_4_diol", "C4H10O2");
        var oxide = compoundDust("tellurium_oxide", 3, "TeO2");
        catalog.supported("alcohol/butanediol", balance(of(oxide, BUTANE), of(dust("tellurium", 1, "Te"), diol)),
                Species.stream("gregtech_chemistry:molybdenum_trioxide", CATALYST).amount(1),
                reactor(diol.path(), 20, 1920));
        var lactone = organic("gammabutyrolactone", "C4H6O2");
        catalog.supported("alcohol/lactone", balance(of(diol), of(lactone, HYDROGEN)),
                Species.stream("gtceu:copper", CATALYST).amount(1), reactor(lactone.path(), 80, 1920));
        catalog.add("amine/pyrrolidone", RULE, balance(of(lactone, METHYLAMINE),
                        of(organic("nmethylpyrolidone", "C5H9NO"), WATER)), reactor("nmethylpyrolidone", 120, 7680));
    }
}
