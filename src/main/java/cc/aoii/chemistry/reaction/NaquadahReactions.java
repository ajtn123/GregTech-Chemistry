// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;


import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.NAQUADAH;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Isotope-specific sulfate and fluoride chemistry. Unknown ore grades use measured yields. */
final class NaquadahReactions {
    private static final Species NAQUADAH_DUST = dust("naquadah", 1, "Nq");
    private static final Species FLUOROANTIMONIC = liquid("fluoroantimonic_acid", "H2SbF7");
    private static final Species ANTIMONY_FLUORIDE = dust("antimony_trifluoride", 4, "SbF3");
    private static final Species TITANIUM_FLUORIDE = dust("titanium_trifluoride", 4, "TiF3");
    private static final Species TRINIUM_SULFIDE = dust("trinium_sulfide", 2, "KeS");
    private static final Species INDIUM_PHOSPHIDE = dust("indium_phosphide", 2, "InP");
    private static final Species XENON = gas("xenon", "Xe");
    private static final Species CAESIUM = dust("caesium", 1, "Cs");

    enum Grade {
        ENRICHED("enriched_naquadah", "Nq-1", 150, 500, 7680, 7000),
        NAQUADRIA("naquadria", "Nq-2", 400, 600, 122880, 9000);

        final String name;
        final Species impure, solution, acid, waste, sulfate, hexafluoride, hot;
        final int fluorinationTicks, smeltingTicks, power, kelvin;

        Grade(String name, String element, int fluorinationTicks, int smeltingTicks, int power, int kelvin) {
            this.name = name;
            this.fluorinationTicks = fluorinationTicks;
            this.smeltingTicks = smeltingTicks;
            this.power = power;
            this.kelvin = kelvin;
            impure = Species.stream("gtceu:impure_" + name + "_solution", LIQUID);
            solution = Species.stream("gtceu:" + name + "_solution", LIQUID);
            acid = Species.stream("gtceu:acidic_" + name + "_solution", LIQUID);
            waste = Species.stream("gtceu:" + name + "_waste", LIQUID);
            sulfate = new Species("gtceu:" + name + "_sulfate", DUST, 6, Map.of(element, 1, "S", 1, "O", 4), 0);
            hexafluoride = new Species("gregtech_chemistry:hexafluoride_" + name + "_solution", LIQUID, 1000,
                    Map.of(element, 1, "F", 6), 0);
            hot = new Species("gtceu:" + name, HOT_INGOT, 1, Map.of(element, 1), 0);
        }
    }

    private NaquadahReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        reagents(catalog);
        oxideFeed(catalog);
        for (var grade : Grade.values()) refine(catalog, grade);
        enriched(catalog);
        naquadria(catalog);
        byproducts(catalog);
    }

    private static void reagents(ReactionCatalog.Builder catalog) {
        var oxide = dust("antimony_trioxide", 5, "Sb2O3");
        var chloride = Species.of("gregtech_chemistry:antimony_trichloride", DUST, 4, "SbCl3");
        var pentafluoride = fluid("antimony_pentafluoride", "SbF5");
        catalog.add("naquadah/antimony_oxidation", RULE, balance(of(dust("antimony", 1, "Sb"), OXYGEN), of(oxide)),
                NAQUADAH.run(REACTOR, "antimony_trioxide", 60, 7));
        catalog.add("naquadah/antimony_fluorination", RULE,
                balance(of(oxide, HYDROFLUORIC_ACID), of(ANTIMONY_FLUORIDE, WATER)),
                NAQUADAH.run(REACTOR, "antimony_trifluoride", 60, 30));
        catalog.add("naquadah/fluoroantimonic_acid", RULE,
                balance(of(ANTIMONY_FLUORIDE, HYDROFLUORIC_ACID), of(FLUOROANTIMONIC, HYDROGEN)),
                NAQUADAH.run(REACTOR, "fluoroantimonic_acid", 300, 480));
        catalog.add("naquadah/antimony_halide_exchange", RULE,
                balance(of(chloride, HYDROFLUORIC_ACID), of(ANTIMONY_FLUORIDE, HYDROCHLORIC_ACID)),
                CHEMICAL_REACTIONS.run(REACTOR, "antimony_trifluoride_dust_a", 210, 480));
        catalog.add("naquadah/antimony_pentafluoride", RULE, balance(of(ANTIMONY_FLUORIDE, FLUORINE), of(pentafluoride)),
                CHEMICAL_REACTIONS.run(REACTOR, "antimony_pentafluoride", 100, 480));
        catalog.add("naquadah/hexafluorophosphoric_acid", RULE,
                balance(of(pentafluoride, fluid("phosphorus_trichloride", "PCl3"), HYDROFLUORIC_ACID),
                        of(chloride, fluid("hexafluorophosphoric_acid", "HPF6"))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "hexafluorophosphoric_acid", 280, 30720));
        catalog.add("naquadah/titanium_fluorination", RULE, balance(of(TITANIUM, FLUORINE), of(TITANIUM_FLUORIDE)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "titanium_trifluoride_dust", 600, 30720).circuit(24));
    }

    private static void oxideFeed(ReactionCatalog.Builder catalog) {
        var oxide = Species.stream("gregtech_chemistry:naquadah_oxide_mixture", DUST);
        var emulsion = Species.stream("gregtech_chemistry:low_purity_naquadah_emulsion", LIQUID);
        var solution = Species.stream("gregtech_chemistry:low_purity_naquadah_solution", LIQUID);
        catalog.recover("naquadah/oxide_leach", Recovery.of("Mixed ore oxides carry titanium into the leach.",
                        amounts(oxide.amount(6), FLUOROANTIMONIC.amount(2000)),
                        amounts(TITANIUM_FLUORIDE.amount(1), emulsion.amount(2000))),
                NAQUADAH.heated(REACTION_FURNACE, "low_purity_naquadah_emulsion", 100, 480, 4200));
        catalog.recover("naquadah/precipitation", Recovery.of("The mother liquor feeds the pack's neutron activator.",
                        amounts(SODIUM_HYDROXIDE.amount(3), emulsion.amount(5000)),
                        amounts(NAQUADAH_DUST.amount(4), solution.amount(3000))),
                NAQUADAH.run(MIXER, "low_purity_naquadah_solution", 160, 480));
    }

    private static void refine(ReactionCatalog.Builder catalog, Grade grade) {
        catalog.recover("naquadah/" + grade.name + "_fluorination",
                Recovery.of("The activated liquor carries impurities with the isotope.",
                        amounts(grade.impure.amount(1000), FLUORINE.amount(6000)), amounts(grade.hexafluoride.amount(1000))),
                NAQUADAH.run(REACTOR, grade.hexafluoride.path(), grade.fluorinationTicks, 7680));
        catalog.formulate("naquadah/" + grade.name + "_acidification",
                new Formulation("Acidify the recovered liquor at two volumes of acid per volume of feed.",
                        amounts(grade.solution.amount(1000), SULFURIC_ACID.amount(2000)), amounts(grade.acid.amount(3000))),
                NAQUADAH.run(MIXER, grade.name + "_solution_separation", 100, 480));
        String path = grade.sulfate.path() + "_separation";
        catalog.add("naquadah/" + path, PARAMETERIZED, balance(of(grade.sulfate, HYDROGEN), of(grade.hot, SULFURIC_ACID)),
                BASE.heated(BLAST_FURNACE, path, grade.smeltingTicks, grade.power, grade.kelvin),
                NAQUADAH.heated(REACTION_FURNACE, path, grade.smeltingTicks, grade.power, grade.kelvin));
    }

    private static void enriched(ReactionCatalog.Builder catalog) {
        var grade = Grade.ENRICHED;
        var complex = new Species("gregtech_chemistry:xenon_hexafluoro_enriched_naquadate", LIQUID, 1000,
                Map.of("Xe", 1, "Nq-1", 1, "F", 6), 0);
        var bromine = liquid("bromine", "Br");
        var bromineFluoride = fluid("bromine_trifluoride", "BrF3");
        var gold = Species.of("gregtech_chemistry:gold_trifluoride", DUST, 4, "AuF3");
        var recycle = fluid("xenoauric_fluoroantimonic_acid", "XeAuSbF6");
        catalog.add("naquadah/xenon_complex", RULE, balance(of(grade.hexafluoride, XENON), of(complex)),
                NAQUADAH.run(REACTOR, complex.path(), 200, 480));
        catalog.add("naquadah/bromine_fluorination", RULE, balance(of(bromine, FLUORINE), of(bromineFluoride)),
                NAQUADAH.run(REACTOR, bromineFluoride.path(), 120, 30));
        catalog.add("naquadah/gold_fluorination", RULE,
                balance(of(fluid("gold_chloride", "Au2Cl6"), bromineFluoride), of(gold, bromine, CHLORINE)),
                NAQUADAH.run(REACTOR, "gold_chloride", 200, 120));
        catalog.recover("naquadah/enriched_liquor", Recovery.of("Gold and xenon leave in a recoverable electrolyte.",
                        amounts(gold.amount(4), complex.amount(1000), FLUOROANTIMONIC.amount(1000), HYDROGEN.amount(9000)),
                        amounts(grade.solution.amount(1000), recycle.amount(1000))),
                NAQUADAH.run(LARGE_REACTOR, "enriched_naquadah_residue_solution", 160, 30720));
        catalog.recover("naquadah/enriched_sulfate", Recovery.of("Separate enriched sulfate from acidic liquor.",
                        amounts(grade.acid.amount(3000)),
                        amounts(grade.waste.amount(2000), FLUORINE.amount(500), grade.sulfate.amount(6))),
                NAQUADAH.run(CENTRIFUGE, "acidic_enriched_naquadah_separation", 100, 480));
        catalog.recover("naquadah/enriched_tails", Recovery.of("Acid first, then the two grades of entrained liquor.",
                        amounts(grade.waste.amount(2000)),
                        amounts(SULFURIC_ACID.amount(500), grade.solution.amount(250), Grade.NAQUADRIA.solution.amount(100)),
                        roll(dust("barium_sulfide", 2, "BaS"), 1, 5000)),
                NAQUADAH.run(DISTILLATION, "enriched_naquadah_waste_separation", 300, 480));
    }

    private static void naquadria(ReactionCatalog.Builder catalog) {
        var grade = Grade.NAQUADRIA;
        var radonFluoride = fluid("radon_difluoride", "RnF2");
        var radonComplex = new Species("gregtech_chemistry:radon_naquadria_octafluoride", LIQUID, 1000,
                Map.of("Rn", 1, "Nq-2", 1, "F", 8), 0);
        var xenonOxide = fluid("xenon_trioxide", "XeO3");
        var fluoride = fluid("caesium_fluoride", "CsF");
        var xenonSalt = fluid("caesium_xenontrioxide_fluoride", "CsXeO3F");
        var xenonComplex = new Species("gregtech_chemistry:naquadria_caesium_xenonnonfluoride", LIQUID, 1000,
                Map.of("Nq-2", 1, "Cs", 1, "Xe", 1, "F", 9), 0);
        var nitryl = fluid("nitryl_fluoride", "NO2F");
        var caesiumSalt = new Species("gregtech_chemistry:naquadria_caesiumfluoride", LIQUID, 1000,
                Map.of("Nq-2", 1, "Cs", 1, "F", 3), 0);
        var bath = Species.stream("gregtech_chemistry:acidic_naquadria_caesiumfluoride", LIQUID);
        var tiny = grade.sulfate.grade(grade.sulfate.id(), TINY_DUST, 54);

        catalog.add("naquadah/radon_fluorination", RULE, balance(of(gas("radon", "Rn"), FLUORINE), of(radonFluoride)),
                NAQUADAH.run(REACTOR, "radon_naquadria", 120, 120));
        catalog.recover("naquadah/radon_complex", Recovery.of("The secondary liquor goes to trace sulfate recovery.",
                        amounts(grade.hexafluoride.amount(1000), radonFluoride.amount(1000)),
                        amounts(radonComplex.amount(1000), grade.solution.amount(1000))),
                NAQUADAH.run(REACTOR, radonComplex.path(), 600, 480));
        catalog.add("naquadah/xenon_oxidation", RULE, balance(of(XENON, OXYGEN), of(xenonOxide)),
                NAQUADAH.run(REACTOR, xenonOxide.path(), 200, 480));
        catalog.add("naquadah/caesium_fluorination", RULE, balance(of(CAESIUM, FLUORINE), of(fluoride)),
                NAQUADAH.run(REACTOR, fluoride.path(), 60, 7));
        catalog.add("naquadah/xenon_salt", RULE, balance(of(fluoride, xenonOxide), of(xenonSalt)),
                NAQUADAH.run(REACTOR, xenonSalt.path(), 400, 120));
        catalog.add("naquadah/radon_exchange", RULE,
                balance(of(radonComplex, xenonSalt), of(xenonComplex, fluid("radon_trioxide", "RnO3"))),
                NAQUADAH.run(REACTOR, xenonComplex.path(), 400, 7680));
        catalog.add("naquadah/nitryl_fluoride", RULE, balance(of(NITROGEN_DIOXIDE, FLUORINE), of(nitryl)),
                NAQUADAH.run(REACTOR, nitryl.path(), 160, 30));
        catalog.add("naquadah/xenon_exchange", RULE, balance(of(xenonComplex, nitryl),
                        of(caesiumSalt, fluid("nitrosonium_octafluoroxenate", "N2O4XeF8"))),
                NAQUADAH.run(REACTOR, "nitrosonium_octafluoroxenate", 400, 1920));
        catalog.formulate("naquadah/caesium_bath", new Formulation("The bath includes mixed sulfates and trace trinium.",
                        amounts(SULFURIC_ACID.amount(2000), caesiumSalt.amount(1000)), amounts(bath.amount(3000))),
                NAQUADAH.run(MIXER, bath.path(), 200, 7680));
        catalog.recover("naquadah/caesium_sulfate", Recovery.of("The primary bath recovers full sulfate and trinium.",
                        amounts(SODIUM.amount(6), bath.amount(3000)),
                        amounts(grade.sulfate.amount(6), TRINIUM_SULFIDE.amount(2),
                                Species.of("gregtech_chemistry:sodium_fluoride", DUST, 2, "NaF").amount(8),
                                Species.of("gregtech_chemistry:sodium_sulfate", DUST, 7, "Na2SO4").amount(7)),
                        roll(CAESIUM, 1, 8000)),
                NAQUADAH.run(CHEMICAL_BATH, "naquadria_sulfate_dust", 200, 120));
        catalog.recover("naquadah/trace_sulfate", Recovery.of("Residual liquor has two independent trace fractions.",
                        amounts(grade.acid.amount(3000)),
                        amounts(grade.waste.amount(2000), FLUORINE.amount(500), tiny.amount(2)),
                        roll(tiny, 1, 6000), roll(tiny, 1, 4000)),
                NAQUADAH.run(CENTRIFUGE, "acidic_naquadria_solution_separation", 100, 480));
        catalog.recover("naquadah/naquadria_tails", Recovery.of("Recover both grades, with trinium sulfide in the sump.",
                        amounts(grade.waste.amount(2000)), amounts(grade.solution.amount(250), Grade.ENRICHED.solution.amount(100)),
                        roll(TRINIUM_SULFIDE, 1, 8000)),
                NAQUADAH.run(DISTILLATION, "naquadria_waste_separation", 400, 1920));
        // Match the expected gallium yield of four native GT8 charges. Diverting the waste forfeits
        // the tower's trinium roll and both recovered liquors. The two processes never share a charge.
        catalog.recover("naquadah/gallium_sulfide", Recovery.of("Concentrate the sulfide sediment from four waste charges.",
                        amounts(grade.waste.amount(8000)), amounts(dust("gallium_sulfide", 2, "GaS").amount(2))),
                NAQUADAH.run(CENTRIFUGE, "gallium_sulfide_from_naquadria_waste", 1600, 1920));
    }

    private static void byproducts(ReactionCatalog.Builder catalog) {
        var trinium = Species.of("gtceu:trinium", HOT_INGOT, 1, "Ke");
        catalog.add("naquadah/indium_phosphide", RULE,
                balance(of(INDIUM_PHOSPHIDE, CALCIUM), of(dust("indium", 1, "In"), dust("calcium_phosphide", 2, "CaP"))),
                NAQUADAH.run(REACTOR, "indium_phosphide_separation", 30, 7));
        catalog.add("naquadah/trinium_sulfide", RULE,
                balance(of(TRINIUM_SULFIDE, dust("zinc", 1, "Zn")), of(trinium, dust("zinc_sulfide", 2, "ZnS"))),
                BASE.blast(BLAST_FURNACE, "trinium_sulfide_separation", 750, 30720, trinium, 0),
                NAQUADAH.blast(REACTION_FURNACE, "trinium_sulfide_separation", 750, 30720, trinium, 0));
        catalog.add("naquadah/titanium_trifluoride", RULE,
                balance(of(TITANIUM_FLUORIDE, HYDROGEN), of(HOT_TITANIUM, HYDROFLUORIC_ACID)),
                BASE.heated(BLAST_FURNACE, "titanium_trifluoride_separation", 900, 480, 1941),
                NAQUADAH.heated(REACTION_FURNACE, "titanium_trifluoride_separation", 900, 480, 1941));
    }

    /** Without the pack's neutron activator and ore preparation, use GT8's direct separation. */
    static void standalone(ReactionCatalog.Builder catalog) {
        catalog.recover("naquadah/direct_separation", Recovery.of("Direct leach of ungraded naquadah.",
                        amounts(FLUOROANTIMONIC.amount(1000), NAQUADAH_DUST.amount(6)),
                        amounts(Grade.ENRICHED.impure.amount(2000), Grade.NAQUADRIA.impure.amount(2000),
                                TITANIUM_FLUORIDE.amount(4))),
                NAQUADAH.run(LARGE_REACTOR, "naquadah_separation", 600, 30720));
        for (var grade : Grade.values()) {
            var residue = grade == Grade.ENRICHED ? TRINIUM_SULFIDE : INDIUM_PHOSPHIDE;
            catalog.recover("naquadah/direct_" + grade.name, Recovery.of("Separate the liquor without isotope activation.",
                            amounts(grade.impure.amount(2000)),
                            amounts(residue.amount(1), ANTIMONY_FLUORIDE.amount(2), grade.solution.amount(1000))),
                    NAQUADAH.run(CENTRIFUGE, grade.impure.path() + "_separation", 400, 1920));
        }
    }

    private static Species fluid(String id, String formula) {
        return Species.of("gregtech_chemistry:" + id, LIQUID, 1000, formula);
    }
}
