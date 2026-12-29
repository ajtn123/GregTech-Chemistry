// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.TOLUENE;
import static cc.aoii.chemistry.reaction.OrganicSpecies.feed;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static cc.aoii.chemistry.reaction.Species.item;
import static org.junit.jupiter.api.Assertions.*;

class ReactorItemsTest {
    @Test
    void vanillaChargesKeepTheGoldPrefixAndTheMelonRecipeSpelling() {
        var gold = Species.of("gtceu:gold", NUGGET, 9, "Au").amount(8);
        check("glistening_melon_slice", 50, 30, amounts(item("minecraft:melon_slice").amount(1), gold),
                amounts(item("minecraft:glistering_melon_slice").amount(1)));
        check("golden_carrot", 50, 30, amounts(item("minecraft:carrot").amount(1), gold),
                amounts(item("minecraft:golden_carrot").amount(1)));
        check("magma_cream", 50, 30,
                amounts(item("minecraft:blaze_powder").amount(1), item("minecraft:slime_ball").amount(1)),
                amounts(item("minecraft:magma_cream").amount(1)));
    }

    @Test
    void fourGelledItemsRemainAfterTheMixerChargeForEitherBlock() {
        var gel = item("gtceu:gelled_toluene");
        check("gelled_toluene", 140, 192, amounts(item("minecraft:sugar").amount(9),
                feed("polyethylene", DUST).amount(1), TOLUENE.amount(1000)), amounts(gel.amount(20)));
        int batch = Reactions.CATALOG.find(REACTOR, "gelled_toluene").batch().outputs().get(gel);
        int mixer = Reactions.CATALOG.find(MIXER, "explosivehydrazine").batch().inputs().get(gel);
        assertEquals(4, batch - mixer);
        check("tnt_from_toluene", 200, 24, amounts(gel.amount(4), SULFURIC_ACID.amount(250)),
                amounts(item("minecraft:tnt").amount(1)));
        check("itnt_from_toluene", 80, 480, amounts(gel.amount(4), NITRATION_MIXTURE.amount(200)),
                amounts(item("gtceu:industrial_tnt").amount(1), DILUTED_SULFURIC.amount(150)));
        check("dynamite", 160, 4, amounts(item("minecraft:paper").amount(1), item("minecraft:string").amount(1),
                liquid("glyceryl_trinitrate", "C3H5N3O9").amount(500)), amounts(item("gtceu:dynamite").amount(1)));
    }

    @Test
    void ghastTearKeepsTwoGuaranteedTinyDustSlotsBeforeTheBrine() {
        check("ghast_tear_separation", 400, 30, amounts(item("minecraft:ghast_tear").amount(1), WATER.amount(1000)),
                amounts(Species.of("gtceu:potassium", TINY_DUST, 9, "K").amount(1),
                        Species.of("gtceu:lithium", TINY_DUST, 9, "Li").amount(1), SALT_WATER.amount(1000)));
        var recovery = Reactions.CATALOG.find(REACTOR, "ghast_tear_separation").batch();
        assertInstanceOf(Recovery.class, recovery);
        assertTrue(recovery.rolls().isEmpty());
    }

    private static void check(String path, int ticks, int eu, Map<Species, Integer> inputs, Map<Species, Integer> outputs) {
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            var plan = catalog.find(REACTOR, path);
            assertEquals(run(REACTOR, path, ticks, eu), plan.route());
            assertEquals(List.copyOf(inputs.entrySet()), List.copyOf(plan.batch().inputs().entrySet()));
            assertEquals(List.copyOf(outputs.entrySet()), List.copyOf(plan.batch().outputs().entrySet()));
            assertEquals(Reactions.CATALOG.find(REACTOR, path), plan);
            assertNull(catalog.find(LARGE_REACTOR, path));
        }
    }
}
