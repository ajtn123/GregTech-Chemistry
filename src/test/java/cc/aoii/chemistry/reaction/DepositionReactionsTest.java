// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.PackFixture.id;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ProcessBlends.fluid;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.VAPOR_DEPOSITION;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class DepositionReactionsTest {
    private static Route run(String path, int ticks, int eu) {
        return VAPOR_DEPOSITION.run(CHEMICAL_VAPOR_DEPOSITION, path, ticks, eu);
    }

    private static Batch check(Route route, boolean packOnly) {
        var plan = CATALOG.find(CHEMICAL_VAPOR_DEPOSITION, route.path());
        assertEquals(route, plan.route());
        assertEquals(packOnly ? null : plan, Reactions.standalone().find(CHEMICAL_VAPOR_DEPOSITION, route.path()));
        return plan.batch();
    }

    @Test
    void nickelSupportsEightQuarterDustFoilsAndRemainsInTheMachine() {
        var nickel = Species.of("gtceu:nickel", PLATE, 1, "Ni");
        var batch = check(run("graphene", 120, 7680).using(nickel.amount(1)), false);
        assertInstanceOf(Equation.class, batch);
        assertEquals(Map.of(salt("graphene_oxide", 3, "CO2"), 3, METHANE, 1000), batch.inputs());
        assertEquals(Map.of(Species.of("gtceu:graphene", FOIL, 4, "C"), 8, WATER, 2000), batch.outputs());
        assertTrue(batch.losses().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> Route.run(CHEMICAL_VAPOR_DEPOSITION, "graphene", 120, 7680));
    }

    @Test
    void eitherCleanroomUpgradeConsumesExactlyOneNanoWafer() {
        var nano = check(run("nano_cpu_wafer", 1200, 1920).inCleanroom(), false);
        var eyes = check(run("qbit_cpu_wafer_quantum_eye", 900, 1920).inCleanroom(), false);
        var radon = check(run("qbit_cpu_wafer_radon", 1200, 1920).inCleanroom(), false);
        var wafer = Species.item("gtceu:nano_cpu_wafer");
        assertEquals(Map.of(wafer, 1), nano.outputs());
        assertEquals(Map.of(wafer, 1, Species.item("gtceu:quantum_eye"), 2,
                Species.of("gtceu:gallium_arsenide", LIQUID, 288, "GaAs"), 288), eyes.inputs());
        assertEquals(Map.of(wafer, 1, PowderBlends.basePowder("indium_gallium_phosphide"), 1,
                gas("radon", "Rn"), 50), radon.inputs());
        assertEquals(eyes.outputs(), radon.outputs());
        var line = new ProductionLine().run(2, CHEMICAL_VAPOR_DEPOSITION, "nano_cpu_wafer")
                .run(1, CHEMICAL_VAPOR_DEPOSITION, "qbit_cpu_wafer_quantum_eye")
                .run(1, CHEMICAL_VAPOR_DEPOSITION, "qbit_cpu_wafer_radon");
        assertFalse(line.net.containsKey(wafer));
        assertEquals(-2, line.net.get(Species.item("gtceu:cpu_wafer")));
        assertEquals(-32, line.net.get(Species.item("gtceu:carbon_fibers")));
        assertEquals(-1152, line.net.get(feed("glowstone", LIQUID)));
        assertEquals(2, line.net.get(Species.item("gtceu:qbit_cpu_wafer")));
        assertEquals(4500, line.ticks);
    }

    @Test
    void coatingGradesPreservePlasmaAndStageFiveWaterOnlyForTheComposite() {
        String first = "ce_ox_poly_dopamine_reinforced_polytetrafluoroethylene";
        String second = "nanocrack_regulated_self_humidifying_composite_material";
        var route = run(first + "_foil", 1200, 320000);
        var pack = CATALOG.find(CHEMICAL_VAPOR_DEPOSITION, route.path());
        var addon = Reactions.standalone().find(CHEMICAL_VAPOR_DEPOSITION, route.path());
        assertEquals(route.using(Species.of(id(AMPROSIUM), PLATE, 1, "Ap").amount(1)), pack.route());
        assertEquals(route.using(Species.of("gtceu:neutronium", PLATE, 1, "Nt").amount(1)), addon.route());
        var coated = pack.batch();
        assertEquals(coated, addon.batch());
        var composite = check(run(second + "_foil", 1200, 320000), false);
        var foil = Species.stream("gregtech_chemistry:perfluorosulfonic_acid_polytetrafluoroethylene_copolymer", FOIL);
        assertEquals(Map.of(foil, 16, fluid("poly_dopamine"), 1000, reagent("cerium_4_sulfate", "CeS2O8"), 1000,
                HYDROGEN, 10000), coated.inputs());
        assertEquals(Map.of(Species.stream("gregtech_chemistry:" + first, FOIL), 16, SULFUR_DIOXIDE, 1000), coated.outputs());
        assertEquals(Map.of(ProcessBlends.powder("sulfonated_poly_arylene_ether_sulfone_random_copolymer"), 1, foil, 16,
                organic("nmethylpyrolidone", "C5H9NO"), 3000, TITANIUM.grade(TITANIUM.id(), PLASMA, 1000), 1000,
                WATER.grade("gregtech_chemistry:extreme_temperature_water", LIQUID, 1000), 1000), composite.inputs());
        assertEquals(Map.of(Species.stream("gregtech_chemistry:" + second, FOIL), 16, STEAM, 1000), composite.outputs());
    }

    @Test
    void thePackRetainsSeparateInterfaceGradesAndTheSmallSilverPlasmaDose() {
        var first = check(run("sol_gel_qd_interface_modified_mfpc_dust", 1200, 1200).inCleanroom(), true);
        var second = check(run("extreme_temperature_interface_stabilized_mfpc_dust", 1200, 2400), true);
        assertEquals(List.of(Species.stream(id(NANO_GOLD_MODIFIED_QDOT), DUST),
                Species.stream(id(HIGH_PRESSURE_STATIC_ADSORPTION_MFPC), DUST), fluid("silica_gel_base")),
                List.copyOf(first.inputs().keySet()));
        assertEquals(List.of(1, 1, 1000), List.copyOf(first.inputs().values()));
        assertEquals(Map.of(Species.stream(id(SOL_GEL_QD_INTERFACE_MODIFIED_MFPC), DUST), 1), first.outputs());
        assertEquals(Map.of(Species.stream(id(INTERFACE_SUPRAMOLECULAR_SELF_ASSEMBLY_MFPC), DUST), 1,
                organic("hexamethyldisilazane", "C6H19NSi2"), 1000, feed("silver", PLASMA), 100, METHANE, 4000),
                second.inputs());
        assertEquals(Map.of(Species.stream(id(EXTREME_TEMPERATURE_INTERFACE_STABILIZED_MFPC), DUST), 1), second.outputs());
    }
}
