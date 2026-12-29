// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.HighTemperatureReactions.*;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.CATALYST;
import static org.junit.jupiter.api.Assertions.*;

class IndustrialReactorFeedsTest {
    @Test
    void bothInstallationsKeepTheHardwareAndOperatingCosts() {
        var light = Species.item("gtceu:blacklight").amount(1);
        var sulfonate = organic("sodium_toluenesulfonate", "C7H7SO3Na").amount(1000);
        var routes = List.of(
                CHEMICAL_REACTIONS.run(REACTOR, "bismuth_tellurite_dust", 760, 120),
                CHEMICAL_REACTIONS.run(REACTOR, "dibismuthhydroborat_dust", 590, 90),
                CHEMICAL_REACTIONS.run(REACTOR, "francium_carbide_dust", 260, 480),
                CHEMICAL_REACTIONS.run(REACTOR, "boron_francium_carbide_dust", 900, 7680),
                CHEMICAL_REACTIONS.run(REACTOR, "lithium_thiinediselenide_dust", 290, 30720),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_perchlorate_dust", 480, 120),
                CHEMICAL_REACTIONS.run(REACTOR, "nitrogen_pentoxide", 240, 480),
                CHEMICAL_REACTIONS.run(REACTOR, "krypton_difluoride", 190, 480).using(light),
                CHEMICAL_REACTIONS.run(REACTOR, "ditertbutyl_dicarbonate_dust", 260, 480).using(sulfonate),
                CHEMICAL_REACTIONS.run(REACTOR, "n_difluorophenylpyrrole", 180, 480),
                CHEMICAL_REACTIONS.run(REACTOR, "dichlorodicyanobenzoquinone_1", 250, 480),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "iridium_chloride_dust", 800, 30720).circuit(24),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "well_mixed_ybcoxides", 260, 1920),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "trimethyltin_chloride", 320, 30720).inCleanroom(),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "difluorobenzophenone_dust", 100, 1920),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "phenylenedioxydiacetic_acid", 320, 122880),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "diethylthiourea", 210, 30720),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dicarboxy_biphenyl_dust", 200, 30000),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "acetylating_reagent", 350, 480),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dihydroiodotetracene", 350, 122880),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "tetracene_dust", 260, 491520).inCleanroom().using(light),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "benzophenanthrenylacetonitrile_dust", 100, 1920));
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
    void metalChargesFeedWholeFurnaceRuns() {
        var carbide = CATALOG.find(REACTOR, "francium_carbide_dust").equation();
        var mixed = CATALOG.find(REACTOR, "boron_francium_carbide_dust").equation();
        var furnace = CATALOG.find(REACTION_FURNACE, "borocarbide_dust").equation();
        var net = Equation.combine(carbide.times(2), mixed, furnace);
        assertEquals(Map.of(dust("francium", 1, "Fr"), 4, organic("acetylene", "C2H2"), 2000,
                salt("boron_carbide", 7, "B4C3"), 7, MIXED_ASTATIDES, 14), net.inputs());
        assertEquals(Map.of(HYDROGEN, 4000, BOROCARBIDE, 29), net.outputs());

        var thiine = salt("lithium_thiinediselenide", 14, "C4H4S2Li2Se2");
        var donor = CATALOG.find(REACTION_FURNACE, DONOR.path() + "_dust").batch();
        var lithium = CATALOG.find(REACTOR, "butyl_lithium").equation();
        var selenium = CATALOG.find(REACTOR, "lithium_thiinediselenide_dust").equation();
        var feed = Equation.combine(lithium.times(2), selenium);
        assertEquals(Map.of(dust("lithium", 1, "Li"), 2, BUTANE, 2000, dust("selenium", 1, "Se"), 2,
                organic("bromodihydrothiine", "C4H4S2Br2"), 1000), feed.inputs());
        assertEquals(Map.of(thiine, 14, organic("bromobutane", "C4H9Br"), 2000, HYDROGEN, 2000), feed.outputs());
        assertEquals(2 * feed.outputs().get(thiine), donor.inputs().get(thiine));
    }

    @Test
    void oneYttriumNitrateRunSuppliesTwoWholeOxideCharges() {
        var oxide = CATALOG.find(LARGE_REACTOR, "well_mixed_ybcoxides").equation();
        var copper = salt("copper_nitrate", 9, "CuN2O6");
        var barium = salt("barium_nitrate", 9, "BaN2O6");
        var yttrium = salt("yttrium_nitrate", 13, "YN3O9");
        assertEquals(Map.of(copper, 27, barium, 18, yttrium, 13, organic("citric_acid", "C6H8O7"), 1000,
                AMMONIA, 2000), oxide.inputs());
        assertEquals(3 * CATALOG.find(REACTOR, copper.path()).batch().outputs().get(copper), oxide.inputs().get(copper));
        assertEquals(2 * CATALOG.find(REACTOR, barium.path()).batch().outputs().get(barium), oxide.inputs().get(barium));
        assertEquals(CATALOG.find(REACTOR, yttrium.path()).batch().outputs().get(yttrium), 2 * oxide.inputs().get(yttrium));
        var powder = salt("well_mixed_ybc_oxides", 12, "YBa2Cu3O6");
        assertEquals(List.of(powder, NITROGEN_DIOXIDE, CARBON_MONOXIDE, WATER, HYDROGEN),
                List.copyOf(oxide.outputs().keySet()));
        assertEquals(Map.of(powder, 12, NITROGEN_DIOXIDE, 15000, CARBON_MONOXIDE, 6000, WATER, 4000, HYDROGEN, 6000),
                oxide.outputs());
    }

    @Test
    void bothBismuthChargesUseTheRegisteredDustUnits() {
        var bismuth = dust("bismuth", 1, "Bi");
        var tellurite = CATALOG.find(REACTOR, "bismuth_tellurite_dust").batch();
        assertEquals(Map.of(bismuth, 2, dust("tellurium", 1, "Te"), 3), tellurite.inputs());
        assertEquals(Map.of(salt("bismuth_tellurite", 5, "Bi2Te3"), 5), tellurite.outputs());
        var borate = CATALOG.find(REACTOR, "dibismuthhydroborat_dust").batch();
        assertEquals(Map.of(bismuth, 2, dust("boron", 1, "B"), 1, HYDROGEN, 1000), borate.inputs());
        assertEquals(Map.of(salt("dibismuthhydroborat", 4, "Bi2BH"), 4), borate.outputs());
    }

    @Test
    void ozoneFromTheArcGeneratorSuppliesTwoReactorRunsWithTheSamePath() {
        var ozone = CATALOG.find(ARC_GENERATOR, "nitrogen_pentoxide").equation();
        var oxidation = CATALOG.find(REACTOR, "nitrogen_pentoxide").equation();
        var net = Equation.combine(ozone, oxidation.times(2));
        assertEquals(Map.of(OXYGEN, 6000, NITROGEN_DIOXIDE, 12000), net.inputs());
        assertEquals(Map.of(reagent("nitrogen_pentoxide", "N2O5"), 6000), net.outputs());
        var perchlorate = CATALOG.find(REACTOR, "sodium_perchlorate_dust").batch();
        assertEquals(Map.of(salt("sodium_chlorate", 5, "NaClO3"), 5, HYDROGEN_PEROXIDE, 1000), perchlorate.inputs());
        assertEquals(Map.of(salt("sodium_perchlorate", 6, "NaClO4"), 6, WATER, 1000), perchlorate.outputs());
        var fluorination = CATALOG.find(REACTOR, "krypton_difluoride").batch();
        assertEquals(Map.of(FLUORINE, 2000, gas("krypton", "Kr"), 1000), fluorination.inputs());
        assertEquals(Map.of(reagent("krypton_difluoride", "KrF2"), 1000), fluorination.outputs());
    }

    @Test
    void metalChloridesKeepTheirGradesAndSpentMagnesium() {
        var iridium = CATALOG.find(LARGE_REACTOR, "iridium_chloride_dust").batch();
        var chloride = dust("iridium_chloride", 4, "IrCl3");
        assertEquals(Map.of(dust("iridium", 1, "Ir"), 1, CHLORINE, 3000), iridium.inputs());
        assertEquals(Map.of(chloride, 4), iridium.outputs());
        assertEquals(4, CATALOG.find(MIXER, "iridium_trichloride_solution").batch().inputs().get(chloride));
        var tin = CATALOG.find(LARGE_REACTOR, "trimethyltin_chloride").equation();
        var catalyst = MAGNESIUM.grade(MAGNESIUM.id(), CATALYST, 1);
        assertEquals(List.of(catalyst, dust("tin", 1, "Sn"), METHANE, OXYGEN, CHLORINE),
                List.copyOf(tin.inputs().keySet()));
        assertEquals(Map.of(catalyst, 1), tin.losses());
        assertEquals(Map.of(reagent("trimethyltin_chloride", "C3H9SnCl"), 1000, DILUTED_HCL, 2000), tin.outputs());
    }

    @Test
    void organicFeedsDistinguishRetainedLiquidFromSpentSolids() {
        var carbonate = CATALOG.find(REACTOR, "ditertbutyl_dicarbonate_dust").batch();
        assertEquals(Map.of(organic("tert_butanol", "C4H10O"), 2000, CARBON_DIOXIDE, 2000), carbonate.inputs());
        assertEquals(Map.of(compoundDust("ditertbutyl_dicarbonate", 33, "C10H18O5"), 33, WATER, 1000),
                carbonate.outputs());
        var pyrrole = CATALOG.find(REACTOR, "n_difluorophenylpyrrole").batch();
        assertEquals(Map.of(Species.stream("gtceu:phosphorus_pentoxide", CATALYST), 1,
                organic("succinaldehyde", "C4H6O2"), 1000, organic("difluoroaniline", "C6H5F2N"), 1000),
                pyrrole.inputs());
        var ketone = CATALOG.find(LARGE_REACTOR, "difluorobenzophenone_dust").batch();
        var powder = compoundDust("difluorobenzophenone", 24, "C13H8F2O");
        assertEquals(1, ketone.inputs().get(Species.stream("gregtech_chemistry:znfealcl", CATALYST)));
        assertEquals(Map.of(powder, 24, HYDROCHLORIC_ACID, 6000), ketone.outputs());
        var polymer = CATALOG.find(POLYMERIZER, "polyetheretherketone").batch();
        assertEquals(ketone.outputs().get(powder), polymer.inputs().get(powder));
    }

    @Test
    void oneBenzoicAcidChargeFeedsTwoHydrogelBatches() {
        var acid = organic("benzoic_acid", "C7H6O2");
        var oxidation = CATALOG.find(LARGE_REACTOR, "benzoic_acid").batch();
        var powder = compoundDust("dicarboxy_biphenyl", 1, "C14H10O4");
        var coupling = CATALOG.find(LARGE_REACTOR, "dicarboxy_biphenyl_dust").equation();
        assertEquals(Map.of(acid, 2000, OXYGEN, 1000), coupling.inputs());
        assertEquals(Map.of(powder, 1, WATER, 1000), coupling.outputs());
        assertEquals(2 * coupling.inputs().get(acid), oxidation.outputs().get(acid));
        var hydrogel = CATALOG.find(LARGE_REACTOR, "bpdc_ni_ppy_hydrogel").batch();
        assertEquals(coupling.outputs().get(powder), hydrogel.inputs().get(powder));
    }

    @Test
    void thioureaAndDiaceticAcidKeepTheirSeparateAcidBudgets() {
        var thiourea = CATALOG.find(LARGE_REACTOR, "diethylthiourea").equation();
        var net = Equation.combine(CATALOG.find(REACTOR, "sodium_thiocyanate").equation(), thiourea);
        assertEquals(Map.of(SULFUR, 1, reagent("sodium_cyanide", "NaCN"), 1000,
                HYDROCHLORIC_ACID, 1000, organic("ethylamine", "C2H7N"), 2000), net.inputs());
        assertEquals(Map.of(SALT, 2, organic("diethylthiourea", "C5H12N2S"), 1000, AMMONIA, 1000), net.outputs());
        var acid = CATALOG.find(LARGE_REACTOR, "phenylenedioxydiacetic_acid").equation();
        assertEquals(Map.of(WATER, 1000, HYDROGEN_PEROXIDE, 1000, PHENOL, 1000, ETHENONE, 2000, CHLORINE, 4000),
                acid.inputs());
        assertEquals(Map.of(organic("phenylenedioxydiacetic_acid", "C10H10O6"), 1000, HYDROCHLORIC_ACID, 4000),
                acid.outputs());
    }
}
