// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.MIXER;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static org.junit.jupiter.api.Assertions.*;

class PowderBlendsTest {
    private static Species product(String path) {
        return CATALOG.find(MIXER, path).batch().outputs().keySet().iterator().next();
    }

    @Test
    void amprosiumReplacesNeutroniumInBothTheChargeAndThePowderAssay() {
        var path = "ruthenium_trinium_americium_neutronate";
        var pack = PackFixture.CATALOG.find(MIXER, path);
        var standalone = Reactions.standalone().find(MIXER, path);
        assertEquals(standalone.route(), pack.route());
        assertEquals(ReactionCatalog.Group.BASE, pack.route().group());
        assertEquals(2, standalone.batch().inputs().get(dust("neutronium", 1, "Nt")));
        var metal = Species.of(PackFixture.id(PackReagent.AMPROSIUM), DUST, 1, "Ap");
        assertEquals(2, pack.batch().inputs().get(metal));
        var product = pack.batch().outputs().keySet().iterator().next();
        assertEquals(2, product.atoms().get("Ap"));
        assertFalse(product.atoms().containsKey("Nt"));
        assertEquals(14, pack.batch().outputs().get(product));
        assertEquals(2, standalone.batch().outputs().keySet().iterator().next().atoms().get("Nt"));
    }

    @Test
    void nestedPowdersUseExactFractionsOfEachPrealloy() {
        var bronze = product("black_bronze");
        var steel = CATALOG.find(MIXER, "black_steel");
        assertEquals(1, steel.batch().inputs().get(bronze));
        var output = product("black_steel");
        assertEquals(Species.Assay.POWDER, output.assay());
        assertEquals(5, steel.batch().outputs().get(output));
        assertEquals(25, output.units());
        assertEquals(Map.of("Cu", 3, "Au", 1, "Ag", 1, "Ni", 5, "Fe", 15), output.atoms());
        var highSpeed = product("hsse");
        assertEquals(27, highSpeed.units());
        assertEquals(Map.of("W", 5, "Fe", 5, "Cr", 2, "Mo", 4, "V", 2, "Co", 3, "Mn", 3, "Si", 3),
                highSpeed.atoms());
        assertEquals(4046, CATALOG.find(MIXER, "hsse").route().cost().euPerTick());
        assertThrows(IllegalArgumentException.class, () ->
                new Equation(steel.batch().inputs(), amounts(output.amount(4))));
    }

    @Test
    void stainlessSteelRoutesCloseAgainstOneCanonicalComposition() {
        var direct = CATALOG.find(MIXER, "stainless_steel_from_elements");
        var indirect = CATALOG.find(MIXER, "stainless_steel_from_invar");
        assertEquals(3, direct.route().circuit());
        assertEquals(1, indirect.route().circuit());
        assertEquals(direct.batch().outputs(), indirect.batch().outputs());
        var mixed = Equation.combine(CATALOG.find(MIXER, "invar").equation(), indirect.equation());
        assertEquals(direct.equation(), mixed);
        var alloy = product("stainless_steel_from_elements");
        assertEquals(9, alloy.units());
        assertEquals(Map.of("Fe", 6, "Ni", 1, "Cr", 1, "Mn", 1), alloy.atoms());
    }

    @Test
    void compactedSuperconductorsCountEveryOxygenAndKeepIsotopesDistinct() {
        var path = "indium_tin_barium_titanium_cuprate";
        var oxy = CATALOG.find(MIXER, path);
        var ceramic = product(path);
        assertEquals(16, oxy.batch().outputs().get(ceramic));
        assertEquals(14000, oxy.batch().inputs().get(OXYGEN));
        assertEquals(16, ceramic.units());
        assertEquals(Map.of("In", 4, "Sn", 2, "Ba", 2, "Ti", 1, "Cu", 7, "O", 14), ceramic.atoms());
        assertEquals(Map.of("U-238", 1, "Rh", 1, "Nq", 2), product("uranium_rhodium_dinaquadide").atoms());
        assertEquals(4, product("enriched_naquadah_trinium_europium_duranide").atoms().get("Nq-1"));
        assertEquals(List.of("barium", "calcium", "copper", "mercury", "oxygen"),
                CATALOG.find(MIXER, "mercury_barium_calcium_cuprate").batch().inputs().keySet().stream()
                        .map(Species::path).toList());
    }

    @Test
    void mixedAndUnchargedPowdersDoNotRelaxTheWholeCompoundRule() {
        var nickel = dust("nickel", 1, "Ni");
        var half = amounts(nickel.amount(1), SALT.amount(1));
        assertThrows(IllegalArgumentException.class, () -> Equation.powder("test:incomplete", 2, half));
        assertThrows(IllegalArgumentException.class, () -> new Equation(half, half));
        assertThrows(IllegalArgumentException.class, () ->
                Equation.powder("test:ion", 1, amounts(nickel.ion(2).amount(1))));
        assertThrows(IllegalArgumentException.class, () ->
                Equation.powder("test:unknown", 1, amounts(Species.stream("test:residue", DUST).amount(1))));
        assertThrows(IllegalArgumentException.class, () ->
                Equation.powder("test:workpiece", 1, amounts(Species.item("minecraft:iron_ingot", "Fe").amount(1))));
        assertThrows(IllegalArgumentException.class, () -> Equation.powder("test:zero", 0, amounts(nickel.amount(1))));
        assertThrows(ArithmeticException.class, () -> Equation.powder("test:huge", 1,
                amounts(dust("test", 1, "C2").amount(Integer.MAX_VALUE))));
        var reduced = Equation.powder("test:pure", Integer.MAX_VALUE, amounts(nickel.amount(Integer.MAX_VALUE)));
        assertEquals(1, reduced.units());
        assertEquals(Map.of("Ni", 1), reduced.atoms());
    }

    @Test
    void tinAlloyNeedsHeatInThePackWhileStandaloneKeepsThePowderAlternative() {
        var pack = PackFixture.CATALOG;
        var liquid = pack.find(MIXER, "tin_alloy");
        assertEquals(800, liquid.route().conditions().contactKelvin());
        assertEquals(Map.of(dust("iron", 1, "Fe"), 1, Species.of("gtceu:tin", LIQUID, 144, "Sn"), 144),
                liquid.batch().inputs());
        assertEquals(Map.of(Species.of("gtceu:tin_alloy", LIQUID, 288, "FeSn"), 288), liquid.batch().outputs());
        assertNull(pack.find(MIXER, "tin_alloy_from_dust"));
        var standalone = Reactions.standalone();
        assertEquals(2, standalone.find(MIXER, "tin_alloy_from_dust").batch().outputs().values().iterator().next());
        assertEquals(1, standalone.routes(MIXER).stream().filter(p -> p.route().path().equals("potin")).count());
        assertTrue(pack.find(MIXER, "lanthanum_fullerene_mix_dust").route().conditions().cleanroom());
        assertEquals(Map.of(CARBON, 7, SILICON, 1), pack.find(MIXER, "graphene").batch().losses());
    }
}
