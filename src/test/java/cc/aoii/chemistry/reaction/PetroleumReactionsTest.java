// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static org.junit.jupiter.api.Assertions.*;

class PetroleumReactionsTest {
    @Test void differentOilGradesKeepTheirOrderedPrimaryCutsAndSpecialistRoutes() {
        var oil = CATALOG.find(DISTILLATION, "distill_oil");
        assertEquals(Map.of(OIL, 50), oil.batch().inputs());
        assertEquals(List.of(SOUR_HEAVY, SOUR_LIGHT, SOUR_NAPHTHA, SOUR_GAS),
                oil.distilleryCuts().stream().map(ReactionCatalog.DistilleryCut::fluid).toList());
        assertEquals(List.of(15, 50, 20, 60), List.copyOf(oil.batch().outputs().values()));
        var plant = CATALOG.routes(PETROCHEMICAL_PLANT);
        assertEquals(8, plant.size());
        for (var feed : List.of(OIL, RAW_OIL, HEAVY_OIL, LIGHT_OIL)) {
            for (var service : List.of(STEAM, HYDROGEN)) {
                var routes = plant.stream().filter(p -> p.batch().inputs().equals(Map.of(feed, 1000, service, 1000))).toList();
                assertEquals(1, routes.size());
                var run = routes.getFirst();
                assertEquals(service == STEAM ? 12 : 9, run.batch().outputs().size());
                assertEquals(service == STEAM ? 200 : 600, run.route().cost().ticks());
                assertEquals(1920, run.route().cost().euPerTick());
            }
        }
    }

    @Test void sulfurRecoveryOffersOneHydrogenRouteAndOneDirectRoutePerFeed() {
        assertEquals(5, CATALOG.routes(DESULFURIZER).size());
        for (var direct : CATALOG.routes(DESULFURIZER)) {
            var feed = direct.batch().inputs().keySet().iterator().next();
            var wet = CATALOG.routes(REACTOR).stream()
                    .filter(plan -> plan.batch().inputs().containsKey(feed) && plan.batch().inputs().containsKey(HYDROGEN))
                    .toList();
            assertEquals(1, wet.size());
            var reaction = wet.getFirst();
            var batch = reaction.batch();
            assertEquals(1, direct.batch().outputs().get(SULFUR));
            assertEquals(feed == NATURAL_GAS ? Group.BASE : Group.CHEMICAL_REACTIONS, reaction.route().group());
            int gas = batch.outputs().get(HYDROGEN_SULFIDE);
            assertEquals(feed == NATURAL_GAS ? 1000 : 480, gas);
            assertEquals(batch.inputs().get(HYDROGEN), 2 * (gas + batch.losses().getOrDefault(HYDROGEN_SULFIDE, 0)));
            var product = direct.batch().outputs().keySet().stream().filter(s -> s != SULFUR).findFirst().orElseThrow();
            assertEquals(batch.inputs().get(feed), batch.outputs().get(product));
            assertEquals(direct.batch().inputs().get(feed), direct.batch().outputs().get(product));
        }
    }

    @Test void thirtyCrackerProductsHaveLowerYieldReactorOptionsAndARealDownstreamTower() {
        int count = 0;
        int cuts = 0;
        for (var process : CATALOG.routes(CRACKER)) {
            if (!process.reaction().startsWith("cracking/")) continue;
            count++;
            var route = process.route();
            var industrial = process.batch();
            var reactor = CATALOG.find(REACTOR, route.path());
            assertEquals(route.circuit(), reactor.route().circuit());
            var small = reactor.batch();
            var product = industrial.outputs().keySet().iterator().next();
            assertEquals(1000, industrial.outputs().get(product));
            int volume = small.outputs().get(product) * 2;
            assertEquals(volume / 2, small.losses().get(product));
            industrial.inputs().forEach((species, amount) ->
                    assertEquals(amount * volume, small.inputs().get(species) * 1000));
            var tower = CATALOG.find(DISTILLATION, "distill_" + product.path());
            assertTrue(tower.batch().inputs().containsKey(product));
            cuts += tower.distilleryCuts().size();
        }
        assertEquals(30, count);
        assertEquals(149, cuts);
        assertEquals(4, CATALOG.routes(STEAM_CRACKER).size());
        for (var plant : CATALOG.routes(STEAM_CRACKER)) {
            var feed = plant.batch().inputs().keySet().iterator().next();
            assertEquals(1000, plant.batch().inputs().get(feed));
            var outputs = List.copyOf(plant.batch().outputs().keySet());
            assertEquals(List.of(200, 200), List.copyOf(plant.batch().outputs().values()));
            assertEquals(List.copyOf(CATALOG.find(CRACKER, "severely_steam_crack_" + feed.path())
                    .batch().outputs().keySet()).getFirst(), outputs.getFirst());
            assertTrue(outputs.getLast().path().startsWith("lightly_steam_cracked_"));
        }
    }

    @Test void exactFractionalCarbonIsRetainedOnEveryStill() {
        var tower = CATALOG.find(DISTILLATION, "distill_lightly_steam_cracked_naphtha");
        var roll = tower.batch().rolls().getFirst();
        assertEquals(CARBON, roll.product());
        assertEquals(1111, roll.chance());
        assertEquals(9999, roll.maxChance());
        assertTrue(tower.distilleryCuts().stream().allMatch(cut -> cut.batch().rolls().equals(List.of(roll))));
        assertEquals(Recovery.roll(CARBON, 1, 2500), Recovery.fraction(CARBON, 1, 1, 4));
        assertThrows(IllegalArgumentException.class, () -> Recovery.fraction(CARBON, 1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> Recovery.fraction(CARBON, 1, 1, 10001));
        assertThrows(IllegalArgumentException.class, () -> Recovery.fraction(CARBON, 1, 3, 3));
        assertEquals(1, CATALOG.find(DISTILLATION, "distill_steam_cracked_ethylene").batch().outputs().get(CARBON));
    }
}
