// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.electrochemistry;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static cc.aoii.chemistry.electrochemistry.ElectrolyteType.WATER;
import static cc.aoii.chemistry.electrochemistry.IonTransfer.supply;
import static cc.aoii.chemistry.electrochemistry.Ions.*;
import static cc.aoii.chemistry.electrochemistry.MembraneType.ANION;
import static org.junit.jupiter.api.Assertions.*;

class CellProductsTest {
    @Test
    void onlyTheDeclaredCoatingCanRetainTwoNeutralPairs() {
        var rotor = supply(WATER, ANIMIUM, 2);
        for (var ion : new Ions[] {PROTON, SODIUM}) {
            var partner = supply(WATER, ion, 1);
            var ratio = rotor.pair(partner, ANION);
            assertEquals(new ReactionBalance(1, 2), ratio);
            var products = CellProducts.collect(rotor, partner, ratio, ANION);
            assertEquals(Map.of(ANIMIUM, 2L, ion, 2L), products.remainder());
            assertTrue(products.retainedByRotorBath(rotor, partner));
            assertFalse(products.retainedByRotorBath(rotor, supply(WATER, ion, 2)));
            assertFalse(products.retainedByRotorBath(supply(WATER, HYDROXIDE, 2), partner));
            assertFalse(CellProducts.collect(rotor, partner, new ReactionBalance(2, 4), ANION)
                    .retainedByRotorBath(rotor, partner));
        }
    }

    @Test
    void membraneEfficiencyAccountsForStoredChargeInBothBanks() {
        check(10, 0, 105, 20, 0, Map.of(HYDROXIDE, 1L));
        check(5, 1, 75, 3, 1, Map.of(PROTON, 1L));
        check(21, 1, 105, 21, 0, Map.of(CHLORIDE, 1L));
        check(41, 1, 105, 41, 0, Map.of(CHLORIDE, 1L, HYDROXIDE, 1L));
        check(5, 1, 100, 4, 1, Map.of());
    }

    private static void check(long protons, long chloride, int percent, int water, int acid, Map<Ions, Long> stored) {
        var fuel = new IonTransfer(WATER, true, Map.of(),
                chloride == 0 ? Map.of(PROTON, protons) : Map.of(PROTON, protons, CHLORIDE, chloride));
        var carrier = supply(WATER, HYDROXIDE, 1);
        for (boolean fuelFirst : new boolean[] {true, false}) {
            var a = fuelFirst ? fuel : carrier;
            var b = fuelFirst ? carrier : fuel;
            var ratio = ReactionBalance.fuel(a.charge(), b.charge(), fuelFirst, 1000, 1, percent).balance();
            var products = CellProducts.collect(a, b, ratio, ANION);
            assertEquals(new CellProducts(water, acid, 0, 0, stored), products);
            assertTrue(products.storedCharge(a, b, ratio, percent));
            assertFalse(products.storedCharge(a, b, ratio, percent + 1));
        }
    }

    @Test
    void balancedButUnrelatedResidueCannotPassAsStoredCharge() {
        var fuel = new IonTransfer(WATER, true, Map.of(), Map.of(PROTON, 2L, SODIUM, 1L, ANIMIUM, 1L));
        var carrier = supply(WATER, HYDROXIDE, 1);
        var ratio = new ReactionBalance(1, 2);
        var products = CellProducts.collect(fuel, carrier, ratio, ANION);
        assertEquals(Map.of(ANIMIUM, 1L, SODIUM, 1L), products.remainder());
        assertFalse(products.storedCharge(fuel, carrier, ratio, 100));
    }
}
