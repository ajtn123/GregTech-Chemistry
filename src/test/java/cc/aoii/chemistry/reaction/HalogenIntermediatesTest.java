// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class HalogenIntermediatesTest {
    private static Route reactor(String path, int ticks, int power) {
        return CHEMICAL_REACTIONS.run(REACTOR, path, ticks, power);
    }

    @Test
    void bothInstallationsKeepTheOriginalSelectorsAccessAndLargeCopies() {
        var routes = List.of(
                reactor("butyl_lithium", 150, 480),
                reactor("propargyl_alcohol", 120, 120),
                reactor("propargyl_chloride", 100, 120),
                reactor("phosgene", 400, 1920).circuit(1),
                reactor("carbon_tetrachloride", 200, 120).circuit(4),
                reactor("isochloropropane", 100, 30),
                reactor("benzyl_chloride", 200, 480).using(Species.item("gtceu:blacklight").amount(1)),
                reactor("trimethylsilane", 190, 1920),
                reactor("chlorosulfonic_acid", 120, 120).circuit(2),
                reactor("benzenesulfonic_acid", 120, 120),
                reactor("dibromomethylbenzene", 600, 30),
                reactor("hexadecyl_bromide", 200, 480),
                reactor("ctab_dust", 200, 480),
                reactor("sodium_tetrafluoroborate_dust", 120, 125).circuit(2),
                reactor("silver_tetrafluoroborate", 200, 122880),
                reactor("nitronium_tetrafluoroborate_dust", 40, 1920),
                reactor("benzenediazonium_tetrafluoroborate", 130, 30720).inCleanroom(),
                reactor("phenylsodium", 210, 480),
                reactor("perfluorobenzene", 185, 120),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "ethyl_trifluoroacetate", 230, 480));
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            int registered = 0;
            for (var route : routes) {
                var plan = catalog.find(route.equipment(), route.path());
                assertNotNull(plan, route.path());
                assertEquals(route, plan.route());
                assertEquals(CATALOG.find(route.equipment(), route.path()), plan);
                // GT8 copies ordinary reactors on save. Only the ester needs a dedicated large route.
                boolean ordinary = route.equipment() == REACTOR;
                assertNull(catalog.find(ordinary ? LARGE_REACTOR : REACTOR, route.path()));
                registered += ordinary ? 2 : 1;
            }
            assertEquals(39, registered);
        }
    }

    @Test
    void acetyleneFeedsTheCopperAssistedAlcoholAndReturnsWaterAtChlorination() {
        var acetylene = organic("acetylene", "C2H2");
        assertEquals(1000, CATALOG.electrode("tetrahydrofuran").inputs().get(acetylene));
        var alcohol = CATALOG.find(REACTOR, "propargyl_alcohol").batch();
        assertEquals(Map.of(Species.stream("gtceu:copper", CATALYST), 1, acetylene, 1000, FORMALDEHYDE, 1000),
                alcohol.inputs());
        var intermediate = organic("propargyl_alcohol", "C3H4O");
        assertEquals(Map.of(intermediate, 1000), alcohol.outputs());
        var chloride = CATALOG.find(REACTOR, "propargyl_chloride").equation();
        assertEquals(Map.of(HYDROCHLORIC_ACID, 1000, intermediate, 1000), chloride.inputs());
        assertEquals(Map.of(organic("propargyl_chloride", "C3H3Cl"), 1000, WATER, 1000), chloride.outputs());
    }

    @Test
    void theAcidReturnsAndTheBlacklightStaysSeparateFromConsumedSupports() {
        var step = CATALOG.find(REACTOR, "chlorosulfonic_acid").equation();
        var net = Equation.combine(step, CATALOG.find(REACTOR, "benzenesulfonic_acid").equation());
        assertEquals(Map.of(SULFUR_TRIOXIDE, 1000, BENZENE, 1000), net.inputs());
        assertEquals(Map.of(organic("benzenesulfonic_acid", "C6H6SO3"), 1000), net.outputs());
        var benzyl = CATALOG.find(REACTOR, "benzyl_chloride");
        assertEquals(Map.of(TOLUENE, 1000, CHLORINE, 2000), benzyl.equation().inputs());
        assertEquals(List.of(organic("benzyl_chloride", "C7H7Cl"), HYDROCHLORIC_ACID),
                List.copyOf(benzyl.batch().outputs().keySet()));
        var fluoro = CATALOG.find(REACTOR, "perfluorobenzene").batch();
        assertEquals(List.of(Species.stream("gtceu:rhenium", CATALYST), salt("potassium_fluoride", 2, "KF"),
                BENZENE, CHLORINE), List.copyOf(fluoro.inputs().keySet()));
        assertEquals(List.of(1, 12, 1000, 6000), List.copyOf(fluoro.inputs().values()));
        assertEquals(Map.of(ROCK_SALT, 12, organic("perfluorobenzene", "C6F6"), 1000, HYDROGEN, 6000),
                fluoro.outputs());
    }

    @Test
    void onlySolidCetaneFeedsTheTwoStepBromideRoute() {
        var bromide = CATALOG.find(REACTOR, "hexadecyl_bromide").equation();
        var surfactant = CATALOG.find(REACTOR, "ctab_dust").equation();
        var net = Equation.combine(bromide, surfactant);
        assertEquals(Map.of(CETANE.grade(CETANE.id(), DUST, 1), 1, liquid("bromine", "Br"), 2000,
                organic("trimethylamine", "C3H9N"), 1000), net.inputs());
        assertEquals(Map.of(salt("ctab", 1, "C19H42NBr"), 1, reagent("hydrobromic_acid", "HBr"), 1000), net.outputs());
    }

    @Test
    void twoButaneChargesSupplyTheBrominatedAndFluorinatedReagentGrade() {
        var doubleCharge = CATALOG.find(REACTOR, "butyl_lithium").equation().times(2);
        assertEquals(Map.of(dust("lithium", 1, "Li"), 2, BUTANE, 2000), doubleCharge.inputs());
        assertEquals(Map.of(organic("butyl_lithium", "C4H9Li"), 2000, HYDROGEN, 2000), doubleCharge.outputs());
    }

    @Test
    void fluoroborateChargesMatchTheSilverAndNitroniumRunsAndTheStillFeedsPhenylsodium() {
        var borate = CATALOG.find(REACTOR, "sodium_tetrafluoroborate_dust").equation();
        var feed = salt("sodium_tetrafluoroborate", 6, "NaBF4");
        var fluoride = salt("sodium_fluoride", 2, "NaF");
        var silver = Equation.combine(borate.times(8), CATALOG.find(REACTOR, "silver_tetrafluoroborate").equation());
        assertEquals(Map.of(feed, 48, dust("silver", 1, "Ag"), 6, OXYGEN, 3000), silver.inputs());
        assertEquals(Map.of(fluoride, 16, salt("boron_trioxide", 5, "B2O3"), 5,
                reagent("silver_tetrafluoroborate", "AgBF4"), 6000), silver.outputs());
        var nitronium = Equation.combine(borate, CATALOG.find(REACTOR, "nitronium_tetrafluoroborate_dust").equation());
        assertEquals(Map.of(feed, 6, HYDROFLUORIC_ACID, 1000, NITRIC_ACID, 1000), nitronium.inputs());
        assertEquals(Map.of(fluoride, 2, salt("nitronium_tetrafluoroborate", 8, "NO2BF4"), 8, WATER, 1000),
                nitronium.outputs());
        var diazonium = CATALOG.find(REACTOR, "benzenediazonium_tetrafluoroborate").equation();
        var still = CATALOG.find(DISTILLERY, "fluoro_benzene").equation();
        var phenyl = CATALOG.find(REACTOR, "phenylsodium").equation();
        assertEquals(List.of(SALT, organic("benzenediazonium_tetrafluoroborate", "C6H5N2BF4"), WATER),
                List.copyOf(diazonium.outputs().keySet()));
        assertTrue(diazonium.outputs().entrySet().containsAll(still.inputs().entrySet()));
        assertTrue(phenyl.inputs().entrySet().containsAll(still.outputs().entrySet()));
        assertEquals(Map.of(fluoride, 2, organic("phenylsodium", "C6H5Na"), 1000), phenyl.outputs());
    }

    @Test
    void largeEsterChargeKeepsBothCarbonSourcesAndThreeOrderedOutlets() {
        var ester = CATALOG.find(LARGE_REACTOR, "ethyl_trifluoroacetate").equation();
        assertEquals(List.of(HYDROFLUORIC_ACID, organic("acetyl_chloride", "C2H3OCl"), ETHANOL),
                List.copyOf(ester.inputs().keySet()));
        assertEquals(List.of(3000, 1000, 1000), List.copyOf(ester.inputs().values()));
        assertEquals(List.of(organic("ethyl_trifluoroacetate", "C4H5F3O2"), HYDROGEN, HYDROCHLORIC_ACID),
                List.copyOf(ester.outputs().keySet()));
        assertEquals(List.of(1000, 6000, 1000), List.copyOf(ester.outputs().values()));
    }
}
