// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.MineralProcessing.residue;
import static cc.aoii.chemistry.reaction.OrganicSpecies.METHANE;
import static cc.aoii.chemistry.reaction.OrganicSpecies.feed;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.RareEarthReactions.solution;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.CENTRIFUGE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CENTRIFUGATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.STERILE;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Industrial gas, solution and powder recovery, separate from the shared GT recipe pass. */
final class IndustrialCentrifuges {
    private IndustrialCentrifuges() {}

    static void register(ReactionCatalog.Builder catalog) {
        catalog.recover("bulk/radox", Recovery.of("The heavy Radox cut expands to twice the feed volume.",
                        amounts(solution("superheavyradox").amount(1000)), amounts(solution("heavyradox").amount(2000))),
                CENTRIFUGATION.run(CENTRIFUGE, "superheavyradox", 200, 1966080));
        catalog.recover("bulk/water_gas", Recovery.of("The recovered water gas includes a coal gas fraction.",
                        amounts(gasStream("water_gas").amount(1000)),
                        amounts(HYDROGEN.amount(900), CARBON_MONOXIDE.amount(800), feed("coal_gas", GAS).amount(10))),
                CENTRIFUGATION.run(CENTRIFUGE, "water_gas", 380, 7));

        // Both planetary air feeds use 100 mB per part in Atmospheres, with the ice recovered as dust.
        catalog.recover("bulk/jupiter", Recovery.of("The bulk gases also carry three single-part traces.",
                        amounts(gasStream("jupiter_air").amount(10000)),
                        amounts(CARBON_DIOXIDE.amount(100), WATER.amount(100), METHANE.amount(3400),
                                AMMONIA.amount(1600), HYDROGEN.amount(5000), HELIUM.amount(100))),
                CENTRIFUGATION.run(CENTRIFUGE, "jupiter_air", 100, 1920));
        catalog.recover("bulk/glacio", Recovery.of("Ice leaves Glacio air as a solid.",
                        amounts(gasStream("glacial_air").amount(10000)),
                        amounts(WATER.grade("gtceu:ice", DUST, 1).amount(1), CARBON_DIOXIDE.amount(500),
                                gas("argon", "Ar").amount(400), OXYGEN.amount(2000), NITROGEN.amount(7000))),
                CENTRIFUGATION.run(CENTRIFUGE, "glacial_air", 100, 1920));

        var ester = salt("trifluoroacetic_phosphate_ester", 19, "C8H5F3O2S");
        catalog.recover("bulk/mixed_nitrates", Recovery.of("Two nitrate salts precipitate along with four possible traces.",
                        amounts(solution("actinium_radium_nitrate_solution").amount(13000)),
                        amounts(salt("actinium_nitrate", 13, "AcN3O9").amount(26),
                                salt("radium_nitrate", 9, "RaN2O6").amount(27), WATER.amount(13000)),
                        roll(dust("francium", 1, "Fr"), 4, 2500), roll(dust("thorium", 1, "Th"), 1, 2500),
                        roll(dust("protactinium", 1, "Pa"), 2, 2500), roll(dust("radium", 1, "Ra"), 1, 2500)),
                CENTRIFUGATION.run(CENTRIFUGE, "actinium_radium_nitrate_solution", 160, 480).using(ester.amount(1)));
        catalog.recover("bulk/sulfate_waste", Recovery.of("The spent sulfate solution carries four trace metals.",
                        amounts(solution("uranium_sulfate_waste_solution").amount(1000)),
                        amounts(tiny("lead", "Pb").amount(1), tiny("barium", "Ba").amount(1),
                                tiny("strontium", "Sr").amount(1), tiny("radium", "Ra").amount(1),
                                DILUTED_SULFURIC.amount(1000))),
                CENTRIFUGATION.run(CENTRIFUGE, "uranium_sulfate_waste_solution", 500, 480));
    }

    static void pack(ReactionCatalog.Builder catalog, PackReagent.Keys keys) {
        var plasma = keys.liquid(BLOOD_PLASMA);
        catalog.recover("bulk/blood", Recovery.of("The two unassayed fractions split the charge equally.",
                        Map.of(keys.liquid(BLOOD), 1000), amounts(keys.liquid(BLOOD_CELLS).amount(500), plasma.amount(500))),
                CENTRIFUGATION.run(CENTRIFUGE, "blood", 200, 480).inRoom(STERILE));
        catalog.recover("bulk/blood_plasma", new Recovery(Map.of(plasma, 1000),
                        amounts(solution("catalase").amount(200), keys.liquid(BASIC_FIBROBLAST_GROWTH_FACTOR).amount(200),
                                keys.liquid(EPIDERMAL_GROWTH_FACTOR).amount(200)), List.of(),
                        "The three measured cuts leave 400 mB of unrecovered plasma.", Map.of(plasma, 400)),
                CENTRIFUGATION.run(CENTRIFUGE, "blood_plasma", 50, 480).inRoom(STERILE));

        var soot = Species.stream(keys.id(BEDROCK_SOOT_SOLUTION), LIQUID);
        var clean = Species.stream(keys.id(CLEAN_BEDROCK_SOLUTION), LIQUID);
        var enriched = new Species("gtceu:enriched_naquadah", TINY_DUST, 9, Map.of("Nq-1", 1), 0);
        var naquadria = new Species("gtceu:naquadria", TINY_DUST, 9, Map.of("Nq-2", 1), 0);
        catalog.recover("bulk/bedrock", Recovery.of("Naquadah grades collect in bedrock soot.",
                        amounts(soot.amount(2000)), amounts(Species.of("gtceu:naquadah", SMALL_DUST, 4, "Nq").amount(1),
                                enriched.amount(1), naquadria.amount(1), clean.amount(1000))),
                CENTRIFUGATION.run(CENTRIFUGE, "clean_bedrock_solution", 200, 491520));
        catalog.recover("bulk/recycle_mfpc", Recovery.of("Only the basic phase-change powder can be reclaimed.",
                        amounts(keys.dust(INVALIDATION_CASCADE_MFPC).amount(1)), amounts(keys.dust(RECYCLE_BASIC_MFPC).amount(1))),
                CENTRIFUGATION.run(CENTRIFUGE, "recycle_basic_mfpc_dust", 1200, 1200));
        var carbide = Species.of(keys.id(NANO_SCALE_SILICON_CARBIDE), TINY_DUST, 18, "SiC");
        catalog.recover("bulk/aerogel", Recovery.of("Reclaim mineral fractions from the porous particles.",
                        amounts(keys.dust(AEROGEL_POROUS_PARTICLES).amount(16)),
                        amounts(Species.of("gtceu:apatite", SMALL_DUST, 36, "Ca5ClO12P3").amount(4),
                                residue("silica_alumina_gel").amount(1), tiny("phosphorus", "P").amount(8),
                                carbide.amount(8))),
                CENTRIFUGATION.run(CENTRIFUGE, "small_apatite_dust", 360, 360));
    }

    private static Species gasStream(String path) {
        return Species.stream("gregtech_chemistry:" + path, GAS);
    }

    private static Species tiny(String name, String element) {
        return Species.of("gtceu:" + name, TINY_DUST, 9, element);
    }
}
