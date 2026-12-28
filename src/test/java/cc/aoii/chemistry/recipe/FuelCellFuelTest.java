// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.recipe;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FuelCellFuelTest {
    @Test
    void oxidationAccountsForOxygenAndResidualWater() {
        var methane = FuelCellFuel.find("gtceu:methane");
        assertEquals(20, methane.water());
        assertEquals(8, methane.protons());
        var methanol = FuelCellFuel.find("gtceu:methanol");
        assertEquals(10, methanol.water());
        assertEquals(6, methanol.protons());
        var rocket = FuelCellFuel.find("gtceu:rocket_fuel");
        assertEquals(-7, rocket.water());
        assertEquals(2, rocket.protons());
        assertEquals(1, rocket.chlorine());
        assertEquals(2000, rocket.amount());
    }

    @Test
    void aPackMustSupplyItsOwnSpecialFuels() {
        assertNull(FuelCellFuel.find("gtoceum_core:stellar_energy_rocket_fuel"));
        assertNull(FuelCellFuel.find("example:naphtha"));
        var fuel = FuelCellFuel.find("gregtech_chemistry:explosivehydrazine");
        assertEquals(4, fuel.sulfur());
        assertEquals(90, fuel.water());
        assertEquals(28, fuel.protons());
    }
}
