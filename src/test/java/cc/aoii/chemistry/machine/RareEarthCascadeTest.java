// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import org.junit.jupiter.api.Test;

import static cc.aoii.chemistry.machine.RareEarthCascade.Missing.*;
import static org.junit.jupiter.api.Assertions.*;

class RareEarthCascadeTest {
    @Test void eachFullBankEnablesOneMoreFeedIncludingWithoutTheCascade() {
        for (int gearboxes = 0; gearboxes <= 24; gearboxes++) {
            var line = new RareEarthCascade(gearboxes, false, 0, 0, false);
            assertEquals(1 + gearboxes / 8, line.jobs());
            assertEquals(1, line.parallels(0));
            assertEquals(17, line.parallels(17));
            assertEquals(NONE, line.missing(gearboxes / 8, 0));
            assertEquals(ROTORS, line.missing(gearboxes / 8 + 1, 0));
        }
    }

    @Test void aWorkingCascadeNeedsTheResearchPartAndAllEightWindows() {
        var glass = new RareEarthCascade(0, false, 8, 3, false);
        assertEquals(1, glass.parallels(0));
        assertEquals(CASCADE, glass.missing(0, 2));
        assertEquals(CASCADE, new RareEarthCascade(8, false, 8, 3, true).missing(0, 0));
        for (int windows = 0; windows < 8; windows++) {
            var partial = new RareEarthCascade(0, true, windows, windows == 0 ? 0 : 4, false);
            assertEquals(WINDOWS, partial.missing(0, 0));
            assertEquals(0, partial.activeTier());
        }
        assertEquals(NONE, new RareEarthCascade(0, true, 8, 2, true).missing(0, 0));
    }

    @Test void glassLimitsTheBatchAndTheHatchCanThrottleIt() {
        var low = new RareEarthCascade(24, true, 8, 2, true);
        var high = new RareEarthCascade(24, true, 8, 3, true);
        assertEquals(16, low.parallels(0));
        assertEquals(64, high.parallels(0));
        assertEquals(16, low.parallels(256));
        assertEquals(3, high.parallels(3));
        assertEquals(GRADE, low.missing(3, high.activeTier()));
        assertEquals(NONE, high.missing(3, low.activeTier()));
        assertEquals(1L << 62, new RareEarthCascade(0, true, 8, 31, false).parallels(0));
        assertThrows(IllegalArgumentException.class, () -> new RareEarthCascade(25, false, 0, 0, false));
        assertThrows(IllegalArgumentException.class, () -> new RareEarthCascade(0, true, 9, 1, false));
        assertThrows(IllegalArgumentException.class, () -> new RareEarthCascade(0, true, 8, 0, false));
    }
}
