// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ProcessBlends.fluid;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.MIXER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MIXING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Pack workpieces, process liquor and sterile blends that share the ordinary GT Mixer. */
final class PackBlends {
    private PackBlends() {}

    static void register(ReactionCatalog.Builder catalog, Keys keys) {
        catalog.formulate("mix/mica_pulp", new Formulation("Bind three mica dust with two raw rubber dust.",
                        amounts(dust("mica", 19, "KAl3Si3F2O10").amount(3), Species.stream("gtceu:raw_rubber", DUST).amount(2)),
                        amounts(keys.item(MICA_BASED_PULP).amount(5))),
                MIXING.run(MIXER, "mica_based_pulp", 300, 8));
        var fertilizer = Species.item("gtceu:fertilizer");
        catalog.formulate("mix/fertilizer", new Formulation("One fertilizer and two scraps make two fertilizer.",
                        amounts(fertilizer.amount(1), keys.item(SCRAP).amount(2)), amounts(fertilizer.amount(2))),
                MIXING.run(MIXER, "fertilizer_from_scrap", 40, 480));
        catalog.add("mix/calcium_salts", RULE,
                new Equation(amounts(CALCIUM.amount(1), Species.of(keys.id(FLUORITE), LIQUID, 432, "CaF2").amount(432)),
                        amounts(reagent("molten_calcium_salts", "Ca2F2").amount(1000))),
                MIXING.run(MIXER, "molten_calcium_salts", 160, 30));
        var hydroxides = fluid("actinium_radium_hydroxide_solution");
        catalog.recover("mix/trinium_matrix", Recovery.of("Concentrate two hydroxide charges on the protonated matrix.",
                        amounts(TriniumReactions.HYDROXIDES.amount(58), dust("radium", 1, "Ra").amount(6),
                                keys.item(PROTONATED_FULLERENE_SIEVING_MATRIX).amount(1), WATER.amount(2000)),
                        amounts(keys.item(SATURATED_FULLERENE_SIEVING_MATRIX).amount(1), hydroxides.amount(2000))),
                MIXING.run(MIXER, "actinium_trinium_hydroxides_dust", 210, 245760));
        catalog.formulate("mix/trinium_liquor", new Formulation("Recombine the two mother liquors before drying.",
                        amounts(hydroxides.amount(1000), TriniumReactions.RESIDUAL.amount(2000)),
                        amounts(keys.liquid(TRINIUM_COMPOUND_FRONT).amount(3000))),
                MIXING.run(MIXER, "trinium_compound_front", 800, 1920));

        catalog.formulate("mix/essence_seed", new Formulation("Treat sixteen beetroot seeds together.",
                        amounts(Species.item("minecraft:beetroot_seeds").amount(16), keys.item(ESSENCE).amount(1),
                                DISTILLED_WATER.amount(1000), CARBON_DIOXIDE.amount(1000)),
                        amounts(keys.item(ESSENCE_SEED).amount(16))),
                MIXING.run(MIXER, "essence_seed", 400, 120));
        catalog.formulate("mix/void_dew", new Formulation("Spend the crystal and both algae colors.",
                        amounts(keys.item(PULSATING_CRYSTAL).amount(1), keys.item(GREEN_ALGAE).amount(8),
                                keys.item(BROWN_ALGAE).amount(8), fluid("nutrient_distillation").amount(4000)),
                        amounts(keys.liquid(DEW_OF_THE_VOID).amount(4000))),
                MIXING.run(MIXER, "dew_of_the_void", 400, 120));
        catalog.formulate("mix/dragon_blood", new Formulation("Blend the gel and dragon blood in a Law Cleanroom.",
                        amounts(ProcessBlends.powder("silica_gel").amount(1), keys.liquid(DRAGON_BLOOD).amount(1000),
                                Species.stream("gtceu:gelatin_mixture", LIQUID).amount(1000)),
                        amounts(keys.liquid(TURBID_DRAGON_BLOOD).amount(1000))),
                MIXING.run(MIXER, "turbid_dragon_blood", 800, 1920).inRoom(LAW));
        catalog.formulate("mix/growth_medium", new Formulation("The growth medium needs a sterile mixer.",
                        amounts(DISTILLED_WATER.amount(1000), keys.liquid(BLOOD_CELLS).amount(1000)),
                        amounts(keys.liquid(BACTERIAL_GROWTH_MEDIUM).amount(1000))),
                MIXING.run(MIXER, "bacterial_growth_medium", 100, 120).inRoom(STERILE));
        catalog.formulate("mix/animal_cells", new Formulation("One sterile charge yields a bucket of cells.",
                        amounts(Species.stream("gtceu:meat", DUST).amount(2), DISTILLED_WATER.amount(1000)),
                        amounts(keys.liquid(ANIMAL_CELLS).amount(1000))),
                MIXING.run(MIXER, "animal_cells", 100, 480).inRoom(STERILE));
        catalog.formulate("mix/therapy_fluid", new Formulation("Keep the therapy fluid line sterile.",
                        amounts(keys.liquid(PLURIPOTENCY_INDUCTION_GENE_PLASMIDS).amount(1000), fluid("chitosan").amount(1000)),
                        amounts(keys.liquid(PLURIPOTENCY_INDUCTION_GENE_THERAPY_FLUID).amount(1000))),
                MIXING.run(MIXER, "pluripotency_induction_gene_therapy_fluid", 24, 7680).inRoom(STERILE));
        catalog.formulate("mix/essence_medium", new Formulation("Treat eight buckets in the sterile mixer.",
                        amounts(keys.item(SPACE_ESSENCE).amount(32), keys.item(DRACONIUM_DIRT).amount(1),
                                fluid("biomediumraw").amount(8000)), amounts(keys.liquid(ESSENCE_MEDIUM_RAW).amount(8000))),
                MIXING.run(MIXER, "essence_medium_raw", 800, 128000).inRoom(STERILE));
    }
}
