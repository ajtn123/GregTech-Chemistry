// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import org.junit.jupiter.api.Test;

import static cc.aoii.chemistry.machine.LeachingTank.Missing.*;
import static org.junit.jupiter.api.Assertions.*;

class LeachingTankTest {
    @Test
    void digestionNeedsTheWholePressureAssemblyButPlainLeachingDoesNot() {
        for (int coils = 0; coils <= 8; coils++) {
            for (int lining = 0; lining <= 4; lining++) {
                var open = new LeachingTank(false, lining, coils, false, false, false);
                var closed = new LeachingTank(true, lining, coils, false, false, false);
                assertEquals(NONE, open.missing(false, false, false));
                assertEquals(NONE, closed.missing(false, false, false));
                assertEquals(LID, open.missing(true, false, false));
                assertEquals(lining < 4 ? LINING : coils < 8 ? COILS : NONE, closed.missing(true, false, false));
                assertFalse(closed.distributedHeat());
            }
        }
        assertThrows(IllegalArgumentException.class, () -> new LeachingTank(true, 5, 7, false, false, false));
        assertThrows(IllegalArgumentException.class, () -> new LeachingTank(true, 4, 9, false, false, false));
    }

    @Test
    void aManifoldGatesDistributionAndAdvancedPortsEvenAfterRemovingTheHatch() {
        var full = new LeachingTank(true, 4, 8, true, true, true);
        assertEquals(NONE, full.missing(true, true, true));
        assertEquals(8, full.threads(8));
        assertEquals(128, full.parallels(4, 64));
        assertEquals(256, full.parallels(128, 64));
        assertEquals(Long.MAX_VALUE, full.parallels(Long.MAX_VALUE, 64));
        var unpowered = new LeachingTank(true, 4, 8, false, true, true);
        assertEquals(MANIFOLD, unpowered.missing(false, false, false));
        assertEquals(1, unpowered.threads(8));
        assertEquals(8, unpowered.parallels(4, 64));
        var repaired = new LeachingTank(true, 4, 8, false, false, false);
        assertEquals(MANIFOLD, repaired.missing(true, true, true));
        assertEquals(EXTENSION, repaired.missing(true, false, true));
        assertEquals(NONE, repaired.missing(true, false, false));
        assertEquals(4, repaired.parallels(4, 64));
    }

    @Test
    void incompleteCoilsNeverContributeParallelCapacityFromAFormerBuild() {
        var cold = new LeachingTank(false, 0, 7, true, false, false);
        assertFalse(cold.distributedHeat());
        assertEquals(1, cold.parallels(0, 128));
        assertEquals(1, cold.threads(0));
        assertEquals(8, cold.threads(8));
    }
}
