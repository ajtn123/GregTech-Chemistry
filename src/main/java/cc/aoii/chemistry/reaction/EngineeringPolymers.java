// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.POLYMERIZATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.heated;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Precursor chains for polybenzimidazole and nylon 6. Each solvent has one defined concentration. */
final class EngineeringPolymers {
    private EngineeringPolymers() {}

    static final Species DICHROMATE = dust("potassium_dichromate", 11, "K2Cr2O7");
    private static final Species DIAMINE = liquid("diaminobenzidine", "C12H14N4");
    private static final Species DIESTER = liquid("diphenyl_isophthalate", "C20H14O4");
    private static final Species LACTAM = dust("caprolactam", 19, "C6H11NO");

    static void register(Builder catalog) {
        diamine(catalog);
        diester(catalog);
        var resin = new Formulation("High-temperature condensation yields seven ingot volumes and a phenol cut.",
                amounts(DIAMINE.amount(1000), DIESTER.amount(1000)),
                amounts(PHENOL.amount(1000), feed("polybenzimidazole", LIQUID).amount(1008)));
        catalog.formulate("pbi/resin", resin, run(REACTOR, "polybenzimidazole", 100, 7680),
                POLYMERIZATION.run(POLYMERIZER, "polybenzimidazole", 100, 7680).inCleanroom());
        nylon(catalog);
    }

    private static void diamine(Builder catalog) {
        var nitro = liquid("nitrochlorobenzene", "C6H4ClNO2");
        var dichloro = liquid("dichlorobenzidine", "C12H10Cl2N2");
        catalog.add("pbi/chlorination", RULE,
                balance(of(CHLORINE, BENZENE), of(CHLOROBENZENE, HYDROCHLORIC_ACID)),
                run(REACTOR, "chlorobenzene", 240, 30).circuit(1));
        var nitrate = balance(of(NITRATION_MIXTURE, CHLOROBENZENE), of(nitro, DILUTED_SULFURIC, WATER))
                .portion(2).discard(WATER, 500);
        catalog.add("pbi/nitration", RULE, nitrate, run(REACTOR, "nitrochlorobenzene", 100, 480));
        var reduce = balance(of(nitro, HYDROGEN), of(dichloro, WATER)).discard(WATER, 4000);
        withAdditive(catalog, "dichlorobenzidine", reduce, dust("copper", 1, "Cu"), REACTOR, 200, 1920);
        catalog.catalyzed("pbi/amination", RULE, balance(of(dichloro, AMMONIA), of(DIAMINE, HYDROCHLORIC_ACID)),
                dust("zinc", 1, "Zn").amount(1), run(LARGE_REACTOR, "diaminobenzidine", 100, 7680));
    }

    private static void diester(Builder catalog) {
        var chromium = dust("chromium", 1, "Cr");
        var trioxide = dust("chromium_trioxide", 4, "CrO3");
        var nitrate = dust("saltpeter", 5, "KNO3");
        catalog.add("pbi/chromium_trioxide", RULE, balance(of(chromium, OXYGEN), of(trioxide)),
                run(REACTOR, "chromium_trioxide", 100, 60));
        catalog.add("pbi/dichromate", RULE,
                balance(of(nitrate, trioxide), of(DICHROMATE, NITROGEN_DIOXIDE, OXYGEN)).discard(OXYGEN, 1000),
                run(REACTOR, "potassium_dichromate", 100, 480));

        catalog.add("pbi/xylene", HANDWRITTEN,
                new Equation(amounts(METHANE.amount(2000), BENZENE.amount(1000)),
                        amounts(DIMETHYLBENZENE.amount(1000)), amounts(HYDROGEN.amount(4000)), ""),
                run(LARGE_REACTOR, "dimethylbenzene", 4000, 120).circuit(1));
        var oxidize = balance(of(DIMETHYLBENZENE, OXYGEN), of(PHTHALIC_ACID, WATER));
        withAdditive(catalog, "phthalic_acid_from_dimethylbenzene", oxidize, DICHROMATE, LARGE_REACTOR, 100, 1920);
        var cleave = new Equation(amounts(NAPHTHALENE.amount(2000), SULFURIC_ACID.amount(1000), OXYGEN.amount(6500)),
                amounts(PHTHALIC_ACID.amount(2500), HYDROGEN_SULFIDE.amount(1000)), amounts(WATER.amount(500)), "");
        withAdditive(catalog, "phthalic_acid_from_naphthalene", cleave, dust("potassium", 1, "K"),
                LARGE_REACTOR, 125, 30);
        catalog.add("pbi/esterification", RULE,
                balance(of(PHENOL, SULFURIC_ACID, PHTHALIC_ACID), of(DIESTER, DILUTED_SULFURIC)),
                run(LARGE_REACTOR, "diphenyl_isophtalate", 100, 7680));
    }

    /** Charge one tiny dust per batch. A large nine-batch run uses one full dust. */
    private static void withAdditive(Builder catalog, String path, Equation base, Species dust,
                                     Equipment equipment, int ticks, int power) {
        var tiny = dust.grade(dust.id(), TINY_DUST, dust.units() * 9);
        catalog.add("pbi/" + path, PARAMETERIZED, base.consumeAid(tiny.amount(1)),
                run(equipment, path, ticks, power));
        catalog.add("pbi/" + path + "_9", PARAMETERIZED, base.times(9).consumeAid(dust.amount(1)),
                run(LARGE_REACTOR, path + "_9", ticks * 9, power));
    }

    private static void nylon(Builder catalog) {
        var nitrosyl = gas("nitrosyl_chloride", "NOCl");
        var oxime = dust("cyclohexanone_oxime", 19, "C6H11NO");
        catalog.catalyzed("nylon/cyclohexane", RULE, balance(of(BENZENE, HYDROGEN), of(CYCLOHEXANE)),
                dust("nickel", 1, "Ni").amount(1), run(REACTOR, "cyclohexane", 400, 480));
        catalog.add("nylon/nitrosyl", RULE, balance(of(CHLORINE, NITRIC_OXIDE), of(nitrosyl)),
                run(REACTOR, "nitrosyl_chloride", 100, 30));
        catalog.add("nylon/oxime", RULE, balance(of(CYCLOHEXANE, nitrosyl), of(oxime, HYDROCHLORIC_ACID)),
                run(REACTOR, "cyclohexanone_oxime", 100, 120));
        // The rearrangement preserves the oxime formula. Supply water separately for the acid wash.
        catalog.add("nylon/lactam", HANDWRITTEN, new Equation(
                        amounts(oxime.amount(19), SULFURIC_ACID.amount(1000), WATER.amount(500)),
                        amounts(LACTAM.amount(19), DILUTED_SULFURIC.amount(1500))),
                run(REACTOR, "caprolactam", 200, 480));
        var spin = new Formulation("Each dust of caprolactam gives one ingot under nitrogen.",
                amounts(LACTAM.amount(1), NITROGEN.amount(1000)), amounts(feed("polycaprolactam", INGOT).amount(1)));
        catalog.formulate("nylon/spinning", spin, heated(BLAST_FURNACE, "polycaprolactam", 150, 120, 533),
                POLYMERIZATION.run(POLYMERIZER, "polycaprolactam", 450, 120));
    }
}
