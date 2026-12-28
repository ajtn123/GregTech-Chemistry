// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

/** The optional side assembly and the five roof sockets operate independently. */
public record FlotationLine(int cells, boolean aerator, boolean extension) {
    public static final int MAX_CELLS = 4;
    public static final FlotationLine BARE = new FlotationLine(0, false, false);
    public enum Missing { NONE, CELLS, AERATOR, EXTENSION }

    public FlotationLine {
        if (cells < 0 || cells > MAX_CELLS) throw new IllegalArgumentException("Invalid number of extra cells");
    }

    public int jobs() {
        return (extension ? 8 : 1) + cells * (aerator ? 2 : 1);
    }

    public long parallels(long hatch) {
        long limit = Math.max(1L, hatch);
        if (!aerator) return limit;
        return limit > Long.MAX_VALUE / 2 ? Long.MAX_VALUE : 2 * limit;
    }

    public Missing missing(int paidCells, boolean paidAerator, boolean paidExtension) {
        if (cells < paidCells) return Missing.CELLS;
        if (paidAerator && !aerator) return Missing.AERATOR;
        if (paidExtension && !extension) return Missing.EXTENSION;
        return Missing.NONE;
    }
}
