// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.MIXER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MIXING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Mixer charges whose composition follows the measured salts or the absorbed gases. */
final class SolutionBlends {
    static final Species PIRANHA = Species.solution("gregtech_chemistry:piranha_solution", 2000,
            HYDROGEN_PEROXIDE, SULFURIC_ACID);
    static final Species IRIDIUM_TRICHLORIDE = reagent("iridium_trichloride_solution", "IrCl3");
    static final Species GLUCOSE = salt("glucose", 24, "C6H12O6");

    private SolutionBlends() {}

    static void register(ReactionCatalog.Builder catalog) {
        catalog.add("mix/piranha_solution", RULE, balance(of(HYDROGEN_PEROXIDE, SULFURIC_ACID), of(PIRANHA)),
                MIXING.run(MIXER, PIRANHA.path(), 50, 30).inCleanroom());
        catalog.add("mix/pyrosulfate", RULE,
                balance(of(dust("potassium", 1, "K"), SULFUR, OXYGEN), of(salt("potassium_pyrosulfate", 11, "K2S2O7"))),
                MIXING.run(MIXER, "potassium_pyrosulfate_dust", 120, 120));
        catalog.add("mix/iridium_chloride", HANDWRITTEN, balance(of(dust("iridium_chloride", 4, "IrCl3")),
                        of(IRIDIUM_TRICHLORIDE))
                        .consumeAid(HYPOCHLOROUS_ACID.amount(1000)).consumeAid(NITRIC_ACID.amount(1000)),
                MIXING.run(MIXER, "iridium_trichloride_solution", 360, 1920));

        var astatine = dust("astatine", 1, "At");
        var astatide = Species.solution("gregtech_chemistry:astatide_solution", 1000, astatine, SULFURIC_ACID);
        catalog.add("mix/astatide", RULE, balance(of(astatine, SULFURIC_ACID), of(astatide)),
                MIXING.run(MIXER, astatide.path(), 200, 1920));
        // Three buckets of carrier acid make four and a half buckets of the tower's 2:1 dilution.
        catalog.add("mix/mixed_astatides", HANDWRITTEN,
                new Equation(amounts(dust("holmium", 1, "Ho").amount(1), dust("thulium", 1, "Tm").amount(1),
                                dust("copernicium", 1, "Cn").amount(1), dust("flerovium", 1, "Fl").amount(1),
                                astatide.amount(3000), DISTILLED_WATER.amount(1500)),
                        amounts(HighTemperatureReactions.MIXED_ASTATIDES.amount(7), DILUTED_SULFURIC.amount(4500))),
                MIXING.run(MIXER, "mixed_astatide_salts_dust", 400, 122880));

        catalog.add("mix/glucose_iron", RULE, balance(of(GLUCOSE, IRON_CHLORIDE),
                        of(Species.solution("gregtech_chemistry:glucose_iron_solution", 1000, GLUCOSE, IRON_CHLORIDE))),
                MIXING.run(MIXER, "glucose_iron_solution", 80, 30));
        catalog.add("mix/alanate", RULE, balance(of(salt("aluminium_hydride", 4, "AlH3"), salt("sodium_hydride", 2, "NaH")),
                        of(salt("sodium_aluminium_hydride", 6, "NaAlH4"))),
                MIXING.run(MIXER, "sodium_aluminium_hydride_dust", 190, 30));
        var ether = reagent("diethyl_ether", "C4H10O");
        var fluoride = reagent("boron_fluoride", "BF3");
        catalog.add("mix/boron_trifluoride_etherate", RULE, balance(of(ether, fluoride),
                        of(Species.solution("gregtech_chemistry:boron_trifluoride_acetate", 1000, ether, fluoride))),
                MIXING.run(MIXER, "boron_trifluoride_acetate", 150, 125));
        catalog.add("mix/ammonia", RULE, balance(of(AMMONIA, DISTILLED_WATER),
                        of(Species.solution("gregtech_chemistry:clear_ammonia_solution", 1000, AMMONIA, DISTILLED_WATER))),
                MIXING.run(MIXER, "clear_ammonia_solution", 100, 480).inCleanroom());
        catalog.add("mix/cerium_sulfate", RULE, balance(of(dust("cerium", 1, "Ce"), SULFURIC_ACID, OXYGEN),
                        of(reagent("cerium_4_sulfate", "CeS2O8"), WATER)).discard(WATER, 2000),
                MIXING.run(MIXER, "cerium_4_sulfate", 30, 30));
    }
}
