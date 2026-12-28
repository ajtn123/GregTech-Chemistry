// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PolymerReactions.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.POLYMERIZATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static org.junit.jupiter.api.Assertions.*;

class PolymerReactionsTest {
    @Test void ethanolDehydrationRecoversAllOfTheChargedAcid() {
        var dehydration = CATALOG.find(REACTOR, "ethylene_from_ethanol").equation();
        assertEquals(2000, dehydration.inputs().get(SULFURIC_ACID));
        assertEquals(3000, dehydration.outputs().get(DILUTED_SULFURIC));
        var recover = CATALOG.find(DISTILLATION, "distill_dilute_sulfuric").equation();
        var net = Equation.combine(dehydration, recover);
        assertEquals(amounts(ETHANOL.amount(1000)), net.inputs());
        assertEquals(amounts(ETHYLENE.amount(1000), WATER.amount(1000)), net.outputs());
    }

    @Test void shortcutPreservesFeedProductAndHatchOrder() {
        var direct = CATALOG.find(LARGE_REACTOR, "tetrafluoroethylene_from_methane");
        var stages = Equation.combine(CATALOG.find(REACTOR, "chloroform").equation().times(2),
                CATALOG.find(REACTOR, "tetrafluoroethylene_from_chloroform").equation());
        assertEquals(stages, direct.equation());
        assertEquals(List.of(HYDROFLUORIC_ACID, METHANE, CHLORINE), List.copyOf(direct.batch().inputs().keySet()));
        assertEquals(List.of(TETRAFLUOROETHYLENE, HYDROCHLORIC_ACID), List.copyOf(direct.batch().outputs().keySet()));
        assertEquals(12000, direct.batch().outputs().get(HYDROCHLORIC_ACID));
        assertEquals(24, direct.route().circuit());
        assertEquals(7680, direct.route().cost().euPerTick());
        assertThrows(IllegalArgumentException.class, () -> stages.outputOrder(HYDROCHLORIC_ACID));
        assertThrows(IllegalArgumentException.class, () -> stages.outputOrder(HYDROCHLORIC_ACID, HYDROCHLORIC_ACID));
    }

    @Test void theTwoVinylFeedsStayDistinctFromThePolyethyleneSelector() {
        for (var path : List.of("ethylene_from_ethanol", "vinyl_chloride_from_ethane", "styrene_from_ethylbenzene")) {
            assertEquals(1, CATALOG.find(REACTOR, path).route().circuit(), path);
        }
        var acetate = CATALOG.find(REACTOR, "vinyl_acetate");
        var chloride = CATALOG.find(REACTOR, "vinyl_chloride_from_hydrochloric");
        assertEquals(HANDWRITTEN, acetate.method());
        assertEquals(amounts(OXYGEN.amount(1000), ACETIC_ACID.amount(1000), ETHYLENE.amount(1000)),
                acetate.batch().inputs());
        assertEquals(amounts(WATER.amount(1000), VINYL_ACETATE.amount(1000)), acetate.batch().outputs());
        assertEquals(3, acetate.route().circuit());
        assertEquals(3, chloride.route().circuit());
        assertTrue(chloride.requirements().contains(HYDROCHLORIC_ACID));
        var pe = CATALOG.find(REACTOR, "polyethylene_from_oxygen");
        assertEquals(4, pe.route().circuit());
        assertEquals(600, pe.route().conditions().contactKelvin());
        assertTrue(pe.catalysts().isEmpty());
        assertEquals(List.of(144), List.copyOf(pe.batch().outputs().values()));
        assertEquals(160, pe.route().cost().ticks());
    }

    @Test void rubyRodIsARequiredToolAndNeverEntersTheEquation() {
        var pe = CATALOG.find(REACTOR, "polyethylene_from_air");
        var pvc = CATALOG.find(REACTOR, "polyvinyl_chloride_from_oxygen");
        for (var plan : List.of(pe, pvc)) {
            assertEquals(POLYMERIZATION, plan.route().group());
            assertEquals(0, plan.route().circuit());
            assertEquals(RUBY_ROD.amount(1), plan.catalysts().getFirst());
            assertTrue(plan.requirements().contains(RUBY_ROD));
            assertFalse(plan.batch().inputs().containsKey(RUBY_ROD));
            assertEquals(plan.route().conditions(), plan.route().portion(2).circuit(5).conditions());
        }
        assertEquals(600, pe.route().conditions().contactKelvin());
        assertEquals(new OperatingWindow.Cost(300, 7), pe.route().cost());
        assertEquals(List.of(126), List.copyOf(pe.batch().outputs().values()));
        assertEquals(700, pvc.route().conditions().contactKelvin());
        assertEquals(new OperatingWindow.Cost(180, 30), pvc.route().cost());
        assertEquals(List.of(144), List.copyOf(pvc.batch().outputs().values()));
        assertThrows(IllegalArgumentException.class, () -> pe.route().contact(0));
        assertThrows(IllegalArgumentException.class, () -> BASE.run(REACTOR, "unbound", 1, 1).contact(600));
    }

    @Test void oneWayFormulationsSeparateConsumedPromoterFromReusableTools() {
        var routes = CATALOG.plans().stream().filter(p -> p.reaction().startsWith("addition/")).toList();
        assertEquals(27, routes.size());
        for (var plan : routes) {
            assertEquals(FORMULATION, plan.method());
            assertFalse(plan.batch().assayNote().isBlank());
            assertInstanceOf(Formulation.class, plan.batch());
            assertThrows(IllegalStateException.class, plan::equation);
            var feeds = plan.batch().inputs();
            boolean bulk = plan.route().path().contains("tetrachloride");
            boolean oxygen = feeds.containsKey(OXYGEN);
            assertEquals(bulk, feeds.containsKey(TITANIUM_TETRACHLORIDE));
            assertEquals(bulk ? 7500 : 1000, feeds.get(oxygen ? OXYGEN : AIR));
            assertEquals(bulk ? 2160 : 144, List.copyOf(feeds.values()).get(1));
            if (bulk) {
                assertTrue(plan.catalysts().isEmpty());
                assertEquals(100, feeds.get(TITANIUM_TETRACHLORIDE));
                assertEquals(oxygen ? 4320 : 3240, plan.batch().outputs().values().iterator().next());
                int circuit = plan.route().equipment() == LARGE_REACTOR && feeds.containsKey(ETHYLENE) ? 3 : 2;
                assertEquals(circuit, plan.route().circuit());
            }
            if (plan.route().equipment() == POLYMERIZER) {
                assertEquals(0, plan.route().conditions().contactKelvin());
                assertEquals(bulk ? 4320 : oxygen ? 216 : 144, plan.batch().outputs().values().iterator().next());
            }
        }
    }

    @Test void theAirOptionDoesNotUnlockPolystyreneOutsideTheSpecialist() {
        var paths = CATALOG.plans().stream().filter(plan -> plan.batch().outputs().keySet().stream()
                .anyMatch(s -> s.id().equals("gregtech_chemistry:polystyrene"))).toList();
        assertEquals(3, paths.size());
        assertTrue(paths.stream().allMatch(p -> p.route().equipment() == POLYMERIZER));
        var air = CATALOG.find(POLYMERIZER, "polystyrene_from_air");
        assertEquals(amounts(AIR.amount(1000), STYRENE.amount(144)), air.batch().inputs());
        assertEquals(1, air.route().circuit());
        assertEquals(144, air.batch().outputs().values().iterator().next());
        var invalid = new ReactionCatalog.Builder();
        var charge = (Formulation) air.batch();
        assertThrows(IllegalArgumentException.class, () -> invalid.formulate("test", charge, air.route().reversed()));
        assertThrows(IllegalArgumentException.class, () -> invalid.formulate("test", charge, air.route().portion(2)));
        assertThrows(IllegalArgumentException.class, () -> new Formulation("", charge.inputs(), charge.outputs()));
        var measured = CATALOG.find(REACTOR, "ethylene_from_glycerol");
        assertThrows(IllegalArgumentException.class, () ->
                new Formulation("unnecessary exception", measured.batch().inputs(), measured.batch().outputs()));
        assertThrows(IllegalArgumentException.class, () ->
                invalid.add("test", FORMULATION, measured.equation(), measured.route()));
    }
}
