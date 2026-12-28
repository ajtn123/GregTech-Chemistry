// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import org.junit.jupiter.api.Test;

import static cc.aoii.chemistry.machine.FlotationLine.Missing.*;
import static org.junit.jupiter.api.Assertions.*;

class FlotationLineTest {
    @Test void roofCellsScaleBothTheBaseTowerAndItsExtension() {
        for (int cells = 0; cells <= 4; cells++) {
            for (var side : new boolean[] { false, true }) {
                var base = new FlotationLine(cells, false, side);
                var aerated = new FlotationLine(cells, true, side);
                assertEquals((side ? 8 : 1) + cells, base.jobs());
                assertEquals((side ? 8 : 1) + 2 * cells, aerated.jobs());
                assertEquals(32, base.parallels(32));
                assertEquals(64, aerated.parallels(32));
                assertEquals(2, aerated.parallels(0));
                assertEquals(Long.MAX_VALUE, aerated.parallels(Long.MAX_VALUE));
            }
        }
        assertThrows(IllegalArgumentException.class, () -> new FlotationLine(5, false, false));
        assertThrows(IllegalArgumentException.class, () -> new FlotationLine(-1, true, true));
    }

    @Test void equalJobCountsCannotReplacePaidHardware() {
        var compact = new FlotationLine(4, true, false);
        var extended = new FlotationLine(1, false, true);
        assertEquals(compact.jobs(), extended.jobs());
        assertEquals(EXTENSION, compact.missing(1, false, true));
        assertEquals(CELLS, extended.missing(4, true, false));
        assertEquals(AERATOR, extended.missing(1, true, false));
        assertEquals(NONE, compact.missing(0, false, false));
        assertEquals(NONE, new FlotationLine(4, true, true).missing(4, true, false));
    }
}
