// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.CRYSTALLIZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CRYSTALLIZATION;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class CrystalReactionsTest {
    @Test void eachSeededChargeSpendsItsSeedAndOnlyThePackGetsCrystalGrowth() {
        var plans = CATALOG.plans().stream().filter(p -> p.route().equipment() == CRYSTALLIZER).toList();
        assertEquals(16, plans.size());
        int seeded = 0;
        for (var plan : plans) {
            var route = plan.route();
            assertEquals(CRYSTALLIZATION, route.group());
            assertNull(Reactions.standalone().find(CRYSTALLIZER, route.path()));
            var batch = assertInstanceOf(Formulation.class, plan.batch());
            assertEquals(1, batch.outputs().size());
            int yield = route.path().equals("soul_crystal") ? 4 : 1;
            assertEquals(yield, batch.outputs().values().iterator().next());
            assertEquals(4 * yield, batch.times(4).outputs().values().iterator().next());
            var seeds = batch.inputs().keySet().stream().filter(s -> s.form() == CRYSTAL_SEED).toList();
            if (seeds.isEmpty()) {
                assertEquals(ReactionCatalog.Room.CLEAN, route.conditions().room());
                continue;
            }
            seeded++;
            assertEquals(1, seeds.size());
            assertEquals(1, batch.inputs().get(seeds.getFirst()));
            assertEquals(4, batch.times(4).inputs().get(seeds.getFirst()));
        }
        assertEquals(14, seeded);
    }

    @Test void optionalItemsGateOnlySoulCrystalsAndNeverRelaxTheRoom() {
        var soul = CATALOG.find(CRYSTALLIZER, "soul_crystal");
        assertEquals(ReactionCatalog.Room.LAW, soul.route().conditions().room());
        assertEquals(11112, soul.route().coil().kelvin());
        assertEquals(List.of(Species.item("example:soul_shelf").amount(1)), soul.catalysts());
        assertEquals(1, soul.batch().inputs().get(Species.item("example:echo_grass")));
        assertEquals(Map.of(Species.stream("example:soul_crystal", GEM), 4), soul.batch().outputs());
        for (var missing : List.of(PackReagent.SOUL_SHELF, PackReagent.ECHO_GRASS)) {
            var pack = Reactions.withPackMaterials(key -> key == missing ? null : PackFixture.id(key));
            assertNull(pack.find(CRYSTALLIZER, "soul_crystal"));
            assertEquals(CATALOG.plans().size() - 1, pack.plans().size());
        }
        assertThrows(NullPointerException.class, () -> Reactions.withPackMaterials(
                key -> key == PackReagent.ELECTRON_SOURCE ? null : PackFixture.id(key)));
    }

    @Test void laterGradesAndReusablePolingToolRetainTheirInputGates() {
        var boule = CATALOG.find(CRYSTALLIZER, "periodically_poled_lithium_niobate_boule");
        assertEquals(List.of(Species.item("example:electron_source").amount(1)), boule.catalysts());
        assertEquals(9900, boule.route().coil().kelvin());
        var lepton = CATALOG.find(CRYSTALLIZER, "lepton_trap_crystal");
        assertEquals(3450000, lepton.route().cost().euPerTick());
        assertEquals(10900, lepton.route().coil().kelvin());
        var end = CATALOG.find(CRYSTALLIZER, "end_crystal");
        assertEquals(4320000, end.batch().inputs().get(Species.of("gtceu:ender_pearl", LIQUID, 1440, "BeK4N5")));
        var late = CATALOG.find(CRYSTALLIZER, "taranium_boulea");
        assertEquals(82944, late.batch().inputs().get(Species.of("example:ultra_high_purity_silicon", LIQUID, 144, "Si")));
        assertEquals(8, late.batch().inputs().get(Species.stream("example:taranium", INGOT)));
        var sic = CATALOG.find(CRYSTALLIZER, "sic_wide_bandgap_semiconductor_single_crystal");
        var ge = CATALOG.find(CRYSTALLIZER, "germanium_doped_single_crystal_silicon");
        assertEquals(1, sic.batch().inputs().get(Species.of("example:nano_scale_silicon_carbide", INGOT, 2, "SiC")));
        assertEquals(1, ge.batch().inputs().get(Species.of("gtceu:germanium", INGOT, 1, "Ge")));
        assertEquals(sic.route().cost(), ge.route().cost());
        assertEquals(8800, sic.route().coil().kelvin());
    }

    @Test void gemsUseMatchingSeedsAndKeepTheDiamondFeedSeparate() {
        var temperatures = Map.of("ruby", 2400, "sapphire", 2400, "emerald", 3400, "diamond", 5200);
        temperatures.forEach((gem, heat) -> {
            var plan = CATALOG.find(CRYSTALLIZER, gem);
            assertEquals(heat, plan.route().coil().kelvin());
            var feed = plan.batch().inputs();
            assertEquals(1, feed.get(Species.stream("gtceu:" + gem, CRYSTAL_SEED)));
            assertEquals(Map.of(Species.stream("gtceu:" + gem, ARTIFICIAL_GEM), 1), plan.batch().outputs());
            if (gem.equals("diamond")) {
                assertEquals(1, feed.get(Species.stream("gtceu:diamond", EXQUISITE_GEM)));
                assertEquals(1000, feed.get(InorganicSpecies.HELIUM));
            } else {
                assertEquals(gem.equals("emerald") ? 2500 : 4000, feed.get(InorganicSpecies.OXYGEN));
            }
        });
    }

    @Test void electronicAndUltraPureSeedsDoNotFollowTheMeltGradeAutomatically() {
        record Charge(String output, String seed, String melt, int volume, int heat, int eu) {}
        String standard = "gtceu:silicon";
        String electronic = PackFixture.id(PackReagent.ELECTRONIC_GRADE_SILICON);
        String ultra = PackFixture.id(PackReagent.ULTRA_HIGH_PURITY_SILICON);
        for (var c : List.of(new Charge("silicon_boule", standard, electronic, 4608, 1784, 120),
                new Charge("phosphorus_boule", standard, electronic, 9216, 2484, 480),
                new Charge("naquadah_boule", electronic, electronic, 20736, 5400, 1920),
                new Charge("neutronium_boule", electronic, ultra, 41472, 6484, 7680),
                new Charge("high_purity_single_crystal_silicon", ultra, ultra, 20736, 8684, 122880))) {
            boolean last = c.seed.equals(ultra);
            var plan = CATALOG.find(CRYSTALLIZER, last ? "make_" + c.output : c.output);
            assertEquals(c.heat, plan.route().coil().kelvin());
            assertEquals(c.eu, plan.route().cost().euPerTick());
            assertEquals(c.output.equals("silicon_boule") ? 1 : 0, plan.route().circuit());
            assertEquals(1, plan.batch().inputs().get(Species.stream(c.seed, CRYSTAL_SEED)));
            assertEquals(c.volume, plan.batch().inputs().get(Species.of(c.melt, LIQUID, 144, "Si")));
            assertEquals(Map.of(Species.item((last ? "example:" : "gtceu:") + c.output), 1), plan.batch().outputs());
        }
    }

    @Test void heatIsMandatoryAndTheCircuitUsesARealSlot() {
        assertThrows(IllegalArgumentException.class, () -> CRYSTALLIZATION.run(CRYSTALLIZER, "cold", 1, 1));
        var emerald = CATALOG.find(CRYSTALLIZER, "emerald");
        assertThrows(IllegalArgumentException.class, () -> new ReactionCatalog.Plan(
                emerald.reaction(), emerald.method(), emerald.batch(), emerald.route().circuit(1)));
    }
}
