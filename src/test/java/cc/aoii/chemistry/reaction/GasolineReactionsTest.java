// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.FUEL_REFINING;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static org.junit.jupiter.api.Assertions.*;

class GasolineReactionsTest {
    private static final Species RAW = feed("raw_gasoline", LIQUID);
    private static final Species STANDARD = feed("gasoline", LIQUID);
    private static final Species PREMIUM = feed("high_octane_gasoline", LIQUID);
    private static final Species NITROUS = gas("nitrous_oxide", "N2O");
    private static final Species ETHER = liquid("ethyl_tertbutyl_ether", "C6H14O");

    @Test
    void bothCircuit24BlendsRequireTheLargeReactor() {
        var routes = List.of(BASE.run(LARGE_REACTOR, "raw_gasoline", 100, 480).circuit(24),
                BASE.run(REACTOR, "gasoline", 10, 480),
                BASE.run(REACTOR, "nitrous_oxide", 100, 30).circuit(4),
                BASE.run(REACTOR, "ethyl_tert_butyl_ether", 400, 480),
                BASE.run(LARGE_REACTOR, "high_octane_gasoline", 50, 1920).circuit(24));
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            for (var route : routes) {
                var plan = catalog.find(route.equipment(), route.path());
                assertEquals(route, plan.route());
                assertEquals(CATALOG.find(route.equipment(), route.path()), plan);
                assertNull(catalog.find(route.equipment() == REACTOR ? LARGE_REACTOR : REACTOR, route.path()));
            }
        }
    }

    @Test
    void twoStandardChargesLeaveTwoBucketsAfterOnePremiumRun() {
        var raw = CATALOG.find(LARGE_REACTOR, "raw_gasoline").batch();
        var standard = CATALOG.find(REACTOR, "gasoline").batch();
        var premium = CATALOG.find(LARGE_REACTOR, "high_octane_gasoline").batch();
        assertEquals(Map.of(NAPHTHA, 16000, REFINERY_GAS, 2000, METHANOL, 1000, ACETONE, 1000), raw.inputs());
        assertEquals(Map.of(RAW, 20000), raw.outputs());
        assertEquals(Map.of(RAW, 10000, TOLUENE, 1000), standard.inputs());
        assertEquals(Map.of(STANDARD, 11000), standard.outputs());
        assertEquals(Map.of(STANDARD, 20000, OCTANE, 2000, NITROUS, 2000, TOLUENE, 1000, ETHER, 1000), premium.inputs());
        assertEquals(List.of(STANDARD, OCTANE, NITROUS, TOLUENE, ETHER), List.copyOf(premium.inputs().keySet()));
        assertEquals(Map.of(PREMIUM, 32000), premium.outputs());
        assertEquals(2000, 2 * standard.outputs().get(STANDARD) - premium.inputs().get(STANDARD));
        var refinery = CATALOG.find(FUEL_REFINERY, "high_octane_gasoline");
        assertEquals(FUEL_REFINING.heated(FUEL_REFINERY, PREMIUM.path(), 1200, 7680, 6800), refinery.route());
        assertEquals(Map.of(PREMIUM, 50000), refinery.batch().outputs());
    }

    @Test
    void oneEtherAndTwoOxideBatchesSupplyTheAdditivesAtTheOriginalCost() {
        var oxide = CATALOG.find(REACTOR, "nitrous_oxide");
        var ether = CATALOG.find(REACTOR, "ethyl_tert_butyl_ether");
        var additives = Equation.combine(oxide.equation().times(2), ether.equation());
        assertEquals(Map.of(NITROGEN, 4000, OXYGEN, 2000, BUTENE, 1000, ETHANOL, 1000), additives.inputs());
        assertEquals(Map.of(NITROUS, 2000, ETHER, 1000), additives.outputs());
        var raw = CATALOG.find(LARGE_REACTOR, "raw_gasoline");
        var standard = CATALOG.find(REACTOR, "gasoline");
        var premium = CATALOG.find(LARGE_REACTOR, "high_octane_gasoline");
        var costs = List.of(raw, standard, standard, oxide, oxide, ether, premium).stream()
                .map(p -> p.route().cost()).toList();
        assertEquals(770, costs.stream().mapToInt(c -> c.ticks()).sum());
        assertEquals(351600, costs.stream().mapToInt(c -> c.ticks() * c.euPerTick()).sum());
    }
}
