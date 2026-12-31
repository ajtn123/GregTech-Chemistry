// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.SpecialReaction.Port;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static cc.aoii.chemistry.reaction.SpecialReaction.CERTAIN;
import static cc.aoii.chemistry.reaction.SpecialReaction.Phase.*;
import static cc.aoii.chemistry.reaction.SpecialReaction.Process.*;
import static cc.aoii.chemistry.reaction.SpecialReaction.Role.*;
import static org.junit.jupiter.api.Assertions.*;

class SpecialReactionTest {
    private static final Port<String> WATER = new Port<>("water", FLUID, FEED, 1000, CERTAIN);
    private static final Port<String> PART = new Port<>("workpiece", SOLID, FEED, 1, CERTAIN);
    private static final Port<String> FIXTURE = new Port<>("fixture", SOLID, SpecialReaction.Role.TOOL, 1, 0);
    private static final Port<String> PRODUCT_ROLL = new Port<>("residue", SOLID, PRODUCT, 2, 1250);

    @Test
    void keepIndependentRollsAndCountEveryPortIncludingTheFixtureAndCircuit() {
        var parts = new ArrayList<>(List.of(WATER, PART, FIXTURE, PRODUCT_ROLL, PRODUCT_ROLL));
        var plan = new SpecialReaction<>("separator", "recover", RECLAMATION, parts, 1, 200, 480, List.of("vacuum"));
        parts.clear();
        assertEquals("special/separator/recover", plan.key());
        assertEquals(5, plan.ports().size());
        assertTrue(plan.ports().getLast().rolled());
        assertFalse(plan.ports().get(2).rolled());
        assertThrows(UnsupportedOperationException.class, plan.ports()::clear);
        assertThrows(IllegalArgumentException.class, () -> plan.checkCapacity(2, 2, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> plan.checkCapacity(3, 1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> plan.checkCapacity(3, 2, 0, 0));
        plan.checkCapacity(3, 2, 1, 0);
    }

    @Test
    void refuseEmptyChargesAndAmbiguousToolsOrRolls() {
        assertThrows(IllegalArgumentException.class, () -> new Port<>("dust", SOLID, FEED, 0, 500));
        assertThrows(IllegalArgumentException.class, () -> new Port<>("fixture", SOLID, SpecialReaction.Role.TOOL, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Port<>("fixture", SOLID, FEED, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Port<>("dust", SOLID, PRODUCT, 1, CERTAIN + 1));
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("reactor", "charge",
                WORKPIECE, List.of(FIXTURE, PRODUCT_ROLL), 1, 200, 120, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("reactor", "charge",
                WORKPIECE, List.of(PART, FIXTURE), 1, 200, 120, List.of()));
    }

    @Test
    void onlyAPoweredTemplateExtractorCanProduceFromOneReusableSpecimen() {
        var ports = List.of(FIXTURE, PRODUCT_ROLL);
        var extractor = new SpecialReaction<>("biochemical_extraction", "egg", TEMPLATE_EXTRACTION, ports,
                0, 200, 2, List.of());
        extractor.checkCapacity(1, 1, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("centrifuge", "egg",
                TEMPLATE_EXTRACTION, ports, 0, 200, 2, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("biochemical_extraction", "egg",
                TEMPLATE_EXTRACTION, ports, 0, 200, 0, List.of("heat")));
    }

    @Test
    void powerMustMatchTheProgramAndControllerOnlyWorkHasARequirement() {
        var ports = List.of(WATER, PRODUCT_ROLL);
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("cell", "release",
                FLOW_DISCHARGE, ports, 0, 200, 120, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("cell", "charge",
                FLOW_CHARGE, ports, 0, 200, -120, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("column", "wash",
                WATER_TREATMENT, ports, 0, 200, 0, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("cell", "release",
                FLOW_DISCHARGE, ports, 0, 200, -120, List.of()));
    }

    @Test
    void preserveElectrolyteLossAndFullWidthEnergy() {
        var charged = new Port<>("charged", FLUID, FEED, 200, CERTAIN);
        var recovered = new Port<>("spent", FLUID, PRODUCT, 190, CERTAIN);
        var release = new SpecialReaction<>("cell", "release", FLOW_DISCHARGE, List.of(charged, recovered),
                0, 200, -8_053_063_680L, List.of());
        assertEquals(-8_053_063_680L, release.euPerTick());
        for (int amount : List.of(189, 191, 200)) {
            var wrong = new Port<>("spent", FLUID, PRODUCT, amount, CERTAIN);
            assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("cell", "release",
                    FLOW_DISCHARGE, List.of(charged, wrong), 0, 200, -120, List.of()));
        }
        var feed = new Port<>("spent", FLUID, FEED, 1, CERTAIN);
        var product = new Port<>("charged", FLUID, PRODUCT, 1, CERTAIN);
        var unchanged = new Port<>("spent", FLUID, PRODUCT, 1, CERTAIN);
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("cell", "charge",
                FLOW_CHARGE, List.of(feed, unchanged), 0, 20, 1, List.of("counterelectrode")));
        var charge = new SpecialReaction<>("cell", "charge", FLOW_CHARGE, List.of(feed, product),
                0, 20, 1, List.of("counterelectrode"));
        charge.checkCapacity(0, 0, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("cell", "charge",
                FLOW_CHARGE, List.of(feed, product), 0, 20, 1, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("cell", "charge",
                FLOW_CHARGE, List.of(feed, product), 0, 20, 2, List.of("counterelectrode")));
    }

    @Test
    void anIonOnlyProductRequiresAnElectrodeProgram() {
        var feeds = List.of(WATER);
        assertThrows(IllegalArgumentException.class, () -> new SpecialReaction<>("cell", "oxidation",
                ELECTRODE, feeds, 0, 200, 30, List.of()));
        var job = new SpecialReaction<>("cell", "oxidation", ELECTRODE, feeds, 0, 200, 30, List.of("ions"));
        job.checkCapacity(0, 0, 1, 0);
    }
}
