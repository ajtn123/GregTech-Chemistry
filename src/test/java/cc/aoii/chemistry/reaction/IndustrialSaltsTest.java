// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class IndustrialSaltsTest {
    @Test
    void ammoniumChlorideUsesTheSolvayGradeInBothDirections() {
        var salt = CATALOG.find(REACTOR, "ammonium_chloride_dust").equation();
        assertEquals(Map.of(HYDROCHLORIC_ACID, 1000, AMMONIA, 1000), salt.inputs());
        assertEquals(Map.of(AMMONIUM_CHLORIDE, 2), salt.outputs());
        var net = Equation.combine(salt.times(2), CATALOG.find(REACTOR, "calcium_chloride_from_quicklime").equation());
        assertEquals(Map.of(QUICKLIME, 2, HYDROCHLORIC_ACID, 2000), net.inputs());
        assertEquals(Map.of(CALCIUM_CHLORIDE, 3, WATER, 1000), net.outputs());
        for (var name : List.of("citric_acid", "benzylamine")) {
            assertEquals(6, CATALOG.find(LARGE_REACTOR, name).equation().outputs().get(AMMONIUM_CHLORIDE));
        }
        var wash = CATALOG.find(LARGE_REACTOR, "zirconium_oxide_dust").batch();
        assertEquals(12, wash.inputs().get(AMMONIUM_CHLORIDE));
        assertEquals(6000, wash.outputs().get(AMMONIA));
        assertEquals(List.of(new Recovery.Roll(HAFNIA, 3, 8000)), wash.rolls());
    }

    @Test
    void glycerolSharedFeedsRequireDifferentCircuits() {
        var epoxy = CATALOG.find(REACTOR, "epichlorohydrin_from_glycerol");
        var citric = CATALOG.find(LARGE_REACTOR, "citric_acid");
        assertTrue(citric.requirements().containsAll(epoxy.requirements()));
        assertEquals(1, epoxy.route().circuit());
        assertEquals(4, citric.route().circuit());
    }

    @Test
    void catalystRetentionIsSeparateFromChargeAndLosses() {
        var silver = CATALOG.find(REACTOR, "silver_oxide_dust");
        assertEquals(List.of(SODIUM_HYDROXIDE.amount(1)), silver.catalysts());
        assertFalse(silver.batch().inputs().containsKey(SODIUM_HYDROXIDE));
        assertEquals(2000, silver.batch().inputs().get(WATER));
        assertEquals(Map.of(SILVER_OXIDE, 3, DILUTED_HCL, 2000), silver.batch().outputs());
        assertEquals(Map.of(HYDROCHLORIC_ACID, 1000), silver.batch().losses());
        var nitrite = CATALOG.find(REACTOR, "sodium_nitrite_dust");
        assertTrue(nitrite.catalysts().isEmpty());
        assertEquals(1, nitrite.batch().inputs().get(Species.stream("gregtech_chemistry:co_ac_ab", CATALYST)));
        for (var base : List.of(SODIUM_HYDROXIDE, POTASSIUM_HYDROXIDE)) {
            var wet = CATALOG.find(REACTOR, base.path() + "_dust").equation();
            assertEquals(2, wet.outputs().get(base));
            assertEquals(Map.of(base, 1), wet.losses());
        }
    }

    @Test
    void furnacesAccountForSpentAcidAndSteam() {
        var acid = CATALOG.find(REACTION_FURNACE, "chromic_acid_from_potassium_dichromate").equation();
        assertEquals(22000, acid.inputs().get(SULFURIC_ACID));
        assertEquals(1000, acid.inputs().get(WATER));
        assertEquals(Map.of(SULFURIC_ACID, 20000), acid.losses());
        assertEquals(14, acid.outputs().get(POTASSIUM_SULFATE));
        var roast = CATALOG.find(REACTION_FURNACE, "alumina_ceramic_dust");
        assertEquals(2600, roast.route().coil().kelvin());
        assertEquals(3000, roast.equation().outputs().get(STEAM));
        assertEquals(3000, CATALOG.find(REACTOR, "fluoroboric_acide").equation().outputs().get(WATER));
    }

    @Test
    void roastingSeparatesGemAndPowderChargesAndPreservesTraceProducts() {
        var ash = new Recovery.Roll(Species.stream("gtceu:ash", DUST), 1, 1111);
        for (var name : List.of("sapphire", "green_sapphire", "ruby")) {
            for (var form : List.of(GEM, DUST)) {
                var path = "aluminium_from_" + name + (form == GEM ? "_gem" : "_dust");
                var roast = CATALOG.find(REACTION_FURNACE, path);
                assertEquals(Map.of(Species.stream("gtceu:" + name, form), 1), roast.batch().inputs());
                assertEquals(Map.of(Species.of("gtceu:aluminium", NUGGET, 9, "Al"), 3), roast.batch().outputs());
                assertEquals(1200, roast.route().coil().kelvin());
                assertEquals(form == GEM ? 320 : 400, roast.route().cost().ticks());
                assertEquals(name.equals("sapphire") ? List.of() : List.of(ash), roast.batch().rolls());
            }
        }
        for (var ore : List.of("stibnite", "pyrite", "sphalerite", "pentlandite")) {
            assertEquals(List.of(ash), CATALOG.find(REACTION_FURNACE, ore + "_metallurgy").batch().rolls());
        }
        var galena = CATALOG.find(REACTION_FURNACE, "galena_metallurgy").batch();
        assertEquals(6, galena.outputs().get(Species.of("gtceu:silver", NUGGET, 9, "Ag")));
        for (var grade : List.of("sapphire", "greensapphire")) {
            assertEquals(650, CATALOG.find(REACTOR, grade + "_sodium_aluminate_dust").route().conditions().contactKelvin());
        }
    }
}
