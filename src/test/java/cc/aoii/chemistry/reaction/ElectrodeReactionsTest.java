// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.electrochemistry.CellProducts;
import cc.aoii.chemistry.electrochemistry.ElectrolyteType;
import cc.aoii.chemistry.electrochemistry.IonTransfer;
import cc.aoii.chemistry.electrochemistry.Ions;
import cc.aoii.chemistry.electrochemistry.MembraneType;
import cc.aoii.chemistry.electrochemistry.ReactionBalance;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static cc.aoii.chemistry.electrochemistry.ElectrolyteType.MOLTEN_SALT;
import static cc.aoii.chemistry.electrochemistry.ElectrolyteType.ORGANIC;
import static cc.aoii.chemistry.electrochemistry.Ions.PROTON;
import static cc.aoii.chemistry.electrochemistry.MembraneType.ANION;
import static cc.aoii.chemistry.electrochemistry.MembraneType.CATION;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.ELECTROLYZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static org.junit.jupiter.api.Assertions.*;

class ElectrodeReactionsTest {
    private static ElectrodeProgram electrode(String path) {
        return CATALOG.electrode(path);
    }

    @Test
    void acidicAndAlkalineCellsCanOnlyRecoverTheWaterThatWasSplit() {
        var hydrogen = electrode("hydrogen_oxidation");
        var acid = electrode("oxygen_reduction_acidic");
        var alkaline = electrode("oxygen_reduction");
        var split = CATALOG.find(ELECTROLYZER, "water_electrolysis").equation();
        assertEquals(new ReactionBalance(2, 1), hydrogen.transfer().pair(acid.transfer(), MembraneType.PROTON));
        assertNull(hydrogen.complete(acid, ANION));
        assertNull(hydrogen.complete(acid, CATION));
        assertEquals(split.reverse(), hydrogen.complete(acid, MembraneType.PROTON));
        assertEquals(split.reverse().times(37), acid.complete(hydrogen, MembraneType.PROTON).times(37));
        var reaction = hydrogen.complete(alkaline, ANION);
        assertEquals(Map.of(HYDROGEN, 2000, OXYGEN, 1000, WATER, 1000), reaction.inputs());
        assertEquals(Map.of(WATER, 2000), reaction.outputs());
        assertEquals(reaction, alkaline.complete(hydrogen, MembraneType.PROTON));
        assertNull(hydrogen.complete(alkaline, CATION));
    }

    @Test
    void saltAndAcidUseTheSameGtQuantitiesAsReactorRoutes() {
        var acid = CATALOG.find(REACTOR, "hydrochloric_acid").equation();
        var aqueous = electrode("chlorine_reduction");
        var molten = electrode("molten_chlorine_reduction");
        var sodium = electrode("sodium_oxidation");
        assertEquals(acid, aqueous.complete(electrode("hydrogen_oxidation"), ANION));
        assertEquals(CATALOG.find(REACTOR, "salt").equation(), sodium.complete(molten, CATION));
        assertNull(sodium.complete(molten, ANION));
        assertNull(sodium.complete(aqueous, CATION));
        assertNull(molten.transfer().pair(electrode("beryllium_plating").transfer(), CATION));
        var alkali = electrode("chlorine").complete(electrode("oxygen_reduction"), ANION);
        assertEquals(Map.of(SALT_WATER, 2000, OXYGEN, 1000, WATER, 1000), alkali.inputs());
        assertEquals(Map.of(SODIUM_HYDROXIDE, 6, CHLORINE, 2000, WATER, 2000), alkali.outputs());
        var salt = electrode("chlorine").complete(aqueous, CATION);
        assertEquals(Map.of(SALT, 2, WATER, 1000, CHLORINE, 1000), salt.outputs());
        assertEquals(Map.of(SALT_WATER, 1000, CHLORINE, 1000), salt.inputs());
    }

    @Test
    void compatibleOrganicPairsKeepToolsAndDeclareMissingWater() {
        var donor = electrode("acetaldehyde");
        var acceptor = electrode("aniline");
        assertEquals(ElectrodeProgram.Tool.PLATINUM_PLATE, donor.tool());
        assertEquals(ElectrodeProgram.Tool.CARBON_FIBER_PLATE, acceptor.tool());
        assertEquals(ElectrodeProgram.Tool.GRAPHENE_FOILS, electrode("bipyridine").tool());
        assertEquals(new ReactionBalance(3, 1), donor.transfer().pair(acceptor.transfer(), MembraneType.PROTON));
        var cell = donor.complete(acceptor, MembraneType.PROTON);
        assertEquals(Map.of(WATER, 2000), cell.losses());
        assertFalse(cell.outputs().containsKey(WATER));
        assertEquals(Map.of(WATER, 1000),
                electrode("bipyridine").complete(electrode("tetrahydrofuran"), MembraneType.PROTON).losses());
        assertNull(donor.complete(acceptor, CATION));
        assertNull(donor.complete(electrode("oxygen_reduction_acidic"), MembraneType.PROTON));
        assertNull(acceptor.complete(electrode("hydroquinone"), MembraneType.PROTON));
    }

    @Test
    void goldDepositionNeedsThreeMobileChargesAndRecoversLocalAcid() {
        var gold = electrode("nano_gold_deposited_carbon_nanotube_dust").transfer();
        var brine = electrode("chlorine").transfer();
        assertNull(brine.pair(gold, MembraneType.PROTON));
        for (var membrane : new MembraneType[] { CATION, ANION }) {
            var ratio = brine.pair(gold, membrane);
            assertEquals(new ReactionBalance(3, 1), ratio);
            var products = CellProducts.collect(brine, gold, ratio, membrane);
            assertTrue(products.remainder().isEmpty());
            assertEquals(Map.of(HYDROCHLORIC_ACID, 1000, SALT, 6), ElectrodeProgram.byproducts(products));
            assertEquals(products, CellProducts.collect(gold, brine, gold.pair(brine, membrane), membrane));
        }
        var hydrogen = electrode("hydrogen_oxidation").transfer();
        var ratio = gold.pair(hydrogen, MembraneType.PROTON);
        assertEquals(new ReactionBalance(1, 3), ratio);
        assertEquals(4, CellProducts.collect(gold, hydrogen, ratio, MembraneType.PROTON).acid());
        var mixed = new IonTransfer(ElectrolyteType.WATER, false, Map.of(), Map.of(Ions.SODIUM, 2L, PROTON, 1L));
        assertNull(mixed.pair(gold, MembraneType.PROTON));
        assertNull(mixed.pair(gold, CATION));
        assertEquals(new ReactionBalance(1, 1), mixed.pair(gold, ANION));
    }

    @Test
    void workpiecePairsRetainIonIdentityAndCannotSubstituteTheWrongCounterelectrode() {
        var rhodium = electrode("rhodium_plating").transfer();
        var palladium = electrode("rhodium_plated_palladium_ingot").transfer();
        assertEquals(new ReactionBalance(2, 1), rhodium.pair(palladium, CATION));
        assertNull(rhodium.pair(palladium, ANION));
        assertNull(electrode("chlorine").transfer().pair(palladium, CATION));
        assertNull(rhodium.pair(electrode("chlorine_reduction").transfer(), ANION));
        assertNull(electrode("oxygen_reduction").transfer().pair(rhodium, CATION));
        assertFalse(rhodium.canSupply(3, palladium, 1));
        var reflector = electrode("eutron_reflector").transfer();
        assertEquals(new ReactionBalance(4, 3), electrode("emerald_plating").transfer().pair(reflector, CATION));
        assertEquals(new ReactionBalance(2, 1), electrode("beryllium_plating").transfer().pair(reflector, CATION));
        assertNull(electrode("sodium_oxidation").transfer().pair(reflector, CATION));
        assertNull(rhodium.pair(reflector, CATION));
        assertEquals(21, CATALOG.electrodes().size());
        assertEquals(9, CATALOG.electrodes().stream().filter(ElectrodeProgram::custom).count());
        assertEquals(3, CATALOG.electrodes().stream().filter(ElectrodeProgram::requiresPack).count());
        for (var program : CATALOG.electrodes()) {
            assertSame(program, electrode(program.path()));
            assertEquals(program.custom(), !program.exception().isBlank());
        }
    }

    @Test
    void everyStandaloneElectrodeHasAPartnerAndMetalFeedsHaveAReceiver() {
        var standalone = CATALOG.electrodes().stream().filter(p -> !p.requiresPack()).toList();
        assertEquals(18, standalone.size());
        for (var program : standalone) {
            boolean partner = false;
            for (var other : standalone) {
                for (var membrane : MembraneType.values()) {
                    var ratio = program.transfer().pair(other.transfer(), membrane);
                    if (ratio == null) continue;
                    partner = true;
                    assertEquals(0, ratio.firstMultiplier() * program.transfer().charge()
                            + ratio.secondMultiplier() * other.transfer().charge());
                    if (program.path().equals("rhodium_plating")) {
                        assertEquals("rhodium_plated_palladium_ingot", other.path());
                    }
                }
            }
            assertTrue(partner, program.path());
        }
        assertTrue(electrode("supercritical_carbon_dioxide").requiresPack());
    }

    @Test
    void packWorkpiecesCanStillUseCarbonFiberAndRotorCoatingElectrodes() {
        var fiber = IonTransfer.supply(ElectrolyteType.SUPERCRITICAL_FLUID, Ions.SUPERCRITICAL_OXYGEN, 1);
        var carbon = electrode("supercritical_carbon_dioxide").transfer();
        assertEquals(new ReactionBalance(2, 1), fiber.pair(carbon, ANION));
        assertNull(fiber.pair(carbon, CATION));
        var coating = IonTransfer.supply(ElectrolyteType.WATER, Ions.ANIMIUM, 2);
        var blossoms = IonTransfer.demand(ElectrolyteType.WATER, Ions.ANIMIUM, 4);
        assertEquals(new ReactionBalance(2, 1), coating.pair(blossoms, ANION));
        assertEquals(new ReactionBalance(1, 2), coating.pair(electrode("hydrogen_oxidation").transfer(), ANION));
        assertNull(coating.pair(blossoms, MembraneType.PROTON));
    }

    @Test
    void theCatalogRejectsOrphanElectrodesAndMaterialCreatingPairs() {
        var builder = new ReactionCatalog.Builder();
        var orphan = new ReactionCatalog.Builder();
        orphan.electrode(electrode("rhodium_plating"));
        assertThrows(IllegalArgumentException.class, orphan::build);
        var h = electrode("hydrogen_oxidation");
        var o = electrode("oxygen_reduction_acidic");
        builder.electrode(h);
        assertThrows(IllegalArgumentException.class, builder::build);
        assertThrows(IllegalArgumentException.class, () -> builder.electrode(h));
        var doubled = new ElectrodeProgram(o.path(), o.cost(), o.transfer(), o.tool(),
                o.inputs(), Map.of(WATER, 2000), Map.of(), "");
        builder.electrode(doubled);
        assertThrows(IllegalArgumentException.class, builder::build);
        assertThrows(IllegalArgumentException.class, () -> IonTransfer.supply(ORGANIC, PROTON, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new IonTransfer(ORGANIC, false, Map.of(PROTON, 1L), Map.of(PROTON, 1L)));
        var source = IonTransfer.supply(ORGANIC, PROTON, 1);
        var sink = IonTransfer.demand(ORGANIC, PROTON, 2);
        assertFalse(source.canSupply(1, sink, 1));
        assertTrue(source.canSupply(2, sink, 1));
        assertFalse(source.canSupply(2, IonTransfer.demand(MOLTEN_SALT, PROTON, 2), 1));
        var fuel = new IonTransfer(ORGANIC, true, Map.of(), Map.of(PROTON, 1L));
        assertNull(fuel.pair(sink, MembraneType.PROTON));
    }
}
