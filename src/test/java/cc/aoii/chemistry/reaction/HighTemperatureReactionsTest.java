// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;

import static cc.aoii.chemistry.reaction.HighTemperatureReactions.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.ROASTING;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class HighTemperatureReactionsTest {
    @Test
    void twoWholeMineralChargesCloseTheWetLineAndMatchElectrolysis() {
        var pack = PackFixture.CATALOG;
        var ore = TriniumReactions.compound(PackFixture.id(TRINIUM_COMPOUND));
        var direct = pack.find(ELECTROLYZER, "trinium_compound_dust").batch();
        var roast = pack.find(REACTION_FURNACE, "trinium_compound_dust");
        assertEquals(14, direct.inputs().get(ore));
        assertEquals(28, roast.batch().inputs().get(ore));
        assertEquals(List.of(40, 28, 6, 8000), List.copyOf(roast.batch().inputs().values()));
        assertEquals(9400, roast.route().coil().kelvin());
        assertInstanceOf(Equation.class, roast.batch());
        assertEquals(List.of(8, 24, 4000), List.copyOf(roast.batch().outputs().values()));
        var wet = pack.find(REACTOR, "nitrated_triniite_compound_solution").batch();
        var liquor = wet.inputs().keySet().stream().filter(s -> !s.form().solid()).findFirst().orElseThrow();
        assertEquals(roast.batch().outputs().get(liquor), 2 * wet.inputs().get(liquor));
        assertEquals(58, 2 * wet.outputs().get(TriniumReactions.HYDROXIDES));
        assertEquals(2000, wet.outputs().get(TriniumReactions.RESIDUAL));
        assertEquals(wet.outputs().get(TriniumReactions.RESIDUAL),
                pack.find(DEHYDRATOR, "residual_triniite_solution").batch().inputs().get(TriniumReactions.RESIDUAL));
        assertNull(Reactions.standalone().find(REACTION_FURNACE, "trinium_compound_dust"));
    }

    @Test
    void actiniumAndPhotoresistIntermediatesUseWholeCharges() {
        var oxalate = CATALOG.find(REACTOR, "actinium_oxalate_dust").batch();
        var hydride = CATALOG.find(REACTION_FURNACE, "actinium_hydride_dust").batch();
        assertEquals(List.of(1, 2000), List.copyOf(oxalate.inputs().values()));
        assertEquals(4000, oxalate.outputs().get(HYDROGEN));
        assertEquals(List.of(13, 6, 1, 1000, 2000), List.copyOf(hydride.inputs().values()));
        assertEquals(List.of(4, 8, 5000), List.copyOf(hydride.outputs().values()));
        var carbide = CATALOG.find(REACTION_FURNACE, "borocarbide_dust").batch();
        assertEquals(14, carbide.inputs().get(MIXED_ASTATIDES));
        assertEquals(29, carbide.outputs().get(BOROCARBIDE));
        var donor = CATALOG.find(REACTION_FURNACE, DONOR.path() + "_dust").batch();
        var coating = CATALOG.find(REACTION_FURNACE, PERRHENATE.path() + "_dust").batch();
        assertEquals(donor.outputs().get(DONOR), coating.inputs().get(DONOR));
        assertEquals(1, donor.losses().values().iterator().next());
        assertEquals(31, coating.outputs().get(PERRHENATE));
        assertEquals(1000, coating.outputs().get(AMMONIA));
        assertEquals(1000, coating.losses().get(HYDROGEN));
    }

    @Test
    void distinguishIsotopesCatalystsAndFluidPhases() {
        var split = CATALOG.find(REACTION_FURNACE, "hydrogen_deuterium_separation");
        assertEquals(ROASTING, split.route().group());
        assertEquals(2100, split.route().coil().kelvin());
        assertEquals(1920, split.route().cost().euPerTick());
        assertEquals(CATALYST, split.batch().inputs().keySet().iterator().next().form());
        assertEquals(1000, split.batch().outputs().get(HYDROGEN));
        assertEquals(1000, split.batch().outputs().get(Fractionation.isotope("deuterium", "H-2")));
        var carrier = CATALOG.find(REACTION_FURNACE, "ultra_low_viscosity_ionic_carrier").batch();
        assertEquals(4000, carrier.inputs().get(Species.stream("gtceu:silver", PLASMA)));
        var titanium = PackFixture.CATALOG.find(REACTION_FURNACE, "hot_titanium_50_ingot").batch();
        assertEquals(6, titanium.outputs().get(MAGNESIUM_CHLORIDE));
        var ingot = titanium.outputs().keySet().iterator().next();
        assertEquals(HOT_INGOT, ingot.form());
        assertEquals(1, ingot.atoms().get("Ti-50"));
    }

    @Test
    void specialistWorkpiecesRequirePackBindingsAndTheirOwnCoils() {
        for (var entry : java.util.Map.of("dust_cryotheum", 8300, "blaze_casing", 4500, "aerographene", 5000,
                "hot_titanium_50_ingot", 2142, "dragon_strength_tritanium_casing", 8000,
                "fissioned_uranium_235_dust", 3860, "infused_obsidian", 11200, "astrium_dust", 11500).entrySet()) {
            var plan = PackFixture.CATALOG.find(REACTION_FURNACE, entry.getKey());
            assertEquals(ROASTING, plan.route().group());
            assertEquals(entry.getValue(), plan.route().coil().kelvin());
            assertNull(Reactions.standalone().find(REACTION_FURNACE, entry.getKey()));
        }
        var astrium = PackFixture.CATALOG.find(REACTION_FURNACE, "astrium_dust").batch();
        assertEquals(10000, astrium.outputs().get(Species.stream(PackFixture.id(SALAMANDER), GAS)));
        assertEquals(32, astrium.outputs().get(Species.stream(PackFixture.id(CALORITE), SMALL_DUST)));
    }
}
