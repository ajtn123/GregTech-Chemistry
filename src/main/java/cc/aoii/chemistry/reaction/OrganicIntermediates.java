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

/** Assayed ring intermediates, solvents and aldehydes. Closed balances precede any spent support. */
final class OrganicIntermediates {
    private static final Species SUCCINIC = compoundDust("succinic_acid", 14, "C4H6O4");
    private static final Species ANHYDRIDE = compoundDust("succinic_anhydride", 11, "C4H4O3");
    private static final Species LAH = compoundDust("lithium_aluminium_hydride", 6, "LiAlH4");

    private OrganicIntermediates() {}

    static void register(Builder catalog) {
        terpenes(catalog);
        aromatics(catalog);
        succinates(catalog);
        imides(catalog);
        aldehydes(catalog);
    }

    private static Route reactor(String path, int ticks, int power) {
        return CHEMICAL_REACTIONS.run(REACTOR, path, ticks, power);
    }

    private static Route large(String path, int ticks, int power) {
        return CHEMICAL_REACTIONS.run(LARGE_REACTOR, path, ticks, power);
    }

    private static void terpenes(Builder catalog) {
        var pinene = compoundDust("beta_pinene", 26, "C10H16");
        var citral = organic("citral", "C10H16O");
        catalog.add("terpene/pinene", RULE, balance(of(organic("turpentine", "C10H16")), of(pinene)),
                reactor("beta_pinene", 110, 480).using(SULFURIC_ACID.amount(1000)));
        // The two carbon sources have identical elemental ratios. Fix their shares explicitly.
        catalog.add("terpene/citral", HANDWRITTEN, new Equation(
                        amounts(pinene.amount(26), OXYGEN.amount(2000), ISOPRENE.amount(2000)),
                        amounts(citral.amount(2000))), reactor("citral", 100, 480));
        catalog.add("terpene/ionone", RULE, balance(of(ACETONE, citral), of(organic("beta_ionone", "C13H20O"), WATER)),
                reactor("betaionone", 250, 120));
    }

    private static void aromatics(Builder catalog) {
        var aldehyde = organic("benzaldehyde", "C7H6O");
        var benzoic = organic("benzoic_acid", "C7H6O2");
        catalog.add("benzoate/aldehyde", RULE, balance(of(TOLUENE, OXYGEN), of(aldehyde, WATER)),
                reactor(aldehyde.path(), 600, 480));
        var oxidation = balance(of(aldehyde, OXYGEN), of(benzoic)).times(4);
        catalog.add("benzoate/acid", RULE, oxidation.consumeAid(Species.of("gtceu:silver", CATALYST, 1, "Ag").amount(1)),
                large("benzoic_acid", 1400, 140));
        var dehydrate = balance(of(benzoic), of(organic("benzoic_anhydride", "C14H10O3"), WATER));
        catalog.supported("benzoate/anhydride", dehydrate.times(2),
                Species.stream("gtceu:phosphorus_pentoxide", CATALYST).amount(1), large("benzoic_anhydride", 1400, 140));
        catalog.supported("aromatics/aniline", balance(of(gas("nitrobenzene", "C6H5NO2"), HYDROGEN), of(ANILINE, WATER)),
                Species.stream("gtceu:zinc", CATALYST).amount(1), reactor("aniline", 160, 1920));
        var ether = organic("oxydianiline", "C12H12N2O");
        catalog.supported("aromatics/oxydianiline", balance(of(ANILINE, PHENOL), of(ether, METHANE, CARBON)),
                Species.stream("gtceu:tin", CATALYST).amount(1), reactor(ether.path(), 150, 120));
        var sulfonate = organic("sodium_toluenesulfonate", "C7H7SO3Na");
        catalog.add("aromatics/sulfonate", RULE, balance(of(SALT, SULFURIC_ACID, TOLUENE), of(sulfonate, DILUTED_HCL)),
                reactor(sulfonate.path(), 220, 950));
    }

    private static void succinates(Builder catalog) {
        var maleic = organic("maleic_anhydride", "C4H2O3");
        catalog.supported("succinate/maleic", balance(of(OXYGEN, BUTANE), of(WATER, maleic)),
                Species.stream("gtceu:bismuth", CATALYST).amount(1), reactor(maleic.path(), 280, 480));
        var support = Species.stream("gregtech_chemistry:rhodium_triphenylphosphine_chloride", CATALYST);
        catalog.supported("succinate/acid", balance(of(WATER, HYDROGEN, maleic), of(SUCCINIC)), support.amount(1),
                reactor("succinic_acid_dust", 200, 1920));
        catalog.add("succinate/anhydride", RULE, balance(of(SUCCINIC, ACETIC_ANHYDRIDE), of(ANHYDRIDE, ACETIC_ACID)),
                reactor("succinic_anhydride_dust", 20, 7680));
        var sodium = compoundDust("sodium_aluminium_hydride", 6, "NaAlH4");
        catalog.add("hydride/lithium_aluminium", RULE, balance(of(sodium, dust("lithium_chloride", 2, "LiCl"), WATER),
                        of(LAH, SALT_WATER)), reactor("lithium_aluminium_hydride_dust", 320, 480));
        var succinaldehyde = organic("succinaldehyde", "C4H6O2");
        catalog.add("succinate/aldehyde", RULE, balance(of(SUCCINIC, LAH),
                        of(dust("lithium", 1, "Li"), dust("aluminium", 1, "Al"), succinaldehyde, WATER)),
                large("succinaldehyde", 600, 1920));
    }

    private static void imides(Builder catalog) {
        var imide = compoundDust("succinimide", 12, "C4H5NO2");
        catalog.add("succinate/imide", RULE, balance(of(SUCCINIC, AMMONIA), of(imide, WATER)),
                reactor("succinimide_dust", 100, 120));
        catalog.add("succinate/bromination", RULE, balance(of(imide, liquid("bromine", "Br")),
                        of(compoundDust("bromo_succinimide", 12, "C4H4BrNO2"), organic("hydrobromic_acid", "HBr"))),
                reactor("bromo_succinimide_dust", 100, 120));
        // One charge fits a single reactor. The cleanroom retains both solvent tanks.
        var hydroxy = compoundDust("n_hydroxysuccinimide", 13, "C4H5NO3");
        var chloride = organic("hydroxylamine_hydrochloride", "H4NOCl");
        catalog.add("succinate/hydroxy", RULE, balance(of(SODIUM, ANHYDRIDE, chloride), of(hydroxy, SALT, WATER, HYDROGEN)),
                reactor("n_hydroxysuccinimide_dust", 220, 1920).inCleanroom()
                        .using(METHANOL.amount(6000), TOLUENE.amount(1000)));
        var acetate = compoundDust("succinimidyl_acetate", 18, "C6H7NO4");
        catalog.add("succinate/acetate", RULE, balance(of(hydroxy, ACETIC_ANHYDRIDE), of(acetate, ACETIC_ACID)),
                reactor("succinimidyl_acetate_dust", 80, 7680));
    }

    private static void aldehydes(Builder catalog) {
        // Multiple carbon sources or possible oxidants need a specified feed split.
        var pyridine = new Equation(amounts(FORMALDEHYDE.amount(1000), ACETALDEHYDE.amount(2000), AMMONIA.amount(1000)),
                amounts(organic("pyridine", "C5H5N").amount(1000), HYDROGEN.amount(2000), WATER.amount(3000)));
        catalog.add("aldehyde/pyridine", HANDWRITTEN, pyridine.discard(WATER, 3000),
                reactor("pyridine", 240, 1920).inCleanroom());
        var pentaerythritol = compoundDust("pentaerythritol", 21, "C5H12O4");
        catalog.add("aldehyde/pentaerythritol", RULE, balance(of(FORMALDEHYDE, ACETALDEHYDE),
                        of(pentaerythritol, CARBON_MONOXIDE)),
                large("pentaerythritol_dust", 1200, 1920).using(SODIUM_HYDROXIDE.amount(1)));
        catalog.add("aldehyde/glyoxal", HANDWRITTEN, new Equation(
                        amounts(ACETALDEHYDE.amount(2000), NITRIC_ACID.amount(2000), OXYGEN.amount(3000)),
                        amounts(WATER.amount(3000), organic("glyoxal", "C2H2O2").amount(2000),
                                NITROGEN_DIOXIDE.amount(2000))), large("glyoxal", 120, 60));
    }
}
