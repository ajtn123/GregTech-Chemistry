// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.machine.DryingChamber.Charge;
import org.junit.jupiter.api.Test;

import static cc.aoii.chemistry.machine.DryingChamber.BARE;
import static cc.aoii.chemistry.machine.DryingChamber.Missing.*;
import static cc.aoii.chemistry.machine.DryingChamber.Mode.*;
import static org.junit.jupiter.api.Assertions.*;

class DryingChamberTest {
    @Test void eachTrayAddsCapacityAndAPumpTierOnlyToFroth() {
        for (int banks = 0; banks <= 3; banks++) {
            var chamber = new DryingChamber(banks, false, false);
            var job = chamber.charge(VACUUM, 4500);
            assertEquals(1 + banks, job.vacuum());
            assertEquals(banks == 0 ? 1 : banks * 32, chamber.parallels(VACUUM, 32));
            assertEquals(banks == 0 ? 1 : 4, chamber.threads(VACUUM, 4));
            assertEquals(PUMP, chamber.missing(job, 18000, banks));
            assertEquals(HEAT, chamber.missing(job, 4499, 4));
            assertEquals(NONE, chamber.missing(job, 4500, banks + 1));
            var other = chamber.charge(DEHYDRATION, 1800);
            assertEquals(0, other.vacuum());
            assertEquals(NONE, chamber.missing(other, 1800, 0));
            assertEquals(32, chamber.parallels(DEHYDRATION, 32));
            assertEquals(1, chamber.threads(DEHYDRATION, 4));
        }
    }

    @Test void theTwoExpansionsDoNotUnlockEachOthersAdvancedPorts() {
        var trays = new DryingChamber(1, false, true);
        var unit = new DryingChamber(0, true, true);
        var both = new DryingChamber(1, true, true);
        var dry = both.charge(VACUUM, 2700);
        var vibrate = both.charge(DEHYDRATION, 2700);
        assertEquals(2, vibrate.vacuum());
        assertEquals(64, both.parallels(DEHYDRATION, 32));
        assertEquals(4, both.threads(DEHYDRATION, 4));
        assertEquals(1, unit.parallels(VACUUM, 32));
        assertEquals(VIBRATION, trays.missing(BARE.charge(DEHYDRATION, 2700), 2700, 4));
        assertEquals(TRAYS, unit.missing(BARE.charge(VACUUM, 2700), 2700, 4));
        assertEquals(NONE, unit.missing(vibrate, 2700, 2));
        assertEquals(NONE, trays.missing(dry, 2700, 2));
        assertEquals(PUMP, both.missing(vibrate, 2700, 1));
    }

    @Test void repairsCanRestoreButCannotRepriceAPaidBatch() {
        var old = new DryingChamber(2, true, false);
        var less = new DryingChamber(1, false, false);
        var more = new DryingChamber(3, true, false);
        var job = old.charge(VACUUM, 5400);
        assertEquals(TRAYS, less.missing(job, 6300, 4));
        assertEquals(HEAT, more.missing(job, 4500, 4));
        assertEquals(NONE, more.missing(job, 6300, 3));
        assertEquals(PUMP, more.missing(more.charge(VACUUM, 6300), 6300, 3));
        assertEquals(VIBRATION, less.missing(old.charge(DEHYDRATION, 5400), 6300, 4));
        assertEquals(NONE, more.missing(BARE.charge(DEHYDRATION, 2700), 2700, 0));
    }

    @Test void rejectCorruptEquipmentAndBoundHighCoilMultipliers() {
        var chamber = new DryingChamber(3, true, false);
        assertThrows(IllegalArgumentException.class, () -> new DryingChamber(4, true, false));
        assertThrows(IllegalArgumentException.class, () -> new DryingChamber(-1, false, false));
        assertThrows(IllegalArgumentException.class, () -> new Charge(VACUUM, 0, true, 0));
        assertThrows(IllegalArgumentException.class, () -> new Charge(DEHYDRATION, 1, false, 0));
        assertThrows(IllegalArgumentException.class, () -> chamber.charge(VACUUM, -1));
        assertEquals(Long.MAX_VALUE, chamber.parallels(VACUUM, Long.MAX_VALUE));
        assertEquals(Long.MAX_VALUE, chamber.parallels(DEHYDRATION, Long.MAX_VALUE));
        assertEquals(1, chamber.threads(DEHYDRATION, 0));
    }
}
