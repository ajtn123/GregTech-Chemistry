// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import cc.aoii.chemistry.reaction.ReactionCatalog.Plan;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Direction.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static org.junit.jupiter.api.Assertions.*;

class InorganicReactionsTest {
    private static Plan plan(Equipment machine, String path) {
        var plan = CATALOG.find(machine, path);
        assertNotNull(plan, () -> machine + "/" + path);
        return plan;
    }

    @Test
    void solvayClosesTheLoopAndMatchesTheIntegratedBlastFurnace() {
        var lime = plan(REACTOR, "quicklime_from_calcite");
        var bicarbonate = plan(REACTOR, "sodium_bicarbonate_from_salt");
        var soda = plan(ELECTROLYZER, "soda_ash_from_bicarbonate");
        var recovery = plan(REACTOR, "calcium_chloride_from_quicklime");
        var shortcut = plan(BLAST_FURNACE, "soda_ash_from_calcite");
        assertEquals(1500, shortcut.route().coil().resolve(s -> fail(s.id())));
        var net = Equation.combine(lime.equation(), bicarbonate.equation().times(2), soda.equation(), recovery.equation());
        assertEquals(Map.of(CALCITE, 5, SALT, 4), net.inputs());
        assertEquals(Map.of(SODA_ASH, 6, CALCIUM_CHLORIDE, 3), net.outputs());
        assertEquals(net, shortcut.equation());
        assertEquals(400, bicarbonate.route().cost().ticks());
        assertEquals(480, 4 * bicarbonate.route().cost().euPerTick());
        assertEquals(Map.of(SALT, 8, CARBON_DIOXIDE, 4000, WATER, 4000, AMMONIA, 4000),
                bicarbonate.equation().times(4).inputs());
        assertEquals(Map.of(SODIUM_BICARBONATE, 24, AMMONIUM_CHLORIDE, 8), bicarbonate.equation().times(4).outputs());
        assertEquals(List.of(AMMONIUM_CHLORIDE, SODIUM_BICARBONATE),
                List.copyOf(bicarbonate.equation().outputs().keySet()));
        assertEquals(List.of(NITROGEN, HYDROGEN, OXYGEN),
                List.copyOf(plan(LARGE_REACTOR, "nitric_acid_from_elements").equation().inputs().keySet()));
    }

    @Test
    void bothCarbonatesAreReversibleButTheFurnaceIsOneWayAndStillNeedsHeat() {
        for (var machine : List.of(REACTOR, RETORT)) {
            for (var pair : List.of(List.of("quicklime_from_calcite", "calcite_from_quicklime"),
                    List.of("magnesia_from_magnesite", "magnesite_from_magnesia"))) {
                var hot = plan(machine, pair.getFirst());
                var cold = plan(machine, pair.getLast());
                assertEquals(hot.reaction(), cold.reaction());
                assertEquals(FORWARD, hot.route().direction());
                assertEquals(REVERSE, cold.route().direction());
                assertEquals(hot.equation().reverse(), cold.equation());
                assertEquals(1000, hot.equation().outputs().get(CARBON_DIOXIDE));
            }
        }
        var furnace = plan(REACTION_FURNACE, "carbon_dioxide");
        assertEquals(1255, furnace.route().coil().resolve(s -> fail(s.id())));
        assertEquals(plan(REACTOR, "magnesia_from_magnesite").equation(), furnace.equation());
        assertNull(CATALOG.find(REACTION_FURNACE, "magnesite_from_magnesia"));
        assertEquals(1, plan(REACTOR, "calcite_from_quicklime").route().circuit());
        assertEquals(1, plan(REACTOR, "calcium_hydroxide").route().circuit());
        assertEquals(2, plan(REACTOR, "soda_ash_from_carbon_dioxide").route().circuit());
    }

    @Test
    void saltWaterAndDilutionsConserveSolventAndPreserveTowerCutOrder() {
        var brine = plan(MIXER, "salt_water").equation();
        assertEquals(brine.reverse(), plan(CENTRIFUGE, "salt_water_separation").equation());
        var alkali = plan(ELECTROLYZER, "salt_water_electrolysis").equation();
        assertEquals(Map.of(SODIUM_HYDROXIDE, 3, CHLORINE, 1000, HYDROGEN, 1000), alkali.outputs());
        var hcl = plan(REACTOR, "hydrochloric_acid").equation();
        var neutralize = plan(REACTOR, "neutralize_sodium_hydroxide").equation();
        assertEquals(neutralize.reverse(), Equation.combine(brine, alkali, hcl));
        var dilute = plan(MIXER, "dilute_sulfuric").equation();
        assertEquals(Map.of(SULFURIC_ACID, 2000, WATER, 1000), dilute.inputs());
        assertEquals(Map.of(DILUTED_SULFURIC, 3000), dilute.outputs());
        var distill = plan(DISTILLATION, "distill_dilute_sulfuric").equation();
        assertEquals(dilute.reverse(), distill);
        assertEquals(List.of(SULFURIC_ACID, WATER), List.copyOf(distill.outputs().keySet()));
        assertEquals(plan(MIXER, "dilute_hcl").equation().reverse(), plan(DISTILLATION, "distill_dilute_hcl").equation());
    }

    @Test
    void pressureGradesAndHandwrittenRoutesUseTheSameCatalog() {
        assertEquals(8, CATALOG.routes(GAS_COMPRESSOR).size());
        for (var plan : CATALOG.routes(GAS_COMPRESSOR)) {
            boolean steam = plan.route().path().equals("high_pressure_steam");
            assertEquals(steam ? 120000 : 1000, plan.equation().inputs().values().iterator().next());
            assertEquals(steam ? 30000 : 1000, plan.equation().outputs().values().iterator().next());
            assertEquals(PARAMETERIZED, plan.method());
        }
        var trona = plan(ELECTROLYZER, "trona_electrolysis");
        assertEquals(HANDWRITTEN, trona.method());
        assertEquals(Map.of(TRONA, 16), trona.equation().inputs());
        assertEquals(Map.of(SODA_ASH, 6, SODIUM_BICARBONATE, 6, WATER, 2000), trona.equation().outputs());
    }

    @Test
    void compactCompressionKeepsTheGradeAndVoltageAtHalfThePlantThroughput() {
        var power = Map.of("nitrogen", 30, "oxygen", 120, "hydrogen", 480,
                "helium", 222, "neon", 222, "argon", 222, "krypton", 222);
        assertEquals(power.size(), CATALOG.routes(COMPACT_GAS_COMPRESSOR).size());
        assertNull(CATALOG.find(COMPACT_GAS_COMPRESSOR, "high_pressure_steam"));
        for (var entry : power.entrySet()) {
            var path = "high_pressure_" + entry.getKey();
            var small = plan(COMPACT_GAS_COMPRESSOR, path);
            var plant = plan(GAS_COMPRESSOR, path);
            assertEquals(plant.reaction(), small.reaction());
            assertEquals(plant.equation(), small.equation().times(4));
            assertEquals(250, small.equation().inputs().values().iterator().next());
            assertEquals(250, small.equation().outputs().values().iterator().next());
            assertEquals(entry.getValue(), small.route().cost().euPerTick());
            assertEquals(plant.route().cost().euPerTick(), small.route().cost().euPerTick());
            assertEquals(plant.route().cost().ticks(), small.route().cost().ticks() * 2);
            assertEquals(ReactionCatalog.Group.BASE, small.route().group());
            assertEquals(ReactionCatalog.Group.GAS_COMPRESSION, plant.route().group());
            assertEquals(OperatingWindow.Limit.VOLTAGE, small.route().limit(entry.getValue() - 1, null, null));
            assertEquals(OperatingWindow.Limit.NONE, small.route().limit(entry.getValue(), null, null));
        }
        var route = run(COMPACT_GAS_COMPRESSOR, "test", 15, 1);
        assertThrows(IllegalArgumentException.class, () -> route.portion(0));
        assertEquals(4, route.portion(4).circuit(2).reversed().scale().divisor());
    }

    @Test
    void formicAcidUsesTheLvFormateLineAndCannotConsumeTheSolvayFeed() {
        var monoxide = plan(REACTOR, "carbon_monoxide_from_carbon");
        var dioxide = plan(REACTOR, "carbon_dioxide_from_carbon");
        assertEquals(1, monoxide.route().circuit());
        assertEquals(2, dioxide.route().circuit());
        assertEquals(Map.of(CARBON, 1, OXYGEN, 1000), monoxide.equation().inputs());
        assertEquals(Map.of(CARBON, 1, OXYGEN, 2000), dioxide.equation().inputs());
        var formate = plan(REACTOR, "sodium_formate");
        var acid = plan(REACTOR, "formic_acid");
        assertEquals(1, acid.route().circuit());
        assertEquals(ReactionCatalog.Group.CHEMICAL_REACTIONS, acid.route().group());
        assertEquals(0, plan(REACTOR, "sodium_bicarbonate_from_salt").route().circuit());
        var net = Equation.combine(monoxide.equation().times(2), formate.equation().times(2), acid.equation());
        assertEquals(Map.of(CARBON, 2, OXYGEN, 2000, SODIUM_HYDROXIDE, 6, SULFURIC_ACID, 1000), net.inputs());
        assertEquals(Map.of(liquid("formic_acid", "CH2O2"), 2000,
                Species.of("gregtech_chemistry:sodium_sulfate", Species.Form.DUST, 7, "Na2SO4"), 7), net.outputs());
        for (var step : List.of(monoxide, formate, acid)) assertTrue(step.route().cost().euPerTick() <= 30);
    }

    @Test
    void nativeLookupHasDistinctFeedsOrCircuitsIncludingImplicitLargeReactors() {
        assertDistinctFeeds(Reactions.standalone());
        assertDistinctFeeds(Reactions.withPackMaterials("gtoceum_core:trinium_compound", "gtoceum_core:raw_aluminum"));
    }

    private static void assertDistinctFeeds(ReactionCatalog catalog) {
        record Key(Equipment machine, Set<Species> inputs, int circuit) {
            boolean acceptsSubsetOf(Key other) {
                return machine == other.machine && (circuit == 0 || circuit == other.circuit)
                        && other.inputs.containsAll(inputs);
            }
        }
        var paths = new HashMap<Key, String>();
        for (var plan : catalog.plans()) {
            var route = plan.route();
            var machines = route.equipment() == REACTOR ? List.of(REACTOR, LARGE_REACTOR) : List.of(route.equipment());
            for (var machine : machines) {
                var key = new Key(machine, plan.requirements(), route.circuit());
                // Losing one feed in an unlocked line must not start a shorter recipe with the remaining inputs.
                paths.forEach((prior, path) -> assertFalse(key.acceptsSubsetOf(prior) || prior.acceptsSubsetOf(key),
                        () -> "Overlapping feeds on " + machine + " for " + route.path() + " and " + path));
                paths.put(key, route.path());
            }
        }
    }

    @Test
    void alternatePhasesUseDifferentBindingsButAFormHasExactlyOneUnitScale() {
        var liquid = OXYGEN.grade(OXYGEN.id(), Species.Form.LIQUID, 1000);
        var change = Equation.balance(List.of(OXYGEN), List.of(liquid));
        var builder = new Builder();
        builder.add("test", PARAMETERIZED, change, run(MIXER, "condense", 1, 1),
                run(MIXER, "evaporate", 1, 1).reversed());
        var catalog = builder.build();
        assertEquals("condense", catalog.candidates(OXYGEN.id(), OXYGEN.form()).getFirst().route().path());
        assertEquals("evaporate", catalog.candidates(liquid.id(), liquid.form()).getFirst().route().path());
        assertTrue(catalog.candidates(liquid.id(), Species.Form.DUST).isEmpty());
        var conflict = OXYGEN.grade(OXYGEN.id(), OXYGEN.form(), 500);
        builder.add("conflict", PARAMETERIZED, Equation.balance(List.of(conflict), List.of(liquid)),
                run(MIXER, "conflict", 1, 1));
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    void lookupRetainsAlternativesButBlocksDuplicateIdsAndAutomaticCopies() {
        var candidates = CATALOG.candidates(MAGNESITE.id(), MAGNESITE.form());
        assertEquals(Set.of(REACTOR, REACTION_FURNACE, RETORT),
                candidates.stream().map(p -> p.route().equipment()).collect(Collectors.toSet()));
        assertEquals(CATALOG.plans(), Reactions.create().plans());
        assertThrows(UnsupportedOperationException.class, candidates::clear);
        var builder = new Builder();
        var eq = plan(REACTOR, "magnesia_from_magnesite").equation();
        var option = run(REACTOR, "a", 1, 1);
        builder.add("a", RULE, eq, option, run(REACTOR, "b", 2, 1).circuit(2));
        assertEquals(2, builder.build().candidates(MAGNESITE.id(), MAGNESITE.form()).size());
        assertThrows(IllegalArgumentException.class, () -> builder.add("a", RULE, eq, option));
        builder.add("duplicate", RULE, eq, run(LARGE_REACTOR, "a", 1, 1));
        assertThrows(IllegalArgumentException.class, builder::build);
        var sameMachine = new Builder();
        sameMachine.add("duplicate", RULE, eq, option, option);
        assertThrows(IllegalArgumentException.class, sameMachine::build);
    }
}
