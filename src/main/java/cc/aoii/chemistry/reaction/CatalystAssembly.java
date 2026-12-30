// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.OXYGEN;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MEMBRANE_ASSEMBLY;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Reuse the same base, arc precursor and powder loading rule on every installed catalyst grade. */
public final class CatalystAssembly {
    private static final Species BASE = Species.item("gregtech_chemistry:catalyst_base");

    private CatalystAssembly() {}

    static void register(ReactionCatalog.Builder catalog) {
        catalog.formulate("catalyst/base", new Formulation("Bind the steel housing with four ingots of stainless steel.",
                        amounts(Species.stream("gtceu:steel", DENSE_PLATE).amount(1),
                                Species.stream("gtceu:steel", BOLT).amount(16),
                                Species.stream("gtceu:steel", FOIL).amount(8),
                                Species.of("gtceu:stainless_steel", LIQUID, 1296, "Fe6CrMnNi").amount(576)),
                        Map.of(BASE, 1)), MEMBRANE_ASSEMBLY.run(ASSEMBLER, BASE.path(), 400, 120));
        catalog.formulate("catalyst/nanotubes", new Formulation("Fire one electrode precursor in oxygen.",
                        amounts(Species.stream("gregtech_chemistry:titanium_nanotube_precursor", DUST).amount(1),
                                OXYGEN.amount(576)),
                        Map.of(Species.stream("gregtech_chemistry:titanium_dioxide_nanotubes", DUST), 1)),
                MEMBRANE_ASSEMBLY.run(ARC_FURNACE, "titaniumdioxide_nanotube", 1440, 7680));
    }

    public static ReactionCatalog load(ReactionCatalog named, Map<String, Integer> masses) {
        var builder = new ReactionCatalog.Builder(named);
        masses.forEach((id, mass) -> {
            var powder = named.grade(id, DUST);
            var catalyst = named.grade(id, CATALYST);
            var path = catalyst.path() + "_catalyst";
            builder.formulate("catalyst/load/" + catalyst.path(), new Formulation(
                            "Load sixteen dusts onto one steel base.", amounts(BASE.amount(1), powder.amount(16)),
                            Map.of(catalyst, 1)),
                    MEMBRANE_ASSEMBLY.run(ASSEMBLER, path, Math.multiplyExact(4, mass), 120).inCleanroom());
        });
        return builder.build();
    }
}
