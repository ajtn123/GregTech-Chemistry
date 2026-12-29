// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.machine.ChamberProgram;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.ResinColumn.*;
import static cc.aoii.chemistry.reaction.ResinColumn.Grade.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

/** Complete game charges at the listed ratings, before machine overclocking or discounts. */
class FactoryChoicesTest {
    @Test
    void firstLiningCanBeMadeEntirelyInOrdinaryReactors() {
        var monomer = new ProductionLine().run(2, REACTOR, "chloroform")
                .run(1, REACTOR, "tetrafluoroethylene_from_chloroform");
        var bulk = new ProductionLine().run(1, LARGE_REACTOR, "tetrafluoroethylene_from_methane");
        assertEquals(monomer.net, bulk.net);
        assertEquals(Map.of(CHLORINE, 12000, METHANE, 2000, HYDROFLUORIC_ACID, 4000), monomer.startup);
        assertEquals(12000, monomer.net.get(HYDROCHLORIC_ACID));
        assertEquals(1000, monomer.net.get(TETRAFLUOROETHYLENE));
        assertEquals(640, monomer.ticks);
        assertEquals(120000, monomer.eu);
        assertEquals(540, bulk.ticks);
        assertEquals(4147200, bulk.eu);
        assertEquals(240, CATALOG.find(REACTOR, "tetrafluoroethylene_from_chloroform").route().cost().euPerTick());

        var resin = feed("polytetrafluoroethylene", LIQUID);
        for (boolean oxygen : new boolean[] {false, true}) {
            var path = oxygen ? "ptfe_from_oxygen" : "ptfe_from_air";
            var gas = oxygen ? OXYGEN : PolymerReactions.AIR;
            var resinPlan = CATALOG.find(REACTOR, path);
            var route = resinPlan.route();
            assertEquals(1, route.circuit());
            var program = ChamberProgram.find(resinPlan.reaction(), "forward");
            var actual = program.preview(ChamberProgram.rating(1600), 700, 600, 32, route.cost());
            assertEquals(OperatingWindow.Limit.NONE, actual.limit());
            assertEquals(route.cost(), actual.cost());
            var first = new ProductionLine().run(2, REACTOR, "chloroform")
                    .run(1, REACTOR, "tetrafluoroethylene_from_chloroform").run(6, REACTOR, path);
            assertEquals(oxygen ? 1296 : 864, first.net.get(resin));
            assertEquals(136, first.net.get(TETRAFLUOROETHYLENE));
            assertEquals(6000, first.startup.get(gas));
            assertEquals(1600, first.ticks);
            assertEquals(148800, first.eu);
            // A second monomer batch supplies the remaining resin for twelve 144 mB ingots.
            int charges = oxygen ? 8 : 12;
            first.run(2, REACTOR, "chloroform").run(1, REACTOR, "tetrafluoroethylene_from_chloroform")
                    .run(charges - 6, REACTOR, path);
            assertEquals(12 * 144, first.net.get(resin));
            assertEquals(oxygen ? 848 : 272, first.net.get(TETRAFLUOROETHYLENE));
            assertEquals(1000 * charges, first.startup.get(gas));
            assertEquals(oxygen ? 2560 : 3200, first.ticks);
            assertEquals(oxygen ? 278400 : 297600, first.eu);
            // Carry the remainder into the next charge. 18 buckets feed exactly 125 charges.
            first.run(32, REACTOR, "chloroform").run(16, REACTOR, "tetrafluoroethylene_from_chloroform")
                    .run(125 - charges, REACTOR, path);
            assertFalse(first.net.containsKey(TETRAFLUOROETHYLENE));
            assertFalse(first.startup.containsKey(TETRAFLUOROETHYLENE));
            assertFalse(first.startup.containsKey(CHLOROFORM));
            assertEquals(oxygen ? 27000 : 18000, first.net.get(resin));
            assertEquals(31520, first.ticks);
            assertEquals(2760000, first.eu);
        }
    }

    @Test
    void compareRocketFuelFinishingAtEqualVolumesBeforeUpstreamCosts() {
        record GradeCost(String id, int volume, int mixCharges, int mixTicks, int mixEU,
                         int coil, int refineryTicks, int refineryEU) {}
        var catalog = PackFixture.CATALOG;
        for (var cost : new GradeCost[] {
                new GradeCost("rocket_fuel", 36000, 12, 720, 11520, 5200, 1600, 3072000),
                new GradeCost("rocket_fuel_rp_1", 4000, 4, 64, 122880, 6300, 1200, 2304000),
                new GradeCost("dense_hydrazine_fuel_mixture", 8000, 8, 2560, 614400, 7400, 800, 1536000),
                new GradeCost("rocket_fuel_cn3h7o3", 4000, 4, 800, 1536000, 8200, 1200, 9216000),
                new GradeCost("rocket_fuel_h8n4c2o4", 12000, 12, 5760, 11059200, 9000, 2000, 15360000),
                new GradeCost("cryo_fuel", 8000, 8, 2560, 19660800, 11800, 6400, 196608000)}) {
            String mixer = cost.id().equals("rocket_fuel") ? "rocket_fuel_from_oxygen" : cost.id();
            var mixed = new ProductionLine(catalog).run(cost.mixCharges(), MIXER, mixer);
            var refined = new ProductionLine(catalog).run(1, FUEL_REFINERY, cost.id());
            var plan = catalog.find(FUEL_REFINERY, cost.id());
            var fuel = plan.batch().outputs().keySet().iterator().next();
            assertEquals(cost.id(), fuel.path());
            assertEquals(cost.volume(), mixed.net.get(fuel));
            assertEquals(cost.volume(), refined.net.get(fuel));
            assertNotEquals(mixed.startup, refined.startup);
            assertEquals(cost.mixTicks(), mixed.ticks);
            assertEquals(cost.mixEU(), mixed.eu);
            assertEquals(cost.coil(), plan.route().coil().kelvin());
            assertEquals(cost.refineryTicks(), refined.ticks);
            assertEquals(cost.refineryEU(), refined.eu);
        }

        var stellar = new ProductionLine(catalog).run(8, MIXER, "rocket_fuel_cn3h7o3")
                .run(12, MIXER, "dense_hydrazine_fuel_mixture").run(4, MIXER, "rocket_fuel_rp_1")
                .run(1, FUEL_REFINERY, "stellar_energy_rocket_fuel");
        var fuel = Species.stream(PackFixture.id(PackReagent.STELLAR_ENERGY_ROCKET_FUEL), LIQUID);
        assertEquals(40000, stellar.net.get(fuel));
        assertEquals(12704, stellar.ticks);
        assertEquals(59412480, stellar.eu);
        for (var path : new String[] {"rocket_fuel_cn3h7o3", "dense_hydrazine_fuel_mixture", "rocket_fuel_rp_1"}) {
            var intermediate = Species.stream("gregtech_chemistry:" + path, LIQUID);
            assertFalse(stellar.net.containsKey(intermediate));
            assertFalse(stellar.startup.containsKey(intermediate));
        }
    }

    private static ProductionLine capture(ProductionLine line, ResinColumn column, Grade grade) {
        return line.run(1, LARGE_REACTOR, column.capturePath(grade))
                .run(1, ELECTROLYZER, column.regenerationPath());
    }

    @Test
    void compareSelectiveReuseAndBulkRecoveryFromOneConcentratedCharge() {
        var same = new ProductionLine();
        for (var grade : Grade.values()) capture(same, NEODYMIUM, grade);
        assertEquals(Map.of(CONCENTRATED.solution(), 1000, NEODYMIUM.fresh(), 1000), same.startup);
        assertEquals(Map.of(CONCENTRATED.solution(), -1000, NEODYMIUM.metal(), 3, CHLORINE, 9000), same.net);
        assertEquals(720, same.ticks);
        assertEquals(243302400, same.eu);

        var mixed = capture(new ProductionLine(), NEODYMIUM, CONCENTRATED);
        capture(mixed, SAMARIUM, ENRICHED);
        capture(mixed, EUROPIUM, DILUTED);
        assertEquals(Map.of(CONCENTRATED.solution(), 1000, NEODYMIUM.fresh(), 1000,
                SAMARIUM.fresh(), 1000, EUROPIUM.fresh(), 1000), mixed.startup);
        assertEquals(Map.of(CONCENTRATED.solution(), -1000, NEODYMIUM.metal(), 1, SAMARIUM.metal(), 1,
                EUROPIUM.metal(), 1, CHLORINE, 9000), mixed.net);
        assertEquals(same.ticks, mixed.ticks);
        assertEquals(same.eu, mixed.eu);

        var bulk = capture(new ProductionLine(), NEODYMIUM, CONCENTRATED)
                .run(1, RARE_EARTH_CENTRIFUGE, "samarium_chloride_concentrate_solution69")
                .run(1, RARE_EARTH_CENTRIFUGE, "samarium_chloride_concentrate_solution70");
        assertEquals(same.startup, bulk.startup);
        assertEquals(1, bulk.net.get(NEODYMIUM.metal()));
        assertEquals(3000, bulk.net.get(CHLORINE));
        assertEquals(1000, bulk.net.get(RareEarthReactions.solution("red_mud")));
        for (var column : ResinColumn.values()) {
            var oxide = column.oxide();
            assertEquals(2, bulk.net.get(oxide.grade(oxide.id(), SMALL_DUST, 4 * oxide.units())));
        }
        assertEquals(21, bulk.net.size());
        assertEquals(160, bulk.ticks);
        assertEquals(41779200, bulk.eu);
    }

    @Test
    void compareTriniumRoutesAtEqualOreThroughBothMixerCharges() {
        var catalog = PackFixture.CATALOG;
        var ore = TriniumReactions.compound(PackFixture.id(PackReagent.TRINIUM_COMPOUND));
        var direct = new ProductionLine(catalog).run(2, ELECTROLYZER, "trinium_compound_dust");
        assertEquals(Map.of(ore, 28), direct.startup);
        assertEquals(6, direct.net.get(dust("trinium", 1, "Ke")));
        assertEquals(6, direct.net.get(dust("actinium", 1, "Ac")));
        assertEquals(8, direct.net.get(dust("selenium", 1, "Se")));
        assertEquals(8, direct.net.get(dust("astatine", 1, "At")));
        assertEquals(1120, direct.ticks);
        assertEquals(35232153600L, direct.eu);

        var wet = new ProductionLine(catalog).run(1, REACTION_FURNACE, "trinium_compound_dust")
                .run(2, REACTOR, "nitrated_triniite_compound_solution")
                .run(1, MIXER, "actinium_trinium_hydroxides_dust").run(2, MIXER, "trinium_compound_front");
        assertEquals(28, wet.startup.get(ore));
        assertEquals(8, wet.net.get(dust("astatine", 1, "At")));
        assertEquals(24, wet.net.get(IndustrialSalts.salt("selenium_oxide", 3, "SeO2")));
        assertEquals(1, wet.net.get(Species.item(PackFixture.id(PackReagent.SATURATED_FULLERENE_SIEVING_MATRIX))));
        assertEquals(6000, wet.net.get(Species.stream(PackFixture.id(PackReagent.TRINIUM_COMPOUND_FRONT), LIQUID)));
        assertFalse(wet.net.containsKey(TriniumReactions.RESIDUAL));
        assertFalse(wet.net.containsKey(TriniumReactions.HYDROXIDES));
        assertFalse(wet.startup.keySet().stream().anyMatch(s -> s.path().contains("solution")));
        assertEquals(2455, wet.ticks);
        assertEquals(87427200, wet.eu);
    }
}
