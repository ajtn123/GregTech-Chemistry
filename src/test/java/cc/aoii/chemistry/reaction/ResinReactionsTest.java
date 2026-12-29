// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.POLYMERIZATION;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static org.junit.jupiter.api.Assertions.*;

class ResinReactionsTest {
    @Test void specialistProgramsFitTheTwoSolidAndThreeFluidInputsIncludingTools() {
        for (var plan : CATALOG.routes(POLYMERIZER)) {
            var route = plan.route();
            long items = plan.requirements().stream().filter(s -> s.form().solid()).count();
            long fluids = plan.requirements().size() - items;
            assertTrue(items + (route.circuit() == 0 ? 0 : 1) <= 2 && fluids <= 3, route.path());
            var products = plan.batch().outputs().keySet();
            long solids = products.stream().filter(s -> s.form().solid()).count();
            assertTrue(solids + plan.batch().rolls().size() <= 1 && products.size() - solids <= 2, route.path());
        }
    }

    @Test void allOilAlcoholPairsUseOneTinyAlkaliDustPerBatch() {
        for (var oil : List.of("seed_oil", "fish_oil")) {
            for (var alcohol : List.of(METHANOL, ETHANOL)) {
                String path = "glycerol_from_" + oil + "_" + alcohol.id().split(":")[1];
                var small = CATALOG.find(REACTOR, path);
                var big = CATALOG.find(LARGE_REACTOR, path + "_9");
                var tiny = SODIUM_HYDROXIDE.grade(SODIUM_HYDROXIDE.id(), TINY_DUST, 27);
                assertEquals(amounts(tiny.amount(1), feed(oil, LIQUID).amount(6000), alcohol.amount(1000)),
                        small.batch().inputs());
                assertEquals(amounts(SODIUM_HYDROXIDE.amount(1), feed(oil, LIQUID).amount(54000), alcohol.amount(9000)),
                        big.batch().inputs());
                assertEquals(9 * small.route().cost().ticks(), big.route().cost().ticks());
                assertEquals(30, big.route().cost().euPerTick());
                assertEquals(1000, small.batch().outputs().get(GLYCEROL));
                assertEquals(6000, small.batch().outputs().get(feed("bio_diesel", LIQUID)));
                small.batch().outputs().forEach((product, count) -> assertEquals(count * 9, big.batch().outputs().get(product)));
            }
        }
    }

    @Test void stagedAndDirectEpoxyChargesCloseTheSameWashLoop() {
        var inputs = CATALOG.find(REACTOR, "allyl_chloride").equation();
        var stage = CATALOG.find(REACTOR, "epichlorohydrin_from_allyl_chloride").equation();
        var hypo = CATALOG.find(LARGE_REACTOR, "epichlorohydrin_shortcut_hypochlorous");
        var water = CATALOG.find(LARGE_REACTOR, "epichlorohydrin_shortcut_water");
        assertEquals(Equation.combine(inputs, stage), hypo.equation());
        assertEquals(24, hypo.route().circuit());
        assertEquals(23, water.route().circuit());
        assertEquals(amounts(SODIUM_HYDROXIDE.amount(3), CHLORINE.amount(4000), PROPENE.amount(1000),
                WATER.amount(1000)), water.batch().inputs());
        assertEquals(amounts(EPICHLOROHYDRIN.amount(1000), HYDROCHLORIC_ACID.amount(2000),
                SALT_WATER.amount(1000)), water.batch().outputs());

        var bisphenol = CATALOG.find(REACTOR, "bisphenol_a").equation();
        var wash = CATALOG.find(DISTILLATION, "distill_dilute_hcl").equation();
        var net = Equation.combine(bisphenol, wash);
        assertEquals(amounts(ACETONE.amount(1000), PHENOL.amount(2000)), net.inputs());
        assertEquals(amounts(BISPHENOL_A.amount(1000), WATER.amount(1000)), net.outputs());
        var step = CATALOG.find(REACTOR, "epoxy_from_bisphenol_a").batch();
        assertSame(step, CATALOG.find(POLYMERIZER, "epoxy_from_bisphenol_a").batch());
        var shortcut = CATALOG.find(LARGE_REACTOR, "epoxy_shortcut").batch();
        assertEquals(2000, shortcut.outputs().get(DILUTED_HCL));
        step.outputs().forEach((s, n) -> assertEquals(n, shortcut.outputs().get(s)));
        step.inputs().forEach((s, n) -> {
            if (!s.equals(BISPHENOL_A)) assertEquals(n, shortcut.inputs().get(s));
        });
        bisphenol.inputs().forEach((s, n) -> assertEquals(n, shortcut.inputs().get(s)));
    }

    @Test void curedRubberKeepsAtmosphereAndEquipmentYields() {
        var raw = feed("raw_rubber", DUST);
        assertEquals(1, CATALOG.find(REACTOR, "raw_rubber_from_air").batch().outputs().get(raw));
        assertEquals(3, CATALOG.find(REACTOR, "raw_rubber_from_oxygen").batch().outputs().get(raw));
        assertEquals(9, CATALOG.find(POLYMERIZER, "raw_rubber_from_oxygen").batch().outputs().get(raw));
        var bulk = CATALOG.find(POLYMERIZER, "raw_rubber_from_tetrachloride_oxygen");
        assertEquals(45, bulk.batch().outputs().get(raw));
        assertEquals(50, bulk.batch().inputs().get(TITANIUM_TETRACHLORIDE));
        var sbr = CATALOG.find(REACTOR, "raw_sbr_from_oxygen");
        assertEquals(41, sbr.batch().outputs().get(feed("raw_styrene_butadiene_rubber", DUST)));
        var industrial = CATALOG.find(POLYMERIZER, "raw_sbr_from_oxygen");
        assertSame(sbr.batch(), industrial.batch());
        assertEquals(3, industrial.route().circuit());
        var cured = CATALOG.find(REACTOR, "rubber");
        assertEquals(amounts(raw.amount(9), SULFUR.amount(1)), cured.batch().inputs());
        assertEquals(1296, cured.batch().outputs().get(feed("rubber", LIQUID)));
    }

    @Test void tinyAdditivesAreExpendedWhileAllNineBatchesGiveTheSameProducts() {
        for (var name : List.of("dichlorobenzidine", "phthalic_acid_from_dimethylbenzene",
                "phthalic_acid_from_naphthalene")) {
            var small = CATALOG.find(name.equals("dichlorobenzidine") ? REACTOR : LARGE_REACTOR, name);
            var large = CATALOG.find(LARGE_REACTOR, name + "_9");
            var solid = small.batch().inputs().keySet().stream().filter(s -> s.form().solid()).findFirst().orElseThrow();
            assertEquals(TINY_DUST, solid.form());
            var dust = solid.grade(solid.id(), DUST, solid.units() / 9);
            assertEquals(1, small.batch().losses().get(solid));
            assertEquals(1, large.batch().losses().get(dust));
            assertTrue(small.catalysts().isEmpty());
            assertEquals(9 * small.route().cost().ticks(), large.route().cost().ticks());
            small.batch().inputs().forEach((s, n) -> {
                if (!s.form().solid()) assertEquals(n * 9, large.batch().inputs().get(s));
            });
            small.batch().outputs().forEach((s, n) -> assertEquals(n * 9, large.batch().outputs().get(s)));
            assertThrows(IllegalArgumentException.class, small.equation()::reverse);
        }
        assertEquals(10000, CATALOG.find(REACTOR, "dichlorobenzidine").batch().inputs().get(HYDROGEN));
        assertEquals(6000, CATALOG.find(LARGE_REACTOR, "phthalic_acid_from_dimethylbenzene").batch().inputs().get(OXYGEN));
        assertEquals(6500, CATALOG.find(LARGE_REACTOR, "phthalic_acid_from_naphthalene").batch().inputs().get(OXYGEN));
    }

    @Test void acidAndWaterForTheNylonAndPolybenzimidazoleLinesAreAccountedFor() {
        var ester = CATALOG.find(LARGE_REACTOR, "diphenyl_isophtalate").equation();
        var wash = CATALOG.find(DISTILLATION, "distill_dilute_sulfuric").equation();
        var net = Equation.combine(ester, wash.times(2));
        assertEquals(amounts(PHENOL.amount(2000), PHTHALIC_ACID.amount(1000)), net.inputs());
        assertEquals(2000, net.outputs().get(WATER));
        assertEquals(1500, CATALOG.find(REACTOR, "nitrochlorobenzene").batch().outputs().get(DILUTED_SULFURIC));
        var lactam = CATALOG.find(REACTOR, "caprolactam").equation();
        assertEquals(500, lactam.inputs().get(WATER));
        assertEquals(1500, lactam.outputs().get(DILUTED_SULFURIC));
        var recovered = Equation.combine(lactam.times(2), wash);
        assertTrue(recovered.inputs().keySet().stream().allMatch(s -> s.form().solid()));
        assertTrue(recovered.outputs().keySet().stream().allMatch(s -> s.form().solid()));
        assertEquals(dust("nickel", 1, "Ni").amount(1), CATALOG.find(REACTOR, "cyclohexane").catalysts().getFirst());
        assertEquals(dust("zinc", 1, "Zn").amount(1), CATALOG.find(LARGE_REACTOR, "diaminobenzidine").catalysts().getFirst());
    }

    @Test void sharedChargesRetainDifferentMachineGates() {
        var furnace = CATALOG.find(BLAST_FURNACE, "polycaprolactam");
        var specialist = CATALOG.find(POLYMERIZER, "polycaprolactam");
        assertSame(furnace.batch(), specialist.batch());
        assertEquals(533, furnace.route().coil().kelvin());
        assertEquals(0, specialist.route().coil().kelvin());
        assertEquals(3 * furnace.route().cost().ticks(), specialist.route().cost().ticks());
        var conventional = CATALOG.find(REACTOR, "polybenzimidazole");
        assertFalse(conventional.route().conditions().cleanroom());
        assertSame(conventional.batch(), CATALOG.find(POLYMERIZER, "polybenzimidazole").batch());
        var clean = CATALOG.group(POLYMERIZATION).stream().filter(p -> p.route().conditions().cleanroom())
                .map(p -> p.route().path()).collect(Collectors.toSet());
        assertEquals(Set.of("pre_zylon_dust", "polyetheretherketone", "polyurethaneresin", "paa",
                "polybenzimidazole", "sodium_fluoride_dust"), clean);
        assertEquals(8, CATALOG.find(POLYMERIZER, "sdbhic_resin_dust").route().circuit());
    }
}
