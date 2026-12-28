// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.MineralProcessing.RED_MUD;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class DryingReactionsTest {
    @Test void frothsKeepTheirOriginalCoilsPowerAndSolids() {
        record Froth(String path, int heat, int power, int dusts) {}
        var standalone = Reactions.standalone();
        assertEquals(14, CATALOG.plans().stream().filter(p -> p.route().equipment() == VACUUM_DRYER).count());
        for (var feed : List.of(new Froth("grossular", 5500, 30720, 336),
                new Froth("sphalerite", 5500, 30720, 352), new Froth("chalcopyrite", 4500, 7680, 320),
                new Froth("nickel", 4500, 7680, 320), new Froth("pyrope", 3500, 1920, 368),
                new Froth("platinum", 5500, 30720, 240), new Froth("redstone", 4500, 7680, 304),
                new Froth("almandine", 5500, 7680, 256), new Froth("monazite", 5500, 122880, 232),
                new Froth("spessartine", 5500, 30720, 272), new Froth("pentlandite", 5500, 30720, 368),
                new Froth("enriched_naquadah", 9500, 491520, 320),
                new Froth("metal_compound_particle", 4500, 7680, 480))) {
            var id = feed.path.equals("metal_compound_particle") ? "rarest_metal_mixture_dust" : feed.path + "_front_pro";
            var plan = CATALOG.find(VACUUM_DRYER, id);
            assertNull(standalone.find(VACUUM_DRYER, id));
            assertInstanceOf(Recovery.class, plan.batch());
            assertEquals(Map.of(Species.stream("gregtech_chemistry:" + feed.path + "_front", LIQUID), 4000),
                    plan.batch().inputs());
            var products = plan.batch().outputs();
            assertEquals(200, products.get(RED_MUD));
            assertEquals(2000, products.get(WATER));
            assertEquals(feed.dusts, products.entrySet().stream().filter(e -> e.getKey().form() == DUST)
                    .mapToInt(Map.Entry::getValue).sum(), id);
            assertEquals(feed.heat, plan.route().coil().kelvin());
            assertEquals(feed.power, plan.route().cost().euPerTick());
            assertEquals(2400, plan.route().cost().ticks());
        }
        var residues = CATALOG.find(VACUUM_DRYER, "rarest_metal_mixture_dust").batch().outputs();
        assertEquals(10, residues.size());
        assertEquals(10, residues.entrySet().stream().filter(e -> e.getKey().form() == DUST)
                .mapToInt(e -> (e.getValue() + 63) / 64).sum());
    }

    @Test void tenTriniumBatchesSupplyOneResidualRunWithIndependentTraceRolls() {
        var trinium = CATALOG.find(VACUUM_DRYER, "trinium_compound");
        assertNull(Reactions.standalone().find(VACUUM_DRYER, "trinium_compound"));
        assertEquals(14900, trinium.route().coil().kelvin());
        assertEquals(7864320, trinium.route().cost().euPerTick());
        assertEquals(2400, trinium.route().cost().ticks());
        assertEquals(Map.of(Species.stream(PackFixture.id(PackReagent.TRINIUM_COMPOUND_FRONT), LIQUID), 1000),
                trinium.batch().inputs());
        var liquor = Species.stream("gregtech_chemistry:residual_triniite_solution", LIQUID);
        var products = trinium.batch().outputs();
        assertEquals(2000, products.get(WATER));
        assertEquals(200, products.get(liquor));
        assertFalse(products.containsKey(RED_MUD));
        var residue = CATALOG.find(DEHYDRATOR, liquor.path()).batch();
        assertEquals(Map.of(liquor, 10 * products.get(liquor)), residue.inputs());
        assertEquals(2, residue.rolls().size());
        var first = residue.rolls().getFirst();
        var second = residue.rolls().getLast();
        assertEquals("gtceu:naquadria", first.product().id());
        assertEquals(2, first.count());
        assertEquals(4800, first.chance());
        assertEquals("gtceu:enriched_naquadah", second.product().id());
        assertEquals(1, second.count());
        assertEquals(5200, second.chance());
    }

    @Test void twoCondensationsCollectWaterAndLeaveTheirToolsIntact() {
        var shared = Reactions.standalone();
        var ether = shared.find(DEHYDRATOR, "diethyl_ether");
        assertEquals(Map.of(OrganicSpecies.ETHANOL, 2000), ether.batch().inputs());
        assertEquals(1, ether.route().circuit());
        assertEquals(List.of(SULFURIC_ACID.amount(1000)), ether.catalysts());
        assertEquals(1000, ether.equation().outputs().get(WATER));
        assertEquals(144, shared.find(DEHYDRATOR, "polyimide").equation().outputs().get(WATER));
        assertNull(shared.find(DEHYDRATOR, "graphene_iron_plate"));
        var plate = CATALOG.find(DEHYDRATOR, "graphene_iron_plate");
        assertEquals(List.of(Species.stream("gtceu:yttrium_barium_cuprate", LONG_ROD).amount(1)), plate.catalysts());
        assertEquals(6, plate.batch().outputs().get(SALT.grade(SALT.id(), GEM, 2)));
    }
}
