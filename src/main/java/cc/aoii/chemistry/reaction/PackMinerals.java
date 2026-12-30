// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.LinkedHashMap;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.MineralProcessing.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.RareEarthReactions.solution;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.ResinColumn.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Ores, ceramics and loaded matrices whose registrations belong to the integration. */
final class PackMinerals {
    private final ReactionCatalog.Builder catalog;
    private final PackReagent.Keys keys;
    private final Species fluorite;
    private final Species zircon;

    PackMinerals(ReactionCatalog.Builder catalog, PackReagent.Keys keys) {
        this.catalog = catalog;
        this.keys = keys;
        fluorite = Species.of(keys.id(FLUORITE), DUST, 3, "CaF2");
        zircon = Species.of(keys.id(ZIRCON), DUST, 6, "ZrSiO4");
    }

    void register() {
        catalog.add("mineral/fluorite", RULE, balance(of(CALCIUM, FLUORINE), of(fluorite)),
                CHEMICAL_REACTIONS.run(REACTOR, "fluorite_dust", 160, 30));
        // Mineralogy has no tuff-host ores. Mill the rock itself without altering any ore treatments.
        catalog.recover("mineral/tuff", Recovery.of("Crush one block of volcanic tuff to its mixed dust.",
                        amounts(Species.item("minecraft:tuff").amount(1)),
                        amounts(Species.stream("gtceu:tuff", DUST).amount(1))),
                MINERAL_SEPARATION.run(MACERATOR, "tuff_dust", 150, 2));
        zircon();
        rareEarths();
        matrix();
    }

    private void zircon() {
        catalog.recover("mineral/red_zircon", Recovery.of("Zircon concentrate retains part of its granite host.",
                        amounts(RareEarthLeaching.RED_ZIRCON.amount(4)),
                        amounts(zircon.amount(3), Species.stream("gtceu:red_granite", DUST).amount(2))),
                RARE_EARTH.run(CENTRIFUGE, "red_zircon_powder4", 320, 90));
        var ceramic = Species.of(keys.id(ZIRCONIA_CERAMIC), DUST, 1, "ZrO2");
        catalog.add("mineral/zirconia", RULE, balance(of(zircon), of(ceramic, dust("silicon_dioxide", 3, "SiO2"))),
                ROASTING.heated(REACTION_FURNACE, "zirconia_ceramic_dust", 5, 960, 6500));
        catalog.recover("mineral/zircon_chlorides", Recovery.of("Natural zircon contains a variable hafnium fraction.",
                        amounts(zircon.amount(6), CHLORINE.amount(8000)),
                        amounts(solution("zirconium_hafnium_chloride").amount(1000),
                                reagent("zircon_chlorinating_residue", "SiCl4").amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "zirconium_hafnium_chloride", 120, 120));
    }

    private void rareEarths() {
        catalog.recover("mineral/samarium_terbium", Recovery.of("Reduce the fluorinated concentrate to a mixed powder.",
                        amounts(residue("fluorinated_samarium_concentrate").amount(4), CALCIUM.amount(4)),
                        amounts(HOLMIUM.metal().amount(1), residue("samarium_terbium_mixture").amount(4), fluorite.amount(12))),
                RARE_EARTH.heated(REACTION_FURNACE, "samarium_terbium_mixture_powder63", 200, 1920, 1200));
        var products = new LinkedHashMap<Species, Integer>();
        for (var column : of(LANTHANUM, CERIUM, NEODYMIUM, PROMETHIUM, SAMARIUM, EUROPIUM, PRASEODYMIUM,
                GADOLINIUM, TERBIUM, DYSPROSIUM, HOLMIUM, ERBIUM, THULIUM, YTTERBIUM, SCANDIUM, LUTETIUM, YTTRIUM)) {
            var metal = column.metal();
            products.put(metal.grade(metal.id(), SMALL_DUST, 4), 1);
        }
        catalog.recover("mineral/mixed_separation", Recovery.of("One small dust of each metal in centrifuge slot order.",
                        amounts(keys.dust(RARE_EARTH_METAL).amount(1)), products),
                RARE_EARTH.run(RARE_EARTH_CENTRIFUGE, "rare_earth_centrifugal", 200, 491520));
        catalog.recover("mineral/adamantine", Recovery.of("The concentrate carries the two sulfates and variable adamantine.",
                        amounts(residue("naquadah_contain_rare_earth").amount(1)),
                        amounts(NaquadahReactions.Grade.ENRICHED.sulfate.amount(6),
                                NaquadahReactions.Grade.NAQUADRIA.sulfate.amount(6)),
                        Recovery.roll(keys.dust(ADAMANTINE_COMPOUNDS), 1, 5000)),
                RARE_EARTH.run(RARE_EARTH_CENTRIFUGE, "adamantine_compounds_dust", 200, 7864320));
    }

    private void matrix() {
        catalog.recover("residue/strip", Recovery.of("A loaded matrix releases trinium to the separation liquor.",
                        amounts(keys.item(SATURATED_FULLERENE_SIEVING_MATRIX).amount(1),
                                reagent("krypton_difluoride", "KrF2").amount(16000),
                                liquid("fluoroantimonic_acid", "H2SbF7").amount(8000)),
                        amounts(dust("antimony_trifluoride", 4, "SbF3").amount(32),
                                salt("fluorocarborane", 25, "H2CB11F11").amount(50), salt("fullerene", 1, "C60").amount(1),
                                gas("krypton", "Kr").amount(16000), TRINIUM_SOLUTION.amount(8000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "saturated_fullerene_sieving_matrix", 180, 122880));
    }
}
