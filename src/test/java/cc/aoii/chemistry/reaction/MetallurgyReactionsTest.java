// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.electrochemistry.MembraneType;
import cc.aoii.chemistry.reaction.ReactionCatalog.Coil;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static org.junit.jupiter.api.Assertions.*;

class MetallurgyReactionsTest {
    private static Equation batch(Equipment equipment, String path) {
        return CATALOG.find(equipment, path).equation();
    }

    @Test
    void indiumCementationTradesFourSmallDustsForOneFullDust() {
        var single = CATALOG.find(REACTOR, "indium_concentrate_separation");
        var bulk = CATALOG.find(REACTOR, "indium_concentrate_separation_4x");
        assertInstanceOf(Recovery.class, single.batch());
        assertEquals(1, single.route().circuit());
        assertEquals(4, bulk.route().circuit());
        assertEquals(single.route().cost().euPerTick(), bulk.route().cost().euPerTick());
        assertEquals(4 * single.route().cost().ticks(), bulk.route().cost().ticks());
        single.batch().inputs().forEach((s, n) -> assertEquals(4 * n, bulk.batch().inputs().get(s)));
        var indium = dust("indium", 1, "In");
        assertEquals(1, bulk.batch().outputs().get(indium));
        assertEquals(1, single.batch().outputs().get(indium.grade(indium.id(), Species.Form.SMALL_DUST, 4)));
        single.batch().outputs().forEach((s, n) -> {
            if (!s.id().equals(indium.id())) assertEquals(4 * n, bulk.batch().outputs().get(s));
        });
    }

    @Test
    void oneIlmeniteUnitMakesOneHotTitaniumEvenWhenAllReagentsAreRecycled() {
        var kiln = batch(BLAST_FURNACE, "rutile_from_ilmenite");
        var chlorination = batch(REACTOR, "titanium_tetrachloride");
        var reduction = batch(BLAST_FURNACE, "titanium_from_tetrachloride");
        assertEquals(Map.of(WROUGHT_IRON, 1, RUTILE, 3, CARBON_MONOXIDE, 1000), kiln.outputs());
        assertEquals(Map.of(RUTILE, 3, CARBON, 2, CHLORINE, 4000), chlorination.inputs());
        assertEquals(Map.of(HOT_TITANIUM, 1, MAGNESIUM_CHLORIDE, 6), reduction.outputs());
        var line = Equation.combine(kiln, chlorination, reduction);
        assertEquals(Map.of(ILMENITE, 5, CARBON, 3, CHLORINE, 4000, MAGNESIUM, 2), line.inputs());
        assertEquals(Map.of(WROUGHT_IRON, 1, HOT_TITANIUM, 1, MAGNESIUM_CHLORIDE, 6, CARBON_MONOXIDE, 3000),
                line.outputs());

        // Follow actual recipes through salt and both electrolyzers, then pair electrodes to return water.
        var water = CATALOG.electrode("hydrogen_oxidation")
                .complete(CATALOG.electrode("oxygen_reduction_acidic"), MembraneType.PROTON);
        var loop = Equation.combine(line, batch(REACTOR, "salt_from_magnesium_chloride").times(2),
                batch(MIXER, "salt_water").times(4), batch(ELECTROLYZER, "salt_water_electrolysis").times(4),
                batch(ELECTROLYZER, "sodium_hydroxide_electrolysis").times(4), water.times(4));
        assertEquals(Map.of(ILMENITE, 5, CARBON, 3), loop.inputs());
        assertEquals(Map.of(WROUGHT_IRON, 1, HOT_TITANIUM, 1, CARBON_MONOXIDE, 3000), loop.outputs());
    }

    @Test
    void reductionFollowsTheLoadedBlastTemperatureAndRequiresTheRightProduct() {
        var route = CATALOG.find(BLAST_FURNACE, "titanium_from_tetrachloride").route();
        assertEquals(new Coil(200, HOT_TITANIUM), route.coil());
        assertEquals(2141, route.coil().resolve(s -> 1941));
        assertEquals(2700, route.coil().resolve(s -> 2500));
        assertThrows(IllegalArgumentException.class, () -> route.coil().resolve(s -> 0));
        assertThrows(ArithmeticException.class, () -> route.coil().resolve(s -> Integer.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> new Coil(200, TITANIUM));
        assertThrows(IllegalArgumentException.class, () -> new Coil(-1, HOT_TITANIUM));
        assertThrows(IllegalArgumentException.class, () -> new ReactionCatalog.Builder().add("wrong_product", RULE,
                batch(BLAST_FURNACE, "rutile_from_ilmenite"), route));
        var roast = CATALOG.find(BLAST_FURNACE, "rutile_from_ilmenite").route();
        assertEquals(1700, roast.coil().resolve(s -> fail("Fixed roast read a material")));
    }

    @Test
    void titaniumDustCannotStandInForAnUncooledIngot() {
        var acid = batch(REACTOR, "titanium_tetrachloride_1");
        assertEquals(Map.of(TITANIUM, 1, HYDROCHLORIC_ACID, 4000), acid.inputs());
        assertEquals(Map.of(HYDROGEN, 4000, TITANIUM_TETRACHLORIDE, 1000), acid.outputs());
        assertEquals(TITANIUM.id(), HOT_TITANIUM.id());
        var net = Equation.combine(acid, batch(BLAST_FURNACE, "titanium_from_tetrachloride"));
        assertEquals(1, net.inputs().get(TITANIUM));
        assertEquals(1, net.outputs().get(HOT_TITANIUM));
        assertFalse(CATALOG.candidates(TITANIUM.id(), Species.Form.DUST).isEmpty());
        assertTrue(CATALOG.candidates(TITANIUM.id(), Species.Form.HOT_INGOT).isEmpty());
    }

    @Test
    void alternativeFeedsPreserveTheirProductsAndOnlyDeclareKnownLosses() {
        var leach = batch(REACTOR, "titanyl_sulfate_output");
        assertFalse(leach.assayNote().isBlank());
        assertThrows(IllegalArgumentException.class, leach::reverse);
        var acid = batch(REACTOR, "titanyl_sulfate");
        assertEquals(Map.of(TITANIUM_TETRACHLORIDE, 1000, SULFURIC_ACID, 1000), acid.outputs());
        assertEquals(Map.of(WATER, 1000), acid.losses());
        assertThrows(IllegalArgumentException.class, acid::reverse);
        var fluorination = batch(REACTOR, "titanium_tetrafluoride");
        assertEquals(Map.of(TITANIUM_TETRACHLORIDE, 1000, FLUORINE, 4000), fluorination.inputs());
        assertEquals(Map.of(TITANIUM_TETRAFLUORIDE, 1000, CHLORINE, 4000), fluorination.outputs());
    }
}
