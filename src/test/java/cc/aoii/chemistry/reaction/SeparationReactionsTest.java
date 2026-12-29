// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.combine;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.HANDWRITTEN;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class SeparationReactionsTest {
    private static Equation equation(Equipment machine, String path) {
        var plan = CATALOG.find(machine, path);
        assertNotNull(plan, machine + "/" + path);
        return plan.equation();
    }

    @Test
    void separationPlansMustFitTheReceivingMachine() {
        var salt = CATALOG.find(EVAPORATOR, "salt_crystals");
        var wet = CATALOG.find(SIFTER, "diluted_monazite_slurry3");
        assertEquals(2, salt.batch().outputs().size());
        assertEquals(1, wet.batch().inputs().size());
        assertThrows(IllegalArgumentException.class, () -> new ReactionCatalog.Plan(salt.reaction(), salt.method(),
                salt.batch(), Group.BASE.run(FILTER_PRESS, "missing_second_tank", 40, 16)));
        assertThrows(IllegalArgumentException.class, () -> new ReactionCatalog.Plan(wet.reaction(), wet.method(),
                wet.batch(), Group.RARE_EARTH.run(THERMAL_CENTRIFUGE, "no_wet_inlet", 400, 120)));
        var powder = CATALOG.find(FILTER_PRESS, "salt_crystals");
        assertThrows(IllegalArgumentException.class, () -> new ReactionCatalog.Plan(powder.reaction(), powder.method(),
                powder.batch(), Group.BRINE.run(EVAPORATION_PLANT, "no_solid_outlet", 600, 30)));
    }

    @Test
    void pressingCrystalsReturnsOneUnchangedBucketOfMotherLiquor() {
        var nitrate = Species.of("gregtech_chemistry:sodium_nitrate", DUST, 5, "NaNO3");
        for (var mineral : List.of(SALT, nitrate)) {
            String id = mineral.id().split(":")[1];
            var mix = equation(MIXER, mineral == SALT ? "salt_water" : "sodium_nitrate_solution");
            var liquid = mix.outputs().keySet().iterator().next();
            var concentrate = equation(EVAPORATOR, id + "_crystals");
            var press = equation(FILTER_PRESS, id + "_crystals");
            assertEquals(Map.of(liquid, 2000), concentrate.inputs());
            var slurry = Species.solution("gregtech_chemistry:" + id + "_crystal_slurry", 1000, mineral, liquid);
            assertEquals(Map.of(slurry, 1000, DISTILLED_WATER, 1000), concentrate.outputs());
            assertEquals(Map.of(slurry, 1000), press.inputs());
            assertEquals(Map.of(mineral, mineral.units(), liquid, 1000), press.outputs());
            var net = combine(concentrate, press);
            assertEquals(Map.of(liquid, 1000), net.inputs());
            assertEquals(Map.of(mineral, mineral.units(), DISTILLED_WATER, 1000), net.outputs());
            assertEquals(Equation.balance(List.of(WATER), List.of(DISTILLED_WATER)), combine(mix, net));
        }
    }

    @Test
    void precipitationRecoversOrdinaryCarbonateAndTheMatchingSodiumSalt() {
        var carbonate = CALCITE.grade("gtceu:calcium_carbonate", DUST, 5);
        var caustic = Species.solution("gregtech_chemistry:sodium_hydroxide_solution", 1000, SODIUM_HYDROXIDE, WATER);
        var kiln = equation(RETORT, "quicklime_from_calcium_carbonate");
        assertEquals(Map.of(carbonate, 5), kiln.inputs());
        for (var calcium : List.of(CALCIUM_CHLORIDE, CALCIUM_HYDROXIDE)) {
            var name = calcium == CALCIUM_CHLORIDE ? "calcium_carbonate" : "causticizing";
            var mix = CATALOG.find(MIXER, name + "_slurry");
            var press = equation(FILTER_PRESS, name);
            assertEquals(8, mix.route().circuit());
            assertEquals(mix.equation().outputs(), press.inputs());
            var net = combine(mix.equation(), press);
            assertEquals(Map.of(calcium, 3, SODA_ASH, 6, WATER, 2000), net.inputs());
            var solution = calcium == CALCIUM_CHLORIDE ? SALT_WATER : caustic;
            assertEquals(Map.of(carbonate, 5, solution, 2000), net.outputs());
            assertEquals(Map.of(QUICKLIME, 2, CARBON_DIOXIDE, 1000, solution, 2000), combine(net, kiln).outputs());
        }
        var recycle = combine(equation(MIXER, "causticizing_slurry"), equation(FILTER_PRESS, "causticizing"),
                kiln, equation(REACTOR, "calcium_hydroxide"), equation(EVAPORATOR, "caustic_soda").times(2));
        assertEquals(Map.of(SODA_ASH, 6, WATER, 3000), recycle.inputs());
        assertEquals(Map.of(SODIUM_HYDROXIDE, 6, CARBON_DIOXIDE, 1000, DISTILLED_WATER, 2000), recycle.outputs());
    }

    @Test
    void recoveryCollectsOnlyTheWaterLostByDrying() {
        var routes = Map.of("sodiumhydroxidesolution", "caustic_soda", "boron_trioxide_dust", "boron_trioxide",
                "phthalic_anhydride_dust", "phthalic_anhydride");
        routes.forEach((dry, capture) -> {
            var dryer = equation(DEHYDRATOR, dry);
            var condenser = equation(EVAPORATOR, capture);
            int water = capture.equals("boron_trioxide") ? 3000 : 1000;
            assertEquals(Map.of(DISTILLED_WATER, water), dryer.losses());
            assertEquals(dryer, condenser.discard(DISTILLED_WATER, water));
        });
        var salt = combine(equation(EVAPORATOR, "salt_crystals"), equation(FILTER_PRESS, "salt_crystals"));
        assertEquals(equation(DEHYDRATOR, "salt_dust"), salt.discard(DISTILLED_WATER, 1000));
    }

    @Test
    void fluorideRecoveryRecyclesAllAmmoniaAndDissolutionWater() {
        var filter = equation(FILTER_PRESS, "stone_residue");
        assertEquals(equation(CENTRIFUGE, "stone_dust_residue_output"), filter);
        assertFalse(filter.assayNote().isBlank());
        var net = combine(equation(DISTILLATION, "dilute_hexafluorosilicic_acid"),
                equation(REACTOR, "ammonium_fluoride_output"),
                equation(CENTRIFUGE, "ammonium_bifluoride_output").times(3),
                equation(MIXER, "ammonium_bifluoride_soluition_output").times(3),
                equation(CENTRIFUGE, "ammonium_bifluoride_solution").times(3));
        var hf = Species.of("gtceu:hydrofluoric_acid", LIQUID, 1000, "HF");
        var silica = Species.of("gtceu:silicon_dioxide", DUST, 3, "SiO2");
        assertEquals(1, net.inputs().size());
        net.inputs().forEach((feed, amount) -> assertEquals(filter.outputs().get(feed), amount));
        assertEquals(Map.of(silica, 3, hf, 6000), net.outputs());
        assertEquals(equation(MIXER, "dilute_hydrofluoric_acid"),
                equation(DISTILLATION, "hydrofluoric_acid_output").reverse());
    }

    @Test
    void fractionalDistillationRetainsItsOriginalYieldsAndSlotOrder() {
        var tower = equation(DISTILLATION, "distill_water_large");
        assertEquals(Map.of(WATER, 576), tower.inputs());
        assertEquals(Map.of(DISTILLED_WATER, 520), tower.outputs());
        assertEquals(Map.of(DISTILLED_WATER, 56), tower.losses());
        var still = CATALOG.find(DISTILLERY, "distill_water_small");
        assertEquals(5, still.route().circuit());
        assertEquals(Map.of(WATER, 5), still.equation().inputs());
        assertEquals(Map.of(DISTILLED_WATER, 5), still.equation().outputs());
        var recovery = equation(DISTILLATION, "distill_dissolved_calcium_acetate");
        assertEquals(List.of("gtceu:quicklime", "gtceu:acetone", "gtceu:carbon_dioxide", "gtceu:water"),
                recovery.outputs().keySet().stream().map(Species::id).toList());
        var full = equation(DISTILLATION, "distill_acetone");
        var sample = equation(FLUID_HEATER, "ethenone");
        var methane = Species.of("gtceu:methane", GAS, 1000, "CH4");
        assertEquals(full.discard(methane, 1000), sample.times(10));
    }

    @Test
    void distilleryCutsKeepSolidsAndAccountForEveryUncollectedFraction() {
        checkCuts(CATALOG, 256);
        checkCuts(PackFixture.CATALOG, 265);
    }

    private static void checkCuts(ReactionCatalog catalog, int expected) {
        int cuts = 0;
        for (var tower : catalog.routes(DISTILLATION)) {
            var whole = tower.batch();
            var fluids = whole.outputs().keySet().stream().filter(s -> !s.form().solid()).toList();
            var options = tower.distilleryCuts();
            if (tower.route().conditions().towerOnly()) {
                assertTrue(options.isEmpty(), tower.route().path());
                continue;
            }
            assertEquals(fluids.size(), options.size());
            for (var cut : options) {
                cuts++;
                assertEquals(fluids.get(cut.circuit() - 1), cut.fluid());
                assertEquals(whole.inputs(), cut.batch().inputs());
                assertEquals(whole.rolls(), cut.batch().rolls());
                whole.outputs().forEach((stream, amount) -> {
                    boolean kept = stream.equals(cut.fluid()) || stream.form().solid();
                    int lost = whole.losses().getOrDefault(stream, 0) + (kept ? 0 : amount);
                    assertEquals(kept ? amount : 0, cut.batch().outputs().getOrDefault(stream, 0));
                    assertEquals(lost, cut.batch().losses().getOrDefault(stream, 0));
                });
            }
        }
        assertEquals(expected, cuts);
    }

    @Test
    void singleCutsCarryTheirOwnSolidsAndLosses() {
        var acetate = CATALOG.find(DISTILLATION, "distill_dissolved_calcium_acetate").distilleryCuts();
        assertEquals(2, acetate.get(1).circuit());
        assertEquals(Map.of(QUICKLIME, 2, CARBON_DIOXIDE, 1000), acetate.get(1).batch().outputs());
        assertEquals(56, CATALOG.find(DISTILLATION, "distill_water_large")
                .distilleryCuts().getFirst().batch().losses().get(DISTILLED_WATER));
        assertTrue(CATALOG.find(DISTILLERY, "distill_water_small").distilleryCuts().isEmpty());
    }

    @Test
    void onlySelectedGasesNeedCompressionBeforeLiquefaction() {
        for (String gas : List.of("hydrogen", "nitrogen", "oxygen")) {
            var compressor = equation(GAS_COMPRESSOR, "high_pressure_" + gas);
            var freezer = CATALOG.find(VACUUM_FREEZER, "liquid_" + gas);
            assertEquals(Group.COOLING, freezer.route().group());
            assertEquals(compressor.outputs(), freezer.equation().inputs());
            var stream = combine(compressor, freezer.equation());
            var input = stream.inputs().keySet().iterator().next();
            var liquid = stream.outputs().keySet().iterator().next();
            assertEquals("gtceu:" + gas, input.id());
            assertEquals(GAS, input.form());
            assertEquals(LIQUID, liquid.form());
            assertEquals(gas.equals("oxygen") ? "gtceu:oxygen" : "gregtech_chemistry:liquid_" + gas, liquid.id());
            assertEquals(Map.of(input, 1000), stream.inputs());
            assertEquals(Map.of(liquid, 1000), stream.outputs());
        }
        assertEquals(Map.of(HELIUM, 1000), equation(VACUUM_FREEZER, "liquid_helium").inputs());
        var ammonia = equation(VACUUM_FREEZER, "liquid_ammonia");
        assertEquals(Map.of(AMMONIA, 8000), ammonia.inputs());
        assertEquals(Map.of(AMMONIA.grade("gregtech_chemistry:liquid_ammonia", LIQUID, 125), 1000), ammonia.outputs());
        for (String region : List.of("air", "nether_air", "ender_air", "glacial_air", "jupiter_air")) {
            var plan = CATALOG.find(VACUUM_FREEZER, "liquid_" + region);
            assertEquals(HANDWRITTEN, plan.method());
            var air = plan.equation();
            var gas = air.inputs().keySet().iterator().next();
            var liquid = air.outputs().keySet().iterator().next();
            assertEquals(GAS, gas.form());
            assertEquals(LIQUID, liquid.form());
            assertEquals(Map.of(gas, 4000), air.inputs());
            assertEquals(Map.of(liquid, 4000), air.outputs());
            assertEquals(plan.route().group() == Group.COOLING, gas.id().equals(liquid.id()));
        }
    }
}
