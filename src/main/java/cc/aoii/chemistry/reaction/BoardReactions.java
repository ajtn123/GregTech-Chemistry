// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Room;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.FORMALDEHYDE;
import static cc.aoii.chemistry.reaction.OrganicSpecies.PHENOL;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.LARGE_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static cc.aoii.chemistry.reaction.Species.item;

/** One board per charge. Both etchants require the same insulation, foil, room and time. */
final class BoardReactions {
    private static final Species PERSULFATE = liquid("sodium_persulfate", "Na2S2O8");

    private BoardReactions() {}

    static void register(Builder catalog) {
        var resin = Species.stream("gregtech_chemistry:phenolic_resin", LIQUID);
        catalog.formulate("board/resin", new Formulation("Catalyzed resin yield for treated wood.",
                        amounts(PHENOL.amount(1000), FORMALDEHYDE.amount(1000), OXYGEN.amount(1000)),
                        amounts(resin.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "phenolic_resin", 240, 30).using(SODIUM_HYDROXIDE.amount(1)));
        catalog.formulate("board/coated", new Formulation("Coat one wood plate in sticky resin.",
                        amounts(Species.stream("gtceu:wood", PLATE).amount(1), item("gtceu:sticky_resin").amount(2),
                                OXYGEN.amount(100)), amounts(item("gtceu:resin_circuit_board").amount(1))),
                CHEMICAL_REACTIONS.run(REACTOR, "coated_board", 160, 7));
        catalog.formulate("board/phenolic", new Formulation("Bond four lead foils to the treated substrate.",
                        amounts(Species.stream("gtceu:treated_wood", PLATE).amount(1), foil("lead", 4),
                                resin.amount(144), SULFURIC_ACID.amount(250)),
                        amounts(item("gtceu:phenolic_circuit_board").amount(1))),
                CHEMICAL_REACTIONS.run(REACTOR, "phenolic_board", 300, 30));
    }

    static void pack(Builder catalog, Keys keys) {
        etch(catalog, "advanced_circuit_board", "epoxy", flakes(keys, BARIUM_TITANATE_CERAMIC, 3),
                foil("electrum", 8), 500, 900, 30, Room.NONE);
        etch(catalog, "extreme_circuit_board", "fiber_reinforced", flakes(keys, TUNGSTEN_TETRABORIDE_CERAMICS, 4),
                foil("annealed_copper", 12), 1000, 1200, 30, Room.CLEAN);
        etch(catalog, "elite_circuit_board", "multilayer_fiber_reinforced", flakes(keys, SILICA_CERAMIC, 4),
                foil("platinum", 8), 2000, 1500, 120, Room.CLEAN);
        etch(catalog, "wetware_circuit_board", "wetware", flakes(keys, HYDROXYAPATITE_CERAMIC, 4),
                foil("niobium_titanium", 32), 5000, 1800, 480, Room.CLEAN);
        etch(catalog, "bioware_printed_circuit_board", "bioware_printed_circuit_board1",
                keys.item(BIOWARE_CIRCUIT_BOARD), keys.item(BIOWARE_PRINTED_CIRCUIT_BOARD),
                flakes(keys, TELLURATE_CERAMICS, 4), foil("vanadium_gallium", 32), 10000, 2100, 1920, Room.STERILE);
    }

    private static Species.Portion foil(String metal, int count) {
        return Species.stream("gtceu:" + metal, FOIL).amount(count);
    }

    private static Species.Portion flakes(Keys keys, PackReagent grade, int count) {
        return Species.stream(keys.id(grade), FLAKE).amount(count);
    }

    private static void etch(Builder catalog, String path, String board, Species.Portion insulation,
                             Species.Portion foil, int chloride, int ticks, int power, Room room) {
        etch(catalog, path + "_iron3", path + "_persulfate", item("gtceu:" + board + "_circuit_board"),
                item("gtceu:" + board + "_printed_circuit_board"), insulation, foil, chloride, ticks, power, room);
    }

    private static void etch(Builder catalog, String ironPath, String sodiumPath, Species blank, Species printed,
                             Species.Portion insulation, Species.Portion foil, int chloride, int ticks, int power, Room room) {
        for (var bath : new Species.Portion[]{IRON_CHLORIDE.amount(chloride), PERSULFATE.amount(2 * chloride)}) {
            var path = bath.species() == IRON_CHLORIDE ? ironPath : sodiumPath;
            catalog.formulate("board/" + path, new Formulation("One etched board consumes the full etchant bath.",
                            amounts(blank.amount(1), insulation, foil, bath), amounts(printed.amount(1))),
                    CHEMICAL_REACTIONS.run(LARGE_REACTOR, path, ticks, power).inRoom(room));
        }
    }
}
