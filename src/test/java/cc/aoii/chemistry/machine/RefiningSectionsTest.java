// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefiningSectionsTest {
    @Test void aCompleteFourthBankRestoresExactlyTheOriginalCapacity() {
        for (int cells = 0; cells <= 168; cells++) {
            var line = new RefiningSections(cells);
            int expected = cells < 42 ? 0 : cells < 84 ? 8 : cells < 126 ? 16 : cells < 168 ? 32 : 64;
            assertEquals(expected, line.capacity(64), "Cells " + cells);
            assertEquals(cells < 42 ? 0 : 1, line.capacity(1));
        }
        assertEquals(1L << 62, new RefiningSections(168).capacity(1L << 62));
    }

    @Test void rejectInvalidPhysicalCountsAndNonpositiveRatings() {
        assertThrows(IllegalArgumentException.class, () -> new RefiningSections(-1));
        assertThrows(IllegalArgumentException.class, () -> new RefiningSections(169));
        assertThrows(IllegalArgumentException.class, () -> new RefiningSections(42).capacity(0));
    }
}
