// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Shared reactor intermediates. Check the chemical balance before charging any spent support. */
final class HalogenIntermediates {
    private HalogenIntermediates() {}

    static void register(Builder catalog) {
        propargyl(catalog);
        chlorides(catalog);
        bromides(catalog);
        fluorides(catalog);
    }

    private static void step(Builder catalog, Equation equation, Route route) {
        catalog.add("halogen/" + route.path(), RULE, equation, route);
    }

    private static void propargyl(Builder catalog) {
        var acetylene = organic("acetylene", "C2H2");
        var alcohol = organic("propargyl_alcohol", "C3H4O");
        catalog.supported("halogen/propargyl_alcohol", balance(of(acetylene, FORMALDEHYDE), of(alcohol)),
                Species.stream("gtceu:copper", CATALYST).amount(1),
                CHEMICAL_REACTIONS.run(REACTOR, "propargyl_alcohol", 120, 120));
        step(catalog, balance(of(HYDROCHLORIC_ACID, alcohol), of(organic("propargyl_chloride", "C3H3Cl"), WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "propargyl_chloride", 100, 120));
    }

    private static void chlorides(Builder catalog) {
        step(catalog, balance(of(CARBON_MONOXIDE, CHLORINE), of(organic("phosgene", "COCl2"))),
                CHEMICAL_REACTIONS.run(REACTOR, "phosgene", 400, 1920).circuit(1));
        step(catalog, balance(of(CARBON, CHLORINE), of(organic("carbon_tetrachloride", "CCl4"))),
                CHEMICAL_REACTIONS.run(REACTOR, "carbon_tetrachloride", 200, 120).circuit(4));
        step(catalog, balance(of(PROPANE, CHLORINE), of(organic("isochloropropane", "C3H7Cl"), HYDROCHLORIC_ACID)),
                CHEMICAL_REACTIONS.run(REACTOR, "isochloropropane", 100, 30));
        step(catalog, balance(of(TOLUENE, CHLORINE), of(organic("benzyl_chloride", "C7H7Cl"), HYDROCHLORIC_ACID)),
                CHEMICAL_REACTIONS.run(REACTOR, "benzyl_chloride", 200, 480)
                        .using(Species.item("gtceu:blacklight").amount(1)));
        step(catalog, balance(of(salt("sodium_hydride", 2, "NaH"), organic("trimethylchlorosilane", "C3H9SiCl")),
                        of(SALT, organic("trimethylsilane", "C3H10Si"))),
                CHEMICAL_REACTIONS.run(REACTOR, "trimethylsilane", 190, 1920));

        var acid = reagent("chlorosulfonic_acid", "HSO3Cl");
        step(catalog, balance(of(HYDROCHLORIC_ACID, SULFUR_TRIOXIDE), of(acid)),
                CHEMICAL_REACTIONS.run(REACTOR, "chlorosulfonic_acid", 120, 120).circuit(2));
        step(catalog, balance(of(BENZENE, acid), of(organic("benzenesulfonic_acid", "C6H6SO3"), HYDROCHLORIC_ACID)),
                CHEMICAL_REACTIONS.run(REACTOR, "benzenesulfonic_acid", 120, 120));
    }

    private static void bromides(Builder catalog) {
        // The brominated thiine and fluorinated electrolyte lines take the same lithium reagent.
        step(catalog, balance(of(dust("lithium", 1, "Li"), BUTANE), of(organic("butyl_lithium", "C4H9Li"), HYDROGEN)),
                CHEMICAL_REACTIONS.run(REACTOR, "butyl_lithium", 150, 480));
        var bromine = liquid("bromine", "Br");
        step(catalog, balance(of(bromine, TOLUENE), of(organic("dibromomethylbenzene", "C7H6Br2"), HYDROGEN)),
                CHEMICAL_REACTIONS.run(REACTOR, "dibromomethylbenzene", 600, 30));
        var cetane = CETANE.grade(CETANE.id(), DUST, 1);
        var bromide = compoundDust("hexadecyl_bromide", 1, "C16H33Br");
        step(catalog, balance(of(cetane, bromine), of(bromide, reagent("hydrobromic_acid", "HBr"))),
                CHEMICAL_REACTIONS.run(REACTOR, "hexadecyl_bromide", 200, 480));
        step(catalog, balance(of(bromide, organic("trimethylamine", "C3H9N")),
                        of(compoundDust("ctab", 1, "C19H42NBr"))),
                CHEMICAL_REACTIONS.run(REACTOR, "ctab_dust", 200, 480));
    }

    private static void fluorides(Builder catalog) {
        var fluoride = reagent("boron_fluoride", "BF3");
        var sodiumFluoride = salt("sodium_fluoride", 2, "NaF");
        step(catalog, balance(of(salt("sodium_tetrafluoroborate", 6, "NaBF4")), of(sodiumFluoride, fluoride)),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_tetrafluoroborate_dust", 120, 125).circuit(2));
        step(catalog, balance(of(dust("silver", 1, "Ag"), fluoride, OXYGEN), of(salt("boron_trioxide", 5, "B2O3"),
                        reagent("silver_tetrafluoroborate", "AgBF4"))),
                CHEMICAL_REACTIONS.run(REACTOR, "silver_tetrafluoroborate", 200, 122880));
        step(catalog, balance(of(fluoride, HYDROFLUORIC_ACID, NITRIC_ACID),
                        of(salt("nitronium_tetrafluoroborate", 8, "NO2BF4"), WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "nitronium_tetrafluoroborate_dust", 40, 1920));
        var diazonium = organic("benzenediazonium_tetrafluoroborate", "C6H5N2BF4");
        step(catalog, balance(of(dust("sodium_nitrite", 4, "NaNO2"), ANILINE, HYDROCHLORIC_ACID,
                        reagent("fluoroboric_acide", "HBF4")), of(SALT, diazonium, WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "benzenediazonium_tetrafluoroborate", 130, 30720).inCleanroom());
        step(catalog, balance(of(SODIUM, organic("fluoro_benzene", "C6H5F")),
                        of(sodiumFluoride, organic("phenylsodium", "C6H5Na"))),
                CHEMICAL_REACTIONS.run(REACTOR, "phenylsodium", 210, 480));
        catalog.supported("halogen/perfluorobenzene",
                balance(of(salt("potassium_fluoride", 2, "KF"), BENZENE, CHLORINE),
                        of(ROCK_SALT, organic("perfluorobenzene", "C6F6"), HYDROGEN)),
                Species.stream("gtceu:rhenium", CATALYST).amount(1),
                CHEMICAL_REACTIONS.run(REACTOR, "perfluorobenzene", 185, 120));

        // Each organic feed contributes two carbons and one oxygen, so the balance alone cannot fix their shares.
        catalog.add("halogen/ethyl_trifluoroacetate", HANDWRITTEN, new Equation(
                        amounts(HYDROFLUORIC_ACID.amount(3000), organic("acetyl_chloride", "C2H3OCl").amount(1000),
                                ETHANOL.amount(1000)),
                        amounts(organic("ethyl_trifluoroacetate", "C4H5F3O2").amount(1000),
                                HYDROGEN.amount(6000), HYDROCHLORIC_ACID.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "ethyl_trifluoroacetate", 230, 480));
    }
}
